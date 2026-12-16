package com.example.dotnetpackages.ui.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import androidx.savedstate.serialization.SavedStateConfiguration
import com.example.dotnetpackages.data.model.PackagePage
import com.example.dotnetpackages.data.model.PackageSummary
import com.example.dotnetpackages.data.remote.createHttpClient
import com.example.dotnetpackages.data.repository.NetworkPackageRepository
import com.example.dotnetpackages.data.storage.CatalogStorage
import com.example.dotnetpackages.data.storage.StringStore
import com.example.dotnetpackages.data.storage.read
import com.example.dotnetpackages.data.storage.write
import com.example.dotnetpackages.ui.common.LocalPackageIconLoader
import com.example.dotnetpackages.ui.common.PackageIconLoader
import com.example.dotnetpackages.ui.common.UiState
import com.example.dotnetpackages.ui.detail.PackageDetailScreen
import com.example.dotnetpackages.ui.detail.PackageDetailViewModel
import com.example.dotnetpackages.ui.export.favoritesJson
import com.example.dotnetpackages.ui.export.rememberFavoritesExport
import com.example.dotnetpackages.ui.list.PackageListScreen
import com.example.dotnetpackages.ui.list.PackageListState
import com.example.dotnetpackages.ui.list.PackageListViewModel
import com.example.dotnetpackages.ui.localization.AppLanguage
import com.example.dotnetpackages.ui.localization.applyResourceLanguage
import com.example.dotnetpackages.ui.theme.NugetCatalogTheme
import dotnetpackages.shared.generated.resources.Res
import dotnetpackages.shared.generated.resources.export_error
import dotnetpackages.shared.generated.resources.export_success
import dotnetpackages.shared.generated.resources.select_package
import kotlinx.coroutines.launch
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun NuGetAppNavigation(store: StringStore, address: PackageAddress? = null) {
    val cache = remember(store) { CatalogStorage(store) }
    val client = remember { createHttpClient() }
    DisposableEffect(client) {
        onDispose { client.close() }
    }
    val repository = remember(client) { NetworkPackageRepository(client) }
    val iconLoader = remember(client) { PackageIconLoader(client) }
    val systemInDarkTheme = isSystemInDarkTheme()
    var isDarkTheme by remember { mutableStateOf(store.read<Boolean>("dark") ?: systemInDarkTheme) }
    var currentLanguage by remember { mutableStateOf(store.read<AppLanguage>("language") ?: AppLanguage.RU) }
    remember(currentLanguage) { applyResourceLanguage(currentLanguage.code) }
    val listState = rememberLazyListState()
    val favoritesState = rememberLazyListState()
    var favorites by remember(cache) { mutableStateOf(cache.favorites()) }
    var favoritesOnly by rememberSaveable { mutableStateOf(false) }
    val favoritePage = remember(favorites) {
        PackagePage(favorites.map { PackageSummary(it.id, it.description, it.iconUrl) }, null)
    }

    NugetCatalogTheme(useDarkTheme = isDarkTheme) {
        val configuration = remember {
            SavedStateConfiguration {
                serializersModule = SerializersModule {
                    polymorphic(NavKey::class) {
                        subclass(Route.List::class)
                        subclass(Route.Detail::class)
                    }
                }
            }
        }
        val backStack = rememberNavBackStack(configuration, Route.List)
        val listScope = rememberCoroutineScope()
        val listViewModel = remember(repository, listScope) { PackageListViewModel(cache, repository, listScope) }
        LaunchedEffect(listViewModel) { listViewModel.retry() }

        fun selectPackage(id: String?) {
            if ((backStack.last() as? Route.Detail)?.packageId == id) return
            if (backStack.size > 1) backStack.removeLastOrNull()
            if (id != null) backStack.add(Route.Detail(id))
        }

        DisposableEffect(address, backStack) {
            val stop = address?.observe(::selectPackage)
            onDispose { stop?.invoke() }
        }

        val handleBack: () -> Unit = {
            selectPackage(null)
            address?.show(null)
        }

        val notifications = remember { SnackbarHostState() }
        val exportError = stringResource(Res.string.export_error)
        val exportFavorites = rememberFavoritesExport(
            content = { favoritesJson(favorites) },
            onSuccess = { destination ->
                listScope.launch {
                    notifications.showSnackbar(getString(Res.string.export_success, destination))
                }
            },
            onError = { listScope.launch { notifications.showSnackbar(exportError) } }
        )

        val catalog: @Composable () -> Unit = {
            val state by listViewModel.state.collectAsState()

            PackageListScreen(
                uiState = if (favoritesOnly) PackageListState(result = UiState.Success(favoritePage)) else state,
                favoritesOnly = favoritesOnly,
                onExportFavorites = exportFavorites,
                notifications = notifications,
                onToggleFavorites = { favoritesOnly = !favoritesOnly },
                isDarkTheme = isDarkTheme,
                currentLanguage = currentLanguage,
                listState = if (favoritesOnly) favoritesState else listState,
                onToggleTheme = {
                    isDarkTheme = !isDarkTheme
                    store.write("dark", isDarkTheme)
                },
                onToggleLanguage = {
                    currentLanguage = if (currentLanguage == AppLanguage.RU) AppLanguage.EN else AppLanguage.RU
                    store.write("language", currentLanguage)
                },
                onSearchQueryChange = {
                    listState.requestScrollToItem(0)
                    listViewModel.onSearchQueryChanged(it)
                },
                onRetry = listViewModel::retry,
                onLoadNextPage = listViewModel::loadNextPage,
                onPackageClick = { packageId ->
                    selectPackage(packageId)
                    address?.show(packageId)
                }
            )
        }

        CompositionLocalProvider(LocalPackageIconLoader provides iconLoader) {
            BoxWithConstraints(Modifier.fillMaxSize()) {
                val wide = maxWidth >= 840.dp
                val provider = entryProvider<NavKey> {
                    entry<Route.List> {
                        if (wide) {
                            Surface(Modifier.fillMaxSize()) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(stringResource(Res.string.select_package))
                                }
                            }
                        } else {
                            catalog()
                        }
                    }
                    entry<Route.Detail> { route ->
                        val detailScope = rememberCoroutineScope()
                        val detailViewModel = remember(route.packageId, repository, detailScope) {
                            PackageDetailViewModel(cache, route.packageId, repository, detailScope)
                        }
                        LaunchedEffect(detailViewModel) { detailViewModel.loadDetail() }
                        val state by detailViewModel.state.collectAsState()

                        PackageDetailScreen(
                            uiState = state,
                            isFavorite = favorites.any { it.id.equals(route.packageId, ignoreCase = true) },
                            onToggleFavorite = { pkg ->
                                val remaining = favorites.filterNot { it.id.equals(pkg.id, ignoreCase = true) }
                                favorites = if (remaining.size == favorites.size) listOf(pkg) + favorites else remaining
                                cache.saveFavorites(favorites)
                            },
                            onBackClick = handleBack,
                            onHomeClick = handleBack,
                            onRetry = detailViewModel::loadDetail
                        )
                    }
                }

                key(currentLanguage) {
                    Row(Modifier.fillMaxSize()) {
                        if (wide) {
                            Box(Modifier.weight(0.44f)) { catalog() }
                            VerticalDivider()
                        }
                        Box(Modifier.weight(if (wide) 0.56f else 1f)) {
                            NavDisplay(
                                backStack = backStack,
                                onBack = handleBack,
                                transitionSpec = {
                                    slideInHorizontally { it } + fadeIn() togetherWith slideOutHorizontally { -it / 3 } + fadeOut()
                                },
                                popTransitionSpec = {
                                    slideInHorizontally { -it / 3 } + fadeIn() togetherWith slideOutHorizontally { it } + fadeOut()
                                },
                                entryProvider = provider
                            )
                        }
                    }
                }
            }
        }
    }
}

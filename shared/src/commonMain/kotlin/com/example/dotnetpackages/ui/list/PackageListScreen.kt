package com.example.dotnetpackages.ui.list

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.dotnetpackages.data.model.PackageSummary
import com.example.dotnetpackages.ui.common.CacheNotice
import com.example.dotnetpackages.ui.common.PackageIcon
import com.example.dotnetpackages.ui.common.UiState
import com.example.dotnetpackages.ui.localization.AppLanguage
import dotnetpackages.shared.generated.resources.Res
import dotnetpackages.shared.generated.resources.app_title
import dotnetpackages.shared.generated.resources.clear_search
import dotnetpackages.shared.generated.resources.export_json
import dotnetpackages.shared.generated.resources.favorites
import dotnetpackages.shared.generated.resources.network_error
import dotnetpackages.shared.generated.resources.no_favorites
import dotnetpackages.shared.generated.resources.nothing_found_message
import dotnetpackages.shared.generated.resources.nothing_found_title
import dotnetpackages.shared.generated.resources.reset_search
import dotnetpackages.shared.generated.resources.retry
import dotnetpackages.shared.generated.resources.search_placeholder
import dotnetpackages.shared.generated.resources.switch_language
import dotnetpackages.shared.generated.resources.switch_theme_dark
import dotnetpackages.shared.generated.resources.switch_theme_light
import kotlinx.coroutines.flow.first
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PackageListScreen(
    uiState: PackageListState,
    favoritesOnly: Boolean,
    onToggleFavorites: () -> Unit,
    onExportFavorites: () -> Unit,
    notifications: SnackbarHostState,
    isDarkTheme: Boolean,
    currentLanguage: AppLanguage,
    onToggleTheme: () -> Unit,
    onToggleLanguage: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onRetry: () -> Unit,
    onLoadNextPage: () -> Unit,
    listState: LazyListState = rememberLazyListState(),
    onPackageClick: (String) -> Unit
) {
    val searchQuery = uiState.query
    Scaffold(
        snackbarHost = { SnackbarHost(notifications) },
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.app_title)) },
                actions = {
                    TextButton(onClick = onToggleLanguage) {
                        Icon(
                            imageVector = Icons.Default.Language,
                            contentDescription = stringResource(Res.string.switch_language),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = currentLanguage.label,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    IconButton(onClick = onToggleTheme) {
                        Icon(
                            imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = if (isDarkTheme) stringResource(Res.string.switch_theme_light) else stringResource(Res.string.switch_theme_dark)
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            FlowRow(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                FilterChip(
                    selected = favoritesOnly,
                    onClick = onToggleFavorites,
                    label = { Text(stringResource(Res.string.favorites)) },
                    leadingIcon = { Icon(Icons.Default.Star, null, Modifier.size(18.dp)) }
                )
                if (favoritesOnly) {
                    TextButton(
                        onClick = onExportFavorites,
                        enabled = (uiState.result as? UiState.Success)?.data?.packages?.isNotEmpty() == true
                    ) {
                        Icon(Icons.Default.Download, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(Res.string.export_json))
                    }
                }
            }
            if (!favoritesOnly) OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = { Text(stringResource(Res.string.search_placeholder)) },
                leadingIcon = {
                    Icon(imageVector = Icons.Default.Search, contentDescription = null)
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(imageVector = Icons.Default.Clear, contentDescription = stringResource(Res.string.clear_search))
                        }
                    }
                },
                singleLine = true
            )

            when (val result = uiState.result) {
                is UiState.Loading -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }

                is UiState.Error -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(stringResource(result.message))
                        Button(onClick = onRetry) { Text(stringResource(Res.string.retry)) }
                    }
                }

                is UiState.Success -> {
                    if (result.cached) CacheNotice(onRetry)
                    val page = result.data
                    val packages = page.packages

                    if (favoritesOnly && packages.isEmpty()) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(stringResource(Res.string.no_favorites))
                        }
                    } else if (packages.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = null,
                                    modifier = Modifier.size(64.dp),
                                    tint = MaterialTheme.colorScheme.secondary
                                )
                                Spacer(Modifier.height(16.dp))
                                Text(
                                    text = stringResource(Res.string.nothing_found_title),
                                    style = MaterialTheme.typography.titleLarge
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = stringResource(Res.string.nothing_found_message, searchQuery),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(24.dp))
                                Button(onClick = { onSearchQueryChange("") }) {
                                    Text(stringResource(Res.string.reset_search))
                                }
                            }
                        }
                    } else {
                        if (page.nextOffset != null && uiState.nextPageStatus == NextPageStatus.Idle) {
                            val loadNextPage by rememberUpdatedState(onLoadNextPage)
                            LaunchedEffect(searchQuery, page.nextOffset, listState) {
                                snapshotFlow {
                                    val layout = listState.layoutInfo
                                    val lastVisible = layout.visibleItemsInfo.lastOrNull()?.index
                                    layout.totalItemsCount == packages.size &&
                                        lastVisible != null && lastVisible >= packages.lastIndex - 3
                                }.first { it }
                                loadNextPage()
                            }
                        }

                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(packages, key = { it.id.lowercase() }) { pkg ->
                                PackageListItem(pkg, onClick = { onPackageClick(pkg.id) })
                            }
                            if (uiState.nextPageStatus != NextPageStatus.Idle) {
                                item {
                                    Column(
                                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        when (uiState.nextPageStatus) {
                                            NextPageStatus.Loading -> CircularProgressIndicator()
                                            NextPageStatus.Error -> {
                                                Text(stringResource(Res.string.network_error))
                                                TextButton(onClick = onLoadNextPage) {
                                                    Text(stringResource(Res.string.retry))
                                                }
                                            }
                                            NextPageStatus.Idle -> Unit
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PackageListItem(pkg: PackageSummary, onClick: () -> Unit) {
    ListItem(
        modifier = Modifier.clickable(onClick = onClick),
        leadingContent = { PackageIcon(pkg.id, pkg.iconUrl, Modifier.size(40.dp)) },
        headlineContent = { Text(pkg.id) },
        supportingContent = { Text(pkg.description ?: "", maxLines = 2) }
    )
}

package com.example.dotnetpackages.ui.list

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.dotnetpackages.data.model.PackageDto
import com.example.dotnetpackages.ui.common.UiState
import com.example.dotnetpackages.ui.common.getPackageDrawableResource
import com.example.dotnetpackages.ui.localization.AppLanguage
import org.jetbrains.compose.resources.painterResource
import dotnetpackages.shared.generated.resources.Res
import dotnetpackages.shared.generated.resources.app_title
import dotnetpackages.shared.generated.resources.clear_search
import dotnetpackages.shared.generated.resources.error_message
import dotnetpackages.shared.generated.resources.nothing_found_message
import dotnetpackages.shared.generated.resources.nothing_found_title
import dotnetpackages.shared.generated.resources.reset_search
import dotnetpackages.shared.generated.resources.search_placeholder
import dotnetpackages.shared.generated.resources.switch_language
import dotnetpackages.shared.generated.resources.switch_theme_dark
import dotnetpackages.shared.generated.resources.switch_theme_light
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PackageListScreen(
    uiState: UiState<List<PackageDto>>,
    searchQuery: String,
    isDarkTheme: Boolean,
    currentLanguage: AppLanguage,
    onToggleTheme: () -> Unit,
    onToggleLanguage: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onClearSearch: () -> Unit,
    listState: LazyListState = rememberLazyListState(),
    onPackageClick: (String) -> Unit
) {

    Scaffold(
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
            // Search Bar
            OutlinedTextField(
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
                        IconButton(onClick = onClearSearch) {
                            Icon(imageVector = Icons.Default.Clear, contentDescription = stringResource(Res.string.clear_search))
                        }
                    }
                },
                singleLine = true
            )

            when (uiState) {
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
                    Text(
                        text = stringResource(Res.string.error_message, uiState.message ?: stringResource(uiState.fallback)),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }

                is UiState.Success -> {
                    val packages = uiState.data

                    if (packages.isEmpty()) {
                        // "Nothing found" screen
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
                                Button(onClick = onClearSearch) {
                                    Text(stringResource(Res.string.reset_search))
                                }
                            }
                        }
                    } else {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(packages, key = { it.id }) { pkg ->
                                PackageListItem(pkg, onClick = { onPackageClick(pkg.id) })
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PackageListItem(pkg: PackageDto, onClick: () -> Unit) {
    val iconRes = getPackageDrawableResource(pkg.id)

    ListItem(
        modifier = Modifier.clickable(onClick = onClick),
        leadingContent = {
            if (iconRes != null) {
                Image(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    modifier = Modifier.size(40.dp)
                )
            } else {
                Icon(
                    imageVector = Icons.Default.Extension,
                    contentDescription = null,
                    modifier = Modifier.size(40.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        },
        headlineContent = { Text(pkg.id) },
        supportingContent = { Text(pkg.description ?: "", maxLines = 2) }
    )
}

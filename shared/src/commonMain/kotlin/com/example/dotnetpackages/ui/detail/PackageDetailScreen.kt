package com.example.dotnetpackages.ui.detail

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.dotnetpackages.data.model.PackageDetail
import com.example.dotnetpackages.ui.common.CacheNotice
import com.example.dotnetpackages.ui.common.PackageIcon
import com.example.dotnetpackages.ui.common.UiState
import dotnetpackages.shared.generated.resources.Res
import dotnetpackages.shared.generated.resources.add_favorite
import dotnetpackages.shared.generated.resources.available_versions
import dotnetpackages.shared.generated.resources.back
import dotnetpackages.shared.generated.resources.home
import dotnetpackages.shared.generated.resources.package_details_title
import dotnetpackages.shared.generated.resources.remove_favorite
import dotnetpackages.shared.generated.resources.retry
import dotnetpackages.shared.generated.resources.return_to_main
import dotnetpackages.shared.generated.resources.show_all_versions
import dotnetpackages.shared.generated.resources.show_fewer_versions
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PackageDetailScreen(
    uiState: UiState<PackageDetail>,
    isFavorite: Boolean,
    onToggleFavorite: (PackageDetail) -> Unit,
    onBackClick: () -> Unit,
    onHomeClick: () -> Unit,
    onRetry: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.package_details_title)) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(Res.string.back)
                        )
                    }
                },
                actions = {
                    if (uiState is UiState.Success) {
                        IconButton(onClick = { onToggleFavorite(uiState.data) }) {
                            Icon(
                                if (isFavorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                stringResource(if (isFavorite) Res.string.remove_favorite else Res.string.add_favorite),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    IconButton(onClick = onHomeClick) {
                        Icon(
                            imageVector = Icons.Default.Home,
                            contentDescription = stringResource(Res.string.home)
                        )
                    }
                }
            )
        }
    ) { padding ->
        when (uiState) {
            is UiState.Loading -> CircularProgressIndicator(Modifier.padding(padding))
            is UiState.Error -> Column(Modifier.padding(padding).padding(16.dp)) {
                Text(stringResource(uiState.message))
                Spacer(Modifier.height(16.dp))
                Button(onClick = onRetry) {
                    Text(stringResource(Res.string.retry))
                }
            }
            is UiState.Success -> {
                val pkg = uiState.data
                LazyColumn(contentPadding = padding, modifier = Modifier.fillMaxSize().padding(16.dp)) {
                    if (uiState.cached) item { CacheNotice(onRetry) }
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            PackageIcon(pkg.id, pkg.iconUrl, Modifier.size(56.dp))
                            Column {
                                Text(text = pkg.id, style = MaterialTheme.typography.headlineSmall)
                                Text(
                                    text = "v${pkg.version}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        if (!pkg.description.isNullOrEmpty()) {
                            Spacer(Modifier.height(12.dp))
                            Text(text = pkg.description, style = MaterialTheme.typography.bodyLarge)
                        }
                        HorizontalDivider(Modifier.padding(vertical = 16.dp))
                    }

                    item { AvailableVersions(pkg) }

                    item {
                        Spacer(Modifier.height(24.dp))
                        Button(
                            onClick = onHomeClick,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(stringResource(Res.string.return_to_main))
                        }
                    }
                }
            }
        }
    }
}


private const val VERSIONS_PREVIEW_SIZE = 8

@Composable
private fun AvailableVersions(pkg: PackageDetail) {
    var expanded by rememberSaveable(pkg.id) { mutableStateOf(false) }
    val versions = pkg.versions
    val visibleCount = if (expanded) versions.size else minOf(versions.size, VERSIONS_PREVIEW_SIZE)

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(stringResource(Res.string.available_versions), style = MaterialTheme.typography.titleLarge)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            repeat(visibleCount) { index ->
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                ) {
                    Text(
                        text = versions[index],
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
        if (versions.size > VERSIONS_PREVIEW_SIZE) {
            TextButton(onClick = { expanded = !expanded }) {
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    if (expanded) stringResource(Res.string.show_fewer_versions)
                    else stringResource(Res.string.show_all_versions, versions.size)
                )
            }
        }
    }
}

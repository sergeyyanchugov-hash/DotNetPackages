package com.example.dotnetpackages.ui.detail

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.dotnetpackages.data.model.PackageDto
import com.example.dotnetpackages.ui.common.UiState
import com.example.dotnetpackages.ui.common.getPackageDrawableResource
import com.example.dotnetpackages.ui.localization.LocalAppStrings
import org.jetbrains.compose.resources.painterResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PackageDetailScreen(
    uiState: UiState<PackageDto>,
    onBackClick: () -> Unit,
    onHomeClick: () -> Unit,
    onDependencyClick: (String) -> Unit
) {
    val strings = LocalAppStrings.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(strings.packageDetailsTitle) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = strings.back
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onHomeClick) {
                        Icon(
                            imageVector = Icons.Default.Home,
                            contentDescription = strings.home
                        )
                    }
                }
            )
        }
    ) { padding ->
        when (uiState) {
            is UiState.Loading -> CircularProgressIndicator(Modifier.padding(padding))
            is UiState.Error -> Column(Modifier.padding(padding).padding(16.dp)) {
                Text("${strings.errorPrefix}: ${uiState.message}")
                Spacer(Modifier.height(16.dp))
                Button(onClick = onHomeClick) {
                    Text(strings.home)
                }
            }
            is UiState.Success -> {
                val pkg = uiState.data
                LazyColumn(contentPadding = padding, modifier = Modifier.fillMaxSize().padding(16.dp)) {
                    item {
                        val iconRes = getPackageDrawableResource(pkg.id)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (iconRes != null) {
                                Image(
                                    painter = painterResource(iconRes),
                                    contentDescription = null,
                                    modifier = Modifier.size(56.dp)
                                )
                                Spacer(Modifier.width(16.dp))
                            }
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

                    item { Text(strings.availableVersions, style = MaterialTheme.typography.titleLarge) }
                    items(pkg.versions) { version ->
                        Text(version.version, modifier = Modifier.padding(vertical = 4.dp))
                    }

                    item { HorizontalDivider(Modifier.padding(vertical = 16.dp)) }

                    item { Text(strings.dependencies, style = MaterialTheme.typography.titleLarge) }
                    items(pkg.dependencies) { depId ->
                        TextButton(onClick = { onDependencyClick(depId) }) {
                            Text(depId)
                        }
                    }

                    item {
                        Spacer(Modifier.height(24.dp))
                        Button(
                            onClick = onHomeClick,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(strings.returnToMain)
                        }
                    }
                }
            }
        }
    }
}

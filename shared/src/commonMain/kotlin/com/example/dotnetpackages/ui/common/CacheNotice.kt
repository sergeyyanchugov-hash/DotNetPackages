package com.example.dotnetpackages.ui.common

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dotnetpackages.shared.generated.resources.Res
import dotnetpackages.shared.generated.resources.cached_data
import dotnetpackages.shared.generated.resources.refresh
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun CacheNotice(onRefresh: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(stringResource(Res.string.cached_data), Modifier.weight(1f), color = MaterialTheme.colorScheme.primary)
        TextButton(onClick = onRefresh) { Text(stringResource(Res.string.refresh)) }
    }
}

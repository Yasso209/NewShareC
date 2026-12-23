package com.newsharec.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.newsharec.app.R

private data class ToolCard(val symbol: String, val titleRes: Int, val descriptionRes: Int)

@Composable
fun HomeScreen(modifier: Modifier = Modifier, onOpenShare: () -> Unit) {
    val tools = listOf(
        ToolCard("N", R.string.nfc, R.string.coming_soon),
        ToolCard("IR", R.string.infrared, R.string.coming_soon),
        ToolCard("B", R.string.bluetooth, R.string.coming_soon),
        ToolCard("W", R.string.wifi, R.string.coming_soon),
        ToolCard("QR", R.string.qr_barcode, R.string.coming_soon),
        ToolCard("▤", R.string.signal_library, R.string.coming_soon)
    )
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold)
            Text(stringResource(R.string.brand_tagline), color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.labelLarge, letterSpacing = 1.2.sp)
        }
        item {
            Text(stringResource(R.string.welcome_title), style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold)
            Text(stringResource(R.string.welcome_subtitle), color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium)
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                onClick = onOpenShare) {
                Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text("↗", fontSize = 28.sp, color = MaterialTheme.colorScheme.primary)
                    Text(stringResource(R.string.share_title), style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Text(stringResource(R.string.share_description), style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Button(onClick = onOpenShare) { Text(stringResource(R.string.start_sharing)) }
                }
            }
        }
        item {
            Text(stringResource(R.string.connectivity_tools), style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold)
        }
        items(tools.chunked(2)) { rowTools ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                rowTools.forEach { tool ->
                    Card(Modifier.weight(1f), colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                        Column(Modifier.fillMaxWidth().padding(15.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(tool.symbol, color = MaterialTheme.colorScheme.primary,
                                fontSize = 23.sp, fontWeight = FontWeight.Bold)
                            Text(stringResource(tool.titleRes), fontWeight = FontWeight.SemiBold,
                                style = MaterialTheme.typography.titleMedium)
                            Text(stringResource(tool.descriptionRes),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                if (rowTools.size == 1) Spacer(Modifier.weight(1f))
            }
        }
        item {
            Text(stringResource(R.string.version_label), color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelSmall)
        }
    }
}
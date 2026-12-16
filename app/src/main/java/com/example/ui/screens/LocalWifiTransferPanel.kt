package com.example.ui.screens

import android.content.Intent
import android.os.Environment
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material.icons.rounded.WifiTethering
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.network.LocalWifiHttpServer
import com.example.network.WifiTransferConfig
import com.example.network.WifiTransferEvent
import com.example.network.WifiTransferState
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class QuickShareFolder(
    val label: String,
    val path: String,
)

@Composable
fun LocalWifiTransferPanel(
    transferState: WifiTransferState,
    config: WifiTransferConfig,
    detectedLocalIp: String,
    currentBrowsedPath: String,
    onUpdateConfig: (port: Int?, rootPath: String?, readOnly: Boolean?, pinCode: String?) -> Unit,
    onStartServer: () -> Unit,
    onStopServer: () -> Unit,
    onRefreshIp: () -> Unit,
    onClearEvents: () -> Unit,
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    var portDraft by remember(config.port) { mutableStateOf(config.port.toString()) }
    var pinDraft by remember(config.pinCode) { mutableStateOf(config.pinCode) }

    val quickFolders = remember(currentBrowsedPath) {
        val extRoot = Environment.getExternalStorageDirectory()
        buildList {
            if (currentBrowsedPath.isNotBlank() && File(currentBrowsedPath).isDirectory) {
                val curName = File(currentBrowsedPath).name.ifBlank { "Bieżący folder" }
                add(QuickShareFolder("Bieżący ($curName)", currentBrowsedPath))
            }
            add(QuickShareFolder("Pamięć wewnętrzna", extRoot.absolutePath))
            val dl = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            if (dl.exists()) add(QuickShareFolder("Pobrane", dl.absolutePath))
            val dcim = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM)
            if (dcim.exists()) add(QuickShareFolder("DCIM", dcim.absolutePath))
            val docs = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS)
            if (docs.exists()) add(QuickShareFolder("Dokumenty", docs.absolutePath))
        }.distinctBy { it.path }
    }

    val effectiveRoot = config.rootPath.takeIf { it.isNotBlank() && File(it).isDirectory }
        ?: currentBrowsedPath.takeIf { it.isNotBlank() && File(it).isDirectory }
        ?: Environment.getExternalStorageDirectory().absolutePath

    val qrBitmap = remember(transferState.serverUrl) {
        if (transferState.isRunning && transferState.serverUrl.isNotBlank()) {
            LocalWifiHttpServer.generateQrCodeBitmap(transferState.serverUrl, sizePx = 512)
        } else {
            null
        }
    }

    LaunchedEffect(Unit) {
        onRefreshIp()
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 720.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (transferState.isRunning) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerLow
                    },
                ),
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (transferState.isRunning) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.secondaryContainer
                                    },
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WifiTethering,
                                contentDescription = "Transfer Wi-Fi",
                                tint = if (transferState.isRunning) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.onSecondaryContainer
                                },
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = if (transferState.isRunning) "Serwer Wi-Fi aktywny" else "Lokalny transfer Wi-Fi",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                if (transferState.isRunning) {
                                    Box(
                                        modifier = Modifier
                                            .size(9.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF16A34A)),
                                    )
                                }
                            }
                            Text(
                                text = if (transferState.isRunning) {
                                    "Otwórz poniższy adres w dowolnej przeglądarce w tej samej sieci Wi-Fi"
                                } else {
                                    if (detectedLocalIp.isNotBlank()) {
                                        "Gotowy pod $detectedLocalIp · Port ${config.port}"
                                    } else {
                                        "Połącz się z Wi-Fi, aby wysyłać i odbierać pliki przez przeglądarkę"
                                    }
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        IconButton(
                            onClick = onRefreshIp,
                            modifier = Modifier.testTag("wifi_transfer_refresh_ip"),
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Odśwież lokalny adres IP")
                        }
                    }

                    if (transferState.error != null) {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = transferState.error,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(10.dp),
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        if (transferState.isRunning) {
                            Button(
                                onClick = onStopServer,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.error,
                                    contentColor = MaterialTheme.colorScheme.onError,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("wifi_transfer_stop_button"),
                            ) {
                                Icon(Icons.Rounded.Stop, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Zatrzymaj serwer")
                            }
                        } else {
                            Button(
                                onClick = {
                                    val parsedPort = portDraft.toIntOrNull()?.coerceIn(1024, 65535) ?: config.port
                                    onUpdateConfig(parsedPort, effectiveRoot, config.readOnly, pinDraft.trim())
                                    onStartServer()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("wifi_transfer_start_button"),
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Uruchom transfer Wi-Fi")
                            }
                        }
                    }
                }
            }
        }

        if (transferState.isRunning && transferState.serverUrl.isNotBlank()) {
            item {
                OutlinedCard(
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                Icons.Rounded.QrCode2,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = "Zeskanuj lub wpisz w przeglądarce na PC / telefonie",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }

                        if (qrBitmap != null) {
                            Surface(
                                color = Color.White,
                                shape = RoundedCornerShape(16.dp),
                                tonalElevation = 2.dp,
                                shadowElevation = 2.dp,
                            ) {
                                Image(
                                    bitmap = qrBitmap,
                                    contentDescription = "Kod QR dla ${transferState.serverUrl}",
                                    modifier = Modifier
                                        .size(184.dp)
                                        .padding(10.dp),
                                )
                            }
                        }

                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = transferState.serverUrl,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            )
                        }

                        if (transferState.pinCode.isNotBlank()) {
                            Surface(
                                color = MaterialTheme.colorScheme.tertiaryContainer,
                                shape = RoundedCornerShape(10.dp),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        Icons.Rounded.Lock,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = "Ochrona kodem PIN: ${transferState.pinCode}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            FilledTonalButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString(transferState.serverUrl))
                                    onNotify("Skopiowano ${transferState.serverUrl}")
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("wifi_transfer_copy_url"),
                            ) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Kopiuj adres")
                            }
                            FilledTonalButton(
                                onClick = {
                                    runCatching {
                                        val shareText = buildString {
                                            append("Transfer Wi-Fi Folio: ${transferState.serverUrl}")
                                            if (transferState.pinCode.isNotBlank()) {
                                                append("\nPIN: ${transferState.pinCode}")
                                            }
                                        }
                                        val intent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, shareText)
                                        }
                                        context.startActivity(Intent.createChooser(intent, "Udostępnij link transferu Wi-Fi"))
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("wifi_transfer_share_url"),
                            ) {
                                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Udostępnij")
                            }
                        }

                        HorizontalDivider()

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                        ) {
                            TransferMetricPill(
                                icon = Icons.Rounded.Download,
                                label = "Pobrania",
                                value = "${transferState.totalDownloads}",
                            )
                            TransferMetricPill(
                                icon = Icons.Rounded.Upload,
                                label = "Wysłania",
                                value = "${transferState.totalUploads}",
                            )
                            TransferMetricPill(
                                icon = Icons.Rounded.WifiTethering,
                                label = "Aktywne",
                                value = "${transferState.activeRequests}",
                            )
                        }
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = "Konfiguracja transferu",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            Icons.Rounded.FolderOpen,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = "Udostępniony folder: $effectiveRoot",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(quickFolders, key = { it.path }) { folder ->
                            FilterChip(
                                selected = effectiveRoot == folder.path,
                                onClick = {
                                    onUpdateConfig(null, folder.path, null, null)
                                    if (transferState.isRunning) {
                                        onNotify("Uruchom ponownie serwer, aby zmienić folder")
                                    }
                                },
                                label = { Text(folder.label, maxLines = 1) },
                                modifier = Modifier.testTag("wifi_folder_chip_${folder.label.lowercase().replace(" ", "_")}"),
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedTextField(
                            value = portDraft,
                            onValueChange = { raw ->
                                val digits = raw.filter { it.isDigit() }.take(5)
                                portDraft = digits
                                digits.toIntOrNull()?.takeIf { it in 1024..65535 }?.let { valid ->
                                    onUpdateConfig(valid, null, null, null)
                                }
                            },
                            label = { Text("Port") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            enabled = !transferState.isRunning,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("wifi_transfer_port_input"),
                        )
                        OutlinedTextField(
                            value = pinDraft,
                            onValueChange = { raw ->
                                val cleaned = raw.filter { it.isLetterOrDigit() }.take(8)
                                pinDraft = cleaned
                                onUpdateConfig(null, null, null, cleaned)
                            },
                            label = { Text("Opcjonalny PIN") },
                            placeholder = { Text("Brak") },
                            singleLine = true,
                            enabled = !transferState.isRunning,
                            modifier = Modifier
                                .weight(1.2f)
                                .testTag("wifi_transfer_pin_input"),
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Tryb tylko do odczytu",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                            )
                            Text(
                                text = "Zezwalaj tylko na przeglądanie i pobieranie; wyłącz wysyłanie z przeglądarki",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(
                            checked = config.readOnly,
                            onCheckedChange = { checked ->
                                onUpdateConfig(null, null, checked, null)
                                if (transferState.isRunning) {
                                    onNotify("Uruchom ponownie serwer, aby zastosować zmianę trybu")
                                }
                            },
                            modifier = Modifier.testTag("wifi_transfer_readonly_switch"),
                        )
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Aktywność transferu na żywo (${transferState.recentEvents.size})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f),
                        )
                        if (transferState.recentEvents.isNotEmpty()) {
                            TextButton(
                                onClick = onClearEvents,
                                modifier = Modifier.testTag("wifi_transfer_clear_events"),
                            ) {
                                Text("Wyczyść")
                            }
                        }
                    }

                    if (transferState.recentEvents.isEmpty()) {
                        Text(
                            text = "Brak żądań klientów. Połączone przeglądarki, pobrania i wysłania pojawią się tutaj na żywo.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        transferState.recentEvents.take(15).forEach { evt ->
                            TransferEventRow(event = evt)
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun TransferMetricPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun TransferEventRow(event: WifiTransferEvent) {
    val timeText = remember(event.timestampMs) {
        SimpleDateFormat("HH:mm:ss", Locale.US).format(Date(event.timestampMs))
    }
    val badgeColor = when (event.action) {
        "UPLOAD" -> MaterialTheme.colorScheme.tertiaryContainer
        "DOWNLOAD" -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.secondaryContainer
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Surface(
            color = badgeColor,
            shape = RoundedCornerShape(6.dp),
        ) {
            Text(
                text = event.action,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = event.detail,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "${event.clientIp} · $timeText",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.FileChecksums
import com.example.data.FileInspectionDetails
import com.example.data.FileInspector
import com.example.model.FileItem
import com.example.model.formatFullTimestamp
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FileDetailsInspectorSheet(
    item: FileItem,
    onDismiss: () -> Unit,
    onCopiedFeedback: (String) -> Unit,
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()

    var details by remember(item.path) { mutableStateOf<FileInspectionDetails?>(null) }
    var checksums by remember(item.path) { mutableStateOf<FileChecksums?>(null) }
    var isHashing by remember(item.path) { mutableStateOf(false) }
    var hashProgress by remember(item.path) { mutableFloatStateOf(0f) }
    var hashError by remember(item.path) { mutableStateOf<String?>(null) }
    var hashJob by remember(item.path) { mutableStateOf<Job?>(null) }
    var expectedHash by remember(item.path) { mutableStateOf("") }

    LaunchedEffect(item.path) {
        details = FileInspector.inspect(context, item)
    }

    ModalBottomSheet(
        onDismissRequest = {
            hashJob?.cancel()
            onDismiss()
        },
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 6.dp)
                .testTag("file_details_inspector_sheet"),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                FileThumbnailBadge(item = item, size = 48.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = if (item.isDirectory) "Właściwości folderu" else "Właściwości: ${item.type.label}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            val info = details
            if (info == null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 28.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(30.dp))
                }
            } else {
                // Core Properties Card
                InspectorSectionCard(
                    icon = Icons.Rounded.Info,
                    title = "Informacje ogólne",
                ) {
                    val numberFmt = remember { NumberFormat.getIntegerInstance(Locale("pl", "PL")) }
                    InspectorPropertyRow("Typ", if (item.isDirectory) "Folder" else "${item.type.label} (${info.mimeType})")
                    InspectorPropertyRow(
                        label = "Rozmiar",
                        value = "${info.formattedSize} (${numberFmt.format(info.exactBytes)} B)",
                    )
                    if (item.isDirectory) {
                        InspectorPropertyRow(
                            label = "Zawartość",
                            value = "Pliki: ${info.folderFileCount} · Podfoldery: ${info.folderSubdirCount}",
                        )
                    }
                    InspectorPropertyRow("Ostatnia modyfikacja", formatFullTimestamp(item.lastModified))
                    InspectorPropertyRow("Dostęp", "${info.permissionsText}${if (info.isHidden) " · Ukryty" else ""}")
                    if (info.imageResolution != null) {
                        InspectorPropertyRow("Wymiary", info.imageResolution)
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Lokalizacja",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = info.displayPath,
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        IconButton(
                            onClick = {
                                clipboard.setText(AnnotatedString(info.displayPath))
                                onCopiedFeedback("Skopiowano ścieżkę do schowka")
                            },
                            modifier = Modifier.testTag("inspector_copy_path"),
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = "Kopiuj pełną ścieżkę", modifier = Modifier.size(18.dp))
                        }
                    }
                }

                // Photo EXIF Card
                if (info.exifMetadata.isNotEmpty()) {
                    InspectorSectionCard(
                        icon = Icons.Rounded.CameraAlt,
                        title = "Metadane EXIF zdjęcia",
                    ) {
                        info.exifMetadata.forEach { (k, v) ->
                            InspectorPropertyRow(k, v)
                        }
                    }
                }

                // Audio / Video Media Metadata Card
                if (info.mediaMetadata.isNotEmpty()) {
                    InspectorSectionCard(
                        icon = Icons.Rounded.Movie,
                        title = "Szczegóły multimediów",
                    ) {
                        info.mediaMetadata.forEach { (k, v) ->
                            InspectorPropertyRow(k, v)
                        }
                    }
                }

                // Checksums & Integrity Verification Card (Files only)
                if (!item.isDirectory) {
                    InspectorSectionCard(
                        icon = Icons.Rounded.Fingerprint,
                        title = "Sumy kontrolne i weryfikacja",
                    ) {
                        if (checksums == null && !isHashing) {
                            Text(
                                text = "Oblicz sumy MD5 i SHA-256, aby zweryfikować obrazy ISO, pliki APK, archiwa lub kopie zapasowe.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Button(
                                onClick = {
                                    hashError = null
                                    isHashing = true
                                    hashProgress = 0f
                                    hashJob = scope.launch {
                                        val result = FileInspector.computeChecksums(
                                            context = context,
                                            item = item,
                                            onProgress = { hashProgress = it },
                                        )
                                        isHashing = false
                                        result.onSuccess { checksums = it }
                                            .onFailure { hashError = it.message ?: "Nie udało się obliczyć sumy kontrolnej" }
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("inspector_compute_checksums"),
                            ) {
                                Icon(Icons.Rounded.Fingerprint, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Oblicz MD5 i SHA-256")
                            }
                        } else if (isHashing) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text("Obliczanie sum kontrolnych…", style = MaterialTheme.typography.labelMedium)
                                    Text("${(hashProgress * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                }
                                LinearProgressIndicator(
                                    progress = { hashProgress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp)),
                                )
                                OutlinedButton(
                                    onClick = {
                                        hashJob?.cancel()
                                        isHashing = false
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text("Anuluj")
                                }
                            }
                        }

                        hashError?.let { err ->
                            Text(
                                text = err,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                            )
                        }

                        checksums?.let { hashes ->
                            HashValueRow(
                                label = "MD5",
                                value = hashes.md5,
                                onCopy = {
                                    clipboard.setText(AnnotatedString(hashes.md5))
                                    onCopiedFeedback("Skopiowano sumę MD5")
                                },
                            )
                            HashValueRow(
                                label = "SHA-256",
                                value = hashes.sha256,
                                onCopy = {
                                    clipboard.setText(AnnotatedString(hashes.sha256))
                                    onCopiedFeedback("Skopiowano sumę SHA-256")
                                },
                            )

                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                            OutlinedTextField(
                                value = expectedHash,
                                onValueChange = { expectedHash = it },
                                singleLine = true,
                                label = { Text("Wklej oczekiwane MD5 lub SHA-256 do sprawdzenia") },
                                textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("inspector_verify_hash_input"),
                            )

                            val cleanedExpected = expectedHash.trim().lowercase(Locale.US)
                            if (cleanedExpected.isNotEmpty()) {
                                val matchedAlgo = when (cleanedExpected) {
                                    hashes.md5 -> "MD5"
                                    hashes.sha256 -> "SHA-256"
                                    else -> null
                                }
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = if (matchedAlgo != null) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.errorContainer
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Icon(
                                            imageVector = if (matchedAlgo != null) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                                            contentDescription = null,
                                            tint = if (matchedAlgo != null) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.error
                                            },
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Text(
                                            text = if (matchedAlgo != null) {
                                                "Zweryfikowano: dokładna zgodność $matchedAlgo"
                                            } else {
                                                "Niezgodność — nie pasuje do MD5 ani SHA-256"
                                            },
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (matchedAlgo != null) {
                                                MaterialTheme.colorScheme.onPrimaryContainer
                                            } else {
                                                MaterialTheme.colorScheme.onErrorContainer
                                            },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
private fun InspectorSectionCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    content: @Composable () -> Unit,
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            content()
        }
    }
}

@Composable
private fun InspectorPropertyRow(
    label: String,
    value: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(end = 12.dp),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f, fill = false),
        )
    }
}

@Composable
private fun HashValueRow(
    label: String,
    value: String,
    onCopy: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        IconButton(
            onClick = onCopy,
            modifier = Modifier.size(34.dp),
        ) {
            Icon(Icons.Rounded.ContentCopy, contentDescription = "Kopiuj $label", modifier = Modifier.size(16.dp))
        }
    }
}

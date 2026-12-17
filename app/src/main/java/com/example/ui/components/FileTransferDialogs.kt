package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.DriveFileMove
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.SyncAlt
import androidx.compose.material.icons.rounded.Usb
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ConflictResolution
import com.example.model.FileItem
import com.example.model.FileTransferOperation
import com.example.model.StorageDrive
import com.example.model.TransferConflict
import com.example.model.TransferProgressState
import com.example.model.formatFileSize
import com.example.model.formatTimestamp
import com.example.model.formatTransferSpeed
import com.example.ui.theme.FolderAmber

@Composable
fun DropActionDialog(
    items: List<FileItem>,
    targetFolderName: String,
    onMoveHere: () -> Unit,
    onCopyHere: () -> Unit,
    onCutHere: () -> Unit,
    onDismiss: () -> Unit,
) {
    FolioOperationDialog(
        onDismissRequest = onDismiss,
        title = "Upuść do: $targetFolderName",
        categoryLabel = "Transfer",
        subtitle = "Wybierz, jak umieścić zaznaczone elementy w tym folderze",
        icon = Icons.AutoMirrored.Rounded.DriveFileMove,
        accent = MaterialTheme.colorScheme.primary,
        footer = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    ) {
        FolioSelectionSummaryCard(
            items = items,
            accent = MaterialTheme.colorScheme.primary,
        )

        // Destination indicator pill
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = "Cel:",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = FolderAmber.copy(alpha = 0.16f),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Folder,
                        contentDescription = null,
                        tint = FolderAmber,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = targetFolderName,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            FolioOptionActionCard(
                icon = Icons.AutoMirrored.Rounded.DriveFileMove,
                title = "Przenieś do: $targetFolderName",
                subtitle = "Przenieś elementy bezpośrednio do tego folderu",
                accent = MaterialTheme.colorScheme.primary,
                emphasized = true,
                onClick = {
                    onDismiss()
                    onMoveHere()
                },
                modifier = Modifier.testTag("drop_action_move"),
            )
            FolioOptionActionCard(
                icon = Icons.Rounded.ContentCopy,
                title = "Kopiuj do: $targetFolderName",
                subtitle = "Zachowaj oryginały i utwórz kopie tutaj",
                accent = MaterialTheme.colorScheme.secondary,
                onClick = {
                    onDismiss()
                    onCopyHere()
                },
                modifier = Modifier.testTag("drop_action_copy"),
            )
            FolioOptionActionCard(
                icon = Icons.Rounded.ContentCut,
                title = "Wytnij do: $targetFolderName",
                subtitle = "Prześlij elementy i usuń je z miejsca źródłowego",
                accent = MaterialTheme.colorScheme.tertiary,
                onClick = {
                    onDismiss()
                    onCutHere()
                },
                modifier = Modifier.testTag("drop_action_cut"),
            )
        }
    }
}

@Composable
fun TransferToFolderDialog(
    itemsToTransfer: List<FileItem>,
    operation: FileTransferOperation,
    activeRootPath: String,
    rootLabel: String,
    drives: List<StorageDrive>,
    allFolders: List<FileItem>,
    onDismiss: () -> Unit,
    onStageToClipboard: () -> Unit,
    onSelectDestination: (folderPath: String, folderName: String) -> Unit,
) {
    var searchQuery by remember { mutableStateOf("") }

    val validFolders = remember(itemsToTransfer, allFolders, searchQuery) {
        val movingPaths = itemsToTransfer.map { it.path }.toSet()
        val trimmed = searchQuery.trim()
        allFolders.filter { folder ->
            folder.path !in movingPaths &&
                itemsToTransfer.none { src -> src.isDirectory && folder.path.startsWith("${src.path}/") } &&
                (trimmed.isEmpty() || folder.name.contains(trimmed, ignoreCase = true) || folder.relativePath.contains(trimmed, ignoreCase = true))
        }
    }
    val otherMountedDrives = remember(drives, activeRootPath, searchQuery) {
        val trimmed = searchQuery.trim()
        drives.filter { drive ->
            val dest = drive.rootPath ?: drive.safTreeUri?.let { tree ->
                runCatching {
                    val uri = android.net.Uri.parse(tree)
                    android.provider.DocumentsContract.buildDocumentUriUsingTree(
                        uri,
                        android.provider.DocumentsContract.getTreeDocumentId(uri),
                    ).toString()
                }.getOrNull()
            }
            drive.isMounted &&
                !dest.isNullOrBlank() &&
                dest != activeRootPath &&
                (trimmed.isEmpty() || drive.label.contains(trimmed, ignoreCase = true))
        }
    }

    val opIcon = when (operation) {
        FileTransferOperation.MOVE -> Icons.AutoMirrored.Rounded.DriveFileMove
        FileTransferOperation.COPY -> Icons.Rounded.ContentCopy
        FileTransferOperation.CUT -> Icons.Rounded.ContentCut
    }
    val opAccent = when (operation) {
        FileTransferOperation.MOVE -> MaterialTheme.colorScheme.primary
        FileTransferOperation.COPY -> MaterialTheme.colorScheme.secondary
        FileTransferOperation.CUT -> MaterialTheme.colorScheme.tertiary
    }

    FolioOperationDialog(
        onDismissRequest = onDismiss,
        title = "${operation.label} folderu docelowego",
        categoryLabel = "Transfer",
        subtitle = "Wybierz dysk lub folder poniżej",
        icon = opIcon,
        accent = opAccent,
        footer = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    ) {
        FolioSelectionSummaryCard(
            items = itemsToTransfer,
            accent = opAccent,
        )

        if (operation == FileTransferOperation.COPY || operation == FileTransferOperation.CUT) {
            FolioOptionActionCard(
                icon = opIcon,
                title = if (operation == FileTransferOperation.CUT) {
                    "Wytnij do schowka i przeglądaj"
                } else {
                    "Kopiuj do schowka i przeglądaj"
                },
                subtitle = "Przejdź do dowolnego folderu lub dysku USB, a potem dotknij Wklej",
                accent = opAccent,
                emphasized = true,
                onClick = {
                    onDismiss()
                    onStageToClipboard()
                },
            )
        }

        // Quick destination filter
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Wyczyść filtr",
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            },
            placeholder = { Text("Filtruj foldery lub dyski…", style = MaterialTheme.typography.bodySmall) },
            modifier = Modifier.fillMaxWidth(),
        )

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 260.dp)
                    .padding(vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                if (searchQuery.isBlank() || rootLabel.contains(searchQuery.trim(), ignoreCase = true) || otherMountedDrives.isNotEmpty()) {
                    item(key = "section_drives") {
                        FolioSectionLabel(
                            text = "Katalogi główne pamięci",
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        )
                    }
                }
                if (searchQuery.isBlank() || rootLabel.contains(searchQuery.trim(), ignoreCase = true)) {
                    item(key = "transfer_root") {
                        DestinationRow(
                            icon = Icons.Rounded.Storage,
                            iconTint = MaterialTheme.colorScheme.primary,
                            title = rootLabel,
                            subtitle = "Katalog główny bieżącego dysku",
                            onClick = {
                                onSelectDestination(activeRootPath, rootLabel)
                                onDismiss()
                            },
                        )
                    }
                }
                items(otherMountedDrives, key = { "drive_${it.id}" }) { drive ->
                    DestinationRow(
                        icon = if (drive.isRemovable) Icons.Rounded.Usb else Icons.Rounded.Storage,
                        iconTint = MaterialTheme.colorScheme.tertiary,
                        title = drive.label,
                        subtitle = if (drive.isRemovable) "Podłączony dysk USB" else "Pamięć wewnętrzna",
                        onClick = {
                            val dest = drive.rootPath ?: drive.safTreeUri?.let { tree ->
                                val uri = android.net.Uri.parse(tree)
                                android.provider.DocumentsContract.buildDocumentUriUsingTree(
                                    uri,
                                    android.provider.DocumentsContract.getTreeDocumentId(uri),
                                ).toString()
                            }
                            if (!dest.isNullOrBlank()) {
                                onSelectDestination(dest, drive.label)
                                onDismiss()
                            }
                        },
                    )
                }

                if (validFolders.isNotEmpty()) {
                    item(key = "section_folders") {
                        FolioSectionLabel(
                            text = "Foldery (${validFolders.size})",
                            modifier = Modifier.padding(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 6.dp),
                        )
                    }
                    items(validFolders, key = { it.path }) { folder ->
                        DestinationRow(
                            icon = Icons.Rounded.Folder,
                            iconTint = FolderAmber,
                            title = folder.name,
                            subtitle = folder.relativePath.ifBlank { rootLabel },
                            onClick = {
                                onSelectDestination(folder.path, folder.name)
                                onDismiss()
                            },
                        )
                    }
                } else if (searchQuery.isNotBlank() && otherMountedDrives.isEmpty()) {
                    item(key = "no_matches") {
                        Text(
                            text = "Brak pasujących miejsc docelowych dla „$searchQuery”",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 18.dp),
                        )
                    }
                }
            }
        }
    }
}
@Composable
private fun DestinationRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 50.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(iconTint.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(18.dp),
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(1.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
            modifier = Modifier.size(18.dp),
        )
    }
}

@Composable
fun TransferProgressDialog(
    progress: TransferProgressState,
    onCancel: () -> Unit,
    canRunInBackground: Boolean = false,
    onRunInBackground: (() -> Unit)? = null,
) {
    val percent = (progress.progressFraction * 100f).toInt().coerceIn(0, 100)
    val accent = MaterialTheme.colorScheme.primary

    FolioOperationDialog(
        onDismissRequest = {},
        title = "${progress.operationLabel}: ${progress.destinationName}",
        categoryLabel = "Transfer w toku",
        icon = Icons.Rounded.SyncAlt,
        accent = accent,
        dismissible = false,
        headerTrailing = {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = accent.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.3f)),
            ) {
                Text(
                    text = if (progress.isPreparing) "…" else "$percent%",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = accent,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                )
            }
        },
        modifier = Modifier.testTag("transfer_progress_dialog"),
        footer = {
            if (canRunInBackground && onRunInBackground != null) {
                FilledTonalButton(
                    onClick = onRunInBackground,
                    modifier = Modifier.testTag("background_transfer_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Layers,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "W tle",
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
            OutlinedButton(
                onClick = onCancel,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f)),
                modifier = Modifier.testTag("cancel_transfer_button"),
            ) {
                Text(
                    text = stringResource(R.string.action_cancel),
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        },
    ) {
        // Active file card
        FolioDialogSectionCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(accent.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Description,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (progress.isPreparing) "Przygotowywanie transferu…" else "Przetwarzanie elementu",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = progress.currentFileName,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            if (progress.isPreparing) {
                LinearProgressIndicator(
                    strokeCap = StrokeCap.Round,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp)),
                )
            } else {
                LinearProgressIndicator(
                    progress = { progress.progressFraction },
                    strokeCap = StrokeCap.Round,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp)),
                )
            }
        }

        // Live Transfer Stats row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            TransferStatTile(
                label = if (progress.totalBytes > 0L) "PRZESŁANE DANE" else "ELEMENTY",
                value = if (progress.totalBytes > 0L) {
                    "${formatFileSize(progress.bytesTransferred)} / ${formatFileSize(progress.totalBytes)}"
                } else {
                    "${progress.completedFiles.coerceAtMost(progress.totalFiles)} / ${progress.totalFiles}"
                },
                subValue = if (progress.totalBytes > 0L && progress.totalFiles > 0) {
                    "Element ${progress.completedFiles.coerceAtMost(progress.totalFiles)} z ${progress.totalFiles}"
                } else {
                    null
                },
                accent = accent,
                modifier = Modifier.weight(1.25f),
            )
            TransferStatTile(
                label = "PRĘDKOŚĆ",
                value = if (progress.speedBytesPerSec > 0L) {
                    formatTransferSpeed(progress.speedBytesPerSec)
                } else {
                    "Startowanie…"
                },
                subValue = if (progress.speedBytesPerSec > 0L) "Bieżący transfer" else "Pomiar",
                accent = MaterialTheme.colorScheme.tertiary,
                icon = Icons.Rounded.Speed,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
fun BackgroundTransferPill(
    progress: TransferProgressState,
    onExpand: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val percent = (progress.progressFraction * 100f).toInt().coerceIn(0, 100)
    val accent = MaterialTheme.colorScheme.primary
    val detailLine = buildString {
        if (progress.totalBytes > 0L) {
            append("${formatFileSize(progress.bytesTransferred)} / ${formatFileSize(progress.totalBytes)}")
        } else if (progress.totalFiles > 0) {
            append("Elementy: ${progress.completedFiles.coerceAtMost(progress.totalFiles)} / ${progress.totalFiles}")
        }
        if (progress.speedBytesPerSec > 0L) {
            if (isNotEmpty()) append(" · ")
            append(formatTransferSpeed(progress.speedBytesPerSec))
        }
        if (isEmpty()) {
            append(progress.currentFileName)
        }
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.25.dp, accent.copy(alpha = 0.55f)),
        tonalElevation = 6.dp,
        shadowElevation = 8.dp,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onExpand)
            .testTag("background_transfer_pill"),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(accent.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SyncAlt,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = "${progress.operationLabel}: ${progress.destinationName}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        Text(
                            text = if (progress.isPreparing) "…" else "$percent%",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = accent,
                        )
                    }
                    Text(
                        text = detailLine,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                IconButton(
                    onClick = onCancel,
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("background_transfer_cancel_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Anuluj transfer w tle",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            if (progress.isPreparing) {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp),
                )
            } else {
                LinearProgressIndicator(
                    progress = { progress.progressFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp),
                )
            }
        }
    }
}

@Composable
private fun TransferStatTile(
    label: String,
    value: String,
    subValue: String?,
    accent: Color,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = accent.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.22f)),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(13.dp),
                    )
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = accent,
                    maxLines = 1,
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!subValue.isNullOrBlank()) {
                Text(
                    text = subValue,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun FileConflictDialog(
    conflict: TransferConflict,
    onResolve: (ConflictResolution) -> Unit,
    onCancelTransfer: () -> Unit,
) {
    val accent = MaterialTheme.colorScheme.tertiary
    val hasBothTimestamps = conflict.sourceLastModified > 0L && conflict.destLastModified > 0L
    val sourceIsNewer = hasBothTimestamps && conflict.sourceLastModified > conflict.destLastModified
    val destIsNewer = hasBothTimestamps && conflict.destLastModified > conflict.sourceLastModified

    FolioOperationDialog(
        onDismissRequest = {},
        title = stringResource(R.string.conflict_dialog_title),
        categoryLabel = "Konflikt",
        subtitle = "Plik „${conflict.fileName}” już tu istnieje",
        icon = Icons.Rounded.WarningAmber,
        accent = accent,
        dismissible = false,
        modifier = Modifier.testTag("file_conflict_dialog"),
        footer = {
            TextButton(
                onClick = onCancelTransfer,
                modifier = Modifier.testTag("conflict_cancel_transfer"),
            ) {
                Text(
                    text = "Anuluj transfer",
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        },
    ) {
        // Side-by-side comparison cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            ConflictFileVersionCard(
                label = "Nowy",
                badge = if (sourceIsNewer) "Nowszy" else null,
                sizeText = formatFileSize(conflict.sourceSizeBytes),
                timeText = formatTimestamp(conflict.sourceLastModified),
                accent = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f),
            )
            ConflictFileVersionCard(
                label = "Istniejący",
                badge = if (destIsNewer) "Nowszy" else null,
                sizeText = formatFileSize(conflict.destSizeBytes),
                timeText = formatTimestamp(conflict.destLastModified),
                accent = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.weight(1f),
            )
        }

        // Replace options
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            FolioSectionLabel("Nadpisz w miejscu docelowym")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = { onResolve(ConflictResolution.REPLACE) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("conflict_replace_button"),
                ) {
                    Text(stringResource(R.string.action_replace), maxLines = 1)
                }
                FilledTonalButton(
                    onClick = { onResolve(ConflictResolution.REPLACE_ALL) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("conflict_replace_all_button"),
                ) {
                    Text(stringResource(R.string.action_replace_all), maxLines = 1)
                }
            }
        }

        // Skip options
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            FolioSectionLabel("Zachowaj istniejący")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = { onResolve(ConflictResolution.SKIP) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("conflict_skip_button"),
                ) {
                    Text(stringResource(R.string.action_skip), maxLines = 1)
                }
                OutlinedButton(
                    onClick = { onResolve(ConflictResolution.SKIP_ALL) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("conflict_skip_all_button"),
                ) {
                    Text(stringResource(R.string.action_skip_all), maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun ConflictFileVersionCard(
    label: String,
    badge: String?,
    sizeText: String,
    timeText: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = accent.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.25f)),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = label.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = accent,
                )
                if (badge != null) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = accent.copy(alpha = 0.18f),
                    ) {
                        Text(
                            text = badge,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = accent,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                        )
                    }
                }
            }
            Text(
                text = sizeText,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
            Text(
                text = timeText,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

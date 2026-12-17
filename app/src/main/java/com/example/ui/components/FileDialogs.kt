package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DriveFileRenameOutline
import androidx.compose.material.icons.rounded.FolderZip
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.NoteAdd
import androidx.compose.material.icons.rounded.RestoreFromTrash
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Usb
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ArchiveCompressionLevel
import com.example.model.ArchiveFormat
import com.example.model.FileItem
import com.example.model.StorageDrive
import com.example.model.formatFileSize
import com.example.ui.theme.FolderAmber

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreateFolderDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    val quickNames = remember { listOf("Dokumenty", "Projekty", "Zdjęcia", "Kopie zapasowe") }

    FolioOperationDialog(
        onDismissRequest = onDismiss,
        title = stringResource(R.string.action_new_folder),
        categoryLabel = "Pliki",
        subtitle = "Utwórz nowy folder w bieżącym katalogu",
        icon = Icons.Rounded.CreateNewFolder,
        accent = FolderAmber,
        footer = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onConfirm(name.trim())
                        onDismiss()
                    }
                },
                enabled = name.isNotBlank(),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.testTag("confirm_create_folder"),
            ) {
                Text(stringResource(R.string.action_create))
            }
        },
    ) {
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            label = { Text("Nazwa folderu") },
            placeholder = { Text("np. Materiały dla klienta") },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("folder_name_input"),
        )

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            FolioSectionLabel("Szybkie propozycje")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                quickNames.forEach { suggestion ->
                    SuggestionChip(
                        onClick = { name = suggestion },
                        label = { Text(suggestion, style = MaterialTheme.typography.labelMedium) },
                        shape = RoundedCornerShape(10.dp),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreateTextFileDialog(
    onDismiss: () -> Unit,
    onConfirm: (fileName: String, initialContent: String) -> Unit,
) {
    var baseName by remember { mutableStateOf("") }
    var selectedExt by remember { mutableStateOf("md") }
    var content by remember { mutableStateOf("") }
    val extensions = remember {
        listOf(
            "md" to "Notatka Markdown",
            "txt" to "Zwykły tekst",
            "json" to "Dane JSON",
            "csv" to "Tabela arkusza",
        )
    }
    val selectedHint = extensions.firstOrNull { it.first == selectedExt }?.second ?: "Plik tekstowy"
    val previewName = remember(baseName, selectedExt) {
        val trimmed = baseName.trim()
        when {
            trimmed.isEmpty() -> "Bez_nazwy.$selectedExt"
            trimmed.contains('.') -> trimmed
            else -> "$trimmed.$selectedExt"
        }
    }

    FolioOperationDialog(
        onDismissRequest = onDismiss,
        title = stringResource(R.string.action_new_file),
        categoryLabel = "Pliki",
        subtitle = "Plik wynikowy: $previewName",
        icon = Icons.Rounded.NoteAdd,
        accent = MaterialTheme.colorScheme.primary,
        footer = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
            Button(
                onClick = {
                    val trimmed = baseName.trim()
                    if (trimmed.isNotBlank()) {
                        val finalName = if (trimmed.contains('.')) trimmed else "$trimmed.$selectedExt"
                        val body = content.ifBlank {
                            when (selectedExt) {
                                "md" -> "# $trimmed\n\nZacznij pisać notatki tutaj.\n"
                                "json" -> "{\n  \"name\": \"$trimmed\",\n  \"created\": true\n}\n"
                                "csv" -> "Element,Kategoria,Wartość\nPrzykład,Ogólne,100\n"
                                else -> ""
                            }
                        }
                        onConfirm(finalName, body)
                        onDismiss()
                    }
                },
                enabled = baseName.isNotBlank(),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.testTag("confirm_create_file"),
            ) {
                Text(stringResource(R.string.action_create))
            }
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedTextField(
                value = baseName,
                onValueChange = { baseName = it },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                label = { Text("Nazwa pliku") },
                placeholder = { Text("Notatki_projektu") },
                suffix = {
                    Text(
                        text = ".$selectedExt",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("file_name_input"),
            )

            FolioDialogSectionCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    FolioSectionLabel("Format pliku")
                    Text(
                        text = selectedHint,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium,
                    )
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    extensions.forEach { (ext, _) ->
                        FilterChip(
                            selected = selectedExt == ext,
                            onClick = { selectedExt = ext },
                            label = { Text(".$ext", style = MaterialTheme.typography.labelMedium) },
                        )
                    }
                }
            }

            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                minLines = 3,
                maxLines = 5,
                shape = RoundedCornerShape(14.dp),
                label = { Text("Treść początkowa (opcjonalnie)") },
                placeholder = { Text("Zostaw puste, aby wygenerować szablon startowy") },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
fun RenameItemDialog(
    item: FileItem,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    var name by remember(item.path) { mutableStateOf(item.name) }
    val originalExt = remember(item.name, item.isDirectory) {
        if (!item.isDirectory && item.name.contains('.')) item.name.substringAfterLast('.') else ""
    }
    val newExt = remember(name, item.isDirectory) {
        val trimmed = name.trim()
        if (!item.isDirectory && trimmed.contains('.')) trimmed.substringAfterLast('.') else ""
    }
    val extensionChanged = !item.isDirectory && originalExt.isNotEmpty() && !originalExt.equals(newExt, ignoreCase = true)

    FolioOperationDialog(
        onDismissRequest = onDismiss,
        title = stringResource(R.string.action_rename),
        categoryLabel = if (item.isDirectory) "Folder" else "Plik",
        subtitle = "Zmień nazwę elementu w pamięci",
        icon = Icons.Rounded.DriveFileRenameOutline,
        accent = MaterialTheme.colorScheme.primary,
        footer = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
            Button(
                onClick = {
                    if (name.isNotBlank() && name.trim() != item.name) {
                        onConfirm(name.trim())
                        onDismiss()
                    }
                },
                enabled = name.isNotBlank() && name.trim() != item.name,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.testTag("confirm_rename"),
            ) {
                Text(stringResource(R.string.action_save))
            }
        },
    ) {
        FolioSelectionSummaryCard(
            items = listOf(item),
            accent = if (item.isDirectory) FolderAmber else MaterialTheme.colorScheme.primary,
        )

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            label = { Text("Nowa nazwa") },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("rename_input"),
        )

        if (extensionChanged) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = "Zmiana rozszerzenia .$originalExt może uniemożliwić aplikacjom otwarcie tego pliku.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
    }
}
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CompressArchiveDialog(
    itemsToPack: List<FileItem>,
    onDismiss: () -> Unit,
    onConfirm: (archiveBaseName: String, format: ArchiveFormat, level: ArchiveCompressionLevel) -> Unit,
) {
    val defaultName = remember(itemsToPack) {
        if (itemsToPack.size == 1) {
            itemsToPack.first().name.substringBeforeLast('.').ifBlank { itemsToPack.first().name }
        } else {
            "Archiwum_${itemsToPack.size}_el"
        }
    }
    var archiveName by remember(defaultName) { mutableStateOf(defaultName) }
    var selectedFormat by remember { mutableStateOf(ArchiveFormat.ZIP) }
    var selectedLevel by remember { mutableStateOf(ArchiveCompressionLevel.NORMAL) }
    val accent = MaterialTheme.colorScheme.secondary

    FolioOperationDialog(
        onDismissRequest = onDismiss,
        title = stringResource(R.string.archive_compress_title),
        categoryLabel = "Archiwum",
        subtitle = "Plik wynikowy: ${archiveName.trim().ifBlank { defaultName }}.${selectedFormat.extension}",
        icon = Icons.Rounded.FolderZip,
        accent = accent,
        modifier = Modifier.testTag("compress_archive_dialog"),
        footer = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
            Button(
                onClick = {
                    if (archiveName.isNotBlank()) {
                        onConfirm(archiveName.trim(), selectedFormat, selectedLevel)
                        onDismiss()
                    }
                },
                enabled = archiveName.isNotBlank(),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.testTag("confirm_compress_archive"),
            ) {
                Icon(Icons.Rounded.FolderZip, contentDescription = null, modifier = Modifier.size(17.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Spakuj archiwum")
            }
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            FolioSelectionSummaryCard(
                items = itemsToPack,
                accent = accent,
            )

            OutlinedTextField(
                value = archiveName,
                onValueChange = { archiveName = it },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                label = { Text("Nazwa archiwum") },
                suffix = {
                    Text(
                        text = ".${selectedFormat.extension}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = accent,
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("compress_archive_name_input"),
            )

            // Format selector cards
            FolioDialogSectionCard {
                FolioSectionLabel("Format archiwum")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ArchiveFormat.entries.forEach { format ->
                        val isSelected = selectedFormat == format
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) {
                                accent.copy(alpha = 0.14f)
                            } else {
                                MaterialTheme.colorScheme.surface
                            },
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) accent else MaterialTheme.colorScheme.outlineVariant,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { selectedFormat = format }
                                .testTag("compress_format_${format.extension}"),
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = format.label,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) accent else MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = if (format == ArchiveFormat.ZIP) "Uniwersalny i szybki" else "Mniejszy rozmiar",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }

            // Compression level chips
            FolioDialogSectionCard {
                FolioSectionLabel("Poziom kompresji")
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    ArchiveCompressionLevel.entries.forEach { level ->
                        FilterChip(
                            selected = selectedLevel == level,
                            onClick = { selectedLevel = level },
                            label = { Text(level.label, style = MaterialTheme.typography.labelSmall) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DeleteConfirmationDialog(
    items: List<FileItem>,
    recycleBinEnabled: Boolean,
    initialForcePermanent: Boolean = false,
    onConfirm: (permanent: Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    val allSaf = items.all { it.isSafUri }
    val mustBePermanent = initialForcePermanent || !recycleBinEnabled || allSaf
    var deletePermanently by remember(items, recycleBinEnabled, initialForcePermanent) {
        mutableStateOf(mustBePermanent)
    }
    val accent = if (deletePermanently) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.tertiary

    FolioOperationDialog(
        onDismissRequest = onDismiss,
        title = if (deletePermanently) "Usunąć trwale?" else "Przenieść do Kosza?",
        categoryLabel = if (deletePermanently) "Trwałe usuwanie" else "Kosz",
        subtitle = if (deletePermanently) {
            "Tej operacji nie można cofnąć"
        } else {
            "Możesz przywrócić w dowolnym momencie przez 30 dni"
        },
        icon = if (deletePermanently) Icons.Rounded.DeleteForever else Icons.Rounded.DeleteOutline,
        accent = accent,
        modifier = Modifier.testTag("delete_confirmation_dialog"),
        footer = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("cancel_delete_button"),
            ) {
                Text(stringResource(R.string.action_cancel))
            }
            Button(
                onClick = {
                    onConfirm(deletePermanently)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (deletePermanently) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.primary
                    },
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.testTag("confirm_delete_button"),
            ) {
                Icon(
                    imageVector = if (deletePermanently) Icons.Rounded.DeleteForever else Icons.Rounded.DeleteOutline,
                    contentDescription = null,
                    modifier = Modifier.size(17.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(
                        if (deletePermanently) R.string.action_delete_permanently else R.string.action_move_to_recycle_bin,
                    ),
                )
            }
        },
    ) {
        FolioSelectionSummaryCard(
            items = items,
            accent = accent,
        )

        // Status info banner
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = accent.copy(alpha = 0.09f),
            border = BorderStroke(1.dp, accent.copy(alpha = 0.25f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = if (deletePermanently) Icons.Rounded.WarningAmber else Icons.Rounded.RestoreFromTrash,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = when {
                        allSaf && recycleBinEnabled ->
                            "Elementy na dysku USB są usuwane bezpośrednio z pominięciem lokalnego Kosza."
                        deletePermanently ->
                            "Zaznaczone elementy zostaną od razu usunięte z pamięci i nie będzie można ich przywrócić."
                        else ->
                            "Elementy pozostaną w Koszu przez 30 dni, więc możesz je w każdej chwili przywrócić."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }

        if (!mustBePermanent) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (deletePermanently) {
                    MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f)
                } else {
                    MaterialTheme.colorScheme.surfaceContainerLow
                },
                border = BorderStroke(
                    1.dp,
                    if (deletePermanently) {
                        MaterialTheme.colorScheme.error.copy(alpha = 0.45f)
                    } else {
                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
                    },
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { deletePermanently = !deletePermanently }
                    .testTag("delete_permanently_checkbox_row"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(
                        checked = deletePermanently,
                        onCheckedChange = { deletePermanently = it },
                        modifier = Modifier.testTag("delete_permanently_checkbox"),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.action_delete_permanently),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = if (deletePermanently) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                        )
                        Text(
                            text = "Pomiń Kosz i usuń natychmiast",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FormatUsbDriveDialog(
    drive: StorageDrive,
    onQuickFormat: () -> Unit,
    onOpenSystemFormat: () -> Unit,
    onDismiss: () -> Unit,
) {
    var confirmQuickErase by remember(drive.id) { mutableStateOf(false) }
    val accent = MaterialTheme.colorScheme.error

    FolioOperationDialog(
        onDismissRequest = onDismiss,
        title = if (confirmQuickErase) "Wyczyścić „${drive.label}”?" else "Formatuj ${drive.label}",
        categoryLabel = "Ostrzeżenie pamięci",
        subtitle = if (confirmQuickErase) {
            "Wszystkie pliki i foldery na tym dysku zostaną utracone"
        } else {
            "Wybierz metodę formatowania tego dysku USB"
        },
        icon = Icons.Rounded.WarningAmber,
        accent = accent,
        footer = {
            TextButton(
                onClick = {
                    if (confirmQuickErase) confirmQuickErase = false else onDismiss()
                },
            ) {
                Text(if (confirmQuickErase) "Wstecz" else stringResource(R.string.action_cancel))
            }
            if (confirmQuickErase) {
                Button(
                    onClick = {
                        onDismiss()
                        onQuickFormat()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.testTag("usb_confirm_quick_format"),
                ) {
                    Icon(Icons.Rounded.DeleteForever, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Usuń wszystkie pliki")
                }
            }
        },
    ) {
        // Drive badge summary
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.tertiary.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Usb,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = drive.label,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = if (drive.totalBytes > 0L) {
                            "Zajęte ${formatFileSize(drive.usedBytes)} z ${formatFileSize(drive.totalBytes)}"
                        } else {
                            drive.stateLabel
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        if (confirmQuickErase) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = accent.copy(alpha = 0.10f),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "Spowoduje to trwałe usunięcie każdego pliku i folderu na „${drive.label}”. Tej operacji nie można cofnąć.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(12.dp),
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FolioOptionActionCard(
                    icon = Icons.Rounded.Settings,
                    title = stringResource(R.string.action_system_format),
                    subtitle = "Otwórz ustawienia pamięci Android dla pełnego formatowania FAT32 / exFAT",
                    accent = MaterialTheme.colorScheme.primary,
                    emphasized = true,
                    onClick = {
                        onDismiss()
                        onOpenSystemFormat()
                    },
                    modifier = Modifier.testTag("usb_system_format_button"),
                )

                if (drive.isMounted && drive.isDirectlyAccessible) {
                    FolioOptionActionCard(
                        icon = Icons.Rounded.DeleteForever,
                        title = stringResource(R.string.action_quick_format),
                        subtitle = "Usuń bezpośrednio wszystkie pliki i foldery bez odmontowywania",
                        accent = accent,
                        onClick = { confirmQuickErase = true },
                        modifier = Modifier.testTag("usb_quick_format_button"),
                    )
                }
            }
        }
    }
}

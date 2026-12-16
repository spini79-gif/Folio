package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FileCopy
import androidx.compose.material.icons.rounded.FolderOff
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SdStorage
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Usb
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.StorageCleanerProgress
import com.example.data.StorageCleanerReport
import com.example.model.FileItem
import com.example.model.StorageDrive
import com.example.model.formatFileSize
import com.example.model.formatTimestamp
import com.example.ui.components.FileThumbnailBadge

private enum class CleanerSection(val label: String) {
    DUPLICATES("Duplikaty"),
    LARGE_FILES("Duże pliki"),
    EMPTY_FOLDERS("Puste foldery"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StorageCleanerScreen(
    drives: List<StorageDrive>,
    isScanning: Boolean,
    progress: StorageCleanerProgress?,
    report: StorageCleanerReport?,
    recycleBinEnabled: Boolean,
    onStartScan: (StorageDrive) -> Unit,
    onCancelScan: () -> Unit,
    onOpenItem: (FileItem) -> Unit,
    onRequestDelete: (List<FileItem>) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onClose)

    val scannableDrives = remember(drives) {
        drives.filter { it.isMounted && !it.rootPath.isNullOrBlank() }
    }
    var selectedDriveId by remember(scannableDrives) {
        mutableStateOf(
            report?.let { rep -> scannableDrives.firstOrNull { it.rootPath == rep.rootPath }?.id }
                ?: scannableDrives.firstOrNull()?.id
                ?: "internal_primary"
        )
    }
    val selectedDrive = scannableDrives.firstOrNull { it.id == selectedDriveId } ?: scannableDrives.firstOrNull()
    var activeSection by remember { mutableStateOf(CleanerSection.DUPLICATES) }
    var selectedPaths by remember(report?.scannedAtMillis, activeSection) { mutableStateOf<Set<String>>(emptySet()) }

    LaunchedEffect(selectedDrive?.id) {
        if (report == null && !isScanning && selectedDrive != null) {
            onStartScan(selectedDrive)
        }
    }

    val allCandidateItems = remember(report) {
        if (report == null) {
            emptyMap()
        } else {
            buildMap<String, FileItem> {
                report.duplicateGroups.forEach { g -> g.files.forEach { put(it.path, it) } }
                report.largeFiles.forEach { put(it.path, it) }
                report.emptyFolders.forEach { put(it.path, it) }
            }
        }
    }
    val selectedItems = remember(selectedPaths, allCandidateItems) {
        selectedPaths.mapNotNull { allCandidateItems[it] }
    }
    val selectedTotalBytes = remember(selectedItems) {
        selectedItems.sumOf { it.sizeBytes }
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("storage_cleaner_screen"),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
                navigationIcon = {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("cleaner_back_button"),
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Zamknij czyszczenie pamięci")
                    }
                },
                title = {
                    Column {
                        Text("Czyszczenie pamięci", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = when {
                                isScanning -> progress?.phase ?: "Skanowanie…"
                                report != null -> "Przeskanowano plików: ${report.scannedFilesCount} w ${report.rootLabel}"
                                else -> "Znajdź duplikaty, duże pliki i puste foldery"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                },
                actions = {
                    if (isScanning) {
                        IconButton(
                            onClick = onCancelScan,
                            modifier = Modifier.testTag("cleaner_cancel_scan_button"),
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Anuluj skanowanie")
                        }
                    } else if (selectedDrive != null) {
                        IconButton(
                            onClick = { onStartScan(selectedDrive) },
                            modifier = Modifier.testTag("cleaner_rescan_button"),
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Skanuj ponownie")
                        }
                    }
                },
            )
        },
        bottomBar = {
            if (selectedItems.isNotEmpty()) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    tonalElevation = 4.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Zaznaczono: ${selectedItems.size}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = if (selectedTotalBytes > 0L) {
                                    "Odzyskasz ${formatFileSize(selectedTotalBytes)} · ${if (recycleBinEnabled) "Kosz" else "Trwale"}"
                                } else {
                                    if (recycleBinEnabled) "Przenieś do Kosza" else "Usuń trwale"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        OutlinedButton(onClick = { selectedPaths = emptySet() }) {
                            Text("Wyczyść")
                        }
                        Button(
                            onClick = {
                                val batch = selectedItems.toList()
                                selectedPaths = emptySet()
                                onRequestDelete(batch)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier.testTag("cleaner_delete_selected_button"),
                        ) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Wyczyść")
                        }
                    }
                }
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            if (scannableDrives.size > 1) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    items(scannableDrives, key = { it.id }) { drive ->
                        FilterChip(
                            selected = drive.id == selectedDrive?.id,
                            onClick = {
                                selectedDriveId = drive.id
                                onStartScan(drive)
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = if (drive.isRemovable) Icons.Rounded.Usb else Icons.Rounded.Storage,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                            },
                            label = { Text(drive.label) },
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                CleanerSection.entries.forEach { section ->
                    val selected = activeSection == section
                    val count = when (section) {
                        CleanerSection.DUPLICATES -> report?.duplicateGroups?.size ?: 0
                        CleanerSection.LARGE_FILES -> report?.largeFiles?.size ?: 0
                        CleanerSection.EMPTY_FOLDERS -> report?.emptyFolders?.size ?: 0
                    }
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.dp,
                            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .clip(MaterialTheme.shapes.small)
                            .clickable { activeSection = section }
                            .testTag("cleaner_tab_${section.name.lowercase()}"),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 6.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = section.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "$count",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                            )
                        }
                    }
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            if (isScanning) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(22.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoFixHigh,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(36.dp),
                            )
                            Text(
                                text = progress?.phase ?: "Skanowanie pamięci…",
                                style = MaterialTheme.typography.titleMedium,
                                textAlign = TextAlign.Center,
                            )
                            LinearProgressIndicator(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                            )
                            if (!progress?.currentPath.isNullOrBlank()) {
                                Text(
                                    text = progress?.currentPath.orEmpty(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            OutlinedButton(onClick = onCancelScan) {
                                Text("Anuluj skanowanie")
                            }
                        }
                    }
                }
            } else if (report == null) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(28.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoFixHigh,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(48.dp),
                        )
                        Text("Gotowy do skanowania", style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = "Wykryj duplikaty plików po sumie kontrolnej, znajdź duże pliki zajmujące miejsce i usuń puste foldery.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                        if (selectedDrive != null) {
                            Button(onClick = { onStartScan(selectedDrive) }) {
                                Text("Skanuj ${selectedDrive.label}")
                            }
                        }
                    }
                }
            } else {
                when (activeSection) {
                    CleanerSection.DUPLICATES -> {
                        if (report.duplicateGroups.isEmpty()) {
                            CleanerEmptyState(
                                icon = Icons.Rounded.CheckCircle,
                                title = "Nie znaleziono duplikatów",
                                subtitle = "Wszystkie przeskanowane pliki (${report.scannedFilesCount}) w ${report.rootLabel} mają unikalną zawartość.",
                                modifier = Modifier.weight(1f).fillMaxWidth(),
                            )
                        } else {
                            LazyColumn(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .testTag("cleaner_duplicates_list"),
                                contentPadding = PaddingValues(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                item(key = "dup_summary") {
                                    Surface(
                                        shape = MaterialTheme.shapes.medium,
                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 14.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "Grupy duplikatów: ${report.duplicateGroups.size}",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.SemiBold,
                                                )
                                                Text(
                                                    text = "Do odzyskania: ${formatFileSize(report.totalDuplicateReclaimableBytes)}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                )
                                            }
                                            FilledTonalButton(
                                                onClick = {
                                                    selectedPaths = report.duplicateGroups
                                                        .flatMap { it.files.drop(1) }
                                                        .map { it.path }
                                                        .toSet()
                                                },
                                                modifier = Modifier.testTag("cleaner_select_extra_copies"),
                                            ) {
                                                Text("Zaznacz kopie")
                                            }
                                        }
                                    }
                                }
                                items(report.duplicateGroups, key = { it.hash }) { group ->
                                    Surface(
                                        shape = MaterialTheme.shapes.medium,
                                        color = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.FileCopy,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.size(16.dp),
                                                    )
                                                    Text(
                                                        text = "Identyczne kopie: ${group.files.size} · po ${formatFileSize(group.sizeBytes)}",
                                                        style = MaterialTheme.typography.labelLarge,
                                                        fontWeight = FontWeight.SemiBold,
                                                    )
                                                }
                                                Text(
                                                    text = "Oszczędność ${formatFileSize(group.reclaimableBytes)}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.primary,
                                                )
                                            }
                                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                            group.files.forEachIndexed { idx, file ->
                                                val checked = file.path in selectedPaths
                                                CleanerItemRow(
                                                    item = file,
                                                    subtitle = if (idx == 0) {
                                                        "Oryginał · ${file.relativePath}"
                                                    } else {
                                                        "Kopia · ${file.relativePath}"
                                                    },
                                                    checked = checked,
                                                    onToggle = {
                                                        selectedPaths = if (checked) selectedPaths - file.path else selectedPaths + file.path
                                                    },
                                                    onOpen = { onOpenItem(file) },
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    CleanerSection.LARGE_FILES -> {
                        if (report.largeFiles.isEmpty()) {
                            CleanerEmptyState(
                                icon = Icons.Rounded.SdStorage,
                                title = "Brak dużych plików",
                                subtitle = "Nie znaleziono plików większych niż 1 MB w ${report.rootLabel}.",
                                modifier = Modifier.weight(1f).fillMaxWidth(),
                            )
                        } else {
                            LazyColumn(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .testTag("cleaner_large_files_list"),
                                contentPadding = PaddingValues(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                item(key = "large_summary") {
                                    Text(
                                        text = "Największe pliki (${report.largeFiles.size}) · łącznie ${formatFileSize(report.totalLargeFilesBytes)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                                    )
                                }
                                items(report.largeFiles, key = { it.path }) { file ->
                                    val checked = file.path in selectedPaths
                                    Surface(
                                        shape = MaterialTheme.shapes.medium,
                                        color = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(
                                            1.dp,
                                            if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                        ),
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Box(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
                                            CleanerItemRow(
                                                item = file,
                                                subtitle = "${formatFileSize(file.sizeBytes)} · ${file.relativePath}",
                                                checked = checked,
                                                onToggle = {
                                                    selectedPaths = if (checked) selectedPaths - file.path else selectedPaths + file.path
                                                },
                                                onOpen = { onOpenItem(file) },
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    CleanerSection.EMPTY_FOLDERS -> {
                        if (report.emptyFolders.isEmpty()) {
                            CleanerEmptyState(
                                icon = Icons.Rounded.CheckCircle,
                                title = "Brak pustych folderów",
                                subtitle = "Foldery w ${report.rootLabel} są uporządkowane.",
                                modifier = Modifier.weight(1f).fillMaxWidth(),
                            )
                        } else {
                            LazyColumn(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .testTag("cleaner_empty_folders_list"),
                                contentPadding = PaddingValues(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                item(key = "empty_summary") {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(
                                            text = "Puste foldery: ${report.emptyFolders.size}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        FilledTonalButton(
                                            onClick = {
                                                selectedPaths = report.emptyFolders.map { it.path }.toSet()
                                            },
                                            modifier = Modifier.testTag("cleaner_select_all_empty"),
                                        ) {
                                            Text("Zaznacz wszystko")
                                        }
                                    }
                                }
                                items(report.emptyFolders, key = { it.path }) { folder ->
                                    val checked = folder.path in selectedPaths
                                    Surface(
                                        shape = MaterialTheme.shapes.medium,
                                        color = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(
                                            1.dp,
                                            if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                        ),
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Box(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
                                            CleanerItemRow(
                                                item = folder,
                                                subtitle = "${folder.relativePath} · Zmodyfikowano ${formatTimestamp(folder.lastModified)}",
                                                checked = checked,
                                                onToggle = {
                                                    selectedPaths = if (checked) selectedPaths - folder.path else selectedPaths + folder.path
                                                },
                                                onOpen = { onToggleSelectionOnly -> onToggleSelectionOnly() },
                                                isFolderOnly = true,
                                            )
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
private fun CleanerItemRow(
    item: FileItem,
    subtitle: String,
    checked: Boolean,
    onToggle: () -> Unit,
    onOpen: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.small)
            .clickable(onClick = onOpen)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = { onToggle() },
        )
        FileThumbnailBadge(
            item = item,
            size = 36.dp,
            cornerRadius = 8.dp,
            isSelected = checked,
            onIconClick = onToggle,
            iconClickTag = "cleaner_icon_select_${item.name}",
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.name,
                style = MaterialTheme.typography.titleSmall,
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
    }
}

@Composable
private fun CleanerItemRow(
    item: FileItem,
    subtitle: String,
    checked: Boolean,
    onToggle: () -> Unit,
    onOpen: (() -> Unit) -> Unit,
    isFolderOnly: Boolean,
) {
    val haptics = LocalHapticFeedback.current
    val badgeBg by animateColorAsState(
        targetValue = if (checked) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.secondary.copy(alpha = 0.14f)
        },
        label = "cleaner_folder_badge_bg",
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.small)
            .clickable {
                if (isFolderOnly) onToggle() else onOpen(onToggle)
            }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = { onToggle() },
        )
        Box(
            modifier = Modifier
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                .clip(RoundedCornerShape(10.dp))
                .clickable(
                    onClickLabel = if (checked) "Odznacz ${item.name}" else "Zaznacz ${item.name}",
                ) {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onToggle()
                }
                .testTag("cleaner_folder_icon_select_${item.name}"),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(badgeBg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (checked) Icons.Rounded.CheckCircle else Icons.Rounded.FolderOff,
                    contentDescription = if (checked) "Zaznaczono" else item.name,
                    tint = if (checked) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.name,
                style = MaterialTheme.typography.titleSmall,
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
    }
}

@Composable
private fun CleanerEmptyState(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.padding(32.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                modifier = Modifier.size(52.dp),
            )
            Text(title, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

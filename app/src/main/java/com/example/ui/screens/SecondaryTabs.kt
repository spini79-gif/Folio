package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddToDrive
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestoreFromTrash
import androidx.compose.material.icons.rounded.SelectAll
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.UnfoldLess
import androidx.compose.material.icons.rounded.UnfoldMore
import androidx.compose.material.icons.rounded.Usb
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import com.example.ui.components.FolioDialogSectionCard
import com.example.ui.components.FolioOperationDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.FileRepository
import com.example.model.FileItem
import com.example.model.FileType
import com.example.model.StorageCategoryStats
import com.example.model.StorageDrive
import com.example.model.StorageSpeedTestResult
import com.example.model.TrashEntry
import com.example.model.formatFileSize
import com.example.model.formatSpeedMBps
import com.example.model.formatTimestamp
import com.example.ui.components.DraggableFileListRow
import com.example.ui.components.fileTypeAccent
import com.example.ui.components.fileTypeIcon
import com.example.ui.dragdrop.DropTarget

private data class RecentFilterOption(
    val type: FileType?,
    val label: String,
)

@Composable
fun RecentFilesTab(
    files: List<FileItem>,
    selectedFilter: FileType?,
    tabsHeightDp: Float,
    isTabsSizeLocked: Boolean,
    onTabsHeightChange: (Float) -> Unit,
    onToggleTabsSizeLocked: () -> Unit,
    onSelectFilter: (FileType?) -> Unit,
    onOpenItem: (FileItem) -> Unit,
    onOpenOptions: (FileItem) -> Unit,
    onDropComplete: (List<FileItem>, DropTarget) -> Unit,
    dragAndDropEnabled: Boolean = true,
    showFileTimestamps: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val filters = remember {
        listOf(
            RecentFilterOption(null, "Wszystkie"),
            RecentFilterOption(FileType.IMAGE, "Obrazy"),
            RecentFilterOption(FileType.VIDEO, "Wideo"),
            RecentFilterOption(FileType.AUDIO, "Audio"),
            RecentFilterOption(FileType.PDF, "PDF"),
            RecentFilterOption(FileType.WORD, "Word"),
            RecentFilterOption(FileType.EXCEL, "Excel"),
            RecentFilterOption(FileType.POWERPOINT, "Prezentacje"),
            RecentFilterOption(FileType.MARKDOWN, "Markdown"),
            RecentFilterOption(FileType.CODE, "Kod"),
            RecentFilterOption(FileType.CSV, "Tabele"),
            RecentFilterOption(FileType.ARCHIVE, "Archiwa"),
            RecentFilterOption(FileType.APK, "Pakiety APK"),
        )
    }

    val countsByType = remember(files) {
        files.groupingBy { it.type }.eachCount()
    }

    val filtered = remember(files, selectedFilter) {
        if (selectedFilter == null) files else files.filter { it.type == selectedFilter }
    }

    Column(modifier = modifier.fillMaxSize()) {
        RecentFilterTabsTray(
            filters = filters,
            totalFilesCount = files.size,
            countsByType = countsByType,
            selectedFilter = selectedFilter,
            tabsHeightDp = tabsHeightDp,
            isSizeLocked = isTabsSizeLocked,
            onTabsHeightChange = onTabsHeightChange,
            onToggleSizeLocked = onToggleTabsSizeLocked,
            onSelectFilter = onSelectFilter,
        )

        if (filtered.isEmpty()) {
            CenteredEmptyMessage(
                icon = Icons.Rounded.History,
                title = stringResource(R.string.empty_recent_title),
                subtitle = stringResource(R.string.empty_recent_subtitle),
                modifier = Modifier.weight(1f).fillMaxWidth(),
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("recent_files_list"),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 100.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(filtered, key = { it.path }) { item ->
                    DraggableFileListRow(
                        item = item,
                        isSelected = false,
                        isMultiSelectMode = false,
                        dragBatchProvider = { listOf(item) },
                        onClick = { onOpenItem(item) },
                        onToggleSelect = {},
                        onMoreClick = { onOpenOptions(item) },
                        onDropComplete = onDropComplete,
                        selectionEnabled = false,
                        dragEnabled = dragAndDropEnabled,
                        showTimestamp = showFileTimestamps,
                    )
                }
            }
        }
    }
}

@Composable
private fun RecentFilterTabsTray(
    filters: List<RecentFilterOption>,
    totalFilesCount: Int,
    countsByType: Map<FileType, Int>,
    selectedFilter: FileType?,
    tabsHeightDp: Float,
    isSizeLocked: Boolean,
    onTabsHeightChange: (Float) -> Unit,
    onToggleSizeLocked: () -> Unit,
    onSelectFilter: (FileType?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val minHeightDp = 48f
    val maxHeightDp = 240f
    var liveHeightDp by remember { mutableFloatStateOf(tabsHeightDp.coerceIn(minHeightDp, maxHeightDp)) }
    var isResizing by remember { mutableStateOf(false) }

    LaunchedEffect(tabsHeightDp) {
        if (!isResizing) {
            liveHeightDp = tabsHeightDp.coerceIn(minHeightDp, maxHeightDp)
        }
    }

    LaunchedEffect(isSizeLocked) {
        if (isSizeLocked) {
            isResizing = false
        }
    }

    fun cyclePresetHeight() {
        if (isSizeLocked) return
        val next = when {
            liveHeightDp < 88f -> 122f
            liveHeightDp < 176f -> 228f
            else -> 56f
        }
        liveHeightDp = next
        onTabsHeightChange(next)
    }

    val activeFilterLabel = remember(filters, selectedFilter) {
        filters.firstOrNull { it.type == selectedFilter }?.label ?: "Wszystkie"
    }

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(
            width = if (isResizing) 1.25.dp else 1.dp,
            color = if (isResizing) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
            } else {
                MaterialTheme.colorScheme.outlineVariant
            },
        ),
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 4.dp)
            .testTag("recent_tabs_tray"),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 8.dp, top = 4.dp, bottom = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = if (isResizing) {
                        "OSTATNIE KARTY · ${liveHeightDp.toInt()}dp"
                    } else {
                        "OSTATNIE KARTY · ${activeFilterLabel.uppercase()}"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isResizing) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    fontWeight = FontWeight.SemiBold,
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isSizeLocked) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surface.copy(alpha = 0.75f)
                        },
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (isSizeLocked) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outlineVariant
                            },
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onToggleSizeLocked)
                            .testTag("recent_tabs_lock_size_button"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Icon(
                                imageVector = if (isSizeLocked) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                                contentDescription = if (isSizeLocked) "Odblokuj rozmiar kart" else "Zablokuj rozmiar kart",
                                tint = if (isSizeLocked) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.size(13.dp),
                            )
                            Text(
                                text = if (isSizeLocked) "Zablokowano" else "Zablokuj rozmiar",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (isSizeLocked) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (isSizeLocked) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                            )
                        }
                    }

                    if (!isSizeLocked) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.75f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { cyclePresetHeight() }
                                .testTag("recent_tabs_resize_cycle_button"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Icon(
                                    imageVector = if (liveHeightDp >= 176f) Icons.Rounded.UnfoldLess else Icons.Rounded.UnfoldMore,
                                    contentDescription = "Zmień rozmiar kart",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = when {
                                        liveHeightDp < 88f -> "Rozwiń"
                                        liveHeightDp < 176f -> "Wszystkie"
                                        else -> "Kompaktowy"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(liveHeightDp.dp),
            ) {
                val columns = (maxWidth / 106.dp).toInt().coerceIn(3, 6)

                LazyVerticalGrid(
                    columns = GridCells.Fixed(columns),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(liveHeightDp.dp)
                        .testTag("recent_filter_row"),
                ) {
                    items(filters, key = { it.label }) { option ->
                        val count = if (option.type == null) totalFilesCount else (countsByType[option.type] ?: 0)
                        RecentFilterTabTile(
                            option = option,
                            count = count,
                            selected = selectedFilter == option.type,
                            onClick = { onSelectFilter(option.type) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }

            if (!isSizeLocked) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(24.dp)
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onDoubleTap = { cyclePresetHeight() },
                            )
                        }
                        .pointerInput(density) {
                            detectVerticalDragGestures(
                                onDragStart = { isResizing = true },
                                onVerticalDrag = { change, dragAmountPx ->
                                    change.consume()
                                    val deltaDp = with(density) { dragAmountPx.toDp().value }
                                    liveHeightDp = (liveHeightDp + deltaDp).coerceIn(minHeightDp, maxHeightDp)
                                },
                                onDragEnd = {
                                    isResizing = false
                                    onTabsHeightChange(liveHeightDp)
                                },
                                onDragCancel = {
                                    isResizing = false
                                    onTabsHeightChange(liveHeightDp)
                                },
                            )
                        }
                        .testTag("recent_tabs_resize_handle"),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .width(if (isResizing) 56.dp else 40.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(
                                if (isResizing) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                                }
                            ),
                    )
                }
            } else {
                Spacer(modifier = Modifier.height(6.dp))
            }
        }
    }
}

@Composable
private fun RecentFilterTabTile(
    option: RecentFilterOption,
    count: Int,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
        label = "recent_tab_bg",
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
        label = "recent_tab_border",
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
        label = "recent_tab_fg",
    )
    val iconTint = if (selected) {
        MaterialTheme.colorScheme.onPrimary
    } else if (option.type == null) {
        MaterialTheme.colorScheme.primary
    } else {
        fileTypeAccent(option.type)
    }

    Surface(
        shape = MaterialTheme.shapes.small,
        color = bgColor,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, borderColor),
        modifier = modifier
            .clip(MaterialTheme.shapes.small)
            .clickable(onClick = onClick)
            .testTag("recent_tab_${option.label.lowercase()}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 9.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(
                imageVector = if (option.type == null) Icons.Rounded.Apps else fileTypeIcon(option.type),
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = option.label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (count > 0) {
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

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun RecycleBinTab(
    trashEntries: List<TrashEntry>,
    recycleBinEnabled: Boolean,
    onToggleRecycleBin: (Boolean) -> Unit,
    onRestoreTrash: (TrashEntry) -> Unit,
    onDeleteForever: (TrashEntry) -> Unit,
    onEmptyTrash: () -> Unit,
    modifier: Modifier = Modifier,
    onRestoreTrashBatch: (List<TrashEntry>) -> Unit = { list -> list.forEach(onRestoreTrash) },
    onDeleteForeverBatch: (List<TrashEntry>) -> Unit = { list -> list.forEach(onDeleteForever) },
) {
    var confirmEmptyTrash by remember { mutableStateOf(false) }
    var pendingPurgeEntry by remember { mutableStateOf<TrashEntry?>(null) }
    var pendingBatchPurge by remember { mutableStateOf<List<TrashEntry>?>(null) }
    var selectedIds by remember { mutableStateOf<Set<String>>(emptySet()) }

    LaunchedEffect(trashEntries) {
        val validIds = trashEntries.mapTo(HashSet()) { it.id }
        val pruned = selectedIds.filterTo(HashSet()) { it in validIds }
        if (pruned.size != selectedIds.size) {
            selectedIds = pruned
        }
    }

    val isMultiSelectMode = selectedIds.isNotEmpty()
    val selectedEntries = remember(trashEntries, selectedIds) {
        trashEntries.filter { it.id in selectedIds }
    }
    BackHandler(enabled = isMultiSelectMode) {
        selectedIds = emptySet()
    }

    pendingBatchPurge?.let { batch ->
        FolioOperationDialog(
            onDismissRequest = { pendingBatchPurge = null },
            title = stringResource(R.string.action_delete_permanently),
            categoryLabel = "Kosz",
            subtitle = "Liczba elementów do nieodwracalnego usunięcia: ${batch.size}",
            icon = Icons.Rounded.DeleteForever,
            accent = MaterialTheme.colorScheme.error,
            footer = {
                TextButton(onClick = { pendingBatchPurge = null }) {
                    Text(stringResource(R.string.action_cancel))
                }
                Button(
                    onClick = {
                        pendingBatchPurge = null
                        selectedIds = emptySet()
                        onDeleteForeverBatch(batch)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.testTag("confirm_purge_trash_batch"),
                ) {
                    Text("Usuń (${batch.size})")
                }
            },
        ) {
            FolioDialogSectionCard(
                containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.2f),
                borderColor = MaterialTheme.colorScheme.error.copy(alpha = 0.3f),
            ) {
                Text(
                    text = "Czy na pewno trwale usunąć zaznaczone elementy (${batch.size}) z Kosza? Tej operacji nie można cofnąć.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }

    pendingPurgeEntry?.let { entry ->
        FolioOperationDialog(
            onDismissRequest = { pendingPurgeEntry = null },
            title = stringResource(R.string.action_delete_permanently),
            categoryLabel = "Kosz",
            subtitle = "Tego elementu nie będzie można odzyskać po usunięciu",
            icon = Icons.Rounded.DeleteForever,
            accent = MaterialTheme.colorScheme.error,
            footer = {
                TextButton(onClick = { pendingPurgeEntry = null }) {
                    Text(stringResource(R.string.action_cancel))
                }
                Button(
                    onClick = {
                        pendingPurgeEntry = null
                        onDeleteForever(entry)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.testTag("confirm_purge_trash_item"),
                ) {
                    Text(stringResource(R.string.action_delete_permanently))
                }
            },
        ) {
            FolioDialogSectionCard(
                containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.2f),
                borderColor = MaterialTheme.colorScheme.error.copy(alpha = 0.3f),
            ) {
                Text(
                    text = entry.displayName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "Czy na pewno trwale usunąć ten element z Kosza? Tej operacji nie można cofnąć.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }

    if (confirmEmptyTrash) {
        FolioOperationDialog(
            onDismissRequest = { confirmEmptyTrash = false },
            title = stringResource(R.string.action_empty_trash),
            categoryLabel = "Kosz",
            subtitle = "Elementy do trwałego wymazania: ${trashEntries.size}",
            icon = Icons.Rounded.DeleteSweep,
            accent = MaterialTheme.colorScheme.error,
            footer = {
                TextButton(onClick = { confirmEmptyTrash = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
                Button(
                    onClick = {
                        confirmEmptyTrash = false
                        onEmptyTrash()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Text(stringResource(R.string.action_empty_trash))
                }
            },
        ) {
            FolioDialogSectionCard(
                containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.2f),
                borderColor = MaterialTheme.colorScheme.error.copy(alpha = 0.3f),
            ) {
                Text(
                    text = "Czy na pewno trwale usunąć wszystkie elementy (${trashEntries.size}) z Kosza? Miejsce w pamięci zostanie odzyskane natychmiast, bez możliwości przywrócenia plików.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("recycle_bin_tab"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item(key = "recycle_bin_toggle_card") {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth()
                    .testTag("recycle_bin_toggle_card"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = null,
                        tint = if (recycleBinEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.recycle_bin_toggle_title),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = stringResource(
                                if (recycleBinEnabled) {
                                    R.string.recycle_bin_toggle_subtitle_on
                                } else {
                                    R.string.recycle_bin_toggle_subtitle_off
                                }
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = recycleBinEnabled,
                        onCheckedChange = onToggleRecycleBin,
                        modifier = Modifier.testTag("recycle_bin_toggle_switch"),
                    )
                }
            }
        }

        item(key = "trash_header") {
            val totalTrashBytes = remember(trashEntries) { trashEntries.sumOf { it.sizeBytes } }
            Row(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = if (trashEntries.isEmpty()) {
                            "Usunięte elementy"
                        } else {
                            "Elementy: ${trashEntries.size} · ${formatFileSize(totalTrashBytes)}"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (trashEntries.isNotEmpty()) {
                        Text(
                            text = "Automatyczne usuwanie po ${FileRepository.TRASH_RETENTION_DAYS} dniach",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                if (trashEntries.isNotEmpty()) {
                    OutlinedButton(
                        onClick = { confirmEmptyTrash = true },
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error,
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("empty_trash_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteSweep,
                            contentDescription = stringResource(R.string.action_empty_trash),
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Opróżnij Kosz",
                            color = MaterialTheme.colorScheme.error,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }
        }

        if (isMultiSelectMode) {
            item(key = "trash_multiselect_bar") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier
                        .widthIn(max = 640.dp)
                        .fillMaxWidth()
                        .testTag("trash_multiselect_bar"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(
                            onClick = { selectedIds = emptySet() },
                            modifier = Modifier.testTag("trash_clear_selection"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Wyczyść zaznaczenie",
                            )
                        }
                        Text(
                            text = "Zaznaczono: ${selectedEntries.size}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        IconButton(
                            onClick = {
                                selectedIds = if (selectedIds.size == trashEntries.size) {
                                    emptySet()
                                } else {
                                    trashEntries.mapTo(HashSet()) { it.id }
                                }
                            },
                            modifier = Modifier.testTag("trash_select_all"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SelectAll,
                                contentDescription = "Zaznacz wszystkie elementy w Koszu",
                            )
                        }
                        IconButton(
                            onClick = {
                                val batch = selectedEntries
                                selectedIds = emptySet()
                                onRestoreTrashBatch(batch)
                            },
                            modifier = Modifier.testTag("trash_restore_selected"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.RestoreFromTrash,
                                contentDescription = "Przywróć zaznaczone elementy",
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                        IconButton(
                            onClick = { pendingBatchPurge = selectedEntries },
                            modifier = Modifier.testTag("trash_delete_selected"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteForever,
                                contentDescription = "Usuń trwale zaznaczone",
                                tint = MaterialTheme.colorScheme.error,
                            )
                        }
                    }
                }
            }
        }

        if (trashEntries.isEmpty()) {
            item(key = "empty_trash_card") {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .widthIn(max = 640.dp)
                        .fillMaxWidth()
                        .testTag("empty_trash_card"),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 36.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                modifier = Modifier.size(30.dp),
                            )
                        }
                        Text(
                            text = if (recycleBinEnabled) {
                                stringResource(R.string.empty_trash_title)
                            } else {
                                "Kosz jest wyłączony"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = if (recycleBinEnabled) {
                                stringResource(R.string.empty_trash_subtitle)
                            } else {
                                "Włącz powyższy przełącznik, aby przechowywać usunięte pliki przez 30 dni przed ich automatycznym skasowaniem."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        } else {
            items(trashEntries, key = { it.id }) { entry ->
                val isSelected = entry.id in selectedIds
                val toggleSelection = {
                    selectedIds = if (isSelected) selectedIds - entry.id else selectedIds + entry.id
                }
                val haptics = LocalHapticFeedback.current
                val elapsedDays = ((System.currentTimeMillis() - entry.deletedAt).coerceAtLeast(0L) /
                    FileRepository.MILLIS_PER_DAY).toInt()
                val daysLeft = (FileRepository.TRASH_RETENTION_DAYS - elapsedDays).coerceAtLeast(0)
                val retentionLabel = when {
                    daysLeft <= 0 -> "Usunięcie dzisiaj"
                    daysLeft == 1 -> "Został 1 dzień"
                    else -> "Zostało $daysLeft dni"
                }
                val cardBg by animateColorAsState(
                    targetValue = if (isSelected) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                    } else {
                        MaterialTheme.colorScheme.surface
                    },
                    label = "trash_card_bg",
                )
                val badgeBg by animateColorAsState(
                    targetValue = if (isSelected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        fileTypeAccent(entry.type).copy(alpha = 0.13f)
                    },
                    label = "trash_badge_bg",
                )
                val badgeScale by animateFloatAsState(
                    targetValue = if (isSelected) 1.06f else 1f,
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "trash_badge_scale",
                )

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = cardBg,
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                    ),
                    modifier = Modifier
                        .widthIn(max = 640.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .combinedClickable(
                            onClick = {
                                if (isMultiSelectMode) toggleSelection()
                            },
                            onLongClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                toggleSelection()
                            },
                        )
                        .testTag("trash_item_${entry.displayName}"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 8.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(
                                    onClickLabel = if (isSelected) "Odznacz ${entry.displayName}" else "Zaznacz ${entry.displayName}",
                                ) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    toggleSelection()
                                }
                                .testTag("trash_icon_select_${entry.displayName}"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .scale(badgeScale)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(badgeBg),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = if (isSelected) Icons.Rounded.CheckCircle else fileTypeIcon(entry.type),
                                    contentDescription = if (isSelected) "Zaznaczono" else entry.displayName,
                                    tint = if (isSelected) MaterialTheme.colorScheme.onPrimary else fileTypeAccent(entry.type),
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = entry.displayName,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${formatFileSize(entry.sizeBytes)} · Usunięto ${formatTimestamp(entry.deletedAt)} · $retentionLabel",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        IconButton(
                            onClick = { onRestoreTrash(entry) },
                            modifier = Modifier.testTag("restore_trash_${entry.displayName}"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.RestoreFromTrash,
                                contentDescription = "Przywróć ${entry.displayName}",
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                        IconButton(
                            onClick = { pendingPurgeEntry = entry },
                            modifier = Modifier.testTag("purge_trash_${entry.displayName}"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteForever,
                                contentDescription = "Usuń trwale ${entry.displayName}",
                                tint = MaterialTheme.colorScheme.error,
                            )
                        }
                    }
                }
            }
        }
    }
}

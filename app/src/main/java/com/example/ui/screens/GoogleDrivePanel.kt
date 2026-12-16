package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.AddToDrive
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.FolderZip
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.FileType
import com.example.model.formatFileSize
import com.example.network.DriveDiskEntry
import com.example.network.DriveSection
import com.example.network.DriveSortOption
import com.example.ui.components.fileTypeAccent
import com.example.ui.components.fileTypeIcon
import com.example.ui.dragdrop.DropTarget
import com.example.ui.dragdrop.LocalDragDropController
import com.example.ui.dragdrop.RegisterDropTargetEffect
import com.example.ui.dragdrop.dropTargetBounds
import com.example.viewmodel.DriveTransferDirection
import com.example.viewmodel.DriveTransferRecord
import com.example.viewmodel.GoogleDriveUiState
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun GoogleDrivePanel(
    state: GoogleDriveUiState,
    currentBrowsedPath: String,
    destinationFolderLabel: String? = null,
    dragAndDropEnabled: Boolean = true,
    onDropDriveEntries: (List<DriveDiskEntry>, DropTarget) -> Unit = { _, _ -> },
    onRefreshStatus: () -> Unit,
    onConnectDisk: () -> Unit,
    onConsumePendingConsent: () -> Unit,
    onConsentResult: (Intent?) -> Unit,
    onDisconnectDisk: () -> Unit,
    onRefreshFolder: () -> Unit,
    onSelectSection: (DriveSection) -> Unit,
    onOpenFolder: (DriveDiskEntry) -> Unit,
    onNavigateBreadcrumb: (Int) -> Unit,
    onNavigateUp: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSelectSortOption: (DriveSortOption) -> Unit,
    onCreateFolder: (String) -> Unit,
    onUploadPickedUrisToDisk: (List<Uri>) -> Unit,
    onToggleEntrySelect: (String) -> Unit,
    onCopyEntry: (DriveDiskEntry) -> Unit,
    onCutEntry: (DriveDiskEntry) -> Unit,
    onDownloadEntry: (DriveDiskEntry) -> Unit,
    onMoveEntryToLocal: (DriveDiskEntry) -> Unit,
    onOpenEntryInViewer: (DriveDiskEntry) -> Unit,
    onRenameEntry: (DriveDiskEntry, String) -> Unit,
    onToggleStar: (DriveDiskEntry) -> Unit,
    onTrashEntry: (DriveDiskEntry) -> Unit,
    onRestoreEntry: (DriveDiskEntry) -> Unit,
    onDeleteEntryPermanently: (DriveDiskEntry) -> Unit,
    onOpenDriveApp: () -> Unit,
    onSendPickedUris: (List<Uri>) -> Unit,
    onSendCurrentFolderAsZip: (File) -> Unit,
    onSendCurrentFolderFiles: (File) -> Unit,
    onImportFromDrive: (List<Uri>) -> Unit,
    onOpenFileFromDrive: (Uri) -> Unit = {},
    onClearRecent: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(Unit) {
        onRefreshStatus()
    }

    val consentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult(),
        onResult = { activityResult ->
            onConsentResult(activityResult.data)
        },
    )

    LaunchedEffect(state.pendingConsentRequest) {
        val req = state.pendingConsentRequest ?: return@LaunchedEffect
        onConsumePendingConsent()
        consentLauncher.launch(req)
    }

    val currentFolder = remember(currentBrowsedPath) { File(currentBrowsedPath) }
    val isStorageRoot = remember(currentBrowsedPath) {
        val normalized = currentBrowsedPath.trimEnd('/')
        normalized == "/storage/emulated/0" || normalized == "/sdcard" || normalized == "/storage"
    }
    val localFolderLabel = remember(currentBrowsedPath, isStorageRoot, destinationFolderLabel) {
        destinationFolderLabel?.takeIf { it.isNotBlank() }
            ?: if (isStorageRoot) "Pamięć wewnętrzna" else currentFolder.name.ifBlank { "Pamięć wewnętrzna" }
    }

    val sendViaAppLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments(),
        onResult = { uris ->
            if (uris.isNotEmpty()) onSendPickedUris(uris)
        },
    )

    val importViaSafLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments(),
        onResult = { uris ->
            if (uris.isNotEmpty()) onImportFromDrive(uris)
        },
    )

    val openFromDriveLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
        onResult = { uri ->
            if (uri != null) onOpenFileFromDrive(uri)
        },
    )

    var optionsEntry by remember { mutableStateOf<DriveDiskEntry?>(null) }
    var renameEntry by remember { mutableStateOf<DriveDiskEntry?>(null) }
    var deleteConfirmEntry by remember { mutableStateOf<DriveDiskEntry?>(null) }
    var showCreateFolderDialog by remember { mutableStateOf(false) }
    var showSortMenu by remember { mutableStateOf(false) }
    var isSearchExpanded by remember { mutableStateOf(false) }

    val controller = LocalDragDropController.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 780.dp),
    ) {
        if (state.isConnecting || state.isLoadingList) {
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp),
            )
        }

        if (!state.isConnected) {
            DisconnectedDriveDiskView(
                state = state,
                localFolderLabel = localFolderLabel,
                currentFolder = currentFolder,
                onConnectDisk = onConnectDisk,
                onOpenDriveApp = onOpenDriveApp,
                onPickSendViaApp = { sendViaAppLauncher.launch(arrayOf("*/*")) },
                onPickImportViaSaf = { importViaSafLauncher.launch(arrayOf("*/*")) },
                onPickOpenInViewer = { openFromDriveLauncher.launch(arrayOf("*/*")) },
                onSendCurrentFolderAsZip = { onSendCurrentFolderAsZip(currentFolder) },
                onSendCurrentFolderFiles = { onSendCurrentFolderFiles(currentFolder) },
                onClearRecent = onClearRecent,
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                CompactDriveStatusBar(
                    state = state,
                    isSearchExpanded = isSearchExpanded || state.searchQuery.isNotEmpty(),
                    showSortMenu = showSortMenu,
                    onToggleSearch = {
                        if (isSearchExpanded || state.searchQuery.isNotEmpty()) {
                            isSearchExpanded = false
                            if (state.searchQuery.isNotEmpty()) onSearchQueryChange("")
                        } else {
                            isSearchExpanded = true
                        }
                    },
                    onToggleSortMenu = { showSortMenu = it },
                    onSelectSortOption = {
                        showSortMenu = false
                        onSelectSortOption(it)
                    },
                    onRefresh = onRefreshFolder,
                    onDisconnect = onDisconnectDisk,
                )

                AnimatedVisibility(visible = isSearchExpanded || state.searchQuery.isNotEmpty()) {
                    OutlinedTextField(
                        value = state.searchQuery,
                        onValueChange = onSearchQueryChange,
                        placeholder = {
                            Text(
                                text = "Szukaj na Dysku Google…",
                                style = MaterialTheme.typography.bodySmall,
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = "Szukaj na Dysku Google",
                                modifier = Modifier.size(18.dp),
                            )
                        },
                        trailingIcon = {
                            IconButton(
                                onClick = {
                                    onSearchQueryChange("")
                                    isSearchExpanded = false
                                },
                                modifier = Modifier.size(32.dp),
                            ) {
                                Icon(
                                    Icons.Rounded.Close,
                                    contentDescription = "Zamknij wyszukiwanie na Dysku",
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("gdrive_search_input"),
                    )
                }

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    items(DriveSection.entries, key = { it.name }) { section ->
                        val selected = state.activeSection == section
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) {
                                MaterialTheme.colorScheme.secondaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLow
                            },
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.secondary.copy(alpha = 0.7f)
                                } else {
                                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                                },
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onSelectSection(section) }
                                .testTag("gdrive_section_${section.name.lowercase()}"),
                        ) {
                            Text(
                                text = section.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.onSecondaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            )
                        }
                    }
                }

                if (state.breadcrumbs.size > 1 && state.searchQuery.isBlank()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerLow)
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (state.canNavigateUp) {
                            IconButton(
                                onClick = onNavigateUp,
                                modifier = Modifier
                                    .size(30.dp)
                                    .testTag("gdrive_up_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Folder nadrzędny",
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                        LazyRow(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp),
                        ) {
                            itemsIndexed(state.breadcrumbs, key = { idx, c -> "${idx}_${c.id}" }) { idx, crumb ->
                                val isLast = idx == state.breadcrumbs.lastIndex
                                if (idx > 0) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                                        modifier = Modifier.size(14.dp),
                                    )
                                }
                                val crumbDropTarget = remember(crumb.id, crumb.name) {
                                    DropTarget.DriveFolderTarget(
                                        key = "gdrive_crumb_${crumb.id}",
                                        folderId = crumb.id,
                                        folderName = crumb.name,
                                        priority = 2,
                                    )
                                }
                                val canDropCrumb = dragAndDropEnabled && !isLast && state.activeSection != DriveSection.TRASH
                                RegisterDropTargetEffect(target = crumbDropTarget, enabled = canDropCrumb)
                                val isCrumbHovered = canDropCrumb && controller.isTargetHovered(crumbDropTarget.key)

                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = when {
                                        isCrumbHovered -> MaterialTheme.colorScheme.primary
                                        isLast -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                        else -> MaterialTheme.colorScheme.surface.copy(alpha = 0f)
                                    },
                                    modifier = Modifier
                                        .then(
                                            if (canDropCrumb) {
                                                Modifier.dropTargetBounds(controller, crumbDropTarget, enabled = true)
                                            } else {
                                                Modifier
                                            }
                                        )
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable(enabled = !isLast) { onNavigateBreadcrumb(idx) },
                                ) {
                                    Text(
                                        text = if (isCrumbHovered) "${crumb.name} · Upuść" else crumb.name,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (isLast || isCrumbHovered) FontWeight.Bold else FontWeight.Medium,
                                        color = when {
                                            isCrumbHovered -> MaterialTheme.colorScheme.onPrimary
                                            isLast -> MaterialTheme.colorScheme.primary
                                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (state.isBusy && state.activeTransfer == null) {
                    item(key = "gdrive_busy_banner") {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    CircularProgressIndicator(
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = state.busyLabel ?: "Synchronizacja z Dyskiem Google…",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f),
                                    )
                                    state.transferProgress?.let { frac ->
                                        Text(
                                            text = "${(frac * 100f).toInt()}%",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                }
                                val progress = state.transferProgress
                                if (progress != null) {
                                    LinearProgressIndicator(
                                        progress = { progress.coerceIn(0f, 1f) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(4.dp)
                                            .clip(CircleShape),
                                    )
                                } else {
                                    LinearProgressIndicator(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(4.dp)
                                            .clip(CircleShape),
                                    )
                                }
                            }
                        }
                    }
                }

                if (!state.error.isNullOrBlank()) {
                    item(key = "gdrive_error_banner") {
                        DriveErrorCard(message = state.error)
                    }
                }

                if (state.entries.isEmpty() && !state.isLoadingList) {
                    item(key = "gdrive_empty") {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 24.dp, vertical = 28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Cloud,
                                    contentDescription = "Pusty folder w chmurze",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                    modifier = Modifier.size(34.dp),
                                )
                                Text(
                                    text = if (state.searchQuery.isNotBlank()) {
                                        "Brak plików na Dysku pasujących do „${state.searchQuery}”"
                                    } else {
                                        "Ten folder na Dysku Google jest pusty"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = "Dotknij + Dodaj poniżej, aby utworzyć folder, plik albo przesłać dane bezpośrednio na Dysk Google.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                } else {
                    val dragBatchFor: (DriveDiskEntry) -> List<DriveDiskEntry> = { entry ->
                        if (entry.id in state.selectedEntryIds && state.selectedEntryIds.size > 1) {
                            state.entries.filter { it.id in state.selectedEntryIds }
                        } else {
                            listOf(entry)
                        }
                    }

                    items(state.entries, key = { it.id }) { entry ->
                        val isSelected = entry.id in state.selectedEntryIds
                        DriveDiskEntryRow(
                            entry = entry,
                            isSelected = isSelected,
                            isMultiSelectMode = state.isMultiSelectMode,
                            dragEnabled = dragAndDropEnabled && !entry.trashed,
                            dragBatchProvider = { dragBatchFor(entry) },
                            onClick = {
                                if (state.isMultiSelectMode) {
                                    onToggleEntrySelect(entry.id)
                                } else if (entry.isFolder && !entry.trashed) {
                                    onOpenFolder(entry)
                                } else if (!entry.trashed) {
                                    onOpenEntryInViewer(entry)
                                } else {
                                    optionsEntry = entry
                                }
                            },
                            onToggleSelect = {
                                onToggleEntrySelect(entry.id)
                            },
                            onDropComplete = onDropDriveEntries,
                            onOpenOptions = { optionsEntry = entry },
                        )
                    }
                }

                if (state.recentTransfers.isNotEmpty()) {
                    item(key = "gdrive_recent_header") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "Ostatnie transfery w chmurze",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                            )
                            TextButton(onClick = onClearRecent) {
                                Text("Wyczyść")
                            }
                        }
                    }
                    items(state.recentTransfers.take(6), key = { it.id }) { record ->
                        DriveTransferHistoryRow(record = record)
                    }
                }

                item(key = "gdrive_bottom_spacer") {
                    Spacer(Modifier.height(104.dp))
                }
            }
        }
    }

    optionsEntry?.let { entry ->
        DriveEntryOptionsSheet(
            entry = entry,
            destinationFolderLabel = localFolderLabel,
            onDismiss = { optionsEntry = null },
            onOpenOrPreview = {
                if (entry.isFolder) onOpenFolder(entry) else onOpenEntryInViewer(entry)
            },
            onCopy = { onCopyEntry(entry) },
            onCut = { onCutEntry(entry) },
            onDownload = { onDownloadEntry(entry) },
            onMoveToLocal = { onMoveEntryToLocal(entry) },
            onRename = { renameEntry = entry },
            onToggleStar = { onToggleStar(entry) },
            onTrash = { onTrashEntry(entry) },
            onRestore = { onRestoreEntry(entry) },
            onDeleteForever = { deleteConfirmEntry = entry },
        )
    }

    renameEntry?.let { entry ->
        DriveRenameDialog(
            entry = entry,
            onDismiss = { renameEntry = null },
            onConfirm = { newName ->
                renameEntry = null
                onRenameEntry(entry, newName)
            },
        )
    }

    deleteConfirmEntry?.let { entry ->
        DrivePermanentDeleteDialog(
            entry = entry,
            onDismiss = { deleteConfirmEntry = null },
            onConfirm = {
                deleteConfirmEntry = null
                onDeleteEntryPermanently(entry)
            },
        )
    }

    if (showCreateFolderDialog) {
        DriveCreateFolderDialog(
            parentFolderName = state.currentFolderName,
            onDismiss = { showCreateFolderDialog = false },
            onCreate = { name ->
                showCreateFolderDialog = false
                onCreateFolder(name)
            },
        )
    }
}

@Composable
private fun CompactDriveStatusBar(
    state: GoogleDriveUiState,
    isSearchExpanded: Boolean,
    showSortMenu: Boolean,
    onToggleSearch: () -> Unit,
    onToggleSortMenu: (Boolean) -> Unit,
    onSelectSortOption: (DriveSortOption) -> Unit,
    onRefresh: () -> Unit,
    onDisconnect: () -> Unit,
) {
    val quota = state.quota
    val accountLabel = state.account.emailAddress.ifBlank { state.account.displayName }.ifBlank { "Dysk Google" }
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("gdrive_compact_header"),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 10.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.CloudDone,
                    contentDescription = "Dysk Google zamontowany",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = accountLabel,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (quota.limitBytes > 0L) {
                        Text(
                            text = "Wolne ${formatFileSize(quota.freeBytes)} · ${formatFileSize(quota.usageBytes)} / ${formatFileSize(quota.limitBytes)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                IconButton(
                    onClick = onToggleSearch,
                    modifier = Modifier
                        .size(34.dp)
                        .testTag("gdrive_toggle_search_button"),
                ) {
                    Icon(
                        imageVector = if (isSearchExpanded) Icons.Rounded.Close else Icons.Rounded.Search,
                        contentDescription = "Szukaj na Dysku Google",
                        tint = if (isSearchExpanded) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Box {
                    IconButton(
                        onClick = { onToggleSortMenu(true) },
                        modifier = Modifier
                            .size(34.dp)
                            .testTag("gdrive_sort_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Sort,
                            contentDescription = "Sortuj pliki na Dysku",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    DropdownMenu(
                        expanded = showSortMenu,
                        onDismissRequest = { onToggleSortMenu(false) },
                    ) {
                        DriveSortOption.entries.forEach { option ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = option.label,
                                        fontWeight = if (state.sortOption == option) FontWeight.Bold else FontWeight.Normal,
                                    )
                                },
                                onClick = { onSelectSortOption(option) },
                            )
                        }
                    }
                }
                IconButton(
                    onClick = onRefresh,
                    modifier = Modifier
                        .size(34.dp)
                        .testTag("gdrive_refresh_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Odśwież Dysk Google",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
                IconButton(
                    onClick = onDisconnect,
                    modifier = Modifier
                        .size(34.dp)
                        .testTag("gdrive_disconnect_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CloudOff,
                        contentDescription = "Odłącz Dysk Google",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            if (quota.limitBytes > 0L) {
                LinearProgressIndicator(
                    progress = { quota.usedFraction },
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.5.dp),
                )
            }
        }
    }
}
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DriveDiskEntryRow(
    entry: DriveDiskEntry,
    isSelected: Boolean,
    isMultiSelectMode: Boolean,
    dragEnabled: Boolean,
    dragBatchProvider: () -> List<DriveDiskEntry>,
    onClick: () -> Unit,
    onToggleSelect: () -> Unit,
    onDropComplete: (List<DriveDiskEntry>, DropTarget) -> Unit,
    onOpenOptions: () -> Unit,
) {
    val controller = LocalDragDropController.current
    val currentBatchProvider by rememberUpdatedState(dragBatchProvider)
    val currentOnDrop by rememberUpdatedState(onDropComplete)
    var rowCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }

    val folderDropTarget = remember(entry.id, entry.name) {
        if (entry.isFolder && !entry.trashed) {
            DropTarget.DriveFolderTarget(
                key = "gdrive_folder_${entry.id}",
                folderId = entry.id,
                folderName = entry.name,
                priority = 1,
            )
        } else {
            null
        }
    }
    if (folderDropTarget != null) {
        RegisterDropTargetEffect(target = folderDropTarget, enabled = dragEnabled)
    }

    val isBeingDragged = dragEnabled && controller.isDriveEntryBeingDragged(entry.id)
    val isHoveredDropTarget = dragEnabled && folderDropTarget != null && controller.isTargetHovered(folderDropTarget.key)
    val scale by animateFloatAsState(
        targetValue = if (isHoveredDropTarget) 1.02f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "gdrive_row_drop_scale",
    )
    val containerColor by animateColorAsState(
        targetValue = when {
            isHoveredDropTarget -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
            isSelected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
            else -> MaterialTheme.colorScheme.surfaceContainerLow
        },
        label = "gdrive_row_bg",
    )

    val dateLabel = remember(entry.modifiedTimeMs) {
        if (entry.modifiedTimeMs > 0L) {
            SimpleDateFormat("d MMM yyyy", Locale.getDefault()).format(Date(entry.modifiedTimeMs))
        } else {
            ""
        }
    }
    val tint = if (entry.isFolder) {
        MaterialTheme.colorScheme.primary
    } else {
        fileTypeAccent(entry.fileType)
    }

    val interactionModifier = if (dragEnabled) {
        Modifier
            .clickable(onClick = onClick)
            .pointerInput(entry.id, dragEnabled) {
                detectDragGesturesAfterLongPress(
                    onDragStart = { localOffset ->
                        val coords = rowCoords
                        val rootPos = if (coords != null && coords.isAttached) {
                            coords.positionInRoot() + localOffset
                        } else {
                            localOffset
                        }
                        controller.startDriveDrag(currentBatchProvider(), rootPos)
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        controller.updateDrag(dragAmount)
                    },
                    onDragEnd = {
                        controller.endDriveDrag { entries, target ->
                            currentOnDrop(entries, target)
                        }
                    },
                    onDragCancel = { controller.cancelDrag() },
                )
            }
    } else {
        Modifier.combinedClickable(
            onClick = onClick,
            onLongClick = onToggleSelect,
        )
    }

    Surface(
        color = containerColor,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            width = if (isHoveredDropTarget) 2.dp else if (isSelected) 1.5.dp else 1.dp,
            color = when {
                isHoveredDropTarget || isSelected -> MaterialTheme.colorScheme.primary
                else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
            },
        ),
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .alpha(if (isBeingDragged) 0.35f else 1f)
            .onGloballyPositioned { coords ->
                rowCoords = coords
                if (dragEnabled && folderDropTarget != null && coords.isAttached) {
                    controller.registerTarget(folderDropTarget, coords.boundsInRoot())
                }
            }
            .clip(RoundedCornerShape(14.dp))
            .then(interactionModifier)
            .testTag("gdrive_entry_${entry.id}"),
    ) {
        val haptics = LocalHapticFeedback.current
        val iconBadgeBg by animateColorAsState(
            targetValue = if (isSelected) MaterialTheme.colorScheme.primary else tint.copy(alpha = 0.14f),
            label = "gdrive_icon_badge_bg",
        )
        val iconBadgeScale by animateFloatAsState(
            targetValue = if (isSelected) 1.06f else 1f,
            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
            label = "gdrive_icon_badge_scale",
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 8.dp, end = 4.dp, top = 5.dp, bottom = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .clickable(
                        onClickLabel = if (isSelected) "Odznacz ${entry.name}" else "Zaznacz ${entry.name}",
                    ) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onToggleSelect()
                    }
                    .testTag("gdrive_icon_select_${entry.id}"),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .scale(iconBadgeScale)
                        .clip(RoundedCornerShape(11.dp))
                        .background(iconBadgeBg),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = when {
                            isSelected -> Icons.Rounded.CheckCircle
                            isHoveredDropTarget && entry.isFolder -> Icons.Rounded.FolderOpen
                            entry.isFolder -> Icons.Rounded.Folder
                            else -> fileTypeIcon(entry.fileType)
                        },
                        contentDescription = if (isSelected) "Zaznaczono" else entry.fileType.label,
                        tint = if (isSelected) MaterialTheme.colorScheme.onPrimary else tint,
                        modifier = Modifier.size(21.dp),
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Text(
                        text = entry.name,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (entry.starred) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = "Oznaczone gwiazdką",
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = if (isHoveredDropTarget) {
                        "Upuść, aby przenieść lub skopiować do ${entry.name}"
                    } else {
                        buildString {
                            if (entry.isFolder) {
                                append("Folder")
                            } else if (entry.isGoogleWorkspaceDoc) {
                                append("Google Workspace")
                            } else if (entry.sizeBytes > 0L) {
                                append(formatFileSize(entry.sizeBytes))
                            } else {
                                append(entry.fileType.label)
                            }
                            if (dateLabel.isNotBlank()) {
                                append(" · ")
                                append(dateLabel)
                            }
                        }
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isHoveredDropTarget) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            IconButton(
                onClick = onOpenOptions,
                modifier = Modifier.testTag("gdrive_entry_more_${entry.id}"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.MoreVert,
                    contentDescription = "Opcje dla ${entry.name}",
                )
            }
        }
    }
}

@Composable
private fun DisconnectedDriveDiskView(
    state: GoogleDriveUiState,
    localFolderLabel: String,
    currentFolder: File,
    onConnectDisk: () -> Unit,
    onOpenDriveApp: () -> Unit,
    onPickSendViaApp: () -> Unit,
    onPickImportViaSaf: () -> Unit,
    onPickOpenInViewer: () -> Unit,
    onSendCurrentFolderAsZip: () -> Unit,
    onSendCurrentFolderFiles: () -> Unit,
    onClearRecent: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("gdrive_disconnected_panel"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(key = "gdrive_connect_hero") {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.24f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.size(52.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.AddToDrive,
                                    contentDescription = "Zewnętrzny Dysk Google",
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(28.dp),
                                )
                            }
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = "Dysk Google",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                )
                                Surface(
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    shape = CircleShape,
                                ) {
                                    Text(
                                        text = "Dysk zewnętrzny",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    )
                                }
                            }
                            Text(
                                text = "Zamontuj Dysk Google bezpośrednio w Folio jak dysk zewnętrzny — przeglądaj Mój dysk, Udostępnione, Oznaczone gwiazdką i Kosz, wyświetlaj podgląd i drukuj, kopiuj/przenoś foldery między dyskami, przeciągaj i upuszczaj oraz rozwiązuj duplikaty opcjami Pomiń wszystkie lub Nadpisz wszystkie.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    Button(
                        onClick = onConnectDisk,
                        enabled = !state.isConnecting && !state.isBusy,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("gdrive_mount_disk_button"),
                    ) {
                        if (state.isConnecting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary,
                            )
                            Spacer(Modifier.width(10.dp))
                            Text("Montowanie Dysku Google…", fontWeight = FontWeight.SemiBold)
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.CloudDone,
                                contentDescription = "Zamontuj Dysk Google jako dysk zewnętrzny",
                                modifier = Modifier.size(19.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Zaloguj się i zamontuj Dysk Google",
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }

        if (!state.error.isNullOrBlank()) {
            item(key = "gdrive_runtime_error") {
                DriveErrorCard(message = state.error)
            }
        }

        if (state.isAuthConfigError) {
            item(key = "gdrive_oauth_setup_guide") {
                DriveAndroidOAuthSetupCard(
                    packageName = state.installedPackageName,
                    sha1Fingerprint = state.installedApkSha1,
                    isConnecting = state.isConnecting,
                    onRetryConnect = onConnectDisk,
                )
            }
        }

        item(key = "gdrive_quick_tools_card") {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "Szybkie narzędzia Dysku",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerHighest,
                            shape = CircleShape,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(13.dp),
                                )
                                Text(
                                    text = if (state.isDriveAppInstalled) "Bez konfiguracji" else "Selektor systemowy",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                    Text(
                        text = "Importuj do „$localFolderLabel”, otwieraj pliki z Dysku w przeglądarce Folio lub wysyłaj pliki przez aplikację Dysk Google na telefonie.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FilledTonalButton(
                            onClick = onPickImportViaSaf,
                            enabled = !state.isBusy,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("gdrive_import_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CloudDownload,
                                contentDescription = "Importuj z Dysku Google",
                                modifier = Modifier.size(17.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Importuj", maxLines = 1)
                        }
                        FilledTonalButton(
                            onClick = onPickSendViaApp,
                            enabled = !state.isBusy,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("gdrive_send_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CloudUpload,
                                contentDescription = "Wyślij pliki na Dysk Google",
                                modifier = Modifier.size(17.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Wyślij pliki", maxLines = 1)
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(
                            onClick = onPickOpenInViewer,
                            enabled = !state.isBusy,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("gdrive_open_viewer_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Visibility,
                                contentDescription = "Otwórz plik z Dysku Google w podglądzie Folio",
                                modifier = Modifier.size(17.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Otwórz podgląd", maxLines = 1)
                        }
                        if (state.isDriveAppInstalled) {
                            OutlinedButton(
                                onClick = onOpenDriveApp,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("gdrive_open_app_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                    contentDescription = "Otwórz aplikację Dysk Google",
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("Aplikacja Dysk", maxLines = 1)
                            }
                        }
                    }
                }
            }
        }

        if (currentFolder.exists() && currentFolder.isDirectory) {
            item(key = "gdrive_folder_backup_card") {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FolderOpen,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = "Bieżący folder · $localFolderLabel",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Text(
                            text = "Utwórz kopię zapasową folderu „$localFolderLabel” bezpośrednio na Dysku Google jako archiwum ZIP lub pojedyncze pliki.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OutlinedButton(
                                onClick = onSendCurrentFolderAsZip,
                                enabled = !state.isBusy,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("gdrive_zip_folder_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.FolderZip,
                                    contentDescription = "Wyślij bieżący folder jako ZIP na Dysk Google",
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("Spakuj i wyślij", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            OutlinedButton(
                                onClick = onSendCurrentFolderFiles,
                                enabled = !state.isBusy,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("gdrive_send_folder_files_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CloudUpload,
                                    contentDescription = "Wyślij pojedyncze pliki folderu na Dysk Google",
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("Wyślij pliki", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }

        if (state.recentTransfers.isNotEmpty()) {
            item(key = "gdrive_recent_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Ostatnia aktywność",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                    TextButton(
                        onClick = onClearRecent,
                        modifier = Modifier.testTag("gdrive_clear_recent_button"),
                    ) {
                        Text("Wyczyść")
                    }
                }
            }
            items(state.recentTransfers.take(8), key = { it.id }) { record ->
                DriveTransferHistoryRow(record = record)
            }
        }
    }
}

@Composable
private fun DriveAndroidOAuthSetupCard(
    packageName: String,
    sha1Fingerprint: String,
    isConnecting: Boolean,
    onRetryConnect: () -> Unit,
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var copiedField by remember { mutableStateOf<String?>(null) }

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("gdrive_oauth_setup_card"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Key,
                    contentDescription = "Konfiguracja OAuth Android w Google Cloud",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = "Jednorazowa konfiguracja klienta OAuth Android",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Text(
                text = "Aby zamontować Dysk Google bezpośrednio w Folio, zarejestruj identyfikator klienta OAuth 2.0 dla Androida w projekcie Google Cloud Console z dokładnymi wartościami tego pliku APK, włącz interfejs Google Drive API i dodaj swoje konto Google w sekcji OAuth Consent Screen → Test users (lub opublikuj aplikację).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            OAuthCopyFieldRow(
                label = "Nazwa pakietu",
                value = packageName.ifBlank { "Niedostępna" },
                copied = copiedField == "pkg",
                onCopy = {
                    if (packageName.isNotBlank()) {
                        clipboard.setText(AnnotatedString(packageName))
                        copiedField = "pkg"
                    }
                },
                testTag = "gdrive_copy_package_button",
            )

            OAuthCopyFieldRow(
                label = "Odcisk SHA-1 podpisu APK",
                value = sha1Fingerprint.ifBlank { "Niedostępny" },
                copied = copiedField == "sha1",
                onCopy = {
                    if (sha1Fingerprint.isNotBlank()) {
                        clipboard.setText(AnnotatedString(sha1Fingerprint))
                        copiedField = "sha1"
                    }
                },
                testTag = "gdrive_copy_sha1_button",
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        runCatching {
                            context.startActivity(
                                Intent(
                                    Intent.ACTION_VIEW,
                                    Uri.parse("https://google.com"),
                                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                            )
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("gdrive_open_cloud_credentials_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = "Otwórz dane uwierzytelniające Google Cloud",
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(5.dp))
                    Text("Dane Cloud", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = {
                        runCatching {
                            context.startActivity(
                                Intent(
                                    Intent.ACTION_VIEW,
                                    Uri.parse("https://google.com"),
                                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                            )
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("gdrive_open_drive_api_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = "Włącz Google Drive API",
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(5.dp))
                    Text("Drive API", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }

            Button(
                onClick = onRetryConnect,
                enabled = !isConnecting,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("gdrive_retry_mount_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "Ponów montowanie Dysku Google",
                    modifier = Modifier.size(17.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text("Ponów logowanie i montowanie", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun OAuthCopyFieldRow(
    label: String,
    value: String,
    copied: Boolean,
    onCopy: () -> Unit,
    testTag: String,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                    fontWeight = FontWeight.Medium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            FilledTonalButton(
                onClick = onCopy,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag(testTag),
            ) {
                Icon(
                    imageVector = if (copied) Icons.Rounded.CheckCircle else Icons.Rounded.ContentCopy,
                    contentDescription = "Kopiuj: $label",
                    modifier = Modifier.size(15.dp),
                )
                Spacer(Modifier.width(4.dp))
                Text(if (copied) "Skopiowano" else "Kopiuj", style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
private fun DriveErrorCard(message: String) {
    Surface(
        color = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.ErrorOutline,
                contentDescription = "Błąd Dysku Google",
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun DriveTransferHistoryRow(record: DriveTransferRecord) {
    val timeLabel = remember(record.timestampMs) {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(record.timestampMs))
    }
    val isSent = record.direction == DriveTransferDirection.SENT

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = if (isSent) Icons.Rounded.CloudUpload else Icons.Rounded.CloudDownload,
                contentDescription = if (isSent) "Wysłano" else "Pobrano",
                tint = if (isSent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(18.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = record.title,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = record.subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = timeLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

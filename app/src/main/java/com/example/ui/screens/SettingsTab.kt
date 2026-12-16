package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AppSettingsAlt
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DashboardCustomize
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.FolderSpecial
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.example.data.DefaultFileManagerHelper
import com.example.data.RootAvailability
import com.example.data.RootStatus
import com.example.model.FilesTabConfig
import com.example.model.SortOption
import com.example.model.ThemeConfig
import com.example.model.ThemePreset
import com.example.model.ViewMode
import com.example.ui.theme.folioIconTint
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class SettingsSubmenu {
    NONE,
    THEME,
    FILES_TAB,
    ROOT,
}

@Composable
fun SettingsTab(
    themeConfig: ThemeConfig,
    filesTabConfig: FilesTabConfig,
    viewMode: ViewMode,
    sortOption: SortOption,
    settingsLastSavedAt: Long,
    hasSavedSettingsSnapshot: Boolean,
    activeSubmenu: SettingsSubmenu,
    onSelectSubmenu: (SettingsSubmenu) -> Unit,
    dragAndDropEnabled: Boolean,
    showQuickShelf: Boolean,
    recycleBinEnabled: Boolean,
    backgroundFileOpsEnabled: Boolean,
    appLoggingEnabled: Boolean,
    appLogCount: Int,
    pinnedFoldersEnabled: Boolean,
    storageCleanerEnabled: Boolean,
    fileInspectorEnabled: Boolean,
    showHiddenFiles: Boolean,
    showFolderSizes: Boolean,
    showFileTimestamps: Boolean,
    rootModeEnabled: Boolean = false,
    rootStatus: RootStatus = RootStatus(),
    isCheckingRoot: Boolean = false,
    onUpdateTheme: ((ThemeConfig) -> ThemeConfig) -> Unit,
    onResetTheme: () -> Unit,
    onUpdateFilesTab: ((FilesTabConfig) -> FilesTabConfig) -> Unit,
    onResetFilesTab: () -> Unit,
    onSaveAllSettings: () -> Unit,
    onRestoreSavedSettings: () -> Unit,
    onExportSettings: () -> Unit,
    onImportSettings: () -> Unit,
    onSetViewMode: (ViewMode) -> Unit,
    onSetSortOption: (SortOption) -> Unit,
    onToggleDragAndDrop: (Boolean) -> Unit,
    onToggleQuickShelf: () -> Unit,
    onToggleRecycleBin: (Boolean) -> Unit,
    onToggleBackgroundFileOps: (Boolean) -> Unit,
    onToggleAppLogging: (Boolean) -> Unit,
    onOpenAppLogs: () -> Unit,
    onTogglePinnedFolders: (Boolean) -> Unit,
    onToggleStorageCleaner: (Boolean) -> Unit,
    onToggleFileInspector: (Boolean) -> Unit,
    onToggleShowHiddenFiles: (Boolean) -> Unit,
    onToggleShowFolderSizes: (Boolean) -> Unit,
    onToggleShowFileTimestamps: (Boolean) -> Unit,
    onToggleRootMode: (Boolean) -> Unit = {},
    onTestRootAccess: () -> Unit = {},
    onOpenRootDrive: () -> Unit = {},
    onNotify: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    AnimatedContent(
        targetState = activeSubmenu,
        transitionSpec = {
            if (targetState != SettingsSubmenu.NONE) {
                (slideInHorizontally { it / 4 } + fadeIn()) togetherWith
                    (slideOutHorizontally { -it / 6 } + fadeOut())
            } else {
                (slideInHorizontally { -it / 4 } + fadeIn()) togetherWith
                    (slideOutHorizontally { it / 6 } + fadeOut())
            }
        },
        label = "settings_submenu_transition",
        modifier = modifier.fillMaxSize(),
    ) { submenu ->
        when (submenu) {
            SettingsSubmenu.THEME -> ThemeSettingsSubmenu(
                themeConfig = themeConfig,
                onUpdateTheme = onUpdateTheme,
                onSaveAllSettings = onSaveAllSettings,
                onResetTheme = onResetTheme,
                onBack = { onSelectSubmenu(SettingsSubmenu.NONE) },
            )

            SettingsSubmenu.FILES_TAB -> FilesTabSettingsSubmenu(
                config = filesTabConfig,
                viewMode = viewMode,
                sortOption = sortOption,
                dragAndDropEnabled = dragAndDropEnabled,
                showQuickShelf = showQuickShelf,
                pinnedFoldersEnabled = pinnedFoldersEnabled,
                showHiddenFiles = showHiddenFiles,
                showFolderSizes = showFolderSizes,
                showFileTimestamps = showFileTimestamps,
                onUpdateConfig = onUpdateFilesTab,
                onSetViewMode = onSetViewMode,
                onSetSortOption = onSetSortOption,
                onToggleQuickShelf = onToggleQuickShelf,
                onTogglePinnedFolders = onTogglePinnedFolders,
                onToggleShowHiddenFiles = onToggleShowHiddenFiles,
                onToggleShowFolderSizes = onToggleShowFolderSizes,
                onToggleShowFileTimestamps = onToggleShowFileTimestamps,
                onResetDefaults = onResetFilesTab,
                onBack = { onSelectSubmenu(SettingsSubmenu.NONE) },
            )

            SettingsSubmenu.ROOT -> RootSettingsSubmenu(
                rootModeEnabled = rootModeEnabled,
                rootStatus = rootStatus,
                isCheckingRoot = isCheckingRoot,
                onToggleRootMode = onToggleRootMode,
                onTestRootAccess = onTestRootAccess,
                onOpenRootDrive = onOpenRootDrive,
                onBack = { onSelectSubmenu(SettingsSubmenu.NONE) },
            )

            SettingsSubmenu.NONE -> SettingsMainMenu(
                themeConfig = themeConfig,
                filesTabConfig = filesTabConfig,
                viewMode = viewMode,
                settingsLastSavedAt = settingsLastSavedAt,
                hasSavedSettingsSnapshot = hasSavedSettingsSnapshot,
                onOpenThemeSubmenu = { onSelectSubmenu(SettingsSubmenu.THEME) },
                onOpenFilesTabSubmenu = { onSelectSubmenu(SettingsSubmenu.FILES_TAB) },
                onOpenRootSubmenu = { onSelectSubmenu(SettingsSubmenu.ROOT) },
                onSaveAllSettings = onSaveAllSettings,
                onRestoreSavedSettings = onRestoreSavedSettings,
                onExportSettings = onExportSettings,
                onImportSettings = onImportSettings,
                dragAndDropEnabled = dragAndDropEnabled,
                showQuickShelf = showQuickShelf,
                recycleBinEnabled = recycleBinEnabled,
                backgroundFileOpsEnabled = backgroundFileOpsEnabled,
                appLoggingEnabled = appLoggingEnabled,
                appLogCount = appLogCount,
                storageCleanerEnabled = storageCleanerEnabled,
                fileInspectorEnabled = fileInspectorEnabled,
                rootModeEnabled = rootModeEnabled,
                rootStatus = rootStatus,
                isCheckingRoot = isCheckingRoot,
                onToggleDragAndDrop = onToggleDragAndDrop,
                onToggleSelectionCheckboxes = { checked ->
                    onUpdateFilesTab { it.copy(showSelectionCheckboxes = checked) }
                },
                onToggleQuickShelf = onToggleQuickShelf,
                onToggleRecycleBin = onToggleRecycleBin,
                onToggleBackgroundFileOps = onToggleBackgroundFileOps,
                onToggleAppLogging = onToggleAppLogging,
                onOpenAppLogs = onOpenAppLogs,
                onToggleStorageCleaner = onToggleStorageCleaner,
                onToggleFileInspector = onToggleFileInspector,
                onNotify = onNotify,
            )
        }
    }
}

@Composable
private fun SettingsMainMenu(
    themeConfig: ThemeConfig,
    filesTabConfig: FilesTabConfig,
    viewMode: ViewMode,
    settingsLastSavedAt: Long,
    hasSavedSettingsSnapshot: Boolean,
    onOpenThemeSubmenu: () -> Unit,
    onOpenFilesTabSubmenu: () -> Unit,
    onOpenRootSubmenu: () -> Unit,
    onSaveAllSettings: () -> Unit,
    onRestoreSavedSettings: () -> Unit,
    onExportSettings: () -> Unit,
    onImportSettings: () -> Unit,
    dragAndDropEnabled: Boolean,
    showQuickShelf: Boolean,
    recycleBinEnabled: Boolean,
    backgroundFileOpsEnabled: Boolean,
    appLoggingEnabled: Boolean,
    appLogCount: Int,
    storageCleanerEnabled: Boolean,
    fileInspectorEnabled: Boolean,
    rootModeEnabled: Boolean,
    rootStatus: RootStatus,
    isCheckingRoot: Boolean,
    onToggleDragAndDrop: (Boolean) -> Unit,
    onToggleSelectionCheckboxes: (Boolean) -> Unit,
    onToggleQuickShelf: () -> Unit,
    onToggleRecycleBin: (Boolean) -> Unit,
    onToggleBackgroundFileOps: (Boolean) -> Unit,
    onToggleAppLogging: (Boolean) -> Unit,
    onOpenAppLogs: () -> Unit,
    onToggleStorageCleaner: (Boolean) -> Unit,
    onToggleFileInspector: (Boolean) -> Unit,
    onNotify: (String) -> Unit,
) {
    val context = LocalContext.current
    var defaultManagerStatus by remember {
        mutableStateOf(DefaultFileManagerHelper.inspectStatus(context))
    }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        defaultManagerStatus = DefaultFileManagerHelper.inspectStatus(context)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("settings_tab"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // 1. Theme Studio Entry
        item(key = "theme_submenu_entry") {
            val styleLabel = if (themeConfig.useDynamicColor) {
                "Material You"
            } else {
                themeConfig.themeStyle.label
            }
            val summaryText = buildList {
                add(styleLabel)
                add(themeConfig.themeMode.label)
                if (themeConfig.amoledPureBlack) add("AMOLED")
                if (themeConfig.useCustomIconColor) add("Własne ikony")
                if (themeConfig.useCustomTextColor) add("Własny tekst")
            }.joinToString(" · ")

            val orbPrimary = if (themeConfig.useDynamicColor) {
                MaterialTheme.colorScheme.primary
            } else if (themeConfig.preset == ThemePreset.CUSTOM) {
                Color(themeConfig.customPrimaryArgb)
            } else {
                Color(themeConfig.preset.primaryArgb)
            }
            val orbSecondary = if (themeConfig.useDynamicColor) {
                MaterialTheme.colorScheme.secondary
            } else if (themeConfig.preset == ThemePreset.CUSTOM) {
                Color(themeConfig.customSecondaryArgb)
            } else {
                Color(themeConfig.preset.secondaryArgb)
            }
            val orbTertiary = if (themeConfig.useDynamicColor) {
                MaterialTheme.colorScheme.tertiary
            } else if (themeConfig.preset == ThemePreset.CUSTOM) {
                Color(themeConfig.customTertiaryArgb)
            } else {
                Color(themeConfig.preset.tertiaryArgb)
            }

            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                tonalElevation = 1.dp,
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.large)
                    .clickable(onClick = onOpenThemeSubmenu)
                    .testTag("settings_open_theme_submenu"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(MaterialTheme.shapes.medium)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Palette,
                            contentDescription = null,
                            tint = folioIconTint(MaterialTheme.colorScheme.primary),
                            modifier = Modifier.size(22.dp),
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Text(
                            text = "Studio motywów",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = summaryText,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    ThemePaletteOrb(
                        primary = orbPrimary,
                        secondary = orbSecondary,
                        tertiary = orbTertiary,
                        modifier = Modifier.size(26.dp),
                    )

                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = "Otwórz Studio motywów",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // 2. Files Tab Customization Submenu Entry
        item(key = "files_tab_submenu_entry") {
            val viewLabel = if (viewMode == ViewMode.LIST) "Lista" else "Siatka (${filesTabConfig.gridColumns.label})"
            val extras = buildList {
                add(viewLabel)
                add(filesTabConfig.listDensity.label)
                add("Ikony: ${filesTabConfig.iconSize.label}")
                if (filesTabConfig.showCategoryFilterBar) add("Pasek filtrów")
                if (filesTabConfig.showFolderSummaryBar) add("Podsumowanie")
            }.joinToString(" · ")

            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                tonalElevation = 1.dp,
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.large)
                    .clickable(onClick = onOpenFilesTabSubmenu)
                    .testTag("settings_open_files_tab_submenu"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(MaterialTheme.shapes.medium)
                            .background(MaterialTheme.colorScheme.secondaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DashboardCustomize,
                            contentDescription = null,
                            tint = folioIconTint(MaterialTheme.colorScheme.onSecondaryContainer),
                            modifier = Modifier.size(22.dp),
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Text(
                            text = "Dostosowanie zakładki Pliki",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = extras,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = "Otwórz dostosowanie zakładki Pliki",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        // 3. Root Explorer (Dedicated Submenu with Safety Warning & Instructions)
        item(key = "root_access_submenu_entry") {
            val rootSummary = when {
                isCheckingRoot -> "Sprawdzanie dostępu superużytkownika (su)…"
                rootModeEnabled && rootStatus.isGranted ->
                    "Włączony · ${rootStatus.managerName ?: "Superużytkownik"} (uid=0) · Ostrzeżenia i ustawienia"
                rootStatus.availability == RootAvailability.DENIED ->
                    "Odmowa dostępu · Dotknij, aby zobaczyć instrukcję i ponowić"
                rootStatus.availability == RootAvailability.NOT_ROOTED ->
                    "Brak roota · Dotknij, aby sprawdzić wymagania superużytkownika"
                else -> "Wyłączony · Dotknij, aby zobaczyć ostrzeżenia, instrukcję i opcje su"
            }

            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                tonalElevation = 1.dp,
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.large)
                    .clickable(onClick = onOpenRootSubmenu)
                    .testTag("settings_open_root_submenu"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(MaterialTheme.shapes.medium)
                            .background(
                                if (rootModeEnabled && rootStatus.isGranted) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f)
                                }
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AdminPanelSettings,
                            contentDescription = null,
                            tint = if (rootModeEnabled && rootStatus.isGranted) {
                                folioIconTint(MaterialTheme.colorScheme.primary)
                            } else {
                                MaterialTheme.colorScheme.error
                            },
                            modifier = Modifier.size(22.dp),
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Text(
                            text = "Eksplorator Root (Superużytkownik)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = rootSummary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = "Otwórz ustawienia Eksploratora Root",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // 3. Default File Manager
        item(key = "default_file_manager_card") {
            val status = defaultManagerStatus
            val badgeContainerColor = when {
                status.isFolioDefault -> MaterialTheme.colorScheme.primaryContainer
                status.hasOtherDefault -> MaterialTheme.colorScheme.tertiaryContainer
                else -> MaterialTheme.colorScheme.surfaceContainerHigh
            }
            val badgeContentColor = when {
                status.isFolioDefault -> MaterialTheme.colorScheme.onPrimaryContainer
                status.hasOtherDefault -> MaterialTheme.colorScheme.onTertiaryContainer
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            }
            val badgeText = when {
                status.isFolioDefault -> "Domyślna aplikacja aktywna"
                status.hasOtherDefault -> "Obecnie: ${status.currentDefaultLabel ?: "Inna aplikacja"}"
                else -> "Nie ustawiono jako domyślnej"
            }
            val helperText = when {
                status.isFolioDefault ->
                    "Zewnętrzne linki do folderów, pobrane pliki i powiadomienia USB otwierają się bezpośrednio w Folio."
                status.hasOtherDefault ->
                    "Dotknij poniżej, aby otworzyć informacje o aplikacji ${status.currentDefaultLabel ?: "obecnego menedżera"}, wyczyścić domyślne ustawienia, a potem wrócić i wybrać Folio → Zawsze."
                else ->
                    "Ustaw Folio do automatycznego otwierania folderów i dysków USB. Gdy Android zapyta, wybierz Folio i dotknij Zawsze."
            }

            SettingsSectionCard(
                icon = Icons.Rounded.FolderSpecial,
                title = "Domyślny menedżer plików",
                subtitle = "Ustaw Folio jako preferowaną aplikację dla folderów i USB",
            ) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = badgeContainerColor,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_default_file_manager_status"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = if (status.isFolioDefault) {
                                Icons.Rounded.CheckCircle
                            } else {
                                Icons.Rounded.Info
                            },
                            contentDescription = null,
                            tint = badgeContentColor,
                            modifier = Modifier.size(18.dp),
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = badgeText,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = badgeContentColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = helperText,
                                style = MaterialTheme.typography.bodySmall,
                                color = badgeContentColor.copy(alpha = 0.88f),
                            )
                        }
                    }
                }

                if (status.isFolioDefault) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FilledTonalButton(
                            onClick = {
                                DefaultFileManagerHelper.openFolioDefaultsSettings(context)
                                    .onSuccess(onNotify)
                                    .onFailure { onNotify(it.message ?: "Nie można otworzyć domyślnych ustawień Folio") }
                            },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("settings_folio_defaults_button"),
                        ) {
                            Icon(Icons.Rounded.AppSettingsAlt, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Domyślne Folio", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(
                            onClick = {
                                DefaultFileManagerHelper.openSystemDefaultAppsSettings(context)
                                    .onSuccess(onNotify)
                                    .onFailure { onNotify(it.message ?: "Nie można otworzyć ustawień domyślnych aplikacji") }
                            },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("settings_system_default_apps_button"),
                        ) {
                            Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Aplikacje domyślne", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                } else {
                    Button(
                        onClick = {
                            DefaultFileManagerHelper.triggerSetAsDefault(context, status)
                                .onSuccess(onNotify)
                                .onFailure { onNotify(it.message ?: "Nie można otworzyć wyboru domyślnego menedżera") }
                        },
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_set_default_file_manager_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FolderSpecial,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (status.hasOtherDefault) {
                                "Wyczyść domyślne (${status.currentDefaultLabel ?: "obecne"})"
                            } else {
                                "Ustaw Folio jako domyślną"
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(
                            onClick = {
                                DefaultFileManagerHelper.openSystemDefaultAppsSettings(context)
                                    .onSuccess(onNotify)
                                    .onFailure { onNotify(it.message ?: "Nie można otworzyć ustawień domyślnych aplikacji") }
                            },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("settings_system_default_apps_button"),
                        ) {
                            Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Aplikacje domyślne", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(
                            onClick = {
                                DefaultFileManagerHelper.openFolioDefaultsSettings(context)
                                    .onSuccess(onNotify)
                                    .onFailure { onNotify(it.message ?: "Nie można otworzyć domyślnych ustawień Folio") }
                            },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("settings_folio_defaults_button"),
                        ) {
                            Icon(Icons.Rounded.AppSettingsAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Domyślne Folio", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }

        // 4. Save All Settings, Snapshot & JSON Backup/Restore
        item(key = "save_all_settings_card") {
            val savedSubtitle = remember(settingsLastSavedAt) {
                if (settingsLastSavedAt > 0L) {
                    val fmt = SimpleDateFormat("d MMM yyyy · HH:mm", Locale.getDefault())
                    "Ostatni zapis: ${fmt.format(Date(settingsLastSavedAt))}"
                } else {
                    "Zapisz pełną migawkę motywu, układu i preferencji"
                }
            }
            SettingsSectionCard(
                icon = Icons.Rounded.Save,
                title = "Zapis i kopia ustawień",
                subtitle = savedSubtitle,
            ) {
                Button(
                    onClick = onSaveAllSettings,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_save_all_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Save,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Zapisz wszystkie ustawienia")
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilledTonalButton(
                        onClick = onRestoreSavedSettings,
                        enabled = hasSavedSettingsSnapshot,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("settings_restore_saved_button"),
                    ) {
                        Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("Przywróć", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    OutlinedButton(
                        onClick = onExportSettings,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("settings_export_json_button"),
                    ) {
                        Icon(Icons.Rounded.FileUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("Eksportuj", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    OutlinedButton(
                        onClick = onImportSettings,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("settings_import_json_button"),
                    ) {
                        Icon(Icons.Rounded.FileDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("Importuj", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }

        // 4. Gestures & Navigation
        item(key = "gestures_navigation_card") {
            SettingsSectionCard(
                icon = Icons.Rounded.TouchApp,
                title = "Gesty i zaznaczanie",
                subtitle = "Konfiguruj przeciąganie, pola wyboru i szybkie półki",
            ) {
                SettingsSwitchRow(
                    title = "Przeciągnij i upuść pliki",
                    subtitle = if (dragAndDropEnabled) {
                        "Przytrzymaj i przeciągaj pliki między folderami, USB oraz Dyskiem Google"
                    } else {
                        "Domyślnie wyłączone. Włącz, aby przeciągać pliki na foldery i paski szybkich akcji."
                    },
                    checked = dragAndDropEnabled,
                    onCheckedChange = onToggleDragAndDrop,
                    testTagName = "settings_drag_and_drop_switch",
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                SettingsSwitchRow(
                    title = "Pola wyboru przy plikach",
                    subtitle = if (filesTabConfig.showSelectionCheckboxes) {
                        "Pokazuj pola wyboru przy każdym pliku i folderze do szybkiego zaznaczania"
                    } else {
                        "Domyślnie ukryte. Dotknij ikony pliku, aby zaznaczyć, albo włącz pola wyboru."
                    },
                    checked = filesTabConfig.showSelectionCheckboxes,
                    onCheckedChange = onToggleSelectionCheckboxes,
                    testTagName = "settings_selection_checkboxes_switch",
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                SettingsSwitchRow(
                    title = "Szybka półka upuszczania",
                    subtitle = if (dragAndDropEnabled) {
                        "Pokazuj pasek skrótów folderów u góry zakładki Pliki"
                    } else {
                        "Włącz powyżej funkcję Przeciągnij i upuść, aby korzystać z półki"
                    },
                    checked = showQuickShelf && dragAndDropEnabled,
                    enabled = dragAndDropEnabled,
                    onCheckedChange = { onToggleQuickShelf() },
                    testTagName = "settings_quick_shelf_switch",
                )
            }
        }

        // 5. Storage, Safety & Tools
        item(key = "storage_tools_card") {
            SettingsSectionCard(
                icon = Icons.Rounded.Storage,
                title = "Pamięć, bezpieczeństwo i narzędzia",
                subtitle = "Transfery w tle, Kosz, czyszczenie oraz właściwości plików",
            ) {
                SettingsSwitchRow(
                    title = "Operacje na plikach w tle",
                    subtitle = if (backgroundFileOpsEnabled) {
                        "Minimalizuj kopiowanie, przenoszenie i przesyłanie do powiadomienia na pasku stanu"
                    } else {
                        "Transfery pozostają w oknie na pierwszym planie do zakończenia lub anulowania"
                    },
                    checked = backgroundFileOpsEnabled,
                    onCheckedChange = onToggleBackgroundFileOps,
                    testTagName = "settings_background_file_ops_switch",
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                SettingsSwitchRow(
                    title = "Kosz (auto-usuwanie po 30 dniach)",
                    subtitle = if (recycleBinEnabled) {
                        "Usunięte pliki trafiają do Kosza na 30 dni przed trwałym skasowaniem"
                    } else {
                        "Usunięte pliki są od razu trwale kasowane"
                    },
                    checked = recycleBinEnabled,
                    onCheckedChange = onToggleRecycleBin,
                    testTagName = "settings_recycle_bin_switch",
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                SettingsSwitchRow(
                    title = "Czyszczenie pamięci",
                    subtitle = if (storageCleanerEnabled) {
                        "Wyszukuj duplikaty plików, duże pliki i puste foldery w zakładce Pamięć"
                    } else {
                        "Wyłączone. Narzędzie czyszczenia jest ukryte w zakładce Pamięć."
                    },
                    checked = storageCleanerEnabled,
                    onCheckedChange = onToggleStorageCleaner,
                    testTagName = "settings_storage_cleaner_switch",
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                SettingsSwitchRow(
                    title = "Właściwości i sumy kontrolne",
                    subtitle = if (fileInspectorEnabled) {
                        "Podgląd dat, metadanych EXIF, parametrów multimediów, ścieżki oraz skrótów MD5/SHA-256"
                    } else {
                        "Wyłączone. Opcja Właściwości jest ukryta w menu plików."
                    },
                    checked = fileInspectorEnabled,
                    onCheckedChange = onToggleFileInspector,
                    testTagName = "settings_file_inspector_switch",
                )
            }
        }

        // 7. Diagnostics
        item(key = "diagnostics_card") {
            SettingsSectionCard(
                icon = Icons.Rounded.BugReport,
                title = "Diagnostyka",
                subtitle = "Logi techniczne chroniące prywatność (dane osobowe są ukrywane)",
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = "Dziennik aktywności diagnostycznej",
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Text(
                            text = if (appLoggingEnabled) {
                                "Rejestrowanie (zanonimizowane) · zdarzeń: $appLogCount"
                            } else {
                                "Wyłączone · zapisanych zdarzeń: $appLogCount"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = appLoggingEnabled,
                        onCheckedChange = onToggleAppLogging,
                        modifier = Modifier.testTag("settings_app_logging_switch"),
                    )
                }

                FilledTonalButton(
                    onClick = onOpenAppLogs,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_view_app_logs_button"),
                ) {
                    Icon(Icons.Rounded.ReceiptLong, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Otwórz dziennik diagnostyczny")
                }
            }
        }

        // 8. About Folio (Creator, Changelog & Copyright)
        item(key = "about_card") {
            SettingsAboutSection()
        }
    }
}

@Composable
internal fun SettingsSectionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    content: @Composable () -> Unit,
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .widthIn(max = 640.dp)
            .fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(MaterialTheme.shapes.small)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = folioIconTint(MaterialTheme.colorScheme.primary),
                        modifier = Modifier.size(20.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            content()
        }
    }
}

@Composable
internal fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTagName: String,
    enabled: Boolean = true,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.small)
            .clickable(enabled = enabled) { onCheckedChange(!checked) }
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = if (enabled) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f)
                },
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = if (enabled) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                },
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
            modifier = Modifier.testTag(testTagName),
        )
    }
}

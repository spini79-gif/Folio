package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckBoxOutlineBlank
import androidx.compose.material.icons.rounded.DashboardCustomize
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.FileIconSize
import com.example.model.FileListDensity
import com.example.model.FilesTabConfig
import com.example.model.GridColumnOption
import com.example.model.SortOption
import com.example.model.ViewMode
import com.example.ui.theme.FolderAmber
import com.example.ui.theme.ImageViolet
import com.example.ui.theme.PdfCrimson

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FilesTabSettingsSubmenu(
    config: FilesTabConfig,
    viewMode: ViewMode,
    sortOption: SortOption,
    dragAndDropEnabled: Boolean,
    showQuickShelf: Boolean,
    pinnedFoldersEnabled: Boolean,
    showHiddenFiles: Boolean,
    showFolderSizes: Boolean,
    showFileTimestamps: Boolean,
    onUpdateConfig: ((FilesTabConfig) -> FilesTabConfig) -> Unit,
    onSetViewMode: (ViewMode) -> Unit,
    onSetSortOption: (SortOption) -> Unit,
    onToggleQuickShelf: () -> Unit,
    onTogglePinnedFolders: (Boolean) -> Unit,
    onToggleShowHiddenFiles: (Boolean) -> Unit,
    onToggleShowFolderSizes: (Boolean) -> Unit,
    onToggleShowFileTimestamps: (Boolean) -> Unit,
    onResetDefaults: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("files_tab_settings_submenu"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item(key = "files_tab_live_preview") {
            FilesTabLivePreviewCard(
                config = config,
                viewMode = viewMode,
                showFolderSizes = showFolderSizes,
                showFileTimestamps = showFileTimestamps,
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth(),
            )
        }

        item(key = "files_layout_card") {
            SettingsSectionCard(
                icon = Icons.Rounded.DashboardCustomize,
                title = "Układ i rozmiar",
                subtitle = "Przełącz widok listy lub siatki, liczbę kolumn, odstępy i rozmiar ikon",
            ) {
                Text(
                    text = "Domyślny tryb widoku",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Medium,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ViewModeTile(
                        label = "Widok listy",
                        icon = Icons.AutoMirrored.Rounded.ViewList,
                        selected = viewMode == ViewMode.LIST,
                        onClick = { onSetViewMode(ViewMode.LIST) },
                        testTagName = "files_custom_view_list",
                        modifier = Modifier.weight(1f),
                    )
                    ViewModeTile(
                        label = "Widok siatki",
                        icon = Icons.Rounded.GridView,
                        selected = viewMode == ViewMode.GRID,
                        onClick = { onSetViewMode(ViewMode.GRID) },
                        testTagName = "files_custom_view_grid",
                        modifier = Modifier.weight(1f),
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                Text(
                    text = "Kolumny siatki",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Medium,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    GridColumnOption.entries.forEach { option ->
                        FilterChip(
                            selected = config.gridColumns == option,
                            onClick = { onUpdateConfig { it.copy(gridColumns = option) } },
                            label = { Text(option.label) },
                            modifier = Modifier.testTag("files_custom_grid_${option.name.lowercase()}"),
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                Text(
                    text = "Gęstość wierszy i kart",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Medium,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    FileListDensity.entries.forEach { density ->
                        FilterChip(
                            selected = config.listDensity == density,
                            onClick = { onUpdateConfig { it.copy(listDensity = density) } },
                            label = { Text(density.label) },
                            modifier = Modifier.testTag("files_custom_density_${density.name.lowercase()}"),
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                Text(
                    text = "Rozmiar ikon na liście",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Medium,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    FileIconSize.entries.forEach { iconSize ->
                        FilterChip(
                            selected = config.iconSize == iconSize,
                            onClick = { onUpdateConfig { it.copy(iconSize = iconSize) } },
                            label = { Text(iconSize.label) },
                            modifier = Modifier.testTag("files_custom_icon_${iconSize.name.lowercase()}"),
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                Text(
                    text = "Liczba wierszy nazwy pliku",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Medium,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    listOf(1 to "1 wiersz (skrócona)", 2 to "2 wiersze (zawijana)").forEach { (lines, label) ->
                        FilterChip(
                            selected = config.maxNameLines == lines,
                            onClick = { onUpdateConfig { it.copy(maxNameLines = lines) } },
                            label = { Text(label) },
                            modifier = Modifier.testTag("files_custom_lines_$lines"),
                        )
                    }
                }
            }
        }

        item(key = "files_bars_card") {
            SettingsSectionCard(
                icon = Icons.Rounded.ViewAgenda,
                title = "Widoczne paski i przyciski",
                subtitle = "Wybierz, które paski narzędzi i przyciski mają być widoczne w zakładce Pliki",
            ) {
                SettingsSwitchRow(
                    title = "Pasek wyboru dysku",
                    subtitle = "Pokazuj przyciski pamięci wewnętrznej i dysków USB nad folderami",
                    checked = config.showDriveBar,
                    onCheckedChange = { checked -> onUpdateConfig { it.copy(showDriveBar = checked) } },
                    testTagName = "files_custom_drive_bar_switch",
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                SettingsSwitchRow(
                    title = "Pasek ścieżki folderów",
                    subtitle = "Pokazuj klikalną ścieżkę katalogów do szybkiego powrotu wyżej",
                    checked = config.showBreadcrumbs,
                    onCheckedChange = { checked -> onUpdateConfig { it.copy(showBreadcrumbs = checked) } },
                    testTagName = "files_custom_breadcrumbs_switch",
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                SettingsSwitchRow(
                    title = "Pasek szybkich filtrów typu",
                    subtitle = "Pokazuj filtry (Foldery, Obrazy, Wideo, Audio, Dokumenty, Archiwa)",
                    checked = config.showCategoryFilterBar,
                    onCheckedChange = { checked -> onUpdateConfig { it.copy(showCategoryFilterBar = checked) } },
                    testTagName = "files_custom_filter_bar_switch",
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                SettingsSwitchRow(
                    title = "Pasek podsumowania folderu",
                    subtitle = "Wyświetlaj liczbę folderów, plików i łączny rozmiar u góry",
                    checked = config.showFolderSummaryBar,
                    onCheckedChange = { checked -> onUpdateConfig { it.copy(showFolderSummaryBar = checked) } },
                    testTagName = "files_custom_summary_bar_switch",
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                SettingsSwitchRow(
                    title = "Pływający przycisk „+ Dodaj”",
                    subtitle = "Pokazuj przycisk do tworzenia folderów, notatek i importu plików",
                    checked = config.showAddFab,
                    onCheckedChange = { checked -> onUpdateConfig { it.copy(showAddFab = checked) } },
                    testTagName = "files_custom_add_fab_switch",
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                SettingsSwitchRow(
                    title = "Szybka półka upuszczania",
                    subtitle = if (dragAndDropEnabled) {
                        "Pokazuj górny pasek folderów do szybkiego przenoszenia przeciąganiem"
                    } else {
                        "Włącz Przeciągnij i upuść w Ustawieniach, aby używać szybkiej półki"
                    },
                    checked = showQuickShelf && dragAndDropEnabled,
                    enabled = dragAndDropEnabled,
                    onCheckedChange = { onToggleQuickShelf() },
                    testTagName = "files_custom_quick_shelf_switch",
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                SettingsSwitchRow(
                    title = "Przypięte foldery i zakładki",
                    subtitle = "Pokazuj pasek przypiętych folderów oraz ikony przypięcia",
                    checked = pinnedFoldersEnabled,
                    onCheckedChange = onTogglePinnedFolders,
                    testTagName = "files_custom_pinned_folders_switch",
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                Text(
                    text = "Ikony akcji na górnym pasku",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Medium,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    FilterChip(
                        selected = config.showToolbarSearch,
                        onClick = { onUpdateConfig { it.copy(showToolbarSearch = !it.showToolbarSearch) } },
                        label = { Text("Szukaj") },
                        modifier = Modifier.testTag("files_custom_toolbar_search"),
                    )
                    FilterChip(
                        selected = config.showToolbarViewToggle,
                        onClick = { onUpdateConfig { it.copy(showToolbarViewToggle = !it.showToolbarViewToggle) } },
                        label = { Text("Lista / Siatka") },
                        modifier = Modifier.testTag("files_custom_toolbar_view"),
                    )
                    FilterChip(
                        selected = config.showToolbarSort,
                        onClick = { onUpdateConfig { it.copy(showToolbarSort = !it.showToolbarSort) } },
                        label = { Text("Sortuj") },
                        modifier = Modifier.testTag("files_custom_toolbar_sort"),
                    )
                }
            }
        }
        item(key = "files_item_details_card") {
            SettingsSectionCard(
                icon = Icons.Rounded.Tune,
                title = "Szczegóły i styl elementów",
                subtitle = "Dopasuj informacje widoczne na każdym wierszu i karcie pliku",
            ) {
                SettingsSwitchRow(
                    title = "Zawsze pokazuj pola wyboru",
                    subtitle = if (config.showSelectionCheckboxes) {
                        "Pola wyboru pozostają widoczne do szybkiego zaznaczania jednym dotknięciem"
                    } else {
                        "Czystszy wygląd — przesuń wiersz w prawo, aby rozpocząć zaznaczanie"
                    },
                    checked = config.showSelectionCheckboxes,
                    onCheckedChange = { checked -> onUpdateConfig { it.copy(showSelectionCheckboxes = checked) } },
                    testTagName = "files_custom_checkboxes_switch",
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                SettingsSwitchRow(
                    title = "Pokazuj rozszerzenia plików",
                    subtitle = "Wyświetlaj końcówki takie jak .pdf, .jpg, .mp4 i .zip w nazwach plików",
                    checked = config.showFileExtensions,
                    onCheckedChange = { checked -> onUpdateConfig { it.copy(showFileExtensions = checked) } },
                    testTagName = "files_custom_extensions_switch",
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                SettingsSwitchRow(
                    title = "Pokazuj etykiety typu pliku",
                    subtitle = "Wyświetlaj oznaczenia takie jak PDF, OBRAZ lub ARCHIWUM w podtytule",
                    checked = config.showFileTypeBadge,
                    onCheckedChange = { checked -> onUpdateConfig { it.copy(showFileTypeBadge = checked) } },
                    testTagName = "files_custom_type_badge_switch",
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                SettingsSwitchRow(
                    title = "Pokazuj rozmiary plików",
                    subtitle = "Wyświetlaj rozmiar pliku bezpośrednio pod jego nazwą",
                    checked = config.showFileSizes,
                    onCheckedChange = { checked -> onUpdateConfig { it.copy(showFileSizes = checked) } },
                    testTagName = "files_custom_file_sizes_switch",
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                SettingsSwitchRow(
                    title = "Obliczaj rozmiary folderów",
                    subtitle = "Wyliczaj i wyświetlaj łączny rozmiar folderów obok liczby elementów",
                    checked = showFolderSizes,
                    onCheckedChange = onToggleShowFolderSizes,
                    testTagName = "files_custom_folder_sizes_switch",
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                SettingsSwitchRow(
                    title = "Pokazuj daty modyfikacji na listach",
                    subtitle = if (showFileTimestamps) {
                        "Daty modyfikacji są widoczne przy plikach i folderach oraz we Właściwościach"
                    } else {
                        "Ukryte na listach — pełną datę i godzinę sprawdzisz we Właściwościach"
                    },
                    checked = showFileTimestamps,
                    onCheckedChange = onToggleShowFileTimestamps,
                    testTagName = "files_custom_timestamps_switch",
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                SettingsSwitchRow(
                    title = "Miniatury zdjęć",
                    subtitle = "Wyświetlaj podgląd zdjęć bezpośrednio na wierszach i kafelkach siatki",
                    checked = config.showImageThumbnails,
                    onCheckedChange = { checked -> onUpdateConfig { it.copy(showImageThumbnails = checked) } },
                    testTagName = "files_custom_thumbnails_switch",
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                SettingsSwitchRow(
                    title = "Obramowania kart",
                    subtitle = "Rysuj delikatne ramki wokół każdego wiersza i karty pliku",
                    checked = config.showItemBorders,
                    onCheckedChange = { checked -> onUpdateConfig { it.copy(showItemBorders = checked) } },
                    testTagName = "files_custom_borders_switch",
                )
            }
        }

        item(key = "files_sorting_card") {
            SettingsSectionCard(
                icon = Icons.AutoMirrored.Rounded.Sort,
                title = "Sortowanie i widoczność",
                subtitle = "Ustaw kolejność elementów oraz widoczność ukrytych plików systemowych",
            ) {
                Text(
                    text = "Domyślne sortowanie",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Medium,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    SortOption.entries.forEach { option ->
                        FilterChip(
                            selected = sortOption == option,
                            onClick = { onSetSortOption(option) },
                            label = { Text(option.label) },
                            modifier = Modifier.testTag("files_custom_sort_${option.name.lowercase()}"),
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                SettingsSwitchRow(
                    title = "Trzymaj foldery na górze",
                    subtitle = if (config.foldersFirst) {
                        "Foldery pozostają zgrupowane nad plikami niezależnie od sortowania"
                    } else {
                        "Mieszaj foldery i pliki ściśle według wybranego sortowania"
                    },
                    checked = config.foldersFirst,
                    onCheckedChange = { checked -> onUpdateConfig { it.copy(foldersFirst = checked) } },
                    testTagName = "files_custom_folders_first_switch",
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                SettingsSwitchRow(
                    title = "Pokazuj ukryte pliki (z kropką)",
                    subtitle = "Uwzględniaj pliki i foldery zaczynające się od kropki (.), np. .nomedia",
                    checked = showHiddenFiles,
                    onCheckedChange = onToggleShowHiddenFiles,
                    testTagName = "files_custom_hidden_files_switch",
                )
            }
        }

        item(key = "files_reset_button") {
            OutlinedButton(
                onClick = onResetDefaults,
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("files_custom_reset_button"),
            ) {
                Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Przywróć domyślne ustawienia zakładki Pliki")
            }
        }
    }
}

@Composable
private fun ViewModeTile(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    testTagName: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = modifier
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .testTag(testTagName),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun FilesTabLivePreviewCard(
    config: FilesTabConfig,
    viewMode: ViewMode,
    showFolderSizes: Boolean,
    showFileTimestamps: Boolean,
    modifier: Modifier = Modifier,
) {
    val previewSpacing = when (config.listDensity) {
        FileListDensity.COMPACT -> 4.dp
        FileListDensity.COMFORTABLE -> 7.dp
        FileListDensity.SPACIOUS -> 11.dp
    }
    val previewPad = when (config.listDensity) {
        FileListDensity.COMPACT -> 5.dp
        FileListDensity.COMFORTABLE -> 8.dp
        FileListDensity.SPACIOUS -> 11.dp
    }
    val previewIconSize = when (config.iconSize) {
        FileIconSize.SMALL -> 24.dp
        FileIconSize.MEDIUM -> 30.dp
        FileIconSize.LARGE -> 36.dp
    }

    val sampleItems = listOf(
        Triple("Projekty", true, FolderAmber),
        Triple(if (config.showFileExtensions) "Raport_kwartalny.pdf" else "Raport_kwartalny", false, PdfCrimson),
        Triple(if (config.showFileExtensions) "Zachod_slonca.jpg" else "Zachod_slonca", false, ImageViolet),
    )

    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier,
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "PODGLĄD ZAKŁADKI PLIKI",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "${if (viewMode == ViewMode.LIST) "Lista" else "Siatka · ${config.gridColumns.label}"} · ${config.listDensity.label}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                if (config.showDriveBar) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                        ) {
                            Text(
                                text = "Pamięć wewnętrzna",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                    }
                }

                if (config.showBreadcrumbs) {
                    Text(
                        text = "Pamięć wewnętrzna  ›  Pobrane",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                if (config.showCategoryFilterBar) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Wszystkie", "Foldery", "Obrazy", "Dok.").forEachIndexed { idx, chip ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (idx == 0) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            ) {
                                Text(
                                    text = chip,
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                )
                            }
                        }
                    }
                }

                if (config.showFolderSummaryBar) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "1 folder · 2 pliki · 6,4 MB",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }

                if (viewMode == ViewMode.LIST) {
                    Column(verticalArrangement = Arrangement.spacedBy(previewSpacing)) {
                        sampleItems.forEachIndexed { idx, (name, isDir, accent) ->
                            val icon = when (idx) {
                                0 -> Icons.Rounded.Folder
                                1 -> Icons.Rounded.PictureAsPdf
                                else -> Icons.Rounded.Image
                            }
                            val sub = if (isDir) {
                                buildList {
                                    add("8 elementów")
                                    if (showFolderSizes && config.showFileSizes) add("14,2 MB")
                                    if (showFileTimestamps) add("2 gru")
                                }.joinToString(" · ")
                            } else {
                                buildList {
                                    if (config.showFileTypeBadge) add(if (idx == 1) "PDF" else "OBRAZ")
                                    if (config.showFileSizes) add(if (idx == 1) "2,1 MB" else "4,3 MB")
                                    if (showFileTimestamps) add("2 gru")
                                }.joinToString(" · ")
                            }

                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = MaterialTheme.colorScheme.surface,
                                border = if (config.showItemBorders) {
                                    BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                } else {
                                    null
                                },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = previewPad),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    if (config.showSelectionCheckboxes) {
                                        Icon(
                                            Icons.Rounded.CheckBoxOutlineBlank,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(previewIconSize)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(accent.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = null,
                                            tint = accent,
                                            modifier = Modifier.size(previewIconSize * 0.56f),
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = name,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Medium,
                                            maxLines = config.maxNameLines,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        if (sub.isNotEmpty()) {
                                            Text(
                                                text = sub,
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
                    }
                } else {
                    val previewCols = (config.gridColumns.fixedCount ?: 2).coerceIn(2, 3)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(previewSpacing),
                    ) {
                        sampleItems.take(previewCols).forEachIndexed { idx, (name, isDir, accent) ->
                            val icon = when (idx) {
                                0 -> Icons.Rounded.Folder
                                1 -> Icons.Rounded.PictureAsPdf
                                else -> Icons.Rounded.Image
                            }
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = MaterialTheme.colorScheme.surface,
                                border = if (config.showItemBorders) {
                                    BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                } else {
                                    null
                                },
                                modifier = Modifier.weight(1f),
                            ) {
                                Column(
                                    modifier = Modifier.padding(8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(42.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(accent.copy(alpha = 0.14f)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
                                    }
                                    Text(
                                        text = name,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = config.maxNameLines,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (config.showAddFab) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(10.dp)
                        .size(28.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Rounded.Add,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
        }
    }
}

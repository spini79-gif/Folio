package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.RootAvailability
import com.example.data.RootStatus

@Composable
fun RootSettingsSubmenu(
    rootModeEnabled: Boolean,
    rootStatus: RootStatus,
    isCheckingRoot: Boolean,
    onToggleRootMode: (Boolean) -> Unit,
    onTestRootAccess: () -> Unit,
    onOpenRootDrive: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxSize()
            .testTag("root_settings_submenu"),
    ) {
        // 1. Safety Warning Card
        item(key = "root_safety_warning") {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.errorContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.35f)),
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth()
                    .testTag("root_warning_card"),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(MaterialTheme.shapes.medium)
                                .background(MaterialTheme.colorScheme.error.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WarningAmber,
                                contentDescription = "Ostrzeżenie bezpieczeństwa Root",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Używaj ostrożnie (Superużytkownik / uid=0)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                            )
                            Text(
                                text = "Zaawansowany dostęp systemowy wyłącznie dla urządzeń z rootem",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.85f),
                            )
                        }
                    }

                    Text(
                        text = "Eksplorator Root daje nieograniczony dostęp superużytkownika do /, /system, /vendor oraz /data. Modyfikowanie, przenoszenie lub usuwanie plików systemowych — albo ustawienie błędnych uprawnień (chmod/chown) — może spowodować awarie aplikacji, pętlę uruchamiania (bootloop) lub trwałą utratę danych.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                    )
                    Text(
                        text = "Usuwanie plików w katalogu Root (/) jest trwałe i pomija Kosz. Zawsze sprawdzaj ścieżki i wykonuj kopię zapasową ważnych plików przed wprowadzeniem zmian.",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                    )
                }
            }
        }

        // 2. Root Access Controls
        item(key = "root_access_controls") {
            SettingsSectionCard(
                icon = Icons.Rounded.AdminPanelSettings,
                title = "Dostęp superużytkownika",
                subtitle = "Zamontuj partycję Root (/) na pasku dysków w zakładce Pliki przez su",
            ) {
                val (statusLabel, statusBg, statusFg) = when {
                    isCheckingRoot -> Triple(
                        "Sprawdzanie su…",
                        MaterialTheme.colorScheme.secondaryContainer,
                        MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                    rootStatus.availability == RootAvailability.GRANTED -> Triple(
                        "Przyznano · ${rootStatus.managerName ?: "Superużytkownik"} (uid=0)",
                        MaterialTheme.colorScheme.primaryContainer,
                        MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    rootStatus.availability == RootAvailability.DENIED -> Triple(
                        "Odmowa dostępu superużytkownika",
                        MaterialTheme.colorScheme.errorContainer,
                        MaterialTheme.colorScheme.onErrorContainer,
                    )
                    rootStatus.availability == RootAvailability.NOT_ROOTED -> Triple(
                        "Brak roota (nie znaleziono su)",
                        MaterialTheme.colorScheme.surfaceContainerHighest,
                        MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    else -> Triple(
                        "Nie sprawdzono",
                        MaterialTheme.colorScheme.surfaceContainerHighest,
                        MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = statusBg,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_root_status_banner"),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            if (isCheckingRoot) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(14.dp),
                                    strokeWidth = 2.dp,
                                    color = statusFg,
                                )
                            }
                            Text(
                                text = statusLabel,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = statusFg,
                            )
                        }
                        val detail = rootStatus.suVersion?.let { "su: $it" }
                            ?: rootStatus.errorMessage
                            ?: "Obsługuje Magisk, KernelSU, APatch oraz SuperSU"
                        Text(
                            text = detail,
                            style = MaterialTheme.typography.bodySmall,
                            color = statusFg.copy(alpha = 0.85f),
                        )
                    }
                }

                SettingsSwitchRow(
                    title = "Włącz Eksplorator Root",
                    subtitle = if (rootModeEnabled && rootStatus.isGranted) {
                        "Dysk Root (/) jest aktywny w zakładce Pliki z pełnym dostępem su i narzędziami chmod/chown"
                    } else {
                        "Poproś o uprawnienia superużytkownika (su), aby zamontować Root (/) na pasku dysków"
                    },
                    checked = rootModeEnabled,
                    enabled = !isCheckingRoot,
                    onCheckedChange = onToggleRootMode,
                    testTagName = "settings_root_mode_switch",
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = onTestRootAccess,
                        enabled = !isCheckingRoot,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("settings_test_root_button"),
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Testuj Root", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    if (rootModeEnabled && rootStatus.isGranted) {
                        FilledTonalButton(
                            onClick = onOpenRootDrive,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("settings_open_root_button"),
                        ) {
                            Icon(Icons.Rounded.FolderOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Przeglądaj /", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }

        // 3. Usage Instructions Card
        item(key = "root_usage_instructions") {
            SettingsSectionCard(
                icon = Icons.Rounded.Info,
                title = "Instrukcja obsługi",
                subtitle = "Poradnik krok po kroku bezpiecznej pracy z plikami systemowymi",
            ) {
                RootInstructionStep(
                    number = "1",
                    title = "Zatwierdź monit superużytkownika",
                    body = "Włącz Eksplorator Root powyżej i przyznaj uprawnienia aplikacji Folio w Magisk, KernelSU, APatch lub SuperSU. Jeśli wcześniej odrzuciłeś prośbę, użyj przycisku Testuj Root.",
                )
                RootInstructionStep(
                    number = "2",
                    title = "Przełącz na Root (/) w zakładce Pliki",
                    body = "Dotknij przycisku Root (/) na pasku dysków w zakładce Pliki. Folio zapamiętuje ostatnio otwarty folder dla każdego dysku, więc możesz wygodnie kopiować dane między pamięcią wewnętrzną a Root.",
                )
                RootInstructionStep(
                    number = "3",
                    title = "Przemontuj partycje (R/O ↔ R/W)",
                    body = "Użyj banera montowania u góry katalogu głównego, aby przełączać tryb Tylko do odczytu / Odczyt-Zapis na partycjach obsługujących zapis. Partycje dynamiczne i EROFS w nowszych wersjach Androida mogą pozostać tylko do odczytu z poziomu jądra.",
                )
                RootInstructionStep(
                    number = "4",
                    title = "Edytuj uprawnienia i właściciela",
                    body = "Otwórz menu trzech kropek przy dowolnym pliku lub folderze i wybierz Uprawnienia (chmod / chown), aby podejrzeć lub zmienić zapis ósemkowy (np. 0644, 0755) oraz parę właściciel:grupa.",
                )
                RootInstructionStep(
                    number = "5",
                    title = "Wyłącz po zakończeniu pracy",
                    body = "Po zakończeniu zmian systemowych wyłącz tutaj Eksplorator Root, aby ukryć dysk Root (/) z paska dysków i uniknąć przypadkowych modyfikacji systemu.",
                )
            }
        }
    }
}

@Composable
private fun RootInstructionStep(
    number: String,
    title: String,
    body: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(MaterialTheme.shapes.small)
                .background(MaterialTheme.colorScheme.secondaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = number,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

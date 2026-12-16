package com.example.model

enum class FolioNotificationCategory(val label: String) {
    FILES("Pliki"),
    TRANSFER("Transfer"),
    ARCHIVE("Archiwum"),
    STORAGE("Pamięć i USB"),
    NETWORK("Sieć i chmura"),
    TRASH("Kosz"),
    SETTINGS("Ustawienia"),
}

enum class FolioNotificationSeverity {
    SUCCESS,
    INFO,
    WARNING,
    ERROR,
}

enum class NotificationGroupMode(val label: String) {
    TIME("Według czasu"),
    CATEGORY("Według kategorii"),
}

data class FolioNotificationItem(
    val id: Long,
    val title: String,
    val message: String,
    val category: FolioNotificationCategory,
    val severity: FolioNotificationSeverity,
    val timestampMs: Long = System.currentTimeMillis(),
    val isRead: Boolean = false,
    val actionLabel: String? = null,
    val isUndoable: Boolean = false,
)

object FolioNotificationClassifier {

    fun create(
        id: Long,
        rawMessage: String,
        hasUndo: Boolean = false,
    ): FolioNotificationItem {
        val cleanMsg = rawMessage.trim()
        val lower = cleanMsg.lowercase()

        val severity = when {
            lower.contains("failed") ||
                lower.contains("could not") ||
                lower.contains("unable to") ||
                lower.contains("error") ||
                lower.contains("not enough") ||
                lower.contains("invalid") ||
                lower.contains("błąd") ||
                lower.contains("nie udało") ||
                lower.contains("nie można") ||
                lower.contains("brak miejsca") ||
                lower.contains("nieprawidłow") -> FolioNotificationSeverity.ERROR
            lower.contains("cancelled") ||
                lower.contains("not mounted") ||
                lower.contains("already in progress") ||
                lower.contains("already at ") ||
                lower.contains("no writable") ||
                lower.contains("warning") ||
                lower.contains("anulowano") ||
                lower.contains("niezamontowan") ||
                lower.contains("ostrzeżenie") -> FolioNotificationSeverity.WARNING
            lower.contains("created") ||
                lower.contains("renamed") ||
                lower.contains("duplicated") ||
                lower.contains("restored") ||
                lower.contains("imported") ||
                lower.contains("exported") ||
                lower.contains("packed") ||
                lower.contains("extracted") ||
                lower.contains("mounted") ||
                lower.contains("unlocked") ||
                lower.contains("copied") ||
                lower.contains("moved") ||
                lower.contains("pasted") ||
                lower.contains("completed") ||
                lower.contains("saved") ||
                lower.contains("enabled") ||
                lower.contains("write ·") ||
                lower.contains("formatted") ||
                lower.contains("emptied") ||
                lower.contains("utworzono") ||
                lower.contains("zmieniono nazwę") ||
                lower.contains("przywrócono") ||
                lower.contains("zaimportowano") ||
                lower.contains("wyeksportowano") ||
                lower.contains("spakowano") ||
                lower.contains("wypakowano") ||
                lower.contains("zamontowano") ||
                lower.contains("odblokowano") ||
                lower.contains("skopiowano") ||
                lower.contains("przeniesiono") ||
                lower.contains("wklejono") ||
                lower.contains("zakończono") ||
                lower.contains("zapisano") ||
                lower.contains("włączono") ||
                lower.contains("sformatowano") ||
                lower.contains("opróżniono") -> FolioNotificationSeverity.SUCCESS
            else -> FolioNotificationSeverity.INFO
        }

        val category = when {
            lower.contains("trash") ||
                lower.contains("recycle bin") ||
                lower.contains("deleted") ||
                lower.contains("restored") ||
                lower.contains("permanently") ||
                lower.contains("kosz") ||
                lower.contains("usunięto") ||
                lower.contains("przywrócono") ||
                lower.contains("trwale") -> FolioNotificationCategory.TRASH
            lower.contains("usb") ||
                (lower.contains("drive") && !lower.contains("google drive")) ||
                lower.contains("mounted") ||
                lower.contains("formatted") ||
                lower.contains("speed test") ||
                lower.contains("write ·") ||
                lower.contains("cleaner") ||
                lower.contains("storage scan") ||
                lower.contains("zamontowano") ||
                lower.contains("sformatowano") ||
                lower.contains("test prędkości") ||
                lower.contains("czyszczenie") -> FolioNotificationCategory.STORAGE
            lower.contains("google drive") ||
                lower.contains("dysk google") ||
                lower.contains("wifi") ||
                lower.contains("wi-fi") ||
                lower.contains("ftp") ||
                lower.contains("smb") ||
                lower.contains("server") ||
                lower.contains("serwer") ||
                lower.contains("network") ||
                lower.contains("sieć") -> FolioNotificationCategory.NETWORK
            lower.contains("packed") ||
                lower.contains("archive") ||
                lower.contains("extract") ||
                lower.contains("spakowano") ||
                lower.contains("archiw") ||
                lower.contains("wypakowano") ||
                lower.contains(".zip") ||
                lower.contains(".7z") -> FolioNotificationCategory.ARCHIVE
            lower.contains("transfer") ||
                lower.contains("copied") ||
                lower.contains("moved") ||
                lower.contains("cut ") ||
                lower.contains("clipboard") ||
                lower.contains("pasted") ||
                lower.contains("move undone") ||
                lower.contains("skopiowano") ||
                lower.contains("przeniesiono") ||
                lower.contains("schowek") ||
                lower.contains("wklejono") ||
                lower.contains("cofnięto") -> FolioNotificationCategory.TRANSFER
            lower.contains("theme") ||
                lower.contains("logging") ||
                lower.contains("enabled") ||
                lower.contains("disabled") ||
                lower.contains("reset") ||
                lower.contains("layout") ||
                lower.contains("motyw") ||
                lower.contains("dziennik") ||
                lower.contains("włączono") ||
                lower.contains("wyłączono") ||
                lower.contains("układ") -> FolioNotificationCategory.SETTINGS
            else -> FolioNotificationCategory.FILES
        }

        val title = inferTitle(lower, category, severity)

        return FolioNotificationItem(
            id = id,
            title = title,
            message = cleanMsg,
            category = category,
            severity = severity,
            timestampMs = System.currentTimeMillis(),
            isRead = false,
            actionLabel = if (hasUndo) "Cofnij" else null,
            isUndoable = hasUndo,
        )
    }

    private fun inferTitle(
        lower: String,
        category: FolioNotificationCategory,
        severity: FolioNotificationSeverity,
    ): String {
        if (severity == FolioNotificationSeverity.ERROR) {
            return when (category) {
                FolioNotificationCategory.TRANSFER -> "Transfer nie powiódł się"
                FolioNotificationCategory.ARCHIVE -> "Błąd archiwum"
                FolioNotificationCategory.STORAGE -> "Błąd pamięci"
                FolioNotificationCategory.NETWORK -> "Błąd sieci"
                FolioNotificationCategory.TRASH -> "Błąd Kosza"
                else -> "Operacja nie powiodła się"
            }
        }
        if (lower.contains("cancelled") || lower.contains("anulowano")) {
            return when (category) {
                FolioNotificationCategory.TRANSFER -> "Anulowano transfer"
                FolioNotificationCategory.ARCHIVE -> "Anulowano wypakowywanie"
                FolioNotificationCategory.STORAGE -> "Anulowano operację"
                else -> "Anulowano"
            }
        }
        return when (category) {
            FolioNotificationCategory.TRASH -> when {
                lower.contains("restored") || lower.contains("przywrócono") -> "Przywrócono element"
                lower.contains("emptied") || lower.contains("opróżniono") -> "Opróżniono Kosz"
                lower.contains("permanently") || lower.contains("trwale") -> "Usunięto trwale"
                else -> "Przeniesiono do Kosza"
            }
            FolioNotificationCategory.STORAGE -> when {
                lower.contains("write ·") || lower.contains("speed test") || lower.contains("test prędkości") -> "Zakończono test prędkości"
                lower.contains("formatted") || lower.contains("sformatowano") -> "Sformatowano dysk"
                lower.contains("unlocked") || lower.contains("odblokowano") -> "Odblokowano dysk"
                lower.contains("mounting") || lower.contains("montowanie") -> "Montowanie dysku"
                lower.contains("mounted") || lower.contains("opened") || lower.contains("zamontowano") -> "Dysk USB gotowy"
                lower.contains("connected") || lower.contains("podłączono") -> "Podłączono USB"
                else -> "Aktualizacja pamięci"
            }
            FolioNotificationCategory.NETWORK -> when {
                lower.contains("google drive") || lower.contains("dysk google") -> "Dysk Google"
                lower.contains("ftp") -> "Menedżer FTP"
                lower.contains("smb") -> "Sieć SMB"
                lower.contains("wi-fi") || lower.contains("wifi") -> "Transfer Wi-Fi"
                else -> "Aktywność sieciowa"
            }
            FolioNotificationCategory.ARCHIVE -> when {
                lower.contains("packed") || lower.contains("spakowano") -> "Utworzono archiwum"
                lower.contains("extract") || lower.contains("wypakowano") -> "Wypakowano archiwum"
                else -> "Aktualizacja archiwum"
            }
            FolioNotificationCategory.TRANSFER -> when {
                lower.contains("move undone") || lower.contains("cofnięto") -> "Cofnięto przeniesienie"
                lower.contains("copied") || lower.contains("skopiowano") -> "Skopiowano"
                lower.contains("moved") || lower.contains("przeniesiono") -> "Przeniesiono"
                lower.contains("clipboard") || lower.contains("schowek") -> "Schowek gotowy"
                else -> "Transfer plików"
            }
            FolioNotificationCategory.SETTINGS -> when {
                lower.contains("reset") || lower.contains("przywrócono") -> "Przywrócono domyślne"
                lower.contains("theme") || lower.contains("motyw") -> "Zaktualizowano wygląd"
                else -> "Zapisano ustawienie"
            }
            FolioNotificationCategory.FILES -> when {
                lower.contains("created folder") || lower.contains("utworzono folder") -> "Utworzono folder"
                lower.contains("created") || lower.contains("utworzono") -> "Utworzono plik"
                lower.contains("renamed") || lower.contains("zmieniono nazwę") -> "Zmieniono nazwę"
                lower.contains("imported") || lower.contains("zaimportowano") -> "Zakończono import"
                lower.contains("exported") || lower.contains("wyeksportowano") -> "Zakończono eksport"
                lower.contains("pinned") || lower.contains("przypięt") -> "Przypięte foldery"
                else -> "Aktualizacja plików"
            }
        }
    }
}


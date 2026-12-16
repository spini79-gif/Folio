package com.example.model

import java.util.Locale

enum class SpeedTestSizeUnit(
    val label: String,
    val bytesPerUnit: Long,
) {
    MB("MB", 1024L * 1024L),
    GB("GB", 1024L * 1024L * 1024L),
}

enum class SpeedTestSizePreset(
    val label: String,
    val sizeMb: Int,
    val subtitle: String,
    val inputValue: String,
    val unit: SpeedTestSizeUnit,
) {
    QUICK("64 MB", 64, "Szybki", "64", SpeedTestSizeUnit.MB),
    STANDARD("128 MB", 128, "Zrównoważony", "128", SpeedTestSizeUnit.MB),
    DEEP("256 MB", 256, "Ciągły", "256", SpeedTestSizeUnit.MB),
    HEAVY("1 GB", 1024, "Duży", "1", SpeedTestSizeUnit.GB),
    ;

    val sizeBytes: Long get() = sizeMb.toLong() * 1024L * 1024L
}

object SpeedTestSizeLimits {
    const val MIN_BYTES: Long = 16L * 1024L * 1024L // 16 MB
    const val MAX_BYTES: Long = 16L * 1024L * 1024L * 1024L // 16 GB

    data class ValidationResult(
        val bytes: Long?,
        val error: String?,
    )

    fun validate(rawInput: String, unit: SpeedTestSizeUnit): ValidationResult {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty()) {
            return ValidationResult(null, "Podaj rozmiar pliku testowego (16 MB – 16 GB)")
        }
        val parsed = trimmed.toDoubleOrNull()
            ?: return ValidationResult(null, "Wpisz poprawną liczbę")
        if (!parsed.isFinite() || parsed <= 0.0) {
            return ValidationResult(null, "Rozmiar musi być większy od 0")
        }
        val bytesDouble = parsed * unit.bytesPerUnit.toDouble()
        if (bytesDouble < MIN_BYTES.toDouble()) {
            return ValidationResult(null, "Minimalny rozmiar testu to 16 MB")
        }
        if (bytesDouble > MAX_BYTES.toDouble()) {
            return ValidationResult(null, "Maksymalny rozmiar testu to 16 GB")
        }
        // Align to 1 MB boundary so sequential 1 MB blocks fill cleanly
        val mbAligned = (bytesDouble / (1024.0 * 1024.0)).toLong().coerceAtLeast(16L)
        return ValidationResult(mbAligned * 1024L * 1024L, null)
    }
}

enum class SpeedTestPhase(val label: String, val shortLabel: String) {
    PREPARING("Przygotowywanie pliku testowego…", "PRZYG."),
    SEQ_WRITE("Zapis sekwencyjny", "ZAPIS SEKW."),
    SEQ_READ("Odczyt sekwencyjny", "ODCZYT SEKW."),
    RANDOM_WRITE("Losowy zapis 4K", "ZAPIS 4K"),
    RANDOM_READ("Losowy odczyt 4K", "ODCZYT 4K"),
    CLEANING_UP("Usuwanie pliku tymczasowego…", "CZYSZCZ."),
}

data class SpeedTestSample(
    val phase: SpeedTestPhase,
    val progress: Float,
    val speedMBps: Double,
)

data class SpeedTestProgress(
    val driveId: String,
    val driveLabel: String,
    val phase: SpeedTestPhase,
    val phaseProgress: Float,
    val overallProgress: Float,
    val currentSpeedMBps: Double,
    val peakSpeedMBps: Double,
    val currentIops: Double = 0.0,
    val bytesProcessed: Long = 0L,
    val totalPhaseBytes: Long = 0L,
    val batchIndex: Int = 0,
    val batchTotal: Int = 1,
    val samples: List<SpeedTestSample> = emptyList(),
)

data class StorageSpeedTestResult(
    val id: String = "${System.currentTimeMillis()}_${(1000..9999).random()}",
    val driveId: String,
    val driveLabel: String,
    val isInternal: Boolean,
    val accessModeLabel: String,
    val testSizeBytes: Long,
    val flushWriteCache: Boolean,
    val usedDirectIoRead: Boolean = false,
    val readCacheAffected: Boolean = false,
    val ioMethodDetail: String = "",
    val seqWriteMBps: Double,
    val seqReadMBps: Double,
    val random4kWriteMBps: Double?,
    val random4kWriteIops: Double?,
    val random4kReadMBps: Double?,
    val random4kReadIops: Double?,
    val avgRandomLatencyMs: Double?,
    val durationMs: Long,
    val testedAtMillis: Long = System.currentTimeMillis(),
    val writeSamples: List<Double> = emptyList(),
    val readSamples: List<Double> = emptyList(),
    val note: String? = null,
) {
    val speedTier: SpeedTierRating
        get() = classifySpeedTier(
            seqWriteMBps = seqWriteMBps,
            seqReadMBps = seqReadMBps,
            isInternal = isInternal,
            readCacheAffected = readCacheAffected,
        )
}

data class SpeedTierRating(
    val title: String,
    val subtitle: String,
    val scorePercent: Int,
)

fun classifySpeedTier(
    seqWriteMBps: Double,
    seqReadMBps: Double,
    isInternal: Boolean,
    readCacheAffected: Boolean = false,
): SpeedTierRating {
    // If OS RAM page cache contaminated the read test (e.g. SAF blocked O_DIRECT & fadvise),
    // never let a multi-GB/s RAM read inflate a USB drive's rating — rate using verified flushed write speed.
    val combined = if (readCacheAffected) {
        seqWriteMBps
    } else {
        (seqWriteMBps * 0.6) + (seqReadMBps * 0.4)
    }
    return when {
        combined >= 900.0 -> SpeedTierRating(
            title = if (isInternal) "Flagowa klasa UFS 4.0" else "Ultraszybki NVMe / USB4",
            subtitle = "Błyskawiczne uruchamianie aplikacji i transfery 4K/8K",
            scorePercent = 98,
        )
        combined >= 450.0 -> SpeedTierRating(
            title = if (isInternal) "Szybka pamięć UFS 3.x" else "Zewnętrzny SSD / USB 3.2",
            subtitle = "Świetna do dużych filmów, kopii zapasowych i montażu",
            scorePercent = 86,
        )
        combined >= 180.0 -> SpeedTierRating(
            title = if (isInternal) "Szybkie UFS / eMMC+" else "Szybkie USB 3.0 / UHS-II",
            subtitle = "Płynne multimedia HD i szybkie codzienne transfery",
            scorePercent = 70,
        )
        combined >= 60.0 -> SpeedTierRating(
            title = if (isInternal) "Standardowa pamięć" else "USB 3.0 / klasa SD U3",
            subtitle = "Niezawodna do dokumentów, zdjęć i muzyki",
            scorePercent = 52,
        )
        combined >= 20.0 -> SpeedTierRating(
            title = "USB 2.0 / klasa 10",
            subtitle = "Wystarczająca na co dzień; duże transfery potrwają dłużej",
            scorePercent = 34,
        )
        else -> SpeedTierRating(
            title = "Podstawowy / wolny nośnik",
            subtitle = "Wykryto niską przepustowość — do dużych kopii rozważ szybszy dysk",
            scorePercent = 18,
        )
    }
}

fun formatSpeedMBps(mbps: Double): String {
    if (!mbps.isFinite() || mbps <= 0.0) return "0.0 MB/s"
    return when {
        mbps >= 1000.0 -> String.format(Locale.US, "%.0f MB/s", mbps)
        mbps >= 100.0 -> String.format(Locale.US, "%.1f MB/s", mbps)
        else -> String.format(Locale.US, "%.2f MB/s", mbps)
    }
}

fun formatIops(iops: Double?): String {
    if (iops == null || !iops.isFinite() || iops <= 0.0) return "—"
    return if (iops >= 1000.0) {
        String.format(Locale.US, "%.1fk IOPS", iops / 1000.0)
    } else {
        String.format(Locale.US, "%.0f IOPS", iops)
    }
}

fun formatLatencyMs(ms: Double?): String {
    if (ms == null || !ms.isFinite() || ms <= 0.0) return "—"
    return if (ms < 1.0) {
        String.format(Locale.US, "%.2f ms", ms)
    } else {
        String.format(Locale.US, "%.1f ms", ms)
    }
}

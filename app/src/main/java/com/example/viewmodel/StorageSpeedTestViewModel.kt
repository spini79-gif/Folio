package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppLogCategory
import com.example.data.AppLogLevel
import com.example.data.AppLogSanitizer
import com.example.data.AppLogger
import com.example.data.StorageSpeedTestEngine
import com.example.model.SpeedTestProgress
import com.example.model.SpeedTestSizeLimits
import com.example.model.SpeedTestSizePreset
import com.example.model.SpeedTestSizeUnit
import com.example.model.StorageDrive
import com.example.model.StorageSpeedTestResult
import com.example.model.formatFileSize
import com.example.model.formatIops
import com.example.model.formatLatencyMs
import com.example.model.formatSpeedMBps
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class StorageSpeedTestUiState(
    val selectedDriveId: String = "internal_primary",
    val sizeInputText: String = SpeedTestSizePreset.STANDARD.inputValue,
    val sizeUnit: SpeedTestSizeUnit = SpeedTestSizePreset.STANDARD.unit,
    val includeRandom4k: Boolean = true,
    val flushWriteCache: Boolean = true,
    val isRunning: Boolean = false,
    val isBatchRun: Boolean = false,
    val progress: SpeedTestProgress? = null,
    val latestByDriveId: Map<String, StorageSpeedTestResult> = emptyMap(),
    val history: List<StorageSpeedTestResult> = emptyList(),
    val lastError: String? = null,
) {
    val sizeValidation: SpeedTestSizeLimits.ValidationResult
        get() = SpeedTestSizeLimits.validate(sizeInputText, sizeUnit)

    val resolvedTestSizeBytes: Long?
        get() = sizeValidation.bytes

    val sizeValidationError: String?
        get() = sizeValidation.error

    val matchingPreset: SpeedTestSizePreset?
        get() = resolvedTestSizeBytes?.let { bytes ->
            SpeedTestSizePreset.entries.firstOrNull { it.sizeBytes == bytes }
        }

    val activeResult: StorageSpeedTestResult?
        get() = latestByDriveId[selectedDriveId] ?: history.firstOrNull()
}

class StorageSpeedTestViewModel(application: Application) : AndroidViewModel(application) {

    private val engine = StorageSpeedTestEngine(application)
    private val appLogger = AppLogger.getInstance(application)

    private val _uiState = MutableStateFlow(StorageSpeedTestUiState())
    val uiState: StateFlow<StorageSpeedTestUiState> = _uiState.asStateFlow()

    private var benchmarkJob: Job? = null

    fun selectDrive(driveId: String) {
        _uiState.update { it.copy(selectedDriveId = driveId, lastError = null) }
    }

    fun selectPreset(preset: SpeedTestSizePreset) {
        if (_uiState.value.isRunning) return
        _uiState.update {
            it.copy(
                sizeInputText = preset.inputValue,
                sizeUnit = preset.unit,
                lastError = null,
            )
        }
    }

    fun updateSizeInput(rawInput: String) {
        if (_uiState.value.isRunning) return
        val filtered = buildString {
            var hasDot = false
            for (ch in rawInput) {
                if (ch.isDigit()) {
                    append(ch)
                } else if (ch == '.' && !hasDot && _uiState.value.sizeUnit == SpeedTestSizeUnit.GB) {
                    hasDot = true
                    append(ch)
                }
            }
        }.take(6)
        _uiState.update { it.copy(sizeInputText = filtered, lastError = null) }
    }

    fun selectSizeUnit(unit: SpeedTestSizeUnit) {
        if (_uiState.value.isRunning) return
        val current = _uiState.value
        if (current.sizeUnit == unit) return
        val convertedText = when {
            current.sizeUnit == SpeedTestSizeUnit.MB && unit == SpeedTestSizeUnit.GB -> {
                val mb = current.sizeInputText.toDoubleOrNull()
                if (mb != null && mb > 0.0) {
                    val gb = (mb / 1024.0).coerceIn(0.25, 16.0)
                    if (gb % 1.0 == 0.0) gb.toInt().toString() else String.format(java.util.Locale.US, "%.2f", gb).trimEnd('0').trimEnd('.')
                } else {
                    "1"
                }
            }
            current.sizeUnit == SpeedTestSizeUnit.GB && unit == SpeedTestSizeUnit.MB -> {
                val gb = current.sizeInputText.toDoubleOrNull()
                if (gb != null && gb > 0.0) {
                    (gb * 1024.0).toLong().coerceIn(16L, 16384L).toString()
                } else {
                    "128"
                }
            }
            else -> current.sizeInputText
        }
        _uiState.update {
            it.copy(
                sizeUnit = unit,
                sizeInputText = convertedText,
                lastError = null,
            )
        }
    }

    fun setIncludeRandom4k(enabled: Boolean) {
        if (_uiState.value.isRunning) return
        _uiState.update { it.copy(includeRandom4k = enabled) }
    }

    fun setFlushWriteCache(enabled: Boolean) {
        if (_uiState.value.isRunning) return
        _uiState.update { it.copy(flushWriteCache = enabled) }
    }

    fun dismissError() {
        _uiState.update { it.copy(lastError = null) }
    }

    fun clearHistory() {
        if (_uiState.value.isRunning) return
        _uiState.update {
            it.copy(
                latestByDriveId = emptyMap(),
                history = emptyList(),
                lastError = null,
            )
        }
    }

    fun startSingleTest(
        drive: StorageDrive,
        onNotify: (String) -> Unit = {},
    ) {
        if (_uiState.value.isRunning) return
        val snapshot = _uiState.value
        val testBytes = snapshot.resolvedTestSizeBytes
        if (testBytes == null) {
            _uiState.update { it.copy(lastError = snapshot.sizeValidationError ?: "Wpisz poprawny rozmiar pliku testowego.") }
            return
        }

        _uiState.update {
            it.copy(
                selectedDriveId = drive.id,
                isRunning = true,
                isBatchRun = false,
                lastError = null,
                progress = null,
            )
        }
        val safeDriveLabel = AppLogSanitizer.describeDrive(drive)
        appLogger.log(
            AppLogCategory.STORAGE,
            "Starting storage speed test on $safeDriveLabel (${formatFileSize(testBytes)}, 4K=${snapshot.includeRandom4k}, fsync=${snapshot.flushWriteCache})",
        )

        benchmarkJob?.cancel()
        benchmarkJob = viewModelScope.launch {
            try {
                val result = engine.runBenchmark(
                    drive = drive,
                    requestedBytes = testBytes,
                    includeRandom4k = snapshot.includeRandom4k,
                    flushWriteCache = snapshot.flushWriteCache,
                    batchIndex = 0,
                    batchTotal = 1,
                    onProgress = { prog ->
                        _uiState.update { it.copy(progress = prog) }
                    },
                )
                recordResult(result)
                _uiState.update {
                    it.copy(
                        isRunning = false,
                        isBatchRun = false,
                        progress = null,
                    )
                }
                appLogger.log(
                    AppLogCategory.STORAGE,
                    "Speed test finished on $safeDriveLabel [${result.accessModeLabel}]: " +
                        "Write=${formatSpeedMBps(result.seqWriteMBps)}, Read=${formatSpeedMBps(result.seqReadMBps)}" +
                        "${if (result.readCacheAffected) " (RAM-cached)" else ""} · ${result.ioMethodDetail}",
                )
                val readSummary = if (result.readCacheAffected) {
                    "odczyt z pamięci podręcznej systemu"
                } else {
                    "odczyt ${formatSpeedMBps(result.seqReadMBps)}"
                }
                onNotify("${result.driveLabel}: zapis ${formatSpeedMBps(result.seqWriteMBps)} · $readSummary")
            } catch (ce: CancellationException) {
                _uiState.update { it.copy(isRunning = false, isBatchRun = false, progress = null) }
                throw ce
            } catch (err: Throwable) {
                val msg = err.message ?: "Test prędkości nie powiódł się dla: ${drive.label}"
                appLogger.logError(AppLogCategory.STORAGE, "Speed test failed ($safeDriveLabel)", err)
                _uiState.update {
                    it.copy(
                        isRunning = false,
                        isBatchRun = false,
                        progress = null,
                        lastError = msg,
                    )
                }
            }
        }
    }

    fun startAllDrivesTest(
        drives: List<StorageDrive>,
        onNotify: (String) -> Unit = {},
    ) {
        if (_uiState.value.isRunning) return
        val snapshot = _uiState.value
        val testBytes = snapshot.resolvedTestSizeBytes
        if (testBytes == null) {
            _uiState.update { it.copy(lastError = snapshot.sizeValidationError ?: "Wpisz poprawny rozmiar pliku testowego.") }
            return
        }

        val testable = drives.filter { drive ->
            drive.isMounted &&
                !drive.stateLabel.equals("Read-only", ignoreCase = true) &&
                !drive.stateLabel.equals("Tylko do odczytu", ignoreCase = true) &&
                (drive.isInternal || drive.isDirectlyAccessible)
        }
        if (testable.isEmpty()) {
            _uiState.update { it.copy(lastError = "Brak nośników z prawem zapisu gotowych do testu.") }
            return
        }

        _uiState.update {
            it.copy(
                selectedDriveId = testable.first().id,
                isRunning = true,
                isBatchRun = true,
                lastError = null,
                progress = null,
            )
        }
        appLogger.log(
            AppLogCategory.STORAGE,
            "Starting batch storage speed test (${formatFileSize(testBytes)}) across ${testable.size} drive(s)",
        )

        benchmarkJob?.cancel()
        benchmarkJob = viewModelScope.launch {
            var completed = 0
            val errors = mutableListOf<String>()
            try {
                testable.forEachIndexed { idx, drive ->
                    _uiState.update { it.copy(selectedDriveId = drive.id) }
                    val safeDriveLabel = AppLogSanitizer.describeDrive(drive)
                    try {
                        val result = engine.runBenchmark(
                            drive = drive,
                            requestedBytes = testBytes,
                            includeRandom4k = snapshot.includeRandom4k,
                            flushWriteCache = snapshot.flushWriteCache,
                            batchIndex = idx,
                            batchTotal = testable.size,
                            onProgress = { prog ->
                                _uiState.update { it.copy(progress = prog) }
                            },
                        )
                        recordResult(result)
                        completed++
                        appLogger.log(
                            AppLogCategory.STORAGE,
                            "Batch speed test [$safeDriveLabel · ${result.accessModeLabel}]: " +
                                "Write=${formatSpeedMBps(result.seqWriteMBps)}, Read=${formatSpeedMBps(result.seqReadMBps)}" +
                                "${if (result.readCacheAffected) " (RAM-cached)" else ""} · ${result.ioMethodDetail}",
                        )
                    } catch (ce: CancellationException) {
                        throw ce
                    } catch (err: Throwable) {
                        val msg = "${drive.label}: ${err.message ?: "Błąd"}"
                        errors.add(msg)
                        appLogger.logError(AppLogCategory.STORAGE, "Batch speed test error ($safeDriveLabel)", err)
                    }
                }
                _uiState.update {
                    it.copy(
                        isRunning = false,
                        isBatchRun = false,
                        progress = null,
                        lastError = errors.takeIf { e -> e.isNotEmpty() }?.joinToString("\n"),
                    )
                }
                if (completed > 0) {
                    onNotify("Ukończono test prędkości na $completed z ${testable.size} nośników")
                }
            } catch (ce: CancellationException) {
                _uiState.update { it.copy(isRunning = false, isBatchRun = false, progress = null) }
                throw ce
            }
        }
    }

    fun cancelTest(onNotify: (String) -> Unit = {}) {
        benchmarkJob?.cancel()
        benchmarkJob = null
        _uiState.update {
            it.copy(
                isRunning = false,
                isBatchRun = false,
                progress = null,
            )
        }
        appLogger.log(AppLogCategory.STORAGE, "Storage speed test cancelled by user")
        onNotify("Anulowano test prędkości")
    }

    fun buildSummaryText(result: StorageSpeedTestResult): String {
        return buildString {
            appendLine("Test prędkości pamięci Folio — ${result.driveLabel}")
            appendLine("Tryb: ${result.accessModeLabel} · Rozmiar: ${formatFileSize(result.testSizeBytes)} · fsync: ${if (result.flushWriteCache) "Wł." else "Wył."}")
            if (result.ioMethodDetail.isNotBlank()) {
                appendLine("Ścieżka I/O: ${result.ioMethodDetail}")
            }
            appendLine("Zapis sekwencyjny: ${formatSpeedMBps(result.seqWriteMBps)}")
            appendLine(
                "Odczyt sekwencyjny: ${formatSpeedMBps(result.seqReadMBps)}" +
                    if (result.readCacheAffected) " (pamięć podręczna RAM systemu)" else "",
            )
            if (result.random4kWriteMBps != null && result.random4kReadMBps != null) {
                appendLine("Losowy zapis 4K:  ${formatSpeedMBps(result.random4kWriteMBps)} (${formatIops(result.random4kWriteIops)})")
                appendLine("Losowy odczyt 4K: ${formatSpeedMBps(result.random4kReadMBps)} (${formatIops(result.random4kReadIops)})")
                appendLine("Śr. opóźnienie 4K: ${formatLatencyMs(result.avgRandomLatencyMs)}")
            }
            append("Ocena: ${result.speedTier.title}")
        }
    }

    private fun recordResult(result: StorageSpeedTestResult) {
        _uiState.update { current ->
            current.copy(
                latestByDriveId = current.latestByDriveId + (result.driveId to result),
                history = (listOf(result) + current.history).take(20),
            )
        }
    }

    override fun onCleared() {
        benchmarkJob?.cancel()
        super.onCleared()
    }
}

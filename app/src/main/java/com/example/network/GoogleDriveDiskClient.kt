package com.example.network

import com.example.model.FileType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

enum class DriveSection(val label: String) {
    MY_DRIVE("Mój dysk"),
    SHARED_WITH_ME("Udostępnione"),
    STARRED("Oznaczone gwiazdką"),
    RECENT("Ostatnie"),
    TRASH("Kosz"),
}

enum class DriveSortOption(val label: String, val apiOrderBy: String) {
    NAME_ASC("Nazwa (A–Z)", "folder,name_natural"),
    MODIFIED_DESC("Ostatnio zmodyfikowane", "folder,modifiedTime desc"),
    SIZE_DESC("Od największych", "folder,quotaBytesUsed desc"),
}

data class DriveAccountInfo(
    val displayName: String = "Google Drive",
    val emailAddress: String = "",
    val photoLink: String? = null,
)

data class DriveStorageQuota(
    val limitBytes: Long = 0L,
    val usageBytes: Long = 0L,
    val usageInDriveBytes: Long = 0L,
    val usageInTrashBytes: Long = 0L,
) {
    val freeBytes: Long
        get() = if (limitBytes > 0L) (limitBytes - usageBytes).coerceAtLeast(0L) else 0L

    val usedFraction: Float
        get() = if (limitBytes > 0L) (usageBytes.toDouble() / limitBytes.toDouble()).toFloat().coerceIn(0f, 1f) else 0f
}

data class DriveBreadcrumb(
    val id: String,
    val name: String,
)

data class DriveDiskEntry(
    val id: String,
    val name: String,
    val mimeType: String,
    val isFolder: Boolean,
    val isGoogleWorkspaceDoc: Boolean,
    val sizeBytes: Long,
    val modifiedTimeMs: Long,
    val starred: Boolean,
    val trashed: Boolean,
    val parentId: String?,
    val webViewLink: String?,
    val fileType: FileType,
)

class DriveUnauthorizedException(message: String = "Google Drive session expired") : Exception(message)

/**
 * Real HTTPS Google Drive REST API v3 client supporting online disk browsing, quota inspection,
 * search, folder creation, resumable streaming uploads, binary & Workspace exports/downloads,
 * rename, star, trash/restore, and permanent deletion.
 */
class GoogleDriveDiskClient {

    suspend fun fetchAccountAndQuota(accessToken: String): Pair<DriveAccountInfo, DriveStorageQuota> =
        withContext(Dispatchers.IO) {
            val fields = encode("user(displayName,emailAddress,photoLink),storageQuota(limit,usage,usageInDrive,usageInDriveTrash)")
            val json = executeJsonRequest(
                url = "$DRIVE_API_BASE/about?fields=$fields",
                method = "GET",
                accessToken = accessToken,
            )
            val userObj = json.optJSONObject("user")
            val account = DriveAccountInfo(
                displayName = userObj?.optString("displayName").orEmpty().ifBlank { "Google Drive" },
                emailAddress = userObj?.optString("emailAddress").orEmpty(),
                photoLink = userObj?.optString("photoLink")?.takeIf { it.isNotBlank() },
            )
            val quotaObj = json.optJSONObject("storageQuota")
            val quota = DriveStorageQuota(
                limitBytes = quotaObj?.optString("limit")?.toLongOrNull() ?: 0L,
                usageBytes = quotaObj?.optString("usage")?.toLongOrNull() ?: 0L,
                usageInDriveBytes = quotaObj?.optString("usageInDrive")?.toLongOrNull() ?: 0L,
                usageInTrashBytes = quotaObj?.optString("usageInDriveTrash")?.toLongOrNull() ?: 0L,
            )
            account to quota
        }

    suspend fun listFiles(
        accessToken: String,
        folderId: String,
        section: DriveSection,
        searchQuery: String,
        sortOption: DriveSortOption,
    ): List<DriveDiskEntry> = withContext(Dispatchers.IO) {
        val cleanedQuery = searchQuery.trim()
        val queryParts = mutableListOf<String>()

        if (cleanedQuery.isNotEmpty()) {
            val escaped = escapeDriveQuery(cleanedQuery)
            queryParts.add("name contains '$escaped'")
            if (section == DriveSection.TRASH) {
                queryParts.add("trashed = true")
            } else {
                queryParts.add("trashed = false")
            }
        } else {
            when (section) {
                DriveSection.MY_DRIVE -> {
                    val safeFolderId = if (folderId == "root") "root" else requireValidDriveId(folderId)
                    queryParts.add("'$safeFolderId' in parents")
                    queryParts.add("trashed = false")
                }
                DriveSection.SHARED_WITH_ME -> {
                    if (folderId != "root") {
                        queryParts.add("'${requireValidDriveId(folderId)}' in parents")
                    } else {
                        queryParts.add("sharedWithMe = true")
                    }
                    queryParts.add("trashed = false")
                }
                DriveSection.STARRED -> {
                    if (folderId != "root") {
                        queryParts.add("'${requireValidDriveId(folderId)}' in parents")
                    } else {
                        queryParts.add("starred = true")
                    }
                    queryParts.add("trashed = false")
                }
                DriveSection.RECENT -> {
                    queryParts.add("mimeType != '$FOLDER_MIME'")
                    queryParts.add("trashed = false")
                }
                DriveSection.TRASH -> {
                    queryParts.add("trashed = true")
                }
            }
        }

        val orderBy = when {
            section == DriveSection.RECENT && cleanedQuery.isEmpty() -> "viewedByMeTime desc,modifiedTime desc"
            else -> sortOption.apiOrderBy
        }

        val fields = encode(
            "files(id,name,mimeType,size,modifiedTime,starred,trashed,parents,webViewLink)",
        )
        val qParam = encode(queryParts.joinToString(" and "))
        val orderParam = encode(orderBy)

        val url = "$DRIVE_API_BASE/files?q=$qParam&orderBy=$orderParam&pageSize=200&fields=$fields&spaces=drive"
        val json = executeJsonRequest(url = url, method = "GET", accessToken = accessToken)
        val filesArr = json.optJSONArray("files") ?: JSONArray()
        buildList(filesArr.length()) {
            for (i in 0 until filesArr.length()) {
                val obj = filesArr.optJSONObject(i) ?: continue
                parseEntry(obj)?.let { add(it) }
            }
        }
    }

    suspend fun createFolder(
        accessToken: String,
        parentId: String,
        folderName: String,
    ): DriveDiskEntry = withContext(Dispatchers.IO) {
        val cleanName = folderName.trim().ifBlank { error("Folder name cannot be empty.") }
        val safeParent = if (parentId == "root") "root" else requireValidDriveId(parentId)
        val body = JSONObject().apply {
            put("name", cleanName)
            put("mimeType", FOLDER_MIME)
            put("parents", JSONArray().put(safeParent))
        }
        val fields = encode("id,name,mimeType,size,modifiedTime,starred,trashed,parents,webViewLink")
        val json = executeJsonRequest(
            url = "$DRIVE_API_BASE/files?fields=$fields",
            method = "POST",
            accessToken = accessToken,
            jsonBody = body,
        )
        parseEntry(json) ?: error("Google Drive did not return created folder metadata.")
    }

    /**
     * Uploads a local [File] to Google Drive using 8 MB chunked resumable uploads with automatic
     * session-status recovery (`Content-Range: bytes * /total`) and retry backoff so multi-GB files
     * survive Wi-Fi/socket resets ("Software caused connection abort") without restarting from zero.
     */
    suspend fun uploadLocalFile(
        accessToken: String,
        parentId: String,
        file: File,
        mimeType: String,
        existingFileId: String? = null,
        onBytesProgress: (Long) -> Unit = {},
    ): DriveDiskEntry = withContext(Dispatchers.IO) {
        val totalBytes = file.length().coerceAtLeast(0L)
        if (totalBytes == 0L) {
            return@withContext if (!existingFileId.isNullOrBlank()) {
                replaceWithEmptyFile(
                    accessToken = accessToken,
                    existingFileId = existingFileId,
                    fileName = file.name,
                    mimeType = mimeType,
                )
            } else {
                createEmptyFile(
                    accessToken = accessToken,
                    parentId = parentId,
                    fileName = file.name,
                    mimeType = mimeType,
                )
            }
        }

        val resolvedMime = mimeType.ifBlank { "application/octet-stream" }
        var sessionRestartCount = 0

        while (true) {
            kotlinx.coroutines.currentCoroutineContext().ensureActive()
            val uploadSessionUrl = initiateResumableUploadSession(
                accessToken = accessToken,
                parentId = parentId,
                fileName = file.name,
                mimeType = resolvedMime,
                sizeBytes = totalBytes,
                existingFileId = existingFileId,
            )

            var offset = 0L
            val ioBuf = ByteArray(IO_BUFFER_SIZE)
            var sessionExpired = false

            java.io.RandomAccessFile(file, "r").use { raf ->
                var retriesWithoutProgress = 0
                while (offset < totalBytes) {
                    kotlinx.coroutines.currentCoroutineContext().ensureActive()
                    val chunkSize = minOf(UPLOAD_CHUNK_BYTES.toLong(), totalBytes - offset)
                    val endInclusive = offset + chunkSize - 1L
                    var attempt = 0

                    while (true) {
                        kotlinx.coroutines.currentCoroutineContext().ensureActive()
                        try {
                            raf.seek(offset)
                            val conn = openConnection(
                                url = uploadSessionUrl,
                                method = "PUT",
                                accessToken = accessToken,
                                readTimeoutMs = 90_000,
                            )
                            val result = try {
                                conn.doOutput = true
                                conn.setRequestProperty("Content-Type", resolvedMime)
                                conn.setRequestProperty("Content-Range", "bytes $offset-$endInclusive/$totalBytes")
                                conn.setFixedLengthStreamingMode(chunkSize)

                                var sentInChunk = 0L
                                var lastReportedAt = 0L
                                BufferedOutputStream(conn.outputStream, IO_BUFFER_SIZE).use { out ->
                                    while (sentInChunk < chunkSize) {
                                        kotlinx.coroutines.currentCoroutineContext().ensureActive()
                                        val toRead = minOf(ioBuf.size.toLong(), chunkSize - sentInChunk).toInt()
                                        val read = raf.read(ioBuf, 0, toRead)
                                        if (read <= 0) break
                                        out.write(ioBuf, 0, read)
                                        sentInChunk += read
                                        val now = android.os.SystemClock.elapsedRealtime()
                                        if (now - lastReportedAt >= 80L || sentInChunk >= chunkSize) {
                                            lastReportedAt = now
                                            onBytesProgress(offset + sentInChunk)
                                        }
                                    }
                                    out.flush()
                                }

                                val code = conn.responseCode
                                handleChunkResponse(conn, code, offset + sentInChunk)
                            } finally {
                                conn.disconnect()
                            }

                            when (result) {
                                is ChunkUploadResult.Completed -> {
                                    onBytesProgress(totalBytes)
                                    return@withContext result.entry
                                }
                                is ChunkUploadResult.ContinueAt -> {
                                    if (result.nextOffset > offset) {
                                        retriesWithoutProgress = 0
                                    }
                                    offset = result.nextOffset
                                    onBytesProgress(offset)
                                    break
                                }
                                ChunkUploadResult.SessionExpired -> {
                                    sessionExpired = true
                                    break
                                }
                            }
                        } catch (ce: kotlinx.coroutines.CancellationException) {
                            throw ce
                        } catch (authErr: DriveUnauthorizedException) {
                            throw authErr
                        } catch (err: Exception) {
                            if (!isRetryableNetworkError(err) || attempt >= MAX_CHUNK_RETRIES || retriesWithoutProgress >= MAX_CHUNK_RETRIES) {
                                throw err
                            }
                            attempt++
                            retriesWithoutProgress++
                            kotlinx.coroutines.delay(retryDelayMs(attempt))
                            // Query Google Drive for exact committed byte offset before resuming
                            when (val probe = queryResumableUploadStatus(accessToken, uploadSessionUrl, totalBytes)) {
                                is ChunkUploadResult.Completed -> {
                                    onBytesProgress(totalBytes)
                                    return@withContext probe.entry
                                }
                                is ChunkUploadResult.ContinueAt -> {
                                    val nextOffset = probe.nextOffset.coerceIn(0L, totalBytes)
                                    if (nextOffset > offset) {
                                        retriesWithoutProgress = 0
                                    }
                                    offset = nextOffset
                                    onBytesProgress(offset)
                                    // Break inner attempt loop so outer loop recalculates chunkSize from updated offset
                                    break
                                }
                                ChunkUploadResult.SessionExpired -> {
                                    sessionExpired = true
                                    break
                                }
                                null -> {
                                    // Probe itself failed transiently; retry same chunk on next iteration
                                }
                            }
                        }
                    }

                    if (sessionExpired) break
                }
            }

            if (sessionExpired && sessionRestartCount < 1) {
                sessionRestartCount++
                continue
            }
            break
        }
        error("Google Drive upload ended unexpectedly before completion.")
    }

    /**
     * Streams a document URI or in-memory stream to Google Drive using 8 MB buffered resumable
     * chunks with automatic per-chunk retry on transient network resets.
     */
    suspend fun uploadFile(
        accessToken: String,
        parentId: String,
        fileName: String,
        mimeType: String,
        sizeBytes: Long,
        inputStream: InputStream,
        existingFileId: String? = null,
        onBytesProgress: (Long) -> Unit = {},
    ): DriveDiskEntry = withContext(Dispatchers.IO) {
        if (sizeBytes == 0L) {
            return@withContext if (!existingFileId.isNullOrBlank()) {
                replaceWithEmptyFile(
                    accessToken = accessToken,
                    existingFileId = existingFileId,
                    fileName = fileName,
                    mimeType = mimeType,
                )
            } else {
                createEmptyFile(
                    accessToken = accessToken,
                    parentId = parentId,
                    fileName = fileName,
                    mimeType = mimeType,
                )
            }
        }

        val resolvedMime = mimeType.ifBlank { "application/octet-stream" }
        val uploadSessionUrl = initiateResumableUploadSession(
            accessToken = accessToken,
            parentId = parentId,
            fileName = fileName,
            mimeType = resolvedMime,
            sizeBytes = sizeBytes,
            existingFileId = existingFileId,
        )

        val chunkBuffer = ByteArray(UPLOAD_CHUNK_BYTES)
        var offset = 0L
        val bufferedInput = BufferedInputStream(inputStream, IO_BUFFER_SIZE)

        while (true) {
            kotlinx.coroutines.currentCoroutineContext().ensureActive()
            var filled = 0
            while (filled < chunkBuffer.size) {
                val read = bufferedInput.read(chunkBuffer, filled, chunkBuffer.size - filled)
                if (read <= 0) break
                filled += read
            }

            if (filled == 0) {
                if (offset == 0L) {
                    return@withContext if (!existingFileId.isNullOrBlank()) {
                        replaceWithEmptyFile(accessToken, existingFileId, fileName, resolvedMime)
                    } else {
                        createEmptyFile(accessToken, parentId, fileName, resolvedMime)
                    }
                }
                error("Google Drive upload stream ended before final server acknowledgment.")
            }

            // Peek 1 byte when size is unknown so we know if this is the final chunk
            val isFinalChunk = if (sizeBytes > 0L) {
                offset + filled >= sizeBytes
            } else {
                bufferedInput.mark(1)
                val nextByte = bufferedInput.read()
                if (nextByte == -1) {
                    true
                } else {
                    bufferedInput.reset()
                    false
                }
            }

            val totalForHeader = when {
                sizeBytes > 0L -> sizeBytes.toString()
                isFinalChunk -> (offset + filled).toString()
                else -> "*"
            }

            var chunkStartInBuffer = 0
            var attempt = 0
            while (true) {
                kotlinx.coroutines.currentCoroutineContext().ensureActive()
                val sendOffset = offset + chunkStartInBuffer
                val sendLen = filled - chunkStartInBuffer
                val endInclusive = sendOffset + sendLen - 1L
                try {
                    val conn = openConnection(
                        url = uploadSessionUrl,
                        method = "PUT",
                        accessToken = accessToken,
                        readTimeoutMs = 90_000,
                    )
                    val result = try {
                        conn.doOutput = true
                        conn.setRequestProperty("Content-Type", resolvedMime)
                        conn.setRequestProperty("Content-Range", "bytes $sendOffset-$endInclusive/$totalForHeader")
                        conn.setFixedLengthStreamingMode(sendLen)

                        var sent = 0
                        var lastReportedAt = 0L
                        BufferedOutputStream(conn.outputStream, IO_BUFFER_SIZE).use { out ->
                            while (sent < sendLen) {
                                kotlinx.coroutines.currentCoroutineContext().ensureActive()
                                val step = minOf(IO_BUFFER_SIZE, sendLen - sent)
                                out.write(chunkBuffer, chunkStartInBuffer + sent, step)
                                sent += step
                                val now = android.os.SystemClock.elapsedRealtime()
                                if (now - lastReportedAt >= 80L || sent >= sendLen) {
                                    lastReportedAt = now
                                    onBytesProgress(sendOffset + sent)
                                }
                            }
                            out.flush()
                        }

                        val code = conn.responseCode
                        handleChunkResponse(conn, code, sendOffset + sent)
                    } finally {
                        conn.disconnect()
                    }

                    when (result) {
                        is ChunkUploadResult.Completed -> {
                            onBytesProgress(offset + filled)
                            return@withContext result.entry
                        }
                        is ChunkUploadResult.ContinueAt -> {
                            val next = result.nextOffset
                            if (next >= offset + filled) {
                                offset = next
                                onBytesProgress(offset)
                                break
                            } else if (next >= offset) {
                                chunkStartInBuffer = (next - offset).toInt()
                                onBytesProgress(next)
                            } else {
                                error("Google Drive requested re-send before buffered range.")
                            }
                        }
                        ChunkUploadResult.SessionExpired -> {
                            error("Google Drive upload session expired. Please retry.")
                        }
                    }
                } catch (ce: kotlinx.coroutines.CancellationException) {
                    throw ce
                } catch (authErr: DriveUnauthorizedException) {
                    throw authErr
                } catch (err: Exception) {
                    if (!isRetryableNetworkError(err) || attempt >= MAX_CHUNK_RETRIES) {
                        throw err
                    }
                    attempt++
                    kotlinx.coroutines.delay(retryDelayMs(attempt))
                    val probeTotal = if (sizeBytes > 0L) sizeBytes else -1L
                    when (val probe = queryResumableUploadStatus(accessToken, uploadSessionUrl, probeTotal)) {
                        is ChunkUploadResult.Completed -> {
                            onBytesProgress(offset + filled)
                            return@withContext probe.entry
                        }
                        is ChunkUploadResult.ContinueAt -> {
                            val next = probe.nextOffset
                            if (next >= offset + filled) {
                                offset = next
                                onBytesProgress(offset)
                                break
                            } else if (next >= offset) {
                                chunkStartInBuffer = (next - offset).toInt()
                                onBytesProgress(next)
                            }
                        }
                        ChunkUploadResult.SessionExpired -> {
                            error("Google Drive upload session expired. Please retry.")
                        }
                        null -> Unit
                    }
                }
            }
        }
        @Suppress("UNREACHABLE_CODE")
        error("Google Drive upload ended unexpectedly before completion.")
    }

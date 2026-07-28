package com.rapihhp.app.core.util

import com.rapihhp.app.core.model.FileCategory
import com.rapihhp.app.core.model.ScannedFile
import com.rapihhp.app.core.model.ScanSource
import com.rapihhp.app.core.model.ScanSummary

object FileClassifier {

    private val docExtensions = setOf(
        "pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx",
        "txt", "rtf", "odt", "ods", "odp", "csv",
    )
    private val archiveExtensions = setOf(
        "zip", "rar", "tar", "gz", "7z", "bz2", "xz",
    )
    private val tempExtensions = setOf("tmp", "temp", "part", "crdownload")

    fun determineCategory(displayName: String, mimeType: String?): FileCategory {
        val ext = displayName.substringAfterLast('.', "").lowercase()
        if (ext == "apk" || mimeType == "application/vnd.android.package-archive") {
            return FileCategory.APK
        }
        if (mimeType?.startsWith("image/") == true) return FileCategory.IMAGE
        if (mimeType?.startsWith("video/") == true) return FileCategory.VIDEO
        if (mimeType?.startsWith("audio/") == true) return FileCategory.AUDIO
        if (docExtensions.contains(ext) || mimeType?.startsWith("text/") == true ||
            mimeType == "application/pdf"
        ) {
            return FileCategory.DOCUMENT
        }
        if (archiveExtensions.contains(ext)) return FileCategory.ARCHIVE
        // fallback for images/video/audio by extension when MIME is null
        if (ext in setOf("jpg", "jpeg", "png", "gif", "bmp", "webp", "heif", "heic")) {
            return FileCategory.IMAGE
        }
        if (ext in setOf("mp4", "mkv", "avi", "mov", "wmv", "flv", "3gp")) {
            return FileCategory.VIDEO
        }
        if (ext in setOf("mp3", "ogg", "flac", "aac", "wav", "m4a", "wma")) {
            return FileCategory.AUDIO
        }
        return FileCategory.OTHER
    }

    fun isScreenshot(displayName: String, relativePath: String?): Boolean {
        val path = relativePath?.lowercase() ?: ""
        val name = displayName.lowercase()
        return path.contains("screenshot") || name.startsWith("screenshot")
    }

    fun isDownload(relativePath: String?): Boolean {
        val path = relativePath?.lowercase() ?: return false
        return path.startsWith("download")
    }

    fun isTemporary(displayName: String): Boolean {
        val ext = displayName.substringAfterLast('.', "").lowercase()
        return tempExtensions.contains(ext)
    }

    const val DEFAULT_LARGE_FILE_BYTES = 100L * 1024L * 1024L
    const val DEFAULT_OLD_FILE_AGE_DAYS = 30

    fun isOlderThan(
        file: ScannedFile,
        ageDays: Int = DEFAULT_OLD_FILE_AGE_DAYS,
        currentTimeEpochSeconds: Long = System.currentTimeMillis() / 1000L,
    ): Boolean {
        val fileTime = file.dateModifiedEpochSeconds ?: file.dateAddedEpochSeconds ?: return false
        return currentTimeEpochSeconds - fileTime > ageDays * SECONDS_PER_DAY
    }

    fun summarize(
        files: List<ScannedFile>,
        largeFileThreshold: Long = DEFAULT_LARGE_FILE_BYTES,
        inaccessibleSources: List<ScanSource> = emptyList(),
    ): ScanSummary = files.fold(emptySummary(inaccessibleSources)) { summary, file ->
        summary.plus(file, largeFileThreshold)
    }

    fun emptySummary(inaccessibleSources: List<ScanSource> = emptyList()) = ScanSummary(
        filesScanned = 0,
        bytesScanned = 0,
        largeFileCount = 0,
        screenshotCount = 0,
        downloadCount = 0,
        apkCount = 0,
        emptyFileCount = 0,
        inaccessibleSources = inaccessibleSources,
    )

    fun ScanSummary.plus(
        file: ScannedFile,
        largeFileThreshold: Long = DEFAULT_LARGE_FILE_BYTES,
    ) = copy(
        filesScanned = filesScanned + 1,
        bytesScanned = bytesScanned + file.sizeBytes,
        largeFileCount = largeFileCount + if (file.sizeBytes >= largeFileThreshold) 1 else 0,
        screenshotCount = screenshotCount + if (isScreenshot(file.displayName, file.relativePath)) 1 else 0,
        downloadCount = downloadCount + if (isDownload(file.relativePath)) 1 else 0,
        apkCount = apkCount + if (file.category == FileCategory.APK) 1 else 0,
        emptyFileCount = emptyFileCount + if (file.sizeBytes == 0L) 1 else 0,
    )

    private const val SECONDS_PER_DAY = 24L * 60L * 60L
}

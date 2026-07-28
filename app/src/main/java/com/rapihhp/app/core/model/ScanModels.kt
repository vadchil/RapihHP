package com.rapihhp.app.core.model

enum class FileCategory {
    IMAGE,
    VIDEO,
    AUDIO,
    DOCUMENT,
    ARCHIVE,
    APK,
    OTHER,
}

enum class FileSource {
    MEDIA_STORE,
    SAF,
    ROOT,
}

enum class ScanStatus {
    RUNNING,
    COMPLETED,
    CANCELLED,
    FAILED,
}

enum class ScanSource {
    IMAGES,
    VIDEOS,
    AUDIO,
    DOWNLOADS,
    FILES,
    SAF,
    DUPLICATES,
}

data class ScannedFile(
    val stableId: String,
    val uri: String,
    val displayName: String,
    val sizeBytes: Long,
    val mimeType: String?,
    val category: FileCategory,
    val relativePath: String?,
    val dateModifiedEpochSeconds: Long?,
    val dateAddedEpochSeconds: Long?,
    val source: FileSource,
    val canRequestTrash: Boolean,
    val canRequestDelete: Boolean,
    val hash: String? = null,
    val widthPixels: Long? = null,
    val heightPixels: Long? = null,
)

data class ScanSession(
    val id: String,
    val startedAt: Long,
    val completedAt: Long?,
    val status: ScanStatus,
    val filesScanned: Long,
    val bytesScanned: Long,
    val duplicateBytes: Long,
    val reclaimableCandidateBytes: Long,
    val errorMessage: String?,
)

data class ScanProgress(
    val currentSource: ScanSource,
    val filesFound: Long,
    val bytesAnalyzed: Long,
    val inaccessibleSources: List<ScanSource> = emptyList(),
)

data class ScanSummary(
    val filesScanned: Long,
    val bytesScanned: Long,
    val largeFileCount: Int,
    val screenshotCount: Int,
    val downloadCount: Int,
    val apkCount: Int,
    val emptyFileCount: Int,
    val inaccessibleSources: List<ScanSource>,
)

data class ScanRunResult(
    val session: ScanSession,
    val summary: ScanSummary?,
)

data class FolderPermission(
    val uri: String,
    val displayName: String,
    val addedAt: Long,
)

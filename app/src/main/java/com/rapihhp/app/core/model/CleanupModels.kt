package com.rapihhp.app.core.model

import android.content.IntentSender

enum class CleanupAction {
    TRASH,
    DELETE,
    MIXED,
}

enum class CleanupItemStatus {
    TRASHED,
    DELETED,
    FAILED,
    USER_CANCELLED,
    ALREADY_MISSING,
    PERMISSION_REVOKED,
}

data class CleanupItemResult(
    val file: ScannedFile,
    val status: CleanupItemStatus,
)

data class CleanupResult(
    val action: CleanupAction,
    val items: List<CleanupItemResult>,
) {
    val requestedCount = items.size
    val requestedBytes = items.sumOf { it.file.sizeBytes }
    val trashedCount = items.count { it.status == CleanupItemStatus.TRASHED }
    val deletedCount = items.count { it.status == CleanupItemStatus.DELETED }
    val failedCount = items.count { it.status == CleanupItemStatus.FAILED }
    val cancelledCount = items.count { it.status == CleanupItemStatus.USER_CANCELLED }
    val missingCount = items.count { it.status == CleanupItemStatus.ALREADY_MISSING }
    val permissionRevokedCount = items.count { it.status == CleanupItemStatus.PERMISSION_REVOKED }
    val trashedBytes = items.filter { it.status == CleanupItemStatus.TRASHED }.sumOf { it.file.sizeBytes }
    val reclaimedBytes = items.filter { it.status == CleanupItemStatus.DELETED }.sumOf { it.file.sizeBytes }
    val status = when {
        items.isEmpty() -> CleanupStatus.FAILED
        items.all { it.status == CleanupItemStatus.USER_CANCELLED } -> CleanupStatus.CANCELLED
        items.all { it.status == CleanupItemStatus.TRASHED || it.status == CleanupItemStatus.DELETED } -> CleanupStatus.COMPLETED
        items.any { it.status == CleanupItemStatus.TRASHED || it.status == CleanupItemStatus.DELETED } -> CleanupStatus.PARTIAL
        else -> CleanupStatus.FAILED
    }
}

enum class CleanupStatus {
    COMPLETED,
    PARTIAL,
    CANCELLED,
    FAILED,
}

data class CleanupRecord(
    val id: String,
    val timestamp: Long,
    val itemCount: Int,
    val requestedBytes: Long,
    val confirmedBytes: Long,
    val cleanupType: CleanupAction,
    val status: CleanupStatus,
)

data class CleanupSystemRequest(
    val intentSender: IntentSender,
    val files: List<ScannedFile>,
    val action: CleanupAction,
)

data class CleanupPlan(
    val trashFiles: List<ScannedFile>,
    val systemDeleteFiles: List<ScannedFile>,
    val directDeleteFiles: List<ScannedFile>,
    val initialResults: List<CleanupItemResult>,
)

sealed interface DirectCleanupResult {
    data class Complete(val results: List<CleanupItemResult>) : DirectCleanupResult
    data class ConfirmationRequired(
        val completedResults: List<CleanupItemResult>,
        val request: CleanupSystemRequest,
        val remainingFiles: List<ScannedFile>,
    ) : DirectCleanupResult
}

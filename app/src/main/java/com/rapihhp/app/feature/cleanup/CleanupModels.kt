package com.rapihhp.app.feature.cleanup

import com.rapihhp.app.core.model.CleanupRecord
import com.rapihhp.app.core.model.CleanupResult
import com.rapihhp.app.core.model.CleanupSystemRequest
import com.rapihhp.app.core.model.DuplicateGroup
import com.rapihhp.app.core.model.FileCategory
import com.rapihhp.app.core.model.ScannedFile
import com.rapihhp.app.core.util.FileClassifier

enum class CleanupCategory {
    LARGE_FILES,
    OLD_SCREENSHOTS,
    OLD_DOWNLOADS,
    APK_FILES,
    EMPTY_FILES,
    DUPLICATES,
}

enum class CleanupSort {
    BIGGEST,
    SMALLEST,
    NEWEST,
    OLDEST,
    NAME,
}

enum class CleanupFilter {
    ALL,
    VIDEO,
    IMAGE,
    AUDIO,
    DOCUMENT,
    ARCHIVE,
    APK,
    OTHER,
}

enum class CleanupStage {
    BROWSE,
    REVIEW,
    CONFIRM,
    PROCESSING,
    RESULT,
    HISTORY,
}

sealed interface CleanupUiState {
    data object Loading : CleanupUiState
    data object NoScan : CleanupUiState
    data class Ready(
        val categoryFiles: Map<CleanupCategory, List<ScannedFile>>,
        val selectedCategory: CleanupCategory,
        val sort: CleanupSort,
        val filter: CleanupFilter,
        val selectedIds: Set<String>,
        val selectedFiles: List<ScannedFile>,
        val stage: CleanupStage,
        val systemRequest: CleanupSystemRequest?,
        val result: CleanupResult?,
        val history: List<CleanupRecord>,
        val largeFileThreshold: Long,
        val screenshotAgeDays: Int,
        val downloadAgeDays: Int,
    ) : CleanupUiState
}

object CleanupStateHelper {

    fun categorize(
        files: List<ScannedFile>,
        largeFileThreshold: Long = FileClassifier.DEFAULT_LARGE_FILE_BYTES,
        screenshotAgeDays: Int = FileClassifier.DEFAULT_OLD_FILE_AGE_DAYS,
        downloadAgeDays: Int = FileClassifier.DEFAULT_OLD_FILE_AGE_DAYS,
        currentTimeEpochSeconds: Long = System.currentTimeMillis() / 1000L,
    ): Map<CleanupCategory, List<ScannedFile>> {
        val large = files.filter { it.sizeBytes >= largeFileThreshold }
        val screenshots = files.filter {
            FileClassifier.isScreenshot(it.displayName, it.relativePath) &&
                FileClassifier.isOlderThan(it, screenshotAgeDays, currentTimeEpochSeconds)
        }
        val downloads = files.filter {
            FileClassifier.isDownload(it.relativePath) &&
                FileClassifier.isOlderThan(it, downloadAgeDays, currentTimeEpochSeconds)
        }
        val apks = files.filter { it.category == FileCategory.APK }
        val empty = files.filter { it.sizeBytes == 0L }
        val duplicates = duplicateGroups(files).flatMap { it.files }

        return mapOf(
            CleanupCategory.LARGE_FILES to large,
            CleanupCategory.OLD_SCREENSHOTS to screenshots,
            CleanupCategory.OLD_DOWNLOADS to downloads,
            CleanupCategory.APK_FILES to apks,
            CleanupCategory.EMPTY_FILES to empty,
            CleanupCategory.DUPLICATES to duplicates,
        )
    }

    fun duplicateGroups(files: List<ScannedFile>): List<DuplicateGroup> = files
        .filter { it.sizeBytes > 0 && it.hash != null }
        .groupBy { it.hash!! }
        .filterValues { it.size > 1 }
        .map { (hash, groupFiles) ->
            DuplicateGroup(
                id = hash,
                hash = hash,
                sizePerFileBytes = groupFiles.first().sizeBytes,
                files = groupFiles,
            )
        }

    fun filterAndSort(
        files: List<ScannedFile>,
        filter: CleanupFilter,
        sort: CleanupSort,
    ): List<ScannedFile> {
        val filtered = if (filter == CleanupFilter.ALL) {
            files
        } else {
            files.filter { it.category == filter.toDomain() }
        }

        return when (sort) {
            CleanupSort.BIGGEST -> filtered.sortedByDescending { it.sizeBytes }
            CleanupSort.SMALLEST -> filtered.sortedBy { it.sizeBytes }
            CleanupSort.NEWEST -> filtered.sortedWith(
                compareByDescending<ScannedFile> {
                    it.dateModifiedEpochSeconds ?: it.dateAddedEpochSeconds ?: 0L
                }.thenBy { it.displayName }
            )
            CleanupSort.OLDEST -> filtered.sortedWith(
                compareBy<ScannedFile> {
                    it.dateModifiedEpochSeconds ?: it.dateAddedEpochSeconds ?: Long.MAX_VALUE
                }.thenBy { it.displayName }
            )
            CleanupSort.NAME -> filtered.sortedBy { it.displayName }
        }
    }

    private fun CleanupFilter.toDomain(): FileCategory = when (this) {
        CleanupFilter.VIDEO -> FileCategory.VIDEO
        CleanupFilter.IMAGE -> FileCategory.IMAGE
        CleanupFilter.AUDIO -> FileCategory.AUDIO
        CleanupFilter.DOCUMENT -> FileCategory.DOCUMENT
        CleanupFilter.ARCHIVE -> FileCategory.ARCHIVE
        CleanupFilter.APK -> FileCategory.APK
        CleanupFilter.OTHER -> FileCategory.OTHER
        CleanupFilter.ALL -> throw IllegalArgumentException("ALL filter does not map to FileCategory")
    }
}

package com.rapihhp.app.core.model

data class DuplicateGroup(
    val id: String,
    val hash: String,
    val sizePerFileBytes: Long,
    val files: List<ScannedFile>,
) {
    val reclaimableBytes: Long
        get() {
            if (files.size <= 1 || sizePerFileBytes <= 0L) return 0L
            val copies = (files.size - 1).toLong()
            return if (sizePerFileBytes > Long.MAX_VALUE / copies) {
                Long.MAX_VALUE
            } else {
                copies * sizePerFileBytes
            }
        }

    val recommendedToKeep: ScannedFile?
        get() = rankKeepRecommendation(files)
}

fun rankKeepRecommendation(files: List<ScannedFile>): ScannedFile? {
    if (files.isEmpty()) return null
    var candidates = files

    val cameraFiles = candidates.filter {
        it.relativePath?.contains("DCIM/Camera", ignoreCase = true) == true ||
            it.uri.contains("DCIM/Camera", ignoreCase = true)
    }
    if (cameraFiles.isNotEmpty()) candidates = cameraFiles

    val largestArea = candidates.maxOf { file ->
        val width = file.widthPixels ?: 0L
        val height = file.heightPixels ?: 0L
        if (width > 0L && height > Long.MAX_VALUE / width) Long.MAX_VALUE else width * height
    }
    if (largestArea > 0L) {
        candidates = candidates.filter { file ->
            val width = file.widthPixels ?: 0L
            val height = file.heightPixels ?: 0L
            val area = if (width > 0L && height > Long.MAX_VALUE / width) Long.MAX_VALUE else width * height
            area == largestArea
        }
    }

    val datedFiles = candidates.mapNotNull { file ->
        (file.dateModifiedEpochSeconds ?: file.dateAddedEpochSeconds)?.let { file to it }
    }
    if (datedFiles.isNotEmpty()) {
        val oldestDate = datedFiles.minOf { it.second }
        candidates = datedFiles.filter { it.second == oldestDate }.map { it.first }
    }

    return candidates.first()
}

fun canSelectDuplicateFile(
    group: DuplicateGroup,
    currentlySelectedIds: Set<String>,
    targetFileId: String,
): Boolean {
    val groupFileIds = group.files.map { it.stableId }.toSet()
    if (targetFileId !in groupFileIds) return true

    val currentlySelectedInGroup = currentlySelectedIds.intersect(groupFileIds)
    // If target is already selected, unselecting is always safe
    if (targetFileId in currentlySelectedInGroup) return true

    // If selecting target would select ALL items in the group, reject
    return currentlySelectedInGroup.size + 1 < group.files.size
}

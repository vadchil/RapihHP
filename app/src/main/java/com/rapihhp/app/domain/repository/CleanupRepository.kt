package com.rapihhp.app.domain.repository

import com.rapihhp.app.core.model.CleanupAction
import com.rapihhp.app.core.model.CleanupItemResult
import com.rapihhp.app.core.model.CleanupPlan
import com.rapihhp.app.core.model.CleanupRecord
import com.rapihhp.app.core.model.CleanupResult
import com.rapihhp.app.core.model.CleanupSystemRequest
import com.rapihhp.app.core.model.DirectCleanupResult
import com.rapihhp.app.core.model.ScannedFile
import kotlinx.coroutines.flow.Flow

interface CleanupRepository {
    suspend fun prepare(files: List<ScannedFile>, preferTrash: Boolean): CleanupPlan
    fun createSystemRequest(files: List<ScannedFile>, action: CleanupAction): CleanupSystemRequest
    suspend fun verifySystemResult(request: CleanupSystemRequest, approved: Boolean): List<CleanupItemResult>
    suspend fun deleteDirect(files: List<ScannedFile>): DirectCleanupResult
    suspend fun saveHistory(result: CleanupResult)
    fun observeHistory(): Flow<List<CleanupRecord>>
    suspend fun clearHistory()
}

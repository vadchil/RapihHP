package com.rapihhp.app.domain.repository

import com.rapihhp.app.core.model.FolderPermission
import com.rapihhp.app.core.model.ScannedFile
import com.rapihhp.app.core.model.ScanProgress
import com.rapihhp.app.core.model.ScanRunResult
import com.rapihhp.app.core.model.ScanSession
import kotlinx.coroutines.flow.Flow

interface ScanRepository {
    fun observeLatestCompletedSession(): Flow<ScanSession?>
    fun observeScannedFiles(sessionId: String): Flow<List<ScannedFile>>
    suspend fun runScan(onProgress: suspend (ScanProgress) -> Unit): ScanRunResult
    suspend fun addSafFolder(uri: String, displayName: String)
    fun observeSafFolders(): Flow<List<FolderPermission>>
    suspend fun removeSafFolder(uri: String)
}

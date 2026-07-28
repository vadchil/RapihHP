package com.rapihhp.app.data.scan

import com.rapihhp.app.core.model.ScanSource

data class ScanSourceResult(
    val filesFound: Long,
    val bytesAnalyzed: Long,
    val inaccessibleSources: Set<ScanSource> = emptySet(),
)

package com.rapihhp.app.core.model

enum class ScheduledScanInterval(val storageValue: String, val days: Long) {
    DISABLED("disabled", 0),
    WEEKLY("weekly", 7),
    BIWEEKLY("biweekly", 14),
    MONTHLY("monthly", 30);

    companion object {
        fun fromStorageValue(value: String?): ScheduledScanInterval {
            return entries.firstOrNull { it.storageValue == value } ?: DISABLED
        }
    }
}

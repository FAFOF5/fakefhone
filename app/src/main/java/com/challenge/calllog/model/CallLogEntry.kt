package com.challenge.calllog.model

import java.util.UUID

enum class NetworkBadge {
    NONE,
    HD,
    WIFI_HD
}

data class CallLogEntry(
    val id: String = UUID.randomUUID().toString(),
    val displayNumber: String = "056 632 2742",
    val rawNumber: String = "0566322742",
    val datePrefix: String? = null,
    val hour24: Int,
    val minute: Int,
    val status: String = "ملغية",
    val simSlot: Int? = 2,
    val badge: NetworkBadge = NetworkBadge.HD
) {
    fun formattedTimestamp(): String {
        val timeText = formatArabic12HourTime(hour24, minute)
        return if (datePrefix.isNullOrBlank()) {
            timeText
        } else {
            "$datePrefix، $timeText"
        }
    }
}

fun toArabicDigits(value: String): String {
    val arabicDigits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
    return buildString(value.length) {
        for (ch in value) {
            if (ch in '0'..'9') {
                append(arabicDigits[ch - '0'])
            } else {
                append(ch)
            }
        }
    }
}

fun formatArabic12HourTime(hour24: Int, minute: Int): String {
    val safeHour = ((hour24 % 24) + 24) % 24
    val safeMinute = ((minute % 60) + 60) % 60
    val period = if (safeHour < 12) "ص" else "م"
    val hour12 = when (val mod = safeHour % 12) {
        0 -> 12
        else -> mod
    }
    val paddedMinute = safeMinute.toString().padStart(2, '0')
    return "${toArabicDigits(hour12.toString())}:${toArabicDigits(paddedMinute)} $period"
}

val ARABIC_MONTHS: List<String> = listOf(
    "يناير",
    "فبراير",
    "مارس",
    "أبريل",
    "مايو",
    "يونيو",
    "يوليو",
    "أغسطس",
    "سبتمبر",
    "أكتوبر",
    "نوفمبر",
    "ديسمبر"
)

fun defaultCallLogEntries(): List<CallLogEntry> = listOf(
    CallLogEntry(
        id = "entry-1",
        hour24 = 17,
        minute = 59,
        simSlot = null,
        badge = NetworkBadge.NONE
    ),
    CallLogEntry(
        id = "entry-2",
        hour24 = 17,
        minute = 59,
        simSlot = 2,
        badge = NetworkBadge.HD
    ),
    CallLogEntry(
        id = "entry-3",
        hour24 = 17,
        minute = 59,
        simSlot = 2,
        badge = NetworkBadge.HD
    ),
    CallLogEntry(
        id = "entry-4",
        hour24 = 17,
        minute = 59,
        simSlot = 2,
        badge = NetworkBadge.HD
    ),
    CallLogEntry(
        id = "entry-5",
        hour24 = 17,
        minute = 59,
        simSlot = 2,
        badge = NetworkBadge.HD
    ),
    CallLogEntry(
        id = "entry-6",
        hour24 = 17,
        minute = 59,
        simSlot = 2,
        badge = NetworkBadge.HD
    ),
    CallLogEntry(
        id = "entry-7",
        hour24 = 17,
        minute = 58,
        simSlot = null,
        badge = NetworkBadge.NONE
    ),
    CallLogEntry(
        id = "entry-8",
        datePrefix = "١٣ ديسمبر",
        hour24 = 7,
        minute = 43,
        simSlot = 2,
        badge = NetworkBadge.WIFI_HD
    ),
    CallLogEntry(
        id = "entry-9",
        datePrefix = "١٣ ديسمبر",
        hour24 = 7,
        minute = 40,
        simSlot = null,
        badge = NetworkBadge.NONE
    ),
    CallLogEntry(
        id = "entry-10",
        datePrefix = "١٣ ديسمبر",
        hour24 = 5,
        minute = 32,
        simSlot = null,
        badge = NetworkBadge.NONE
    ),
    CallLogEntry(
        id = "entry-11",
        datePrefix = "١٢ ديسمبر",
        hour24 = 20,
        minute = 42,
        simSlot = null,
        badge = NetworkBadge.NONE
    ),
    CallLogEntry(
        id = "entry-12",
        datePrefix = "١٢ ديسمبر",
        hour24 = 20,
        minute = 37,
        simSlot = null,
        badge = NetworkBadge.NONE
    ),
    CallLogEntry(
        id = "entry-13",
        datePrefix = "١٢ ديسمبر",
        hour24 = 20,
        minute = 36,
        simSlot = 2,
        badge = NetworkBadge.WIFI_HD
    ),
    CallLogEntry(
        id = "entry-14",
        datePrefix = "١٢ ديسمبر",
        hour24 = 20,
        minute = 28,
        simSlot = 2,
        badge = NetworkBadge.WIFI_HD
    ),
    CallLogEntry(
        id = "entry-15",
        datePrefix = "١٢ ديسمبر",
        hour24 = 19,
        minute = 19,
        simSlot = null,
        badge = NetworkBadge.NONE
    ),
    CallLogEntry(
        id = "entry-16",
        datePrefix = "١٢ يونيو",
        hour24 = 19,
        minute = 7,
        simSlot = null,
        badge = NetworkBadge.NONE
    )
)

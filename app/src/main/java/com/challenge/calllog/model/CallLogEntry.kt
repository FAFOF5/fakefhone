package com.challenge.calllog.model

import java.util.UUID

enum class NetworkBadge(val label: String) {
    NONE("بدون"),
    HD("HD"),
    WIFI_HD("Wi-Fi")
}

data class CallLogEntry(
    val id: String = UUID.randomUUID().toString(),
    val datePrefix: String? = null,
    val hour24: Int,
    val minute: Int,
    val status: String = "ملغية",
    val simSlot: Int? = 1,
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

data class ContactRecord(
    val id: String = UUID.randomUUID().toString(),
    val displayName: String? = null,
    val phoneNumber: String,
    val regionLabel: String = "المملكة العربية السعودية",
    val isFavorite: Boolean = false,
    val entries: List<CallLogEntry> = emptyList()
) {
    val rawNumber: String
        get() = phoneNumber.filter { it.isDigit() || it == '+' }.ifBlank { phoneNumber.trim() }

    val formattedNumber: String
        get() = formatPhoneNumber(phoneNumber)

    val titleText: String
        get() = displayName?.takeIf { it.isNotBlank() } ?: formattedNumber
}

fun formatPhoneNumber(input: String): String {
    val trimmed = input.trim()
    val digits = trimmed.filter { it.isDigit() }
    return when {
        trimmed.startsWith("+966") && digits.length == 12 ->
            "+966 ${digits.substring(3, 5)} ${digits.substring(5, 8)} ${digits.substring(8, 12)}"
        trimmed.startsWith("+") -> trimmed
        digits.length == 10 && digits.startsWith("05") ->
            "${digits.substring(0, 3)} ${digits.substring(3, 6)} ${digits.substring(6, 10)}"
        else -> trimmed
    }
}

private val MONTH_RANK: Map<String, Int> = mapOf(
    "يناير" to 1,
    "فبراير" to 2,
    "مارس" to 3,
    "أبريل" to 4,
    "ابريل" to 4,
    "مايو" to 5,
    "يونيو" to 6,
    "يوليو" to 7,
    "أغسطس" to 8,
    "اغسطس" to 8,
    "سبتمبر" to 9,
    "أكتوبر" to 10,
    "اكتوبر" to 10,
    "نوفمبر" to 11,
    "ديسمبر" to 12
)

private fun normalizeWesternDigits(text: String): String {
    val arabic = "٠١٢٣٤٥٦٧٨٩"
    return buildString(text.length) {
        for (ch in text) {
            val idx = arabic.indexOf(ch)
            append(if (idx >= 0) ('0' + idx) else ch)
        }
    }
}

private fun dateSortScore(datePrefix: String?): Int {
    if (datePrefix.isNullOrBlank()) return Int.MAX_VALUE
    val normalized = normalizeWesternDigits(datePrefix.trim())
    val dayMatch = Regex("(\\d{1,2})").find(normalized)
    val day = dayMatch?.groupValues?.get(1)?.toIntOrNull() ?: 1
    val month = MONTH_RANK.entries.firstOrNull { normalized.contains(it.key) }?.value ?: 0
    return month * 32 + day
}

fun sortCallLogEntries(entries: List<CallLogEntry>): List<CallLogEntry> {
    return entries.sortedWith(
        compareByDescending<CallLogEntry> { dateSortScore(it.datePrefix) }
            .thenByDescending { it.hour24 * 60 + it.minute }
    )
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

fun defaultSampleEntries(): List<CallLogEntry> = listOf(
    CallLogEntry(id = "e-1", hour24 = 17, minute = 59, simSlot = 1, badge = NetworkBadge.HD),
    CallLogEntry(id = "e-2", hour24 = 17, minute = 59, simSlot = 1, badge = NetworkBadge.HD),
    CallLogEntry(id = "e-3", hour24 = 17, minute = 59, simSlot = 1, badge = NetworkBadge.HD),
    CallLogEntry(id = "e-4", hour24 = 17, minute = 59, simSlot = 1, badge = NetworkBadge.HD),
    CallLogEntry(id = "e-5", hour24 = 17, minute = 59, simSlot = 1, badge = NetworkBadge.HD),
    CallLogEntry(id = "e-6", hour24 = 17, minute = 58, simSlot = 1, badge = NetworkBadge.HD),
    CallLogEntry(
        id = "e-7",
        datePrefix = "١٣ ديسمبر",
        hour24 = 7,
        minute = 43,
        simSlot = 1,
        badge = NetworkBadge.WIFI_HD
    ),
    CallLogEntry(
        id = "e-8",
        datePrefix = "١٣ ديسمبر",
        hour24 = 7,
        minute = 40,
        simSlot = null,
        badge = NetworkBadge.NONE
    ),
    CallLogEntry(
        id = "e-9",
        datePrefix = "١٣ ديسمبر",
        hour24 = 5,
        minute = 32,
        simSlot = null,
        badge = NetworkBadge.NONE
    ),
    CallLogEntry(
        id = "e-10",
        datePrefix = "١٢ ديسمبر",
        hour24 = 20,
        minute = 42,
        simSlot = null,
        badge = NetworkBadge.NONE
    ),
    CallLogEntry(
        id = "e-11",
        datePrefix = "١٢ ديسمبر",
        hour24 = 20,
        minute = 37,
        simSlot = null,
        badge = NetworkBadge.NONE
    ),
    CallLogEntry(
        id = "e-12",
        datePrefix = "١٢ ديسمبر",
        hour24 = 20,
        minute = 36,
        simSlot = 1,
        badge = NetworkBadge.WIFI_HD
    ),
    CallLogEntry(
        id = "e-13",
        datePrefix = "١٢ ديسمبر",
        hour24 = 20,
        minute = 28,
        simSlot = 1,
        badge = NetworkBadge.WIFI_HD
    ),
    CallLogEntry(
        id = "e-14",
        datePrefix = "١٢ ديسمبر",
        hour24 = 19,
        minute = 19,
        simSlot = null,
        badge = NetworkBadge.NONE
    ),
    CallLogEntry(
        id = "e-15",
        datePrefix = "١٢ يونيو",
        hour24 = 19,
        minute = 7,
        simSlot = null,
        badge = NetworkBadge.NONE
    )
)

fun defaultContacts(): List<ContactRecord> = listOf(
    ContactRecord(
        id = "contact-default-1",
        displayName = null,
        phoneNumber = "056 632 2742",
        regionLabel = "المملكة العربية السعودية",
        isFavorite = false,
        entries = defaultSampleEntries()
    )
)

fun formatCallDurationStatus(minutes: Int, seconds: Int): String {
    val safeMin = minutes.coerceAtLeast(0)
    val safeSec = seconds.coerceIn(0, 59)
    if (safeMin == 0 && safeSec == 0) return "ملغية"

    val minPart = when {
        safeMin == 0 -> null
        safeMin == 1 -> "1 دقيقة"
        safeMin in 2..10 -> "$safeMin دقائق"
        else -> "$safeMin دقيقة"
    }
    val secPart = when {
        safeSec == 0 -> null
        safeSec == 1 -> "1 ثانية"
        safeSec in 2..10 -> "$safeSec ثوان"
        else -> "$safeSec ثانية"
    }
    return when {
        minPart != null && secPart != null -> "$minPart و$secPart"
        minPart != null -> minPart
        else -> secPart ?: "ملغية"
    }
}

fun parseDurationFromStatus(status: String): Pair<Int, Int> {
    val normalized = normalizeWesternDigits(status)
    val minMatch = Regex("(\\d+)\\s*(?:دقيقة|دقائق)").find(normalized)
    val secMatch = Regex("(\\d+)\\s*(?:ثانية|ثوان)").find(normalized)
    val mins = minMatch?.groupValues?.get(1)?.toIntOrNull() ?: 0
    val secs = secMatch?.groupValues?.get(1)?.toIntOrNull() ?: 0
    return mins to secs
}

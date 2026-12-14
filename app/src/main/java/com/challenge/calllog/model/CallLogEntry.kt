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
        trimmed.startsWith("+") -> trimmed
        digits.length == 10 && digits.startsWith("05") ->
            "${digits.substring(0, 3)} ${digits.substring(3, 6)} ${digits.substring(6, 10)}"
        else -> trimmed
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

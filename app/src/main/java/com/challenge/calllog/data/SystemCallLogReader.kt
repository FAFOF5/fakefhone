package com.challenge.calllog.data

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.provider.CallLog
import androidx.core.content.ContextCompat
import com.challenge.calllog.model.CallLogEntry
import com.challenge.calllog.model.ContactRecord
import com.challenge.calllog.model.NetworkBadge
import com.challenge.calllog.model.formatPhoneNumber
import com.challenge.calllog.model.sortCallLogEntries
import com.challenge.calllog.model.toArabicDigits
import java.util.Calendar

private val ARABIC_MONTH_NAMES: List<String> = listOf(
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

fun normalizeSaudiDigits(raw: String): String {
    val cleaned = raw.filter { it.isDigit() || it == '+' }
    return when {
        cleaned.startsWith("+966") && cleaned.length == 13 -> "0" + cleaned.substring(4)
        cleaned.startsWith("00966") && cleaned.length == 14 -> "0" + cleaned.substring(5)
        else -> cleaned
    }
}

object SystemCallLogReader {
    fun hasPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_CALL_LOG
        ) == PackageManager.PERMISSION_GRANTED
    }

    /**
     * Read-only import from Android's CallLog provider into local app state.
     * Never writes to or modifies the system call log database.
     */
    fun readRecentContacts(context: Context, maxRows: Int = 250): List<ContactRecord> {
        if (!hasPermission(context)) return emptyList()

        val todayCal = Calendar.getInstance()
        val todayYear = todayCal.get(Calendar.YEAR)
        val todayDayOfYear = todayCal.get(Calendar.DAY_OF_YEAR)

        val projection = arrayOf(
            CallLog.Calls._ID,
            CallLog.Calls.NUMBER,
            CallLog.Calls.CACHED_NAME,
            CallLog.Calls.DATE,
            CallLog.Calls.TYPE,
            CallLog.Calls.DURATION
        )

        val grouped = LinkedHashMap<String, MutablePair>()

        runCatching {
            context.contentResolver.query(
                CallLog.Calls.CONTENT_URI,
                projection,
                null,
                null,
                "${CallLog.Calls.DATE} DESC"
            )?.use { cursor ->
                val idIdx = cursor.getColumnIndex(CallLog.Calls._ID)
                val numIdx = cursor.getColumnIndex(CallLog.Calls.NUMBER)
                val nameIdx = cursor.getColumnIndex(CallLog.Calls.CACHED_NAME)
                val dateIdx = cursor.getColumnIndex(CallLog.Calls.DATE)
                val typeIdx = cursor.getColumnIndex(CallLog.Calls.TYPE)
                val durationIdx = cursor.getColumnIndex(CallLog.Calls.DURATION)

                var count = 0
                while (cursor.moveToNext() && count < maxRows) {
                    val rawNumber = if (numIdx >= 0) cursor.getString(numIdx).orEmpty().trim() else ""
                    val key = normalizeSaudiDigits(rawNumber)
                    if (key.isBlank()) continue

                    val rowId = if (idIdx >= 0) cursor.getLong(idIdx) else count.toLong()
                    val cachedName = if (nameIdx >= 0) cursor.getString(nameIdx)?.trim() else null
                    val timestamp = if (dateIdx >= 0) cursor.getLong(dateIdx) else System.currentTimeMillis()
                    val callType = if (typeIdx >= 0) cursor.getInt(typeIdx) else CallLog.Calls.OUTGOING_TYPE
                    val durationSec = if (durationIdx >= 0) cursor.getLong(durationIdx) else 0L

                    val cal = Calendar.getInstance().apply { timeInMillis = timestamp }
                    val isToday = cal.get(Calendar.YEAR) == todayYear &&
                        cal.get(Calendar.DAY_OF_YEAR) == todayDayOfYear
                    val datePrefix = if (isToday) {
                        null
                    } else {
                        val dayText = toArabicDigits(cal.get(Calendar.DAY_OF_MONTH).toString())
                        val monthName = ARABIC_MONTH_NAMES.getOrElse(cal.get(Calendar.MONTH)) { "" }
                        "$dayText $monthName".trim()
                    }

                    val statusText = when {
                        callType == CallLog.Calls.MISSED_TYPE -> "مكالمة فائتة"
                        callType == CallLog.Calls.REJECTED_TYPE -> "مرفوضة"
                        callType == CallLog.Calls.OUTGOING_TYPE && durationSec == 0L -> "ملغية"
                        durationSec > 0L -> formatArabicDuration(durationSec)
                        else -> "ملغية"
                    }

                    val entry = CallLogEntry(
                        id = "sys-$rowId",
                        datePrefix = datePrefix,
                        hour24 = cal.get(Calendar.HOUR_OF_DAY),
                        minute = cal.get(Calendar.MINUTE),
                        status = statusText,
                        simSlot = 1,
                        badge = NetworkBadge.HD
                    )

                    val bucket = grouped.getOrPut(key) {
                        MutablePair(
                            displayName = cachedName?.takeIf { it.isNotBlank() },
                            formattedNumber = formatPhoneNumber(key),
                            entries = mutableListOf()
                        )
                    }
                    if (bucket.displayName.isNullOrBlank() && !cachedName.isNullOrBlank()) {
                        bucket.displayName = cachedName
                    }
                    bucket.entries.add(entry)
                    count++
                }
            }
        }

        return grouped.entries.map { (key, bucket) ->
            ContactRecord(
                id = "sys-contact-$key",
                displayName = bucket.displayName,
                phoneNumber = bucket.formattedNumber,
                regionLabel = "المملكة العربية السعودية",
                isFavorite = false,
                entries = sortCallLogEntries(bucket.entries)
            )
        }
    }

    fun mergeWithLocal(
        existingLocal: List<ContactRecord>,
        importedSystem: List<ContactRecord>
    ): List<ContactRecord> {
        if (importedSystem.isEmpty()) return existingLocal
        val byKey = LinkedHashMap<String, ContactRecord>()
        for (local in existingLocal) {
            byKey[normalizeSaudiDigits(local.rawNumber)] = local
        }
        for (sys in importedSystem) {
            val key = normalizeSaudiDigits(sys.rawNumber)
            val current = byKey[key]
            if (current == null) {
                byKey[key] = sys
            } else {
                val existingIds = current.entries.map { it.id }.toSet()
                val newEntries = sys.entries.filterNot { it.id in existingIds }
                byKey[key] = current.copy(
                    displayName = current.displayName ?: sys.displayName,
                    entries = sortCallLogEntries(current.entries + newEntries)
                )
            }
        }
        return byKey.values.toList()
    }

    private fun formatArabicDuration(seconds: Long): String {
        val mins = seconds / 60
        val secs = seconds % 60
        return when {
            mins > 0 && secs > 0 ->
                "${toArabicDigits(mins.toString())} د ${toArabicDigits(secs.toString())} ث"
            mins > 0 ->
                "${toArabicDigits(mins.toString())} دقيقة"
            else ->
                "${toArabicDigits(secs.toString())} ثانية"
        }
    }

    private data class MutablePair(
        var displayName: String?,
        val formattedNumber: String,
        val entries: MutableList<CallLogEntry>
    )
}

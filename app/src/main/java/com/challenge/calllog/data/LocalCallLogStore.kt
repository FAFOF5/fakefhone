package com.challenge.calllog.data

import android.content.Context
import com.challenge.calllog.model.CallLogEntry
import com.challenge.calllog.model.NetworkBadge
import com.challenge.calllog.model.defaultCallLogEntries
import org.json.JSONArray
import org.json.JSONObject

class LocalCallLogStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadEntries(): List<CallLogEntry> {
        val raw = prefs.getString(KEY_ENTRIES, null) ?: return defaultCallLogEntries()
        return runCatching {
            val array = JSONArray(raw)
            buildList(array.length()) {
                for (i in 0 until array.length()) {
                    val item = array.getJSONObject(i)
                    val simValue = if (item.isNull("simSlot")) null else item.getInt("simSlot")
                    val badgeName = item.optString("badge", NetworkBadge.NONE.name)
                    val badge = NetworkBadge.entries.firstOrNull { it.name == badgeName }
                        ?: NetworkBadge.NONE
                    add(
                        CallLogEntry(
                            id = item.getString("id"),
                            displayNumber = item.optString("displayNumber", "056 632 2742"),
                            rawNumber = item.optString("rawNumber", "0566322742"),
                            datePrefix = if (item.isNull("datePrefix")) null else item.getString("datePrefix"),
                            hour24 = item.getInt("hour24"),
                            minute = item.getInt("minute"),
                            status = item.optString("status", "ملغية"),
                            simSlot = simValue,
                            badge = badge
                        )
                    )
                }
            }
        }.getOrElse { defaultCallLogEntries() }
    }

    fun saveEntries(entries: List<CallLogEntry>) {
        val array = JSONArray()
        for (entry in entries) {
            val obj = JSONObject()
                .put("id", entry.id)
                .put("displayNumber", entry.displayNumber)
                .put("rawNumber", entry.rawNumber)
                .put("datePrefix", entry.datePrefix ?: JSONObject.NULL)
                .put("hour24", entry.hour24)
                .put("minute", entry.minute)
                .put("status", entry.status)
                .put("simSlot", entry.simSlot ?: JSONObject.NULL)
                .put("badge", entry.badge.name)
            array.put(obj)
        }
        prefs.edit().putString(KEY_ENTRIES, array.toString()).apply()
    }

    fun resetToDefaults(): List<CallLogEntry> {
        val defaults = defaultCallLogEntries()
        saveEntries(defaults)
        return defaults
    }

    private companion object {
        const val PREFS_NAME = "local_call_log_challenge_prefs"
        const val KEY_ENTRIES = "entries_json"
    }
}

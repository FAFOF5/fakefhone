package com.challenge.calllog.data

import android.content.Context
import com.challenge.calllog.model.CallLogEntry
import com.challenge.calllog.model.ContactRecord
import com.challenge.calllog.model.NetworkBadge
import com.challenge.calllog.model.defaultContacts
import org.json.JSONArray
import org.json.JSONObject

class LocalCallLogStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadContacts(): List<ContactRecord> {
        val raw = prefs.getString(KEY_CONTACTS, null) ?: return defaultContacts()
        return runCatching {
            val array = JSONArray(raw)
            buildList(array.length()) {
                for (i in 0 until array.length()) {
                    val c = array.getJSONObject(i)
                    val entriesArray = c.optJSONArray("entries") ?: JSONArray()
                    val parsedEntries = buildList(entriesArray.length()) {
                        for (j in 0 until entriesArray.length()) {
                            val e = entriesArray.getJSONObject(j)
                            val simSlot = if (e.isNull("simSlot")) null else e.getInt("simSlot")
                            val badgeName = e.optString("badge", NetworkBadge.NONE.name)
                            val badge = NetworkBadge.entries.firstOrNull { it.name == badgeName }
                                ?: NetworkBadge.NONE
                            add(
                                CallLogEntry(
                                    id = e.getString("id"),
                                    datePrefix = if (e.isNull("datePrefix")) null else e.getString("datePrefix"),
                                    hour24 = e.getInt("hour24"),
                                    minute = e.getInt("minute"),
                                    status = e.optString("status", "ملغية"),
                                    simSlot = simSlot,
                                    badge = badge
                                )
                            )
                        }
                    }
                    add(
                        ContactRecord(
                            id = c.getString("id"),
                            displayName = if (c.isNull("displayName")) null else c.getString("displayName"),
                            phoneNumber = c.getString("phoneNumber"),
                            regionLabel = c.optString("regionLabel", "المملكة العربية السعودية"),
                            isFavorite = c.optBoolean("isFavorite", false),
                            entries = parsedEntries
                        )
                    )
                }
            }
        }.getOrElse { defaultContacts() }
    }

    fun saveContacts(contacts: List<ContactRecord>) {
        val array = JSONArray()
        for (contact in contacts) {
            val entriesArray = JSONArray()
            for (entry in contact.entries) {
                entriesArray.put(
                    JSONObject()
                        .put("id", entry.id)
                        .put("datePrefix", entry.datePrefix ?: JSONObject.NULL)
                        .put("hour24", entry.hour24)
                        .put("minute", entry.minute)
                        .put("status", entry.status)
                        .put("simSlot", entry.simSlot ?: JSONObject.NULL)
                        .put("badge", entry.badge.name)
                )
            }
            array.put(
                JSONObject()
                    .put("id", contact.id)
                    .put("displayName", contact.displayName ?: JSONObject.NULL)
                    .put("phoneNumber", contact.phoneNumber)
                    .put("regionLabel", contact.regionLabel)
                    .put("isFavorite", contact.isFavorite)
                    .put("entries", entriesArray)
            )
        }
        prefs.edit().putString(KEY_CONTACTS, array.toString()).apply()
    }

    fun resetToDefaults(): List<ContactRecord> {
        val defaults = defaultContacts()
        saveContacts(defaults)
        return defaults
    }

    private companion object {
        const val PREFS_NAME = "local_contacts_dialer_prefs_v2"
        const val KEY_CONTACTS = "contacts_json"
    }
}

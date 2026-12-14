package com.challenge.calllog

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.challenge.calllog.data.LocalCallLogStore
import com.challenge.calllog.model.CallLogEntry
import com.challenge.calllog.model.ContactRecord
import com.challenge.calllog.model.NetworkBadge
import com.challenge.calllog.model.defaultSampleEntries
import com.challenge.calllog.model.formatPhoneNumber
import com.challenge.calllog.ui.CallDetailsScreen
import com.challenge.calllog.ui.ContactsHomeScreen
import java.util.Calendar

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.BLACK),
            navigationBarStyle = SystemBarStyle.dark(Color.BLACK)
        )

        val store = LocalCallLogStore(applicationContext)

        setContent {
            var contacts by remember { mutableStateOf(store.loadContacts()) }
            var selectedContactId by remember { mutableStateOf<String?>(null) }

            fun persist(updated: List<ContactRecord>) {
                contacts = updated
                store.saveContacts(updated)
            }

            fun mutateSelected(transform: (ContactRecord) -> ContactRecord) {
                val activeId = selectedContactId ?: return
                persist(
                    contacts.map { item ->
                        if (item.id == activeId) transform(item) else item
                    }
                )
            }

            MaterialTheme(colorScheme = darkColorScheme()) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    val activeContact = contacts.firstOrNull { it.id == selectedContactId }

                    BackHandler(enabled = activeContact != null) {
                        selectedContactId = null
                    }

                    if (activeContact == null) {
                        ContactsHomeScreen(
                            contacts = contacts,
                            onOpenContact = { selectedContactId = it.id },
                            onDialOrOpenNumber = { rawInput, simSlot ->
                                val digits = rawInput.filter { it.isDigit() || it == '+' }
                                val existing = contacts.firstOrNull { it.rawNumber == digits }
                                val now = Calendar.getInstance()
                                val newEntry = CallLogEntry(
                                    hour24 = now.get(Calendar.HOUR_OF_DAY),
                                    minute = now.get(Calendar.MINUTE),
                                    simSlot = simSlot,
                                    badge = NetworkBadge.HD
                                )
                                if (existing != null) {
                                    persist(
                                        contacts.map {
                                            if (it.id == existing.id) {
                                                it.copy(entries = listOf(newEntry) + it.entries)
                                            } else {
                                                it
                                            }
                                        }
                                    )
                                    selectedContactId = existing.id
                                } else {
                                    val created = ContactRecord(
                                        phoneNumber = formatPhoneNumber(rawInput),
                                        entries = listOf(newEntry)
                                    )
                                    persist(listOf(created) + contacts)
                                    selectedContactId = created.id
                                }
                            },
                            onAddContact = { displayName, phoneNumber, regionLabel ->
                                val now = Calendar.getInstance()
                                val created = ContactRecord(
                                    displayName = displayName,
                                    phoneNumber = formatPhoneNumber(phoneNumber),
                                    regionLabel = regionLabel,
                                    entries = listOf(
                                        CallLogEntry(
                                            hour24 = now.get(Calendar.HOUR_OF_DAY),
                                            minute = now.get(Calendar.MINUTE),
                                            simSlot = 1,
                                            badge = NetworkBadge.HD
                                        )
                                    )
                                )
                                persist(listOf(created) + contacts)
                                selectedContactId = created.id
                            },
                            onDeleteContact = { targetId ->
                                persist(contacts.filterNot { it.id == targetId })
                            }
                        )
                    } else {
                        CallDetailsScreen(
                            contact = activeContact,
                            onBack = { selectedContactId = null },
                            onDeleteEntry = { entryId ->
                                mutateSelected { current ->
                                    current.copy(entries = current.entries.filterNot { it.id == entryId })
                                }
                            },
                            onClearAll = {
                                mutateSelected { current -> current.copy(entries = emptyList()) }
                            },
                            onAddEntry = { hour24, minute, datePrefix, simSlot, badge ->
                                val added = CallLogEntry(
                                    hour24 = hour24,
                                    minute = minute,
                                    datePrefix = datePrefix,
                                    simSlot = simSlot,
                                    badge = badge
                                )
                                mutateSelected { current ->
                                    current.copy(entries = listOf(added) + current.entries)
                                }
                            },
                            onUpdateEntryTime = { entryId, hour24, minute, datePrefix, simSlot, badge ->
                                mutateSelected { current ->
                                    current.copy(
                                        entries = current.entries.map { entry ->
                                            if (entry.id == entryId) {
                                                entry.copy(
                                                    hour24 = hour24,
                                                    minute = minute,
                                                    datePrefix = datePrefix,
                                                    simSlot = simSlot,
                                                    badge = badge
                                                )
                                            } else {
                                                entry
                                            }
                                        }
                                    )
                                }
                            },
                            onUpdateDisplayName = { newName ->
                                mutateSelected { current -> current.copy(displayName = newName) }
                            },
                            onToggleFavorite = {
                                mutateSelected { current -> current.copy(isFavorite = !current.isFavorite) }
                            },
                            onResetDefaults = {
                                mutateSelected { current -> current.copy(entries = defaultSampleEntries()) }
                            }
                        )
                    }
                }
            }
        }
    }
}

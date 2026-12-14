package com.challenge.calllog

import android.Manifest
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.graphics.Color
import android.net.Uri
import android.provider.Settings
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.challenge.calllog.data.LocalCallLogStore
import com.challenge.calllog.data.SystemCallLogReader
import com.challenge.calllog.data.normalizeSaudiDigits
import com.challenge.calllog.model.CallLogEntry
import com.challenge.calllog.model.ContactRecord
import com.challenge.calllog.model.NetworkBadge
import com.challenge.calllog.model.defaultSampleEntries
import com.challenge.calllog.model.formatPhoneNumber
import com.challenge.calllog.model.sortCallLogEntries
import com.challenge.calllog.ui.CallDetailsScreen
import com.challenge.calllog.ui.ContactsHomeScreen
import java.util.Calendar

class MainActivity : ComponentActivity() {
    private val incomingTelNumber = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.BLACK),
            navigationBarStyle = SystemBarStyle.dark(Color.BLACK)
        )

        incomingTelNumber.value = extractTelNumber(intent)
        val store = LocalCallLogStore(applicationContext)

        setContent {
            var contacts by remember {
                mutableStateOf(
                    store.loadContacts().map { it.copy(entries = sortCallLogEntries(it.entries)) }
                )
            }
            var selectedContactId by remember { mutableStateOf<String?>(null) }

            fun persist(updated: List<ContactRecord>) {
                contacts = updated
                store.saveContacts(updated)
            }

            fun syncFromDeviceCallLog(showToast: Boolean) {
                val imported = SystemCallLogReader.readRecentContacts(applicationContext)
                if (imported.isNotEmpty()) {
                    persist(SystemCallLogReader.mergeWithLocal(contacts, imported))
                    if (showToast) {
                        Toast.makeText(
                            applicationContext,
                            "تم سحب ${imported.size} رقم من سجل الهاتف",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                } else if (showToast) {
                    Toast.makeText(
                        applicationContext,
                        "لا توجد مكالمات جديدة أو الإذن غير مفعّل",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            val requiredPermissions = arrayOf(
                Manifest.permission.READ_CALL_LOG,
                Manifest.permission.READ_CONTACTS
            )

            val callLogPermissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestMultiplePermissions()
            ) { results ->
                val granted = results[Manifest.permission.READ_CALL_LOG] == true ||
                    SystemCallLogReader.hasPermission(applicationContext)
                if (granted) {
                    syncFromDeviceCallLog(showToast = true)
                } else {
                    Toast.makeText(
                        applicationContext,
                        "اسمح بإذن سجل المكالمات من شاشة الأذونات",
                        Toast.LENGTH_LONG
                    ).show()
                    runCatching {
                        startActivity(
                            Intent(
                                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                Uri.fromParts("package", packageName, null)
                            )
                        )
                    }
                }
            }

            LaunchedEffect(Unit) {
                if (SystemCallLogReader.hasPermission(applicationContext)) {
                    syncFromDeviceCallLog(showToast = false)
                } else {
                    callLogPermissionLauncher.launch(requiredPermissions)
                }
            }

            fun openOrCreateNumber(rawInput: String, simSlot: Int = 1, addFreshLog: Boolean = true) {
                val normalizedDigits = normalizePhoneDigits(rawInput)
                if (normalizedDigits.isBlank()) return

                val existing = contacts.firstOrNull {
                    normalizePhoneDigits(it.rawNumber) == normalizedDigits
                }
                val now = Calendar.getInstance()
                val newEntry = CallLogEntry(
                    hour24 = now.get(Calendar.HOUR_OF_DAY),
                    minute = now.get(Calendar.MINUTE),
                    simSlot = simSlot,
                    badge = NetworkBadge.HD
                )

                if (existing != null) {
                    if (addFreshLog) {
                        persist(
                            contacts.map {
                                if (it.id == existing.id) {
                                    it.copy(entries = sortCallLogEntries(listOf(newEntry) + it.entries))
                                } else {
                                    it
                                }
                            }
                        )
                    }
                    selectedContactId = existing.id
                } else {
                    val created = ContactRecord(
                        phoneNumber = formatPhoneNumber(normalizedDigits),
                        entries = listOf(newEntry)
                    )
                    persist(listOf(created) + contacts)
                    selectedContactId = created.id
                }
            }

            val pendingTel = incomingTelNumber.value
            LaunchedEffect(pendingTel) {
                if (!pendingTel.isNullOrBlank()) {
                    openOrCreateNumber(pendingTel, simSlot = 1, addFreshLog = true)
                    incomingTelNumber.value = null
                }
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
                                openOrCreateNumber(rawInput, simSlot = simSlot, addFreshLog = true)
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
                            },
                            onSyncSystemCallLog = {
                                if (SystemCallLogReader.hasPermission(applicationContext)) {
                                    syncFromDeviceCallLog(showToast = true)
                                } else {
                                    callLogPermissionLauncher.launch(requiredPermissions)
                                }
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
                            onAddEntry = { hour24, minute, datePrefix, simSlot, badge, status ->
                                val added = CallLogEntry(
                                    hour24 = hour24,
                                    minute = minute,
                                    datePrefix = datePrefix,
                                    status = status,
                                    simSlot = simSlot,
                                    badge = badge
                                )
                                mutateSelected { current ->
                                    current.copy(entries = sortCallLogEntries(listOf(added) + current.entries))
                                }
                            },
                            onUpdateEntryTime = { entryId, hour24, minute, datePrefix, simSlot, badge, status ->
                                mutateSelected { current ->
                                    val updatedList = current.entries.map { entry ->
                                        if (entry.id == entryId) {
                                            entry.copy(
                                                hour24 = hour24,
                                                minute = minute,
                                                datePrefix = datePrefix,
                                                status = status,
                                                simSlot = simSlot,
                                                badge = badge
                                            )
                                        } else {
                                            entry
                                        }
                                    }
                                    current.copy(entries = sortCallLogEntries(updatedList))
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

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        extractTelNumber(intent)?.let { number ->
            incomingTelNumber.value = number
        }
    }

    private fun extractTelNumber(intent: Intent?): String? {
        if (intent == null) return null
        val action = intent.action
        if (action != Intent.ACTION_DIAL && action != Intent.ACTION_VIEW) return null
        val data = intent.data ?: return null
        if (!data.scheme.equals("tel", ignoreCase = true)) return null
        return Uri.decode(data.schemeSpecificPart)?.trim()?.takeIf { it.isNotEmpty() }
    }

    private fun normalizePhoneDigits(raw: String): String = normalizeSaudiDigits(raw)
}

package com.challenge.calllog

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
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
import com.challenge.calllog.ui.CallDetailsScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.BLACK),
            navigationBarStyle = SystemBarStyle.dark(Color.BLACK)
        )

        val store = LocalCallLogStore(applicationContext)

        setContent {
            var entries by remember { mutableStateOf(store.loadEntries()) }

            MaterialTheme(colorScheme = darkColorScheme()) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    CallDetailsScreen(
                        entries = entries,
                        onDeleteEntry = { targetId ->
                            val updated = entries.filterNot { it.id == targetId }
                            entries = updated
                            store.saveEntries(updated)
                        },
                        onClearAll = {
                            entries = emptyList()
                            store.saveEntries(emptyList())
                        },
                        onUpdateEntryTime = { targetId, hour24, minute, datePrefix ->
                            val updated = entries.map { item ->
                                if (item.id == targetId) {
                                    item.copy(
                                        hour24 = hour24,
                                        minute = minute,
                                        datePrefix = datePrefix
                                    )
                                } else {
                                    item
                                }
                            }
                            entries = updated
                            store.saveEntries(updated)
                        },
                        onResetDefaults = {
                            entries = store.resetToDefaults()
                        }
                    )
                }
            }
        }
    }
}

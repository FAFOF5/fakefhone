package com.challenge.calllog.ui

import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.challenge.calllog.model.ContactRecord
import com.challenge.calllog.model.formatPhoneNumber
import com.challenge.calllog.model.toArabicDigits

enum class HomeTab(val label: String, val icon: ImageVector) {
    DIALER("الهاتف", Icons.Filled.Call),
    CONTACTS("جهات الاتصال", Icons.Filled.Person),
    FAVORITES("المفضلة", Icons.Filled.StarBorder)
}

@Composable
fun ContactsHomeScreen(
    contacts: List<ContactRecord>,
    onOpenContact: (ContactRecord) -> Unit,
    onDialOrOpenNumber: (rawNumber: String, simSlot: Int) -> Unit,
    onAddContact: (displayName: String?, phoneNumber: String, regionLabel: String) -> Unit,
    onDeleteContact: (String) -> Unit,
    onSyncSystemCallLog: () -> Unit
) {
    var activeTab by remember { mutableStateOf(HomeTab.DIALER) }
    var searchQuery by remember { mutableStateOf("") }
    var dialInput by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = DialerColors.ScreenBlack,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DialerColors.ScreenBlack)
                    .statusBarsPadding()
                    .height(52.dp)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = activeTab.label,
                    color = DialerColors.PrimaryText,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Medium
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onSyncSystemCallLog) {
                        Icon(
                            imageVector = Icons.Filled.Sync,
                            contentDescription = "سحب سجل الهاتف",
                            tint = DialerColors.ActionGreen,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    IconButton(onClick = { showAddDialog = true }) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = "إضافة رقم جديد",
                            tint = DialerColors.PrimaryText,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        },
        bottomBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DialerColors.ScreenBlack)
                    .navigationBarsPadding()
                    .height(58.dp)
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                HomeTab.entries.forEach { tab ->
                    val selected = activeTab == tab
                    val tint = if (selected) DialerColors.ActionGreen else DialerColors.PrimaryText
                    val icon = if (tab == HomeTab.FAVORITES && selected) Icons.Filled.Star else tab.icon
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { activeTab = tab }
                            .padding(vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = tab.label,
                            tint = tint,
                            modifier = Modifier.size(21.dp)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = tab.label,
                            color = tint,
                            fontSize = 10.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        when (activeTab) {
            HomeTab.DIALER -> {
                DialpadPane(
                    input = dialInput,
                    onDigit = { dialInput += it },
                    onReplace = { dialInput = it },
                    onBackspace = {
                        if (dialInput.isNotEmpty()) {
                            dialInput = dialInput.dropLast(1)
                        }
                    },
                    onClear = { dialInput = "" },
                    onOpenWithSim = { simSlot ->
                        val cleaned = dialInput.trim()
                        if (cleaned.isNotEmpty()) {
                            onDialOrOpenNumber(cleaned, simSlot)
                        }
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                )
            }

            HomeTab.CONTACTS, HomeTab.FAVORITES -> {
                val baseList = if (activeTab == HomeTab.FAVORITES) {
                    contacts.filter { it.isFavorite }
                } else {
                    contacts
                }
                val filtered = baseList.filter { item ->
                    searchQuery.isBlank() ||
                        item.phoneNumber.contains(searchQuery.trim(), ignoreCase = true) ||
                        item.rawNumber.contains(searchQuery.trim(), ignoreCase = true) ||
                        (item.displayName?.contains(searchQuery.trim(), ignoreCase = true) == true)
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(DialerColors.ScreenBlack)
                        .padding(innerPadding)
                        .padding(horizontal = 14.dp)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        placeholder = {
                            Text(
                                text = "ابحث بالاسم أو الرقم",
                                color = DialerColors.SecondaryText,
                                fontSize = 13.5.sp
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = null,
                                tint = DialerColors.SecondaryText,
                                modifier = Modifier.size(19.dp)
                            )
                        },
                        shape = RoundedCornerShape(22.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = DialerColors.CardSurface,
                            unfocusedContainerColor = DialerColors.CardSurface,
                            focusedBorderColor = DialerColors.HairlineDivider,
                            unfocusedBorderColor = Color.Transparent,
                            focusedTextColor = DialerColors.PrimaryText,
                            unfocusedTextColor = DialerColors.PrimaryText
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    if (filtered.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(DialerColors.CardSurface)
                                .padding(vertical = 36.dp, horizontal = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "اضغط + لإضافة أي رقم أو استخدم لوحة الهاتف",
                                color = DialerColors.SecondaryText,
                                fontSize = 13.5.sp
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(DialerColors.CardSurface),
                            contentPadding = PaddingValues(vertical = 2.dp)
                        ) {
                            itemsIndexed(filtered, key = { _, item -> item.id }) { idx, contact ->
                                ContactListRow(
                                    contact = contact,
                                    onClick = { onOpenContact(contact) },
                                    onLongDelete = { onDeleteContact(contact.id) }
                                )
                                if (idx < filtered.lastIndex) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(horizontal = 16.dp),
                                        thickness = 0.5.dp,
                                        color = DialerColors.HairlineDivider
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddNumberDialog(
            onDismiss = { showAddDialog = false },
            onSave = { name, number, region ->
                showAddDialog = false
                onAddContact(name, number, region)
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ContactListRow(
    contact: ContactRecord,
    onClick: () -> Unit,
    onLongDelete: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongDelete
            )
            .padding(horizontal = 16.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(DialerColors.AvatarBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Person,
                contentDescription = null,
                tint = DialerColors.AvatarGlyph,
                modifier = Modifier.size(26.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            if (!contact.displayName.isNullOrBlank()) {
                Text(
                    text = contact.displayName,
                    color = DialerColors.PrimaryText,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(1.dp))
                LtrText(
                    text = contact.formattedNumber,
                    color = DialerColors.SecondaryText,
                    fontSize = 12.sp
                )
            } else {
                LtrText(
                    text = contact.formattedNumber,
                    color = DialerColors.PrimaryText,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(1.dp))
                Text(
                    text = contact.regionLabel,
                    color = DialerColors.SecondaryText,
                    fontSize = 11.5.sp
                )
            }
        }
        val latest = contact.entries.firstOrNull()
        if (latest != null) {
            Text(
                text = latest.formattedTimestamp(),
                color = DialerColors.SecondaryText,
                fontSize = 11.5.sp
            )
        }
    }
}

private data class DialKey(
    val digit: String,
    val latin: String,
    val arabic: String
)

private val DIAL_ROWS: List<List<DialKey>> = listOf(
    listOf(
        DialKey("1", "", "∞"),
        DialKey("2", "ABC", "ب ت ث أ"),
        DialKey("3", "DEF", "د ذ ر ز")
    ),
    listOf(
        DialKey("4", "GHI", "س ش ص ض"),
        DialKey("5", "JKL", "ط ظ ع غ"),
        DialKey("6", "MNO", "ف ق ك ل م")
    ),
    listOf(
        DialKey("7", "PQRS", "ن ه و ي"),
        DialKey("8", "TUV", "ج ح خ"),
        DialKey("9", "WXYZ", "ء ة ى")
    ),
    listOf(
        DialKey("*", "(P)", ""),
        DialKey("0", "+", ""),
        DialKey("#", "(W)", "")
    )
)

private fun readClipboardPhoneNumber(context: Context): String? {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return null
    val clip = cm.primaryClip ?: return null
    if (clip.itemCount == 0) return null
    val raw = clip.getItemAt(0).coerceToText(context)?.toString()?.trim().orEmpty()
    val filtered = raw.filter { it.isDigit() || it == '+' || it == '*' || it == '#' }
    val digitCount = filtered.count { it.isDigit() }
    return if (digitCount >= 3) filtered else null
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DialpadPane(
    input: String,
    onDigit: (String) -> Unit,
    onReplace: (String) -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    onOpenWithSim: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var clipboardPhone by remember { mutableStateOf(readClipboardPhoneNumber(context)) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                clipboardPhone = readClipboardPhoneNumber(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Column(
        modifier = modifier
            .background(DialerColors.ScreenBlack)
            .padding(horizontal = 20.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .combinedClickable(
                        onClick = {
                            val pasted = readClipboardPhoneNumber(context)
                            if (pasted != null && input.isEmpty()) {
                                onReplace(pasted)
                            }
                        },
                        onLongClick = {
                            val pasted = readClipboardPhoneNumber(context)
                            if (pasted != null) {
                                onReplace(pasted)
                            }
                        }
                    )
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                LtrText(
                    text = if (input.isEmpty()) "أدخل أي رقم" else formatPhoneNumber(input),
                    color = if (input.isEmpty()) DialerColors.SecondaryText else DialerColors.PrimaryText,
                    fontSize = if (input.isEmpty()) 20.sp else 29.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            val suggestion = clipboardPhone
            if (!suggestion.isNullOrBlank() && suggestion != input) {
                Spacer(modifier = Modifier.height(10.dp))
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .background(DialerColors.PopupSurface)
                        .clickable { onReplace(suggestion) }
                        .padding(horizontal = 18.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "انقر للصق",
                        color = DialerColors.ActionGreen,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(1.dp))
                    LtrText(
                        text = formatPhoneNumber(suggestion),
                        color = DialerColors.PrimaryText,
                        fontSize = 12.sp
                    )
                }
            }
        }

        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                DIAL_ROWS.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        row.forEach { key ->
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(58.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onDigit(key.digit) },
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = if (key.digit in "0".."9") toArabicDigits(key.digit) else key.digit,
                                    color = DialerColors.PrimaryText,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                if (key.latin.isNotEmpty()) {
                                    Text(
                                        text = key.latin,
                                        color = DialerColors.SecondaryText,
                                        fontSize = 9.sp,
                                        lineHeight = 10.sp
                                    )
                                }
                                if (key.arabic.isNotEmpty()) {
                                    Text(
                                        text = key.arabic,
                                        color = DialerColors.SecondaryText,
                                        fontSize = 8.5.sp,
                                        lineHeight = 10.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = { onOpenWithSim(1) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = DialerColors.ActionGreen,
                    contentColor = DialerColors.PrimaryText
                ),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Call,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                LtrText(
                    text = "mobily",
                    color = DialerColors.PrimaryText,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            Button(
                onClick = { onOpenWithSim(2) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = DialerColors.ActionGreen,
                    contentColor = DialerColors.PrimaryText
                ),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Call,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                LtrText(
                    text = "stc ksa",
                    color = DialerColors.PrimaryText,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .combinedClickable(
                        onClick = onBackspace,
                        onLongClick = onClear
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Backspace,
                    contentDescription = "حذف رقم",
                    tint = DialerColors.SecondaryText,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun AddNumberDialog(
    onDismiss: () -> Unit,
    onSave: (displayName: String?, phoneNumber: String, regionLabel: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var region by remember { mutableStateOf("المملكة العربية السعودية") }
    var selectedSim by remember { mutableIntStateOf(1) }

    Dialog(onDismissRequest = onDismiss) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = DialerColors.PopupSurface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "إضافة رقم أو جهة اتصال",
                        color = DialerColors.PrimaryText,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            singleLine = true,
                            label = { Text("رقم الهاتف (مثال: 0566322742)") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = DialerColors.ActionGreen,
                                unfocusedBorderColor = DialerColors.HairlineDivider,
                                focusedTextColor = DialerColors.PrimaryText,
                                unfocusedTextColor = DialerColors.PrimaryText,
                                focusedLabelColor = DialerColors.ActionGreen,
                                unfocusedLabelColor = DialerColors.SecondaryText
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        singleLine = true,
                        label = { Text("الاسم (اختياري)") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = DialerColors.ActionGreen,
                            unfocusedBorderColor = DialerColors.HairlineDivider,
                            focusedTextColor = DialerColors.PrimaryText,
                            unfocusedTextColor = DialerColors.PrimaryText,
                            focusedLabelColor = DialerColors.ActionGreen,
                            unfocusedLabelColor = DialerColors.SecondaryText
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = region,
                        onValueChange = { region = it },
                        singleLine = true,
                        label = { Text("الدولة / الوصف") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = DialerColors.ActionGreen,
                            unfocusedBorderColor = DialerColors.HairlineDivider,
                            focusedTextColor = DialerColors.PrimaryText,
                            unfocusedTextColor = DialerColors.PrimaryText,
                            focusedLabelColor = DialerColors.ActionGreen,
                            unfocusedLabelColor = DialerColors.SecondaryText
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(1, 2).forEach { slot ->
                            val active = selectedSim == slot
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        if (active) DialerColors.ActionGreen.copy(alpha = 0.22f)
                                        else DialerColors.CardSurface
                                    )
                                    .clickable { selectedSim = slot }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "شريحة $slot",
                                    color = if (active) DialerColors.ActionGreen else DialerColors.SecondaryText,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onDismiss,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DialerColors.PillDark,
                                contentColor = DialerColors.PrimaryText
                            ),
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                        ) {
                            Text("إلغاء", fontSize = 14.sp)
                        }
                        Button(
                            onClick = {
                                if (phone.isNotBlank()) {
                                    onSave(
                                        name.trim().ifBlank { null },
                                        phone.trim(),
                                        region.trim().ifBlank { "المملكة العربية السعودية" }
                                    )
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DialerColors.ActionGreen,
                                contentColor = DialerColors.ScreenBlack
                            ),
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                        ) {
                            Text("فتح", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

package com.challenge.calllog.ui

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBackIos
import androidx.compose.material.icons.automirrored.filled.CallMade
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.challenge.calllog.model.CallLogEntry
import com.challenge.calllog.model.NetworkBadge
import com.challenge.calllog.model.formatArabic12HourTime

private val ScreenBlack = Color(0xFF000000)
private val CardCharcoal = Color(0xFF1C1C1E)
private val PopupCharcoal = Color(0xFF28282B)
private val PillButtonDark = Color(0xFF3A3A3D)
private val HairlineDivider = Color(0xFF2C2C2E)
private val PrimaryWhite = Color(0xFFFFFFFF)
private val SecondaryGrey = Color(0xFF8E8E93)
private val AvatarBg = Color(0xFF5A5A5E)
private val AvatarGlyph = Color(0xFFE5E5EA)
private val ActionGreen = Color(0xFF34C759)
private val DangerRed = Color(0xFFFF453A)

@Composable
fun CallDetailsScreen(
    entries: List<CallLogEntry>,
    onDeleteEntry: (String) -> Unit,
    onClearAll: () -> Unit,
    onUpdateEntryTime: (id: String, hour24: Int, minute: Int, datePrefix: String?) -> Unit,
    onResetDefaults: () -> Unit,
    displayNumber: String = "056 632 2742",
    rawNumber: String = "0566322742",
    regionLabel: String = "المملكة العربية السعودية"
) {
    val context = LocalContext.current
    val listState = rememberLazyListState()
    val showCollapsedTitle by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 190
        }
    }

    var menuEntry by remember { mutableStateOf<CallLogEntry?>(null) }
    var deleteCandidate by remember { mutableStateOf<CallLogEntry?>(null) }
    var showClearAllDialog by remember { mutableStateOf(false) }
    var timeEditCandidate by remember { mutableStateOf<CallLogEntry?>(null) }
    var editBeforeCallNumber by remember { mutableStateOf<String?>(null) }
    var showMoreMenu by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = ScreenBlack,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ScreenBlack)
                    .statusBarsPadding()
                    .height(52.dp)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        Toast.makeText(context, "رجوع", Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBackIos,
                        contentDescription = "رجوع",
                        tint = PrimaryWhite,
                        modifier = Modifier.size(20.dp)
                    )
                }
                AnimatedVisibility(
                    visible = showCollapsedTitle,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    LtrText(
                        text = displayNumber,
                        color = PrimaryWhite,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }
            }
        },
        bottomBar = {
            BottomActionBar(
                showMoreMenu = showMoreMenu,
                onDismissMore = { showMoreMenu = false },
                onCreateContact = {
                    Toast.makeText(context, "إنشاء جهة اتصال جديدة", Toast.LENGTH_SHORT).show()
                },
                onSaveExisting = {
                    Toast.makeText(context, "حفظ إلى جهة اتصال موجودة", Toast.LENGTH_SHORT).show()
                },
                onToggleMore = { showMoreMenu = true },
                onRestoreSamples = {
                    showMoreMenu = false
                    onResetDefaults()
                    Toast.makeText(context, "تمت استعادة السجلات الافتراضية", Toast.LENGTH_SHORT).show()
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .background(ScreenBlack)
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 20.dp)
        ) {
            item(key = "header") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp, bottom = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(92.dp)
                            .clip(CircleShape)
                            .background(AvatarBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Person,
                            contentDescription = null,
                            tint = AvatarGlyph,
                            modifier = Modifier.size(64.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    LtrText(
                        text = displayNumber,
                        color = PrimaryWhite,
                        fontSize = 27.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            item(key = "quick_actions") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionCard(
                        icon = Icons.Filled.Call,
                        label = "مكالمة",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$rawNumber"))
                            runCatching { context.startActivity(intent) }
                        }
                    )
                    QuickActionCard(
                        icon = Icons.Filled.ChatBubbleOutline,
                        label = "رسالة",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:$rawNumber"))
                            runCatching { context.startActivity(intent) }
                        }
                    )
                    QuickActionCard(
                        icon = Icons.Filled.Videocam,
                        label = "مكالمة فيديو",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            Toast.makeText(context, "بدء مكالمة فيديو تجريبية", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
            }

            item(key = "phone_card") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(CardCharcoal)
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    LtrText(
                        text = displayNumber,
                        color = PrimaryWhite,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = regionLabel,
                        color = SecondaryGrey,
                        fontSize = 13.sp
                    )
                }
                Spacer(modifier = Modifier.height(18.dp))
            }

            item(key = "log_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "سجل المكالمات",
                        color = PrimaryWhite,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = if (entries.isEmpty()) "استعادة" else "حذف",
                        color = ActionGreen,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                if (entries.isEmpty()) {
                                    onResetDefaults()
                                } else {
                                    showClearAllDialog = true
                                }
                            }
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            item(key = "log_container") {
                if (entries.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(CardCharcoal)
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "لا توجد سجلات حالياً",
                            color = SecondaryGrey,
                            fontSize = 14.sp
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(CardCharcoal)
                    ) {
                        entries.forEachIndexed { index, entry ->
                            CallLogRow(
                                entry = entry,
                                onOpenMenu = { menuEntry = entry }
                            )
                            if (index < entries.lastIndex) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    thickness = 0.6.dp,
                                    color = HairlineDivider
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    menuEntry?.let { selected ->
        CallEntryContextDialog(
            entry = selected,
            onDismiss = { menuEntry = null },
            onDeleteClick = {
                menuEntry = null
                deleteCandidate = selected
            },
            onEditBeforeCallClick = {
                menuEntry = null
                editBeforeCallNumber = selected.rawNumber
            },
            onChangeTimeClick = {
                menuEntry = null
                timeEditCandidate = selected
            }
        )
    }

    deleteCandidate?.let { target ->
        ConfirmDeleteDialog(
            message = "هل تريد حذف سجل المكالمات المحدد؟",
            onDismiss = { deleteCandidate = null },
            onConfirm = {
                onDeleteEntry(target.id)
                deleteCandidate = null
            }
        )
    }

    if (showClearAllDialog) {
        ConfirmDeleteDialog(
            message = "هل تريد حذف جميع سجلات المكالمات؟",
            onDismiss = { showClearAllDialog = false },
            onConfirm = {
                onClearAll()
                showClearAllDialog = false
            }
        )
    }

    timeEditCandidate?.let { target ->
        ChangeTimeDialog(
            entry = target,
            onDismiss = { timeEditCandidate = null },
            onSave = { hour24, minute, datePrefix ->
                onUpdateEntryTime(target.id, hour24, minute, datePrefix)
                timeEditCandidate = null
            }
        )
    }

    editBeforeCallNumber?.let { initialNumber ->
        EditBeforeCallDialog(
            initialNumber = initialNumber,
            onDismiss = { editBeforeCallNumber = null },
            onDial = { edited ->
                editBeforeCallNumber = null
                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$edited"))
                runCatching { context.startActivity(intent) }
            }
        )
    }
}

@Composable
private fun QuickActionCard(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .height(74.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(CardCharcoal)
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = PrimaryWhite,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            color = PrimaryWhite,
            fontSize = 12.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CallLogRow(
    entry: CallLogEntry,
    onOpenMenu: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = onOpenMenu,
                onLongClick = onOpenMenu
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = entry.formattedTimestamp(),
            color = PrimaryWhite,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            LtrText(
                text = entry.displayNumber,
                color = SecondaryGrey,
                fontSize = 12.sp
            )
            when (entry.badge) {
                NetworkBadge.HD -> TinyTagBadge(text = "HD")
                NetworkBadge.WIFI_HD -> TinyTagBadge(text = "Wi-Fi")
                NetworkBadge.NONE -> Unit
            }
            if (entry.simSlot != null) {
                TinyTagBadge(text = entry.simSlot.toString())
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.CallMade,
                contentDescription = null,
                tint = SecondaryGrey,
                modifier = Modifier.size(12.dp)
            )
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = entry.status,
            color = SecondaryGrey,
            fontSize = 12.sp
        )
    }
}

@Composable
private fun TinyTagBadge(text: String) {
    Box(
        modifier = Modifier
            .border(
                width = 0.7.dp,
                color = SecondaryGrey.copy(alpha = 0.7f),
                shape = RoundedCornerShape(3.dp)
            )
            .padding(horizontal = 3.dp, vertical = 0.5.dp),
        contentAlignment = Alignment.Center
    ) {
        LtrText(
            text = text,
            color = SecondaryGrey,
            fontSize = 8.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun CallEntryContextDialog(
    entry: CallLogEntry,
    onDismiss: () -> Unit,
    onDeleteClick: () -> Unit,
    onEditBeforeCallClick: () -> Unit,
    onChangeTimeClick: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = PopupCharcoal,
                tonalElevation = 8.dp,
                modifier = Modifier.fillMaxWidth(0.86f)
            ) {
                Column(modifier = Modifier.padding(vertical = 10.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 10.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        LtrText(
                            text = entry.rawNumber,
                            color = PrimaryWhite,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    PopupOptionRow(
                        label = "حذف سجل المكالمة",
                        textColor = PrimaryWhite,
                        onClick = onDeleteClick
                    )
                    PopupOptionRow(
                        label = "تحرير قبل الاتصال",
                        textColor = PrimaryWhite,
                        onClick = onEditBeforeCallClick
                    )
                    PopupOptionRow(
                        label = "تغيير الوقت",
                        textColor = ActionGreen,
                        onClick = onChangeTimeClick
                    )
                }
            }
        }
    }
}

@Composable
private fun PopupOptionRow(
    label: String,
    textColor: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 13.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            text = label,
            color = textColor,
            fontSize = 16.sp,
            fontWeight = FontWeight.Normal
        )
    }
}

@Composable
private fun ConfirmDeleteDialog(
    message: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = PopupCharcoal,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = message,
                        color = PrimaryWhite,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = onDismiss,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PillButtonDark,
                                contentColor = PrimaryWhite
                            ),
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                        ) {
                            Text(text = "إلغاء", fontSize = 15.sp, fontWeight = FontWeight.Medium)
                        }
                        Button(
                            onClick = onConfirm,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PillButtonDark,
                                contentColor = DangerRed
                            ),
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                        ) {
                            Text(text = "حذف", fontSize = 15.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ChangeTimeDialog(
    entry: CallLogEntry,
    onDismiss: () -> Unit,
    onSave: (hour24: Int, minute: Int, datePrefix: String?) -> Unit
) {
    val timePickerState = rememberTimePickerState(
        initialHour = entry.hour24,
        initialMinute = entry.minute,
        is24Hour = false
    )
    var dateText by remember(entry.id) { mutableStateOf(entry.datePrefix.orEmpty()) }

    Dialog(onDismissRequest = onDismiss) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = PopupCharcoal,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "تغيير الوقت",
                        color = PrimaryWhite,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    val previewTime = formatArabic12HourTime(
                        timePickerState.hour,
                        timePickerState.minute
                    )
                    val previewLabel = if (dateText.isBlank()) {
                        previewTime
                    } else {
                        "${dateText.trim()}، $previewTime"
                    }
                    Text(
                        text = previewLabel,
                        color = ActionGreen,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        TimePicker(
                            state = timePickerState,
                            colors = TimePickerDefaults.colors(
                                clockDialColor = CardCharcoal,
                                selectorColor = ActionGreen,
                                containerColor = PopupCharcoal,
                                periodSelectorBorderColor = HairlineDivider,
                                periodSelectorSelectedContainerColor = ActionGreen.copy(alpha = 0.22f),
                                periodSelectorSelectedContentColor = ActionGreen,
                                periodSelectorUnselectedContentColor = SecondaryGrey,
                                timeSelectorSelectedContainerColor = PillButtonDark,
                                timeSelectorUnselectedContainerColor = CardCharcoal,
                                timeSelectorSelectedContentColor = PrimaryWhite,
                                timeSelectorUnselectedContentColor = SecondaryGrey
                            )
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = dateText,
                        onValueChange = { dateText = it },
                        singleLine = true,
                        label = { Text("التاريخ (اختياري، مثل: ١٣ ديسمبر)") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ActionGreen,
                            unfocusedBorderColor = HairlineDivider,
                            focusedTextColor = PrimaryWhite,
                            unfocusedTextColor = PrimaryWhite,
                            focusedLabelColor = ActionGreen,
                            unfocusedLabelColor = SecondaryGrey
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onDismiss,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PillButtonDark,
                                contentColor = PrimaryWhite
                            ),
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                        ) {
                            Text(text = "إلغاء", fontSize = 15.sp)
                        }
                        Button(
                            onClick = {
                                val normalizedDate = dateText.trim().ifBlank { null }
                                onSave(timePickerState.hour, timePickerState.minute, normalizedDate)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ActionGreen,
                                contentColor = ScreenBlack
                            ),
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                        ) {
                            Text(text = "حفظ", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EditBeforeCallDialog(
    initialNumber: String,
    onDismiss: () -> Unit,
    onDial: (String) -> Unit
) {
    var phone by remember(initialNumber) { mutableStateOf(initialNumber) }
    Dialog(onDismissRequest = onDismiss) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = PopupCharcoal,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "تحرير قبل الاتصال",
                        color = PrimaryWhite,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = ActionGreen,
                                unfocusedBorderColor = HairlineDivider,
                                focusedTextColor = PrimaryWhite,
                                unfocusedTextColor = PrimaryWhite
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = onDismiss) {
                            Text("إلغاء", color = SecondaryGrey)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        TextButton(onClick = { onDial(phone.trim()) }) {
                            Text("اتصال", color = ActionGreen, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BottomActionBar(
    showMoreMenu: Boolean,
    onDismissMore: () -> Unit,
    onCreateContact: () -> Unit,
    onSaveExisting: () -> Unit,
    onToggleMore: () -> Unit,
    onRestoreSamples: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(ScreenBlack)
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.Top
    ) {
        BottomBarItem(
            icon = Icons.Filled.Add,
            label = "إنشاء جهة اتصال جديدة",
            modifier = Modifier.weight(1f),
            onClick = onCreateContact
        )
        BottomBarItem(
            icon = Icons.Filled.PersonOutline,
            label = "حفظ إلى جهة اتصال\nموجودة",
            modifier = Modifier.weight(1f),
            onClick = onSaveExisting
        )
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.TopCenter) {
            BottomBarItem(
                icon = Icons.Filled.MoreVert,
                label = "المزيد",
                modifier = Modifier.fillMaxWidth(),
                onClick = onToggleMore
            )
            DropdownMenu(
                expanded = showMoreMenu,
                onDismissRequest = onDismissMore,
                containerColor = PopupCharcoal
            ) {
                DropdownMenuItem(
                    text = {
                        Text("استعادة السجلات الافتراضية", color = PrimaryWhite)
                    },
                    onClick = onRestoreSamples
                )
            }
        }
    }
}

@Composable
private fun BottomBarItem(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = PrimaryWhite,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            color = PrimaryWhite,
            fontSize = 11.sp,
            lineHeight = 14.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun LtrText(
    text: String,
    color: Color,
    fontSize: androidx.compose.ui.unit.TextUnit,
    fontWeight: FontWeight = FontWeight.Normal,
    modifier: Modifier = Modifier
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Text(
            text = text,
            color = color,
            fontSize = fontSize,
            fontWeight = fontWeight,
            modifier = modifier
        )
    }
}

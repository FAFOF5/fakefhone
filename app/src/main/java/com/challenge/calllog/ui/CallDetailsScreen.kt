package com.challenge.calllog.ui

import android.content.Intent
import android.provider.Settings
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBackIos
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
import androidx.compose.material3.TimeInput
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.challenge.calllog.model.CallLogEntry
import com.challenge.calllog.model.ContactRecord
import com.challenge.calllog.model.NetworkBadge
import com.challenge.calllog.model.formatArabic12HourTime
import com.challenge.calllog.model.formatCallDurationStatus
import com.challenge.calllog.model.parseDurationFromStatus

object DialerColors {
    val ScreenBlack = Color(0xFF000000)
    val CardSurface = Color(0xFF212123)
    val PopupSurface = Color(0xFF262629)
    val PillDark = Color(0xFF3A3A3E)
    val HairlineDivider = Color(0xFF323235)
    val PrimaryText = Color(0xFFF0F0F2)
    val SecondaryText = Color(0xFF8A8A8F)
    val MicroBadgeFill = Color(0xFF8A8A8F)
    val MicroBadgeText = Color(0xFF212123)
    val AvatarBg = Color(0xFF5A5A5E)
    val AvatarGlyph = Color(0xFFE5E5EA)
    val ActionGreen = Color(0xFF22C55E)
    val DangerRed = Color(0xFFFF453A)
}

@Composable
fun CallDetailsScreen(
    contact: ContactRecord,
    onBack: () -> Unit,
    onDeleteEntry: (String) -> Unit,
    onClearAll: () -> Unit,
    onAddEntry: (hour24: Int, minute: Int, datePrefix: String?, simSlot: Int?, badge: NetworkBadge, status: String) -> Unit,
    onUpdateEntryTime: (
        id: String,
        hour24: Int,
        minute: Int,
        datePrefix: String?,
        simSlot: Int?,
        badge: NetworkBadge,
        status: String
    ) -> Unit,
    onUpdateDisplayName: (String?) -> Unit,
    onToggleFavorite: () -> Unit,
    onResetDefaults: () -> Unit
) {
    val context = LocalContext.current
    val listState = rememberLazyListState()
    val showCollapsedTitle by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 175
        }
    }

    var menuEntry by remember { mutableStateOf<CallLogEntry?>(null) }
    var deleteCandidate by remember { mutableStateOf<CallLogEntry?>(null) }
    var showClearAllDialog by remember { mutableStateOf(false) }
    var timeEditCandidate by remember { mutableStateOf<CallLogEntry?>(null) }
    var showAddEntryDialog by remember { mutableStateOf(false) }
    var editBeforeCallNumber by remember { mutableStateOf<String?>(null) }
    var showEditNameDialog by remember { mutableStateOf(false) }
    var showMoreMenu by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = DialerColors.ScreenBlack,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DialerColors.ScreenBlack)
                    .statusBarsPadding()
                    .height(48.dp)
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBackIos,
                        contentDescription = "رجوع",
                        tint = DialerColors.PrimaryText,
                        modifier = Modifier.size(19.dp)
                    )
                }
                AnimatedVisibility(
                    visible = showCollapsedTitle,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    if (!contact.displayName.isNullOrBlank()) {
                        Text(
                            text = contact.displayName,
                            color = DialerColors.PrimaryText,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(start = 2.dp)
                        )
                    } else {
                        val collapsedDisplay = contact.formattedNumber
                            .split(" ")
                            .reversed()
                            .joinToString(" ")
                        LtrText(
                            text = collapsedDisplay,
                            color = DialerColors.PrimaryText,
                            fontSize = 18.5.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(start = 2.dp)
                        )
                    }
                }
            }
        },
        bottomBar = {
            BottomActionBar(
                showMoreMenu = showMoreMenu,
                onDismissMore = { showMoreMenu = false },
                onCreateContact = { showEditNameDialog = true },
                onSaveExisting = {
                    onToggleFavorite()
                    val msg = if (contact.isFavorite) "أُزيل من المفضلة" else "أُضيف إلى المفضلة"
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                },
                onToggleMore = { showMoreMenu = true },
                onAddLogEntry = {
                    showMoreMenu = false
                    showAddEntryDialog = true
                },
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
                .background(DialerColors.ScreenBlack)
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, bottom = 14.dp)
        ) {
            item(key = "header") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(86.dp)
                            .clip(CircleShape)
                            .background(DialerColors.AvatarBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Person,
                            contentDescription = null,
                            tint = DialerColors.AvatarGlyph,
                            modifier = Modifier.size(60.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    if (!contact.displayName.isNullOrBlank()) {
                        Text(
                            text = contact.displayName,
                            color = DialerColors.PrimaryText,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Medium
                        )
                    } else {
                        LtrText(
                            text = contact.formattedNumber,
                            color = DialerColors.PrimaryText,
                            fontSize = 25.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            item(key = "quick_actions") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickActionCard(
                        icon = Icons.Filled.Call,
                        label = "مكالمة",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${contact.rawNumber}"))
                            runCatching { context.startActivity(Intent.createChooser(intent, "اتصال عبر")) }
                        }
                    )
                    QuickActionCard(
                        icon = Icons.Filled.ChatBubbleOutline,
                        label = "رسالة",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:${contact.rawNumber}"))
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
                Spacer(modifier = Modifier.height(10.dp))
            }

            item(key = "phone_card") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(DialerColors.CardSurface)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    LtrText(
                        text = contact.formattedNumber,
                        color = DialerColors.PrimaryText,
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(1.dp))
                    Text(
                        text = contact.regionLabel,
                        color = DialerColors.SecondaryText,
                        fontSize = 12.sp
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
            }

            item(key = "log_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "سجل المكالمات",
                        color = DialerColors.PrimaryText,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = if (contact.entries.isEmpty()) "إضافة" else "حذف",
                        color = DialerColors.ActionGreen,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable {
                                if (contact.entries.isEmpty()) {
                                    showAddEntryDialog = true
                                } else {
                                    showClearAllDialog = true
                                }
                            }
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                }
            }

            item(key = "log_container") {
                if (contact.entries.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(DialerColors.CardSurface)
                            .clickable { showAddEntryDialog = true }
                            .padding(vertical = 28.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "لا توجد سجلات — اضغط لإضافة وقت",
                            color = DialerColors.SecondaryText,
                            fontSize = 13.sp
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(DialerColors.CardSurface)
                    ) {
                        contact.entries.forEachIndexed { index, entry ->
                            CallLogRow(
                                displayNumber = contact.formattedNumber,
                                entry = entry,
                                onOpenMenu = { menuEntry = entry }
                            )
                            if (index < contact.entries.lastIndex) {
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

    menuEntry?.let { selected ->
        CallEntryContextDialog(
            rawNumber = contact.rawNumber,
            onDismiss = { menuEntry = null },
            onDeleteClick = {
                menuEntry = null
                deleteCandidate = selected
            },
            onEditBeforeCallClick = {
                menuEntry = null
                editBeforeCallNumber = contact.rawNumber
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
            message = "هل تريد حذف سجل المكالمات المحدد؟",
            onDismiss = { showClearAllDialog = false },
            onConfirm = {
                onClearAll()
                showClearAllDialog = false
            }
        )
    }

    timeEditCandidate?.let { target ->
        val (initDurMin, initDurSec) = parseDurationFromStatus(target.status)
        TimeAndMetaDialog(
            title = "تغيير الوقت",
            initialHour24 = target.hour24,
            initialMinute = target.minute,
            initialDatePrefix = target.datePrefix,
            initialSimSlot = target.simSlot,
            initialBadge = target.badge,
            initialDurationMinutes = initDurMin,
            initialDurationSeconds = initDurSec,
            onDismiss = { timeEditCandidate = null },
            onSave = { h, m, d, sim, badge, statusText ->
                onUpdateEntryTime(target.id, h, m, d, sim, badge, statusText)
                timeEditCandidate = null
            }
        )
    }

    if (showAddEntryDialog) {
        TimeAndMetaDialog(
            title = "إضافة سجل مكالمة",
            initialHour24 = 17,
            initialMinute = 59,
            initialDatePrefix = null,
            initialSimSlot = 1,
            initialBadge = NetworkBadge.HD,
            initialDurationMinutes = 0,
            initialDurationSeconds = 0,
            onDismiss = { showAddEntryDialog = false },
            onSave = { h, m, d, sim, badge, statusText ->
                onAddEntry(h, m, d, sim, badge, statusText)
                showAddEntryDialog = false
            }
        )
    }

    editBeforeCallNumber?.let { initialNumber ->
        SimpleTextDialog(
            title = "تحرير قبل الاتصال",
            initialValue = initialNumber,
            confirmText = "اتصال",
            forceLtr = true,
            onDismiss = { editBeforeCallNumber = null },
            onConfirm = { edited ->
                editBeforeCallNumber = null
                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$edited"))
                runCatching { context.startActivity(Intent.createChooser(intent, "اتصال عبر")) }
            }
        )
    }

    if (showEditNameDialog) {
        SimpleTextDialog(
            title = "اسم جهة الاتصال",
            initialValue = contact.displayName.orEmpty(),
            confirmText = "حفظ",
            forceLtr = false,
            onDismiss = { showEditNameDialog = false },
            onConfirm = { updated ->
                showEditNameDialog = false
                onUpdateDisplayName(updated.ifBlank { null })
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
            .height(68.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(DialerColors.CardSurface)
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = DialerColors.PrimaryText,
            modifier = Modifier.size(21.dp)
        )
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = label,
            color = DialerColors.PrimaryText,
            fontSize = 11.5.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CallLogRow(
    displayNumber: String,
    entry: CallLogEntry,
    onOpenMenu: () -> Unit
) {
    val tightStyle = TextStyle(
        platformStyle = PlatformTextStyle(includeFontPadding = false)
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = onOpenMenu,
                onLongClick = onOpenMenu
            )
            .padding(horizontal = 16.dp, vertical = 9.5.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = entry.formattedTimestamp(),
            color = DialerColors.PrimaryText,
            fontSize = 14.5.sp,
            lineHeight = 18.sp,
            fontWeight = FontWeight.Normal,
            style = tightStyle
        )
        Spacer(modifier = Modifier.height(2.5.dp))
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.5.dp)
            ) {
                LtrText(
                    text = displayNumber,
                    color = DialerColors.SecondaryText,
                    fontSize = 11.5.sp
                )
                when (entry.badge) {
                    NetworkBadge.HD -> FilledMicroTag(text = "HD")
                    NetworkBadge.WIFI_HD -> FilledMicroTag(text = "Wi-Fi")
                    NetworkBadge.NONE -> Unit
                }
                if (entry.simSlot != null) {
                    ChamferedSimBadge(slot = entry.simSlot)
                }
                OutgoingHandsetGlyph(
                    tint = DialerColors.SecondaryText,
                    modifier = Modifier.size(11.5.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = entry.status,
            color = DialerColors.SecondaryText,
            fontSize = 11.5.sp,
            lineHeight = 14.5.sp,
            style = tightStyle
        )
    }
}

@Composable
private fun FilledMicroTag(text: String) {
    val minWidth = if (text == "Wi-Fi") 24.dp else 18.dp
    Box(
        modifier = Modifier
            .height(13.dp)
            .width(minWidth)
            .clip(RoundedCornerShape(2.5.dp))
            .background(DialerColors.MicroBadgeFill),
        contentAlignment = Alignment.Center
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Text(
                text = text,
                color = DialerColors.MicroBadgeText,
                fontSize = if (text == "Wi-Fi") 7.sp else 7.8.sp,
                lineHeight = 8.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                softWrap = false,
                style = TextStyle(
                    platformStyle = PlatformTextStyle(includeFontPadding = false)
                )
            )
        }
    }
}

@Composable
private fun ChamferedSimBadge(slot: Int) {
    Box(
        modifier = Modifier.size(width = 11.5.dp, height = 13.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cut = size.width * 0.36f
            // Cut top-left corner to match MagicOS RTL SIM card orientation
            val path = Path().apply {
                moveTo(cut, 0.5f)
                lineTo(size.width - 0.5f, 0.5f)
                lineTo(size.width - 0.5f, size.height - 0.5f)
                lineTo(0.5f, size.height - 0.5f)
                lineTo(0.5f, cut + 0.5f)
                close()
            }
            drawPath(path = path, color = DialerColors.MicroBadgeFill)
        }
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Text(
                text = slot.toString(),
                color = DialerColors.MicroBadgeText,
                fontSize = 8.2.sp,
                lineHeight = 8.5.sp,
                fontWeight = FontWeight.Black,
                maxLines = 1,
                softWrap = false,
                style = TextStyle(
                    platformStyle = PlatformTextStyle(includeFontPadding = false)
                ),
                modifier = Modifier.padding(top = 1.dp)
            )
        }
    }
}

@Composable
private fun OutgoingHandsetGlyph(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val handset = Path().apply {
            moveTo(w * 0.14f, h * 0.36f)
            quadraticTo(w * 0.28f, h * 0.80f, w * 0.72f, h * 0.90f)
            lineTo(w * 0.84f, h * 0.74f)
            lineTo(w * 0.65f, h * 0.62f)
            lineTo(w * 0.56f, h * 0.70f)
            quadraticTo(w * 0.38f, h * 0.60f, w * 0.32f, h * 0.42f)
            lineTo(w * 0.41f, h * 0.33f)
            lineTo(w * 0.28f, h * 0.17f)
            close()
        }
        drawPath(path = handset, color = tint)

        drawLine(
            color = tint,
            start = Offset(w * 0.54f, h * 0.44f),
            end = Offset(w * 0.88f, h * 0.12f),
            strokeWidth = 1.4f,
            cap = StrokeCap.Round
        )
        val arrowHead = Path().apply {
            moveTo(w * 0.64f, h * 0.12f)
            lineTo(w * 0.88f, h * 0.12f)
            lineTo(w * 0.88f, h * 0.36f)
        }
        drawPath(
            path = arrowHead,
            color = tint,
            style = Stroke(width = 1.4f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
private fun CallEntryContextDialog(
    rawNumber: String,
    onDismiss: () -> Unit,
    onDeleteClick: () -> Unit,
    onEditBeforeCallClick: () -> Unit,
    onChangeTimeClick: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = DialerColors.PopupSurface,
                tonalElevation = 8.dp,
                modifier = Modifier.fillMaxWidth(0.84f)
            ) {
                Column(modifier = Modifier.padding(vertical = 10.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 10.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        LtrText(
                            text = rawNumber,
                            color = DialerColors.PrimaryText,
                            fontSize = 18.5.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    PopupOptionRow(
                        label = "حذف سجل المكالمة",
                        textColor = DialerColors.PrimaryText,
                        onClick = onDeleteClick
                    )
                    PopupOptionRow(
                        label = "تحرير قبل الاتصال",
                        textColor = DialerColors.PrimaryText,
                        onClick = onEditBeforeCallClick
                    )
                    PopupOptionRow(
                        label = "تغيير الوقت",
                        textColor = DialerColors.ActionGreen,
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
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            text = label,
            color = textColor,
            fontSize = 15.5.sp,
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
                color = DialerColors.PopupSurface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = message,
                        color = DialerColors.PrimaryText,
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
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
                            Text(text = "إلغاء", fontSize = 14.5.sp)
                        }
                        Button(
                            onClick = onConfirm,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DialerColors.PillDark,
                                contentColor = DialerColors.DangerRed
                            ),
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                        ) {
                            Text(text = "حذف", fontSize = 14.5.sp)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimeAndMetaDialog(
    title: String,
    initialHour24: Int,
    initialMinute: Int,
    initialDatePrefix: String?,
    initialSimSlot: Int?,
    initialBadge: NetworkBadge,
    initialDurationMinutes: Int,
    initialDurationSeconds: Int,
    onDismiss: () -> Unit,
    onSave: (
        hour24: Int,
        minute: Int,
        datePrefix: String?,
        simSlot: Int?,
        badge: NetworkBadge,
        status: String
    ) -> Unit
) {
    val timePickerState = rememberTimePickerState(
        initialHour = initialHour24,
        initialMinute = initialMinute,
        is24Hour = false
    )
    var dateText by remember { mutableStateOf(initialDatePrefix.orEmpty()) }
    var simSlot by remember { mutableStateOf(initialSimSlot) }
    var badge by remember { mutableStateOf(initialBadge) }
    var manualInputMode by remember { mutableStateOf(false) }
    var durMinutesText by remember { mutableStateOf(if (initialDurationMinutes > 0) initialDurationMinutes.toString() else "") }
    var durSecondsText by remember { mutableStateOf(if (initialDurationSeconds > 0) initialDurationSeconds.toString() else "") }
    val computedStatus = formatCallDurationStatus(
        minutes = durMinutesText.filter { it.isDigit() }.toIntOrNull() ?: 0,
        seconds = durSecondsText.filter { it.isDigit() }.toIntOrNull() ?: 0
    )

    Dialog(onDismissRequest = onDismiss) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = DialerColors.PopupSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 620.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                    Text(
                        text = title,
                        color = DialerColors.PrimaryText,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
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
                        color = DialerColors.ActionGreen,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(false to "الساعة", true to "إدخال يدوي").forEach { (isManual, label) ->
                            val selected = manualInputMode == isManual
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (selected) DialerColors.ActionGreen.copy(alpha = 0.22f)
                                        else DialerColors.CardSurface
                                    )
                                    .clickable { manualInputMode = isManual }
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    color = if (selected) DialerColors.ActionGreen else DialerColors.SecondaryText,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    val pickerColors = TimePickerDefaults.colors(
                        clockDialColor = DialerColors.CardSurface,
                        selectorColor = DialerColors.ActionGreen,
                        containerColor = DialerColors.PopupSurface,
                        periodSelectorBorderColor = DialerColors.HairlineDivider,
                        periodSelectorSelectedContainerColor = DialerColors.ActionGreen.copy(alpha = 0.2f),
                        periodSelectorSelectedContentColor = DialerColors.ActionGreen,
                        periodSelectorUnselectedContentColor = DialerColors.SecondaryText,
                        timeSelectorSelectedContainerColor = DialerColors.PillDark,
                        timeSelectorUnselectedContainerColor = DialerColors.CardSurface,
                        timeSelectorSelectedContentColor = DialerColors.PrimaryText,
                        timeSelectorUnselectedContentColor = DialerColors.SecondaryText
                    )
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        if (manualInputMode) {
                            TimeInput(
                                state = timePickerState,
                                colors = pickerColors
                            )
                        } else {
                            TimePicker(
                                state = timePickerState,
                                colors = pickerColors
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = dateText,
                        onValueChange = { dateText = it },
                        singleLine = true,
                        label = { Text("التاريخ (اختياري، مثل: ١٣ ديسمبر)") },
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
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OutlinedTextField(
                            value = durMinutesText,
                            onValueChange = { durMinutesText = it.filter { ch -> ch.isDigit() }.take(3) },
                            singleLine = true,
                            label = { Text("الدقائق (0 = بدون رد)", fontSize = 11.sp) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = DialerColors.ActionGreen,
                                unfocusedBorderColor = DialerColors.HairlineDivider,
                                focusedTextColor = DialerColors.PrimaryText,
                                unfocusedTextColor = DialerColors.PrimaryText,
                                focusedLabelColor = DialerColors.ActionGreen,
                                unfocusedLabelColor = DialerColors.SecondaryText
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = durSecondsText,
                            onValueChange = { durSecondsText = it.filter { ch -> ch.isDigit() }.take(2) },
                            singleLine = true,
                            label = { Text("الثواني (0-59)", fontSize = 11.sp) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = DialerColors.ActionGreen,
                                unfocusedBorderColor = DialerColors.HairlineDivider,
                                focusedTextColor = DialerColors.PrimaryText,
                                unfocusedTextColor = DialerColors.PrimaryText,
                                focusedLabelColor = DialerColors.ActionGreen,
                                unfocusedLabelColor = DialerColors.SecondaryText
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "الحالة: $computedStatus",
                        color = DialerColors.ActionGreen,
                        fontSize = 11.5.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(1 to "SIM 1", 2 to "SIM 2", null to "بدون").forEach { (slot, label) ->
                            val selected = simSlot == slot
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (selected) DialerColors.ActionGreen.copy(alpha = 0.2f)
                                        else DialerColors.CardSurface
                                    )
                                    .clickable { simSlot = slot }
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    color = if (selected) DialerColors.ActionGreen else DialerColors.SecondaryText,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        NetworkBadge.entries.forEach { option ->
                            val selected = badge == option
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (selected) DialerColors.ActionGreen.copy(alpha = 0.2f)
                                        else DialerColors.CardSurface
                                    )
                                    .clickable { badge = option }
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = option.label,
                                    color = if (selected) DialerColors.ActionGreen else DialerColors.SecondaryText,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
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
                            Text(text = "إلغاء", fontSize = 14.5.sp)
                        }
                        Button(
                            onClick = {
                                val normalizedDate = dateText.trim().ifBlank { null }
                                onSave(
                                    timePickerState.hour,
                                    timePickerState.minute,
                                    normalizedDate,
                                    simSlot,
                                    badge,
                                    computedStatus
                                )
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
                            Text(text = "حفظ", fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SimpleTextDialog(
    title: String,
    initialValue: String,
    confirmText: String,
    forceLtr: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var value by remember(initialValue) { mutableStateOf(initialValue) }
    Dialog(onDismissRequest = onDismiss) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = DialerColors.PopupSurface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = title,
                        color = DialerColors.PrimaryText,
                        fontSize = 16.5.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    CompositionLocalProvider(
                        LocalLayoutDirection provides if (forceLtr) LayoutDirection.Ltr else LayoutDirection.Rtl
                    ) {
                        OutlinedTextField(
                            value = value,
                            onValueChange = { value = it },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = DialerColors.ActionGreen,
                                unfocusedBorderColor = DialerColors.HairlineDivider,
                                focusedTextColor = DialerColors.PrimaryText,
                                unfocusedTextColor = DialerColors.PrimaryText
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = onDismiss) {
                            Text("إلغاء", color = DialerColors.SecondaryText)
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        TextButton(onClick = { onConfirm(value.trim()) }) {
                            Text(
                                confirmText,
                                color = DialerColors.ActionGreen,
                                fontWeight = FontWeight.Medium
                            )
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
    onAddLogEntry: () -> Unit,
    onRestoreSamples: () -> Unit
) {
    val context = LocalContext.current
    val tint = Color(0xFFDCDCE0)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(DialerColors.ScreenBlack)
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Top
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onCreateContact)
                .padding(vertical = 2.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            MagicPlusGlyph(tint = tint, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "إنشاء جهة اتصال\nجديدة",
                color = tint,
                fontSize = 10.sp,
                lineHeight = 12.5.sp,
                textAlign = TextAlign.Center
            )
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onSaveExisting)
                .padding(vertical = 2.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            MagicPersonOutlineGlyph(tint = tint, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "حفظ إلى جهة اتصال\nموجودة",
                color = tint,
                fontSize = 10.sp,
                lineHeight = 12.5.sp,
                textAlign = TextAlign.Center
            )
        }
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onToggleMore)
                    .padding(vertical = 2.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                MagicMoreDotsGlyph(tint = tint, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "المزيد",
                    color = tint,
                    fontSize = 10.sp,
                    lineHeight = 12.5.sp,
                    textAlign = TextAlign.Center
                )
            }
            DropdownMenu(
                expanded = showMoreMenu,
                onDismissRequest = onDismissMore,
                containerColor = DialerColors.PopupSurface
            ) {
                DropdownMenuItem(
                    text = {
                        Text("إضافة سجل مكالمة جديد", color = DialerColors.PrimaryText)
                    },
                    onClick = onAddLogEntry
                )
                DropdownMenuItem(
                    text = {
                        Text("استعادة السجلات الافتراضية", color = DialerColors.SecondaryText)
                    },
                    onClick = onRestoreSamples
                )
                DropdownMenuItem(
                    text = {
                        Text("إعدادات التطبيقات الافتراضية", color = DialerColors.SecondaryText)
                    },
                    onClick = {
                        onDismissMore()
                        runCatching {
                            context.startActivity(Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS))
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun MagicPlusGlyph(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = 1.5.dp.toPx()
        val inset = size.width * 0.16f
        val cx = size.width / 2f
        val cy = size.height / 2f
        drawLine(
            color = tint,
            start = Offset(inset, cy),
            end = Offset(size.width - inset, cy),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(cx, inset),
            end = Offset(cx, size.height - inset),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun MagicPersonOutlineGlyph(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = 1.4.dp.toPx()
        val w = size.width
        val h = size.height
        drawCircle(
            color = tint,
            radius = w * 0.19f,
            center = Offset(w * 0.5f, h * 0.30f),
            style = Stroke(width = stroke)
        )
        val shoulders = Path().apply {
            moveTo(w * 0.17f, h * 0.86f)
            lineTo(w * 0.17f, h * 0.72f)
            quadraticTo(w * 0.17f, h * 0.56f, w * 0.50f, h * 0.56f)
            quadraticTo(w * 0.83f, h * 0.56f, w * 0.83f, h * 0.72f)
            lineTo(w * 0.83f, h * 0.86f)
            close()
        }
        drawPath(
            path = shoulders,
            color = tint,
            style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
private fun MagicMoreDotsGlyph(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val radius = 1.35.dp.toPx()
        listOf(0.24f, 0.50f, 0.76f).forEach { fraction ->
            drawCircle(
                color = tint,
                radius = radius,
                center = Offset(cx, size.height * fraction)
            )
        }
    }
}

@Composable
fun LtrText(
    text: String,
    color: Color,
    fontSize: TextUnit,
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

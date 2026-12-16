package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.IslamicContentCatalog
import com.example.data.model.PrivatePledge
import com.example.ui.theme.AmiriArabicFontFamily
import com.example.ui.viewmodel.TawbahViewModel
import com.example.ui.viewmodel.UiState
import kotlinx.coroutines.delay
import java.util.Calendar
import java.util.concurrent.TimeUnit

@Composable
fun SanctuaryScreen(
    pledgesState: UiState<List<PrivatePledge>>,
    selectedPledgeId: String?,
    isBusy: Boolean,
    onSelectPledge: (String) -> Unit,
    onCreatePledge: (String) -> Unit,
    onRenamePledge: (String, String) -> Unit,
    onCheckInToday: (PrivatePledge, String) -> Unit,
    onRenewTawbah: (PrivatePledge, String) -> Unit,
    onDeletePledge: (String) -> Unit,
    onOpenDuas: () -> Unit,
    modifier: Modifier = Modifier
) {
    var nowEpochMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(60_000L)
            nowEpochMs = System.currentTimeMillis()
        }
    }

    var showCreateDialog by remember { mutableStateOf(false) }
    var pledgeToRename by remember { mutableStateOf<PrivatePledge?>(null) }
    var pledgeToReset by remember { mutableStateOf<PrivatePledge?>(null) }
    var pledgeToCheckIn by remember { mutableStateOf<PrivatePledge?>(null) }
    var pledgeToDelete by remember { mutableStateOf<PrivatePledge?>(null) }

    val dayOfYear = remember(nowEpochMs) { Calendar.getInstance().get(Calendar.DAY_OF_YEAR) }
    val dailyReminder = remember(dayOfYear) { IslamicContentCatalog.reminderForDayIndex(dayOfYear) }
    val todayIso = remember(nowEpochMs) { TawbahViewModel.todayIsoDate(nowEpochMs) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        when (pledgesState) {
            is UiState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            }
            is UiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Text(
                            text = pledgesState.message,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                }
            }
            is UiState.Success -> {
                val pledges = pledgesState.data
                val activePledge = pledges.firstOrNull { it.id == selectedPledgeId } ?: pledges.firstOrNull()

                LazyColumn(
                    modifier = Modifier
                        .widthIn(max = 640.dp)
                        .fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    item {
                        SanctuaryHeader(
                            onAddPledge = { showCreateDialog = true }
                        )
                    }

                    if (pledges.size > 1) {
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                pledges.forEach { pledge ->
                                    val selected = pledge.id == activePledge?.id
                                    FilterChip(
                                        selected = selected,
                                        onClick = { onSelectPledge(pledge.id) },
                                        label = {
                                            Text(
                                                text = pledge.label,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    )
                                }
                            }
                        }
                    }

                    if (activePledge != null) {
                        item {
                            StreakHeroCard(
                                pledge = activePledge,
                                nowEpochMs = nowEpochMs,
                                todayIso = todayIso,
                                canDelete = pledges.size > 1,
                                isBusy = isBusy,
                                onRename = { pledgeToRename = activePledge },
                                onDelete = { pledgeToDelete = activePledge },
                                onCheckIn = { pledgeToCheckIn = activePledge },
                                onRenew = { pledgeToReset = activePledge }
                            )
                        }

                        item {
                            StreakStatsRow(
                                pledge = activePledge,
                                nowEpochMs = nowEpochMs
                            )
                        }
                    } else {
                        item {
                            EmptySanctuaryCard(
                                onStartPledge = { onCreatePledge("Private Pledge") }
                            )
                        }
                    }

                    item {
                        DailyIslamicReminderCard(
                            reminder = dailyReminder,
                            onOpenDuas = onOpenDuas
                        )
                    }

                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        PledgeLabelDialog(
            title = "Start Private Pledge",
            subtitle = "Use a neutral label like \"Pledge #2\" or \"Quiet Focus\". Never state the sin itself.",
            initialLabel = "Private Pledge",
            confirmText = "Begin",
            onDismiss = { showCreateDialog = false },
            onConfirm = { label ->
                showCreateDialog = false
                onCreatePledge(label)
            }
        )
    }

    pledgeToRename?.let { pledge ->
        PledgeLabelDialog(
            title = "Rename Private Label",
            subtitle = "Keep your label discreet and anonymous.",
            initialLabel = pledge.label,
            confirmText = "Save",
            onDismiss = { pledgeToRename = null },
            onConfirm = { newLabel ->
                pledgeToRename = null
                onRenamePledge(pledge.id, newLabel)
            }
        )
    }

    pledgeToCheckIn?.let { pledge ->
        CheckInDialog(
            pledge = pledge,
            alreadyCheckedInToday = pledge.lastCheckInDate == todayIso,
            onDismiss = { pledgeToCheckIn = null },
            onConfirm = { note ->
                pledgeToCheckIn = null
                onCheckInToday(pledge, note)
            }
        )
    }

    pledgeToReset?.let { pledge ->
        RenewTawbahDialog(
            pledge = pledge,
            onDismiss = { pledgeToReset = null },
            onConfirm = { note ->
                pledgeToReset = null
                onRenewTawbah(pledge, note)
            }
        )
    }

    pledgeToDelete?.let { pledge ->
        AlertDialog(
            onDismissRequest = { pledgeToDelete = null },
            title = { Text("Remove ${pledge.label}?") },
            text = { Text("This removes this private pledge counter from your sanctuary.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        pledgeToDelete = null
                        onDeletePledge(pledge.id)
                    }
                ) {
                    Text("Remove", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { pledgeToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun SanctuaryHeader(
    onAddPledge: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = "Private anonymous tracker",
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = "ANONYMOUS SANCTUARY",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            Text(
                text = "Steadfastness",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        OutlinedButton(
            onClick = onAddPledge,
            shape = RoundedCornerShape(14.dp),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
            modifier = Modifier.testTag("add_pledge_button")
        ) {
            Icon(
                imageVector = Icons.Outlined.Add,
                contentDescription = "Add private pledge",
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.size(6.dp))
            Text("New Pledge", style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun StreakHeroCard(
    pledge: PrivatePledge,
    nowEpochMs: Long,
    todayIso: String,
    canDelete: Boolean,
    isBusy: Boolean,
    onRename: () -> Unit,
    onDelete: () -> Unit,
    onCheckIn: () -> Unit,
    onRenew: () -> Unit
) {
    val startMs = if (pledge.streakStartEpochMs > 0L) pledge.streakStartEpochMs else nowEpochMs
    val diffMs = (nowEpochMs - startMs).coerceAtLeast(0L)
    val days = TimeUnit.MILLISECONDS.toDays(diffMs)
    val hours = TimeUnit.MILLISECONDS.toHours(diffMs) % 24
    val minutes = TimeUnit.MILLISECONDS.toMinutes(diffMs) % 60
    val subDayProgress = ((diffMs % TimeUnit.DAYS.toMillis(1)).toFloat() / TimeUnit.DAYS.toMillis(1).toFloat())
        .coerceIn(0.06f, 1f)
    val animatedSweep by animateFloatAsState(
        targetValue = subDayProgress * 360f,
        animationSpec = spring(stiffness = 220f),
        label = "streak_ring"
    )
    val checkedInToday = pledge.lastCheckInDate == todayIso

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = pledge.label,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row {
                    IconButton(
                        onClick = onRename,
                        modifier = Modifier.testTag("rename_pledge_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = "Edit private label",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (canDelete) {
                        IconButton(
                            onClick = onDelete,
                            modifier = Modifier.testTag("delete_pledge_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = "Remove pledge",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Quiet radial day dial
            val ringTrackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
            val ringProgressColor = MaterialTheme.colorScheme.primary
            val ringAccentColor = MaterialTheme.colorScheme.secondary

            Box(
                modifier = Modifier.size(210.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 12.dp.toPx()
                    val pad = strokeWidth / 2f + 6.dp.toPx()
                    val arcSize = Size(size.width - pad * 2f, size.height - pad * 2f)
                    val topLeft = Offset(pad, pad)

                    drawArc(
                        color = ringTrackColor,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = ringProgressColor,
                        startAngle = -90f,
                        sweepAngle = animatedSweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                    drawCircle(
                        color = ringAccentColor.copy(alpha = 0.25f),
                        radius = (size.minDimension / 2f) - 24.dp.toPx(),
                        style = Stroke(width = 1.dp.toPx())
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$days",
                        style = MaterialTheme.typography.displayLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.testTag("streak_days_text")
                    )
                    Text(
                        text = if (days == 1L) "DAY FREE" else "DAYS FREE",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${hours}h ${minutes}m",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            AnimatedVisibility(visible = pledge.lastReflectionNote.isNotBlank()) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "\"${pledge.lastReflectionNote}\"",
                        style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onCheckIn,
                    enabled = !isBusy,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("daily_checkin_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (checkedInToday) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                        contentColor = if (checkedInToday) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onPrimary
                        }
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        text = if (checkedInToday) "Checked In" else "Check In Today",
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                OutlinedButton(
                    onClick = onRenew,
                    enabled = !isBusy,
                    modifier = Modifier
                        .height(50.dp)
                        .testTag("renew_tawbah_button"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = "Renew Tawbah",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("Renew", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun StreakStatsRow(
    pledge: PrivatePledge,
    nowEpochMs: Long
) {
    val currentDays = TimeUnit.MILLISECONDS.toDays(
        (nowEpochMs - pledge.streakStartEpochMs).coerceAtLeast(0L)
    )
    val bestDays = maxOf(pledge.longestStreakDays, currentDays)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        StatTile(
            label = "Longest Streak",
            value = "$bestDays d",
            modifier = Modifier.weight(1f)
        )
        StatTile(
            label = "Check-Ins",
            value = "${pledge.totalCleanDays}",
            modifier = Modifier.weight(1f)
        )
        StatTile(
            label = "Fresh Starts",
            value = "${pledge.totalResets}",
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun StatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun DailyIslamicReminderCard(
    reminder: com.example.data.model.IslamicReminder,
    onOpenDuas: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.NightsStay,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "DAILY ISLAMIC REMINDER",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            Text(
                text = reminder.title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = reminder.arabic,
                fontFamily = AmiriArabicFontFamily,
                fontSize = 22.sp,
                lineHeight = 36.sp,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = reminder.translation,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = "${reminder.source} • ${reminder.reflectionPrompt}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            TextButton(
                onClick = onOpenDuas,
                contentPadding = PaddingValues(horizontal = 0.dp, vertical = 4.dp),
                modifier = Modifier.testTag("open_forgiveness_duas_link")
            ) {
                Text(
                    text = "Read Duas for Forgiveness →",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun EmptySanctuaryCard(onStartPledge: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Begin With Sincerity",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Start a private streak without naming the sin. Keep your focus between you and Allah.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Button(
                onClick = onStartPledge,
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Start Private Pledge")
            }
        }
    }
}

@Composable
private fun PledgeLabelDialog(
    title: String,
    subtitle: String,
    initialLabel: String,
    confirmText: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var label by remember { mutableStateOf(initialLabel) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = label,
                    onValueChange = { if (it.length <= 40) label = it },
                    label = { Text("Discreet label") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pledge_label_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(label.trim().ifEmpty { "Private Pledge" }) },
                modifier = Modifier.testTag("confirm_pledge_label_button")
            ) {
                Text(confirmText)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun CheckInDialog(
    pledge: PrivatePledge,
    alreadyCheckedInToday: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var note by remember { mutableStateOf(pledge.lastReflectionNote) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (alreadyCheckedInToday) "Update Today's Reflection" else "Alhamdulillah — Steadfast Today")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Optionally leave a quiet gratitude or dua note for yourself (private, max 280 chars).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { if (it.length <= 280) note = it },
                    label = { Text("Private reflection (optional)") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("checkin_note_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(note) },
                modifier = Modifier.testTag("confirm_checkin_button")
            ) {
                Text("Save Check-In")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun RenewTawbahDialog(
    pledge: PrivatePledge,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var note by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Renew Your Tawbah") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "\"Do not despair of the mercy of Allah. Indeed, Allah forgives all sins.\" (Surah Az-Zumar 39:53)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Resetting your counter begins a fresh slate for \"${pledge.label}\" while preserving your longest streak record.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { if (it.length <= 280) note = it },
                    label = { Text("Intention for this fresh start (optional)") },
                    minLines = 2,
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(note) },
                modifier = Modifier.testTag("confirm_renew_button")
            ) {
                Text("Begin Afresh")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Keep Going")
            }
        }
    )
}

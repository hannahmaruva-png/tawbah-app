package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.IslamicContentCatalog
import com.example.data.model.IslamicReminder
import com.example.data.model.UserPreferences
import com.example.notifications.NightlyReminderScheduler
import com.example.ui.theme.AmiriArabicFontFamily
import com.example.ui.viewmodel.UiState

@Composable
fun RemindersSettingsScreen(
    preferencesState: UiState<UserPreferences>,
    userEmail: String?,
    onSavePreferences: (
        nightlyReminderEnabled: Boolean,
        reminderHour: Long,
        reminderMinute: Long,
        hapticFeedbackEnabled: Boolean,
        showTransliteration: Boolean
    ) -> Unit,
    onShowFeedback: (String) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val prefs = (preferencesState as? UiState.Success)?.data ?: UserPreferences()
    var permissionGranted by remember {
        mutableStateOf(NightlyReminderScheduler.hasNotificationPermission(context))
    }

    var pendingSampleNotification by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        permissionGranted = granted
        if (granted) {
            NightlyReminderScheduler.scheduleDailyReminder(
                context,
                hour = prefs.reminderHour.toInt(),
                minute = prefs.reminderMinute.toInt()
            )
            onSavePreferences(
                true,
                prefs.reminderHour,
                prefs.reminderMinute,
                prefs.hapticFeedbackEnabled,
                prefs.showTransliteration
            )
            if (pendingSampleNotification) {
                pendingSampleNotification = false
                NightlyReminderScheduler.postNightlyReminderNotification(context)
                onShowFeedback("Sample 9:00 PM notification sent.")
            } else {
                onShowFeedback("Nightly 9:00 PM reminder enabled.")
            }
        } else {
            pendingSampleNotification = false
            onSavePreferences(
                false,
                prefs.reminderHour,
                prefs.reminderMinute,
                prefs.hapticFeedbackEnabled,
                prefs.showTransliteration
            )
            onShowFeedback("Notification permission denied. Enable it in system settings to receive 9 PM reminders.")
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "MUHASABAH & ALERTS",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = "Nightly Reminders",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            // 9:00 PM Nightly Notification Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.size(42.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.NightsStay,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                }
                                Column {
                                    Text(
                                        text = "Every Night at 9:00 PM",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (prefs.nightlyReminderEnabled && permissionGranted) {
                                            "Active • Sends a quiet Islamic reminder"
                                        } else {
                                            "Paused • Turn on for nightly reflection"
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Switch(
                                checked = prefs.nightlyReminderEnabled && permissionGranted,
                                onCheckedChange = { enabled ->
                                    if (enabled) {
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                            !NightlyReminderScheduler.hasNotificationPermission(context)
                                        ) {
                                            notificationPermissionLauncher.launch(
                                                Manifest.permission.POST_NOTIFICATIONS
                                            )
                                        } else {
                                            NightlyReminderScheduler.scheduleDailyReminder(
                                                context,
                                                hour = 21,
                                                minute = 0
                                            )
                                            onSavePreferences(
                                                true,
                                                21L,
                                                0L,
                                                prefs.hapticFeedbackEnabled,
                                                prefs.showTransliteration
                                            )
                                            onShowFeedback("Nightly 9:00 PM reminder scheduled.")
                                        }
                                    } else {
                                        NightlyReminderScheduler.cancelDailyReminder(context)
                                        onSavePreferences(
                                            false,
                                            21L,
                                            0L,
                                            prefs.hapticFeedbackEnabled,
                                            prefs.showTransliteration
                                        )
                                        onShowFeedback("Nightly 9:00 PM reminder paused.")
                                    }
                                },
                                modifier = Modifier.testTag("nightly_reminder_switch")
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                    !NightlyReminderScheduler.hasNotificationPermission(context)
                                ) {
                                    pendingSampleNotification = true
                                    notificationPermissionLauncher.launch(
                                        Manifest.permission.POST_NOTIFICATIONS
                                    )
                                } else {
                                    NightlyReminderScheduler.postNightlyReminderNotification(context)
                                    onShowFeedback("Sample 9:00 PM reminder notification sent.")
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("preview_notification_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.NotificationsActive,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.size(8.dp))
                            Text("Preview 9:00 PM Notification Now")
                        }
                    }
                }
            }

            // Distraction-Free Preferences Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Interface & Reading",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Tactile Dhikr Haptics",
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                Text(
                                    text = "Gentle vibration on each tasbih tap",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = prefs.hapticFeedbackEnabled,
                                onCheckedChange = { checked ->
                                    onSavePreferences(
                                        prefs.nightlyReminderEnabled,
                                        prefs.reminderHour,
                                        prefs.reminderMinute,
                                        checked,
                                        prefs.showTransliteration
                                    )
                                },
                                modifier = Modifier.testTag("haptic_switch")
                            )
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Show Transliteration",
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                Text(
                                    text = "Display Latin pronunciation alongside Arabic",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = prefs.showTransliteration,
                                onCheckedChange = { checked ->
                                    onSavePreferences(
                                        prefs.nightlyReminderEnabled,
                                        prefs.reminderHour,
                                        prefs.reminderMinute,
                                        prefs.hapticFeedbackEnabled,
                                        checked
                                    )
                                },
                                modifier = Modifier.testTag("transliteration_switch")
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    text = "ISLAMIC REMINDERS LIBRARY",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            items(IslamicContentCatalog.reminders, key = { it.id }) { reminder ->
                ReminderLibraryCard(reminder = reminder)
            }

            // Account Sign-out
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Private Cloud Sync",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = userEmail ?: "Signed in privately",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        OutlinedButton(
                            onClick = onSignOut,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.testTag("sign_out_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Logout,
                                contentDescription = "Sign out",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("Sign Out")
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun ReminderLibraryCard(reminder: IslamicReminder) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = reminder.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = reminder.source,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            Text(
                text = reminder.arabic,
                fontFamily = AmiriArabicFontFamily,
                fontSize = 20.sp,
                lineHeight = 34.sp,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = reminder.translation,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

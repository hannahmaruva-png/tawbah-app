package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.RadioButtonChecked
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.RadioButtonChecked
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.AuthScreen
import com.example.auth.attemptAutoSignIn
import com.example.auth.signOut
import com.example.data.firebase.TawbahRepository
import com.example.notifications.NightlyReminderScheduler
import com.example.ui.screens.DhikrScreen
import com.example.ui.screens.DuasScreen
import com.example.ui.screens.RemindersSettingsScreen
import com.example.ui.screens.SanctuaryScreen
import com.example.ui.theme.TawbahTheme
import com.example.ui.viewmodel.TawbahViewModel
import com.example.ui.viewmodel.UiState
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private enum class TawbahDestination(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    SANCTUARY(
        label = "Sanctuary",
        selectedIcon = Icons.Rounded.AutoAwesome,
        unselectedIcon = Icons.Outlined.AutoAwesome,
        testTag = "nav_sanctuary"
    ),
    DHIKR(
        label = "Dhikr",
        selectedIcon = Icons.Rounded.RadioButtonChecked,
        unselectedIcon = Icons.Outlined.RadioButtonChecked,
        testTag = "nav_dhikr"
    ),
    DUAS(
        label = "Duas",
        selectedIcon = Icons.Rounded.MenuBook,
        unselectedIcon = Icons.Outlined.MenuBook,
        testTag = "nav_duas"
    ),
    REMINDERS(
        label = "Reminders",
        selectedIcon = Icons.Rounded.Notifications,
        unselectedIcon = Icons.Outlined.Notifications,
        testTag = "nav_reminders"
    )
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        NightlyReminderScheduler.ensureNotificationChannel(this)
        setContent {
            TawbahTheme {
                AppContent()
            }
        }
    }
}

@Composable
fun AppContent() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        if (Firebase.auth.currentUser == null) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = { currentUser = Firebase.auth.currentUser },
                onUnauthenticated = {},
                scope = scope
            )
        }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            onAuthSuccess = { currentUser = Firebase.auth.currentUser }
        )
    } else {
        key(user.uid) {
            TawbahAuthenticatedApp(
                currentUserId = user.uid,
                userEmail = user.email,
                onSignOut = {
                    signOut(
                        credentialManager = credentialManager,
                        scope = scope,
                        onSignOutComplete = { currentUser = null }
                    )
                }
            )
        }
    }
}

@Composable
private fun TawbahAuthenticatedApp(
    currentUserId: String,
    userEmail: String?,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val viewModel: TawbahViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                TawbahViewModel(TawbahRepository(db), currentUserId)
            }
        }
    )

    val pledgesState by viewModel.pledgesState.collectAsStateWithLifecycle()
    val dhikrCountersState by viewModel.dhikrCountersState.collectAsStateWithLifecycle()
    val preferencesState by viewModel.preferencesState.collectAsStateWithLifecycle()
    val selectedPledgeId by viewModel.selectedPledgeId.collectAsStateWithLifecycle()
    val selectedDhikrKey by viewModel.selectedDhikrKey.collectAsStateWithLifecycle()
    val selectedDuaCategory by viewModel.selectedDuaCategory.collectAsStateWithLifecycle()
    val feedbackMessage by viewModel.feedbackMessage.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()

    val prefs = (preferencesState as? UiState.Success)?.data
    val snackbarHostState = remember { SnackbarHostState() }
    var currentTab by rememberSaveable { mutableStateOf(TawbahDestination.SANCTUARY) }

    // Sync nightly 9:00 PM alarm when preferences load if permission is granted
    LaunchedEffect(
        prefs?.nightlyReminderEnabled,
        prefs?.reminderHour,
        prefs?.reminderMinute
    ) {
        if (prefs != null && prefs.nightlyReminderEnabled &&
            NightlyReminderScheduler.hasNotificationPermission(context)
        ) {
            NightlyReminderScheduler.scheduleDailyReminder(
                context = context,
                hour = prefs.reminderHour.toInt(),
                minute = prefs.reminderMinute.toInt()
            )
        }
    }

    LaunchedEffect(feedbackMessage) {
        feedbackMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearFeedback()
        }
    }

    // Back gesture on secondary tabs returns calmly to Sanctuary
    BackHandler(enabled = currentTab != TawbahDestination.SANCTUARY) {
        currentTab = TawbahDestination.SANCTUARY
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                if (!useNavigationRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        tonalElevation = 0.dp
                    ) {
                        TawbahDestination.entries.forEach { destination ->
                            val selected = currentTab == destination
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = destination },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) destination.selectedIcon else destination.unselectedIcon,
                                        contentDescription = destination.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = destination.label,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag(destination.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavigationRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        TawbahDestination.entries.forEach { destination ->
                            val selected = currentTab == destination
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = destination },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) destination.selectedIcon else destination.unselectedIcon,
                                        contentDescription = destination.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = destination.label,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag(destination.testTag)
                            )
                        }
                    }
                }

                when (currentTab) {
                    TawbahDestination.SANCTUARY -> SanctuaryScreen(
                        pledgesState = pledgesState,
                        selectedPledgeId = selectedPledgeId,
                        isBusy = isBusy,
                        onSelectPledge = viewModel::selectPledge,
                        onCreatePledge = viewModel::createPledge,
                        onRenamePledge = viewModel::renamePledge,
                        onCheckInToday = viewModel::checkInToday,
                        onRenewTawbah = viewModel::renewTawbah,
                        onDeletePledge = viewModel::deletePledge,
                        onOpenDuas = { currentTab = TawbahDestination.DUAS }
                    )

                    TawbahDestination.DHIKR -> DhikrScreen(
                        dhikrCountersState = dhikrCountersState,
                        selectedPhraseKey = selectedDhikrKey,
                        hapticEnabled = prefs?.hapticFeedbackEnabled ?: true,
                        showTransliteration = prefs?.showTransliteration ?: true,
                        onSelectPhrase = viewModel::selectDhikrPhrase,
                        onTapIncrement = viewModel::incrementDhikr,
                        onResetSession = viewModel::resetDhikrSession,
                        onUpdateTarget = viewModel::updateDhikrTarget
                    )

                    TawbahDestination.DUAS -> DuasScreen(
                        selectedCategory = selectedDuaCategory,
                        showTransliteration = prefs?.showTransliteration ?: true,
                        onSelectCategory = viewModel::selectDuaCategory,
                        onPracticeInDhikr = { dhikrKey ->
                            viewModel.selectDhikrPhrase(dhikrKey)
                            currentTab = TawbahDestination.DHIKR
                        }
                    )

                    TawbahDestination.REMINDERS -> RemindersSettingsScreen(
                        preferencesState = preferencesState,
                        userEmail = userEmail,
                        onSavePreferences = viewModel::updatePreferences,
                        onShowFeedback = viewModel::showFeedback,
                        onSignOut = onSignOut
                    )
                }
            }
        }
    }
}

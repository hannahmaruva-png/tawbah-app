package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.TawbahRepository
import com.example.data.model.DhikrCounter
import com.example.data.model.DuaCategory
import com.example.data.model.IslamicContentCatalog
import com.example.data.model.PrivatePledge
import com.example.data.model.UserPreferences
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

class TawbahViewModel(
    private val repository: TawbahRepository,
    private val currentUserId: String
) : ViewModel() {

    private val dhikrMutex = Mutex()
    private val localDhikrSnapshot = mutableMapOf<String, DhikrCounter>()

    val pledgesState: StateFlow<UiState<List<PrivatePledge>>> = repository.observePledges(currentUserId)
        .map<List<PrivatePledge>, UiState<List<PrivatePledge>>> { pledges ->
            UiState.Success(pledges)
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing pledges", rootError)
            emit(UiState.Error(rootError.localizedMessage ?: "Failed to load pledges"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val dhikrCountersState: StateFlow<UiState<Map<String, DhikrCounter>>> = repository
        .observeDhikrCounters(currentUserId)
        .map<List<DhikrCounter>, UiState<Map<String, DhikrCounter>>> { list ->
            val map = list.associateBy { it.phraseKey.ifBlank { it.id } }
            map.forEach { (key, value) ->
                val currentLocal = localDhikrSnapshot[key]
                if (currentLocal == null || value.lifetimeCount >= currentLocal.lifetimeCount) {
                    localDhikrSnapshot[key] = value
                }
            }
            UiState.Success(map)
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing dhikr counters", rootError)
            emit(UiState.Error(rootError.localizedMessage ?: "Failed to load dhikr counters"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val preferencesState: StateFlow<UiState<UserPreferences>> = repository
        .observePreferences(currentUserId)
        .map<UserPreferences?, UiState<UserPreferences>> { prefs ->
            UiState.Success(
                prefs ?: UserPreferences(
                    userId = currentUserId,
                    nightlyReminderEnabled = true,
                    reminderHour = 21L,
                    reminderMinute = 0L,
                    hapticFeedbackEnabled = true,
                    showTransliteration = true
                )
            )
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing preferences", rootError)
            emit(UiState.Error(rootError.localizedMessage ?: "Failed to load preferences"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    private val _selectedPledgeId = MutableStateFlow<String?>(null)
    val selectedPledgeId: StateFlow<String?> = _selectedPledgeId.asStateFlow()

    private val _selectedDhikrKey = MutableStateFlow(IslamicContentCatalog.dhikrPresets.first().key)
    val selectedDhikrKey: StateFlow<String> = _selectedDhikrKey.asStateFlow()

    private val _selectedDuaCategory = MutableStateFlow(DuaCategory.ALL)
    val selectedDuaCategory: StateFlow<DuaCategory> = _selectedDuaCategory.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensurePrimaryPledge(currentUserId)
            repository.ensureDefaultPreferences(currentUserId)
        }
    }

    fun selectPledge(pledgeId: String) {
        _selectedPledgeId.value = pledgeId
    }

    fun selectDhikrPhrase(phraseKey: String) {
        _selectedDhikrKey.value = phraseKey
    }

    fun selectDuaCategory(category: DuaCategory) {
        _selectedDuaCategory.value = category
    }

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    fun showFeedback(message: String) {
        _feedbackMessage.value = message
    }

    fun createPledge(label: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.createPledge(currentUserId, label)
            _isBusy.value = false
            result.onSuccess { newId ->
                _selectedPledgeId.value = newId
                _feedbackMessage.value = "New private pledge started."
            }.onFailure { error ->
                _feedbackMessage.value = error.localizedMessage ?: "Could not create pledge."
            }
        }
    }

    fun renamePledge(pledgeId: String, newLabel: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.renamePledge(currentUserId, pledgeId, newLabel)
            _isBusy.value = false
            result.onSuccess {
                _feedbackMessage.value = "Pledge label updated."
            }.onFailure { error ->
                _feedbackMessage.value = error.localizedMessage ?: "Could not update label."
            }
        }
    }

    fun checkInToday(pledge: PrivatePledge, reflectionNote: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val todayIso = todayIsoDate()
            val result = repository.checkInToday(
                userId = currentUserId,
                pledge = pledge,
                todayIsoDate = todayIso,
                reflectionNote = reflectionNote
            )
            _isBusy.value = false
            result.onSuccess {
                _feedbackMessage.value = "Alhamdulillah — today's check-in recorded."
            }.onFailure { error ->
                _feedbackMessage.value = error.localizedMessage ?: "Could not save check-in."
            }
        }
    }

    fun renewTawbah(pledge: PrivatePledge, note: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.renewTawbah(currentUserId, pledge, note)
            _isBusy.value = false
            result.onSuccess {
                _feedbackMessage.value = "A fresh beginning. May Allah accept your tawbah."
            }.onFailure { error ->
                _feedbackMessage.value = error.localizedMessage ?: "Could not reset pledge."
            }
        }
    }

    fun deletePledge(pledgeId: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.deletePledge(currentUserId, pledgeId)
            _isBusy.value = false
            result.onSuccess {
                if (_selectedPledgeId.value == pledgeId) {
                    _selectedPledgeId.value = null
                }
                _feedbackMessage.value = "Pledge removed."
            }.onFailure { error ->
                _feedbackMessage.value = error.localizedMessage ?: "Could not remove pledge."
            }
        }
    }

    fun incrementDhikr(phraseKey: String, currentFromUi: DhikrCounter?) {
        viewModelScope.launch {
            dhikrMutex.withLock {
                val base = localDhikrSnapshot[phraseKey] ?: currentFromUi
                val presetTarget = IslamicContentCatalog.dhikrPresets
                    .firstOrNull { it.key == phraseKey }?.defaultTarget ?: 33L
                val nextCounter = if (base != null) {
                    base.copy(
                        sessionCount = (base.sessionCount + 1L).coerceAtMost(100000L),
                        lifetimeCount = (base.lifetimeCount + 1L).coerceAtMost(10000000L)
                    )
                } else {
                    DhikrCounter(
                        id = phraseKey,
                        userId = currentUserId,
                        phraseKey = phraseKey,
                        sessionCount = 1L,
                        lifetimeCount = 1L,
                        targetCount = presetTarget
                    )
                }
                localDhikrSnapshot[phraseKey] = nextCounter
                val result = repository.incrementDhikr(currentUserId, phraseKey, base)
                result.onFailure { error ->
                    _feedbackMessage.value = error.localizedMessage ?: "Could not save dhikr count."
                }
            }
        }
    }

    fun resetDhikrSession(phraseKey: String) {
        viewModelScope.launch {
            dhikrMutex.withLock {
                localDhikrSnapshot[phraseKey]?.let {
                    localDhikrSnapshot[phraseKey] = it.copy(sessionCount = 0L)
                }
                val result = repository.resetDhikrSession(currentUserId, phraseKey)
                result.onFailure { error ->
                    _feedbackMessage.value = error.localizedMessage ?: "Could not reset counter."
                }
            }
        }
    }

    fun updateDhikrTarget(phraseKey: String, targetCount: Long) {
        viewModelScope.launch {
            dhikrMutex.withLock {
                localDhikrSnapshot[phraseKey]?.let {
                    localDhikrSnapshot[phraseKey] = it.copy(targetCount = targetCount)
                }
                val result = repository.updateDhikrTarget(currentUserId, phraseKey, targetCount)
                result.onFailure { error ->
                    _feedbackMessage.value = error.localizedMessage ?: "Could not update target."
                }
            }
        }
    }

    fun updatePreferences(
        nightlyReminderEnabled: Boolean,
        reminderHour: Long,
        reminderMinute: Long,
        hapticFeedbackEnabled: Boolean,
        showTransliteration: Boolean
    ) {
        viewModelScope.launch {
            val result = repository.savePreferences(
                userId = currentUserId,
                nightlyReminderEnabled = nightlyReminderEnabled,
                reminderHour = reminderHour,
                reminderMinute = reminderMinute,
                hapticFeedbackEnabled = hapticFeedbackEnabled,
                showTransliteration = showTransliteration
            )
            result.onFailure { error ->
                _feedbackMessage.value = error.localizedMessage ?: "Could not save preferences."
            }
        }
    }

    companion object {
        private const val TAG = "TawbahVM"
        private const val STOP_TIMEOUT_MILLIS = 5000L

        fun todayIsoDate(nowMs: Long = System.currentTimeMillis()): String {
            val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            return formatter.format(Date(nowMs))
        }
    }
}

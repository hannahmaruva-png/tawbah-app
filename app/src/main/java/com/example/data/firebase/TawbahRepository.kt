package com.example.data.firebase

import android.content.Context
import com.example.R
import com.example.data.model.DhikrCounter
import com.example.data.model.IslamicContentCatalog
import com.example.data.model.PrivatePledge
import com.example.data.model.UserPreferences
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.concurrent.TimeUnit

class TawbahRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    fun observePledges(userId: String): Flow<List<PrivatePledge>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user changed; refusing cross-user read." }
        val path = "users/$uid/pledges"
        emitAll(
            db.collection("users").document(uid).collection("pledges")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        PrivatePledge::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.createdAt?.seconds ?: Long.MAX_VALUE }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeDhikrCounters(userId: String): Flow<List<DhikrCounter>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user changed; refusing cross-user read." }
        val path = "users/$uid/dhikr"
        emitAll(
            db.collection("users").document(uid).collection("dhikr")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        DhikrCounter::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observePreferences(userId: String): Flow<UserPreferences?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user changed; refusing cross-user read." }
        val path = "users/$uid/settings/preferences"
        emitAll(
            db.collection("users").document(uid)
                .collection("settings").document("preferences")
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UserPreferences::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensurePrimaryPledge(userId: String): Result<Unit> {
        var docPath = "users/$userId/pledges/primary"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            val pledgesRef = db.collection("users").document(uid).collection("pledges")
            val existing = pledgesRef.limit(1).get().await()
            if (existing.isEmpty) {
                val primaryRef = pledgesRef.document("primary")
                docPath = primaryRef.path
                val now = System.currentTimeMillis()
                val payload = mapOf(
                    "userId" to uid,
                    "label" to "Private Pledge",
                    "streakStartEpochMs" to now,
                    "longestStreakDays" to 0L,
                    "totalCleanDays" to 0L,
                    "totalResets" to 0L,
                    "lastCheckInDate" to "",
                    "lastReflectionNote" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                primaryRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun createPledge(userId: String, label: String): Result<String> {
        val cleanLabel = label.trim().ifEmpty { "Private Pledge" }.take(40)
        var docPath = "users/$userId/pledges"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            require(cleanLabel.isNotEmpty() && cleanLabel.length <= 40) {
                "Label must be between 1 and 40 characters."
            }
            val docRef = db.collection("users").document(uid).collection("pledges").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "label" to cleanLabel,
                "streakStartEpochMs" to System.currentTimeMillis(),
                "longestStreakDays" to 0L,
                "totalCleanDays" to 0L,
                "totalResets" to 0L,
                "lastCheckInDate" to "",
                "lastReflectionNote" to "",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun renamePledge(userId: String, pledgeId: String, newLabel: String): Result<Unit> {
        val cleanLabel = newLabel.trim().take(40)
        var docPath = "users/$userId/pledges/$pledgeId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            require(pledgeId.isNotBlank()) { "Pledge ID cannot be blank." }
            require(cleanLabel.isNotEmpty()) { "Label cannot be blank." }
            val docRef = db.collection("users").document(uid).collection("pledges").document(pledgeId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "label" to cleanLabel,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun checkInToday(
        userId: String,
        pledge: PrivatePledge,
        todayIsoDate: String,
        reflectionNote: String
    ): Result<Unit> {
        val cleanDate = todayIsoDate.trim().take(16)
        val cleanNote = reflectionNote.trim().take(280)
        var docPath = "users/$userId/pledges/${pledge.id}"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            require(pledge.id.isNotBlank()) { "Pledge ID cannot be blank." }
            val elapsedDays = computeElapsedDays(pledge.streakStartEpochMs)
            val alreadyCheckedIn = pledge.lastCheckInDate == cleanDate
            val newTotalCleanDays = if (alreadyCheckedIn) {
                pledge.totalCleanDays.coerceIn(0L, 36500L)
            } else {
                (pledge.totalCleanDays + 1L).coerceAtMost(36500L)
            }
            val newLongest = maxOf(pledge.longestStreakDays, elapsedDays).coerceIn(0L, 36500L)
            val docRef = db.collection("users").document(uid).collection("pledges").document(pledge.id)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "lastCheckInDate" to cleanDate,
                    "lastReflectionNote" to cleanNote,
                    "totalCleanDays" to newTotalCleanDays,
                    "longestStreakDays" to newLongest,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun renewTawbah(
        userId: String,
        pledge: PrivatePledge,
        note: String = ""
    ): Result<Unit> {
        val cleanNote = note.trim().take(280)
        var docPath = "users/$userId/pledges/${pledge.id}"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            require(pledge.id.isNotBlank()) { "Pledge ID cannot be blank." }
            val elapsedDays = computeElapsedDays(pledge.streakStartEpochMs)
            val newLongest = maxOf(pledge.longestStreakDays, elapsedDays).coerceIn(0L, 36500L)
            val newResets = (pledge.totalResets + 1L).coerceAtMost(10000L)
            val docRef = db.collection("users").document(uid).collection("pledges").document(pledge.id)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "streakStartEpochMs" to System.currentTimeMillis(),
                    "longestStreakDays" to newLongest,
                    "totalResets" to newResets,
                    "lastReflectionNote" to cleanNote,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deletePledge(userId: String, pledgeId: String): Result<Unit> {
        var docPath = "users/$userId/pledges/$pledgeId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user delete." }
            require(pledgeId.isNotBlank()) { "Pledge ID cannot be blank." }
            val docRef = db.collection("users").document(uid).collection("pledges").document(pledgeId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun incrementDhikr(
        userId: String,
        phraseKey: String,
        currentCounter: DhikrCounter?
    ): Result<Unit> {
        var docPath = "users/$userId/dhikr/$phraseKey"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            require(phraseKey.isNotBlank() && phraseKey.length <= 50) { "Invalid phrase key." }
            val docRef = db.collection("users").document(uid).collection("dhikr").document(phraseKey)
            docPath = docRef.path
            val presetTarget = IslamicContentCatalog.dhikrPresets
                .firstOrNull { it.key == phraseKey }?.defaultTarget ?: 33L

            if (currentCounter == null) {
                val snapshot = docRef.get().await()
                if (!snapshot.exists()) {
                    val payload = mapOf(
                        "userId" to uid,
                        "phraseKey" to phraseKey,
                        "sessionCount" to 1L,
                        "lifetimeCount" to 1L,
                        "targetCount" to presetTarget,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    docRef.set(payload).await()
                } else {
                    val existingSession = (snapshot.getLong("sessionCount") ?: 0L).coerceAtMost(99999L)
                    val existingLifetime = (snapshot.getLong("lifetimeCount") ?: 0L).coerceAtMost(9999999L)
                    docRef.update(
                        mapOf(
                            "sessionCount" to existingSession + 1L,
                            "lifetimeCount" to existingLifetime + 1L,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            } else {
                val nextSession = (currentCounter.sessionCount + 1L).coerceAtMost(100000L)
                val nextLifetime = (currentCounter.lifetimeCount + 1L).coerceAtMost(10000000L)
                docRef.update(
                    mapOf(
                        "sessionCount" to nextSession,
                        "lifetimeCount" to nextLifetime,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun resetDhikrSession(userId: String, phraseKey: String): Result<Unit> {
        var docPath = "users/$userId/dhikr/$phraseKey"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            val docRef = db.collection("users").document(uid).collection("dhikr").document(phraseKey)
            docPath = docRef.path
            val snapshot = docRef.get().await()
            if (snapshot.exists()) {
                docRef.update(
                    mapOf(
                        "sessionCount" to 0L,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateDhikrTarget(userId: String, phraseKey: String, targetCount: Long): Result<Unit> {
        val safeTarget = targetCount.coerceIn(1L, 10000L)
        var docPath = "users/$userId/dhikr/$phraseKey"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            val docRef = db.collection("users").document(uid).collection("dhikr").document(phraseKey)
            docPath = docRef.path
            val snapshot = docRef.get().await()
            if (!snapshot.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "phraseKey" to phraseKey,
                    "sessionCount" to 0L,
                    "lifetimeCount" to 0L,
                    "targetCount" to safeTarget,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else {
                docRef.update(
                    mapOf(
                        "targetCount" to safeTarget,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun ensureDefaultPreferences(userId: String): Result<Unit> {
        var docPath = "users/$userId/settings/preferences"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            val docRef = db.collection("users").document(uid)
                .collection("settings").document("preferences")
            docPath = docRef.path
            val snapshot = docRef.get().await()
            if (!snapshot.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "nightlyReminderEnabled" to true,
                    "reminderHour" to 21L,
                    "reminderMinute" to 0L,
                    "hapticFeedbackEnabled" to true,
                    "showTransliteration" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun savePreferences(
        userId: String,
        nightlyReminderEnabled: Boolean,
        reminderHour: Long,
        reminderMinute: Long,
        hapticFeedbackEnabled: Boolean,
        showTransliteration: Boolean
    ): Result<Unit> {
        val safeHour = reminderHour.coerceIn(0L, 23L)
        val safeMinute = reminderMinute.coerceIn(0L, 59L)
        var docPath = "users/$userId/settings/preferences"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            val docRef = db.collection("users").document(uid)
                .collection("settings").document("preferences")
            docPath = docRef.path
            val snapshot = docRef.get().await()
            if (!snapshot.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "nightlyReminderEnabled" to nightlyReminderEnabled,
                    "reminderHour" to safeHour,
                    "reminderMinute" to safeMinute,
                    "hapticFeedbackEnabled" to hapticFeedbackEnabled,
                    "showTransliteration" to showTransliteration,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else {
                docRef.update(
                    mapOf(
                        "nightlyReminderEnabled" to nightlyReminderEnabled,
                        "reminderHour" to safeHour,
                        "reminderMinute" to safeMinute,
                        "hapticFeedbackEnabled" to hapticFeedbackEnabled,
                        "showTransliteration" to showTransliteration,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    companion object {
        fun computeElapsedDays(startEpochMs: Long, nowEpochMs: Long = System.currentTimeMillis()): Long {
            if (startEpochMs <= 0L || nowEpochMs <= startEpochMs) return 0L
            return TimeUnit.MILLISECONDS.toDays(nowEpochMs - startEpochMs)
        }
    }
}

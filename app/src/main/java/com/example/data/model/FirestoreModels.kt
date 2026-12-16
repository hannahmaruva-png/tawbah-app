package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class PrivatePledge(
    @DocumentId val id: String = "",
    val userId: String = "",
    val label: String = "Private Pledge",
    val streakStartEpochMs: Long = 0L,
    val longestStreakDays: Long = 0L,
    val totalCleanDays: Long = 0L,
    val totalResets: Long = 0L,
    val lastCheckInDate: String = "",
    val lastReflectionNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DhikrCounter(
    @DocumentId val id: String = "",
    val userId: String = "",
    val phraseKey: String = "",
    val sessionCount: Long = 0L,
    val lifetimeCount: Long = 0L,
    val targetCount: Long = 33L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserPreferences(
    @DocumentId val id: String = "",
    val userId: String = "",
    val nightlyReminderEnabled: Boolean = true,
    val reminderHour: Long = 21L,
    val reminderMinute: Long = 0L,
    val hapticFeedbackEnabled: Boolean = true,
    val showTransliteration: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class NightlyReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        NightlyReminderScheduler.postNightlyReminderNotification(context)
        // Reschedule for the following night at the configured hour/minute (default 9:00 PM)
        NightlyReminderScheduler.restoreFromBoot(context)
    }
}

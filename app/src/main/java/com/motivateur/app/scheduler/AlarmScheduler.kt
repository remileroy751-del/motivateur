package com.motivateur.app.scheduler

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.motivateur.app.model.TimeSlot
import com.motivateur.app.prefs.PreferencesManager
import java.util.Calendar

/**
 * Gère la programmation des 3 alarmes possibles (matin, midi, soir).
 * Chaque alarme se reprogramme elle-même pour le lendemain une fois déclenchée
 * (voir QuoteAlarmReceiver), donc il suffit de l'appeler une fois par créneau
 * activé, ou à chaque changement de réglages / redémarrage du téléphone.
 */
object AlarmScheduler {

    fun rescheduleAll(context: Context) {
        val prefs = PreferencesManager(context)
        for (slot in TimeSlot.values()) {
            if (prefs.isSlotEnabled(slot)) {
                schedule(context, slot)
            } else {
                cancel(context, slot)
            }
        }
    }

    fun schedule(context: Context, slot: TimeSlot) {
        val prefs = PreferencesManager(context)
        val minutes = prefs.getSlotMinutes(slot)
        val hour = minutes / 60
        val minute = minutes % 60

        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (before(Calendar.getInstance())) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pendingIntent = buildPendingIntent(context, slot)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pendingIntent
                )
            } else {
                // Permission pas encore accordée : on programme quand même en mode non exact
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pendingIntent
                )
            }
        } else {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pendingIntent
            )
        }
    }

    fun cancel(context: Context, slot: TimeSlot) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.cancel(buildPendingIntent(context, slot))
    }

    private fun buildPendingIntent(context: Context, slot: TimeSlot): PendingIntent {
        val intent = Intent(context, QuoteAlarmReceiver::class.java).apply {
            putExtra(QuoteAlarmReceiver.EXTRA_SLOT, slot.key)
        }
        return PendingIntent.getBroadcast(
            context,
            slot.requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}

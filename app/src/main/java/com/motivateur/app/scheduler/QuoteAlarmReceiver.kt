package com.motivateur.app.scheduler

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.motivateur.app.MotivateurApp
import com.motivateur.app.QuoteDisplayActivity
import com.motivateur.app.R
import com.motivateur.app.data.AppDatabase
import com.motivateur.app.model.QuoteMoment
import com.motivateur.app.model.TimeSlot
import com.motivateur.app.prefs.PreferencesManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class QuoteAlarmReceiver : BroadcastReceiver() {

    companion object {
        const val EXTRA_SLOT = "extra_slot"
        const val EXTRA_QUOTE_ID = "extra_quote_id"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val slotKey = intent.getStringExtra(EXTRA_SLOT) ?: TimeSlot.MORNING.key
        val slot = TimeSlot.values().first { it.key == slotKey }

        val pendingResult = goAsync()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = PreferencesManager(context)
                val dao = AppDatabase.getInstance(context).quoteDao()

                val moment = when (slot) {
                    TimeSlot.MORNING -> QuoteMoment.MORNING.key
                    TimeSlot.EVENING -> QuoteMoment.EVENING.key
                    TimeSlot.MIDDAY -> QuoteMoment.ANY.key
                }

                val quote = dao.getRandomQuote(prefs.category, prefs.language, moment)
                    ?: dao.getRandomQuote(prefs.category, prefs.language, QuoteMoment.ANY.key)

                if (quote != null) {
                    showFullScreenNotification(context, slot, quote.id, quote.text)
                }

                // Reprogrammer ce créneau pour le lendemain
                if (prefs.isSlotEnabled(slot)) {
                    AlarmScheduler.schedule(context, slot)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun showFullScreenNotification(context: Context, slot: TimeSlot, quoteId: Long, text: String) {
        val fullScreenIntent = Intent(context, QuoteDisplayActivity::class.java).apply {
            putExtra(EXTRA_QUOTE_ID, quoteId)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val fullScreenPendingIntent = PendingIntent.getActivity(
            context, slot.requestCode, fullScreenIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = when (slot) {
            TimeSlot.MORNING -> context.getString(R.string.notif_title_morning)
            TimeSlot.MIDDAY -> context.getString(R.string.notif_title_midday)
            TimeSlot.EVENING -> context.getString(R.string.notif_title_evening)
        }

        val notification = NotificationCompat.Builder(context, MotivateurApp.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setFullScreenIntent(fullScreenPendingIntent, true)
            .setContentIntent(fullScreenPendingIntent)
            .setAutoCancel(true)
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(slot.requestCode, notification)
    }
}

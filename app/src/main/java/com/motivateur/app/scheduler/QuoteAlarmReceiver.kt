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
                    // On ne force plus l'affichage par-dessus le verrouillage :
                    // on marque la citation comme "en attente" et on montre une notification simple.
                    // La carte de citation ne s'affichera qu'au moment où le téléphone sera réellement déverrouillé
                    // (voir UnlockReceiver, déclenché par ACTION_USER_PRESENT).
                    prefs.pendingQuoteId = quote.id
                    prefs.pendingNotificationId = slot.requestCode
                    showPendingNotification(context, slot, quote.id, quote.text)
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

    /**
     * Affiche une notification "en attente" : elle apparaît normalement (y compris sur l'écran
     * verrouillé si l'utilisateur l'autorise dans ses réglages système), mais ne force PAS
     * l'ouverture de la carte de citation tant que le téléphone n'est pas réellement déverrouillé.
     * Un appui manuel sur la notification ouvre quand même la citation immédiatement.
     */
    private fun showPendingNotification(context: Context, slot: TimeSlot, quoteId: Long, text: String) {
        val openIntent = Intent(context, QuoteDisplayActivity::class.java).apply {
            putExtra(EXTRA_QUOTE_ID, quoteId)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context, slot.requestCode, openIntent,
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
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setContentIntent(contentPendingIntent)
            .setAutoCancel(true)
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(slot.requestCode, notification)
    }
}

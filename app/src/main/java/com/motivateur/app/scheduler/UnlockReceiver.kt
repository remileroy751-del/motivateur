package com.motivateur.app.scheduler

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.motivateur.app.QuoteDisplayActivity
import com.motivateur.app.prefs.PreferencesManager

/**
 * Écoute ACTION_USER_PRESENT, diffusé par le système au moment précis où l'utilisateur
 * déverrouille réellement son téléphone (pas au simple allumage de l'écran).
 *
 * Si une citation est en attente (déclenchée par une alarme pendant que le téléphone
 * était verrouillé), on l'affiche à cet instant, jamais avant.
 *
 * Ce récepteur est enregistré dynamiquement dans MotivateurApp (ACTION_USER_PRESENT
 * n'est plus délivré aux récepteurs déclarés dans le Manifest depuis Android 8).
 */
class UnlockReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_USER_PRESENT) return

        val prefs = PreferencesManager(context)
        val pendingQuoteId = prefs.pendingQuoteId
        if (pendingQuoteId == -1L) return // rien en attente

        val displayIntent = Intent(context, QuoteDisplayActivity::class.java).apply {
            putExtra(QuoteAlarmReceiver.EXTRA_QUOTE_ID, pendingQuoteId)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        context.startActivity(displayIntent)

        val notifId = prefs.pendingNotificationId
        if (notifId != -1) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.cancel(notifId)
        }

        prefs.pendingQuoteId = -1L
        prefs.pendingNotificationId = -1
    }
}

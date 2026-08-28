package com.motivateur.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import androidx.core.content.ContextCompat
import com.motivateur.app.scheduler.UnlockReceiver

class MotivateurApp : Application() {

    companion object {
        const val CHANNEL_ID = "motivateur_quotes_channel"
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        registerUnlockReceiver()
    }

    /**
     * Enregistrement dynamique obligatoire : ACTION_USER_PRESENT n'est plus délivré
     * aux récepteurs déclarés dans le Manifest depuis Android 8 (API 26).
     * Tant que le processus de l'app est actif, ce récepteur guette le prochain
     * déverrouillage réel de l'écran pour y afficher une citation en attente.
     */
    private fun registerUnlockReceiver() {
        val filter = IntentFilter(Intent.ACTION_USER_PRESENT)
        ContextCompat.registerReceiver(this, UnlockReceiver(), filter, ContextCompat.RECEIVER_NOT_EXPORTED)
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = getString(R.string.notification_channel_desc)
                setBypassDnd(true)
                lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }
}

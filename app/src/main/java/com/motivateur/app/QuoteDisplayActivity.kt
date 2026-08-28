package com.motivateur.app

import android.app.KeyguardManager
import android.content.Context
import android.os.Build
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.motivateur.app.data.AppDatabase
import com.motivateur.app.data.Quote
import com.motivateur.app.databinding.ActivityQuoteDisplayBinding
import com.motivateur.app.prefs.PreferencesManager
import com.motivateur.app.scheduler.QuoteAlarmReceiver
import com.motivateur.app.util.LocaleHelper
import kotlinx.coroutines.launch

class QuoteDisplayActivity : AppCompatActivity() {

    private lateinit var binding: ActivityQuoteDisplayBinding
    private var currentQuote: Quote? = null

    private val backgroundDrawables = listOf(
        R.drawable.quote_bg_0, R.drawable.quote_bg_1, R.drawable.quote_bg_2,
        R.drawable.quote_bg_3, R.drawable.quote_bg_4, R.drawable.quote_bg_5,
        R.drawable.quote_bg_6, R.drawable.quote_bg_7, R.drawable.quote_bg_8,
        R.drawable.quote_bg_9, R.drawable.quote_bg_10, R.drawable.quote_bg_11,
        R.drawable.quote_bg_12, R.drawable.quote_bg_13, R.drawable.quote_bg_14
    )

    override fun attachBaseContext(newBase: Context) {
        val prefsForLocale = PreferencesManager(newBase)
        super.attachBaseContext(LocaleHelper.wrap(newBase, prefsForLocale.language))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showOverLockScreen()

        binding = ActivityQuoteDisplayBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val quoteId = intent.getLongExtra(QuoteAlarmReceiver.EXTRA_QUOTE_ID, -1L)
        if (quoteId != -1L) {
            loadQuote(quoteId)
            clearPendingIfMatches(quoteId)
        }

        binding.btnClose.setOnClickListener { finish() }

        binding.btnLike.setOnClickListener {
            currentQuote?.let { q ->
                lifecycleScope.launch {
                    val dao = AppDatabase.getInstance(this@QuoteDisplayActivity).quoteDao()
                    val newState = !q.isLiked
                    dao.setLiked(q.id, newState)
                    currentQuote = q.copy(isLiked = newState)
                    updateButtonStates()
                }
            }
        }

        binding.btnFavorite.setOnClickListener {
            currentQuote?.let { q ->
                lifecycleScope.launch {
                    val dao = AppDatabase.getInstance(this@QuoteDisplayActivity).quoteDao()
                    val newState = !q.isFavorite
                    dao.setFavorite(q.id, newState)
                    currentQuote = q.copy(isFavorite = newState)
                    updateButtonStates()
                }
            }
        }
    }

    /** Permet à l'activité de s'afficher par-dessus l'écran verrouillé et d'allumer l'écran. */
    private fun showOverLockScreen() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
            val keyguardManager = getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
            keyguardManager.requestDismissKeyguard(this, null)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                android.view.WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                        android.view.WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                        android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
                        android.view.WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD
            )
        }
    }

    private fun loadQuote(id: Long) {
        lifecycleScope.launch {
            val dao = AppDatabase.getInstance(this@QuoteDisplayActivity).quoteDao()
            val quote = dao.getById(id)
            currentQuote = quote
            quote?.let { bindQuote(it) }
        }
    }

    /** Si cette citation était marquée "en attente", on nettoie le drapeau (ex: ouverture via tap manuel sur la notif). */
    private fun clearPendingIfMatches(quoteId: Long) {
        val prefs = PreferencesManager(this)
        if (prefs.pendingQuoteId == quoteId) {
            prefs.pendingQuoteId = -1L
            prefs.pendingNotificationId = -1
        }
    }

    private fun bindQuote(quote: Quote) {
        binding.txtQuote.text = quote.text
        binding.txtAuthor.text = quote.author ?: ""
        binding.imgBackground.setImageResource(
            backgroundDrawables[quote.backgroundIndex % backgroundDrawables.size]
        )
        updateButtonStates()
    }

    private fun updateButtonStates() {
        val quote = currentQuote ?: return
        binding.btnLike.setColorFilter(
            if (quote.isLiked) getColor(R.color.like_red) else getColor(R.color.text_white)
        )
        binding.btnFavorite.setColorFilter(
            if (quote.isFavorite) getColor(R.color.favorite_gold) else getColor(R.color.text_white)
        )
    }
}

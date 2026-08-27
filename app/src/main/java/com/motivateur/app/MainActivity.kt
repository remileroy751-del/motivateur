package com.motivateur.app

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.motivateur.app.data.QuotesSeeder
import com.motivateur.app.databinding.ActivityMainBinding
import com.motivateur.app.prefs.PreferencesManager
import com.motivateur.app.scheduler.AlarmScheduler
import com.motivateur.app.util.LocaleHelper
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var prefs: PreferencesManager

    override fun attachBaseContext(newBase: Context) {
        val prefsForLocale = PreferencesManager(newBase)
        super.attachBaseContext(LocaleHelper.wrap(newBase, prefsForLocale.language))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = PreferencesManager(this)

        // Charge les citations en base une seule fois (ne fait rien si déjà fait)
        lifecycleScope.launch { QuotesSeeder.seedIfNeeded(this@MainActivity) }

        if (!prefs.isFirstLaunch) {
            // Déjà configuré : on va directement aux paramètres / à l'accueil
            AlarmScheduler.rescheduleAll(this)
            startActivity(Intent(this, SettingsActivity::class.java))
            finish()
            return
        }

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnFrench.setOnClickListener { selectLanguage("fr") }
        binding.btnEnglish.setOnClickListener { selectLanguage("en") }
    }

    private fun selectLanguage(code: String) {
        prefs.language = code
        prefs.isFirstLaunch = false
        recreate() // relance l'activité pour appliquer la nouvelle langue, puis ira à SettingsActivity via onCreate
    }
}

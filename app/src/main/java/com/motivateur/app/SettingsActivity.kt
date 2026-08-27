package com.motivateur.app

import android.Manifest
import android.app.AlarmManager
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.ArrayAdapter
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.motivateur.app.databinding.ActivitySettingsBinding
import com.motivateur.app.model.Category
import com.motivateur.app.model.TimeSlot
import com.motivateur.app.prefs.PreferencesManager
import com.motivateur.app.scheduler.AlarmScheduler
import com.motivateur.app.util.LocaleHelper

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding
    private lateinit var prefs: PreferencesManager

    private val categories = Category.values()

    override fun attachBaseContext(newBase: Context) {
        val prefsForLocale = PreferencesManager(newBase)
        super.attachBaseContext(LocaleHelper.wrap(newBase, prefsForLocale.language))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        prefs = PreferencesManager(this)

        requestNotificationPermissionIfNeeded()
        requestExactAlarmPermissionIfNeeded()

        setupCategorySpinner()
        setupSlotRow(binding.rowMorning.root, TimeSlot.MORNING, R.string.morning_label)
        setupSlotRow(binding.rowMidday.root, TimeSlot.MIDDAY, R.string.midday_label)
        setupSlotRow(binding.rowEvening.root, TimeSlot.EVENING, R.string.evening_label)

        binding.btnSave.setOnClickListener {
            AlarmScheduler.rescheduleAll(this)
            Toast.makeText(this, R.string.settings_saved, Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupCategorySpinner() {
        val labels = categories.map { getString(categoryLabelRes(it)) }
        binding.spinnerCategory.adapter = ArrayAdapter(
            this, android.R.layout.simple_spinner_dropdown_item, labels
        )
        val currentIndex = categories.indexOfFirst { it.key == prefs.category }.coerceAtLeast(0)
        binding.spinnerCategory.setSelection(currentIndex)

        binding.spinnerCategory.post {
            binding.spinnerCategory.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
                override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                    prefs.category = categories[position].key
                }
                override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
            }
        }
    }

    private fun categoryLabelRes(category: Category): Int = when (category) {
        Category.DEVELOPMENT -> R.string.cat_development
        Category.SELF_ESTEEM -> R.string.cat_self_esteem
        Category.STOICISM -> R.string.cat_stoicism
        Category.LIFE_LESSONS -> R.string.cat_life_lessons
        Category.BIBLICAL_WISDOM -> R.string.cat_biblical_wisdom
    }

    private fun setupSlotRow(row: android.view.View, slot: TimeSlot, labelRes: Int) {
        val label = row.findViewById<TextView>(R.id.txt_slot_label)
        val timeText = row.findViewById<TextView>(R.id.txt_slot_time)
        val toggle = row.findViewById<Switch>(R.id.switch_slot)

        label.setText(labelRes)
        toggle.isChecked = prefs.isSlotEnabled(slot)
        updateTimeText(timeText, slot)

        toggle.setOnCheckedChangeListener { _, isChecked ->
            prefs.setSlotEnabled(slot, isChecked)
            if (isChecked) AlarmScheduler.schedule(this, slot) else AlarmScheduler.cancel(this, slot)
        }

        val openPicker = {
            val minutes = prefs.getSlotMinutes(slot)
            TimePickerDialog(this, { _, hour, minute ->
                prefs.setSlotMinutes(slot, hour * 60 + minute)
                updateTimeText(timeText, slot)
                if (prefs.isSlotEnabled(slot)) AlarmScheduler.schedule(this, slot)
            }, minutes / 60, minutes % 60, true).show()
        }
        timeText.setOnClickListener { openPicker() }
    }

    private fun updateTimeText(timeText: TextView, slot: TimeSlot) {
        val minutes = prefs.getSlotMinutes(slot)
        timeText.text = String.format("%02d:%02d", minutes / 60, minutes % 60)
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 100)
            }
        }
    }

    private fun requestExactAlarmPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val alarmManager = getSystemService(ALARM_SERVICE) as AlarmManager
            if (!alarmManager.canScheduleExactAlarms()) {
                val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                startActivity(intent)
            }
        }
    }
}

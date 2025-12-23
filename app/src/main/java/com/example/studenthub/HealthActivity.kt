package com.example.studenthub

import android.content.Context
import android.os.Bundle
import android.os.CountDownTimer
import android.widget.Button
import android.widget.CheckBox
import android.widget.TextView
// import androidx.appcompat.app.AppCompatActivity <-- Вже не потрібно
import java.text.SimpleDateFormat
import java.util.*

// УВАГА: Тут тепер BaseActivity, щоб працював таймер очей
class HealthActivity : BaseActivity() {

    // --- Змінні для Таймера (Focus) ---
    private lateinit var tvTimer: TextView
    private lateinit var btnStart: Button
    private var timer: CountDownTimer? = null
    private var isRunning = false
    private val timeInMillis = 25 * 60 * 1000L // 25 хвилин

    // --- Змінні для Води ---
    private lateinit var tvWaterCount: TextView
    private var waterGlasses = 0

    // --- Змінні для Звичок ---
    private lateinit var cbSleep: CheckBox
    private lateinit var cbExercise: CheckBox
    private lateinit var cbMeditate: CheckBox
    private lateinit var cbRead: CheckBox

    private val PREFS_NAME = "StudentHubHealthPrefs"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_health)

        // --- Ініціалізація View ---
        tvTimer = findViewById(R.id.tvTimer)
        btnStart = findViewById(R.id.btnStartTimer)
        tvWaterCount = findViewById(R.id.tvWaterCount)

        cbSleep = findViewById(R.id.cbSleep)
        cbExercise = findViewById(R.id.cbExercise)
        cbMeditate = findViewById(R.id.cbMeditate)
        cbRead = findViewById(R.id.cbRead)

        val btnPlus = findViewById<Button>(R.id.btnAddWater)
        val btnMinus = findViewById<Button>(R.id.btnMinusWater)

        // Завантажуємо дані
        loadData()

        // --- 1. ЛОГІКА ТАЙМЕРА (Focus) ---
        btnStart.setOnClickListener {
            if (isRunning) {
                stopTimer()
            } else {
                startTimer()
            }
        }

        // --- 2. ЛОГІКА ВОДИ ---
        btnPlus.setOnClickListener {
            if (waterGlasses < 8) {
                waterGlasses++
                updateWaterText()
                saveData()
            }
        }

        btnMinus.setOnClickListener {
            if (waterGlasses > 0) {
                waterGlasses--
                updateWaterText()
                saveData()
            }
        }

        // --- 3. ЛОГІКА ЗВИЧОК ---
        val habitsListener = { _: Any, _: Any -> saveData() }
        cbSleep.setOnCheckedChangeListener(habitsListener)
        cbExercise.setOnCheckedChangeListener(habitsListener)
        cbMeditate.setOnCheckedChangeListener(habitsListener)
        cbRead.setOnCheckedChangeListener(habitsListener)

        // --- 4. Кнопка HOME ---
        findViewById<Button>(R.id.btnBackHome).setOnClickListener {
            saveData()
            finish()
        }
    }

    // --- ЖИТТЄВИЙ ЦИКЛ ---
    override fun onPause() {
        super.onPause() // Це викличе onPause у BaseActivity і зупинить таймер очей
        saveData()      // А це збереже твої дані про воду та звички
    }

    // --- МЕТОДИ ДЛЯ РОБОТИ З ДАНИМИ ---
    private fun saveData() {
        val sharedPref = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val editor = sharedPref.edit()

        editor.putInt("saved_water", waterGlasses)
        editor.putBoolean("check_sleep", cbSleep.isChecked)
        editor.putBoolean("check_exercise", cbExercise.isChecked)
        editor.putBoolean("check_meditate", cbMeditate.isChecked)
        editor.putBoolean("check_read", cbRead.isChecked)

        val todayDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        editor.putString("last_saved_date", todayDate)

        editor.apply()
    }

    private fun loadData() {
        val sharedPref = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val lastSavedDate = sharedPref.getString("last_saved_date", "")
        val todayDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

        if (lastSavedDate == todayDate) {
            waterGlasses = sharedPref.getInt("saved_water", 0)
            cbSleep.isChecked = sharedPref.getBoolean("check_sleep", false)
            cbExercise.isChecked = sharedPref.getBoolean("check_exercise", false)
            cbMeditate.isChecked = sharedPref.getBoolean("check_meditate", false)
            cbRead.isChecked = sharedPref.getBoolean("check_read", false)
        } else {
            waterGlasses = 0
            cbSleep.isChecked = false
            cbExercise.isChecked = false
            cbMeditate.isChecked = false
            cbRead.isChecked = false
            saveData()
        }
        updateWaterText()
    }

    private fun updateWaterText() {
        tvWaterCount.text = "$waterGlasses / 8 glasses"
    }

    // --- ЛОГІКА ТАЙМЕРА (Focus) ---
    private fun startTimer() {
        timer = object : CountDownTimer(timeInMillis, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val minutes = millisUntilFinished / 1000 / 60
                val seconds = millisUntilFinished / 1000 % 60
                tvTimer.text = String.format("%02d:%02d", minutes, seconds)
            }

            override fun onFinish() {
                tvTimer.text = "00:00"
                stopTimer()
                btnStart.text = "Finished!"
            }
        }.start()

        isRunning = true
        btnStart.text = "Stop"
        btnStart.backgroundTintList = getColorStateList(android.R.color.holo_red_light)
    }

    private fun stopTimer() {
        timer?.cancel()
        isRunning = false
        if (tvTimer.text != "00:00") tvTimer.text = "25:00"
        btnStart.text = "Start Focus"
        btnStart.backgroundTintList = getColorStateList(android.R.color.holo_green_dark)
    }
}
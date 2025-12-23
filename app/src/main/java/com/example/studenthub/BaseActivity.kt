package com.example.studenthub

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.widget.Button
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

// Важливо: open class означає, що від нього можна спадкуватися
open class BaseActivity : AppCompatActivity() {

    private val handler = Handler(Looper.getMainLooper())
    // 30 хвилин (для тесту зміни 0.2 ставлю, щоб було швидко)
    private val INTERVAL_TIME = (30 * 60 * 1000).toLong()

    private val eyeRunnable = object : Runnable {
        override fun run() {
            showEyeBreakDialog()
            handler.postDelayed(this, INTERVAL_TIME)
        }
    }

    override fun onResume() {
        super.onResume()
        startTimer()
    }

    override fun onPause() {
        super.onPause()
        stopTimer()
    }

    private fun startTimer() {
        handler.removeCallbacks(eyeRunnable)
        handler.postDelayed(eyeRunnable, INTERVAL_TIME)
    }

    private fun stopTimer() {
        handler.removeCallbacks(eyeRunnable)
    }

    private fun showEyeBreakDialog() {
        if (isFinishing) return // Перевірка, чи екран ще існує

        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_eye_break, null)
        val builder = AlertDialog.Builder(this)
        builder.setView(dialogView)

        val dialog = builder.create()
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        dialogView.findViewById<Button>(R.id.btnOkValues).setOnClickListener {
            dialog.dismiss()
        }
        dialog.show()
    }
}
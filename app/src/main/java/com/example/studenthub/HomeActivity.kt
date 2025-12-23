package com.example.studenthub

import android.content.Intent
import android.os.Bundle
import android.widget.Button
// import androidx.appcompat.app.AppCompatActivity <-- Це нам більше не потрібно напряму
// Ми використовуємо BaseActivity, який вже знає про AppCompatActivity

class HomeActivity : BaseActivity() { // <--- БУЛО AppCompatActivity, СТАЛО BaseActivity

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        findViewById<Button>(R.id.btnTasks).setOnClickListener {
            startActivity(Intent(this, TasksActivity::class.java))
        }

        findViewById<Button>(R.id.btnProfile).setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }

        findViewById<Button>(R.id.btnHealth).setOnClickListener {
            startActivity(Intent(this, HealthActivity::class.java))
        }
    }
}
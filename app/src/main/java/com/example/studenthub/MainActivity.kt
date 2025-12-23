package com.example.studenthub

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val tvSignUp = findViewById<TextView>(R.id.tvSignUp)

        btnLogin.setOnClickListener {
            val inputLogin = etEmail.text.toString()
            val inputPass = etPassword.text.toString()

            val sharedPreferences = getSharedPreferences("StudentHubData", Context.MODE_PRIVATE)
            val savedLogin = sharedPreferences.getString("saved_login", null)
            val savedPass = sharedPreferences.getString("saved_password", null)

            if (savedLogin == null) {
                Toast.makeText(this, "Акаунт не знайдено. Зареєструйтесь!", Toast.LENGTH_LONG).show()
            } else if (inputLogin == savedLogin && inputPass == savedPass) {
                startActivity(Intent(this, HomeActivity::class.java))
                finish()
            } else {
                Toast.makeText(this, "Невірний логін або пароль!", Toast.LENGTH_SHORT).show()
            }
        }

        tvSignUp.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }
}
package com.example.studenthub

import android.content.Context
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class RegisterActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        val etLogin = findViewById<EditText>(R.id.etRegLogin)
        val etPassword = findViewById<EditText>(R.id.etRegPassword)
        val etName = findViewById<EditText>(R.id.etRegName)
        val etId = findViewById<EditText>(R.id.etRegStudentId)
        val etFaculty = findViewById<EditText>(R.id.etRegFaculty)
        val etGroup = findViewById<EditText>(R.id.etRegGroup)
        val btnRegister = findViewById<Button>(R.id.btnRegisterComplete)
        val tvGoToLogin = findViewById<TextView>(R.id.tvGoToLogin)

        btnRegister.setOnClickListener {
            val login = etLogin.text.toString().trim()
            val pass = etPassword.text.toString().trim()
            val name = etName.text.toString().trim()
            val id = etId.text.toString().trim()
            val faculty = etFaculty.text.toString().trim()
            val group = etGroup.text.toString().trim()

            // Перевірка: 2 літери + 8 цифр
            val idRegex = Regex("^[a-zA-Zа-яА-Я]{2}\\d{8}$")

            if (login.isEmpty() || pass.isEmpty() || name.isEmpty() || id.isEmpty()) {
                Toast.makeText(this, "Заповніть усі поля", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (!id.matches(idRegex)) {
                Toast.makeText(this, "ID має бути: 2 літери + 8 цифр (напр. ХА12345678)", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            val sharedPreferences = getSharedPreferences("StudentHubData", Context.MODE_PRIVATE)
            val editor = sharedPreferences.edit()
            editor.putString("saved_login", login)
            editor.putString("saved_password", pass)
            editor.putString("user_name", name)
            editor.putString("user_id", id)
            editor.putString("user_faculty", faculty)
            editor.putString("user_group", group)
            editor.apply()

            Toast.makeText(this, "Успішна реєстрація!", Toast.LENGTH_SHORT).show()
            finish()
        }

        tvGoToLogin.setOnClickListener { finish() }
    }
}
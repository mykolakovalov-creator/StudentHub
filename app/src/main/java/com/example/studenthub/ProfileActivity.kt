package com.example.studenthub

import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
// import androidx.appcompat.app.AppCompatActivity <-- Вже не потрібно, бо є BaseActivity
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.io.File
import java.io.FileOutputStream

// УВАГА: Тут тепер BaseActivity
class ProfileActivity : BaseActivity() {

    // Змінні для UI
    private lateinit var ivAvatar: ImageView
    private lateinit var tvName: TextView
    private lateinit var tvStudentId: TextView
    private lateinit var tvFaculty: TextView
    private lateinit var tvGroup: TextView

    private val PHOTO_FILENAME = "student_avatar.jpg"
    private val PREFS_NAME = "StudentProfileData" // Файл для збереження тексту

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            saveImageToInternalStorage(uri)
            ivAvatar.setImageURI(uri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        // 1. Знаходимо елементи
        ivAvatar = findViewById(R.id.ivAvatar)
        tvName = findViewById(R.id.tvName)
        tvStudentId = findViewById(R.id.tvStudentId)
        tvFaculty = findViewById(R.id.tvFaculty)
        tvGroup = findViewById(R.id.tvGroup)

        val btnChangePhoto = findViewById<Button>(R.id.btnChangePhoto)
        val btnDeletePhoto = findViewById<Button>(R.id.btnDeletePhoto)
        val btnBackHome = findViewById<Button>(R.id.btnBackHome)
        val fabEditProfile = findViewById<FloatingActionButton>(R.id.fabEditProfile)

        // 2. Завантажуємо фото та ТЕКСТ
        loadProfileImage()
        loadProfileText()

        // 3. Клік на олівець - редагування всіх полів
        fabEditProfile.setOnClickListener {
            showEditProfileDialog()
        }

        btnChangePhoto.setOnClickListener { pickImageLauncher.launch("image/*") }
        btnDeletePhoto.setOnClickListener { deleteProfileImage() }
        btnBackHome.setOnClickListener { finish() }
    }

    // --- ФУНКЦІЯ: Діалог редагування профілю ---
    private fun showEditProfileDialog() {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Edit Profile Info")

        // Створюємо контейнер для полів вводу
        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(50, 40, 50, 10) // Відступи, щоб було гарно

        // Створюємо поля вводу
        val etName = EditText(this)
        etName.hint = "Full Name"
        etName.setText(getTextWithoutPrefix(tvName.text.toString())) // Вставляємо поточне значення

        val etId = EditText(this)
        etId.hint = "Student ID"
        etId.setText(getTextWithoutPrefix(tvStudentId.text.toString()))

        val etFaculty = EditText(this)
        etFaculty.hint = "Faculty"
        etFaculty.setText(getTextWithoutPrefix(tvFaculty.text.toString()))

        val etGroup = EditText(this)
        etGroup.hint = "Group"
        etGroup.setText(getTextWithoutPrefix(tvGroup.text.toString()))

        // Додаємо поля у контейнер
        layout.addView(etName)
        layout.addView(etId)
        layout.addView(etFaculty)
        layout.addView(etGroup)

        builder.setView(layout)

        // Кнопка Зберегти
        builder.setPositiveButton("Save") { _, _ ->
            val newName = etName.text.toString()
            val newId = etId.text.toString()
            val newFaculty = etFaculty.text.toString()
            val newGroup = etGroup.text.toString()

            // Оновлюємо екран
            tvName.text = "Name: $newName"
            tvStudentId.text = "Student ID: $newId"
            tvFaculty.text = "Faculty: $newFaculty"
            tvGroup.text = "Group: $newGroup"

            // Зберігаємо в пам'ять телефону
            saveProfileText(newName, newId, newFaculty, newGroup)
        }

        builder.setNegativeButton("Cancel") { dialog, _ -> dialog.cancel() }
        builder.show()
    }

    // Допоміжна функція, щоб прибрати "Name: " перед редагуванням
    private fun getTextWithoutPrefix(text: String): String {
        return if (text.contains(": ")) {
            text.substringAfter(": ")
        } else {
            text
        }
    }

    // --- Збереження тексту (щоб не зникав після виходу) ---
    private fun saveProfileText(name: String, id: String, faculty: String, group: String) {
        val sharedPref = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        with(sharedPref.edit()) {
            putString("saved_name", name)
            putString("saved_id", id)
            putString("saved_faculty", faculty)
            putString("saved_group", group)
            apply()
        }
    }

    // --- Завантаження тексту ---
    private fun loadProfileText() {
        val sharedPref = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        val name = sharedPref.getString("saved_name", "Mykola Kovalov")
        val id = sharedPref.getString("saved_id", "123456")
        val faculty = sharedPref.getString("saved_faculty", "CS")
        val group = sharedPref.getString("saved_group", "K-21")

        tvName.text = "Name: $name"
        tvStudentId.text = "Student ID: $id"
        tvFaculty.text = "Faculty: $faculty"
        tvGroup.text = "Group: $group"
    }

    // --- Функції для ФОТО (без змін) ---
    private fun saveImageToInternalStorage(uri: Uri) {
        try {
            val inputStream = contentResolver.openInputStream(uri)
            val file = File(filesDir, PHOTO_FILENAME)
            val outputStream = FileOutputStream(file)
            inputStream?.use { input -> outputStream.use { output -> input.copyTo(output) } }
            Toast.makeText(this, "Photo updated!", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) { e.printStackTrace() }
    }

    private fun loadProfileImage() {
        val file = File(filesDir, PHOTO_FILENAME)
        if (file.exists()) ivAvatar.setImageURI(Uri.fromFile(file))
        else ivAvatar.setImageResource(android.R.drawable.sym_def_app_icon)
    }

    private fun deleteProfileImage() {
        val file = File(filesDir, PHOTO_FILENAME)
        if (file.exists()) {
            file.delete()
            loadProfileImage()
            Toast.makeText(this, "Photo deleted", Toast.LENGTH_SHORT).show()
        }
    }
}
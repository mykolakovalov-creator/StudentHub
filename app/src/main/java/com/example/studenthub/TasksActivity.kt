package com.example.studenthub

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import androidx.appcompat.app.AlertDialog
// import androidx.appcompat.app.AppCompatActivity <-- Вже не потрібно
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

// УВАГА: Міняємо спадкування на BaseActivity
class TasksActivity : BaseActivity() {

    private lateinit var adapter: TaskAdapter
    private val tasksList = mutableListOf<Task>()
    private lateinit var sharedPreferences: SharedPreferences
    private val gson = Gson()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tasks)

        sharedPreferences = getSharedPreferences("StudentHubData", Context.MODE_PRIVATE)
        loadTasks()

        val recyclerView = findViewById<RecyclerView>(R.id.recyclerTasks)
        recyclerView.layoutManager = LinearLayoutManager(this)

        adapter = TaskAdapter(tasksList,
            onDeleteClick = { task -> deleteTask(task) },
            onEditClick = { task -> showTaskDialog(task) }
        )
        recyclerView.adapter = adapter

        findViewById<FloatingActionButton>(R.id.fabAddTask).setOnClickListener {
            showTaskDialog(null)
        }

        findViewById<Button>(R.id.btnBackHome).setOnClickListener {
            finish()
        }
    }

    private fun showTaskDialog(taskToEdit: Task?) {
        val builder = AlertDialog.Builder(this)
        builder.setTitle(if (taskToEdit == null) "New Task" else "Edit Task")

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(50, 40, 50, 10)

        val inputName = EditText(this)
        inputName.hint = "Task Name"
        if (taskToEdit != null) inputName.setText(taskToEdit.name)
        layout.addView(inputName)

        val inputDeadline = EditText(this)
        inputDeadline.hint = "Deadline"
        if (taskToEdit != null) inputDeadline.setText(taskToEdit.deadline)
        layout.addView(inputDeadline)

        builder.setView(layout)

        builder.setPositiveButton("Save") { _, _ ->
            val name = inputName.text.toString()
            val deadline = inputDeadline.text.toString()

            if (name.isNotEmpty()) {
                if (taskToEdit == null) {
                    // Створюємо нове завдання
                    val newTask = Task(System.currentTimeMillis(), name, deadline)
                    tasksList.add(newTask)
                    adapter.notifyItemInserted(tasksList.size - 1)
                } else {
                    // Редагуємо існуюче
                    taskToEdit.name = name
                    taskToEdit.deadline = deadline
                    adapter.notifyDataSetChanged()
                }
                saveTasks()
            }
        }
        builder.setNegativeButton("Cancel", null)
        builder.show()
    }

    private fun deleteTask(task: Task) {
        val position = tasksList.indexOf(task)
        if (position != -1) {
            tasksList.removeAt(position)
            adapter.notifyItemRemoved(position)
            saveTasks()
        }
    }

    private fun saveTasks() {
        val json = gson.toJson(tasksList)
        sharedPreferences.edit().putString("tasks_data", json).apply()
    }

    private fun loadTasks() {
        val json = sharedPreferences.getString("tasks_data", null)
        if (json != null) {
            val type = object : TypeToken<MutableList<Task>>() {}.type
            val savedTasks: MutableList<Task> = gson.fromJson(json, type)
            tasksList.clear()
            tasksList.addAll(savedTasks)
        }
    }
}
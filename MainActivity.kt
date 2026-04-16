package com.minimaltaskmanager

import Category
import Task
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.viewinterop.AndroidView
import com.minimaltaskmanager.ui.theme.MinimalTaskManagerTheme
import java.time.LocalDate

class MainActivity : ComponentActivity() {
    private val tasks = mutableListOf<Task>() //Crear lista de tareas

    private var nextId = 1 //Variable para asignar Id's automáticamente

    //Declarar referencias e los elementos de la interfaz
    private lateinit var textViewTaskList: TextView
    private lateinit var editTextTaskTitle: EditText
    private lateinit var buttonAddTask: Button
    private lateinit var editTextTaskId: EditText
    private lateinit var buttonMarkDone: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Conectar Views con IDs
        textViewTaskList = findViewById(R.id.text_view_task_list)
        editTextTaskTitle = findViewById(R.id.edit_text_task_title)
        buttonAddTask = findViewById(R.id.button_add_task_title)
        editTextTaskId = findViewById(R.id.edit_text_task_id)
        buttonMarkDone = findViewById(R.id.button_mark_done)

        // Click listener para agregar tarea
        buttonAddTask.setOnClickListener {
            val title = editTextTaskTitle.text.toString().trim()
            if (title.isNotEmpty()) {
                addTask(title)
                editTextTaskTitle.text.clear()
            }
        }

        // Click listener para marcar tareas como hechas
        buttonMarkDone.setOnClickListener {
            val idText = editTextTaskId.text.toString().trim()
            if (idText.isNotEmpty()) {
                val id = idText.toIntOrNull()
                if (id != null) {
                    markTaskDone(id)
                    editTextTaskId.text.clear()
                }
            }
        }

        updateTaskListTextView()


    }

    //Función para añadir nuevas tareas
    private fun addTask(title: String) {
        //Campos por implementar rellenados con datos de ejemplo
        val task = Task(nextId++, title, "", LocalDate.now(), category = Category.PERSONAL, false)
        tasks.add(task)
        updateTaskListTextView()
    }

    //Función para marcar tareas como hechas
    private fun markTaskDone(id: Int) {
        val task = tasks.find { it.id == id }
        task?.isDone = true
        updateTaskListTextView()
    }

    //Función para actualizar als vistas
    private fun updateTaskListTextView() {
        if (tasks.isEmpty()) {
            textViewTaskList.text = "No Tasks yet"
        } else {
            val sb = StringBuilder()
            tasks.forEach { task ->
                val status = if (task.isDone) "[Done]" else "[Pending]"
                sb.append("ID ${task.id}: ${task.title} $status\n")
            }
            textViewTaskList.text = sb.toString()
        }
    }


}
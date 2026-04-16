import java.time.LocalDate

class TaskController {
    private val tasks = mutableListOf<Task>()
    private var nextId = 1

    fun addTask() {
        println("ADD TASK MENU")

        val id = nextId++
        println("Task ID set ass: $id")

        var title: String
        do {
            println("Enter Task Title")
            title = readln().trim()
            if (title.isEmpty()) {
                println("Title must not be empty. Please enter a valid title.")
            }
        } while (title.isEmpty())

        val description: String
        println("Enter Task description")
        description = readln().trim()

        var dueDate: LocalDate? = null

        while (dueDate == null) {
            println("Enter due date (MM dd):")
            val dateInput = readln().trim()
            val parts = dateInput.split(" ")

            if (parts.size != 2) {
                println("Formato incorrecto. Usa MM dd")
                continue
            }

            val month = parts[0].toIntOrNull()
            val day = parts[1].toIntOrNull()

            if (month == null || day == null) {
                println("Mes o día no son números válidos")
                continue
            }

            try {
                val year = LocalDate.now().year
                dueDate = LocalDate.of(year, month, day)
            } catch (e: Exception) {
                println("Fecha no válida. Intenta de nuevo")
            }
        }

        print("La fecha es de prueba: ${dueDate.format()}")

        val category: Category
        category = chooseCategory() // Función para escoger la categoría en Category.kt

        var isDone: Boolean
        isDone = false // Por defecto a falso

        tasks.add(Task(id, title, description, dueDate, category, isDone))
    }

    fun markTaskDone(id: Int): Boolean {
        var task = tasks.find { it.id == id }
        if (task != null) {
            task.isDone = true
            println("Task marked as done.")
            return true
        } else {
            println("Task with ID $id not found.")
            return false
        }
    }

    fun getAllTasks() {
        if (tasks.isEmpty()) {
            println("No tasks available.")
        } else {
            tasks.forEach { task ->
                println("ID: ${task.id}")
                println("Title: ${task.title}")
                println("Description: ${task.description}")
                println("Due Date: ${task.dueDate.format()}")

                println("------------------------")
            }
        }
    }

    fun filterTasks(completed: Boolean) {
        val filteredTasks = tasks.filter { it.isDone == completed }
        if (filteredTasks.isEmpty()) {
            println("No tasks found")
        } else {
            println("\nFiltered Tasks:")
            filteredTasks.forEach { task ->
                println("ID: ${task.id}")
                println("Title: ${task.title}")
                println("Due Date: ${task.dueDate.format()}")
                println("Done: ${task.isDone}")
                

                println("------------------------")
            }
        }
    }
}

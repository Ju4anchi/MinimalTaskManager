// Lab 02 - Object-Oriented Programming Juan Freire Lousame

fun main() {
    val controller = TaskController() 

    while (true) {
        println("### MENU-BASED CLI ###")
        println("-- Options --")
        println(" add | list | mark | filter | exit ")
        when (readln().trim().lowercase()) {
            "add" -> controller.addTask()
            "list" -> controller.getAllTasks()
            "mark" -> {
                print("Enter task ID to mark as done: ")
                val id = readln().toIntOrNull()
                if (id != null) {
                    controller.markTaskDone(id)
                } else {
                    println("Invalid ID. Must be a number.")
                }
            }
            "filter" -> {
                print("Select Filter by: completed | not completed: ")
                when (readln().trim().lowercase()) {
                    "completed" -> controller.filterTasks(true)
                    "not completed" -> controller.filterTasks(false)
                    else -> println("Invalid filter option.")
                }
            }
            "exit" -> return
            else -> println("Invalid option. Please try again.")
        }
    }
}

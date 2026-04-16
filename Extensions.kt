import java.time.LocalDate
import java.time.format.DateTimeFormatter

// Extensión de LocalDate para formatear la fecha como "MM dd"
fun LocalDate.format(): String {
    val formatter = DateTimeFormatter.ofPattern("MM dd")
    return this.format(formatter)
}

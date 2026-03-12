package Maze
import java.io.File
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

private val DATETIME_FORMAT = DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy HH:mm:ss")

fun obtenerTxtEnDirectorio(directorioPath: String): List<File> {
    val directorio = File(directorioPath)

    // Creamos directorio si no existe para evitar errores
    if (!directorio.exists()) {
        directorio.mkdirs()
    }

    if (!directorio.isDirectory) {
        println("Error: La ruta $directorioPath no es un directorio")
        return emptyList()
    }

    val archivos = directorio.listFiles { _, name -> name.endsWith(".txt", ignoreCase = true) }
        ?.sortedBy { it.name }
        ?: emptyList()

    if (archivos.isNotEmpty()) {
        println(
            "${LocalDateTime.now().format(DATETIME_FORMAT)} - Archivos en $directorioPath: ${archivos.joinToString(", ") { it.name }}"
        )
    }

    return archivos
}
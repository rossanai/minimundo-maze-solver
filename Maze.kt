package Maze

import java.io.File

data class Coordenada(val fila: Int, val col: Int) {
    override fun toString() = "($fila,$col)"
}

class Maze(archivo: String) {
    var rows: Int = 0
    var cols: Int = 0
    var initialHealth: Int = 0

    lateinit var grid: Array<CharArray>

    var start: Coordenada = Coordenada(-1, -1)
    var end: Coordenada = Coordenada(-1, -1)

    init {
        cargarDesdeArchivo(archivo)
        validarLaberinto()
    }

    private fun cargarDesdeArchivo(ruta: String) {
        val file = File(ruta)
        require(file.exists()) { "El archivo no existe: $ruta" }

        // Leemos y quitamos líneas vacías
        val lineas = file.readLines().filter { it.isNotBlank() }
        require(lineas.isNotEmpty()) { "El archivo está vacío" }

        // 1. N=filas y M=columnas
        val header = lineas[0]
        val regex = Regex("""[Nn]=(\d+)[,\s]+[Mm]=(\d+)[,\s]+[Pp]=(\d+)""")
        val match = regex.find(header)
            ?: throw IllegalArgumentException("Cabecera inválida. Debe ser: N=n, M=m, P=p")

        rows = match.groupValues[1].toInt()
        cols = match.groupValues[2].toInt() // <--- ESTO ES EL ANCHO
        initialHealth = match.groupValues[3].toInt()

        // Validamos que hay suficientes líneas en el archivo
        // (Restamos 1 porque la primera línea es la cabecera N=...)
        if (lineas.size - 1 < rows) {
            throw IllegalArgumentException("El archivo dice N=$rows, pero solo hay ${lineas.size - 1} filas de datos.")
        }

        // 2. Construimos la Matriz
        grid = Array(rows) { i ->
            // Obtenemos la línea correspondiente del archivo
            val lineaOriginal = lineas[i + 1].trim()

            // PROTECCIÓN CONTRA ERRORES RECTANGULARES
            if (lineaOriginal.length < cols) {
                throw IllegalArgumentException("Error en Fila $i: Se esperaban $cols caracteres (M), pero hay ${lineaOriginal.length}.")
            }

            // Si es más larga o igual, cortamos exactamente M caracteres
            lineaOriginal.substring(0, cols).toCharArray()
        }
    }

    private fun validarLaberinto() {
        var countS = 0
        var countE = 0

        // Usamos 'rows' para el bucle externo y 'cols' para el interno
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                when (grid[r][c]) {
                    'S' -> {
                        start = Coordenada(r, c)
                        countS++
                    }
                    'E' -> {
                        end = Coordenada(r, c)
                        countE++
                    }
                    else -> {
                        // Validamos caracteres permitidos
                        if (grid[r][c] !in "0123456789#T") {
                            throw IllegalArgumentException("Carácter extraño '${grid[r][c]}' en la posición ($r,$c)")
                        }
                    }
                }
            }
        }

        // Si no hay Inicio (S) O no hay Final (E)
        if (countS == 0 || countE == 0) {
            println("laberinto invalido")
            // Lanzamos una excepción para detener la ejecución inmediatamente
            // y evitar que el programa intente resolver un laberinto roto.
            throw IllegalArgumentException("Laberinto Invalido")
        }

        if (countS > 1) throw IllegalArgumentException("Hay más de una 'S'")
        if (countE > 1) throw IllegalArgumentException("Hay más de una 'E'")
    }

    fun esPared(c: Coordenada): Boolean {
        // Verificamos límites usando rows y cols por separado
        if (c.fila !in 0 until rows || c.col !in 0 until cols) return true
        return grid[c.fila][c.col] == '#'
    }

    // Visualización estilo Plano Cartesiano
    fun imprimir() {
        println("\n    [ VISTA DEL LABERINTO ] ")
        // 1. Imprimimos la etiqueta del eje Y
        println("Y")

        // 2. Imprimimos filas Y
        for (r in 0 until rows) {
            val cartesianY = rows - 1 - r // Mapeo: Y = N - 1 - r

            // Imprimimos la coordenada Y cartesiana
            print(String.format("%-3d ", cartesianY))

            // Imprimimos el contenido de la celda
            for (c in 0 until cols) {
                val celda = grid[r][c]
                val textoCelda = when(celda) {
                    '#' -> " # "
                    'S' -> " S "
                    'E' -> " E "
                    'T' -> " T "
                    in '0'..'9' -> " $celda "
                    else -> " ? "
                }
                print(textoCelda)
            }
            println() // Salto de línea para la siguiente fila
        }

        // 3.
        println()
        print("    ")
        for (j in 0 until cols) {
            print(String.format("%-3d", j)) // Coordenadas X
        }

        // 4. Imprimimos la etiqueta del eje X
        println(" X")
        println()
    }
}
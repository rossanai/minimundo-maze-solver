package Maze
import java.io.File
import kotlin.random.Random

object MazeGenerator {
    /**
     * Generamos un archivo de laberinto .txt en la carpeta src/txt
     * @param n Filas
     * @param m Columnas
     * @param p Vida inicial
     * @param probPared Probabilidad de que una celda sea pared (0.0 a 1.0)
     * @param garantizarCamino Si es true, rompe paredes para asegurar que exista solución
     **/
    fun generar(
        nombreArchivo: String,
        n: Int,
        m: Int,
        p: Int,
        probPared: Double = 0.3,
        probTesoro: Double = 0.05,
        garantizarCamino: Boolean = false
    ) {
        val directorio = File("${System.getProperty("user.dir")}/src/txt")
        if (!directorio.exists()) directorio.mkdirs()

        val grid = Array(n) { CharArray(m) }

        // 1. Llenamos aleatoriamente
        for (i in 0 until n) {
            for (j in 0 until m) {
                val r = Random.nextDouble()
                grid[i][j] = when {
                    r < probPared -> '#'
                    r < probPared + probTesoro -> 'T'
                    else -> randomDigit() // Dígito 0-9
                }
            }
        }

        // 2. Colocar S y E en posiciones distintas
        var sRow = Random.nextInt(n)
        var sCol = Random.nextInt(m)
        grid[sRow][sCol] = 'S'

        var eRow: Int
        var eCol: Int
        do {
            eRow = Random.nextInt(n)
            eCol = Random.nextInt(m)
        } while (eRow == sRow && eCol == sCol)
        grid[eRow][eCol] = 'E'

        // 3. Garantizamos camino usando una caminata aleatoria
        if (garantizarCamino) {
            abrirCamino(grid, sRow, sCol, eRow, eCol, n, m)
        }

        // 4. Guardamos al archivo
        val archivo = File(directorio, nombreArchivo)
        archivo.bufferedWriter().use { out ->
            // Formato estricto: N=n, M=m P=p
            out.write("N=$n, M=$m, P=$p")
            out.newLine()
            for (fila in grid) {
                out.write(fila)
                out.newLine()
            }
        }
        println("📝 Generado: ${archivo.name} [Solución garantizada: $garantizarCamino]")
    }

    private fun randomDigit(): Char {
        // Probabilidad ponderada simple: Más 0s y 1s, menos 9s
        val r = Random.nextInt(100)
        return when {
            r < 30 -> '0'
            r < 50 -> '1'
            r < 65 -> '2'
            r < 75 -> '3'
            else -> Random.nextInt(4, 10).digitToChar()
        }
    }

    private fun abrirCamino(
        grid: Array<CharArray>,
        r1: Int, c1: Int,
        r2: Int, c2: Int,
        maxR: Int, maxC: Int
    ) {
        var currR = r1
        var currC = c1

        while (currR != r2 || currC != c2) {
            if (currR != r2 && (currC == c2 || Random.nextBoolean())) {
                currR += if (r2 > currR) 1 else -1
            } else {
                currC += if (c2 > currC) 1 else -1
            }

            // Si no es S ni E, se asegura que sea transitable
            if (grid[currR][currC] != 'S' && grid[currR][currC] != 'E') {
                grid[currR][currC] = '1'
            }
        }
    }
}

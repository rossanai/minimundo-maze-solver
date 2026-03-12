package Maze

import java.util.ArrayDeque
import java.util.PriorityQueue
import kotlin.math.abs

data class Estado(
    val fila: Int,
    val col: Int,
    val vida: Int,
    val pasos: Int,      // g(n)
    val heuristica: Int, // h(n)
    val camino: List<Coordenada>,
    val tesorosRecogidos: Set<Coordenada>
) : Comparable<Estado> {
    // A*: pasos + distancia a E = ruta más corta
    fun costoTotal(): Int = pasos + heuristica

    // Ordenamiento para A* (Menor costo total primero).
    // A*: 1: menor costoTotal(), 2: MAYOR VIDA (desempate)
    override fun compareTo(other: Estado): Int {
        val diff = this.costoTotal() - other.costoTotal()
        if (diff != 0) return diff
        return other.vida - this.vida // elige mayor vida
    }
}

class MazeSolver(private val maze: Maze) {

    private val dr = intArrayOf(-1, 1, 0, 0)
    private val dc = intArrayOf(0, 0, -1, 1)


    fun obtenerRutaFactible(): Estado? {
        val start = maze.start
        val end = maze.end

        // BFS clásico
        val queue = ArrayDeque<Estado>()

        val visitado = Array(maze.rows) { BooleanArray(maze.cols) }

        val inicial = Estado(start.fila, start.col, maze.initialHealth, 0, 0, listOf(start), emptySet())

        queue.add(inicial)
        visitado[start.fila][start.col] = true

        while (!queue.isEmpty()) {
            val actual = queue.poll()

            if (actual.fila == end.fila && actual.col == end.col) {
                return actual
            }

            for (i in 0 until 4) {
                val nr = actual.fila + dr[i]
                val nc = actual.col + dc[i]

                if (nr !in 0 until maze.rows || nc !in 0 until maze.cols) continue
                if (maze.esPared(Coordenada(nr, nc))) continue
                if (visitado[nr][nc]) continue // BFS simple: si ya pasé, no vuelvo

                val celda = maze.grid[nr][nc]
                var costo = 0
                var ganancia = 0
                val coord = Coordenada(nr, nc)
                val nuevosTesoros = actual.tesorosRecogidos.toMutableSet()

                when {
                    celda.isDigit() -> costo = celda.digitToInt()
                    celda == 'T' -> {
                        // Lógica simple de tesoros
                        if (!actual.tesorosRecogidos.contains(coord)) {
                            ganancia = 5; nuevosTesoros.add(coord)
                        }
                    }
                }

                val nuevaVida = actual.vida - costo + ganancia

                if (nuevaVida >= 1) {
                    visitado[nr][nc] = true
                    // Heurística en 0 porque al BFS no le importa
                    val nuevoEstado = Estado(nr, nc, nuevaVida, actual.pasos + 1, 0, actual.camino + coord, nuevosTesoros)
                    queue.add(nuevoEstado)
                }
            }
        }
        return null
    }

    // RUTA ÓPTIMA (A*)
    fun obtenerRutaOptima(): Estado? {
        val start = maze.start
        val end = maze.end

        // COLA DE PRIORIDAD
        val openSet = PriorityQueue<Estado>()
        val closedSet = HashSet<String>() // Visitados complejos

        val hStart = manhattan(start.fila, start.col, end.fila, end.col)
        openSet.
        add(Estado(start.fila, start.col, maze.initialHealth, 0, hStart, listOf(start), emptySet()))

        while (openSet.isNotEmpty()) {
            val actual = openSet.poll()

            if (actual.fila == end.fila && actual.col == end.col) return actual

            val id = "${actual.fila},${actual.col}|${actual.tesorosRecogidos.size}"
            if (closedSet.contains(id)) continue
            closedSet.add(id)

            for (i in 0 until 4) {
                val nr = actual.fila + dr[i]
                val nc = actual.col + dc[i]

                if (nr !in 0 until maze.rows || nc !in 0 until maze.cols) continue
                if (maze.esPared(Coordenada(nr, nc))) continue

                val celda = maze.grid[nr][nc]
                var costo = 0
                var ganancia = 0
                val coord = Coordenada(nr, nc)
                val nuevosTesoros = actual.tesorosRecogidos.toMutableSet()

                when {
                    celda.isDigit() -> costo = celda.digitToInt()
                    celda == 'T' -> {
                        if (!actual.tesorosRecogidos.contains(coord)) {
                            ganancia = 5; nuevosTesoros.add(coord)
                        }
                    }
                }

                val nuevaVida = actual.vida - costo + ganancia
                if (nuevaVida >= 1) {
                    val g = actual.pasos + 1
                    val h = manhattan(nr, nc, maze.end.fila, maze.end.col)
                    openSet.add(Estado(nr, nc, nuevaVida, g, h, actual.camino + coord, nuevosTesoros))
                }
            }
        }
        return null
    }
    // Distancia Manhattan: cuántos pasos faltan hasta E
    private fun manhattan(r1: Int, c1: Int, r2: Int, c2: Int) = abs(r1 - r2) + abs(c1 - c2)
}
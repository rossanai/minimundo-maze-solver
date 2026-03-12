package Maze
import java.io.File

fun main() {
    println("MiniMundo Maze")

    val path = "${System.getProperty("user.dir")}/src/txt"
    val archivos = obtenerTxtEnDirectorio(path)

    if (archivos.isEmpty()) { println("Carpeta vacía."); return }

    archivos.forEach { archivo ->
        println("\n" + "=".repeat(60))
        println("PROCESANDO: ${archivo.name}")

        try {
            val maze = Maze(archivo.absolutePath)
            maze.imprimir()
            val solver = MazeSolver(maze)

            // 1. RUTA FACTIBLE (BFS)
            println("\n🔎 1. RUTA FACTIBLE:")
            val rutaFactible = solver.obtenerRutaFactible()

            if (rutaFactible != null) {
                println("   ✅ ENCONTRADA")
                println("      • Pasos Totales: ${rutaFactible.pasos}")
                println("      • Vida Final:    ${rutaFactible.vida}")

                println("\n      COORDENADAS DE PASOS (S -> E):")
                // Imprimimos los pasos línea por línea
                rutaFactible.camino.forEach { coord ->
                    val x = coord.col
                    val y = maze.rows - 1 - coord.fila
                    println("      ($x,$y)")
                }

            } else {
                println("   ❌ NO ENCONTRADA")
            }

            println("-".repeat(40))

            // 2. RUTA ÓPTIMA (A*)
            println("\n 2. RUTA ÓPTIMA (Mínimos pasos):")
            val rutaOptima = solver.obtenerRutaOptima()

            if (rutaOptima != null) {
                println("   🏆 ENCONTRADA")
                println("      • Pasos Totales:   ${rutaOptima.pasos}")
                println("      • Vida Final:      ${rutaOptima.vida}")
                println("      • Tesoros Usados:  ${rutaOptima.tesorosRecogidos.size}")

                println("\n      COORDENADAS DE PASOS (S -> E):")
                rutaOptima.camino.forEach { coord ->
                    val x = coord.col
                    val y = maze.rows - 1 - coord.fila
                    println("      ($x,$y)")
                }
            } else {
                println("   ❌ IMPOSIBLE")
            }

        } catch (e: Exception) {
            println("☠️ ERROR: ${e.message}")
        }
    }
}
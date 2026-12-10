package nl.jackploeg.aoc._2026.calendar.day09

import com.microsoft.z3.BoolExpr
import com.microsoft.z3.Context
import com.microsoft.z3.Status
import nl.jackploeg.aoc._2026.calendar.day09.Day09.Shape
import nl.jackploeg.aoc._2026.calendar.day09.Day09.Trace
import nl.jackploeg.aoc.grid.Direction

internal class TraceCircuitSolver {
    fun solve(traces: Array<Array<Trace>>) {
        val width = traces[0].size
        val cells = traces.flatMap { it.asList() }
        val traceIds = cells.indices.filter { cells[it].shape != Shape.OBSTRUCTION }
        require(traceIds.isNotEmpty()) { "The board must contain at least one trace" }

        Context().use { context ->
            val solver = context.mkSolver()
            val connections = mutableListOf<Connection>()
            val incident = Array(cells.size) { mutableListOf<Connection>() }

            fun connect(from: Int, to: Int, direction: Direction) {
                if (cells[to].shape == Shape.OBSTRUCTION) return
                val connection = Connection(from, to, direction, context.mkBoolConst("connection_${from}_$to"))
                connections.add(connection)
                incident[from].add(connection)
                incident[to].add(connection)
            }

            traceIds.forEach { id ->
                val trace = cells[id]
                if (trace.x + 1 < width) connect(id, id + 1, Direction.EAST)
                if (trace.y + 1 < traces.size) connect(id, id + width, Direction.SOUTH)
            }

            traceIds.forEach { id ->
                val neighbors = incident[id]
                solver.add(context.mkPBEq(IntArray(neighbors.size) { 1 }, neighbors.map { it.variable }.toTypedArray(), 2))

                val shape = cells[id].shape
                if (shape != Shape.DAMAGED) {
                    neighbors.forEach { connection ->
                        solver.add(
                            if (shape.connectsTo(connection.directionFrom(id))) connection.variable
                            else context.mkNot(connection.variable)
                        )
                    }
                }
            }

            while (true) {
                when (solver.check()) {
                    Status.SATISFIABLE -> Unit
                    Status.UNSATISFIABLE -> error("No single closed circuit satisfies all traces")
                    else -> error("Z3 could not solve the circuit: ${solver.reasonUnknown}")
                }

                val model = solver.model
                val selected = Array(cells.size) { mutableListOf<Connection>() }
                connections.forEach { connection ->
                    if (model.eval(connection.variable, true).isTrue) {
                        selected[connection.from].add(connection)
                        selected[connection.to].add(connection)
                    }
                }

                val cycleByCell = findCycles(traceIds, selected)
                val cycleCount = cycleByCell.max() + 1
                if (cycleCount == 1) {
                    traceIds.forEach { id ->
                        val trace = cells[id]
                        val directions = selected[id].map { it.directionFrom(id) }.toSet()
                        traces[trace.y][trace.x] = trace.copy(shape = Shape.fromConnections(directions))
                    }
                    return
                }

                // Every separate cycle must connect to the rest of the board in the next solution.
                val exits = Array(cycleCount) { mutableListOf<BoolExpr>() }
                connections.forEach { connection ->
                    val fromCycle = cycleByCell[connection.from]
                    val toCycle = cycleByCell[connection.to]
                    if (fromCycle != toCycle) {
                        exits[fromCycle].add(connection.variable)
                        exits[toCycle].add(connection.variable)
                    }
                }
                exits.forEach { solver.add(context.mkOr(*it.toTypedArray())) }
            }
        }
    }

    private fun findCycles(traceIds: List<Int>, selected: Array<MutableList<Connection>>): IntArray {
        val cycleByCell = IntArray(selected.size) { -1 }
        var cycle = 0
        traceIds.forEach { start ->
            if (cycleByCell[start] != -1) return@forEach
            var previous = -1
            var current = start
            do {
                cycleByCell[current] = cycle
                val next = selected[current].first { it.other(current) != previous }.other(current)
                previous = current
                current = next
            } while (current != start)
            cycle++
        }
        return cycleByCell
    }

    private data class Connection(val from: Int, val to: Int, val direction: Direction, val variable: BoolExpr) {
        fun other(id: Int): Int = if (id == from) to else from

        fun directionFrom(id: Int): Direction = if (id == from) direction else direction.reverse()
    }
}

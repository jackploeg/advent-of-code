package nl.jackploeg.aoc._2026.calendar.day09

import nl.jackploeg.aoc._2026.calendar.day09.Day09.Shape
import nl.jackploeg.aoc._2026.calendar.day09.Day09.Trace
import nl.jackploeg.aoc.grid.Direction
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

internal class TraceCircuitSolverTest {
    @Test
    fun fillsDamagedTracesWithOneLoop() {
        val traces = board("....", "....", "....", "....")

        TraceCircuitSolver().solve(traces)

        assertSingleLoop(traces)
    }

    @Test
    fun preservesKnownShapesAndObstructions() {
        val traces = board("F..7", ".##.", "L..J")
        val original = traces.map { row -> row.map { it.shape } }

        TraceCircuitSolver().solve(traces)

        traces.forEachIndexed { y, row ->
            row.forEachIndexed { x, trace ->
                if (original[y][x] != Shape.DAMAGED) assertEquals(original[y][x], trace.shape)
            }
        }
        assertSingleLoop(traces)
    }

    @Test
    fun rejectsTwoSeparateFixedLoops() {
        val traces = board("F7F7", "LJLJ")

        assertThrows(IllegalStateException::class.java) { TraceCircuitSolver().solve(traces) }
    }

    @Test
    fun rejectsMismatchingKnownShapes() {
        val traces = board("F7", "LL")

        assertThrows(IllegalStateException::class.java) { TraceCircuitSolver().solve(traces) }
    }

    private fun board(vararg lines: String): Array<Array<Trace>> =
        Array(lines.size) { y ->
            Array(lines[y].length) { x -> Trace.fromChar(lines[y][x], x, y, lines[y].length, lines.size) }
        }

    private fun assertSingleLoop(traces: Array<Array<Trace>>) {
        val start = 0 to 0
        val visited = mutableSetOf<Pair<Int, Int>>()
        var previous: Pair<Int, Int>? = null
        var current = start
        do {
            assertTrue(visited.add(current), "A trace was visited twice before returning to the start")
            val (y, x) = current
            val trace = traces[y][x]
            assertNotEquals(Shape.DAMAGED, trace.shape)
            val neighbors = Direction.entries.filter { trace.shape.connectsTo(it) }.map { direction ->
                val coordinates = when (direction) {
                    Direction.NORTH -> y - 1 to x
                    Direction.SOUTH -> y + 1 to x
                    Direction.WEST -> y to x - 1
                    Direction.EAST -> y to x + 1
                }
                val neighbor = traces.getOrNull(coordinates.first)?.getOrNull(coordinates.second)
                assertTrue(neighbor != null && neighbor.shape.connectsTo(direction.reverse()), "Connections must be mutual")
                coordinates
            }
            assertEquals(2, neighbors.size)
            val next = neighbors.first { it != previous }
            previous = current
            current = next
        } while (current != start)
        assertEquals(traces.sumOf { row -> row.count { it.shape != Shape.OBSTRUCTION } }, visited.size)
    }
}

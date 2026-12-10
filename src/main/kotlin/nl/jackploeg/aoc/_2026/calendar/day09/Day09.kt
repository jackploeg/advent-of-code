package nl.jackploeg.aoc._2026.calendar.day09

import javax.inject.Inject
import nl.jackploeg.aoc.generators.InputGenerator.InputGeneratorFactory
import nl.jackploeg.aoc.grid.Direction

class Day09 @Inject constructor(
    private val generatorFactory: InputGeneratorFactory,
) {
    fun partOne(filename: String): Long = generatorFactory.forFile(filename).read() { input ->
        val traces = buildTraces(input)

        traces.forEach { line ->
            line.forEach{ trace -> print(trace.shape.symbol)}
            println()
        }
        traces.sumOf { line -> line.sumOf { trace -> trace.cost() } }
    }

    fun partTwo(filename: String): Long = generatorFactory.forFile(filename).read() { input ->
        val traces = buildTraces(input)
        TraceCircuitSolver().solve(traces)
        traces.forEach { line ->
            line.forEach{ trace -> print(trace.shape.symbol)}
            println()
        }
        traces.sumOf { line -> line.sumOf { trace -> trace.cost() } }
    }

    private fun buildTraces(input: Sequence<String>): Array<Array<Trace>> {
        val lines = input.toList()

        val height = lines.size
        val width = lines[0].length

        val traces: Array<Array<Trace>> = Array(height) { y ->
            Array(width) { x ->
                Trace.fromChar(lines[y][x], x, y, width, height)
            }
        }

        fun shapeAt(coordinates: Pair<Int, Int>?): Shape? =
            coordinates?.let { (y, x) -> traces[y][x].shape }

        val damagedTraces = traces.flatMap { row ->
            row.filter { it.shape == Shape.DAMAGED }
        }.toMutableList()

        var resolvedInPass: Boolean
        do {
            resolvedInPass = damagedTraces.removeAll { trace ->
                val resolvedShape = Shape.fromNeighbors(
                    top = shapeAt(trace.topCoordinates()),
                    bottom = shapeAt(trace.bottomCoordinates()),
                    left = shapeAt(trace.leftCoordinates()),
                    right = shapeAt(trace.rightCoordinates()),
                ) ?: return@removeAll false

                traces[trace.y][trace.x] = trace.copy(shape = resolvedShape)
                true
            }
        } while (resolvedInPass)

        return traces
    }

    enum class Shape(val symbol: Char, val cost: Int, private vararg val connections: Direction) {
        DAMAGED('.', 0), OBSTRUCTION('#', 0),
        VERTICAL('|', 2, Direction.NORTH, Direction.SOUTH),
        HORIZONTAL('-', 3, Direction.WEST, Direction.EAST),
        TOPLEFT('F', 5, Direction.SOUTH, Direction.EAST),
        TOPRIGHT('7', 7, Direction.SOUTH, Direction.WEST),
        BOTTOMLEFT('L', 11, Direction.NORTH, Direction.EAST),
        BOTTOMRIGHT('J', 13, Direction.NORTH, Direction.WEST);

        internal fun connectsTo(direction: Direction): Boolean = direction in connections

        private fun matches(neighbor: Shape?, direction: Direction): Boolean =
            when (neighbor) {
                DAMAGED -> true
                null, OBSTRUCTION -> !connectsTo(direction)
                else -> connectsTo(direction) == neighbor.connectsTo(direction.reverse())
            }

        companion object {
            private val traceShapes = entries.filter { it.connections.isNotEmpty() }

            fun fromChar(char: Char): Shape =
                entries.firstOrNull { it.symbol == char }
                    ?: throw IllegalArgumentException("Unknown shape symbol: $char")

            internal fun fromConnections(directions: Set<Direction>): Shape =
                traceShapes.single { candidate ->
                    candidate.connections.size == directions.size &&
                        candidate.connections.all { it in directions }
                }

            fun fromNeighbors(top: Shape?, bottom: Shape?, left: Shape?, right: Shape?): Shape? =
                traceShapes.singleOrNull { candidate ->
                    candidate.matches(top, Direction.NORTH) &&
                        candidate.matches(bottom, Direction.SOUTH) &&
                        candidate.matches(left, Direction.WEST) &&
                        candidate.matches(right, Direction.EAST)
                }
        }
    }

    class Trace(
        val shape: Shape,
        val x: Int,
        val y: Int,
        private val width: Int,
        private val height: Int,
    ) {
        fun topCoordinates(): Pair<Int, Int>? = if (y > 0) (y - 1) to x else null
        fun bottomCoordinates(): Pair<Int, Int>? = if (y < height - 1) (y + 1) to x else null
        fun leftCoordinates(): Pair<Int, Int>? = if (x > 0) y to (x - 1) else null
        fun rightCoordinates(): Pair<Int, Int>? = if (x < width - 1) y to (x + 1) else null

        fun cost(): Long =
            shape.cost.toLong() * ( 1 + y + (x * 1000))

        fun copy(shape: Shape = this.shape, x: Int = this.x, y: Int = this.y): Trace =
            Trace(shape, x, y, width, height)

        companion object {
            fun fromChar(c: Char, x: Int, y: Int, width: Int, height: Int): Trace {
                val shape = Shape.fromChar(c)
                return Trace(shape, x, y, width, height)
            }
        }
    }
}

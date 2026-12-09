package nl.jackploeg.aoc._2026.calendar.day06

import javax.inject.Inject
import kotlin.Int
import nl.jackploeg.aoc.generators.InputGenerator.InputGeneratorFactory
import kotlin.math.sqrt

class Day06 @Inject constructor(
    private val generatorFactory: InputGeneratorFactory,
) {
    fun partOne(filename: String): Int = buildGrid(filename).let { grid ->
        grid[grid.size / 2][grid.size / 2]
    }

    fun partTwo(filename: String, positionsFilename: String): String {
        val rows = buildGrid(filename)
        val instructions = generatorFactory.forFile(positionsFilename).read { it.toList() }
        val referencePoints = (1..3).map { light ->
            val (x, y) = instructions[light - 1].split(',').map(String::toInt)
            positionOf(rows, light) to Position(x, y)
        }
        val transformation = findTransformation(referencePoints)
        val result = transformation.apply(positionOf(rows, instructions[3].toInt()))
        return "${result.x},${result.y}"
    }

    private data class Position(val x: Int, val y: Int) {
        operator fun plus(other: Position) = Position(x + other.x, y + other.y)
        operator fun minus(other: Position) = Position(x - other.x, y - other.y)
    }

    private data class Orientation(val swapAxes: Boolean, val xSign: Int, val ySign: Int) {
        fun apply(position: Position): Position = if (swapAxes) {
            Position(position.y * xSign, position.x * ySign)
        } else {
            Position(position.x * xSign, position.y * ySign)
        }
    }

    private data class Transformation(val orientation: Orientation, val offset: Position) {
        fun apply(position: Position): Position = orientation.apply(position) + offset
    }

    private fun findTransformation(referencePoints: List<Pair<Position, Position>>): Transformation {
        val (firstGridPosition, firstKnownPosition) = referencePoints.first()
        for (swapAxes in listOf(false, true)) {
            for (xSign in listOf(-1, 1)) {
                for (ySign in listOf(-1, 1)) {
                    val orientation = Orientation(swapAxes, xSign, ySign)
                    val offset = firstKnownPosition - orientation.apply(firstGridPosition)
                    val transformation = Transformation(orientation, offset)
                    if (referencePoints.all { (gridPosition, knownPosition) ->
                            transformation.apply(gridPosition) == knownPosition
                        }) {
                        return transformation
                    }
                }
            }
        }
        error("The reference positions do not describe a rotation or reflection of the grid")
    }

    private fun positionOf(rows: List<List<Int>>, light: Int): Position {
        val row = rows.indexOfFirst { light in it }
        require(row >= 0) { "Light $light is not in the grid" }
        return Position(rows[row].indexOf(light), row)
    }

    private fun buildGrid(filename: String): List<List<Int>> = generatorFactory.forFile(filename).readAs(::day06) { input ->
        val lights = mutableMapOf<Int, MutableSet<Int>>()
        input.forEach { (light, connections) ->
            val neighbors = lights.getOrPut(light) { mutableSetOf() }
            connections.forEach { connection ->
                neighbors.add(connection)
                lights.getOrPut(connection) { mutableSetOf() }.add(light)
            }
        }

        val sideLength = sqrt(lights.size.toDouble()).toInt()
        require(sideLength * sideLength == lights.size) { "The lights do not form a square grid" }

        val visited = mutableSetOf<Int>()
        val firstCorner = lights.entries.first { it.value.size == 2 }.key
        val firstRow = mutableListOf(firstCorner)
        visited.add(firstCorner)
        repeat(sideLength - 1) {
            val next = lights.getValue(firstRow.last()).first { neighbor ->
                neighbor !in visited && lights.getValue(neighbor).size < 4
            }
            firstRow.add(next)
            visited.add(next)
        }

        val rows = mutableListOf(firstRow)
        repeat(sideLength - 1) {
            val above = rows.last()
            val row = mutableListOf<Int>()
            for (column in 0 until sideLength) {
                val left = row.lastOrNull()
                val next = lights.getValue(above[column]).single { neighbor ->
                    neighbor !in visited && (left == null || neighbor in lights.getValue(left))
                }
                row.add(next)
                visited.add(next)
            }
            rows.add(row)
        }

        rows
    }

    private fun day06(line: String): Pair<Int, List<Int>> {
        val (light, connections) = line.split('-')
        return Pair(light.toInt(), connections.split(',').map { it.toInt() })
    }
}

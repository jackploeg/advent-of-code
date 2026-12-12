package nl.jackploeg.aoc._2026.calendar.day12

import java.util.ArrayDeque
import java.util.PriorityQueue
import javax.inject.Inject
import nl.jackploeg.aoc.generators.InputGenerator.InputGeneratorFactory

class Day12 @Inject constructor(
    private val generatorFactory: InputGeneratorFactory,
) {
    fun partOne(filename: String): Long = shortestPath(filename, 8)

    internal fun shortestPath(filename: String, expansions: Int): Long {
        require(expansions >= 0)
        val rooms = generatorFactory.forFile(filename).read { parseRooms(it.toList()) }
        var distances = rooms.mapValues { (_, room) -> mundaneDistances(room.mundane) }
        repeat(expansions + 1) {
            distances = rooms.mapValues { (_, room) -> expandedDistances(room.recursive, distances) }
        }
        return distances.getValue('T')[LEFT][RIGHT].also { require(it != INFINITY) { "No path through room T" } }
    }

    fun partTwo(filename: String): Int = -1

    private data class Room(val recursive: List<String>, val mundane: List<String>)
    private data class Edge(val destination: Int, val distance: Long)
    private data class Visit(val node: Int, val distance: Long)

    private fun parseRooms(lines: List<String>): Map<Char, Room> {
        val rooms = mutableMapOf<Char, Room>()
        var index = 0
        while (index < lines.size) {
            if (lines[index].isBlank()) {
                index++
                continue
            }
            val header = Regex("Room \"(.)\":").matchEntire(lines[index])
                ?: error("Invalid room header: ${lines[index]}")
            val name = header.groupValues[1].single()
            index++
            while (index < lines.size && lines[index].isBlank()) index++
            val recursive = mutableListOf<String>()
            while (index < lines.size && lines[index].isNotBlank()) recursive.add(lines[index++])
            while (index < lines.size && lines[index].isBlank()) index++
            val mundane = mutableListOf<String>()
            while (index < lines.size && lines[index].isNotBlank()) mundane.add(lines[index++])
            require(recursive.isNotEmpty() && recursive.all { it.length == recursive.size })
            require(mundane.size == recursive.size && mundane.all { it.length == mundane.size })
            require(rooms.put(name, Room(recursive, mundane)) == null) { "Duplicate room $name" }
        }
        require('T' in rooms)
        require(rooms.values.all { room -> room.recursive.all { row -> row.all { it in rooms } } })
        return rooms
    }

    private fun mundaneDistances(grid: List<String>): Array<LongArray> {
        val size = grid.size
        val middle = size / 2
        val doors = intArrayOf(middle * size, middle * size + size - 1, middle, (size - 1) * size + middle)
        val result = emptyDistances()
        for (side in 0..3) {
            require(grid[doors[side] / size][doors[side] % size] == '.')
            val steps = IntArray(size * size) { -1 }
            val queue = ArrayDeque<Int>()
            steps[doors[side]] = 0
            queue.add(doors[side])
            while (queue.isNotEmpty()) {
                val position = queue.removeFirst()
                val row = position / size
                val column = position % size
                for ((nextRow, nextColumn) in arrayOf(
                    row - 1 to column, row + 1 to column, row to column - 1, row to column + 1,
                )) {
                    if (nextRow !in grid.indices || nextColumn !in grid.indices || grid[nextRow][nextColumn] != '.') continue
                    val next = nextRow * size + nextColumn
                    if (steps[next] != -1) continue
                    steps[next] = steps[position] + 1
                    queue.add(next)
                }
            }
            for (other in 0..3) if (steps[doors[other]] >= 0) result[side][other] = steps[doors[other]].toLong()
        }
        return result
    }

    private fun expandedDistances(
        template: List<String>,
        childDistances: Map<Char, Array<LongArray>>,
    ): Array<LongArray> {
        val size = template.size
        val graph = Array(size * size * 4) { mutableListOf<Edge>() }
        fun node(row: Int, column: Int, side: Int) = (row * size + column) * 4 + side
        fun connect(first: Int, second: Int, distance: Long) {
            graph[first].add(Edge(second, distance))
            graph[second].add(Edge(first, distance))
        }
        for (row in 0 until size) for (column in 0 until size) {
            val child = childDistances.getValue(template[row][column])
            for (first in 0..3) for (second in first + 1..3) {
                if (child[first][second] != INFINITY) {
                    connect(node(row, column, first), node(row, column, second), child[first][second])
                }
            }
            if (column + 1 < size) connect(node(row, column, RIGHT), node(row, column + 1, LEFT), 1)
            if (row + 1 < size) connect(node(row, column, DOWN), node(row + 1, column, UP), 1)
        }

        val middle = size / 2
        val outerDoors = intArrayOf(
            node(middle, 0, LEFT), node(middle, size - 1, RIGHT),
            node(0, middle, UP), node(size - 1, middle, DOWN),
        )
        val components = IntArray(graph.size) { -1 }
        for (start in graph.indices) {
            if (components[start] != -1) continue
            val queue = ArrayDeque<Int>()
            components[start] = start
            queue.add(start)
            while (queue.isNotEmpty()) {
                for (edge in graph[queue.removeFirst()]) {
                    if (components[edge.destination] == -1) {
                        components[edge.destination] = start
                        queue.add(edge.destination)
                    }
                }
            }
        }
        val boundaryComponents = mutableMapOf<Int, MutableList<Int>>()
        for (position in 0 until size) {
            for (boundary in intArrayOf(
                node(position, 0, LEFT), node(position, size - 1, RIGHT),
                node(0, position, UP), node(size - 1, position, DOWN),
            )) {
                boundaryComponents.getOrPut(components[boundary]) { mutableListOf() }.add(boundary)
            }
        }
        require(boundaryComponents.values.all { doors -> doors.size == 1 || doors.all { it in outerDoors } }) {
            "A non-central boundary opening connects to another boundary opening"
        }
        val result = emptyDistances()
        for (side in 0..3) {
            val steps = LongArray(graph.size) { INFINITY }
            val queue = PriorityQueue(compareBy<Visit> { it.distance })
            steps[outerDoors[side]] = 0
            queue.add(Visit(outerDoors[side], 0))
            while (queue.isNotEmpty()) {
                val (current, distance) = queue.remove()
                if (distance != steps[current]) continue
                for (edge in graph[current]) {
                    val nextDistance = distance + edge.distance
                    if (nextDistance < steps[edge.destination]) {
                        steps[edge.destination] = nextDistance
                        queue.add(Visit(edge.destination, nextDistance))
                    }
                }
            }
            for (other in 0..3) result[side][other] = steps[outerDoors[other]]
        }
        return result
    }

    private fun emptyDistances() = Array(4) { first -> LongArray(4) { second -> if (first == second) 0 else INFINITY } }

    private companion object {
        const val LEFT = 0
        const val RIGHT = 1
        const val UP = 2
        const val DOWN = 3
        const val INFINITY = Long.MAX_VALUE
    }
}

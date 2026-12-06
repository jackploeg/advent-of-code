package nl.jackploeg.aoc._2026.calendar.day06

import javax.inject.Inject
import kotlin.Int
import nl.jackploeg.aoc.generators.InputGenerator.InputGeneratorFactory

class Day06 @Inject constructor(
    private val generatorFactory: InputGeneratorFactory,
) {
    fun partOne(filename: String): Int = generatorFactory.forFile(filename).readAs(::day06) { input ->
        val lights = mutableMapOf<Int, MutableSet<Int>>()
        input.forEach { lights[it.first] = it.second.toMutableSet() }
        lights.values.flatMap { it }.filter { lights[it] == null }.forEach { light -> lights[light] = mutableSetOf() }
        lights.forEach { light ->
            light.value.forEach { connection ->
                lights[connection]?.add(light.key)
            }
        }

        val corners = lights.filter { it.value.size == 2 }.toList()
        val borders = lights.filter { it.value.size == 3 }.toList()
        val enclosed = lights.filter { it.value.size == 4 }.toList()

        val bordersize = Math.sqrt(enclosed.size.toDouble()).toInt()

        val rows = mutableListOf<MutableList<Int>>()

        val row0 = mutableListOf<Int>()
        var current = corners.first().first
        row0.add(current)
        repeat(bordersize) {
            val next = borders.first { it.second.contains(current)&& !row0.contains(it.first) }
            row0.add(next.first)
            current = next.first
        }
        row0.add(corners.first { it.second.contains(current) && it.first != row0[0] }.first)

        rows.add(row0.toMutableList())

        val centerRowIndex = (bordersize / 2) + 1

        for (i in 1..centerRowIndex) {
            val row = mutableListOf<Int>()
            row.add(borders.filter { it.second.contains(rows[i - 1][0]) && !rows.flatMap { it }.contains(it.first) }
                .first().first)
            for (j in 1..centerRowIndex) {
                row.add(enclosed.filter {
                    it.second.contains(rows[i - 1][j]) && it.second.contains(row.last()) && !rows.flatMap { it }.contains(it.first)
                }.first().first)
            }
            rows.add(row)
        }

        rows.last().last()
    }

    fun partTwo(filename: String): String = generatorFactory.forFile(filename).readAs(::day06) { input ->
        val lights = mutableMapOf<Int, MutableSet<Int>>()
        input.forEach { lights[it.first] = it.second.toMutableSet() }
        lights.values.flatMap { it }.filter { lights[it] == null }.forEach { light -> lights[light] = mutableSetOf() }
        lights.forEach { light ->
            light.value.forEach { connection ->
                lights[connection]?.add(light.key)
            }
        }

        val corners = lights.filter { it.value.size == 2 }.toList()
        val borders = lights.filter { it.value.size == 3 }.toList()
        val enclosed = lights.filter { it.value.size == 4 }.toList()

        val bordersize = Math.sqrt(enclosed.size.toDouble()).toInt()

        val rows = mutableListOf<MutableList<Int>>()

        val row0 = mutableListOf<Int>()
        var current = corners.first().first
        row0.add(current)
        repeat(bordersize) {
            val next = borders.first { it.second.contains(current) && !row0.contains(it.first) }
            row0.add(next.first)
            current = next.first
        }
        row0.add(corners.first { it.second.contains(current) && it.first != row0[0] }.first)

        rows.add(row0.toMutableList())

        for (i in 1..bordersize) {
            val row = mutableListOf<Int>()
            row.add(borders.filter { it.second.contains(rows[i - 1][0]) && !rows.flatMap { it }.contains(it.first) }
                .first().first)
            for (j in 1..bordersize) {
                row.add(enclosed.filter {
                    it.second.contains(rows[i - 1][j]) && it.second.contains(row.last()) && !rows.flatMap { it }
                        .contains(it.first)
                }.first().first)
            }
            row.add(borders.filter { it.second.contains(rows[i - 1][bordersize + 1]) && it.second.contains(row.last()) && !row.contains(it.first) && !rows.flatMap { it }
                .contains(it.first) }
                .first().first)
            rows.add(row)
        }

        val rowLast = mutableListOf<Int>()
        rowLast.add(corners.filter { it.second.contains(rows[bordersize][0]) && !rows.flatMap { it }.contains(it.first) }
            .first().first)
        for (j in 1..bordersize) {
            rowLast.add(borders.filter {
                it.second.contains(rows[bordersize][j]) && it.second.contains(rowLast.last()) && !rows.flatMap { it }
                    .contains(it.first)
            }.first().first)
        }
        rowLast.add(corners.filter { it.second.contains(rows[bordersize][bordersize+1]) && !rows.flatMap { it }.contains(it.first) }
            .first().first)
        rows.add(rowLast)

        rows.forEach { println(it) }


        ""
    }


    private fun day06(line: String): Pair<Int, List<Int>> {
        val (light, connections) = line.split('-')
        return Pair(light.toInt(), connections.split(',').map { it.toInt() })
    }
}

package nl.jackploeg.aoc._2026.calendar.day02

import javax.inject.Inject
import kotlin.Int
import nl.jackploeg.aoc.generators.InputGenerator.InputGeneratorFactory

class Day02 @Inject constructor(
    private val generatorFactory: InputGeneratorFactory,
) {
    fun partOne(filename: String): Int =
        generatorFactory.forFile(filename).readOne { line ->
            val input = day02(line)
            measureDistance(input)
        }

    fun partTwo(filename: String): Int =
        generatorFactory.forFile(filename).readOne { line ->
            val input = day02(line)
            val sorted = input.sortedBy { value -> if (value == 1) 0 else 7 - value }
            measureDistance(sorted)
        }

    private fun day02(line: String): List<Int> = line.map { it.toPosition() }.toList()

    fun Char.toPosition(): Int = when (this) {
        'r' -> 1
        'o' -> 2
        'y' -> 3
        'g' -> 4
        'b' -> 5
        'v' -> 6
        else -> 0
    }

    private fun measureDistance(input: List<Int>): Int {
        var pos = 1
        var distance = 0
        input.forEach { next ->
            distance += when {
                pos == next -> 6
                pos < next -> next - pos
                else -> 6 - pos + next
            }
            pos = next
        }
        return distance
    }

}

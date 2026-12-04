package nl.jackploeg.aoc._2026.calendar.day04

import javax.inject.Inject
import kotlin.Int
import nl.jackploeg.aoc.generators.InputGenerator.InputGeneratorFactory

class Day04 @Inject constructor(
    private val generatorFactory: InputGeneratorFactory,
) {
    fun partOne(filename: String): Int =
        generatorFactory.forFile(filename).read() { input ->
            input.sumOf { line -> determineInstructions(line) }
        }

    fun partTwo(filename: String): Int {
        return generatorFactory.forFile(filename).read() { input ->
            val totalCode = input.joinToString("")
            length@ for (length in 1..totalCode.length) {
                val solution = MutableList(length) { '?' }
                totalCode.forEachIndexed { i, char ->
                    val index = i % length
                    if (solution[index] == '?') {
                        solution[index] = char
                    }
                    else if (solution[index] != char && char != '?') {
                        continue@length
                    }
                }
                return@read length
            }
            0
        }
    }

    private fun determineInstructions(line: String): Int {
        val instruction = instructionCombinations(line.length).firstOrNull { combo ->
            val repetitions = (line.length + combo.length - 1) / combo.length
            val result = combo.repeat(repetitions).take(line.length)
            line.matches(result)
        }
        return instruction?.length ?: 0
    }

    private fun String.matches(other: String): Boolean {
        if (this.length != other.length) return false
        for (i in 0 until this.length) {
            if (this[i] != '?' && this[i] != other[i]) return false
        }
        return true
    }

    private fun instructionCombinations(maxLength: Int): Sequence<String> {
        require(maxLength >= 0)

        return sequence {
            var combinations = sequenceOf("")
            repeat(maxLength) {
                combinations = combinations.flatMap { prefix ->
                    CHARS.asSequence().map { char -> prefix + char }
                }
                yieldAll(combinations)
            }
        }
    }

    companion object {
        private const val CHARS = "roygbv"
    }
}

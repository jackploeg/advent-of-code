package nl.jackploeg.aoc._2026.calendar.day11

import nl.jackploeg.aoc._2026.calendar.day05.operation
import javax.inject.Inject
import kotlin.Int
import nl.jackploeg.aoc.generators.InputGenerator.InputGeneratorFactory
import nl.jackploeg.aoc.utilities.readStringFile
import kotlin.text.toLong

class Day11 @Inject constructor(
    private val generatorFactory: InputGeneratorFactory,
) {
    fun partOne(filename: String): Long {
        val instructions = readStringFile(filename).map(::day11).toList()
        var acc = 2026L
        instructions.forEach { instruction -> acc = instruction.evaluate(acc) }
        return acc
    }

    fun partTwo(filename: String): Long {
        val instructions = readStringFile(filename).map(::day11).toList()
        val origins = instructions.asReversed().fold(listOf(2026L..2026L)) { possibleOutputs, instruction ->
            mergeRanges(possibleOutputs.flatMap(instruction::evalReverse))
        }
        return origins.sumOf { it.last - it.first + 1 }
    }

    private fun mergeRanges(ranges: List<LongRange>): List<LongRange> {
        val merged = mutableListOf<LongRange>()
        for (range in ranges.sortedBy { it.first }) {
            val last = merged.lastOrNull()
            if (last != null && (last.last == Long.MAX_VALUE || range.first <= last.last + 1)) {
                merged[merged.lastIndex] = last.first..maxOf(last.last, range.last)
            } else {
                merged.add(range)
            }
        }
        return merged
    }

    enum class Operation { ADD, SUBTRACT }
    enum class Comparison { SMALLER, LARGER }
    data class Condition(val comparison: Comparison, val value: Long)

    data class Instruction(val operation: Operation, val operand: Long, val condition: Condition? = null) {
        fun evaluate(accumulator: Long): Long {
            condition?.let {
                if (it.comparison == Comparison.SMALLER && it.value <= accumulator) {
                    return accumulator
                } else if (it.comparison == Comparison.LARGER && it.value >= accumulator) {
                    return accumulator
                }
            }
            return when (operation) {
                Operation.ADD -> operand + accumulator
                Operation.SUBTRACT -> operand - accumulator
            }
        }

        fun evalReverse(accumulator: Long): List<Long> =
            evalReverse(accumulator..accumulator).map { it.first }.distinct()

        fun evalReverse(outputs: LongRange): List<LongRange> {
            val changed = when (operation) {
                Operation.ADD -> (outputs.first - operand)..(outputs.last - operand)
                Operation.SUBTRACT -> (operand - outputs.last)..(operand - outputs.first)
            }
            val guard = condition ?: return listOf(changed)

            return when (guard.comparison) {
                Comparison.SMALLER -> listOfNotNull(
                    changed.clipped(Long.MIN_VALUE, guard.value - 1),
                    outputs.clipped(guard.value, Long.MAX_VALUE),
                )
                Comparison.LARGER -> listOfNotNull(
                    changed.clipped(guard.value + 1, Long.MAX_VALUE),
                    outputs.clipped(Long.MIN_VALUE, guard.value),
                )
            }
        }

        private fun LongRange.clipped(minimum: Long, maximum: Long): LongRange? {
            val start = maxOf(first, minimum)
            val end = minOf(last, maximum)
            return if (start <= end) start..end else null
        }
    }

    private fun day11(line: String): Instruction {
        val parts = line.substringAfter("=").split(" if ", limit = 2)
        val operation = parts[0].trim()
        val condition: String? = parts.getOrNull(1)?.trim()
        val (op1, sign, op2) = operation.split(" ")

        val cond = if (condition != null) {
            val (operand1, comp, operand2) = condition.split(" ")
            when {
                comp == "<" -> Condition(Comparison.SMALLER, operand2.toLong())
                else -> Condition(Comparison.LARGER, operand2.toLong())
            }
        } else null
        return when {
            sign == "+" -> Instruction(Operation.ADD, op2.toLong(), cond)
            else -> Instruction(Operation.SUBTRACT, op1.toLong(), cond)
        }
    }
}

package nl.jackploeg.aoc._2026.calendar.day05

import javax.inject.Inject
import kotlin.Int
import nl.jackploeg.aoc.generators.InputGenerator.InputGeneratorFactory

class Day05 @Inject constructor(
    private val generatorFactory: InputGeneratorFactory,
) {
    fun partOne(filename: String): Int = generatorFactory.forFile(filename).readOne { input ->
        val buttons = input.split(" ").map { toButton(it) }.filterNotNull()
        val buttonCombinations = mutableListOf<List<Button>>()
        var current = listOf(emptyList<Button>())
        repeat(3) {
            current = current.flatMap { soFar ->
                buttons.map { button -> soFar + button }
            }
            buttonCombinations.addAll(current)
        }
        buttonCombinations.map { combination -> calcResult(combination) }.distinct().sum()
    }

    fun partTwo(filename: String): Int = generatorFactory.forFile(filename).readOne { input ->
        val buttons = input.split(" ").map { toButton(it) }.filterNotNull()
        val reachable = mutableSetOf("0")
        val pending = ArrayDeque<String>()
        pending.addLast("0")

        while (pending.isNotEmpty()) {
            val value = pending.removeFirst()
            for (button in buttons) {
                val next = processButton(button, value)
                if (reachable.add(next)) pending.addLast(next)
            }
        }
        reachable.sumOf(String::toInt)
    }

    private fun calcResult(combination: List<Button>): Int {
        var value = "0"
        combination.forEach { button -> value = processButton(button, value) }
        return value.toInt()
    }

    private fun processButton(button: Button, value: String): String {
        val result = when (button.operation) {
            operation.APPEND -> if (value == "0") button.number.toString() else value + button.number.toString()
            operation.MULTIPLY -> (value.toInt() * button.number!!).toString()
            operation.DIVIDE -> (value.toInt() / button.number!!).toString()
            operation.REPLACE -> (value.replace(button.number.toString(), button.secondNumber.toString())).toString()
            operation.OCT -> value.toInt().toString(8)
            operation.BKSP -> if (value.length > 1) value.substring(0, value.length - 1) else "0"
        }
        return if (result.length > 4) value else result
    }

    private fun toButton(str: String): Button? {
        val text = str.trim('[', ']')
        return when {
            text == "oct" -> Button(operation.OCT)
            text == "bksp" -> Button(operation.BKSP)
            text.toIntOrNull() != null ->
                Button(operation.APPEND, text.toInt())

            text.startsWith("*") ->
                Button(operation.MULTIPLY, text.substring(1).toInt())

            text.startsWith("/") ->
                Button(operation.DIVIDE, text.substring(1).toInt())

            text.contains("->") ->
                Button(operation.REPLACE, text.substringBefore('-').toInt(), text.substringAfter('>').toInt())

            else -> {
                null
            }
        }
    }

}

enum class operation { APPEND, MULTIPLY, DIVIDE, REPLACE, OCT, BKSP }

class Button(val operation: operation, val number: Int? = null, val secondNumber: Int? = null)


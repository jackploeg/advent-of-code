package nl.jackploeg.aoc._2026.calendar.day09

import javax.inject.Inject
import kotlin.Int
import nl.jackploeg.aoc.generators.InputGenerator.InputGeneratorFactory

class Day09 @Inject constructor(
    private val generatorFactory: InputGeneratorFactory,
) {
    fun partOne(filename: String): Int = generatorFactory.forFile(filename).read() { input ->
        val lines = input.iterator().asSequence().toList()

        val height = lines.size
        val width = lines[0].length

        val traces: Array<Array<Trace>> = Array(height) { y ->
            Array(width) { x ->
                Trace.fromChar(lines[y][x], x, y)
            }
        }

        var resolvedInPass: Boolean
        do {
            resolvedInPass = false
            traces.asSequence()
                .flatMap { it.asSequence() }
                .filter { it.shape == Shape.DAMAGED }
                .forEach { trace ->
                    var resolvedShape: Shape? = null
                    if (trace.top == null && trace.bottom == null) {
                        resolvedShape = Shape.HORIZONTAL
                    }
                    if (trace.top == null && trace.right == null) {
                        resolvedShape = Shape.TOPRIGHT
                    }
                    if (trace.top == null && trace.left == null) {
                        resolvedShape = Shape.TOPLEFT
                    }
                    if (trace.bottom == null && trace.left == null) {
                        resolvedShape = Shape.BOTTOMLEFT
                    }
                    if (trace.bottom == null && trace.right == null) {
                        resolvedShape = Shape.BOTTOMLEFT
                    }
                    if (trace.left == null && trace.right == null) {
                        resolvedShape = Shape.VERTICAL
                    }
                    if (resolvedShape != null) {
                        traces[trace.y][trace.x] = trace.copy(shape = resolvedShape)
                        resolvedInPass = true
                    }
                }
        } while (resolvedInPass)

        traces.forEach { line ->
            line.forEach{ trace -> print(trace.shape.symbol)}
            println()
        }
        -1
    }

    fun partTwo(filename: String): Int = generatorFactory.forFile(filename).read() { input ->
        -1
    }

    enum class Shape(val symbol: Char, val cost: Int) {
        DAMAGED('.', 0), OBSTRUCTION('#', 0),
        VERTICAL('|', 2), HORIZONTAL('-', 3),
        TOPLEFT('F', 5), TOPRIGHT('7', 7),
        BOTTOMLEFT('L', 11), BOTTOMRIGHT('J', 13);

        companion object {
            fun fromChar(char: Char): Shape =
                entries.firstOrNull { it.symbol == char }
                    ?: throw IllegalArgumentException("Unknown shape symbol: $char")
        }
    }

    class Trace(val shape: Shape, val x: Int, val y: Int) {
        var top: Trace? = null
        var bottom: Trace? = null
        var left: Trace? = null
        var right: Trace? = null

        fun copy(shape: Shape = this.shape, x: Int = this.x, y: Int = this.y): Trace =
            Trace(shape, x, y).also { copy ->
                copy.top = top
                copy.bottom = bottom
                copy.left = left
                copy.right = right
            }

        companion object {
            fun fromChar(c: Char, x: Int, y: Int): Trace {
                val shape = Shape.fromChar(c)
                return Trace(shape, x, y)
            }
        }
    }
}

package nl.jackploeg.aoc._2026.calendar.day08

import javax.inject.Inject
import kotlin.Int
import nl.jackploeg.aoc.generators.InputGenerator.InputGeneratorFactory
import kotlin.math.sqrt
import kotlin.text.substringAfter

class Day08 @Inject constructor(
  private val generatorFactory: InputGeneratorFactory,
) {
  fun partOne(filename: String): String = generatorFactory.forFile(filename).read() { input ->
      val lines = input.iterator()

      val seed = lines.next().substringAfter(": ")
      val start = lines.next().substringAfter(": ").toInt()
      val length = lines.next().substringAfter(": ").toInt()

      var line = seed
      var index = 1

      while (line.length < start + length) {
          line = line + line.substring(index - 1, index - 1 + index).reversed()
          index++
          println(line)
      }

      line.substring(start - 1, start - 1 + length)
  }

  fun partTwo(filename: String): String = generatorFactory.forFile(filename).read() { input ->
      val lines = input.iterator()

      val seed = lines.next().substringAfter(": ")
      val start = lines.next().substringAfter(": ").toLong()
      val length = lines.next().substringAfter(": ").toInt()

      password(seed, start + 100000000000000, length)
  }

    fun blockStart(seedLength: Int, step: Long): Long =
        seedLength + step * (step -1) / 2

    fun stepOf(seedLength: Int, index: Long): Long =
        ((1 + sqrt(seedLength.toDouble() * (index - seedLength) + 1))/2).toLong()

    fun sourceOf(seedLength: Int, index: Long): Long =
        stepOf(seedLength, index).let { step -> 2 * step - 2 - index + blockStart(seedLength, step) }

    fun letterAt(seed: String, index: Long): Char =
        generateSequence (index) { current ->
            sourceOf(seed.length, current)
        }
            .first { it < seed.length }
            .let {seed[it.toInt()] }

    fun password(seed: String, start: Long, length: Int) : String =
        (start - 1..<start - 1 + length)
            .map { index -> letterAt(seed, index) }
            .joinToString("")

}

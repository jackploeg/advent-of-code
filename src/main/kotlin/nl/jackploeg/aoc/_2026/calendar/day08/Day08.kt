package nl.jackploeg.aoc._2026.calendar.day08

import javax.inject.Inject
import kotlin.Int
import nl.jackploeg.aoc.generators.InputGenerator.InputGeneratorFactory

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

  fun partTwo(filename: String): Int = generatorFactory.forFile(filename).readAs(::day08) { input ->
    -1
  }

  private fun day08(line: String) = 4
}

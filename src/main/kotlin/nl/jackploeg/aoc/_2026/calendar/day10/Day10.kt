package nl.jackploeg.aoc._2026.calendar.day10

import javax.inject.Inject
import kotlin.Int
import nl.jackploeg.aoc.generators.InputGenerator.InputGeneratorFactory

class Day10 @Inject constructor(
  private val generatorFactory: InputGeneratorFactory,
) {
  fun partOne(filename: String): Int = generatorFactory.forFile(filename).readAs(::day10) { input ->
    -1
  }

  fun partTwo(filename: String): Int = generatorFactory.forFile(filename).readAs(::day10) { input ->
    -1
  }

  private fun day10(line: String) = 4
}

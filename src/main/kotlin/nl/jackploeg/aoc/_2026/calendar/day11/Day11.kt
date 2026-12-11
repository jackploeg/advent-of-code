package nl.jackploeg.aoc._2026.calendar.day11

import javax.inject.Inject
import kotlin.Int
import nl.jackploeg.aoc.generators.InputGenerator.InputGeneratorFactory

class Day11 @Inject constructor(
  private val generatorFactory: InputGeneratorFactory,
) {
  fun partOne(filename: String): Int = generatorFactory.forFile(filename).readAs(::day11) { input ->
    -1
  }

  fun partTwo(filename: String): Int = generatorFactory.forFile(filename).readAs(::day11) { input ->
    -1
  }

  private fun day11(line: String) = 4
}

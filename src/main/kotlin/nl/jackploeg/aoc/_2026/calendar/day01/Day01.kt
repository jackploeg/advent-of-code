package nl.jackploeg.aoc._2026.calendar.day01

import nl.jackploeg.aoc.generators.InputGenerator.InputGeneratorFactory
import javax.inject.Inject

class Day01 @Inject constructor(
  private val generatorFactory: InputGeneratorFactory,
) {
  fun partOne(filename: String): Long =
      generatorFactory.forFile(filename).readAs(::day01) { input ->
         val idCount = input.groupingBy { it }.eachCount()
         val top3 = idCount.entries.sortedByDescending { it.value }.take(3)
         top3.map { it.key }.reduce { acc, i -> acc * i }
  }

  fun partTwo(filename: String): Long =
      generatorFactory.forFile(filename).readAs(::day01) { input ->
          val idCount = input.groupingBy { it }.eachCount()
          val top3 = idCount.entries.sortedBy { it.value }.take(3)
          top3.map { it.key }.reduce { acc, i -> acc * i }
  }

  private fun day01(line: String) = line.toLong()
}

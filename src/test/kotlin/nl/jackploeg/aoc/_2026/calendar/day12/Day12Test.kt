package nl.jackploeg.aoc._2026.calendar.day12

import javax.inject.Inject

import nl.jackploeg.aoc._2026.DaggerTestDayComponent
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

internal class Day12Test {
  @Inject
  lateinit var day12: Day12

  @BeforeEach
  fun setup() {
    DaggerTestDayComponent.create().inject(this)
  }

  @Test
  fun testDay12PartOneTestInput() {
    assertEquals(19_472_200L, day12.partOne(DAY_12_TEST))
  }

  @Test
  fun testDay12PartOneTestInputWithoutExtraExpansions() {
    assertEquals(40L, day12.shortestPath(DAY_12_TEST, 0))
  }

  @Test
  fun testDay12PartOneTestInputWithOneExtraExpansion() {
    assertEquals(222L, day12.shortestPath(DAY_12_TEST, 1))
  }

  @Test
  fun testDay12PartTwoTestInput() {
    assertEquals(-1, day12.partTwo(DAY_12_TEST))
  }

  @Test
  fun testDay12PartOne() {
    assertEquals(810_884_065_213_664L, day12.partOne(DAY_12))
  }

  @Test
  fun testDay12PartTwo() {
    assertEquals(-1, day12.partTwo(DAY_12))
  }

  companion object {
    private const val DAY_12: String = "advent-of-code-input/2026/day12.input"

    private const val DAY_12_TEST: String = "advent-of-code-input/2026/day12.test"
  }
}

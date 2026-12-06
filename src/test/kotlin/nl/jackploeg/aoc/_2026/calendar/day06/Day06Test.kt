package nl.jackploeg.aoc._2026.calendar.day06

import javax.inject.Inject

import nl.jackploeg.aoc._2026.DaggerTestDayComponent
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

internal class Day06Test {
  @Inject
  lateinit var day06: Day06

  @BeforeEach
  fun setup() {
    DaggerTestDayComponent.create().inject(this)
  }

  @Test
  fun testDay06PartOneTestInput() {
    assertEquals(6, day06.partOne(DAY_06_TEST))
  }

  @Test
  fun testDay06PartTwoTestInput() {
    assertEquals("12,22", day06.partTwo(DAY_06_TEST, DAY_06_TESTa))
  }

  @Test
  fun testDay06PartOne() {
    assertEquals(397, day06.partOne(DAY_06))
  }

  @Test
  fun testDay06PartTwo() {
    assertEquals("27,49", day06.partTwo(DAY_06, DAY_06a))
  }

  companion object {
    private const val DAY_06: String = "advent-of-code-input/2026/day06.input"
    private const val DAY_06a: String = "advent-of-code-input/2026/day06a.input"

    private const val DAY_06_TEST: String = "advent-of-code-input/2026/day06.test"
    private const val DAY_06_TESTa: String = "advent-of-code-input/2026/day06a.test"
  }
}

package nl.jackploeg.aoc._2026.calendar.day10

import javax.inject.Inject

import nl.jackploeg.aoc._2026.DaggerTestDayComponent
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

internal class Day10Test {
  @Inject
  lateinit var day10: Day10

  @BeforeEach
  fun setup() {
    DaggerTestDayComponent.create().inject(this)
  }

  @Test
  fun testDay10PartOneTestInput() {
    assertEquals(48384, day10.partOne(DAY_10_TEST))
  }

  @Test
  fun testDay10PartTwoTestInput() {
    assertEquals(-1, day10.partTwo(DAY_10_TEST))
  }

  @Test
  fun testDay10PartOne() {
    assertEquals(-1, day10.partOne(DAY_10))
  }

  @Test
  fun testDay10PartTwo() {
    assertEquals(-1, day10.partTwo(DAY_10))
  }

  companion object {
    private const val DAY_10: String = "advent-of-code-input/2026/day10.input"

    private const val DAY_10_TEST: String = "advent-of-code-input/2026/day10.test"
  }
}

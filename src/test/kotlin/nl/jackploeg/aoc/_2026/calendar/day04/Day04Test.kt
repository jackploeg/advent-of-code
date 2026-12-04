package nl.jackploeg.aoc._2026.calendar.day04

import javax.inject.Inject

import nl.jackploeg.aoc._2026.DaggerTestDayComponent
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

internal class Day04Test {
  @Inject
  lateinit var day04: Day04

  @BeforeEach
  fun setup() {
    DaggerTestDayComponent.create().inject(this)
  }

  @Test
  fun testDay04PartOneTestInput() {
    assertEquals(16, day04.partOne(DAY_04_TEST))
  }

  @Test
  fun testDay04PartTwoTestInput() {
    assertEquals(16, day04.partTwo(DAY_04_TEST2))
  }

  @Test
  fun testDay04PartOne() {
    assertEquals(8078, day04.partOne(DAY_04))
  }

  @Test
  fun testDay04PartTwo() {
    assertEquals(1857, day04.partTwo(DAY_04))
  }

  companion object {
    private const val DAY_04: String = "advent-of-code-input/2026/day04.input"

    private const val DAY_04_TEST: String = "advent-of-code-input/2026/day04.test"
    private const val DAY_04_TEST2: String = "advent-of-code-input/2026/day04.test2"
  }
}

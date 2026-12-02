package nl.jackploeg.aoc._2026.calendar.day02

import javax.inject.Inject

import nl.jackploeg.aoc._2026.DaggerTestDayComponent
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

internal class Day02Test {
  @Inject
  lateinit var day02: Day02

  @BeforeEach
  fun setup() {
    DaggerTestDayComponent.create().inject(this)
  }

  @Test
  fun testDay02PartOneTestInput() {
    assertEquals(16, day02.partOne(DAY_02_TEST))
  }

  @Test
  fun testDay02PartOneTestInput2() {
    assertEquals(30, day02.partOne(DAY_02_TEST2))
  }

  @Test
  fun testDay02PartTwoTestInput3() {
    assertEquals(32, day02.partTwo(DAY_02_TEST3))
  }

  @Test
  fun testDay02PartOne() {
    assertEquals(3645, day02.partOne(DAY_02))
  }

  @Test
  fun testDay02PartTwo() {
    assertEquals(5887, day02.partTwo(DAY_02))
  }

  companion object {
    private const val DAY_02: String = "advent-of-code-input/2026/day02.input"

    private const val DAY_02_TEST: String = "advent-of-code-input/2026/day02.test"
    private const val DAY_02_TEST2: String = "advent-of-code-input/2026/day02.test2"
    private const val DAY_02_TEST3: String = "advent-of-code-input/2026/day02.test3"
  }
}

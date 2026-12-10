package nl.jackploeg.aoc._2026.calendar.day09

import javax.inject.Inject

import nl.jackploeg.aoc._2026.DaggerTestDayComponent
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

internal class Day09Test {
  @Inject
  lateinit var day09: Day09

  @BeforeEach
  fun setup() {
    DaggerTestDayComponent.create().inject(this)
  }

  @Test
  fun testDay09PartOneTestInput() {
    assertEquals(290521, day09.partOne(DAY_09_TEST))
  }

  @Test
  fun testDay09PartOneTestInput2() {
    assertEquals(1853455, day09.partOne(DAY_09_TEST2))
  }

    @Test
    fun testDay09PartTwoTestInput() {
        assertEquals(662985, day09.partTwo(DAY_09_TEST))
    }

    @Test
    fun testDay09PartTwoTestInput2() {
        assertEquals(2663193L, day09.partTwo(DAY_09_TEST2))
    }

    @Test
  fun testDay09PartOne() {
    assertEquals(8088006628, day09.partOne(DAY_09))
  }

  @Test
  fun testDay09PartTwo() {
    assertEquals(8770222102, day09.partTwo(DAY_09))
  }

  companion object {
    private const val DAY_09: String = "advent-of-code-input/2026/day09.input"

    private const val DAY_09_TEST: String = "advent-of-code-input/2026/day09.test"
    private const val DAY_09_TEST2: String = "advent-of-code-input/2026/day09a.test"
  }
}

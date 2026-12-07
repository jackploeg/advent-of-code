package nl.jackploeg.aoc._2026.calendar.day07

import javax.inject.Inject

import nl.jackploeg.aoc._2026.DaggerTestDayComponent
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

internal class Day07Test {
    @Inject
    lateinit var day07: Day07

    @BeforeEach
    fun setup() {
        DaggerTestDayComponent.create().inject(this)
    }

    @Test
    fun testDay07PartOneTestInput() {
        assertEquals("10185,13797", day07.partOne(DAY_07_TEST))
    }

    @Test
    fun testDay07PartTwoTestInput() {
        assertEquals("10616,13717", day07.partTwo(DAY_07_TEST, "H"))
    }

    @Test
    fun testDay07PartOne() {
        assertEquals("18360,14915", day07.partOne(DAY_07))
    }

    @Test
    fun testDay07PartTwo() {
        assertEquals("16807,12500", day07.partTwo(DAY_07, "X"))
    }

    companion object {
        private const val DAY_07: String = "advent-of-code-input/2026/day07.input"

        private const val DAY_07_TEST: String = "advent-of-code-input/2026/day07.test"
    }
}

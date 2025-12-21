package nl.jackploeg.aoc._2025.calendar.day12

import javax.inject.Inject
import kotlin.Int
import nl.jackploeg.aoc.generators.InputGenerator.InputGeneratorFactory

class Day12 @Inject constructor(
  private val generatorFactory: InputGeneratorFactory,
) {
    data class Area(val length: Int, val width: Int, val boxes: List<Int>)

    fun String.parseArea(): Area {
        val (lw, boxes) = split(": ")
        val (l, w) = lw.split("x")
        return Area(l.toInt(), w.toInt(), boxes.split(" ").map { it.toInt() })
    }

    fun solve(lines: List<String>): Int {
        val shapes = lines.takeWhile { "x" !in it }.chunked(5).map { it.joinToString().count { it == '#' } }
        val areas = lines.takeLastWhile { it.isNotEmpty() }.map { it.parseArea() }
        return areas.count { area ->
            area.length * area.width >= area.boxes.mapIndexed { i, it -> it * shapes[i] }.sum()
        }
    }


  fun partOne(filename: String): Int =
      solve(java.io.File(filename).readLines())

}

package nl.jackploeg.aoc._2026.calendar.day03

import javax.inject.Inject
import kotlin.Int
import nl.jackploeg.aoc.generators.InputGenerator.InputGeneratorFactory
import nl.jackploeg.aoc.grid.Cell
import nl.jackploeg.aoc.grid.CharacterGrid
import nl.jackploeg.aoc.grid.col
import nl.jackploeg.aoc.grid.row
import kotlin.collections.filter

class Day03 @Inject constructor(
    private val generatorFactory: InputGeneratorFactory,
) {
    fun partOne(filename: String): Int {
        val grid: CharacterGrid = CharacterGrid.fromFile(filename)
        var squareCount = 0
        grid.rows().forEach { row ->
            row.filter { cell -> cell.value == '#' }
                .forEach { tree ->
                    row.filter { other -> other.value == '#' && other.key.col > tree.key.col }
                        .forEach { secondTree ->
                            val distance = secondTree.key.col - tree.key.col
                            if (tree.key.row + distance <= grid.getHeight()) {
                                val leftBottomCell = Cell(tree.key.row + distance, tree.key.col)
                                val rightBottomCell = Cell(secondTree.key.row + distance, secondTree.key.col)
                                if (grid[leftBottomCell] == '#' && grid[rightBottomCell] == '#') {
                                    squareCount++
                                }
                            }
                        }
                }
        }
        return squareCount
    }

    fun partTwo(filename: String): Int {
        val grid: CharacterGrid = CharacterGrid.fromFile(filename)
        var squareCount = 0
        grid.rows().forEach { row ->
            row.filter { cell -> cell.value == '#' }
                .forEach { tree ->
                    grid.filter { other -> other.value == '#' && other.key.col > tree.key.col && other.key.row >= tree.key.row }
                        .forEach { secondTree ->
                            val colDistance = secondTree.key.col - tree.key.col
                            val rowDistance = secondTree.key.row - tree.key.row
                            val leftBottomCell = Cell(tree.key.row + colDistance, tree.key.col - rowDistance)
                            val rightBottomCell =
                                Cell(secondTree.key.row + colDistance, secondTree.key.col - rowDistance)
                            if (grid.containsKey(leftBottomCell) && grid.containsKey(rightBottomCell)) {
                                if (grid[leftBottomCell] == '#' && grid[rightBottomCell] == '#') {
                                    squareCount++
                                }
                            }
                        }
                }
        }

        return squareCount
    }
}


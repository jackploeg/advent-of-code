package nl.jackploeg.aoc.grid

import nl.jackploeg.aoc.utilities.splitOnEmptyLines
import java.io.File

class CharacterGrid(val grid: MutableMap<Cell, Char>) : Map<Cell, Char> by grid {

    fun setValue(cell: Cell, value: Char) {
        this.grid.remove(cell)
        this.grid[cell] = value
    }

    fun getHeight(): Int =
        grid.keys.map { it.row }.distinct().sorted().last()

    companion object {
        fun fromFile(filename: String): CharacterGrid = fromLines(File(filename).readLines())

        fun allFromFile(filename: String): List<CharacterGrid> =
            File(filename).readLines()
                .splitOnEmptyLines()
                .filter { it.isNotEmpty() }
                .map(::fromLines)

        private fun fromLines(rows: List<String>): CharacterGrid {
            val initGrid = rows.flatMapIndexed { rowIndex, row ->
                row.mapIndexed { colIndex, char ->
                    Cell(rowIndex, colIndex) to char
                }
            }.associate { it.first to it.second}

            return CharacterGrid(initGrid.toMutableMap())
        }

        fun withSize(size: Int): CharacterGrid {
            val grid = mutableMapOf<Cell, Char>()
            for (row in 0 until size) {
                for (col in 0 until size) {
                    grid[Cell(row, col)] = '.'
                }
            }
            return CharacterGrid(grid)
        }
    }

    fun print() {
        val rows = this.grid.keys.map { it.row }.distinct().sorted()
        val cols = this.grid.keys.map { it.col }.distinct().sorted()
        for (row in rows) {
            for (col in cols) {
                print(this.grid[Cell(row, col)])
            }
            println()
        }
    }

    fun rows(): Array<Map<Cell, Char>> =
        this.grid.entries
            .groupBy { it.key.row }
            .toSortedMap()
            .values
            .map { entries ->
                entries.sortedBy { it.key.col }
                    .associate { it.key to it.value }
            }
            .toTypedArray()
}

typealias IntGrid = Map<Cell, Int>

fun IntGrid.print() {
    val rows = this.keys.map { it.row }.distinct().sorted()
    val cols = this.keys.map { it.col }.distinct().sorted()
    for (row in rows) {
        for (col in cols) {
            print(this[Cell(row, col)])
        }
        println()
    }
}

fun intGridFromFile(filename: String): IntGrid {
    val grid: MutableMap<Cell, Int> = mutableMapOf()
    val rows = File(filename).readLines()
    for ((rowIndex, row) in rows.withIndex()) {
        for ((colIndex, char) in row.withIndex()) {
            grid[Cell(rowIndex, colIndex)] = char.code - 48
        }
    }
    return grid
}

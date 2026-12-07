package nl.jackploeg.aoc._2026.calendar.day07

import com.microsoft.z3.Context
import com.microsoft.z3.RatNum
import com.microsoft.z3.RealExpr
import com.microsoft.z3.Status
import nl.jackploeg.aoc.generators.InputGenerator.InputGeneratorFactory
import javax.inject.Inject

class Day07 @Inject constructor(
    private val generatorFactory: InputGeneratorFactory,
) {
    fun partOne(filename: String): String = generatorFactory.forFile(filename).readAs(::day07) { input ->

        val locations: MutableMap<String, Location> = input.filterNotNull().associateBy { it.id }.toMutableMap()

        while (locations["SHOVEL"]?.x == null || locations["SHOVEL"]?.y == null) {
            locations.values.filter { it.x == null || it.y == null }.forEach { location ->
                if (location.relation == Relation.RELATIVE &&
                    locations[location.location1]?.x != null &&
                    locations[location.location1]?.y != null
                ) {
                    locations[location.id] = location.copy(
                        x = locations[location.location1]?.x!! + location.relX!!,
                        y = locations[location.location1]?.y!! + location.relY!!
                    )
                }
                if (location.relation == Relation.BETWEEN &&
                    locations[location.location1]?.x != null &&
                    locations[location.location1]?.y != null &&
                    locations[location.location2]?.x != null &&
                    locations[location.location2]?.y != null
                ) {
                    locations[location.id] = location.copy(
                        x = (locations[location.location1]?.x!! + locations[location.location2]?.x!!) / 2,
                        y = (locations[location.location1]?.y!! + locations[location.location2]?.y!!) / 2
                    )
                }
            }
        }
        "${locations["SHOVEL"]?.x},${locations["SHOVEL"]?.y}"
    }

    fun partTwo(filename: String, lookFor: String): String =
        generatorFactory.forFile(filename).readAs(::day07) { input ->

            val locations = input.filterNotNull().toList()

            var resultX: Int
            var resultY: Int

            Context().use { context ->
                val solver = context.mkSolver()
                val variables = mutableMapOf<String, RealExpr>()

                fun x(id: String): RealExpr =
                    variables.getOrPut("${id}_x") { context.mkRealConst("${id}_x") }

                fun y(id: String): RealExpr =
                    variables.getOrPut("${id}_y") { context.mkRealConst("${id}_y") }

                locations.filter { it.relation == Relation.ABSOLUTE }.forEach { location ->
                    solver.add(context.mkEq(x(location.id), context.mkInt(location.x!!)))
                    solver.add(context.mkEq(y(location.id), context.mkInt(location.y!!)))
                }

                locations.filter { it.relation == Relation.RELATIVE }.forEach { location ->
                    solver.add(
                        context.mkEq(
                            x(location.id),
                            context.mkAdd(x(location.location1!!), context.mkInt(location.relX!!))
                        )
                    )
                    solver.add(
                        context.mkEq(
                            y(location.id),
                            context.mkAdd(y(location.location1), context.mkInt(location.relY!!))
                        )
                    )
                }

                locations.filter { it.relation == Relation.BETWEEN }.forEach { location ->
                    solver.add(
                        context.mkEq(
                            context.mkMul(x(location.id), context.mkInt(2)),
                            context.mkAdd(x(location.location1!!), x(location.location2!!))
                        )
                    )
                    solver.add(
                        context.mkEq(
                            context.mkMul(y(location.id), context.mkInt(2)),
                            context.mkAdd(
                                y(location.location1),
                                y(location.location2)
                            )
                        )
                    )
                }

                val status = solver.check()
                check(status == Status.SATISFIABLE) {
                    "Geen oplossing beschikbaar: $status"
                }

                val model = solver.model
                resultX = (model.eval(x(lookFor), true) as RatNum).numerator.int
                resultY = (model.eval(y(lookFor), true) as RatNum).numerator.int

                "$resultX,$resultY"

            }
        }

    enum class Relation { ABSOLUTE, RELATIVE, BETWEEN }
    data class Location(
        val id: String,
        val relation: Relation,
        val x: Int? = null,
        val y: Int? = null,
        val relX: Int? = null,
        val relY: Int? = null,
        val location1: String? = null,
        val location2: String? = null
    ) {
        fun hasXY() = x != null && y != null
    }

    private fun day07(line: String): Location? {
        val id = line.substringBefore(" is ")
        when {
            line.contains("is at") -> {
                val (x, y) = line.substringAfter(" at ").split(',').map(String::toInt)
                return Location(id, Relation.ABSOLUTE, x, y)
            }

            line.contains(" from ") -> {
                val (relX, relY) = line.substringAfter(" is ").substringBefore(" from ").split(',').map(String::toInt)
                val location1 = line.substringAfter(" from ")
                return Location(id, Relation.RELATIVE, relX = relX, relY = relY, location1 = location1)
            }

            line.contains(" between ") -> {
                val (location1, location2) = line.substringAfter(" is between ").split(" and ")
                return Location(id, Relation.BETWEEN, location1 = location1, location2 = location2)

            }
        }
        return null
    }

}

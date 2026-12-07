package nl.jackploeg.aoc._2026.calendar.day07

import javax.inject.Inject
import kotlin.Int
import nl.jackploeg.aoc.generators.InputGenerator.InputGeneratorFactory

class Day07 @Inject constructor(
    private val generatorFactory: InputGeneratorFactory,
) {
    fun partOne(filename: String): String = generatorFactory.forFile(filename).readAs(::day07) { input ->

        val locations: MutableMap<String, Location> = input.filterNotNull().associateBy { it.id }.toMutableMap()

        while (locations["SHOVEL"]?.x == null || locations["SHOVEL"]?.y == null) {
            locations.values.filter { it.x == null || it.y == null }.forEach { location ->
                if (location.relation == Relation.RELATIVE &&
                    locations[location.location1]?.x != null &&
                    locations[location.location1]?.y != null) {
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
                        x = (locations[location.location1]?.x!! + locations[location.location2]?.x!!)/2,
                        y = (locations[location.location1]?.y!! + locations[location.location2]?.y!!)/2
                    )
                }
            }
        }
        "${locations["SHOVEL"]?.x},${locations["SHOVEL"]?.y}"
    }

    fun partTwo(filename: String, lookFor: String): String = generatorFactory.forFile(filename).readAs(::day07) { input ->

        val locations=  input.filterNotNull().toMutableList()

        val locationDetails = locations.associateBy { it.id }.toMutableMap()

        var xFound = false
        while (!xFound) {
            (locations + locationDetails.values).forEach { location ->
                if (locationDetails[location.id]?.hasXY() != true) {
                    if (location.relation == Relation.RELATIVE &&
                        locationDetails[location.location1]?.hasXY() == true
                    ) {
                        locationDetails[location.id] = location.copy(
                            x = locationDetails[location.location1]?.x!! + location.relX!!,
                            y = locationDetails[location.location1]?.y!! + location.relY!!
                        )
                    }
                    if (location.relation == Relation.BETWEEN &&
                        locationDetails[location.location1]?.x != null &&
                        locationDetails[location.location1]?.y != null &&
                        locationDetails[location.location2]?.x != null &&
                        locationDetails[location.location2]?.y != null
                    ) {
                        locationDetails[location.id] = location.copy(
                            x = (locationDetails[location.location1]?.x!! + locationDetails[location.location2]?.x!!) / 2,
                            y = (locationDetails[location.location1]?.y!! + locationDetails[location.location2]?.y!!) / 2
                        )
                    }
                } else if (locationDetails[location.id]?.hasXY() == true &&
                    location.location1 != null &&
                    locationDetails[location.location1]?.hasXY() != true) {
                    if (location.relation == Relation.RELATIVE                    ) {
                        locationDetails[location.location1] = location.copy(
                            id = location.location1,
                            relation = Relation.ABSOLUTE,
                            x = locationDetails[location.id]?.x!! - location.relX!!,
                            y = locationDetails[location.id]?.y!! - location.relY!!
                        )
                    }

                    if (location.relation == Relation.BETWEEN &&
                        locationDetails[location.location1]?.hasXY() == true &&
                        locationDetails[location.location2]?.hasXY() != true &&
                        location.location2 != null
                    ) {
                        locationDetails[location.location2] = location.copy(
                            id = location.location2,
                            relation = Relation.ABSOLUTE,
                            x = locationDetails[location.id]?.x!!.minus(locationDetails[location.location1]?.x!!).plus(locationDetails[location.id]?.x!!),
                            y = locationDetails[location.id]?.y!!.minus(locationDetails[location.location1]?.y!!).plus(locationDetails[location.id]?.y!!),
                        )
                    }

                    if (location.relation == Relation.BETWEEN &&
                        locationDetails[location.location1]?.hasXY() != true &&
                        locationDetails[location.location2]?.hasXY() == true
                    ) {
                        locationDetails[location.location1] = location.copy(
                            id = location.location1,
                            relation = Relation.ABSOLUTE,
                            x = locationDetails[location.id]?.x!!.minus(locationDetails[location.location2]?.x!!).plus(locationDetails[location.id]?.x!!),
                            y = locationDetails[location.id]?.y!!.minus(locationDetails[location.location2]?.y!!).plus(locationDetails[location.id]?.y!!),
                        )
                    }

                }
            }
            xFound = locationDetails[lookFor]?.hasXY() == true
        }
        println(locationDetails["WR"])
        println(locationDetails["C"])
        "${locationDetails[lookFor]?.x},${locationDetails[lookFor]?.y}"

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

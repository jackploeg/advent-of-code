package nl.jackploeg.aoc._2026.calendar.day10

import com.microsoft.z3.BitVecExpr
import com.microsoft.z3.BitVecNum
import com.microsoft.z3.Context
import com.microsoft.z3.Status

import javax.inject.Inject
import nl.jackploeg.aoc.generators.InputGenerator.InputGeneratorFactory
import nl.jackploeg.aoc.grid.Cell
import nl.jackploeg.aoc.grid.CharacterGrid
import nl.jackploeg.aoc.grid.Direction
import nl.jackploeg.aoc.grid.neighbours
import nl.jackploeg.aoc.grid.neighboursWithDirection

class Day10 @Inject constructor(
    private val generatorFactory: InputGeneratorFactory,
) {
    // Bereken het product van de minimale aantallen individuele robotbewegingen per regio.
    fun partOne(filename: String): Long {
        val regions = readRegions(filename)
        // Bereken per regio de afstand van iedere robot naar iedere shelter.
        val allDistances = regions.map(::calculateDistances)
        // Kies voor iedere robot de kleinste bereikbare afstand; null betekent onbereikbaar.
        val shortestPaths = allDistances.map { region -> region.map { robot -> robot.filterNotNull().min() } }
        // Tel de individuele afstanden per regio op en vermenigvuldig daarna de regiotalen.
        return shortestPaths.map { paths -> paths.sum() }.fold(1) { acc, d -> acc * d }
    }

    // Zoek per regio de kortste gedeelde instructiereeks en geef het product van de lengtes terug.
    fun partTwo(filename: String): Long =
        readRegions(filename).map(::minimumBroadcastSteps).fold(1L) { product, steps -> product * steps }

    // Bouw voor deze regio een Z3-model en breid de reeks uit totdat alle robots tegelijk in een shelter staan.
    private fun minimumBroadcastSteps(region: Region): Int {
        // Gebruik de lijst begaanbare cellen; de index van een cel is zijn globale celnummer binnen deze regio.
        val cells = region.cells
        // Gebruik de omgekeerde mapping van coordinaten naar globale celnummers.
        val cellIds = region.cellIds
        // Haal voor ieder celnummer de bestemming bij elk van de vier richtingen op.
        val transitions = region.transitions
        // Bereid per cel een compacte tabel voor waarin richtingen met dezelfde bestemming worden samengevoegd.
        val destinationsByCell = transitions.map { directions ->
            directions.entries.groupBy({ it.value }, { it.key })
        }

        val shelterIds = region.shelters.map { cellIds.getValue(it) }
        // Bereken vanaf iedere robot de kortste afstanden door het statische grid.
        val distancesFromRobots = region.robots.map { bfs(region.grid, it) }
        // Bereken vanaf iedere shelter de afstanden; door de tweerichtingspaden zijn dit ook afstanden naar die shelter.
        val distancesToShelters = region.shelters.map { bfs(region.grid, it) }
        // De langzaamste robot bepaalt een ondergrens voor de lengte van iedere mogelijke broadcastreeks.
        val individualLowerBound = distancesFromRobots.maxOf { distances ->
            // Neem de dichtstbijzijnde bereikbare shelter; stop meteen als deze robot er geen kan bereiken.
            region.shelters.mapNotNull { distances[it] }.minOrNull() ?: error("A robot cannot reach any shelter")
        }

        // Bewaar per robot informatie waarmee we later onmogelijke tussenposities kunnen uitsluiten.
        val reachableCells = distancesFromRobots.map { distances ->
            // Doorloop alle cellen die deze robot vanuit zijn startpositie kan bereiken.
            distances.map { (cell, fromStart) ->
                // Bewaar (celnummer, afstand vanaf de start, afstand naar de dichtstbijzijnde shelter).
                // Int.MAX_VALUE staat voor een onbereikbare shelter en wint daardoor niet van een eindige afstand.
                Triple(cellIds.getValue(cell), fromStart, distancesToShelters.minOf { it[cell] ?: Int.MAX_VALUE })
            }
        }
        // Maak afstandstabellen voor robotparen; hun gedeelde instructies geven sterkere ondergrenzen dan losse robots.
        val pairs = region.robots.indices.flatMap { first ->

            // Combineer de eerste robot alleen met latere robots, zodat ieder ongeordend paar precies eenmaal voorkomt.
            (first + 1 until region.robots.size).map { second ->

                // Bereken voor dit paar gezamenlijke BFS-afstanden vanaf de start en naar afzonderlijke shelters.
                BroadcastPairDistances(
                    // Onthoud welke twee robotnummers bij deze afstandstabellen horen.
                    first, second,

                    // Geef de globale celnummers mee die de eerste robot kan bereiken.
                    distancesFromRobots[first].keys.map { cellIds.getValue(it) },

                    // Geef de globale celnummers mee die de tweede robot kan bereiken.
                    distancesFromRobots[second].keys.map { cellIds.getValue(it) },

                    // Gebruik voor beide robots dezelfde overgangstabel van deze regio.
                    transitions,

                    // Vertaal de twee oorspronkelijke robotposities naar hun globale startnummers.
                    cellIds.getValue(region.robots[first]), cellIds.getValue(region.robots[second]),

                    // Geef de sheltercelnummers als verzameling mee voor snelle lidmaatschapscontroles.
                    shelterIds.toSet(),
                )
            }
        }
        // Begin bij de sterkste ondergrens van alle losse robots en robotparen; zonder paren draagt die tweede term nul bij.
        val lowerBound = maxOf(individualLowerBound, pairs.maxOfOrNull { it.lowerBound } ?: 0)

        // Stop als een robotpaar zelfs zonder de overige robots geen gezamenlijke oplossing kan hebben.
        check(lowerBound != Int.MAX_VALUE) { "Two robots cannot reach separate shelters with shared instructions" }

        // Open een Z3-context voor deze regio; use sluit de bijbehorende native resources ook bij return of een fout.
        Context().use { context ->
            // Kies de Z3-logica voor kwantorvrije voorwaarden met functies en getallen met een vaste bitbreedte.
            val solver = context.mkSolver("QF_UFBV")

            // Reserveer genoeg bits voor alle celnummers en voor de bovengrens cells.size; gebruik altijd minstens een bit.
            val cellBits = maxOf(1, Int.SIZE_BITS - cells.size.countLeadingZeroBits())

            // Maak het Z3-type voor een celnummer met deze bitbreedte.
            val cellSort = context.mkBitVecSort(cellBits)

            // Twee bits leveren precies de vier mogelijke richtingnummers 0, 1, 2 en 3.
            val directionSort = context.mkBitVecSort(2)

            // Declareer next(celnummer, richtingnummer), met opnieuw een celnummer als resultaat.
            val next = context.mkFuncDecl("next", arrayOf(cellSort, directionSort), cellSort)

            // Zet een Kotlin-celnummer om naar een Z3-constante met dezelfde bitbreedte als de positievariabelen.
            fun cellNumber(id: Int) = context.mkBV(id, cellBits)

            // Leg voor iedere begaanbare cel zijn complete overgangstabel vast in next.
            transitions.forEachIndexed { cellId, directions ->

                // Doorloop de vier richtingen met hun bestemming, inclusief blijven staan bij muren.
                directions.forEach { (direction, nextCellId) ->

                    // Voeg de hieronder opgebouwde voorwaarde of voorwaarden toe aan de solver.
                    solver.add(

                        // Maak een gelijkheidsvoorwaarde tussen de volgende twee Z3-expressies.
                        context.mkEq(

                            // Roep next aan met dit vaste celnummer en het richtingnummer uit Direction.ordinal.
                            next.apply(cellNumber(cellId), context.mkBV(direction.ordinal, 2)),

                            // Verplicht dat deze vaste aanroep het bestemmingsnummer uit de Kotlin-overgangstabel oplevert.
                            cellNumber(nextCellId)
                        )
                    )
                }
            }

            // Bewaar een gedeelde instructievariabele per tijdstap; alle robots gebruiken deze zelfde lijst.
            val instructions = mutableListOf<BitVecExpr>()

            // Maak per robot een eigen lijst positievariabelen, te benaderen als positions[robot][tijdstap].
            val positions = region.robots.mapIndexed { robot, start ->

                // Maak de positievariabele van deze robot op tijdstip nul.
                val position = context.mkBVConst("position_${robot}_0", cellBits)

                // Leg vast dat de robot op tijdstip nul op zijn ingelezen startcel staat.
                solver.add(context.mkEq(position, cellNumber(cellIds.getValue(start))))

                // Begin de positielijst van deze robot met zijn startvariabele.
                mutableListOf(position)
            }

            // Breid het blijvende model uit met een instructie en de resulterende positie van iedere robot.
            fun addStep() {

                // Het huidige aantal instructies is de index van de eerstvolgende instructie.
                val step = instructions.size

                // Maak een nieuwe onbekende instructie; twee bits begrenzen haar vanzelf tot de vier richtingen.
                val instruction = context.mkBVConst("instruction_$step", 2)

                // Bewaar deze ene instructievariabele zodat alle robots hem bij dezelfde tijdstap gebruiken.
                instructions.add(instruction)

                // Voeg voor iedere robot een volgende positie toe aan zijn bestaande positielijst.
                positions.forEachIndexed { robot, robotPositions ->

                    // Maak de onbekende positie van deze robot nadat de nieuwe instructie is uitgevoerd.
                    val position = context.mkBVConst("position_${robot}_${step + 1}", cellBits)

                    // Voeg de hieronder opgebouwde voorwaarde of voorwaarden toe aan de solver.
                    solver.add(

                        // Verplicht met een unsigned vergelijking dat het celnummer kleiner is dan het aantal begaanbare cellen.
                        context.mkBVULT(position, cellNumber(cells.size)),

                        // Koppel de nieuwe positie aan next(vorige positie, gedeelde instructie); een muur laat de robot staan.
                        context.mkEq(position, next.apply(robotPositions.last(), instruction))
                    )

                    // Bewaar de nieuwe positie, zodat die bij de volgende uitbreiding de vorige positie wordt.
                    robotPositions.add(position)
                }
            }

            // Bouw alvast alle tijdstappen tot de bewezen ondergrens; kortere reeksen hoeven niet te worden geprobeerd.
            repeat(lowerBound) { addStep() }

            // Probeer achtereenvolgens steeds langere reeksen totdat Z3 een oplossing vindt of geen uitspraak kan doen.
            while (true) {

                // Bewaar de huidige solvertoestand; de eindvoorwaarden en zoekbeperkingen van deze poging worden tijdelijk toegevoegd.
                solver.push()

                // Doorloop alle robotposities om de zoekruimte voor deze reekslengte te beperken.
                positions.forEachIndexed { robot, robotPositions ->

                    // Beperk iedere tussenpositie van deze robot op basis van het huidige aantal beschikbare instructies.
                    robotPositions.forEachIndexed { step, position ->

                        // Selecteer cellen die volgens de individuele BFS-afstanden nog mogelijk zijn op dit tijdstip.
                        val candidates = reachableCells[robot].filter { (_, fromStart, toShelter) ->

                            // Er moet genoeg tijd verstreken zijn om hier te komen en genoeg tijd overblijven om een shelter te bereiken.
                            fromStart <= step && toShelter <= instructions.size - step
                        }

                        // Eis dat de positie een van deze kandidaatcellen is; * geeft de array als losse OF-argumenten door.
                        solver.add(context.mkOr(*candidates.map { (cell, _, _) ->
                            // Maak voor deze kandidaat de keuzevoorwaarde positie == celnummer.
                            context.mkEq(position, cellNumber(cell))
                        }.toTypedArray()))

                        // Alleen een positie voor de eindpositie heeft nog een uitgaande beweging die we kunnen beschrijven.
                        if (step < instructions.size) {

                            // Werk next voor iedere toegestane broncel ook uit als expliciete logische gevallen; dit helpt Z3 bij het zoeken.
                            candidates.forEach { (cell, _, _) ->

                                // Voeg een implicatie toe: als de robot op deze broncel staat, moet een van de bijbehorende bewegingen gelden.
                                solver.add(context.mkImplies(

                                    // Dit is het als-deel: de huidige positie is precies deze kandidaatcel.
                                    context.mkEq(position, cellNumber(cell)),

                                    // Het dan-deel staat een van de mogelijke bestemmingen met de bijbehorende richtingen toe.
                                    context.mkOr(*destinationsByCell[cell].map { (destination, directions) ->

                                        // Verplicht dat de volgende deelvoorwaarden samen waar zijn.
                                        context.mkAnd(

                                            // De robot moet na deze instructie op het gekozen bestemmingsnummer staan.
                                            context.mkEq(robotPositions[step + 1], cellNumber(destination)),

                                            // De instructie mag een van de richtingen zijn die vanaf deze broncel diezelfde bestemming opleveren.
                                            context.mkOr(*directions.map { direction ->
                                                // Koppel de gedeelde instructie aan het tweebits nummer van deze richting.
                                                context.mkEq(instructions[step], context.mkBV(direction.ordinal, 2))
                                            }.toTypedArray())
                                        )
                                    }.toTypedArray())
                                ))
                            }
                        }
                    }
                }

                // Voeg ook de noodzakelijke voorwaarden toe die volgen uit het gezamenlijk bewegen van ieder robotpaar.
                pairs.forEach { pair ->

                    // Haal voor deze reekslengte de toegestane paren posities op ieder tijdstip op.
                    pair.candidatesByStep(instructions.size).forEachIndexed { step, candidates ->

                        // Eis dat de twee robots samen een van deze mogelijke combinaties van posities innemen.
                        solver.add(context.mkOr(*candidates.map { (first, second) ->

                            // Verplicht dat de volgende deelvoorwaarden samen waar zijn.
                            context.mkAnd(

                                // Leg de positie van de eerste robot in deze kandidaatcombinatie vast.
                                context.mkEq(positions[pair.firstRobot][step], cellNumber(first)),

                                // Leg tegelijk de bijbehorende positie van de tweede robot vast.
                                context.mkEq(positions[pair.secondRobot][step], cellNumber(second))
                            )
                        }.toTypedArray()))
                    }
                }

                // Neem van iedere robot de positie na de laatste instructie van deze poging.
                val finalPositions = positions.map { it.last() }

                // Voeg voor iedere robot afzonderlijk de eis toe dat zijn eindpositie een shelter is.
                finalPositions.forEach { position ->

                    // Voeg de hieronder opgebouwde voorwaarde of voorwaarden toe aan de solver.
                    solver.add(

                        // Maak een OF-voorwaarde over alle sheltercelnummers.
                        context.mkOr(*shelterIds.map { shelter ->
                            // Deze keuze is waar als de eindpositie gelijk is aan dit sheltercelnummer.
                            context.mkEq(position, cellNumber(shelter))
                        }.toTypedArray())
                    )
                }
                // Eis verschillende eindposities, zodat twee robots niet dezelfde shelter als eindplek kunnen gebruiken.
                solver.add(context.mkDistinct(*finalPositions.toTypedArray()))

                // Vraag Z3 of alle voorwaarden tegelijk uitvoerbaar zijn en handel de drie mogelijke uitkomsten af.
                when (solver.check()) {

                    // Z3 heeft een instructiereeks en bijbehorende posities gevonden die aan alle voorwaarden voldoen.
                    Status.SATISFIABLE -> {

                        // Haal de concrete waarden op die Z3 voor de onbekenden heeft gekozen.
                        val model = solver.model

                        // Lees iedere instructiewaarde uit het model en druk de gevonden reeks als U, D, R en L af.
                        println(instructions.joinToString("") { instruction ->

                            // Evalueer de variabele, lees het nummer uit het bitvectorresultaat en zoek de bijbehorende Direction op.
                            when (Direction.entries[(model.eval(instruction, true) as BitVecNum).int]) {
                                // Vertaal noord naar U, voor up.
                                Direction.NORTH -> "U"
                                // Vertaal zuid naar D, voor down.
                                Direction.SOUTH -> "D"
                                // Vertaal oost naar R, voor right.
                                Direction.EAST -> "R"
                                // Vertaal west naar L, voor left.
                                Direction.WEST -> "L"
                            }
                        })

                        // Geef de minimale lengte terug; alle kortere lengtes zijn door ondergrenzen of eerdere solverpogingen uitgesloten.
                        return instructions.size
                    }

                    // Voor dit aantal instructies bestaat geen oplossing voor alle robots samen.
                    Status.UNSATISFIABLE -> {

                        // Verwijder de tijdelijke eind- en zoekvoorwaarden van deze poging; de startposities en bewegingsregels blijven bewaard.
                        solver.pop()
                        // Voeg een instructie en de volgende robotposities toe en probeer de nieuwe, grotere lengte.
                        addStep()
                    }

                    // Stop bij UNKNOWN en meld Z3s reden; zo wordt een onbesliste poging niet als onmogelijk behandeld.
                    else -> error("Z3 could not solve the robot paths: ${solver.reasonUnknown}")
                }
            }
        }
    }

    // Lees de invoer en verzamel alle vaste gegevens per regio op een plek.
    private fun readRegions(filename: String): List<Region> =
        // Lees ieder blok tussen lege regels als een apart CharacterGrid met eigen coordinaten vanaf nul.
        CharacterGrid.allFromFile(filename).map { grid ->
            // Bundel het grid, de robotstartposities en de shelterposities in een Region.
            Region(
                // Bewaar de oorspronkelijke gridtekens voor onder andere BFS en de overgangstabel.
                grid = grid,
                // Verzamel de coordinaten van alle robotstartposities.
                robots = grid.filterValues { it == '@' }.keys.toList(),
                // Verzamel de coordinaten van alle shelters.
                shelters = grid.filterValues { it == 'S' }.keys.toList(),
            )
        }

    // Maak een afstandsmatrix met een rij per robot en een kolom per shelter.
    private fun calculateDistances(region: Region): List<List<Int?>> =
        // Voer voor iedere robot een afzonderlijke BFS uit.
        region.robots.map { robot ->
            // Bereken vanaf deze robot de minimale afstand naar alle bereikbare cellen.
            val distances = bfs(region.grid, robot)
            // Lees de afstand naar iedere shelter uit; ontbrekende cellen leveren null op.
            region.shelters.map { shelter -> distances[shelter] }
        }

    // Bereken kortste afstanden in het ongewogen grid met een FIFO-wachtrij.
    private fun bfs(grid: CharacterGrid, start: Cell): Map<Cell, Int> {
        // Markeer de startcel meteen als bezocht met afstand nul.
        val distances = mutableMapOf(start to 0)
        // Maak een wachtrij waarin cellen op volgorde van ontdekking worden verwerkt.
        val queue = ArrayDeque<Cell>()
        // Zet de startcel achteraan de wachtrij.
        queue.addLast(start)

        // Verwerk cellen totdat alle bereikbare cellen zijn afgehandeld.
        while (queue.isNotEmpty()) {
            // Haal de oudste nog te verwerken cel uit de wachtrij.
            val current = queue.removeFirst()
            // Een begaanbare buur ligt een stap verder dan de huidige cel.
            val nextDistance = distances.getValue(current) + 1
            // Bekijk de vier orthogonale buurcellen.
            for (neighbor in current.neighbours()) {
                // Sla deze buur over als zijn coordinaten buiten het grid vallen.
                val tile = grid[neighbor] ?: continue
                // Sla muren en al ontdekte cellen over; BFS heeft voor een ontdekte cel al de kortste afstand gevonden.
                if (tile == '#' || neighbor in distances) continue
                // Bewaar de kortste afstand en markeer de buur daarmee meteen als bezocht.
                distances[neighbor] = nextDistance
                // Zet de nieuw ontdekte buur achteraan de wachtrij.
                queue.addLast(neighbor)
            }
        }

        // Geef de kortste afstanden terug; onbereikbare cellen staan niet in deze map.
        return distances
    }

    // Bewaar de invoergegevens en de daarvan afgeleide celnummers en overgangen voor een regio.
    private data class Region(
        // Dit grid bevat muren, paden, robotstartposities en shelters.
        val grid: CharacterGrid,
        // Bewaar de robotstartposities in een vaste volgorde; de index is het robotnummer.
        val robots: List<Cell>,
        // Bewaar de shelterposities in een vaste volgorde voor onder andere de afstandsmatrix.
        val shelters: List<Cell>,
    ) {
        // Nummer alleen begaanbare cellen; ook @ en S zijn begaanbare posities.
        val cells: List<Cell> = grid.filterValues { it != '#' }.keys.toList()

        // Maak de omgekeerde mapping van coordinaten naar de index in cells.
        val cellIds: Map<Cell, Int> =
            // Koppel iedere cel aan zijn nulgebaseerde globale celnummer binnen dit grid.
            cells.withIndex().associate { (id, cell) -> cell to id }

        // Maak per celnummer een overgangstabel met een bestemming voor alle vier richtingen.
        val transitions: List<Map<Direction, Int>> = cells.mapIndexed { id, cell ->
            // Koppel iedere richting aan de buurcoordinaten die daarbij horen.
            cell.neighboursWithDirection().associate { (neighbor, direction) ->
                // Ga naar het buurcelnummer als die begaanbaar is; blijf anders op het huidige celnummer staan.
                direction to (cellIds[neighbor] ?: id)
            }
        }
    }
}

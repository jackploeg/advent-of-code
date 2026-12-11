package nl.jackploeg.aoc._2026.calendar.day10

import nl.jackploeg.aoc.grid.Direction

// Bereken gezamenlijke afstanden voor twee robots die steeds dezelfde instructie krijgen.
// Deze tabellen leveren noodzakelijke voorwaarden voor de volledige groep, geen zelfstandige oplossing voor alle robots.
internal class BroadcastPairDistances(
    // Bewaar het nummer van de eerste robot in de regio.
    val firstRobot: Int,
    // Bewaar het nummer van de tweede robot in de regio.
    val secondRobot: Int,
    // Bewaar de globale celnummers die de eerste robot afzonderlijk kan bereiken.
    private val firstCells: List<Int>,
    // Bewaar de globale celnummers die de tweede robot afzonderlijk kan bereiken.
    private val secondCells: List<Int>,
    // Ontvang de vaste overgangstabel van het hele grid, met globale celnummers.
    transitions: List<Map<Direction, Int>>,
    // Ontvang het globale celnummer waarop de eerste robot begint.
    firstStart: Int,
    // Ontvang het globale celnummer waarop de tweede robot begint.
    secondStart: Int,
    // Ontvang de globale celnummers van alle shelters in de regio.
    shelters: Set<Int>,
) {
    // Vertaal de globale cellen van de eerste robot naar compacte lokale indices vanaf nul.
    private val firstIds = firstCells.withIndex().associate { (index, cell) -> cell to index }
    // Maak dezelfde lokale nummering voor de cellen van de tweede robot.
    private val secondIds = secondCells.withIndex().associate { (index, cell) -> cell to index }
    // Vertaal de bewegingen van de eerste robot naar zijn lokale celnummers.
    private val firstMoves = moves(firstCells, firstIds, transitions)
    // Vertaal de bewegingen van de tweede robot naar zijn eigen lokale celnummers.
    private val secondMoves = moves(secondCells, secondIds, transitions)
    // Een gezamenlijke toestand is een paar lokale posities; reserveer ruimte voor alle combinaties.
    private val stateCount = firstCells.size * secondCells.size
    // Pak de twee lokale startposities in een index: eerste positie * aantal tweede cellen + tweede positie.
    private val start = firstIds.getValue(firstStart) * secondCells.size + secondIds.getValue(secondStart)
    // Bereken met BFS de minimale afstand vanaf de gezamenlijke start naar iedere paartoestand.
    private val fromStart = distancesFromStart()
    // Bereken met een omgekeerde BFS de minimale afstand van iedere paartoestand naar twee verschillende shelters.
    private val toShelters = distancesToShelters(shelters)

    // Dit paar kan nooit sneller klaar zijn dan zijn eigen kortste gezamenlijke route.
    val lowerBound: Int
        // Lees die minimale afstand uit voor de gezamenlijke start; Int.MAX_VALUE betekent dat er geen route bestaat.
        get() = toShelters[start]

    // Verzamel per tijdstip de paartoestanden die de afstandsondergrenzen nog toelaten voor deze reekslengte.
    fun candidatesByStep(steps: Int): Array<MutableList<Pair<Int, Int>>> {
        // Maak een kandidatenlijst voor de startpositie en voor ieder tijdstip na een instructie.
        val result = Array(steps + 1) { mutableListOf<Pair<Int, Int>>() }
        // Bekijk alle combinaties van een lokale positie van de eerste robot en een van de tweede.
        for (state in 0 until stateCount) {
            // Met minder dan dit aantal instructies kan het paar deze toestand nog niet bereikt hebben.
            val firstStep = fromStart[state]
            // Na dit tijdstip blijven te weinig instructies over om vanuit deze toestand twee shelters te bereiken.
            val lastStep = steps - toShelters[state]
            // Sla onbereikbare toestanden en toestanden zonder passend tijdsinterval over.
            if (firstStep > lastStep) continue
            // Pak de lokale posities uit en vertaal ze terug naar het paar globale celnummers dat Z3 gebruikt.
            val cells = firstCells[state / secondCells.size] to secondCells[state % secondCells.size]
            // Voeg het paar toe op alle tijdstippen die de ondergrenzen niet uitsluiten.
            // De precieze uitvoerbaarheid op zo een tijdstip wordt daarna door de bewegingsregels in Z3 gecontroleerd.
            for (step in firstStep..lastStep) result[step].add(cells)
        }
        // Geef de kandidaten per tijdstip terug aan het Z3-model.
        return result
    }

    // Voer BFS uit op de gezamenlijke toestandsruimte van dit robotpaar.
    private fun distancesFromStart(): IntArray {
        // Begin met alle toestanden als onbereikbaar; iedere index hoort bij een paar lokale posities.
        val distances = IntArray(stateCount) { Int.MAX_VALUE }
        // Gebruik een vaste FIFO-array; iedere toestand komt hoogstens eenmaal in de wachtrij.
        val queue = IntArray(stateCount)
        // Bewaar de index van de eerstvolgende toestand die uit de wachtrij moet worden gehaald.
        var head = 0
        // Bewaar de eerstvolgende vrije plek achteraan de wachtrij.
        var tail = 0
        // De gezamenlijke start is zonder instructies bereikbaar.
        distances[start] = 0
        // Plaats de start in de wachtrij en schuif de schrijfindex een plek op.
        queue[tail++] = start
        // Ga door zolang er ontdekte toestanden zijn die nog niet zijn verwerkt.
        while (head < tail) {
            // Neem de oudste toestand uit de wachtrij en schuif de leesindex een plek op.
            val state = queue[head++]
            // Gehele deling haalt de lokale positie van de eerste robot uit de verpakte toestand.
            val first = state / secondCells.size
            // De rest van die deling levert de lokale positie van de tweede robot.
            val second = state % secondCells.size
            // Bekijk elk van de vier mogelijke gedeelde instructienummers.
            for (direction in Direction.entries.indices) {
                // Beweeg beide robots met dezelfde instructie en pak hun nieuwe lokale posities weer in een toestandsindex.
                val next = firstMoves[first][direction] * secondCells.size + secondMoves[second][direction]
                // Verwerk een volgende toestand alleen bij de eerste ontdekking; BFS vindt hem dan op minimale afstand.
                if (distances[next] == Int.MAX_VALUE) {
                    // Een gedeelde instructie kost een stap, ongeacht of een of beide robots daardoor werkelijk bewegen.
                    distances[next] = distances[state] + 1
                    // Bewaar de nieuw ontdekte toestand achteraan de wachtrij.
                    queue[tail++] = next
                }
            }
        }
        // Geef de kortste afstanden terug; onbereikbare toestanden houden Int.MAX_VALUE.
        return distances
    }

    // Zoek achteruit vanaf alle geldige eindtoestanden om afstanden naar een shelterpaar te berekenen.
    private fun distancesToShelters(shelters: Set<Int>): IntArray {
        // Zoek per richting en bestemming alle mogelijke vorige posities van de eerste robot.
        val firstPredecessors = predecessors(firstMoves)
        // Maak dezelfde omgekeerde overgangstabel voor de tweede robot.
        val secondPredecessors = predecessors(secondMoves)
        // Begin met alle toestanden als onbereikbaar; iedere index hoort bij een paar lokale posities.
        val distances = IntArray(stateCount) { Int.MAX_VALUE }
        // Gebruik een vaste FIFO-array; iedere toestand komt hoogstens eenmaal in de wachtrij.
        val queue = IntArray(stateCount)
        // Bewaar de index van de eerstvolgende toestand die uit de wachtrij moet worden gehaald.
        var head = 0
        // Bewaar de eerstvolgende vrije plek achteraan de wachtrij.
        var tail = 0
        // Neem iedere lokale positie van de eerste robot die op een shelter ligt.
        firstCells.indices.filter { firstCells[it] in shelters }.forEach { first ->
            // Combineer die met iedere shelterpositie die de tweede robot kan bereiken.
            secondCells.indices.filter { secondCells[it] in shelters }.forEach { second ->
                // Sta alleen eindtoestanden toe waarin de twee robots verschillende globale sheltercellen gebruiken.
                if (firstCells[first] != secondCells[second]) {
                    // Pak dit paar shelterposities in een gezamenlijke toestandsindex.
                    val state = first * secondCells.size + second
                    // Begin bij iedere geldige eindtoestand op afstand nul; de BFS zoekt vanaf alle doelen tegelijk.
                    distances[state] = 0
                    // Zet deze eindtoestand als startpunt van de omgekeerde BFS in de wachtrij.
                    queue[tail++] = state
                }
            }
        }
        // Ga door zolang er ontdekte toestanden zijn die nog niet zijn verwerkt.
        while (head < tail) {
            // Neem de oudste toestand uit de wachtrij en schuif de leesindex een plek op.
            val state = queue[head++]
            // Gehele deling haalt de lokale positie van de eerste robot uit de verpakte toestand.
            val first = state / secondCells.size
            // De rest van die deling levert de lokale positie van de tweede robot.
            val second = state % secondCells.size
            // Bekijk elk van de vier mogelijke gedeelde instructienummers.
            for (direction in Direction.entries.indices) {
                // Zoek alle eerste-robotposities die met deze instructie in de huidige eerste positie eindigen.
                for (previousFirst in firstPredecessors[direction][first]) {
                    // Combineer ze met de vorige tweede-robotposities voor precies dezelfde gedeelde instructie.
                    for (previousSecond in secondPredecessors[direction][second]) {
                        // Pak de twee voorgangers samen in een index van een vorige paartoestand.
                        val previous = previousFirst * secondCells.size + previousSecond
                        // Werk deze voorganger alleen uit als hij nog geen kortste afstand naar een doel heeft.
                        if (distances[previous] == Int.MAX_VALUE) {
                            // Vanuit de voorganger brengt een instructie het paar naar de huidige toestand, dus komt er een stap bij.
                            distances[previous] = distances[state] + 1
                            // Zet de ontdekte voorganger achteraan de wachtrij om ook diens voorgangers te onderzoeken.
                            queue[tail++] = previous
                        }
                    }
                }
            }
        }
        // Geef de kortste afstanden terug; onbereikbare toestanden houden Int.MAX_VALUE.
        return distances
    }

    // Zet de globale overgangstabel om naar een compacte lokale tabel voor een robot.
    private fun moves(cells: List<Int>, ids: Map<Int, Int>, transitions: List<Map<Direction, Int>>): Array<IntArray> =
        // Maak een tabelrij voor iedere lokale broncel van deze robot.
        Array(cells.size) { cell ->
            // Reserveer een bestemming per richting, in dezelfde volgorde als Direction.entries.
            IntArray(Direction.entries.size) { direction ->
                // Vertaal lokale bron naar globale bron, zoek de globale bestemming en vertaal die terug naar een lokale index.
                ids.getValue(transitions[cells[cell]].getValue(Direction.entries[direction]))
            }
        }

    // Keer bewegingen om: resultaat[richting][bestemming] bevat alle mogelijke broncellen.
    private fun predecessors(moves: Array<IntArray>): Array<Array<MutableList<Int>>> {
        // Maak voor iedere richting en iedere lokale bestemming een lege lijst voorgangers.
        val result = Array(Direction.entries.size) { Array(moves.size) { mutableListOf<Int>() } }
        // Doorloop alle lokale broncellen met hun vier bestemmingen.
        moves.forEachIndexed { cell, directions ->
            // Registreer de broncel bij deze richting en bestemming; ook tegen een muur blijven staan is een geldige overgang.
            directions.forEachIndexed { direction, destination -> result[direction][destination].add(cell) }
        }
        // Geef de kandidaten per tijdstip terug aan het Z3-model.
        return result
    }
}

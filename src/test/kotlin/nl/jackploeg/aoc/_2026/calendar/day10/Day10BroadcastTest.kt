package nl.jackploeg.aoc._2026.calendar.day10

import java.nio.file.Files
import java.nio.file.Path
import nl.jackploeg.aoc.generators.InputGenerator.InputGeneratorFactory
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

// Controleer enkele kleine broadcastgevallen waarvan de minimale instructiereeks direct te begrijpen is.
internal class Day10BroadcastTest {
    @TempDir
    // Gebruik de tijdelijke map die JUnit voor deze test beschikbaar stelt.
    lateinit var directory: Path

    // Maak de dagklasse rechtstreeks aan met een inputfactory.
    private val day10 = Day10(InputGeneratorFactory())

    @Test
    // Controleer dat een gedeelde instructie beide robots aanstuurt, terwijl een muur een robot laat wachten.
    fun robotsShareInstructionsAndWaitAtWalls() {
        // Maak twee gescheiden gangen: de bovenste robot heeft twee stappen naar rechts nodig, de onderste maar een.
        val filename = input("@.S", "###", "@S#")

        // Twee keer rechts brengt beide robots naar een shelter; de onderste blijft bij de tweede instructie tegen de muur staan.
        assertEquals(2L, day10.partTwo(filename))
    }

    @Test
    // Controleer dat een robot tussentijds een shelter mag verlaten om later samen met de andere robot klaar te zijn.
    fun robotsCanLeaveSheltersBeforeTheFinalStep() {
        // Maak twee gangen waarin de robots aan tegenovergestelde uiteinden beginnen en beide in het midden moeten eindigen.
        val filename = input("@S.", "###", ".S@")

        // De kortste reeks telt drie instructies, bijvoorbeeld RRL; de bovenste robot verlaat daarbij tijdelijk zijn shelter.
        assertEquals(3L, day10.partTwo(filename))
    }

    @Test
    // Controleer dat een onbereikbare shelter meteen een fout oplevert in plaats van onbeperkt langer te zoeken.
    fun rejectsAnUnreachableShelter() {
        // Zet een muur tussen de enige robot en de enige shelter.
        val filename = input("@#S")

        // Verwacht de fout die bij het berekenen van de bereikbare shelters wordt gemeld.
        assertThrows(IllegalStateException::class.java) { day10.partTwo(filename) }
    }

    // Schrijf de opgegeven gridregels naar een tijdelijk invoerbestand voor een test.
    private fun input(vararg rows: String): String {
        // Kies de bestandsnaam binnen de tijdelijke testmap.
        val path = directory.resolve("region.input")
        // Zet de gridregels met regeleinden achter elkaar en schrijf ze naar het bestand.
        Files.writeString(path, rows.joinToString("\n"))
        // Geef de bestandsnaam terug in het formaat dat partTwo verwacht.
        return path.toString()
    }
}

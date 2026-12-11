package nl.jackploeg.aoc._2026.calendar.day10

import javax.inject.Inject

import nl.jackploeg.aoc._2026.DaggerTestDayComponent
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

// Controleer beide puzzeldelen met de voorbeeldinvoer en met de volledige invoer.
internal class Day10Test {
  @Inject
  // Laat dependency injection voor iedere test een Day10-instantie beschikbaar maken.
  lateinit var day10: Day10

  @BeforeEach
  // Initialiseer de dependencies voordat de afzonderlijke test wordt uitgevoerd.
  fun setup() {
    // Maak de Dagger-testcomponent en vul daarmee het day10-veld van deze testklasse.
    DaggerTestDayComponent.create().inject(this)
  }

  @Test
  // Controleer de berekening met individuele robotinstructies op het voorbeeld.
  fun testDay10PartOneTestInput() {
    // Verwacht het voorbeeldproduct 28 * 36 * 48 = 48384.
    assertEquals(48384, day10.partOne(DAY_10_TEST))
  }

  @Test
  // Controleer de minimale aantallen gedeelde instructies voor de drie voorbeeldregios.
  fun testDay10PartTwoTestInput() {
    // Verwacht het voorbeeldproduct 21 * 16 * 34 = 11424.
    assertEquals(11424L, day10.partTwo(DAY_10_TEST))
  }

  @Test
  // Controleer het eerste puzzeldeel op de volledige invoer.
  fun testDay10PartOne() {
    // Vergelijk het product van de individuele regiototalen met het bekende antwoord voor deze invoer.
    assertEquals(53528903680, day10.partOne(DAY_10))
  }

  @Test
  // Controleer de Z3-oplossing voor alle regios uit de volledige invoer.
  fun testDay10PartTwo() {
    // Verwacht het onafhankelijk gecontroleerde product 35 * 26 * 29 * 83 * 540 = 1182799800.
    assertEquals(1182799800L, day10.partTwo(DAY_10))
  }

  // Bewaar de gedeelde invoerpaden op een plek voor alle tests in deze klasse.
  companion object {
    // Dit bestand bevat de volledige puzzelinvoer.
    private const val DAY_10: String = "advent-of-code-input/2026/day10.input"

    // Dit bestand bevat de drie regios uit het voorbeeld van de opgave.
    private const val DAY_10_TEST: String = "advent-of-code-input/2026/day10.test"
  }
}

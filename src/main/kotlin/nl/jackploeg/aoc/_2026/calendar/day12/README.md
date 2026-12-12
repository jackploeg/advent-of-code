# Day 12: Unfathomable Workshop

[Opgave](https://adventofcode.com/2026/day/12) · [Implementatie](Day12.kt)

## Het idee

De workshop begint als het recursieve template van room `T`. Een recursieve room bevat een vierkant raster van andere rooms. Na acht extra uitbreidingen wordt iedere overgebleven room als een gewoon muurgrid neergezet. Voor de echte input zou het uiteindelijke grid `19^10 × 19^10` vakjes bevatten; dat grid bouwen we niet.

We vatten iedere room samen met afstanden tussen zijn vier deuren: links (`L`), rechts (`R`), boven (`U`) en onder (`D`). Van de twaalf gerichte combinaties zijn er zes uniek, omdat dezelfde weg ook teruggelopen kan worden. Een onbereikbaar paar krijgt afstand `INFINITY`.

## 1. Gewone rooms

In `mundaneDistances` start een BFS bij iedere deur op het muurgrid. Die berekent de kortste afstand tot de andere drie deuren.

Een verkort Kotlin-voorbeeld van BFS op een vierkant muurgrid (`start` en `doel` zijn vaknummers):

```kotlin
fun bfs(grid: List<String>, start: Int, doel: Int): Int {
    val size = grid.size
    val afstand = IntArray(size * size) { -1 }
    val wachtrij = ArrayDeque<Int>()
    afstand[start] = 0
    wachtrij.add(start)

    while (wachtrij.isNotEmpty()) {
        val huidig = wachtrij.removeFirst()
        val rij = huidig / size
        val kolom = huidig % size

        for ((dr, dc) in listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)) {
            val nieuweRij = rij + dr
            val nieuweKolom = kolom + dc
            if (nieuweRij !in grid.indices || nieuweKolom !in grid.indices) continue
            if (grid[nieuweRij][nieuweKolom] != '.') continue

            val buur = nieuweRij * size + nieuweKolom
            if (afstand[buur] != -1) continue
            afstand[buur] = afstand[huidig] + 1
            wachtrij.add(buur)
        }
    }
    return afstand[doel] // -1 betekent onbereikbaar
}
```

De wachtrij verwerkt eerst alle vakjes op afstand 1, daarna die op afstand 2, enzovoort. Dit werkt omdat elke stap binnen het grid precies 1 kost. Een room met alleen een verbinding tussen links en rechts krijgt bijvoorbeeld:

| Van / naar | L | R | U | D |
| --- | ---: | ---: | ---: | ---: |
| L | 0 | 6 | ∞ | ∞ |
| R | 6 | 0 | ∞ | ∞ |
| U | ∞ | ∞ | 0 | ∞ |
| D | ∞ | ∞ | ∞ | 0 |

De getallen tellen stappen **tussen de deurvakjes binnen dezelfde room**. De stap naar een aangrenzende room zit er nog niet in.

## 2. Twee rooms naast elkaar

Stel dat room `A` links van room `B` ligt, met `A: L→R = 6` en `B: L→R = 5`. Beide rooms krijgen vier deurknopen. Hun binnendeuren worden verbonden met de bekende afstanden; daarnaast komt precies één verbinding tussen hun aangrenzende deuren:

```text
A.L ──6── A.R ──1── B.L ──5── B.R
```

De verbinding `A.R → B.L` kost één stap, omdat het aangrenzende deurvakjes zijn. Dijkstra vindt vanaf `A.L` achtereenvolgens `A.R` op afstand 6, `B.L` op 7 en `B.R` op 12. De knopen `A.U`, `A.D`, `B.U` en `B.D` blijven in de graaf; in een groter blok kan een route via die deuren afbuigen.

## 3. Een compleet recursief blok samenvatten

`expandedDistances` doet hetzelfde voor het hele template. Bij de echte input zijn dat `19 × 19` onderliggende rooms en dus `19 × 19 × 4 = 1444` deurknopen. Voor elke onderliggende room gebruikt het de afstandentabel uit de vorige ronde. Aangrenzende deurknopen krijgen een verbinding met gewicht 1.

De verbindingen in deze graaf hebben verschillende gewichten. Een verkort Kotlin-voorbeeld van Dijkstra laat zien hoe de kortste afstand wordt gevonden:

```kotlin
data class Verbinding(val naar: Int, val kosten: Long)
data class Bezoek(val knoop: Int, val afstand: Long)

fun dijkstra(graaf: List<List<Verbinding>>, start: Int, doel: Int): Long {
    val afstand = LongArray(graaf.size) { Long.MAX_VALUE }
    val wachtrij = java.util.PriorityQueue(compareBy<Bezoek> { it.afstand })
    afstand[start] = 0
    wachtrij.add(Bezoek(start, 0))

    while (wachtrij.isNotEmpty()) {
        val (huidig, huidigAfstand) = wachtrij.remove()
        if (huidigAfstand != afstand[huidig]) continue

        for (verbinding in graaf[huidig]) {
            val kandidaat = huidigAfstand + verbinding.kosten
            if (kandidaat < afstand[verbinding.naar]) {
                afstand[verbinding.naar] = kandidaat
                wachtrij.add(Bezoek(verbinding.naar, kandidaat))
            }
        }
    }
    return afstand[doel] // Long.MAX_VALUE betekent onbereikbaar
}
```

De prioriteitswachtrij kiest steeds de knoop met de kleinste **totale afstand**. De controle na `remove()` slaat oudere vermeldingen over wanneer dezelfde knoop later via een kortere route is gevonden.

Vervolgens draait Dijkstra vanaf elk van de vier **middelste buitendeuren** van het blok. Het bewaart alleen de kortste afstanden tussen die vier deuren. Bij het 5×5 voorbeeld uit de opgave geeft de eerste samenstelling voor `T`:

| Van / naar | L | R | U | D |
| --- | ---: | ---: | ---: | ---: |
| L | 0 | **40** | ∞ | ∞ |
| R | **40** | 0 | ∞ | ∞ |
| U | ∞ | ∞ | 0 | ∞ |
| D | ∞ | ∞ | ∞ | 0 |

De 25 gewone rooms van dat template vormen samen een `25 × 25` muurgrid. De waarde 40 is de kortste route van de linker- naar de rechterrand van dat grid.

## 4. Die tabel in de volgende ronde gebruiken

Na één ronde heeft elk roomtype uit het voorbeeld een eigen tabel. Enkele afstanden daaruit zijn `T: L→R = 40`, `t: L→D = 24`, `t: U→R = 24`, `2: L→U = 24` en `2: D→R = 24`.

Het template van `T` wordt opnieuw gebruikt, maar iedere letter stelt nu een **heel 25×25 blok** voor. Dijkstra begint bij de middelste buitendeur links, `T(2,0).L`, op afstand 0. De route buigt omlaag bij de eerste `t` en komt via twee `2`-blokken weer omhoog:

```text
rij 2:  T(2,0) → T(2,1) → t(2,2)       2(2,3) → T(2,4)
                              ↓            ↑
rij 3:                    t(3,2) → 2(3,3)
```

De tabel volgt de deurknopen op een kortste route. Binnen een blok gebruikt Dijkstra de afstand uit de vorige ronde; oversteken naar een buurblok kost steeds 1. Dijkstra kan tussendoor ook andere kandidaten bekijken, maar bewaart per deur alleen de laagste gevonden totale afstand.

| Deurknoop op de route | Verbinding vanaf vorige knoop | Totale afstand |
| --- | ---: | ---: |
| `T(2,0).L` | start | 0 |
| `T(2,0).R` | binnen `T`: +40 | 40 |
| `T(2,1).L` | oversteken: +1 | 41 |
| `T(2,1).R` | binnen `T`: +40 | 81 |
| `t(2,2).L` | oversteken: +1 | 82 |
| `t(2,2).D` | binnen `t`: +24 | 106 |
| `t(3,2).U` | oversteken: +1 | 107 |
| `t(3,2).R` | binnen `t`: +24 | 131 |
| `2(3,3).L` | oversteken: +1 | 132 |
| `2(3,3).U` | binnen `2`: +24 | 156 |
| `2(2,3).D` | oversteken: +1 | 157 |
| `2(2,3).R` | binnen `2`: +24 | 181 |
| `T(2,4).L` | oversteken: +1 | 182 |
| `T(2,4).R` | binnen `T`: +40 | **222** |

De omweg via rij 3 is nodig omdat `t(2,2)` geen L→R-verbinding heeft. De zeven deelroutes kosten samen `40 + 40 + 24 + 24 + 24 + 24 + 40 = 216`; zes oversteken brengen het totaal op **222**. Dat wordt de nieuwe L→R-afstand voor het hele blok `T`. Een gewone BFS op het volledig gebouwde `125 × 125` voorbeeldgrid geeft dezelfde uitkomst.

## Waarom de overige randopeningen wegvallen

Een uitgebreid blok heeft fysiek meer openingen langs zijn rand dan alleen de vier middelste. Voor deze input kan iedere **niet-middelste** randopening binnen het blok echter geen andere randopening bereiken. Zo'n pad loopt dood: wie daar binnenkomt, kan alleen via dezelfde opening terug. Dat kan een kortste route niet verbeteren, want alle stappen hebben een positieve lengte.

De code controleert dit met verbonden componenten in `expandedDistances`: een component mag meerdere randopeningen bevatten als die allemaal tot de vier middelste behoren; iedere andere component mag hoogstens één randopening hebben. Dezelfde eigenschap geldt dan bij de volgende recursieronde. Dit is een eigenschap van de meegeleverde input, geen algemene regel voor willekeurige templates. Als de controle faalt, kan de vier-deurensamenvatting niet veilig gebruikt worden en stopt de berekening.

`shortestPath` berekent eerst de tabellen voor gewone rooms en voert daarna `expansions + 1` samenstellingen uit: de initiële recursieve deployment plus de gevraagde extra uitbreidingen. Voor part one zijn dat negen samenstellingen. De afstanden worden als `Long` bewaard; alleen de tabellen van de vorige ronde zijn nodig.

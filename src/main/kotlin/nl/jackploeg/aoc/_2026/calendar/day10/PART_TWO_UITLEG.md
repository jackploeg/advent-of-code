# Day 10 (2026): uitleg van `partTwo`

## Wat wordt berekend?

Een invoerbestand bevat een of meer regio's. In iedere regio krijgen alle robots (`@`) op elk tijdstip **dezelfde** instructie: omhoog, omlaag, rechts of links. Een robot die tegen een muur (`#`) loopt, blijft staan. Na de laatste instructie moet iedere robot op een **andere** shelter (`S`) staan. Een robot mag onderweg een shelter weer verlaten.

`partTwo` zoekt per regio de kortste gedeelde instructiereeks en vermenigvuldigt de gevonden lengtes. Voor de drie regio's uit het voorbeeld is dat `21 × 16 × 34 = 11424`.

## Hoe werkt de implementatie?

1. `readRegions` leest ieder blok tussen lege regels als een regio. `Region` geeft iedere begaanbare cel een nummer en maakt voor elke cel en richting een overgang: bestemming of, bij een muur, de huidige cel.
2. Gewone BFS berekent per robot de minimale afstand vanaf zijn start naar iedere bereikbare cel en vanaf iedere cel naar de dichtstbijzijnde shelter. De grootste minimale robotafstand is een ondergrens voor de reeks.
3. `BroadcastPairDistances` voert ook BFS uit in een toestandsruimte van **twee robotposities tegelijk**. Een overgang verplaatst beide robots volgens dezelfde instructie. De kortste afstand van de gezamenlijke start naar twee verschillende shelters geeft een sterkere ondergrens. Als een paar geen oplossing heeft, kan de hele regio geen oplossing hebben.
4. Vanaf de grootste ondergrens bouwt `minimumBroadcastSteps` een Z3-model op. Per tijdstap is er één instructievariabele die alle robots delen. Iedere robot heeft eigen positievariabelen. De bewegingsvoorwaarden koppelen de posities via `next(vorigePositie, instructie)`.
5. Voor een te proberen lengte voegt de code tijdelijk voorwaarden toe: alleen nog haalbare tussenposities, alle eindposities op shelters en onderling verschillende eindposities. Bij `UNSAT` verwijdert `solver.pop()` die tijdelijke voorwaarden, voegt één tijdstap toe en probeert het opnieuw. Bij `SAT` print hij een gevonden reeks en geeft de lengte terug. Bij `UNKNOWN` stopt hij met een foutmelding.

De eerste gevonden lengte is minimaal: kortere lengtes zijn uitgesloten door de BFS-ondergrens of door eerdere `UNSAT`-uitkomsten.

## Klein voorbeeld: samen naar de shelters

```text
@.S
###
@S#
```

De bovenste robot heeft twee stappen naar rechts nodig; de onderste één. De ondergrens is dus 2. Z3 vindt `RR`: bij de tweede `R` loopt de onderste robot tegen de muur en blijft op zijn shelter staan. De uitkomst voor deze regio is `2`.

## Voorbeeld met `UNSAT` bij lengte 4 en `SAT` bij lengte 5

```text
@S##
####
@.S.
####
..S@
```

De drie robots zitten in afzonderlijke horizontale gangen. Noem ze van boven naar beneden A, B en C. Alleen de begaanbare cellen krijgen een nummer:

```text
0 1 # #       A: start 0, shelter 1
# # # #
2 3 4 5       B: start 2, shelter 4
# # # #
6 7 8 9       C: start 9, shelter 8
```

Individueel hebben A, B en C respectievelijk minstens 1, 2 en 1 stap nodig. De BFS voor de paren A-B, A-C en B-C vindt ondergrenzen 2, 3 en 4. Daarom begint Z3 bij lengte **4**.

### Welke Z3-variabelen en voorwaarden ontstaan?

Er zijn 10 begaanbare cellen. Celnummer en positie zijn daarom bitvectoren van 4 bits. Een instructie is een bitvector van 2 bits, met de `Direction`-volgorde `N=0`, `S=1`, `R=2`, `L=3`.

Z3 krijgt een functie `next(cel, richting)` en 40 vaste gelijkheden: één voor elk van de 10 cellen en elk van de 4 richtingen. Bijvoorbeeld:

```text
next(0, R) = 1      next(1, R) = 1  // muur: blijven staan
next(1, L) = 0
next(2, R) = 3      next(3, R) = 4
next(9, L) = 8      next(8, L) = 7
```

Bij lengte 4 maakt de code gedeelde instructievariabelen `i₀` tot en met `i₃`. Voor iedere robot `r` zijn er positievariabelen `p(r,0)` tot en met `p(r,4)`. De start staat vast: `p(A,0)=0`, `p(B,0)=2`, `p(C,0)=9`. Voor iedere robot en stap gelden:

```text
p(r,t+1) = next(p(r,t), iₜ)
0 ≤ p(r,t+1) < 10
```

De eindvoorwaarden eisen voor elke robot een sheltercel (`1`, `4` of `8`) en bovendien `distinct(p(A,4), p(B,4), p(C,4))`. Doordat de gangen gescheiden zijn, komt dit hier neer op de eindposities `1`, `4` en `8` voor respectievelijk A, B en C.

### Hoe beperken de BFS-afstanden de posities?

Voor een reeks van lengte `L` mag een robot op tijdstip `t` alleen op een cel staan als:

```text
afstand vanaf de start ≤ t
afstand naar de dichtstbijzijnde shelter ≤ L − t
```

Bij `L=4` levert dat per robot de volgende kandidaatcellen op:

| Tijdstip | A | B | C |
| --- | --- | --- | --- |
| 0 | `{0}` | `{2}` | `{9}` |
| 1 | `{0, 1}` | `{2, 3}` | `{8, 9}` |
| 2 | `{0, 1}` | `{2, 3, 4}` | `{7, 8, 9}` |
| 3 | `{0, 1}` | `{3, 4, 5}` | `{7, 8, 9}` |
| 4 | `{1}` | `{4}` | `{8}` |

Zo kan B op tijdstip 3 niet meer op cel 2 staan: vanaf daar zijn nog minstens twee stappen nodig, terwijl er maar één over is. Z3 krijgt onder meer de voorwaarde `p(B,3)=3 ∨ p(B,3)=4 ∨ p(B,3)=5`.

De BFS voor een robotpaar is scherper. Die gebruikt afstanden in gezamenlijke toestanden `(positie B, positie C)` en houdt er dus rekening mee dat de robots **dezelfde** richting krijgen. Bij lengte 4 blijven voor B en C alleen deze gezamenlijke posities over:

| Tijdstip | Paar `(B, C)` |
| --- | --- |
| 0 | `(2, 9)` |
| 1 | `(3, 9)` |
| 2 | `(4, 9)` |
| 3 | `(5, 9)` |
| 4 | `(4, 8)` |

Deze rij dwingt `RRRL` af. B en C eindigen daarmee goed, maar A gaat van 0 naar 1 en bij de laatste `L` terug naar 0. De eindvoorwaarde voor A is onmogelijk: Z3 geeft **`UNSAT`**.

De code verwijdert de tijdelijke voorwaarden van deze poging, voegt `i₄` en een nieuwe positie per robot toe, en probeert lengte 5. Dan kan Z3 bijvoorbeeld `LLLRR` kiezen:

| Moment | A | B | C |
| --- | ---: | ---: | ---: |
| Start | 0 | 2 | 9 |
| Na `L` | 0 | 2 | 8 |
| Na `LL` | 0 | 2 | 7 |
| Na `LLL` | 0 | 2 | 6 |
| Na `LLLR` | 1 | 3 | 7 |
| Na `LLLRR` | 1 (`S`) | 4 (`S`) | 8 (`S`) |

Alle drie staan nu op verschillende shelters. Z3 geeft **`SAT`**; omdat lengte 4 onmogelijk is en de ondergrens kortere lengtes uitsluit, is 5 minimaal.

## Code

- [`Day10.kt`](Day10.kt): regio's, BFS-afstanden, Z3-model en het product in `partTwo`.
- [`BroadcastPairDistances.kt`](BroadcastPairDistances.kt): BFS in de gezamenlijke toestandsruimte van twee robots.
- [`Day10BroadcastTest.kt`](../../../../../../../../test/kotlin/nl/jackploeg/aoc/_2026/calendar/day10/Day10BroadcastTest.kt): onder meer het kleine `RR`-voorbeeld.

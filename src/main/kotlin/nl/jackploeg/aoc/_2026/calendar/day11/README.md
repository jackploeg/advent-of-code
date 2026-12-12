## [](https://adventofcode.com/2026/day/11)

## Hoe `partTwo` terugrekent

`partTwo` zoekt alle mogelijke beginwaarden die na alle instructies op `2026` uitkomen. De functie begint daarom met het bereik `2026..2026` en loopt de instructies in omgekeerde volgorde door.

Een bereik zoals `100..200` vertegenwoordigt alle 101 gehele getallen van 100 tot en met 200. Zo hoeven die waarden niet afzonderlijk in een `Set` te staan. Na de laatste instructie telt `partTwo` hoeveel getallen in de overgebleven bereiken zitten. Elke beginwaarde telt dan één keer.

### Wat `evalReverse` doet

Voor elk mogelijk uitvoerbereik zoekt `evalReverse` de bijbehorende invoer:

- Bij `acc = acc + 10` wordt uitvoer `100..200` terugvertaald naar invoer `90..190`.
- Bij `acc = 500 - acc` wordt uitvoer `100..200` terugvertaald naar `300..400`. De volgorde keert hierbij om.
- Bij een `if` kunnen twee routes bestaan: de bewerking is uitgevoerd, of de invoer is onveranderd gebleven. Voor beide routes houdt `evalReverse` alleen waarden over die aan de voorwaarde voor die route voldoen.

Neem bijvoorbeeld:

```text
acc = acc + 10 if acc < 100
```

Voor uitvoer `95..105` zijn er twee mogelijke invoerbereiken:

| Route | Berekening | Geldige invoer |
| --- | --- | --- |
| Optelling uitgevoerd | `95..105` min 10 geeft `85..95` | `85..95`, want deze waarden zijn kleiner dan 100 |
| Optelling overgeslagen | Invoer blijft gelijk aan uitvoer | `100..105`, want deze waarden zijn minstens 100 |

`evalReverse` geeft dus `85..95` en `100..105` terug. De `if` wordt op de **invoer** gecontroleerd. Zo wordt invoer `85` uitvoer `95`, terwijl invoer `100` onveranderd `100` blijft.

### Wat `mergeRanges` doet

Na elke terugrekenstap sorteert `mergeRanges` de bereiken en voegt overlappende of aangrenzende bereiken samen. Bijvoorbeeld:

```text
10..20, 18..25, 26..30, 40..45
```

`10..20` overlapt met `18..25`, en `26..30` sluit daar direct op aan. Het resultaat is:

```text
10..30, 40..45
```

Daardoor wordt een waarde die via meerdere routes mogelijk is maar één keer geteld.

### Hoe de `fold` de waarden doorgeeft

```kotlin
instructions.asReversed().fold(listOf(2026L..2026L)) { possibleOutputs, instruction ->
    mergeRanges(possibleOutputs.flatMap(instruction::evalReverse))
}
```

De `fold` begint met de gewenste eindwaarde. Bij elke instructie geeft `flatMap` **elk huidig bereik** door aan `evalReverse` en verzamelt alle mogelijke vorige bereiken. `mergeRanges` voegt die samen. De uitkomst wordt `possibleOutputs` voor de volgende instructie in omgekeerde volgorde.

Als concreet voorbeeld, neem deze instructies in voorwaartse volgorde:

```text
acc = 2100 - acc
acc = acc + 10 if acc < 2020
```

1. Begin achteraan met `[2026..2026]`.
2. De laatste instructie kan `2026` maken uit `2016` (optelling uitgevoerd) of uit `2026` (overgeslagen). Na de eerste terugrekenstap zijn de mogelijkheden `[2016..2016, 2026..2026]`.
3. De eerste instructie rekent beide mogelijkheden terug: `2100 - 2016 = 84` en `2100 - 2026 = 74`. De mogelijke beginwaarden zijn `[74..74, 84..84]`.

Dit voorbeeld heeft dus twee beginwaarden die op `2026` uitkomen.

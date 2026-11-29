package com.example.util

import java.time.LocalDate
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

object CodiceFiscaleEngine {

    private const val MONTHS_MAP = "ABCDEHLMPRST"
    private const val CHECK_ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"

    private val ODD_WEIGHTS = mapOf(
        '0' to 1, '1' to 0, '2' to 5, '3' to 7, '4' to 9,
        '5' to 13, '6' to 15, '7' to 17, '8' to 19, '9' to 21,
        'A' to 1, 'B' to 0, 'C' to 5, 'D' to 7, 'E' to 9,
        'F' to 13, 'G' to 15, 'H' to 17, 'I' to 19, 'J' to 21,
        'K' to 2, 'L' to 4, 'M' to 18, 'N' to 20, 'O' to 11,
        'P' to 3, 'Q' to 6, 'R' to 8, 'S' to 12, 'T' to 14,
        'U' to 16, 'V' to 10, 'W' to 22, 'X' to 25, 'Y' to 24,
        'Z' to 23
    )

    private val EVEN_WEIGHTS = mapOf(
        '0' to 0, '1' to 1, '2' to 2, '3' to 3, '4' to 4,
        '5' to 5, '6' to 6, '7' to 7, '8' to 8, '9' to 9,
        'A' to 0, 'B' to 1, 'C' to 2, 'D' to 3, 'E' to 4,
        'F' to 5, 'G' to 6, 'H' to 7, 'I' to 8, 'J' to 9,
        'K' to 10, 'L' to 11, 'M' to 12, 'N' to 13, 'O' to 14,
        'P' to 15, 'Q' to 16, 'R' to 17, 'S' to 18, 'T' to 19,
        'U' to 20, 'V' to 21, 'W' to 22, 'X' to 23, 'Y' to 24,
        'Z' to 25
    )

    // Nationwide Belfiore codes: all Italian provincial capitals + major cities + common foreign countries
    val COMUNI_BELFIORE: Map<String, String> = mapOf(
        "AGRIGENTO" to "A089", "ALESSANDRIA" to "A182", "ALTAMURA" to "A225", "ANCONA" to "A271",
        "ANDRIA" to "A285", "AOSTA" to "A326", "AREZZO" to "A390", "ASCOLI PICENO" to "A462",
        "ASTI" to "A479", "AVELLINO" to "A509", "BARI" to "A662", "BARLETTA" to "A669",
        "BELLUNO" to "A757", "BENEVENTO" to "A783", "BERGAMO" to "A794", "BIELLA" to "A859",
        "BITONTO" to "A893", "BOLOGNA" to "A944", "BOLZANO" to "A952", "BRESCIA" to "B157",
        "BRINDISI" to "B180", "CAGLIARI" to "B354", "CALTANISSETTA" to "B429", "CAMPOBASSO" to "B519",
        "CARBONIA" to "B745", "CASERTA" to "B963", "CATANIA" to "C351", "CATANZARO" to "C352",
        "CESENA" to "C573", "CHIETI" to "C632", "COMO" to "C933", "CORATO" to "C983",
        "COSENZA" to "D086", "CREMONA" to "D150", "CROTONE" to "D122", "CUNEO" to "D205",
        "ENNA" to "C342", "FASANO" to "D508", "FERMO" to "D542", "FERRARA" to "D548",
        "FIRENZE" to "D612", "FOGGIA" to "D643", "FORLI" to "D704", "FORLÌ" to "D704",
        "FROSINONE" to "D810", "GENOVA" to "D969", "GIOIA DEL COLLE" to "E038", "GORIZIA" to "E098",
        "GRAVINA IN PUGLIA" to "E155", "GROSSETO" to "E202", "IMPERIA" to "E290", "ISERNIA" to "E335",
        "L'AQUILA" to "A345", "LA SPEZIA" to "E463", "LATINA" to "E472", "LECCE" to "E506",
        "LECCO" to "E507", "LIVORNO" to "E625", "LODI" to "E648", "LUCCA" to "E715",
        "MACERATA" to "E783", "MANTOVA" to "E897", "MARTINA FRANCA" to "E986", "MASSA" to "F023",
        "MATERA" to "F052", "MESSINA" to "F158", "MILANO" to "F205", "MODENA" to "F257",
        "MODUGNO" to "F262", "MOLFETTA" to "F284", "MONOPOLI" to "F376", "MONZA" to "F704",
        "NAPOLI" to "F839", "NOVARA" to "F952", "NUORO" to "F979", "ORISTANO" to "G113",
        "OSTUNI" to "G187", "PADOVA" to "G224", "PALERMO" to "G273", "PARMA" to "G337",
        "PAVIA" to "G388", "PERUGIA" to "G478", "PESARO" to "G479", "PESCARA" to "G482",
        "PIACENZA" to "G535", "PISA" to "G702", "PISTOIA" to "G713", "PORDENONE" to "G888",
        "POTENZA" to "G942", "PRATO" to "G999", "RAGUSA" to "H163", "RAVENNA" to "H199",
        "REGGIO CALABRIA" to "H224", "REGGIO EMILIA" to "H223", "RIETI" to "H282", "RIMINI" to "H294",
        "ROMA" to "H501", "ROVIGO" to "H620", "SALERNO" to "H703", "SANREMO" to "I138",
        "SASSARI" to "I452", "SAVONA" to "I480", "SIENA" to "I726", "SIRACUSA" to "I754",
        "SONDRIO" to "I829", "TARANTO" to "L049", "TERAMO" to "L103", "TERNI" to "L117",
        "TORINO" to "L219", "TRANI" to "L328", "TRAPANI" to "L331", "TRENTO" to "L378",
        "TREVISO" to "L407", "TRIESTE" to "L424", "TRINITAPOLI" to "B915", "UDINE" to "L483",
        "VARESE" to "L682", "VENEZIA" to "L736", "VERBANIA" to "L746", "VERCELLI" to "L750",
        "VERONA" to "L781", "VIBO VALENTIA" to "F537", "VICENZA" to "L840", "VITERBO" to "M082",
        "FRANCIA" to "Z110", "GERMANIA" to "Z112", "LUSSEMBURGO" to "Z120", "REGNO UNITO" to "Z114",
        "SPAGNA" to "Z131", "SVIZZERA" to "Z133", "STATI UNITI" to "Z404", "ARGENTINA" to "Z600"
    )

    private fun extractLetters(input: String): Pair<String, String> {
        val clean = input.uppercase()
            .replace('À', 'A').replace('È', 'E').replace('É', 'E')
            .replace('Ì', 'I').replace('Ò', 'O').replace('Ù', 'U')
            .filter { it in 'A'..'Z' }
        val vowels = clean.filter { it in "AEIOU" }
        val consonants = clean.filter { it !in "AEIOU" }
        return consonants to vowels
    }

    private fun encodeSurname(surname: String): String {
        val (c, v) = extractLetters(surname)
        return (c + v + "XXX").take(3)
    }

    private fun encodeName(name: String): String {
        val (c, v) = extractLetters(name)
        return if (c.length >= 4) {
            "${c[0]}${c[2]}${c[3]}"
        } else {
            (c + v + "XXX").take(3)
        }
    }

    fun resolveBelfioreCode(comuneOrCode: String): String {
        val normalized = comuneOrCode.trim().uppercase()
        if (normalized.matches(Regex("^[A-Z]\\d{3}$"))) return normalized
        return COMUNI_BELFIORE[normalized]
            ?: COMUNI_BELFIORE.entries.firstOrNull { it.key.contains(normalized) && normalized.length >= 3 }?.value
            ?: ""
    }

    fun calculate(
        nome: String,
        cognome: String,
        birthDate: LocalDate,
        gender: String,
        comuneOrBelfiore: String
    ): Result<String> {
        if (nome.isBlank() || cognome.isBlank()) {
            return Result.failure(IllegalArgumentException("Nome e cognome obbligatori"))
        }
        val belfiore = resolveBelfioreCode(comuneOrBelfiore)
        if (belfiore.length != 4) {
            return Result.failure(IllegalArgumentException("Comune non trovato (inserisci il codice Belfiore es. A662)"))
        }

        val surnameCode = encodeSurname(cognome)
        val nameCode = encodeName(nome)
        val yearCode = "%02d".format(birthDate.year % 100)
        val monthCode = MONTHS_MAP[birthDate.monthValue - 1]
        val dayNum = if (gender.uppercase() == "F") birthDate.dayOfMonth + 40 else birthDate.dayOfMonth
        val dayCode = "%02d".format(dayNum)

        val partial = "$surnameCode$nameCode$yearCode$monthCode$dayCode$belfiore"
        var sum = 0
        partial.forEachIndexed { index, ch ->
            // 1-indexed odd/even in Italian specification
            sum += if ((index + 1) % 2 == 1) {
                ODD_WEIGHTS[ch] ?: 0
            } else {
                EVEN_WEIGHTS[ch] ?: 0
            }
        }
        val checkChar = CHECK_ALPHABET[sum % 26]
        return Result.success("$partial$checkChar")
    }
}

object PriceMath {
    data class NormalizedPrice(
        val unitPrice: Double,
        val displayLabel: String
    )

    fun normalize(prezzo: Double, qta: Double, unitKey: String): NormalizedPrice {
        val safeQty = if (qta <= 0.0) 1.0 else qta
        return when (unitKey.lowercase()) {
            "g" -> {
                val perKg = prezzo / (safeQty / 1000.0)
                NormalizedPrice(perKg, "%.2f €/kg".format(perKg))
            }
            "kg" -> {
                val perKg = prezzo / safeQty
                NormalizedPrice(perKg, "%.2f €/kg".format(perKg))
            }
            "ml" -> {
                val perL = prezzo / (safeQty / 1000.0)
                NormalizedPrice(perL, "%.2f €/L".format(perL))
            }
            "l" -> {
                val perL = prezzo / safeQty
                NormalizedPrice(perL, "%.2f €/L".format(perL))
            }
            else -> {
                val perPz = prezzo / safeQty
                NormalizedPrice(perPz, "%.2f €/pz".format(perPz))
            }
        }
    }

    fun haversineKm(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLng = Math.toRadians(lng2 - lng1)
        val a = sin(dLat / 2).pow(2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLng / 2).pow(2)
        return r * 2.0 * atan2(sqrt(a), sqrt(1.0 - a))
    }
}

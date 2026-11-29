package com.example.data

import com.example.model.ApulianRecipe
import com.example.model.InstitutionLink
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

object OfflineCatalogs {

    // Offline Saints calendar keyed by MM-dd
    val SANTI_MAP: Map<String, String> = mapOf(
        "01-01" to "Maria Santissima Madre di Dio",
        "01-02" to "SS. Basilio Magno e Gregorio Nazianzeno",
        "01-03" to "Santa Genoveffa",
        "01-06" to "Epifania del Signore",
        "01-07" to "San Raimondo di Peñafort",
        "01-13" to "Sant'Ilario di Poitiers",
        "01-17" to "Sant'Antonio Abate",
        "01-20" to "San Sebastiano",
        "01-21" to "Sant'Agnese",
        "01-24" to "San Francesco di Sales",
        "01-25" to "Conversione di San Paolo",
        "01-28" to "San Tommaso d'Aquino",
        "01-31" to "San Giovanni Bosco",
        "02-02" to "Presentazione del Signore",
        "02-03" to "San Biagio",
        "02-05" to "Sant'Agata",
        "02-11" to "Beata Vergine Maria di Lourdes",
        "02-14" to "Santi Cirillo e Metodio • San Valentino",
        "02-22" to "Cattedra di San Pietro",
        "03-04" to "San Casimiro",
        "03-08" to "San Giovanni di Dio",
        "03-17" to "San Patrizio",
        "03-19" to "San Giuseppe",
        "03-21" to "San Nicola di Flüe",
        "03-25" to "Annunciazione del Signore",
        "04-02" to "San Francesco di Paola",
        "04-07" to "San Giovanni Battista de La Salle",
        "04-21" to "Sant'Anselmo d'Aosta",
        "04-23" to "San Giorgio",
        "04-25" to "San Marco Evangelista",
        "04-29" to "Santa Caterina da Siena",
        "04-30" to "San Pio V",
        "05-01" to "San Giuseppe Lavoratore",
        "05-03" to "Santi Filippo e Giacomo",
        "05-08" to "San Vittore • Madonna di Pompei",
        "05-14" to "San Mattia Apostolo",
        "05-22" to "Santa Rita da Cascia",
        "05-26" to "San Filippo Neri",
        "05-31" to "Visitazione della Beata Vergine Maria",
        "06-02" to "Santi Marcellino e Pietro",
        "06-05" to "San Bonifacio",
        "06-11" to "San Barnaba Apostolo",
        "06-13" to "Sant'Antonio di Padova",
        "06-21" to "San Luigi Gonzaga",
        "06-24" to "Natività di San Giovanni Battista",
        "06-29" to "Santi Pietro e Paolo",
        "07-03" to "San Tommaso Apostolo",
        "07-11" to "San Benedetto Abate",
        "07-15" to "San Bonaventura",
        "07-16" to "Beata Vergine Maria del Monte Carmelo",
        "07-22" to "Santa Maria Maddalena",
        "07-25" to "San Giacomo Apostolo",
        "07-26" to "Santi Gioacchino e Anna",
        "07-29" to "Santi Marta, Maria e Lazzaro",
        "07-31" to "Sant'Ignazio di Loyola",
        "08-04" to "San Giovanni Maria Vianney",
        "08-08" to "San Domenico",
        "08-10" to "San Lorenzo",
        "08-11" to "Santa Chiara d'Assisi",
        "08-14" to "San Massimiliano Maria Kolbe",
        "08-15" to "Assunzione della Beata Vergine Maria",
        "08-16" to "San Rocco",
        "08-20" to "San Bernardo",
        "08-24" to "San Bartolomeo Apostolo",
        "08-27" to "Santa Monica",
        "08-28" to "Sant'Agostino",
        "09-03" to "San Gregorio Magno",
        "09-08" to "Natività della Beata Vergine Maria",
        "09-14" to "Esaltazione della Santa Croce",
        "09-17" to "San Roberto Bellarmino",
        "09-21" to "San Matteo Apostolo",
        "09-23" to "San Pio da Pietrelcina",
        "09-29" to "Santi Arcangeli Michele, Gabriele e Raffaele",
        "09-30" to "San Girolamo",
        "10-02" to "Santi Angeli Custodi",
        "10-04" to "San Francesco d'Assisi",
        "10-07" to "Beata Vergine Maria del Rosario",
        "10-15" to "Santa Teresa d'Avila",
        "10-18" to "San Luca Evangelista",
        "10-22" to "San Giovanni Paolo II",
        "10-28" to "Santi Simone e Giuda",
        "11-01" to "Tutti i Santi",
        "11-02" to "Commemorazione dei Defunti",
        "11-04" to "San Carlo Borromeo",
        "11-11" to "San Martino di Tours",
        "11-17" to "Santa Elisabetta d'Ungheria",
        "11-21" to "Presentazione della Beata Vergine Maria",
        "11-22" to "Santa Cecilia",
        "11-25" to "Santa Caterina d'Alessandria",
        "11-28" to "San Giacomo della Marca",
        "11-29" to "San Saturnino",
        "11-30" to "Sant'Andrea Apostolo",
        "12-03" to "San Francesco Saverio",
        "12-04" to "Santa Barbara",
        "12-06" to "San Nicola di Bari",
        "12-07" to "Sant'Ambrogio",
        "12-08" to "Immacolata Concezione",
        "12-13" to "Santa Lucia",
        "12-14" to "San Giovanni della Croce",
        "12-21" to "San Pietro Canisio",
        "12-24" to "Vigilia di Natale",
        "12-25" to "Natale del Signore",
        "12-26" to "Santo Stefano",
        "12-27" to "San Giovanni Evangelista",
        "12-31" to "San Silvestro I"
    )

    fun saintOfDay(date: LocalDate): String {
        val key = "%02d-%02d".format(date.monthValue, date.dayOfMonth)
        return SANTI_MAP[key] ?: "Beati e Santi del giorno"
    }

    val DEFAULT_PROVERBI_CACHE: List<String> = listOf(
        "Chi ben comincia è a metà dell'opera.",
        "La goccia scava la pietra non per la sua forza, ma per la sua costanza.",
        "Il tempo ordinato moltiplica la serenità di ogni giornata.",
        "Chi ha arte in mano, trova casa in ogni luogo.",
        "Tra il dire e il fare c'è di mezzo la pazienza del fare bene.",
        "Meglio un piccolo passo sicuro oggi che una grande promessa domani.",
        "L'ordine nelle piccole cose apre la mente alle grandi idee.",
        "Chi semina cura e attenzione raccoglie fiducia nel tempo.",
        "Ogni giornata porta un'occasione nuova a chi sa osservarla.",
        "La calma è la chiave che apre anche le porte più difficili.",
        "A goccia a goccia si riempie l'orcio dell'esperienza.",
        "Non rimandare a domani la chiarezza che puoi mettere oggi.",
        "Chi sa ascoltare impara due volte: dalle parole e dai silenzi.",
        "Dove regna il metodo, la fatica lascia spazio al piacere.",
        "Un buon consiglio vale più di mille corse a vuoto.",
        "La costanza trasforma i sogni sparsi in progetti concreti."
    )

    fun proverbOfDay(date: LocalDate): String {
        val idx = ((date.year * 372 + date.dayOfYear) % DEFAULT_PROVERBI_CACHE.size + DEFAULT_PROVERBI_CACHE.size) % DEFAULT_PROVERBI_CACHE.size
        return DEFAULT_PROVERBI_CACHE[idx]
    }

    data class BuiltInRecurrence(
        val title: String,
        val badge: String,
        val date: LocalDate
    )

    fun computeEaster(year: Int): LocalDate {
        val a = year % 19
        val b = year / 100
        val c = year % 100
        val d = b / 4
        val e = b % 4
        val f = (b + 8) / 25
        val g = (b - f + 1) / 3
        val h = (19 * a + b - d - g + 15) % 30
        val i = c / 4
        val k = c % 4
        val l = (32 + 2 * e + 2 * i - h - k) % 7
        val m = (a + 11 * h + 22 * l) / 451
        val month = (h + l - 7 * m + 114) / 31
        val day = ((h + l - 7 * m + 114) % 31) + 1
        return LocalDate.of(year, month, day)
    }

    fun builtInRecurrencesForYear(year: Int): List<BuiltInRecurrence> {
        val easter = computeEaster(year)
        val pasquetta = easter.plusDays(1)
        val mothersDay = LocalDate.of(year, 5, 1)
            .with(TemporalAdjusters.dayOfWeekInMonth(2, DayOfWeek.SUNDAY))
        val blackFriday = LocalDate.of(year, 11, 1)
            .with(TemporalAdjusters.dayOfWeekInMonth(4, DayOfWeek.THURSDAY))
            .plusDays(1)

        return listOf(
            BuiltInRecurrence("Capodanno", "Festività", LocalDate.of(year, 1, 1)),
            BuiltInRecurrence("Epifania", "Festività", LocalDate.of(year, 1, 6)),
            BuiltInRecurrence("San Valentino", "Ricorrenza", LocalDate.of(year, 2, 14)),
            BuiltInRecurrence("Giornata della Donna", "Ricorrenza", LocalDate.of(year, 3, 8)),
            BuiltInRecurrence("Festa del Papà", "Ricorrenza", LocalDate.of(year, 3, 19)),
            BuiltInRecurrence("Pasqua", "Mobile", easter),
            BuiltInRecurrence("Lunedì dell'Angelo (Pasquetta)", "Mobile", pasquetta),
            BuiltInRecurrence("Festa della Liberazione", "Festività", LocalDate.of(year, 4, 25)),
            BuiltInRecurrence("Festa dei Lavoratori", "Festività", LocalDate.of(year, 5, 1)),
            BuiltInRecurrence("Festa della Mamma", "Mobile", mothersDay),
            BuiltInRecurrence("Festa della Repubblica", "Festività", LocalDate.of(year, 6, 2)),
            BuiltInRecurrence("Ferragosto", "Festività", LocalDate.of(year, 8, 15)),
            BuiltInRecurrence("Tutti i Santi", "Festività", LocalDate.of(year, 11, 1)),
            BuiltInRecurrence("Black Friday", "Mobile", blackFriday),
            BuiltInRecurrence("San Nicola di Bari", "Patrono", LocalDate.of(year, 12, 6)),
            BuiltInRecurrence("Immacolata Concezione", "Festività", LocalDate.of(year, 12, 8)),
            BuiltInRecurrence("Natale", "Festività", LocalDate.of(year, 12, 25)),
            BuiltInRecurrence("Santo Stefano", "Festività", LocalDate.of(year, 12, 26))
        )
    }

    data class ItalianRegionInfo(
        val name: String,
        val capital: String,
        val lat: Double,
        val lng: Double,
        val portalUrl: String,
        val healthPortalName: String,
        val healthUrl: String,
        val macroArea: String
    )

    val ITALIAN_REGIONS: List<ItalianRegionInfo> = listOf(
        ItalianRegionInfo("Abruzzo", "L'Aquila", 42.3498, 13.3995, "https://www.regione.abruzzo.it/", "Abruzzo Sanità Online", "https://sanitaonline.regione.abruzzo.it/", "Centro"),
        ItalianRegionInfo("Basilicata", "Potenza", 40.6384, 15.8056, "https://www.regione.basilicata.it/", "Basilicata Salute", "https://www.salutebasilicata.it/", "Sud e Isole"),
        ItalianRegionInfo("Calabria", "Catanzaro", 38.9098, 16.5877, "https://www.regione.calabria.it/", "Calabria Sanità / FSE", "https://www.regione.calabria.it/website/organizzazione/dipartimento11/", "Sud e Isole"),
        ItalianRegionInfo("Campania", "Napoli", 40.8518, 14.2681, "https://www.regione.campania.it/", "Sinfonia Sanità Campania", "https://sinfonia.regione.campania.it/", "Sud e Isole"),
        ItalianRegionInfo("Emilia-Romagna", "Bologna", 44.4949, 11.3426, "https://www.regione.emilia-romagna.it/", "Fascicolo Sanitario E-R", "https://www.fascicolo-sanitario.it/", "Nord"),
        ItalianRegionInfo("Friuli-Venezia Giulia", "Trieste", 45.6495, 13.7768, "https://www.regione.fvg.it/", "SESAMO FVG Sanità", "https://sesamo.sanita.fvg.it/", "Nord"),
        ItalianRegionInfo("Lazio", "Roma", 41.9028, 12.4964, "https://www.regione.lazio.it/", "Salute Lazio & ReCUP", "https://www.salutelazio.it/", "Centro"),
        ItalianRegionInfo("Liguria", "Genova", 44.4056, 8.9463, "https://www.regione.liguria.it/", "Alisa Sanità Liguria", "https://www.alisa.liguria.it/", "Nord"),
        ItalianRegionInfo("Lombardia", "Milano", 45.4642, 9.1900, "https://www.regione.lombardia.it/", "Fascicolo Sanitario Lombardia", "https://www.fascicolosanitario.regione.lombardia.it/", "Nord"),
        ItalianRegionInfo("Marche", "Ancona", 43.6158, 13.5189, "https://www.regione.marche.it/", "Sanità Marche / FSE", "https://www.regione.marche.it/Regione-Utile/Salute", "Centro"),
        ItalianRegionInfo("Molise", "Campobasso", 41.5603, 14.6627, "https://www.regione.molise.it/", "ASReM Sanità Molise", "https://www.asrem.gov.it/", "Sud e Isole"),
        ItalianRegionInfo("Piemonte", "Torino", 45.0703, 7.6869, "https://www.regione.piemonte.it/", "Salute Piemonte", "https://www.salutepiemonte.it/", "Nord"),
        ItalianRegionInfo("Puglia", "Bari", 41.1171, 16.8719, "https://www.regione.puglia.it/", "PugliaSalute — FSE", "https://www.sanita.puglia.it/", "Sud e Isole"),
        ItalianRegionInfo("Sardegna", "Cagliari", 39.2238, 9.1217, "https://www.regione.sardegna.it/", "SardegnaSalute & FSE", "https://www.sardegnasalute.it/", "Sud e Isole"),
        ItalianRegionInfo("Sicilia", "Palermo", 38.1157, 13.3615, "https://www.regione.sicilia.it/", "Costruire Salute Sicilia", "https://www.costruiresalutesicilia.it/", "Sud e Isole"),
        ItalianRegionInfo("Toscana", "Firenze", 43.7696, 11.2558, "https://www.regione.toscana.it/", "Servizi Sanità Toscana", "https://www.regione.toscana.it/salute", "Centro"),
        ItalianRegionInfo("Trentino-Alto Adige", "Trento", 46.0748, 11.1217, "https://www.regione.taa.it/", "TreC+ / APSS Trentino", "https://trec.trentinosalute.net/", "Nord"),
        ItalianRegionInfo("Umbria", "Perugia", 43.1107, 12.3908, "https://www.regione.umbria.it/", "Portale Sanità Umbria", "https://www.regione.umbria.it/salute", "Centro"),
        ItalianRegionInfo("Valle d'Aosta", "Aosta", 45.7349, 7.3131, "https://www.regione.vda.it/", "AUSL Valle d'Aosta", "https://www.ausl.vda.it/", "Nord"),
        ItalianRegionInfo("Veneto", "Venezia", 45.4408, 12.3155, "https://www.regione.veneto.it/", "Sanità Km Zero Veneto", "https://www.sanitakmzero.it/", "Nord")
    )

    fun findRegion(name: String): ItalianRegionInfo =
        ITALIAN_REGIONS.firstOrNull { it.name.equals(name.trim(), ignoreCase = true) }
            ?: ITALIAN_REGIONS.first { it.name == "Lombardia" }

    fun regionCoordinates(regionName: String): Pair<Double, Double> {
        val info = findRegion(regionName)
        return info.lat to info.lng
    }

    val STANDARD_RICETTE_PUGLIESI: List<ApulianRecipe> = listOf(
        ApulianRecipe(
            id = "puglia_1",
            titolo = "Orecchiette alle Cime di Rapa",
            categoria = "Primi",
            tempo = "30 min",
            porzioni = 4,
            ingredienti = listOf("400g orecchiette fresche", "800g cime di rapa", "4 filetti di acciughe", "2 spicchi d'aglio", "Peperoncino", "Olio EVO pugliese"),
            procedimento = "Pulisci e lava le cime di rapa. Cuocile in acqua salata bollente e negli ultimi 6 minuti unisci le orecchiette. Nel frattempo soffriggi aglio, peperoncino e acciughe in abbondante olio EVO. Scola pasta e verdura, salta in padella e servi caldo."
        ),
        ApulianRecipe(
            id = "puglia_2",
            titolo = "Focaccia Barese",
            categoria = "Lievitati",
            tempo = "2h 30min",
            porzioni = 6,
            ingredienti = listOf("300g semola rimacinata", "200g farina 0", "150g patata lessa", "350ml acqua", "10g lievito di birra", "Pomodorini, olive baresane, origano, olio EVO"),
            procedimento = "Impasta farine, patata schiacciata, lievito sciolto in acqua tiepida e sale. Fai lievitare 2 ore. Stendi in teglia unta con generoso olio EVO, affonda pomodorini spaccati a metà, olive e origano. Cuoci a 230°C per 25 minuti."
        ),
        ApulianRecipe(
            id = "puglia_3",
            titolo = "Panzerotti Fritti Baresi",
            categoria = "Street Food",
            tempo = "2h",
            porzioni = 8,
            ingredienti = listOf("500g farina 0", "280ml acqua tiepida", "10g lievito di birra", "1 cucchiaio olio EVO", "300g passata di pomodoro", "250g mozzarella asciutta", "Origano, olio di semi"),
            procedimento = "Prepara l'impasto morbido e fai lievitare 90 minuti. Dividi in palline, stendi a disco, farcisci con pomodoro condito e mozzarella ben scolata. Sigilla a mezzaluna premendo bene i bordi e friggi in olio profondo fino a doratura."
        ),
        ApulianRecipe(
            id = "puglia_4",
            titolo = "Tiella Barese (Riso, Patate e Cozze)",
            categoria = "Primi",
            tempo = "1h 15min",
            porzioni = 4,
            ingredienti = listOf("300g riso", "500g patate", "1kg cozze nere", "200g pomodorini", "1 cipolla bianca", "Prezzemolo, pecorino, olio EVO"),
            procedimento = "Apri le cozze a crudo conservando l'acqua filtrata. In un tegame disponi a strati olio, cipolla, pomodorini, patate a fette, riso crudo, cozze, pecorino e prezzemolo. Chiudi con patate, irrora con acqua delle cozze e cuoci a 190°C per 45 minuti."
        ),
        ApulianRecipe(
            id = "puglia_5",
            titolo = "Purea di Fave e Cicorie",
            categoria = "Piatti Unici",
            tempo = "1h 30min",
            porzioni = 4,
            ingredienti = listOf("400g fave secche decorticate", "600g cicoria selvatica", "1 patata piccola", "Olio EVO intenso", "Crostini di pane"),
            procedimento = "Cuoci le fave con la patata coprendo a filo d'acqua a fuoco dolce fino a completo disfacimento, poi frulla o sbatti energicamente con olio EVO. Lessa la cicoria e servila accanto alla purea con un giro d'olio a crudo."
        ),
        ApulianRecipe(
            id = "puglia_6",
            titolo = "Cavatelli con Cozze e Fagioli",
            categoria = "Primi",
            tempo = "45 min",
            porzioni = 4,
            ingredienti = listOf("350g cavatelli", "500g cozze", "250g fagioli cannellini cotti", "Pomodorini, aglio, prezzemolo, olio EVO"),
            procedimento = "Fai aprire le cozze in padella con aglio e olio. In un altro tegame insaporisci i fagioli con pomodorini e l'acqua delle cozze. Cuoci i cavatelli al dente, unisci tutto in padella con prezzemolo fresco e pepe."
        ),
        ApulianRecipe(
            id = "puglia_7",
            titolo = "Braciole al Ragù Pugliese",
            categoria = "Secondi",
            tempo = "2h 30min",
            porzioni = 4,
            ingredienti = listOf("6 fettine di manzo o cavallo", "Pecorino grattugiato", "Prezzemolo, aglio", "Lardo o pancetta", "1L passata di pomodoro", "Vino rosso"),
            procedimento = "Farcisci le fettine con aglio, prezzemolo, pecorino e pancetta, arrotola e chiudi con stuzzicadenti. Rosola in olio EVO, sfuma col vino rosso, aggiungi la passata e cuoci a fiamma bassissima per oltre 2 ore."
        ),
        ApulianRecipe(
            id = "puglia_8",
            titolo = "Bombette della Valle d'Itria",
            categoria = "Secondi",
            tempo = "35 min",
            porzioni = 4,
            ingredienti = listOf("8 fettine sottili di capocollo di maiale", "Caciocavallo a cubetti", "Prezzemolo, sale, pepe", "Olio EVO"),
            procedimento = "Batti le fette di capocollo, disponi al centro un cubetto di caciocavallo e prezzemolo, avvolgi a involtino compatto. Cuoci alla griglia o in forno caldo a 210°C per 18 minuti fino a rosolatura esterna."
        ),
        ApulianRecipe(
            id = "puglia_9",
            titolo = "Cozze Gratinate alla Tarantina",
            categoria = "Antipasti",
            tempo = "30 min",
            porzioni = 4,
            ingredienti = listOf("1kg cozze", "120g pangrattato", "40g pecorino", "Aglio, prezzemolo, scorza di limone, olio EVO"),
            procedimento = "Pulisci e apri le cozze a metà guscio. Mescola pangrattato, pecorino, aglio tritato, prezzemolo e olio EVO fino a ottenere un composto umido. Riempi le cozze e gratina in forno a 220°C per 10 minuti."
        ),
        ApulianRecipe(
            id = "puglia_10",
            titolo = "Taralli Pugliesi al Vino Bianco",
            categoria = "Snack",
            tempo = "1h 10min",
            porzioni = 10,
            ingredienti = listOf("500g farina 00", "150ml vino bianco secco", "125ml olio EVO", "10g sale", "Semi di finocchio"),
            procedimento = "Impasta gli ingredienti fino a ottenere un panetto liscio. Forma bastoncini e chiudili ad anello. Tuffali in acqua bollente finché non tornano a galla, asciugali su un canovaccio e inforna a 200°C per 30 minuti."
        ),
        ApulianRecipe(
            id = "puglia_11",
            titolo = "Parmigiana di Melanzane alla Pugliese",
            categoria = "Piatti Unici",
            tempo = "1h 20min",
            porzioni = 6,
            ingredienti = listOf("1.2kg melanzane", "800ml passata di pomodoro", "300g fiordilatte", "2 uova sode (opzionale)", "Caciocavallo grattugiato, basilico, olio"),
            procedimento = "Affetta e friggi le melanzane, oppure grigliale. Alterna in teglia strati di sugo al basilico, melanzane, fiordilatte e formaggio grattugiato. Cuoci in forno a 190°C per 35 minuti e lascia riposare."
        ),
        ApulianRecipe(
            id = "puglia_12",
            titolo = "Spaghetti all'Assassina",
            categoria = "Primi",
            tempo = "25 min",
            porzioni = 2,
            ingredienti = listOf("200g spaghetti", "300ml passata di pomodoro", "2 cucchiai concentrato", "2 spicchi d'aglio", "Peperoncino, abbondante olio EVO"),
            procedimento = "Prepara un brodo leggero con acqua e concentrato. In padella di ferro scalda olio, aglio e peperoncino, aggiungi la passata e poi gli spaghetti crudi. Lascia abbrustolire leggermente aggiungendo brodo di pomodoro poco alla volta fino a cottura croccante."
        ),
        ApulianRecipe(
            id = "puglia_13",
            titolo = "Cicatelli al Sugo di Agnello",
            categoria = "Primi",
            tempo = "1h 50min",
            porzioni = 4,
            ingredienti = listOf("400g cicatieddi di grano arso o semola", "500g spezzatino d'agnello", "700ml passata di pomodoro", "Cipolla, vino bianco, cacio ricotta"),
            procedimento = "Rosola l'agnello con cipolla in olio EVO, sfuma con vino bianco e cuoci nella passata per 90 minuti. Condisci i cicatieddi scolati e completa con abbondante cacio ricotta grattugiato."
        ),
        ApulianRecipe(
            id = "puglia_14",
            titolo = "Polpo alla Pignata",
            categoria = "Secondi",
            tempo = "1h 10min",
            porzioni = 4,
            ingredienti = listOf("1kg polpo verace", "250g pomodorini", "2 patate", "1 cipolla, sedano, aglio, prezzemolo, peperoncino, olio EVO"),
            procedimento = "Metti a freddo in coccio tutti gli ingredienti con il polpo tagliato a pezzi e olio EVO. Copri ermeticamente e lascia cuocere a fiamma dolce per circa 55 minuti senza mai girare eccessivamente."
        ),
        ApulianRecipe(
            id = "puglia_15",
            titolo = "Cartellate al Vincotto",
            categoria = "Dolci",
            tempo = "1h 40min",
            porzioni = 8,
            ingredienti = listOf("500g farina 00", "150ml vino bianco caldo", "100ml olio EVO", "Vincotto di fichi o d'uva", "Cannella e mandorle tostate"),
            procedimento = "Prepara sfoglie sottili, ritaglia strisce con rotella dentata, pizzicale e arrotolale a rosa. Lasciale asciugare, friggile in olio caldo e passale nel vincotto tiepido prima di spolverare con cannella."
        ),
        ApulianRecipe(
            id = "puglia_16",
            titolo = "Pasticciotto Leccese",
            categoria = "Dolci",
            tempo = "1h 15min",
            porzioni = 8,
            ingredienti = listOf("500g farina 00", "200g zucchero", "200g strutto o burro", "3 uova", "500ml latte, 4 tuorli, amido di mais, scorza di limone"),
            procedimento = "Prepara la frolla allo strutto e falla riposare. Cuoci la crema pasticcera densa al profumo di limone. Fodera gli stampini ovali, farcisci con la crema, chiudi con un altro disco di frolla, spennella con uovo e inforna a 200°C per 20 minuti."
        )
    )

    val EXTRA_ITALIAN_RECIPES: List<ApulianRecipe> = listOf(
        ApulianRecipe(
            id = "nord_1",
            titolo = "Risotto alla Milanese",
            categoria = "Primi",
            tempo = "30 min",
            porzioni = 4,
            ingredienti = listOf("320g riso Carnaroli", "1L brodo di carne caldo", "1 bustina o pistilli di zafferano", "1/2 cipolla, vino bianco", "60g burro, Parmigiano Reggiano"),
            procedimento = "Tosta il riso con cipolla appassita e metà burro, sfuma col vino bianco. Aggiungi il brodo bollente un mestolo alla volta. A fine cottura unisci lo zafferano sciolto e manteca fuori dal fuoco con burro freddo e Parmigiano.",
            regione = "Lombardia"
        ),
        ApulianRecipe(
            id = "nord_2",
            titolo = "Tagliatelle al Ragù alla Bolognese",
            categoria = "Primi",
            tempo = "3h",
            porzioni = 6,
            ingredienti = listOf("400g tagliatelle all'uovo", "400g macinato di manzo", "150g pancetta", "Sedano, carota, cipolla", "400ml passata, vino rosso, latte"),
            procedimento = "Prepara il soffritto con pancetta e odori, rosola la carne, sfuma con vino rosso e unisci la passata. Cuoci dolcemente per almeno 2 ore aggiungendo un goccio di latte verso fine cottura.",
            regione = "Emilia-Romagna"
        ),
        ApulianRecipe(
            id = "nord_3",
            titolo = "Trofie al Pesto Genovese",
            categoria = "Primi",
            tempo = "25 min",
            porzioni = 4,
            ingredienti = listOf("350g trofie fresche", "50g basilico genovese", "30g pinoli", "70g Parmigiano e Pecorino", "100ml olio EVO ligure, aglio"),
            procedimento = "Frulla o pesta nel mortaio basilico, pinoli, aglio, formaggi e olio EVO a filo. Cuoci le trofie (volendo con patate e fagiolini) e manteca con acqua di cottura e pesto lontano dalla fiamma.",
            regione = "Liguria"
        ),
        ApulianRecipe(
            id = "nord_4",
            titolo = "Tiramisù Classico Veneto",
            categoria = "Dolci",
            tempo = "30 min",
            porzioni = 6,
            ingredienti = listOf("300g savoiardi", "500g mascarpone", "4 uova freschissime", "100g zucchero", "Caffè espresso, cacao amaro"),
            procedimento = "Monta tuorli e zucchero fino a ottenere una crema chiara, incorpora il mascarpone e gli albumi montati a neve. Alterna strati di savoiardi inzuppati nel caffè freddo e crema, poi spolvera di cacao.",
            regione = "Veneto"
        ),
        ApulianRecipe(
            id = "centro_1",
            titolo = "Spaghetti alla Carbonara",
            categoria = "Primi",
            tempo = "20 min",
            porzioni = 4,
            ingredienti = listOf("360g spaghetti o rigatoni", "150g guanciale", "4 tuorli + 1 uovo", "100g Pecorino Romano DOP", "Pepe nero macinato fresco"),
            procedimento = "Rosola il guanciale a listarelle finché croccante. Sbatti tuorli, pecorino, pepe e un cucchiaio di grasso del guanciale. Scola la pasta al dente e manteca a fuoco spento aggiungendo poca acqua di cottura per creare una crema lucida.",
            regione = "Lazio"
        ),
        ApulianRecipe(
            id = "centro_2",
            titolo = "Ribollita Toscana",
            categoria = "Piatti Unici",
            tempo = "1h 40min",
            porzioni = 6,
            ingredienti = listOf("300g fagioli cannellini cotti", "Cavolo nero, verza, bietole", "Sedano, carota, cipolla, pomodori pelati", "Pane toscano raffermo, olio EVO"),
            procedimento = "Cuoci le verdure con soffritto, pomodoro e metà fagioli frullati per oltre un'ora. Disponi a strati nella zuppiera con pane raffermo e servi con un filo d'olio EVO toscano.",
            regione = "Toscana"
        ),
        ApulianRecipe(
            id = "sud_1",
            titolo = "Pizza Margherita Napoletana",
            categoria = "Lievitati",
            tempo = "4h",
            porzioni = 4,
            ingredienti = listOf("500g farina 00 forte", "325ml acqua", "3g lievito di birra", "15g sale", "Pomodoro San Marzano, fior di latte, basilico, olio EVO"),
            procedimento = "Impasta farina, acqua, lievito e sale lasciando lievitare 4-8 ore. Stendi i panetti a mano lasciando il cornicione, condisci con pomodoro schiacciato, fior di latte a listarelle e basilico e cuoci al massimo della temperatura del forno.",
            regione = "Campania"
        ),
        ApulianRecipe(
            id = "sud_2",
            titolo = "Arancini di Riso Siciliani",
            categoria = "Street Food",
            tempo = "1h 45min",
            porzioni = 8,
            ingredienti = listOf("500g riso per timballi", "Zafferano, burro", "300g ragù con piselli", "150g caciocavallo o mozzarella", "Pastella e pangrattato"),
            procedimento = "Cuoci il riso con brodo e zafferano, manteca e lascia raffreddare su un piano. Forma delle sfere o coni farcendoli con ragù e formaggio, passa in pastella e pangrattato e friggi fino a croccantezza dorata.",
            regione = "Sicilia"
        )
    )

    val ALL_ITALIAN_RECIPES: List<ApulianRecipe> = STANDARD_RICETTE_PUGLIESI + EXTRA_ITALIAN_RECIPES

    val RECIPE_WEB_CATALOGS: List<Pair<String, String>> = listOf(
        "GialloZafferano — Cucina Italiana" to "https://www.giallozafferano.it/",
        "Cucchiaio d'Argento — Ricette Regionali" to "https://www.cucchiaio.it/ricette/cucina-regionale/",
        "Fatto in Casa da Benedetta" to "https://www.fattoincasadabenedetta.it/"
    )

    val DEFAULT_VOLANTINI_PRESETS: List<Triple<String, String, String>> = listOf(
        Triple("DoveConviene Supermercati Italia", "Supermercati", "https://www.doveconviene.it/volantini/supermercati"),
        Triple("PromoQui Offerte Vicino a Te", "Ipermercati", "https://www.promoqui.it/"),
        Triple("VolantinoFacile Sfoglia Italia", "Discount & Casa", "https://www.volantinofacile.it/")
    )

    val ENTI_NAZIONALI: List<InstitutionLink> = listOf(
        InstitutionLink("e04", "", "Agenzia delle Entrate", "Fisco e Previdenza", "https://www.agenziaentrate.gov.it/", "800 909696", "Area riservata SPID / CIE", true),
        InstitutionLink("e05", "", "INPS", "Fisco e Previdenza", "https://www.inps.it/", "803 164", "Previdenza, ISEE e prestazioni", true),
        InstitutionLink("e06", "", "Agenzia Entrate-Riscossione", "Fisco e Previdenza", "https://www.agenziaentrateriscossione.gov.it/", "06 0101", "Cartelle e rateizzazioni", true),
        InstitutionLink("e07", "", "PagoPA — Portale Pagamenti", "Fisco e Previdenza", "https://www.pagopa.gov.it/", "", "Avvisi e pagamenti PA", true),
        InstitutionLink("e08", "", "ANPR — Anagrafe Nazionale", "Enti Locali", "https://www.anagrafenazionale.interno.it/", "", "Certificati anagrafici gratuiti con SPID/CIE", true),
        InstitutionLink("e09", "", "App IO — Servizi Pubblici", "Enti Locali", "https://io.italia.it/", "", "Comunicazioni ed enti nazionali", true),
        InstitutionLink("e14", "", "Ferrovie dello Stato / Trenitalia", "Trasporti e Mobilità", "https://www.trenitalia.com/", "892021", "Orari nazionali e abbonamenti", true),
        InstitutionLink("e15", "", "Italo Treno", "Trasporti e Mobilità", "https://www.italotreno.com/", "06 0708", "Alta velocità e tratte nazionali", true),
        InstitutionLink("e16", "", "Portale dell'Automobilista", "Trasporti e Mobilità", "https://www.ilportaledellautomobilista.it/", "800 232323", "Patente, revisione e punti", true),
        InstitutionLink("e17", "", "Registro Imprese / InfoCamere", "Lavoro e Imprese", "https://www.registroimprese.it/", "", "Visure camerali e aziende in tutta Italia", true),
        InstitutionLink("e18", "", "Portale Lavoro / ClickLavoro", "Lavoro e Imprese", "https://www.cliclavoro.gov.it/", "", "Servizi per il lavoro e centri impiego", true),
        InstitutionLink("e19", "", "Unica — Ministero Istruzione", "Istruzione", "https://unica.istruzione.gov.it/", "", "Scuola, iscrizioni e università", true),
        InstitutionLink("e21", "", "Poste Italiane", "Servizi Postali", "https://www.poste.it/", "803 160", "SPID, spedizioni e uffici postali", true),
        InstitutionLink("e22", "", "Polizia di Stato — Passaporti & Questure", "Sicurezza e Giustizia", "https://www.poliziadistato.it/", "113", "Agenda passaporti e questure provinciali", true),
        InstitutionLink("e23", "", "Dipartimento Protezione Civile", "Sicurezza e Giustizia", "https://www.protezionecivile.gov.it/", "", "Allerte meteo e bollettini nazionali", true),
        InstitutionLink("e25", "", "Garante Protezione Dati", "Tutela Cittadino", "https://www.garanteprivacy.it/", "", "Diritti privacy e segnalazioni", true),
        InstitutionLink("e26", "", "Vigili del Fuoco", "Emergenze", "https://www.vigilfuoco.it/", "115", "Soccorso tecnico urgente", true),
        InstitutionLink("e27", "", "Numero Unico Emergenze 112", "Emergenze", "https://www.112.gov.it/", "112", "Emergenza sanitaria e forze dell'ordine", true)
    )

    fun institutionsForTerritory(regione: String, citta: String): List<InstitutionLink> {
        val regInfo = findRegion(regione)
        val cleanCity = citta.trim().ifBlank { regInfo.capital }
        val citySlug = cleanCity.lowercase().replace(Regex("[^a-z0-9]"), "")
        val localList = listOf(
            InstitutionLink(
                id = "loc_regione_${regInfo.name}",
                nome = "Regione ${regInfo.name}",
                categoria = "Territorio (${regInfo.name})",
                url = regInfo.portalUrl,
                note = "Portale istituzionale regionale (${regInfo.capital})",
                isBuiltIn = true
            ),
            InstitutionLink(
                id = "loc_sanita_${regInfo.name}",
                nome = regInfo.healthPortalName,
                categoria = "Sanità (${regInfo.name})",
                url = regInfo.healthUrl,
                note = "Fascicolo sanitario regionale e CUP",
                isBuiltIn = true
            ),
            InstitutionLink(
                id = "loc_comune_$citySlug",
                nome = "Comune di $cleanCity",
                categoria = "Enti Locali",
                url = "https://www.comune.$citySlug.it/",
                note = "Portale civico municipale (verifica dominio locale se diverso)",
                isBuiltIn = true
            )
        )
        return localList + ENTI_NAZIONALI
    }
}

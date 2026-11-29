package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.OfflineCatalogs
import com.example.data.OperationType
import com.example.data.OrganizerRepository
import com.example.data.handleFirestoreError
import com.example.model.ApulianRecipe
import com.example.model.ArchiveDocument
import com.example.model.BudgetTransaction
import com.example.model.CalendarDayItem
import com.example.model.CalendarEvent
import com.example.model.DocumentContainer
import com.example.model.InstallmentItem
import com.example.model.InstitutionLink
import com.example.model.ProductOffer
import com.example.model.RubricaContact
import com.example.model.SavedRecipe
import com.example.model.StoreLocation
import com.example.model.UiState
import com.example.model.UpcomingDeadline
import com.example.model.UserProfile
import com.example.model.VoiceNote
import com.example.model.VolantinoItem
import com.example.util.ContactImportParser
import com.example.util.WebmasterGuardian
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.temporal.ChronoUnit

class OrganizerViewModel(
    private val repository: OrganizerRepository,
    val userId: String,
    private val initialDisplayName: String?,
    private val initialEmail: String?
) : ViewModel() {

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val snackbarEvents = _events.asSharedFlow()

    private val _isMutating = MutableStateFlow(false)
    val isMutating: StateFlow<Boolean> = _isMutating.asStateFlow()

    private fun <T> Flow<T>.asUiState(path: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (error is CancellationException && firestoreError == null) throw error
                handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
                emit(UiState.Error(firestoreError?.localizedMessage ?: error.localizedMessage ?: "Sync error"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UiState.Loading)

    val profileState: StateFlow<UiState<UserProfile>> =
        repository.observeProfile(userId)
            .map { p ->
                if (p.nome.isBlank() && !initialDisplayName.isNullOrBlank()) {
                    val parts = initialDisplayName.trim().split(Regex("\\s+"), limit = 2)
                    p.copy(
                        nome = parts.getOrNull(0).orEmpty(),
                        cognome = parts.getOrNull(1).orEmpty(),
                        email = p.email.ifBlank { initialEmail.orEmpty() }
                    )
                } else if (p.email.isBlank() && !initialEmail.isNullOrBlank()) {
                    p.copy(email = initialEmail)
                } else p
            }
            .asUiState("users/$userId/profile/main")

    val contactsState = repository.observeContacts(userId).asUiState("users/$userId/contacts")
    val containersState = repository.observeContainers(userId).asUiState("users/$userId/containers")
    val documentsState = repository.observeDocuments(userId).asUiState("users/$userId/documents")
    val transactionsState = repository.observeTransactions(userId).asUiState("users/$userId/transactions")
    val calendarEventsState = repository.observeEvents(userId).asUiState("users/$userId/events")
    val flyersState = repository.observeFlyers(userId).asUiState("users/$userId/flyers")
    val offersState = repository.observeOffers(userId).asUiState("users/$userId/offers")
    val recipesState = repository.observeRecipes(userId).asUiState("users/$userId/recipes")
    val storesState = repository.observeStores(userId).asUiState("users/$userId/stores")
    val voiceNotesState = repository.observeVoiceNotes(userId).asUiState("users/$userId/voice_notes")
    val institutionsState = repository.observeInstitutions(userId).asUiState("users/$userId/institutions")

    val currentProfile: StateFlow<UserProfile> = profileState.map {
        (it as? UiState.Success)?.data ?: UserProfile(userId = userId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserProfile(userId = userId))

    val contactsList: StateFlow<List<RubricaContact>> = contactsState.map {
        (it as? UiState.Success)?.data ?: emptyList()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val inTransitoCount: StateFlow<Int> = contactsList.map { list ->
        list.count { it.inTransito }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val containersList: StateFlow<List<DocumentContainer>> = containersState.map {
        (it as? UiState.Success)?.data ?: emptyList()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val documentsList: StateFlow<List<ArchiveDocument>> = documentsState.map {
        (it as? UiState.Success)?.data ?: emptyList()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val transactionsList: StateFlow<List<BudgetTransaction>> = transactionsState.map {
        (it as? UiState.Success)?.data ?: emptyList()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val calendarEventsList: StateFlow<List<CalendarEvent>> = calendarEventsState.map {
        (it as? UiState.Success)?.data ?: emptyList()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val flyersList: StateFlow<List<VolantinoItem>> = flyersState.map {
        (it as? UiState.Success)?.data ?: emptyList()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val offersList: StateFlow<List<ProductOffer>> = offersState.map {
        (it as? UiState.Success)?.data ?: emptyList()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recipesList: StateFlow<List<SavedRecipe>> = recipesState.map {
        (it as? UiState.Success)?.data ?: emptyList()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val storesList: StateFlow<List<StoreLocation>> = storesState.map {
        (it as? UiState.Success)?.data ?: emptyList()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val voiceNotesList: StateFlow<List<VoiceNote>> = voiceNotesState.map {
        (it as? UiState.Success)?.data ?: emptyList()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val institutionsList: StateFlow<List<InstitutionLink>> = combine(
        institutionsState,
        currentProfile
    ) { state, profile ->
        val custom = (state as? UiState.Success)?.data ?: emptyList()
        custom + OfflineCatalogs.institutionsForTerritory(profile.regione, profile.citta)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        OfflineCatalogs.institutionsForTerritory("Lombardia", "Milano")
    )

    val upcomingDeadlines: StateFlow<List<UpcomingDeadline>> = combine(
        transactionsList,
        documentsList,
        contactsList,
        calendarEventsList
    ) { txs, docs, contacts, events ->
        val today = LocalDate.now()
        val list = mutableListOf<UpcomingDeadline>()

        txs.filter { !it.isEntrata && !it.pagata }.forEach { tx ->
            if (tx.rate.isNotEmpty()) {
                tx.rate.filter { !it.pagata }.forEach { rata ->
                    parseDateSafe(rata.scadenza)?.let { due ->
                        val days = ChronoUnit.DAYS.between(today, due)
                        if (days in -7..45) {
                            list.add(
                                UpcomingDeadline(
                                    title = "${tx.titolo} (Rata ${rata.numero}/${tx.numeroRate})",
                                    dateIso = due.toString(),
                                    amountLabel = "€ %.2f".format(rata.importo),
                                    daysRemaining = days,
                                    kind = "bolletta"
                                )
                            )
                        }
                    }
                }
            } else {
                parseDateSafe(tx.data)?.plusDays(tx.giorniScadenza.toLong())?.let { due ->
                    val days = ChronoUnit.DAYS.between(today, due)
                    if (days in -7..45) {
                        list.add(
                            UpcomingDeadline(
                                title = tx.titolo,
                                dateIso = due.toString(),
                                amountLabel = "€ %.2f".format(tx.importo),
                                daysRemaining = days,
                                kind = "bolletta"
                            )
                        )
                    }
                }
            }
        }

        docs.filter { it.scadenza.isNotBlank() }.forEach { doc ->
            parseDateSafe(doc.scadenza)?.let { due ->
                val days = ChronoUnit.DAYS.between(today, due)
                if (days in -7..45) {
                    list.add(
                        UpcomingDeadline(
                            title = doc.titolo,
                            dateIso = due.toString(),
                            amountLabel = doc.contenitoreNome,
                            daysRemaining = days,
                            kind = "documento"
                        )
                    )
                }
            }
        }

        contacts.filter { it.dataNascita.isNotBlank() }.forEach { c ->
            parseDateSafe(c.dataNascita)?.let { bday ->
                var nextBday = runCatching { LocalDate.of(today.year, bday.monthValue, bday.dayOfMonth) }.getOrNull()
                    ?: LocalDate.of(today.year, 3, 1)
                if (nextBday.isBefore(today)) nextBday = nextBday.plusYears(1)
                val days = ChronoUnit.DAYS.between(today, nextBday)
                if (days in 0..30) {
                    list.add(
                        UpcomingDeadline(
                            title = "Compleanno ${c.fullName}",
                            dateIso = nextBday.toString(),
                            daysRemaining = days,
                            kind = "compleanno"
                        )
                    )
                }
            }
        }

        events.forEach { ev ->
            parseDateSafe(ev.data)?.let { dt ->
                val target = if (ev.ricorrenteAnnuale) {
                    var occ = LocalDate.of(today.year, dt.monthValue, dt.dayOfMonth)
                    if (occ.isBefore(today)) occ = occ.plusYears(1)
                    occ
                } else dt
                val days = ChronoUnit.DAYS.between(today, target)
                if (days in 0..30) {
                    list.add(
                        UpcomingDeadline(
                            title = ev.titolo,
                            dateIso = target.toString(),
                            amountLabel = ev.ora,
                            daysRemaining = days,
                            kind = ev.tipo
                        )
                    )
                }
            }
        }

        list.sortedBy { it.daysRemaining }.take(12)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun calendarItemsForDate(
        date: LocalDate,
        events: List<CalendarEvent>,
        contacts: List<RubricaContact>,
        transactions: List<BudgetTransaction>
    ): List<CalendarDayItem> {
        val items = mutableListOf<CalendarDayItem>()

        OfflineCatalogs.builtInRecurrencesForYear(date.year)
            .filter { it.date == date }
            .forEach { rec ->
                items.add(CalendarDayItem(rec.title, "", rec.badge, "ricorrenza"))
            }

        events.forEach { ev ->
            val start = parseDateSafe(ev.data) ?: return@forEach
            val end = parseDateSafe(ev.dataFine) ?: start
            val matches = if (ev.ricorrenteAnnuale) {
                start.monthValue == date.monthValue && start.dayOfMonth == date.dayOfMonth
            } else {
                !date.isBefore(start) && !date.isAfter(end)
            }
            if (matches) {
                items.add(CalendarDayItem(ev.titolo, ev.descrizione, ev.ora.ifBlank { ev.tipo }, ev.tipo))
            }
        }

        contacts.forEach { c ->
            val bday = parseDateSafe(c.dataNascita) ?: return@forEach
            if (bday.monthValue == date.monthValue && bday.dayOfMonth == date.dayOfMonth) {
                val age = date.year - bday.year
                val ageText = if (age > 0) "$age anni" else ""
                items.add(CalendarDayItem("Compleanno ${c.fullName}", ageText, "Compleanno", "compleanno"))
            }
        }

        transactions.filter { !it.isEntrata && !it.pagata }.forEach { tx ->
            if (tx.rate.isNotEmpty()) {
                tx.rate.filter { !it.pagata }.forEach { rata ->
                    if (parseDateSafe(rata.scadenza) == date) {
                        items.add(
                            CalendarDayItem(
                                "Scadenza ${tx.titolo}",
                                "Rata ${rata.numero}/${tx.numeroRate} • € %.2f".format(rata.importo),
                                "Bolletta",
                                "scadenza"
                            )
                        )
                    }
                }
            } else {
                val due = parseDateSafe(tx.data)?.plusDays(tx.giorniScadenza.toLong())
                if (due == date) {
                    items.add(
                        CalendarDayItem(
                            "Scadenza ${tx.titolo}",
                            "€ %.2f".format(tx.importo),
                            "Bolletta",
                            "scadenza"
                        )
                    )
                }
            }
        }
        return items
    }

    // --- Mutations ---

    fun saveProfile(profile: UserProfile, onDone: (() -> Unit)? = null) {
        viewModelScope.launch {
            _isMutating.value = true
            repository.saveProfile(profile)
                .onSuccess {
                    _events.tryEmit("Profilo salvato")
                    onDone?.invoke()
                }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Errore salvataggio") }
            _isMutating.value = false
        }
    }

    fun addCustomSilos(name: String) {
        val clean = name.trim().take(40)
        if (clean.isBlank()) return
        val current = currentProfile.value
        if (current.silos.any { it.equals(clean, ignoreCase = true) }) return
        saveProfile(current.copy(silos = (current.silos + clean).take(20)))
    }

    fun saveContact(contact: RubricaContact, onDone: (() -> Unit)? = null) {
        viewModelScope.launch {
            _isMutating.value = true
            repository.saveContact(contact)
                .onSuccess {
                    _events.tryEmit("Contatto salvato")
                    onDone?.invoke()
                }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Errore contatto") }
            _isMutating.value = false
        }
    }

    fun importContactsFromText(rawText: String, fileName: String?, onReport: (String) -> Unit) {
        viewModelScope.launch {
            _isMutating.value = true
            val result = ContactImportParser.parseAuto(rawText, fileName, contactsList.value)
            if (result.imported.isEmpty()) {
                val msg = if (result.skippedDuplicates > 0) {
                    "Nessun nuovo contatto: ${result.skippedDuplicates} duplicati ignorati."
                } else {
                    "Nessun contatto valido trovato nel file."
                }
                onReport(msg)
            } else {
                repository.importContactsBatch(result.imported)
                    .onSuccess { count ->
                        onReport("Importati $count contatti in Transito (${result.skippedDuplicates} duplicati saltati).")
                    }
                    .onFailure {
                        onReport("Errore importazione: ${it.localizedMessage}")
                    }
            }
            _isMutating.value = false
        }
    }

    fun sortContactsToSilos(ids: List<String>, targetSilos: String, onDone: () -> Unit) {
        if (ids.isEmpty() || targetSilos.isBlank()) return
        viewModelScope.launch {
            _isMutating.value = true
            repository.sortContactsToSilos(ids, targetSilos)
                .onSuccess {
                    _events.tryEmit("${ids.size} contatti smistati in $targetSilos")
                    onDone()
                }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Errore smistamento") }
            _isMutating.value = false
        }
    }

    fun deleteContact(id: String) {
        viewModelScope.launch {
            repository.deleteContact(id)
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Errore eliminazione") }
        }
    }

    fun saveContainer(container: DocumentContainer, onDone: (() -> Unit)? = null) {
        viewModelScope.launch {
            repository.saveContainer(container)
                .onSuccess { onDone?.invoke() }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Errore contenitore") }
        }
    }

    fun deleteContainer(id: String) {
        viewModelScope.launch {
            repository.deleteContainer(id)
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Errore eliminazione") }
        }
    }

    fun saveDocument(doc: ArchiveDocument, onDone: (() -> Unit)? = null) {
        viewModelScope.launch {
            repository.saveDocument(doc)
                .onSuccess {
                    _events.tryEmit("Documento archiviato")
                    onDone?.invoke()
                }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Errore documento") }
        }
    }

    fun deleteDocument(id: String) {
        viewModelScope.launch {
            repository.deleteDocument(id)
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Errore eliminazione") }
        }
    }

    fun saveTransaction(tx: BudgetTransaction, onDone: (() -> Unit)? = null) {
        viewModelScope.launch {
            val baseDate = parseDateSafe(tx.data) ?: LocalDate.now()
            val generatedRate = if (!tx.isEntrata && tx.numeroRate > 1 && tx.rate.size != tx.numeroRate) {
                val perRata = (tx.importo / tx.numeroRate)
                (1..tx.numeroRate).map { n ->
                    val scad = baseDate.plusDays(tx.giorniScadenza.toLong()).plusMonths((n - 1).toLong())
                    InstallmentItem(n, scad.toString(), perRata, tx.pagata)
                }
            } else {
                tx.rate
            }
            repository.saveTransaction(tx.copy(rate = generatedRate))
                .onSuccess {
                    _events.tryEmit("Voce registrata")
                    onDone?.invoke()
                }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Errore bilancio") }
        }
    }

    fun toggleTransactionPaid(tx: BudgetTransaction) {
        val nextPaid = !tx.pagata
        val updatedRate = tx.rate.map { it.copy(pagata = nextPaid) }
        saveTransaction(tx.copy(pagata = nextPaid, rate = updatedRate))
    }

    fun toggleInstallmentPaid(tx: BudgetTransaction, index: Int) {
        val updatedRate = tx.rate.mapIndexed { idx, item ->
            if (idx == index) item.copy(pagata = !item.pagata) else item
        }
        val allPaid = updatedRate.isNotEmpty() && updatedRate.all { it.pagata }
        saveTransaction(tx.copy(rate = updatedRate, pagata = allPaid))
    }

    fun deleteTransaction(id: String) {
        viewModelScope.launch {
            repository.deleteTransaction(id)
        }
    }

    fun saveEvent(event: CalendarEvent, onDone: (() -> Unit)? = null) {
        viewModelScope.launch {
            repository.saveEvent(event)
                .onSuccess {
                    _events.tryEmit("Evento salvato")
                    onDone?.invoke()
                }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Errore evento") }
        }
    }

    fun deleteEvent(id: String) {
        viewModelScope.launch { repository.deleteEvent(id) }
    }

    fun saveFlyer(flyer: VolantinoItem, onDone: (() -> Unit)? = null) {
        viewModelScope.launch {
            repository.saveFlyer(flyer)
                .onSuccess { onDone?.invoke() }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Errore volantino") }
        }
    }

    fun seedDefaultFlyersIfEmpty() {
        if (flyersList.value.isNotEmpty()) return
        OfflineCatalogs.DEFAULT_VOLANTINI_PRESETS.forEach { (nome, cat, url) ->
            saveFlyer(
                VolantinoItem(
                    nome = nome,
                    insegna = nome.substringBefore(" "),
                    url = url,
                    categoria = cat,
                    dataVolantino = LocalDate.now().toString(),
                    preferito = true,
                    offertaAttiva = true
                )
            )
        }
    }

    fun deleteFlyer(id: String) {
        viewModelScope.launch { repository.deleteFlyer(id) }
    }

    fun saveOffer(offer: ProductOffer, onDone: (() -> Unit)? = null) {
        viewModelScope.launch {
            repository.saveOffer(offer)
                .onSuccess {
                    _events.tryEmit("Offerta salvata")
                    onDone?.invoke()
                }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Errore offerta") }
        }
    }

    fun deleteOffer(id: String) {
        viewModelScope.launch { repository.deleteOffer(id) }
    }

    fun saveApulianRecipeToMenu(recipe: ApulianRecipe) {
        saveRecipe(
            SavedRecipe(
                titolo = recipe.titolo,
                categoria = recipe.categoria,
                tempo = recipe.tempo,
                porzioni = recipe.porzioni,
                ingredienti = recipe.ingredienti,
                procedimento = recipe.procedimento,
                preferita = true
            )
        )
    }

    fun saveRecipe(recipe: SavedRecipe, onDone: (() -> Unit)? = null) {
        viewModelScope.launch {
            repository.saveRecipe(recipe)
                .onSuccess {
                    _events.tryEmit("Ricetta salvata nel Menu Personale")
                    onDone?.invoke()
                }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Errore ricetta") }
        }
    }

    fun deleteRecipe(id: String) {
        viewModelScope.launch { repository.deleteRecipe(id) }
    }

    fun saveStore(store: StoreLocation, onDone: (() -> Unit)? = null) {
        viewModelScope.launch {
            repository.saveStore(store)
                .onSuccess {
                    _events.tryEmit("Punto vendita salvato")
                    onDone?.invoke()
                }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Errore punto vendita") }
        }
    }

    fun deleteStore(id: String) {
        viewModelScope.launch { repository.deleteStore(id) }
    }

    fun saveVoiceNote(note: VoiceNote, onDone: (() -> Unit)? = null) {
        viewModelScope.launch {
            repository.saveVoiceNote(note)
                .onSuccess {
                    _events.tryEmit("Nota vocale salvata")
                    onDone?.invoke()
                }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Errore nota vocale") }
        }
    }

    fun deleteVoiceNote(id: String) {
        viewModelScope.launch { repository.deleteVoiceNote(id) }
    }

    fun saveInstitution(inst: InstitutionLink, onDone: (() -> Unit)? = null) {
        viewModelScope.launch {
            repository.saveInstitution(inst)
                .onSuccess {
                    _events.tryEmit("Ente salvato")
                    onDone?.invoke()
                }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Errore ente") }
        }
    }

    fun deleteInstitution(id: String) {
        viewModelScope.launch { repository.deleteInstitution(id) }
    }

    fun exportProfileJson(): String = repository.exportProfileJson(currentProfile.value)

    fun exportBackupJson(): String = repository.exportBackupJson(
        profile = currentProfile.value,
        contacts = contactsList.value,
        containers = containersList.value,
        documents = documentsList.value,
        transactions = transactionsList.value,
        events = calendarEventsList.value,
        flyers = flyersList.value,
        offers = offersList.value,
        recipes = recipesList.value,
        stores = storesList.value,
        voiceNotes = voiceNotesList.value
    )

    fun importBackupJson(jsonText: String) {
        viewModelScope.launch {
            _isMutating.value = true
            repository.importBackupJson(jsonText)
                .onSuccess { count ->
                    WebmasterGuardian.log("INFO", "Backup", "Imported $count items from JSON")
                    _events.tryEmit("Ripristinati $count elementi dal backup")
                }
                .onFailure {
                    _events.tryEmit("Backup non valido: ${it.localizedMessage}")
                }
            _isMutating.value = false
        }
    }

    fun deleteAccountAndData(
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            _isMutating.value = true
            val clearResult = repository.deleteAllUserData()
            if (clearResult.isFailure) {
                _isMutating.value = false
                onError(clearResult.exceptionOrNull()?.localizedMessage ?: "Errore cancellazione dati cloud")
                return@launch
            }
            val user = Firebase.auth.currentUser
            if (user != null) {
                runCatching { user.delete().await() }
                    .onSuccess {
                        _isMutating.value = false
                        onSuccess()
                    }
                    .onFailure { err ->
                        _isMutating.value = false
                        onError("Dati eliminati dal cloud. Per chiudere definitivamente l'account Google collegato esegui nuovamente l'accesso e riprova (${err.localizedMessage ?: "sessione scaduta"}).".trim())
                    }
            } else {
                _isMutating.value = false
                onSuccess()
            }
        }
    }

    companion object {
        fun parseDateSafe(raw: String): LocalDate? {
            val clean = raw.trim().take(10)
            if (clean.isBlank()) return null
            return runCatching { LocalDate.parse(clean) }.getOrNull()
                ?: runCatching {
                    val parts = clean.split('/', '-')
                    if (parts.size == 3 && parts[2].length == 4) {
                        LocalDate.of(parts[2].toInt(), parts[1].toInt(), parts[0].toInt())
                    } else null
                }.getOrNull()
        }
    }
}

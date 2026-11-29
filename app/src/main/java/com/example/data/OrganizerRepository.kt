package com.example.data

import com.example.model.ArchiveDocument
import com.example.model.BudgetTransaction
import com.example.model.CalendarEvent
import com.example.model.DocumentContainer
import com.example.model.InstallmentItem
import com.example.model.InstitutionLink
import com.example.model.ProductOffer
import com.example.model.RapidLinkItem
import com.example.model.RubricaContact
import com.example.model.SavedRecipe
import com.example.model.SocialLinkItem
import com.example.model.StoreLocation
import com.example.model.UserProfile
import com.example.model.VoiceNote
import com.example.model.VolantinoItem
import com.example.util.WebmasterGuardian
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject

class OrganizerRepository(
    private val db: FirebaseFirestore
) {
    private fun requireUserId(): String =
        Firebase.auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("Authenticated user required")

    private fun userRoot(uid: String) = db.collection("users").document(uid)

    // --- Observers ---

    fun observeProfile(uid: String): Flow<UserProfile> {
        require(uid.isNotBlank())
        return userRoot(uid).collection("profile").document("main").snapshots().map { snap ->
            if (!snap.exists()) {
                UserProfile(userId = uid)
            } else {
                snap.toObject(
                    UserProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ) ?: UserProfile(userId = uid)
            }
        }
    }

    fun observeContacts(uid: String): Flow<List<RubricaContact>> {
        require(uid.isNotBlank())
        return userRoot(uid).collection("contacts")
            .orderBy("updatedAt", Query.Direction.DESCENDING)
            .snapshots()
            .map { snap ->
                snap.documents.mapNotNull {
                    it.toObject(RubricaContact::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
            }
    }

    fun observeContainers(uid: String): Flow<List<DocumentContainer>> {
        require(uid.isNotBlank())
        return userRoot(uid).collection("containers")
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .snapshots()
            .map { snap ->
                snap.documents.mapNotNull {
                    it.toObject(DocumentContainer::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
            }
    }

    fun observeDocuments(uid: String): Flow<List<ArchiveDocument>> {
        require(uid.isNotBlank())
        return userRoot(uid).collection("documents")
            .orderBy("updatedAt", Query.Direction.DESCENDING)
            .snapshots()
            .map { snap ->
                snap.documents.mapNotNull {
                    it.toObject(ArchiveDocument::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
            }
    }

    fun observeTransactions(uid: String): Flow<List<BudgetTransaction>> {
        require(uid.isNotBlank())
        return userRoot(uid).collection("transactions")
            .orderBy("updatedAt", Query.Direction.DESCENDING)
            .snapshots()
            .map { snap ->
                snap.documents.mapNotNull {
                    it.toObject(BudgetTransaction::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
            }
    }

    fun observeEvents(uid: String): Flow<List<CalendarEvent>> {
        require(uid.isNotBlank())
        return userRoot(uid).collection("events")
            .orderBy("data", Query.Direction.ASCENDING)
            .snapshots()
            .map { snap ->
                snap.documents.mapNotNull {
                    it.toObject(CalendarEvent::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
            }
    }

    fun observeFlyers(uid: String): Flow<List<VolantinoItem>> {
        require(uid.isNotBlank())
        return userRoot(uid).collection("flyers")
            .orderBy("updatedAt", Query.Direction.DESCENDING)
            .snapshots()
            .map { snap ->
                snap.documents.mapNotNull {
                    it.toObject(VolantinoItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
            }
    }

    fun observeOffers(uid: String): Flow<List<ProductOffer>> {
        require(uid.isNotBlank())
        return userRoot(uid).collection("offers")
            .orderBy("updatedAt", Query.Direction.DESCENDING)
            .snapshots()
            .map { snap ->
                snap.documents.mapNotNull {
                    it.toObject(ProductOffer::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
            }
    }

    fun observeRecipes(uid: String): Flow<List<SavedRecipe>> {
        require(uid.isNotBlank())
        return userRoot(uid).collection("recipes")
            .orderBy("updatedAt", Query.Direction.DESCENDING)
            .snapshots()
            .map { snap ->
                snap.documents.mapNotNull {
                    it.toObject(SavedRecipe::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
            }
    }

    fun observeStores(uid: String): Flow<List<StoreLocation>> {
        require(uid.isNotBlank())
        return userRoot(uid).collection("stores")
            .orderBy("updatedAt", Query.Direction.DESCENDING)
            .snapshots()
            .map { snap ->
                snap.documents.mapNotNull {
                    it.toObject(StoreLocation::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
            }
    }

    fun observeVoiceNotes(uid: String): Flow<List<VoiceNote>> {
        require(uid.isNotBlank())
        return userRoot(uid).collection("voice_notes")
            .orderBy("updatedAt", Query.Direction.DESCENDING)
            .snapshots()
            .map { snap ->
                snap.documents.mapNotNull {
                    it.toObject(VoiceNote::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
            }
    }

    fun observeInstitutions(uid: String): Flow<List<InstitutionLink>> {
        require(uid.isNotBlank())
        return userRoot(uid).collection("institutions")
            .orderBy("updatedAt", Query.Direction.DESCENDING)
            .snapshots()
            .map { snap ->
                snap.documents.mapNotNull {
                    it.toObject(InstitutionLink::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
            }
    }

    // --- Safe Mutation Helper ---

    private suspend fun <T> safeWrite(
        op: OperationType,
        path: String,
        block: suspend (uid: String) -> T
    ): Result<T> {
        return try {
            val uid = requireUserId()
            Result.success(block(uid))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, op, path)
            WebmasterGuardian.log("ERROR", "Firestore/${op.value}", "$path -> ${e.localizedMessage}")
            Result.failure(e)
        }
    }

    // --- Profile ---

    suspend fun saveProfile(profile: UserProfile): Result<Unit> =
        safeWrite(OperationType.WRITE, "profile/main") { uid ->
            val ref = userRoot(uid).collection("profile").document("main")
            val exists = ref.get().await().exists()
            val mutablePayload = mutableMapOf<String, Any>(
                "nome" to profile.nome.trim().take(60),
                "cognome" to profile.cognome.trim().take(60),
                "telefono" to profile.telefono.trim().take(40),
                "telefono2" to profile.telefono2.trim().take(40),
                "email" to profile.email.trim().take(120),
                "email2" to profile.email2.trim().take(120),
                "indirizzo" to profile.indirizzo.trim().take(200),
                "citta" to profile.citta.trim().take(80),
                "regione" to profile.regione.trim().ifBlank { "Lombardia" }.take(60),
                "cap" to profile.cap.trim().take(20),
                "cartaIdentita" to profile.cartaIdentita.trim().take(40),
                "codiceFiscale" to profile.codiceFiscale.trim().uppercase().take(24),
                "showCiOnCard" to profile.showCiOnCard,
                "showCfOnCard" to profile.showCfOnCard,
                "sitoWeb" to profile.sitoWeb.trim().take(240),
                "sitoDescrizione" to profile.sitoDescrizione.trim().take(240),
                "photoUri" to profile.photoUri.trim().take(500),
                "socialLinks" to profile.socialLinks.take(10).map { it.toMap() },
                "rapidLinks" to profile.rapidLinks.take(12).map { it.toMap() },
                "silos" to profile.silos.filter { it.isNotBlank() }.distinct().take(20),
                "volantiniHomeUrl" to profile.volantiniHomeUrl.ifBlank { UserProfile.DEFAULT_VOLANTINI_URL }.take(300),
                "proverbiUrl" to profile.proverbiUrl.ifBlank { UserProfile.DEFAULT_PROVERBI_URL }.take(300),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (exists) {
                ref.update(mutablePayload).await()
            } else {
                mutablePayload["userId"] = uid
                mutablePayload["createdAt"] = FieldValue.serverTimestamp()
                ref.set(mutablePayload).await()
            }
        }

    // --- Contacts ---

    suspend fun saveContact(contact: RubricaContact): Result<String> =
        safeWrite(if (contact.id.isBlank()) OperationType.CREATE else OperationType.UPDATE, "contacts") { uid ->
            val col = userRoot(uid).collection("contacts")
            val isNew = contact.id.isBlank()
            val ref = if (isNew) col.document() else col.document(contact.id)
            val payload = mutableMapOf<String, Any>(
                "nome" to contact.nome.trim().ifBlank { "Contatto" }.take(80),
                "cognome" to contact.cognome.trim().take(80),
                "tipo" to contact.tipo.ifBlank { "person" },
                "telefono" to contact.telefono.trim().take(40),
                "telefono2" to contact.telefono2.trim().take(40),
                "email" to contact.email.trim().take(120),
                "indirizzo" to contact.indirizzo.trim().take(200),
                "silos" to contact.silos.trim().take(60),
                "inTransito" to contact.inTransito,
                "daCompletare" to contact.daCompletare,
                "dataNascita" to contact.dataNascita.trim().take(20),
                "sesso" to (if (contact.sesso in listOf("M", "F")) contact.sesso else ""),
                "luogoNascita" to contact.luogoNascita.trim().take(80),
                "codiceFiscale" to contact.codiceFiscale.trim().uppercase().take(24),
                "note" to contact.note.trim().take(1000),
                "altriCampi" to contact.altriCampi.trim().take(500),
                "favorite" to contact.favorite,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isNew) {
                payload["userId"] = uid
                payload["createdAt"] = FieldValue.serverTimestamp()
                ref.set(payload).await()
            } else {
                ref.update(payload).await()
            }
            ref.id
        }

    suspend fun importContactsBatch(contacts: List<RubricaContact>): Result<Int> =
        safeWrite(OperationType.CREATE, "contacts/batch") { uid ->
            val col = userRoot(uid).collection("contacts")
            var saved = 0
            contacts.chunked(250).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { contact ->
                    val ref = col.document()
                    val payload = mapOf<String, Any>(
                        "userId" to uid,
                        "nome" to contact.nome.trim().ifBlank { "Contatto" }.take(80),
                        "cognome" to contact.cognome.trim().take(80),
                        "tipo" to contact.tipo.ifBlank { "person" },
                        "telefono" to contact.telefono.trim().take(40),
                        "telefono2" to contact.telefono2.trim().take(40),
                        "email" to contact.email.trim().take(120),
                        "indirizzo" to contact.indirizzo.trim().take(200),
                        "silos" to contact.silos.trim().take(60),
                        "inTransito" to contact.inTransito,
                        "daCompletare" to contact.daCompletare,
                        "dataNascita" to contact.dataNascita.trim().take(20),
                        "sesso" to (if (contact.sesso in listOf("M", "F")) contact.sesso else ""),
                        "luogoNascita" to contact.luogoNascita.trim().take(80),
                        "codiceFiscale" to contact.codiceFiscale.trim().uppercase().take(24),
                        "note" to contact.note.trim().take(1000),
                        "altriCampi" to contact.altriCampi.trim().take(500),
                        "favorite" to contact.favorite,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    batch.set(ref, payload)
                    saved++
                }
                batch.commit().await()
            }
            saved
        }

    suspend fun sortContactsToSilos(contactIds: List<String>, targetSilos: String): Result<Unit> =
        safeWrite(OperationType.UPDATE, "contacts/sort") { uid ->
            val col = userRoot(uid).collection("contacts")
            contactIds.chunked(250).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { id ->
                    batch.update(
                        col.document(id),
                        mapOf(
                            "silos" to targetSilos.trim().take(60),
                            "inTransito" to false,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                batch.commit().await()
            }
        }

    suspend fun deleteContact(id: String): Result<Unit> =
        safeWrite(OperationType.DELETE, "contacts/$id") { uid ->
            userRoot(uid).collection("contacts").document(id).delete().await()
        }

    // --- Cassetto Containers & Documents ---

    suspend fun saveContainer(container: DocumentContainer): Result<String> =
        safeWrite(if (container.id.isBlank()) OperationType.CREATE else OperationType.UPDATE, "containers") { uid ->
            val col = userRoot(uid).collection("containers")
            val isNew = container.id.isBlank()
            val ref = if (isNew) col.document() else col.document(container.id)
            val payload = mutableMapOf<String, Any>(
                "nome" to container.nome.trim().ifBlank { "Archivio" }.take(60),
                "descrizione" to container.descrizione.trim().take(200),
                "accentKey" to container.accentKey.ifBlank { "gold" },
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isNew) {
                payload["userId"] = uid
                payload["createdAt"] = FieldValue.serverTimestamp()
                ref.set(payload).await()
            } else {
                ref.update(payload).await()
            }
            ref.id
        }

    suspend fun deleteContainer(id: String): Result<Unit> =
        safeWrite(OperationType.DELETE, "containers/$id") { uid ->
            userRoot(uid).collection("containers").document(id).delete().await()
        }

    suspend fun saveDocument(doc: ArchiveDocument): Result<String> =
        safeWrite(if (doc.id.isBlank()) OperationType.CREATE else OperationType.UPDATE, "documents") { uid ->
            val col = userRoot(uid).collection("documents")
            val isNew = doc.id.isBlank()
            val ref = if (isNew) col.document() else col.document(doc.id)
            val payload = mutableMapOf<String, Any>(
                "titolo" to doc.titolo.trim().ifBlank { "Documento" }.take(120),
                "descrizione" to doc.descrizione.trim().take(600),
                "codicePertinenza" to doc.codicePertinenza.trim().take(60),
                "contenitoreId" to doc.contenitoreId.trim().take(128),
                "contenitoreNome" to doc.contenitoreNome.trim().take(60),
                "fileName" to doc.fileName.trim().take(160),
                "mimeType" to doc.mimeType.trim().take(100),
                "localUri" to doc.localUri.trim().take(500),
                "scadenza" to doc.scadenza.trim().take(20),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isNew) {
                payload["userId"] = uid
                payload["createdAt"] = FieldValue.serverTimestamp()
                ref.set(payload).await()
            } else {
                ref.update(payload).await()
            }
            ref.id
        }

    suspend fun deleteDocument(id: String): Result<Unit> =
        safeWrite(OperationType.DELETE, "documents/$id") { uid ->
            userRoot(uid).collection("documents").document(id).delete().await()
        }

    // --- Budget Transactions ---

    suspend fun saveTransaction(tx: BudgetTransaction): Result<String> =
        safeWrite(if (tx.id.isBlank()) OperationType.CREATE else OperationType.UPDATE, "transactions") { uid ->
            val col = userRoot(uid).collection("transactions")
            val isNew = tx.id.isBlank()
            val ref = if (isNew) col.document() else col.document(tx.id)
            val safeDueDays = if (tx.giorniScadenza in listOf(0, 30, 60)) tx.giorniScadenza else 30
            val safeInstallments = tx.numeroRate.coerceIn(1, 60)
            val payload = mutableMapOf<String, Any>(
                "entryKind" to (if (tx.entryKind == "entrata") "entrata" else "uscita"),
                "titolo" to tx.titolo.trim().ifBlank { "Voce" }.take(100),
                "categoria" to tx.categoria.trim().take(60),
                "importo" to tx.importo.coerceIn(0.0, 10_000_000.0),
                "ricorrente" to tx.ricorrente,
                "data" to tx.data.trim().ifBlank { java.time.LocalDate.now().toString() }.take(20),
                "giorniScadenza" to safeDueDays,
                "numeroRate" to safeInstallments,
                "pagata" to tx.pagata,
                "rate" to tx.rate.take(60).map { it.toMap() },
                "note" to tx.note.trim().take(500),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isNew) {
                payload["userId"] = uid
                payload["createdAt"] = FieldValue.serverTimestamp()
                ref.set(payload).await()
            } else {
                ref.update(payload).await()
            }
            ref.id
        }

    suspend fun deleteTransaction(id: String): Result<Unit> =
        safeWrite(OperationType.DELETE, "transactions/$id") { uid ->
            userRoot(uid).collection("transactions").document(id).delete().await()
        }

    // --- Calendar Events ---

    suspend fun saveEvent(event: CalendarEvent): Result<String> =
        safeWrite(if (event.id.isBlank()) OperationType.CREATE else OperationType.UPDATE, "events") { uid ->
            val col = userRoot(uid).collection("events")
            val isNew = event.id.isBlank()
            val ref = if (isNew) col.document() else col.document(event.id)
            val validType = if (event.tipo in listOf("appuntamento", "ricorrenza", "compleanno", "scadenza")) {
                event.tipo
            } else {
                "appuntamento"
            }
            val payload = mutableMapOf<String, Any>(
                "titolo" to event.titolo.trim().ifBlank { "Evento" }.take(100),
                "descrizione" to event.descrizione.trim().take(500),
                "data" to event.data.trim().ifBlank { java.time.LocalDate.now().toString() }.take(20),
                "dataFine" to event.dataFine.trim().take(20),
                "ora" to event.ora.trim().take(10),
                "tipo" to validType,
                "ricorrenteAnnuale" to event.ricorrenteAnnuale,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isNew) {
                payload["userId"] = uid
                payload["createdAt"] = FieldValue.serverTimestamp()
                ref.set(payload).await()
            } else {
                ref.update(payload).await()
            }
            ref.id
        }

    suspend fun deleteEvent(id: String): Result<Unit> =
        safeWrite(OperationType.DELETE, "events/$id") { uid ->
            userRoot(uid).collection("events").document(id).delete().await()
        }

    // --- Flyers & Offers ---

    suspend fun saveFlyer(flyer: VolantinoItem): Result<String> =
        safeWrite(if (flyer.id.isBlank()) OperationType.CREATE else OperationType.UPDATE, "flyers") { uid ->
            val col = userRoot(uid).collection("flyers")
            val isNew = flyer.id.isBlank()
            val ref = if (isNew) col.document() else col.document(flyer.id)
            val payload = mutableMapOf<String, Any>(
                "nome" to flyer.nome.trim().ifBlank { "Volantino" }.take(100),
                "insegna" to flyer.insegna.trim().take(80),
                "url" to flyer.url.trim().ifBlank { UserProfile.DEFAULT_VOLANTINI_URL }.take(400),
                "categoria" to flyer.categoria.trim().take(60),
                "dataVolantino" to flyer.dataVolantino.trim().take(20),
                "preferito" to flyer.preferito,
                "offertaAttiva" to flyer.offertaAttiva,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isNew) {
                payload["userId"] = uid
                payload["createdAt"] = FieldValue.serverTimestamp()
                ref.set(payload).await()
            } else {
                ref.update(payload).await()
            }
            ref.id
        }

    suspend fun deleteFlyer(id: String): Result<Unit> =
        safeWrite(OperationType.DELETE, "flyers/$id") { uid ->
            userRoot(uid).collection("flyers").document(id).delete().await()
        }

    suspend fun saveOffer(offer: ProductOffer): Result<String> =
        safeWrite(if (offer.id.isBlank()) OperationType.CREATE else OperationType.UPDATE, "offers") { uid ->
            val col = userRoot(uid).collection("offers")
            val isNew = offer.id.isBlank()
            val ref = if (isNew) col.document() else col.document(offer.id)
            val safeUnit = if (offer.unita in listOf("kg", "g", "l", "ml", "pz")) offer.unita else "pz"
            val payload = mutableMapOf<String, Any>(
                "prodotto" to offer.prodotto.trim().ifBlank { "Prodotto" }.take(120),
                "insegna" to offer.insegna.trim().ifBlank { "Punto Vendita" }.take(80),
                "prezzo" to offer.prezzo.coerceIn(0.0, 100_000.0),
                "qta" to offer.qta.coerceIn(0.001, 100_000.0),
                "unita" to safeUnit,
                "validoDal" to offer.validoDal.trim().take(20),
                "validoAl" to offer.validoAl.trim().take(20),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isNew) {
                payload["userId"] = uid
                payload["createdAt"] = FieldValue.serverTimestamp()
                ref.set(payload).await()
            } else {
                ref.update(payload).await()
            }
            ref.id
        }

    suspend fun deleteOffer(id: String): Result<Unit> =
        safeWrite(OperationType.DELETE, "offers/$id") { uid ->
            userRoot(uid).collection("offers").document(id).delete().await()
        }

    // --- Recipes ---

    suspend fun saveRecipe(recipe: SavedRecipe): Result<String> =
        safeWrite(if (recipe.id.isBlank()) OperationType.CREATE else OperationType.UPDATE, "recipes") { uid ->
            val col = userRoot(uid).collection("recipes")
            val isNew = recipe.id.isBlank()
            val ref = if (isNew) col.document() else col.document(recipe.id)
            val payload = mutableMapOf<String, Any>(
                "titolo" to recipe.titolo.trim().ifBlank { "Ricetta" }.take(120),
                "categoria" to recipe.categoria.trim().take(60),
                "tempo" to recipe.tempo.trim().take(40),
                "porzioni" to recipe.porzioni.coerceIn(1, 50),
                "ingredienti" to recipe.ingredienti.map { it.trim() }.filter { it.isNotBlank() }.take(40),
                "procedimento" to recipe.procedimento.trim().take(3000),
                "note" to recipe.note.trim().take(500),
                "preferita" to recipe.preferita,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isNew) {
                payload["userId"] = uid
                payload["createdAt"] = FieldValue.serverTimestamp()
                ref.set(payload).await()
            } else {
                ref.update(payload).await()
            }
            ref.id
        }

    suspend fun deleteRecipe(id: String): Result<Unit> =
        safeWrite(OperationType.DELETE, "recipes/$id") { uid ->
            userRoot(uid).collection("recipes").document(id).delete().await()
        }

    // --- Stores ---

    suspend fun saveStore(store: StoreLocation): Result<String> =
        safeWrite(if (store.id.isBlank()) OperationType.CREATE else OperationType.UPDATE, "stores") { uid ->
            val col = userRoot(uid).collection("stores")
            val isNew = store.id.isBlank()
            val ref = if (isNew) col.document() else col.document(store.id)
            val payload = mutableMapOf<String, Any>(
                "nome" to store.nome.trim().ifBlank { "Punto Vendita" }.take(100),
                "insegna" to store.insegna.trim().take(80),
                "indirizzo" to store.indirizzo.trim().take(200),
                "categoria" to store.categoria.trim().take(60),
                "lat" to store.lat.coerceIn(-90.0, 90.0),
                "lng" to store.lng.coerceIn(-180.0, 180.0),
                "preferito" to store.preferito,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isNew) {
                payload["userId"] = uid
                payload["createdAt"] = FieldValue.serverTimestamp()
                ref.set(payload).await()
            } else {
                ref.update(payload).await()
            }
            ref.id
        }

    suspend fun deleteStore(id: String): Result<Unit> =
        safeWrite(OperationType.DELETE, "stores/$id") { uid ->
            userRoot(uid).collection("stores").document(id).delete().await()
        }

    // --- Voice Notes ---

    suspend fun saveVoiceNote(note: VoiceNote): Result<String> =
        safeWrite(if (note.id.isBlank()) OperationType.CREATE else OperationType.UPDATE, "voice_notes") { uid ->
            val col = userRoot(uid).collection("voice_notes")
            val isNew = note.id.isBlank()
            val ref = if (isNew) col.document() else col.document(note.id)
            val payload = mutableMapOf<String, Any>(
                "titolo" to note.titolo.trim().ifBlank { "Nota Vocale" }.take(120),
                "corpo" to note.corpo.trim().take(4000),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isNew) {
                payload["userId"] = uid
                payload["createdAt"] = FieldValue.serverTimestamp()
                ref.set(payload).await()
            } else {
                ref.update(payload).await()
            }
            ref.id
        }

    suspend fun deleteVoiceNote(id: String): Result<Unit> =
        safeWrite(OperationType.DELETE, "voice_notes/$id") { uid ->
            userRoot(uid).collection("voice_notes").document(id).delete().await()
        }

    // --- Custom Institutions ---

    suspend fun saveInstitution(inst: InstitutionLink): Result<String> =
        safeWrite(if (inst.id.isBlank()) OperationType.CREATE else OperationType.UPDATE, "institutions") { uid ->
            val col = userRoot(uid).collection("institutions")
            val isNew = inst.id.isBlank()
            val ref = if (isNew) col.document() else col.document(inst.id)
            val payload = mutableMapOf<String, Any>(
                "nome" to inst.nome.trim().ifBlank { "Ente" }.take(100),
                "categoria" to inst.categoria.trim().take(60),
                "url" to inst.url.trim().ifBlank { "https://www.italia.it/" }.take(400),
                "telefono" to inst.telefono.trim().take(40),
                "note" to inst.note.trim().take(300),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isNew) {
                payload["userId"] = uid
                payload["createdAt"] = FieldValue.serverTimestamp()
                ref.set(payload).await()
            } else {
                ref.update(payload).await()
            }
            ref.id
        }

    suspend fun deleteInstitution(id: String): Result<Unit> =
        safeWrite(OperationType.DELETE, "institutions/$id") { uid ->
            userRoot(uid).collection("institutions").document(id).delete().await()
        }

    // --- JSON Export & Backup Restore ---

    fun exportProfileJson(profile: UserProfile): String {
        val root = JSONObject()
        root.put("app", "Persona Organizer")
        root.put("schema", "persona_profile_v1")
        root.put("exportedAt", java.time.Instant.now().toString())
        root.put("personaProfile", JSONObject().apply {
            put("id", profile.id)
            put("userId", profile.userId)
            put("nome", profile.nome)
            put("cognome", profile.cognome)
            put("fullName", profile.fullName)
            put("telefono", profile.telefono)
            put("telefono2", profile.telefono2)
            put("email", profile.email)
            put("email2", profile.email2)
            put("indirizzo", profile.indirizzo)
            put("citta", profile.citta)
            put("regione", profile.regione)
            put("cap", profile.cap)
            put("codiceFiscale", profile.codiceFiscale)
            put("cartaIdentita", if (profile.showCiOnCard) profile.cartaIdentita else "")
            put("sitoWeb", profile.sitoWeb)
            put("sitoDescrizione", profile.sitoDescrizione)
            put("silos", JSONArray(profile.silos))
            put("socialLinks", JSONArray().apply {
                profile.socialLinks.forEach { link ->
                    put(JSONObject().apply {
                        put("tipo", link.tipo)
                        put("nome", link.nome)
                        put("url", link.url)
                    })
                }
            })
            put("rapidLinks", JSONArray().apply {
                profile.rapidLinks.forEach { link ->
                    put(JSONObject().apply {
                        put("nome", link.nome)
                        put("url", link.url)
                    })
                }
            })
        })
        return root.toString(2)
    }

    fun exportBackupJson(
        profile: UserProfile,
        contacts: List<RubricaContact>,
        containers: List<DocumentContainer>,
        documents: List<ArchiveDocument>,
        transactions: List<BudgetTransaction>,
        events: List<CalendarEvent>,
        flyers: List<VolantinoItem>,
        offers: List<ProductOffer>,
        recipes: List<SavedRecipe>,
        stores: List<StoreLocation>,
        voiceNotes: List<VoiceNote>
    ): String {
        val root = JSONObject()
        root.put("app", "Persona Organizer")
        root.put("developer", "Giovanni Burdi © 2026")
        root.put("exportedAt", java.time.Instant.now().toString())
        root.put("profile", JSONObject().apply {
            put("nome", profile.nome)
            put("cognome", profile.cognome)
            put("telefono", profile.telefono)
            put("telefono2", profile.telefono2)
            put("email", profile.email)
            put("email2", profile.email2)
            put("indirizzo", profile.indirizzo)
            put("citta", profile.citta)
            put("regione", profile.regione)
            put("cap", profile.cap)
            put("codiceFiscale", profile.codiceFiscale)
            put("sitoWeb", profile.sitoWeb)
            put("sitoDescrizione", profile.sitoDescrizione)
            put("silos", JSONArray(profile.silos))
        })
        root.put("contacts", JSONArray().apply {
            contacts.forEach { c ->
                put(JSONObject().apply {
                    put("nome", c.nome)
                    put("cognome", c.cognome)
                    put("tipo", c.tipo)
                    put("telefono", c.telefono)
                    put("telefono2", c.telefono2)
                    put("email", c.email)
                    put("indirizzo", c.indirizzo)
                    put("silos", c.silos)
                    put("inTransito", c.inTransito)
                    put("dataNascita", c.dataNascita)
                    put("codiceFiscale", c.codiceFiscale)
                    put("note", c.note)
                })
            }
        })
        root.put("containers", JSONArray().apply {
            containers.forEach { ct ->
                put(JSONObject().apply {
                    put("nome", ct.nome)
                    put("descrizione", ct.descrizione)
                    put("accentKey", ct.accentKey)
                })
            }
        })
        root.put("documents", JSONArray().apply {
            documents.forEach { d ->
                put(JSONObject().apply {
                    put("titolo", d.titolo)
                    put("descrizione", d.descrizione)
                    put("codicePertinenza", d.codicePertinenza)
                    put("contenitoreNome", d.contenitoreNome)
                    put("fileName", d.fileName)
                    put("scadenza", d.scadenza)
                })
            }
        })
        root.put("transactions", JSONArray().apply {
            transactions.forEach { t ->
                put(JSONObject().apply {
                    put("entryKind", t.entryKind)
                    put("titolo", t.titolo)
                    put("categoria", t.categoria)
                    put("importo", t.importo)
                    put("ricorrente", t.ricorrente)
                    put("data", t.data)
                    put("giorniScadenza", t.giorniScadenza)
                    put("numeroRate", t.numeroRate)
                    put("pagata", t.pagata)
                    put("note", t.note)
                })
            }
        })
        root.put("events", JSONArray().apply {
            events.forEach { e ->
                put(JSONObject().apply {
                    put("titolo", e.titolo)
                    put("descrizione", e.descrizione)
                    put("data", e.data)
                    put("ora", e.ora)
                    put("tipo", e.tipo)
                    put("ricorrenteAnnuale", e.ricorrenteAnnuale)
                })
            }
        })
        root.put("flyers", JSONArray().apply {
            flyers.forEach { f ->
                put(JSONObject().apply {
                    put("nome", f.nome)
                    put("insegna", f.insegna)
                    put("url", f.url)
                    put("categoria", f.categoria)
                    put("dataVolantino", f.dataVolantino)
                    put("preferito", f.preferito)
                    put("offertaAttiva", f.offertaAttiva)
                })
            }
        })
        root.put("offers", JSONArray().apply {
            offers.forEach { o ->
                put(JSONObject().apply {
                    put("prodotto", o.prodotto)
                    put("insegna", o.insegna)
                    put("prezzo", o.prezzo)
                    put("qta", o.qta)
                    put("unita", o.unita)
                    put("validoAl", o.validoAl)
                })
            }
        })
        root.put("recipes", JSONArray().apply {
            recipes.forEach { r ->
                put(JSONObject().apply {
                    put("titolo", r.titolo)
                    put("categoria", r.categoria)
                    put("tempo", r.tempo)
                    put("porzioni", r.porzioni)
                    put("ingredienti", JSONArray(r.ingredienti))
                    put("procedimento", r.procedimento)
                    put("preferita", r.preferita)
                })
            }
        })
        root.put("stores", JSONArray().apply {
            stores.forEach { s ->
                put(JSONObject().apply {
                    put("nome", s.nome)
                    put("insegna", s.insegna)
                    put("indirizzo", s.indirizzo)
                    put("categoria", s.categoria)
                    put("lat", s.lat)
                    put("lng", s.lng)
                    put("preferito", s.preferito)
                })
            }
        })
        root.put("voiceNotes", JSONArray().apply {
            voiceNotes.forEach { v ->
                put(JSONObject().apply {
                    put("titolo", v.titolo)
                    put("corpo", v.corpo)
                })
            }
        })
        return root.toString(2)
    }

    suspend fun importBackupJson(jsonText: String): Result<Int> =
        safeWrite(OperationType.CREATE, "backup/restore") { _ ->
            val root = JSONObject(jsonText)
            var restoredCount = 0

            root.optJSONObject("profile")?.let { p ->
                val silosList = mutableListOf<String>()
                p.optJSONArray("silos")?.let { arr ->
                    for (i in 0 until arr.length()) {
                        val s = arr.optString(i)
                        if (s.isNotBlank()) silosList.add(s)
                    }
                }
                saveProfile(
                    UserProfile(
                        nome = p.optString("nome"),
                        cognome = p.optString("cognome"),
                        telefono = p.optString("telefono"),
                        telefono2 = p.optString("telefono2"),
                        email = p.optString("email"),
                        email2 = p.optString("email2"),
                        indirizzo = p.optString("indirizzo"),
                        citta = p.optString("citta"),
                        regione = p.optString("regione", "Lombardia"),
                        cap = p.optString("cap"),
                        codiceFiscale = p.optString("codiceFiscale"),
                        sitoWeb = p.optString("sitoWeb"),
                        sitoDescrizione = p.optString("sitoDescrizione"),
                        silos = silosList.ifEmpty { UserProfile.DEFAULT_SILOS }
                    )
                )
                restoredCount++
            }

            root.optJSONArray("contacts")?.let { arr ->
                val batch = mutableListOf<RubricaContact>()
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    batch.add(
                        RubricaContact(
                            nome = o.optString("nome", "Contatto"),
                            cognome = o.optString("cognome"),
                            tipo = o.optString("tipo", "person"),
                            telefono = o.optString("telefono"),
                            telefono2 = o.optString("telefono2"),
                            email = o.optString("email"),
                            indirizzo = o.optString("indirizzo"),
                            silos = o.optString("silos", "Preferiti"),
                            inTransito = o.optBoolean("inTransito", false),
                            dataNascita = o.optString("dataNascita"),
                            codiceFiscale = o.optString("codiceFiscale"),
                            note = o.optString("note")
                        )
                    )
                }
                if (batch.isNotEmpty()) {
                    importContactsBatch(batch)
                    restoredCount += batch.size
                }
            }

            root.optJSONArray("transactions")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    saveTransaction(
                        BudgetTransaction(
                            entryKind = o.optString("entryKind", "uscita"),
                            titolo = o.optString("titolo", "Voce"),
                            categoria = o.optString("categoria"),
                            importo = o.optDouble("importo", 0.0),
                            ricorrente = o.optBoolean("ricorrente", false),
                            data = o.optString("data", java.time.LocalDate.now().toString()),
                            giorniScadenza = o.optInt("giorniScadenza", 30),
                            numeroRate = o.optInt("numeroRate", 1),
                            pagata = o.optBoolean("pagata", false),
                            note = o.optString("note")
                        )
                    )
                    restoredCount++
                }
            }

            root.optJSONArray("events")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    saveEvent(
                        CalendarEvent(
                            titolo = o.optString("titolo", "Evento"),
                            descrizione = o.optString("descrizione"),
                            data = o.optString("data", java.time.LocalDate.now().toString()),
                            ora = o.optString("ora"),
                            tipo = o.optString("tipo", "appuntamento"),
                            ricorrenteAnnuale = o.optBoolean("ricorrenteAnnuale", false)
                        )
                    )
                    restoredCount++
                }
            }

            root.optJSONArray("voiceNotes")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    saveVoiceNote(
                        VoiceNote(
                            titolo = o.optString("titolo", "Nota"),
                            corpo = o.optString("corpo")
                        )
                    )
                    restoredCount++
                }
            }
            restoredCount
        }

    suspend fun deleteAllUserData(): Result<Unit> =
        safeWrite(OperationType.DELETE, "users/deleteAll") { uid ->
            val subcollections = listOf(
                "profile", "contacts", "containers", "documents",
                "transactions", "events", "flyers", "offers",
                "recipes", "stores", "voice_notes", "institutions"
            )
            subcollections.forEach { colName ->
                val docs = userRoot(uid).collection(colName).get().await().documents
                docs.chunked(250).forEach { chunk ->
                    val batch = db.batch()
                    chunk.forEach { doc -> batch.delete(doc.reference) }
                    batch.commit().await()
                }
            }
        }
}

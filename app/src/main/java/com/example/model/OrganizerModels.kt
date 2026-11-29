package com.example.model

import androidx.annotation.Keep
import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.JewelAmber
import com.example.ui.theme.JewelAmethyst
import com.example.ui.theme.JewelEmerald
import com.example.ui.theme.JewelRose
import com.example.ui.theme.JewelSapphire
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class AppModule {
    HOME,
    RUBRICA,
    CASSETTO,
    BILANCIO,
    VOLANTINI,
    RICETTE,
    PUNTI_VENDITA,
    ENTI,
    TOOL,
    IMPOSTAZIONI,
    WEBMASTER
}

enum class JewelAccent(
    val key: String,
    @param:StringRes val labelRes: Int,
    val color: Color
) {
    GOLD("gold", R.string.accent_gold, ChampagneGold),
    EMERALD("emerald", R.string.accent_emerald, JewelEmerald),
    SAPPHIRE("sapphire", R.string.accent_sapphire, JewelSapphire),
    AMETHYST("amethyst", R.string.accent_amethyst, JewelAmethyst),
    ROSE("rose", R.string.accent_rose, JewelRose),
    AMBER("amber", R.string.accent_amber, JewelAmber);

    companion object {
        fun fromKey(key: String?): JewelAccent =
            entries.firstOrNull { it.key == key } ?: GOLD
    }
}

enum class ContactType(val key: String) {
    PERSON("person"),
    COMPANY("company"),
    UTILITY("utility"),
    ENTITY("entity");

    companion object {
        fun fromKey(key: String?): ContactType =
            entries.firstOrNull { it.key == key } ?: PERSON
    }
}

enum class CalendarViewMode {
    DAY,
    WEEK,
    MONTH
}

enum class OfferUnit(val key: String, val label: String) {
    KG("kg", "kg"),
    G("g", "g"),
    L("l", "L"),
    ML("ml", "mL"),
    PZ("pz", "pz");

    companion object {
        fun fromKey(key: String?): OfferUnit =
            entries.firstOrNull { it.key == key } ?: PZ
    }
}

@Keep
@IgnoreExtraProperties
data class SocialLinkItem(
    val tipo: String = "LinkedIn",
    val nome: String = "",
    val url: String = ""
) {
    fun toMap(): Map<String, Any> = mapOf(
        "tipo" to tipo.take(40),
        "nome" to nome.take(60),
        "url" to url.take(240)
    )
}

@Keep
@IgnoreExtraProperties
data class RapidLinkItem(
    val nome: String = "",
    val url: String = ""
) {
    fun toMap(): Map<String, Any> = mapOf(
        "nome" to nome.take(60),
        "url" to url.take(240)
    )
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "main",
    val userId: String = "",
    val nome: String = "",
    val cognome: String = "",
    val telefono: String = "",
    val telefono2: String = "",
    val email: String = "",
    val email2: String = "",
    val indirizzo: String = "",
    val citta: String = "",
    val regione: String = "Lombardia",
    val cap: String = "",
    val cartaIdentita: String = "",
    val codiceFiscale: String = "",
    val showCiOnCard: Boolean = false,
    val showCfOnCard: Boolean = true,
    val sitoWeb: String = "",
    val sitoDescrizione: String = "",
    val photoUri: String = "",
    val socialLinks: List<SocialLinkItem> = emptyList(),
    val rapidLinks: List<RapidLinkItem> = emptyList(),
    val silos: List<String> = DEFAULT_SILOS,
    val volantiniHomeUrl: String = DEFAULT_VOLANTINI_URL,
    val proverbiUrl: String = DEFAULT_PROVERBI_URL,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    val fullName: String
        get() = listOf(nome, cognome).filter { it.isNotBlank() }.joinToString(" ").trim()

    companion object {
        val DEFAULT_SILOS = listOf("Famiglia", "Preferiti", "Utenze", "Enti e Uffici")
        const val DEFAULT_VOLANTINI_URL = "https://www.doveconviene.it/volantini/supermercati"
        const val DEFAULT_PROVERBI_URL = "https://aforisticamente.com/"
    }
}

@Keep
@IgnoreExtraProperties
data class RubricaContact(
    @DocumentId val id: String = "",
    val userId: String = "",
    val nome: String = "",
    val cognome: String = "",
    val tipo: String = ContactType.PERSON.key,
    val telefono: String = "",
    val telefono2: String = "",
    val email: String = "",
    val indirizzo: String = "",
    val silos: String = "Preferiti",
    val inTransito: Boolean = false,
    val daCompletare: Boolean = false,
    val dataNascita: String = "",
    val sesso: String = "",
    val luogoNascita: String = "",
    val codiceFiscale: String = "",
    val note: String = "",
    val altriCampi: String = "",
    val favorite: Boolean = false,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    val fullName: String
        get() = listOf(nome, cognome).filter { it.isNotBlank() }.joinToString(" ").ifBlank { nome }
}

@Keep
@IgnoreExtraProperties
data class DocumentContainer(
    @DocumentId val id: String = "",
    val userId: String = "",
    val nome: String = "",
    val descrizione: String = "",
    val accentKey: String = JewelAccent.GOLD.key,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ArchiveDocument(
    @DocumentId val id: String = "",
    val userId: String = "",
    val titolo: String = "",
    val descrizione: String = "",
    val codicePertinenza: String = "",
    val contenitoreId: String = "",
    val contenitoreNome: String = "",
    val fileName: String = "",
    val mimeType: String = "",
    val localUri: String = "",
    val scadenza: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class InstallmentItem(
    val numero: Int = 1,
    val scadenza: String = "",
    val importo: Double = 0.0,
    val pagata: Boolean = false
) {
    fun toMap(): Map<String, Any> = mapOf(
        "numero" to numero,
        "scadenza" to scadenza.take(20),
        "importo" to importo,
        "pagata" to pagata
    )
}

@Keep
@IgnoreExtraProperties
data class BudgetTransaction(
    @DocumentId val id: String = "",
    val userId: String = "",
    val entryKind: String = "uscita",
    val titolo: String = "",
    val categoria: String = "",
    val importo: Double = 0.0,
    val ricorrente: Boolean = false,
    val data: String = "",
    val giorniScadenza: Int = 30,
    val numeroRate: Int = 1,
    val pagata: Boolean = false,
    val rate: List<InstallmentItem> = emptyList(),
    val note: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    val isEntrata: Boolean get() = entryKind == "entrata"
}

@Keep
@IgnoreExtraProperties
data class CalendarEvent(
    @DocumentId val id: String = "",
    val userId: String = "",
    val titolo: String = "",
    val descrizione: String = "",
    val data: String = "",
    val dataFine: String = "",
    val ora: String = "",
    val tipo: String = "appuntamento",
    val ricorrenteAnnuale: Boolean = false,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class VolantinoItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val nome: String = "",
    val insegna: String = "",
    val url: String = "",
    val categoria: String = "Supermercati",
    val dataVolantino: String = "",
    val preferito: Boolean = false,
    val offertaAttiva: Boolean = true,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ProductOffer(
    @DocumentId val id: String = "",
    val userId: String = "",
    val prodotto: String = "",
    val insegna: String = "",
    val prezzo: Double = 0.0,
    val qta: Double = 1.0,
    val unita: String = OfferUnit.PZ.key,
    val validoDal: String = "",
    val validoAl: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SavedRecipe(
    @DocumentId val id: String = "",
    val userId: String = "",
    val titolo: String = "",
    val categoria: String = "Primi",
    val tempo: String = "30 min",
    val porzioni: Int = 4,
    val ingredienti: List<String> = emptyList(),
    val procedimento: String = "",
    val note: String = "",
    val preferita: Boolean = false,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

data class ApulianRecipe(
    val id: String,
    val titolo: String,
    val categoria: String,
    val tempo: String,
    val porzioni: Int,
    val ingredienti: List<String>,
    val procedimento: String,
    val regione: String = "Puglia"
)

@Keep
@IgnoreExtraProperties
data class StoreLocation(
    @DocumentId val id: String = "",
    val userId: String = "",
    val nome: String = "",
    val insegna: String = "",
    val indirizzo: String = "",
    val categoria: String = "Supermercati",
    val lat: Double = 41.1171,
    val lng: Double = 16.8719,
    val preferito: Boolean = false,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class VoiceNote(
    @DocumentId val id: String = "",
    val userId: String = "",
    val titolo: String = "",
    val corpo: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class InstitutionLink(
    @DocumentId val id: String = "",
    val userId: String = "",
    val nome: String = "",
    val categoria: String = "",
    val url: String = "",
    val telefono: String = "",
    val note: String = "",
    val isBuiltIn: Boolean = false,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

data class CalendarDayItem(
    val title: String,
    val subtitle: String = "",
    val badge: String = "",
    val kind: String = "appuntamento"
)

data class UpcomingDeadline(
    val title: String,
    val dateIso: String,
    val amountLabel: String = "",
    val daysRemaining: Long,
    val kind: String
)

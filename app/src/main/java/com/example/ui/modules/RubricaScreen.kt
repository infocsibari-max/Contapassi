package com.example.ui.modules

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DriveFileMove
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.LocalSoundManager
import com.example.audio.SoundCue
import com.example.data.AppPreferences
import com.example.localization.tr
import com.example.model.ContactType
import com.example.model.RubricaContact
import com.example.model.UserProfile
import com.example.ui.components.OrganizerIntents
import com.example.ui.components.OrganizerTopBar
import com.example.ui.components.PreciousAtelierBackground
import com.example.ui.components.PreciousSurface
import com.example.ui.components.SparkleBurstStarButton
import com.example.util.ContactImportParser

@Composable
fun RubricaScreen(
    contacts: List<RubricaContact>,
    profile: UserProfile,
    preferences: AppPreferences,
    isDrawerOpen: Boolean,
    onOpenDrawer: () -> Unit,
    onToggleSound: () -> Unit,
    onSaveContact: (RubricaContact, () -> Unit) -> Unit,
    onDeleteContact: (String) -> Unit,
    onImportText: (String, String?, (String) -> Unit) -> Unit,
    onSortContacts: (List<String>, String, () -> Unit) -> Unit,
    onAddSilos: (String) -> Unit,
    onBackHome: () -> Unit
) {
    BackHandler { onBackHome() }

    val context = LocalContext.current
    val soundManager = LocalSoundManager.current

    var searchQuery by remember { mutableStateOf("") }
    var activeFilter by remember { mutableStateOf("Tutti") } // "Tutti", "In Transito", or Silos name
    var onlyFavorites by remember { mutableStateOf(false) }
    var editingContact by remember { mutableStateOf<RubricaContact?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var importSummary by remember { mutableStateOf<String?>(null) }
    var showNewSilosDialog by remember { mutableStateOf(false) }

    // Multi-select Smista state for In Transito
    var selectedTransitIds by remember { mutableStateOf(setOf<String>()) }
    var showSmistaDialog by remember { mutableStateOf(false) }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                val fileName = uri.lastPathSegment
                val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                if (bytes != null) {
                    val decoded = ContactImportParser.decodeBytesSmart(bytes)
                    onImportText(decoded, fileName) { report ->
                        importSummary = report
                    }
                }
            }.onFailure {
                importSummary = "Errore lettura file: ${it.localizedMessage}"
            }
        }
    }

    val transitCount = remember(contacts) { contacts.count { it.inTransito } }

    val filtered = remember(contacts, searchQuery, activeFilter, onlyFavorites) {
        val tokens = searchQuery.trim()
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() }

        contacts.filter { c ->
            val tabMatch = when (activeFilter) {
                "Tutti" -> !c.inTransito
                "In Transito" -> c.inTransito
                else -> !c.inTransito && c.silos.equals(activeFilter, ignoreCase = true)
            }
            if (!tabMatch) return@filter false
            if (onlyFavorites && !c.favorite) return@filter false
            if (tokens.isEmpty()) return@filter true

            val searchableFields = listOfNotNull(
                c.fullName,
                c.nome,
                c.cognome,
                c.tipo,
                c.silos,
                c.note,
                c.altriCampi,
                c.telefono,
                c.telefono2,
                c.email,
                c.indirizzo,
                c.luogoNascita,
                c.codiceFiscale,
                c.dataNascita,
                if (c.favorite) "preferito" else null
            )
            tokens.all { token ->
                searchableFields.any { field -> field.contains(token, ignoreCase = true) }
            }
        }
    }

    PreciousAtelierBackground(shimmerEnabled = preferences.shimmerEnabled) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                OrganizerTopBar(
                    title = tr(R.string.nav_rubrica),
                    subtitle = "${contacts.size} contatti",
                    isDrawerOpen = isDrawerOpen,
                    soundEnabled = preferences.soundEnabled,
                    shimmerEnabled = preferences.shimmerEnabled,
                    onOpenDrawer = onOpenDrawer,
                    onToggleSound = onToggleSound,
                    trailingAction = {
                        IconButton(
                            onClick = {
                                soundManager?.play(SoundCue.TAP)
                                importLauncher.launch(arrayOf("text/csv", "text/comma-separated-values", "text/x-vcard", "text/vcard", "*/*"))
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f))
                                .testTag("rubrica_import_button")
                        ) {
                            Icon(Icons.Rounded.FileUpload, contentDescription = "Importa CSV / vCard", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                )

                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 720.dp)
                            .padding(horizontal = 16.dp)
                    ) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Cerca per nome o tratto (ruolo, note, silos, città…)") },
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Cerca") },
                            trailingIcon = {
                                if (searchQuery.isNotBlank()) {
                                    IconButton(
                                        onClick = { searchQuery = "" },
                                        modifier = Modifier.testTag("rubrica_clear_search_button")
                                    ) {
                                        Icon(Icons.Rounded.Close, contentDescription = "Cancella ricerca")
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("rubrica_search_bar")
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Silos, Favorites & In Transito Filter Row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FilterChip(
                                selected = activeFilter == "Tutti",
                                onClick = {
                                    soundManager?.play(SoundCue.TAP)
                                    activeFilter = "Tutti"
                                    selectedTransitIds = emptySet()
                                },
                                label = { Text("Tutti") }
                            )
                            FilterChip(
                                selected = onlyFavorites,
                                onClick = {
                                    soundManager?.play(SoundCue.TAP)
                                    onlyFavorites = !onlyFavorites
                                },
                                label = { Text("Preferiti") },
                                modifier = Modifier.testTag("rubrica_filter_favorites")
                            )
                            FilterChip(
                                selected = activeFilter == "In Transito",
                                onClick = {
                                    soundManager?.play(SoundCue.TAP)
                                    activeFilter = "In Transito"
                                },
                                label = {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text("In Transito")
                                        if (transitCount > 0) {
                                            Badge(containerColor = MaterialTheme.colorScheme.error) {
                                                Text(transitCount.toString(), color = Color.White)
                                            }
                                        }
                                    }
                                }
                            )
                            profile.silos.forEach { s ->
                                FilterChip(
                                    selected = activeFilter == s,
                                    onClick = {
                                        soundManager?.play(SoundCue.TAP)
                                        activeFilter = s
                                    },
                                    label = { Text(s) }
                                )
                            }
                            OutlinedButton(onClick = { showNewSilosDialog = true }) {
                                Text("+ Silos")
                            }
                        }

                        if (activeFilter == "In Transito" && filtered.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${selectedTransitIds.size} selezionati",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        TextButton(onClick = {
                                            selectedTransitIds = if (selectedTransitIds.size == filtered.size) emptySet()
                                            else filtered.map { it.id }.toSet()
                                        }) {
                                            Text(if (selectedTransitIds.size == filtered.size) "Deseleziona" else "Tutti")
                                        }
                                        Button(
                                            onClick = { showSmistaDialog = true },
                                            enabled = selectedTransitIds.isNotEmpty()
                                        ) {
                                            Icon(Icons.Rounded.DriveFileMove, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Smista")
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        LazyColumn(
                            modifier = Modifier
                                .weight(1f)
                                .navigationBarsPadding(),
                            contentPadding = PaddingValues(bottom = 88.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (filtered.isEmpty()) {
                                item {
                                    Surface(
                                        shape = RoundedCornerShape(18.dp),
                                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "Nessun contatto in questa sezione. Tocca + per aggiungere o usa l'icona in alto per importare un file CSV Google/Outlook o vCard (.vcf).",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(18.dp)
                                        )
                                    }
                                }
                            } else {
                                items(filtered, key = { it.id }) { contact ->
                                    PreciousSurface(
                                        onClick = {
                                            editingContact = contact
                                            showEditor = true
                                        },
                                        highlighted = contact.favorite,
                                        shimmerEnabled = preferences.shimmerEnabled,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            if (activeFilter == "In Transito") {
                                                Checkbox(
                                                    checked = selectedTransitIds.contains(contact.id),
                                                    onCheckedChange = { checked ->
                                                        selectedTransitIds = if (checked) {
                                                            selectedTransitIds + contact.id
                                                        } else {
                                                            selectedTransitIds - contact.id
                                                        }
                                                    }
                                                )
                                            }
                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Text(
                                                        text = contact.fullName,
                                                        style = MaterialTheme.typography.titleMedium,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    if (contact.daCompletare) {
                                                        Surface(
                                                            shape = RoundedCornerShape(6.dp),
                                                            color = MaterialTheme.colorScheme.error.copy(alpha = 0.16f)
                                                        ) {
                                                            Text(
                                                                text = "Da completare",
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = MaterialTheme.colorScheme.error,
                                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                                if (contact.telefono.isNotBlank()) {
                                                    Text(contact.telefono, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                                }
                                                if (contact.email.isNotBlank()) {
                                                    Text(contact.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                                Text(
                                                    text = listOfNotNull(
                                                        contact.silos.ifBlank { "Generale" },
                                                        contact.tipo,
                                                        contact.altriCampi.takeIf { it.isNotBlank() }
                                                    ).joinToString(" • "),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                if (contact.note.isNotBlank()) {
                                                    Text(
                                                        text = contact.note,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                if (contact.telefono.isNotBlank()) {
                                                    IconButton(onClick = { OrganizerIntents.dialPhone(context, contact.telefono) }) {
                                                        Icon(Icons.Rounded.Call, contentDescription = "Chiama", tint = MaterialTheme.colorScheme.tertiary)
                                                    }
                                                    IconButton(onClick = { OrganizerIntents.shareWhatsAppOrText(context, "Ciao ${contact.nome}") }) {
                                                        Icon(Icons.Rounded.Chat, contentDescription = "WhatsApp", tint = MaterialTheme.colorScheme.primary)
                                                    }
                                                }
                                                if (contact.email.isNotBlank()) {
                                                    IconButton(onClick = { OrganizerIntents.sendEmail(context, contact.email, "", "") }) {
                                                        Icon(Icons.Rounded.Email, contentDescription = "Email", tint = MaterialTheme.colorScheme.secondary)
                                                    }
                                                }
                                                SparkleBurstStarButton(
                                                    isFavorite = contact.favorite,
                                                    accentColor = MaterialTheme.colorScheme.primary,
                                                    shimmerEnabled = preferences.shimmerEnabled,
                                                    onToggle = {
                                                        onSaveContact(contact.copy(favorite = !contact.favorite)) {}
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            FloatingActionButton(
                onClick = {
                    soundManager?.play(SoundCue.TAP)
                    editingContact = null
                    showEditor = true
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .padding(20.dp)
                    .testTag("rubrica_add_fab")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Nuovo contatto")
            }
        }
    }

    if (showEditor) {
        ContactEditorDialog(
            initial = editingContact,
            silosList = profile.silos,
            onDismiss = { showEditor = false },
            onSave = { contact ->
                soundManager?.play(SoundCue.SAVE)
                onSaveContact(contact) { showEditor = false }
            },
            onDelete = editingContact?.let { existing ->
                {
                    soundManager?.play(SoundCue.DELETE)
                    onDeleteContact(existing.id)
                    showEditor = false
                }
            }
        )
    }

    if (showSmistaDialog) {
        AlertDialog(
            onDismissRequest = { showSmistaDialog = false },
            title = { Text("Smista ${selectedTransitIds.size} contatti") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Scegli il Silos di destinazione:")
                    profile.silos.forEach { target ->
                        OutlinedButton(
                            onClick = {
                                soundManager?.play(SoundCue.SAVE)
                                onSortContacts(selectedTransitIds.toList(), target) {
                                    selectedTransitIds = emptySet()
                                    showSmistaDialog = false
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(target)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showSmistaDialog = false }) { Text(tr(R.string.cancel)) }
            }
        )
    }

    if (showNewSilosDialog) {
        var silosName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showNewSilosDialog = false },
            title = { Text("Nuovo Silos") },
            text = {
                OutlinedTextField(
                    value = silosName,
                    onValueChange = { silosName = it },
                    label = { Text("Nome Silos (es. Lavoro)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    if (silosName.isNotBlank()) {
                        onAddSilos(silosName)
                        showNewSilosDialog = false
                    }
                }) { Text(tr(R.string.action_save)) }
            },
            dismissButton = {
                TextButton(onClick = { showNewSilosDialog = false }) { Text(tr(R.string.cancel)) }
            }
        )
    }

    importSummary?.let { msg ->
        AlertDialog(
            onDismissRequest = { importSummary = null },
            title = { Text("Riepilogo Importazione") },
            text = { Text(msg) },
            confirmButton = {
                Button(onClick = { importSummary = null }) { Text("OK") }
            }
        )
    }
}

@Composable
private fun ContactEditorDialog(
    initial: RubricaContact?,
    silosList: List<String>,
    onDismiss: () -> Unit,
    onSave: (RubricaContact) -> Unit,
    onDelete: (() -> Unit)?
) {
    var nome by remember { mutableStateOf(initial?.nome.orEmpty()) }
    var cognome by remember { mutableStateOf(initial?.cognome.orEmpty()) }
    var tipo by remember { mutableStateOf(initial?.tipo ?: ContactType.PERSON.key) }
    var telefono by remember { mutableStateOf(initial?.telefono.orEmpty()) }
    var telefono2 by remember { mutableStateOf(initial?.telefono2.orEmpty()) }
    var email by remember { mutableStateOf(initial?.email.orEmpty()) }
    var indirizzo by remember { mutableStateOf(initial?.indirizzo.orEmpty()) }
    var silos by remember { mutableStateOf(initial?.silos?.ifBlank { silosList.firstOrNull() ?: "Preferiti" } ?: "Preferiti") }
    var dataNascita by remember { mutableStateOf(initial?.dataNascita.orEmpty()) }
    var sesso by remember { mutableStateOf(initial?.sesso.orEmpty()) }
    var luogoNascita by remember { mutableStateOf(initial?.luogoNascita.orEmpty()) }
    var codiceFiscale by remember { mutableStateOf(initial?.codiceFiscale.orEmpty()) }
    var altriCampi by remember { mutableStateOf(initial?.altriCampi.orEmpty()) }
    var note by remember { mutableStateOf(initial?.note.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Nuovo Contatto" else "Modifica Contatto") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = nome, onValueChange = { nome = it }, label = { Text("Nome *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = cognome, onValueChange = { cognome = it }, label = { Text("Cognome") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ContactType.entries.forEach { ct ->
                        FilterChip(selected = tipo == ct.key, onClick = { tipo = ct.key }, label = { Text(ct.key) })
                    }
                }
                OutlinedTextField(value = telefono, onValueChange = { telefono = it }, label = { Text("Telefono") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = telefono2, onValueChange = { telefono2 = it }, label = { Text("Telefono 2") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = indirizzo, onValueChange = { indirizzo = it }, label = { Text("Indirizzo") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Text("Silos", style = MaterialTheme.typography.labelMedium)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    silosList.forEach { s ->
                        FilterChip(selected = silos == s, onClick = { silos = s }, label = { Text(s) })
                    }
                }
                OutlinedTextField(value = dataNascita, onValueChange = { dataNascita = it }, label = { Text("Data di nascita (YYYY-MM-DD)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("" to "N/D", "M" to "M", "F" to "F").forEach { (k, lbl) ->
                        FilterChip(selected = sesso == k, onClick = { sesso = k }, label = { Text(lbl) })
                    }
                }
                OutlinedTextField(value = luogoNascita, onValueChange = { luogoNascita = it }, label = { Text("Luogo di nascita") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = codiceFiscale, onValueChange = { codiceFiscale = it }, label = { Text("Codice Fiscale") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = altriCampi, onValueChange = { altriCampi = it }, label = { Text("Tratti / Ruolo / Tag (es. Medico, Lavoro)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Note") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (onDelete != null) {
                    TextButton(onClick = onDelete) {
                        Text(tr(R.string.action_delete), color = MaterialTheme.colorScheme.error)
                    }
                }
                Button(onClick = {
                    if (nome.isNotBlank()) {
                        onSave(
                            (initial ?: RubricaContact()).copy(
                                nome = nome.trim(),
                                cognome = cognome.trim(),
                                tipo = tipo,
                                telefono = telefono.trim(),
                                telefono2 = telefono2.trim(),
                                email = email.trim(),
                                indirizzo = indirizzo.trim(),
                                silos = silos,
                                inTransito = false,
                                daCompletare = false,
                                dataNascita = dataNascita.trim(),
                                sesso = sesso,
                                luogoNascita = luogoNascita.trim(),
                                codiceFiscale = codiceFiscale.trim().uppercase(),
                                altriCampi = altriCampi.trim(),
                                note = note.trim()
                            )
                        )
                    }
                }) { Text(tr(R.string.action_save)) }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(tr(R.string.cancel)) }
        }
    )
}

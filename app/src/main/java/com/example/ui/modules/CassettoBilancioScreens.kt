package com.example.ui.modules

import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.LocalSoundManager
import com.example.audio.SoundCue
import com.example.data.AppPreferences
import com.example.localization.tr
import com.example.model.ArchiveDocument
import com.example.model.BudgetTransaction
import com.example.model.DocumentContainer
import com.example.ui.components.OrganizerIntents
import com.example.ui.components.OrganizerTopBar
import com.example.ui.components.PreciousAtelierBackground
import com.example.ui.components.PreciousSurface
import com.example.ui.components.preciousShimmer
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun CassettoScreen(
    containers: List<DocumentContainer>,
    documents: List<ArchiveDocument>,
    preferences: AppPreferences,
    isDrawerOpen: Boolean,
    onOpenDrawer: () -> Unit,
    onToggleSound: () -> Unit,
    onSaveContainer: (DocumentContainer, () -> Unit) -> Unit,
    onDeleteContainer: (String) -> Unit,
    onSaveDocument: (ArchiveDocument, () -> Unit) -> Unit,
    onDeleteDocument: (String) -> Unit,
    onBackHome: () -> Unit
) {
    BackHandler { onBackHome() }
    val context = LocalContext.current
    val soundManager = LocalSoundManager.current

    var selectedContainerId by remember { mutableStateOf("ALL") }
    var searchQuery by remember { mutableStateOf("") }
    var showNewContainer by remember { mutableStateOf(false) }
    var showDocDialog by remember { mutableStateOf(false) }
    var editingDoc by remember { mutableStateOf<ArchiveDocument?>(null) }

    val filteredDocs = remember(documents, selectedContainerId, searchQuery) {
        documents.filter { d ->
            val containerMatch = selectedContainerId == "ALL" || d.contenitoreId == selectedContainerId
            val queryMatch = searchQuery.isBlank() || listOf(d.titolo, d.descrizione, d.codicePertinenza, d.contenitoreNome, d.fileName)
                .any { it.contains(searchQuery, ignoreCase = true) }
            containerMatch && queryMatch
        }
    }

    PreciousAtelierBackground(shimmerEnabled = preferences.shimmerEnabled) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                OrganizerTopBar(
                    title = tr(R.string.nav_cassetto),
                    subtitle = "${documents.size} documenti • ${containers.size} contenitori",
                    isDrawerOpen = isDrawerOpen,
                    soundEnabled = preferences.soundEnabled,
                    shimmerEnabled = preferences.shimmerEnabled,
                    onOpenDrawer = onOpenDrawer,
                    onToggleSound = onToggleSound,
                    trailingAction = {
                        IconButton(
                            onClick = {
                                soundManager?.play(SoundCue.TAP)
                                showNewContainer = true
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f))
                        ) {
                            Icon(Icons.Rounded.CreateNewFolder, contentDescription = "Nuovo contenitore", tint = MaterialTheme.colorScheme.primary)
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
                            placeholder = { Text("Cerca titolo, codice pertinenza, file…") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = selectedContainerId == "ALL",
                                onClick = { selectedContainerId = "ALL" },
                                label = { Text("Tutti") }
                            )
                            containers.forEach { c ->
                                FilterChip(
                                    selected = selectedContainerId == c.id,
                                    onClick = { selectedContainerId = c.id },
                                    label = { Text(c.nome) }
                                )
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
                            if (filteredDocs.isEmpty()) {
                                item {
                                    Surface(
                                        shape = RoundedCornerShape(18.dp),
                                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "Nessun documento archiviato. Crea un contenitore (es. Fiscale, Legale) e tocca + per archiviare un documento.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(18.dp)
                                        )
                                    }
                                }
                            } else {
                                items(filteredDocs, key = { it.id }) { doc ->
                                    PreciousSurface(
                                        onClick = {
                                            editingDoc = doc
                                            showDocDialog = true
                                        },
                                        shimmerEnabled = preferences.shimmerEnabled,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Icon(Icons.Rounded.Description, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                                Column {
                                                    Text(doc.titolo, style = MaterialTheme.typography.titleMedium)
                                                    val meta = listOf(doc.contenitoreNome, doc.codicePertinenza, doc.scadenza)
                                                        .filter { it.isNotBlank() }
                                                        .joinToString(" • ")
                                                    if (meta.isNotBlank()) {
                                                        Text(meta, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                                    }
                                                    if (doc.fileName.isNotBlank()) {
                                                        Text(doc.fileName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                    }
                                                }
                                            }
                                            Row {
                                                IconButton(onClick = {
                                                    val body = buildString {
                                                        appendLine("Documento: ${doc.titolo}")
                                                        if (doc.codicePertinenza.isNotBlank()) appendLine("Codice: ${doc.codicePertinenza}")
                                                        if (doc.descrizione.isNotBlank()) appendLine(doc.descrizione)
                                                        if (doc.scadenza.isNotBlank()) appendLine("Scadenza: ${doc.scadenza}")
                                                    }
                                                    OrganizerIntents.sendEmail(context, "", "Documento: ${doc.titolo}", body)
                                                }) {
                                                    Icon(Icons.Rounded.Email, contentDescription = "Inoltra via email", tint = MaterialTheme.colorScheme.primary)
                                                }
                                                IconButton(onClick = {
                                                    soundManager?.play(SoundCue.DELETE)
                                                    onDeleteDocument(doc.id)
                                                }) {
                                                    Icon(Icons.Rounded.Delete, contentDescription = "Elimina", tint = MaterialTheme.colorScheme.error)
                                                }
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
                    editingDoc = null
                    showDocDialog = true
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .padding(20.dp)
                    .testTag("cassetto_add_fab")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Nuovo documento")
            }
        }
    }

    if (showNewContainer) {
        var nome by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showNewContainer = false },
            title = { Text("Nuovo Contenitore") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = nome, onValueChange = { nome = it }, label = { Text("Nome (es. Fiscale) *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Descrizione") }, modifier = Modifier.fillMaxWidth())
                    if (containers.isNotEmpty()) {
                        Text("Contenitori attuali:", style = MaterialTheme.typography.labelSmall)
                        containers.forEach { c ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(c.nome, style = MaterialTheme.typography.bodySmall)
                                IconButton(onClick = { onDeleteContainer(c.id) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Elimina contenitore", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (nome.isNotBlank()) {
                        soundManager?.play(SoundCue.SAVE)
                        onSaveContainer(DocumentContainer(nome = nome.trim(), descrizione = desc.trim())) {
                            showNewContainer = false
                        }
                    }
                }) { Text(tr(R.string.action_save)) }
            },
            dismissButton = {
                TextButton(onClick = { showNewContainer = false }) { Text(tr(R.string.cancel)) }
            }
        )
    }

    if (showDocDialog) {
        DocumentEditorDialog(
            initial = editingDoc,
            containers = containers,
            onDismiss = { showDocDialog = false },
            onSave = { doc ->
                soundManager?.play(SoundCue.SAVE)
                onSaveDocument(doc) { showDocDialog = false }
            }
        )
    }
}

@Composable
private fun DocumentEditorDialog(
    initial: ArchiveDocument?,
    containers: List<DocumentContainer>,
    onDismiss: () -> Unit,
    onSave: (ArchiveDocument) -> Unit
) {
    val context = LocalContext.current
    var titolo by remember { mutableStateOf(initial?.titolo.orEmpty()) }
    var descrizione by remember { mutableStateOf(initial?.descrizione.orEmpty()) }
    var codice by remember { mutableStateOf(initial?.codicePertinenza.orEmpty()) }
    var scadenza by remember { mutableStateOf(initial?.scadenza.orEmpty()) }
    var selectedContainerId by remember { mutableStateOf(initial?.contenitoreId.orEmpty()) }
    var fileName by remember { mutableStateOf(initial?.fileName.orEmpty()) }
    var mimeType by remember { mutableStateOf(initial?.mimeType.orEmpty()) }
    var localUri by remember { mutableStateOf(initial?.localUri.orEmpty()) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            localUri = uri.toString()
            mimeType = context.contentResolver.getType(uri).orEmpty()
            var resolvedName = uri.lastPathSegment.orEmpty()
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0 && cursor.moveToFirst()) {
                    resolvedName = cursor.getString(idx) ?: resolvedName
                }
            }
            fileName = resolvedName
            if (titolo.isBlank()) titolo = resolvedName.substringBeforeLast('.')
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Nuovo Documento" else "Modifica Documento") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(390.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { picker.launch(arrayOf("*/*")) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.AttachFile, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(fileName.ifBlank { "Allega file (PDF, Immagine…)" })
                }
                OutlinedTextField(value = titolo, onValueChange = { titolo = it }, label = { Text("Titolo *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = codice, onValueChange = { codice = it }, label = { Text("Codice pertinenza / Protocollo") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = scadenza, onValueChange = { scadenza = it }, label = { Text("Scadenza (YYYY-MM-DD)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = descrizione, onValueChange = { descrizione = it }, label = { Text("Descrizione") }, modifier = Modifier.fillMaxWidth())
                if (containers.isNotEmpty()) {
                    Text("Contenitore", style = MaterialTheme.typography.labelMedium)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        containers.forEach { c ->
                            FilterChip(
                                selected = selectedContainerId == c.id,
                                onClick = { selectedContainerId = c.id },
                                label = { Text(c.nome) }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (titolo.isNotBlank()) {
                    val containerName = containers.firstOrNull { it.id == selectedContainerId }?.nome.orEmpty()
                    onSave(
                        (initial ?: ArchiveDocument()).copy(
                            titolo = titolo.trim(),
                            descrizione = descrizione.trim(),
                            codicePertinenza = codice.trim(),
                            contenitoreId = selectedContainerId,
                            contenitoreNome = containerName,
                            fileName = fileName,
                            mimeType = mimeType,
                            localUri = localUri,
                            scadenza = scadenza.trim()
                        )
                    )
                }
            }) { Text(tr(R.string.action_save)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(tr(R.string.cancel)) }
        }
    )
}

@Composable
fun BilancioScreen(
    transactions: List<BudgetTransaction>,
    preferences: AppPreferences,
    isDrawerOpen: Boolean,
    onOpenDrawer: () -> Unit,
    onToggleSound: () -> Unit,
    onSaveTransaction: (BudgetTransaction, () -> Unit) -> Unit,
    onTogglePaid: (BudgetTransaction) -> Unit,
    onToggleInstallment: (BudgetTransaction, Int) -> Unit,
    onDeleteTransaction: (String) -> Unit,
    onBackHome: () -> Unit
) {
    BackHandler { onBackHome() }
    val soundManager = LocalSoundManager.current

    var selectedMonth by remember { mutableStateOf(YearMonth.now()) }
    var filterKind by remember { mutableStateOf("tutti") } // tutti, entrata, uscita
    var showAddDialog by remember { mutableStateOf(false) }

    val monthPrefix = remember(selectedMonth) {
        "%04d-%02d".format(selectedMonth.year, selectedMonth.monthValue)
    }

    val monthEntries = remember(transactions, monthPrefix) {
        transactions.filter { it.ricorrente || it.data.startsWith(monthPrefix) }
    }

    val entrateTotal = remember(monthEntries) { monthEntries.filter { it.isEntrata }.sumOf { it.importo } }
    val usciteTotal = remember(monthEntries) { monthEntries.filter { !it.isEntrata }.sumOf { it.importo } }
    val balance = entrateTotal - usciteTotal

    val displayed = remember(monthEntries, filterKind) {
        when (filterKind) {
            "entrata" -> monthEntries.filter { it.isEntrata }
            "uscita" -> monthEntries.filter { !it.isEntrata }
            else -> monthEntries
        }
    }

    PreciousAtelierBackground(shimmerEnabled = preferences.shimmerEnabled) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                OrganizerTopBar(
                    title = tr(R.string.nav_bilancio),
                    subtitle = "$monthPrefix • Saldo € %.2f".format(balance),
                    isDrawerOpen = isDrawerOpen,
                    soundEnabled = preferences.soundEnabled,
                    shimmerEnabled = preferences.shimmerEnabled,
                    onOpenDrawer = onOpenDrawer,
                    onToggleSound = onToggleSound
                )

                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 720.dp)
                            .padding(horizontal = 16.dp)
                    ) {
                        // Monthly Summary Card
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .preciousShimmer(enabled = preferences.shimmerEnabled, tint = MaterialTheme.colorScheme.primary, intensity = 0.07f)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(onClick = { selectedMonth = selectedMonth.minusMonths(1) }) {
                                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Mese precedente")
                                    }
                                    Text("${selectedMonth.month.name} ${selectedMonth.year}", style = MaterialTheme.typography.titleMedium)
                                    IconButton(onClick = { selectedMonth = selectedMonth.plusMonths(1) }) {
                                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Mese successivo")
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text("Entrate", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary)
                                        Text("+ € %.2f".format(entrateTotal), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.tertiary)
                                    }
                                    Column {
                                        Text("Uscite", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                                        Text("- € %.2f".format(usciteTotal), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.error)
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("Saldo", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                        Text(
                                            text = "€ %.2f".format(balance),
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = if (balance >= 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("tutti" to "Tutti", "entrata" to "Entrate", "uscita" to "Uscite / Bollette").forEach { (k, lbl) ->
                                FilterChip(selected = filterKind == k, onClick = { filterKind = k }, label = { Text(lbl) })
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
                            items(displayed, key = { it.id }) { tx ->
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(tx.titolo, style = MaterialTheme.typography.titleMedium)
                                                Text(
                                                    text = buildString {
                                                        append(tx.data)
                                                        if (tx.ricorrente) append(" • Ricorrente")
                                                        if (!tx.isEntrata && tx.numeroRate > 1) append(" • ${tx.numeroRate} rate")
                                                    },
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    text = (if (tx.isEntrata) "+ " else "- ") + "€ %.2f".format(tx.importo),
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = if (tx.isEntrata) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error
                                                )
                                                if (!tx.isEntrata) {
                                                    IconButton(onClick = {
                                                        soundManager?.play(SoundCue.FAVORITE)
                                                        onTogglePaid(tx)
                                                    }) {
                                                        Icon(
                                                            imageVector = if (tx.pagata) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                                            contentDescription = "Segna pagata",
                                                            tint = if (tx.pagata) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }
                                                }
                                                IconButton(onClick = {
                                                    soundManager?.play(SoundCue.DELETE)
                                                    onDeleteTransaction(tx.id)
                                                }) {
                                                    Icon(Icons.Rounded.Delete, contentDescription = "Elimina", tint = MaterialTheme.colorScheme.error)
                                                }
                                            }
                                        }

                                        if (tx.rate.isNotEmpty()) {
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Row(
                                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                tx.rate.forEachIndexed { idx, rata ->
                                                    FilterChip(
                                                        selected = rata.pagata,
                                                        onClick = {
                                                            soundManager?.play(SoundCue.TAP)
                                                            onToggleInstallment(tx, idx)
                                                        },
                                                        label = { Text("R${rata.numero} (${rata.scadenza})") }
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
            }

            FloatingActionButton(
                onClick = {
                    soundManager?.play(SoundCue.TAP)
                    showAddDialog = true
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .padding(20.dp)
                    .testTag("bilancio_add_fab")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Nuova voce bilancio")
            }
        }
    }

    if (showAddDialog) {
        var entryKind by remember { mutableStateOf("uscita") }
        var titolo by remember { mutableStateOf("") }
        var categoria by remember { mutableStateOf("Utenze") }
        var importoText by remember { mutableStateOf("") }
        var data by remember { mutableStateOf(LocalDate.now().toString()) }
        var ricorrente by remember { mutableStateOf(false) }
        var giorniScadenza by remember { mutableStateOf(30) }
        var numeroRateText by remember { mutableStateOf("1") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Nuova Voce di Bilancio") },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = entryKind == "uscita", onClick = { entryKind = "uscita" }, label = { Text("Uscita / Bolletta") })
                        FilterChip(selected = entryKind == "entrata", onClick = { entryKind = "entrata" }, label = { Text("Entrata") })
                    }
                    OutlinedTextField(value = titolo, onValueChange = { titolo = it }, label = { Text("Descrizione *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(
                        value = importoText,
                        onValueChange = { importoText = it },
                        label = { Text("Importo € *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(value = categoria, onValueChange = { categoria = it }, label = { Text("Categoria") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = data, onValueChange = { data = it }, label = { Text("Data (YYYY-MM-DD)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = ricorrente, onCheckedChange = { ricorrente = it })
                        Text("Ricorrente ogni mese", style = MaterialTheme.typography.bodySmall)
                    }
                    if (entryKind == "uscita") {
                        Text("Scadenza bolletta", style = MaterialTheme.typography.labelMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(0, 30, 60).forEach { g ->
                                FilterChip(selected = giorniScadenza == g, onClick = { giorniScadenza = g }, label = { Text("${g}gg") })
                            }
                        }
                        OutlinedTextField(
                            value = numeroRateText,
                            onValueChange = { numeroRateText = it },
                            label = { Text("Numero rate (1-60)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val importo = importoText.replace(',', '.').toDoubleOrNull() ?: 0.0
                    val rateCount = (numeroRateText.toIntOrNull() ?: 1).coerceIn(1, 60)
                    if (titolo.isNotBlank() && importo > 0.0) {
                        soundManager?.play(SoundCue.SAVE)
                        onSaveTransaction(
                            BudgetTransaction(
                                entryKind = entryKind,
                                titolo = titolo.trim(),
                                categoria = categoria.trim(),
                                importo = importo,
                                ricorrente = ricorrente,
                                data = data.trim(),
                                giorniScadenza = giorniScadenza,
                                numeroRate = rateCount
                            )
                        ) { showAddDialog = false }
                    }
                }) { Text(tr(R.string.action_save)) }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text(tr(R.string.cancel)) }
            }
        )
    }
}

package com.example.ui.modules

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.audio.LocalSoundManager
import com.example.audio.SoundCue
import com.example.data.AppPreferences
import com.example.localization.tr
import com.example.model.RubricaContact
import com.example.model.UserProfile
import com.example.model.VoiceNote
import com.example.ui.components.OrganizerIntents
import com.example.ui.components.OrganizerTopBar
import com.example.ui.components.PreciousAtelierBackground
import com.example.ui.components.PreciousSurface
import com.example.util.CodiceFiscaleEngine
import java.time.LocalDate
import java.util.Locale

@Composable
fun ToolScreen(
    profile: UserProfile,
    contacts: List<RubricaContact>,
    voiceNotes: List<VoiceNote>,
    preferences: AppPreferences,
    isDrawerOpen: Boolean,
    onOpenDrawer: () -> Unit,
    onToggleSound: () -> Unit,
    onSaveProfileCf: (String) -> Unit,
    onSaveVoiceNote: (VoiceNote, () -> Unit) -> Unit,
    onDeleteVoiceNote: (String) -> Unit,
    onBackHome: () -> Unit
) {
    BackHandler { onBackHome() }
    val soundManager = LocalSoundManager.current

    var activeTab by remember { mutableStateOf(0) } // 0: Calcolatrice, 1: Codice Fiscale, 2: Note Vocali

    PreciousAtelierBackground(shimmerEnabled = preferences.shimmerEnabled) {
        Column(modifier = Modifier.fillMaxSize()) {
            OrganizerTopBar(
                title = tr(R.string.nav_tool),
                subtitle = "Calcolatrice • Codice Fiscale • Note Vocali",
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
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = activeTab == 0,
                            onClick = {
                                soundManager?.play(SoundCue.TAP)
                                activeTab = 0
                            },
                            leadingIcon = { Icon(Icons.Rounded.Calculate, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            label = { Text("Calcolatrice") }
                        )
                        FilterChip(
                            selected = activeTab == 1,
                            onClick = {
                                soundManager?.play(SoundCue.TAP)
                                activeTab = 1
                            },
                            leadingIcon = { Icon(Icons.Rounded.Badge, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            label = { Text("Codice Fiscale") }
                        )
                        FilterChip(
                            selected = activeTab == 2,
                            onClick = {
                                soundManager?.play(SoundCue.TAP)
                                activeTab = 2
                            },
                            leadingIcon = { Icon(Icons.Rounded.Mic, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            label = { Text("Note Vocali (${voiceNotes.size})") }
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    when (activeTab) {
                        0 -> CalculatorTab(shimmerEnabled = preferences.shimmerEnabled)
                        1 -> CodiceFiscaleTab(
                            profile = profile,
                            contacts = contacts,
                            shimmerEnabled = preferences.shimmerEnabled,
                            onApplyToProfile = onSaveProfileCf
                        )
                        else -> VoiceNotesTab(
                            voiceNotes = voiceNotes,
                            shimmerEnabled = preferences.shimmerEnabled,
                            onSaveVoiceNote = onSaveVoiceNote,
                            onDeleteVoiceNote = onDeleteVoiceNote
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CalculatorTab(shimmerEnabled: Boolean) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val soundManager = LocalSoundManager.current

    var display by remember { mutableStateOf("0") }
    var pendingOp by remember { mutableStateOf<String?>(null) }
    var leftOperand by remember { mutableStateOf<Double?>(null) }
    var resetOnNextDigit by remember { mutableStateOf(false) }
    val history = remember { mutableStateListOf<String>() }

    fun formatNum(v: Double): String {
        return if (v % 1.0 == 0.0 && kotlin.math.abs(v) < 1e12) {
            v.toLong().toString()
        } else {
            "%.6f".format(Locale.US, v).trimEnd('0').trimEnd('.')
        }
    }

    fun applyPending(right: Double): Double {
        val left = leftOperand ?: return right
        return when (pendingOp) {
            "+" -> left + right
            "-" -> left - right
            "×" -> left * right
            "÷" -> if (right == 0.0) Double.NaN else left / right
            else -> right
        }
    }

    fun onDigit(d: String) {
        soundManager?.play(SoundCue.TAP)
        if (resetOnNextDigit || display == "0" || display == "Errore") {
            display = if (d == ".") "0." else d
            resetOnNextDigit = false
        } else if (!(d == "." && display.contains('.'))) {
            display += d
        }
    }

    fun onOp(op: String) {
        soundManager?.play(SoundCue.TAP)
        val current = display.toDoubleOrNull() ?: 0.0
        if (leftOperand != null && pendingOp != null && !resetOnNextDigit) {
            val res = applyPending(current)
            display = if (res.isNaN()) "Errore" else formatNum(res)
            leftOperand = if (res.isNaN()) null else res
        } else {
            leftOperand = current
        }
        pendingOp = op
        resetOnNextDigit = true
    }

    fun onEquals() {
        soundManager?.play(SoundCue.SAVE)
        val right = display.toDoubleOrNull() ?: return
        val left = leftOperand ?: return
        val op = pendingOp ?: return
        val res = applyPending(right)
        val formatted = if (res.isNaN()) "Errore" else formatNum(res)
        history.add(0, "${formatNum(left)} $op ${formatNum(right)} = $formatted")
        if (history.size > 15) history.removeAt(history.lastIndex)
        display = formatted
        leftOperand = null
        pendingOp = null
        resetOnNextDigit = true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        PreciousSurface(onClick = {
            clipboard.setText(AnnotatedString(display))
            Toast.makeText(context, "Risultato copiato: $display", Toast.LENGTH_SHORT).show()
        }, shimmerEnabled = shimmerEnabled, highlighted = true, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(18.dp), horizontalAlignment = Alignment.End) {
                Text(
                    text = if (leftOperand != null && pendingOp != null) "${formatNum(leftOperand!!)} $pendingOp" else " ",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = display,
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "Tocca per copiare",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        val rows = listOf(
            listOf("C", "⌫", "%", "÷"),
            listOf("7", "8", "9", "×"),
            listOf("4", "5", "6", "-"),
            listOf("1", "2", "3", "+"),
            listOf("0", ".", "=")
        )
        rows.forEach { row ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { key ->
                    val weight = if (key == "0") 2f else 1f
                    val isOp = key in listOf("÷", "×", "-", "+", "=")
                    if (isOp) {
                        Button(
                            onClick = {
                                when (key) {
                                    "=" -> onEquals()
                                    else -> onOp(key)
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(weight)
                                .height(54.dp)
                        ) { Text(key, style = MaterialTheme.typography.titleMedium) }
                    } else {
                        OutlinedButton(
                            onClick = {
                                when (key) {
                                    "C" -> {
                                        display = "0"
                                        leftOperand = null
                                        pendingOp = null
                                        resetOnNextDigit = false
                                    }
                                    "⌫" -> {
                                        display = if (display.length > 1) display.dropLast(1) else "0"
                                    }
                                    "%" -> {
                                        val v = display.toDoubleOrNull() ?: 0.0
                                        display = formatNum(v / 100.0)
                                    }
                                    else -> onDigit(key)
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(weight)
                                .height(54.dp)
                        ) { Text(key, style = MaterialTheme.typography.titleMedium) }
                    }
                }
            }
        }

        if (history.isNotEmpty()) {
            Text("Storico calcoli (tocca per copiare)", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            history.forEach { item ->
                Surface(
                    onClick = {
                        clipboard.setText(AnnotatedString(item.substringAfter("= ").trim()))
                        Toast.makeText(context, "Copiato!", Toast.LENGTH_SHORT).show()
                    },
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(item, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(12.dp))
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun CodiceFiscaleTab(
    profile: UserProfile,
    contacts: List<RubricaContact>,
    shimmerEnabled: Boolean,
    onApplyToProfile: (String) -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val soundManager = LocalSoundManager.current

    var nome by remember { mutableStateOf(profile.nome) }
    var cognome by remember { mutableStateOf(profile.cognome) }
    var gender by remember { mutableStateOf("M") }
    var birthDateText by remember { mutableStateOf("1990-01-15") }
    var comune by remember { mutableStateOf(profile.citta.ifBlank { "MILANO" }) }
    var resultText by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }
    var showPrefillMenu by remember { mutableStateOf(false) }

    val matchingComuni = remember(comune) {
        val q = comune.trim().uppercase()
        if (q.length < 2) emptyList()
        else CodiceFiscaleEngine.COMUNI_BELFIORE.keys.filter { it.contains(q) }.take(6)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Box {
                OutlinedButton(onClick = { showPrefillMenu = true }) {
                    Text("Pre-compila da Rubrica")
                }
                DropdownMenu(expanded = showPrefillMenu, onDismissRequest = { showPrefillMenu = false }) {
                    DropdownMenuItem(
                        text = { Text("Il mio Profilo (${profile.fullName.ifBlank { "Personale" }})") },
                        onClick = {
                            nome = profile.nome
                            cognome = profile.cognome
                            if (profile.citta.isNotBlank()) comune = profile.citta
                            showPrefillMenu = false
                        }
                    )
                    contacts.take(15).forEach { c ->
                        DropdownMenuItem(
                            text = { Text(c.fullName) },
                            onClick = {
                                nome = c.nome
                                cognome = c.cognome
                                if (c.sesso in listOf("M", "F")) gender = c.sesso
                                if (c.dataNascita.isNotBlank()) birthDateText = c.dataNascita
                                if (c.luogoNascita.isNotBlank()) comune = c.luogoNascita
                                showPrefillMenu = false
                            }
                        )
                    }
                }
            }
        }

        OutlinedTextField(value = cognome, onValueChange = { cognome = it }, label = { Text("Cognome *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = nome, onValueChange = { nome = it }, label = { Text("Nome *") }, singleLine = true, modifier = Modifier.fillMaxWidth())

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Sesso:", style = MaterialTheme.typography.bodyMedium)
            FilterChip(selected = gender == "M", onClick = { gender = "M" }, label = { Text("M") })
            FilterChip(selected = gender == "F", onClick = { gender = "F" }, label = { Text("F") })
        }

        OutlinedTextField(
            value = birthDateText,
            onValueChange = { birthDateText = it },
            label = { Text("Data di nascita (AAAA-MM-GG) *") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = comune,
            onValueChange = { comune = it },
            label = { Text("Comune o Codice Belfiore (es. Milano, Roma, Bari, A662) *") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        if (matchingComuni.isNotEmpty() && !CodiceFiscaleEngine.COMUNI_BELFIORE.containsKey(comune.trim().uppercase())) {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                matchingComuni.forEach { c ->
                    FilterChip(selected = false, onClick = { comune = c }, label = { Text(c) })
                }
            }
        }

        Button(
            onClick = {
                val parsed = runCatching { LocalDate.parse(birthDateText.trim()) }.getOrNull()
                if (parsed == null) {
                    errorText = "Formato data non valido. Usa AAAA-MM-GG (es. 1990-05-20)."
                    return@Button
                }
                CodiceFiscaleEngine.calculate(nome, cognome, parsed, gender, comune)
                    .onSuccess { cf ->
                        soundManager?.play(SoundCue.SAVE)
                        resultText = cf
                        errorText = null
                    }
                    .onFailure { err ->
                        errorText = err.localizedMessage
                    }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("cf_calculate_button")
        ) {
            Text("Calcola Codice Fiscale")
        }

        errorText?.let { err ->
            Text(err, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        }

        if (resultText.isNotBlank()) {
            PreciousSurface(onClick = {
                clipboard.setText(AnnotatedString(resultText))
                Toast.makeText(context, "Codice Fiscale copiato", Toast.LENGTH_SHORT).show()
            }, highlighted = true, shimmerEnabled = shimmerEnabled, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(resultText, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = {
                            clipboard.setText(AnnotatedString(resultText))
                            Toast.makeText(context, "Copiato!", Toast.LENGTH_SHORT).show()
                        }) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Copia")
                        }
                        Button(onClick = {
                            soundManager?.play(SoundCue.SAVE)
                            onApplyToProfile(resultText)
                        }) {
                            Text("Salva nel mio Profilo")
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun VoiceNotesTab(
    voiceNotes: List<VoiceNote>,
    shimmerEnabled: Boolean,
    onSaveVoiceNote: (VoiceNote, () -> Unit) -> Unit,
    onDeleteVoiceNote: (String) -> Unit
) {
    val context = LocalContext.current
    val soundManager = LocalSoundManager.current

    var showNoteDialog by remember { mutableStateOf(false) }
    var draftTitle by remember { mutableStateOf("") }
    var draftBody by remember { mutableStateOf("") }

    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val text = matches?.firstOrNull().orEmpty()
            if (text.isNotBlank()) {
                draftTitle = "Nota vocale ${LocalDate.now()}"
                draftBody = text
                showNoteDialog = true
            }
        }
    }

    fun launchDictation() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.ITALIAN.toLanguageTag())
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Parla ora per registrare la nota…")
        }
        runCatching {
            speechLauncher.launch(intent)
        }.onFailure {
            Toast.makeText(context, "Riconoscimento vocale non disponibile: scrivi la nota manualmente.", Toast.LENGTH_SHORT).show()
            draftTitle = "Nota ${LocalDate.now()}"
            draftBody = ""
            showNoteDialog = true
        }
    }

    val audioPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            launchDictation()
        } else {
            Toast.makeText(context, "Permesso microfono negato. Puoi comunque scrivere la nota.", Toast.LENGTH_SHORT).show()
            draftTitle = "Nota ${LocalDate.now()}"
            draftBody = ""
            showNoteDialog = true
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = {
                    soundManager?.play(SoundCue.TAP)
                    val hasPerm = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                    if (hasPerm) launchDictation() else audioPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                },
                modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
            ) {
                Icon(Icons.Rounded.Mic, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Detta Nota")
            }
            OutlinedButton(
                onClick = {
                    soundManager?.play(SoundCue.TAP)
                    draftTitle = ""
                    draftBody = ""
                    showNoteDialog = true
                },
                modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Scrivi Nota")
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .navigationBarsPadding(),
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(voiceNotes, key = { it.id }) { note ->
                PreciousSurface(
                    onClick = { OrganizerIntents.shareText(context, note.titolo, note.corpo) },
                    shimmerEnabled = shimmerEnabled,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(note.titolo, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                            Row {
                                IconButton(onClick = { OrganizerIntents.shareText(context, note.titolo, note.corpo) }) {
                                    Icon(Icons.Rounded.Share, contentDescription = "Condividi", tint = MaterialTheme.colorScheme.primary)
                                }
                                IconButton(onClick = {
                                    soundManager?.play(SoundCue.DELETE)
                                    onDeleteVoiceNote(note.id)
                                }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Elimina", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                        if (note.corpo.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(note.corpo, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }

    if (showNoteDialog) {
        AlertDialog(
            onDismissRequest = { showNoteDialog = false },
            title = { Text("Salva Nota") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = draftTitle, onValueChange = { draftTitle = it }, label = { Text("Titolo *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = draftBody, onValueChange = { draftBody = it }, label = { Text("Testo della nota") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (draftTitle.isNotBlank() || draftBody.isNotBlank()) {
                        soundManager?.play(SoundCue.SAVE)
                        onSaveVoiceNote(
                            VoiceNote(
                                titolo = draftTitle.ifBlank { "Nota Vocale" }.trim(),
                                corpo = draftBody.trim()
                            )
                        ) { showNoteDialog = false }
                    }
                }) { Text(tr(R.string.action_save)) }
            },
            dismissButton = { TextButton(onClick = { showNoteDialog = false }) { Text(tr(R.string.cancel)) } }
        )
    }
}

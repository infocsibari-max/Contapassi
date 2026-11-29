package com.example.ui.modules

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.audio.LocalSoundManager
import com.example.audio.SoundCue
import com.example.data.AppPreferences
import com.example.data.OfflineCatalogs
import com.example.localization.tr
import com.example.model.RapidLinkItem
import com.example.model.SocialLinkItem
import com.example.model.UserProfile
import com.example.ui.components.OrganizerTopBar
import com.example.ui.components.PreciousAtelierBackground
import com.example.ui.components.PreciousSurface
import com.example.ui.components.PrivacyComplianceDialog
import com.example.util.WebmasterGuardian

@Composable
fun ImpostazioniScreen(
    profile: UserProfile,
    preferences: AppPreferences,
    isDrawerOpen: Boolean,
    onOpenDrawer: () -> Unit,
    onToggleSound: () -> Unit,
    onSaveProfile: (UserProfile, () -> Unit) -> Unit,
    onExportProfileJson: () -> String,
    onExportBackupJson: () -> String,
    onImportBackupJson: (String) -> Unit,
    onUnlockWebmaster: () -> Unit,
    onDeleteAccountAndData: (onSuccess: () -> Unit, onError: (String) -> Unit) -> Unit,
    onBackHome: () -> Unit
) {
    BackHandler { onBackHome() }
    val context = LocalContext.current
    val soundManager = LocalSoundManager.current

    var nome by remember(profile) { mutableStateOf(profile.nome) }
    var cognome by remember(profile) { mutableStateOf(profile.cognome) }
    var telefono by remember(profile) { mutableStateOf(profile.telefono) }
    var telefono2 by remember(profile) { mutableStateOf(profile.telefono2) }
    var email by remember(profile) { mutableStateOf(profile.email) }
    var email2 by remember(profile) { mutableStateOf(profile.email2) }
    var indirizzo by remember(profile) { mutableStateOf(profile.indirizzo) }
    var citta by remember(profile) { mutableStateOf(profile.citta) }
    var regione by remember(profile) { mutableStateOf(profile.regione.ifBlank { "Lombardia" }) }
    var cap by remember(profile) { mutableStateOf(profile.cap) }
    var cartaIdentita by remember(profile) { mutableStateOf(profile.cartaIdentita) }
    var codiceFiscale by remember(profile) { mutableStateOf(profile.codiceFiscale) }
    var showCi by remember(profile) { mutableStateOf(profile.showCiOnCard) }
    var showCf by remember(profile) { mutableStateOf(profile.showCfOnCard) }
    var sitoWeb by remember(profile) { mutableStateOf(profile.sitoWeb) }
    var sitoDesc by remember(profile) { mutableStateOf(profile.sitoDescrizione) }
    var photoUri by remember(profile) { mutableStateOf(profile.photoUri) }
    var volantiniUrl by remember(profile) { mutableStateOf(profile.volantiniHomeUrl) }
    var rapidName by remember { mutableStateOf("") }
    var rapidUrl by remember { mutableStateOf("") }
    var rapidLinks by remember(profile) { mutableStateOf(profile.rapidLinks) }
    var socialType by remember { mutableStateOf("LinkedIn") }
    var socialUrl by remember { mutableStateOf("") }
    var socialLinks by remember(profile) { mutableStateOf(profile.socialLinks) }

    var showRegionMenu by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }
    var deleteError by remember { mutableStateOf<String?>(null) }

    // 5-tap version trigger for Webmaster PIN modal
    var versionTaps by remember { mutableIntStateOf(0) }
    var showPinDialog by remember { mutableStateOf(false) }
    var pinInput by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            photoUri = uri.toString()
        }
    }

    // Export ONLY saved Persona Profile JSON
    val exportProfileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(onExportProfileJson().toByteArray(Charsets.UTF_8))
                }
            }.onSuccess {
                soundManager?.play(SoundCue.SAVE)
                Toast.makeText(context, "Profilo Persona esportato in JSON", Toast.LENGTH_SHORT).show()
            }.onFailure { err ->
                Toast.makeText(context, "Errore esportazione: ${err.localizedMessage}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Export FULL workspace JSON backup
    val exportBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(onExportBackupJson().toByteArray(Charsets.UTF_8))
                }
            }.onSuccess {
                soundManager?.play(SoundCue.SAVE)
                Toast.makeText(context, "Backup completo esportato in JSON", Toast.LENGTH_SHORT).show()
            }.onFailure { err ->
                Toast.makeText(context, "Errore backup: ${err.localizedMessage}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val importBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } ?: ""
            }.onSuccess { json ->
                if (json.isNotBlank()) onImportBackupJson(json)
            }
        }
    }

    PreciousAtelierBackground(shimmerEnabled = preferences.shimmerEnabled) {
        Column(modifier = Modifier.fillMaxSize()) {
            OrganizerTopBar(
                title = tr(R.string.nav_impostazioni),
                subtitle = "Anagrafica • Territorio Italia • JSON • Privacy",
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
                        .navigationBarsPadding()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // 1. Foto & Anagrafica Personale
                    PreciousSurface(onClick = {}, shimmerEnabled = preferences.shimmerEnabled, highlighted = true, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Anagrafica & Territorio", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = {
                                    photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                }) {
                                    Icon(Icons.Rounded.PhotoCamera, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Foto Profilo")
                                }
                                if (photoUri.isNotBlank()) {
                                    TextButton(onClick = { photoUri = "" }) { Text("Rimuovi foto") }
                                }
                            }
                            OutlinedTextField(value = nome, onValueChange = { nome = it }, label = { Text("Nome") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = cognome, onValueChange = { cognome = it }, label = { Text("Cognome") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = telefono, onValueChange = { telefono = it }, label = { Text("Telefono principale") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = telefono2, onValueChange = { telefono2 = it }, label = { Text("Telefono secondario") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email principale") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = email2, onValueChange = { email2 = it }, label = { Text("Email secondaria") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = indirizzo, onValueChange = { indirizzo = it }, label = { Text("Indirizzo") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                OutlinedTextField(value = citta, onValueChange = { citta = it }, label = { Text("Città / Comune") }, singleLine = true, modifier = Modifier.weight(1.4f))
                                OutlinedTextField(value = cap, onValueChange = { cap = it }, label = { Text("CAP") }, singleLine = true, modifier = Modifier.weight(0.8f))
                            }
                            // 20-Region Selector
                            Box {
                                OutlinedButton(
                                    onClick = { showRegionMenu = true },
                                    modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.Rounded.LocationCity, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Regione: $regione")
                                }
                                DropdownMenu(expanded = showRegionMenu, onDismissRequest = { showRegionMenu = false }) {
                                    OfflineCatalogs.ITALIAN_REGIONS.forEach { reg ->
                                        DropdownMenuItem(
                                            text = { Text("${reg.name} (${reg.capital})") },
                                            onClick = {
                                                regione = reg.name
                                                showRegionMenu = false
                                            }
                                        )
                                    }
                                }
                            }
                            OutlinedTextField(value = codiceFiscale, onValueChange = { codiceFiscale = it }, label = { Text("Codice Fiscale") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = cartaIdentita, onValueChange = { cartaIdentita = it }, label = { Text("Carta d'Identità") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = showCf, onCheckedChange = { showCf = it })
                                Text("Mostra CF sulla Contact Card", style = MaterialTheme.typography.bodySmall)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = showCi, onCheckedChange = { showCi = it })
                                Text("Mostra Carta d'Identità sulla Contact Card", style = MaterialTheme.typography.bodySmall)
                            }
                            OutlinedTextField(value = sitoWeb, onValueChange = { sitoWeb = it }, label = { Text("Sito Web / Portfolio") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = sitoDesc, onValueChange = { sitoDesc = it }, label = { Text("Descrizione sito") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = volantiniUrl, onValueChange = { volantiniUrl = it }, label = { Text("URL Portale Volantini predefinito") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                            Text("Link Rapidi & Social", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                OutlinedTextField(value = rapidName, onValueChange = { rapidName = it }, label = { Text("Etichetta") }, singleLine = true, modifier = Modifier.weight(1f))
                                OutlinedTextField(value = rapidUrl, onValueChange = { rapidUrl = it }, label = { Text("URL") }, singleLine = true, modifier = Modifier.weight(1.3f))
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = {
                                    if (rapidName.isNotBlank() && rapidUrl.isNotBlank()) {
                                        rapidLinks = rapidLinks + RapidLinkItem(rapidName.trim(), rapidUrl.trim())
                                        rapidName = ""
                                        rapidUrl = ""
                                    }
                                }) { Text("+ Link Rapido") }
                                OutlinedButton(onClick = {
                                    if (socialUrl.isNotBlank()) {
                                        socialLinks = socialLinks + SocialLinkItem(socialType, socialType, socialUrl.trim())
                                        socialUrl = ""
                                    }
                                }) { Text("+ Social") }
                            }
                            OutlinedTextField(value = socialUrl, onValueChange = { socialUrl = it }, label = { Text("URL Social (LinkedIn, Instagram, ecc.)") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                            Button(
                                onClick = {
                                    soundManager?.play(SoundCue.SAVE)
                                    onSaveProfile(
                                        profile.copy(
                                            nome = nome,
                                            cognome = cognome,
                                            telefono = telefono,
                                            telefono2 = telefono2,
                                            email = email,
                                            email2 = email2,
                                            indirizzo = indirizzo,
                                            citta = citta,
                                            regione = regione,
                                            cap = cap,
                                            cartaIdentita = cartaIdentita,
                                            codiceFiscale = codiceFiscale,
                                            showCiOnCard = showCi,
                                            showCfOnCard = showCf,
                                            sitoWeb = sitoWeb,
                                            sitoDescrizione = sitoDesc,
                                            photoUri = photoUri,
                                            volantiniHomeUrl = volantiniUrl,
                                            rapidLinks = rapidLinks,
                                            socialLinks = socialLinks
                                        )
                                    ) {}
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("settings_save_profile_button")
                            ) {
                                Text("Salva Anagrafica")
                            }
                        }
                    }

                    // 2. Esportazione Profilo Persona & Backup JSON
                    PreciousSurface(onClick = {}, shimmerEnabled = preferences.shimmerEnabled, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Esportazione & Backup JSON", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                            Text(
                                "Scarica il tuo profilo Persona salvato in formato JSON standard oppure esegui il backup completo dell'archivio.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = {
                                    soundManager?.play(SoundCue.TAP)
                                    val safeName = profile.fullName.lowercase()
                                        .replace(Regex("[^a-z0-9]+"), "_")
                                        .trim('_')
                                        .ifBlank { "persona_profile" }
                                    exportProfileLauncher.launch("${safeName}_profile.json")
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .testTag("settings_export_profile_json_button")
                            ) {
                                Icon(Icons.Rounded.FileDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Export Profilo Persona (.json)")
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                OutlinedButton(
                                    onClick = {
                                        soundManager?.play(SoundCue.TAP)
                                        exportBackupLauncher.launch("persona_organizer_backup.json")
                                    },
                                    modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.Rounded.FileDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Backup Completo")
                                }
                                OutlinedButton(
                                    onClick = {
                                        soundManager?.play(SoundCue.TAP)
                                        importBackupLauncher.launch(arrayOf("application/json", "*/*"))
                                    },
                                    modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.Rounded.FileUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Ripristina JSON")
                                }
                            }
                        }
                    }

                    // 3. Google Play Compliance, Privacy & Account Deletion
                    PreciousSurface(onClick = {}, shimmerEnabled = preferences.shimmerEnabled, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Privacy, Sicurezza & Account (Google Play)", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                            OutlinedButton(
                                onClick = { showPrivacyDialog = true },
                                modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Rounded.PrivacyTip, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Informativa Privacy & Trasparenza (€ 0,50)")
                            }
                            OutlinedButton(
                                onClick = {
                                    deleteError = null
                                    showDeleteConfirmDialog = true
                                },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .testTag("delete_account_button")
                            ) {
                                Icon(Icons.Rounded.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Elimina Account e Dati Cloud")
                            }
                        }
                    }

                    // 4. Version badge (5-tap Webmaster unlock)
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                versionTaps++
                                if (versionTaps >= 5) {
                                    versionTaps = 0
                                    pinInput = ""
                                    pinError = false
                                    showPinDialog = true
                                } else if (versionTaps >= 3) {
                                    Toast.makeText(context, "Ancora ${5 - versionTaps} tocchi per Area Webmaster", Toast.LENGTH_SHORT).show()
                                }
                            }
                            .padding(vertical = 4.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Persona Organizer • v1.0 (Italia)", style = MaterialTheme.typography.titleSmall)
                            Text("Developer: Giovanni Burdi © 2026 • gianniburdi@gmail.com", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }

    if (showPrivacyDialog) {
        PrivacyComplianceDialog(onDismiss = { showPrivacyDialog = false })
    }

    if (showDeleteConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = false },
            title = { Text("Elimina Account e Dati Cloud") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Questa azione elimina definitivamente tutti i tuoi dati salvati su cloud Firebase (profilo, rubrica, documenti, bilancio, note, ricette) e scollega l'account.")
                    deleteError?.let { err ->
                        Text(err, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    }
                }
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    onClick = {
                        onDeleteAccountAndData(
                            { showDeleteConfirmDialog = false },
                            { msg -> deleteError = msg }
                        )
                    }
                ) { Text("Elimina definitivamente") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmDialog = false }) { Text(tr(R.string.cancel)) }
            }
        )
    }

    if (showPinDialog) {
        AlertDialog(
            onDismissRequest = { showPinDialog = false },
            title = { Text("Accesso Area Webmaster") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = { pinInput = it; pinError = false },
                        label = { Text("PIN Webmaster") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (pinError) {
                        Text("PIN non corretto", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (WebmasterGuardian.verifyPin(pinInput)) {
                        soundManager?.play(SoundCue.SAVE)
                        showPinDialog = false
                        onUnlockWebmaster()
                    } else {
                        pinError = true
                    }
                }) { Text("Sblocca") }
            },
            dismissButton = { TextButton(onClick = { showPinDialog = false }) { Text(tr(R.string.cancel)) } }
        )
    }
}

@Composable
fun WebmasterScreen(
    preferences: AppPreferences,
    contactsCount: Int,
    documentsCount: Int,
    transactionsCount: Int,
    isDrawerOpen: Boolean,
    onOpenDrawer: () -> Unit,
    onToggleSound: () -> Unit,
    onBackHome: () -> Unit
) {
    BackHandler { onBackHome() }
    val context = LocalContext.current
    val guardianLogs by WebmasterGuardian.logs.collectAsStateWithLifecycle()
    var newPin by remember { mutableStateOf("") }

    PreciousAtelierBackground(shimmerEnabled = preferences.shimmerEnabled) {
        Column(modifier = Modifier.fillMaxSize()) {
            OrganizerTopBar(
                title = tr(R.string.nav_webmaster),
                subtitle = "Guardian Diagnostics • Giovanni Burdi © 2026",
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
                        .navigationBarsPadding()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PreciousSurface(onClick = {}, shimmerEnabled = preferences.shimmerEnabled, highlighted = true, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Text("Stato Sincronizzazione Cloud", style = MaterialTheme.typography.titleMedium)
                            }
                            Text("Contatti in Rubrica: $contactsCount", style = MaterialTheme.typography.bodyMedium)
                            Text("Documenti Archiviati: $documentsCount", style = MaterialTheme.typography.bodyMedium)
                            Text("Voci Bilancio: $transactionsCount", style = MaterialTheme.typography.bodyMedium)
                        }
                    }

                    PreciousSurface(onClick = {}, shimmerEnabled = preferences.shimmerEnabled, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Aggiorna PIN Webmaster (SHA-256 + Salt)", style = MaterialTheme.typography.titleSmall)
                            OutlinedTextField(
                                value = newPin,
                                onValueChange = { newPin = it },
                                label = { Text("Nuovo PIN (min 4 cifre)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(onClick = {
                                if (newPin.length >= 4) {
                                    WebmasterGuardian.updatePin(newPin)
                                    newPin = ""
                                    Toast.makeText(context, "PIN aggiornato", Toast.LENGTH_SHORT).show()
                                }
                            }) { Text("Salva nuovo PIN") }
                        }
                    }

                    PreciousSurface(onClick = {}, shimmerEnabled = preferences.shimmerEnabled, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Log Diagnostici (${guardianLogs.size})", style = MaterialTheme.typography.titleSmall)
                                TextButton(onClick = { WebmasterGuardian.clearLogs() }) { Text("Pulisci") }
                            }
                            if (guardianLogs.isEmpty()) {
                                Text("Nessun evento o errore registrato.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            } else {
                                guardianLogs.take(30).forEach { entry ->
                                    Text(
                                        "[${entry.timestamp}] ${entry.level} ${entry.source}: ${entry.message}",
                                        style = MaterialTheme.typography.bodySmall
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

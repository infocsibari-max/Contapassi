package com.example.ui.home

import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContactPage
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.LocalSoundManager
import com.example.audio.SoundCue
import com.example.data.AppPreferences
import com.example.data.OfflineCatalogs
import com.example.localization.tr
import com.example.model.AppModule
import com.example.model.BudgetTransaction
import com.example.model.CalendarDayItem
import com.example.model.CalendarEvent
import com.example.model.CalendarViewMode
import com.example.model.RubricaContact
import com.example.model.UpcomingDeadline
import com.example.model.UserProfile
import com.example.ui.components.DeveloperFooterCard
import com.example.ui.components.OrganizerIntents
import com.example.ui.components.OrganizerTopBar
import com.example.ui.components.PersonaOrganizerCrest
import com.example.ui.components.PreciousAtelierBackground
import com.example.ui.components.PreciousSurface
import com.example.ui.components.preciousShimmer
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.time.temporal.TemporalAdjusters
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    profile: UserProfile,
    contacts: List<RubricaContact>,
    transactions: List<BudgetTransaction>,
    events: List<CalendarEvent>,
    upcomingDeadlines: List<UpcomingDeadline>,
    calendarItemsProvider: (LocalDate) -> List<CalendarDayItem>,
    preferences: AppPreferences,
    isDrawerOpen: Boolean,
    onOpenDrawer: () -> Unit,
    onToggleSound: () -> Unit,
    onSaveEvent: (CalendarEvent, () -> Unit) -> Unit,
    onDeleteEvent: (String) -> Unit,
    onExportProfileJson: () -> String,
    onNavigateModule: (AppModule) -> Unit,
    onOpenManual: () -> Unit
) {
    val context = LocalContext.current
    val soundManager = LocalSoundManager.current

    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var viewMode by remember { mutableStateOf(CalendarViewMode.MONTH) }
    var revealMaskedDocs by remember { mutableStateOf(false) }
    var showEventDialog by remember { mutableStateOf(false) }

    val dayItems = remember(selectedDate, events, contacts, transactions) {
        calendarItemsProvider(selectedDate)
    }

    PreciousAtelierBackground(shimmerEnabled = preferences.shimmerEnabled) {
        Column(modifier = Modifier.fillMaxSize()) {
            OrganizerTopBar(
                title = tr(R.string.app_name),
                subtitle = tr(R.string.app_tagline),
                isDrawerOpen = isDrawerOpen,
                soundEnabled = preferences.soundEnabled,
                shimmerEnabled = preferences.shimmerEnabled,
                onOpenDrawer = onOpenDrawer,
                onToggleSound = onToggleSound,
                trailingAction = {
                    IconButton(
                        onClick = {
                            soundManager?.play(SoundCue.TAP)
                            showEventDialog = true
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f))
                            .testTag("home_add_event_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = tr(R.string.home_new_event),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            )

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 720.dp)
                        .navigationBarsPadding(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // 1. Personal Contact Card (Read-Only + Direct Share Actions)
                    item {
                        ContactCardSection(
                            profile = profile,
                            shimmerEnabled = preferences.shimmerEnabled,
                            revealMaskedDocs = revealMaskedDocs,
                            onToggleReveal = {
                                soundManager?.play(SoundCue.TAP)
                                revealMaskedDocs = !revealMaskedDocs
                            },
                            onEditProfile = {
                                soundManager?.play(SoundCue.TAP)
                                onNavigateModule(AppModule.IMPOSTAZIONI)
                            },
                            onExportProfileJson = onExportProfileJson
                        )
                    }

                    // 2. Daily Santo & Proverbio Card
                    item {
                        SaintAndProverbCard(
                            date = selectedDate,
                            proverbiUrl = profile.proverbiUrl,
                            shimmerEnabled = preferences.shimmerEnabled,
                            onOpenProverbs = {
                                soundManager?.play(SoundCue.TAP)
                                OrganizerIntents.openUrl(context, profile.proverbiUrl)
                            }
                        )
                    }

                    // 3. Calendar & Agenda (Day / Week / Month + Year selector)
                    item {
                        CalendarAgendaSection(
                            selectedDate = selectedDate,
                            viewMode = viewMode,
                            events = events,
                            dayItems = dayItems,
                            calendarItemsProvider = calendarItemsProvider,
                            shimmerEnabled = preferences.shimmerEnabled,
                            onSelectDate = {
                                soundManager?.play(SoundCue.TAP)
                                selectedDate = it
                            },
                            onChangeMode = {
                                soundManager?.play(SoundCue.TAP)
                                viewMode = it
                            },
                            onAddEvent = {
                                soundManager?.play(SoundCue.TAP)
                                showEventDialog = true
                            },
                            onDeleteEvent = onDeleteEvent
                        )
                    }

                    // 4. Scadenze in arrivo
                    item {
                        DeadlinesSection(
                            deadlines = upcomingDeadlines,
                            shimmerEnabled = preferences.shimmerEnabled,
                            onOpenBilancio = { onNavigateModule(AppModule.BILANCIO) }
                        )
                    }

                    // 5. Quick Shortcuts Grid
                    item {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            listOf(
                                AppModule.RUBRICA to tr(R.string.nav_rubrica),
                                AppModule.CASSETTO to tr(R.string.nav_cassetto),
                                AppModule.BILANCIO to tr(R.string.nav_bilancio),
                                AppModule.VOLANTINI to tr(R.string.nav_volantini),
                                AppModule.RICETTE to tr(R.string.nav_ricette),
                                AppModule.TOOL to tr(R.string.nav_tool)
                            ).forEach { (mod, label) ->
                                FilterChip(
                                    selected = false,
                                    onClick = {
                                        soundManager?.play(SoundCue.TAP)
                                        onNavigateModule(mod)
                                    },
                                    label = { Text(label) },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                )
                            }
                        }
                    }

                    // 6. Developer Footer Credit
                    item {
                        DeveloperFooterCard(
                            shimmerEnabled = preferences.shimmerEnabled,
                            onOpenManual = onOpenManual
                        )
                    }
                }
            }
        }
    }

    if (showEventDialog) {
        NewEventDialog(
            initialDate = selectedDate,
            onDismiss = { showEventDialog = false },
            onSave = { event ->
                soundManager?.play(SoundCue.SAVE)
                onSaveEvent(event) {
                    showEventDialog = false
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ContactCardSection(
    profile: UserProfile,
    shimmerEnabled: Boolean,
    revealMaskedDocs: Boolean,
    onToggleReveal: () -> Unit,
    onEditProfile: () -> Unit,
    onExportProfileJson: () -> String
) {
    val context = LocalContext.current
    val soundManager = LocalSoundManager.current

    val exportJsonLauncher = rememberLauncherForActivityResult(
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

    val avatarBitmap: ImageBitmap? = remember(profile.photoUri) {
        if (profile.photoUri.isBlank()) null
        else runCatching {
            context.contentResolver.openInputStream(Uri.parse(profile.photoUri))?.use { stream ->
                BitmapFactory.decodeStream(stream)?.asImageBitmap()
            }
        }.getOrNull()
    }

    val cardSummary = remember(profile) {
        buildString {
            appendLine(profile.fullName.ifBlank { "Persona Organizer" })
            if (profile.telefono.isNotBlank()) appendLine("Tel: ${profile.telefono}")
            if (profile.email.isNotBlank()) appendLine("Email: ${profile.email}")
            val addr = listOf(profile.indirizzo, profile.citta, profile.cap).filter { it.isNotBlank() }.joinToString(", ")
            if (addr.isNotBlank()) appendLine("Indirizzo: $addr")
            if (profile.sitoWeb.isNotBlank()) appendLine("Web: ${profile.sitoWeb}")
        }.trim()
    }

    PreciousSurface(
        onClick = onEditProfile,
        highlighted = true,
        shimmerEnabled = shimmerEnabled,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_contact_card")
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    if (avatarBitmap != null) {
                        Image(
                            bitmap = avatarBitmap,
                            contentDescription = profile.fullName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(58.dp)
                                .clip(CircleShape)
                        )
                    } else {
                        PersonaOrganizerCrest(size = 58.dp)
                    }
                    Column {
                        Text(
                            text = tr(R.string.home_contact_card).uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = profile.fullName.ifBlank { "Completa la tua Anagrafica" },
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (profile.citta.isNotBlank() || profile.indirizzo.isNotBlank()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.LocationOn,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = listOf(profile.indirizzo, profile.citta, profile.regione).filter { it.isNotBlank() }.joinToString(", "),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
                TextButton(onClick = onEditProfile) {
                    Text(tr(R.string.action_edit))
                }
            }

            if (profile.telefono.isNotBlank() || profile.email.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (profile.telefono.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.clickable { OrganizerIntents.dialPhone(context, profile.telefono) }
                        ) {
                            Icon(Icons.Rounded.Call, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                            Text(profile.telefono, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    if (profile.email.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Email, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                            Text(profile.email, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            // Masked Sensitive Docs (CI & CF) controlled by Privacy toggles
            if ((profile.showCiOnCard && profile.cartaIdentita.isNotBlank()) ||
                (profile.showCfOnCard && profile.codiceFiscale.isNotBlank())
            ) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            if (profile.showCfOnCard && profile.codiceFiscale.isNotBlank()) {
                                val cfShown = if (revealMaskedDocs) profile.codiceFiscale else maskSensitive(profile.codiceFiscale)
                                Text("CF: $cfShown", style = MaterialTheme.typography.labelMedium)
                            }
                            if (profile.showCiOnCard && profile.cartaIdentita.isNotBlank()) {
                                val ciShown = if (revealMaskedDocs) profile.cartaIdentita else maskSensitive(profile.cartaIdentita)
                                Text("CI: $ciShown", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                        IconButton(onClick = onToggleReveal) {
                            Icon(
                                imageVector = if (revealMaskedDocs) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = "Mostra/Oscura documenti",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            // Website Preview & Socials
            if (profile.sitoWeb.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    onClick = {
                        soundManager?.play(SoundCue.TAP)
                        OrganizerIntents.openUrl(context, profile.sitoWeb)
                    },
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.09f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Language, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Column {
                                Text(
                                    text = profile.sitoWeb,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (profile.sitoDescrizione.isNotBlank()) {
                                    Text(
                                        text = profile.sitoDescrizione,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        Icon(Icons.Rounded.OpenInNew, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                    }
                }
            }

            if (profile.socialLinks.isNotEmpty() || profile.rapidLinks.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    profile.socialLinks.forEach { social ->
                        FilterChip(
                            selected = true,
                            onClick = { OrganizerIntents.openUrl(context, social.url) },
                            label = { Text(social.nome.ifBlank { social.tipo }) }
                        )
                    }
                    profile.rapidLinks.forEach { link ->
                        FilterChip(
                            selected = false,
                            onClick = { OrganizerIntents.openUrl(context, link.url) },
                            label = { Text(link.nome) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            // Separate Share Buttons: Email / WhatsApp / SMS / vCard
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedButton(
                    onClick = {
                        soundManager?.play(SoundCue.TAP)
                        OrganizerIntents.sendEmail(context, "", "Contact Card - ${profile.fullName}", cardSummary)
                    },
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.Rounded.Email, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Email")
                }
                OutlinedButton(
                    onClick = {
                        soundManager?.play(SoundCue.TAP)
                        OrganizerIntents.shareWhatsAppOrText(context, cardSummary)
                    },
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.Rounded.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("WhatsApp")
                }
                OutlinedButton(
                    onClick = {
                        soundManager?.play(SoundCue.TAP)
                        OrganizerIntents.sendSms(context, "", cardSummary)
                    },
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.Rounded.Sms, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("SMS")
                }
                Button(
                    onClick = {
                        soundManager?.play(SoundCue.SAVE)
                        OrganizerIntents.shareVCard(context, profile)
                    },
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.Rounded.ContactPage, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(tr(R.string.home_share_vcard))
                }
                Button(
                    onClick = {
                        soundManager?.play(SoundCue.TAP)
                        val safeName = profile.fullName.lowercase()
                            .replace(Regex("[^a-z0-9]+"), "_")
                            .trim('_')
                            .ifBlank { "persona_profile" }
                        exportJsonLauncher.launch("${safeName}_profile.json")
                    },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("home_export_json_button")
                ) {
                    Icon(Icons.Rounded.FileDownload, contentDescription = "Esporta JSON", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Export JSON")
                }
            }
        }
    }
}

private fun maskSensitive(value: String): String {
    if (value.length <= 4) return "••••"
    return value.take(2) + "•".repeat((value.length - 4).coerceAtLeast(2)) + value.takeLast(2)
}

@Composable
private fun SaintAndProverbCard(
    date: LocalDate,
    proverbiUrl: String,
    shimmerEnabled: Boolean,
    onOpenProverbs: () -> Unit
) {
    val saint = remember(date) { OfflineCatalogs.saintOfDay(date) }
    val proverb = remember(date) { OfflineCatalogs.proverbOfDay(date) }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
        modifier = Modifier
            .fillMaxWidth()
            .preciousShimmer(enabled = shimmerEnabled, tint = MaterialTheme.colorScheme.primary, intensity = 0.05f)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                Column {
                    Text(tr(R.string.home_saint).uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    Text(saint, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                }
            }

            Surface(
                onClick = onOpenProverbs,
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.FormatQuote, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(tr(R.string.home_proverb).uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                        Text("\"$proverb\"", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                    }
                    Icon(Icons.Rounded.OpenInNew, contentDescription = proverbiUrl, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(15.dp))
                }
            }
        }
    }
}

@Composable
private fun CalendarAgendaSection(
    selectedDate: LocalDate,
    viewMode: CalendarViewMode,
    events: List<CalendarEvent>,
    dayItems: List<CalendarDayItem>,
    calendarItemsProvider: (LocalDate) -> List<CalendarDayItem>,
    shimmerEnabled: Boolean,
    onSelectDate: (LocalDate) -> Unit,
    onChangeMode: (CalendarViewMode) -> Unit,
    onAddEvent: () -> Unit,
    onDeleteEvent: (String) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
        modifier = Modifier
            .fillMaxWidth()
            .preciousShimmer(enabled = shimmerEnabled, tint = MaterialTheme.colorScheme.primary, intensity = 0.04f)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(tr(R.string.home_calendar), style = MaterialTheme.typography.titleMedium)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { onSelectDate(selectedDate.minusYears(1)) }) {
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Anno precedente")
                    }
                    Text(selectedDate.year.toString(), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                    IconButton(onClick = { onSelectDate(selectedDate.plusYears(1)) }) {
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Anno successivo")
                    }
                }
            }

            // View Mode Tabs: Day / Week / Month
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    CalendarViewMode.DAY to "Giorno",
                    CalendarViewMode.WEEK to "Settimana",
                    CalendarViewMode.MONTH to "Mese"
                ).forEach { (mode, label) ->
                    FilterChip(
                        selected = viewMode == mode,
                        onClick = { onChangeMode(mode) },
                        label = { Text(label) },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Month header navigation
            val monthTitle = selectedDate.month.getDisplayName(TextStyle.FULL, Locale.getDefault())
                .replaceFirstChar { it.uppercase() }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = {
                    val shifted = when (viewMode) {
                        CalendarViewMode.DAY -> selectedDate.minusDays(1)
                        CalendarViewMode.WEEK -> selectedDate.minusWeeks(1)
                        CalendarViewMode.MONTH -> selectedDate.minusMonths(1)
                    }
                    onSelectDate(shifted)
                }) {
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Precedente")
                }
                Text(
                    text = "$monthTitle ${selectedDate.year} • ${selectedDate.dayOfMonth}",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                IconButton(onClick = {
                    val shifted = when (viewMode) {
                        CalendarViewMode.DAY -> selectedDate.plusDays(1)
                        CalendarViewMode.WEEK -> selectedDate.plusWeeks(1)
                        CalendarViewMode.MONTH -> selectedDate.plusMonths(1)
                    }
                    onSelectDate(shifted)
                }) {
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Successivo")
                }
            }

            if (viewMode == CalendarViewMode.MONTH) {
                val ym = YearMonth.of(selectedDate.year, selectedDate.monthValue)
                val firstOfMonth = ym.atDay(1)
                val leadingBlanks = firstOfMonth.dayOfWeek.value - 1
                val daysInMonth = ym.lengthOfMonth()
                val totalCells = leadingBlanks + daysInMonth
                val rows = (totalCells + 6) / 7

                Row(modifier = Modifier.fillMaxWidth()) {
                    listOf("L", "M", "M", "G", "V", "S", "D").forEach { d ->
                        Text(
                            text = d,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                for (r in 0 until rows) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        for (c in 0 until 7) {
                            val cellIdx = r * 7 + c
                            val dayNum = cellIdx - leadingBlanks + 1
                            if (dayNum in 1..daysInMonth) {
                                val cellDate = ym.atDay(dayNum)
                                val isSelected = cellDate == selectedDate
                                val isToday = cellDate == LocalDate.now()
                                val hasItems = calendarItemsProvider(cellDate).isNotEmpty()
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(2.dp)
                                        .height(38.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            when {
                                                isSelected -> MaterialTheme.colorScheme.primary
                                                isToday -> MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                                                else -> Color.Transparent
                                            }
                                        )
                                        .clickable { onSelectDate(cellDate) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = dayNum.toString(),
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                        )
                                        if (hasItems) {
                                            Box(
                                                modifier = Modifier
                                                    .size(5.dp)
                                                    .background(
                                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                                                        shape = CircleShape
                                                    )
                                            )
                                        }
                                    }
                                }
                            } else {
                                Spacer(modifier = Modifier.weight(1f).height(38.dp))
                            }
                        }
                    }
                }
            } else if (viewMode == CalendarViewMode.WEEK) {
                val monday = selectedDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    for (i in 0 until 7) {
                        val d = monday.plusDays(i.toLong())
                        val isSelected = d == selectedDate
                        Surface(
                            onClick = { onSelectDate(d) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = d.dayOfWeek.getDisplayName(TextStyle.NARROW, Locale.getDefault()),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = d.dayOfMonth.toString(),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Impegni del ${selectedDate.dayOfMonth}/${selectedDate.monthValue}",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                TextButton(onClick = onAddEvent) {
                    Text("+ ${tr(R.string.home_new_event)}")
                }
            }

            if (dayItems.isEmpty()) {
                Text(
                    text = "Nessun evento o ricorrenza per questa data.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    dayItems.forEach { item ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        Icons.Rounded.Event,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Column {
                                        Text(item.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                        if (item.subtitle.isNotBlank()) {
                                            Text(item.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                }
                                if (item.badge.isNotBlank()) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                    ) {
                                        Text(
                                            text = item.badge,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Show deletable manual events matching selected date
            val manualForDay = events.filter { it.data == selectedDate.toString() }
            AnimatedVisibility(visible = manualForDay.isNotEmpty()) {
                Column(
                    modifier = Modifier.padding(top = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    manualForDay.forEach { ev ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Evento personale: ${ev.titolo}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            IconButton(onClick = { onDeleteEvent(ev.id) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Elimina evento", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DeadlinesSection(
    deadlines: List<UpcomingDeadline>,
    shimmerEnabled: Boolean,
    onOpenBilancio: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
        modifier = Modifier
            .fillMaxWidth()
            .preciousShimmer(enabled = shimmerEnabled, tint = MaterialTheme.colorScheme.primary, intensity = 0.04f)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(tr(R.string.home_deadlines), style = MaterialTheme.typography.titleMedium)
                }
                TextButton(onClick = onOpenBilancio) {
                    Text(tr(R.string.nav_bilancio))
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            if (deadlines.isEmpty()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(18.dp))
                    Text(
                        text = tr(R.string.home_no_deadlines),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    deadlines.forEach { d ->
                        val urgent = d.daysRemaining <= 3
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (urgent) MaterialTheme.colorScheme.error.copy(alpha = 0.10f) else MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(d.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                    Text(
                                        text = listOf(d.dateIso, d.amountLabel).filter { it.isNotBlank() }.joinToString(" • "),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (urgent) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                                ) {
                                    val daysText = when {
                                        d.daysRemaining < 0 -> "Scaduto ${-d.daysRemaining}g"
                                        d.daysRemaining == 0L -> "Oggi"
                                        else -> "${d.daysRemaining}g"
                                    }
                                    Text(
                                        text = daysText,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (urgent) Color.White else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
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

@Composable
private fun NewEventDialog(
    initialDate: LocalDate,
    onDismiss: () -> Unit,
    onSave: (CalendarEvent) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var date by remember { mutableStateOf(initialDate.toString()) }
    var time by remember { mutableStateOf("09:30") }
    var tipo by remember { mutableStateOf("appuntamento") }
    var annual by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr(R.string.home_new_event)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Titolo *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = date,
                    onValueChange = { date = it },
                    label = { Text("Data (YYYY-MM-DD)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = time,
                    onValueChange = { time = it },
                    label = { Text("Ora (es. 10:00)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("Note") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    listOf("appuntamento", "ricorrenza", "scadenza").forEach { kind ->
                        FilterChip(
                            selected = tipo == kind,
                            onClick = { tipo = kind },
                            label = { Text(kind.replaceFirstChar { it.uppercase() }) }
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = annual, onCheckedChange = { annual = it })
                    Text("Ricorrenza annuale", style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onSave(
                            CalendarEvent(
                                titolo = title.trim(),
                                descrizione = desc.trim(),
                                data = date.trim().ifBlank { initialDate.toString() },
                                ora = time.trim(),
                                tipo = tipo,
                                ricorrenteAnnuale = annual
                            )
                        )
                    }
                }
            ) {
                Text(tr(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(tr(R.string.cancel)) }
        }
    )
}

package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.example.R
import com.example.audio.LocalSoundManager
import com.example.audio.SoundCue
import com.example.localization.tr
import com.example.model.UserProfile
import com.example.util.ContactImportParser
import java.io.File

/**
 * Custom gold-rimmed Persona Organizer crest inspired by the user's high-resolution emblem.
 */
@Composable
fun PersonaOrganizerCrest(
    size: Dp = 64.dp,
    modifier: Modifier = Modifier
) {
    val gold = MaterialTheme.colorScheme.primary
    val goldBright = Color(0xFFF6DFA8)
    val ink = MaterialTheme.colorScheme.onSurface
    val cardBg = MaterialTheme.colorScheme.surfaceContainerHigh

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val r = minOf(w, h) / 2f
        val c = Offset(w / 2f, h / 2f)

        // Outer metallic gold ring
        drawCircle(
            brush = Brush.sweepGradient(
                listOf(gold, goldBright, gold.copy(alpha = 0.7f), goldBright, gold),
                center = c
            ),
            radius = r,
            center = c
        )
        // Inner porcelain / obsidian disc
        drawCircle(
            color = cardBg,
            radius = r * 0.88f,
            center = c
        )
        // Hairline inner gold circle
        drawCircle(
            color = gold.copy(alpha = 0.75f),
            radius = r * 0.79f,
            center = c,
            style = Stroke(width = r * 0.03f)
        )

        // Notebook outline
        val bookLeft = w * 0.30f
        val bookTop = h * 0.27f
        val bookW = w * 0.42f
        val bookH = h * 0.46f
        drawRoundRect(
            color = ink,
            topLeft = Offset(bookLeft, bookTop),
            size = Size(bookW, bookH),
            cornerRadius = CornerRadius(r * 0.10f, r * 0.10f),
            style = Stroke(width = r * 0.055f)
        )

        // Spiral rings on left edge
        for (i in 0..3) {
            val ry = bookTop + bookH * (0.18f + i * 0.21f)
            drawLine(
                color = goldBright,
                start = Offset(bookLeft - r * 0.10f, ry),
                end = Offset(bookLeft + r * 0.07f, ry),
                strokeWidth = r * 0.06f,
                cap = StrokeCap.Round
            )
        }

        // Checkmark circle inside emblem
        val badgeCenter = Offset(w * 0.53f, h * 0.46f)
        drawCircle(
            color = gold,
            radius = r * 0.20f,
            center = badgeCenter,
            style = Stroke(width = r * 0.05f)
        )
        val check = Path().apply {
            moveTo(badgeCenter.x - r * 0.09f, badgeCenter.y)
            lineTo(badgeCenter.x - r * 0.01f, badgeCenter.y + r * 0.08f)
            lineTo(badgeCenter.x + r * 0.11f, badgeCenter.y - r * 0.07f)
        }
        drawPath(
            path = check,
            color = ink,
            style = Stroke(width = r * 0.06f, cap = StrokeCap.Round)
        )

        // Small gold calendar accent bottom right
        drawRoundRect(
            color = gold,
            topLeft = Offset(w * 0.54f, h * 0.62f),
            size = Size(w * 0.16f, h * 0.13f),
            cornerRadius = CornerRadius(r * 0.04f, r * 0.04f)
        )
    }
}

@Composable
fun OrganizerTopBar(
    title: String,
    subtitle: String? = null,
    isDrawerOpen: Boolean,
    soundEnabled: Boolean,
    shimmerEnabled: Boolean,
    onOpenDrawer: () -> Unit,
    onToggleSound: () -> Unit,
    trailingAction: (@Composable () -> Unit)? = null
) {
    val soundManager = LocalSoundManager.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            AnimatedBurgerButton(
                isOpen = isDrawerOpen,
                shimmerEnabled = shimmerEnabled,
                onClick = {
                    soundManager?.play(if (isDrawerOpen) SoundCue.MENU_CLOSE else SoundCue.MENU_OPEN)
                    onOpenDrawer()
                }
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            trailingAction?.invoke()
            IconButton(
                onClick = onToggleSound,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f))
                    .testTag("topbar_sound_button")
            ) {
                Icon(
                    imageVector = if (soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                    contentDescription = if (soundEnabled) tr(R.string.sound_on) else tr(R.string.sound_off),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun DeveloperFooterCard(
    shimmerEnabled: Boolean,
    onOpenManual: () -> Unit,
    modifier: Modifier = Modifier
) {
    val soundManager = LocalSoundManager.current
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
        modifier = modifier
            .fillMaxWidth()
            .preciousShimmer(enabled = shimmerEnabled, tint = MaterialTheme.colorScheme.primary, intensity = 0.06f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                PersonaOrganizerCrest(size = 42.dp)
                Column {
                    Text(
                        text = "Persona Organizer",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Developer: Giovanni Burdi © 2026",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "gianniburdi@gmail.com • +352 210 1404",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            IconButton(
                onClick = {
                    soundManager?.play(SoundCue.TAP)
                    onOpenManual()
                },
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f))
                    .testTag("footer_manual_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                    contentDescription = tr(R.string.nav_manuale),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun ManualeDialog(
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var showPrivacy by remember { mutableStateOf(false) }
    val sections = remember {
        listOf(
            "Home & Contact Card" to "Visualizza il tuo biglietto da visita digitale con foto, numeri, email, indirizzo, link rapidi e social. Carta d'Identità e Codice Fiscale sono protetti da toggle privacy e oscurati di default. Condividi via Email, WhatsApp, SMS o esporta il file .vcf.",
            "Calendario, Santo & Proverbio" to "Vista Giorno, Settimana e Mese con selettore anno. Mostra il Santo del giorno, il Proverbio quotidiano, le ricorrenze fisse e mobili (Pasqua, Festa della Mamma, Black Friday), gli appuntamenti manuali, i compleanni dalla Rubrica e le scadenze del Bilancio.",
            "Rubrica & Anagrafiche in Transito" to "Organizza i contatti per Silos (Famiglia, Preferiti, Utenze, Enti e Uffici o personalizzati). Importa automaticamente CSV di Google Contatti / Outlook e file vCard (.vcf) con rilevamento duplicati. Usa 'Smista' per assegnare rapidamente i contatti in transito.",
            "Cassetto Documenti" to "Crea contenitori tematici (Fiscale, Legale, Casa) e archivia documenti tramite il selettore di sistema sicuro, impostando codici di pertinenza e date di scadenza con inoltro rapido via email.",
            "Bilancio & Microcontabilità" to "Gestisci Entrate (ricorrenti o una tantum) e Uscite/Bollette con scadenza a 0, 30 o 60 giorni e piani rateali fino a 60 rate. Segna le singole rate o l'intera bolletta come pagata.",
            "Volantini & Comparatore Offerte" to "Salva i tuoi volantini preferiti con visualizzatore fullscreen HTTPS integrato (il pulsante menu flottante resta in alto a sinistra). Confronta i prezzi delle offerte normalizzati automaticamente in €/kg o €/L.",
            "Ricette Regionali & Menu Personale" to "Include le 16 ricette pugliesi tradizionali più una selezione delle principali ricette italiane (Nord, Centro, Sud e Isole), cataloghi web e il tuo Menu Personale sincronizzato.",
            "Punti Vendita & Enti (Tutta Italia)" to "Si adatta automaticamente alla tua Regione (tutte le 20 regioni italiane) e Città di residenza o posizione GPS entro 10 km, collegandoti ai portali nazionali, regionali e comunali.",
            "Tool: Calcolatrice, Codice Fiscale & Note Vocali" to "Calcolatrice con storico copiabile, generatore Codice Fiscale italiano con pre-compilazione da Rubrica e tabellina Belfiore per tutti i capoluoghi italiani, e Note Vocali con dettatura o scrittura manuale.",
            "Impostazioni, Backup & Conformità Google Play" to "Modifica la tua anagrafica e Regione, esporta o ripristina il backup JSON, gestisci l'eliminazione dell'account e tocca 5 volte la versione per l'Area Webmaster protetta da PIN."
        )
    }

    val filtered = remember(query, sections) {
        if (query.isBlank()) sections
        else sections.filter {
            it.first.contains(query, ignoreCase = true) || it.second.contains(query, ignoreCase = true)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.Verified, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(tr(R.string.nav_manuale))
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(420.dp)
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text(tr(R.string.search_hint)) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    filtered.forEach { (heading, body) ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = heading,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = body,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("OK")
            }
        },
        dismissButton = {
            TextButton(onClick = { showPrivacy = true }) {
                Text("Privacy & Play")
            }
        }
    )

    if (showPrivacy) {
        PrivacyComplianceDialog(onDismiss = { showPrivacy = false })
    }
}

@Composable
fun PrivacyComplianceDialog(
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Privacy & Conformità Google Play") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(380.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                listOf(
                    "Licenza App (€ 0,50 una tantum)" to "Persona Organizer è distribuita su Google Play senza pubblicità, senza SDK di tracciamento commerciale e senza acquisti in-app ricorrenti.",
                    "Archiviazione Cloud & Accesso" to "I dati inseriti (rubrica, documenti, bilancio, note, ricette) sono salvati nel tuo spazio privato Firebase collegato al tuo account Google. Nessun altro utente può leggerli.",
                    "Permessi Minimi & Facoltativi" to "Posizione approssimativa (solo in Punti Vendita) e Microfono (solo in Note Vocali) vengono richiesti al bisogno. Le foto e i documenti usano i selettori di sistema Android (Photo Picker / SAF) senza accesso ampio alla memoria.",
                    "Enti Istituzionali (Non Affiliazione)" to "Persona Organizer è un'app indipendente sviluppata da Giovanni Burdi © 2026 e non è affiliata ad alcun ente pubblico o amministrazione statale. I link aprono i portali ufficiali pubblici.",
                    "Eliminazione Account e Dati" to "Puoi esportare un backup JSON o eliminare definitivamente tutti i dati cloud e l'account direttamente da Impostazioni -> Elimina Account e Dati, oppure scrivendo a gianniburdi@gmail.com."
                ).forEach { (title, body) ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Chiudi") }
        }
    )
}

object OrganizerIntents {
    fun sanitizeHttpsUrl(raw: String): String? {
        val trimmed = raw.trim()
        if (trimmed.isBlank()) return null
        val lower = trimmed.lowercase()
        if (lower.startsWith("javascript:") || lower.startsWith("file:") || lower.startsWith("content:")) {
            return null
        }
        return when {
            lower.startsWith("https://") -> trimmed
            lower.startsWith("http://") -> "https://" + trimmed.removePrefix("http://")
            else -> "https://$trimmed"
        }
    }

    fun openUrl(context: Context, url: String) {
        val normalized = sanitizeHttpsUrl(url) ?: return
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(normalized)))
        }.onFailure {
            Toast.makeText(context, "Nessuna app disponibile per aprire il link", Toast.LENGTH_SHORT).show()
        }
    }

    fun dialPhone(context: Context, phone: String) {
        if (phone.isBlank()) return
        runCatching {
            context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone")))
        }
    }

    fun sendEmail(context: Context, to: String, subject: String, body: String) {
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:$to")
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, body)
        }
        runCatching {
            context.startActivity(Intent.createChooser(intent, subject))
        }
    }

    fun shareText(context: Context, title: String, text: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        runCatching {
            context.startActivity(Intent.createChooser(intent, title))
        }
    }

    fun shareWhatsAppOrText(context: Context, text: String) {
        val waIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            setPackage("com.whatsapp")
            putExtra(Intent.EXTRA_TEXT, text)
        }
        runCatching {
            context.startActivity(waIntent)
        }.onFailure {
            shareText(context, "WhatsApp", text)
        }
    }

    fun sendSms(context: Context, phone: String, text: String) {
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("smsto:$phone")
            putExtra("sms_body", text)
        }
        runCatching {
            context.startActivity(intent)
        }
    }

    fun shareVCard(context: Context, profile: UserProfile) {
        runCatching {
            val vcf = ContactImportParser.buildVCardString(profile)
            val file = File(context.cacheDir, "persona_card.vcf")
            file.writeText(vcf)
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/x-vcard"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Condividi vCard"))
        }.onFailure {
            shareText(context, "Contact Card", ContactImportParser.buildVCardString(profile))
        }
    }

    fun openMapsDirections(context: Context, lat: Double, lng: Double, label: String) {
        val uri = Uri.parse("https://www.google.com/maps/search/?api=1&query=$lat,$lng")
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, uri))
        }
    }

    fun openMapsAddress(context: Context, address: String) {
        val encoded = Uri.encode(address)
        val uri = Uri.parse("https://www.google.com/maps/search/?api=1&query=$encoded")
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, uri))
        }
    }
}

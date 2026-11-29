package com.example.ui.modules

import android.annotation.SuppressLint
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material.icons.rounded.Storefront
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
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.audio.LocalSoundManager
import com.example.audio.SoundCue
import com.example.data.AppPreferences
import com.example.data.OfflineCatalogs
import com.example.localization.tr
import com.example.model.ApulianRecipe
import com.example.model.OfferUnit
import com.example.model.ProductOffer
import com.example.model.SavedRecipe
import com.example.model.UserProfile
import com.example.model.VolantinoItem
import com.example.ui.components.AnimatedBurgerButton
import com.example.ui.components.OrganizerIntents
import com.example.ui.components.OrganizerTopBar
import com.example.ui.components.PreciousAtelierBackground
import com.example.ui.components.PreciousSurface
import com.example.ui.components.SparkleBurstStarButton
import com.example.util.PriceMath
import com.example.util.WebmasterGuardian
import java.time.LocalDate

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun VolantiniScreen(
    profile: UserProfile,
    flyers: List<VolantinoItem>,
    offers: List<ProductOffer>,
    preferences: AppPreferences,
    isDrawerOpen: Boolean,
    onOpenDrawer: () -> Unit,
    onToggleSound: () -> Unit,
    onSeedFlyers: () -> Unit,
    onSaveFlyer: (VolantinoItem, () -> Unit) -> Unit,
    onDeleteFlyer: (String) -> Unit,
    onSaveOffer: (ProductOffer, () -> Unit) -> Unit,
    onDeleteOffer: (String) -> Unit,
    onOpenStoresMap: () -> Unit,
    onBackHome: () -> Unit
) {
    val context = LocalContext.current
    val soundManager = LocalSoundManager.current

    var activeSection by remember { mutableStateOf("volantini") } // "volantini" | "offerte"
    var flyerFilter by remember { mutableStateOf("tutti") } // "tutti" | "offerte" | "preferiti"
    var offerQuery by remember { mutableStateOf("") }
    var fullscreenUrl by remember { mutableStateOf<String?>(null) }
    var webError by remember { mutableStateOf(false) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var showAddFlyer by remember { mutableStateOf(false) }
    var showAddOffer by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        onSeedFlyers()
    }

    BackHandler {
        if (fullscreenUrl != null) {
            fullscreenUrl = null
        } else {
            onBackHome()
        }
    }

    if (fullscreenUrl != null) {
        val currentUrl = OrganizerIntents.sanitizeHttpsUrl(fullscreenUrl ?: profile.volantiniHomeUrl)
            ?: UserProfile.DEFAULT_VOLANTINI_URL
        Box(modifier = Modifier.fillMaxSize()) {
            AndroidView(
                factory = { ctx ->
                    WebView(ctx).apply {
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.allowFileAccess = false
                        settings.allowContentAccess = false
                        webViewClient = object : WebViewClient() {
                            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                                val uri = request?.url ?: return false
                                val scheme = uri.scheme?.lowercase() ?: ""
                                return scheme != "https" && scheme != "http"
                            }

                            override fun onReceivedError(view: WebView?, request: WebResourceRequest?, error: WebResourceError?) {
                                if (request?.isForMainFrame == true) {
                                    webError = true
                                    WebmasterGuardian.log("WARN", "WebView", "Load error for $currentUrl")
                                }
                            }
                        }
                        loadUrl(currentUrl)
                        webViewRef = this
                    }
                },
                modifier = Modifier.fillMaxSize()
            )

            // Floating Top-Left Burger Button + Fullscreen Controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AnimatedBurgerButton(
                    isOpen = isDrawerOpen,
                    shimmerEnabled = preferences.shimmerEnabled,
                    onClick = {
                        soundManager?.play(if (isDrawerOpen) SoundCue.MENU_CLOSE else SoundCue.MENU_OPEN)
                        onOpenDrawer()
                    }
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.88f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    IconButton(onClick = {
                        webError = false
                        webViewRef?.reload()
                    }) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Ricarica")
                    }
                    IconButton(onClick = { OrganizerIntents.openUrl(context, currentUrl) }) {
                        Icon(Icons.Rounded.OpenInNew, contentDescription = "Apri nel browser")
                    }
                    IconButton(onClick = { fullscreenUrl = null }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Esci da schermo intero")
                    }
                }
            }

            if (webError) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Anteprima bloccata dal sito", style = MaterialTheme.typography.bodySmall)
                        TextButton(onClick = { OrganizerIntents.openUrl(context, currentUrl) }) {
                            Text("Apri esterno")
                        }
                    }
                }
            }
        }
        return
    }

    val filteredFlyers = remember(flyers, flyerFilter) {
        when (flyerFilter) {
            "offerte" -> flyers.filter { it.offertaAttiva }
            "preferiti" -> flyers.filter { it.preferito }
            else -> flyers
        }
    }

    val sortedOffers = remember(offers, offerQuery) {
        val matching = if (offerQuery.isBlank()) offers else offers.filter {
            it.prodotto.contains(offerQuery, true) || it.insegna.contains(offerQuery, true)
        }
        matching.sortedBy { PriceMath.normalize(it.prezzo, it.qta, it.unita).unitPrice }
    }

    PreciousAtelierBackground(shimmerEnabled = preferences.shimmerEnabled) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                OrganizerTopBar(
                    title = tr(R.string.nav_volantini),
                    subtitle = "${flyers.size} volantini • ${offers.size} offerte",
                    isDrawerOpen = isDrawerOpen,
                    soundEnabled = preferences.soundEnabled,
                    shimmerEnabled = preferences.shimmerEnabled,
                    onOpenDrawer = onOpenDrawer,
                    onToggleSound = onToggleSound,
                    trailingAction = {
                        IconButton(
                            onClick = {
                                soundManager?.play(SoundCue.TAP)
                                onOpenStoresMap()
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f))
                        ) {
                            Icon(Icons.Rounded.Storefront, contentDescription = tr(R.string.nav_punti_vendita), tint = MaterialTheme.colorScheme.primary)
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
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = activeSection == "volantini",
                                onClick = { activeSection = "volantini" },
                                label = { Text("Volantini (${flyers.size})") }
                            )
                            FilterChip(
                                selected = activeSection == "offerte",
                                onClick = { activeSection = "offerte" },
                                label = { Text("Miglior Prezzo (${offers.size})") }
                            )
                        }

                        if (activeSection == "volantini") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf("tutti" to "Tutti", "offerte" to "Offerte Attive", "preferiti" to "Preferiti").forEach { (k, lbl) ->
                                    FilterChip(selected = flyerFilter == k, onClick = { flyerFilter = k }, label = { Text(lbl) })
                                }
                                OutlinedButton(onClick = {
                                    val latest = flyers.sortedByDescending { it.dataVolantino }.firstOrNull()
                                    fullscreenUrl = latest?.url ?: profile.volantiniHomeUrl
                                }) {
                                    Icon(Icons.Rounded.Fullscreen, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Apri più recente")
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
                                items(filteredFlyers, key = { it.id }) { flyer ->
                                    PreciousSurface(
                                        onClick = {
                                            webError = false
                                            fullscreenUrl = flyer.url
                                        },
                                        highlighted = flyer.preferito,
                                        shimmerEnabled = preferences.shimmerEnabled,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(flyer.nome, style = MaterialTheme.typography.titleMedium)
                                                Text(
                                                    text = listOf(flyer.insegna, flyer.categoria, flyer.dataVolantino).filter { it.isNotBlank() }.joinToString(" • "),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                SparkleBurstStarButton(
                                                    isFavorite = flyer.preferito,
                                                    accentColor = MaterialTheme.colorScheme.primary,
                                                    shimmerEnabled = preferences.shimmerEnabled,
                                                    onToggle = { onSaveFlyer(flyer.copy(preferito = !flyer.preferito)) {} }
                                                )
                                                IconButton(onClick = { OrganizerIntents.openUrl(context, flyer.url) }) {
                                                    Icon(Icons.Rounded.OpenInNew, contentDescription = "Apri esterno")
                                                }
                                                IconButton(onClick = {
                                                    soundManager?.play(SoundCue.DELETE)
                                                    onDeleteFlyer(flyer.id)
                                                }) {
                                                    Icon(Icons.Rounded.Delete, contentDescription = "Elimina", tint = MaterialTheme.colorScheme.error)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            OutlinedTextField(
                                value = offerQuery,
                                onValueChange = { offerQuery = it },
                                placeholder = { Text("Cerca prodotto o insegna per confrontare €/kg, €/L…") },
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            LazyColumn(
                                modifier = Modifier
                                    .weight(1f)
                                    .navigationBarsPadding(),
                                contentPadding = PaddingValues(bottom = 88.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(sortedOffers, key = { it.id }) { offer ->
                                    val normalized = PriceMath.normalize(offer.prezzo, offer.qta, offer.unita)
                                    val isBest = sortedOffers.firstOrNull()?.id == offer.id
                                    PreciousSurface(
                                        onClick = {},
                                        highlighted = isBest,
                                        shimmerEnabled = preferences.shimmerEnabled,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    Text(offer.prodotto, style = MaterialTheme.typography.titleMedium)
                                                    if (isBest) {
                                                        Surface(shape = RoundedCornerShape(6.dp), color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.20f)) {
                                                            Text(
                                                                "Miglior Prezzo",
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = MaterialTheme.colorScheme.tertiary,
                                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                                Text(
                                                    text = "${offer.insegna} • € %.2f (${offer.qta} ${offer.unita})".format(offer.prezzo),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    text = normalized.displayLabel,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                IconButton(onClick = { onDeleteOffer(offer.id) }) {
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
                    if (activeSection == "volantini") showAddFlyer = true else showAddOffer = true
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .padding(20.dp)
                    .testTag("volantini_add_fab")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Aggiungi")
            }
        }
    }

    if (showAddFlyer) {
        var nome by remember { mutableStateOf("") }
        var insegna by remember { mutableStateOf("") }
        var url by remember { mutableStateOf(profile.volantiniHomeUrl) }
        var categoria by remember { mutableStateOf("Supermercati") }
        var offerta by remember { mutableStateOf(true) }

        AlertDialog(
            onDismissRequest = { showAddFlyer = false },
            title = { Text("Nuovo Volantino") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = nome, onValueChange = { nome = it }, label = { Text("Nome Volantino *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = insegna, onValueChange = { insegna = it }, label = { Text("Insegna (es. Conad)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = url, onValueChange = { url = it }, label = { Text("URL *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = categoria, onValueChange = { categoria = it }, label = { Text("Categoria") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = offerta, onCheckedChange = { offerta = it })
                        Text("Offerta attiva")
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (nome.isNotBlank() && url.isNotBlank()) {
                        soundManager?.play(SoundCue.SAVE)
                        onSaveFlyer(
                            VolantinoItem(
                                nome = nome.trim(),
                                insegna = insegna.trim(),
                                url = url.trim(),
                                categoria = categoria.trim(),
                                dataVolantino = LocalDate.now().toString(),
                                offertaAttiva = offerta
                            )
                        ) { showAddFlyer = false }
                    }
                }) { Text(tr(R.string.action_save)) }
            },
            dismissButton = { TextButton(onClick = { showAddFlyer = false }) { Text(tr(R.string.cancel)) } }
        )
    }

    if (showAddOffer) {
        var prodotto by remember { mutableStateOf("") }
        var insegna by remember { mutableStateOf("") }
        var prezzoText by remember { mutableStateOf("") }
        var qtaText by remember { mutableStateOf("1") }
        var unit by remember { mutableStateOf(OfferUnit.KG.key) }

        AlertDialog(
            onDismissRequest = { showAddOffer = false },
            title = { Text("Nuova Offerta Prodotto") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = prodotto, onValueChange = { prodotto = it }, label = { Text("Prodotto *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = insegna, onValueChange = { insegna = it }, label = { Text("Insegna *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(
                        value = prezzoText,
                        onValueChange = { prezzoText = it },
                        label = { Text("Prezzo € *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = qtaText,
                        onValueChange = { qtaText = it },
                        label = { Text("Quantità *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OfferUnit.entries.forEach { u ->
                            FilterChip(selected = unit == u.key, onClick = { unit = u.key }, label = { Text(u.label) })
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val p = prezzoText.replace(',', '.').toDoubleOrNull() ?: 0.0
                    val q = qtaText.replace(',', '.').toDoubleOrNull() ?: 1.0
                    if (prodotto.isNotBlank() && insegna.isNotBlank() && p > 0.0) {
                        soundManager?.play(SoundCue.SAVE)
                        onSaveOffer(ProductOffer(prodotto = prodotto.trim(), insegna = insegna.trim(), prezzo = p, qta = q, unita = unit)) {
                            showAddOffer = false
                        }
                    }
                }) { Text(tr(R.string.action_save)) }
            },
            dismissButton = { TextButton(onClick = { showAddOffer = false }) { Text(tr(R.string.cancel)) } }
        )
    }
}

@Composable
fun RicetteScreen(
    savedRecipes: List<SavedRecipe>,
    preferences: AppPreferences,
    isDrawerOpen: Boolean,
    onOpenDrawer: () -> Unit,
    onToggleSound: () -> Unit,
    onSaveApulianRecipe: (ApulianRecipe) -> Unit,
    onSaveCustomRecipe: (SavedRecipe, () -> Unit) -> Unit,
    onDeleteRecipe: (String) -> Unit,
    onBackHome: () -> Unit
) {
    BackHandler { onBackHome() }
    val context = LocalContext.current
    val soundManager = LocalSoundManager.current

    var activeTab by remember { mutableStateOf(0) } // 0: Ricette Italiane, 1: Cataloghi Web, 2: Menu Personale
    var selectedArea by remember { mutableStateOf("Tutte") } // Tutte, Puglia (16), Nord, Centro, Sud e Isole
    var selectedApulian by remember { mutableStateOf<ApulianRecipe?>(null) }
    var selectedSaved by remember { mutableStateOf<SavedRecipe?>(null) }
    var showNewRecipe by remember { mutableStateOf(false) }

    val filteredCatalogRecipes = remember(selectedArea) {
        when (selectedArea) {
            "Puglia (16)" -> OfflineCatalogs.STANDARD_RICETTE_PUGLIESI
            "Nord" -> OfflineCatalogs.ALL_ITALIAN_RECIPES.filter {
                OfflineCatalogs.findRegion(it.regione).macroArea == "Nord"
            }
            "Centro" -> OfflineCatalogs.ALL_ITALIAN_RECIPES.filter {
                OfflineCatalogs.findRegion(it.regione).macroArea == "Centro"
            }
            "Sud e Isole" -> OfflineCatalogs.ALL_ITALIAN_RECIPES.filter {
                OfflineCatalogs.findRegion(it.regione).macroArea == "Sud e Isole"
            }
            else -> OfflineCatalogs.ALL_ITALIAN_RECIPES
        }
    }

    PreciousAtelierBackground(shimmerEnabled = preferences.shimmerEnabled) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                OrganizerTopBar(
                    title = tr(R.string.nav_ricette),
                    subtitle = "${OfflineCatalogs.ALL_ITALIAN_RECIPES.size} Ricette Italiane • ${savedRecipes.size} nel Menu",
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
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(selected = activeTab == 0, onClick = { activeTab = 0 }, label = { Text("Italia (${OfflineCatalogs.ALL_ITALIAN_RECIPES.size})") })
                            FilterChip(selected = activeTab == 1, onClick = { activeTab = 1 }, label = { Text("Cataloghi Web") })
                            FilterChip(selected = activeTab == 2, onClick = { activeTab = 2 }, label = { Text("Menu Personale (${savedRecipes.size})") })
                        }

                        if (activeTab == 0) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf("Tutte", "Puglia (16)", "Nord", "Centro", "Sud e Isole").forEach { area ->
                                    FilterChip(
                                        selected = selectedArea == area,
                                        onClick = { selectedArea = area },
                                        label = { Text(area) }
                                    )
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
                            when (activeTab) {
                                0 -> items(filteredCatalogRecipes, key = { it.id }) { recipe ->
                                    PreciousSurface(
                                        onClick = { selectedApulian = recipe },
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
                                                Icon(Icons.Rounded.RestaurantMenu, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                                Column {
                                                    Text(recipe.titolo, style = MaterialTheme.typography.titleMedium)
                                                    Text(
                                                        "${recipe.regione} • ${recipe.categoria} • ${recipe.tempo} • ${recipe.porzioni} porzioni",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                            IconButton(onClick = {
                                                soundManager?.play(SoundCue.FAVORITE)
                                                onSaveApulianRecipe(recipe)
                                            }) {
                                                Icon(Icons.Rounded.BookmarkAdd, contentDescription = "Salva nel Menu", tint = MaterialTheme.colorScheme.primary)
                                            }
                                        }
                                    }
                                }
                                1 -> items(OfflineCatalogs.RECIPE_WEB_CATALOGS) { (title, url) ->
                                    PreciousSurface(
                                        onClick = { OrganizerIntents.openUrl(context, url) },
                                        shimmerEnabled = preferences.shimmerEnabled,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(16.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                                Icon(Icons.Rounded.Language, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                                Column {
                                                    Text(title, style = MaterialTheme.typography.titleMedium)
                                                    Text(url, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                                }
                                            }
                                            Icon(Icons.Rounded.OpenInNew, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                        }
                                    }
                                }
                                else -> items(savedRecipes, key = { it.id }) { r ->
                                    PreciousSurface(
                                        onClick = { selectedSaved = r },
                                        highlighted = r.preferita,
                                        shimmerEnabled = preferences.shimmerEnabled,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(r.titolo, style = MaterialTheme.typography.titleMedium)
                                                Text("${r.categoria} • ${r.tempo} • ${r.porzioni} porzioni", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                            IconButton(onClick = {
                                                soundManager?.play(SoundCue.DELETE)
                                                onDeleteRecipe(r.id)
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

            FloatingActionButton(
                onClick = {
                    soundManager?.play(SoundCue.TAP)
                    showNewRecipe = true
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .padding(20.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Nuova ricetta")
            }
        }
    }

    selectedApulian?.let { r ->
        AlertDialog(
            onDismissRequest = { selectedApulian = null },
            title = { Text(r.titolo) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${r.categoria} • ${r.tempo} • ${r.porzioni} porzioni", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    Text("Ingredienti:", style = MaterialTheme.typography.titleSmall)
                    r.ingredienti.forEach { ing -> Text("• $ing", style = MaterialTheme.typography.bodySmall) }
                    Text("Procedimento:", style = MaterialTheme.typography.titleSmall)
                    Text(r.procedimento, style = MaterialTheme.typography.bodyMedium)
                }
            },
            confirmButton = {
                Button(onClick = {
                    soundManager?.play(SoundCue.FAVORITE)
                    onSaveApulianRecipe(r)
                    selectedApulian = null
                }) { Text("Salva nel Menu") }
            },
            dismissButton = { TextButton(onClick = { selectedApulian = null }) { Text("Chiudi") } }
        )
    }

    selectedSaved?.let { r ->
        AlertDialog(
            onDismissRequest = { selectedSaved = null },
            title = { Text(r.titolo) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${r.categoria} • ${r.tempo} • ${r.porzioni} porzioni", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    if (r.ingredienti.isNotEmpty()) {
                        Text("Ingredienti:", style = MaterialTheme.typography.titleSmall)
                        r.ingredienti.forEach { ing -> Text("• $ing", style = MaterialTheme.typography.bodySmall) }
                    }
                    Text("Procedimento:", style = MaterialTheme.typography.titleSmall)
                    Text(r.procedimento, style = MaterialTheme.typography.bodyMedium)
                }
            },
            confirmButton = { TextButton(onClick = { selectedSaved = null }) { Text("OK") } }
        )
    }

    if (showNewRecipe) {
        var titolo by remember { mutableStateOf("") }
        var categoria by remember { mutableStateOf("Primi") }
        var tempo by remember { mutableStateOf("30 min") }
        var ingText by remember { mutableStateOf("") }
        var proc by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showNewRecipe = false },
            title = { Text("Nuova Ricetta nel Menu") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
                    OutlinedTextField(value = titolo, onValueChange = { titolo = it }, label = { Text("Titolo *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = categoria, onValueChange = { categoria = it }, label = { Text("Categoria") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = tempo, onValueChange = { tempo = it }, label = { Text("Tempo") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = ingText, onValueChange = { ingText = it }, label = { Text("Ingredienti (separati da virgola)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = proc, onValueChange = { proc = it }, label = { Text("Procedimento") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (titolo.isNotBlank()) {
                        soundManager?.play(SoundCue.SAVE)
                        onSaveCustomRecipe(
                            SavedRecipe(
                                titolo = titolo.trim(),
                                categoria = categoria.trim(),
                                tempo = tempo.trim(),
                                ingredienti = ingText.split(',').map { it.trim() }.filter { it.isNotBlank() },
                                procedimento = proc.trim(),
                                preferita = true
                            )
                        ) { showNewRecipe = false }
                    }
                }) { Text(tr(R.string.action_save)) }
            },
            dismissButton = { TextButton(onClick = { showNewRecipe = false }) { Text(tr(R.string.cancel)) } }
        )
    }
}

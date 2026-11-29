package com.example.ui.modules

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.LocationManager
import android.os.Build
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.audio.LocalSoundManager
import com.example.audio.SoundCue
import com.example.data.AppPreferences
import com.example.data.OfflineCatalogs
import com.example.localization.tr
import com.example.model.InstitutionLink
import com.example.model.StoreLocation
import com.example.model.UserProfile
import com.example.ui.components.OrganizerIntents
import com.example.ui.components.OrganizerTopBar
import com.example.ui.components.PreciousAtelierBackground
import com.example.ui.components.PreciousSurface
import com.example.ui.components.SparkleBurstStarButton
import com.example.util.PriceMath
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

@SuppressLint("MissingPermission")
@Composable
fun PuntiVenditaScreen(
    profile: UserProfile,
    stores: List<StoreLocation>,
    preferences: AppPreferences,
    isDrawerOpen: Boolean,
    onOpenDrawer: () -> Unit,
    onToggleSound: () -> Unit,
    onSaveStore: (StoreLocation, () -> Unit) -> Unit,
    onDeleteStore: (String) -> Unit,
    onBackHome: () -> Unit
) {
    BackHandler { onBackHome() }
    val context = LocalContext.current
    val soundManager = LocalSoundManager.current

    var selectedRegionName by remember(profile.regione) { mutableStateOf(profile.regione.ifBlank { "Lombardia" }) }
    val initialReg = remember(selectedRegionName) { OfflineCatalogs.findRegion(selectedRegionName) }
    var refLat by remember { mutableDoubleStateOf(initialReg.lat) }
    var refLng by remember { mutableDoubleStateOf(initialReg.lng) }
    var locationSourceLabel by remember { mutableStateOf("${profile.citta.ifBlank { initialReg.capital }} (${initialReg.name})") }
    var usingGps by remember { mutableStateOf(false) }
    var showRegionMenu by remember { mutableStateOf(false) }
    var onlyWithin10Km by remember { mutableStateOf(true) }
    var onlyFavorites by remember { mutableStateOf(false) }
    var showAddStore by remember { mutableStateOf(false) }

    LaunchedEffect(profile.citta, selectedRegionName, usingGps) {
        if (!usingGps) {
            val regInfo = OfflineCatalogs.findRegion(selectedRegionName)
            var lat = regInfo.lat
            var lng = regInfo.lng
            var label = "${regInfo.capital} (${regInfo.name})"
            val cityQuery = listOf(profile.citta, selectedRegionName, "Italia").filter { it.isNotBlank() }.joinToString(", ")
            if (profile.citta.isNotBlank() && Geocoder.isPresent()) {
                withContext(Dispatchers.IO) {
                    runCatching {
                        val geocoder = Geocoder(context, Locale.ITALIAN)
                        @Suppress("DEPRECATION")
                        val results = geocoder.getFromLocationName(cityQuery, 1)
                        results?.firstOrNull()?.let { addr ->
                            lat = addr.latitude
                            lng = addr.longitude
                            label = "${profile.citta} (${regInfo.name})"
                        }
                    }
                }
            }
            refLat = lat
            refLng = lng
            locationSourceLabel = label
        }
    }

    val locationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            val loc = lm?.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                ?: lm?.getLastKnownLocation(LocationManager.PASSIVE_PROVIDER)
            if (loc != null) {
                usingGps = true
                refLat = loc.latitude
                refLng = loc.longitude
                locationSourceLabel = "Posizione GPS (%.3f, %.3f)".format(refLat, refLng)
            } else {
                locationSourceLabel = "GPS attivo — usa Regione o Città"
            }
        }
    }

    val storesWithDistance = remember(stores, refLat, refLng, onlyWithin10Km, onlyFavorites) {
        stores.map { s ->
            s to PriceMath.haversineKm(refLat, refLng, s.lat, s.lng)
        }.filter { (s, dist) ->
            (!onlyWithin10Km || dist <= 10.0) && (!onlyFavorites || s.preferito)
        }.sortedBy { it.second }
    }

    PreciousAtelierBackground(shimmerEnabled = preferences.shimmerEnabled) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                OrganizerTopBar(
                    title = tr(R.string.nav_punti_vendita),
                    subtitle = locationSourceLabel,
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
                            Box {
                                OutlinedButton(onClick = { showRegionMenu = true }) {
                                    Icon(Icons.Rounded.LocationCity, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(selectedRegionName)
                                }
                                DropdownMenu(
                                    expanded = showRegionMenu,
                                    onDismissRequest = { showRegionMenu = false }
                                ) {
                                    OfflineCatalogs.ITALIAN_REGIONS.forEach { reg ->
                                        DropdownMenuItem(
                                            text = { Text("${reg.name} (${reg.capital})") },
                                            onClick = {
                                                usingGps = false
                                                selectedRegionName = reg.name
                                                refLat = reg.lat
                                                refLng = reg.lng
                                                locationSourceLabel = "${reg.capital} (${reg.name})"
                                                showRegionMenu = false
                                            }
                                        )
                                    }
                                }
                            }
                            OutlinedButton(onClick = {
                                val hasPerm = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                ) == PackageManager.PERMISSION_GRANTED
                                if (hasPerm) {
                                    val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
                                    val loc = lm?.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                                        ?: lm?.getLastKnownLocation(LocationManager.PASSIVE_PROVIDER)
                                    if (loc != null) {
                                        usingGps = true
                                        refLat = loc.latitude
                                        refLng = loc.longitude
                                        locationSourceLabel = "Posizione GPS (%.3f, %.3f)".format(refLat, refLng)
                                    }
                                } else {
                                    locationLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                                }
                            }) {
                                Icon(Icons.Rounded.MyLocation, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Usa GPS")
                            }
                            FilterChip(
                                selected = onlyWithin10Km,
                                onClick = { onlyWithin10Km = !onlyWithin10Km },
                                label = { Text("Entro 10 km") }
                            )
                            FilterChip(
                                selected = onlyFavorites,
                                onClick = { onlyFavorites = !onlyFavorites },
                                label = { Text("Solo Preferiti") }
                            )
                            val searchArea = listOf(profile.indirizzo, profile.citta, selectedRegionName).filter { it.isNotBlank() }.joinToString(", ")
                            OutlinedButton(onClick = { OrganizerIntents.openMapsAddress(context, "Supermercati vicino a $searchArea") }) {
                                Text("Cerca su Maps")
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
                            if (storesWithDistance.isEmpty()) {
                                item {
                                    Surface(
                                        shape = RoundedCornerShape(18.dp),
                                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                            Text("Nessun punto vendita salvato nel raggio selezionato per $locationSourceLabel.", style = MaterialTheme.typography.bodyMedium)
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                OutlinedButton(onClick = { showAddStore = true }) {
                                                    Text("Aggiungi punto vendita")
                                                }
                                                OutlinedButton(onClick = {
                                                    OrganizerIntents.openMapsAddress(context, "Supermercati vicino a $locationSourceLabel")
                                                }) {
                                                    Text("Apri su Maps")
                                                }
                                            }
                                        }
                                    }
                                }
                            } else {
                                items(storesWithDistance, key = { it.first.id }) { (store, distKm) ->
                                    PreciousSurface(
                                        onClick = { OrganizerIntents.openMapsDirections(context, store.lat, store.lng, store.nome) },
                                        highlighted = store.preferito,
                                        shimmerEnabled = preferences.shimmerEnabled,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                                                Icon(Icons.Rounded.Storefront, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                                Column {
                                                    Text(store.nome, style = MaterialTheme.typography.titleMedium)
                                                    Text(
                                                        text = "%.1f km • %s".format(distKm, store.indirizzo.ifBlank { store.insegna }),
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.primary
                                                    )
                                                }
                                            }
                                            Row {
                                                SparkleBurstStarButton(
                                                    isFavorite = store.preferito,
                                                    accentColor = MaterialTheme.colorScheme.primary,
                                                    shimmerEnabled = preferences.shimmerEnabled,
                                                    onToggle = { onSaveStore(store.copy(preferito = !store.preferito)) {} }
                                                )
                                                IconButton(onClick = { OrganizerIntents.openMapsDirections(context, store.lat, store.lng, store.nome) }) {
                                                    Icon(Icons.Rounded.Directions, contentDescription = "Indicazioni", tint = MaterialTheme.colorScheme.tertiary)
                                                }
                                                IconButton(onClick = { onDeleteStore(store.id) }) {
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
                    showAddStore = true
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .padding(20.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Nuovo punto vendita")
            }
        }
    }

    if (showAddStore) {
        var nome by remember { mutableStateOf("") }
        var insegna by remember { mutableStateOf("") }
        var indirizzo by remember { mutableStateOf("") }
        var latText by remember { mutableStateOf(refLat.toString()) }
        var lngText by remember { mutableStateOf(refLng.toString()) }

        AlertDialog(
            onDismissRequest = { showAddStore = false },
            title = { Text("Nuovo Punto Vendita") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = nome, onValueChange = { nome = it }, label = { Text("Nome *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = insegna, onValueChange = { insegna = it }, label = { Text("Insegna") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = indirizzo, onValueChange = { indirizzo = it }, label = { Text("Indirizzo") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = latText, onValueChange = { latText = it }, label = { Text("Latitudine") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = lngText, onValueChange = { lngText = it }, label = { Text("Longitudine") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    val lat = latText.toDoubleOrNull() ?: refLat
                    val lng = lngText.toDoubleOrNull() ?: refLng
                    if (nome.isNotBlank()) {
                        soundManager?.play(SoundCue.SAVE)
                        onSaveStore(StoreLocation(nome = nome.trim(), insegna = insegna.trim(), indirizzo = indirizzo.trim(), lat = lat, lng = lng, preferito = true)) {
                            showAddStore = false
                        }
                    }
                }) { Text(tr(R.string.action_save)) }
            },
            dismissButton = { TextButton(onClick = { showAddStore = false }) { Text(tr(R.string.cancel)) } }
        )
    }
}

@Composable
fun EntiScreen(
    institutions: List<InstitutionLink>,
    preferences: AppPreferences,
    isDrawerOpen: Boolean,
    onOpenDrawer: () -> Unit,
    onToggleSound: () -> Unit,
    onSaveInstitution: (InstitutionLink, () -> Unit) -> Unit,
    onDeleteInstitution: (String) -> Unit,
    onBackHome: () -> Unit
) {
    BackHandler { onBackHome() }
    val context = LocalContext.current
    val soundManager = LocalSoundManager.current

    var query by remember { mutableStateOf("") }
    var selectedCat by remember { mutableStateOf("Tutti") }
    var showAdd by remember { mutableStateOf(false) }

    val categories = remember(institutions) {
        listOf("Tutti") + institutions.map { it.categoria }.filter { it.isNotBlank() }.distinct()
    }

    val filtered = remember(institutions, query, selectedCat) {
        institutions.filter { inst ->
            (selectedCat == "Tutti" || inst.categoria == selectedCat) &&
                (query.isBlank() || inst.nome.contains(query, true) || inst.categoria.contains(query, true) || inst.note.contains(query, true))
        }
    }

    PreciousAtelierBackground(shimmerEnabled = preferences.shimmerEnabled) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                OrganizerTopBar(
                    title = tr(R.string.nav_enti),
                    subtitle = "${filtered.size} portali istituzionali",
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
                        // Mandatory Google Play Non-Affiliation Disclaimer for public portal links
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                Text(
                                    text = "App indipendente (Giovanni Burdi © 2026), non affiliata ad enti governativi. I collegamenti aprono i portali pubblici ufficiali.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = query,
                            onValueChange = { query = it },
                            placeholder = { Text("Cerca Comune, Regione, ASL, INPS, PagoPA…") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            categories.forEach { cat ->
                                FilterChip(selected = selectedCat == cat, onClick = { selectedCat = cat }, label = { Text(cat) })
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
                            items(filtered, key = { it.id + it.nome }) { inst ->
                                PreciousSurface(
                                    onClick = { OrganizerIntents.openUrl(context, inst.url) },
                                    shimmerEnabled = preferences.shimmerEnabled,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                                            Icon(Icons.Rounded.AccountBalance, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                            Column {
                                                Text(inst.nome, style = MaterialTheme.typography.titleMedium)
                                                Text("${inst.categoria} • ${inst.note}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                        }
                                        Row {
                                            if (inst.telefono.isNotBlank()) {
                                                IconButton(onClick = { OrganizerIntents.dialPhone(context, inst.telefono) }) {
                                                    Icon(Icons.Rounded.Call, contentDescription = "Chiama ${inst.telefono}", tint = MaterialTheme.colorScheme.tertiary)
                                                }
                                            }
                                            IconButton(onClick = { OrganizerIntents.openUrl(context, inst.url) }) {
                                                Icon(Icons.Rounded.OpenInNew, contentDescription = "Apri portale", tint = MaterialTheme.colorScheme.primary)
                                            }
                                            if (!inst.isBuiltIn) {
                                                IconButton(onClick = { onDeleteInstitution(inst.id) }) {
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
                    showAdd = true
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .padding(20.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Aggiungi ente")
            }
        }
    }

    if (showAdd) {
        var nome by remember { mutableStateOf("") }
        var categoria by remember { mutableStateOf("Enti Locali") }
        var url by remember { mutableStateOf("https://") }
        var tel by remember { mutableStateOf("") }
        var note by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Nuovo Ente / Portale") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = nome, onValueChange = { nome = it }, label = { Text("Nome *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = categoria, onValueChange = { categoria = it }, label = { Text("Categoria") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = url, onValueChange = { url = it }, label = { Text("URL *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = tel, onValueChange = { tel = it }, label = { Text("Telefono") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Note") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (nome.isNotBlank() && url.isNotBlank()) {
                        soundManager?.play(SoundCue.SAVE)
                        onSaveInstitution(InstitutionLink(nome = nome.trim(), categoria = categoria.trim(), url = url.trim(), telefono = tel.trim(), note = note.trim())) {
                            showAdd = false
                        }
                    }
                }) { Text(tr(R.string.action_save)) }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text(tr(R.string.cancel)) } }
        )
    }
}

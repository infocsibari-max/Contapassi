package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.data.AppPreferences
import com.example.data.OrganizerRepository
import com.example.localization.AppLanguage
import com.example.model.AppModule
import com.example.ui.auth.signOut
import com.example.ui.components.ManualeDialog
import com.example.ui.drawer.ExpandableBurgerDrawer
import com.example.ui.home.HomeScreen
import com.example.ui.modules.BilancioScreen
import com.example.ui.modules.CassettoScreen
import com.example.ui.modules.EntiScreen
import com.example.ui.modules.ImpostazioniScreen
import com.example.ui.modules.PuntiVenditaScreen
import com.example.ui.modules.RicetteScreen
import com.example.ui.modules.RubricaScreen
import com.example.ui.modules.ToolScreen
import com.example.ui.modules.VolantiniScreen
import com.example.ui.modules.WebmasterScreen
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

@Composable
fun PersonaOrganizerWorkspace(
    currentUserId: String,
    userName: String?,
    userEmail: String?,
    preferences: AppPreferences,
    onToggleSound: (Boolean) -> Unit,
    onToggleShimmer: (Boolean) -> Unit,
    onToggleDarkTheme: (Boolean) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: OrganizerViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                OrganizerViewModel(
                    repository = OrganizerRepository(db),
                    userId = currentUserId,
                    initialDisplayName = userName,
                    initialEmail = userEmail
                )
            }
        }
    )

    val profile by viewModel.currentProfile.collectAsStateWithLifecycle()
    val contacts by viewModel.contactsList.collectAsStateWithLifecycle()
    val inTransitoCount by viewModel.inTransitoCount.collectAsStateWithLifecycle()
    val containers by viewModel.containersList.collectAsStateWithLifecycle()
    val documents by viewModel.documentsList.collectAsStateWithLifecycle()
    val transactions by viewModel.transactionsList.collectAsStateWithLifecycle()
    val events by viewModel.calendarEventsList.collectAsStateWithLifecycle()
    val upcomingDeadlines by viewModel.upcomingDeadlines.collectAsStateWithLifecycle()
    val flyers by viewModel.flyersList.collectAsStateWithLifecycle()
    val offers by viewModel.offersList.collectAsStateWithLifecycle()
    val savedRecipes by viewModel.recipesList.collectAsStateWithLifecycle()
    val stores by viewModel.storesList.collectAsStateWithLifecycle()
    val voiceNotes by viewModel.voiceNotesList.collectAsStateWithLifecycle()
    val institutions by viewModel.institutionsList.collectAsStateWithLifecycle()

    var activeModule by remember { mutableStateOf(AppModule.HOME) }
    var webmasterUnlocked by remember { mutableStateOf(false) }
    var showManualDialog by remember { mutableStateOf(false) }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.snackbarEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val openOrToggleDrawer: () -> Unit = {
        scope.launch {
            if (drawerState.isOpen) drawerState.close() else drawerState.open()
        }
    }
    val toggleSoundAction: () -> Unit = {
        onToggleSound(!preferences.soundEnabled)
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = activeModule != AppModule.VOLANTINI,
        drawerContent = {
            ExpandableBurgerDrawer(
                userName = profile.fullName.ifBlank { userName },
                userEmail = profile.email.ifBlank { userEmail },
                activeModule = activeModule,
                inTransitoCount = inTransitoCount,
                preferences = preferences,
                webmasterUnlocked = webmasterUnlocked,
                onSelectModule = { activeModule = it },
                onOpenManual = { showManualDialog = true },
                onToggleSound = onToggleSound,
                onToggleShimmer = onToggleShimmer,
                onToggleDarkTheme = onToggleDarkTheme,
                onSelectLanguage = onSelectLanguage,
                onCloseDrawer = {
                    scope.launch { drawerState.close() }
                },
                onSignOut = {
                    scope.launch {
                        drawerState.close()
                        signOut(credentialManager, scope)
                    }
                }
            )
        }
    ) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { _ ->
            AnimatedContent(
                targetState = activeModule,
                transitionSpec = {
                    fadeIn(tween(220)) togetherWith fadeOut(tween(160))
                },
                label = "module_transition"
            ) { module ->
                when (module) {
                    AppModule.HOME -> {
                        HomeScreen(
                            profile = profile,
                            contacts = contacts,
                            transactions = transactions,
                            events = events,
                            upcomingDeadlines = upcomingDeadlines,
                            calendarItemsProvider = { date ->
                                viewModel.calendarItemsForDate(date, events, contacts, transactions)
                            },
                            preferences = preferences,
                            isDrawerOpen = drawerState.isOpen,
                            onOpenDrawer = openOrToggleDrawer,
                            onToggleSound = toggleSoundAction,
                            onSaveEvent = viewModel::saveEvent,
                            onDeleteEvent = viewModel::deleteEvent,
                            onExportProfileJson = viewModel::exportProfileJson,
                            onNavigateModule = { activeModule = it },
                            onOpenManual = { showManualDialog = true }
                        )
                    }

                    AppModule.RUBRICA -> {
                        RubricaScreen(
                            contacts = contacts,
                            profile = profile,
                            preferences = preferences,
                            isDrawerOpen = drawerState.isOpen,
                            onOpenDrawer = openOrToggleDrawer,
                            onToggleSound = toggleSoundAction,
                            onSaveContact = viewModel::saveContact,
                            onDeleteContact = viewModel::deleteContact,
                            onImportText = viewModel::importContactsFromText,
                            onSortContacts = viewModel::sortContactsToSilos,
                            onAddSilos = viewModel::addCustomSilos,
                            onBackHome = { activeModule = AppModule.HOME }
                        )
                    }

                    AppModule.CASSETTO -> {
                        CassettoScreen(
                            containers = containers,
                            documents = documents,
                            preferences = preferences,
                            isDrawerOpen = drawerState.isOpen,
                            onOpenDrawer = openOrToggleDrawer,
                            onToggleSound = toggleSoundAction,
                            onSaveContainer = viewModel::saveContainer,
                            onDeleteContainer = viewModel::deleteContainer,
                            onSaveDocument = viewModel::saveDocument,
                            onDeleteDocument = viewModel::deleteDocument,
                            onBackHome = { activeModule = AppModule.HOME }
                        )
                    }

                    AppModule.BILANCIO -> {
                        BilancioScreen(
                            transactions = transactions,
                            preferences = preferences,
                            isDrawerOpen = drawerState.isOpen,
                            onOpenDrawer = openOrToggleDrawer,
                            onToggleSound = toggleSoundAction,
                            onSaveTransaction = viewModel::saveTransaction,
                            onTogglePaid = viewModel::toggleTransactionPaid,
                            onToggleInstallment = viewModel::toggleInstallmentPaid,
                            onDeleteTransaction = viewModel::deleteTransaction,
                            onBackHome = { activeModule = AppModule.HOME }
                        )
                    }

                    AppModule.VOLANTINI -> {
                        VolantiniScreen(
                            profile = profile,
                            flyers = flyers,
                            offers = offers,
                            preferences = preferences,
                            isDrawerOpen = drawerState.isOpen,
                            onOpenDrawer = openOrToggleDrawer,
                            onToggleSound = toggleSoundAction,
                            onSeedFlyers = viewModel::seedDefaultFlyersIfEmpty,
                            onSaveFlyer = viewModel::saveFlyer,
                            onDeleteFlyer = viewModel::deleteFlyer,
                            onSaveOffer = viewModel::saveOffer,
                            onDeleteOffer = viewModel::deleteOffer,
                            onOpenStoresMap = { activeModule = AppModule.PUNTI_VENDITA },
                            onBackHome = { activeModule = AppModule.HOME }
                        )
                    }

                    AppModule.RICETTE -> {
                        RicetteScreen(
                            savedRecipes = savedRecipes,
                            preferences = preferences,
                            isDrawerOpen = drawerState.isOpen,
                            onOpenDrawer = openOrToggleDrawer,
                            onToggleSound = toggleSoundAction,
                            onSaveApulianRecipe = viewModel::saveApulianRecipeToMenu,
                            onSaveCustomRecipe = viewModel::saveRecipe,
                            onDeleteRecipe = viewModel::deleteRecipe,
                            onBackHome = { activeModule = AppModule.HOME }
                        )
                    }

                    AppModule.PUNTI_VENDITA -> {
                        PuntiVenditaScreen(
                            profile = profile,
                            stores = stores,
                            preferences = preferences,
                            isDrawerOpen = drawerState.isOpen,
                            onOpenDrawer = openOrToggleDrawer,
                            onToggleSound = toggleSoundAction,
                            onSaveStore = viewModel::saveStore,
                            onDeleteStore = viewModel::deleteStore,
                            onBackHome = { activeModule = AppModule.HOME }
                        )
                    }

                    AppModule.ENTI -> {
                        EntiScreen(
                            institutions = institutions,
                            preferences = preferences,
                            isDrawerOpen = drawerState.isOpen,
                            onOpenDrawer = openOrToggleDrawer,
                            onToggleSound = toggleSoundAction,
                            onSaveInstitution = viewModel::saveInstitution,
                            onDeleteInstitution = viewModel::deleteInstitution,
                            onBackHome = { activeModule = AppModule.HOME }
                        )
                    }

                    AppModule.TOOL -> {
                        ToolScreen(
                            profile = profile,
                            contacts = contacts,
                            voiceNotes = voiceNotes,
                            preferences = preferences,
                            isDrawerOpen = drawerState.isOpen,
                            onOpenDrawer = openOrToggleDrawer,
                            onToggleSound = toggleSoundAction,
                            onSaveProfileCf = { cf ->
                                viewModel.saveProfile(profile.copy(codiceFiscale = cf))
                            },
                            onSaveVoiceNote = viewModel::saveVoiceNote,
                            onDeleteVoiceNote = viewModel::deleteVoiceNote,
                            onBackHome = { activeModule = AppModule.HOME }
                        )
                    }

                    AppModule.IMPOSTAZIONI -> {
                        ImpostazioniScreen(
                            profile = profile,
                            preferences = preferences,
                            isDrawerOpen = drawerState.isOpen,
                            onOpenDrawer = openOrToggleDrawer,
                            onToggleSound = toggleSoundAction,
                            onSaveProfile = viewModel::saveProfile,
                            onExportProfileJson = viewModel::exportProfileJson,
                            onExportBackupJson = viewModel::exportBackupJson,
                            onImportBackupJson = viewModel::importBackupJson,
                            onUnlockWebmaster = {
                                webmasterUnlocked = true
                                activeModule = AppModule.WEBMASTER
                            },
                            onDeleteAccountAndData = { onSuccess, onError ->
                                viewModel.deleteAccountAndData(
                                    onSuccess = {
                                        onSuccess()
                                        signOut(credentialManager, scope)
                                    },
                                    onError = onError
                                )
                            },
                            onBackHome = { activeModule = AppModule.HOME }
                        )
                    }

                    AppModule.WEBMASTER -> {
                        WebmasterScreen(
                            preferences = preferences,
                            contactsCount = contacts.size,
                            documentsCount = documents.size,
                            transactionsCount = transactions.size,
                            isDrawerOpen = drawerState.isOpen,
                            onOpenDrawer = openOrToggleDrawer,
                            onToggleSound = toggleSoundAction,
                            onBackHome = { activeModule = AppModule.HOME }
                        )
                    }
                }
            }
        }
    }

    if (showManualDialog) {
        ManualeDialog(onDismiss = { showManualDialog = false })
    }
}

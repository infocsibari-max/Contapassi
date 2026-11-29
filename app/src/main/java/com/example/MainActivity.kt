package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.audio.LocalSoundManager
import com.example.audio.SoundCue
import com.example.audio.SoundEffectManager
import com.example.data.AppPreferences
import com.example.data.PreferencesRepository
import com.example.localization.LocalLocalizedContext
import com.example.localization.withAppLanguage
import com.example.ui.PersonaOrganizerWorkspace
import com.example.ui.auth.AuthScreen
import com.example.ui.theme.PersonaOrganizerTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val baseContext = LocalContext.current
            val scope = rememberCoroutineScope()
            val prefsRepo = remember(baseContext) { PreferencesRepository(baseContext) }
            val preferences by prefsRepo.preferencesFlow.collectAsStateWithLifecycle(
                initialValue = AppPreferences()
            )

            val soundManager = remember(baseContext) { SoundEffectManager(baseContext) }
            soundManager.enabled = preferences.soundEnabled

            DisposableEffect(soundManager) {
                onDispose { soundManager.release() }
            }

            val localizedContext = remember(baseContext, preferences.language) {
                baseContext.withAppLanguage(preferences.language)
            }

            var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
            DisposableEffect(Unit) {
                val listener = FirebaseAuth.AuthStateListener { auth ->
                    currentUser = auth.currentUser
                }
                Firebase.auth.addAuthStateListener(listener)
                onDispose { Firebase.auth.removeAuthStateListener(listener) }
            }

            CompositionLocalProvider(
                LocalLocalizedContext provides localizedContext,
                LocalSoundManager provides soundManager
            ) {
                PersonaOrganizerTheme(darkTheme = preferences.darkTheme) {
                    val user = currentUser
                    if (user == null) {
                        AuthScreen(
                            currentLanguage = preferences.language,
                            soundEnabled = preferences.soundEnabled,
                            shimmerEnabled = preferences.shimmerEnabled,
                            onSelectLanguage = { lang ->
                                scope.launch { prefsRepo.setLanguage(lang) }
                            },
                            onToggleSound = {
                                val next = !preferences.soundEnabled
                                soundManager.enabled = next
                                if (next) soundManager.play(SoundCue.FAVORITE)
                                scope.launch { prefsRepo.setSoundEnabled(next) }
                            },
                            onAuthSuccess = {
                                currentUser = Firebase.auth.currentUser
                            }
                        )
                    } else {
                        val uid = user.uid
                        key(uid) {
                            PersonaOrganizerWorkspace(
                                currentUserId = uid,
                                userName = user.displayName,
                                userEmail = user.email,
                                preferences = preferences,
                                onToggleSound = { enabled ->
                                    soundManager.enabled = enabled
                                    if (enabled) soundManager.play(SoundCue.FAVORITE)
                                    scope.launch { prefsRepo.setSoundEnabled(enabled) }
                                },
                                onToggleShimmer = { enabled ->
                                    scope.launch { prefsRepo.setShimmerEnabled(enabled) }
                                },
                                onToggleDarkTheme = { dark ->
                                    scope.launch { prefsRepo.setDarkTheme(dark) }
                                },
                                onSelectLanguage = { lang ->
                                    scope.launch { prefsRepo.setLanguage(lang) }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

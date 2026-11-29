package com.example.ui.drawer

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FolderCopy
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.LocalSoundManager
import com.example.audio.SoundCue
import com.example.data.AppPreferences
import com.example.localization.AppLanguage
import com.example.localization.tr
import com.example.model.AppModule
import com.example.ui.components.PersonaOrganizerCrest
import com.example.ui.components.preciousShimmer

@Composable
fun ExpandableBurgerDrawer(
    userName: String?,
    userEmail: String?,
    activeModule: AppModule,
    inTransitoCount: Int,
    preferences: AppPreferences,
    webmasterUnlocked: Boolean,
    onSelectModule: (AppModule) -> Unit,
    onOpenManual: () -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onToggleShimmer: (Boolean) -> Unit,
    onToggleDarkTheme: (Boolean) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onCloseDrawer: () -> Unit,
    onSignOut: () -> Unit
) {
    val soundManager = LocalSoundManager.current

    var coreExpanded by rememberSaveable { mutableStateOf(true) }
    var utilitiesExpanded by rememberSaveable { mutableStateOf(true) }
    var prefsExpanded by rememberSaveable { mutableStateOf(false) }
    var languageExpanded by rememberSaveable { mutableStateOf(false) }

    ModalDrawerSheet(
        drawerContainerColor = MaterialTheme.colorScheme.surface,
        drawerContentColor = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier
            .width(326.dp)
            .fillMaxHeight()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .systemBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            // Precious Crest Header with collapse button
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.30f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .preciousShimmer(
                        enabled = preferences.shimmerEnabled,
                        tint = MaterialTheme.colorScheme.primary,
                        intensity = 0.08f
                    )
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
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        PersonaOrganizerCrest(size = 42.dp)
                        Column {
                            Text(
                                text = tr(R.string.app_name),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = userName?.takeIf { it.isNotBlank() } ?: userEmail ?: "",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    IconButton(
                        onClick = {
                            soundManager?.play(SoundCue.MENU_CLOSE)
                            onCloseDrawer()
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceContainer)
                            .testTag("drawer_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = tr(R.string.cd_close_menu),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 1. Core Modules Accordion
            ExpandableAccordionHeader(
                title = tr(R.string.menu_main_modules),
                icon = Icons.Rounded.Dashboard,
                expanded = coreExpanded,
                onToggle = {
                    val next = !coreExpanded
                    soundManager?.play(if (next) SoundCue.MENU_OPEN else SoundCue.MENU_CLOSE)
                    coreExpanded = next
                },
                testTag = "section_core_toggle"
            )
            AnimatedVisibility(
                visible = coreExpanded,
                enter = expandVertically(spring(stiffness = Spring.StiffnessMediumLow)) + fadeIn(),
                exit = shrinkVertically(spring(stiffness = Spring.StiffnessMediumLow)) + fadeOut()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(top = 4.dp, bottom = 10.dp)
                ) {
                    DrawerNavItem(
                        label = tr(R.string.nav_home),
                        icon = Icons.Rounded.Dashboard,
                        selected = activeModule == AppModule.HOME,
                        accent = MaterialTheme.colorScheme.primary,
                        onClick = {
                            soundManager?.play(SoundCue.TAP)
                            onSelectModule(AppModule.HOME)
                            onCloseDrawer()
                        }
                    )
                    DrawerNavItem(
                        label = tr(R.string.nav_rubrica),
                        icon = Icons.Rounded.Contacts,
                        badgeCount = inTransitoCount.takeIf { it > 0 },
                        badgeAlert = true,
                        selected = activeModule == AppModule.RUBRICA,
                        accent = MaterialTheme.colorScheme.primary,
                        onClick = {
                            soundManager?.play(SoundCue.TAP)
                            onSelectModule(AppModule.RUBRICA)
                            onCloseDrawer()
                        }
                    )
                    DrawerNavItem(
                        label = tr(R.string.nav_cassetto),
                        icon = Icons.Rounded.FolderCopy,
                        selected = activeModule == AppModule.CASSETTO,
                        accent = MaterialTheme.colorScheme.primary,
                        onClick = {
                            soundManager?.play(SoundCue.TAP)
                            onSelectModule(AppModule.CASSETTO)
                            onCloseDrawer()
                        }
                    )
                    DrawerNavItem(
                        label = tr(R.string.nav_bilancio),
                        icon = Icons.Rounded.AccountBalanceWallet,
                        selected = activeModule == AppModule.BILANCIO,
                        accent = MaterialTheme.colorScheme.tertiary,
                        onClick = {
                            soundManager?.play(SoundCue.TAP)
                            onSelectModule(AppModule.BILANCIO)
                            onCloseDrawer()
                        }
                    )
                    DrawerNavItem(
                        label = tr(R.string.nav_volantini),
                        icon = Icons.Rounded.LocalOffer,
                        selected = activeModule == AppModule.VOLANTINI,
                        accent = MaterialTheme.colorScheme.primary,
                        onClick = {
                            soundManager?.play(SoundCue.TAP)
                            onSelectModule(AppModule.VOLANTINI)
                            onCloseDrawer()
                        }
                    )
                    DrawerNavItem(
                        label = tr(R.string.nav_ricette),
                        icon = Icons.Rounded.RestaurantMenu,
                        selected = activeModule == AppModule.RICETTE,
                        accent = MaterialTheme.colorScheme.secondary,
                        onClick = {
                            soundManager?.play(SoundCue.TAP)
                            onSelectModule(AppModule.RICETTE)
                            onCloseDrawer()
                        }
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(6.dp))

            // 2. Utilities & Services Accordion
            ExpandableAccordionHeader(
                title = tr(R.string.menu_utilities_section),
                icon = Icons.Rounded.Build,
                expanded = utilitiesExpanded,
                onToggle = {
                    val next = !utilitiesExpanded
                    soundManager?.play(if (next) SoundCue.MENU_OPEN else SoundCue.MENU_CLOSE)
                    utilitiesExpanded = next
                },
                testTag = "section_utilities_toggle"
            )
            AnimatedVisibility(
                visible = utilitiesExpanded,
                enter = expandVertically(spring(stiffness = Spring.StiffnessMediumLow)) + fadeIn(),
                exit = shrinkVertically(spring(stiffness = Spring.StiffnessMediumLow)) + fadeOut()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(top = 4.dp, bottom = 10.dp)
                ) {
                    DrawerNavItem(
                        label = tr(R.string.nav_punti_vendita),
                        icon = Icons.Rounded.Storefront,
                        selected = activeModule == AppModule.PUNTI_VENDITA,
                        accent = MaterialTheme.colorScheme.primary,
                        onClick = {
                            soundManager?.play(SoundCue.TAP)
                            onSelectModule(AppModule.PUNTI_VENDITA)
                            onCloseDrawer()
                        }
                    )
                    DrawerNavItem(
                        label = tr(R.string.nav_enti),
                        icon = Icons.Rounded.AccountBalance,
                        selected = activeModule == AppModule.ENTI,
                        accent = MaterialTheme.colorScheme.primary,
                        onClick = {
                            soundManager?.play(SoundCue.TAP)
                            onSelectModule(AppModule.ENTI)
                            onCloseDrawer()
                        }
                    )
                    DrawerNavItem(
                        label = tr(R.string.nav_tool),
                        icon = Icons.Rounded.Build,
                        selected = activeModule == AppModule.TOOL,
                        accent = MaterialTheme.colorScheme.secondary,
                        onClick = {
                            soundManager?.play(SoundCue.TAP)
                            onSelectModule(AppModule.TOOL)
                            onCloseDrawer()
                        }
                    )
                    DrawerNavItem(
                        label = tr(R.string.nav_manuale),
                        icon = Icons.AutoMirrored.Rounded.MenuBook,
                        selected = false,
                        accent = MaterialTheme.colorScheme.tertiary,
                        onClick = {
                            soundManager?.play(SoundCue.TAP)
                            onOpenManual()
                            onCloseDrawer()
                        }
                    )
                    DrawerNavItem(
                        label = tr(R.string.nav_impostazioni),
                        icon = Icons.Rounded.Settings,
                        selected = activeModule == AppModule.IMPOSTAZIONI,
                        accent = MaterialTheme.colorScheme.primary,
                        onClick = {
                            soundManager?.play(SoundCue.TAP)
                            onSelectModule(AppModule.IMPOSTAZIONI)
                            onCloseDrawer()
                        }
                    )
                    if (webmasterUnlocked) {
                        DrawerNavItem(
                            label = tr(R.string.nav_webmaster),
                            icon = Icons.Rounded.Shield,
                            selected = activeModule == AppModule.WEBMASTER,
                            accent = MaterialTheme.colorScheme.error,
                            onClick = {
                                soundManager?.play(SoundCue.TAP)
                                onSelectModule(AppModule.WEBMASTER)
                                onCloseDrawer()
                            }
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(6.dp))

            // 3. Studio, Shimmer & Sound Accordion
            ExpandableAccordionHeader(
                title = tr(R.string.menu_preferences_section),
                icon = Icons.Rounded.Tune,
                expanded = prefsExpanded,
                onToggle = {
                    val next = !prefsExpanded
                    soundManager?.play(if (next) SoundCue.MENU_OPEN else SoundCue.MENU_CLOSE)
                    prefsExpanded = next
                },
                testTag = "section_preferences_toggle"
            )
            AnimatedVisibility(
                visible = prefsExpanded,
                enter = expandVertically(spring(stiffness = Spring.StiffnessMediumLow)) + fadeIn(),
                exit = shrinkVertically(spring(stiffness = Spring.StiffnessMediumLow)) + fadeOut()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(top = 4.dp, bottom = 10.dp)
                ) {
                    PreferenceToggleRow(
                        title = tr(R.string.menu_sound_effects),
                        subtitle = tr(R.string.menu_sound_effects_desc),
                        icon = Icons.AutoMirrored.Rounded.VolumeUp,
                        checked = preferences.soundEnabled,
                        onCheckedChange = onToggleSound,
                        testTag = "drawer_sound_switch"
                    )
                    PreferenceToggleRow(
                        title = tr(R.string.menu_micro_animations),
                        subtitle = tr(R.string.menu_micro_animations_desc),
                        icon = Icons.Rounded.AutoAwesome,
                        checked = preferences.shimmerEnabled,
                        onCheckedChange = {
                            soundManager?.play(SoundCue.TAP)
                            onToggleShimmer(it)
                        },
                        testTag = "drawer_shimmer_switch"
                    )
                    PreferenceToggleRow(
                        title = tr(R.string.menu_dark_atelier),
                        subtitle = tr(R.string.menu_dark_atelier_desc),
                        icon = Icons.Rounded.DarkMode,
                        checked = preferences.darkTheme,
                        onCheckedChange = {
                            soundManager?.play(SoundCue.TAP)
                            onToggleDarkTheme(it)
                        },
                        testTag = "drawer_theme_switch"
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(6.dp))

            // 4. Multi-Language Accordion
            ExpandableAccordionHeader(
                title = "${tr(R.string.menu_language_section)} (${preferences.language.badge})",
                icon = Icons.Rounded.Language,
                expanded = languageExpanded,
                onToggle = {
                    val next = !languageExpanded
                    soundManager?.play(if (next) SoundCue.MENU_OPEN else SoundCue.MENU_CLOSE)
                    languageExpanded = next
                },
                testTag = "section_language_toggle"
            )
            AnimatedVisibility(
                visible = languageExpanded,
                enter = expandVertically(spring(stiffness = Spring.StiffnessMediumLow)) + fadeIn(),
                exit = shrinkVertically(spring(stiffness = Spring.StiffnessMediumLow)) + fadeOut()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(top = 4.dp, bottom = 10.dp)
                ) {
                    AppLanguage.entries.forEach { lang ->
                        val selected = lang == preferences.language
                        Surface(
                            onClick = {
                                soundManager?.play(SoundCue.FAVORITE)
                                onSelectLanguage(lang)
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) {
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                            } else {
                                Color.Transparent
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("drawer_lang_${lang.code}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (selected) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.surfaceContainerHigh
                                        }
                                    ) {
                                        Text(
                                            text = lang.badge,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (selected) {
                                                MaterialTheme.colorScheme.onPrimary
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                                        )
                                    }
                                    Text(
                                        text = tr(lang.labelRes),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                                    )
                                }
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Sign Out
            Surface(
                onClick = {
                    soundManager?.play(SoundCue.MENU_CLOSE)
                    onSignOut()
                },
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.error.copy(alpha = 0.10f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.25f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("drawer_sign_out_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Logout,
                        contentDescription = tr(R.string.sign_out),
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = tr(R.string.sign_out),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
private fun ExpandableAccordionHeader(
    title: String,
    icon: ImageVector,
    expanded: Boolean,
    onToggle: () -> Unit,
    testTag: String
) {
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
        label = "accordion_chevron"
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onToggle)
            .padding(horizontal = 8.dp, vertical = 8.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(17.dp)
            )
            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Icon(
            imageVector = Icons.Rounded.ExpandMore,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .size(20.dp)
                .graphicsLayer { rotationZ = rotation }
        )
    }
}

@Composable
private fun DrawerNavItem(
    label: String,
    icon: ImageVector,
    badgeCount: Int? = null,
    badgeAlert: Boolean = false,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) accent.copy(alpha = 0.14f) else Color.Transparent,
        border = if (selected) BorderStroke(1.dp, accent.copy(alpha = 0.35f)) else null,
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(19.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (badgeCount != null) {
                Surface(
                    shape = CircleShape,
                    color = if (badgeAlert) MaterialTheme.colorScheme.error else accent.copy(alpha = 0.22f)
                ) {
                    Text(
                        text = badgeCount.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (badgeAlert) Color.White else accent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PreferenceToggleRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Surface(
        onClick = { onCheckedChange(!checked) },
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(19.dp)
                )
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange
            )
        }
    }
}

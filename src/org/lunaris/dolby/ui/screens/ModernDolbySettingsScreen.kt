/*
 * Copyright (C) 2024-2025 Lunaris AOSP
 * Copyright (C) 2026 ZeroOne OS
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lunaris.dolby.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Speaker
import androidx.compose.material.icons.rounded.SurroundSound
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import org.lunaris.dolby.DolbyConstants
import org.lunaris.dolby.R
import org.lunaris.dolby.audio.SoundLab
import org.lunaris.dolby.domain.models.DolbyUiState
import org.lunaris.dolby.ui.components.*
import org.lunaris.dolby.ui.theme.SereneTheme
import org.lunaris.dolby.ui.viewmodel.DolbyViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ModernDolbySettingsScreen(
    viewModel: DolbyViewModel,
    navController: NavController
) {
    val uiState by viewModel.uiState.collectAsState()
    var showResetDialog by remember { mutableStateOf(false) }
    var showCreditsDialog by remember { mutableStateOf(false) }
    val currentRoute by navController.currentBackStackEntryFlow.collectAsState(null)

    val layoutDirection = LocalLayoutDirection.current
    val cutoutInsets = WindowInsets.displayCutout.asPaddingValues()
    val serene = SereneTheme.palette

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SereneOrbButton(
                    icon = Icons.Rounded.Info,
                    contentDescription = "Credits",
                    onClick = { showCreditsDialog = true }
                )
                Spacer(modifier = Modifier.width(8.dp))
                SereneOrbButton(
                    icon = Icons.Rounded.RestartAlt,
                    contentDescription = "Reset",
                    onClick = { showResetDialog = true }
                )
            }
        },
        containerColor = serene.canvas,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize()) {
            when (val state = uiState) {
                is DolbyUiState.Loading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                            Text(
                                text = stringResource(R.string.loading),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                is DolbyUiState.Success -> {
                    ModernDolbySettingsContent(
                        state = state,
                        viewModel = viewModel,
                        navController = navController,
                        modifier = Modifier.padding(paddingValues)
                    )
                }
                is DolbyUiState.Error -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Error,
                                contentDescription = null,
                                modifier = Modifier.size(48.dp),
                                tint = MaterialTheme.colorScheme.error
                            )
                            Text(
                                text = state.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(124.dp)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                serene.canvas.copy(alpha = 0.94f)
                            )
                        )
                    )
            )

            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(
                        start = cutoutInsets.calculateStartPadding(layoutDirection),
                        end = cutoutInsets.calculateEndPadding(layoutDirection),
                        bottom = paddingValues.calculateBottomPadding()
                    ),
                contentAlignment = Alignment.Center
            ) {
                FloatingNavToolbar(
                    currentRoute = currentRoute?.destination?.route ?: "settings",
                    onNavigate = { route ->
                        if (currentRoute?.destination?.route != route) {
                            navController.navigate(route) {
                                popUpTo("settings") { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    }
                )
            }
        }
    }

    if (showResetDialog) {
        ModernConfirmDialog(
            title = stringResource(R.string.dolby_reset_all),
            message = stringResource(R.string.dolby_reset_all_message),
            icon = Icons.Rounded.RestartAlt,
            onConfirm = {
                viewModel.resetAllProfiles()
                showResetDialog = false
            },
            onDismiss = { showResetDialog = false }
        )
    }

    if (showCreditsDialog) {
        CreditsDialog(
            onDismiss = { showCreditsDialog = false }
        )
    }
}

@Composable
private fun ModernDolbySettingsContent(
    state: DolbyUiState.Success,
    viewModel: DolbyViewModel,
    navController: NavController,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lab by SoundLab.state.collectAsState()
    val settings = state.settings
    val profileSettings = state.profileSettings
    val profileTuning = settings.enabled && settings.currentProfile != 0

    val ieqEntries = stringArrayResource(R.array.dolby_ieq_entries)
    val ieqValues = stringArrayResource(R.array.dolby_ieq_values)
    val activeIeqLabel = ieqValues.indexOfFirst { it.toIntOrNull() == profileSettings.ieqPreset }
        .let { ieqEntries.getOrNull(it) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 2.dp, bottom = 132.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SereneEditorialHeader(
                title = zeroOneSoundTitle(),
                subtitle = stringResource(R.string.zeroone_sound_subtitle)
            )
        }

        item {
            DolbyHeroCard(
                enabled = settings.enabled,
                profile = settings.currentProfile,
                isOnSpeaker = state.isOnSpeaker,
                labEnabled = lab.enabled,
                onEnabledChange = { viewModel.setDolbyEnabled(it) },
                onOpenAppProfiles = { navController.navigate(Screen.AppProfiles.route) }
            )
        }

        item {
            AnimatedVisibility(
                visible = settings.enabled,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                ModernProfileSelector(
                    currentProfile = settings.currentProfile,
                    onProfileChange = { viewModel.setProfile(it) }
                )
            }
        }

        item {
            AnimatedVisibility(
                visible = settings.enabled,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                val tiles = buildList {
                    if (profileTuning) {
                        if (state.isOnSpeaker) {
                            add(FeatureTileItem(
                                icon = Icons.Rounded.SurroundSound,
                                title = stringResource(R.string.dolby_spk_virtualizer),
                                checked = profileSettings.speakerVirtualizerEnabled,
                                onToggle = { viewModel.setSpeakerVirtualizer(it) }
                            ))
                        } else {
                            add(FeatureTileItem(
                                icon = Icons.Rounded.Headphones,
                                title = stringResource(R.string.dolby_hp_virtualizer),
                                checked = profileSettings.headphoneVirtualizerEnabled,
                                onToggle = { viewModel.setHeadphoneVirtualizer(it) }
                            ))
                        }
                    }
                    if (viewModel.volumeLevelerSupported) {
                        add(FeatureTileItem(
                            icon = Icons.Rounded.BarChart,
                            title = stringResource(R.string.dolby_volume_leveler),
                            checked = settings.volumeLevelerEnabled,
                            onToggle = { viewModel.setVolumeLeveler(it) }
                        ))
                    }
                    if (profileTuning) {
                        add(FeatureTileItem(
                            icon = Icons.Rounded.RecordVoiceOver,
                            title = stringResource(R.string.dolby_dialogue_enhancer),
                            checked = profileSettings.dialogueEnhancerEnabled,
                            onToggle = { viewModel.setDialogueEnhancer(it) }
                        ))
                        add(FeatureTileItem(
                            icon = Icons.Rounded.Speaker,
                            title = stringResource(R.string.dolby_virtual_bass),
                            checked = profileSettings.virtualBassEnabled,
                            onToggle = { viewModel.setVirtualBass(it) }
                        ))
                        add(FeatureTileItem(
                            icon = Icons.Rounded.BlurOn,
                            title = stringResource(R.string.dolby_reverb_suppression),
                            checked = profileSettings.reverbSuppressionEnabled,
                            onToggle = { viewModel.setReverbSuppression(it) }
                        ))
                        add(FeatureTileItem(
                            icon = Icons.Rounded.Equalizer,
                            title = stringResource(R.string.dolby_geq_enable),
                            checked = profileSettings.geqEnabled,
                            onToggle = { viewModel.setGeqEnabled(it) }
                        ))
                    }
                }
                if (tiles.isNotEmpty()) {
                    FeatureTileGrid(
                        title = stringResource(R.string.dolby_quick_features),
                        tiles = tiles
                    )
                }
            }
        }

        item {
            AnimatedVisibility(
                visible = profileTuning,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                ModernSettingsCard(
                    title = stringResource(R.string.dolby_ieq),
                    icon = Icons.Rounded.GraphicEq,
                    trailingBadge = activeIeqLabel
                ) {
                    ModernIeqSelector(
                        currentPreset = profileSettings.ieqPreset,
                        onPresetChange = { viewModel.setIeqPreset(it) }
                    )
                    AnimatedVisibility(visible = profileSettings.ieqPreset != 0) {
                        Column {
                            Spacer(modifier = Modifier.height(14.dp))
                            ModernSettingSlider(
                                title = stringResource(R.string.dolby_ieq_amount),
                                value = profileSettings.ieqAmount,
                                onValueChange = { viewModel.setIeqAmount(it.toInt()) },
                                valueRange = 0f..DolbyConstants.IEQ_AMOUNT_MAX.toFloat(),
                                steps = DolbyConstants.IEQ_AMOUNT_MAX - 1
                            )
                        }
                    }
                }
            }
        }

        item {
            SoundLabEntryCard(
                enabled = lab.enabled,
                onEnabledChange = { enabled -> SoundLab.update(context) { it.copy(enabled = enabled) } },
                onOpen = {
                    navController.navigate(Screen.Lab.route) {
                        popUpTo("settings") { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }

        item {
            AnimatedVisibility(
                visible = settings.enabled,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                AppProfileSettingsCard(
                    onManageClick = { navController.navigate(Screen.AppProfiles.route) }
                )
            }
        }
    }
}

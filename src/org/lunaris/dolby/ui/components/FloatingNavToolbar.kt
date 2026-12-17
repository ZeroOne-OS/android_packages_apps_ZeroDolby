/*
 * Copyright (C) 2024-2025 Lunaris AOSP
 * Copyright (C) 2026 ZeroOne OS
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lunaris.dolby.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import org.lunaris.dolby.R
import org.lunaris.dolby.ui.theme.SereneTheme
import org.lunaris.dolby.utils.*

/**
 * Airy floating frosted capsule dock matching the v3 prototype.
 * Selected item expands smoothly into a calm tonal pill; inactive items remain clean orbs.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun FloatingNavToolbar(
    currentRoute: String,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = rememberHapticFeedback()
    val scope = rememberCoroutineScope()
    val serene = SereneTheme.palette

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = CircleShape,
            color = serene.dockContainer,
            border = BorderStroke(1.dp, serene.dockBorder),
            modifier = Modifier.shadow(
                elevation = if (serene.isDark) 16.dp else 10.dp,
                shape = CircleShape,
                ambientColor = Color.Black.copy(alpha = if (serene.isDark) 0.45f else 0.12f),
                spotColor = Color.Black.copy(alpha = if (serene.isDark) 0.55f else 0.16f)
            )
        ) {
            Row(
                modifier = Modifier.padding(6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                DockItem(
                    icon = Icons.Rounded.Home,
                    label = stringResource(R.string.home),
                    selected = currentRoute == "settings",
                    onClick = {
                        scope.launch {
                            haptic.performHaptic(HapticFeedbackHelper.HapticIntensity.DOUBLE_CLICK)
                        }
                        onNavigate("settings")
                    }
                )
                DockItem(
                    icon = Icons.Rounded.GraphicEq,
                    label = stringResource(R.string.equalizer),
                    selected = currentRoute == "equalizer",
                    onClick = {
                        scope.launch {
                            haptic.performHaptic(HapticFeedbackHelper.HapticIntensity.DOUBLE_CLICK)
                        }
                        onNavigate("equalizer")
                    }
                )
                DockItem(
                    icon = Icons.Rounded.Science,
                    label = stringResource(R.string.lab),
                    selected = currentRoute == "lab",
                    onClick = {
                        scope.launch {
                            haptic.performHaptic(HapticFeedbackHelper.HapticIntensity.DOUBLE_CLICK)
                        }
                        onNavigate("lab")
                    }
                )
                DockItem(
                    icon = Icons.Rounded.Tune,
                    label = stringResource(R.string.advanced),
                    selected = currentRoute == "advanced",
                    onClick = {
                        scope.launch {
                            haptic.performHaptic(HapticFeedbackHelper.HapticIntensity.DOUBLE_CLICK)
                        }
                        onNavigate("advanced")
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun DockItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val serene = SereneTheme.palette
    val pillBg by animateColorAsState(
        targetValue = if (selected) serene.tonalActive else Color.Transparent,
        label = "dock_bg"
    )
    val pillFg by animateColorAsState(
        targetValue = if (selected) colors.primary else colors.onSurfaceVariant,
        label = "dock_fg"
    )

    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = pillBg,
        contentColor = pillFg,
        modifier = modifier
            .height(46.dp)
            .squishable(scaleDown = 0.94f)
    ) {
        Row(
            modifier = Modifier
                .animateContentSize(
                    animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec()
                )
                .padding(horizontal = if (selected) 16.dp else 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                modifier = Modifier.size(20.dp)
            )
            AnimatedVisibility(
                visible = selected,
                enter = expandHorizontally(
                    animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
                    expandFrom = Alignment.Start
                ) + fadeIn(
                    animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec()
                ),
                exit = shrinkHorizontally(
                    animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
                    shrinkTowards = Alignment.Start
                ) + fadeOut(
                    animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec()
                ),
                label = "dock_label_$label"
            ) {
                Text(
                    text = label,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Clip,
                    modifier = Modifier.padding(start = 7.dp)
                )
            }
        }
    }
}

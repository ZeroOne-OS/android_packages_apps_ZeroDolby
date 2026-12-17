/*
 * Copyright (C) 2024-2025 Lunaris AOSP
 * Copyright (C) 2026 ZeroOne OS
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lunaris.dolby.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import org.lunaris.dolby.R
import org.lunaris.dolby.ui.theme.SereneTheme
import org.lunaris.dolby.utils.*

/**
 * Calm shape-shifting Sound profile pill selector matching the approved v3 prototype.
 * Replaces the multi-color gradient carousel with serene monotone Monet pills.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileCarousel(
    currentProfile: Int,
    onProfileChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val profiles = stringArrayResource(R.array.dolby_profile_entries)
    val profileValues = stringArrayResource(R.array.dolby_profile_values)
    val haptic = rememberHapticFeedback()
    val scope = rememberCoroutineScope()
    val colors = MaterialTheme.colorScheme
    val serene = SereneTheme.palette

    val profileIcons = mapOf(
        0 to Icons.Rounded.AutoAwesome,
        1 to Icons.Rounded.Movie,
        2 to Icons.Rounded.MusicNote,
        3 to Icons.Rounded.SportsEsports,
        4 to Icons.Rounded.Work,
        5 to Icons.Rounded.Coffee,
        6 to Icons.Rounded.Favorite
    )

    val activeLabel = profileValues.indexOfFirst { it.toIntOrNull() == currentProfile }
        .let { profiles.getOrNull(it) } ?: ""

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = serene.card),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.dolby_profile_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onSurface
                )
                if (activeLabel.isNotEmpty()) {
                    Surface(
                        shape = CircleShape,
                        color = serene.tonalActive,
                        contentColor = colors.primary
                    ) {
                        Text(
                            text = activeLabel,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                profiles.forEachIndexed { index, label ->
                    val value = profileValues.getOrNull(index)?.toIntOrNull() ?: return@forEachIndexed
                    val selected = value == currentProfile
                    ProfilePill(
                        label = label,
                        icon = profileIcons[value] ?: Icons.Rounded.Tune,
                        selected = selected,
                        onClick = {
                            if (!selected) {
                                scope.launch {
                                    haptic.performHaptic(HapticFeedbackHelper.HapticIntensity.DOUBLE_CLICK)
                                }
                                onProfileChange(value)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfilePill(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val serene = SereneTheme.palette

    val bg by animateColorAsState(
        targetValue = if (selected) colors.primary else serene.well,
        label = "profile_pill_bg"
    )
    val fg by animateColorAsState(
        targetValue = if (selected) colors.onPrimary else colors.onSurfaceVariant,
        label = "profile_pill_fg"
    )
    val corner by animateDpAsState(
        targetValue = if (selected) 24.dp else 14.dp,
        label = "profile_pill_corner"
    )

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(corner),
        color = bg,
        contentColor = fg,
        modifier = Modifier
            .height(42.dp)
            .squishable(scaleDown = 0.94f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = if (selected) Icons.Rounded.Check else icon,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                maxLines = 1
            )
        }
    }
}

/*
 * SPDX-FileCopyrightText: 2026 Fakhri Adi Saputra
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lunaris.dolby.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Speaker
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import org.lunaris.dolby.R
import org.lunaris.dolby.ui.theme.SereneTheme
import org.lunaris.dolby.utils.*
import kotlin.math.PI
import kotlin.math.sin

/** Soft circular orb action button used in the serene top header bar. */
@Composable
fun SereneOrbButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    containerColor: Color = SereneTheme.palette.well
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .size(40.dp)
            .squishable(scaleDown = 0.92f),
        shape = CircleShape,
        color = containerColor
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(19.dp)
            )
        }
    }
}

/** Editorial screen heading matching the serene v3 ZeroOne Sound aesthetic. */
@Composable
fun SereneEditorialHeader(
    title: AnnotatedString,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.padding(horizontal = 4.dp, vertical = 4.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun SereneEditorialHeader(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    SereneEditorialHeader(
        title = AnnotatedString(title),
        subtitle = subtitle,
        modifier = modifier
    )
}

/** 0ne Sound branded display title with primary-tinted leading 0. */
@Composable
fun zeroOneSoundTitle(): AnnotatedString {
    val accent = MaterialTheme.colorScheme.primary
    return buildAnnotatedString {
        withStyle(SpanStyle(color = accent, fontWeight = FontWeight.Bold)) {
            append("0")
        }
        append("ne Sound")
    }
}

/**
 * Three-layer luminous silk acoustic ribbon backdrop.
 * Gently drifts when [active] is true, and settles calmly when disabled.
 */
@Composable
fun SilkWaveBackdrop(
    active: Boolean,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val phase = if (active) {
        val transition = rememberInfiniteTransition(label = "silk_waves")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = (2.0 * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 8500, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "silk_phase"
        ).value
    } else {
        0f
    }

    val waveAlpha by animateFloatAsState(
        targetValue = if (active) 1f else 0.22f,
        animationSpec = tween(400),
        label = "silk_alpha"
    )
    val isDark = SereneTheme.palette.isDark

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val drift1 = sin(phase) * h * 0.045f
        val drift2 = sin(phase + 2.1f) * h * 0.055f
        val drift3 = sin(phase + 4.2f) * h * 0.035f

        val strokeAlpha1 = if (isDark) 0.34f else 0.24f
        val strokeAlpha2 = if (isDark) 0.24f else 0.16f
        val veilColor = if (isDark) accentColor else Color.White
        val veilAlpha = if (isDark) 0.15f else 0.36f

        val strokeBrush1 = Brush.horizontalGradient(
            0f to Color.Transparent,
            0.5f to accentColor.copy(alpha = strokeAlpha1 * waveAlpha),
            1f to Color.Transparent
        )
        val strokeBrush2 = Brush.horizontalGradient(
            0f to Color.Transparent,
            0.5f to accentColor.copy(alpha = strokeAlpha2 * waveAlpha),
            1f to Color.Transparent
        )
        val veilBrush = Brush.horizontalGradient(
            0f to Color.Transparent,
            0.5f to veilColor.copy(alpha = veilAlpha * waveAlpha),
            1f to Color.Transparent
        )

        val p1 = Path().apply {
            moveTo(-w * 0.06f, h * 0.51f + drift1)
            cubicTo(
                w * 0.17f, h * 0.26f - drift1,
                w * 0.36f, h * 0.72f + drift2,
                w * 0.56f, h * 0.47f - drift1 * 0.6f
            )
            cubicTo(
                w * 0.74f, h * 0.25f + drift2,
                w * 0.88f, h * 0.62f - drift1,
                w * 1.06f, h * 0.44f + drift1
            )
        }
        val p2 = Path().apply {
            moveTo(-w * 0.06f, h * 0.56f + drift2)
            cubicTo(
                w * 0.22f, h * 0.75f - drift2,
                w * 0.40f, h * 0.25f + drift1,
                w * 0.63f, h * 0.54f - drift2 * 0.7f
            )
            cubicTo(
                w * 0.79f, h * 0.74f + drift1,
                w * 0.92f, h * 0.37f - drift2,
                w * 1.06f, h * 0.52f + drift2
            )
        }
        val veil = Path().apply {
            moveTo(-w * 0.06f, h * 0.45f + drift3)
            cubicTo(
                w * 0.25f, h * 0.64f - drift3,
                w * 0.46f, h * 0.35f + drift1 * 0.7f,
                w * 0.68f, h * 0.59f - drift3
            )
            cubicTo(
                w * 0.83f, h * 0.73f + drift3,
                w * 0.94f, h * 0.46f - drift1 * 0.5f,
                w * 1.06f, h * 0.55f + drift3
            )
            lineTo(w * 1.06f, h)
            lineTo(-w * 0.06f, h)
            close()
        }

        drawPath(veil, brush = veilBrush)
        drawPath(p2, brush = strokeBrush2, style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round))
        drawPath(p1, brush = strokeBrush1, style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round))
    }
}

/**
 * Custom Music Lab glyph (double beamed rounded note + subtle secondary harmonic beam +
 * 4-point acoustic tuning sparkle) matching the approved v3 HTML prototype 1:1.
 */
@Composable
fun MusicLabEmblem(
    active: Boolean,
    accentColor: Color,
    emblemBg: Color,
    modifier: Modifier = Modifier
) {
    val scale by animateFloatAsState(
        targetValue = if (active) 1f else 0.94f,
        animationSpec = tween(350),
        label = "emblem_scale"
    )
    val alpha by animateFloatAsState(
        targetValue = if (active) 1f else 0.52f,
        animationSpec = tween(350),
        label = "emblem_alpha"
    )

    Box(
        modifier = modifier
            .size(92.dp)
            .scale(scale)
            .alpha(alpha),
        contentAlignment = Alignment.Center
    ) {
        if (active) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            0f to accentColor.copy(alpha = 0.24f),
                            0.65f to accentColor.copy(alpha = 0.07f),
                            1f to Color.Transparent
                        )
                    )
            )
        }
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(emblemBg),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(30.dp)) {
                val sx = size.width / 28f
                val sy = size.height / 28f

                // Main beamed stems & top beam
                val mainNote = Path().apply {
                    moveTo(11.35f * sx, 19.3f * sy)
                    lineTo(11.35f * sx, 8.0f * sy)
                    lineTo(21.75f * sx, 6.0f * sy)
                    lineTo(21.75f * sx, 17.3f * sy)
                }
                drawPath(
                    path = mainNote,
                    color = accentColor,
                    style = Stroke(
                        width = 2.15f * sx,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )

                // Secondary harmonic beam
                drawLine(
                    color = accentColor.copy(alpha = 0.52f),
                    start = Offset(11.35f * sx, 11.5f * sy),
                    end = Offset(21.75f * sx, 9.5f * sy),
                    strokeWidth = 1.85f * sx,
                    cap = StrokeCap.Round
                )

                // Rounded noteheads
                drawCircle(
                    color = accentColor,
                    radius = 2.75f * sx,
                    center = Offset(8.8f * sx, 19.5f * sy)
                )
                drawCircle(
                    color = accentColor,
                    radius = 2.75f * sx,
                    center = Offset(19.2f * sx, 17.5f * sy)
                )

                // 4-point acoustic tuning sparkle
                val sparkle = Path().apply {
                    moveTo(6.4f * sx, 5.5f * sy)
                    lineTo(7.1f * sx, 7.4f * sy)
                    lineTo(9.0f * sx, 8.1f * sy)
                    lineTo(7.1f * sx, 8.8f * sy)
                    lineTo(6.4f * sx, 10.7f * sy)
                    lineTo(5.7f * sx, 8.8f * sy)
                    lineTo(3.8f * sx, 8.1f * sy)
                    lineTo(5.7f * sx, 7.4f * sy)
                    close()
                }
                drawPath(path = sparkle, color = accentColor.copy(alpha = 0.75f))
            }
        }
    }
}

/** Serene silk-wave hero card matching the approved v3 prototype 1:1. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun DolbyHeroCard(
    enabled: Boolean,
    profile: Int,
    isOnSpeaker: Boolean,
    labEnabled: Boolean,
    onEnabledChange: (Boolean) -> Unit,
    onOpenAppProfiles: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val haptic = rememberHapticFeedback()
    val scope = rememberCoroutineScope()
    val colors = MaterialTheme.colorScheme
    val serene = SereneTheme.palette

    val start by animateColorAsState(
        if (enabled) serene.heroStart else serene.heroOffStart,
        label = "hero_start"
    )
    val end by animateColorAsState(
        if (enabled) serene.heroEnd else serene.heroOffEnd,
        label = "hero_end"
    )
    val contentColor = if (enabled) serene.heroOnContent else colors.onSurfaceVariant
    val emblemTint = if (enabled) colors.primary else colors.onSurfaceVariant

    val profileNames = stringArrayResource(R.array.dolby_profile_entries)
    val profileValues = stringArrayResource(R.array.dolby_profile_values)
    val profileName = profileValues.indexOfFirst { it.toIntOrNull() == profile }
        .let { profileNames.getOrNull(it) } ?: ""

    val statusText = if (!enabled) {
        stringResource(R.string.dolby_turned_off)
    } else if (labEnabled && profileName.isNotEmpty()) {
        "$profileName · ${stringResource(R.string.dolby_lab_active_suffix)}"
    } else if (profileName.isNotEmpty()) {
        profileName
    } else {
        stringResource(R.string.dolby_on)
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(32.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(start, end)))
        ) {
            SilkWaveBackdrop(
                active = enabled,
                accentColor = colors.primary,
                modifier = Modifier.matchParentSize()
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = serene.heroPillBg,
                        contentColor = contentColor
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isOnSpeaker) Icons.Rounded.Speaker else Icons.Rounded.Headphones,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(
                                    if (isOnSpeaker) R.string.dolby_status_speaker
                                    else R.string.dolby_status_headphones
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1
                            )
                        }
                    }

                    Surface(
                        onClick = {
                            scope.launch {
                                haptic.performHaptic(HapticFeedbackHelper.HapticIntensity.CLICK)
                            }
                            onOpenAppProfiles()
                        },
                        shape = CircleShape,
                        color = serene.heroPillBg,
                        contentColor = contentColor,
                        modifier = Modifier
                            .size(36.dp)
                            .squishable(scaleDown = 0.92f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Apps,
                                contentDescription = stringResource(R.string.app_profiles_title),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    MusicLabEmblem(
                        active = enabled,
                        accentColor = emblemTint,
                        emblemBg = serene.heroEmblemBg
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.dolby_title),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = contentColor
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.bodySmall,
                            color = contentColor.copy(alpha = 0.74f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Switch(
                        checked = enabled,
                        onCheckedChange = {
                            scope.launch {
                                haptic.performHaptic(HapticFeedbackHelper.HapticIntensity.HEAVY_CLICK)
                            }
                            onEnabledChange(it)
                        },
                        thumbContent = {
                            Icon(
                                imageVector = if (enabled) Icons.Rounded.Check else Icons.Rounded.Close,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    )
                }
            }
        }
    }
}

data class FeatureTileItem(
    val icon: ImageVector,
    val title: String,
    val checked: Boolean,
    val onToggle: (Boolean) -> Unit
)

/** Calm 2-column monotone tonal toggle tile grid matching the v3 prototype. */
@Composable
fun FeatureTileGrid(
    title: String,
    tiles: List<FeatureTileItem>,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 6.dp, bottom = 10.dp)
        )
        tiles.chunked(2).forEachIndexed { idx, row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                row.forEach { tile ->
                    FeatureTile(tile, modifier = Modifier.weight(1f))
                }
                if (row.size == 1) Spacer(modifier = Modifier.weight(1f))
            }
            if (idx < tiles.chunked(2).lastIndex) {
                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun FeatureTile(tile: FeatureTileItem, modifier: Modifier = Modifier) {
    val haptic = rememberHapticFeedback()
    val scope = rememberCoroutineScope()
    val colors = MaterialTheme.colorScheme
    val serene = SereneTheme.palette

    val container by animateColorAsState(
        if (tile.checked) serene.tonalActive else serene.card,
        label = "tile_container"
    )
    val iconContainer by animateColorAsState(
        if (tile.checked) colors.primary else serene.well,
        label = "tile_icon"
    )
    val iconColor by animateColorAsState(
        if (tile.checked) colors.onPrimary else colors.onSurfaceVariant,
        label = "tile_icon_tint"
    )

    Surface(
        onClick = {
            scope.launch { haptic.performHaptic(HapticFeedbackHelper.HapticIntensity.CLICK) }
            tile.onToggle(!tile.checked)
        },
        modifier = modifier
            .squishable(scaleDown = 0.95f)
            .height(108.dp),
        shape = RoundedCornerShape(24.dp),
        color = container,
        contentColor = colors.onSurface
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(iconContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = tile.icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column {
                Text(
                    text = tile.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = stringResource(if (tile.checked) R.string.dolby_tile_on else R.string.dolby_tile_off),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (tile.checked) colors.primary else colors.onSurfaceVariant
                )
            }
        }
    }
}

/** Calm entry card to Sound Lab from the home screen, strictly monotone Monet. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SoundLabEntryCard(
    enabled: Boolean,
    onEnabledChange: (Boolean) -> Unit,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = rememberHapticFeedback()
    val scope = rememberCoroutineScope()
    val colors = MaterialTheme.colorScheme
    val serene = SereneTheme.palette
    val container by animateColorAsState(
        if (enabled) serene.tonalActive else serene.card,
        label = "lab_entry_bg"
    )

    Card(
        onClick = onOpen,
        modifier = modifier
            .fillMaxWidth()
            .squishable(scaleDown = 0.98f),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = container),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(if (enabled) colors.primary else serene.well),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Science,
                    contentDescription = null,
                    tint = if (enabled) colors.onPrimary else colors.onSurfaceVariant,
                    modifier = Modifier.size(21.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.lab_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = stringResource(R.string.lab_summary),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Switch(
                checked = enabled,
                onCheckedChange = {
                    scope.launch {
                        haptic.performHaptic(HapticFeedbackHelper.HapticIntensity.DOUBLE_CLICK)
                    }
                    onEnabledChange(it)
                },
                thumbContent = {
                    Icon(
                        imageVector = if (enabled) Icons.Rounded.Check else Icons.Rounded.Close,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            )
        }
    }
}

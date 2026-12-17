/*
 * Copyright (C) 2024-2025 Lunaris AOSP
 * Copyright (C) 2026 ZeroOne OS
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lunaris.dolby.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.lunaris.dolby.domain.models.BandGain
import org.lunaris.dolby.ui.theme.SereneTheme

/**
 * Serene draggable frequency response curve matching the approved v3 prototype:
 * calm borderless well, subtle zero-dB hairline, luminous Monet curve + vertical glow fill,
 * and floating dB pill while dragging.
 */
@Composable
fun InteractiveFrequencyResponseCurve(
    bandGains: List<BandGain>,
    onBandGainChange: (index: Int, newGain: Int) -> Unit,
    modifier: Modifier = Modifier,
    isActive: Boolean = false,
    isEditable: Boolean = true
) {
    val colors = MaterialTheme.colorScheme
    val serene = SereneTheme.palette
    val primaryColor = colors.primary
    val onSurfaceVariant = colors.onSurfaceVariant

    var draggedIndex by remember { mutableStateOf<Int?>(null) }
    var controlPoints by remember { mutableStateOf(bandGains.map { it.gain }) }

    LaunchedEffect(bandGains) {
        if (draggedIndex == null) {
            controlPoints = bandGains.map { it.gain }
        }
    }

    Box(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(22.dp))
                .background(serene.well)
                .pointerInput(isEditable, bandGains.size) {
                    if (isEditable && bandGains.size > 1) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                val width = size.width.toFloat()
                                val height = size.height.toFloat()
                                val padX = 18.dp.toPx()
                                val usableW = (width - padX * 2f).coerceAtLeast(1f)
                                val stepX = usableW / (bandGains.size - 1).toFloat()

                                var closestIndex = -1
                                var closestDistance = Float.MAX_VALUE

                                bandGains.forEachIndexed { index, _ ->
                                    val x = padX + index * stepX
                                    val normalizedGain = (controlPoints.getOrElse(index) { 0 } / 150f).coerceIn(-1f, 1f)
                                    val y = height / 2f - (normalizedGain * height / 2f * 0.78f)
                                    val distance = kotlin.math.hypot(offset.x - x, offset.y - y)
                                    if (distance < closestDistance && distance < 120f) {
                                        closestDistance = distance
                                        closestIndex = index
                                    }
                                }
                                if (closestIndex != -1) {
                                    draggedIndex = closestIndex
                                }
                            },
                            onDrag = { change, _ ->
                                draggedIndex?.let { index ->
                                    val height = size.height.toFloat()
                                    val centerY = height / 2f
                                    val normalizedGain = ((centerY - change.position.y) / (centerY * 0.78f)).coerceIn(-1f, 1f)
                                    val newGain = (normalizedGain * 150).toInt().coerceIn(-150, 150)

                                    if (controlPoints.getOrNull(index) != newGain) {
                                        controlPoints = controlPoints.toMutableList().apply {
                                            this[index] = newGain
                                        }
                                    }
                                    change.consume()
                                }
                            },
                            onDragEnd = {
                                draggedIndex?.let { index ->
                                    controlPoints.getOrNull(index)?.let { gain ->
                                        onBandGainChange(index, gain)
                                    }
                                }
                                draggedIndex = null
                            },
                            onDragCancel = {
                                draggedIndex = null
                            }
                        )
                    }
                }
        ) {
            val width = size.width
            val height = size.height
            val centerY = height / 2f
            val padX = 18.dp.toPx()
            val usableW = (width - padX * 2f).coerceAtLeast(1f)

            // Calm subtle horizontal reference lines
            drawLine(
                color = onSurfaceVariant.copy(alpha = 0.22f),
                start = Offset(0f, centerY),
                end = Offset(width, centerY),
                strokeWidth = 1.2.dp.toPx()
            )
            for (frac in listOf(0.22f, 0.78f)) {
                drawLine(
                    color = onSurfaceVariant.copy(alpha = 0.08f),
                    start = Offset(0f, height * frac),
                    end = Offset(width, height * frac),
                    strokeWidth = 1f
                )
            }

            if (bandGains.size > 1 && controlPoints.size == bandGains.size) {
                val stepX = usableW / (bandGains.size - 1).toFloat()
                val path = Path()

                controlPoints.forEachIndexed { index, gain ->
                    val x = padX + index * stepX
                    val normalizedGain = (gain / 150f).coerceIn(-1f, 1f)
                    val y = centerY - (normalizedGain * centerY * 0.78f)

                    if (index == 0) {
                        path.moveTo(x, y)
                    } else {
                        val prevX = padX + (index - 1) * stepX
                        val prevNorm = (controlPoints[index - 1] / 150f).coerceIn(-1f, 1f)
                        val prevY = centerY - (prevNorm * centerY * 0.78f)
                        path.cubicTo(
                            prevX + stepX * 0.42f, prevY,
                            x - stepX * 0.42f, y,
                            x, y
                        )
                    }
                }

                val fillPath = Path().apply {
                    addPath(path)
                    lineTo(padX + usableW, height)
                    lineTo(padX, height)
                    close()
                }
                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            primaryColor.copy(alpha = if (isActive) 0.28f else 0.18f),
                            primaryColor.copy(alpha = 0.0f)
                        )
                    )
                )

                drawPath(
                    path = path,
                    color = primaryColor.copy(alpha = if (isActive) 1f else 0.8f),
                    style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
                )

                controlPoints.forEachIndexed { index, gain ->
                    val x = padX + index * stepX
                    val normalizedGain = (gain / 150f).coerceIn(-1f, 1f)
                    val y = centerY - (normalizedGain * centerY * 0.78f)
                    val isDragging = draggedIndex == index

                    if (isDragging) {
                        drawCircle(
                            color = primaryColor.copy(alpha = 0.26f),
                            radius = 16.dp.toPx(),
                            center = Offset(x, y)
                        )
                    }

                    val nodeR = if (isDragging) 6.5.dp.toPx() else 4.5.dp.toPx()
                    drawCircle(
                        color = primaryColor,
                        radius = nodeR,
                        center = Offset(x, y)
                    )
                    drawCircle(
                        color = serene.well,
                        radius = nodeR * 0.44f,
                        center = Offset(x, y)
                    )
                }
            }
        }

        // Frequency axis labels
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(bottom = 8.dp, start = 14.dp, end = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val step = if (bandGains.size > 10) 2 else 1
            bandGains.forEachIndexed { idx, bandGain ->
                if (idx % step == 0 || idx == bandGains.lastIndex) {
                    Text(
                        text = if (bandGain.frequency >= 1000) "${bandGain.frequency / 1000}k" else "${bandGain.frequency}",
                        style = MaterialTheme.typography.labelSmall,
                        color = onSurfaceVariant.copy(alpha = 0.72f),
                        fontSize = 10.sp
                    )
                }
            }
        }

        // dB scale ticks
        Column(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 8.dp, top = 8.dp, bottom = 22.dp)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text("+15", fontSize = 9.sp, color = onSurfaceVariant.copy(alpha = 0.55f))
            Text("0", fontSize = 9.sp, color = onSurfaceVariant.copy(alpha = 0.55f))
            Text("-15", fontSize = 9.sp, color = onSurfaceVariant.copy(alpha = 0.55f))
        }

        draggedIndex?.let { index ->
            val gainDb = (controlPoints.getOrElse(index) { 0 }) / 10f
            Surface(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 10.dp),
                shape = CircleShape,
                color = primaryColor,
                shadowElevation = 4.dp
            ) {
                Text(
                    text = "${if (gainDb >= 0) "+" else ""}%.1f dB".format(gainDb),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onPrimary,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                )
            }
        }
    }
}

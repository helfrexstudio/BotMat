package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AccessoryStyle
import com.example.model.AvatarGender
import com.example.model.EyeStyle
import com.example.model.HairStyle

@Composable
internal fun HairStylePreviewButton(
    style: HairStyle,
    hairColor: Color,
    skinColor: Color,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .width(74.dp)
            .clip(RoundedCornerShape(14.dp))
            .border(
                width = if (selected) 2.5.dp else 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
            .testTag("hair_style_${style.id}"),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Canvas(modifier = Modifier.size(44.dp)) {
                val w = size.width; val h = size.height; val cx = w * 0.5f
                drawHairBackLayer(style, hairColor, w, h, cx, isThumbnail = true)
                drawRoundRect(
                    brush = Brush.radialGradient(
                        listOf(liftColor(skinColor, 0.16f), skinColor, shadeColor(skinColor, 0.84f)),
                        Offset(cx - w * 0.06f, h * 0.42f),
                        w * 0.38f
                    ),
                    topLeft = Offset(cx - w * 0.25f, h * 0.22f),
                    size = Size(w * 0.50f, h * 0.56f),
                    cornerRadius = CornerRadius(w * 0.25f, w * 0.25f)
                )
                drawHairFrontLayer(style, hairColor, w, h, isThumbnail = true)
                drawCircle(Color(0xFF1F1F22), w * 0.036f, Offset(w * 0.39f, h * 0.53f))
                drawCircle(Color(0xFF1F1F22), w * 0.036f, Offset(w * 0.61f, h * 0.53f))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
internal fun EyeStylePreviewButton(
    style: EyeStyle,
    eyeColor: Color,
    skinColor: Color,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .width(74.dp)
            .clip(RoundedCornerShape(14.dp))
            .border(
                width = if (selected) 2.5.dp else 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Canvas(modifier = Modifier.size(width = 48.dp, height = 28.dp).clip(RoundedCornerShape(8.dp)).background(skinColor)) {
                val w = size.width; val h = size.height
                val ey = h * 0.58f; val lx = w * 0.30f; val rx = w * 0.70f
                val browTilt = if (style == EyeStyle.DETERMINED) h * 0.14f else 0f
                drawLine(Color(0xFF332924), Offset(lx - w * 0.12f, ey - h * 0.30f - browTilt), Offset(lx + w * 0.11f, ey - h * 0.30f + browTilt), h * 0.08f, StrokeCap.Round)
                drawLine(Color(0xFF332924), Offset(rx - w * 0.11f, ey - h * 0.30f + browTilt), Offset(rx + w * 0.12f, ey - h * 0.30f - browTilt), h * 0.08f, StrokeCap.Round)
                listOf(lx, rx).forEachIndexed { idx, ex ->
                    when (style) {
                        EyeStyle.HAPPY -> drawArc(Color(0xFF222222), 190f, 160f, false, Offset(ex - w * 0.11f, ey - h * 0.10f), Size(w * 0.22f, h * 0.24f), style = Stroke(h * 0.09f, cap = StrokeCap.Round))
                        EyeStyle.OPEN_SMILE -> {
                            drawArc(Color(0xFF171514), 190f, 160f, false, Offset(ex - w * 0.11f, ey - h * 0.10f), Size(w * 0.22f, h * 0.22f), style = Stroke(h * 0.09f, cap = StrokeCap.Round))
                            drawCircle(Color.White.copy(alpha = 0.85f), h * 0.045f, Offset(ex - w * 0.05f, ey - h * 0.03f))
                        }
                        EyeStyle.SLEEPY -> {
                            drawOval(Color.White, Offset(ex - w * 0.11f, ey - h * 0.04f), Size(w * 0.22f, h * 0.18f))
                            drawCircle(eyeColor, h * 0.09f, Offset(ex, ey + h * 0.05f))
                            drawOval(shadeColor(skinColor, 0.84f), Offset(ex - w * 0.12f, ey - h * 0.16f), Size(w * 0.24f, h * 0.17f))
                            drawArc(Color(0xFF1A1716), 190f, 160f, false, Offset(ex - w * 0.11f, ey - h * 0.08f), Size(w * 0.22f, h * 0.16f), style = Stroke(h * 0.075f, cap = StrokeCap.Round))
                        }
                        EyeStyle.WINK -> {
                            if (idx == 0) {
                                drawArc(Color(0xFF1F1D1C), 190f, 160f, false, Offset(ex - w * 0.11f, ey - h * 0.09f), Size(w * 0.22f, h * 0.22f), style = Stroke(h * 0.085f, cap = StrokeCap.Round))
                            } else {
                                drawOval(Color.White, Offset(ex - w * 0.11f, ey - h * 0.13f), Size(w * 0.22f, h * 0.26f))
                                drawCircle(Brush.radialGradient(listOf(liftColor(eyeColor, 0.25f), eyeColor, shadeColor(eyeColor, 0.6f)), Offset(ex, ey), h * 0.13f), h * 0.12f, Offset(ex, ey))
                                drawCircle(Color(0xFF111111), h * 0.06f, Offset(ex, ey))
                                drawCircle(Color.White, h * 0.028f, Offset(ex - h * 0.035f, ey - h * 0.035f))
                            }
                        }
                        EyeStyle.CAT -> {
                            val dir = if (idx == 0) -1f else 1f
                            drawOval(Color.White, Offset(ex - w * 0.12f, ey - h * 0.11f), Size(w * 0.24f, h * 0.22f))
                            drawCircle(eyeColor, h * 0.11f, Offset(ex, ey))
                            drawOval(Color(0xFF111111), Offset(ex - h * 0.035f, ey - h * 0.085f), Size(h * 0.07f, h * 0.17f))
                            drawLine(Color(0xFF141212), Offset(ex + dir * w * 0.10f, ey - h * 0.04f), Offset(ex + dir * w * 0.16f, ey - h * 0.16f), h * 0.065f, StrokeCap.Round)
                        }
                        EyeStyle.HOODED -> {
                            drawOval(Color.White, Offset(ex - w * 0.11f, ey - h * 0.10f), Size(w * 0.22f, h * 0.21f))
                            drawCircle(eyeColor, h * 0.10f, Offset(ex, ey))
                            drawCircle(Color(0xFF111111), h * 0.05f, Offset(ex, ey))
                            drawArc(shadeColor(skinColor, 0.65f), 196f, 148f, false, Offset(ex - w * 0.12f, ey - h * 0.19f), Size(w * 0.24f, h * 0.18f), style = Stroke(h * 0.08f, cap = StrokeCap.Round))
                        }
                        EyeStyle.SPARKLE -> {
                            drawOval(Color.White, Offset(ex - w * 0.12f, ey - h * 0.16f), Size(w * 0.24f, h * 0.32f))
                            drawCircle(Brush.radialGradient(listOf(liftColor(eyeColor, 0.38f), eyeColor, shadeColor(eyeColor, 0.58f)), Offset(ex, ey), h * 0.15f), h * 0.145f, Offset(ex, ey))
                            drawCircle(Color(0xFF111111), h * 0.065f, Offset(ex, ey))
                            drawCircle(Color.White, h * 0.040f, Offset(ex - h * 0.042f, ey - h * 0.040f))
                            drawCircle(Color.White.copy(alpha = 0.85f), h * 0.024f, Offset(ex + h * 0.046f, ey + h * 0.036f))
                        }
                        EyeStyle.SERIOUS -> {
                            drawOval(Color.White, Offset(ex - w * 0.11f, ey - h * 0.10f), Size(w * 0.22f, h * 0.20f))
                            drawCircle(eyeColor, h * 0.11f, Offset(ex, ey))
                            drawLine(Color(0xFF1F1F1F), Offset(ex - w * 0.12f, ey - h * 0.08f), Offset(ex + w * 0.12f, ey - h * 0.08f), h * 0.07f, StrokeCap.Round)
                        }
                        else -> {
                            val eh = if (style == EyeStyle.WIDE) h * 0.34f else h * 0.26f
                            drawOval(Color.White, Offset(ex - w * 0.11f, ey - eh / 2f), Size(w * 0.22f, eh))
                            drawCircle(Brush.radialGradient(listOf(liftColor(eyeColor, 0.25f), eyeColor, shadeColor(eyeColor, 0.6f)), Offset(ex, ey), h * 0.13f), h * 0.12f, Offset(ex, ey))
                            drawCircle(Color(0xFF111111), h * 0.06f, Offset(ex, ey))
                            drawCircle(Color.White, h * 0.028f, Offset(ex - h * 0.035f, ey - h * 0.035f))
                        }
                    }
                }
            }
            Text(label, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
internal fun AccessoryPreviewButton(
    accessory: AccessoryStyle,
    gender: AvatarGender,
    skinColor: Color,
    hairColor: Color,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val thumbHair = HairStyle.defaultFor(gender)
    Surface(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .width(74.dp)
            .clip(RoundedCornerShape(14.dp))
            .border(
                width = if (selected) 2.5.dp else 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
            .testTag("accessory_${accessory.id}"),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Canvas(modifier = Modifier.size(42.dp)) {
                val w = size.width; val h = size.height; val cx = w * 0.5f
                if (gender == AvatarGender.FEMALE) {
                    drawHairBackLayer(thumbHair, hairColor, w, h, cx, isThumbnail = true)
                }
                drawRoundRect(
                    brush = Brush.radialGradient(
                        listOf(liftColor(skinColor, 0.16f), skinColor, shadeColor(skinColor, 0.84f)),
                        Offset(cx - w * 0.05f, h * 0.43f),
                        w * 0.36f
                    ),
                    topLeft = Offset(cx - w * 0.25f, h * 0.24f),
                    size = Size(w * 0.50f, h * 0.54f),
                    cornerRadius = CornerRadius(w * 0.25f, w * 0.25f)
                )
                drawArc(hairColor, 180f, 180f, true, Offset(w * 0.21f, h * 0.16f), Size(w * 0.58f, h * 0.34f))
                drawAccessoryLayer(accessory, hairColor, w, h, cx, w * 0.36f, w * 0.64f, h * 0.52f, isThumbnail = true)
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
internal fun ColorSwatchRow(swatches: List<Long>, selectedHex: Long, onSelect: (Long) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        swatches.forEach { hex ->
            val selected = hex == selectedHex
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color(hex))
                    .border(if (selected) 3.dp else 1.dp, if (selected) MaterialTheme.colorScheme.primary else Color.Black.copy(alpha = 0.25f), CircleShape)
                    .clickable { onSelect(hex) },
                contentAlignment = Alignment.Center
            ) {
                if (selected) Icon(Icons.Filled.Check, null, tint = if (hex > 0xFFBBBBBB) Color.Black else Color.White, modifier = Modifier.size(16.dp))
            }
        }
    }
}

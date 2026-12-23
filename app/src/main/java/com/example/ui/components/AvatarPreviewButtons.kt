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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AccessoryStyle
import com.example.model.AvatarGender
import com.example.model.EyeStyle
import com.example.model.HairStyle

/**
 * Shared hair drawing helpers so live-tinted preview thumbnails and the full portrait
 * stay 100% visually synchronized.
 */
internal fun DrawScope.drawHairBackLayer(
    style: HairStyle,
    hair: Color,
    w: Float,
    h: Float,
    cx: Float,
    isThumbnail: Boolean
) {
    val s = if (isThumbnail) 1.0f else 1.0f
    when (style) {
        HairStyle.AFRO -> {
            drawCircle(hair, radius = if (isThumbnail) w * 0.36f else w * 0.30f, center = Offset(cx, if (isThumbnail) h * 0.36f else h * 0.27f))
        }
        HairStyle.LONG -> {
            if (isThumbnail) {
                drawRoundRect(hair, Offset(w * 0.14f, h * 0.22f), Size(w * 0.72f, h * 0.70f), CornerRadius(w * 0.22f, w * 0.22f))
            } else {
                drawRoundRect(hair, Offset(w * 0.21f, h * 0.23f), Size(w * 0.58f, h * 0.58f), CornerRadius(w * 0.19f, w * 0.19f))
            }
        }
        HairStyle.WAVES -> {
            val left = if (isThumbnail) w * 0.12f else w * 0.19f
            val right = if (isThumbnail) w * 0.88f else w * 0.81f
            val top = if (isThumbnail) h * 0.24f else h * 0.25f
            val waveR = if (isThumbnail) w * 0.13f else w * 0.105f
            drawRoundRect(hair, Offset(left + waveR * 0.35f, top), Size((right - left) - waveR * 0.7f, if (isThumbnail) h * 0.64f else h * 0.52f), CornerRadius(w * 0.14f, w * 0.14f))
            val ys = if (isThumbnail) listOf(0.36f, 0.54f, 0.72f) else listOf(0.33f, 0.47f, 0.62f, 0.74f)
            ys.forEachIndexed { idx, yf ->
                val sway = if (idx % 2 == 0) -w * 0.02f else w * 0.025f
                drawCircle(hair, waveR, Offset(left + waveR * 0.7f + sway, h * yf))
                drawCircle(hair, waveR, Offset(right - waveR * 0.7f - sway, h * yf))
            }
        }
        HairStyle.CURLY_LONG -> {
            val r = if (isThumbnail) w * 0.12f else w * 0.098f
            val xs = if (isThumbnail) listOf(0.18f, 0.20f, 0.22f, 0.82f, 0.80f, 0.78f) else listOf(0.22f, 0.20f, 0.22f, 0.24f, 0.78f, 0.80f, 0.78f, 0.76f)
            val ys = if (isThumbnail) listOf(0.34f, 0.52f, 0.70f, 0.34f, 0.52f, 0.70f) else listOf(0.30f, 0.44f, 0.58f, 0.71f, 0.30f, 0.44f, 0.58f, 0.71f)
            xs.zip(ys).forEach { (xf, yf) -> drawCircle(hair, r, Offset(w * xf, h * yf)) }
        }
        HairStyle.BRAIDS -> {
            val bxL = if (isThumbnail) w * 0.20f else w * 0.25f
            val bxR = if (isThumbnail) w * 0.80f else w * 0.75f
            val br = if (isThumbnail) w * 0.085f else w * 0.066f
            val segYs = if (isThumbnail) listOf(0.38f, 0.52f, 0.66f, 0.79f) else listOf(0.38f, 0.48f, 0.58f, 0.68f, 0.77f)
            segYs.forEach { yf ->
                drawCircle(hair, br, Offset(bxL, h * yf))
                drawCircle(hair, br, Offset(bxR, h * yf))
            }
            val tieY = if (isThumbnail) h * 0.75f else h * 0.74f
            val tieColor = Color(0xFFEC4899)
            drawRoundRect(tieColor, Offset(bxL - br * 0.9f, tieY), Size(br * 1.8f, br * 0.55f), CornerRadius(br * 0.3f, br * 0.3f))
            drawRoundRect(tieColor, Offset(bxR - br * 0.9f, tieY), Size(br * 1.8f, br * 0.55f), CornerRadius(br * 0.3f, br * 0.3f))
        }
        HairStyle.PONYTAIL -> {
            if (isThumbnail) {
                drawOval(hair, Offset(w * 0.66f, h * 0.22f), Size(w * 0.24f, h * 0.46f))
            } else {
                drawOval(hair, Offset(w * 0.66f, h * 0.24f), Size(w * 0.21f, h * 0.37f))
                drawCircle(Color(0xFFEF4444), w * 0.032f, Offset(w * 0.70f, h * 0.28f))
            }
        }
        HairStyle.BUN -> {
            drawCircle(hair, radius = if (isThumbnail) w * 0.16f else w * 0.128f, center = Offset(cx, if (isThumbnail) h * 0.13f else h * 0.115f))
        }
        HairStyle.SPACE_BUNS -> {
            val r = if (isThumbnail) w * 0.135f else w * 0.105f
            val y = if (isThumbnail) h * 0.18f else h * 0.16f
            drawCircle(hair, r, Offset(if (isThumbnail) w * 0.25f else w * 0.30f, y))
            drawCircle(hair, r, Offset(if (isThumbnail) w * 0.75f else w * 0.70f, y))
        }
        HairStyle.BANGS -> {
            if (isThumbnail) {
                drawRoundRect(hair, Offset(w * 0.16f, h * 0.22f), Size(w * 0.68f, h * 0.56f), CornerRadius(w * 0.18f, w * 0.18f))
            } else {
                drawRoundRect(hair, Offset(w * 0.22f, h * 0.23f), Size(w * 0.56f, h * 0.46f), CornerRadius(w * 0.17f, w * 0.17f))
            }
        }
        else -> { val _unused = s }
    }
}

internal fun DrawScope.drawHairFrontLayer(
    style: HairStyle,
    hair: Color,
    w: Float,
    h: Float,
    isThumbnail: Boolean
) {
    val l = if (isThumbnail) 0.19f else 0.24f
    val span = if (isThumbnail) 0.62f else 0.52f
    val top = if (isThumbnail) 0.13f else 0.12f
    val arcH = if (isThumbnail) 0.38f else 0.30f
    when (style) {
        HairStyle.SHORT -> {
            drawArc(hair, 180f, 180f, true, Offset(w * l, h * top), Size(w * span, h * arcH))
        }
        HairStyle.CURLY -> {
            val r = if (isThumbnail) w * 0.115f else w * 0.095f
            val pts = if (isThumbnail) {
                listOf(Offset(0.25f, 0.28f), Offset(0.36f, 0.19f), Offset(0.50f, 0.15f), Offset(0.64f, 0.19f), Offset(0.75f, 0.28f), Offset(0.22f, 0.37f), Offset(0.78f, 0.37f))
            } else {
                listOf(Offset(0.30f, 0.24f), Offset(0.38f, 0.17f), Offset(0.50f, 0.14f), Offset(0.62f, 0.17f), Offset(0.70f, 0.24f), Offset(0.27f, 0.31f), Offset(0.73f, 0.31f))
            }
            pts.forEach { drawCircle(hair, r, Offset(w * it.x, h * it.y)) }
        }
        HairStyle.SPIKY -> {
            drawPath(Path().apply {
                moveTo(w * (l + 0.02f), h * 0.31f)
                lineTo(w * (l + 0.07f), h * 0.12f)
                lineTo(w * (l + span * 0.31f), h * 0.21f)
                lineTo(w * 0.50f, h * 0.08f)
                lineTo(w * (l + span * 0.69f), h * 0.21f)
                lineTo(w * (l + span - 0.07f), h * 0.11f)
                lineTo(w * (l + span - 0.02f), h * 0.31f)
                close()
            }, hair)
        }
        HairStyle.SIDE_PART -> {
            drawArc(hair, 175f, 190f, true, Offset(w * (l - 0.01f), h * top), Size(w * (span + 0.02f), h * arcH))
            drawPath(Path().apply {
                moveTo(w * (l + 0.03f), h * 0.26f)
                quadraticTo(w * 0.50f, h * 0.35f, w * (l + span - 0.02f), h * 0.23f)
                lineTo(w * (l + span - 0.06f), h * 0.18f)
                close()
            }, hair)
        }
        HairStyle.BUZZ -> {
            drawArc(hair.copy(alpha = 0.72f), 185f, 170f, true, Offset(w * (l + 0.03f), h * (top + 0.05f)), Size(w * (span - 0.06f), h * (arcH - 0.06f)))
        }
        HairStyle.POMPADOUR -> {
            drawArc(hair, 180f, 180f, true, Offset(w * (l + 0.01f), h * (top + 0.02f)), Size(w * (span - 0.02f), h * (arcH - 0.04f)))
            drawPath(Path().apply {
                moveTo(w * (l + 0.03f), h * 0.27f)
                cubicTo(w * 0.28f, h * 0.05f, w * 0.64f, h * 0.03f, w * (l + span - 0.03f), h * 0.21f)
                quadraticTo(w * 0.52f, h * 0.28f, w * (l + 0.03f), h * 0.27f)
                close()
            }, hair)
        }
        HairStyle.FADE -> {
            // Soft faded sides + crisp flat-textured top
            drawRoundRect(hair.copy(alpha = 0.38f), Offset(w * (l + 0.02f), h * 0.24f), Size(w * 0.08f, h * 0.18f), CornerRadius(w * 0.04f, w * 0.04f))
            drawRoundRect(hair.copy(alpha = 0.38f), Offset(w * (l + span - 0.10f), h * 0.24f), Size(w * 0.08f, h * 0.18f), CornerRadius(w * 0.04f, w * 0.04f))
            drawRoundRect(hair, Offset(w * (l + 0.06f), h * (top + 0.02f)), Size(w * (span - 0.12f), h * 0.15f), CornerRadius(w * 0.06f, w * 0.06f))
        }
        HairStyle.AFRO -> {
            drawArc(hair, 180f, 180f, true, Offset(w * (l + 0.01f), h * (top + 0.03f)), Size(w * (span - 0.02f), h * (arcH - 0.04f)))
        }
        HairStyle.SLICK_BACK -> {
            drawArc(hair, 180f, 180f, true, Offset(w * l, h * (top + 0.01f)), Size(w * span, h * (arcH - 0.02f)))
            listOf(0.36f, 0.50f, 0.64f).forEach { xf ->
                drawLine(Color.White.copy(alpha = 0.20f), Offset(w * xf, h * (top + 0.04f)), Offset(w * (xf + 0.02f), h * 0.26f), w * 0.018f, StrokeCap.Round)
            }
        }
        HairStyle.BALD -> {
            if (isThumbnail) {
                drawArc(Color.White.copy(alpha = 0.55f), 205f, 70f, false, Offset(w * 0.30f, h * 0.27f), Size(w * 0.30f, h * 0.18f), style = Stroke(w * 0.045f, cap = StrokeCap.Round))
            } else {
                drawArc(Color.White.copy(alpha = 0.40f), 205f, 75f, false, Offset(w * 0.32f, h * 0.21f), Size(w * 0.24f, h * 0.12f), style = Stroke(w * 0.024f, cap = StrokeCap.Round))
            }
        }
        HairStyle.BOB -> {
            drawArc(hair, 180f, 180f, true, Offset(w * (l - 0.02f), h * top), Size(w * (span + 0.04f), h * (arcH + 0.04f)))
            val sideW = if (isThumbnail) w * 0.12f else w * 0.09f
            val sideH = if (isThumbnail) h * 0.36f else h * 0.29f
            drawRoundRect(hair, Offset(w * (l - 0.02f), h * 0.26f), Size(sideW, sideH), CornerRadius(w * 0.04f, w * 0.04f))
            drawRoundRect(hair, Offset(w * (l + span + 0.02f) - sideW, h * 0.26f), Size(sideW, sideH), CornerRadius(w * 0.04f, w * 0.04f))
        }
        HairStyle.PIXIE -> {
            drawArc(hair, 170f, 195f, true, Offset(w * (l - 0.01f), h * top), Size(w * (span + 0.02f), h * arcH))
            drawPath(Path().apply {
                moveTo(w * (l + 0.02f), h * 0.24f)
                quadraticTo(w * 0.38f, h * 0.40f, w * (l + span * 0.60f), h * 0.24f)
                close()
            }, hair)
        }
        HairStyle.BANGS -> {
            drawArc(hair, 180f, 180f, true, Offset(w * (l - 0.01f), h * top), Size(w * (span + 0.02f), h * arcH))
            drawRoundRect(hair, Offset(w * (l + 0.03f), h * 0.23f), Size(w * (span - 0.06f), h * 0.105f), CornerRadius(w * 0.03f, w * 0.03f))
        }
        HairStyle.CURLY_LONG -> {
            val r = if (isThumbnail) w * 0.115f else w * 0.092f
            val pts = if (isThumbnail) {
                listOf(Offset(0.28f, 0.24f), Offset(0.41f, 0.17f), Offset(0.55f, 0.16f), Offset(0.68f, 0.21f), Offset(0.74f, 0.27f))
            } else {
                listOf(Offset(0.32f, 0.22f), Offset(0.42f, 0.16f), Offset(0.53f, 0.15f), Offset(0.64f, 0.18f), Offset(0.70f, 0.24f))
            }
            pts.forEach { drawCircle(hair, r, Offset(w * it.x, h * it.y)) }
        }
        HairStyle.LONG, HairStyle.WAVES, HairStyle.PONYTAIL, HairStyle.BUN, HairStyle.BRAIDS, HairStyle.SPACE_BUNS -> {
            drawArc(hair, 180f, 180f, true, Offset(w * l, h * top), Size(w * span, h * (arcH + 0.02f)))
            drawArc(hair, 195f, 80f, true, Offset(w * l, h * (top + 0.07f)), Size(w * (span * 0.68f), h * 0.20f))
        }
    }
}

internal fun DrawScope.drawAccessoryLayer(
    accessory: AccessoryStyle,
    w: Float,
    h: Float,
    cx: Float,
    lx: Float,
    rx: Float,
    eyeY: Float,
    isThumbnail: Boolean
) {
    val frameThick = if (isThumbnail) w * 0.042f else w * 0.022f
    when (accessory) {
        AccessoryStyle.GLASSES -> {
            val st = Stroke(frameThick)
            val gw = if (isThumbnail) w * 0.21f else w * 0.15f
            val gh = if (isThumbnail) h * 0.15f else h * 0.10f
            drawRoundRect(Color(0xFF1F2937), Offset(lx - gw / 2f, eyeY - gh / 2f), Size(gw, gh), CornerRadius(w * 0.03f, w * 0.03f), style = st)
            drawRoundRect(Color(0xFF1F2937), Offset(rx - gw / 2f, eyeY - gh / 2f), Size(gw, gh), CornerRadius(w * 0.03f, w * 0.03f), style = st)
            drawLine(Color(0xFF1F2937), Offset(lx + gw / 2f, eyeY - gh * 0.08f), Offset(rx - gw / 2f, eyeY - gh * 0.08f), frameThick * 0.9f)
        }
        AccessoryStyle.ROUND_GLASSES -> {
            val st = Stroke(frameThick * 1.05f)
            val r = if (isThumbnail) w * 0.115f else w * 0.074f
            val frameColor = Color(0xFF2B2D42)
            drawCircle(Color.White.copy(alpha = 0.22f), r, Offset(lx, eyeY))
            drawCircle(Color.White.copy(alpha = 0.22f), r, Offset(rx, eyeY))
            drawCircle(frameColor, r, Offset(lx, eyeY), style = st)
            drawCircle(frameColor, r, Offset(rx, eyeY), style = st)
            drawLine(frameColor, Offset(lx + r, eyeY - r * 0.1f), Offset(rx - r, eyeY - r * 0.1f), frameThick * 0.9f)
            drawLine(Color.White.copy(alpha = 0.55f), Offset(lx - r * 0.45f, eyeY - r * 0.35f), Offset(lx - r * 0.15f, eyeY - r * 0.55f), frameThick * 0.65f, StrokeCap.Round)
        }
        AccessoryStyle.SUNGLASSES -> {
            val gw = if (isThumbnail) w * 0.23f else w * 0.16f
            val gh = if (isThumbnail) h * 0.155f else h * 0.095f
            drawRoundRect(Color(0xFF111827), Offset(lx - gw / 2f, eyeY - gh / 2f), Size(gw, gh), CornerRadius(w * 0.03f, w * 0.03f))
            drawRoundRect(Color(0xFF111827), Offset(rx - gw / 2f, eyeY - gh / 2f), Size(gw, gh), CornerRadius(w * 0.03f, w * 0.03f))
            drawLine(Color(0xFF111827), Offset(lx + gw / 2f, eyeY - gh * 0.1f), Offset(rx - gw / 2f, eyeY - gh * 0.1f), frameThick * 1.1f)
            drawLine(Color.White.copy(alpha = 0.45f), Offset(lx - gw * 0.28f, eyeY - gh * 0.25f), Offset(lx - gw * 0.05f, eyeY + gh * 0.22f), frameThick * 0.75f, StrokeCap.Round)
        }
        AccessoryStyle.AVIATORS -> {
            val gold = Color(0xFFB45309)
            val tint = Color(0xFF1E3A5F).copy(alpha = 0.85f)
            val aw = if (isThumbnail) w * 0.22f else w * 0.155f
            val ah = if (isThumbnail) h * 0.18f else h * 0.115f
            listOf(lx, rx).forEach { ex ->
                drawOval(tint, Offset(ex - aw / 2f, eyeY - ah * 0.42f), Size(aw, ah))
                drawOval(gold, Offset(ex - aw / 2f, eyeY - ah * 0.42f), Size(aw, ah), style = Stroke(frameThick * 0.85f))
            }
            drawLine(gold, Offset(lx + aw * 0.42f, eyeY - ah * 0.30f), Offset(rx - aw * 0.42f, eyeY - ah * 0.30f), frameThick * 0.75f)
            drawLine(gold, Offset(lx + aw * 0.46f, eyeY - ah * 0.05f), Offset(rx - aw * 0.46f, eyeY - ah * 0.05f), frameThick * 0.70f)
        }
        AccessoryStyle.CAP -> {
            drawArc(Color(0xFF1D4ED8), 180f, 180f, true, Offset(w * (if (isThumbnail) 0.18f else 0.23f), h * 0.09f), Size(w * (if (isThumbnail) 0.64f else 0.54f), h * (if (isThumbnail) 0.36f else 0.28f)))
            drawRoundRect(Color(0xFF1E3A8A), Offset(w * (if (isThumbnail) 0.16f else 0.22f), h * (if (isThumbnail) 0.28f else 0.22f)), Size(w * (if (isThumbnail) 0.72f else 0.62f), h * (if (isThumbnail) 0.085f else 0.055f)), CornerRadius(w * 0.03f, w * 0.03f))
        }
        AccessoryStyle.BEANIE -> {
            val left = if (isThumbnail) w * 0.18f else w * 0.23f
            val span = if (isThumbnail) w * 0.64f else w * 0.54f
            drawArc(Color(0xFFDC2626), 180f, 180f, true, Offset(left, h * 0.08f), Size(span, h * (if (isThumbnail) 0.36f else 0.28f)))
            drawRoundRect(Color(0xFF991B1B), Offset(left - w * 0.01f, h * (if (isThumbnail) 0.23f else 0.20f)), Size(span + w * 0.02f, h * (if (isThumbnail) 0.09f else 0.065f)), CornerRadius(w * 0.035f, w * 0.035f))
            drawCircle(Color(0xFFEF4444), w * (if (isThumbnail) 0.075f else 0.048f), Offset(cx, h * (if (isThumbnail) 0.09f else 0.085f)))
        }
        AccessoryStyle.FEDORA -> {
            val brimW = if (isThumbnail) w * 0.80f else w * 0.68f
            val crownW = if (isThumbnail) w * 0.46f else w * 0.38f
            val brimY = if (isThumbnail) h * 0.25f else h * 0.205f
            drawRoundRect(Color(0xFF27272A), Offset(cx - crownW / 2f, h * 0.07f), Size(crownW, brimY - h * 0.05f), CornerRadius(w * 0.06f, w * 0.06f))
            drawRect(Color(0xFFB45309), Offset(cx - crownW / 2f, brimY - h * 0.045f), Size(crownW, h * 0.035f))
            drawOval(Color(0xFF18181B), Offset(cx - brimW / 2f, brimY - h * 0.02f), Size(brimW, h * 0.07f))
        }
        AccessoryStyle.HEADSET -> {
            drawArc(Color(0xFF334155), 180f, 180f, false, Offset(w * (if (isThumbnail) 0.16f else 0.21f), h * 0.11f), Size(w * (if (isThumbnail) 0.68f else 0.58f), h * (if (isThumbnail) 0.46f else 0.36f)), style = Stroke(if (isThumbnail) w * 0.055f else w * 0.038f))
            drawRoundRect(Color(0xFF0F172A), Offset(w * (if (isThumbnail) 0.13f else 0.20f), h * (if (isThumbnail) 0.42f else 0.35f)), Size(w * (if (isThumbnail) 0.13f else 0.09f), h * (if (isThumbnail) 0.22f else 0.15f)), CornerRadius(w * 0.04f, w * 0.04f))
            drawRoundRect(Color(0xFF0F172A), Offset(w * (if (isThumbnail) 0.74f else 0.71f), h * (if (isThumbnail) 0.42f else 0.35f)), Size(w * (if (isThumbnail) 0.13f else 0.09f), h * (if (isThumbnail) 0.22f else 0.15f)), CornerRadius(w * 0.04f, w * 0.04f))
            if (!isThumbnail) {
                drawLine(Color(0xFF334155), Offset(w * 0.74f, h * 0.47f), Offset(cx + w * 0.06f, h * 0.56f), w * 0.020f, StrokeCap.Round)
            }
        }
        AccessoryStyle.CROWN -> {
            val l = if (isThumbnail) 0.28f else 0.33f
            val r = if (isThumbnail) 0.72f else 0.67f
            val by = if (isThumbnail) 0.26f else 0.20f
            val crown = Path().apply {
                moveTo(w * l, h * by)
                lineTo(w * (l - 0.02f), h * 0.08f)
                lineTo(w * (l + (r - l) * 0.28f), h * (by - 0.07f))
                lineTo(w * 0.50f, h * 0.04f)
                lineTo(w * (r - (r - l) * 0.28f), h * (by - 0.07f))
                lineTo(w * (r + 0.02f), h * 0.08f)
                lineTo(w * r, h * by)
                close()
            }
            drawPath(crown, Color(0xFFEAB308))
            drawPath(crown, Color(0xFF92400E), style = Stroke(if (isThumbnail) w * 0.025f else w * 0.015f))
            drawCircle(Color(0xFFEF4444), w * (if (isThumbnail) 0.032f else 0.018f), Offset(cx, h * (by - 0.035f)))
        }
        AccessoryStyle.BOW -> {
            val bx = if (isThumbnail) w * 0.68f else w * 0.62f
            val by = if (isThumbnail) h * 0.22f else h * 0.19f
            val s = if (isThumbnail) 0.16f else 0.10f
            drawPath(Path().apply {
                moveTo(bx, by); lineTo(bx - w * s, by - h * s * 0.6f); lineTo(bx - w * s * 0.9f, by + h * s * 0.6f); close()
                moveTo(bx, by); lineTo(bx + w * s, by - h * s * 0.6f); lineTo(bx + w * s * 0.9f, by + h * s * 0.6f); close()
            }, Color(0xFFEC4899))
            drawCircle(Color(0xFFBE185D), w * (if (isThumbnail) 0.045f else 0.028f), Offset(bx, by))
        }
        AccessoryStyle.EARRINGS -> {
            val gold = Color(0xFFEAB308)
            val er = if (isThumbnail) w * 0.075f else w * 0.038f
            val exL = if (isThumbnail) w * 0.21f else w * 0.265f
            val exR = if (isThumbnail) w * 0.79f else w * 0.735f
            val ey = if (isThumbnail) h * 0.62f else h * 0.495f
            drawCircle(gold, er, Offset(exL, ey), style = Stroke(if (isThumbnail) w * 0.038f else w * 0.018f))
            drawCircle(gold, er, Offset(exR, ey), style = Stroke(if (isThumbnail) w * 0.038f else w * 0.018f))
        }
        AccessoryStyle.HEADBAND -> {
            val left = if (isThumbnail) w * 0.20f else w * 0.26f
            val span = if (isThumbnail) w * 0.60f else w * 0.48f
            drawArc(Color(0xFF0D9488), 200f, 140f, false, Offset(left, h * (if (isThumbnail) 0.16f else 0.165f)), Size(span, h * 0.20f), style = Stroke(if (isThumbnail) w * 0.075f else w * 0.042f, cap = StrokeCap.Round))
        }
        AccessoryStyle.SCARF -> {
            if (isThumbnail) {
                drawRoundRect(Color(0xFFB91C1C), Offset(w * 0.22f, h * 0.72f), Size(w * 0.56f, h * 0.16f), CornerRadius(w * 0.07f, w * 0.07f))
                drawRoundRect(Color(0xFF991B1B), Offset(w * 0.56f, h * 0.78f), Size(w * 0.14f, h * 0.22f), CornerRadius(w * 0.04f, w * 0.04f))
            }
        }
        AccessoryStyle.TIE -> {
            if (isThumbnail) {
                drawPath(Path().apply {
                    moveTo(cx - w * 0.07f, h * 0.76f); lineTo(cx + w * 0.07f, h * 0.76f)
                    lineTo(cx + w * 0.10f, h * 0.94f); lineTo(cx, h * 1.0f); lineTo(cx - w * 0.10f, h * 0.94f); close()
                }, Color(0xFF991B1B))
            }
        }
        AccessoryStyle.NONE -> {}
    }
}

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
            .width(72.dp)
            .clip(RoundedCornerShape(14.dp))
            .border(
                width = if (selected) 2.5.dp else 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
            .testTag("hair_style_${style.id}"),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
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
                drawRoundRect(skinColor, Offset(cx - w * 0.25f, h * 0.22f), Size(w * 0.50f, h * 0.56f), CornerRadius(w * 0.25f, w * 0.25f))
                drawHairFrontLayer(style, hairColor, w, h, isThumbnail = true)
                drawCircle(Color(0xFF222222), w * 0.04f, Offset(w * 0.39f, h * 0.53f))
                drawCircle(Color(0xFF222222), w * 0.04f, Offset(w * 0.61f, h * 0.53f))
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
            .width(72.dp)
            .clip(RoundedCornerShape(14.dp))
            .border(
                width = if (selected) 2.5.dp else 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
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
                listOf(lx, rx).forEach { ex ->
                    when (style) {
                        EyeStyle.HAPPY -> drawArc(Color(0xFF222222), 190f, 160f, false, Offset(ex - w * 0.11f, ey - h * 0.10f), Size(w * 0.22f, h * 0.24f), style = Stroke(h * 0.09f, cap = StrokeCap.Round))
                        EyeStyle.SERIOUS -> {
                            drawOval(Color.White, Offset(ex - w * 0.11f, ey - h * 0.10f), Size(w * 0.22f, h * 0.20f))
                            drawCircle(eyeColor, h * 0.11f, Offset(ex, ey))
                            drawLine(Color(0xFF1F1F1F), Offset(ex - w * 0.12f, ey - h * 0.08f), Offset(ex + w * 0.12f, ey - h * 0.08f), h * 0.07f, StrokeCap.Round)
                        }
                        else -> {
                            val eh = if (style == EyeStyle.WIDE) h * 0.34f else h * 0.26f
                            drawOval(Color.White, Offset(ex - w * 0.11f, ey - eh / 2f), Size(w * 0.22f, eh))
                            drawCircle(eyeColor, h * 0.12f, Offset(ex, ey))
                            drawCircle(Color(0xFF111111), h * 0.06f, Offset(ex, ey))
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
            .width(72.dp)
            .clip(RoundedCornerShape(14.dp))
            .border(
                width = if (selected) 2.5.dp else 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
            .testTag("accessory_${accessory.id}"),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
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
                drawRoundRect(skinColor, Offset(cx - w * 0.25f, h * 0.24f), Size(w * 0.50f, h * 0.54f), CornerRadius(w * 0.25f, w * 0.25f))
                drawArc(hairColor, 180f, 180f, true, Offset(w * 0.21f, h * 0.16f), Size(w * 0.58f, h * 0.34f))
                drawAccessoryLayer(accessory, w, h, cx, w * 0.36f, w * 0.64f, h * 0.52f, isThumbnail = true)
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

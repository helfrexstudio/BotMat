package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.model.AccessoryStyle
import com.example.model.HairStyle

internal fun shadeColor(c: Color, factor: Float): Color = Color(
    red = (c.red * factor).coerceIn(0f, 1f),
    green = (c.green * factor).coerceIn(0f, 1f),
    blue = (c.blue * factor).coerceIn(0f, 1f),
    alpha = c.alpha
)

internal fun liftColor(c: Color, amount: Float): Color = Color(
    red = (c.red + (1f - c.red) * amount).coerceIn(0f, 1f),
    green = (c.green + (1f - c.green) * amount).coerceIn(0f, 1f),
    blue = (c.blue + (1f - c.blue) * amount).coerceIn(0f, 1f),
    alpha = c.alpha
)

/**
 * Draws the back hair silhouette with multi-stop shading so portraits and preview thumbnails
 * share realistic volume and live hair-color tinting.
 */
internal fun DrawScope.drawHairBackLayer(
    style: HairStyle,
    hair: Color,
    w: Float,
    h: Float,
    cx: Float,
    isThumbnail: Boolean
) {
    val deep = shadeColor(hair, 0.72f)
    val sheen = liftColor(hair, 0.24f)
    val backBrush = Brush.verticalGradient(listOf(hair, deep), 0f, h * 0.90f)
    when (style) {
        HairStyle.AFRO -> {
            val r = if (isThumbnail) w * 0.37f else w * 0.305f
            val cy = if (isThumbnail) h * 0.36f else h * 0.27f
            drawCircle(
                Brush.radialGradient(listOf(sheen, hair, deep), Offset(cx - r * 0.22f, cy - r * 0.25f), r * 1.4f),
                radius = r,
                center = Offset(cx, cy)
            )
        }
        HairStyle.AFRO_PUFF -> {
            val mainR = if (isThumbnail) w * 0.20f else w * 0.165f
            val puffY = if (isThumbnail) h * 0.12f else h * 0.105f
            drawCircle(Brush.radialGradient(listOf(sheen, hair, deep), Offset(cx - mainR * 0.2f, puffY - mainR * 0.2f), mainR * 1.3f), mainR, Offset(cx, puffY))
            drawRoundRect(Color(0xFFD97706), Offset(cx - mainR * 0.55f, puffY + mainR * 0.62f), Size(mainR * 1.1f, h * 0.04f), CornerRadius(w * 0.02f))
        }
        HairStyle.MAN_BUN -> {
            val r = if (isThumbnail) w * 0.12f else w * 0.092f
            val y = if (isThumbnail) h * 0.13f else h * 0.115f
            drawCircle(Brush.radialGradient(listOf(sheen, hair, deep), Offset(cx - r * 0.2f, y - r * 0.2f), r * 1.3f), r, Offset(cx, y))
            drawRoundRect(shadeColor(hair, 0.42f), Offset(cx - r * 0.65f, y + r * 0.52f), Size(r * 1.3f, h * 0.028f), CornerRadius(w * 0.02f))
        }
        HairStyle.DREADS -> {
            val xs = if (isThumbnail) listOf(0.18f, 0.25f, 0.33f, 0.67f, 0.75f, 0.82f) else listOf(0.22f, 0.27f, 0.32f, 0.68f, 0.73f, 0.78f)
            val topY = if (isThumbnail) h * 0.25f else h * 0.24f
            val len = if (isThumbnail) h * 0.60f else h * 0.50f
            val thick = if (isThumbnail) w * 0.075f else w * 0.055f
            xs.forEachIndexed { idx, xf ->
                val drop = if (idx % 2 == 0) len else len * 0.86f
                drawRoundRect(if (idx % 2 == 0) deep else hair, Offset(w * xf - thick / 2f, topY), Size(thick, drop), CornerRadius(thick * 0.5f))
                drawLine(sheen.copy(alpha = 0.28f), Offset(w * xf - thick * 0.12f, topY + drop * 0.15f), Offset(w * xf - thick * 0.12f, topY + drop * 0.82f), thick * 0.18f, StrokeCap.Round)
            }
        }
        HairStyle.LONG -> {
            val l = if (isThumbnail) 0.14f else 0.21f
            val span = if (isThumbnail) 0.72f else 0.58f
            val top = if (isThumbnail) 0.22f else 0.23f
            val len = if (isThumbnail) 0.70f else 0.59f
            drawRoundRect(backBrush, Offset(w * l, h * top), Size(w * span, h * len), CornerRadius(w * 0.19f))
            listOf(l + 0.08f, l + span - 0.08f).forEach { xf ->
                drawLine(sheen.copy(alpha = 0.25f), Offset(w * xf, h * (top + 0.08f)), Offset(w * xf, h * (top + len - 0.10f)), w * 0.022f, StrokeCap.Round)
            }
        }
        HairStyle.LOB -> {
            val l = if (isThumbnail) 0.16f else 0.22f
            val span = if (isThumbnail) 0.68f else 0.56f
            val top = if (isThumbnail) 0.22f else 0.23f
            val len = if (isThumbnail) 0.56f else 0.45f
            drawRoundRect(backBrush, Offset(w * l, h * top), Size(w * span, h * len), CornerRadius(w * 0.16f))
        }
        HairStyle.HALF_UP -> {
            val l = if (isThumbnail) 0.15f else 0.215f
            val span = if (isThumbnail) 0.70f else 0.57f
            val top = if (isThumbnail) 0.24f else 0.24f
            val len = if (isThumbnail) 0.66f else 0.55f
            drawRoundRect(backBrush, Offset(w * l, h * top), Size(w * span, h * len), CornerRadius(w * 0.18f))
            val bR = if (isThumbnail) w * 0.13f else w * 0.10f
            val bY = if (isThumbnail) h * 0.14f else h * 0.125f
            drawCircle(Brush.radialGradient(listOf(sheen, hair, deep), Offset(cx - bR * 0.25f, bY - bR * 0.2f), bR * 1.4f), bR, Offset(cx, bY))
        }
        HairStyle.CHIGNON -> {
            val r = if (isThumbnail) w * 0.16f else w * 0.13f
            val y = if (isThumbnail) h * 0.66f else h * 0.56f
            drawOval(Brush.radialGradient(listOf(hair, deep), Offset(cx - r * 0.2f, y - r * 0.15f), r * 1.6f), Offset(cx - r * 1.25f, y - r * 0.55f), Size(r * 2.5f, r * 1.15f))
        }
        HairStyle.WAVES -> {
            val left = if (isThumbnail) w * 0.12f else w * 0.19f
            val right = if (isThumbnail) w * 0.88f else w * 0.81f
            val top = if (isThumbnail) h * 0.24f else h * 0.25f
            val waveR = if (isThumbnail) w * 0.13f else w * 0.105f
            drawRoundRect(backBrush, Offset(left + waveR * 0.35f, top), Size((right - left) - waveR * 0.7f, if (isThumbnail) h * 0.64f else h * 0.52f), CornerRadius(w * 0.14f))
            val ys = if (isThumbnail) listOf(0.36f, 0.54f, 0.72f) else listOf(0.33f, 0.47f, 0.62f, 0.74f)
            ys.forEachIndexed { idx, yf ->
                val sway = if (idx % 2 == 0) -w * 0.02f else w * 0.025f
                drawCircle(if (idx % 2 == 0) hair else deep, waveR, Offset(left + waveR * 0.7f + sway, h * yf))
                drawCircle(if (idx % 2 == 0) hair else deep, waveR, Offset(right - waveR * 0.7f - sway, h * yf))
            }
        }
        HairStyle.CURLY_LONG -> {
            val r = if (isThumbnail) w * 0.12f else w * 0.098f
            val xs = if (isThumbnail) listOf(0.18f, 0.20f, 0.22f, 0.82f, 0.80f, 0.78f) else listOf(0.22f, 0.20f, 0.22f, 0.24f, 0.78f, 0.80f, 0.78f, 0.76f)
            val ys = if (isThumbnail) listOf(0.34f, 0.52f, 0.70f, 0.34f, 0.52f, 0.70f) else listOf(0.30f, 0.44f, 0.58f, 0.71f, 0.30f, 0.44f, 0.58f, 0.71f)
            xs.zip(ys).forEachIndexed { i, (xf, yf) ->
                val c = if (i % 2 == 0) hair else deep
                drawCircle(Brush.radialGradient(listOf(liftColor(c, 0.18f), c, shadeColor(c, 0.72f)), Offset(w * xf - r * 0.25f, h * yf - r * 0.25f), r * 1.4f), r, Offset(w * xf, h * yf))
            }
        }
        HairStyle.BRAIDS -> {
            val bxL = if (isThumbnail) w * 0.20f else w * 0.25f
            val bxR = if (isThumbnail) w * 0.80f else w * 0.75f
            val br = if (isThumbnail) w * 0.085f else w * 0.066f
            val segYs = if (isThumbnail) listOf(0.38f, 0.52f, 0.66f, 0.79f) else listOf(0.38f, 0.48f, 0.58f, 0.68f, 0.77f)
            segYs.forEachIndexed { idx, yf ->
                val c = if (idx % 2 == 0) hair else deep
                drawCircle(c, br, Offset(bxL, h * yf))
                drawCircle(c, br, Offset(bxR, h * yf))
            }
            val tieY = if (isThumbnail) h * 0.75f else h * 0.74f
            val tieColor = Color(0xFF9F1239)
            drawRoundRect(tieColor, Offset(bxL - br * 0.9f, tieY), Size(br * 1.8f, br * 0.55f), CornerRadius(br * 0.3f))
            drawRoundRect(tieColor, Offset(bxR - br * 0.9f, tieY), Size(br * 1.8f, br * 0.55f), CornerRadius(br * 0.3f))
        }
        HairStyle.PONYTAIL -> {
            val px = w * 0.66f
            val py = if (isThumbnail) h * 0.22f else h * 0.24f
            val pw = if (isThumbnail) w * 0.24f else w * 0.21f
            val ph = if (isThumbnail) h * 0.46f else h * 0.37f
            drawOval(backBrush, Offset(px, py), Size(pw, ph))
            if (!isThumbnail) drawCircle(Color(0xFFB91C1C), w * 0.032f, Offset(w * 0.70f, h * 0.28f))
        }
        HairStyle.BUN -> {
            val r = if (isThumbnail) w * 0.16f else w * 0.128f
            val y = if (isThumbnail) h * 0.13f else h * 0.115f
            drawCircle(Brush.radialGradient(listOf(sheen, hair, deep), Offset(cx - r * 0.28f, y - r * 0.28f), r * 1.4f), r, Offset(cx, y))
        }
        HairStyle.SPACE_BUNS -> {
            val r = if (isThumbnail) w * 0.135f else w * 0.105f
            val y = if (isThumbnail) h * 0.18f else h * 0.16f
            val lx = if (isThumbnail) w * 0.25f else w * 0.30f
            val rx = if (isThumbnail) w * 0.75f else w * 0.70f
            drawCircle(Brush.radialGradient(listOf(sheen, hair, deep), Offset(lx - r * 0.2f, y - r * 0.2f), r * 1.3f), r, Offset(lx, y))
            drawCircle(Brush.radialGradient(listOf(sheen, hair, deep), Offset(rx - r * 0.2f, y - r * 0.2f), r * 1.3f), r, Offset(rx, y))
        }
        HairStyle.BANGS -> {
            if (isThumbnail) {
                drawRoundRect(backBrush, Offset(w * 0.16f, h * 0.22f), Size(w * 0.68f, h * 0.56f), CornerRadius(w * 0.18f))
            } else {
                drawRoundRect(backBrush, Offset(w * 0.22f, h * 0.23f), Size(w * 0.56f, h * 0.46f), CornerRadius(w * 0.17f))
            }
        }
        else -> {}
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
    val deep = shadeColor(hair, 0.72f)
    val sheen = liftColor(hair, 0.26f)
    val crownBrush = Brush.verticalGradient(listOf(sheen, hair, deep), h * top, h * (top + arcH))

    fun drawGlossArc() {
        if (!isThumbnail) {
            drawArc(
                color = Color.White.copy(alpha = 0.20f),
                startAngle = 205f,
                sweepAngle = 72f,
                useCenter = false,
                topLeft = Offset(w * (l + span * 0.16f), h * (top + 0.04f)),
                size = Size(w * span * 0.66f, h * arcH * 0.48f),
                style = Stroke(w * 0.022f, cap = StrokeCap.Round)
            )
        }
    }

    when (style) {
        HairStyle.SHORT -> {
            drawArc(crownBrush, 180f, 180f, true, Offset(w * l, h * top), Size(w * span, h * arcH))
            drawGlossArc()
        }
        HairStyle.CREW_CUT -> {
            drawArc(deep.copy(alpha = 0.42f), 185f, 170f, true, Offset(w * (l + 0.02f), h * (top + 0.04f)), Size(w * (span - 0.04f), h * (arcH - 0.04f)))
            drawRoundRect(crownBrush, Offset(w * (l + 0.05f), h * (top + 0.01f)), Size(w * (span - 0.10f), h * 0.135f), CornerRadius(w * 0.06f))
            drawGlossArc()
        }
        HairStyle.UNDERCUT -> {
            drawRoundRect(deep.copy(alpha = 0.30f), Offset(w * (l + 0.01f), h * 0.24f), Size(w * 0.075f, h * 0.17f), CornerRadius(w * 0.03f))
            drawRoundRect(deep.copy(alpha = 0.30f), Offset(w * (l + span - 0.085f), h * 0.24f), Size(w * 0.075f, h * 0.17f), CornerRadius(w * 0.03f))
            drawPath(Path().apply {
                moveTo(w * (l + 0.03f), h * 0.25f)
                cubicTo(w * 0.30f, h * 0.07f, w * 0.68f, h * 0.05f, w * (l + span - 0.01f), h * 0.22f)
                quadraticTo(w * 0.56f, h * 0.28f, w * (l + 0.03f), h * 0.25f)
                close()
            }, crownBrush)
            drawGlossArc()
        }
        HairStyle.MAN_BUN -> {
            drawArc(crownBrush, 180f, 180f, true, Offset(w * l, h * (top + 0.02f)), Size(w * span, h * (arcH - 0.04f)))
            listOf(0.38f, 0.50f, 0.62f).forEach { xf ->
                drawLine(Color.White.copy(alpha = 0.16f), Offset(w * xf, h * (top + 0.05f)), Offset(w * 0.50f, h * (top + 0.01f)), w * 0.012f, StrokeCap.Round)
            }
        }
        HairStyle.DREADS -> {
            val r = if (isThumbnail) w * 0.095f else w * 0.075f
            listOf(0.30f, 0.40f, 0.50f, 0.60f, 0.70f).forEachIndexed { idx, xf ->
                drawCircle(if (idx % 2 == 0) hair else deep, r, Offset(w * xf, h * (if (isThumbnail) 0.22f else 0.20f)))
            }
        }
        HairStyle.CURLY -> {
            val r = if (isThumbnail) w * 0.115f else w * 0.095f
            val pts = if (isThumbnail) {
                listOf(Offset(0.25f, 0.28f), Offset(0.36f, 0.19f), Offset(0.50f, 0.15f), Offset(0.64f, 0.19f), Offset(0.75f, 0.28f), Offset(0.22f, 0.37f), Offset(0.78f, 0.37f))
            } else {
                listOf(Offset(0.30f, 0.24f), Offset(0.38f, 0.17f), Offset(0.50f, 0.14f), Offset(0.62f, 0.17f), Offset(0.70f, 0.24f), Offset(0.27f, 0.31f), Offset(0.73f, 0.31f))
            }
            pts.forEachIndexed { i, p ->
                val c = if (i % 2 == 0) hair else deep
                drawCircle(Brush.radialGradient(listOf(sheen, c, deep), Offset(w * p.x - r * 0.2f, h * p.y - r * 0.25f), r * 1.4f), r, Offset(w * p.x, h * p.y))
            }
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
            }, crownBrush)
        }
        HairStyle.SIDE_PART -> {
            drawArc(crownBrush, 175f, 190f, true, Offset(w * (l - 0.01f), h * top), Size(w * (span + 0.02f), h * arcH))
            drawPath(Path().apply {
                moveTo(w * (l + 0.03f), h * 0.26f)
                quadraticTo(w * 0.50f, h * 0.35f, w * (l + span - 0.02f), h * 0.23f)
                lineTo(w * (l + span - 0.06f), h * 0.18f)
                close()
            }, hair)
            drawGlossArc()
        }
        HairStyle.BUZZ -> {
            drawArc(hair.copy(alpha = 0.68f), 185f, 170f, true, Offset(w * (l + 0.03f), h * (top + 0.05f)), Size(w * (span - 0.06f), h * (arcH - 0.06f)))
        }
        HairStyle.POMPADOUR -> {
            drawArc(crownBrush, 180f, 180f, true, Offset(w * (l + 0.01f), h * (top + 0.02f)), Size(w * (span - 0.02f), h * (arcH - 0.04f)))
            drawPath(Path().apply {
                moveTo(w * (l + 0.03f), h * 0.27f)
                cubicTo(w * 0.28f, h * 0.05f, w * 0.64f, h * 0.03f, w * (l + span - 0.03f), h * 0.21f)
                quadraticTo(w * 0.52f, h * 0.28f, w * (l + 0.03f), h * 0.27f)
                close()
            }, crownBrush)
            drawGlossArc()
        }
        HairStyle.FADE -> {
            drawRoundRect(hair.copy(alpha = 0.32f), Offset(w * (l + 0.02f), h * 0.24f), Size(w * 0.08f, h * 0.18f), CornerRadius(w * 0.04f))
            drawRoundRect(hair.copy(alpha = 0.32f), Offset(w * (l + span - 0.10f), h * 0.24f), Size(w * 0.08f, h * 0.18f), CornerRadius(w * 0.04f))
            drawRoundRect(crownBrush, Offset(w * (l + 0.06f), h * (top + 0.02f)), Size(w * (span - 0.12f), h * 0.15f), CornerRadius(w * 0.06f))
            drawGlossArc()
        }
        HairStyle.AFRO, HairStyle.AFRO_PUFF -> {
            drawArc(crownBrush, 180f, 180f, true, Offset(w * (l + 0.01f), h * (top + 0.03f)), Size(w * (span - 0.02f), h * (arcH - 0.04f)))
        }
        HairStyle.SLICK_BACK -> {
            drawArc(crownBrush, 180f, 180f, true, Offset(w * l, h * (top + 0.01f)), Size(w * span, h * (arcH - 0.02f)))
            listOf(0.36f, 0.50f, 0.64f).forEach { xf ->
                drawLine(Color.White.copy(alpha = 0.22f), Offset(w * xf, h * (top + 0.04f)), Offset(w * (xf + 0.02f), h * 0.26f), w * 0.016f, StrokeCap.Round)
            }
        }
        HairStyle.BALD -> {
            val s = if (isThumbnail) 0.045f else 0.024f
            drawArc(Color.White.copy(alpha = if (isThumbnail) 0.52f else 0.38f), 205f, 75f, false, Offset(w * 0.32f, h * (if (isThumbnail) 0.27f else 0.21f)), Size(w * 0.24f, h * 0.12f), style = Stroke(w * s, cap = StrokeCap.Round))
        }
        HairStyle.BOB, HairStyle.LOB -> {
            drawArc(crownBrush, 180f, 180f, true, Offset(w * (l - 0.02f), h * top), Size(w * (span + 0.04f), h * (arcH + 0.04f)))
            val sideW = if (isThumbnail) w * 0.12f else w * 0.09f
            val sideH = if (style == HairStyle.LOB) (if (isThumbnail) h * 0.44f else h * 0.37f) else (if (isThumbnail) h * 0.36f else h * 0.29f)
            drawRoundRect(hair, Offset(w * (l - 0.02f), h * 0.26f), Size(sideW, sideH), CornerRadius(w * 0.04f))
            drawRoundRect(hair, Offset(w * (l + span + 0.02f) - sideW, h * 0.26f), Size(sideW, sideH), CornerRadius(w * 0.04f))
            drawGlossArc()
        }
        HairStyle.PIXIE -> {
            drawArc(crownBrush, 170f, 195f, true, Offset(w * (l - 0.01f), h * top), Size(w * (span + 0.02f), h * arcH))
            drawPath(Path().apply {
                moveTo(w * (l + 0.02f), h * 0.24f)
                quadraticTo(w * 0.38f, h * 0.40f, w * (l + span * 0.60f), h * 0.24f)
                close()
            }, hair)
            drawGlossArc()
        }
        HairStyle.BANGS -> {
            drawArc(crownBrush, 180f, 180f, true, Offset(w * (l - 0.01f), h * top), Size(w * (span + 0.02f), h * arcH))
            drawRoundRect(hair, Offset(w * (l + 0.03f), h * 0.23f), Size(w * (span - 0.06f), h * 0.105f), CornerRadius(w * 0.03f))
            listOf(0.36f, 0.46f, 0.56f, 0.64f).forEach { xf ->
                drawLine(deep.copy(alpha = 0.45f), Offset(w * xf, h * 0.24f), Offset(w * xf, h * 0.33f), w * 0.009f)
            }
            drawGlossArc()
        }
        HairStyle.CURLY_LONG -> {
            val r = if (isThumbnail) w * 0.115f else w * 0.092f
            val pts = if (isThumbnail) {
                listOf(Offset(0.28f, 0.24f), Offset(0.41f, 0.17f), Offset(0.55f, 0.16f), Offset(0.68f, 0.21f), Offset(0.74f, 0.27f))
            } else {
                listOf(Offset(0.32f, 0.22f), Offset(0.42f, 0.16f), Offset(0.53f, 0.15f), Offset(0.64f, 0.18f), Offset(0.70f, 0.24f))
            }
            pts.forEachIndexed { i, p ->
                val c = if (i % 2 == 0) hair else deep
                drawCircle(Brush.radialGradient(listOf(sheen, c, deep), Offset(w * p.x - r * 0.2f, h * p.y - r * 0.2f), r * 1.3f), r, Offset(w * p.x, h * p.y))
            }
        }
        HairStyle.LONG, HairStyle.WAVES, HairStyle.PONYTAIL, HairStyle.BUN, HairStyle.BRAIDS, HairStyle.SPACE_BUNS, HairStyle.HALF_UP, HairStyle.CHIGNON -> {
            drawArc(crownBrush, 180f, 180f, true, Offset(w * l, h * top), Size(w * span, h * (arcH + 0.02f)))
            drawArc(hair, 195f, 80f, true, Offset(w * l, h * (top + 0.07f)), Size(w * (span * 0.68f), h * 0.20f))
            drawGlossArc()
        }
    }
}

internal fun DrawScope.drawAccessoryLayer(
    accessory: AccessoryStyle,
    hairColor: Color,
    w: Float,
    h: Float,
    cx: Float,
    lx: Float,
    rx: Float,
    eyeY: Float,
    isThumbnail: Boolean
) {
    val frameThick = if (isThumbnail) w * 0.042f else w * 0.022f
    val facialHair = shadeColor(hairColor, 0.88f)
    when (accessory) {
        AccessoryStyle.GLASSES -> {
            val st = Stroke(frameThick)
            val gw = if (isThumbnail) w * 0.21f else w * 0.15f
            val gh = if (isThumbnail) h * 0.15f else h * 0.10f
            drawRoundRect(Color.White.copy(alpha = 0.14f), Offset(lx - gw / 2f, eyeY - gh / 2f), Size(gw, gh), CornerRadius(w * 0.03f))
            drawRoundRect(Color.White.copy(alpha = 0.14f), Offset(rx - gw / 2f, eyeY - gh / 2f), Size(gw, gh), CornerRadius(w * 0.03f))
            drawRoundRect(Color(0xFF1F242D), Offset(lx - gw / 2f, eyeY - gh / 2f), Size(gw, gh), CornerRadius(w * 0.03f), style = st)
            drawRoundRect(Color(0xFF1F242D), Offset(rx - gw / 2f, eyeY - gh / 2f), Size(gw, gh), CornerRadius(w * 0.03f), style = st)
            drawLine(Color(0xFF1F242D), Offset(lx + gw / 2f, eyeY - gh * 0.08f), Offset(rx - gw / 2f, eyeY - gh * 0.08f), frameThick * 0.9f)
        }
        AccessoryStyle.ROUND_GLASSES -> {
            val st = Stroke(frameThick * 1.05f)
            val r = if (isThumbnail) w * 0.115f else w * 0.074f
            val frameColor = Color(0xFF282C34)
            drawCircle(Color.White.copy(alpha = 0.20f), r, Offset(lx, eyeY))
            drawCircle(Color.White.copy(alpha = 0.20f), r, Offset(rx, eyeY))
            drawCircle(frameColor, r, Offset(lx, eyeY), style = st)
            drawCircle(frameColor, r, Offset(rx, eyeY), style = st)
            drawLine(frameColor, Offset(lx + r, eyeY - r * 0.1f), Offset(rx - r, eyeY - r * 0.1f), frameThick * 0.9f)
            drawLine(Color.White.copy(alpha = 0.55f), Offset(lx - r * 0.45f, eyeY - r * 0.35f), Offset(lx - r * 0.15f, eyeY - r * 0.55f), frameThick * 0.65f, StrokeCap.Round)
        }
        AccessoryStyle.SUNGLASSES -> {
            val gw = if (isThumbnail) w * 0.23f else w * 0.16f
            val gh = if (isThumbnail) h * 0.155f else h * 0.095f
            drawRoundRect(Color(0xFF111827), Offset(lx - gw / 2f, eyeY - gh / 2f), Size(gw, gh), CornerRadius(w * 0.03f))
            drawRoundRect(Color(0xFF111827), Offset(rx - gw / 2f, eyeY - gh / 2f), Size(gw, gh), CornerRadius(w * 0.03f))
            drawLine(Color(0xFF111827), Offset(lx + gw / 2f, eyeY - gh * 0.1f), Offset(rx - gw / 2f, eyeY - gh * 0.1f), frameThick * 1.1f)
            drawLine(Color.White.copy(alpha = 0.40f), Offset(lx - gw * 0.28f, eyeY - gh * 0.25f), Offset(lx - gw * 0.05f, eyeY + gh * 0.22f), frameThick * 0.72f, StrokeCap.Round)
        }
        AccessoryStyle.AVIATORS -> {
            val rim = Color(0xFFB45309)
            val tint = Color(0xFF1E3A5F).copy(alpha = 0.85f)
            val aw = if (isThumbnail) w * 0.22f else w * 0.155f
            val ah = if (isThumbnail) h * 0.18f else h * 0.115f
            listOf(lx, rx).forEach { ex ->
                drawOval(tint, Offset(ex - aw / 2f, eyeY - ah * 0.42f), Size(aw, ah))
                drawOval(rim, Offset(ex - aw / 2f, eyeY - ah * 0.42f), Size(aw, ah), style = Stroke(frameThick * 0.85f))
            }
            drawLine(rim, Offset(lx + aw * 0.42f, eyeY - ah * 0.30f), Offset(rx - aw * 0.42f, eyeY - ah * 0.30f), frameThick * 0.75f)
            drawLine(rim, Offset(lx + aw * 0.46f, eyeY - ah * 0.05f), Offset(rx - aw * 0.46f, eyeY - ah * 0.05f), frameThick * 0.70f)
        }
        AccessoryStyle.MONOCLE -> {
            val r = if (isThumbnail) w * 0.125f else w * 0.078f
            val brass = Color(0xFFB8860B)
            drawCircle(Color.White.copy(alpha = 0.22f), r, Offset(rx, eyeY))
            drawCircle(brass, r, Offset(rx, eyeY), style = Stroke(frameThick * 0.95f))
            drawLine(brass.copy(alpha = 0.85f), Offset(rx + r * 0.85f, eyeY + r * 0.45f), Offset(rx + r * 1.15f, eyeY + h * (if (isThumbnail) 0.26f else 0.20f)), frameThick * 0.48f, StrokeCap.Round)
        }
        AccessoryStyle.CAP -> {
            drawArc(Brush.verticalGradient(listOf(Color(0xFF3B82F6), Color(0xFF1D4ED8))), 180f, 180f, true, Offset(w * (if (isThumbnail) 0.18f else 0.23f), h * 0.09f), Size(w * (if (isThumbnail) 0.64f else 0.54f), h * (if (isThumbnail) 0.36f else 0.28f)))
            drawRoundRect(Color(0xFF1E3A8A), Offset(w * (if (isThumbnail) 0.16f else 0.22f), h * (if (isThumbnail) 0.28f else 0.22f)), Size(w * (if (isThumbnail) 0.72f else 0.62f), h * (if (isThumbnail) 0.085f else 0.055f)), CornerRadius(w * 0.03f))
        }
        AccessoryStyle.BEANIE -> {
            val left = if (isThumbnail) w * 0.18f else w * 0.23f
            val span = if (isThumbnail) w * 0.64f else w * 0.54f
            drawArc(Brush.verticalGradient(listOf(Color(0xFFEF4444), Color(0xFFB91C1C))), 180f, 180f, true, Offset(left, h * 0.08f), Size(span, h * (if (isThumbnail) 0.36f else 0.28f)))
            drawRoundRect(Color(0xFF991B1B), Offset(left - w * 0.01f, h * (if (isThumbnail) 0.23f else 0.20f)), Size(span + w * 0.02f, h * (if (isThumbnail) 0.09f else 0.065f)), CornerRadius(w * 0.035f))
            drawCircle(Color(0xFFDC2626), w * (if (isThumbnail) 0.075f else 0.048f), Offset(cx, h * (if (isThumbnail) 0.09f else 0.085f)))
        }
        AccessoryStyle.FEDORA -> {
            val brimW = if (isThumbnail) w * 0.80f else w * 0.68f
            val crownW = if (isThumbnail) w * 0.46f else w * 0.38f
            val brimY = if (isThumbnail) h * 0.25f else h * 0.205f
            drawRoundRect(Color(0xFF27272A), Offset(cx - crownW / 2f, h * 0.07f), Size(crownW, brimY - h * 0.05f), CornerRadius(w * 0.06f))
            drawRect(Color(0xFFB45309), Offset(cx - crownW / 2f, brimY - h * 0.045f), Size(crownW, h * 0.035f))
            drawOval(Color(0xFF18181B), Offset(cx - brimW / 2f, brimY - h * 0.02f), Size(brimW, h * 0.07f))
        }
        AccessoryStyle.BERET -> {
            val bw = if (isThumbnail) w * 0.68f else w * 0.56f
            val bh = if (isThumbnail) h * 0.26f else h * 0.19f
            drawOval(Brush.radialGradient(listOf(Color(0xFF52525B), Color(0xFF27272A)), Offset(cx - bw * 0.12f, h * 0.14f), bw * 0.7f), Offset(cx - bw * 0.46f, h * 0.09f), Size(bw, bh))
            drawLine(Color(0xFF18181B), Offset(cx + w * 0.03f, h * 0.10f), Offset(cx + w * 0.05f, h * 0.05f), w * 0.025f, StrokeCap.Round)
        }
        AccessoryStyle.BUCKET_HAT -> {
            val crownW = if (isThumbnail) w * 0.54f else w * 0.44f
            val brimW = if (isThumbnail) w * 0.78f else w * 0.64f
            val by = if (isThumbnail) h * 0.26f else h * 0.21f
            drawRoundRect(Color(0xFF57534E), Offset(cx - crownW / 2f, h * 0.10f), Size(crownW, by - h * 0.08f), CornerRadius(w * 0.09f))
            drawPath(Path().apply {
                moveTo(cx - crownW / 2f, by - h * 0.02f)
                lineTo(cx - brimW / 2f, by + h * 0.06f)
                quadraticTo(cx, by + h * 0.10f, cx + brimW / 2f, by + h * 0.06f)
                lineTo(cx + crownW / 2f, by - h * 0.02f)
                close()
            }, Color(0xFF44403C))
        }
        AccessoryStyle.BANDANA -> {
            val left = if (isThumbnail) w * 0.19f else w * 0.25f
            val span = if (isThumbnail) w * 0.62f else w * 0.50f
            val by = if (isThumbnail) h * 0.24f else h * 0.205f
            drawRoundRect(Color(0xFF374151), Offset(left, by), Size(span, h * (if (isThumbnail) 0.11f else 0.072f)), CornerRadius(w * 0.04f))
            drawCircle(Color.White.copy(alpha = 0.45f), w * 0.012f, Offset(cx - w * 0.10f, by + h * 0.036f))
            drawCircle(Color.White.copy(alpha = 0.45f), w * 0.012f, Offset(cx, by + h * 0.036f))
            drawCircle(Color.White.copy(alpha = 0.45f), w * 0.012f, Offset(cx + w * 0.10f, by + h * 0.036f))
        }
        AccessoryStyle.HEADSET -> {
            drawArc(Color(0xFF334155), 180f, 180f, false, Offset(w * (if (isThumbnail) 0.16f else 0.21f), h * 0.11f), Size(w * (if (isThumbnail) 0.68f else 0.58f), h * (if (isThumbnail) 0.46f else 0.36f)), style = Stroke(if (isThumbnail) w * 0.055f else w * 0.038f))
            drawRoundRect(Color(0xFF0F172A), Offset(w * (if (isThumbnail) 0.13f else 0.20f), h * (if (isThumbnail) 0.42f else 0.35f)), Size(w * (if (isThumbnail) 0.13f else 0.09f), h * (if (isThumbnail) 0.22f else 0.15f)), CornerRadius(w * 0.04f))
            drawRoundRect(Color(0xFF0F172A), Offset(w * (if (isThumbnail) 0.74f else 0.71f), h * (if (isThumbnail) 0.42f else 0.35f)), Size(w * (if (isThumbnail) 0.13f else 0.09f), h * (if (isThumbnail) 0.22f else 0.15f)), CornerRadius(w * 0.04f))
            if (!isThumbnail) {
                drawLine(Color(0xFF334155), Offset(w * 0.74f, h * 0.47f), Offset(cx + w * 0.06f, h * 0.56f), w * 0.020f, StrokeCap.Round)
            }
        }
        AccessoryStyle.EARBUDS -> {
            val exL = if (isThumbnail) w * 0.24f else w * 0.268f
            val exR = if (isThumbnail) w * 0.76f else w * 0.732f
            val ey = if (isThumbnail) h * 0.56f else h * 0.455f
            val s = if (isThumbnail) w * 0.042f else w * 0.022f
            listOf(exL, exR).forEach { ex ->
                drawCircle(Color(0xFFF8FAFC), s, Offset(ex, ey))
                drawCircle(Color(0xFFCBD5E1), s, Offset(ex, ey), style = Stroke(s * 0.3f))
                drawLine(Color(0xFFF8FAFC), Offset(ex, ey + s * 0.5f), Offset(ex, ey + s * 2.5f), s * 0.75f, StrokeCap.Round)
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
            drawPath(crown, Brush.verticalGradient(listOf(Color(0xFFFACC15), Color(0xFFD97706))))
            drawPath(crown, Color(0xFF92400E), style = Stroke(if (isThumbnail) w * 0.025f else w * 0.015f))
            drawCircle(Color(0xFFDC2626), w * (if (isThumbnail) 0.032f else 0.018f), Offset(cx, h * (by - 0.035f)))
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
        AccessoryStyle.HAIRPIN -> {
            val px = if (isThumbnail) w * 0.65f else w * 0.62f
            val py = if (isThumbnail) h * 0.26f else h * 0.23f
            drawLine(Color(0xFFE5E7EB), Offset(px - w * 0.09f, py + h * 0.015f), Offset(px + w * 0.08f, py - h * 0.02f), w * (if (isThumbnail) 0.04f else 0.022f), StrokeCap.Round)
            drawCircle(Color(0xFFFDF4FF), w * (if (isThumbnail) 0.048f else 0.024f), Offset(px - w * 0.085f, py + h * 0.015f))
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
        AccessoryStyle.MUSTACHE -> {
            val my = if (isThumbnail) h * 0.66f else h * 0.505f
            val mw = if (isThumbnail) w * 0.20f else w * 0.125f
            drawPath(Path().apply {
                moveTo(cx, my - h * 0.01f)
                quadraticTo(cx - mw * 0.55f, my - h * 0.045f, cx - mw, my + h * 0.015f)
                quadraticTo(cx - mw * 0.45f, my + h * 0.030f, cx, my + h * 0.008f)
                quadraticTo(cx + mw * 0.45f, my + h * 0.030f, cx + mw, my + h * 0.015f)
                quadraticTo(cx + mw * 0.55f, my - h * 0.045f, cx, my - h * 0.01f)
                close()
            }, facialHair)
        }
        AccessoryStyle.BEARD -> {
            val bw = if (isThumbnail) w * 0.46f else w * 0.43f
            val topY = if (isThumbnail) h * 0.58f else h * 0.47f
            val bh = if (isThumbnail) h * 0.25f else h * 0.20f
            drawPath(Path().apply {
                moveTo(cx - bw / 2f, topY)
                lineTo(cx - bw * 0.38f, topY + bh * 0.38f)
                quadraticTo(cx, topY + bh * 0.62f, cx + bw * 0.38f, topY + bh * 0.38f)
                lineTo(cx + bw / 2f, topY)
                quadraticTo(cx + bw * 0.44f, topY + bh * 0.92f, cx, topY + bh * 1.05f)
                quadraticTo(cx - bw * 0.44f, topY + bh * 0.92f, cx - bw / 2f, topY)
                close()
            }, Brush.verticalGradient(listOf(facialHair, shadeColor(facialHair, 0.72f))))
            val my = if (isThumbnail) h * 0.65f else h * 0.51f
            drawArc(facialHair, 190f, 160f, true, Offset(cx - w * 0.085f, my - h * 0.025f), Size(w * 0.17f, h * 0.045f))
        }
        AccessoryStyle.GOATEE -> {
            val gy = if (isThumbnail) h * 0.68f else h * 0.55f
            val gw = if (isThumbnail) w * 0.18f else w * 0.135f
            drawPath(Path().apply {
                moveTo(cx - gw / 2f, gy)
                quadraticTo(cx, gy - h * 0.015f, cx + gw / 2f, gy)
                quadraticTo(cx + gw * 0.38f, gy + h * 0.11f, cx, gy + h * 0.125f)
                quadraticTo(cx - gw * 0.38f, gy + h * 0.11f, cx - gw / 2f, gy)
                close()
            }, facialHair)
        }
        AccessoryStyle.CHOKER -> {
            if (isThumbnail) {
                drawRoundRect(Color(0xFF18181B), Offset(w * 0.28f, h * 0.76f), Size(w * 0.44f, h * 0.08f), CornerRadius(w * 0.03f))
                drawCircle(Color(0xFFE5E7EB), w * 0.038f, Offset(cx, h * 0.80f))
            }
        }
        AccessoryStyle.SCARF -> {
            if (isThumbnail) {
                drawRoundRect(Color(0xFF475569), Offset(w * 0.22f, h * 0.72f), Size(w * 0.56f, h * 0.16f), CornerRadius(w * 0.07f))
                drawRoundRect(Color(0xFF334155), Offset(w * 0.56f, h * 0.78f), Size(w * 0.14f, h * 0.22f), CornerRadius(w * 0.04f))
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

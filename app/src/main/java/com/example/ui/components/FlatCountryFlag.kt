package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Renders a completely flat, crisp, ironed rectangular vector country flag.
 * Replaces wavy system emoji flags so every flag looks sharp and identical on all devices.
 */
@Composable
fun FlatCountryFlag(
    countryCode: String,
    modifier: Modifier = Modifier,
    width: Dp = 28.dp,
    height: Dp = 19.dp
) {
    val spec = flagSpecFor(countryCode)
    val shape = RoundedCornerShape(2.dp)
    Canvas(
        modifier = modifier
            .size(width = width, height = height)
            .clip(shape)
            .border(0.75.dp, Color(0x40000000), shape)
    ) {
        drawFlagPattern(spec.pattern)
        drawFlagEmblem(spec.emblem)
    }
}

private fun DrawScope.drawFlagPattern(pattern: FlagPattern) {
    val w = size.width
    val h = size.height
    when (pattern) {
        is FlagPattern.Solid -> drawRect(Color(pattern.color))
        is FlagPattern.HStripes -> drawHStripes(pattern.colors, pattern.weights, 0f, w, 0f, h)
        is FlagPattern.VStripes -> drawVStripes(pattern.colors, pattern.weights, 0f, w, 0f, h)
        is FlagPattern.Cross -> {
            drawRect(Color(pattern.bg))
            val cx = if (pattern.nordic) w * 0.34f else w * 0.50f
            val cy = h * 0.50f
            if (pattern.fimbriation != null) {
                val ft = min(w, h) * 0.28f
                drawRect(Color(pattern.fimbriation), Offset(cx - ft / 2f, 0f), Size(ft, h))
                drawRect(Color(pattern.fimbriation), Offset(0f, cy - ft / 2f), Size(w, ft))
            }
            val t = min(w, h) * 0.16f
            drawRect(Color(pattern.cross), Offset(cx - t / 2f, 0f), Size(t, h))
            drawRect(Color(pattern.cross), Offset(0f, cy - t / 2f), Size(w, t))
        }
        is FlagPattern.Saltire -> {
            drawRect(Color(pattern.bg))
            if (pattern.fimbriation != null) {
                drawLine(Color(pattern.fimbriation), Offset(0f, 0f), Offset(w, h), strokeWidth = h * 0.26f)
                drawLine(Color(pattern.fimbriation), Offset(0f, h), Offset(w, 0f), strokeWidth = h * 0.26f)
            }
            drawLine(Color(pattern.saltire), Offset(0f, 0f), Offset(w, h), strokeWidth = h * 0.15f)
            drawLine(Color(pattern.saltire), Offset(0f, h), Offset(w, 0f), strokeWidth = h * 0.15f)
        }
        is FlagPattern.Diagonal -> {
            drawRect(Color(pattern.topLeft))
            val brPath = Path().apply {
                if (pattern.ascending) {
                    moveTo(0f, h); lineTo(w, 0f); lineTo(w, h); close()
                } else {
                    moveTo(0f, 0f); lineTo(w, h); lineTo(0f, h); close()
                }
            }
            drawPath(brPath, Color(pattern.bottomRight))
            val p1 = if (pattern.ascending) Offset(0f, h) else Offset(0f, 0f)
            val p2 = if (pattern.ascending) Offset(w, 0f) else Offset(w, h)
            if (pattern.fimbriation != null) {
                drawLine(Color(pattern.fimbriation), p1, p2, strokeWidth = h * 0.34f)
            }
            if (pattern.stripe != null) {
                drawLine(Color(pattern.stripe), p1, p2, strokeWidth = h * 0.22f)
            }
        }
        is FlagPattern.HoistTriangle -> {
            drawHStripes(pattern.stripes, pattern.weights, 0f, w, 0f, h)
            val outer = Path().apply {
                moveTo(0f, 0f)
                lineTo(w * pattern.ratio, h * 0.5f)
                lineTo(0f, h)
                close()
            }
            if (pattern.innerTriangle != null) {
                drawPath(outer, Color(pattern.innerTriangle))
                val inner = Path().apply {
                    moveTo(0f, 0f)
                    lineTo(w * pattern.ratio * 0.62f, h * 0.5f)
                    lineTo(0f, h)
                    close()
                }
                drawPath(inner, Color(pattern.triangle))
            } else {
                drawPath(outer, Color(pattern.triangle))
            }
        }
        is FlagPattern.HoistBand -> {
            drawHStripes(pattern.stripes, pattern.weights, 0f, w, 0f, h)
            val bw = w * pattern.ratio
            if (pattern.serrated) {
                val teeth = 9
                val step = h / teeth
                val path = Path().apply {
                    moveTo(0f, 0f)
                    lineTo(bw, 0f)
                    for (i in 0 until teeth) {
                        lineTo(bw + w * 0.11f, step * (i + 0.5f))
                        lineTo(bw, step * (i + 1f))
                    }
                    lineTo(0f, h)
                    close()
                }
                drawPath(path, Color(pattern.band))
            } else {
                drawRect(Color(pattern.band), Offset.Zero, Size(bw, h))
            }
        }
        is FlagPattern.Canton -> {
            drawHStripes(pattern.stripes, null, 0f, w, 0f, h)
            val cw = w * pattern.cantonW
            val ch = h * pattern.cantonH
            if (pattern.unionJack) {
                drawUnionJackIn(0f, 0f, cw, ch)
            } else {
                drawRect(Color(pattern.canton), Offset.Zero, Size(cw, ch))
            }
        }
        is FlagPattern.Quartered -> {
            drawRect(Color(pattern.tl), Offset(0f, 0f), Size(w / 2f, h / 2f))
            drawRect(Color(pattern.tr), Offset(w / 2f, 0f), Size(w / 2f, h / 2f))
            drawRect(Color(pattern.bl), Offset(0f, h / 2f), Size(w / 2f, h / 2f))
            drawRect(Color(pattern.br), Offset(w / 2f, h / 2f), Size(w / 2f, h / 2f))
        }
        FlagPattern.UnionJack -> drawUnionJackIn(0f, 0f, w, h)
        FlagPattern.SouthAfrica -> {
            drawRect(Color(0xFFE03C31), Offset.Zero, Size(w, h * 0.5f))
            drawRect(Color(0xFF001489), Offset(0f, h * 0.5f), Size(w, h * 0.5f))
            // White Y-band
            drawLine(Color.White, Offset(0f, 0f), Offset(w * 0.42f, h * 0.5f), h * 0.36f)
            drawLine(Color.White, Offset(0f, h), Offset(w * 0.42f, h * 0.5f), h * 0.36f)
            drawRect(Color.White, Offset(w * 0.38f, h * 0.33f), Size(w * 0.62f, h * 0.34f))
            // Green Y-band
            drawLine(Color(0xFF007749), Offset(0f, 0f), Offset(w * 0.42f, h * 0.5f), h * 0.22f)
            drawLine(Color(0xFF007749), Offset(0f, h), Offset(w * 0.42f, h * 0.5f), h * 0.22f)
            drawRect(Color(0xFF007749), Offset(w * 0.38f, h * 0.39f), Size(w * 0.62f, h * 0.22f))
            // Gold & Black hoist triangle
            val gold = Path().apply {
                moveTo(0f, h * 0.14f); lineTo(w * 0.29f, h * 0.5f); lineTo(0f, h * 0.86f); close()
            }
            val black = Path().apply {
                moveTo(0f, h * 0.24f); lineTo(w * 0.21f, h * 0.5f); lineTo(0f, h * 0.76f); close()
            }
            drawPath(gold, Color(0xFFFFB81C))
            drawPath(black, Color(0xFF141414))
        }
        FlagPattern.Nepal -> {
            drawRect(Color(0xFFEFF3F8))
            val border = Path().apply {
                moveTo(0f, 0f); lineTo(w * 0.76f, h * 0.46f); lineTo(w * 0.36f, h * 0.46f)
                lineTo(w * 0.84f, h); lineTo(0f, h); close()
            }
            drawPath(border, Color(0xFF003893))
            val inner = Path().apply {
                moveTo(w * 0.06f, h * 0.09f); lineTo(w * 0.60f, h * 0.41f); lineTo(w * 0.24f, h * 0.41f)
                lineTo(w * 0.68f, h * 0.93f); lineTo(w * 0.06f, h * 0.93f); close()
            }
            drawPath(inner, Color(0xFFDC143C))
            drawStar(Offset(w * 0.22f, h * 0.30f), h * 0.08f, Color.White, 8)
            drawStar(Offset(w * 0.25f, h * 0.73f), h * 0.11f, Color.White, 12)
        }
    }
}

private fun DrawScope.drawHStripes(
    colors: List<Long>,
    weights: List<Float>?,
    x: Float,
    w: Float,
    y: Float,
    h: Float
) {
    if (colors.isEmpty()) return
    val total = weights?.sum() ?: colors.size.toFloat()
    var curY = y
    colors.forEachIndexed { idx, col ->
        val sh = h * ((weights?.getOrNull(idx) ?: 1f) / total)
        drawRect(Color(col), Offset(x, curY), Size(w, sh + 0.5f))
        curY += sh
    }
}

private fun DrawScope.drawVStripes(
    colors: List<Long>,
    weights: List<Float>?,
    x: Float,
    w: Float,
    y: Float,
    h: Float
) {
    if (colors.isEmpty()) return
    val total = weights?.sum() ?: colors.size.toFloat()
    var curX = x
    colors.forEachIndexed { idx, col ->
        val sw = w * ((weights?.getOrNull(idx) ?: 1f) / total)
        drawRect(Color(col), Offset(curX, y), Size(sw + 0.5f, h))
        curX += sw
    }
}

private fun DrawScope.drawUnionJackIn(x: Float, y: Float, w: Float, h: Float) {
    val red = Color(0xFFC8102E)
    drawRect(Color(0xFF012169), Offset(x, y), Size(w, h))
    val diagW = h * 0.22f
    val diagR = h * 0.09f
    drawLine(Color.White, Offset(x, y), Offset(x + w, y + h), diagW)
    drawLine(Color.White, Offset(x, y + h), Offset(x + w, y), diagW)
    drawLine(red, Offset(x, y), Offset(x + w, y + h), diagR)
    drawLine(red, Offset(x, y + h), Offset(x + w, y), diagR)
    val crossW = h * 0.34f
    val crossR = h * 0.20f
    drawRect(Color.White, Offset(x + w / 2f - crossW / 2f, y), Size(crossW, h))
    drawRect(Color.White, Offset(x, y + h / 2f - crossW / 2f), Size(w, crossW))
    drawRect(red, Offset(x + w / 2f - crossR / 2f, y), Size(crossR, h))
    drawRect(red, Offset(x, y + h / 2f - crossR / 2f), Size(w, crossR))
}

private fun DrawScope.drawFlagEmblem(emblem: FlagEmblem) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.5f
    when (emblem) {
        FlagEmblem.NONE, FlagEmblem.NG_PURE, FlagEmblem.PE_PURE, FlagEmblem.BO_PURE,
        FlagEmblem.SL_PURE, FlagEmblem.JM_PURE, FlagEmblem.TT_PURE, FlagEmblem.CG_PURE,
        FlagEmblem.BW_PURE, FlagEmblem.MU_PURE, FlagEmblem.MG_PURE, FlagEmblem.ZW_PURE,
        FlagEmblem.FO_PURE, FlagEmblem.AX_PURE, FlagEmblem.BH_PURE, FlagEmblem.QA_PURE,
        FlagEmblem.KW_PURE, FlagEmblem.BN_PURE, FlagEmblem.ID_PURE, FlagEmblem.PW_PURE,
        FlagEmblem.TH_PURE, FlagEmblem.BQ_PURE -> Unit

        FlagEmblem.TR_CRESCENT_STAR -> {
            drawCrescent(Offset(w * 0.42f, cy), h * 0.26f, h * 0.205f, h * 0.065f, Color.White, Color(0xFFE30A17))
            drawStar(Offset(w * 0.65f, cy), h * 0.135f, Color.White, 5, -18f)
        }
        FlagEmblem.AZ_CRESCENT_STAR -> {
            drawCrescent(Offset(w * 0.47f, cy), h * 0.145f, h * 0.12f, h * 0.04f, Color.White, Color(0xFFEF3340))
            drawStar(Offset(w * 0.57f, cy), h * 0.08f, Color.White, 8)
        }
        FlagEmblem.PK_CRESCENT_STAR -> {
            drawCrescent(Offset(w * 0.62f, cy), h * 0.24f, h * 0.21f, h * 0.07f, Color.White, Color(0xFF01411C))
            drawStar(Offset(w * 0.72f, h * 0.36f), h * 0.11f, Color.White, 5)
        }
        FlagEmblem.DZ_CRESCENT_STAR -> {
            val r = h * 0.24f
            drawArc(
                color = Color(0xFFD21034),
                startAngle = 42f,
                sweepAngle = 276f,
                useCenter = false,
                topLeft = Offset(cx - r, cy - r),
                size = Size(r * 2f, r * 2f),
                style = Stroke(width = h * 0.085f)
            )
            drawStar(Offset(w * 0.56f, cy), h * 0.12f, Color(0xFFD21034), 5)
        }
        FlagEmblem.TN_CRESCENT_STAR -> {
            drawCircle(Color.White, h * 0.28f, Offset(cx, cy))
            drawCrescent(Offset(cx, cy), h * 0.19f, h * 0.15f, h * 0.055f, Color(0xFFE70013), Color.White)
            drawStar(Offset(w * 0.54f, cy), h * 0.095f, Color(0xFFE70013), 5)
        }
        FlagEmblem.LY_CRESCENT_STAR -> {
            drawCrescent(Offset(w * 0.48f, cy), h * 0.16f, h * 0.135f, h * 0.04f, Color.White, Color(0xFF141414))
            drawStar(Offset(w * 0.58f, cy), h * 0.07f, Color.White, 5)
        }
        FlagEmblem.MR_CRESCENT_STAR -> {
            drawCircle(Color(0xFFFFD700), h * 0.19f, Offset(cx, cy * 1.05f))
            drawCircle(Color(0xFF00A95C), h * 0.18f, Offset(cx, cy * 0.88f))
            drawStar(Offset(cx, h * 0.39f), h * 0.09f, Color(0xFFFFD700), 5)
        }
        FlagEmblem.MV_CRESCENT -> {
            drawRect(Color(0xFF007E3A), Offset(w * 0.16f, h * 0.20f), Size(w * 0.68f, h * 0.60f))
            drawCrescent(Offset(w * 0.52f, cy), h * 0.19f, h * 0.16f, h * 0.06f, Color.White, Color(0xFF007E3A))
        }
        FlagEmblem.KM_CRESCENT -> {
            drawCrescent(Offset(w * 0.15f, cy), h * 0.19f, h * 0.16f, h * 0.05f, Color.White, Color(0xFF3D8E33))
        }
        FlagEmblem.SG_CRESCENT_STARS -> {
            drawCrescent(Offset(w * 0.22f, h * 0.25f), h * 0.16f, h * 0.135f, h * 0.05f, Color.White, Color(0xFFEF3340))
            for (i in 0 until 5) {
                val a = (-90 + i * 72) * PI / 180.0
                drawStar(Offset(w * 0.30f + cos(a).toFloat() * h * 0.11f, h * 0.25f + sin(a).toFloat() * h * 0.11f), h * 0.036f, Color.White, 5)
            }
        }
        FlagEmblem.MY_CRESCENT_STAR -> {
            drawCrescent(Offset(w * 0.21f, h * 0.29f), h * 0.17f, h * 0.145f, h * 0.045f, Color(0xFFFFCC00), Color(0xFF010066))
            drawStar(Offset(w * 0.33f, h * 0.29f), h * 0.11f, Color(0xFFFFCC00), 10)
        }
        FlagEmblem.UZ_CRESCENT_STARS -> {
            drawCrescent(Offset(w * 0.16f, h * 0.16f), h * 0.10f, h * 0.085f, h * 0.03f, Color.White, Color(0xFF0099B5))
            for (r in 0..2) for (c in 0..3) {
                drawCircle(Color.White, h * 0.022f, Offset(w * (0.28f + c * 0.055f), h * (0.09f + r * 0.065f)))
            }
        }
        FlagEmblem.TM_CRESCENT_STARS -> {
            drawRect(Color(0xFF7D1B2A), Offset(w * 0.10f, 0f), Size(w * 0.17f, h))
            drawCrescent(Offset(w * 0.42f, h * 0.26f), h * 0.15f, h * 0.13f, h * 0.04f, Color.White, Color(0xFF00843D))
        }
        FlagEmblem.CENTER_CIRCLE_RED -> drawCircle(Color(0xFFBC002D), h * 0.30f, Offset(cx, cy))
        FlagEmblem.CENTER_CIRCLE_RED_OFFSET -> drawCircle(Color(0xFFF42A41), h * 0.30f, Offset(w * 0.45f, cy))
        FlagEmblem.CENTER_CIRCLE_YELLOW -> drawCircle(Color(0xFFFFDE00), h * 0.28f, Offset(w * 0.46f, cy))
        FlagEmblem.CENTER_CIRCLE_WHITE -> {
            drawCircle(Color.White, h * 0.20f, Offset(w * 0.34f, cy))
            drawStar(Offset(w * 0.34f, cy), h * 0.17f, Color(0xFFED1C27), 5)
        }
        FlagEmblem.US_STARS -> {
            val cw = w * 0.42f
            val ch = h * 0.54f
            for (row in 0 until 5) {
                val cols = if (row % 2 == 0) 6 else 5
                val stepX = cw / (cols + 1f)
                val py = ch * (row + 1f) / 6f
                for (col in 0 until cols) {
                    drawCircle(Color.White, min(w, h) * 0.025f, Offset(stepX * (col + 1f), py))
                }
            }
        }
        FlagEmblem.CN_STARS -> {
            drawStar(Offset(w * 0.17f, h * 0.26f), h * 0.15f, Color(0xFFFFDE00), 5)
            listOf(0.32f to 0.12f, 0.38f to 0.22f, 0.38f to 0.35f, 0.32f to 0.45f).forEach { (fx, fy) ->
                drawStar(Offset(w * fx, h * fy), h * 0.055f, Color(0xFFFFDE00), 5)
            }
        }
        FlagEmblem.KR_TAEGEUK -> {
            val r = h * 0.24f
            drawCircle(Color(0xFFCD2E3A), r, Offset(cx, cy))
            drawArc(Color(0xFF0047A0), 0f, 180f, true, Offset(cx - r, cy - r), Size(r * 2f, r * 2f))
            drawCircle(Color(0xFFCD2E3A), r * 0.5f, Offset(cx - r * 0.5f, cy))
            drawCircle(Color(0xFF0047A0), r * 0.5f, Offset(cx + r * 0.5f, cy))
            // Corner trigram bars
            listOf(
                Offset(w * 0.22f, h * 0.24f), Offset(w * 0.78f, h * 0.24f),
                Offset(w * 0.22f, h * 0.76f), Offset(w * 0.78f, h * 0.76f)
            ).forEach { pt ->
                drawRect(Color(0xFF141414), Offset(pt.x - w * 0.045f, pt.y - h * 0.04f), Size(w * 0.09f, h * 0.03f))
                drawRect(Color(0xFF141414), Offset(pt.x - w * 0.045f, pt.y + h * 0.015f), Size(w * 0.09f, h * 0.03f))
            }
        }
        FlagEmblem.CA_MAPLE_LEAF -> {
            val leaf = Path().apply {
                moveTo(cx, h * 0.18f)
                lineTo(cx + w * 0.04f, h * 0.34f); lineTo(cx + w * 0.10f, h * 0.30f)
                lineTo(cx + w * 0.07f, h * 0.44f); lineTo(cx + w * 0.15f, h * 0.46f)
                lineTo(cx + w * 0.07f, h * 0.62f); lineTo(cx + w * 0.02f, h * 0.60f)
                lineTo(cx + w * 0.015f, h * 0.80f); lineTo(cx - w * 0.015f, h * 0.80f)
                lineTo(cx - w * 0.02f, h * 0.60f); lineTo(cx - w * 0.07f, h * 0.62f)
                lineTo(cx - w * 0.15f, h * 0.46f); lineTo(cx - w * 0.07f, h * 0.44f)
                lineTo(cx - w * 0.10f, h * 0.30f); lineTo(cx - w * 0.04f, h * 0.34f)
                close()
            }
            drawPath(leaf, Color(0xFFD80621))
        }
        FlagEmblem.IN_CHAKRA -> {
            val r = h * 0.13f
            drawCircle(Color(0xFF000080), r, Offset(cx, cy), style = Stroke(width = h * 0.028f))
            for (i in 0 until 12) {
                val a = (i * 30) * PI / 180.0
                drawLine(
                    Color(0xFF000080),
                    Offset(cx, cy),
                    Offset(cx + cos(a).toFloat() * r, cy + sin(a).toFloat() * r),
                    strokeWidth = h * 0.014f
                )
            }
        }
        FlagEmblem.BR_DIAMOND_GLOBE -> {
            val diamond = Path().apply {
                moveTo(cx, h * 0.14f); lineTo(w * 0.86f, cy); lineTo(cx, h * 0.86f); lineTo(w * 0.14f, cy); close()
            }
            drawPath(diamond, Color(0xFFFFDF00))
            drawCircle(Color(0xFF002776), h * 0.22f, Offset(cx, cy))
            drawLine(Color.White, Offset(cx - h * 0.21f, cy - h * 0.03f), Offset(cx + h * 0.21f, cy + h * 0.05f), strokeWidth = h * 0.045f)
        }
        FlagEmblem.VN_STAR -> drawStar(Offset(cx, cy), h * 0.28f, Color(0xFFFFCD00), 5)
        FlagEmblem.MA_STAR -> drawStar(Offset(cx, cy), h * 0.20f, Color(0xFF006233), 5, strokeOnly = true)
        FlagEmblem.SO_STAR -> drawStar(Offset(cx, cy), h * 0.24f, Color.White, 5)
        FlagEmblem.GH_STAR, FlagEmblem.GW_STAR -> drawStar(Offset(if (emblem == FlagEmblem.GW_STAR) w * 0.17f else cx, cy), h * 0.16f, Color(0xFF141414), 5)
        FlagEmblem.CM_STAR -> drawStar(Offset(cx, cy), h * 0.16f, Color(0xFFFCD116), 5)
        FlagEmblem.SN_STAR -> drawStar(Offset(cx, cy), h * 0.16f, Color(0xFF00853F), 5)
        FlagEmblem.BF_STAR -> drawStar(Offset(cx, cy), h * 0.16f, Color(0xFFFCD116), 5)
        FlagEmblem.MM_STAR -> drawStar(Offset(cx, cy), h * 0.29f, Color.White, 5)
        FlagEmblem.CU_STAR, FlagEmblem.PR_STAR -> drawStar(Offset(w * 0.16f, cy), h * 0.16f, Color.White, 5)
        FlagEmblem.CL_STAR -> drawStar(Offset(w * 0.165f, h * 0.25f), h * 0.13f, Color.White, 5)
        FlagEmblem.LR_STAR -> drawStar(Offset(w * 0.18f, h * 0.23f), h * 0.13f, Color.White, 5)
        FlagEmblem.TG_STAR -> drawStar(Offset(w * 0.19f, h * 0.30f), h * 0.16f, Color.White, 5)
        FlagEmblem.SS_STAR -> drawStar(Offset(w * 0.15f, cy), h * 0.14f, Color(0xFFFCDD09), 5)
        FlagEmblem.TL_STAR -> drawStar(Offset(w * 0.12f, cy), h * 0.13f, Color.White, 5)
        FlagEmblem.DJ_STAR -> drawStar(Offset(w * 0.16f, cy), h * 0.12f, Color(0xFFD7141A), 5)
        FlagEmblem.JO_STAR -> drawStar(Offset(w * 0.15f, cy), h * 0.11f, Color.White, 7)
        FlagEmblem.CD_STAR -> drawStar(Offset(w * 0.20f, h * 0.25f), h * 0.15f, Color(0xFFF7D618), 5)
        FlagEmblem.MZ_STAR -> drawStar(Offset(w * 0.16f, cy), h * 0.16f, Color(0xFFFCE100), 5)
        FlagEmblem.ZW_STAR -> drawStar(Offset(w * 0.15f, cy), h * 0.16f, Color(0xFFD40000), 5)
        FlagEmblem.CF_STAR -> {
            drawRect(Color(0xFFD21034), Offset(w * 0.42f, 0f), Size(w * 0.16f, h))
            drawStar(Offset(w * 0.14f, h * 0.14f), h * 0.09f, Color(0xFFFFCE00), 5)
        }
        FlagEmblem.GR_CROSS_CANTON -> {
            val cw = w * 0.38f
            val ch = h * (5f / 9f)
            drawRect(Color(0xFF0D5EAF), Offset.Zero, Size(cw, ch))
            drawRect(Color.White, Offset(cw * 0.39f, 0f), Size(cw * 0.22f, ch))
            drawRect(Color.White, Offset(0f, ch * 0.39f), Size(cw, ch * 0.22f))
        }
        FlagEmblem.IL_STAR_OF_DAVID -> {
            val r = h * 0.16f
            val t1 = Path().apply {
                moveTo(cx, cy - r); lineTo(cx + r * 0.87f, cy + r * 0.5f); lineTo(cx - r * 0.87f, cy + r * 0.5f); close()
            }
            val t2 = Path().apply {
                moveTo(cx, cy + r); lineTo(cx + r * 0.87f, cy - r * 0.5f); lineTo(cx - r * 0.87f, cy - r * 0.5f); close()
            }
            drawPath(t1, Color(0xFF0038B8), style = Stroke(width = h * 0.032f))
            drawPath(t2, Color(0xFF0038B8), style = Stroke(width = h * 0.032f))
        }
        FlagEmblem.CH_PLUS -> {
            drawRect(Color.White, Offset(cx - h * 0.10f, h * 0.20f), Size(h * 0.20f, h * 0.60f))
            drawRect(Color.White, Offset(cx - h * 0.30f, cy - h * 0.10f), Size(h * 0.60f, h * 0.20f))
        }
        FlagEmblem.TO_PLUS -> {
            val ccx = w * 0.21f
            val ccy = h * 0.25f
            drawRect(Color(0xFFC10000), Offset(ccx - h * 0.055f, ccy - h * 0.16f), Size(h * 0.11f, h * 0.32f))
            drawRect(Color(0xFFC10000), Offset(ccx - h * 0.16f, ccy - h * 0.055f), Size(h * 0.32f, h * 0.11f))
        }
        FlagEmblem.LB_CEDAR -> {
            val tree = Path().apply {
                moveTo(cx, h * 0.29f); lineTo(cx + w * 0.10f, h * 0.62f); lineTo(cx - w * 0.10f, h * 0.62f); close()
            }
            drawPath(tree, Color(0xFF00A859))
            drawRect(Color(0xFF00A859), Offset(cx - w * 0.02f, h * 0.61f), Size(w * 0.04f, h * 0.10f))
        }
        FlagEmblem.AR_SUN -> drawCircle(Color(0xFFF6B40E), h * 0.12f, Offset(cx, cy))
        FlagEmblem.UY_SUN -> drawStar(Offset(w * 0.20f, h * 0.27f), h * 0.16f, Color(0xFFFCD116), 12)
        FlagEmblem.KZ_SUN -> drawStar(Offset(cx, cy), h * 0.18f, Color(0xFFFFEC2D), 12)
        FlagEmblem.KG_SUN -> {
            drawStar(Offset(cx, cy), h * 0.27f, Color(0xFFFFEF00), 14)
            drawCircle(Color(0xFFE8112D), h * 0.14f, Offset(cx, cy))
            drawCircle(Color(0xFFFFEF00), h * 0.11f, Offset(cx, cy))
        }
        FlagEmblem.MK_SUN -> {
            val sun = Color(0xFFFFE600)
            for (i in 0 until 8) {
                val a = (i * 45) * PI / 180.0
                drawLine(sun, Offset(cx, cy), Offset(cx + cos(a).toFloat() * w * 0.6f, cy + sin(a).toFloat() * h * 0.6f), strokeWidth = h * 0.09f)
            }
            drawCircle(sun, h * 0.17f, Offset(cx, cy))
        }
        FlagEmblem.TW_SUN -> drawStar(Offset(w * 0.25f, h * 0.25f), h * 0.16f, Color.White, 12)
        FlagEmblem.EU_STARS -> {
            for (i in 0 until 12) {
                val a = (i * 30 - 90) * PI / 180.0
                drawCircle(Color(0xFFFFCC00), h * 0.038f, Offset(cx + cos(a).toFloat() * h * 0.31f, cy + sin(a).toFloat() * h * 0.31f))
            }
        }
        FlagEmblem.XK_MAP_STARS -> {
            val map = Path().apply {
                moveTo(cx, h * 0.30f); lineTo(cx + w * 0.14f, h * 0.50f); lineTo(cx + w * 0.04f, h * 0.78f)
                lineTo(cx - w * 0.12f, h * 0.62f); close()
            }
            drawPath(map, Color(0xFFD0A650))
            for (i in 0 until 6) {
                drawCircle(Color.White, h * 0.028f, Offset(w * (0.32f + i * 0.072f), h * 0.20f))
            }
        }
        FlagEmblem.BA_TRIANGLE_STARS -> {
            val tri = Path().apply {
                moveTo(w * 0.26f, 0f); lineTo(w * 0.76f, 0f); lineTo(w * 0.76f, h); close()
            }
            drawPath(tri, Color(0xFFFECB00))
            for (i in 0 until 6) {
                drawStar(Offset(w * (0.20f + i * 0.092f), h * (0.09f + i * 0.16f)), h * 0.055f, Color.White, 5)
            }
        }
        FlagEmblem.GE_CROSSES -> {
            listOf(0.22f to 0.22f, 0.78f to 0.22f, 0.22f to 0.78f, 0.78f to 0.78f).forEach { (fx, fy) ->
                drawRect(Color(0xFFFF0000), Offset(w * fx - h * 0.028f, h * fy - h * 0.09f), Size(h * 0.056f, h * 0.18f))
                drawRect(Color(0xFFFF0000), Offset(w * fx - h * 0.09f, h * fy - h * 0.028f), Size(h * 0.18f, h * 0.056f))
            }
        }
        FlagEmblem.ES_CREST, FlagEmblem.PT_CREST, FlagEmblem.MX_CREST, FlagEmblem.EC_CREST,
        FlagEmblem.CR_CREST, FlagEmblem.NI_CREST, FlagEmblem.SV_CREST, FlagEmblem.GT_CREST,
        FlagEmblem.HR_CHECK, FlagEmblem.RS_CREST, FlagEmblem.SK_CREST, FlagEmblem.SI_CREST,
        FlagEmblem.MD_CREST, FlagEmblem.ME_CREST, FlagEmblem.AD_CREST, FlagEmblem.SM_CREST,
        FlagEmblem.HT_CREST, FlagEmblem.BZ_CREST -> {
            val ex = when (emblem) {
                FlagEmblem.ES_CREST -> w * 0.30f
                FlagEmblem.PT_CREST -> w * 0.40f
                FlagEmblem.SK_CREST, FlagEmblem.SI_CREST -> w * 0.28f
                else -> cx
            }
            val ec = when (emblem) {
                FlagEmblem.PT_CREST, FlagEmblem.ME_CREST -> Color(0xFFFFD100)
                FlagEmblem.HR_CHECK -> Color(0xFFDC143C)
                FlagEmblem.MX_CREST -> Color(0xFF7B5028)
                else -> Color(0xFFC8102E)
            }
            drawCircle(ec, h * 0.14f, Offset(ex, cy))
            drawCircle(Color(0xFFFFD100), h * 0.08f, Offset(ex, cy))
        }
        FlagEmblem.EG_CREST, FlagEmblem.SA_SWORD, FlagEmblem.IR_EMBLEM, FlagEmblem.IQ_SCRIPT -> {
            val c = when (emblem) {
                FlagEmblem.SA_SWORD -> Color.White
                FlagEmblem.IQ_SCRIPT -> Color(0xFF007A3D)
                FlagEmblem.IR_EMBLEM -> Color(0xFFDA0000)
                else -> Color(0xFFC09300)
            }
            drawRect(c, Offset(cx - w * 0.16f, cy - h * 0.045f), Size(w * 0.32f, h * 0.09f))
        }
        FlagEmblem.AU_STARS, FlagEmblem.NZ_STARS -> {
            val col = if (emblem == FlagEmblem.AU_STARS) Color.White else Color(0xFFCC142B)
            listOf(0.75f to 0.24f, 0.85f to 0.44f, 0.75f to 0.76f, 0.65f to 0.48f).forEach { (fx, fy) ->
                drawStar(Offset(w * fx, h * fy), h * 0.065f, col, 5)
            }
            if (emblem == FlagEmblem.AU_STARS) {
                drawStar(Offset(w * 0.25f, h * 0.75f), h * 0.11f, Color.White, 7)
            }
        }
        FlagEmblem.CY_ISLAND -> {
            drawCircle(Color(0xFFD57800), h * 0.16f, Offset(cx, h * 0.44f))
            drawLine(Color(0xFF4E5B31), Offset(w * 0.34f, h * 0.72f), Offset(w * 0.66f, h * 0.72f), strokeWidth = h * 0.05f)
        }
        FlagEmblem.AL_EAGLE -> {
            drawStar(Offset(cx, cy), h * 0.23f, Color(0xFF141414), 6)
        }
        FlagEmblem.SY_TWO_STARS -> {
            drawStar(Offset(w * 0.34f, cy), h * 0.09f, Color(0xFF007A3D), 5)
            drawStar(Offset(w * 0.66f, cy), h * 0.09f, Color(0xFF007A3D), 5)
        }
        FlagEmblem.PA_STARS -> {
            drawStar(Offset(w * 0.25f, h * 0.25f), h * 0.12f, Color(0xFF005293), 5)
            drawStar(Offset(w * 0.75f, h * 0.75f), h * 0.12f, Color(0xFFD21034), 5)
        }
        FlagEmblem.DO_CROSS_WHITE -> {
            drawRect(Color.White, Offset(cx - w * 0.08f, 0f), Size(w * 0.16f, h))
            drawRect(Color.White, Offset(0f, cy - h * 0.13f), Size(w, h * 0.26f))
        }
        FlagEmblem.GL_CIRCLE -> {
            val r = h * 0.30f
            drawArc(Color(0xFFD00C33), 180f, 180f, true, Offset(w * 0.36f - r, cy - r), Size(r * 2f, r * 2f))
            drawArc(Color.White, 0f, 180f, true, Offset(w * 0.36f - r, cy - r), Size(r * 2f, r * 2f))
        }
        FlagEmblem.HN_FIVE_STARS -> {
            listOf(0.36f to 0.43f, 0.64f to 0.43f, 0.50f to 0.50f, 0.36f to 0.57f, 0.64f to 0.57f).forEach { (fx, fy) ->
                drawCircle(Color(0xFF00BCE4), h * 0.036f, Offset(w * fx, h * fy))
            }
        }
        FlagEmblem.PH_SUN_STARS -> {
            drawCircle(Color(0xFFFCD116), h * 0.11f, Offset(w * 0.14f, cy))
            drawStar(Offset(w * 0.07f, h * 0.18f), h * 0.045f, Color(0xFFFCD116), 5)
            drawStar(Offset(w * 0.07f, h * 0.82f), h * 0.045f, Color(0xFFFCD116), 5)
            drawStar(Offset(w * 0.31f, cy), h * 0.045f, Color(0xFFFCD116), 5)
        }
        FlagEmblem.SC_RAYS -> {
            drawPath(Path().apply { moveTo(0f, h); lineTo(0f, 0f); lineTo(w * 0.33f, 0f); close() }, Color(0xFF003F87))
            drawPath(Path().apply { moveTo(0f, h); lineTo(w * 0.33f, 0f); lineTo(w * 0.66f, 0f); close() }, Color(0xFFFCD856))
            drawPath(Path().apply { moveTo(0f, h); lineTo(w * 0.66f, 0f); lineTo(w, 0f); lineTo(w, h * 0.33f); close() }, Color(0xFFD62828))
            drawPath(Path().apply { moveTo(0f, h); lineTo(w, h * 0.33f); lineTo(w, h * 0.66f); close() }, Color.White)
            drawPath(Path().apply { moveTo(0f, h); lineTo(w, h * 0.66f); lineTo(w, h); close() }, Color(0xFF007A3D))
        }
        FlagEmblem.LC_TRIANGLE -> {
            drawPath(Path().apply { moveTo(cx, h * 0.12f); lineTo(w * 0.68f, h * 0.88f); lineTo(w * 0.32f, h * 0.88f); close() }, Color.White)
            drawPath(Path().apply { moveTo(cx, h * 0.22f); lineTo(w * 0.64f, h * 0.88f); lineTo(w * 0.36f, h * 0.88f); close() }, Color(0xFF141414))
            drawPath(Path().apply { moveTo(cx, h * 0.50f); lineTo(w * 0.68f, h * 0.88f); lineTo(w * 0.32f, h * 0.88f); close() }, Color(0xFFFCD116))
        }
        FlagEmblem.AG_SUN -> {
            drawRect(Color(0xFF141414), Offset.Zero, Size(w, h * 0.38f))
            drawCircle(Color(0xFFFCD116), h * 0.18f, Offset(cx, h * 0.38f))
            drawRect(Color(0xFF0072C6), Offset(0f, h * 0.38f), Size(w, h * 0.24f))
            drawRect(Color.White, Offset(0f, h * 0.62f), Size(w, h * 0.38f))
            drawPath(Path().apply { moveTo(0f, 0f); lineTo(cx, h); lineTo(0f, h); close() }, Color(0xFFCE1126))
            drawPath(Path().apply { moveTo(w, 0f); lineTo(cx, h); lineTo(w, h); close() }, Color(0xFFCE1126))
        }
        FlagEmblem.ST_STARS -> {
            drawStar(Offset(w * 0.55f, cy), h * 0.10f, Color(0xFF141414), 5)
            drawStar(Offset(w * 0.74f, cy), h * 0.10f, Color(0xFF141414), 5)
        }
        FlagEmblem.CV_STARS -> {
            for (i in 0 until 10) {
                val a = (i * 36) * PI / 180.0
                drawCircle(Color(0xFFF7D116), h * 0.032f, Offset(w * 0.38f + cos(a).toFloat() * h * 0.20f, h * 0.62f + sin(a).toFloat() * h * 0.20f))
            }
        }
        FlagEmblem.CW_STARS -> {
            drawStar(Offset(w * 0.14f, h * 0.18f), h * 0.06f, Color.White, 5)
            drawStar(Offset(w * 0.24f, h * 0.29f), h * 0.09f, Color.White, 5)
        }
        FlagEmblem.AW_STAR -> {
            drawRect(Color(0xFFF9E11E), Offset(0f, h * 0.64f), Size(w, h * 0.06f))
            drawRect(Color(0xFFF9E11E), Offset(0f, h * 0.76f), Size(w, h * 0.06f))
            drawStar(Offset(w * 0.16f, h * 0.22f), h * 0.12f, Color(0xFFD21034), 4)
        }
        FlagEmblem.GD_STARS -> {
            drawRect(Color(0xFFCE1126), Offset.Zero, Size(w, h), style = Stroke(width = h * 0.18f))
            drawPath(Path().apply { moveTo(0f, 0f); lineTo(w, 0f); lineTo(cx, cy); close() }, Color(0xFFFCD116))
            drawPath(Path().apply { moveTo(0f, h); lineTo(w, h); lineTo(cx, cy); close() }, Color(0xFFFCD116))
            drawCircle(Color(0xFFCE1126), h * 0.13f, Offset(cx, cy))
            drawStar(Offset(cx, cy), h * 0.10f, Color(0xFFFCD116), 5)
        }
        FlagEmblem.UN_GLOBE -> {
            val r = h * 0.29f
            drawCircle(Color.White, r, Offset(cx, cy), style = Stroke(width = h * 0.055f))
            drawLine(Color.White, Offset(cx - r, cy), Offset(cx + r, cy), strokeWidth = h * 0.04f)
            drawLine(Color.White, Offset(cx, cy - r), Offset(cx, cy + r), strokeWidth = h * 0.04f)
        }
        else -> {
            // Subtle crisp emblem fallback for minor territories/shields
            drawCircle(Color(0xFFFFD100), h * 0.11f, Offset(cx, cy))
        }
    }
}

private fun DrawScope.drawCrescent(
    center: Offset,
    outerR: Float,
    innerR: Float,
    offsetX: Float,
    crescentColor: Color,
    cutColor: Color,
    cutWhite: Boolean = true
) {
    drawCircle(crescentColor, outerR, center)
    if (cutWhite) {
        drawCircle(cutColor, innerR, Offset(center.x + offsetX, center.y))
    }
}

private fun DrawScope.drawStar(
    center: Offset,
    radius: Float,
    color: Color,
    points: Int,
    rotationDeg: Float = -90f,
    strokeOnly: Boolean = false
) {
    val innerR = radius * 0.40f
    val path = Path()
    val total = points * 2
    for (i in 0 until total) {
        val r = if (i % 2 == 0) radius else innerR
        val angle = (rotationDeg + i * (360f / total)) * PI / 180.0
        val px = center.x + cos(angle).toFloat() * r
        val py = center.y + sin(angle).toFloat() * r
        if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
    }
    path.close()
    if (strokeOnly) {
        drawPath(path, color, style = Stroke(width = radius * 0.22f))
    } else {
        drawPath(path, color)
    }
}

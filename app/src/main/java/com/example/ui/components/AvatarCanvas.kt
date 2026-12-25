package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.i18n.LocalizedStrings
import com.example.model.AccessoryStyle
import com.example.model.AvatarConfig
import com.example.model.AvatarGender
import com.example.model.EyeStyle
import com.example.model.HairStyle

val SKIN_SWATCHES = listOf(
    0xFFFDF0E2, 0xFFF5D0B0, 0xFFF1C27D, 0xFFE5B887,
    0xFFD9A679, 0xFFC68642, 0xFFA46434, 0xFF7B4A27, 0xFF4F2E1A
)
val HAIR_SWATCHES = listOf(
    0xFF1A1A1E, 0xFF2C1B18, 0xFF4E3629, 0xFF6B4226,
    0xFF8C5319, 0xFFB8860B, 0xFFD9A441, 0xFFE6C27A,
    0xFFEA580C, 0xFFDC2626, 0xFF9F1239, 0xFFA52A2A,
    0xFF15803D, 0xFF16A34A, 0xFF0D9488, 0xFF0284C7,
    0xFF2563EB, 0xFF4F46E5, 0xFF7C3AED, 0xFFDB2777,
    0xFFF472B6, 0xFF64748B, 0xFF94A3B8, 0xFFE2E8F0
)
val EYE_SWATCHES = listOf(
    0xFF221A14, 0xFF4E3629, 0xFF7C4D25, 0xFF3B6E8C,
    0xFF2563EB, 0xFF0EA5E9, 0xFF2F6F4E, 0xFF16A34A,
    0xFF6B7280, 0xFF7C3AED, 0xFFD97706, 0xFF0D9488
)
val SHIRT_SWATCHES = listOf(
    0xFF18181B, 0xFF1E293B, 0xFF334155, 0xFF475569,
    0xFF2563EB, 0xFF0284C7, 0xFF0D9488, 0xFF1D6F5E,
    0xFF16A34A, 0xFF65A30D, 0xFFCA8A04, 0xFFEA580C,
    0xFFDC2626, 0xFF9F1239, 0xFF7C3AED, 0xFF9333EA,
    0xFFDB2777, 0xFF78350F, 0xFF94A3B8, 0xFFE2E8F0
)

@Composable
fun AvatarPortrait(
    config: AvatarConfig,
    modifier: Modifier = Modifier,
    size: Dp = 72.dp,
    borderColor: Color = Color(0xFF7D828C),
    backgroundTint: Color = Color(0xFFE6E8EC)
) {
    val skin = Color(config.skinColorHex)
    val skinLight = liftColor(skin, 0.20f)
    val skinShade = shadeColor(skin, 0.80f)
    val skinDeep = shadeColor(skin, 0.66f)
    val hair = Color(config.hairColorHex)
    val eyeColor = Color(config.eyeColorHex)
    val shirt = Color(config.shirtColorHex)
    val shirtDark = shadeColor(shirt, 0.72f)
    val shirtLight = liftColor(shirt, 0.14f)
    val isFemale = config.gender == AvatarGender.FEMALE

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(backgroundTint)
            .border(2.dp, borderColor, CircleShape)
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = this.size.width; val h = this.size.height; val cx = w * 0.5f
            // Soft studio backdrop vignette
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(liftColor(backgroundTint, 0.35f), backgroundTint, shadeColor(backgroundTint, 0.86f)),
                    center = Offset(cx, h * 0.34f),
                    radius = w * 0.78f
                )
            )

            // Back hair layer
            drawHairBackLayer(config.hairStyle, hair, w, h, cx, isThumbnail = false)

            // Sculpted shoulders & shaded shirt
            val shoulderTop = h * 0.69f
            val shirtSpread = if (isFemale) 0.14f else 0.10f
            val shirtPath = Path().apply {
                moveTo(w * 0.06f, h * 1.05f)
                quadraticTo(w * shirtSpread, shoulderTop, cx, shoulderTop)
                quadraticTo(w * (1f - shirtSpread), shoulderTop, w * 0.94f, h * 1.05f)
                close()
            }
            drawPath(
                shirtPath,
                brush = Brush.linearGradient(
                    colors = listOf(shirtLight, shirt, shirtDark),
                    start = Offset(w * 0.25f, shoulderTop),
                    end = Offset(w * 0.80f, h * 1.02f)
                )
            )
            // Subtle shirt fabric fold shadows
            drawLine(shirtDark.copy(alpha = 0.42f), Offset(w * 0.27f, h * 0.76f), Offset(w * 0.22f, h * 0.98f), w * 0.018f, StrokeCap.Round)
            drawLine(shirtDark.copy(alpha = 0.42f), Offset(w * 0.73f, h * 0.76f), Offset(w * 0.78f, h * 0.98f), w * 0.018f, StrokeCap.Round)
            // Collar rim shadow
            drawArc(Color.Black.copy(alpha = 0.18f), 15f, 150f, false, Offset(w * 0.35f, h * 0.655f), Size(w * 0.30f, h * 0.145f), style = Stroke(w * 0.032f, cap = StrokeCap.Round))
            drawArc(Color.White.copy(alpha = 0.22f), 20f, 140f, false, Offset(w * 0.36f, h * 0.642f), Size(w * 0.28f, h * 0.135f), style = Stroke(w * 0.020f, cap = StrokeCap.Round))

            // Neck with anatomical shading & cast shadow beneath chin
            drawRoundRect(
                brush = Brush.horizontalGradient(listOf(skinShade, skin, skinShade), cx - w * 0.095f, cx + w * 0.095f),
                topLeft = Offset(cx - w * 0.09f, h * 0.56f),
                size = Size(w * 0.18f, h * 0.18f),
                cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
            )
            drawOval(
                brush = Brush.verticalGradient(listOf(skinDeep.copy(alpha = 0.55f), Color.Transparent)),
                topLeft = Offset(cx - w * 0.095f, h * 0.58f),
                size = Size(w * 0.19f, h * 0.085f)
            )

            // Neck accessories (scarf / tie / choker)
            if (config.accessory == AccessoryStyle.CHOKER) {
                drawRoundRect(Color(0xFF18181B), Offset(cx - w * 0.095f, h * 0.635f), Size(w * 0.19f, h * 0.034f), CornerRadius(w * 0.015f))
                drawCircle(Color(0xFFE5E7EB), w * 0.018f, Offset(cx, h * 0.652f))
            }
            if (config.accessory == AccessoryStyle.SCARF) {
                drawRoundRect(Brush.verticalGradient(listOf(Color(0xFF525866), Color(0xFF343942))), Offset(w * 0.30f, h * 0.63f), Size(w * 0.40f, h * 0.105f), CornerRadius(w * 0.05f))
                drawRoundRect(Brush.verticalGradient(listOf(Color(0xFF454B57), Color(0xFF282C34))), Offset(w * 0.55f, h * 0.68f), Size(w * 0.105f, h * 0.23f), CornerRadius(w * 0.03f))
                drawLine(Color.White.copy(alpha = 0.16f), Offset(w * 0.34f, h * 0.66f), Offset(w * 0.66f, h * 0.66f), w * 0.014f, StrokeCap.Round)
            }
            if (config.accessory == AccessoryStyle.TIE) {
                drawPath(Path().apply {
                    moveTo(cx - w * 0.095f, h * 0.685f); lineTo(cx + w * 0.095f, h * 0.685f)
                    lineTo(cx, h * 0.785f); close()
                }, Color(0xFFF3F4F6))
                drawPath(Path().apply {
                    moveTo(cx - w * 0.042f, h * 0.705f); lineTo(cx + w * 0.042f, h * 0.705f)
                    lineTo(cx + w * 0.058f, h * 0.945f); lineTo(cx, h * 1.015f); lineTo(cx - w * 0.058f, h * 0.945f); close()
                }, Brush.verticalGradient(listOf(Color(0xFF991B1B), Color(0xFF5B1010))))
                drawRoundRect(Color(0xFF7F1D1D), Offset(cx - w * 0.036f, h * 0.695f), Size(w * 0.072f, h * 0.055f), CornerRadius(w * 0.02f))
            }

            // Realistic ears with inner concha shadow
            listOf(w * 0.268f, w * 0.732f).forEach { ex ->
                drawOval(
                    brush = Brush.radialGradient(listOf(skin, skinShade), Offset(ex, h * 0.415f), w * 0.065f),
                    topLeft = Offset(ex - w * 0.045f, h * 0.365f),
                    size = Size(w * 0.090f, h * 0.115f)
                )
                drawOval(skinDeep.copy(alpha = 0.38f), Offset(ex - w * 0.022f, h * 0.39f), Size(w * 0.044f, h * 0.066f))
            }

            // Sculpted face with soft directional studio lighting
            val faceWidth = if (isFemale) w * 0.44f else w * 0.47f
            val faceLeft = cx - faceWidth / 2f
            val faceTop = h * 0.17f
            val faceHeight = h * 0.48f
            val faceRadius = faceWidth * (if (isFemale) 0.50f else 0.44f)
            drawRoundRect(
                brush = Brush.radialGradient(
                    colors = listOf(skinLight, skin, skinShade),
                    center = Offset(cx - w * 0.05f, h * 0.34f),
                    radius = w * 0.36f
                ),
                topLeft = Offset(faceLeft, faceTop),
                size = Size(faceWidth, faceHeight),
                cornerRadius = CornerRadius(faceRadius, faceRadius)
            )
            // Soft jawline contour shadow
            drawArc(
                color = skinDeep.copy(alpha = 0.24f),
                startAngle = 22f,
                sweepAngle = 136f,
                useCenter = false,
                topLeft = Offset(faceLeft + w * 0.015f, faceTop + faceHeight * 0.42f),
                size = Size(faceWidth - w * 0.03f, faceHeight * 0.57f),
                style = Stroke(w * 0.018f, cap = StrokeCap.Round)
            )
            // Soft diffused cheek blush (warmer & fuller for female, subtle healthy tone for male)
            val blushAlpha = if (isFemale) 0.28f else 0.12f
            listOf(w * 0.355f, w * 0.645f).forEach { bx ->
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFE06D75).copy(alpha = blushAlpha), Color.Transparent),
                        center = Offset(bx, h * 0.478f),
                        radius = w * 0.072f
                    ),
                    radius = w * 0.072f,
                    center = Offset(bx, h * 0.478f)
                )
            }

            // Front hair layer
            drawHairFrontLayer(config.hairStyle, hair, w, h, isThumbnail = false)

            // Contoured eyebrows & layered realistic eyes
            val eyeY = h * 0.41f; val lx = w * 0.40f; val rx = w * 0.60f
            val irisR = when (config.eyeStyle) { EyeStyle.WIDE -> w * 0.037f; EyeStyle.ALMOND -> w * 0.029f; else -> w * 0.032f }
            val browColor = if (config.hairStyle == HairStyle.BALD) Color(0xFF4A3B31) else shadeColor(hair, 0.85f)
            val browTilt = if (config.eyeStyle == EyeStyle.DETERMINED) h * 0.016f else 0f
            val browThick = if (isFemale) w * 0.015f else w * 0.022f

            // Curved natural eyebrows
            drawPath(Path().apply {
                moveTo(lx - w * 0.056f, eyeY - h * 0.062f - browTilt)
                quadraticTo(lx - w * 0.006f, eyeY - h * 0.086f, lx + w * 0.049f, eyeY - h * 0.064f + browTilt)
            }, browColor, style = Stroke(browThick, cap = StrokeCap.Round))
            drawPath(Path().apply {
                moveTo(rx - w * 0.049f, eyeY - h * 0.064f + browTilt)
                quadraticTo(rx + w * 0.006f, eyeY - h * 0.086f, rx + w * 0.056f, eyeY - h * 0.062f - browTilt)
            }, browColor, style = Stroke(browThick, cap = StrokeCap.Round))

            val irisEdge = shadeColor(eyeColor, 0.52f)
            val irisInner = liftColor(eyeColor, 0.30f)
            listOf(lx, rx).forEachIndexed { idx, ex ->
                // Subtle upper eyelid crease shadow
                drawArc(skinDeep.copy(alpha = 0.36f), 200f, 140f, false, Offset(ex - w * 0.048f, eyeY - h * 0.050f), Size(w * 0.096f, h * 0.040f), style = Stroke(w * 0.009f, cap = StrokeCap.Round))
                when (config.eyeStyle) {
                    EyeStyle.HAPPY -> {
                        drawArc(Color(0xFF1F1D1C), 192f, 156f, false, Offset(ex - w * 0.046f, eyeY - h * 0.020f), Size(w * 0.092f, h * 0.048f), style = Stroke(w * 0.023f, cap = StrokeCap.Round))
                    }
                    EyeStyle.OPEN_SMILE -> {
                        drawArc(Color(0xFF171514), 192f, 156f, false, Offset(ex - w * 0.047f, eyeY - h * 0.024f), Size(w * 0.094f, h * 0.046f), style = Stroke(w * 0.021f, cap = StrokeCap.Round))
                        drawCircle(Color.White.copy(alpha = 0.85f), w * 0.010f, Offset(ex - w * 0.022f, eyeY - h * 0.010f))
                        drawArc(skinDeep.copy(alpha = 0.28f), 196f, 148f, false, Offset(ex - w * 0.036f, eyeY + h * 0.008f), Size(w * 0.072f, h * 0.024f), style = Stroke(w * 0.008f, cap = StrokeCap.Round))
                    }
                    EyeStyle.SLEEPY -> {
                        val eh = h * 0.036f
                        drawOval(Brush.verticalGradient(listOf(Color(0xFFD5DAE1), Color.White), eyeY - eh / 2f, eyeY + eh / 2f), Offset(ex - w * 0.046f, eyeY - eh * 0.10f), Size(w * 0.092f, eh))
                        drawCircle(Brush.radialGradient(listOf(irisInner, eyeColor, irisEdge), Offset(ex, eyeY + eh * 0.35f), irisR * 0.82f), irisR * 0.78f, Offset(ex, eyeY + eh * 0.32f))
                        drawCircle(Color(0xFF0E0E10), irisR * 0.38f, Offset(ex, eyeY + eh * 0.32f))
                        drawCircle(Color.White, irisR * 0.17f, Offset(ex - irisR * 0.22f, eyeY + eh * 0.18f))
                        // Droopy upper lid covering top half
                        drawOval(skinShade, Offset(ex - w * 0.049f, eyeY - h * 0.030f), Size(w * 0.098f, h * 0.034f))
                        drawArc(Color(0xFF1A1716), 190f, 160f, false, Offset(ex - w * 0.048f, eyeY - h * 0.016f), Size(w * 0.096f, h * 0.030f), style = Stroke(w * 0.017f, cap = StrokeCap.Round))
                    }
                    EyeStyle.WINK -> {
                        if (idx == 0) {
                            drawArc(Color(0xFF1F1D1C), 192f, 156f, false, Offset(ex - w * 0.047f, eyeY - h * 0.018f), Size(w * 0.094f, h * 0.044f), style = Stroke(w * 0.022f, cap = StrokeCap.Round))
                            drawLine(Color(0xFF1F1D1C), Offset(ex - w * 0.044f, eyeY - h * 0.002f), Offset(ex - w * 0.058f, eyeY - h * 0.016f), w * 0.012f, StrokeCap.Round)
                        } else {
                            val eh = h * 0.056f
                            drawOval(Brush.verticalGradient(listOf(Color(0xFFD5DAE1), Color(0xFFFAFAFC), Color.White), eyeY - eh / 2f, eyeY + eh / 2f), Offset(ex - w * 0.046f, eyeY - eh / 2f), Size(w * 0.092f, eh))
                            drawCircle(Brush.radialGradient(listOf(irisInner, eyeColor, irisEdge), Offset(ex, eyeY + irisR * 0.10f), irisR * 1.05f), irisR, Offset(ex, eyeY))
                            drawCircle(irisEdge, irisR, Offset(ex, eyeY), style = Stroke(w * 0.005f))
                            drawCircle(Color(0xFF0B0C0E), irisR * 0.48f, Offset(ex, eyeY))
                            drawCircle(Color.White, irisR * 0.25f, Offset(ex - irisR * 0.30f, eyeY - irisR * 0.28f))
                            drawCircle(Color.White.copy(alpha = 0.80f), irisR * 0.11f, Offset(ex + irisR * 0.28f, eyeY + irisR * 0.26f))
                            drawArc(Color(0xFF171514), 192f, 156f, false, Offset(ex - w * 0.048f, eyeY - eh * 0.56f), Size(w * 0.096f, eh * 0.62f), style = Stroke(if (isFemale) w * 0.017f else w * 0.013f, cap = StrokeCap.Round))
                        }
                    }
                    EyeStyle.CAT -> {
                        val eh = h * 0.046f
                        val dir = if (idx == 0) -1f else 1f
                        drawOval(Brush.verticalGradient(listOf(Color(0xFFD5DAE1), Color.White), eyeY - eh / 2f, eyeY + eh / 2f), Offset(ex - w * 0.048f, eyeY - eh / 2f), Size(w * 0.096f, eh))
                        drawCircle(Brush.radialGradient(listOf(irisInner, eyeColor, irisEdge), Offset(ex, eyeY), irisR * 0.96f), irisR * 0.92f, Offset(ex, eyeY))
                        drawCircle(irisEdge, irisR * 0.92f, Offset(ex, eyeY), style = Stroke(w * 0.005f))
                        drawOval(Color(0xFF0B0C0E), Offset(ex - irisR * 0.26f, eyeY - irisR * 0.58f), Size(irisR * 0.52f, irisR * 1.16f))
                        drawCircle(Color.White, irisR * 0.21f, Offset(ex - irisR * 0.26f, eyeY - irisR * 0.26f))
                        drawArc(Color(0xFF141212), 190f, 160f, false, Offset(ex - w * 0.050f, eyeY - eh * 0.58f), Size(w * 0.100f, eh * 0.62f), style = Stroke(w * 0.018f, cap = StrokeCap.Round))
                        // Upturned winged outer corner
                        drawLine(Color(0xFF141212), Offset(ex + dir * w * 0.044f, eyeY - eh * 0.14f), Offset(ex + dir * w * 0.064f, eyeY - eh * 0.44f), w * 0.014f, StrokeCap.Round)
                    }
                    EyeStyle.HOODED -> {
                        val eh = h * 0.044f
                        drawOval(Brush.verticalGradient(listOf(Color(0xFFD2D7DF), Color.White), eyeY - eh / 2f, eyeY + eh / 2f), Offset(ex - w * 0.046f, eyeY - eh / 2f), Size(w * 0.092f, eh))
                        drawCircle(Brush.radialGradient(listOf(irisInner, eyeColor, irisEdge), Offset(ex, eyeY), irisR * 0.90f), irisR * 0.88f, Offset(ex, eyeY))
                        drawCircle(Color(0xFF0E0E10), irisR * 0.44f, Offset(ex, eyeY))
                        drawCircle(Color.White, irisR * 0.20f, Offset(ex - irisR * 0.26f, eyeY - irisR * 0.24f))
                        // Heavy soft hood lid fold
                        drawArc(skinDeep.copy(alpha = 0.58f), 196f, 148f, false, Offset(ex - w * 0.052f, eyeY - h * 0.036f), Size(w * 0.104f, h * 0.036f), style = Stroke(w * 0.018f, cap = StrokeCap.Round))
                        drawArc(Color(0xFF171514), 194f, 152f, false, Offset(ex - w * 0.048f, eyeY - eh * 0.52f), Size(w * 0.096f, eh * 0.46f), style = Stroke(w * 0.016f, cap = StrokeCap.Round))
                    }
                    EyeStyle.SPARKLE -> {
                        val eh = h * 0.066f
                        val bigR = irisR * 1.12f
                        drawOval(Brush.verticalGradient(listOf(Color(0xFFDCE1E8), Color(0xFFFAFAFC), Color.White), eyeY - eh / 2f, eyeY + eh / 2f), Offset(ex - w * 0.049f, eyeY - eh / 2f), Size(w * 0.098f, eh))
                        drawCircle(Brush.radialGradient(listOf(liftColor(eyeColor, 0.42f), eyeColor, irisEdge), Offset(ex, eyeY + bigR * 0.12f), bigR * 1.05f), bigR, Offset(ex, eyeY))
                        drawCircle(irisEdge, bigR, Offset(ex, eyeY), style = Stroke(w * 0.006f))
                        drawCircle(Color(0xFF0A0B0E), bigR * 0.46f, Offset(ex, eyeY))
                        // Starlight multi-glint highlights
                        drawCircle(Color.White, bigR * 0.28f, Offset(ex - bigR * 0.30f, eyeY - bigR * 0.28f))
                        drawCircle(Color.White.copy(alpha = 0.90f), bigR * 0.14f, Offset(ex + bigR * 0.30f, eyeY + bigR * 0.28f))
                        drawCircle(Color.White.copy(alpha = 0.72f), bigR * 0.09f, Offset(ex + bigR * 0.28f, eyeY - bigR * 0.26f))
                        drawArc(Color(0xFF171514), 190f, 160f, false, Offset(ex - w * 0.050f, eyeY - eh * 0.56f), Size(w * 0.100f, eh * 0.60f), style = Stroke(if (isFemale) w * 0.018f else w * 0.014f, cap = StrokeCap.Round))
                    }
                    EyeStyle.SERIOUS -> {
                        drawOval(Brush.verticalGradient(listOf(Color(0xFFDDE1E7), Color.White)), Offset(ex - w * 0.046f, eyeY - h * 0.020f), Size(w * 0.092f, h * 0.040f))
                        drawCircle(Brush.radialGradient(listOf(irisInner, eyeColor, irisEdge), Offset(ex, eyeY), irisR * 0.88f), irisR * 0.85f, Offset(ex, eyeY))
                        drawCircle(Color(0xFF0E0E10), irisR * 0.44f, Offset(ex, eyeY))
                        drawCircle(Color.White, irisR * 0.19f, Offset(ex - irisR * 0.25f, eyeY - irisR * 0.26f))
                        drawLine(Color(0xFF171514), Offset(ex - w * 0.049f, eyeY - h * 0.017f), Offset(ex + w * 0.049f, eyeY - h * 0.017f), w * 0.019f, StrokeCap.Round)
                    }
                    else -> {
                        val eh = if (config.eyeStyle == EyeStyle.WIDE) h * 0.068f else h * 0.054f
                        drawOval(
                            brush = Brush.verticalGradient(listOf(Color(0xFFD5DAE1), Color(0xFFFAFAFC), Color.White), eyeY - eh / 2f, eyeY + eh / 2f),
                            topLeft = Offset(ex - w * 0.046f, eyeY - eh / 2f),
                            size = Size(w * 0.092f, eh)
                        )
                        drawCircle(
                            brush = Brush.radialGradient(listOf(irisInner, eyeColor, irisEdge), Offset(ex, eyeY + irisR * 0.10f), irisR * 1.05f),
                            radius = irisR,
                            center = Offset(ex, eyeY)
                        )
                        drawCircle(irisEdge, irisR, Offset(ex, eyeY), style = Stroke(w * 0.005f))
                        drawCircle(Color(0xFF0B0C0E), irisR * 0.48f, Offset(ex, eyeY))
                        drawCircle(Color.White, irisR * 0.24f, Offset(ex - irisR * 0.30f, eyeY - irisR * 0.28f))
                        drawCircle(Color.White.copy(alpha = 0.78f), irisR * 0.11f, Offset(ex + irisR * 0.28f, eyeY + irisR * 0.26f))
                        drawArc(Color(0xFF171514), 192f, 156f, false, Offset(ex - w * 0.048f, eyeY - eh * 0.56f), Size(w * 0.096f, eh * 0.62f), style = Stroke(if (isFemale) w * 0.017f else w * 0.013f, cap = StrokeCap.Round))
                        if (isFemale) {
                            val dir = if (idx == 0) -1f else 1f
                            drawLine(Color(0xFF171514), Offset(ex + dir * w * 0.044f, eyeY - eh * 0.12f), Offset(ex + dir * w * 0.056f, eyeY - eh * 0.28f), w * 0.011f, StrokeCap.Round)
                        }
                    }
                }
            }

            // Sculpted nose bridge highlight + tip shadow + subtle nostrils
            drawLine(skinLight.copy(alpha = 0.52f), Offset(cx, h * 0.405f), Offset(cx, h * 0.468f), w * 0.016f, StrokeCap.Round)
            drawArc(skinDeep.copy(alpha = 0.45f), 25f, 130f, false, Offset(cx - w * 0.031f, h * 0.462f), Size(w * 0.062f, h * 0.034f), style = Stroke(w * 0.013f, cap = StrokeCap.Round))
            drawCircle(skinDeep.copy(alpha = 0.38f), w * 0.007f, Offset(cx - w * 0.017f, h * 0.483f))
            drawCircle(skinDeep.copy(alpha = 0.38f), w * 0.007f, Offset(cx + w * 0.017f, h * 0.483f))

            // Realistic contoured lips with soft gloss highlight
            val lipBase = if (isFemale) Color(0xFFB94D5C) else Color(0xFF94524A)
            val lipLight = liftColor(lipBase, 0.28f)
            val lipDark = shadeColor(lipBase, 0.72f)
            val mouthY = h * 0.532f
            drawPath(Path().apply {
                moveTo(cx - w * 0.072f, mouthY)
                quadraticTo(cx, mouthY + h * 0.044f, cx + w * 0.072f, mouthY)
                quadraticTo(cx, mouthY + h * 0.012f, cx - w * 0.072f, mouthY)
                close()
            }, Brush.verticalGradient(listOf(lipBase, lipLight), mouthY, mouthY + h * 0.038f))
            drawArc(lipDark, 16f, 148f, false, Offset(cx - w * 0.072f, mouthY - h * 0.022f), Size(w * 0.144f, h * 0.048f), style = Stroke(if (isFemale) w * 0.016f else w * 0.014f, cap = StrokeCap.Round))
            drawLine(Color.White.copy(alpha = 0.28f), Offset(cx - w * 0.022f, mouthY + h * 0.018f), Offset(cx + w * 0.022f, mouthY + h * 0.018f), w * 0.009f, StrokeCap.Round)

            // Head, face & facial hair accessories (drawn with matched hairColor)
            drawAccessoryLayer(config.accessory, hair, w, h, cx, lx, rx, eyeY, isThumbnail = false)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AvatarEditorDialog(
    title: String,
    initialAvatar: AvatarConfig,
    strings: LocalizedStrings,
    onDismiss: () -> Unit,
    onConfirm: (AvatarConfig) -> Unit
) {
    var draft by remember(initialAvatar) {
        val validHair = if (initialAvatar.hairStyle.gender == initialAvatar.gender) initialAvatar.hairStyle else HairStyle.defaultFor(initialAvatar.gender)
        val validAcc = if (initialAvatar.accessory.genderFilter == null || initialAvatar.accessory.genderFilter == initialAvatar.gender) initialAvatar.accessory else AccessoryStyle.NONE
        mutableStateOf(initialAvatar.copy(hairStyle = validHair, accessory = validAcc))
    }

    val genderHairStyles = remember(draft.gender) { HairStyle.forGender(draft.gender) }
    val genderAccessories = remember(draft.gender) { AccessoryStyle.forGender(draft.gender) }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            modifier = Modifier.fillMaxWidth(0.94f).heightIn(max = 740.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp, top = 10.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(title, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("avatar_editor_close")) {
                        Icon(Icons.Filled.Close, contentDescription = strings.closeBtn, tint = MaterialTheme.colorScheme.onSurface)
                    }
                }
                Box(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                    AvatarPortrait(draft, size = 112.dp, borderColor = MaterialTheme.colorScheme.tertiary)
                }
                Column(
                    modifier = Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(strings.genderLabel, style = MaterialTheme.typography.titleSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AvatarGender.entries.forEach { g ->
                            FilterChip(
                                selected = draft.gender == g,
                                onClick = {
                                    val nextHair = if (draft.hairStyle.gender == g) draft.hairStyle else HairStyle.defaultFor(g)
                                    val nextAcc = if (draft.accessory.genderFilter == null || draft.accessory.genderFilter == g) draft.accessory else AccessoryStyle.NONE
                                    draft = draft.copy(gender = g, hairStyle = nextHair, accessory = nextAcc)
                                },
                                label = { Text(strings.genderName(g)) },
                                modifier = Modifier.testTag("avatar_gender_${g.id}")
                            )
                        }
                    }
                    Text(strings.skinToneLabel, style = MaterialTheme.typography.titleSmall)
                    ColorSwatchRow(SKIN_SWATCHES, draft.skinColorHex) { draft = draft.copy(skinColorHex = it) }

                    Text(strings.hairStyleLabel, style = MaterialTheme.typography.titleSmall)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        genderHairStyles.forEach { style ->
                            HairStylePreviewButton(
                                style = style,
                                hairColor = Color(draft.hairColorHex),
                                skinColor = Color(draft.skinColorHex),
                                label = strings.hairName(style),
                                selected = draft.hairStyle == style,
                                onClick = { draft = draft.copy(hairStyle = style) }
                            )
                        }
                    }

                    Text(strings.hairColorLabel, style = MaterialTheme.typography.titleSmall)
                    ColorSwatchRow(HAIR_SWATCHES, draft.hairColorHex) { hex ->
                        draft = draft.copy(hairColorHex = hex)
                    }

                    Text(strings.eyeStyleLabel, style = MaterialTheme.typography.titleSmall)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        EyeStyle.entries.forEach { style ->
                            EyeStylePreviewButton(
                                style = style,
                                eyeColor = Color(draft.eyeColorHex),
                                skinColor = Color(draft.skinColorHex),
                                label = strings.eyeName(style),
                                selected = draft.eyeStyle == style,
                                onClick = { draft = draft.copy(eyeStyle = style) }
                            )
                        }
                    }

                    Text(strings.eyeColorLabel, style = MaterialTheme.typography.titleSmall)
                    ColorSwatchRow(EYE_SWATCHES, draft.eyeColorHex) { draft = draft.copy(eyeColorHex = it) }

                    Text(strings.accessoryLabel, style = MaterialTheme.typography.titleSmall)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        genderAccessories.forEach { acc ->
                            AccessoryPreviewButton(
                                accessory = acc,
                                gender = draft.gender,
                                skinColor = Color(draft.skinColorHex),
                                hairColor = Color(draft.hairColorHex),
                                label = strings.accessoryName(acc),
                                selected = draft.accessory == acc,
                                onClick = { draft = draft.copy(accessory = acc) }
                            )
                        }
                    }

                    Text(strings.shirtColorLabel, style = MaterialTheme.typography.titleSmall)
                    ColorSwatchRow(SHIRT_SWATCHES, draft.shirtColorHex) { hex ->
                        draft = draft.copy(shirtColorHex = hex)
                    }
                    Spacer(Modifier.height(6.dp))
                }
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp)) {
                    Button(
                        onClick = { onConfirm(draft) },
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("avatar_editor_confirm"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Filled.Check, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(strings.confirmAvatar, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

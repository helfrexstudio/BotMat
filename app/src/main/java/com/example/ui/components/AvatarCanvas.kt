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
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.graphics.toArgb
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
    0xFF8C5319, 0xFFB8860B, 0xFFE6C27A, 0xFFEA580C,
    0xFFDC2626, 0xFFA52A2A, 0xFF16A34A, 0xFF0D9488,
    0xFF2563EB, 0xFF7C3AED, 0xFFDB2777, 0xFF64748B,
    0xFFE2E8F0
)
val EYE_SWATCHES = listOf(
    0xFF221A14, 0xFF4E3629, 0xFF3B6E8C, 0xFF2563EB,
    0xFF2F6F4E, 0xFF16A34A, 0xFF6B7280, 0xFF7C3AED,
    0xFFD97706, 0xFF0D9488
)
val SHIRT_SWATCHES = listOf(
    0xFF1E293B, 0xFF334155, 0xFF2563EB, 0xFF0284C7,
    0xFF0D9488, 0xFF1D6F5E, 0xFF16A34A, 0xFF65A30D,
    0xFFCA8A04, 0xFFEA580C, 0xFFDC2626, 0xFF9F1239,
    0xFF7C3AED, 0xFFDB2777, 0xFF78350F, 0xFFE2E8F0
)

@Composable
fun AvatarPortrait(
    config: AvatarConfig,
    modifier: Modifier = Modifier,
    size: Dp = 72.dp,
    borderColor: Color = Color(0xFFD4A857),
    backgroundTint: Color = Color(0xFFE9EDF2)
) {
    val skin = Color(config.skinColorHex)
    val hair = Color(config.hairColorHex)
    val eyeColor = Color(config.eyeColorHex)
    val shirt = Color(config.shirtColorHex)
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
            drawRect(brush = Brush.verticalGradient(listOf(backgroundTint, backgroundTint.copy(alpha = 0.85f))))

            // Back hair layer
            drawHairBackLayer(config.hairStyle, hair, w, h, cx, isThumbnail = false)

            // Shoulders & shirt
            val shoulderTop = h * 0.69f
            val shirtSpread = if (isFemale) 0.14f else 0.10f
            val shirtPath = Path().apply {
                moveTo(w * 0.08f, h * 1.05f)
                quadraticTo(w * shirtSpread, shoulderTop, cx, shoulderTop)
                quadraticTo(w * (1f - shirtSpread), shoulderTop, w * 0.92f, h * 1.05f)
                close()
            }
            drawPath(shirtPath, color = shirt)
            drawArc(Color.White.copy(alpha = 0.22f), 20f, 140f, false, Offset(w * 0.36f, h * 0.64f), Size(w * 0.28f, h * 0.14f), style = Stroke(w * 0.025f, cap = StrokeCap.Round))

            // Neck accessories (scarf / tie)
            if (config.accessory == AccessoryStyle.SCARF) {
                drawRoundRect(Color(0xFFB91C1C), Offset(w * 0.31f, h * 0.63f), Size(w * 0.38f, h * 0.10f), CornerRadius(w * 0.05f, w * 0.05f))
                drawRoundRect(Color(0xFF991B1B), Offset(w * 0.56f, h * 0.68f), Size(w * 0.10f, h * 0.22f), CornerRadius(w * 0.03f, w * 0.03f))
            }
            if (config.accessory == AccessoryStyle.TIE) {
                drawPath(Path().apply {
                    moveTo(cx - w * 0.08f, h * 0.69f); lineTo(cx + w * 0.08f, h * 0.69f)
                    lineTo(cx, h * 0.78f); close()
                }, Color.White.copy(alpha = 0.90f))
                drawPath(Path().apply {
                    moveTo(cx - w * 0.04f, h * 0.71f); lineTo(cx + w * 0.04f, h * 0.71f)
                    lineTo(cx + w * 0.055f, h * 0.94f); lineTo(cx, h * 1.01f); lineTo(cx - w * 0.055f, h * 0.94f); close()
                }, Color(0xFF991B1B))
            }

            // Neck & ears
            drawRoundRect(skin, Offset(cx - w * 0.09f, h * 0.56f), Size(w * 0.18f, h * 0.18f), CornerRadius(w * 0.06f, w * 0.06f))
            drawOval(Color.Black.copy(alpha = 0.10f), Offset(cx - w * 0.09f, h * 0.58f), Size(w * 0.18f, h * 0.07f))
            drawCircle(skin, radius = w * 0.055f, center = Offset(w * 0.27f, h * 0.42f))
            drawCircle(skin, radius = w * 0.055f, center = Offset(w * 0.73f, h * 0.42f))

            // Face
            val faceWidth = if (isFemale) w * 0.44f else w * 0.47f
            drawRoundRect(skin, Offset(cx - faceWidth / 2f, h * 0.17f), Size(faceWidth, h * 0.48f), CornerRadius(faceWidth * (if (isFemale) 0.50f else 0.44f), faceWidth * (if (isFemale) 0.50f else 0.44f)))

            if (isFemale) {
                drawCircle(Color(0xFFE57373).copy(alpha = 0.22f), w * 0.048f, Offset(w * 0.36f, h * 0.48f))
                drawCircle(Color(0xFFE57373).copy(alpha = 0.22f), w * 0.048f, Offset(w * 0.64f, h * 0.48f))
            }

            // Front hair layer
            drawHairFrontLayer(config.hairStyle, hair, w, h, isThumbnail = false)

            // Eyes & brows
            val eyeY = h * 0.41f; val lx = w * 0.40f; val rx = w * 0.60f
            val irisR = when (config.eyeStyle) { EyeStyle.WIDE -> w * 0.036f; EyeStyle.ALMOND -> w * 0.028f; else -> w * 0.031f }
            val browColor = if (config.hairStyle == HairStyle.BALD) Color(0xFF4A3B31) else hair
            val browTilt = if (config.eyeStyle == EyeStyle.DETERMINED) h * 0.018f else 0f
            val browThick = if (isFemale) w * 0.018f else w * 0.026f
            drawLine(browColor, Offset(lx - w * 0.055f, eyeY - h * 0.068f - browTilt), Offset(lx + w * 0.048f, eyeY - h * 0.068f + browTilt), browThick, StrokeCap.Round)
            drawLine(browColor, Offset(rx - w * 0.048f, eyeY - h * 0.068f + browTilt), Offset(rx + w * 0.055f, eyeY - h * 0.068f - browTilt), browThick, StrokeCap.Round)

            listOf(lx, rx).forEach { ex ->
                when (config.eyeStyle) {
                    EyeStyle.HAPPY -> drawArc(Color(0xFF222222), 190f, 160f, false, Offset(ex - w * 0.045f, eyeY - h * 0.022f), Size(w * 0.09f, h * 0.05f), style = Stroke(w * 0.024f, cap = StrokeCap.Round))
                    EyeStyle.SERIOUS -> {
                        drawOval(Color.White, Offset(ex - w * 0.045f, eyeY - h * 0.020f), Size(w * 0.09f, h * 0.040f))
                        drawCircle(eyeColor, irisR * 0.85f, Offset(ex, eyeY))
                        drawCircle(Color(0xFF111111), irisR * 0.45f, Offset(ex, eyeY))
                        drawLine(Color(0xFF1F1F1F), Offset(ex - w * 0.048f, eyeY - h * 0.018f), Offset(ex + w * 0.048f, eyeY - h * 0.018f), w * 0.018f, StrokeCap.Round)
                    }
                    else -> {
                        val eh = if (config.eyeStyle == EyeStyle.WIDE) h * 0.068f else h * 0.052f
                        drawOval(Color.White, Offset(ex - w * 0.045f, eyeY - eh / 2f), Size(w * 0.09f, eh))
                        drawCircle(eyeColor, irisR, Offset(ex, eyeY))
                        drawCircle(Color(0xFF111111), irisR * 0.50f, Offset(ex, eyeY))
                        drawCircle(Color.White, irisR * 0.22f, Offset(ex - irisR * 0.28f, eyeY - irisR * 0.28f))
                        if (isFemale) {
                            drawArc(Color(0xFF1F1F1F), 195f, 150f, false, Offset(ex - w * 0.047f, eyeY - eh * 0.56f), Size(w * 0.094f, eh * 0.6f), style = Stroke(w * 0.014f, cap = StrokeCap.Round))
                        }
                    }
                }
            }

            // Nose & smile
            drawArc(Color(0xFF8D5524).copy(alpha = 0.42f), 35f, 110f, false, Offset(cx - w * 0.032f, h * 0.46f), Size(w * 0.064f, h * 0.04f), style = Stroke(w * 0.016f, cap = StrokeCap.Round))
            drawArc(if (isFemale) Color(0xFFB84A58) else Color(0xFF7D3C34), 20f, 140f, false, Offset(cx - w * 0.075f, h * 0.505f), Size(w * 0.15f, h * 0.065f), style = Stroke(if (isFemale) w * 0.025f else w * 0.022f, cap = StrokeCap.Round))

            // Head & face accessories
            drawAccessoryLayer(config.accessory, w, h, cx, lx, rx, eyeY, isThumbnail = false)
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
    var hairHue by remember(initialAvatar) {
        val hsv = FloatArray(3)
        android.graphics.Color.colorToHSV(Color(initialAvatar.hairColorHex).toArgb(), hsv)
        mutableFloatStateOf(hsv[0])
    }
    var shirtHue by remember(initialAvatar) {
        val hsv = FloatArray(3)
        android.graphics.Color.colorToHSV(Color(initialAvatar.shirtColorHex).toArgb(), hsv)
        mutableFloatStateOf(hsv[0])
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
                        val hsv = FloatArray(3); android.graphics.Color.colorToHSV(Color(hex).toArgb(), hsv); hairHue = hsv[0]
                    }
                    Slider(
                        value = hairHue,
                        onValueChange = { h ->
                            hairHue = h
                            draft = draft.copy(hairColorHex = android.graphics.Color.HSVToColor(floatArrayOf(h, 0.78f, 0.72f)).toLong() and 0xFFFFFFFFL)
                        },
                        valueRange = 0f..360f,
                        modifier = Modifier.fillMaxWidth().testTag("avatar_hair_hue_slider")
                    )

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
                        val hsv = FloatArray(3); android.graphics.Color.colorToHSV(Color(hex).toArgb(), hsv); shirtHue = hsv[0]
                    }
                    Text(strings.customHueLabel, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Slider(
                        value = shirtHue,
                        onValueChange = { h ->
                            shirtHue = h
                            draft = draft.copy(shirtColorHex = android.graphics.Color.HSVToColor(floatArrayOf(h, 0.72f, 0.78f)).toLong() and 0xFFFFFFFFL)
                        },
                        valueRange = 0f..360f,
                        modifier = Modifier.fillMaxWidth()
                    )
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

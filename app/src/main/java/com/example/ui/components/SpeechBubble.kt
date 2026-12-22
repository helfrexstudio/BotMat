package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.SpeechBubbleBg
import com.example.ui.theme.SpeechBubbleBorder
import com.example.ui.theme.SpeechBubbleText

@Composable
fun AvatarSpeechBubble(message: String, subtitle: String? = null, modifier: Modifier = Modifier) {
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Canvas(modifier = Modifier.width(10.dp).height(18.dp)) {
            val tri = Path().apply { moveTo(size.width, 0f); lineTo(0f, size.height * 0.5f); lineTo(size.width, size.height); close() }
            drawPath(tri, SpeechBubbleBg)
            drawPath(tri, SpeechBubbleBorder, style = Stroke(2f))
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .shadow(2.dp, RoundedCornerShape(10.dp))
                .background(SpeechBubbleBg, RoundedCornerShape(10.dp))
                .border(1.dp, SpeechBubbleBorder, RoundedCornerShape(10.dp))
                .padding(horizontal = 12.dp, vertical = 9.dp)
        ) {
            Column {
                if (!subtitle.isNullOrBlank()) {
                    Text(subtitle, style = MaterialTheme.typography.labelSmall, color = Color(0xFF4B5563), fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Text(message, style = MaterialTheme.typography.bodyMedium, color = SpeechBubbleText, maxLines = 4, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

package com.filkom.skillswap.ui.learning_session.components

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.filkom.skillswap.data.model.SessionStatus

data class StatusColors(val container: Color, val content: Color)

@Composable
fun SessionStatus.statusColors(): StatusColors {
    val dark = isSystemInDarkTheme()
    return when (this) {
        SessionStatus.SCHEDULED ->
            StatusColors(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer)
        SessionStatus.ONGOING ->
            if (dark) StatusColors(Color(0xFF4A3A10), Color(0xFFFFD76B)) else StatusColors(Color(0xFFFFE9B8), Color(0xFF7A5200))
        SessionStatus.COMPLETED ->
            if (dark) StatusColors(Color(0xFF1C3A2D), Color(0xFF8FD6B2)) else StatusColors(Color(0xFFDDF1E6), Color(0xFF1E6B49))
        SessionStatus.CANCELLED ->
            if (dark) StatusColors(Color(0xFF4A2626), Color(0xFFF2A7A7)) else StatusColors(Color(0xFFF3E1E1), Color(0xFF8B3030))
    }
}

@Composable
fun StatusBadge(status: SessionStatus, modifier: Modifier = Modifier) {
    val c = status.statusColors()
    Row(
        modifier = modifier
            .background(c.container, RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(6.dp).background(c.content, CircleShape))
        Spacer(Modifier.width(6.dp))
        Text(status.label, style = MaterialTheme.typography.labelMedium, color = c.content)
    }
}

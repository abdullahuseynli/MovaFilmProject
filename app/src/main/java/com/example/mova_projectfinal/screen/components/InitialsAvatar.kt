package com.example.mova_projectfinal.screen.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

private val avatarColors = listOf(
    Color(0xFF6C5CE7),
    Color(0xFF00A8A8),
    Color(0xFFE17055),
    Color(0xFF0984E3),
    Color(0xFFB33771)
)

@Composable
fun InitialsAvatar(
    name: String,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 16.sp
) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(avatarColors[name.hashCode().mod(avatarColors.size)]),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = name.firstOrNull()?.uppercase() ?: "?",
            color = Color.White,
            fontSize = fontSize,
            fontWeight = FontWeight.Bold
        )
    }
}
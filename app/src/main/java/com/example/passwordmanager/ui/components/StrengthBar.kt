package com.example.passwordmanager.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.passwordmanager.domain.PasswordStrength
import com.example.passwordmanager.domain.StrengthLevel

@Composable
fun StrengthBar(password: String, modifier: Modifier = Modifier) {
    val result = remember(password) { PasswordStrength.evaluate(password) }
    val targetColor = when (result.level) {
        StrengthLevel.EMPTY -> MaterialTheme.colorScheme.surfaceVariant
        StrengthLevel.WEAK -> Color(0xFFD32F2F)
        StrengthLevel.FAIR -> Color(0xFFF9A825)
        StrengthLevel.STRONG -> Color(0xFF388E3C)
        StrengthLevel.VERY_STRONG -> Color(0xFF1B5E20)
    }
    val color by animateColorAsState(targetColor, label = "strengthColor")
    val fraction by animateFloatAsState(result.fraction, label = "strengthFraction")

    Column(modifier = modifier) {
        LinearProgressIndicator(
            progress = { fraction },
            color = color,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.fillMaxWidth()
        )
        if (result.level != StrengthLevel.EMPTY) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(result.level.label, style = MaterialTheme.typography.labelSmall, color = color)
                Text("~${result.bits} bits", style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

package com.Guzvowi6.Didlin.core.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.Guzvowi6.Didlin.core.theme.NavyElevated
import com.Guzvowi6.Didlin.core.theme.TextSecondary

data class StatCardData(
    val label: String,
    val value: String,
    val rawValue: Int,
    val accent: Color,
    val spriteRes: Int? = null,
    val description: String? = null
)

@Composable
fun StatCard(
    data: StatCardData,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = modifier
            .background(NavyElevated.copy(alpha = 0.85f), shape)
            .border(1.dp, data.accent.copy(alpha = 0.35f), shape)
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .semantics {
                val label = data.description
                if (label != null) stateDescription = label
                liveRegion = LiveRegionMode.Polite
            },
        verticalArrangement = Arrangement.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(data.accent, RoundedCornerShape(4.dp))
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = data.label,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }
        Spacer(modifier = Modifier.size(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (data.spriteRes != null) {
                Image(
                    painter = painterResource(data.spriteRes),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = data.value,
                style = MaterialTheme.typography.titleMedium,
                color = data.accent,
                textAlign = TextAlign.Start
            )
        }
    }
}

@Composable
fun StatCardRow(
    cards: List<StatCardData>,
    modifier: Modifier = Modifier
) {
    val visible = cards.filter { it.rawValue != 0 }
    if (visible.size < 2) return
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        for (card in visible) {
            StatCardCell(card = card)
        }
    }
}

@Composable
private fun RowScope.StatCardCell(card: StatCardData) {
    StatCard(data = card, modifier = Modifier.weight(1f))
}

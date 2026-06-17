package com.example.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.StateGreen

@Composable
fun MetricCard(
    title: String,
    value: String,
    subText: String,
    icon: String,
    backgroundColor: Color,
    contentColor: Color,
    onClick: () -> Unit = {}
) {
    Card(
        modifier = Modifier
            .width(160.dp)
            .padding(4.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = title,
                    fontSize = 11.sp,
                    color = contentColor.copy(alpha = 0.7f)
                )
                Text(
                    text = icon,
                    fontSize = 18.sp
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                fontSize = 25.sp,
                color = contentColor,
                lineHeight = 28.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subText,
                fontSize = 9.sp,
                color = GoldAccent
            )
        }
    }
}

@Composable
fun PipelineFunnelChart(
    newLeads: Int,
    contacted: Int,
    visited: Int,
    closed: Int,
    modifier: Modifier = Modifier
) {
    val maxLeads = maxOf(newLeads, 1).toFloat()
    val levels = listOf(
        FunnelLevel("New Leads", newLeads, Color(0xFF3B82F6), newLeads / maxLeads),
        FunnelLevel("Contacted", contacted, Color(0xFF8B5CF6), contacted / maxLeads),
        FunnelLevel("Visit Scheduled", visited, Color(0xFFF59E0B), visited / maxLeads),
        FunnelLevel("Closed Deals", closed, StateGreen, closed / maxLeads)
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Text(
            text = "🏆 Lead Conversion Funnel",
            fontSize = 13.sp,
            color = NavyPrimary,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        levels.forEach { level ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Text(
                    text = level.name,
                    fontSize = 11.sp,
                    color = Color.Gray,
                    modifier = Modifier.width(105.dp)
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(10.dp)
                        .background(Color(0xFFF1F5F9), RoundedCornerShape(5.dp))
                ) {
                    val progressWidth = level.percentage
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progressWidth)
                            .fillMaxHeight()
                            .background(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(level.color.copy(alpha = 0.7f), level.color)
                                ),
                                shape = RoundedCornerShape(5.dp)
                            )
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${level.count}",
                    fontSize = 11.sp,
                    color = level.color,
                    modifier = Modifier.width(24.dp)
                )
            }
        }
    }
}

data class FunnelLevel(
    val name: String,
    val count: Int,
    val color: Color,
    val percentage: Float
)

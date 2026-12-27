package com.example.a209470_sadiq_drnorizal_project1

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// Screen 4: Sun AR (the sun path illustration, also used as a card on Home).

data class SunArConfig(
    val timeLabels: List<String> = listOf("09 AM", "10 AM", "11 AM", "12 PM", "01 PM", "02 PM", "03 PM"),
    val minorTicksPerInterval: Int = 5,
    val skyColors: List<Color> = listOf(SkyTop, SkyUpper, SkyMiddle, SkyHorizon),
    val skylineColor: Color = Skyline.copy(alpha = 0.92f),
    val sunPosition: Offset = Offset(0.32f, 0.34f),
    val trackStart: Offset = Offset(0.08f, 0.82f),
    val trackControl: Offset = Offset(0.42f, 0.54f),
    val trackEnd: Offset = Offset(0.95f, 0.38f),
    val labelOffset: Float = 22f,
    val majorTick: Float = 14f,
    val minorTick: Float = 8f,
)

private val CitySkyline = listOf(
    0f to 1f, 0f to 0.65f, 0.15f to 0.65f, 0.15f to 0.58f, 0.28f to 0.58f,
    0.28f to 0.62f, 0.45f to 0.62f, 0.45f to 0.50f, 0.52f to 0.48f, 0.55f to 0.50f,
    0.55f to 0.68f, 0.72f to 0.68f, 0.72f to 0.60f, 0.85f to 0.75f, 1f to 1f,
)

@Composable
fun SunArScreen(onBack: () -> Unit, config: SunArConfig = SunArConfig()) {
    ScreenScaffold(title = "Sun AR", onBack = onBack) {
        SunArCard(config, onClick = {})
        Text(
            "The curve shows the sun's path through the day. Each tick is a time marker, " +
                    "so you can see when the sun is highest for the best solar output.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
internal fun SunArCard(config: SunArConfig, onClick: () -> Unit) {
    DashboardCard(Modifier.fillMaxWidth().height(Dimens.arCardHeight), onClick) {
        Canvas(Modifier.fillMaxSize()) {
            drawRect(Brush.verticalGradient(config.skyColors))
            drawFractionalPolygon(CitySkyline, config.skylineColor)
            drawSun(Offset(size.width * config.sunPosition.x, size.height * config.sunPosition.y))
            drawSunTrack(config)
        }

        Surface(
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 16.dp),
            shape = CircleShape,
            color = Color.White,
            shadowElevation = 6.dp,
        ) {
            Row(Modifier.padding(horizontal = 20.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Sun AR", style = AppText.pill)
                Spacer(Modifier.width(6.dp))
                Text(">>>", style = AppText.pillArrows)
            }
        }
    }
}

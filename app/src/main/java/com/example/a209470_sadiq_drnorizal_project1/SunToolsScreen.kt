package com.example.a209470_sadiq_drnorizal_project1

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.roundToInt

// Screen 6: Sun Tools. Pick a location + time of day, see azimuth, altitude, sunrise, sunset.
// The maths is in SunMath.kt; everything is calculated on the device.

@Composable
fun SunToolsScreen(onBack: () -> Unit) {
    var locIndex by rememberSaveable { mutableStateOf(0) }
    val loc = SunLocations[locIndex]

    var hour by rememberSaveable { mutableStateOf(currentHourIn(SunLocations[0].zoneId)) }

    val tz = remember(loc) { TimeZone.getTimeZone(loc.zoneId) }
    val cal = remember(loc) { Calendar.getInstance(tz) }
    val doy = cal.get(Calendar.DAY_OF_YEAR)
    val tzHours = tz.getOffset(cal.timeInMillis) / 3_600_000.0
    val dateText = remember(loc) {
        SimpleDateFormat("EEE, d MMM yyyy", Locale.getDefault()).apply { timeZone = tz }.format(cal.time)
    }

    val position = sunPosition(loc, doy, tzHours, hour.toDouble())
    val day = sunDay(loc, doy, tzHours)
    val daylightMin =
        if (day.sunriseMin != null && day.sunsetMin != null) day.sunsetMin - day.sunriseMin else null

    ScreenScaffold(title = "Sun Tools", onBack = onBack) {
        // 1) Location chips
        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 3.dp),
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Choose your location",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Row(
                    Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SunLocations.forEachIndexed { i, l ->
                        LocationChip(l.label, selected = i == locIndex) { locIndex = i }
                    }
                }
                Text(
                    "$dateText · UTC%+.1f".format(tzHours),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // 2) Sun path chart + time slider
        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 3.dp),
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Sun position at ${formatMinutes(hour * 60.0)}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                SunPathChart(loc, doy, tzHours, hour.toDouble())
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    listOf("12 AM", "6 AM", "12 PM", "6 PM", "12 AM").forEach {
                        Text(
                            it,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Slider(
                    value = hour,
                    onValueChange = { hour = it },
                    valueRange = 0f..24f,
                )
                OutlinedButton(
                    onClick = { hour = currentHourIn(loc.zoneId) },
                    shape = RoundedCornerShape(12.dp),
                ) { Text("Use current time here") }
            }
        }

        // 3) Numbers
        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 3.dp),
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    if (position.altitude > 0) "Daytime: the sun is up" else "Night: the sun is below the horizon",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                InfoRowOnSecondary("Azimuth", "%.1f° (%s)".format(position.azimuth, compassName(position.azimuth)))
                InfoRowOnSecondary("Altitude", "%.1f°".format(position.altitude))
                InfoRowOnSecondary("Sunrise", formatMinutes(day.sunriseMin))
                InfoRowOnSecondary("Solar noon", formatMinutes(day.noonMin))
                InfoRowOnSecondary("Sunset", formatMinutes(day.sunsetMin))
                InfoRowOnSecondary(
                    "Daylight",
                    daylightMin?.let { "%dh %02dm".format((it / 60).toInt(), (it % 60).roundToInt().coerceAtMost(59)) } ?: "--",
                )
                Text(
                    "Azimuth is measured clockwise from north (90° = east, 180° = south). " +
                            "Altitude is the height above the horizon. Solar panels produce the most " +
                            "around solar noon, when the sun is highest.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
            }
        }
    }
}

@Composable
private fun InfoRowOnSecondary(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSecondaryContainer)
        Text(
            value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
        )
    }
}

@Composable
private fun LocationChip(text: String, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(50)
    Box(
        modifier = Modifier
            .clip(shape)
            .background(
                if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.surfaceVariant
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
    ) {
        Text(
            text,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) MaterialTheme.colorScheme.onPrimary
            else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** Altitude of the sun over a 24 h day (the arc), with the sun drawn at the chosen time. */
@Composable
private fun SunPathChart(loc: SunLocation, dayOfYear: Int, tzHours: Double, hour: Double) {
    val sky = remember { listOf(SkyTop, SkyUpper, SkyMiddle, SkyHorizon) }

    Canvas(
        Modifier
            .fillMaxWidth()
            .height(200.dp)
            .clip(RoundedCornerShape(20.dp))
    ) {
        drawRect(Brush.verticalGradient(sky))

        val horizonY = size.height * 0.82f
        val topPad = size.height * 0.12f
        fun xAt(h: Double) = (h / 24.0 * size.width).toFloat()
        fun yAt(alt: Double) =
            (horizonY - (alt.coerceAtLeast(0.0) / 90.0) * (horizonY - topPad)).toFloat()

        // Ground
        drawRect(
            Skyline.copy(alpha = 0.92f),
            topLeft = Offset(0f, horizonY),
            size = Size(size.width, size.height - horizonY),
        )

        // Daily path (only the part where the sun is above the horizon)
        val path = Path()
        var started = false
        for (i in 0..96) {
            val h = i * 0.25
            val alt = sunPosition(loc, dayOfYear, tzHours, h).altitude
            if (alt >= 0) {
                val x = xAt(h)
                val y = yAt(alt)
                if (!started) { path.moveTo(x, y); started = true } else path.lineTo(x, y)
            }
        }
        drawPath(path, Color.White.copy(alpha = 0.65f), style = Stroke(width = 3f, cap = StrokeCap.Round))

        // Sun (or a pale dot on the horizon at night)
        val now = sunPosition(loc, dayOfYear, tzHours, hour)
        val center = Offset(xAt(hour), yAt(now.altitude))
        if (now.altitude > 0) drawSun(center)
        else drawCircle(Color.White.copy(alpha = 0.4f), radius = 14f, center = center)
    }
}

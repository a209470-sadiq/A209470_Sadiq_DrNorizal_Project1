package com.example.a209470_sadiq_drnorizal_project1

import java.util.Calendar
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.tan

// Sun position maths (used by the Sun Tools screen). Calculated on the device, no internet.

/** A place on Earth. [zoneId] is a Java time-zone id, so daylight saving is handled. */
data class SunLocation(
    val label: String,
    val lat: Double,
    val lon: Double,
    val zoneId: String,
)

val SunLocations = listOf(
    SunLocation("Malaysia · Bangi", 2.9167, 101.7833, "Asia/Kuala_Lumpur"),
    SunLocation("Malaysia · Kuala Lumpur", 3.1390, 101.6869, "Asia/Kuala_Lumpur"),
    SunLocation("Singapore", 1.3521, 103.8198, "Asia/Singapore"),
    SunLocation("Indonesia · Jakarta", -6.2088, 106.8456, "Asia/Jakarta"),
    SunLocation("Thailand · Bangkok", 13.7563, 100.5018, "Asia/Bangkok"),
    SunLocation("Brunei", 4.9031, 114.9398, "Asia/Brunei"),
    SunLocation("Philippines · Manila", 14.5995, 120.9842, "Asia/Manila"),
    SunLocation("Japan · Tokyo", 35.6762, 139.6503, "Asia/Tokyo"),
    SunLocation("India · New Delhi", 28.6139, 77.2090, "Asia/Kolkata"),
    SunLocation("Saudi Arabia · Riyadh", 24.7136, 46.6753, "Asia/Riyadh"),
    SunLocation("UK · London", 51.5074, -0.1278, "Europe/London"),
    SunLocation("USA · New York", 40.7128, -74.0060, "America/New_York"),
    SunLocation("Australia · Sydney", -33.8688, 151.2093, "Australia/Sydney"),
)

/** Sun direction: [azimuth] is degrees clockwise from north, [altitude] is degrees above the horizon. */
data class SunPosition(val azimuth: Double, val altitude: Double)

/** Times are in minutes after local midnight; null means the sun never rises/sets that day. */
data class SunDay(val sunriseMin: Double?, val noonMin: Double, val sunsetMin: Double?)

/** Equation of time (minutes) and solar declination (radians) – NOAA approximation. */
private fun sunParams(dayOfYear: Int, hour: Double): Pair<Double, Double> {
    val g = 2 * PI / 365 * (dayOfYear - 1 + (hour - 12) / 24)
    val eqTime = 229.18 * (0.000075 + 0.001868 * cos(g) - 0.032077 * sin(g) -
            0.014615 * cos(2 * g) - 0.040849 * sin(2 * g))
    val decl = 0.006918 - 0.399912 * cos(g) + 0.070257 * sin(g) -
            0.006758 * cos(2 * g) + 0.000907 * sin(2 * g) -
            0.002697 * cos(3 * g) + 0.00148 * sin(3 * g)
    return eqTime to decl
}

fun sunPosition(loc: SunLocation, dayOfYear: Int, tzHours: Double, hour: Double): SunPosition {
    val (eqTime, decl) = sunParams(dayOfYear, hour)
    val lat = Math.toRadians(loc.lat)
    val trueSolarMin = hour * 60 + eqTime + 4 * loc.lon - 60 * tzHours
    val hourAngle = Math.toRadians(trueSolarMin / 4 - 180)

    val cosZenith = (sin(lat) * sin(decl) + cos(lat) * cos(decl) * cos(hourAngle)).coerceIn(-1.0, 1.0)
    val altitude = 90.0 - Math.toDegrees(acos(cosZenith))
    val azimuth = (Math.toDegrees(
        atan2(sin(hourAngle), cos(hourAngle) * sin(lat) - tan(decl) * cos(lat))
    ) + 180.0 + 360.0) % 360.0
    return SunPosition(azimuth, altitude)
}

fun sunDay(loc: SunLocation, dayOfYear: Int, tzHours: Double): SunDay {
    val (eqTime, decl) = sunParams(dayOfYear, 12.0)
    val lat = Math.toRadians(loc.lat)
    val noon = 720 - 4 * loc.lon - eqTime + tzHours * 60
    val c = cos(Math.toRadians(90.833)) / (cos(lat) * cos(decl)) - tan(lat) * tan(decl)
    if (c < -1.0 || c > 1.0) return SunDay(null, noon, null)
    val haDeg = Math.toDegrees(acos(c))
    return SunDay(noon - 4 * haDeg, noon, noon + 4 * haDeg)
}

internal fun compassName(azimuth: Double): String {
    val names = listOf("N", "NE", "E", "SE", "S", "SW", "W", "NW")
    return names[((azimuth + 22.5) / 45).toInt() % 8]
}

internal fun formatMinutes(minutes: Double?): String {
    if (minutes == null) return "--"
    val total = ((minutes.roundToInt() % 1440) + 1440) % 1440
    val h24 = total / 60
    val m = total % 60
    val h12 = (h24 % 12).let { if (it == 0) 12 else it }
    return "%02d:%02d %s".format(h12, m, if (h24 < 12) "AM" else "PM")
}

internal fun currentHourIn(zoneId: String): Float {
    val c = Calendar.getInstance(TimeZone.getTimeZone(zoneId))
    return c.get(Calendar.HOUR_OF_DAY) + c.get(Calendar.MINUTE) / 60f
}

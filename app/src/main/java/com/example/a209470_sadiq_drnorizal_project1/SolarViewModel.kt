package com.example.a209470_sadiq_drnorizal_project1

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Data class holding everything the user configures about their solar setup. */
data class SolarProfile(
    val name: String = "Solar Explorer",
    val city: String = "Bandar Baru Bangi",
    val place: String = "Evo Mall Bangi",
    val panelCount: Int = 6,
    val panelWatt: Int = 400,
    /** Average peak sun hours per day (Malaysia is roughly 4–5). */
    val sunHours: Double = 4.5,
    /** How many days the system has been generating. */
    val daysRunning: Int = 30,
    /** Electricity price in RM per kWh (editable; check your own TNB bill). */
    val tariffRm: Double = 0.40,
) {
    val systemKw: Double get() = panelCount * panelWatt / 1000.0

    /** Estimated energy produced per day. */
    val dailyKwh: Double get() = systemKw * sunHours

    /** Total energy accumulated since the system started. */
    val totalKwh: Double get() = dailyKwh * daysRunning

    /** Money saved on the electricity bill, in Ringgit Malaysia. */
    val savingsRm: Double get() = totalKwh * tariffRm
}

/** One appliance the user adds in the Appliance Planner (e.g. "Air-cond", 1000 W, 6 h/day). */
data class Appliance(
    val id: Long,
    val name: String,
    val watts: Int,
    val hoursPerDay: Double,
) {
    /** Energy this appliance uses per day. */
    val dailyKwh: Double get() = watts * hoursPerDay / 1000.0
}

/** Total daily energy used by all appliances. */
fun List<Appliance>.totalDailyKwh(): Double = sumOf { it.dailyKwh }

/** How much of the usage the solar production covers, from 0 to 100. */
fun coveragePercent(solarKwh: Double, usageKwh: Double): Double =
    if (usageKwh <= 0.0) 0.0 else (solarKwh / usageKwh * 100.0).coerceAtMost(100.0)

/**
 * One ViewModel instance is shared by every screen (it is created once in
 * [SolarApp]), so data entered on one screen shows up on all the others and
 * survives screen rotation. No Room / Firebase: state only.
 */
class SolarViewModel : ViewModel() {
    private val _profile = MutableStateFlow(SolarProfile())
    val profile: StateFlow<SolarProfile> = _profile.asStateFlow()

    // List of appliances (added in Appliance Planner, shown in Summary too).
    private val _appliances = MutableStateFlow<List<Appliance>>(emptyList())
    val appliances: StateFlow<List<Appliance>> = _appliances.asStateFlow()

    fun updateProfile(newProfile: SolarProfile) {
        _profile.value = newProfile
    }

    fun updateName(name: String) {
        _profile.update { it.copy(name = name) }
    }

    fun addAppliance(name: String, watts: Int, hoursPerDay: Double) {
        _appliances.update { it + Appliance(System.currentTimeMillis(), name, watts, hoursPerDay) }
    }

    fun removeAppliance(id: Long) {
        _appliances.update { list -> list.filterNot { it.id == id } }
    }
}

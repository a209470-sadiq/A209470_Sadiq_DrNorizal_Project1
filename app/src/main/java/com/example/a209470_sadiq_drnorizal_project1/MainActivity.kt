package com.example.a209470_sadiq_drnorizal_project1

/*
 * PROJECT 1 – SolarCalc (SDG 7: Affordable and Clean Energy)
 * Matric No : A209470
 *
 * FILE MAP (one job per file):
 *  MainActivity.kt        -> app entry point only
 *  SolarApp.kt            -> NavController + NavHost (who goes where)
 *  Routes.kt              -> the route names
 *  SolarViewModel.kt      -> SolarProfile, Appliance, SolarViewModel (shared state)
 *  Theme.kt               -> Material 3 colors, SolarCalcTheme, text styles, sizes
 *  HomeScreen.kt          -> Screen 1: Home
 *  SetupScreen.kt         -> Screen 2: form input
 *  SummaryScreen.kt       -> Screen 3: summary (shows profile + appliance coverage)
 *  SunArScreen.kt         -> Screen 4: Sun AR
 *  SolarManagerScreen.kt  -> Screen 5: calculation (kWh + RM saved)
 *  SunToolsScreen.kt      -> Screen 6: sun position tool
 *  AppliancePlannerScreen.kt -> Screen 7: ADD + DISPLAY appliances, solar coverage
 *  SunMath.kt             -> sun position maths
 *  Components.kt          -> shared UI pieces (scaffold, cards, form field)
 *  Icons.kt, DrawingHelpers.kt -> custom drawing
 */

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val transparent = android.graphics.Color.TRANSPARENT
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(transparent, transparent),
            navigationBarStyle = SystemBarStyle.light(transparent, transparent),
        )
        setContent { SolarCalcTheme { SolarApp() } }
    }
}

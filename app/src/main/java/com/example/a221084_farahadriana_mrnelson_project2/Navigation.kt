package com.example.a221084_farahadriana_mrnelson_project2

import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.a221084_farahadriana_mrnelson_project2.data.AppliancesData
import com.example.a221084_farahadriana_mrnelson_project2.data.UsageRecord
import com.example.a221084_farahadriana_mrnelson_project2.components.AppScaffold
import com.example.a221084_farahadriana_mrnelson_project2.ui.screens.*
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

@Composable
fun AppNavigation() {
    val nav = rememberNavController()
    val appViewModel: AppViewModel = viewModel()

    // Check Firebase Auth on startup
    // If currentUser is not null, user is still logged in from a previous session
    val startDestination = if (Firebase.auth.currentUser != null) "home" else "login"

    var applianceToEdit: AppliancesData? = null
    var recordToEdit: UsageRecord? = null

    fun extractApplianceName(text: String): String {
        val keywords = listOf("refrigerator", "fridge", "washing machine", "washer",
            "air conditioner", "aircond", "television", "tv", "microwave", "fan",
            "water heater", "iron", "dryer", "oven", "kettle", "rice cooker", "vacuum")
        val lower = text.lowercase()
        return keywords.firstOrNull { lower.contains(it) }
            ?.replaceFirstChar { it.uppercase() } ?: ""
    }

    NavHost(
        navController = nav,
        startDestination = startDestination
    ) {

        // Unauthenticated screens
        composable("login") {
            LoginScreen(
                onLoginSuccess = {
                    appViewModel.restoreDataAfterLogin()
                    nav.navigate("home") {
                        popUpTo("login") { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    nav.navigate("register")
                }
            )
        }

        composable("register") {
            RegisterScreen(
                navController = nav,
                onRegistered = {
                    nav.navigate("login") {
                        popUpTo("register") { inclusive = true }
                    }
                }
            )
        }

        // Authenticated screens
        composable("home") {
            AppScaffold(navController = nav) {
                HomeScreen(
                    viewModel = appViewModel,
                    onAddUsageClick = { nav.navigate("addUsage") { launchSingleTop = true } },
                    onLearnMoreTipsClick = { nav.navigate("tipsScreen") { launchSingleTop = true } }
                )
            }
        }

        composable("addUsage") {
            AppScaffold(navController = nav) {
                AddUsageScreen(
                    viewModel = appViewModel,
                    onBack = { nav.popBackStack() },
                    onSaved = { nav.navigate("usage") { launchSingleTop = true } }
                )
            }
        }

        composable("usage") {
            AppScaffold(navController = nav) {
                MyUsageScreen(
                    viewModel = appViewModel,
                    onAddUsageClick = { nav.navigate("addUsage") { launchSingleTop = true } },
                    onEditRecord = { record ->
                        recordToEdit = record
                        nav.navigate("editUsage")
                    }
                )
            }
        }

        composable("appliances") {
            AppScaffold(navController = nav) {
                MyApplianceScreen(
                    viewModel = appViewModel,
                    onEditAppliance = { appliance ->
                        applianceToEdit = appliance
                        nav.navigate("editAppliance")
                    }
                )
            }
        }

        composable("profile") {
            AppScaffold(navController = nav) {
                ProfileScreen(
                    viewModel = appViewModel,
                    onLogout = {
                        appViewModel.clearLocalDataOnLogout()
                        nav.navigate("login") {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }
        }

        composable("tipsScreen") {
            AppScaffold(navController = nav) {
                TipsScreen(onBack = { nav.popBackStack() })
            }
        }

        composable("editAppliance") {
            AppScaffold(navController = nav) {
                val appliance = applianceToEdit
                if (appliance != null) {
                    EditApplianceScreen(
                        appliance = appliance,
                        viewModel = appViewModel,
                        onBack = { nav.popBackStack() }
                    )
                }
            }
        }

        composable("editUsage") {
            AppScaffold(navController = nav) {
                val record = recordToEdit
                if (record != null) {
                    EditUsageScreen(
                        record = record,
                        viewModel = appViewModel,
                        onBack = { nav.popBackStack() }
                    )
                }
            }
        }

        composable("scanAppliance") {
            AppScaffold(navController = nav) {
                ScanApplianceScreen(
                    onBack = { nav.popBackStack() },
                    onWattageDetected = { detectedText, wattage ->
                        appViewModel.prefillApplianceName.value = extractApplianceName(detectedText)
                        appViewModel.prefillApplianceWatt.value = wattage
                        nav.navigate("appliances") {
                            popUpTo("appliances") { inclusive = true }
                        }
                    }
                )
            }
        }

        composable("monthlyTracking") {
            AppScaffold(navController = nav) {
                MonthlyTrackingScreen(viewModel = appViewModel)
            }
        }
    }
}
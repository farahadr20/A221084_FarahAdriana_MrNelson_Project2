package com.example.a221084_farahadriana_mrnelson_project2

import android.app.Application
import android.content.Context
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.a221084_farahadriana_mrnelson_project2.data.*
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class AppViewModel(application: Application) : AndroidViewModel(application) {

    val currentUserId: String?
        get() = Firebase.auth.currentUser?.uid

    val currentUserEmail: String?
        get() = Firebase.auth.currentUser?.email

    private val repository: EnergyRepository

    init {
        val db = AppDatabase.getDatabase(application)
        repository = EnergyRepository(db.applianceDao(), db.usageRecordDao())
    }

    private val appContext = application

    // Per-user SharedPreferences, by Firebase UID so each account has its own values
    private fun userPrefs() = appContext.getSharedPreferences(
        "user_prefs_${Firebase.auth.currentUser?.uid ?: "guest"}",
        Context.MODE_PRIVATE
    )

    var userName = mutableStateOf(userPrefs().getString("user_name", "User") ?: "User")
    var dailyLimit = mutableStateOf(userPrefs().getFloat("daily_limit", 0.0f).toDouble())

    fun loadProfile() {
        val prefs = userPrefs()
        userName.value = prefs.getString("user_name", "User") ?: "User"
        dailyLimit.value = prefs.getFloat("daily_limit", 0.0f).toDouble()
    }

    fun saveProfile() {
        userPrefs().edit()
            .putString("user_name", userName.value)
            .putFloat("daily_limit", dailyLimit.value.toFloat())
            .apply()
    }
    fun clearLocalDataOnLogout() {
        viewModelScope.launch {
            repository.clearAllData()
        }
    }
    fun restoreDataAfterLogin() {
        loadProfile()
        viewModelScope.launch {
            FirestoreSync.restoreUserData(repository)
        }
    }
    // Appliances
    val appliances = repository.allAppliances
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    var prefillApplianceName = mutableStateOf("")
    var prefillApplianceWatt = mutableStateOf(0)

    fun addAppliance(name: String, watt: Int) {
        viewModelScope.launch {
            // Room returns the new row's id
            val newId = repository.insertApplianceAndGetId(AppliancesData(name = name, watt = watt))
            val appliance = AppliancesData(id = newId.toInt(), name = name, watt = watt)
            FirestoreSync.syncAppliance(appliance)
        }
    }
    fun updateAppliance(appliance: AppliancesData) {
        viewModelScope.launch {
            repository.updateAppliance(appliance)
            FirestoreSync.syncAppliance(appliance)}
    }

    fun deleteAppliance(appliance: AppliancesData) {
        viewModelScope.launch {
            repository.deleteAppliance(appliance)
            FirestoreSync.deleteAppliance(appliance)
        }
    }

    // Usage Records
    val usageHistory = repository.allRecords
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val monthlyTotals = repository.monthlyTotals
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun getRecordsByMonth(month: String) = repository.getRecordsByMonth(month)

    fun addUsageRecord(applianceName: String, date: String, month: String, kWh: Double) {
        viewModelScope.launch {
            repository.insertRecord(
                UsageRecord(
                    applianceName = applianceName,
                    date = date,
                    month = month,
                    kWh = kWh
                )
            )
            FirestoreSync.syncUnsyncedRecords(repository)
        }
    }

    fun updateUsageRecord(record: UsageRecord) {
        viewModelScope.launch {
            repository.updateRecord(record)
            FirestoreSync.updateRecord(record)
        }
    }

    fun deleteUsageRecord(record: UsageRecord) {
        viewModelScope.launch {
            repository.deleteRecord(record)
            FirestoreSync.deleteRecord(record)}
    }

    fun getTotalKwhToday(): Double {
        val today = SimpleDateFormat("d/M/yyyy", Locale.getDefault()).format(Date())
        return usageHistory.value.filter { it.date == today }.sumOf { it.kWh }
    }

    fun getCurrentMonth(): String =
        SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(Date())
}
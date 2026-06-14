package com.example.a221084_farahadriana_mrnelson_project2.data

import com.example.a221084_farahadriana_mrnelson_project2.ui.screens.MonthlyTotal
import kotlinx.coroutines.flow.Flow

class EnergyRepository(
    private val applianceDao: ApplianceDao,
    private val usageRecordDao: UsageRecordDao
) {
    val allAppliances: Flow<List<AppliancesData>> = applianceDao.getAllAppliances()

    suspend fun insertAppliance(appliance: AppliancesData) =
        applianceDao.insertAppliance(appliance)

    suspend fun updateAppliance(appliance: AppliancesData) =
        applianceDao.updateAppliance(appliance)

    suspend fun deleteAppliance(appliance: AppliancesData) =
        applianceDao.deleteAppliance(appliance)

    val allRecords: Flow<List<UsageRecord>> = usageRecordDao.getAllRecords()

    val monthlyTotals: Flow<List<MonthlyTotal>> = usageRecordDao.getMonthlyTotals()

    fun getRecordsByMonth(month: String): Flow<List<UsageRecord>> =
        usageRecordDao.getRecordsByMonth(month)

    suspend fun insertRecord(record: UsageRecord) =
        usageRecordDao.insertRecord(record)

    suspend fun updateRecord(record: UsageRecord) =
        usageRecordDao.updateRecord(record)

    suspend fun deleteRecord(record: UsageRecord) =
        usageRecordDao.deleteRecord(record)

    suspend fun getUnsyncedRecords(): List<UsageRecord> =
        usageRecordDao.getUnsyncedRecords()

    suspend fun markAsSynced(id: Int) =
        usageRecordDao.markAsSynced(id)

    suspend fun clearAllData() {
        applianceDao.deleteAllAppliances()
        usageRecordDao.deleteAllRecords()
    }

    suspend fun insertApplianceAndGetId(appliance: AppliancesData): Long =
        applianceDao.insertApplianceAndGetId(appliance)
}
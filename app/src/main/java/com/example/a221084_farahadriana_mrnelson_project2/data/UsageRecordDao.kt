package com.example.a221084_farahadriana_mrnelson_project2.data

import androidx.room.*
import com.example.a221084_farahadriana_mrnelson_project2.ui.screens.MonthlyTotal
import kotlinx.coroutines.flow.Flow

@Dao
interface UsageRecordDao {
    //DESC bcs newer id first
    @Query("SELECT * FROM usage_records ORDER BY id DESC")
    fun getAllRecords(): Flow<List<UsageRecord>>

    //Monthly Chart query
    @Query("""
        SELECT month, SUM(kWh) as totalKwh, COUNT(*) as recordCount
                FROM usage_records
                GROUP BY month
                ORDER BY month DESC
        """)
    fun getMonthlyTotals(): Flow<List<MonthlyTotal>>

    //for specific one month
    @Query("" +
            "SELECT * FROM usage_records WHERE month = :month ORDER BY id DESC")
    fun getRecordsByMonth(month: String): Flow<List<UsageRecord>>

    // For Firestore sync, fetch only records not yet pushed to cloud
    @Query("SELECT * FROM usage_records WHERE isSyncedToCloud = 0")
    suspend fun getUnsyncedRecords(): List<UsageRecord>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: UsageRecord)

    @Update
    suspend fun updateRecord(record: UsageRecord)

    @Delete
    suspend fun deleteRecord(record: UsageRecord)

    // Called after Firestore confirms a record was uploaded
    @Query("UPDATE usage_records SET isSyncedToCloud = 1 WHERE id = :id")
    suspend fun markAsSynced(id: Int)

    @Query("DELETE FROM usage_records")
    suspend fun deleteAllRecords()
}
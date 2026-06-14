package com.example.a221084_farahadriana_mrnelson_project2.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow
@Dao
interface ApplianceDao {

    //Flow means this query is Reactive, UI will auto update
    @Query("SELECT * FROM appliances ORDER BY name ASC")
    fun getAllAppliances(): Flow<List<AppliancesData>>

    // suspend = runs on a background thread (coroutine)
    //if same id exists, overwrite it
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppliance(appliance: AppliancesData)

    @Update
    suspend fun updateAppliance(appliance: AppliancesData)

    @Delete
    suspend fun deleteAppliance(appliance: AppliancesData)

    @Query("DELETE FROM appliances")
    suspend fun deleteAllAppliances()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertApplianceAndGetId(appliance: AppliancesData): Long
}
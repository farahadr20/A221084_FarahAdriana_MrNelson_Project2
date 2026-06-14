package com.example.a221084_farahadriana_mrnelson_project2.data

import androidx.room.Entity
import androidx.room.PrimaryKey

//data class for usage entry
@Entity(tableName = "usage_records")
data class UsageRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val applianceName: String,
    val date: String,
    val month: String,
    val kWh: Double,
    val isSyncedToCloud: Boolean = false
)
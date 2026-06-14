package com.example.a221084_farahadriana_mrnelson_project2.data

import androidx.room.Entity
import androidx.room.PrimaryKey

//data class for appliance
@Entity(tableName = "appliances")
data class AppliancesData(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val watt: Int
)
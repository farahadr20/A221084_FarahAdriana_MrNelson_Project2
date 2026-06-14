package com.example.a221084_farahadriana_mrnelson_project2.data

import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.tasks.await

object FirestoreSync {
    private val db = Firebase.firestore
    private val userId: String?
        get() = Firebase.auth.currentUser?.uid

    // Usage Records

    suspend fun syncRecord(record: UsageRecord, repository: EnergyRepository) {
        val uid = userId ?: return
        try {
            val data = hashMapOf(
                "applianceName" to record.applianceName,
                "date" to record.date,
                "month" to record.month,
                "kWh" to record.kWh,
                "timestamp" to System.currentTimeMillis()
            )
            db.collection("users")
                .document(uid)
                .collection("usage")
                .document(record.id.toString())
                .set(data)
                .await()
            repository.markAsSynced(record.id)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun syncUnsyncedRecords(repository: EnergyRepository) {
        userId ?: return
        val unsynced = repository.getUnsyncedRecords()
        unsynced.forEach { record -> syncRecord(record, repository) }
    }

    // Appliances

    suspend fun syncAppliance(appliance: AppliancesData) {
        val uid = userId ?: return
        try {
            val data = hashMapOf(
                "name" to appliance.name,
                "watt" to appliance.watt
            )
            db.collection("users")
                .document(uid)
                .collection("appliances")
                .document(appliance.id.toString())
                .set(data)
                .await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun deleteAppliance(appliance: AppliancesData) {
        val uid = userId ?: return
        try {
            db.collection("users")
                .document(uid)
                .collection("appliances")
                .document(appliance.id.toString())
                .delete()
                .await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // Restore all user data from Firestore into Room after login

    suspend fun restoreUserData(repository: EnergyRepository) {
        val uid = userId ?: return
        try {
            // Restore appliances
            val applianceSnapshot = db.collection("users")
                .document(uid)
                .collection("appliances")
                .get()
                .await()

            applianceSnapshot.documents.forEach { doc ->
                val appliance = AppliancesData(
                    id = doc.id.toIntOrNull() ?: 0,
                    name = doc.getString("name") ?: "",
                    watt = doc.getLong("watt")?.toInt() ?: 0
                )
                repository.insertAppliance(appliance)
            }

            // Restore usage records
            val usageSnapshot = db.collection("users")
                .document(uid)
                .collection("usage")
                .get()
                .await()

            usageSnapshot.documents.forEach { doc ->
                val id = doc.id.toIntOrNull()
                if (id == null || id == 0) return@forEach  // skip corrupt/invalid docs

                val date = doc.getString("date") ?: ""
                // Derive month from date ("d/M/yyyy" -> "yyyy-MM") if month field is missing
                var month = doc.getString("month") ?: ""
                if (month.isBlank() && date.isNotBlank()) {
                    runCatching {
                        val parts = date.split("/")
                        if (parts.size == 3) {
                            val m = parts[1].trim().padStart(2, '0')
                            val y = parts[2].trim()
                            month = "$y-$m"
                        }
                    }
                }

                val record = UsageRecord(
                    id = id,
                    applianceName = doc.getString("applianceName") ?: "",
                    date = date,
                    month = month,
                    kWh = doc.getDouble("kWh") ?: 0.0,
                    isSyncedToCloud = true
                )
                repository.insertRecord(record)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun updateRecord(record: UsageRecord) {
        val uid = userId ?: return
        try {
            val data = hashMapOf(
                "applianceName" to record.applianceName,
                "date" to record.date,
                "month" to record.month,
                "kWh" to record.kWh,
                "timestamp" to System.currentTimeMillis()
            )
            db.collection("users")
                .document(uid)
                .collection("usage")
                .document(record.id.toString())
                .set(data)
                .await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun deleteRecord(record: UsageRecord) {
        val uid = userId ?: return
        try {
            db.collection("users")
                .document(uid)
                .collection("usage")
                .document(record.id.toString())
                .delete()
                .await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
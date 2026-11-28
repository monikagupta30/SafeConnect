package com.safeconnect.app

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "emergency_contacts")
data class EmergencyContact(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phone: String,
    val relation: String
)

@Entity(tableName = "safety_alerts")
data class SafetyAlertLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: String,
    val location: String,
    val status: String
)
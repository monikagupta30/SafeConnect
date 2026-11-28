package com.safeconnect.app

import kotlinx.coroutines.flow.Flow

class SafetyRepository(
    private val dao: SafetyDao = createSafetyDatabase().safetyDao()
) {
    val contacts: Flow<List<EmergencyContact>> = dao.observeContacts()
    val alerts: Flow<List<SafetyAlertLog>> = dao.observeAlerts()

    suspend fun seedInitialDataIfEmpty() {
        if (dao.getContactCount() == 0) {
            dao.insertContact(EmergencyContact(name = "Mom", phone = "+91 9876543210", relation = "Parent"))
            dao.insertContact(EmergencyContact(name = "Police Helpline", phone = "112", relation = "Emergency"))
            dao.insertAlert(
                SafetyAlertLog(
                    timestamp = "Initial Setup",
                    location = "Safe Zone",
                    status = "System Ready"
                )
            )
        }
    }

    suspend fun addContact(name: String, phone: String, relation: String) {
        dao.insertContact(EmergencyContact(name = name, phone = phone, relation = relation))
    }

    suspend fun removeContact(id: Long) {
        dao.deleteContact(id)
    }

    suspend fun triggerSosAlert(location: String) {
        dao.insertAlert(
            SafetyAlertLog(
                timestamp = "Just Now",
                location = location,
                status = "SOS Alert Dispatched"
            )
        )
    }
}
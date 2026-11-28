package com.safeconnect.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class SafetyUiState(
    val selectedTab: Int = 0,
    val isSosActive: Boolean = false,
    val isLiveLocationSharing: Boolean = true,
    val currentLocation: String = "Sector 62, Noida (28.6273° N, 77.3725° E)",
    val statusMessage: String? = null
)

class SafetyViewModel(
    private val repository: SafetyRepository = SafetyRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(SafetyUiState())
    val uiState: StateFlow<SafetyUiState> = _uiState.asStateFlow()

    val contacts: StateFlow<List<EmergencyContact>> = repository.contacts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val alerts: StateFlow<List<SafetyAlertLog>> = repository.alerts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            repository.seedInitialDataIfEmpty()
        }
    }

    fun selectTab(index: Int) {
        _uiState.value = _uiState.value.copy(selectedTab = index, statusMessage = null)
    }

    fun triggerSos() {
        val loc = _uiState.value.currentLocation
        viewModelScope.launch {
            repository.triggerSosAlert(loc)
        }
        _uiState.value = _uiState.value.copy(
            isSosActive = true,
            statusMessage = "SOS Alert saved to DB & sent to ${contacts.value.size} contacts!"
        )
    }

    fun cancelSos() {
        _uiState.value = _uiState.value.copy(
            isSosActive = false,
            statusMessage = "SOS Cancelled. Marked as Safe."
        )
    }

    fun toggleLocationSharing() {
        val current = _uiState.value.isLiveLocationSharing
        _uiState.value = _uiState.value.copy(
            isLiveLocationSharing = !current,
            statusMessage = if (!current) "Live Location Sharing Enabled" else "Live Location Paused"
        )
    }

    fun addEmergencyContact(name: String, phone: String, relation: String) {
        if (name.isBlank() || phone.isBlank()) return
        viewModelScope.launch {
            repository.addContact(name.trim(), phone.trim(), relation.ifBlank { "Trusted" })
        }
        _uiState.value = _uiState.value.copy(statusMessage = "$name saved to SQLite Database")
    }

    fun removeEmergencyContact(id: Long) {
        viewModelScope.launch {
            repository.removeContact(id)
        }
    }
}
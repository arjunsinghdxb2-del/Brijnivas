package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CrmDatabase
import com.example.data.CrmRepository
import com.example.data.FollowUpLog
import com.example.data.Lead
import com.example.data.Property
import com.example.data.TaskEvent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay

class CrmViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: CrmRepository

    val allProperties: StateFlow<List<Property>>
    val allLeads: StateFlow<List<Lead>>
    val allFollowUpLogs: StateFlow<List<FollowUpLog>>
    val allTaskEvents: StateFlow<List<TaskEvent>>

    // Custom sync state
    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    private val _isOnline = MutableStateFlow(true)
    val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()

    fun toggleOnlineStatus() {
        val newStatus = !_isOnline.value
        _isOnline.value = newStatus
        if (newStatus) {
            _syncMessage.value = "Back Online. Sync mechanism available."
        } else {
            _syncMessage.value = "Working Offline. Updates saved locally."
        }
    }

    private val _syncMessage = MutableStateFlow("Live Synced with Cloud")
    val syncMessage: StateFlow<String> = _syncMessage.asStateFlow()

    private val _hasOfflineChanges = MutableStateFlow(false)
    val hasOfflineChanges: StateFlow<Boolean> = _hasOfflineChanges.asStateFlow()

    // Roles and Permissions implementation
    private val _currentRole = MutableStateFlow("Administrator") // Administrator, Sales Manager, Sales Representative
    val currentRole: StateFlow<String> = _currentRole.asStateFlow()

    private val _currentUserRep = MutableStateFlow("Rohan Sharma") // Rohan Sharma, Priya Patel
    val currentUserRep: StateFlow<String> = _currentUserRep.asStateFlow()

    init {
        val database = CrmDatabase.getDatabase(application)
        val dao = database.crmDao()
        repository = CrmRepository(dao)

        // Prepopulate default data if db is empty
        viewModelScope.launch {
            repository.checkAndPrepopulate()
            checkOfflineStatus()
        }

        allProperties = repository.allProperties.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        allLeads = repository.allLeads.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        allFollowUpLogs = repository.allFollowUpLogs.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        allTaskEvents = repository.allTaskEvents.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    fun setRole(role: String) {
        _currentRole.value = role
    }

    fun setCurrentUserRep(rep: String) {
        _currentUserRep.value = rep
    }

    private suspend fun checkOfflineStatus() {
        val props = allProperties.value
        val leads = allLeads.value
        val hasOffline = props.any { !it.isSynced } || leads.any { !it.isSynced }
        _hasOfflineChanges.value = hasOffline
    }

    // Property Operations
    fun saveProperty(
        id: Int = 0,
        title: String,
        location: String,
        price: String,
        type: String,
        purpose: String,
        bedrooms: Int,
        area: String,
        status: String,
        furnishing: String,
        description: String,
        ownerName: String,
        ownerPhone: String,
        imageUrl: String,
        amenities: String
    ) {
        viewModelScope.launch {
            val isEditing = id != 0
            val defaultImg = imageUrl.ifBlank {
                when {
                    type.contains("Villa", true) -> "https://images.unsplash.com/photo-1613977257363-707ba9348227?w=600"
                    type.contains("Plot", true) -> "https://images.unsplash.com/photo-1500382017468-9049fed747ef?w=600"
                    type.contains("Commercial", true) -> "https://images.unsplash.com/photo-1497366216548-37526070297c?w=600"
                    else -> "https://images.unsplash.com/photo-1545324418-cc1a3fa10c00?w=600"
                }
            }

            val prop = Property(
                id = id,
                title = title,
                location = location,
                price = price,
                type = type,
                purpose = purpose,
                bedrooms = bedrooms,
                area = area,
                status = status,
                furnishing = furnishing,
                description = description,
                ownerName = ownerName,
                ownerPhone = ownerPhone,
                imageUrl = defaultImg,
                amenities = amenities,
                isSynced = false // Added/Modified offline first!
            )

            if (isEditing) {
                repository.updateProperty(prop)
            } else {
                repository.insertProperty(prop)
            }
            _hasOfflineChanges.value = true
        }
    }

    fun deleteProperty(id: Int) {
        viewModelScope.launch {
            repository.deletePropertyById(id)
            checkOfflineStatus()
        }
    }

    // Lead Operations
    fun saveLead(
        id: Int = 0,
        name: String,
        phone: String,
        email: String,
        requirement: String,
        purpose: String,
        budget: String,
        status: String,
        pipelineStage: String,
        notes: String,
        assignedTo: String = "Rohan Sharma"
    ) {
        viewModelScope.launch {
            val isEditing = id != 0
            val lead = Lead(
                id = id,
                name = name,
                phone = phone,
                email = email,
                requirement = requirement,
                purpose = purpose,
                budget = budget,
                status = status,
                pipelineStage = pipelineStage,
                notes = notes,
                assignedTo = assignedTo,
                isSynced = false // Mark offline edited
            )

            if (isEditing) {
                repository.updateLead(lead)
            } else {
                repository.insertLead(lead)
            }
            _hasOfflineChanges.value = true
        }
    }

    // Task & Calendar Event Operations
    fun saveTaskEvent(
        id: Int = 0,
        leadId: Int?,
        leadName: String?,
        title: String,
        description: String,
        type: String, // Call, Meeting, To-Do
        dueDate: String,
        dueTime: String,
        hasReminder: Boolean = false,
        isCompleted: Boolean = false
    ) {
        viewModelScope.launch {
            val isEditing = id != 0
            val event = TaskEvent(
                id = id,
                leadId = leadId,
                leadName = leadName,
                title = title,
                description = description,
                type = type,
                dueDate = dueDate,
                dueTime = dueTime,
                hasReminder = hasReminder,
                isCompleted = isCompleted
            )
            if (isEditing) {
                repository.updateTaskEvent(event)
            } else {
                repository.insertTaskEvent(event)
            }
        }
    }

    fun toggleTaskCompleted(task: TaskEvent) {
        viewModelScope.launch {
            repository.updateTaskEvent(task.copy(isCompleted = !task.isCompleted))
        }
    }

    fun deleteTaskEvent(id: Int) {
        viewModelScope.launch {
            repository.deleteTaskEventById(id)
        }
    }

    fun updateLeadStage(lead: Lead, newStage: String) {
        viewModelScope.launch {
            val updated = lead.copy(pipelineStage = newStage, isSynced = false)
            repository.updateLead(updated)
            _hasOfflineChanges.value = true
        }
    }

    fun deleteLead(id: Int) {
        viewModelScope.launch {
            repository.deleteLeadById(id)
            checkOfflineStatus()
        }
    }

    // Automated Followups (Email/WhatsApp/Call Integration & Triggers)
    fun triggerFollowUp(lead: Lead, followUpType: String, templateName: String) {
        viewModelScope.launch {
            // Log immediate Draft / Sent follow-up
            val logId = repository.insertFollowUpLog(
                FollowUpLog(
                    leadId = lead.id,
                    leadName = lead.name,
                    type = followUpType,
                    templateName = templateName,
                    status = "Sent"
                )
            )

            // Simulate email tracking click responses with slight delay
            if (followUpType == "Email" || followUpType == "WhatsApp") {
                delay(3000)
                repository.insertFollowUpLog(
                    FollowUpLog(
                        id = logId.toInt(),
                        leadId = lead.id,
                        leadName = lead.name,
                        type = followUpType,
                        templateName = templateName,
                        status = "Opened"
                    )
                )

                delay(4000)
                repository.insertFollowUpLog(
                    FollowUpLog(
                        id = logId.toInt(),
                        leadId = lead.id,
                        leadName = lead.name,
                        type = followUpType,
                        templateName = templateName,
                        status = "Clicked"
                    )
                )
            }
        }
    }

    fun clearFollowUps() {
        viewModelScope.launch {
            repository.clearFollowUpLogs()
        }
    }

    // Synchronize Offline Data
    fun syncNow() {
        viewModelScope.launch {
            if (!_isOnline.value) {
                _syncMessage.value = "Cannot Sync: Device is currently Offline."
                return@launch
            }
            if (_isSyncing.value) return@launch
            _isSyncing.value = true
            _syncMessage.value = "Synchronizing data..."

            // Simulate server network call
            delay(1800)

            // Dynamic count calculation
            val unsyncedProps = allProperties.value.filter { !it.isSynced }
            val unsyncedLeads = allLeads.value.filter { !it.isSynced }
            val totalSynced = unsyncedProps.size + unsyncedLeads.size

            // Update local Room database items to Synced
            unsyncedProps.forEach {
                repository.updateProperty(it.copy(isSynced = true))
            }
            unsyncedLeads.forEach {
                repository.updateLead(it.copy(isSynced = true))
            }

            _isSyncing.value = false
            _hasOfflineChanges.value = false
            _syncMessage.value = if (totalSynced > 0) {
                "Synced successfully! Pushed $totalSynced changes to Cloud server."
            } else {
                "Synced! All data is already up-to-date."
            }
        }
    }
}

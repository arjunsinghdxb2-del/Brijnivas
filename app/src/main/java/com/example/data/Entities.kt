package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "properties")
data class Property(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val location: String,
    val price: String,
    val type: String, // Apartment, Villa, Plot, Commercial, Farmhouse
    val purpose: String, // Sale, Rent
    val bedrooms: Int,
    val area: String,
    val status: String,
    val furnishing: String,
    val description: String,
    val ownerName: String,
    val ownerPhone: String,
    val imageUrl: String,
    val amenities: String, // comma-separated, e.g. "Parking, Gym, WiFi"
    val isSynced: Boolean = true,
    val views: Int = (10..150).random()
)

@Entity(tableName = "leads")
data class Lead(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val phone: String,
    val email: String,
    val requirement: String,
    val purpose: String, // Buy, Rent
    val budget: String,
    val status: String, // Hot, Warm, Cold
    val pipelineStage: String, // New Lead, Contacted, Visit Done, Deal Closed
    val notes: String = "",
    val assignedTo: String = "Rohan Sharma", // Dedicated sales rep name
    val timeAdded: Long = System.currentTimeMillis(),
    val isSynced: Boolean = true
)

@Entity(tableName = "task_events")
data class TaskEvent(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val leadId: Int?,
    val leadName: String?,
    val title: String,
    val description: String,
    val type: String, // "Call", "Meeting", "To-Do"
    val dueDate: String, // YYYY-MM-DD
    val dueTime: String, // HH:MM
    val hasReminder: Boolean = false,
    val isCompleted: Boolean = false
)

@Entity(tableName = "follow_up_logs")
data class FollowUpLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val leadId: Int,
    val leadName: String,
    val type: String, // Email, WhatsApp, Call
    val templateName: String, // Day 0 Welcome, Day 1 Matches, Day 3 Site Visit, Day 7 Followup
    val timestamp: Long = System.currentTimeMillis(),
    val status: String // Draft, Sent, Read, Clicked
)

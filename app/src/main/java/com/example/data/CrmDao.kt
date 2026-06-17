package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CrmDao {

    // Properties
    @Query("SELECT * FROM properties ORDER BY id DESC")
    fun getAllProperties(): Flow<List<Property>>

    @Query("SELECT * FROM properties WHERE purpose = :purpose ORDER BY id DESC")
    fun getPropertiesByPurpose(purpose: String): Flow<List<Property>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProperty(property: Property): Long

    @Update
    suspend fun updateProperty(property: Property)

    @Query("DELETE FROM properties WHERE id = :id")
    suspend fun deletePropertyById(id: Int)

    // Leads
    @Query("SELECT * FROM leads ORDER BY timeAdded DESC")
    fun getAllLeads(): Flow<List<Lead>>

    @Query("SELECT * FROM leads WHERE purpose = :purpose ORDER BY timeAdded DESC")
    fun getLeadsByPurpose(purpose: String): Flow<List<Lead>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLead(lead: Lead): Long

    @Update
    suspend fun updateLead(lead: Lead)

    @Query("DELETE FROM leads WHERE id = :id")
    suspend fun deleteLeadById(id: Int)

    // Follow-Up Logs
    @Query("SELECT * FROM follow_up_logs ORDER BY timestamp DESC")
    fun getAllFollowUpLogs(): Flow<List<FollowUpLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFollowUpLog(log: FollowUpLog): Long

    @Query("DELETE FROM follow_up_logs")
    suspend fun clearAllFollowUpLogs()

    // Task & Calendar Events
    @Query("SELECT * FROM task_events ORDER BY dueDate ASC, dueTime ASC")
    fun getAllTaskEvents(): Flow<List<TaskEvent>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTaskEvent(taskEvent: TaskEvent): Long

    @Update
    suspend fun updateTaskEvent(taskEvent: TaskEvent)

    @Query("DELETE FROM task_events WHERE id = :id")
    suspend fun deleteTaskEventById(id: Int)
}

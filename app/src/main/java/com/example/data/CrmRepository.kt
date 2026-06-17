package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class CrmRepository(private val crmDao: CrmDao) {

    val allProperties: Flow<List<Property>> = crmDao.getAllProperties()
    val allLeads: Flow<List<Lead>> = crmDao.getAllLeads()
    val allFollowUpLogs: Flow<List<FollowUpLog>> = crmDao.getAllFollowUpLogs()
    val allTaskEvents: Flow<List<TaskEvent>> = crmDao.getAllTaskEvents()

    fun getPropertiesByPurpose(purpose: String): Flow<List<Property>> =
        crmDao.getPropertiesByPurpose(purpose)

    fun getLeadsByPurpose(purpose: String): Flow<List<Lead>> =
        crmDao.getLeadsByPurpose(purpose)

    suspend fun insertTaskEvent(event: TaskEvent): Long = withContext(Dispatchers.IO) {
        crmDao.insertTaskEvent(event)
    }

    suspend fun updateTaskEvent(event: TaskEvent) = withContext(Dispatchers.IO) {
        crmDao.updateTaskEvent(event)
    }

    suspend fun deleteTaskEventById(id: Int) = withContext(Dispatchers.IO) {
        crmDao.deleteTaskEventById(id)
    }

    suspend fun insertProperty(property: Property): Long = withContext(Dispatchers.IO) {
        crmDao.insertProperty(property)
    }

    suspend fun updateProperty(property: Property) = withContext(Dispatchers.IO) {
        crmDao.updateProperty(property)
    }

    suspend fun deletePropertyById(id: Int) = withContext(Dispatchers.IO) {
        crmDao.deletePropertyById(id)
    }

    suspend fun insertLead(lead: Lead): Long = withContext(Dispatchers.IO) {
        crmDao.insertLead(lead)
    }

    suspend fun updateLead(lead: Lead) = withContext(Dispatchers.IO) {
        crmDao.updateLead(lead)
    }

    suspend fun deleteLeadById(id: Int) = withContext(Dispatchers.IO) {
        crmDao.deleteLeadById(id)
    }

    suspend fun insertFollowUpLog(log: FollowUpLog): Long = withContext(Dispatchers.IO) {
        crmDao.insertFollowUpLog(log)
    }

    suspend fun clearFollowUpLogs() = withContext(Dispatchers.IO) {
        crmDao.clearAllFollowUpLogs()
    }

    suspend fun checkAndPrepopulate() = withContext(Dispatchers.IO) {
        val existingProps = crmDao.getAllProperties().first()
        if (existingProps.isEmpty()) {
            val defaultProperties = listOf(
                Property(
                    title = "Luxury 3BHK Apartment",
                    location = "Omaxe Eternity, Vrindavan",
                    price = "₹45 Lakh",
                    type = "Apartment/Flat",
                    purpose = "Sale",
                    bedrooms = 3,
                    area = "1450 sqft",
                    status = "Ready",
                    furnishing = "Semi-furnished",
                    description = "Premium gated society 3BHK with modern modular kitchen and 2 balconies near Banke Bihari Temple. Complete wood work and designer fall ceiling.",
                    ownerName = "Nikhil Goswami",
                    ownerPhone = "+919876543210",
                    imageUrl = "https://images.unsplash.com/photo-1545324418-cc1a3fa10c00?w=600",
                    amenities = "🅿️ Parking, 🏋️ Gym, ⚡ Power Backup, 🛗 Lift, 🛡️ Security"
                ),
                Property(
                    title = "Premium Duplex Villa",
                    location = "Govardhan Road, Mathura",
                    price = "₹1.2 Crore",
                    type = "Villa",
                    purpose = "Sale",
                    bedrooms = 4,
                    area = "3500 sqft",
                    status = "Ready",
                    furnishing = "Unfurnished",
                    description = "Magnificent 4BHK individual duplex villa with expansive private terrace, modern dynamic architecture, and separate servant room.",
                    ownerName = "Aditya Chaturvedi",
                    ownerPhone = "+919988776655",
                    imageUrl = "https://images.unsplash.com/photo-1613977257363-707ba9348227?w=600",
                    amenities = "🅿️ Parking, 🏊 Pool, 🌿 Garden, 🛡️ Security, ⚡ Power Backup"
                ),
                Property(
                    title = "200 sqyd Corner Plot",
                    location = "Masani Bypass Road, Mathura",
                    price = "₹28 Lakh",
                    type = "Plot",
                    purpose = "Sale",
                    bedrooms = 0,
                    area = "200 sqyd",
                    status = "Ready",
                    furnishing = "Unfurnished",
                    description = "Perfect corner plot facing 30 feet wide road. Fully gated colony with immediate registry and possession. Highly appreciating area.",
                    ownerName = "Brajesh Sharma",
                    ownerPhone = "+919765432100",
                    imageUrl = "https://images.unsplash.com/photo-1500382017468-9049fed747ef?w=600",
                    amenities = "🅿️ Road Facing, 📐 Corner Plot"
                ),
                Property(
                    title = "2BHK Modern Flat",
                    location = "Radha Valley, Civil Lines",
                    price = "₹18,000/mo",
                    type = "Apartment/Flat",
                    purpose = "Rent",
                    bedrooms = 2,
                    area = "980 sqft",
                    status = "Ready",
                    furnishing = "Fully Furnished",
                    description = "Gorgeously furnished 2BHK flat with ACs, double beds, wardrobe, smart TV, washing machine, and complete dining area.",
                    ownerName = "Mahesh Goswami",
                    ownerPhone = "+919452003822",
                    imageUrl = "https://images.unsplash.com/photo-1522708323590-d24dbb6b0267?w=600",
                    amenities = "🅿️ Parking, 📡 WiFi, ⚡ Power Backup, 🛡️ Security"
                ),
                Property(
                    title = "Studio Apartment",
                    location = "Krishna Nagar, Mathura",
                    price = "₹8,500/mo",
                    type = "Apartment/Flat",
                    purpose = "Rent",
                    bedrooms = 1,
                    area = "450 sqft",
                    status = "Ready",
                    furnishing = "Fully Furnished",
                    description = "Cozy single occupancy fully-loaded studio apartment. Near markets and central hospital. Ideal for corporate workers / singles.",
                    ownerName = "Shyam Sunder",
                    ownerPhone = "+919812345678",
                    imageUrl = "https://images.unsplash.com/photo-1554995207-c18c203602cb?w=600",
                    amenities = "📡 WiFi, ⚡ Power Backup, 🛗 Lift, 🅿️ Parking"
                ),
                Property(
                    title = "Commercial Shop NH2",
                    location = "Opposite Highway Plaza, NH-2",
                    price = "₹35,000/mo",
                    type = "Commercial",
                    purpose = "Rent",
                    bedrooms = 0,
                    area = "600 sqft",
                    status = "Ready",
                    furnishing = "Unfurnished",
                    description = "Ground floor shop with 18ft frontage directly on Delhi-Mathura highway. Massive visibility, heavy traffic, ready for immediate shop setup.",
                    ownerName = "R.K. Aggarwal",
                    ownerPhone = "+919654321001",
                    imageUrl = "https://images.unsplash.com/photo-1497366216548-37526070297c?w=600",
                    amenities = "🅿️ Parking, ⚡ Power Backup, 🛡️ Security"
                )
            )
            for (prop in defaultProperties) {
                crmDao.insertProperty(prop)
            }
        }

        val existingLeads = crmDao.getAllLeads().first()
        if (existingLeads.isEmpty()) {
            val defaultLeads = listOf(
                Lead(
                    name = "Ramesh Sharma",
                    phone = "9876543210",
                    email = "ramesh.sharma@gmail.com",
                    requirement = "3BHK Apartment Vrindavan",
                    purpose = "Buy",
                    budget = "₹45 Lakh",
                    status = "Hot",
                    pipelineStage = "Visit Done",
                    notes = "Visited Omaxe 3BHK yesterday. Family loved the design and flat layout. Wants to process loan options. Send welcome kit details.",
                    assignedTo = "Rohan Sharma"
                ),
                Lead(
                    name = "Sunita Agarwal",
                    phone = "9812345678",
                    email = "sunita.ag@outlook.com",
                    requirement = "Plot Civil Lines",
                    purpose = "Buy",
                    budget = "₹25 Lakh",
                    status = "Warm",
                    pipelineStage = "Contacted",
                    notes = "Looking for safe colony plots around Civil Lines or Bypass. Advised Masani Bypass corner plot. Waiting for husband to inspect.",
                    assignedTo = "Rohan Sharma"
                ),
                Lead(
                    name = "Vinod Gupta",
                    phone = "9988776655",
                    email = "vgupta.corp@gmail.com",
                    requirement = "Villa Govardhan Road",
                    purpose = "Buy",
                    budget = "₹1.2 Crore",
                    status = "Hot",
                    pipelineStage = "New Lead",
                    notes = "Inquired about Govardhan Villa from portal. High budget corporate client. Prefers ready to move with double parking. Urgent buyer.",
                    assignedTo = "Priya Patel"
                ),
                Lead(
                    name = "Priya Verma",
                    phone = "9765432100",
                    email = "priya.verma9@yahoo.com",
                    requirement = "1BHK Rent Fully Furnished",
                    purpose = "Rent",
                    budget = "₹10,000/mo",
                    status = "Cold",
                    pipelineStage = "New Lead",
                    notes = "Inbound query for rented studio. Budget is rigid at 9-10K maximum. Shared Krishna Nagar Studio info.",
                    assignedTo = "Rohan Sharma"
                ),
                Lead(
                    name = "Arun Kumar",
                    phone = "9654321001",
                    email = "arun.kmr@gmail.com",
                    requirement = "2BHK Rent Radha Valley",
                    purpose = "Rent",
                    budget = "₹18,000/mo",
                    status = "Warm",
                    pipelineStage = "Contacted",
                    notes = "Wants fully furnished 2BHK in Radha Valley. Scheduled a call for Sunday morning. Prefers long lease.",
                    assignedTo = "Priya Patel"
                ),
                Lead(
                    name = "Mahesh Singh",
                    phone = "9554321002",
                    email = "msingh.realtor@outlook.com",
                    requirement = "Commercial Shop NH2",
                    purpose = "Rent",
                    budget = "₹35,000/mo",
                    status = "Hot",
                    pipelineStage = "Deal Closed",
                    notes = "Finalized contract for Highway Shop. Token amount received, registration papers sent for signature. Closed Deal!",
                    assignedTo = "Rohan Sharma"
                )
            )
            for (lead in defaultLeads) {
                crmDao.insertLead(lead)
            }
        }

        val existingLogs = crmDao.getAllFollowUpLogs().first()
        if (existingLogs.isEmpty()) {
            val defaultLogs = listOf(
                FollowUpLog(
                    leadId = 1,
                    leadName = "Ramesh Sharma",
                    type = "Email",
                    templateName = "Day 0 Welcome Kit",
                    status = "Opened"
                ),
                FollowUpLog(
                    leadId = 1,
                    leadName = "Ramesh Sharma",
                    type = "WhatsApp",
                    templateName = "Day 1 Matches Shared",
                    status = "Clicked"
                ),
                FollowUpLog(
                    leadId = 2,
                    leadName = "Sunita Agarwal",
                    type = "Email",
                    templateName = "Day 0 Welcome Kit",
                    status = "Sent"
                ),
                FollowUpLog(
                    leadId = 3,
                    leadName = "Vinod Gupta",
                    type = "Call",
                    templateName = "First Outbound Call",
                    status = "Sent"
                )
            )
            for (log in defaultLogs) {
                crmDao.insertFollowUpLog(log)
            }
        }

        val existingTasks = crmDao.getAllTaskEvents().first()
        if (existingTasks.isEmpty()) {
            val defaultTasks = listOf(
                TaskEvent(
                    leadId = 1,
                    leadName = "Ramesh Sharma",
                    title = "📞 Follow-up Call: Loan status query",
                    description = "Talk about interest rates. They preferred 8.2% option.",
                    type = "Call",
                    dueDate = "2026-06-20",
                    dueTime = "11:30",
                    hasReminder = true,
                    isCompleted = false
                ),
                TaskEvent(
                    leadId = 3,
                    leadName = "Vinod Gupta",
                    title = "🤝 In-person Meeting: Villa Site Tour",
                    description = "Coordinate with Aditya Chaturvedi (owner) to open Govardhan Duplex Villa for physical walkthrough.",
                    type = "Meeting",
                    dueDate = "2026-06-22",
                    dueTime = "10:00",
                    hasReminder = true,
                    isCompleted = false
                ),
                TaskEvent(
                    leadId = 2,
                    leadName = "Sunita Agarwal",
                    title = "📝 To-Do: Prepare Plot agreement NOC copy",
                    description = "Procure Masani road clearance copy and corner layout layout sketch.",
                    type = "To-Do",
                    dueDate = "2026-06-19",
                    dueTime = "15:00",
                    hasReminder = false,
                    isCompleted = false
                ),
                TaskEvent(
                    leadId = 5,
                    leadName = "Arun Kumar",
                    title = "📞 Follow-up Call: Rental verification",
                    description = "Verify employment details. Confirm 24 months lock-in period.",
                    type = "Call",
                    dueDate = "2026-06-18",
                    dueTime = "17:00",
                    hasReminder = true,
                    isCompleted = true
                )
            )
            for (task in defaultTasks) {
                crmDao.insertTaskEvent(task)
            }
        }
    }
}

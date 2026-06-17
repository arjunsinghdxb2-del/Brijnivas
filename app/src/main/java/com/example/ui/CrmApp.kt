package com.example.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.example.data.FollowUpLog
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Lead
import com.example.data.Property
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CrmApp(viewModel: CrmViewModel) {
    val context = LocalContext.current

    val properties by viewModel.allProperties.collectAsState()
    val leads by viewModel.allLeads.collectAsState()
    val followUpLogs by viewModel.allFollowUpLogs.collectAsState()
    val taskEvents by viewModel.allTaskEvents.collectAsState()

    val currentRole by viewModel.currentRole.collectAsState()
    val currentUserRep by viewModel.currentUserRep.collectAsState()

    val isSyncing by viewModel.isSyncing.collectAsState()
    val isOnline by viewModel.isOnline.collectAsState()
    val syncMessage by viewModel.syncMessage.collectAsState()
    val hasOfflineChanges by viewModel.hasOfflineChanges.collectAsState()

    var currentScreen by remember { mutableStateOf("dashboard") }

    // Dialog state
    var showAddPropertyDialog by remember { mutableStateOf(false) }
    var showAddLeadDialog by remember { mutableStateOf(false) }
    var selectedPropertyForDetail by remember { mutableStateOf<Property?>(null) }
    var selectedLeadForDetail by remember { mutableStateOf<Lead?>(null) }
    var templateLeadSelected by remember { mutableStateOf<Lead?>(null) }

    // Role-based Client Filter:
    // "Sales Representative" only accesses leads explicitly assigned to them.
    // "Administrator" and "Sales Manager" can access all records.
    val filteredLeads = remember(leads, currentRole, currentUserRep) {
        when (currentRole) {
            "Sales Representative" -> leads.filter { it.assignedTo == currentUserRep }
            else -> leads
        }
    }

    // Role-based Tasks Filter:
    // Representatives observe only task plans related to their owned clients.
    val filteredTasks = remember(taskEvents, currentRole, currentUserRep, leads) {
        when (currentRole) {
            "Sales Representative" -> {
                val ownedLeadIds = leads.filter { it.assignedTo == currentUserRep }.map { it.id }.toSet()
                taskEvents.filter { it.leadId == null || ownedLeadIds.contains(it.leadId) }
            }
            else -> taskEvents
        }
    }

    Scaffold(
        topBar = {
            Surface(
                color = NavyPrimary,
                tonalElevation = 6.dp,
                shadowElevation = 4.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "BrijNivas CRM",
                                    color = GoldAccent,
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "🏢",
                                    fontSize = 16.sp
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Smart Real Estate Hub • Mathura",
                                    color = Color.White.copy(alpha = 0.75f),
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                
                                // Beautiful Interactive Connection/Sync Status Pill
                                val statusBg = when {
                                    isSyncing -> Color(0xFFFEF3C7)
                                    !isOnline -> Color(0xFFFEE2E2)
                                    else -> Color(0xFFD1FAE5)
                                }
                                val statusTextColor = when {
                                    isSyncing -> Color(0xFFB45309)
                                    !isOnline -> Color(0xFFB91C1C)
                                    else -> Color(0xFF047857)
                                }
                                val statusLabel = when {
                                    isSyncing -> "Syncing..."
                                    !isOnline -> "Offline"
                                    else -> "Online"
                                }
                                val statusIcon = if (isSyncing) Icons.Default.Refresh else if (!isOnline) Icons.Default.Warning else Icons.Default.Check

                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(statusBg)
                                        .clickable {
                                            viewModel.toggleOnlineStatus()
                                            Toast.makeText(context, "Network toggled! Now: " + if (!isOnline) "ONLINE 🌐" else "OFFLINE 📶", Toast.LENGTH_SHORT).show()
                                        }
                                        .padding(horizontal = 6.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(
                                        imageVector = statusIcon,
                                        contentDescription = "Sync: $statusLabel",
                                        tint = statusTextColor,
                                        modifier = Modifier.size(10.dp)
                                    )
                                    Text(
                                        text = statusLabel,
                                        color = statusTextColor,
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (hasOfflineChanges && isOnline && !isSyncing) {
                                        Box(
                                            modifier = Modifier
                                                .size(4.dp)
                                                .clip(CircleShape)
                                                .background(statusTextColor)
                                        )
                                    }
                                }
                            }
                        }

                        // Interactive Role Switcher Pill
                        var expandedRoleDropdown by remember { mutableStateOf(false) }
                        Box {
                            Button(
                                onClick = { expandedRoleDropdown = true },
                                colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                                shape = RoundedCornerShape(16.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.height(32.dp)
                            ) {
                                val roleIcon = when (currentRole) {
                                    "Administrator" -> "👑"
                                    "Sales Manager" -> "👔"
                                    else -> "👤"
                                }
                                Text(
                                    text = "$roleIcon " + (if (currentRole == "Sales Representative") currentUserRep.split(" ").first() else currentRole),
                                    color = NavyPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(2.dp))
                                Icon(
                                    imageVector = Icons.Default.ArrowDropDown,
                                    contentDescription = "Change User Role",
                                    tint = NavyPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }

                            DropdownMenu(
                                expanded = expandedRoleDropdown,
                                onDismissRequest = { expandedRoleDropdown = false },
                                modifier = Modifier.background(White)
                            ) {
                                Text(
                                    text = "Select User Role Context",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = NavyPrimary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                                HorizontalDivider()
                                DropdownMenuItem(
                                    text = { Text("👑 Administrator (Full Access)", fontSize = 13.sp) },
                                    onClick = {
                                        viewModel.setRole("Administrator")
                                        expandedRoleDropdown = false
                                        Toast.makeText(context, "Switched role: Administrator (Unlimited Access) 👑", Toast.LENGTH_SHORT).show()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("👔 Sales Manager (Assign Leads, No Delete)", fontSize = 13.sp) },
                                    onClick = {
                                        viewModel.setRole("Sales Manager")
                                        expandedRoleDropdown = false
                                        Toast.makeText(context, "Switched role: Sales Manager (Review/Assign Team) 👔", Toast.LENGTH_SHORT).show()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("👤 Sales Rep: Rohan Sharma (Authorized Owned Leads)", fontSize = 13.sp) },
                                    onClick = {
                                        viewModel.setRole("Sales Representative")
                                        viewModel.setCurrentUserRep("Rohan Sharma")
                                        expandedRoleDropdown = false
                                        Toast.makeText(context, "Logged in as Representative: Rohan Sharma 👤", Toast.LENGTH_SHORT).show()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("👤 Sales Rep: Priya Patel (Authorized Owned Leads)", fontSize = 13.sp) },
                                    onClick = {
                                        viewModel.setRole("Sales Representative")
                                        viewModel.setCurrentUserRep("Priya Patel")
                                        expandedRoleDropdown = false
                                        Toast.makeText(context, "Logged in as Representative: Priya Patel 👤", Toast.LENGTH_SHORT).show()
                                    }
                                )
                            }
                        }
                    }

                    // Security/Permission Notice Bar
                    val contextNotice = when (currentRole) {
                        "Administrator" -> "🔐 Admin Access active. Full read, write, assign, and delete privileges."
                        "Sales Manager" -> "💼 Manager access active. View all, review and change representative assignments. Deletion restricted."
                        "Sales Representative" -> "👤 Rep View: Authenticated as $currentUserRep. Showing exclusive owned inquiries only."
                        else -> ""
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = contextNotice,
                        color = if (currentRole == "Sales Representative") GoldLight else Color.White.copy(alpha = 0.9f),
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = NavyPrimary,
                contentColor = GoldAccent,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = currentScreen == "dashboard",
                    onClick = { currentScreen = "dashboard" },
                    icon = { Icon(Icons.Default.List, contentDescription = "Dashboard") },
                    label = { Text("Dashboard", color = White) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = NavyPrimary,
                        selectedTextColor = GoldAccent,
                        indicatorColor = GoldAccent,
                        unselectedIconColor = Color.LightGray,
                        unselectedTextColor = Color.LightGray
                    )
                )
                NavigationBarItem(
                    selected = currentScreen == "calendar",
                    onClick = { currentScreen = "calendar" },
                    icon = { Icon(Icons.Default.DateRange, contentDescription = "Calendar Planner") },
                    label = { Text("Calendar", color = White) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = NavyPrimary,
                        selectedTextColor = GoldAccent,
                        indicatorColor = GoldAccent,
                        unselectedIconColor = Color.LightGray,
                        unselectedTextColor = Color.LightGray
                    )
                )
                NavigationBarItem(
                    selected = currentScreen == "pipeline",
                    onClick = { currentScreen = "pipeline" },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Pipeline") },
                    label = { Text("Pipeline", color = White) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = NavyPrimary,
                        selectedTextColor = GoldAccent,
                        indicatorColor = GoldAccent,
                        unselectedIconColor = Color.LightGray,
                        unselectedTextColor = Color.LightGray
                    )
                )
                NavigationBarItem(
                    selected = currentScreen == "properties",
                    onClick = { currentScreen = "properties" },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Properties") },
                    label = { Text("Properties", color = White) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = NavyPrimary,
                        selectedTextColor = GoldAccent,
                        indicatorColor = GoldAccent,
                        unselectedIconColor = Color.LightGray,
                        unselectedTextColor = Color.LightGray
                    )
                )
                NavigationBarItem(
                    selected = currentScreen == "analytics",
                    onClick = { currentScreen = "analytics" },
                    icon = { Icon(Icons.Default.Star, contentDescription = "Analytics") },
                    label = { Text("Analytics", color = White) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = NavyPrimary,
                        selectedTextColor = GoldAccent,
                        indicatorColor = GoldAccent,
                        unselectedIconColor = Color.LightGray,
                        unselectedTextColor = Color.LightGray
                    )
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(PearlBackground)
        ) {
            when (currentScreen) {
                "dashboard" -> DashboardScreen(
                    properties = properties,
                    leads = filteredLeads,
                    logs = if (currentRole == "Sales Representative") {
                        val ownedLeadIds = filteredLeads.map { it.id }.toSet()
                        followUpLogs.filter { ownedLeadIds.contains(it.leadId) }
                    } else followUpLogs,
                    isSyncing = isSyncing,
                    syncMessage = syncMessage,
                    hasOfflineChanges = hasOfflineChanges,
                    onSyncClick = { viewModel.syncNow() }
                )
                "calendar" -> CalendarScreen(
                    tasks = filteredTasks,
                    leads = filteredLeads,
                    currentRole = currentRole,
                    currentUserRep = currentUserRep,
                    onSaveTask = { id, leadId, leadName, title, desc, type, date, time, reminder, isCompleted ->
                        viewModel.saveTaskEvent(id, leadId, leadName, title, desc, type, date, time, reminder, isCompleted)
                    },
                    onToggleTaskCompleted = { viewModel.toggleTaskCompleted(it) },
                    onDeleteTask = { id ->
                        if (currentRole == "Sales Representative") {
                            Toast.makeText(context, "🚫 Access Denied: Representatives cannot delete scheduled tasks.", Toast.LENGTH_SHORT).show()
                        } else {
                            viewModel.deleteTaskEvent(id)
                            Toast.makeText(context, "Task Deleted Successfully", Toast.LENGTH_SHORT).show()
                        }
                    }
                )
                "pipeline" -> PipelineScreen(
                    leads = filteredLeads,
                    onAddLeadClick = { showAddLeadDialog = true },
                    onLeadClick = { selectedLeadForDetail = it },
                    onMoveStageClick = { lead, newStage ->
                        viewModel.updateLeadStage(lead, newStage)
                        Toast.makeText(context, "Stage updated: $newStage", Toast.LENGTH_SHORT).show()
                    },
                    onTriggerFollowUp = { lead -> templateLeadSelected = lead }
                )
                "properties" -> PropertiesScreen(
                    properties = properties,
                    onAddPropertyClick = {
                        if (currentRole == "Sales Representative") {
                            Toast.makeText(context, "🚫 Access Denied: Sales Representatives cannot add properties to inventory.", Toast.LENGTH_LONG).show()
                        } else {
                            showAddPropertyDialog = true
                        }
                    },
                    onPropertyClick = { selectedPropertyForDetail = it }
                )
                "analytics" -> AnalyticsScreen(
                    properties = properties,
                    leads = leads,
                    currentRole = currentRole,
                    currentUserRep = currentUserRep
                )
            }

            // Dialogs
            if (showAddPropertyDialog) {
                PropertyFormDialog(
                    onDismiss = { showAddPropertyDialog = false },
                    onSave = { title, loc, price, type, purpose, beds, area, status, furnish, desc, ownerName, ownerPhone, amenities ->
                        viewModel.saveProperty(
                            title = title,
                            location = loc,
                            price = price,
                            type = type,
                            purpose = purpose,
                            bedrooms = beds,
                            area = area,
                            status = status,
                            furnishing = furnish,
                            description = desc,
                            ownerName = ownerName,
                            ownerPhone = ownerPhone,
                            imageUrl = "",
                            amenities = amenities
                        )
                        showAddPropertyDialog = false
                        Toast.makeText(context, "Property added offline ✅", Toast.LENGTH_SHORT).show()
                    }
                )
            }

            if (showAddLeadDialog) {
                LeadFormDialog(
                    currentRole = currentRole,
                    currentUserRep = currentUserRep,
                    onDismiss = { showAddLeadDialog = false },
                    onSave = { name, phone, email, req, purpose, budget, status, stage, notes, assignedTo ->
                        viewModel.saveLead(
                            name = name,
                            phone = phone,
                            email = email,
                            requirement = req,
                            purpose = purpose,
                            budget = budget,
                            status = status,
                            pipelineStage = stage,
                            notes = notes,
                            assignedTo = assignedTo
                        )
                        showAddLeadDialog = false
                        Toast.makeText(context, "Lead scheduled & assigned to $assignedTo ✅", Toast.LENGTH_SHORT).show()
                    }
                )
            }

            selectedPropertyForDetail?.let { property ->
                PropertyDetailDialog(
                    property = property,
                    onDismiss = { selectedPropertyForDetail = null },
                    onDelete = {
                        if (currentRole == "Sales Representative") {
                            Toast.makeText(context, "🚫 Access Denied: Representative cannot purge inventory.", Toast.LENGTH_LONG).show()
                        } else if (currentRole == "Sales Manager") {
                            Toast.makeText(context, "🚫 Access Denied: Managers cannot purge inventory. Administrator required.", Toast.LENGTH_LONG).show()
                        } else {
                            viewModel.deleteProperty(property.id)
                            selectedPropertyForDetail = null
                            Toast.makeText(context, "Property Purged ✅", Toast.LENGTH_SHORT).show()
                        }
                    },
                    onSaveEdit = { updatedProperty ->
                        if (currentRole == "Sales Representative") {
                            Toast.makeText(context, "🚫 Access Denied: Representative cannot modify inventory specs.", Toast.LENGTH_LONG).show()
                        } else {
                            viewModel.saveProperty(
                                id = updatedProperty.id,
                                title = updatedProperty.title,
                                location = updatedProperty.location,
                                price = updatedProperty.price,
                                type = updatedProperty.type,
                                purpose = updatedProperty.purpose,
                                bedrooms = updatedProperty.bedrooms,
                                area = updatedProperty.area,
                                status = updatedProperty.status,
                                furnishing = updatedProperty.furnishing,
                                description = updatedProperty.description,
                                ownerName = updatedProperty.ownerName,
                                ownerPhone = updatedProperty.ownerPhone,
                                imageUrl = updatedProperty.imageUrl,
                                amenities = updatedProperty.amenities
                            )
                            selectedPropertyForDetail = null
                            Toast.makeText(context, "Property updated ✅", Toast.LENGTH_SHORT).show()
                        }
                    }
                )
            }

            selectedLeadForDetail?.let { lead ->
                val isAuthorized = currentRole != "Sales Representative" || lead.assignedTo == currentUserRep
                LeadDetailDialog(
                    lead = lead,
                    currentRole = currentRole,
                    currentUserRep = currentUserRep,
                    tasks = taskEvents.filter { it.leadId == lead.id },
                    onDismiss = { selectedLeadForDetail = null },
                    onDelete = {
                        if (currentRole == "Sales Representative") {
                            if (lead.assignedTo != currentUserRep) {
                                Toast.makeText(context, "🚫 Access Denied: This lead belongs to another rep.", Toast.LENGTH_LONG).show()
                            } else {
                                viewModel.deleteLead(lead.id)
                                selectedLeadForDetail = null
                                Toast.makeText(context, "Lead Removed", Toast.LENGTH_SHORT).show()
                            }
                        } else if (currentRole == "Sales Manager") {
                            Toast.makeText(context, "🚫 Access Denied: Sales Managers are read-only for purging. Administrators only.", Toast.LENGTH_LONG).show()
                        } else {
                            viewModel.deleteLead(lead.id)
                            selectedLeadForDetail = null
                            Toast.makeText(context, "Lead Removed ✅", Toast.LENGTH_SHORT).show()
                        }
                    },
                    onSaveEdit = { updatedLead ->
                        if (!isAuthorized) {
                            Toast.makeText(context, "🚫 Access Denied: Unauthorized to edit this lead.", Toast.LENGTH_SHORT).show()
                        } else {
                            viewModel.saveLead(
                                id = updatedLead.id,
                                name = updatedLead.name,
                                phone = updatedLead.phone,
                                email = updatedLead.email,
                                requirement = updatedLead.requirement,
                                purpose = updatedLead.purpose,
                                budget = updatedLead.budget,
                                status = updatedLead.status,
                                pipelineStage = updatedLead.pipelineStage,
                                notes = updatedLead.notes,
                                assignedTo = updatedLead.assignedTo
                            )
                            selectedLeadForDetail = null
                            Toast.makeText(context, "Lead updated successfully ✅", Toast.LENGTH_SHORT).show()
                        }
                    },
                    onAddTask = { title, desc, type, date, time, reminder ->
                        viewModel.saveTaskEvent(
                            leadId = lead.id,
                            leadName = lead.name,
                            title = title,
                            description = desc,
                            type = type,
                            dueDate = date,
                            dueTime = time,
                            hasReminder = reminder,
                            isCompleted = false
                        )
                        Toast.makeText(context, "$type Scheduled ✅", Toast.LENGTH_SHORT).show()
                    },
                    onToggleTask = { viewModel.toggleTaskCompleted(it) },
                    onDeleteTask = { id ->
                        if (currentRole == "Sales Representative") {
                            Toast.makeText(context, "🚫 Access Denied: Reps cannot delete scheduled tasks.", Toast.LENGTH_SHORT).show()
                        } else {
                            viewModel.deleteTaskEvent(id)
                            Toast.makeText(context, "Task Deleted", Toast.LENGTH_SHORT).show()
                        }
                    }
                )
            }

            templateLeadSelected?.let { lead ->
                FollowUpTemplateDialog(
                    lead = lead,
                    onDismiss = { templateLeadSelected = null },
                    onSendTemplate = { templateName, type ->
                        viewModel.triggerFollowUp(lead, type, templateName)
                        templateLeadSelected = null

                        // Pre-populate email or whatsapp context intents
                        if (type == "Email") {
                            sendEmailIntent(context, lead, templateName)
                        } else if (type == "WhatsApp") {
                            sendWhatsAppIntent(context, lead, templateName)
                        } else {
                            // Call Dial intent
                            sendCallIntent(context, lead)
                        }
                    }
                )
            }
        }
    }
}

// ══════════════════════════════════════
// 1. DASHBOARD SCREEN
// ══════════════════════════════════════
@Composable
fun DashboardScreen(
    properties: List<Property>,
    leads: List<Lead>,
    logs: List<FollowUpLog>,
    isSyncing: Boolean,
    syncMessage: String,
    hasOfflineChanges: Boolean,
    onSyncClick: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "syncSpin")
    val angle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "spin"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // App Title Header
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp)
            ) {
                Column {
                    Text(
                        text = "🙏 Namaste, Agent",
                        fontSize = 12.sp,
                        color = TextLight,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "Brijnivas Property CRM",
                        fontSize = 22.sp,
                        color = NavyPrimary,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(GoldAccent),
                    contentAlignment = Alignment.Center
                ) {
                    Text("🏛️", fontSize = 18.sp)
                }
            }
        }

        // Offline / Sync Status Indicator Bar
        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (hasOfflineChanges) Color(0xFFFEF3C7) else NavySecondary
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                elevation = CardDefaults.cardElevation(1.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 11.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = if (isSyncing) "⏳ " else if (hasOfflineChanges) "⚠️ " else "🟢 ",
                            fontSize = 14.sp
                        )
                        Column {
                            Text(
                                text = if (hasOfflineChanges) "Offline Changes Pending" else "Live Synced Offline-First State",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (hasOfflineChanges) TextDark else White
                            )
                            Text(
                                text = syncMessage,
                                fontSize = 9.sp,
                                color = if (hasOfflineChanges) TextLight else Color.LightGray
                            )
                        }
                    }
                    IconButton(
                        onClick = onSyncClick,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Sync Now",
                            tint = if (hasOfflineChanges) TextDark else GoldAccent,
                            modifier = Modifier.rotate(if (isSyncing) angle else 0f)
                        )
                    }
                }
            }
        }

        // Metrics Row (Horizontal list cards)
        item {
            Text(
                text = "📊 Key Business Performance",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = NavyPrimary,
                modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
            )
            val hotLeadsCount = leads.count { it.status == "Hot" }
            val activeListingsCount = properties.size
            val visitCount = leads.count { it.pipelineStage == "Visit Done" }

            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    MetricCard(
                        title = "Total Leads",
                        value = "${leads.size}",
                        subText = "▲ 12% this week",
                        icon = "👥",
                        backgroundColor = NavyPrimary,
                        contentColor = White
                    )
                }
                item {
                    MetricCard(
                        title = "🔥 Hot Leads",
                        value = "$hotLeadsCount",
                        subText = "Immediate action req",
                        icon = "🔥",
                        backgroundColor = Color(0xFFFEE2E2),
                        contentColor = StateRed
                    )
                }
                item {
                    MetricCard(
                        title = "Total Properties",
                        value = "$activeListingsCount",
                        subText = "Buy & Rent categorized",
                        icon = "🏢",
                        backgroundColor = Color(0xFFEFF6FF),
                        contentColor = Color(0xFF2563EB)
                    )
                }
                item {
                    MetricCard(
                        title = "Completed Visits",
                        value = "$visitCount",
                        subText = "Site tours done",
                        icon = "📅",
                        backgroundColor = Color(0xFFECFDF5),
                        contentColor = StateGreen
                    )
                }
            }
        }

        // Pipeline Conversion Funnel Bar Graph
        item {
            Spacer(modifier = Modifier.height(14.dp))
            val newC = leads.count { it.pipelineStage == "New Lead" }
            val contC = leads.count { it.pipelineStage == "Contacted" }
            val visitC = leads.count { it.pipelineStage == "Visit Done" }
            val closedC = leads.count { it.pipelineStage == "Deal Closed" }

            PipelineFunnelChart(
                newLeads = newC,
                contacted = contC,
                visited = visitC,
                closed = closedC
            )
        }

        // RENT & BUY SEPARATION SUMMARY PANEL
        item {
            Spacer(modifier = Modifier.height(14.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = White),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "🔑 Split Analytics (Separated Portfolio)",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = NavyPrimary
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    val rentProps = properties.filter { it.purpose == "Rent" }
                    val saleProps = properties.filter { it.purpose == "Sale" }

                    Row(modifier = Modifier.fillMaxWidth()) {
                        // Rent Portfolio Info
                        Column(modifier = Modifier.weight(1f)) {
                            Text("🏠 Rent Portfolio", fontSize = 11.sp, color = TextLight)
                            Text("${rentProps.size} Active Listings", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = GoldAccent)
                            Text("Avg Rent: ₹14,000/mo", fontSize = 9.sp, color = TextLight)
                        }
                        Divider(modifier = Modifier.width(1.dp).height(40.dp).background(Color.LightGray))
                        Spacer(modifier = Modifier.width(16.dp))
                        // Buy/Sale Portfolio Info
                        Column(modifier = Modifier.weight(1f)) {
                            Text("💰 Sale/Buy Portfolio", fontSize = 11.sp, color = TextLight)
                            Text("${saleProps.size} Active Listings", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = NavyPrimary)
                            Text("Volume: ₹2.8 Crores", fontSize = 9.sp, color = TextLight)
                        }
                    }
                }
            }
        }

        // Email Tracking logs list
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "📩 Automated Follow-Up Response Feed",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = NavyPrimary,
                modifier = Modifier.padding(vertical = 4.dp)
            )

            if (logs.isEmpty()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = White),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No follow-up logged yet. Use the Pipeline tab to trigger tracking template emails!",
                        fontSize = 10.sp,
                        color = TextLight,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }

        items(items = logs.take(5)) { log: FollowUpLog ->
            Card(
                colors = CardDefaults.cardColors(containerColor = White),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (log.type == "Email") "✉️ " else if (log.type == "WhatsApp") "💬 " else "📞 ",
                            fontSize = 16.sp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "${log.templateName} to ${log.leadName}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = NavyPrimary
                            )
                            Text(
                                text = log.type + " follow-up logged.",
                                fontSize = 9.sp,
                                color = TextLight
                            )
                        }
                    }
                    val badgeColor = when (log.status) {
                        "Clicked" -> StateGreen
                        "Opened" -> Color(0xFF2563EB)
                        "Sent" -> Color(0xFF8B5CF6)
                        else -> TextLight
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(badgeColor.copy(alpha = 0.15f))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = log.status,
                            color = badgeColor,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

// ══════════════════════════════════════
// 2. PIPELINE / LEADS SCREEN (KAnban stages)
// ══════════════════════════════════════
@Composable
fun PipelineScreen(
    leads: List<Lead>,
    onAddLeadClick: () -> Unit,
    onLeadClick: (Lead) -> Unit,
    onMoveStageClick: (Lead, String) -> Unit,
    onTriggerFollowUp: (Lead) -> Unit
) {
    var selectedTemperature by remember { mutableStateOf("All") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Pipeline Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "💼 Opportunity Pipeline",
                    fontSize = 18.sp,
                    color = NavyPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Track, modify & trigger campaign templates",
                    fontSize = 11.sp,
                    color = TextLight
                )
            }
            Button(
                onClick = onAddLeadClick,
                colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = NavyPrimary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("+ New Lead", fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Heat Filters Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("All", "Hot", "Warm", "Cold").forEach { temp ->
                val isSelected = selectedTemperature == temp
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (isSelected) NavyPrimary else Color.White)
                        .border(
                            1.dp,
                            if (isSelected) NavyPrimary else Color.LightGray,
                            RoundedCornerShape(16.dp)
                        )
                        .clickable { selectedTemperature = temp }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (temp == "Hot") "🔥 Hot" else if (temp == "Warm") "⚡ Warm" else temp,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) White else TextDark
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Group Pipeline by Stages
        val stages = listOf("New Lead", "Contacted", "Visit Done", "Deal Closed")
        val filteredLeads = leads.filter {
            selectedTemperature == "All" || it.status == selectedTemperature
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(stages) { stage ->
                val leadsInStage = filteredLeads.filter { it.pipelineStage == stage }

                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stage.uppercase(),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = NavyPrimary,
                            letterSpacing = 1.sp
                        )
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.White)
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text("${leadsInStage.size}", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    if (leadsInStage.isEmpty()) {
                        Text(
                            text = "No leads here yet.",
                            fontSize = 10.sp,
                            color = TextLight,
                            modifier = Modifier.padding(8.dp)
                        )
                    } else {
                        leadsInStage.forEach { lead ->
                            LeadPipelineCard(
                                lead = lead,
                                onLeadClick = { onLeadClick(lead) },
                                onPrevStage = {
                                    val idx = stages.indexOf(stage)
                                    if (idx > 0) onMoveStageClick(lead, stages[idx - 1])
                                },
                                onNextStage = {
                                    val idx = stages.indexOf(stage)
                                    if (idx < stages.size - 1) onMoveStageClick(lead, stages[idx + 1])
                                },
                                onSendTemplate = { onTriggerFollowUp(lead) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Divider(color = Color.LightGray.copy(alpha = 0.5f))
                }
            }
        }
    }
}

@Composable
fun LeadPipelineCard(
    lead: Lead,
    onLeadClick: () -> Unit,
    onPrevStage: () -> Unit,
    onNextStage: () -> Unit,
    onSendTemplate: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { onLeadClick() }
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = lead.name,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = NavyPrimary
                    )
                    Text(
                        text = "📱 ${lead.phone}",
                        fontSize = 10.sp,
                        color = Color.Gray
                    )
                }

                // Heat Tag
                val tempBadgeColor = when (lead.status) {
                    "Hot" -> StateRed
                    "Warm" -> Color(0xFFD97706)
                    else -> Color.Gray
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(tempBadgeColor.copy(alpha = 0.1f))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = if (lead.status == "Hot") "🔥 Hot" else if (lead.status == "Warm") "⚡ Warm" else "❄️ Cold",
                        color = tempBadgeColor,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(7.dp))
            Text(
                text = "🏠 Required: ${lead.requirement} • 💰 Budget: ${lead.budget}",
                fontSize = 11.sp,
                color = TextDark
            )
            if (lead.notes.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "📝 Notes: " + lead.notes,
                    fontSize = 9.sp,
                    color = TextLight,
                    maxLines = 1,
                    fontWeight = FontWeight.Light
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Workflow controls row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Move pipeline stages trigger buttons
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(
                        onClick = onPrevStage,
                        modifier = Modifier
                            .size(26.dp)
                            .background(Color(0xFFF1F5F9), RoundedCornerShape(6.dp))
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Move Back", modifier = Modifier.size(14.dp))
                    }
                    IconButton(
                        onClick = onNextStage,
                        modifier = Modifier
                            .size(26.dp)
                            .background(NavyPrimary, RoundedCornerShape(6.dp))
                    ) {
                        Icon(Icons.Default.ArrowForward, contentDescription = "Move Up", modifier = Modifier.size(14.dp), tint = White)
                    }
                }

                // Send campaign template follow-up trigger
                Button(
                    onClick = onSendTemplate,
                    colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = NavyPrimary),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.height(28.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Send, contentDescription = "Send Campaign", modifier = Modifier.size(11.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Trigger Followup", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// ══════════════════════════════════════
// 3. PROPERTY LISTINGS SCREEN
// ══════════════════════════════════════
@Composable
fun PropertiesScreen(
    properties: List<Property>,
    onAddPropertyClick: () -> Unit,
    onPropertyClick: (Property) -> Unit
) {
    var purposeFilter by remember { mutableStateOf("Rent") } // Rent & Buy completely split!
    var searchQuery by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // App Title
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "🏢 Separated Portfolios",
                    fontSize = 18.sp,
                    color = NavyPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Manage Buy/Sale versus Rented portfolios completely apart",
                    fontSize = 11.sp,
                    color = TextLight
                )
            }
            Button(
                onClick = onAddPropertyClick,
                colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary, contentColor = White),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("+ Listing", fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(11.dp))

        // Large Split Portfolio Switch Buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val isRentSelected = purposeFilter == "Rent"

            Button(
                onClick = { purposeFilter = "Rent" },
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isRentSelected) NavyPrimary else Color.White,
                    contentColor = if (isRentSelected) GoldAccent else TextDark
                ),
                shape = RoundedCornerShape(12.dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 1.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🔑 Rent Portfolio", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    if (isRentSelected) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(GoldAccent))
                    }
                }
            }

            Button(
                onClick = { purposeFilter = "Sale" },
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (!isRentSelected) NavyPrimary else Color.White,
                    contentColor = if (!isRentSelected) GoldAccent else TextDark
                ),
                shape = RoundedCornerShape(12.dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 1.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("💰 Sale Portfolio", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    if (!isRentSelected) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(GoldAccent))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search location, society name...", fontSize = 11.sp, color = Color.Gray) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = Color.Gray) },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = NavyPrimary,
                unfocusedBorderColor = Color.LightGray,
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White
            ),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Results count
        val filteredList = properties.filter {
            it.purpose == purposeFilter &&
                    (searchQuery.isBlank() || it.title.contains(searchQuery, true) || it.location.contains(searchQuery, true))
        }

        Text(
            text = "${filteredList.size} matching listings in ${purposeFilter.lowercase()} catalog:",
            fontSize = 11.sp,
            color = TextLight,
            modifier = Modifier.padding(bottom = 6.dp)
        )

        if (filteredList.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "😕 No listed properties found in this tab.\nTap + Listing to append custom entries!",
                    fontSize = 12.sp,
                    color = TextLight,
                    modifier = Modifier.padding(top = 16.dp)
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredList) { property ->
                    PropertyCard(
                        property = property,
                        onPropertyClick = { onPropertyClick(property) }
                    )
                }
            }
        }
    }
}

@Composable
fun PropertyCard(
    property: Property,
    onPropertyClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onPropertyClick() },
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .background(NavySecondary),
                contentAlignment = Alignment.Center
            ) {
                // Show emoji placeholder represents standard image styling
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🏛️", fontSize = 42.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = property.type, color = GoldLight, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }

                // Split purpose Badge
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (property.purpose == "Rent") NavyPrimary else GoldAccent)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = if (property.purpose == "Rent") "Rent portfolio" else "Sale portfolio",
                        color = if (property.purpose == "Rent") GoldAccent else NavyPrimary,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Sync status indicator
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                        .clip(CircleShape)
                        .background(if (property.isSynced) StateGreen else Color(0xFFF59E0B))
                        .size(8.dp)
                )
            }

            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = property.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = NavyPrimary
                )
                Text(
                    text = "📍 " + property.location,
                    fontSize = 10.sp,
                    color = TextLight
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = property.price,
                        fontSize = 16.sp,
                        color = GoldAccent,
                        fontWeight = FontWeight.Bold
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (property.bedrooms > 0) {
                            Text(
                                text = "🛏️ ${property.bedrooms} BHK",
                                fontSize = 10.sp,
                                color = Color.Gray
                            )
                        }
                        Text(
                            text = "📐 " + property.area,
                            fontSize = 10.sp,
                            color = Color.Gray
                        )
                    }
                }
            }
        }
    }
}

// ══════════════════════════════════════
// 4. DIALOG & FORMS AND UTILITY INTENTS
// ══════════════════════════════════════

// Add Property Form Dialog
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PropertyFormDialog(
    onDismiss: () -> Unit,
    onSave: (title: String, loc: String, price: String, type: String, purpose: String, beds: Int, area: String, status: String, furnish: String, desc: String, ownerName: String, ownerPhone: String, amenities: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("Apartment/Flat") }
    var purpose by remember { mutableStateOf("Rent") } // Rent & Buy separate
    var bedrooms by remember { mutableStateOf("") }
    var area by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("Ready") }
    var furnishing by remember { mutableStateOf("Semi-furnished") }
    var description by remember { mutableStateOf("") }
    var ownerName by remember { mutableStateOf("") }
    var ownerPhone by remember { mutableStateOf("") }
    var amenities by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("🏛️ Post New Listing", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = NavyPrimary) },
        text = {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Split Selector (Rent vs Sale)
                Row(modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = { purpose = "Rent" },
                        modifier = Modifier.weight(1f).padding(2.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = if (purpose == "Rent") NavyPrimary else Color.LightGray)
                    ) {
                        Text("For Rent", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = { purpose = "Sale" },
                        modifier = Modifier.weight(1f).padding(2.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = if (purpose == "Sale") NavyPrimary else Color.LightGray)
                    ) {
                        Text("For Sale", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }

                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Property Title *") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text("Location Address *") }, modifier = Modifier.fillMaxWidth())

                Row {
                    OutlinedTextField(
                        value = price,
                        onValueChange = { price = it },
                        label = { Text(if (purpose == "Rent") "Rent/mo (₹)*" else "Price (₹)*") },
                        modifier = Modifier.weight(1f).padding(end = 4.dp),
                        placeholder = { Text(if (purpose == "Rent") "e.g. 15,000/mo" else "e.g. 45 Lakh") }
                    )
                    OutlinedTextField(
                        value = area,
                        onValueChange = { area = it },
                        label = { Text("Area (sqft)*") },
                        modifier = Modifier.weight(1f).padding(start = 4.dp),
                        placeholder = { Text("e.g. 1250 sqft") }
                    )
                }

                Row {
                    OutlinedTextField(
                        value = bedrooms,
                        onValueChange = { bedrooms = it },
                        label = { Text("BHK Count") },
                        modifier = Modifier.weight(1f).padding(end = 4.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        placeholder = { Text("e.g. 2") }
                    )
                    OutlinedTextField(
                        value = type,
                        onValueChange = { type = it },
                        label = { Text("Property Type") },
                        modifier = Modifier.weight(1f).padding(start = 4.dp),
                        placeholder = { Text("e.g. Apartment, Land, Villa") }
                    )
                }

                OutlinedTextField(value = furnishing, onValueChange = { furnishing = it }, label = { Text("Furnishing status") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = status, onValueChange = { status = it }, label = { Text("Construction Status") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = amenities, onValueChange = { amenities = it }, label = { Text("Amenities list (comma-separated)") }, modifier = Modifier.fillMaxWidth(), placeholder = { Text("WiFi, Gym, Parking") })
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth(), maxLines = 3)

                Text("Owner Details", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = NavyPrimary)
                OutlinedTextField(value = ownerName, onValueChange = { ownerName = it }, label = { Text("Owner Name") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = ownerPhone, onValueChange = { ownerPhone = it }, label = { Text("Owner Phone") }, modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank() && location.isNotBlank() && price.isNotBlank() && area.isNotBlank()) {
                        val bedsCount = bedrooms.toIntOrNull() ?: 0
                        onSave(title, location, price, type, purpose, bedsCount, area, status, furnishing, description, ownerName, ownerPhone, amenities)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary)
            ) {
                Text("Publish Listing", color = White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Color.Gray)
            }
        }
    )
}

// Add Lead Form Dialog
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeadFormDialog(
    currentRole: String,
    currentUserRep: String,
    onDismiss: () -> Unit,
    onSave: (name: String, phone: String, email: String, req: String, purpose: String, budget: String, status: String, stage: String, notes: String, assignedTo: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var requirement by remember { mutableStateOf("") }
    var purpose by remember { mutableStateOf("Buy") }
    var budget by remember { mutableStateOf("") }
    var temperature by remember { mutableStateOf("Hot") }
    var notes by remember { mutableStateOf("") }
    var assignedTo by remember { mutableStateOf(if (currentRole == "Sales Representative") currentUserRep else "Rohan Sharma") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("👥 Add Client Lead", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = NavyPrimary) },
        text = {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Client Name *") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone Number *") }, modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email (optional)") }, modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email))
                OutlinedTextField(value = requirement, onValueChange = { requirement = it }, label = { Text("Property Requirement *") }, modifier = Modifier.fillMaxWidth())

                Row {
                    Button(
                        onClick = { purpose = "Buy" },
                        modifier = Modifier.weight(1f).padding(2.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = if (purpose == "Buy") NavyPrimary else Color.LightGray)
                    ) {
                        Text("Wants Buy", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = { purpose = "Rent" },
                        modifier = Modifier.weight(1f).padding(2.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = if (purpose == "Rent") NavyPrimary else Color.LightGray)
                    ) {
                        Text("Wants Rent", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }

                OutlinedTextField(value = budget, onValueChange = { budget = it }, label = { Text("Budget Limit *") }, modifier = Modifier.fillMaxWidth(), placeholder = { Text("e.g. ₹45 Lakh or ₹15k/mo") })

                // Lead temperature
                Text("Lead Intensity", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf("Hot", "Warm", "Cold").forEach { temp ->
                        val isSel = temperature == temp
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSel) GoldAccent else Color.LightGray)
                                .clickable { temperature = temp }
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text(temp, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Lead assignment
                Spacer(modifier = Modifier.height(2.dp))
                Text("Assigned Sales Executive", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                if (currentRole == "Sales Representative") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.LightGray.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                            .padding(12.dp)
                    ) {
                        Text("👤 $currentUserRep (Locked to your profile)", fontSize = 12.sp, color = NavyPrimary, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Rohan Sharma", "Priya Patel").forEach { rep ->
                            val isSel = assignedTo == rep
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSel) GoldAccent else Color.LightGray.copy(alpha = 0.6f))
                                    .clickable { assignedTo = rep }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(rep, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (isSel) NavyPrimary else Color.DarkGray)
                            }
                        }
                    }
                }

                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Initial Notes") }, modifier = Modifier.fillMaxWidth(), maxLines = 3)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank() && phone.isNotBlank() && requirement.isNotBlank() && budget.isNotBlank()) {
                        onSave(name, phone, email, requirement, purpose, budget, temperature, "New Lead", notes, assignedTo)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary)
            ) {
                Text("Add Lead", color = White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Color.Gray)
            }
        }
    )
}

// Property Details & Edit Dialog
@Composable
fun PropertyDetailDialog(
    property: Property,
    onDismiss: () -> Unit,
    onDelete: () -> Unit,
    onSaveEdit: (Property) -> Unit
) {
    var isEditing by remember { mutableStateOf(false) }

    var title by remember { mutableStateOf(property.title) }
    var location by remember { mutableStateOf(property.location) }
    var price by remember { mutableStateOf(property.price) }
    var bedrooms by remember { mutableStateOf(property.bedrooms.toString()) }
    var area by remember { mutableStateOf(property.area) }
    var type by remember { mutableStateOf(property.type) }
    var description by remember { mutableStateOf(property.description) }
    var ownerName by remember { mutableStateOf(property.ownerName) }
    var ownerPhone by remember { mutableStateOf(property.ownerPhone) }
    var amenities by remember { mutableStateOf(property.amenities) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(if (isEditing) "Modify Listing" else property.title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                IconButton(onClick = { isEditing = !isEditing }) {
                    Icon(imageVector = if (isEditing) Icons.Default.Close else Icons.Default.Edit, contentDescription = "Edit Listing")
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (isEditing) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Property Title") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text("Location") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = price, onValueChange = { price = it }, label = { Text("Price Listing") }, modifier = Modifier.fillMaxWidth())

                    Row {
                        OutlinedTextField(value = bedrooms, onValueChange = { bedrooms = it }, label = { Text("BHK") }, modifier = Modifier.weight(1f).padding(end = 4.dp))
                        OutlinedTextField(value = area, onValueChange = { area = it }, label = { Text("Area") }, modifier = Modifier.weight(1f).padding(start = 4.dp))
                    }

                    OutlinedTextField(value = type, onValueChange = { type = it }, label = { Text("Listing Type") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth(), maxLines = 3)
                    OutlinedTextField(value = amenities, onValueChange = { amenities = it }, label = { Text("Amenities") }, modifier = Modifier.fillMaxWidth())

                    Text("Owner Details", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    OutlinedTextField(value = ownerName, onValueChange = { ownerName = it }, label = { Text("Owner Name") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = ownerPhone, onValueChange = { ownerPhone = it }, label = { Text("Owner Phone") }, modifier = Modifier.fillMaxWidth())
                } else {
                    // Display details
                    Text("📍 Location: ${property.location}", fontSize = 13.sp, color = TextDark)
                    Text("💰 Asking Price: ${property.price}", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = GoldAccent)
                    Text("📦 Category: ${property.type} (${property.purpose} Catalog)", fontSize = 12.sp, color = TextLight)
                    Text("📐 Surface Area: ${property.area}", fontSize = 12.sp)
                    if (property.bedrooms > 0) {
                        Text("🛏️ Rooms Count: ${property.bedrooms} BHK", fontSize = 12.sp)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("📋 Details: ", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text(property.description, fontSize = 12.sp, color = Color.DarkGray)

                    Spacer(modifier = Modifier.height(6.dp))
                    Text("🌟 Features/Amenities: ", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text(property.amenities.ifBlank { "None added" }, fontSize = 12.sp)

                    Spacer(modifier = Modifier.height(6.dp))
                    Text("👤 Owner & Seller Information", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = NavyPrimary)
                    Text("Name: ${property.ownerName}", fontSize = 12.sp)
                    Text("Contact Number: ${property.ownerPhone}", fontSize = 12.sp, color = Color.Blue)
                }
            }
        },
        confirmButton = {
            if (isEditing) {
                Button(
                    onClick = {
                        val updated = property.copy(
                            title = title,
                            location = location,
                            price = price,
                            bedrooms = bedrooms.toIntOrNull() ?: property.bedrooms,
                            area = area,
                            type = type,
                            description = description,
                            ownerName = ownerName,
                            ownerPhone = ownerPhone,
                            amenities = amenities,
                            isSynced = false
                        )
                        onSaveEdit(updated)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary)
                ) {
                    Text("Save Modifications", color = White)
                }
            } else {
                TextButton(onClick = onDelete, colors = ButtonDefaults.textButtonColors(contentColor = StateRed)) {
                    Text("Delete Listing")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = Color.Gray)
            }
        }
    )
}

// Lead Details & Edit Dialog
@Composable
fun LeadDetailDialog(
    lead: Lead,
    currentRole: String,
    currentUserRep: String,
    tasks: List<com.example.data.TaskEvent>,
    onDismiss: () -> Unit,
    onDelete: () -> Unit,
    onSaveEdit: (Lead) -> Unit,
    onAddTask: (title: String, description: String, type: String, dueDate: String, dueTime: String, hasReminder: Boolean) -> Unit,
    onToggleTask: (com.example.data.TaskEvent) -> Unit,
    onDeleteTask: (Int) -> Unit
) {
    var isEditing by remember { mutableStateOf(false) }

    var name by remember { mutableStateOf(lead.name) }
    var phone by remember { mutableStateOf(lead.phone) }
    var email by remember { mutableStateOf(lead.email) }
    var requirement by remember { mutableStateOf(lead.requirement) }
    var budget by remember { mutableStateOf(lead.budget) }
    var temperature by remember { mutableStateOf(lead.status) }
    var stage by remember { mutableStateOf(lead.pipelineStage) }
    var notes by remember { mutableStateOf(lead.notes) }
    var assignedTo by remember { mutableStateOf(lead.assignedTo) }

    // Inline Task Scheduler state
    var showQuickScheduleForm by remember { mutableStateOf(false) }
    var quickTaskTitle by remember { mutableStateOf("") }
    var quickTaskDesc by remember { mutableStateOf("") }
    var quickTaskType by remember { mutableStateOf("Call") }
    var quickTaskDate by remember { mutableStateOf("2026-06-20") }
    var quickTaskTime by remember { mutableStateOf("11:30 AM") }
    var quickTaskReminder by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(if (isEditing) "Edit Opportunity" else lead.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = NavyPrimary)
                IconButton(onClick = { isEditing = !isEditing }) {
                    Icon(imageVector = if (isEditing) Icons.Default.Close else Icons.Default.Edit, contentDescription = "Edit Opportunity", tint = NavyPrimary)
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (isEditing) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Client Name") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = requirement, onValueChange = { requirement = it }, label = { Text("Requirement") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = budget, onValueChange = { budget = it }, label = { Text("Budget") }, modifier = Modifier.fillMaxWidth())

                    Text("Opportunity Intensity", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf("Hot", "Warm", "Cold").forEach { temp ->
                            val isSel = temperature == temp
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSel) GoldAccent else Color.LightGray)
                                    .clickable { temperature = temp }
                                    .padding(horizontal = 14.dp, vertical = 6.dp)
                            ) {
                                Text(temp, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    // Assigned Executive modification (Reps cannot re-assign)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Assigned Representative", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    if (currentRole == "Sales Representative") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.LightGray.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                .padding(10.dp)
                        ) {
                            Text("👤 Assigned Representative: $assignedTo (Locked)", fontSize = 11.sp, color = NavyPrimary)
                        }
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Rohan Sharma", "Priya Patel").forEach { rep ->
                                val isSel = assignedTo == rep
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (isSel) GoldAccent else Color.LightGray.copy(alpha = 0.6f))
                                        .clickable { assignedTo = rep }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(rep, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes") }, modifier = Modifier.fillMaxWidth(), maxLines = 4)
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("📁 Status Temperature: ${lead.status}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = GoldAccent)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(NavyPrimary.copy(alpha = 0.12f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text("Rep: ${lead.assignedTo}", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = NavyPrimary)
                        }
                    }
                    Text("📍 Stage: ${lead.pipelineStage}", fontSize = 12.sp, color = NavyPrimary, fontWeight = FontWeight.Medium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("📞 Contact: ${lead.phone}", fontSize = 12.sp)
                    Text("✉️ Email: ${lead.email.ifBlank { "Not provided" }}", fontSize = 12.sp)
                    Text("💡 Requirement: ${lead.requirement} (Wants ${lead.purpose} catalog)", fontSize = 12.sp)
                    Text("💰 Budget Cap: ${lead.budget}", fontSize = 13.sp, color = Color.DarkGray, fontWeight = FontWeight.Bold)

                    Spacer(modifier = Modifier.height(6.dp))
                    Text("📝 Opportunity Journal Log: ", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = NavyPrimary)
                    Text(lead.notes.ifBlank { "No journals logged yet." }, fontSize = 12.sp, color = Color.DarkGray)

                    // ━━━━ DIRECT CALENDAR & TASK SCHEDULER SECTION ━━━━
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "📅 Contact Agenda & Tasks",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = NavyPrimary
                        )
                        TextButton(
                            onClick = { showQuickScheduleForm = !showQuickScheduleForm },
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text(
                                text = if (showQuickScheduleForm) "Close Form" else "➕ Schedule Event",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = GoldAccent
                            )
                        }
                    }

                    // Inline scheduling Form
                    if (showQuickScheduleForm) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = Color.LightGray.copy(alpha = 0.25f),
                            border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.4f))
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text("Schedule New Action Item:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = NavyPrimary)
                                OutlinedTextField(
                                    value = quickTaskTitle,
                                    onValueChange = { quickTaskTitle = it },
                                    label = { Text("Title *", fontSize = 10.sp) },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true
                                )
                                OutlinedTextField(
                                    value = quickTaskDesc,
                                    onValueChange = { quickTaskDesc = it },
                                    label = { Text("Notes", fontSize = 10.sp) },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        listOf("Call", "Meeting", "To-Do").forEach { t ->
                                            val isSelected = quickTaskType == t
                                            val icon = when (t) {
                                                "Call" -> "📞"
                                                "Meeting" -> "🤝"
                                                else -> "📝"
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(if (isSelected) NavyPrimary else Color.LightGray.copy(alpha = 0.6f))
                                                    .clickable { quickTaskType = t }
                                                    .padding(vertical = 6.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text("$icon $t", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = if (isSelected) White else Color.DarkGray)
                                            }
                                        }
                                    }

                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OutlinedTextField(
                                        value = quickTaskDate,
                                        onValueChange = { quickTaskDate = it },
                                        label = { Text("Date (YYYY-MM-DD)", fontSize = 8.sp) },
                                        modifier = Modifier.weight(1.5f),
                                        singleLine = true
                                    )
                                    OutlinedTextField(
                                        value = quickTaskTime,
                                        onValueChange = { quickTaskTime = it },
                                        label = { Text("Time (HH:MM AM/PM)", fontSize = 8.sp) },
                                        modifier = Modifier.weight(1.5f),
                                        singleLine = true
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = quickTaskReminder,
                                        onCheckedChange = { quickTaskReminder = it },
                                        colors = CheckboxDefaults.colors(checkedColor = NavyPrimary)
                                    )
                                    Text("Set reminder reminder alarm", fontSize = 10.sp)
                                }

                                Button(
                                    onClick = {
                                        if (quickTaskTitle.isNotBlank()) {
                                            onAddTask(
                                                quickTaskTitle,
                                                quickTaskDesc,
                                                quickTaskType,
                                                quickTaskDate,
                                                quickTaskTime,
                                                quickTaskReminder
                                            )
                                            // Reset quick inputs
                                            quickTaskTitle = ""
                                            quickTaskDesc = ""
                                            showQuickScheduleForm = false
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("Confirm Schedule ✅", fontSize = 11.sp, color = White)
                                }
                            }
                        }
                    }

                    // Existing tasks list linked to this contact
                    if (tasks.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.LightGray.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                                .padding(12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No calls, meetings, or actions pending.", fontSize = 11.sp, color = Color.Gray, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            tasks.forEach { task ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (task.isCompleted) Color.LightGray.copy(alpha = 0.3f) else White)
                                        .border(0.5.dp, Color.LightGray.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Checkbox(
                                            checked = task.isCompleted,
                                            onCheckedChange = { onToggleTask(task) },
                                            colors = CheckboxDefaults.colors(checkedColor = NavyPrimary)
                                        )
                                        Column {
                                            val typeEmoji = when (task.type) {
                                                "Call" -> "📞"
                                                "Meeting" -> "🤝"
                                                else -> "📝"
                                            }
                                            Text(
                                                text = "$typeEmoji ${task.title}",
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (task.isCompleted) Color.Gray else NavyPrimary
                                            )
                                            Text(
                                                text = "Due: ${task.dueDate} • ${task.dueTime}",
                                                fontSize = 9.5.sp,
                                                color = Color.DarkGray
                                            )
                                        }
                                    }

                                    // Delete button for tasks (reps cannot delete tasks)
                                    if (currentRole != "Sales Representative") {
                                        IconButton(
                                            onClick = { onDeleteTask(task.id) },
                                            modifier = Modifier.size(24.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Cancel Action Item",
                                                tint = StateRed,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (isEditing) {
                Button(
                    onClick = {
                        val updated = lead.copy(
                            name = name,
                            phone = phone,
                            email = email,
                            requirement = requirement,
                            budget = budget,
                            status = temperature,
                            notes = notes,
                            assignedTo = assignedTo,
                            isSynced = false
                        )
                        onSaveEdit(updated)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary)
                ) {
                    Text("Save Opportunity", color = White)
                }
            } else {
                TextButton(onClick = onDelete, colors = ButtonDefaults.textButtonColors(contentColor = StateRed)) {
                    Text("Remove Lead")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = Color.Gray)
            }
        }
    )
}

// FollowUpTemplateDialog (Select templates to send pre-populated contents)
@Composable
fun FollowUpTemplateDialog(
    lead: Lead,
    onDismiss: () -> Unit,
    onSendTemplate: (templateName: String, type: String) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Trigger Automated Campaign Followup", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = NavyPrimary) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Select campaign templates below. Sending will trigger an automated tracking event record in your activity feed.",
                    fontSize = 11.sp,
                    color = TextLight,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                FollowUpTemplateButton(title = "Welcome Kit Proposal (Email) 📬", onClick = { onSendTemplate("Welcome Proposals Kit", "Email") })
                FollowUpTemplateButton(title = "Portfolio Matching Suggestions (WA) ⚙️", onClick = { onSendTemplate("Portfolio Suggestions Matches", "WhatsApp") })
                FollowUpTemplateButton(title = "Book Site Tours Appointment (WA) 📅", onClick = { onSendTemplate("Tours Coordinate Booking", "WhatsApp") })
                FollowUpTemplateButton(title = "Direct Outbound Dialog Call 📞", onClick = { onSendTemplate("Standard Phone Followup", "Call") })
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Dismiss", color = Color.Gray) }
        }
    )
}

@Composable
fun FollowUpTemplateButton(title: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F5F9))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextDark)
        }
    }
}

// Intent Utility Helper actions
fun sendEmailIntent(context: Context, lead: Lead, templateName: String) {
    val emailSubject = "Exclusive Brijnivas Properties proposal fit for you, ${lead.name}!"
    val emailBody = """
        Namaste ${lead.name},
        
        Thank you for choosing Brijnivas Property CRM. We received your requirement inquiry regarding:
        "${lead.requirement}" with a budget cap of ${lead.budget}.
        
        We have filtered our top premium listings fit for your needs in Vrindavan and Mathura. Our executive agent will coordinate a physical site visit shortly.
        
        Click here to explore matching apartments and plots: https://ai.studio/build
        
        Kind regards,
        Mahesh Goswami, Managing Partner
        Brijnivas Property, Mathura UP
    """.trimIndent()

    val intent = Intent(Intent.ACTION_SENDTO).apply {
        data = Uri.parse("mailto:")
        putExtra(Intent.EXTRA_EMAIL, arrayOf(lead.email.ifBlank { "client@example.com" }))
        putExtra(Intent.EXTRA_SUBJECT, emailSubject)
        putExtra(Intent.EXTRA_TEXT, emailBody)
    }

    try {
        context.startActivity(Intent.createChooser(intent, "Select follow-up mail client"))
    } catch (e: Exception) {
        Toast.makeText(context, "No email client found. Follow-up logged anyway!", Toast.LENGTH_SHORT).show()
    }
}

fun sendWhatsAppIntent(context: Context, lead: Lead, templateName: String) {
    val waMessage = """
        *Namaste ${lead.name}!*
        
        Thank you for connecting with Brijnivas Property, Mathura. 🙏
        
        Regarding your query for:
        👉 *${lead.requirement}*
        💰 *Budget:* ${lead.budget}
        
        We have scheduled a call back with our senior coordinator. Let us know coordinates to schedule a site visit appointment!
        
        Regards,
        *Brijnivas Team*
    """.trimIndent()

    val intent = Intent(Intent.ACTION_VIEW).apply {
        data = Uri.parse("https://api.whatsapp.com/send?phone=91${lead.phone}&text=" + Uri.encode(waMessage))
    }

    try {
        context.startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(context, "WhatsApp not installed. Followup logged successfully!", Toast.LENGTH_SHORT).show()
    }
}

fun sendCallIntent(context: Context, lead: Lead) {
    val intent = Intent(Intent.ACTION_DIAL).apply {
        data = Uri.parse("tel:${lead.phone}")
    }
    context.startActivity(intent)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    tasks: List<com.example.data.TaskEvent>,
    leads: List<Lead>,
    currentRole: String,
    currentUserRep: String,
    onSaveTask: (id: Int, leadId: Int?, leadName: String?, title: String, description: String, type: String, dueDate: String, dueTime: String, hasReminder: Boolean, isCompleted: Boolean) -> Unit,
    onToggleTaskCompleted: (com.example.data.TaskEvent) -> Unit,
    onDeleteTask: (Int) -> Unit
) {
    var selectedDay by remember { mutableStateOf<Int?>(null) }
    var showAddTaskDialog by remember { mutableStateOf(false) }

    // Statistics calculations
    val pendingTasksNum = tasks.count { !it.isCompleted }
    val completedTasksNum = tasks.count { it.isCompleted }
    val callsNum = tasks.count { it.type == "Call" && !it.isCompleted }
    val meetingsNum = tasks.count { it.type == "Meeting" && !it.isCompleted }

    // Filtered tasks display
    val selectedDateString = selectedDay?.let { "2026-06-${it.toString().padStart(2, '0')}" }
    val displayedTasks = remember(tasks, selectedDateString) {
        if (selectedDateString == null) tasks else tasks.filter { it.dueDate == selectedDateString }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Header Stats Card
        Card(
            colors = CardDefaults.cardColors(containerColor = NavyPrimary),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "📅 Central Calendar & Tasks",
                    color = GoldAccent,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Plan client contact interactions, follow-ups, and daily agendas.",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 11.sp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Task counters
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(10.dp))
                            .padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("$pendingTasksNum", color = GoldAccent, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text("Pending", color = Color.White, fontSize = 9.sp)
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(10.dp))
                            .padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("$completedTasksNum", color = Color.LightGray, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text("Resolved", color = Color.White, fontSize = 9.sp)
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(10.dp))
                            .padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("$callsNum", color = GoldAccent, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text("📞 Calls", color = Color.White, fontSize = 9.sp)
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(10.dp))
                            .padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("$meetingsNum", color = GoldAccent, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text("🤝 Meetings", color = Color.White, fontSize = 9.sp)
                    }
                }
            }
        }

        // ━━━━ CALENDAR VISUAL WIDGET Card ━━━━
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "June 2026",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = NavyPrimary
                        )
                        Text(
                            text = "Vrindavan Sales Schedule Calendar",
                            fontSize = 9.5.sp,
                            color = Color.Gray
                        )
                    }

                    // Create task button
                    Button(
                        onClick = { showAddTaskDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Add, contentDescription = "Add Task", tint = White, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("New Action", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = White)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Week header characters
                Row(modifier = Modifier.fillMaxWidth()) {
                    listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun").forEach { dayName ->
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(dayName, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = NavyPrimary)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Days layout representation (June 2026 starts on Monday)
                val daysList = (1..30).toList()
                val chunkedWeeks = daysList.chunked(7)

                chunkedWeeks.forEach { weekDays ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        // Render days of the week
                        for (i in 0 until 7) {
                            if (i < weekDays.size) {
                                val day = weekDays[i]
                                val dayDateString = "2026-06-${day.toString().padStart(2, '0')}"
                                val hasDayTasks = tasks.any { it.dueDate == dayDateString }
                                val isDaySelected = selectedDay == day

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1.1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isDaySelected) GoldAccent else Color.Transparent)
                                        .clickable {
                                            selectedDay = if (isDaySelected) null else day
                                        }
                                        .padding(2.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = "$day",
                                            fontSize = 11.sp,
                                            fontWeight = if (isDaySelected) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isDaySelected) NavyPrimary else NavyPrimary.copy(alpha = 0.85f)
                                        )
                                        
                                        if (hasDayTasks) {
                                            Box(
                                                modifier = Modifier
                                                    .size(4.dp)
                                                    .clip(CircleShape)
                                                    .background(if (isDaySelected) NavyPrimary else GoldAccent)
                                            )
                                        }
                                    }
                                }
                            } else {
                                Box(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        // ━━━━ ACTIONS AGENDA LIST CARD ━━━━
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (selectedDay == null) "📋 All Scheduled Campaigns & Actions" else "📅 Actions Scheduled for June $selectedDay, 2026",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = NavyPrimary
            )

            if (selectedDay != null) {
                TextButton(
                    onClick = { selectedDay = null },
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text("Clear Filter (Show All)", fontSize = 11.sp, color = GoldAccent, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (displayedTasks.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(12.dp))
                    .border(0.5.dp, Color.LightGray.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🕊️ Agenda Clear", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = NavyPrimary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (selectedDay == null) "No upcoming calls, meetings or to-dos found." else "No events scheduled for June $selectedDay, 2026.",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                displayedTasks.forEach { task ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = if (task.isCompleted) Color(0xFFF1F5F9) else Color.White),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = if (task.isCompleted) 0.5.dp else 1.dp,
                                color = if (task.isCompleted) Color.LightGray.copy(alpha = 0.5f) else GoldAccent.copy(alpha = 0.4f),
                                shape = RoundedCornerShape(12.dp)
                            ),
                        elevation = CardDefaults.cardElevation(1.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = task.isCompleted,
                                    onCheckedChange = { onToggleTaskCompleted(task) },
                                    colors = CheckboxDefaults.colors(checkedColor = NavyPrimary)
                                )

                                Spacer(modifier = Modifier.width(6.dp))

                                Column {
                                    val typeIcon = when (task.type) {
                                        "Call" -> "📞"
                                        "Meeting" -> "🤝"
                                        else -> "📝"
                                    }
                                    
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "$typeIcon ${task.title}",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (task.isCompleted) Color.Gray else NavyPrimary
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(
                                                    when (task.type) {
                                                        "Call" -> Color(0xFFEFF6FF)
                                                        "Meeting" -> Color(0xFFFEF3C7)
                                                        else -> Color(0xFFF0FDF4)
                                                    }
                                                )
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = task.type,
                                                fontSize = 8.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = when (task.type) {
                                                    "Call" -> Color(0xFF2563EB)
                                                    "Meeting" -> Color(0xFFD97706)
                                                    else -> Color(0xFF16A34A)
                                                }
                                            )
                                        }
                                    }

                                    if (task.description.isNotBlank()) {
                                        Text(
                                            text = task.description,
                                            fontSize = 11.sp,
                                            color = Color.DarkGray,
                                            modifier = Modifier.padding(top = 2.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = "⏳ Due: ${task.dueDate} @ ${task.dueTime}",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = NavyPrimary
                                        )
                                        
                                        task.leadName?.let { clientName ->
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(GoldAccent.copy(alpha = 0.15f))
                                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                                            ) {
                                                Text(
                                                    text = "👤 Client: $clientName",
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = NavyPrimary
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Delete Action Item Trigger (only displayed for Admin or Manager)
                            if (currentRole != "Sales Representative") {
                                IconButton(
                                    onClick = { onDeleteTask(task.id) },
                                    modifier = Modifier.padding(start = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Cancel Task Planning",
                                        tint = StateRed,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // ━━━━ NEW ACTION TASK FORM DIALOG ━━━━
    if (showAddTaskDialog) {
        TaskFormDialog(
            leads = leads,
            preselectedDate = selectedDay?.let { "2026-06-${it.toString().padStart(2, '0')}" } ?: "2026-06-20",
            onDismiss = { showAddTaskDialog = false },
            onSave = { leadId, leadName, title, desc, type, date, time, reminder ->
                onSaveTask(0, leadId, leadName, title, desc, type, date, time, reminder, false)
                showAddTaskDialog = false
            }
        )
    }
}

// ━━━━ TASK FORM DIALOG COMPOSABLE ━━━━
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskFormDialog(
    leads: List<Lead>,
    preselectedDate: String,
    onDismiss: () -> Unit,
    onSave: (leadId: Int?, leadName: String?, title: String, description: String, type: String, dueDate: String, dueTime: String, hasReminder: Boolean) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("Call") }
    var dueDate by remember { mutableStateOf(preselectedDate) }
    var dueTime by remember { mutableStateOf("11:30 AM") }
    var hasReminder by remember { mutableStateOf(true) }

    // Selected client selection logic
    var selectedLeadIndex by remember { mutableStateOf(-1) }
    var clientDropdownExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "➕ Schedule New Sales Agenda Item",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = NavyPrimary
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Task Title *") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Task Notes / Description") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 2
                )

                // Type select options
                Text("Interaction Type", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf("Call", "Meeting", "To-Do").forEach { t ->
                        val isSel = type == t
                        val typeIcon = when (t) {
                            "Call" -> "📞"
                            "Meeting" -> "🤝"
                            else -> "📝"
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSel) GoldAccent else Color.LightGray.copy(alpha = 0.5f))
                                .clickable { type = t }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("$typeIcon $t", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = NavyPrimary)
                        }
                    }
                }

                // Linked Client selection
                Spacer(modifier = Modifier.height(2.dp))
                Text("Link to Client Profile (Optional)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { clientDropdownExpanded = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        val clientText = if (selectedLeadIndex in leads.indices) {
                            "👤 Client: ${leads[selectedLeadIndex].name}"
                        } else {
                            "🔍 Select Client Portfolio Link..."
                        }
                        Text(clientText, color = NavyPrimary, fontSize = 11.5.sp)
                    }

                    DropdownMenu(
                        expanded = clientDropdownExpanded,
                        onDismissRequest = { clientDropdownExpanded = false },
                        modifier = Modifier.background(White)
                    ) {
                        DropdownMenuItem(
                            text = { Text("None (Unlinked Group Action)") },
                            onClick = {
                                selectedLeadIndex = -1
                                clientDropdownExpanded = false
                            }
                        )
                        leads.forEachIndexed { index, lead ->
                            DropdownMenuItem(
                                text = { Text("👤 ${lead.name} (${lead.phone})") },
                                onClick = {
                                    selectedLeadIndex = index
                                    clientDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                // Due timing
                Spacer(modifier = Modifier.height(2.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = dueDate,
                        onValueChange = { dueDate = it },
                        label = { Text("Date (YYYY-MM-DD)") },
                        modifier = Modifier.weight(1.5f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = dueTime,
                        onValueChange = { dueTime = it },
                        label = { Text("Time (HH:MM AM/PM)") },
                        modifier = Modifier.weight(1.5f),
                        singleLine = true
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = hasReminder,
                        onCheckedChange = { hasReminder = it },
                        colors = CheckboxDefaults.colors(checkedColor = NavyPrimary)
                    )
                    Text("Trigger automatic reminder alarm", fontSize = 11.sp)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        val linkedLead = if (selectedLeadIndex in leads.indices) leads[selectedLeadIndex] else null
                        onSave(
                            linkedLead?.id,
                            linkedLead?.name,
                            title,
                            description,
                            type,
                            dueDate,
                            dueTime,
                            hasReminder
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary)
            ) {
                Text("Confirm Schedule", color = White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Color.Gray)
            }
        }
    )
}


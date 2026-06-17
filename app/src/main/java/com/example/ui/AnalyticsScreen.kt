package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Lead
import com.example.data.Property
import com.example.ui.theme.*

@OptIn(ExperimentalAnimationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreen(
    properties: List<Property>,
    leads: List<Lead>,
    currentRole: String,
    currentUserRep: String
) {
    val timeFilters = listOf("All Time", "Last 7 Days", "Last 30 Days", "Last 90 Days")
    var selectedFilter by remember { mutableStateOf("All Time") }

    val now = System.currentTimeMillis()
    // Dynamic Lead Filtering according to selecting Range
    val filteredLeads = remember(leads, selectedFilter, now) {
        when (selectedFilter) {
            "Last 7 Days" -> leads.filter { it.timeAdded >= now - 7L * 24 * 60 * 60 * 1000 }
            "Last 30 Days" -> leads.filter { it.timeAdded >= now - 30L * 24 * 60 * 60 * 1000 }
            "Last 90 Days" -> leads.filter { it.timeAdded >= now - 90L * 24 * 60 * 60 * 1000 }
            else -> leads
        }
    }

    // Role restrictions for representative view:
    // Representatives observe only analytical pipelines related to their assigned portfolio
    val viewFilteredLeads = remember(filteredLeads, currentRole, currentUserRep) {
        if (currentRole == "Sales Representative") {
            filteredLeads.filter { it.assignedTo == currentUserRep }
        } else {
            filteredLeads
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Applet Banner Header
        Card(
            colors = CardDefaults.cardColors(containerColor = NavyPrimary),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "📊 Interactive Analytics Dashboard",
                            color = GoldAccent,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (currentRole == "Sales Representative") {
                                "Exclusive representative insights and conversion pipelines for $currentUserRep."
                            } else {
                                "Central performance trackers, conversion rates & lead funnels."
                            },
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 11.sp
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(GoldAccent.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🎯", fontSize = 14.sp)
                    }
                }
            }
        }

        // Time Range Filter Buttons Selector
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            timeFilters.forEach { filter ->
                val isSelected = selectedFilter == filter
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (isSelected) NavyPrimary else Color.White)
                        .border(
                            width = 1.dp,
                            color = if (isSelected) NavyPrimary else Color.LightGray.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(20.dp)
                        )
                        .clickable { selectedFilter = filter }
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = filter,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) GoldAccent else NavyPrimary
                    )
                }
            }
        }

        // ━━━━ 1. LEAD CONVERSION RATES SECTION ━━━━
        Text(
            text = "🤝 Lead Conversion Performance",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = NavyPrimary
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Recharts-Inspired Continuous Funnel Conversion",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = NavyPrimary
                )
                Text(
                    text = "Measures retention transition rate of leads across pipeline phases.",
                    fontSize = 10.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                val mNew = viewFilteredLeads.count { it.pipelineStage == "New Lead" }
                val mContacted = viewFilteredLeads.count { it.pipelineStage == "Contacted" }
                val mVisited = viewFilteredLeads.count { it.pipelineStage == "Visit Done" }
                val mClosed = viewFilteredLeads.count { it.pipelineStage == "Deal Closed" }

                val maxCount = maxOf(mNew + mContacted + mVisited + mClosed, 1)
                
                // Overall closing rate
                val overallRate = if (viewFilteredLeads.isNotEmpty()) {
                    mClosed.toFloat() / viewFilteredLeads.size
                } else 0f

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Left: Radial indicator
                    RadialConversionGauge(
                        percentage = overallRate,
                        totalCount = viewFilteredLeads.size,
                        closedCount = mClosed,
                        modifier = Modifier
                            .size(110.dp)
                            .padding(4.dp)
                    )

                    // Right: Quick overview text summary
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Conversion Key Metrics",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = NavyPrimary
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(GoldAccent))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Active leads processed: ${viewFilteredLeads.size}", fontSize = 10.sp, color = Color.DarkGray)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(StateGreen))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Total Closed: $mClosed Deals", fontSize = 10.sp, color = Color.DarkGray)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(Color(0xFF8B5CF6)))
                            Spacer(modifier = Modifier.width(6.dp))
                            val isGreat = overallRate >= 0.15f
                            Text(
                                text = "Funnel Health: " + if (isGreat) "Excellent 🔥" else "Steady Growth 🌱",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isGreat) StateGreen else GoldAccent
                            )
                        }
                    }
                }

                Divider(color = Color.LightGray.copy(alpha = 0.5f), modifier = Modifier.padding(vertical = 8.dp))

                // Render Funnel Stages Stack
                val totalLeadsF = viewFilteredLeads.size.toFloat().coerceAtLeast(1f)
                FunnelStageCard(
                    stageName = "🎯 New Leads (Inquiry Sent)",
                    count = mNew,
                    percentageOfTotal = mNew / totalLeadsF,
                    color = Color(0xFF3B82F6),
                    dropOffText = "Contact / Verification Drop Rate: " + String.format("%.0f%%", (1f - (mContacted.toFloat() / maxOf(mNew, 1))).coerceAtLeast(0f) * 100)
                )
                FunnelStageCard(
                    stageName = "📞 Contacted (Negotiating)",
                    count = mContacted,
                    percentageOfTotal = mContacted / totalLeadsF,
                    color = Color(0xFF8B5CF6),
                    dropOffText = "Site Visit Conversion Rate: " + String.format("%.0f%%", (mVisited.toFloat() / maxOf(mContacted, 1)).coerceIn(0f, 1f) * 100)
                )
                FunnelStageCard(
                    stageName = "🤝 Visit Done (Site Tour Completed)",
                    count = mVisited,
                    percentageOfTotal = mVisited / totalLeadsF,
                    color = Color(0xFFF59E0B),
                    dropOffText = "Token / Closing Conversion Rate: " + String.format("%.0f%%", (mClosed.toFloat() / maxOf(mVisited, 1)).coerceIn(0f, 1f) * 100)
                )
                FunnelStageCard(
                    stageName = "🏆 Deals Closed (Registered)",
                    count = mClosed,
                    percentageOfTotal = mClosed / totalLeadsF,
                    color = StateGreen,
                    dropOffText = null
                )
            }
        }


        // ━━━━ 2. SALES PERFORMANCE & TEAM LEADERBOARD ━━━━
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "💼 Representative Sales Performance",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = NavyPrimary
            )
            
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(GoldAccent.copy(alpha = 0.15f))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "Calculations: $selectedFilter",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = NavyPrimary
                )
            }
        }

        // Calculations for Sales Portfolio Volume
        val rohanLeads = viewFilteredLeads.filter { it.assignedTo == "Rohan Sharma" }
        val priyaLeads = viewFilteredLeads.filter { it.assignedTo == "Priya Patel" }

        val rohanClosedCount = rohanLeads.count { it.pipelineStage == "Deal Closed" }
        val priyaClosedCount = priyaLeads.count { it.pipelineStage == "Deal Closed" }

        val rohanTotalVolume = rohanLeads.filter { it.pipelineStage == "Deal Closed" }
            .sumOf { parseLocationOrBudgetValue(it.budget) }
        val priyaTotalVolume = priyaLeads.filter { it.pipelineStage == "Deal Closed" }
            .sumOf { parseLocationOrBudgetValue(it.budget) }

        val totalVolumeAcrossAll = rohanTotalVolume + priyaTotalVolume

        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Estimated Volume Closed",
                            fontSize = 11.sp,
                            color = Color.Gray,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "₹ " + formatPriceInRupees(totalVolumeAcrossAll),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = NavyPrimary
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(StateGreen.copy(alpha = 0.12f))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Total Closed: ${rohanClosedCount + priyaClosedCount} Deals",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = StateGreen
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Leaderboard & Performance Share",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = NavyPrimary,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                // Comparison Bar Chart (Rohan vs Priya proportional sales volumne)
                val totalVolForPct = if (totalVolumeAcrossAll > 0.0) totalVolumeAcrossAll else 1.0
                val rohanSharedPct = (rohanTotalVolume / totalVolForPct).toFloat()
                val priyaSharedPct = (priyaTotalVolume / totalVolForPct).toFloat()

                // Visual segment timeline bar of performance
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Rohan Sharma (${String.format("%.0f%%", rohanSharedPct * 100)})", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = NavyPrimary)
                        Text("Priya Patel (${String.format("%.0f%%", priyaSharedPct * 100)})", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = GoldAccent)
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color.LightGray.copy(alpha = 0.2f))
                    ) {
                        Row(modifier = Modifier.fillMaxSize()) {
                            if (rohanTotalVolume > 0 || priyaTotalVolume > 0) {
                                if (rohanSharedPct > 0f) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .weight(if (rohanSharedPct > 0) rohanSharedPct else 0.001f)
                                            .background(NavyPrimary)
                                    )
                                }
                                if (priyaSharedPct > 0f) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .weight(if (priyaSharedPct > 0) priyaSharedPct else 0.001f)
                                            .background(GoldAccent)
                                    )
                                }
                            } else {
                                // Default equal track when 0 closed volumes
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .weight(0.5f)
                                        .background(NavyPrimary.copy(alpha = 0.25f))
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .weight(0.5f)
                                        .background(GoldAccent.copy(alpha = 0.25f))
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Detail leader columns
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    LeaderboardRow(
                        rank = "1",
                        repName = "Rohan Sharma",
                        closedCount = rohanClosedCount,
                        volume = rohanTotalVolume,
                        activeLeads = rohanLeads.size,
                        colorProfile = NavyPrimary
                    )
                    LeaderboardRow(
                        rank = "2",
                        repName = "Priya Patel",
                        closedCount = priyaClosedCount,
                        volume = priyaTotalVolume,
                        activeLeads = priyaLeads.size,
                        colorProfile = GoldAccent
                    )
                }
            }
        }


        // ━━━━ 3. ACTIVE RENT VS SALE LISTINGS ━━━━
        Text(
            text = "🏠 Listing Inventory Split (Rent vs. Buy)",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = NavyPrimary
        )

        val rentProps = properties.filter { it.purpose == "Rent" }
        val saleProps = properties.filter { it.purpose == "Sale" }
        val totalInv = properties.size.toFloat().coerceAtLeast(1f)

        val rentRatio = rentProps.size / totalInv
        val saleRatio = saleProps.size / totalInv

        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Inventory Share Ratio",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = NavyPrimary
                )
                Text(
                    text = "Split metrics describing buy properties vs. monthly rental options.",
                    fontSize = 10.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                // Segment line chart
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(18.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(Color.LightGray.copy(alpha = 0.25f))
                ) {
                    if (saleProps.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .weight(saleRatio)
                                .background(NavyPrimary),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "Sale (" + String.format("%.0f%%", saleRatio * 100) + ")",
                                color = White,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    if (rentProps.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .weight(rentRatio)
                                .background(GoldAccent),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "Rent (" + String.format("%.0f%%", rentRatio * 100) + ")",
                                color = NavyPrimary,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Splitted stats
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .border(0.5.dp, Color.LightGray.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Text("💰 Sale Options", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = NavyPrimary)
                        Text("${saleProps.size} Active", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = NavyPrimary)
                        Spacer(modifier = Modifier.height(4.dp))
                        val avgSalePrice = if (saleProps.isNotEmpty()) {
                            saleProps.sumOf { parseLocationOrBudgetValue(it.price) } / saleProps.size
                        } else 0.0
                        Text("Avg Price: ~₹" + formatPriceInRupees(avgSalePrice), fontSize = 10.sp, color = Color.Gray)
                        val saleViews = saleProps.sumOf { it.views }
                        Text("Views Activity: $saleViews 👁️", fontSize = 10.sp, color = Color.Gray)
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .border(0.5.dp, Color.LightGray.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Text("🔑 Rental Homes", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GoldAccent)
                        Text("${rentProps.size} Active", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = GoldAccent)
                        Spacer(modifier = Modifier.height(4.dp))
                        val avgRentPrice = if (rentProps.isNotEmpty()) {
                            rentProps.sumOf { parseLocationOrBudgetValue(it.price) } / rentProps.size
                        } else 0.0
                        Text("Avg Rent: ~₹" + formatPriceInRupees(avgRentPrice) + "/mo", fontSize = 10.sp, color = Color.Gray)
                        val rentViews = rentProps.sumOf { it.views }
                        Text("Views Activity: $rentViews 👁️", fontSize = 10.sp, color = Color.Gray)
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
fun RadialConversionGauge(
    percentage: Float,
    totalCount: Int,
    closedCount: Int,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        val strokeWidth = 12.dp
        val animatedSweep by animateFloatAsState(
            targetValue = percentage * 360f,
            animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
            label = "ring_sweep"
        )
        
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2, size.height / 2)
            val radius = (size.width - strokeWidth.toPx()) / 2
            
            // Background Track Circle
            drawCircle(
                color = Color.LightGray.copy(alpha = 0.25f),
                radius = radius,
                center = center,
                style = Stroke(width = strokeWidth.toPx())
            )
            
            // Percentage Arced Line
            drawArc(
                color = GoldAccent,
                startAngle = -90f,
                sweepAngle = animatedSweep,
                useCenter = false,
                topLeft = Offset(center.x - radius, center.y - radius),
                size = Size(radius * 2, radius * 2),
                style = Stroke(
                    width = strokeWidth.toPx(),
                    cap = StrokeCap.Round
                )
            )
        }
        
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = String.format("%.1f%%", percentage * 100f),
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = NavyPrimary
            )
            Text(
                text = "$closedCount / $totalCount Closed",
                fontSize = 8.5.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Gray
            )
        }
    }
}

@Composable
fun FunnelStageCard(
    stageName: String,
    count: Int,
    percentageOfTotal: Float,
    color: Color,
    dropOffText: String? = null
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFFF8FAF4).copy(alpha = 0.4f))
                .border(0.5.dp, Color.LightGray.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(stageName, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = NavyPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("$count leads matching range", fontSize = 9.5.sp, color = Color.Gray)
            }
            
            Spacer(modifier = Modifier.width(8.dp))
            // Progress tracker bar
            Box(
                modifier = Modifier
                    .width(70.dp)
                    .height(6.dp)
                    .background(Color.LightGray.copy(alpha = 0.3f), CircleShape)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(percentageOfTotal.coerceIn(0f, 1f))
                        .fillMaxHeight()
                        .background(color, CircleShape)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = String.format("%.0f%%", percentageOfTotal * 100),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = NavyPrimary,
                modifier = Modifier.width(32.dp),
                textAlign = TextAlign.End
            )
        }
        
        if (dropOffText != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp, horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack, // Wait, or use arrow drop down / forward
                    contentDescription = "Retention Arrow",
                    tint = GoldAccent,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(dropOffText, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = GoldAccent)
            }
        }
    }
}

@Composable
fun LeaderboardRow(
    rank: String,
    repName: String,
    closedCount: Int,
    volume: Double,
    activeLeads: Int,
    colorProfile: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Color.LightGray.copy(alpha = 0.15f))
            .border(0.5.dp, Color.LightGray.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(colorProfile),
                contentAlignment = Alignment.Center
            ) {
                Text(rank, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = White)
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(repName, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = NavyPrimary)
                Text("$activeLeads active lead portfolios", fontSize = 9.5.sp, color = Color.Gray)
            }
        }
        
        Column(horizontalAlignment = Alignment.End) {
            Text("₹ " + formatPriceInRupees(volume), fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = NavyPrimary)
            Text("$closedCount Closed Deals", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = StateGreen)
        }
    }
}

// ━━━━ VALUE PARSING HELPERS ━━━━
fun parseLocationOrBudgetValue(budgetString: String): Double {
    try {
        var clean = budgetString.replace("₹", "").replace(",", "").trim().lowercase()
        // Split monthly suffix if present
        clean = clean.split("/").first().trim()
        
        var multiplier = 1.0
        if (clean.contains("crore")) {
            multiplier = 1_00_00_000.0
            clean = clean.replace("crore", "").trim()
        } else if (clean.contains("cr")) {
            multiplier = 1_00_00_000.0
            clean = clean.replace("cr", "").trim()
        } else if (clean.contains("lakh")) {
            multiplier = 1_00_000.0
            clean = clean.replace("lakh", "").trim()
        } else if (clean.contains("l")) {
            multiplier = 1_00_000.0
            clean = clean.replace("l", "").trim()
        } else if (clean.contains("k")) {
            multiplier = 1000.0
            clean = clean.replace("k", "").trim()
        }
        
        val value = clean.toDoubleOrNull() ?: 0.0
        return value * multiplier
    } catch (e: Exception) {
        return 0.0
    }
}

fun formatPriceInRupees(value: Double): String {
    return when {
        value >= 1_00_00_000 -> {
            val cr = value / 1_00_00_000
            String.format("%.2f Cr", cr)
        }
        value >= 1_00_000 -> {
            val lkCorrect = value / 1_00_000
            String.format("%.1f Lakh", lkCorrect)
        }
        value >= 1000 -> {
            val k = value / 1000
            String.format("%.0f K", k)
        }
        else -> String.format("%.0f", value)
    }
}

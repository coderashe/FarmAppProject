package com.smarindwa.farmprojects

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.smarindwa.farmprojects.model.BudgetItem
import com.smarindwa.farmprojects.model.CostCategory
import com.smarindwa.farmprojects.model.CostType
import com.smarindwa.farmprojects.model.CropRotation
import com.smarindwa.farmprojects.model.FarmAppState
import com.smarindwa.farmprojects.model.FarmProject
import com.smarindwa.farmprojects.model.LivestockInventory
import com.smarindwa.farmprojects.model.PhaseCosting
import com.smarindwa.farmprojects.model.ProjectStatus
import com.smarindwa.farmprojects.model.ProjectType
import com.smarindwa.farmprojects.model.Season
import com.smarindwa.farmprojects.model.SoilHealthImpact
import com.smarindwa.farmprojects.model.TaskItem
import com.smarindwa.farmprojects.model.UserRole
import com.smarindwa.farmprojects.repository.FarmRepository
import com.smarindwa.farmprojects.ui.theme.MyApplicationTheme
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Geometric Balance theme colors
val EarthGreenPrimary = Color(0xFF10B981) // Emerald-600 accent color
val EarthGreenLight = Color(0xFFECFDF5)    // Emerald-50 soft emerald highlight
val ClaySecondary = Color(0xFF64748B)      // Slate-500 secondary
val ClayLight = Color(0xFFF1F5F9)          // Slate-100 fallback background
val WheatTertiary = Color(0xFFD97706)      // Amber-600 warnings
val WheatLight = Color(0xFFFEF3C7)         // Amber-50 warning highlight bg
val SlateDark = Color(0xFF022C22)          // Emerald-950 for deep headers & branding backgrounds
val AlertRed = Color(0xFFEF4444)           // Red-500 for critical risks/mortality
val CardBorderColor = Color(0xFFE2E8F0)     // Slate-200 border color

class MainActivity : ComponentActivity() {
    private lateinit var farmRepository: FarmRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        farmRepository = FarmRepository(applicationContext)

        setContent {
            MyApplicationTheme {
                val appState by farmRepository.state.collectAsState()
                var selectedTab by remember { mutableIntStateOf(0) } // 0: Dash, 1: Idea, 2: Livestock, 3: Crop Rotations
                val coroutineScope = rememberCoroutineScope()
                val context = LocalContext.current

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        FarmBottomNavigation(
                            selectedTab = selectedTab,
                            onTabSelected = { selectedTab = it }
                        )
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .background(Color(0xFFF8FAFC)) // Slate-50 backdrop
                    ) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            // Unified top agricultural branding bar
                            AppHeader(
                                currentRole = appState.currentRole,
                                onRoleChanged = { farmRepository.setRole(it) }
                            )

                            // Main Stage — each screen manages its own scrolling
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                            ) {
                                when (selectedTab) {
                                    0 -> DashboardScreen(
                                        state = appState,
                                        onToggleTask = { taskId ->
                                            val userName = if (appState.currentRole == UserRole.MANAGER) "Manager" else "Field Worker"
                                            farmRepository.toggleTask(taskId, userName)
                                        },
                                        onAddTask = { title, projectId ->
                                            val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                                            farmRepository.addTask(TaskItem(projectId = projectId, title = title, dueDate = todayStr))
                                            Toast.makeText(context, "Task assigned to field worker", Toast.LENGTH_SHORT).show()
                                        },
                                        onAddBudgetItem = { budgetItem ->
                                            farmRepository.addBudgetItem(budgetItem)
                                            Toast.makeText(context, "Expense logged successfully", Toast.LENGTH_SHORT).show()
                                        },
                                        onDeleteBudgetItem = { budgetRepositoryId ->
                                            farmRepository.deleteBudgetItem(budgetRepositoryId)
                                        },
                                        onRefreshWeather = {
                                            coroutineScope.launch {
                                                farmRepository.refreshWeatherAdvisory("Farm Main Zone")
                                                Toast.makeText(context, "Weather-aware advisories synchronized", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    )
                                    1 -> IdeaEvaluationScreen(
                                        state = appState,
                                        onEvaluateIdea = { name, desc, type, scale, unit, budget, loc, soil, water, market, experience, duration ->
                                            coroutineScope.launch {
                                                farmRepository.evaluateNewIdea(name, desc, type, scale, unit, budget, loc, soil, water, market, experience, duration)
                                                Toast.makeText(context, "AI analysis complete!", Toast.LENGTH_LONG).show()
                                            }
                                        },
                                        onRetryEvaluation = { project ->
                                            coroutineScope.launch {
                                                farmRepository.retryEvaluation(project)
                                                Toast.makeText(context, "Re-evaluation complete!", Toast.LENGTH_LONG).show()
                                            }
                                        },
                                        onDeleteProject = { projectId ->
                                            farmRepository.deleteProject(projectId)
                                            Toast.makeText(context, "Project deleted", Toast.LENGTH_SHORT).show()
                                        },
                                        onApproveProject = { project ->
                                            farmRepository.updateProject(project.copy(status = ProjectStatus.ACTIVE))
                                            Toast.makeText(context, "Project activated into operational tracking!", Toast.LENGTH_SHORT).show()
                                        }
                                    )
                                    2 -> LivestockScreen(
                                        state = appState,
                                        onAddLivestock = { inventory ->
                                            farmRepository.addLivestockRecord(inventory)
                                            Toast.makeText(context, "Livestock model saved", Toast.LENGTH_SHORT).show()
                                        },
                                        onDeleteLivestock = { recordId ->
                                            farmRepository.deleteLivestockRecord(recordId)
                                            Toast.makeText(context, "Livestock record deleted", Toast.LENGTH_SHORT).show()
                                        }
                                    )
                                    3 -> CropRotationScreen(
                                        state = appState,
                                        onAddRotation = { rotation ->
                                            farmRepository.addCropRotation(rotation)
                                            Toast.makeText(context, "Crop rotation scheduled", Toast.LENGTH_SHORT).show()
                                        },
                                        onDeleteRotation = { rotationId ->
                                            farmRepository.deleteCropRotation(rotationId)
                                            Toast.makeText(context, "Rotation scheduled item deleted", Toast.LENGTH_SHORT).show()
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// TOP BRANDING HEADER
@Composable
fun AppHeader(
    currentRole: UserRole,
    onRoleChanged: (UserRole) -> Unit
) {
    Surface(
        tonalElevation = 6.dp,
        color = SlateDark,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "FarmProjects",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "AGRI-MANAGEMENT PLATFORM",
                        color = Color(0xFF34D399), // emerald-400
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp
                    )
                }

                // Elegant multi-user role toggler
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .background(Color(0xFF064E3B), RoundedCornerShape(20.dp)) // emerald-900
                        .border(1.dp, Color(0xFF047857), RoundedCornerShape(20.dp)) // emerald-700
                        .padding(horizontal = 4.dp, vertical = 4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .background(
                                if (currentRole == UserRole.MANAGER) EarthGreenPrimary else Color.Transparent,
                                RoundedCornerShape(16.dp)
                            )
                            .clickable { onRoleChanged(UserRole.MANAGER) }
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Manager",
                            color = if (currentRole == UserRole.MANAGER) Color.White else Color.LightGray,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Box(
                        modifier = Modifier
                            .background(
                                if (currentRole == UserRole.FIELD_WORKER) EarthGreenPrimary else Color.Transparent,
                                RoundedCornerShape(16.dp)
                            )
                            .clickable { onRoleChanged(UserRole.FIELD_WORKER) }
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Worker",
                            color = if (currentRole == UserRole.FIELD_WORKER) Color.White else Color.LightGray,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

// BOTTOM NAVIGATION BAR
@Composable
fun FarmBottomNavigation(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit
) {
    Surface(
        tonalElevation = 8.dp,
        color = Color.White,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, CardBorderColor, RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val tabs = listOf(
                NavigationItem("Dashboard", Icons.Default.Home, 0),
                NavigationItem("Idea ROI", Icons.Default.Star, 1),
                NavigationItem("Livestock", Icons.Default.Info, 2),
                NavigationItem("Crop Cycle", Icons.Default.Refresh, 3)
            )

            tabs.forEach { item ->
                val isSelected = selectedTab == item.index
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clickable { onTabSelected(item.index) }
                        .padding(horizontal = 12.dp)
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label,
                        tint = if (isSelected) EarthGreenPrimary else Color.Gray,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = item.label,
                        color = if (isSelected) EarthGreenPrimary else Color.Gray,
                        fontSize = 10.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }
    }
}

data class NavigationItem(val label: String, val icon: ImageVector, val index: Int)

// DASHBOARD SCREEN
@Composable
fun DashboardScreen(
    state: FarmAppState,
    onToggleTask: (String) -> Unit,
    onAddTask: (String, String) -> Unit,
    onAddBudgetItem: (BudgetItem) -> Unit,
    onDeleteBudgetItem: (String) -> Unit,
    onRefreshWeather: () -> Unit
) {
    val isManager = state.currentRole == UserRole.MANAGER
    val activeProjects = state.projects.filter { it.status == ProjectStatus.ACTIVE }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // AI WEATHER & ADVISORY PANEL
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = EarthGreenLight),
            shape = RoundedCornerShape(16.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, EarthGreenPrimary.copy(alpha = 0.3f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "🌦️ Weather Advisory",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = EarthGreenPrimary
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .background(EarthGreenPrimary.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "Live",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = EarthGreenPrimary
                            )
                        }
                    }

                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Refresh weather advisory",
                        tint = EarthGreenPrimary,
                        modifier = Modifier
                            .size(20.dp)
                            .clickable { onRefreshWeather() }
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    WeatherStat("Temp", "${state.weather.temperature}°C")
                    WeatherStat("Humidity", "${state.weather.humidity}%")
                    WeatherStat("Wind", "${state.weather.windSpeedKmh}km/h")
                    WeatherStat("Sky", state.weather.condition)
                }
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = EarthGreenPrimary.copy(alpha = 0.2f))
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = state.weather.agronomistAdvisory,
                    fontSize = 12.sp,
                    color = SlateDark,
                    fontWeight = FontWeight.Medium,
                    lineHeight = 17.sp
                )
            }
        }

        // STATS DASHBOARD & CHART (Manager Only)
        if (isManager) {
            val totalCapex = state.budgetItems.filter { it.costType == CostType.CAPEX }.sumOf { it.amount }
            val totalOpex = state.budgetItems.filter { it.costType == CostType.OPEX }.sumOf { it.amount }
            val totalBudget = totalCapex + totalOpex

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, CardBorderColor)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "📊 Live Capital vs. Operational Spend",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = SlateDark
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Interactive breakdown of structural asset development against monthly active runs.",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            FinanceLabel("CAPEX (Capital Assets)", totalCapex, EarthGreenPrimary)
                            Spacer(modifier = Modifier.height(8.dp))
                            FinanceLabel("OPEX (Operational Run)", totalOpex, ClaySecondary)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Total Allocated: $${String.format(Locale.getDefault(), "%,.2f", totalBudget)}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = SlateDark
                            )
                        }

                        // Canvas-drawn comparative bar chart
                        Canvas(modifier = Modifier.size(100.dp)) {
                            val strokeWidth = 14.dp.toPx()
                            val center = Offset(size.width / 2, size.height / 2)
                            val radius = (size.width - strokeWidth) / 2
                            
                            val ratioOpex = if (totalBudget > 0) (totalOpex / totalBudget).toFloat() else 0.5f
                            val angleOpex = ratioOpex * 360f
                            val angleCapex = 360f - angleOpex

                            // Draw CAPEX Arc
                            drawArc(
                                color = EarthGreenPrimary,
                                startAngle = -90f,
                                sweepAngle = angleCapex,
                                useCenter = false,
                                size = Size(radius * 2, radius * 2),
                                topLeft = Offset(center.x - radius, center.y - radius),
                                style = Stroke(width = strokeWidth)
                            )

                            // Draw OPEX Arc
                            drawArc(
                                color = ClaySecondary,
                                startAngle = -90f + angleCapex,
                                sweepAngle = angleOpex,
                                useCenter = false,
                                size = Size(radius * 2, radius * 2),
                                topLeft = Offset(center.x - radius, center.y - radius),
                                style = Stroke(width = strokeWidth)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    BudgetListManager(
                        budgetItems = state.budgetItems,
                        projects = state.projects,
                        onAddBudgetItem = onAddBudgetItem,
                        onDeleteBudgetItem = onDeleteBudgetItem
                    )
                }
            }
        } else {
            // Field Worker simplified Quick Statistics
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, CardBorderColor)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "🛠️ Field Team Status",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = SlateDark
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        WorkerQuickStatCard("Active Fields", "${state.cropRotations.size} Plots", EarthGreenPrimary, Modifier.weight(1f))
                        val completedTasks = state.tasks.filter { it.isCompleted }.size
                        WorkerQuickStatCard("Daily Tasks", "$completedTasks/${state.tasks.size}", ClaySecondary, Modifier.weight(1f))
                    }
                }
            }
        }

        // TASK CHECKLIST WORKFLOW
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, CardBorderColor)
        ) {
            var showTaskDialog by remember { mutableStateOf(false) }

            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "📝 Crop & Breeder Tasks",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = SlateDark
                        )
                        Text(
                            text = "Daily checklist for field specialists & technicians.",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }

                    if (isManager && activeProjects.isNotEmpty()) {
                        IconButtonCustom(
                            icon = Icons.Default.Add,
                            onClick = { showTaskDialog = true }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))

                if (state.tasks.isEmpty()) {
                    Text(
                        text = "No pending field tasks recorded. Add active project operations.",
                        fontSize = 12.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                } else {
                    state.tasks.forEach { task ->
                        val relatedProj = state.projects.find { it.id == task.projectId }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .background(
                                    if (task.isCompleted) EarthGreenLight else Color(0xFFF8FAFC),
                                    RoundedCornerShape(8.dp)
                                )
                                .border(1.dp, CardBorderColor, RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = task.isCompleted,
                                onCheckedChange = { onToggleTask(task.id) },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = EarthGreenPrimary,
                                    uncheckedColor = Color.Gray
                                )
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = task.title,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (task.isCompleted) Color.Gray else SlateDark,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${relatedProj?.name ?: "General Ops"} • Due: ${task.dueDate}",
                                    fontSize = 10.sp,
                                    color = Color.Gray
                                )
                                if (task.isCompleted && task.completedBy != null) {
                                    Text(
                                        text = "✓ Done by: ${task.completedBy}",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = EarthGreenPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (showTaskDialog) {
                AddTaskDialog(
                    activeProjects = activeProjects,
                    onDismiss = { showTaskDialog = false },
                    onConfirm = { title, projId ->
                        onAddTask(title, projId)
                        showTaskDialog = false
                    }
                )
            }
        }
    }
}

@Composable
fun WeatherStat(label: String, valText: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = valText, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = SlateDark)
    }
}

@Composable
fun FinanceLabel(title: String, amount: Double, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .background(color, CircleShape)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Column {
            Text(text = title, fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
            Text(text = "$${String.format(Locale.getDefault(), "%,.2f", amount)}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SlateDark)
        }
    }
}

@Composable
fun WorkerQuickStatCard(label: String, value: String, accentColor: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .border(1.dp, CardBorderColor, RoundedCornerShape(12.dp))
            .background(Color(0xFFF8FAFC))
            .padding(12.dp)
    ) {
        Column {
            Text(text = label, fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = value, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = accentColor)
        }
    }
}

@Composable
fun IconButtonCustom(icon: ImageVector, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .background(EarthGreenPrimary, RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(6.dp)
    ) {
        Icon(imageVector = icon, contentDescription = "Add Item", tint = Color.White, modifier = Modifier.size(16.dp))
    }
}

// IDEA EVALUATION SCREEN (Tab 1)
@Composable
fun IdeaEvaluationScreen(
    state: FarmAppState,
    onEvaluateIdea: (String, String, ProjectType, Double, String, Double, String, String, String, String, String, Int) -> Unit,
    onRetryEvaluation: (FarmProject) -> Unit,
    onDeleteProject: (String) -> Unit,
    onApproveProject: (FarmProject) -> Unit
) {
    var showEvalDialog by remember { mutableStateOf(false) }
    var evaluatingInProgress by remember { mutableStateOf(false) }
    var retryingProjectId by remember { mutableStateOf<String?>(null) }
    var selectedProjectForReport by remember { mutableStateOf<FarmProject?>(null) }
    val isManager = state.currentRole == UserRole.MANAGER
    val context = LocalContext.current

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .padding(bottom = 80.dp), // space for FAB
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column {
                Text(
                    text = "🌱 Idea Evaluator & Projections",
                    fontSize = 17.sp, fontWeight = FontWeight.Bold, color = SlateDark
                )
                Text(
                    text = "AI-powered feasibility, pilot plan, market analysis & phased costs.",
                    fontSize = 11.sp, color = Color.Gray
                )
            }

            // AI loading indicator
            if (evaluatingInProgress) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = WheatLight),
                    border = androidx.compose.foundation.BorderStroke(1.dp, WheatTertiary.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(color = EarthGreenPrimary)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Gemini AI is analyzing your idea...", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = SlateDark)
                        Text("Market data, costs, pilot plan & scalability...", fontSize = 11.sp, color = Color.Gray, textAlign = TextAlign.Center)
                    }
                }
            }

            if (state.projects.isEmpty()) {
                Text(
                    text = "No ideas yet. Tap + New Idea to get started.",
                    fontSize = 13.sp, color = Color.Gray,
                    modifier = Modifier.padding(vertical = 32.dp),
                    textAlign = TextAlign.Center
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    state.projects.forEach { project ->
                        val isEvaluating = project.status == ProjectStatus.EVALUATING
                        val isRetrying = retryingProjectId == project.id
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, CardBorderColor)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                // Header row
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(project.name, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = SlateDark)
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Box(
                                                modifier = Modifier
                                                    .background(if (isEvaluating) WheatLight else EarthGreenLight, RoundedCornerShape(8.dp))
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Text(project.status.name, fontSize = 8.sp, fontWeight = FontWeight.Bold,
                                                    color = if (isEvaluating) WheatTertiary else EarthGreenPrimary)
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            "${project.type} • Scale: ${project.scaleSize} ${project.scaleUnit} • Loc: ${project.location}",
                                            fontSize = 11.sp, color = Color.Gray
                                        )
                                    }
                                    if (isManager) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Delete",
                                            tint = AlertRed.copy(alpha = 0.7f),
                                            modifier = Modifier.size(18.dp).clickable { onDeleteProject(project.id) }
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))
                                Text(project.description, fontSize = 12.sp, color = SlateDark, lineHeight = 16.sp)

                                val eval = project.evaluation
                                if (eval != null) {
                                    Spacer(modifier = Modifier.height(12.dp))
                                    HorizontalDivider(color = CardBorderColor)
                                    Spacer(modifier = Modifier.height(10.dp))

                                    // ── Top metrics row ──
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(54.dp)) {
                                                Canvas(modifier = Modifier.fillMaxSize()) {
                                                    drawCircle(color = CardBorderColor, style = Stroke(width = 4.dp.toPx()))
                                                    drawArc(
                                                        color = if (eval.feasibilityScore >= 75) EarthGreenPrimary else if (eval.feasibilityScore >= 50) WheatTertiary else AlertRed,
                                                        startAngle = -90f, sweepAngle = (eval.feasibilityScore / 100f) * 360f,
                                                        useCenter = false, style = Stroke(width = 4.dp.toPx())
                                                    )
                                                }
                                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                    Text("${eval.feasibilityScore}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = SlateDark)
                                                    Text("Score", fontSize = 7.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column {
                                                Text("ROI: ${eval.roiPercentage}%", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = EarthGreenPrimary)
                                                Text("CAPEX: \$${String.format(Locale.getDefault(), "%,.0f", eval.estimatedSetupCost)}", fontSize = 10.sp, color = Color.Gray)
                                                Text("OPEX/mo: \$${String.format(Locale.getDefault(), "%,.0f", eval.estimatedOperationalCostPerMonth)}", fontSize = 10.sp, color = Color.Gray)
                                            }
                                        }
                                        val riskColor = when (eval.riskTier) { "LOW" -> EarthGreenPrimary; "HIGH" -> AlertRed; else -> WheatTertiary }
                                        Box(modifier = Modifier.background(riskColor.copy(alpha = 0.12f), RoundedCornerShape(6.dp)).padding(horizontal = 8.dp, vertical = 4.dp)) {
                                            Text("${eval.riskTier} RISK", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = riskColor)
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    if (eval.breakEvenMonths > 0) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            InfoChip("Break-even: ${eval.breakEvenMonths} mo", EarthGreenLight, EarthGreenPrimary)
                                            InfoChip("Payback: ${eval.paybackPeriodYears}y", EarthGreenLight, EarthGreenPrimary)
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                    }

                                    if (eval.marketDemandSummary.isNotBlank() && !eval.marketDemandSummary.startsWith("AI unavailable")) {
                                        EvalSection("📊 MARKET DEMAND") {
                                            Text(eval.marketDemandSummary, fontSize = 11.sp, color = SlateDark, lineHeight = 15.sp)
                                            if (eval.targetBuyers.isNotEmpty()) {
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                    eval.targetBuyers.take(3).forEach { InfoChip(it, Color(0xFFE0F2FE), Color(0xFF0284C7)) }
                                                }
                                            }
                                        }
                                    }

                                    if (eval.pilotPlanSummary.isNotBlank() && !eval.pilotPlanSummary.startsWith("Start small scale pilot")) {
                                        EvalSection("🧪 PILOT PLAN") {
                                            Text(eval.pilotPlanSummary, fontSize = 11.sp, color = SlateDark, lineHeight = 15.sp)
                                            if (eval.pilotSuccessMetrics.isNotEmpty()) {
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text("Track:", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                                eval.pilotSuccessMetrics.forEach { Text("• $it", fontSize = 10.sp, color = ClaySecondary) }
                                            }
                                        }
                                    }

                                    if (eval.phaseBreakdown.isNotEmpty()) {
                                        EvalSection("📅 COST BY PHASE") {
                                            eval.phaseBreakdown.forEach { phase ->
                                                Card(
                                                    modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                                                    colors = CardDefaults.cardColors(containerColor = EarthGreenLight),
                                                    shape = RoundedCornerShape(6.dp)
                                                ) {
                                                    Column(modifier = Modifier.padding(8.dp)) {
                                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                            Text(phase.phaseName, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SlateDark)
                                                            Text(phase.duration, fontSize = 10.sp, color = ClaySecondary)
                                                        }
                                                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                                            Text("CAPEX: \$${String.format(Locale.getDefault(), "%,.0f", phase.capex)}", fontSize = 10.sp, color = Color.Gray)
                                                            Text("OPEX: \$${String.format(Locale.getDefault(), "%,.0f", phase.opex)}", fontSize = 10.sp, color = Color.Gray)
                                                            Text("Rev: \$${String.format(Locale.getDefault(), "%,.0f", phase.expectedRevenue)}", fontSize = 10.sp, color = EarthGreenPrimary, fontWeight = FontWeight.Bold)
                                                        }
                                                        phase.keyActivities.forEach { Text("• $it", fontSize = 10.sp, color = ClaySecondary) }
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    if (eval.scalabilityVerdict.isNotBlank() && !eval.scalabilityVerdict.startsWith("Evaluate scalability")) {
                                        EvalSection("📈 SCALABILITY") {
                                            Text(eval.scalabilityVerdict, fontSize = 11.sp, color = SlateDark, lineHeight = 15.sp)
                                        }
                                    }

                                    if (eval.pros.isNotEmpty() || eval.cons.isNotEmpty()) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            if (eval.pros.isNotEmpty()) Column(modifier = Modifier.weight(1f)) {
                                                Text("✅ PROS", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = EarthGreenPrimary)
                                                eval.pros.forEach { Text("• $it", fontSize = 10.sp, color = SlateDark, lineHeight = 14.sp) }
                                            }
                                            if (eval.cons.isNotEmpty()) Column(modifier = Modifier.weight(1f)) {
                                                Text("⚠️ CONS", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = WheatTertiary)
                                                eval.cons.forEach { Text("• $it", fontSize = 10.sp, color = SlateDark, lineHeight = 14.sp) }
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                    }

                                    if (eval.recommendations.isNotBlank()) {
                                        EvalSection("🎯 STRATEGY") {
                                            Text(eval.recommendations, fontSize = 11.sp, color = SlateDark, lineHeight = 15.sp)
                                        }
                                    }
                                    if (eval.aiAdvisoryDetails.isNotBlank() && !eval.aiAdvisoryDetails.startsWith("AI unavailable")) {
                                        EvalSection("🌿 AGRONOMY DETAIL") {
                                            Text(eval.aiAdvisoryDetails, fontSize = 10.sp, color = ClaySecondary, lineHeight = 14.sp)
                                        }
                                    }

                                    // ── Action buttons ──
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.End)) {
                                        // Retry button — always visible
                                        if (isManager) {
                                            OutlinedButton(
                                                onClick = {
                                                    retryingProjectId = project.id
                                                    onRetryEvaluation(project)
                                                    android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({ retryingProjectId = null }, 18000)
                                                },
                                                enabled = !isRetrying,
                                                shape = RoundedCornerShape(6.dp),
                                                colors = ButtonDefaults.outlinedButtonColors(contentColor = EarthGreenPrimary),
                                                modifier = Modifier.height(32.dp),
                                                contentPadding = PaddingValues(horizontal = 10.dp)
                                            ) {
                                                if (isRetrying) {
                                                    CircularProgressIndicator(modifier = Modifier.size(12.dp), color = EarthGreenPrimary, strokeWidth = 1.5.dp)
                                                } else {
                                                    Icon(imageVector = Icons.Default.Refresh, contentDescription = "Retry AI", modifier = Modifier.size(13.dp))
                                                }
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(if (isRetrying) "Thinking..." else "Re-analyse", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }

                                        OutlinedButton(
                                            onClick = { selectedProjectForReport = project },
                                            shape = RoundedCornerShape(6.dp),
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = ClaySecondary),
                                            modifier = Modifier.height(32.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp)
                                        ) {
                                            Icon(imageVector = Icons.Default.Share, contentDescription = "Export", modifier = Modifier.size(13.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Export", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }

                                        if (isEvaluating && isManager) {
                                            Button(
                                                onClick = { onApproveProject(project) },
                                                shape = RoundedCornerShape(6.dp),
                                                colors = ButtonDefaults.buttonColors(containerColor = EarthGreenPrimary),
                                                modifier = Modifier.height(32.dp),
                                                contentPadding = PaddingValues(horizontal = 10.dp)
                                            ) {
                                                Icon(imageVector = Icons.Default.Check, contentDescription = "Approve", modifier = Modifier.size(13.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Approve", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }

                                } else {
                                    // No evaluation yet
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                        Text("Pending AI evaluation...", fontSize = 11.sp, color = ClaySecondary, fontWeight = FontWeight.SemiBold)
                                        if (isManager) {
                                            OutlinedButton(
                                                onClick = {
                                                    retryingProjectId = project.id
                                                    onRetryEvaluation(project)
                                                    android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({ retryingProjectId = null }, 18000)
                                                },
                                                enabled = !isRetrying,
                                                shape = RoundedCornerShape(6.dp),
                                                colors = ButtonDefaults.outlinedButtonColors(contentColor = EarthGreenPrimary),
                                                modifier = Modifier.height(30.dp),
                                                contentPadding = PaddingValues(horizontal = 10.dp)
                                            ) {
                                                Icon(imageVector = Icons.Default.Refresh, contentDescription = "Evaluate", modifier = Modifier.size(13.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Evaluate", fontSize = 11.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // ── Floating Action Button ──
        if (isManager && !evaluatingInProgress) {
            FloatingActionButton(
                onClick = { showEvalDialog = true },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp),
                containerColor = EarthGreenPrimary,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "New Idea", modifier = Modifier.size(18.dp))
                    Text("New Idea", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        if (showEvalDialog) {
            EvaluateIdeaDialog(
                onDismiss = { showEvalDialog = false },
                onConfirm = { name, desc, type, scale, unit, budget, loc, soil, water, market, experience, duration ->
                    showEvalDialog = false
                    evaluatingInProgress = true
                    onEvaluateIdea(name, desc, type, scale, unit, budget, loc, soil, water, market, experience, duration)
                    android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                        evaluatingInProgress = false
                    }, 18000)
                }
            )
        }

        // TEXT / EXPORT REPORT SHEET DIALOG
        if (selectedProjectForReport != null) {
            val proj = selectedProjectForReport!!
            val evalReport = generateTextReport(proj, state)
            Dialog(onDismissRequest = { selectedProjectForReport = null }) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .border(1.dp, CardBorderColor, RoundedCornerShape(16.dp))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "📄 Printable Operational Report",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = SlateDark
                            )
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = Color.Gray,
                                modifier = Modifier
                                    .size(20.dp)
                                    .clickable { selectedProjectForReport = null }
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        Column(
                            modifier = Modifier
                                .weight(1f, fill = false)
                                .background(Color(0xFFF8FAFC), RoundedCornerShape(8.dp))
                                .border(1.dp, CardBorderColor, RoundedCornerShape(8.dp))
                                .verticalScroll(rememberScrollState())
                                .padding(12.dp)
                        ) {
                            Text(
                                text = evalReport,
                                fontSize = 10.sp,
                                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                color = SlateDark
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { selectedProjectForReport = null },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Gray)
                            ) {
                                Text(text = "Dismiss", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = {
                                    val sendIntent = Intent().apply {
                                        action = Intent.ACTION_SEND
                                        putExtra(Intent.EXTRA_TEXT, evalReport)
                                        type = "text/plain"
                                    }
                                    val shareIntent = Intent.createChooser(sendIntent, "FarmProjects - Print Report")
                                    context.startActivity(shareIntent)
                                    selectedProjectForReport = null
                                },
                                modifier = Modifier.weight(1.5f),
                                colors = ButtonDefaults.buttonColors(containerColor = EarthGreenPrimary)
                            ) {
                                Icon(imageVector = Icons.Default.Share, contentDescription = "Share", modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(text = "Share & Print", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EvalSection(title: String, content: @Composable () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(title, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = ClaySecondary, letterSpacing = 0.8.sp)
        Spacer(modifier = Modifier.height(3.dp))
        content()
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun InfoChip(label: String, bgColor: Color, textColor: Color) {
    Box(
        modifier = Modifier
            .background(bgColor, RoundedCornerShape(4.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(label, fontSize = 9.sp, color = textColor, fontWeight = FontWeight.SemiBold)
    }
}

fun generateTextReport(project: FarmProject, state: FarmAppState): String {
    val totalCapex = state.budgetItems.filter { it.projectId == project.id && it.costType == CostType.CAPEX }.sumOf { it.amount }
    val totalOpex = state.budgetItems.filter { it.projectId == project.id && it.costType == CostType.OPEX }.sumOf { it.amount }
    val projectLivestock = state.livestockInventories.filter { it.projectId == project.id }
    val projectCrops = state.cropRotations.filter { it.projectId == project.id }

    val report = StringBuilder()
    report.append("=========================================\n")
    report.append("      FARMPROJECTS AGRI REPORT\n")
    report.append("=========================================\n")
    report.append("Project: ${project.name}\n")
    report.append("Created: ${project.createdAt}\n")
    report.append("Status:  ${project.status}\n")
    report.append("Type:    ${project.type}\n")
    report.append("Scale:   ${project.scaleSize} ${project.scaleUnit}\n")
    report.append("Zone:    ${project.location}\n")
    if (project.soilType.isNotBlank()) report.append("Soil:    ${project.soilType}\n")
    if (project.waterSource.isNotBlank()) report.append("Water:   ${project.waterSource}\n")
    if (project.targetMarket.isNotBlank()) report.append("Market:  ${project.targetMarket}\n")
    report.append("-----------------------------------------\n")

    val eval = project.evaluation
    if (eval != null) {
        report.append("ECONOMIC EVALUATION SCORECARD\n")
        report.append("-----------------------------------------\n")
        report.append("Feasibility: ${eval.feasibilityScore}/100\n")
        report.append("Risk Tier:   ${eval.riskTier}\n")
        report.append("Est. ROI:    ${eval.roiPercentage}%\n")
        report.append("Est. CAPEX:  \$${String.format(Locale.getDefault(), "%,.2f", eval.estimatedSetupCost)}\n")
        report.append("Est. OPEX/m: \$${String.format(Locale.getDefault(), "%,.2f", eval.estimatedOperationalCostPerMonth)}\n")
        if (eval.breakEvenMonths > 0) report.append("Break-even:  ${eval.breakEvenMonths} months\n")
        if (eval.paybackPeriodYears > 0) report.append("Payback:     ${eval.paybackPeriodYears} years\n")
        report.append("\n")

        if (eval.marketDemandSummary.isNotBlank()) {
            report.append("MARKET DEMAND:\n${eval.marketDemandSummary}\n")
            if (eval.targetBuyers.isNotEmpty()) report.append("Buyers: ${eval.targetBuyers.joinToString(", ")}\n")
            report.append("\n")
        }
        if (eval.pilotPlanSummary.isNotBlank()) {
            report.append("PILOT PLAN:\n${eval.pilotPlanSummary}\n")
            if (eval.pilotSuccessMetrics.isNotEmpty()) {
                report.append("Track:\n")
                eval.pilotSuccessMetrics.forEach { report.append("  - $it\n") }
            }
            report.append("\n")
        }
        if (eval.phaseBreakdown.isNotEmpty()) {
            report.append("PHASE COST BREAKDOWN:\n")
            eval.phaseBreakdown.forEach { phase ->
                report.append("  ${phase.phaseName} (${phase.duration})\n")
                report.append("    CAPEX: \$${String.format(Locale.getDefault(), "%,.0f", phase.capex)}  OPEX: \$${String.format(Locale.getDefault(), "%,.0f", phase.opex)}  Revenue: \$${String.format(Locale.getDefault(), "%,.0f", phase.expectedRevenue)}\n")
                phase.keyActivities.forEach { report.append("    • $it\n") }
            }
            report.append("\n")
        }
        if (eval.scalabilityVerdict.isNotBlank()) report.append("SCALABILITY:\n${eval.scalabilityVerdict}\n\n")

        report.append("PROS:\n")
        eval.pros.forEach { report.append("  - $it\n") }
        report.append("CONS:\n")
        eval.cons.forEach { report.append("  - $it\n") }
        report.append("\nSTRATEGY:\n${eval.recommendations}\n\n")
        report.append("AGRONOMY DETAIL:\n${eval.aiAdvisoryDetails}\n")
        report.append("-----------------------------------------\n")
    }

    report.append("REALIZED EXPENSES LOG\n")
    report.append("-----------------------------------------\n")
    report.append("Allocated Assets (CAPEX): \$${String.format(Locale.getDefault(), "%,.2f", totalCapex)}\n")
    report.append("Running Operations (OPEX): \$${String.format(Locale.getDefault(), "%,.2f", totalOpex)}\n\n")

    if (projectLivestock.isNotEmpty()) {
        report.append("LIVESTOCK INVENTORY MODELER\n")
        report.append("-----------------------------------------\n")
        projectLivestock.forEach { l ->
            report.append("Breed:   ${l.breed} ${l.species}\n")
            report.append("Count:   ${l.count} heads\n")
            report.append("Feed:    \$${l.feedCostPerUnitPerDay}/day/head\n")
            report.append("Mort.:   ${l.mortalityRatePercent}% adjust.\n")
            report.append("Days:    ${l.daysToMarketReady} to harvest\n")
            report.append("Expected Revenue:  \$${String.format(Locale.getDefault(), "%,.2f", l.expectedRevenue)}\n")
            report.append("Projected Profit:   \$${String.format(Locale.getDefault(), "%,.2f", l.projectedNetProfit)}\n\n")
        }
    }

    if (projectCrops.isNotEmpty()) {
        report.append("CROP ROTATION ACTIVE CYCLES\n")
        report.append("-----------------------------------------\n")
        projectCrops.forEach { c ->
            report.append("Plot:    ${c.fieldName}\n")
            report.append("Crop:    ${c.cropName}\n")
            report.append("Season:  ${c.currentSeason}\n")
            report.append("Harvest: ${c.targetHarvestDate}\n")
            report.append("Soil Health: ${c.soilHealthImpact}\n\n")
        }
    }

    report.append("=========================================\n")
    report.append("Generated via FarmProjects Gemini Suite\n")
    report.append("=========================================\n")
    return report.toString()
}

// LIVESTOCK SCREEN & PROFITABILITY MODELER (Tab 2)
@Composable
fun LivestockScreen(
    state: FarmAppState,
    onAddLivestock: (LivestockInventory) -> Unit,
    onDeleteLivestock: (String) -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }
    val isManager = state.currentRole == UserRole.MANAGER
    val activeProjects = state.projects.filter { it.status == ProjectStatus.ACTIVE }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "🐰 Livestock Inventory Profit Modeler",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = SlateDark
                )
                Text(
                    text = "Per-unit yields, forage feed budgets, and mortality adjustments.",
                    fontSize = 11.sp,
                    color = Color.Gray
                )
            }

            if (isManager && activeProjects.isNotEmpty()) {
                Button(
                    onClick = { showDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = EarthGreenPrimary),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "Add", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "Add Stock", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (state.livestockInventories.isEmpty()) {
            Text(
                text = "No operational livestock modeling logs recorded. Plan a rabbitry or herd layout above.",
                fontSize = 13.sp,
                color = Color.Gray,
                modifier = Modifier.padding(vertical = 32.dp),
                textAlign = TextAlign.Center
            )
        } else {
            state.livestockInventories.forEach { stock ->
                val project = state.projects.find { it.id == stock.projectId }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, CardBorderColor)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "${stock.breed} ${stock.species}",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SlateDark
                                )
                                Text(
                                    text = "Assigned to Project: ${project?.name ?: "General Ops"}",
                                    fontSize = 10.sp,
                                    color = Color.Gray,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            if (isManager) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Delete record",
                                    tint = AlertRed.copy(alpha = 0.7f),
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clickable { onDeleteLivestock(stock.id) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Unified grid displaying the dynamic profit metrics
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            MetricBlock("Original Stock", "${stock.count} heads", SlateDark)
                            MetricBlock("Mortality Rate", "${stock.mortalityRatePercent}%", AlertRed)
                            MetricBlock("Final Yield", "${stock.adjustedFinalCount} market-ready", EarthGreenPrimary)
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(color = CardBorderColor)
                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Total Feed Cost: $${String.format(Locale.getDefault(), "%,.2f", stock.totalFeedCostToMarket)}",
                                    fontSize = 12.sp,
                                    color = ClaySecondary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Gross Revenue: $${String.format(Locale.getDefault(), "%,.2f", stock.expectedRevenue)}",
                                    fontSize = 12.sp,
                                    color = EarthGreenPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .background(EarthGreenLight, RoundedCornerShape(8.dp))
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "Projected Profit",
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = EarthGreenPrimary
                                    )
                                    Text(
                                        text = "+$${String.format(Locale.getDefault(), "%,.0f", stock.projectedNetProfit)}",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = EarthGreenPrimary
                                    )
                                }
                            }
                        }

                        // Canvas-drawn comparative yield bar chart
                        Spacer(modifier = Modifier.height(12.dp))
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(40.dp)
                        ) {
                            val maxVal = maxOf(stock.expectedRevenue, stock.totalFeedCostToMarket, 1.0)
                            val wFeed = (stock.totalFeedCostToMarket / maxVal).toFloat() * size.width
                            val wRev = (stock.expectedRevenue / maxVal).toFloat() * size.width
                            val wProfit = (maxOf(0.0, stock.projectedNetProfit) / maxVal).toFloat() * size.width

                            // Background container
                            drawRoundRect(
                                color = Color(0xFFF8FAFC),
                                size = size,
                                cornerRadius = CornerRadius(4f, 4f)
                            )

                            // 1. Feed Cost Bar
                            drawRoundRect(
                                color = ClaySecondary.copy(alpha = 0.8f),
                                topLeft = Offset(0f, 2.dp.toPx()),
                                size = Size(wFeed, 8.dp.toPx()),
                                cornerRadius = CornerRadius(4f, 4f)
                            )

                            // 2. Gross Revenue Bar
                            drawRoundRect(
                                color = EarthGreenPrimary.copy(alpha = 0.5f),
                                topLeft = Offset(0f, 14.dp.toPx()),
                                size = Size(wRev, 8.dp.toPx()),
                                cornerRadius = CornerRadius(4f, 4f)
                            )

                            // 3. Net Profit Bar
                            drawRoundRect(
                                color = WheatTertiary,
                                topLeft = Offset(0f, 26.dp.toPx()),
                                size = Size(wProfit, 8.dp.toPx()),
                                cornerRadius = CornerRadius(4f, 4f)
                            )
                        }
                        
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            LegendItem("Feed Cost", ClaySecondary)
                            LegendItem("Gross Rev", EarthGreenPrimary.copy(alpha = 0.6f))
                            LegendItem("Net Profit", WheatTertiary)
                        }
                    }
                }
            }
        }

        if (showDialog) {
            AddLivestockDialog(
                activeProjects = activeProjects,
                onDismiss = { showDialog = false },
                onConfirm = { inventory ->
                    onAddLivestock(inventory)
                    showDialog = false
                }
            )
        }
    }
}

@Composable
fun MetricBlock(label: String, value: String, color: Color) {
    Column {
        Text(text = label, fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = value, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = color)
    }
}

@Composable
fun LegendItem(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(6.dp).background(color, CircleShape))
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = label, fontSize = 8.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
    }
}

// CROP ROTATION SCREEN (Tab 3)
@Composable
fun CropRotationScreen(
    state: FarmAppState,
    onAddRotation: (CropRotation) -> Unit,
    onDeleteRotation: (String) -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }
    val isManager = state.currentRole == UserRole.MANAGER
    val activeProjects = state.projects.filter { it.status == ProjectStatus.ACTIVE }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "🌾 Seasonal Crop Rotation Scheduler",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = SlateDark
                )
                Text(
                    text = "Manage land plot sequences, check season-aware planning parameters, and track soil nitrates.",
                    fontSize = 11.sp,
                    color = Color.Gray
                )
            }

            if (isManager && activeProjects.isNotEmpty()) {
                Button(
                    onClick = { showDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = EarthGreenPrimary),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "Schedule", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "Schedule", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Soil legend
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
            border = androidx.compose.foundation.BorderStroke(1.dp, CardBorderColor)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                SoilLegendBlock("Legume Fixers", EarthGreenPrimary, "Nitrogen Enricher")
                SoilLegendBlock("Heavy Feeders", AlertRed, "Nutrient Depleter")
                SoilLegendBlock("Neutral Rooters", ClaySecondary, "Cover / Straw")
            }
        }

        if (state.cropRotations.isEmpty()) {
            Text(
                text = "No crops active in current cycles. Design seasonal farm-wide fields above.",
                fontSize = 13.sp,
                color = Color.Gray,
                modifier = Modifier.padding(vertical = 32.dp),
                textAlign = TextAlign.Center
            )
        } else {
            state.cropRotations.forEach { rotation ->
                val project = state.projects.find { it.id == rotation.projectId }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, CardBorderColor)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column {
                                Text(
                                    text = rotation.fieldName,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SlateDark
                                )
                                Text(
                                    text = "Active Crop: ${rotation.cropName}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = EarthGreenPrimary
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .background(
                                            when (rotation.soilHealthImpact) {
                                                SoilHealthImpact.POSITIVE -> EarthGreenLight
                                                SoilHealthImpact.NEGATIVE -> Color(0xFFFEF2F2)
                                                SoilHealthImpact.NEUTRAL -> ClayLight
                                            },
                                            RoundedCornerShape(8.dp)
                                        )
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = when (rotation.soilHealthImpact) {
                                            SoilHealthImpact.POSITIVE -> "🌱 Soil Fixer"
                                            SoilHealthImpact.NEGATIVE -> "⚠️ Heavy Feeder"
                                            SoilHealthImpact.NEUTRAL -> "Cover Crop"
                                        },
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = when (rotation.soilHealthImpact) {
                                            SoilHealthImpact.POSITIVE -> EarthGreenPrimary
                                            SoilHealthImpact.NEGATIVE -> AlertRed
                                            SoilHealthImpact.NEUTRAL -> ClaySecondary
                                        }
                                    )
                                }

                                if (isManager) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Delete",
                                        tint = AlertRed.copy(alpha = 0.7f),
                                        modifier = Modifier
                                            .size(18.dp)
                                            .clickable { onDeleteRotation(rotation.id) }
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(text = "Season", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                Text(text = rotation.currentSeason.name, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SlateDark)
                            }
                            Column {
                                Text(text = "Planted Date", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                Text(text = rotation.plantingDate, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SlateDark)
                            }
                            Column {
                                Text(text = "Harvest Due", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                Text(text = rotation.targetHarvestDate, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SlateDark)
                            }
                        }

                        if (rotation.notes.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            HorizontalDivider(color = CardBorderColor)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Field Note: ${rotation.notes}",
                                fontSize = 11.sp,
                                color = ClaySecondary,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        if (showDialog) {
            AddRotationDialog(
                activeProjects = activeProjects,
                onDismiss = { showDialog = false },
                onConfirm = { rotation ->
                    onAddRotation(rotation)
                    showDialog = false
                }
            )
        }
    }
}

@Composable
fun SoilLegendBlock(label: String, color: Color, desc: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(10.dp).background(color, CircleShape))
        Spacer(modifier = Modifier.width(6.dp))
        Column {
            Text(text = label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SlateDark)
            Text(text = desc, fontSize = 8.sp, color = Color.Gray)
        }
    }
}

// DIALOGS & FORMS

@Composable
fun AddTaskDialog(
    activeProjects: List<FarmProject>,
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var selectedProjIndex by remember { mutableIntStateOf(0) }
    var expanded by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color.White,
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(text = "Assign New Farm Task", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = SlateDark)

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Task description") },
                    modifier = Modifier.fillMaxWidth()
                )

                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { expanded = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(text = "Project: ${activeProjects[selectedProjIndex].name}", color = SlateDark)
                    }
                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        activeProjects.forEachIndexed { idx, proj ->
                            DropdownMenuItem(
                                text = { Text(proj.name) },
                                onClick = {
                                    selectedProjIndex = idx
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { if (title.isNotBlank()) onConfirm(title, activeProjects[selectedProjIndex].id) },
                        colors = ButtonDefaults.buttonColors(containerColor = EarthGreenPrimary)
                    ) {
                        Text("Assign")
                    }
                }
            }
        }
    }
}

@Composable
fun EvaluateIdeaDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, ProjectType, Double, String, Double, String, String, String, String, String, Int) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var selectedTypeIndex by remember { mutableIntStateOf(0) }
    val types = ProjectType.values()
    var typeExpanded by remember { mutableStateOf(false) }
    var scaleStr by remember { mutableStateOf("") }
    var scaleUnit by remember { mutableStateOf("Acres") }
    var budgetStr by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var soilType by remember { mutableStateOf("") }
    var waterSource by remember { mutableStateOf("") }
    var targetMarket by remember { mutableStateOf("") }
    var priorExperience by remember { mutableStateOf("") }
    var durationStr by remember { mutableStateOf("12") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color.White,
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "🌱 New Idea Evaluation",
                    fontSize = 16.sp, fontWeight = FontWeight.Bold, color = SlateDark
                )
                Text(
                    text = "Answer each question clearly — the more detail you give, the sharper the AI analysis.",
                    fontSize = 11.sp, color = Color.Gray
                )

                // Section: Basic Info
                SectionLabel("WHAT'S THE IDEA?")
                OutlinedTextField(
                    value = name, onValueChange = { name = it },
                    label = { Text("Idea / Project Name *") },
                    placeholder = { Text("e.g. Chilli Farming, Broiler Chickens") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EarthGreenPrimary)
                )
                OutlinedTextField(
                    value = desc, onValueChange = { desc = it },
                    label = { Text("Describe your plan *") },
                    placeholder = { Text("e.g. Grow 1 acre of chillies for local market, harvest every 3 months") },
                    modifier = Modifier.fillMaxWidth(), minLines = 2,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EarthGreenPrimary)
                )

                // Type
                SectionLabel("PROJECT CATEGORY")
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = { typeExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                        Text("Type: ${types[selectedTypeIndex].name}", color = SlateDark)
                    }
                    DropdownMenu(expanded = typeExpanded, onDismissRequest = { typeExpanded = false }) {
                        types.forEachIndexed { index, t ->
                            DropdownMenuItem(
                                text = { Text(t.name) },
                                onClick = { selectedTypeIndex = index; typeExpanded = false }
                            )
                        }
                    }
                }

                // Section: Scale & Location
                SectionLabel("SCALE & LOCATION")
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = scaleStr, onValueChange = { scaleStr = it },
                        label = { Text("Scale (number)") },
                        placeholder = { Text("e.g. 1, 500, 2") },
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EarthGreenPrimary)
                    )
                    OutlinedTextField(
                        value = scaleUnit, onValueChange = { scaleUnit = it },
                        label = { Text("Unit") },
                        placeholder = { Text("Acres / Heads") },
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EarthGreenPrimary)
                    )
                }
                OutlinedTextField(
                    value = location, onValueChange = { location = it },
                    label = { Text("Where is this? (location / plot name)") },
                    placeholder = { Text("e.g. Kwekwe plot, Harare backyard, 5km from Bulawayo") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EarthGreenPrimary)
                )

                // Section: Land & Resources
                SectionLabel("LAND & RESOURCES")
                OutlinedTextField(
                    value = soilType, onValueChange = { soilType = it },
                    label = { Text("Soil type / condition") },
                    placeholder = { Text("e.g. Sandy loam, red clay, virgin land, previously farmed") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EarthGreenPrimary)
                )
                OutlinedTextField(
                    value = waterSource, onValueChange = { waterSource = it },
                    label = { Text("Water source / irrigation") },
                    placeholder = { Text("e.g. Borehole, municipal, rainwater only, river nearby") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EarthGreenPrimary)
                )

                // Section: Market & Experience
                SectionLabel("MARKET & EXPERIENCE")
                OutlinedTextField(
                    value = targetMarket, onValueChange = { targetMarket = it },
                    label = { Text("Who will you sell to?") },
                    placeholder = { Text("e.g. Local market vendors, restaurants, supermarkets, export") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EarthGreenPrimary)
                )
                OutlinedTextField(
                    value = priorExperience, onValueChange = { priorExperience = it },
                    label = { Text("Your experience in this area") },
                    placeholder = { Text("e.g. None, 2 years hobby farming, ran a poultry business before") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EarthGreenPrimary)
                )

                // Section: Budget & Timeline
                SectionLabel("BUDGET & TIMELINE")
                OutlinedTextField(
                    value = budgetStr, onValueChange = { budgetStr = it },
                    label = { Text("Total available budget (USD $)") },
                    placeholder = { Text("e.g. 2000, 15000, 500") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EarthGreenPrimary)
                )
                OutlinedTextField(
                    value = durationStr, onValueChange = { durationStr = it },
                    label = { Text("How many months are you planning for?") },
                    placeholder = { Text("e.g. 6, 12, 24") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EarthGreenPrimary)
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (name.isNotBlank() && desc.isNotBlank()) {
                                onConfirm(
                                    name, desc,
                                    types[selectedTypeIndex],
                                    scaleStr.toDoubleOrNull() ?: 1.0,
                                    scaleUnit,
                                    budgetStr.toDoubleOrNull() ?: 1000.0,
                                    location.ifBlank { "Not specified" },
                                    soilType,
                                    waterSource,
                                    targetMarket,
                                    priorExperience,
                                    durationStr.toIntOrNull() ?: 12
                                )
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EarthGreenPrimary)
                    ) {
                        Text("Run AI Analysis", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        color = ClaySecondary,
        letterSpacing = 1.sp,
        modifier = Modifier.padding(top = 4.dp)
    )
}

@Composable
fun AddLivestockDialog(
    activeProjects: List<FarmProject>,
    onDismiss: () -> Unit,
    onConfirm: (LivestockInventory) -> Unit
) {
    var species by remember { mutableStateOf("Rabbits") }
    var breed by remember { mutableStateOf("New Zealand White") }
    var countStr by remember { mutableStateOf("150") }
    var feedCostStr by remember { mutableStateOf("0.15") }
    var expectedPriceStr by remember { mutableStateOf("25.0") }
    var mortalityStr by remember { mutableStateOf("4.5") }
    var daysStr by remember { mutableStateOf("90") }

    var selectedProjIndex by remember { mutableIntStateOf(0) }
    var projectExpanded by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color.White,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(text = "🐰 Design Breeder Stock & Profit Model", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = SlateDark)

                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = { projectExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                        Text("Project: ${activeProjects[selectedProjIndex].name}", color = SlateDark)
                    }
                    DropdownMenu(expanded = projectExpanded, onDismissRequest = { projectExpanded = false }) {
                        activeProjects.forEachIndexed { index, proj ->
                            DropdownMenuItem(text = { Text(proj.name) }, onClick = { selectedProjIndex = index; projectExpanded = false })
                        }
                    }
                }

                OutlinedTextField(value = species, onValueChange = { species = it }, label = { Text("Species (e.g. Rabbits, Poultry)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = breed, onValueChange = { breed = it }, label = { Text("Breed / Type (e.g. Californian)") }, modifier = Modifier.fillMaxWidth())

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = countStr, onValueChange = { countStr = it }, label = { Text("Stock count") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = feedCostStr, onValueChange = { feedCostStr = it }, label = { Text("Feed/day/unit ($)") }, modifier = Modifier.weight(1f))
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = expectedPriceStr, onValueChange = { expectedPriceStr = it }, label = { Text("Selling price ($)") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = mortalityStr, onValueChange = { mortalityStr = it }, label = { Text("Mortality %") }, modifier = Modifier.weight(1f))
                }

                OutlinedTextField(value = daysStr, onValueChange = { daysStr = it }, label = { Text("Production Days to Harvest") }, modifier = Modifier.fillMaxWidth())

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                            onConfirm(
                                LivestockInventory(
                                    projectId = activeProjects[selectedProjIndex].id,
                                    species = species,
                                    breed = breed,
                                    count = countStr.toIntOrNull() ?: 100,
                                    feedCostPerUnitPerDay = feedCostStr.toDoubleOrNull() ?: 0.1,
                                    expectedSellingPricePerUnit = expectedPriceStr.toDoubleOrNull() ?: 20.0,
                                    mortalityRatePercent = mortalityStr.toDoubleOrNull() ?: 5.0,
                                    daysToMarketReady = daysStr.toIntOrNull() ?: 90,
                                    recordDate = todayStr
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EarthGreenPrimary)
                    ) {
                        Text("Add Modeler")
                    }
                }
            }
        }
    }
}

@Composable
fun AddRotationDialog(
    activeProjects: List<FarmProject>,
    onDismiss: () -> Unit,
    onConfirm: (CropRotation) -> Unit
) {
    var fieldName by remember { mutableStateOf("Plot C1 Legume") }
    var cropName by remember { mutableStateOf("Alfalfa Forage Loop") }
    var selectedSeasonIndex by remember { mutableIntStateOf(0) }
    val seasons = Season.values()
    var seasonExpanded by remember { mutableStateOf(false) }

    var selectedImpactIndex by remember { mutableIntStateOf(0) }
    val impacts = SoilHealthImpact.values()
    var impactExpanded by remember { mutableStateOf(false) }

    var targetHarvestDate by remember { mutableStateOf("2026-09-30") }
    var notes by remember { mutableStateOf("Complementary forage cycle for rabbit feed supply.") }

    var selectedProjIndex by remember { mutableIntStateOf(0) }
    var projectExpanded by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color.White,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(text = "🌾 Schedule Seasonal Crop Rotation", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = SlateDark)

                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = { projectExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                        Text("Project: ${activeProjects[selectedProjIndex].name}", color = SlateDark)
                    }
                    DropdownMenu(expanded = projectExpanded, onDismissRequest = { projectExpanded = false }) {
                        activeProjects.forEachIndexed { index, proj ->
                            DropdownMenuItem(text = { Text(proj.name) }, onClick = { selectedProjIndex = index; projectExpanded = false })
                        }
                    }
                }

                OutlinedTextField(value = fieldName, onValueChange = { fieldName = it }, label = { Text("Field / Plot Name") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = cropName, onValueChange = { cropName = it }, label = { Text("Crop Name") }, modifier = Modifier.fillMaxWidth())

                // Season Dropdown
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = { seasonExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                        Text("Season: ${seasons[selectedSeasonIndex]}", color = SlateDark)
                    }
                    DropdownMenu(expanded = seasonExpanded, onDismissRequest = { seasonExpanded = false }) {
                        seasons.forEachIndexed { index, s ->
                            DropdownMenuItem(text = { Text(s.name) }, onClick = { selectedSeasonIndex = index; seasonExpanded = false })
                        }
                    }
                }

                // Impact Dropdown
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = { impactExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                        Text("Soil Impact: ${impacts[selectedImpactIndex]}", color = SlateDark)
                    }
                    DropdownMenu(expanded = impactExpanded, onDismissRequest = { impactExpanded = false }) {
                        impacts.forEachIndexed { index, imp ->
                            DropdownMenuItem(text = { Text(imp.name) }, onClick = { selectedImpactIndex = index; impactExpanded = false })
                        }
                    }
                }

                OutlinedTextField(value = targetHarvestDate, onValueChange = { targetHarvestDate = it }, label = { Text("Target Harvest Date") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Field Notes / Instructions") }, modifier = Modifier.fillMaxWidth())

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                            onConfirm(
                                CropRotation(
                                    projectId = activeProjects[selectedProjIndex].id,
                                    fieldName = fieldName,
                                    cropName = cropName,
                                    currentSeason = seasons[selectedSeasonIndex],
                                    plantingDate = todayStr,
                                    targetHarvestDate = targetHarvestDate,
                                    soilHealthImpact = impacts[selectedImpactIndex],
                                    notes = notes
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EarthGreenPrimary)
                    ) {
                        Text("Schedule Crop")
                    }
                }
            }
        }
    }
}

@Composable
fun BudgetListManager(
    budgetItems: List<BudgetItem>,
    projects: List<FarmProject>,
    onAddBudgetItem: (BudgetItem) -> Unit,
    onDeleteBudgetItem: (String) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }
    val activeProjects = projects.filter { it.status == ProjectStatus.ACTIVE }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "💸 Live Logged Expenses",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = SlateDark
            )

            if (activeProjects.isNotEmpty()) {
                Text(
                    text = "+ Log Expense",
                    fontSize = 11.sp,
                    color = EarthGreenPrimary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { showAddDialog = true }
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))

        if (budgetItems.isEmpty()) {
            Text(text = "No operational costs entered yet.", fontSize = 11.sp, color = Color.Gray)
        } else {
            budgetItems.take(5).forEach { item ->
                val relatedProj = projects.find { it.id == item.projectId }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.title,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = SlateDark,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${relatedProj?.name ?: "General"} • ${item.category} • ${item.costType}",
                            fontSize = 9.sp,
                            color = Color.Gray
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "$${String.format(Locale.getDefault(), "%,.2f", item.amount)}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (item.costType == CostType.CAPEX) EarthGreenPrimary else ClaySecondary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Delete expense",
                            tint = Color.Gray,
                            modifier = Modifier
                                .size(14.dp)
                                .clickable { onDeleteBudgetItem(item.id) }
                        )
                    }
                }
            }
        }

        if (showAddDialog) {
            AddBudgetItemDialog(
                activeProjects = activeProjects,
                onDismiss = { showAddDialog = false },
                onConfirm = { item ->
                    onAddBudgetItem(item)
                    showAddDialog = false
                }
            )
        }
    }
}

@Composable
fun AddBudgetItemDialog(
    activeProjects: List<FarmProject>,
    onDismiss: () -> Unit,
    onConfirm: (BudgetItem) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var amountStr by remember { mutableStateOf("") }
    var selectedProjIndex by remember { mutableIntStateOf(0) }
    var projectExpanded by remember { mutableStateOf(false) }

    var costTypeIndex by remember { mutableIntStateOf(0) }
    val costTypes = CostType.values()
    var costTypeExpanded by remember { mutableStateOf(false) }

    var categoryIndex by remember { mutableIntStateOf(0) }
    val categories = CostCategory.values()
    var categoryExpanded by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color.White,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(text = "💸 Log Farm Operational Expense", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = SlateDark)

                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = { projectExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                        Text("Project: ${activeProjects[selectedProjIndex].name}", color = SlateDark)
                    }
                    DropdownMenu(expanded = projectExpanded, onDismissRequest = { projectExpanded = false }) {
                        activeProjects.forEachIndexed { index, proj ->
                            DropdownMenuItem(text = { Text(proj.name) }, onClick = { selectedProjIndex = index; projectExpanded = false })
                        }
                    }
                }

                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Expense Title (e.g. Alfalfa Clover seed purchase)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = amountStr, onValueChange = { amountStr = it }, label = { Text("Cost Amount ($)") }, modifier = Modifier.fillMaxWidth())

                // Cost Type dropdown
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = { costTypeExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                        Text("Type: ${costTypes[costTypeIndex]}", color = SlateDark)
                    }
                    DropdownMenu(expanded = costTypeExpanded, onDismissRequest = { costTypeExpanded = false }) {
                        costTypes.forEachIndexed { index, t ->
                            DropdownMenuItem(text = { Text(t.name) }, onClick = { costTypeIndex = index; costTypeExpanded = false })
                        }
                    }
                }

                // Category dropdown
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = { categoryExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                        Text("Category: ${categories[categoryIndex]}", color = SlateDark)
                    }
                    DropdownMenu(expanded = categoryExpanded, onDismissRequest = { categoryExpanded = false }) {
                        categories.forEachIndexed { index, cat ->
                            DropdownMenuItem(text = { Text(cat.name) }, onClick = { categoryIndex = index; categoryExpanded = false })
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (title.isNotBlank() && amountStr.toDoubleOrNull() != null) {
                                val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                                onConfirm(
                                    BudgetItem(
                                        projectId = activeProjects[selectedProjIndex].id,
                                        title = title,
                                        amount = amountStr.toDoubleOrNull() ?: 0.0,
                                        costType = costTypes[costTypeIndex],
                                        category = categories[categoryIndex],
                                        date = todayStr
                                    )
                                )
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EarthGreenPrimary)
                    ) {
                        Text("Log Spend")
                    }
                }
            }
        }
    }
}

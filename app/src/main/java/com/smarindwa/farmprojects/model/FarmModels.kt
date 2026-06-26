package com.smarindwa.farmprojects.model

import com.squareup.moshi.JsonClass
import java.util.UUID

enum class ProjectType {
    CROP,
    LIVESTOCK,
    MIXED
}

enum class ProjectStatus {
    EVALUATING,
    PLANNING,
    ACTIVE,
    COMPLETED
}

enum class CostType {
    CAPEX, // Capital expenditures
    OPEX   // Operational expenditures
}

enum class CostCategory {
    LAND,
    EQUIPMENT,
    INFRASTRUCTURE,
    SEED_PLANT,
    FEED,
    ANIMAL_STOCK,
    LABOR,
    FERTILIZER_PEST,
    WATER_UTILITIES,
    MISCELLANEOUS
}

enum class Season {
    SPRING,
    SUMMER,
    AUTUMN,
    WINTER
}

enum class SoilHealthImpact {
    POSITIVE, // e.g. Legumes adding nitrogen
    NEUTRAL,
    NEGATIVE  // e.g. heavy feeders depleting nutrients
}

enum class UserRole {
    MANAGER,      // Can edit budgets, project settings, view ROI
    FIELD_WORKER  // Can view tasks, mark completed, view weather & crop info
}

@JsonClass(generateAdapter = true)
data class PhaseCosting(
    val phaseName: String = "",          // e.g. "Phase 1: Pilot (Month 1-3)"
    val duration: String = "",           // e.g. "3 months"
    val capex: Double = 0.0,
    val opex: Double = 0.0,
    val keyActivities: List<String> = emptyList(),
    val expectedRevenue: Double = 0.0
)

@JsonClass(generateAdapter = true)
data class IdeaEvaluation(
    val feasibilityScore: Int = 0,
    val roiPercentage: Double = 0.0,
    val estimatedSetupCost: Double = 0.0,
    val estimatedOperationalCostPerMonth: Double = 0.0,
    val breakEvenMonths: Int = 0,
    val paybackPeriodYears: Double = 0.0,
    val riskTier: String = "MEDIUM",          // LOW / MEDIUM / HIGH
    val marketDemandSummary: String = "",      // real market insight
    val targetBuyers: List<String> = emptyList(), // e.g. wholesalers, restaurants, export
    val pilotPlanSummary: String = "",         // e.g. "Start 1 acre for 3 months, track X"
    val pilotSuccessMetrics: List<String> = emptyList(), // what to measure in pilot
    val scalabilityVerdict: String = "",       // can this scale? why?
    val phaseBreakdown: List<PhaseCosting> = emptyList(),
    val pros: List<String> = emptyList(),
    val cons: List<String> = emptyList(),
    val recommendations: String = "",
    val aiAdvisoryDetails: String = "",
    val generatedAt: String = ""
)

@JsonClass(generateAdapter = true)
data class FarmProject(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val description: String,
    val type: ProjectType,
    val scaleSize: Double,
    val scaleUnit: String,
    val status: ProjectStatus = ProjectStatus.EVALUATING,
    val location: String = "Farm Main Zone",
    // Extended intake fields
    val soilType: String = "",
    val waterSource: String = "",
    val targetMarket: String = "",
    val priorExperience: String = "",
    val projectDurationMonths: Int = 12,
    val evaluation: IdeaEvaluation? = null,
    val createdAt: String = ""
)

@JsonClass(generateAdapter = true)
data class BudgetItem(
    val id: String = UUID.randomUUID().toString(),
    val projectId: String,
    val title: String,
    val amount: Double,
    val costType: CostType,
    val category: CostCategory,
    val date: String,
    val recordedBy: String = "Manager"
)

@JsonClass(generateAdapter = true)
data class LivestockInventory(
    val id: String = UUID.randomUUID().toString(),
    val projectId: String,
    val species: String, // e.g. "Rabbits", "Poultry", "Sheep"
    val breed: String,   // e.g. "New Zealand White"
    val count: Int,
    val feedCostPerUnitPerDay: Double, // feed costs
    val expectedSellingPricePerUnit: Double,
    val mortalityRatePercent: Double, // mortality rate adjustments
    val daysToMarketReady: Int, // production cycle length
    val recordDate: String
) {
    // Profit modeling computations
    val totalFeedCostToMarket: Double
        get() = count * feedCostPerUnitPerDay * daysToMarketReady
    
    val adjustedFinalCount: Int
        get() = (count * (1.0 - (mortalityRatePercent / 100.0))).toInt()
        
    val expectedRevenue: Double
        get() = adjustedFinalCount * expectedSellingPricePerUnit
        
    val projectedNetProfit: Double
        get() = expectedRevenue - totalFeedCostToMarket
}

@JsonClass(generateAdapter = true)
data class CropRotation(
    val id: String = UUID.randomUUID().toString(),
    val projectId: String,
    val fieldName: String,
    val cropName: String,
    val currentSeason: Season,
    val plantingDate: String,
    val targetHarvestDate: String,
    val soilHealthImpact: SoilHealthImpact,
    val notes: String = ""
)

@JsonClass(generateAdapter = true)
data class WeatherForecast(
    val temperature: Double = 22.0,
    val humidity: Int = 65,
    val condition: String = "Partly Cloudy",
    val windSpeedKmh: Double = 12.0,
    val agronomistAdvisory: String = "Excellent conditions for topsoil tilling. Delay nitrogen spraying if afternoon winds exceed 15km/h."
)

@JsonClass(generateAdapter = true)
data class TaskItem(
    val id: String = UUID.randomUUID().toString(),
    val projectId: String,
    val title: String,
    val assignedRole: UserRole = UserRole.FIELD_WORKER,
    val isCompleted: Boolean = false,
    val dueDate: String,
    val completedBy: String? = null
)

@JsonClass(generateAdapter = true)
data class FarmAppState(
    val projects: List<FarmProject> = emptyList(),
    val budgetItems: List<BudgetItem> = emptyList(),
    val livestockInventories: List<LivestockInventory> = emptyList(),
    val cropRotations: List<CropRotation> = emptyList(),
    val weather: WeatherForecast = WeatherForecast(),
    val tasks: List<TaskItem> = emptyList(),
    val currentRole: UserRole = UserRole.MANAGER
)

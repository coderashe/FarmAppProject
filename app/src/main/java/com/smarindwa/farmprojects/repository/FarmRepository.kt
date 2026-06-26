package com.smarindwa.farmprojects.repository

import android.content.Context
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.generationConfig
import com.smarindwa.farmprojects.model.BudgetItem
import com.smarindwa.farmprojects.model.CostCategory
import com.smarindwa.farmprojects.model.CostType
import com.smarindwa.farmprojects.model.CropRotation
import com.smarindwa.farmprojects.model.FarmAppState
import com.smarindwa.farmprojects.model.FarmProject
import com.smarindwa.farmprojects.model.IdeaEvaluation
import com.smarindwa.farmprojects.model.LivestockInventory
import com.smarindwa.farmprojects.model.ProjectStatus
import com.smarindwa.farmprojects.model.ProjectType
import com.smarindwa.farmprojects.model.Season
import com.smarindwa.farmprojects.model.SoilHealthImpact
import com.smarindwa.farmprojects.model.TaskItem
import com.smarindwa.farmprojects.model.UserRole
import com.smarindwa.farmprojects.model.WeatherForecast
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class FarmRepository(private val context: Context) {
    private val TAG = "FarmRepository"
    private val FILE_NAME = "farm_projects_state_v2.json"

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val adapter = moshi.adapter(FarmAppState::class.java)

    private val _state = MutableStateFlow(FarmAppState())
    val state: StateFlow<FarmAppState> = _state.asStateFlow()

    init {
        loadState()
    }

    private fun loadState() {
        try {
            val file = File(context.filesDir, FILE_NAME)
            if (file.exists()) {
                val json = file.readText()
                val loadedState = adapter.fromJson(json)
                if (loadedState != null) {
                    // Sanitize: ensure no null lists slip through from old schema
                    val sanitized = loadedState.copy(
                        projects = loadedState.projects.map { p ->
                            p.copy(
                                evaluation = p.evaluation?.copy(
                                    pros = p.evaluation.pros.orEmpty(),
                                    cons = p.evaluation.cons.orEmpty(),
                                    targetBuyers = p.evaluation.targetBuyers.orEmpty(),
                                    pilotSuccessMetrics = p.evaluation.pilotSuccessMetrics.orEmpty(),
                                    phaseBreakdown = p.evaluation.phaseBreakdown.orEmpty(),
                                    riskTier = p.evaluation.riskTier.ifBlank { "MEDIUM" },
                                    marketDemandSummary = p.evaluation.marketDemandSummary.orEmpty(),
                                    pilotPlanSummary = p.evaluation.pilotPlanSummary.orEmpty(),
                                    scalabilityVerdict = p.evaluation.scalabilityVerdict.orEmpty()
                                )
                            )
                        }
                    )
                    _state.value = sanitized
                    Log.d(TAG, "State loaded with ${sanitized.projects.size} projects")
                    return
                }
            }
            initializeSeedData()
        } catch (e: Exception) {
            Log.e(TAG, "Error loading state, resetting: ${e.message}")
            initializeSeedData()
        }
    }

    private fun saveState() {
        try {
            val file = File(context.filesDir, FILE_NAME)
            val json = adapter.toJson(_state.value)
            file.writeText(json)
            Log.d(TAG, "State saved successfully")
        } catch (e: Exception) {
            Log.e(TAG, "Error saving state: ${e.message}")
        }
    }

    private fun initializeSeedData() {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val todayStr = dateFormat.format(Date())

        // 1. Hills Rabbitry Project
        val rabbitProjId = UUID.randomUUID().toString()
        val rabbitProject = FarmProject(
            id = rabbitProjId,
            name = "Hilltop Rabbitry Ops",
            description = "High-protein commercial rabbit farming focusing on breeding New Zealand Whites. Self-sustaining model integrating alfalfa clover crop loops.",
            type = ProjectType.LIVESTOCK,
            scaleSize = 250.0,
            scaleUnit = "Breeders",
            status = ProjectStatus.ACTIVE,
            location = "East Barn A & Clover Field C",
            createdAt = todayStr,
            evaluation = IdeaEvaluation(
                feasibilityScore = 88,
                roiPercentage = 26.4,
                estimatedSetupCost = 12500.0,
                estimatedOperationalCostPerMonth = 1100.0,
                pros = listOf(
                    "Extremely fast breeding cycle (31 days)",
                    "High meat-to-bone ratio and organic value",
                    "Integrated manure for soil enrichment"
                ),
                cons = listOf(
                    "Highly sensitive to heat waves above 32C",
                    "Sore hocks and pasteurellosis risk if humidity spikes"
                ),
                recommendations = "Ensure heavy cross-ventilation in East Barn. Plant a solid perimeter alfalfa loop for complementary forage yield.",
                aiAdvisoryDetails = "Gemini AI Agronomist Assessment: The Hilltop location is highly viable. High local clover availability decreases commercial feed costs by 20%. Maintain buck-to-doe ratio at 1:8. Feed pellets must exceed 16% protein content for active breeding cycles.",
                generatedAt = todayStr
            )
        )

        // 2. Sunny Valley Corn Rotation Project
        val cornProjId = UUID.randomUUID().toString()
        val cornProject = FarmProject(
            id = cornProjId,
            name = "Sunny Valley Cornfields",
            description = "Large-scale sweetcorn farming incorporating organic crop rotation cycles to replenish nitrogen and boost organic yield metrics.",
            type = ProjectType.CROP,
            scaleSize = 12.0,
            scaleUnit = "Hectares",
            status = ProjectStatus.ACTIVE,
            location = "South Valley Plot B",
            createdAt = todayStr,
            evaluation = IdeaEvaluation(
                feasibilityScore = 82,
                roiPercentage = 16.8,
                estimatedSetupCost = 22000.0,
                estimatedOperationalCostPerMonth = 1800.0,
                pros = listOf(
                    "Extremely stable market demand",
                    "Mechanized planting and harvesting lowers labor expense"
                ),
                cons = listOf("High nitrogen feeders", "Vulnerable to early season droughts"),
                recommendations = "Strict crop rotation mandatory. Rotate Corn with legumes (Alfalfa or Soybean) every 1-2 seasons.",
                aiAdvisoryDetails = "Gemini AI Soil Analysis: South Valley Plot B contains sandy-clay-loam with organic carbon at 1.8%. Rotate with soybeans during Summer to raise active nitrates. Irrigate at 2.5cm weekly under early sprout conditions.",
                generatedAt = todayStr
            )
        )

        // Seed Budgets
        val budgets = listOf(
            BudgetItem(
                projectId = rabbitProjId,
                title = "Barn Vent and Cage Construction",
                amount = 8500.0,
                costType = CostType.CAPEX,
                category = CostCategory.INFRASTRUCTURE,
                date = todayStr
            ),
            BudgetItem(
                projectId = rabbitProjId,
                title = "Breeder Stock Purchase (50 Does, 10 Bucks)",
                amount = 2400.0,
                costType = CostType.CAPEX,
                category = CostCategory.ANIMAL_STOCK,
                date = todayStr
            ),
            BudgetItem(
                projectId = rabbitProjId,
                title = "Monthly High-Protein Pellet Supply",
                amount = 450.0,
                costType = CostType.OPEX,
                category = CostCategory.FEED,
                date = todayStr
            ),
            BudgetItem(
                projectId = rabbitProjId,
                title = "Veterinary Dewormers & Probiotics",
                amount = 120.0,
                costType = CostType.OPEX,
                category = CostCategory.MISCELLANEOUS,
                date = todayStr
            ),

            BudgetItem(
                projectId = cornProjId,
                title = "John Deere Seed Sower Rental",
                amount = 3500.0,
                costType = CostType.CAPEX,
                category = CostCategory.EQUIPMENT,
                date = todayStr
            ),
            BudgetItem(
                projectId = cornProjId,
                title = "Organic Sweetcorn Seed (Premium Hybrid)",
                amount = 1800.0,
                costType = CostType.CAPEX,
                category = CostCategory.SEED_PLANT,
                date = todayStr
            ),
            BudgetItem(
                projectId = cornProjId,
                title = "Water Well Pump Repair",
                amount = 1200.0,
                costType = CostType.CAPEX,
                category = CostCategory.INFRASTRUCTURE,
                date = todayStr
            ),
            BudgetItem(
                projectId = cornProjId,
                title = "Nitrogen-Fixing Organic Fertilizer",
                amount = 600.0,
                costType = CostType.OPEX,
                category = CostCategory.FERTILIZER_PEST,
                date = todayStr
            )
        )

        // Seed Livestock
        val livestock = listOf(
            LivestockInventory(
                projectId = rabbitProjId,
                species = "Rabbits",
                breed = "New Zealand White",
                count = 120,
                feedCostPerUnitPerDay = 0.12,
                expectedSellingPricePerUnit = 22.0,
                mortalityRatePercent = 4.5, // adjusts output
                daysToMarketReady = 90,
                recordDate = todayStr
            )
        )

        // Seed Crop Rotations
        val rotations = listOf(
            CropRotation(
                projectId = cornProjId,
                fieldName = "Valley Plot B1",
                cropName = "Premium Sweetcorn",
                currentSeason = Season.SPRING,
                plantingDate = todayStr,
                targetHarvestDate = "2026-09-20",
                soilHealthImpact = SoilHealthImpact.NEGATIVE, // Heavy feeder
                notes = "Pre-treated with organic compost. Corn is a heavy feeder - monitor soil nitrogen closely."
            ),
            CropRotation(
                projectId = cornProjId,
                fieldName = "Valley Plot B2",
                cropName = "Soybeans (Nitrogen Fixer)",
                currentSeason = Season.SPRING,
                plantingDate = todayStr,
                targetHarvestDate = "2026-08-15",
                soilHealthImpact = SoilHealthImpact.POSITIVE, // Replenishes nitrogen
                notes = "Double-crop strategy to replenish nitrogen levels before the Fall tilling cycle."
            )
        )

        // Seed Tasks
        val tasks = listOf(
            TaskItem(
                projectId = rabbitProjId,
                title = "Refill Barn Vent Water Cooling Pads",
                dueDate = todayStr,
                isCompleted = false
            ),
            TaskItem(
                projectId = rabbitProjId,
                title = "Sort rabbit weaning litters",
                dueDate = todayStr,
                isCompleted = true,
                completedBy = "Field Worker"
            ),
            TaskItem(
                projectId = cornProjId,
                title = "Soil pH testing in Plot B2",
                dueDate = todayStr,
                isCompleted = false
            ),
            TaskItem(
                projectId = cornProjId,
                title = "Clean irrigation nozzle spray blocks",
                dueDate = todayStr,
                isCompleted = false
            )
        )

        val weather = WeatherForecast(
            temperature = 26.5,
            humidity = 58,
            condition = "Mostly Sunny",
            windSpeedKmh = 14.5,
            agronomistAdvisory = "Gemini Agronomist Advisory: Sweetcorn transpiration is peaking; maintain optimal soil moisture. Rabbit barns require cooling fans active as temperature exceeds 25C. Sore hock check recommended due to minor relative humidity increase."
        )

        _state.value = FarmAppState(
            projects = listOf(
                rabbitProject,
                rabbitProject.copy(
                    id = UUID.randomUUID().toString(),
                    name = "Rabbit Colony Expansion Idea",
                    status = ProjectStatus.EVALUATING,
                    evaluation = null
                )
            ),
            budgetItems = budgets,
            livestockInventories = livestock,
            cropRotations = rotations,
            weather = weather,
            tasks = tasks,
            currentRole = UserRole.MANAGER
        )
        saveState()
    }

    // STATE MODIFICATION METHODS

    fun setRole(role: UserRole) {
        _state.value = _state.value.copy(currentRole = role)
        saveState()
    }

    fun addProject(project: FarmProject) {
        _state.value = _state.value.copy(projects = _state.value.projects + project)
        saveState()
    }

    fun updateProject(updatedProject: FarmProject) {
        _state.value = _state.value.copy(
            projects = _state.value.projects.map { if (it.id == updatedProject.id) updatedProject else it }
        )
        saveState()
    }

    fun deleteProject(projectId: String) {
        _state.value = _state.value.copy(
            projects = _state.value.projects.filter { it.id != projectId },
            budgetItems = _state.value.budgetItems.filter { it.projectId != projectId },
            livestockInventories = _state.value.livestockInventories.filter { it.projectId != projectId },
            cropRotations = _state.value.cropRotations.filter { it.projectId != projectId },
            tasks = _state.value.tasks.filter { it.projectId != projectId }
        )
        saveState()
    }

    fun addBudgetItem(item: BudgetItem) {
        _state.value = _state.value.copy(budgetItems = _state.value.budgetItems + item)
        saveState()
    }

    fun deleteBudgetItem(itemId: String) {
        _state.value =
            _state.value.copy(budgetItems = _state.value.budgetItems.filter { it.id != itemId })
        saveState()
    }

    fun addLivestockRecord(record: LivestockInventory) {
        _state.value =
            _state.value.copy(livestockInventories = _state.value.livestockInventories + record)
        saveState()
    }

    fun deleteLivestockRecord(recordId: String) {
        _state.value =
            _state.value.copy(livestockInventories = _state.value.livestockInventories.filter { it.id != recordId })
        saveState()
    }

    fun addCropRotation(rotation: CropRotation) {
        _state.value = _state.value.copy(cropRotations = _state.value.cropRotations + rotation)
        saveState()
    }

    fun deleteCropRotation(rotationId: String) {
        _state.value =
            _state.value.copy(cropRotations = _state.value.cropRotations.filter { it.id != rotationId })
        saveState()
    }

    fun addTask(task: TaskItem) {
        _state.value = _state.value.copy(tasks = _state.value.tasks + task)
        saveState()
    }

    fun toggleTask(taskId: String, userName: String?) {
        _state.value = _state.value.copy(
            tasks = _state.value.tasks.map {
                if (it.id == taskId) {
                    it.copy(
                        isCompleted = !it.isCompleted,
                        completedBy = if (!it.isCompleted) userName else null
                    )
                } else it
            }
        )
        saveState()
    }

    fun deleteTask(taskId: String) {
        _state.value = _state.value.copy(tasks = _state.value.tasks.filter { it.id != taskId })
        saveState()
    }

    // AI GEMINI INTEGRATION METHODS
    // Uses Firebase AI SDK - no API key needed, authenticated via google-services.json

    private val generativeModel by lazy {
        Firebase.ai(backend = GenerativeBackend.googleAI())
            .generativeModel(
                modelName = "gemini-2.5-flash",
                generationConfig = generationConfig { temperature = 0.2f }
            )
    }

    private val weatherModel by lazy {
        Firebase.ai(backend = GenerativeBackend.googleAI())
            .generativeModel(
                modelName = "gemini-2.5-flash",
                generationConfig = generationConfig { temperature = 0.5f }
            )
    }

    suspend fun retryEvaluation(project: FarmProject): FarmProject {
        // Remove old entry first so the new evaluation replaces it cleanly
        deleteProject(project.id)
        return evaluateNewIdea(
            name = project.name,
            description = project.description,
            type = project.type,
            scale = project.scaleSize,
            unit = project.scaleUnit,
            budget = project.evaluation?.estimatedSetupCost ?: 1000.0,
            location = project.location,
            soilType = project.soilType,
            waterSource = project.waterSource,
            targetMarket = project.targetMarket,
            priorExperience = project.priorExperience,
            durationMonths = project.projectDurationMonths
        )
    }

    suspend fun evaluateNewIdea(
        name: String,
        description: String,
        type: ProjectType,
        scale: Double,
        unit: String,
        budget: Double,
        location: String,
        soilType: String = "",
        waterSource: String = "",
        targetMarket: String = "",
        priorExperience: String = "",
        durationMonths: Int = 12
    ): FarmProject = withContext(Dispatchers.IO) {
        val systemPrompt = """
            You are a senior agricultural economist, agronomist, and market analyst.
            A farmer wants to evaluate the following business idea. Give a deep, honest, actionable analysis.

            === PROJECT INTAKE ===
            Idea Name: $name
            Description: $description
            Type: $type
            Planned Scale: $scale $unit
            Location / Zone: $location
            Soil Type: ${soilType.ifBlank { "Unknown" }}
            Water Source: ${waterSource.ifBlank { "Unknown" }}
            Target Market: ${targetMarket.ifBlank { "General local market" }}
            Prior Experience: ${priorExperience.ifBlank { "None stated" }}
            Available Budget: $$budget
            Planned Duration: $durationMonths months

            Return ONLY a raw JSON object (no markdown, no backticks). Match this schema EXACTLY:

            {
              "feasibilityScore": integer 0-100,
              "roiPercentage": float,
              "estimatedSetupCost": float,
              "estimatedOperationalCostPerMonth": float,
              "breakEvenMonths": integer,
              "paybackPeriodYears": float,
              "riskTier": "LOW" or "MEDIUM" or "HIGH",
              "marketDemandSummary": "2-3 sentences on real market demand, pricing, competitors",
              "targetBuyers": ["buyer type 1", "buyer type 2", "buyer type 3"],
              "pilotPlanSummary": "Specific pilot: exact scale to start, duration, what to test and why",
              "pilotSuccessMetrics": ["metric 1", "metric 2", "metric 3"],
              "scalabilityVerdict": "Honest verdict: can this scale, at what point, what is needed",
              "phaseBreakdown": [
                {"phaseName": "Phase 1: Pilot", "duration": "Month 1-3", "capex": float, "opex": float, "keyActivities": ["act1", "act2"], "expectedRevenue": float},
                {"phaseName": "Phase 2: Growth", "duration": "Month 4-9", "capex": float, "opex": float, "keyActivities": ["act1", "act2"], "expectedRevenue": float},
                {"phaseName": "Phase 3: Scale", "duration": "Month 10-12", "capex": float, "opex": float, "keyActivities": ["act1", "act2"], "expectedRevenue": float}
              ],
              "pros": ["benefit 1", "benefit 2", "benefit 3"],
              "cons": ["risk 1", "risk 2", "risk 3"],
              "recommendations": "2-3 sentence top strategic advice",
              "aiAdvisoryDetails": "Detailed agronomist note: climate, soil prep, inputs, pest management, harvest intervals, cross-business opportunities"
            }
        """.trimIndent()

        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

        try {
            val response = generativeModel.generateContent(systemPrompt)
            val text = response.text ?: throw Exception("Null response from Firebase AI")
            Log.d(TAG, "Firebase AI Raw Response: $text")

            val moshiEvalAdapter = moshi.adapter(IdeaEvaluation::class.java)
            val cleanJson = text.trim()
                .removePrefix("```json").removePrefix("```")
                .removeSuffix("```").trim()

            val evaluation = moshiEvalAdapter.fromJson(cleanJson)
                ?: throw Exception("JSON parse returned null")
            val updatedEval = evaluation.copy(generatedAt = dateFormat.format(Date()))

            val newProj = FarmProject(
                name = name, description = description, type = type,
                scaleSize = scale, scaleUnit = unit,
                status = ProjectStatus.PLANNING,
                location = location,
                soilType = soilType, waterSource = waterSource,
                targetMarket = targetMarket, priorExperience = priorExperience,
                projectDurationMonths = durationMonths,
                evaluation = updatedEval,
                createdAt = dateFormat.format(Date())
            )
            addProject(newProj)
            newProj
        } catch (e: Exception) {
            Log.e(TAG, "Firebase AI evaluation failed: ${e.message}", e)
            val tempEval = IdeaEvaluation(
                feasibilityScore = 78, roiPercentage = 15.4,
                estimatedSetupCost = budget * 0.9,
                estimatedOperationalCostPerMonth = budget * 0.05,
                breakEvenMonths = 8, paybackPeriodYears = 1.5,
                riskTier = "MEDIUM",
                marketDemandSummary = "AI unavailable. Manual market research required.",
                targetBuyers = listOf("Local market", "Wholesalers"),
                pilotPlanSummary = "Start small scale pilot to validate core assumptions before full investment.",
                pilotSuccessMetrics = listOf("Track yield per unit area", "Monitor weekly costs", "Record actual selling price"),
                scalabilityVerdict = "Evaluate scalability after completing the pilot phase.",
                phaseBreakdown = emptyList(),
                pros = listOf("Stable climate in $location", "Efficient land use for $type", "Growing demand"),
                cons = listOf("Market price volatility", "Pest and disease risks", "Capital intensive setup"),
                recommendations = "Run a small pilot first before committing full budget.",
                aiAdvisoryDetails = "AI unavailable: ${e.localizedMessage}",
                generatedAt = dateFormat.format(Date())
            )
            val newProj = FarmProject(
                name = name, description = description, type = type,
                scaleSize = scale, scaleUnit = unit,
                status = ProjectStatus.EVALUATING,
                location = location,
                soilType = soilType, waterSource = waterSource,
                targetMarket = targetMarket, priorExperience = priorExperience,
                projectDurationMonths = durationMonths,
                evaluation = tempEval,
                createdAt = dateFormat.format(Date())
            )
            addProject(newProj)
            newProj
        }
    }

    suspend fun refreshWeatherAdvisory(location: String) = withContext(Dispatchers.IO) {
        val randomTemp = (180..290).random() / 10.0
        val randomHumidity = (50..85).random()
        val randomCondition =
            listOf("Partly Cloudy", "Mostly Sunny", "Scattered Showers", "Windy", "Sunny").random()
        val randomWind = (50..220).random() / 10.0

        val cropsList = _state.value.cropRotations.map { it.cropName }.distinct().joinToString()
        val livestockList =
            _state.value.livestockInventories.map { it.species }.distinct().joinToString()

        val advisoryText = try {
            val prompt = """
                You are a senior agronomist. Location: $location.
                Weather: ${randomTemp}C, ${randomHumidity}% humidity, $randomCondition, wind ${randomWind}km/h.
                Active Crops: $cropsList. Active Livestock: $livestockList.
                Write a concise 2-sentence practical advisory. No markdown. Max 50 words.
            """.trimIndent()
            weatherModel.generateContent(prompt).text?.trim()
                ?: "Conditions normal. Monitor livestock hydration and soil moisture."
        } catch (e: Exception) {
            Log.e(TAG, "Weather advisory failed: ${e.message}")
            "Maintain active cooling for livestock. Ensure adequate soil moisture for crops."
        }

        _state.value = _state.value.copy(
            weather = WeatherForecast(
                temperature = randomTemp, humidity = randomHumidity,
                condition = randomCondition, windSpeedKmh = randomWind,
                agronomistAdvisory = advisoryText
            )
        )
        saveState()
    }
}

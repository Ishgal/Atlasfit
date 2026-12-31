package com.atlasfit.app

import android.os.Bundle
import android.app.AppOpsManager
import android.content.Intent
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.atlasfit.app.ui.home.WATER_GOAL_ML
import com.atlasfit.app.ui.home.HomeScreen
import com.atlasfit.app.ui.onboarding.OnboardingScreen
import com.atlasfit.app.ui.theme.AtlasfitTheme
import com.atlasfit.app.data.ai.AiPlan
import com.atlasfit.app.data.ai.GeminiRepository
import com.atlasfit.app.data.local.entity.MedicationEntity
import com.atlasfit.app.data.local.entity.MedicationScheduleEntity
import com.atlasfit.app.data.local.entity.WaterLogEntity
import com.atlasfit.app.data.local.entity.GroceryItemEntity
import com.atlasfit.app.data.local.entity.SleepSessionEntity
import com.atlasfit.app.data.local.entity.AiPlanCacheEntity
import com.atlasfit.app.data.notifications.MedicationAlarmScheduler
import com.atlasfit.app.ui.home.MedicationDraft
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.time.LocalDate

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val repository = (application as AtlasfitApplication).repository
        val gemini = GeminiRepository()
        val prefs = getSharedPreferences("atlasfit", MODE_PRIVATE)

        setContent {
            AtlasfitTheme {
                // null = todavía leyendo la base de datos; evita que el registro parpadee.
                val profileState by remember { repository.profile.map { listOf(it) } }
                    .collectAsState(initial = null)
                val conditionsState by repository.observeConditions(1)
                    .collectAsState(initial = null)
                val medicationsState by repository.observeMedications(1)
                    .collectAsState(initial = emptyList())
                val marketStart = LocalDate.now().toEpochDay()
                val groceryState by repository.observeGrocery(1, marketStart)
                    .collectAsState(initial = emptyList())
                val sleepSessionsState by repository.observeSleepSessions(1)
                    .collectAsState(initial = emptyList())
                val nightUsageState by repository.observeNightUsage(1)
                    .collectAsState(initial = emptyList())
                val todayEpochDay = LocalDate.now().toEpochDay()
                val waterState by repository.observeWaterTotal(1, todayEpochDay)
                    .collectAsState(initial = 0)
                val scope = rememberCoroutineScope()
                val notificationPermission = rememberLauncherForActivityResult(
                    ActivityResultContracts.RequestPermission(),
                ) {}
                // El acceso de uso ya no se exige al abrir: se ofrece en la pantalla Hoy.
                var hasUsageAccess by remember { mutableStateOf(true) }
                LifecycleResumeEffect(Unit) {
                    val mode = getSystemService(AppOpsManager::class.java).checkOpNoThrow(
                        AppOpsManager.OPSTR_GET_USAGE_STATS,
                        android.os.Process.myUid(),
                        packageName,
                    )
                    hasUsageAccess = mode == AppOpsManager.MODE_ALLOWED
                    onPauseOrDispose {}
                }
                val waterGoalDays by remember { repository.observeWaterGoalDays(1, WATER_GOAL_ML) }
                    .collectAsState(initial = emptyList())
                val loaded = profileState
                var aiPlan by remember { mutableStateOf<AiPlan?>(null) }
                var aiError by remember { mutableStateOf<String?>(null) }
                var generating by remember { mutableStateOf(false) }
                var consentAccepted by remember {
                    mutableStateOf(prefs.getBoolean("gemini_consent", false))
                }
                var showConsent by remember { mutableStateOf(false) }
                var planLoaded by remember { mutableStateOf(false) }
                val profile = loaded?.single()

                fun generatePlan() {
                    val currentProfile = profile ?: return
                    val currentConditions = conditionsState ?: return
                    if (generating) return
                    if (!consentAccepted) {
                        showConsent = true
                        return
                    }
                    generating = true
                    scope.launch {
                        aiError = null
                        try {
                            val plan = gemini.generatePlan(currentProfile, currentConditions, groceryState)
                            aiPlan = plan
                            repository.saveAiPlanCache(
                                AiPlanCacheEntity(
                                    jsonText = gemini.toJson(plan),
                                    generatedAtEpochMillis = System.currentTimeMillis(),
                                ),
                            )
                        } catch (error: Exception) {
                            aiError = error.message ?: "No se pudo generar el plan."
                        } finally {
                            generating = false
                        }
                    }
                }

                androidx.compose.runtime.LaunchedEffect(profile?.id, conditionsState) {
                    if (profile != null && conditionsState != null && !planLoaded) {
                        planLoaded = true
                        val cache = repository.getAiPlanCache()
                        if (cache != null) {
                            try {
                                aiPlan = gemini.parsePlan(cache.jsonText)
                            } catch (_: Exception) {
                                generatePlan()
                            }
                        } else {
                            generatePlan()
                        }
                    }
                }
                if (showConsent) {
                    AlertDialog(
                        onDismissRequest = { showConsent = false },
                        title = { Text("Enviar datos a Gemini") },
                        text = {
                            Text(
                                "Atlasfit enviará edad, altura, peso, objetivo, condiciones médicas " +
                                    "y artículos disponibles del mercado a Google Gemini para generar " +
                                    "rutinas y dieta. Los datos no se usan para crear una cuenta.",
                            )
                        },
                        confirmButton = {
                            Button(
                                onClick = {
                                    prefs.edit().putBoolean("gemini_consent", true).apply()
                                    consentAccepted = true
                                    showConsent = false
                                    generatePlan()
                                },
                            ) { Text("Aceptar") }
                        },
                        dismissButton = {
                            Button(onClick = {
                                showConsent = false
                                aiError = "Consentimiento requerido para usar Gemini."
                            }) { Text("No aceptar") }
                        },
                    )
                }
                if (loaded == null) {
                    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background))
                } else if (loaded.single() == null) {
                    OnboardingScreen(
                        onComplete = { profileEntity, conditions ->
                            scope.launch {
                                repository.saveProfile(profileEntity)
                                conditions.forEach { repository.addCondition(it.copy(profileId = 1)) }
                            }
                        },
                    )
                } else {
                    HomeScreen(
                        profile = profile,
                        waterMl = waterState,
                        onAddWater = {
                            scope.launch {
                                repository.addWater(
                                    WaterLogEntity(
                                        profileId = 1,
                                        dateEpochDay = todayEpochDay,
                                        amountMl = 250,
                                        loggedAtEpochMillis = System.currentTimeMillis(),
                                    ),
                                )
                            }
                        },
                        aiPlan = aiPlan,
                        aiError = aiError,
                        generating = generating,
                        waterGoalDays = waterGoalDays,
                        onUndoWater = {
                            scope.launch { repository.undoWater(1, todayEpochDay) }
                        },
                        onEnableNightTracking = if (hasUsageAccess) null else {
                            { startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)) }
                        },
                        onGeneratePlan = ::generatePlan,
                        onUpdateWeight = { weight ->
                            scope.launch {
                                val current = profile ?: return@launch
                                repository.updateProfile(
                                    current.copy(
                                        weightKg = weight,
                                        updatedAtEpochMillis = System.currentTimeMillis(),
                                    ),
                                )
                            }
                        },
                        sleepSessions = sleepSessionsState,
                        nightUsage = nightUsageState,
                        onStartSleep = {
                            scope.launch {
                                repository.startSleep(
                                    SleepSessionEntity(
                                        profileId = 1,
                                        sleepStartEpochMillis = System.currentTimeMillis(),
                                        wakeAtEpochMillis = null,
                                        durationMinutes = null,
                                        source = "MANUAL",
                                    ),
                                )
                            }
                        },
                        onFinishSleep = {
                            scope.launch {
                                val open = repository.getOpenSleepSession(1) ?: return@launch
                                val now = System.currentTimeMillis()
                                repository.finishSleep(
                                    open.copy(
                                        wakeAtEpochMillis = now,
                                        durationMinutes = ((now - open.sleepStartEpochMillis) / 60000L).toInt(),
                                    ),
                                )
                            }
                        },
                        onUpdateNightReason = { usage, reason ->
                            scope.launch {
                                repository.updateNightReason(usage.id, reason)
                            }
                        },
                        medications = medicationsState,
                        groceryItems = groceryState,
                        onAddGrocery = { draft ->
                            scope.launch {
                                repository.addGrocery(
                                    GroceryItemEntity(
                                        profileId = 1,
                                        name = draft.name,
                                        quantity = draft.quantity,
                                        unit = draft.unit,
                                        available = draft.available,
                                        periodStartEpochDay = marketStart,
                                        periodEndEpochDay = marketStart + 14,
                                    ),
                                )
                            }
                        },
                        onToggleGrocery = { item ->
                            scope.launch { repository.updateGrocery(item.copy(available = !item.available)) }
                        },
                        onAddMedication = { draft ->
                            // Se pide el permiso de avisos cuando hace falta, no al abrir.
                            if (android.os.Build.VERSION.SDK_INT >= 33) {
                                notificationPermission.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                            }
                            scope.launch {
                                val medication = MedicationEntity(
                                    profileId = 1,
                                    name = draft.name,
                                    dose = draft.dose,
                                    unit = draft.unit,
                                    frequency = draft.frequency,
                                    startDateEpochDay = LocalDate.now().toEpochDay(),
                                    endDateEpochDay = null,
                                    instructions = null,
                                    relatedConditionType = null,
                                )
                                val interval = when (draft.frequency) {
                                    "Cada 8 horas" -> 480
                                    "Cada 12 horas" -> 720
                                    else -> 1440
                                }
                                val count = when (draft.frequency) {
                                    "Cada 8 horas" -> 3
                                    "Cada 12 horas" -> 2
                                    else -> 1
                                }
                                val schedules = (0 until count).map { index ->
                                    MedicationScheduleEntity(
                                        medicationId = 0,
                                        scheduledTimeMinutes = (draft.timeMinutes + interval * index) % 1440,
                                        daysOfWeekCsv = "1,2,3,4,5,6,7",
                                        enabled = true,
                                    )
                                }
                                val medicationId = repository.addMedication(medication, schedules)
                                schedules.forEach { schedule ->
                                    MedicationAlarmScheduler.schedule(
                                        context = this@MainActivity,
                                        medicationId = medicationId,
                                        name = draft.name,
                                        timeMinutes = schedule.scheduledTimeMinutes,
                                    )
                                }
                            }
                        },
                    )
                }
            }
        }
    }
}

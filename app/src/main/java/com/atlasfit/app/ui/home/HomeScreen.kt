package com.atlasfit.app.ui.home

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import com.atlasfit.app.R
import com.atlasfit.app.data.ai.AiPlan
import com.atlasfit.app.data.local.entity.GroceryItemEntity
import com.atlasfit.app.data.local.entity.MedicationEntity
import com.atlasfit.app.data.local.entity.PhoneUsageNightEntity
import com.atlasfit.app.data.local.entity.SleepSessionEntity
import com.atlasfit.app.data.local.entity.UserProfileEntity

private data class Tab(val label: String, @DrawableRes val icon: Int)

data class MedicationDraft(
    val name: String,
    val dose: String,
    val unit: String,
    val frequency: String,
    val timeMinutes: Int,
)

data class GroceryDraft(
    val name: String,
    val quantity: Float,
    val unit: String,
    val available: Boolean,
)

private val tabs = listOf(
    Tab("Hoy", R.drawable.ic_nav_today),
    Tab("Entreno", R.drawable.ic_nav_workout),
    Tab("Dieta", R.drawable.ic_nav_food),
    Tab("Salud", R.drawable.ic_nav_health),
)

@Composable
fun HomeScreen(
    profile: UserProfileEntity? = null,
    waterMl: Int = 0,
    waterGoalDays: List<Long> = emptyList(),
    onAddWater: (() -> Unit)? = null,
    onUndoWater: (() -> Unit)? = null,
    aiPlan: AiPlan? = null,
    aiError: String? = null,
    generating: Boolean = false,
    onGeneratePlan: (() -> Unit)? = null,
    medications: List<MedicationEntity> = emptyList(),
    onAddMedication: ((MedicationDraft) -> Unit)? = null,
    groceryItems: List<GroceryItemEntity> = emptyList(),
    onAddGrocery: ((GroceryDraft) -> Unit)? = null,
    onToggleGrocery: ((GroceryItemEntity) -> Unit)? = null,
    onUpdateWeight: ((Float) -> Unit)? = null,
    sleepSessions: List<SleepSessionEntity> = emptyList(),
    nightUsage: List<PhoneUsageNightEntity> = emptyList(),
    onStartSleep: (() -> Unit)? = null,
    onFinishSleep: (() -> Unit)? = null,
    onUpdateNightReason: ((PhoneUsageNightEntity, String) -> Unit)? = null,
    onEnableNightTracking: (() -> Unit)? = null,
) {
    var selected by rememberSaveable { mutableIntStateOf(0) }
    val stateHolder = rememberSaveableStateHolder()
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar {
                tabs.forEachIndexed { index, tab ->
                    NavigationBarItem(
                        selected = selected == index,
                        onClick = { selected = index },
                        icon = { Icon(painterResource(tab.icon), contentDescription = null) },
                        label = { Text(tab.label) },
                    )
                }
            }
        },
    ) { padding ->
        AnimatedContent(
            targetState = selected,
            modifier = Modifier.fillMaxSize().padding(padding),
            transitionSpec = {
                val direction = if (targetState > initialState) 1 else -1
                (fadeIn(tween(220)) + slideInHorizontally(tween(220)) { direction * it / 12 }) togetherWith
                    fadeOut(tween(100))
            },
            label = "tabs",
        ) { tab ->
            stateHolder.SaveableStateProvider(tab) {
                val modifier = Modifier.fillMaxSize()
                when (tab) {
                    0 -> TodayScreen(
                        modifier = modifier,
                        profile = profile,
                        waterMl = waterMl,
                        waterGoalDays = waterGoalDays,
                        onAddWater = onAddWater,
                        onUndoWater = onUndoWater,
                        aiPlan = aiPlan,
                        aiError = aiError,
                        generating = generating,
                        onRetry = onGeneratePlan,
                        medications = medications,
                        onUpdateWeight = onUpdateWeight,
                        sleepSessions = sleepSessions,
                        nightUsage = nightUsage,
                        onStartSleep = onStartSleep,
                        onFinishSleep = onFinishSleep,
                        onUpdateNightReason = onUpdateNightReason,
                        onEnableNightTracking = onEnableNightTracking,
                        onOpenTab = { selected = it },
                    )
                    1 -> WorkoutScreen(modifier, aiPlan, aiError, generating, onGeneratePlan)
                    2 -> FoodScreen(
                        modifier, aiPlan, aiError, generating, onGeneratePlan,
                        groceryItems, onAddGrocery, onToggleGrocery,
                    )
                    else -> HealthScreen(modifier, medications, onAddMedication)
                }
            }
        }
    }
}

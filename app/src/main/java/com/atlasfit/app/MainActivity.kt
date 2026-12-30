package com.atlasfit.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import com.atlasfit.app.ui.home.HomeScreen
import com.atlasfit.app.ui.onboarding.OnboardingScreen
import com.atlasfit.app.ui.theme.AtlasfitTheme
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val repository = (application as AtlasfitApplication).repository

        setContent {
            AtlasfitTheme {
                // null = todavía leyendo la base de datos; evita que el registro parpadee.
                val profileState by remember { repository.profile.map { listOf(it) } }
                    .collectAsState(initial = null)
                val scope = rememberCoroutineScope()
                val loaded = profileState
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
                    HomeScreen()
                }
            }
        }
    }
}

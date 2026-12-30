package com.atlasfit.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.atlasfit.app.ui.theme.AtlasfitTheme
import com.atlasfit.app.ui.onboarding.OnboardingScreen
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repository = (application as AtlasfitApplication).repository

        setContent {
            AtlasfitTheme {
                val profile by repository.profile.collectAsState(initial = null)
                val scope = rememberCoroutineScope()
                if (profile == null) {
                    OnboardingScreen(
                        onComplete = { profileEntity, conditions ->
                            scope.launch {
                                repository.saveProfile(profileEntity)
                                conditions.forEach { repository.addCondition(it.copy(profileId = 1)) }
                            }
                        },
                    )
                } else {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text("Atlasfit", style = MaterialTheme.typography.headlineLarge)
                        Text(
                            "Perfil local cargado.",
                            modifier = Modifier.padding(top = 16.dp),
                        )
                    }
                }
            }
        }
    }
}

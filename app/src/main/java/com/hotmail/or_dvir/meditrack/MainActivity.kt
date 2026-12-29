package com.hotmail.or_dvir.meditrack

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hotmail.or_dvir.meditrack.core.designsystem.theme.MediTrackTheme
import com.hotmail.or_dvir.meditrack.core.domain.ThemeMode
import com.hotmail.or_dvir.meditrack.core.domain.ThemePreferencesRepository
import org.koin.android.ext.android.inject

class MainActivity : ComponentActivity() {

    private val themePreferencesRepository: ThemePreferencesRepository by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val themeMode by themePreferencesRepository.themeMode.collectAsStateWithLifecycle(
                initialValue = ThemeMode.SYSTEM,
            )
            MediTrackTheme(themeMode = themeMode) {
                Scaffold { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                    )
                }
            }
        }
    }
}

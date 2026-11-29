package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.navigation.SagenAppRoot
import com.example.ui.theme.SagenAIVideoTheme
import com.example.ui.viewmodel.SagenStudioViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        setContent {
            SagenAIVideoTheme {
                val studioViewModel: SagenStudioViewModel = viewModel(
                    factory = SagenStudioViewModel.Factory(applicationContext),
                )
                SagenAppRoot(viewModel = studioViewModel)
            }
        }
    }
}

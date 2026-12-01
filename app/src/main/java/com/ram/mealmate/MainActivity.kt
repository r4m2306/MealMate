package com.ram.mealmate

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import com.ram.mealmate.ui.navigation.MealMateNavGraph
import com.ram.mealmate.ui.theme.MealMateTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MealMateTheme {
                // Screens draw edge-to-edge and apply their own system bar / IME insets
                // (systemBarsPadding + imePadding), so no Scaffold padding here.
                MealMateNavGraph(modifier = Modifier.fillMaxSize())
            }
        }
    }
}

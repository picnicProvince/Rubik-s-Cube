package com.example.rubikscube

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.rubikscube.ui.navigation.AppNavHost
import com.example.rubikscube.ui.theme.RubiksCubeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            RubiksCubeTheme() {
                AppNavHost()
            }
        }
    }
}
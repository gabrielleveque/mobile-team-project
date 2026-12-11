package com.example.habitflow

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import com.example.habitflow.ui.HabitFlowApp
import com.example.habitflow.ui.HabitFlowViewModel
import com.example.habitflow.ui.theme.HabitFlowTheme

class MainActivity : ComponentActivity() {
    private val viewModel: HabitFlowViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            HabitFlowTheme { HabitFlowApp(viewModel) }
        }
    }
}

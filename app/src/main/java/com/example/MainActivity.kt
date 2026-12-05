package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.ui.NeuroWaveApp
import com.example.widget.WidgetStateStore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val intent = intent
            val initialProgramId = intent.getStringExtra(WidgetStateStore.EXTRA_PROGRAM_ID)
            NeuroWaveApp(initialProgramId = initialProgramId)
        }
    }
}

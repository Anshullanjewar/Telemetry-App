package com.example.telemetrylab

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.telemetrylab.ui.MainScreen
import com.example.telemetrylab.ui.theme.TelemetryLabTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TelemetryLabTheme {
                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = { Text("Telemetry Lab") }
                        )
                    },
                    content = { padding ->
                        // Pass padding to your main content so it doesn't overlap system bars or top bar
                        MainScreen(modifier = Modifier.padding(padding))
                    }
                )
            }
        }
    }
}



@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    TelemetryLabTheme {
       // Greeting("Android")
        MainScreen()
    }
}
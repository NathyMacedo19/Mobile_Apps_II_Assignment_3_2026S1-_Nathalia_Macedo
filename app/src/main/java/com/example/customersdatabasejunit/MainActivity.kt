package com.example.customersdatabasejunit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.customersdatabasejunit.ui.CustomerScreen
import com.example.customersdatabasejunit.ui.CustomerViewModel
import com.example.customersdatabasejunit.ui.SensorViewModel
import com.example.customersdatabasejunit.ui.theme.CustomersDatabaseJUnitTheme

class MainActivity : ComponentActivity() {

    private val viewModel: CustomerViewModel by viewModels()
    private val sensorViewModel: SensorViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CustomersDatabaseJUnitTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    CustomerScreen(viewModel = viewModel, sensorViewModel = sensorViewModel)
                }
            }
        }
    }
}

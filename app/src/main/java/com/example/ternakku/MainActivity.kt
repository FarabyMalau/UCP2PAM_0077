package com.example.ternakku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.ternakku.data.local.SessionManager
import com.example.ternakku.data.remote.RetrofitClient
import com.example.ternakku.data.repository.TernakRepository
import com.example.ternakku.ui.navigation.TernakNavGraph
import com.example.ternakku.ui.theme.TernakKUTheme
import com.example.ternakku.viewmodel.TernakViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val sessionManager = SessionManager(applicationContext)
        val apiService = RetrofitClient.createApiService(sessionManager)
        val repository = TernakRepository(apiService, sessionManager)
        val viewModelFactory = TernakViewModelFactory(repository)

        setContent {
            TernakKUTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    TernakNavGraph(
                        sessionManager = sessionManager,
                        viewModelFactory = viewModelFactory
                    )
                }
            }
        }
    }
}
package com.alex.yang.alexvoiceassistantcompose

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.alex.yang.alexvoiceassistantcompose.feature.voice.VoiceScreen
import com.alex.yang.alexvoiceassistantcompose.feature.voice.VoiceViewModel
import com.alex.yang.alexvoiceassistantcompose.ui.theme.AlexVoiceAssistantComposeTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AlexVoiceAssistantComposeTheme {
                val viewModel = hiltViewModel<VoiceViewModel>()
                val state by viewModel.uiState.collectAsStateWithLifecycle()

                VoiceScreen(
                    state = state,
                    onMicClick = viewModel::onMicClick,
                    onItemClick = viewModel::onItemClick,
                    onClearClick = viewModel::onClearClick
                )
            }
        }
    }
}
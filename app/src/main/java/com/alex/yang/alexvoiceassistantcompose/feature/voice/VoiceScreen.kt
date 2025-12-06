package com.alex.yang.alexvoiceassistantcompose.feature.voice

import android.Manifest
import android.content.pm.PackageManager
import android.content.res.Configuration
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.alex.yang.alexvoiceassistantcompose.ui.theme.AlexVoiceAssistantComposeTheme

/**
 * Created by AlexYang on 2025/12/6.
 *
 *
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoiceScreen(
    modifier: Modifier = Modifier,
    state: VoiceViewModel.UiState,
    onMicClick: () -> Unit = {},
    onItemClick: (String) -> Unit = {},
    onClearClick: () -> Unit = {},
) {
    val context = LocalContext.current

    var hasRecordPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasRecordPermission = granted

        if (granted) onMicClick()
    }

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                style = MaterialTheme.typography.titleMedium,
                text = "Recognized..."
            )
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                tonalElevation = 1.dp,
            ) {
                Text(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 16.dp),
                    style = MaterialTheme.typography.titleMedium,
                    text = state.currentText
                )
            }

            if (state.errorMessage != null) {
                Text(
                    color = MaterialTheme.colorScheme.error,
                    text = state.errorMessage
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                style = MaterialTheme.typography.titleMedium,
                text = "History",
            )

            if (state.errorMessage != null) {
                Text(
                    color = MaterialTheme.colorScheme.error,
                    text = state.errorMessage
                )
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(state.history) { index, text ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        tonalElevation = 1.dp,
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(12.dp)
                                .fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                modifier = Modifier.weight(1f),
                                text = "${index + 1}. $text"
                            )

                            Button(onClick = { onItemClick(text) }) {
                                Text(text = "TTS")
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Start Listening｜Stop Listening Button
                Button(
                    modifier = Modifier.weight(1f),
                    onClick = {
                        if (!hasRecordPermission) {
                            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        } else {
                            onMicClick()
                        }
                    }
                ) {
                    val label = if (state.isListening) "Stop Listening" else "Start Listening"
                    Text(text = label)
                }
            }

            // Clear Button
            OutlinedButton(
                modifier = Modifier.fillMaxWidth(),
                onClick = onClearClick
            ) {
                Text(text = "Clear")
            }
        }
    }
}

@Preview(
    showBackground = true,
    showSystemUi = false,
    uiMode = Configuration.UI_MODE_NIGHT_NO,
    name = "Light Mode"
)
@Preview(
    showBackground = true,
    showSystemUi = false,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    name = "Dark Mode"
)
@Composable
fun Preview() {
    AlexVoiceAssistantComposeTheme {
        VoiceScreen(
            state = VoiceViewModel.UiState(
                currentText = "Hello, this is a sample recognized text.",
                history = listOf(
                    "First recognized text.",
                    "Second recognized text.",
                    "Third recognized text."
                ),
                isListening = false,
                isSpeaking = false,
                errorMessage = null
            )
        )
    }
}
 
package com.kashtakala.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.kashtakala.app.ui.KashtaKalaApp
import com.kashtakala.app.ui.theme.KashtaKalaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Read API key from BuildConfig (set via local.properties → GEMINI_API_KEY)
        val geminiKey = BuildConfig.GEMINI_API_KEY

        setContent {
            KashtaKalaTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    KashtaKalaApp(geminiApiKey = geminiKey)
                }
            }
        }
    }
}

package com.mahen.personalappmobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.mahen.personalappmobile.ui.PersonalAppApp
import com.mahen.personalappmobile.ui.PersonalAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PersonalAppTheme {
                PersonalAppApp()
            }
        }
    }
}

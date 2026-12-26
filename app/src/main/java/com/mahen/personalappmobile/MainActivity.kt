package com.mahen.personalappmobile

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.mutableStateOf
import com.mahen.personalappmobile.ui.PersonalAppApp
import com.mahen.personalappmobile.ui.PersonalAppTheme

class MainActivity : ComponentActivity() {
    private val pendingSharedImage = mutableStateOf<Uri?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        pendingSharedImage.value = sharedImageFrom(intent)
        enableEdgeToEdge()
        setContent {
            PersonalAppTheme {
                PersonalAppApp(
                    sharedImageUri = pendingSharedImage.value,
                    onSharedImageConsumed = { consumed ->
                        if (pendingSharedImage.value == consumed) {
                            pendingSharedImage.value = null
                        }
                    }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        pendingSharedImage.value = sharedImageFrom(intent)
    }

    private fun sharedImageFrom(intent: Intent?): Uri? {
        if (intent?.action != Intent.ACTION_SEND || intent.type?.startsWith("image/") != true) {
            return null
        }

        val streamUri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra(Intent.EXTRA_STREAM) as? Uri
        }

        return streamUri ?: intent.clipData?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.uri
    }
}

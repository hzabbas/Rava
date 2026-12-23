package com.rava.music

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import com.rava.music.core.ui.theme.RavaTheme
import com.rava.music.core.util.hasAudioPermission
import com.rava.music.core.util.mediaPermissions
import com.rava.music.ui.RavaApp

class MainActivity : ComponentActivity() {

    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            RavaTheme {
                RavaApp()
            }
        }
        if (!hasAudioPermission()) {
            permissionLauncher.launch(mediaPermissions)
        }
    }
}

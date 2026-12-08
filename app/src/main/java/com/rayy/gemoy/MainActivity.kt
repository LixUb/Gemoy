package com.rayy.gemoy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.rayy.gemoy.ui.GemoyApp
import com.rayy.gemoy.ui.GemoyViewModel
import com.rayy.gemoy.ui.theme.GEMOYTheme

class MainActivity : ComponentActivity() {

    private val viewModel: GemoyViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Latar putih -> ikon status bar & navigation bar gelap.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        )
        // Polling sensor hanya berjalan saat aplikasi terlihat.
        lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onStart(owner: LifecycleOwner) = viewModel.resume()
            override fun onStop(owner: LifecycleOwner) = viewModel.pause()
        })
        setContent {
            GEMOYTheme {
                GemoyApp(viewModel)
            }
        }
    }
}

package com.rpuretigh.doctorwhoguide

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.rpuretigh.doctorwhoguide.ui.GuideApp
import com.rpuretigh.doctorwhoguide.ui.GuideTheme

class MainActivity : ComponentActivity() {
    private val guide: GuideViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        val bars = SystemBarStyle.dark(Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
        super.onCreate(savedInstanceState)
        setContent { GuideTheme { GuideApp(guide) } }
    }
}

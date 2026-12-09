package com.example.ternakcatat

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.ternakcatat.uicontroller.PetaNavigasi
import com.example.ternakcatat.ui.theme.TernakCatatTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TernakCatatTheme {
                PetaNavigasi()
            }
        }
    }
}

package com.example.daftartugaskuliah

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.daftartugaskuliah.ui.TugasScreen
import com.example.daftartugaskuliah.ui.theme.DaftarTugasKuliahTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DaftarTugasKuliahTheme {
                TugasScreen()
            }
        }
    }
}
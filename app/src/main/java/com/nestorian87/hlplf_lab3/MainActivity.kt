package com.nestorian87.hlplf_lab3

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.nestorian87.hlplf_lab3.ui.BlogApp
import com.nestorian87.hlplf_lab3.ui.theme.Hlplflab3Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Hlplflab3Theme {
                BlogApp()
            }
        }
    }
}

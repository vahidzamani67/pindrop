package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge

class MainActivity : ComponentActivity() {

    private lateinit var container: PinDropContainer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        container = PinDropContainer(applicationContext)

        setContent {
            PinDropApp(container = container)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::container.isInitialized) {
            container.audioEngine.release()
        }
    }
}

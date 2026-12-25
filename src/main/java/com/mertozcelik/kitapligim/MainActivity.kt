package com.mertozcelik.kitapligim

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d("ODEV", "BPR251 Ödev 3 | Mert Özçelik | 250053409")
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                Surface {
                    KitapligimNavHost()
                }
            }
        }
    }
}
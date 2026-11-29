package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.data.local.KlsDatabase
import com.example.data.local.KlsRepository
import com.example.data.local.SessionPreferences
import com.example.ui.navigation.KlsMgmRoot
import com.example.ui.theme.KlsMgmTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = KlsDatabase.getInstance(applicationContext)
        val sessionPreferences = SessionPreferences(applicationContext)
        val repository = KlsRepository(db, sessionPreferences)

        setContent {
            KlsMgmTheme {
                KlsMgmRoot(repository = repository)
            }
        }
    }
}

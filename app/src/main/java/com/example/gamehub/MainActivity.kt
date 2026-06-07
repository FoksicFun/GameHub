package com.example.gamehub

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import com.example.gamehub.data.FavoritesManager
import com.example.gamehub.data.FavoritesRepository
import com.example.gamehub.navigation.AppNavigation

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val repository = FavoritesRepository(this)
        FavoritesManager.init(repository, lifecycleScope)

        setContent {
            AppNavigation()
        }
    }
}
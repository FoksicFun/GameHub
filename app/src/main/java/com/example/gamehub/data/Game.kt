package com.example.gamehub.data

import androidx.annotation.DrawableRes

data class Game(
    val id: Int,
    val title: String,
    val description: String,
    val genres: List<String>,
    @DrawableRes val imageRes: Int,
    val isFavorite: Boolean = false
)
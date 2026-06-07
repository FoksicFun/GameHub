package com.example.gamehub.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gamehub.data.Game
import com.example.gamehub.data.GameRepository
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.Image

enum class SearchMode {
    TITLE, GENRE
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogScreen(
    initialGenre: String = "",
    onNavigateBack: () -> Unit,
    onNavigateToFavorites: () -> Unit,
    onNavigateToAbout: () -> Unit,
    onGameClick: (Game) -> Unit
) {
    var searchQuery by remember { mutableStateOf(initialGenre) }
    var searchMode by remember { mutableStateOf(
        if (initialGenre.isNotEmpty()) SearchMode.GENRE else SearchMode.TITLE
    ) }
    val allGames = GameRepository.games

    val filteredGames = remember(searchQuery, searchMode) {
        if (searchQuery.isEmpty()) {
            allGames
        } else {
            when (searchMode) {
                SearchMode.TITLE -> allGames.filter { it.title.contains(searchQuery, ignoreCase = true) }
                SearchMode.GENRE -> allGames.filter { game ->
                    game.genres.any { it.contains(searchQuery, ignoreCase = true) }
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Каталог", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Назад", tint = Color.White)
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateToAbout) {
                        Icon(
                            Icons.Default.Info,
                            contentDescription = "О разработчике",
                            tint = Color.White
                        )
                    }

                    IconButton(onClick = onNavigateToFavorites) {
                        Icon(
                            Icons.Default.Favorite,
                            contentDescription = "Избранное",
                            tint = Color(0xFF00E676)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF4B0082)
                )
            )
        },
        containerColor = Color(0xFF6A0DAD)
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            when (searchMode) {
                                SearchMode.TITLE -> "Поиск по названию..."
                                SearchMode.GENRE -> "Поиск по жанру..."
                            },
                            color = Color.Gray
                        )
                    },
                    leadingIcon = {
                        Icon(
                            when (searchMode) {
                                SearchMode.TITLE -> Icons.Default.Search
                                SearchMode.GENRE -> Icons.Default.Category
                            },
                            contentDescription = null,
                            tint = Color.Gray
                        )
                    },
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.White,
                        unfocusedBorderColor = Color.White,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp)
                )

                Spacer(modifier = Modifier.width(8.dp))

                IconButton(
                    onClick = {
                        searchMode = when (searchMode) {
                            SearchMode.TITLE -> SearchMode.GENRE
                            SearchMode.GENRE -> SearchMode.TITLE
                        }
                    },
                    modifier = Modifier
                        .background(
                            color = Color.White.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(8.dp)
                        )
                ) {
                    Icon(
                        imageVector = when (searchMode) {
                            SearchMode.TITLE -> Icons.Default.Title
                            SearchMode.GENRE -> Icons.Default.FilterList
                        },
                        contentDescription = when (searchMode) {
                            SearchMode.TITLE -> "Переключить на поиск по жанру"
                            SearchMode.GENRE -> "Переключить на поиск по названию"
                        },
                        tint = Color.White
                    )
                }
            }

            Text(
                text = when (searchMode) {
                    SearchMode.TITLE -> "🔍 Поиск по названию"
                    SearchMode.GENRE -> "🎮 Поиск по жанру"
                },
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 12.sp,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(filteredGames, key = { it.id }) { game ->
                    GameCard(
                        game = game,
                        onClick = { onGameClick(game) }
                    )
                }

                if (filteredGames.isEmpty() && searchQuery.isNotEmpty()) {
                    item {
                        Text(
                            text = when (searchMode) {
                                SearchMode.TITLE -> "Игры не найдены 😔"
                                SearchMode.GENRE -> "Жанр не найден 😔"
                            },
                            color = Color.White,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            fontSize = 16.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun GameCard(game: Game, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize()
        ) {
            Image(
                painter = painterResource(id = game.imageRes),
                contentDescription = game.title,
                modifier = Modifier
                    .width(120.dp)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp)),
                contentScale = ContentScale.Crop
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = game.title,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = game.genres.joinToString(", "),
                        fontSize = 14.sp,
                        color = Color.Gray
                    )
                }
                Text(
                    text = game.description,
                    fontSize = 14.sp,
                    color = Color.DarkGray,
                    maxLines = 2
                )
            }
        }
    }
}
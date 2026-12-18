package com.example.a3ra

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a3ra.data.model.Pokemon
import com.example.a3ra.data.model.PokemonStat
import com.example.a3ra.ui.screens.PokedexContent
import com.example.a3ra.ui.screens.PokedexHomeScreen
import com.example.a3ra.ui.theme._3RATheme
import com.example.a3ra.ui.viewmodel.PokemonUiState
import com.example.a3ra.ui.viewmodel.PokemonViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            _3RATheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val pokemonViewModel: PokemonViewModel = viewModel()
                    PokedexHomeScreen(viewModel = pokemonViewModel)
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun PokedexHomeScreenPreview() {
    val samplePokemonList = listOf(
        Pokemon(
            id = 1,
            name = "Bulbasaur",
            types = listOf("Planta", "Veneno"),
            imageUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/1.png",
            height = 0.7f,
            weight = 6.9f,
            stats = listOf(
                PokemonStat("HP", 45),
                PokemonStat("Ataque", 49),
                PokemonStat("Defensa", 49),
                PokemonStat("Velocidad", 45)
            ),
            isFavorite = true,
            generation = "Kanto"
        ),
        Pokemon(
            id = 4,
            name = "Charmander",
            types = listOf("Fuego"),
            imageUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/4.png",
            height = 0.6f,
            weight = 8.5f,
            stats = listOf(
                PokemonStat("HP", 39),
                PokemonStat("Ataque", 52),
                PokemonStat("Defensa", 43),
                PokemonStat("Velocidad", 65)
            ),
            isFavorite = false,
            generation = "Kanto"
        ),
        Pokemon(
            id = 7,
            name = "Squirtle",
            types = listOf("Agua"),
            imageUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/7.png",
            height = 0.5f,
            weight = 9.0f,
            stats = listOf(
                PokemonStat("HP", 44),
                PokemonStat("Ataque", 48),
                PokemonStat("Defensa", 65),
                PokemonStat("Velocidad", 43)
            ),
            isFavorite = true,
            generation = "Kanto"
        ),
        Pokemon(
            id = 25,
            name = "Pikachu",
            types = listOf("Eléctrico"),
            imageUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/25.png",
            height = 0.4f,
            weight = 6.0f,
            stats = listOf(
                PokemonStat("HP", 35),
                PokemonStat("Ataque", 55),
                PokemonStat("Defensa", 40),
                PokemonStat("Velocidad", 90)
            ),
            isFavorite = true,
            generation = "Kanto"
        )
    )

    val sampleState = PokemonUiState(
        allPokemon = samplePokemonList,
        filteredPokemon = samplePokemonList,
        availableTypes = listOf("Todos", "Fuego", "Agua", "Planta", "Eléctrico", "Veneno"),
        isFromCache = false,
        lastSyncTimestamp = "Hoy 10:30 AM"
    )

    _3RATheme {
        PokedexContent(
            uiState = sampleState,
            onToggleLayoutView = {},
            onToggleFavoritesOnly = {},
            onRefresh = {},
            onSearchQueryChanged = {},
            onTypeSelected = {},
            onRegionSelected = {},
            onClearFilters = {},
            onPokemonClick = {},
            onFavoriteToggle = {},
            onDismissDetail = {}
        )
    }
}

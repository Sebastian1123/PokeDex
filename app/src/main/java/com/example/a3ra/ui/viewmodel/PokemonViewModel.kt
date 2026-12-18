package com.example.a3ra.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.a3ra.data.local.PokemonCacheManager
import com.example.a3ra.data.model.Pokemon
import com.example.a3ra.data.model.PokemonRegion
import com.example.a3ra.data.remote.PokeApiService
import com.example.a3ra.data.repository.PokemonRepository
import com.example.a3ra.data.repository.RepositoryResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PokemonUiState(
    val allPokemon: List<Pokemon> = emptyList(),
    val filteredPokemon: List<Pokemon> = emptyList(),
    val searchQuery: String = "",
    val selectedType: String = "Todos",
    val selectedRegion: PokemonRegion = PokemonRegion.ALL,
    val onlyFavorites: Boolean = false,
    val isGridView: Boolean = true,
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isFromCache: Boolean = false,
    val lastSyncTimestamp: String = "No sincronizado",
    val errorMessage: String? = null,
    val selectedPokemon: Pokemon? = null,
    // Mejora 2: Spinner llenado dinámicamente con los tipos de Pokémon disponibles
    val availableTypes: List<String> = listOf("Todos")
)

class PokemonViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: PokemonRepository by lazy {
        val cacheManager = PokemonCacheManager(application.applicationContext)
        val apiService = PokeApiService.create()
        PokemonRepository(apiService, cacheManager)
    }

    private val _uiState = MutableStateFlow(PokemonUiState())
    val uiState: StateFlow<PokemonUiState> = _uiState.asStateFlow()

    init {
        loadPokemonList(forceRefresh = false)
    }

    /**
     * Load or refresh Pokémon list (Mejora 3: Cache strategy + Server Update).
     */
    fun loadPokemonList(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            _uiState.update {
                if (forceRefresh) it.copy(isRefreshing = true, errorMessage = null)
                else it.copy(isLoading = true, errorMessage = null)
            }

            when (val result = repository.getPokemonList(forceRefresh)) {
                is RepositoryResult.Success -> {
                    val list = result.data
                    val dynamicTypes = extractDynamicTypes(list)

                    _uiState.update { currentState ->
                        val updatedState = currentState.copy(
                            allPokemon = list,
                            isLoading = false,
                            isRefreshing = false,
                            isFromCache = result.isFromCache,
                            lastSyncTimestamp = result.timestamp,
                            availableTypes = dynamicTypes,
                            errorMessage = null
                        )
                        applyFilters(updatedState)
                    }
                }
                is RepositoryResult.Error -> {
                    val cached = result.cachedData ?: emptyList()
                    val dynamicTypes = extractDynamicTypes(cached)
                    _uiState.update { currentState ->
                        val updatedState = currentState.copy(
                            allPokemon = cached,
                            isLoading = false,
                            isRefreshing = false,
                            isFromCache = true,
                            lastSyncTimestamp = "Offline (Error de Servidor)",
                            availableTypes = dynamicTypes,
                            errorMessage = result.message
                        )
                        applyFilters(updatedState)
                    }
                }
            }
        }
    }

    /**
     * Update search query (Mejora 2: Filtrado por nombre e ID).
     */
    fun onSearchQueryChanged(query: String) {
        _uiState.update { currentState ->
            val newState = currentState.copy(searchQuery = query)
            applyFilters(newState)
        }
    }

    /**
     * Select Type filter from Dynamic Spinner/Dropdown (Mejora 2).
     */
    fun onTypeSelected(type: String) {
        _uiState.update { currentState ->
            val newState = currentState.copy(selectedType = type)
            applyFilters(newState)
        }
    }

    /**
     * Select Region filter chip (Mejora 2).
     */
    fun onRegionSelected(region: PokemonRegion) {
        _uiState.update { currentState ->
            val newState = currentState.copy(selectedRegion = region)
            applyFilters(newState)
        }
    }

    /**
     * Toggle favorites filter.
     */
    fun onToggleFavoritesOnly() {
        _uiState.update { currentState ->
            val newState = currentState.copy(onlyFavorites = !currentState.onlyFavorites)
            applyFilters(newState)
        }
    }

    /**
     * Toggle layout view (Grid vs List) (Mejora 1).
     */
    fun onToggleLayoutView() {
        _uiState.update { it.copy(isGridView = !it.isGridView) }
    }

    /**
     * Toggle Favorite status for a specific Pokémon.
     */
    fun toggleFavorite(pokemonId: Int) {
        viewModelScope.launch {
            val updatedFavs = repository.toggleFavorite(pokemonId)
            _uiState.update { currentState ->
                val updatedList = currentState.allPokemon.map { pokemon ->
                    if (pokemon.id == pokemonId) {
                        pokemon.copy(isFavorite = updatedFavs.contains(pokemonId))
                    } else pokemon
                }

                val updatedSelected = if (currentState.selectedPokemon?.id == pokemonId) {
                    currentState.selectedPokemon.copy(isFavorite = updatedFavs.contains(pokemonId))
                } else currentState.selectedPokemon

                val newState = currentState.copy(
                    allPokemon = updatedList,
                    selectedPokemon = updatedSelected
                )
                applyFilters(newState)
            }
        }
    }

    /**
     * Select Pokémon to display detail screen/dialog.
     */
    fun selectPokemon(pokemon: Pokemon?) {
        _uiState.update { it.copy(selectedPokemon = pokemon) }
    }

    /**
     * Clear all current search filters (Mejora 2).
     */
    fun clearFilters() {
        _uiState.update { currentState ->
            val newState = currentState.copy(
                searchQuery = "",
                selectedType = "Todos",
                selectedRegion = PokemonRegion.ALL,
                onlyFavorites = false
            )
            applyFilters(newState)
        }
    }

    /**
     * Extract dynamic list of types from current Pokémon dataset for Spinner (Mejora 2).
     */
    private fun extractDynamicTypes(list: List<Pokemon>): List<String> {
        val typesSet = mutableSetOf("Todos")
        list.forEach { p ->
            p.types.forEach { t -> typesSet.add(t) }
        }
        return typesSet.toList().sortedWith(Comparator { a, b ->
            if (a == "Todos") -1 else if (b == "Todos") 1 else a.compareTo(b)
        })
    }

    /**
     * Combine search query, type filter, region filter, and favorites toggle (Mejora 2).
     */
    private fun applyFilters(state: PokemonUiState): PokemonUiState {
        var filtered = state.allPokemon

        // Filter by text search (Name or ID)
        if (state.searchQuery.isNotBlank()) {
            val q = state.searchQuery.trim().lowercase()
            filtered = filtered.filter { p ->
                p.name.lowercase().contains(q) ||
                        p.id.toString() == q ||
                        "#${p.id}".contains(q)
            }
        }

        // Filter by Type (Mejora 2 - Dynamic Spinner)
        if (state.selectedType != "Todos") {
            filtered = filtered.filter { p ->
                p.types.any { t -> t.equals(state.selectedType, ignoreCase = true) }
            }
        }

        // Filter by Region / Generation
        if (state.selectedRegion != PokemonRegion.ALL) {
            filtered = filtered.filter { p ->
                p.id in state.selectedRegion.idRange ||
                        p.generation.equals(state.selectedRegion.name, ignoreCase = true)
            }
        }

        // Filter by Favorites
        if (state.onlyFavorites) {
            filtered = filtered.filter { p -> p.isFavorite }
        }

        return state.copy(filteredPokemon = filtered)
    }
}

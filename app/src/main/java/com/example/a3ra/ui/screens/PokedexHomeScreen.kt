package com.example.a3ra.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.a3ra.data.model.Pokemon
import com.example.a3ra.data.model.PokemonRegion
import com.example.a3ra.ui.components.*
import com.example.a3ra.ui.viewmodel.PokemonUiState
import com.example.a3ra.ui.viewmodel.PokemonViewModel

@Composable
fun PokedexHomeScreen(
    viewModel: PokemonViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    PokedexContent(
        uiState = uiState,
        onToggleLayoutView = { viewModel.onToggleLayoutView() },
        onToggleFavoritesOnly = { viewModel.onToggleFavoritesOnly() },
        onRefresh = { viewModel.loadPokemonList(forceRefresh = true) },
        onSearchQueryChanged = { viewModel.onSearchQueryChanged(it) },
        onTypeSelected = { viewModel.onTypeSelected(it) },
        onRegionSelected = { viewModel.onRegionSelected(it) },
        onClearFilters = { viewModel.clearFilters() },
        onPokemonClick = { viewModel.selectPokemon(it) },
        onFavoriteToggle = { viewModel.toggleFavorite(it) },
        onDismissDetail = { viewModel.selectPokemon(null) },
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PokedexContent(
    uiState: PokemonUiState,
    onToggleLayoutView: () -> Unit,
    onToggleFavoritesOnly: () -> Unit,
    onRefresh: () -> Unit,
    onSearchQueryChanged: (String) -> Unit,
    onTypeSelected: (String) -> Unit,
    onRegionSelected: (PokemonRegion) -> Unit,
    onClearFilters: () -> Unit,
    onPokemonClick: (Pokemon) -> Unit,
    onFavoriteToggle: (Int) -> Unit,
    onDismissDetail: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CatchingPokemon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                        Text(
                            text = "PokéDex M3",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                },
                actions = {
                    // Layout switcher button (Grid vs List) (Mejora 1)
                    IconButton(onClick = onToggleLayoutView) {
                        Icon(
                            imageVector = if (uiState.isGridView) Icons.Default.GridView else Icons.AutoMirrored.Filled.FormatListBulleted,
                            contentDescription = "Cambiar Vista"
                        )
                    }
                    // Favorites filter button
                    IconButton(onClick = onToggleFavoritesOnly) {
                        Icon(
                            imageVector = if (uiState.onlyFavorites) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Solo Favoritos",
                            tint = if (uiState.onlyFavorites) MaterialTheme.colorScheme.error else LocalContentColor.current
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            // Mejora 3: Cache / Sync Header Status
            SyncStatusHeader(
                isFromCache = uiState.isFromCache,
                lastSyncTimestamp = uiState.lastSyncTimestamp,
                isRefreshing = uiState.isRefreshing,
                onRefreshClick = onRefresh
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Mejora 2: Search Bar (Name or ID)
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchQueryChanged,
                placeholder = { Text("Buscar por nombre o #ID...") },
                leadingIcon = {
                    Icon(imageVector = Icons.Default.Search, contentDescription = "Buscar")
                },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChanged("") }) {
                            Icon(imageVector = Icons.Default.Clear, contentDescription = "Limpiar")
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Mejora 2: Dynamic Spinner Dropdown for Type Selection
            TypeSpinnerDropdown(
                selectedType = uiState.selectedType,
                availableTypes = uiState.availableTypes,
                onTypeSelected = onTypeSelected
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Mejora 2: Region / Generation Filter Chips
            RegionFilterChipsRow(
                selectedRegion = uiState.selectedRegion,
                onRegionSelected = onRegionSelected
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Results counter & Filter reset action
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${uiState.filteredPokemon.size} Pokémon encontrados",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (uiState.searchQuery.isNotEmpty() ||
                    uiState.selectedType != "Todos" ||
                    uiState.selectedRegion != PokemonRegion.ALL ||
                    uiState.onlyFavorites
                ) {
                    TextButton(onClick = onClearFilters) {
                        Icon(
                            imageVector = Icons.Default.FilterAltOff,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Limpiar Filtros")
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Main Content Area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                if (uiState.isLoading) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Cargando Pokédex...",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                } else if (uiState.filteredPokemon.isEmpty()) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.SearchOff,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.outline
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No se encontraron Pokémon",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Intenta ajustar tus filtros de búsqueda.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = onClearFilters) {
                            Text("Restablecer Filtros")
                        }
                    }
                } else {
                    if (uiState.isGridView) {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(bottom = 16.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(
                                items = uiState.filteredPokemon,
                                key = { it.id }
                            ) { pokemon ->
                                PokemonCard(
                                    pokemon = pokemon,
                                    onClick = { onPokemonClick(pokemon) },
                                    onFavoriteClick = { onFavoriteToggle(pokemon.id) },
                                    isGridView = true
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 16.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(
                                items = uiState.filteredPokemon,
                                key = { it.id }
                            ) { pokemon ->
                                PokemonCard(
                                    pokemon = pokemon,
                                    onClick = { onPokemonClick(pokemon) },
                                    onFavoriteClick = { onFavoriteToggle(pokemon.id) },
                                    isGridView = false
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Pokémon Detail Dialog / Sheet
    uiState.selectedPokemon?.let { pokemon ->
        PokemonDetailDialog(
            pokemon = pokemon,
            onDismiss = onDismissDetail,
            onFavoriteToggle = { onFavoriteToggle(pokemon.id) }
        )
    }
}

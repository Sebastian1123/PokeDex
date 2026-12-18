package com.example.a3ra.data.repository

import com.example.a3ra.data.local.PokemonCacheManager
import com.example.a3ra.data.model.Pokemon
import com.example.a3ra.data.model.PokemonStat
import com.example.a3ra.data.remote.PokeApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

import java.util.Locale

/**
 * Result state wrapper for Repository network/cache operations.
 */
sealed class RepositoryResult<out T> {
    data class Success<T>(val data: T, val isFromCache: Boolean, val timestamp: String) : RepositoryResult<T>()
    data class Error<T>(val message: String, val cachedData: T? = null) : RepositoryResult<T>()
}

class PokemonRepository(
    private val apiService: PokeApiService,
    private val cacheManager: PokemonCacheManager
) {

    /**
     * Fetch Pokémon list with Offline-First strategy.
     * 1. If forced refresh is false, attempt to load from local cache first.
     * 2. If online, fetch fresh data from PokeAPI and update local cache.
     * 3. If offline or network error, fallback to local cache or embedded fallback dataset.
     */
    suspend fun getPokemonList(forceRefresh: Boolean = false): RepositoryResult<List<Pokemon>> =
        withContext(Dispatchers.IO) {
            val favoriteIds = cacheManager.getFavoriteIds()

            // 1. Check local cache first if not forcing refresh
            if (!forceRefresh) {
                val cachedList = cacheManager.getCachedPokemonList()
                if (!cachedList.isNullOrEmpty()) {
                    val listWithFavs = cachedList.map { pokemon ->
                        pokemon.copy(isFavorite = favoriteIds.contains(pokemon.id))
                    }
                    return@withContext RepositoryResult.Success(
                        data = listWithFavs,
                        isFromCache = true,
                        timestamp = cacheManager.getLastSyncTimestamp()
                    )
                }
            }

            // 2. Try fetching from network API
            try {
                val response = apiService.getPokemonList(limit = 151, offset = 0)
                val fetchedList = mutableListOf<Pokemon>()

                for ((index, item) in response.results.withIndex()) {
                    val pokemonId = index + 1
                    try {
                        val detail = apiService.getPokemonDetail(pokemonId)
                        val types = detail.types.map { it.type.name.replaceFirstChar { char -> char.uppercase() } }
                        val imageUrl = detail.sprites.other?.officialArtwork?.frontDefault
                            ?: detail.sprites.frontDefault
                            ?: "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/$pokemonId.png"

                        val stats = detail.stats.map { statEntry ->
                            val statName = when (statEntry.stat.name.lowercase()) {
                                "hp" -> "HP"
                                "attack" -> "Ataque"
                                "defense" -> "Defensa"
                                "special-attack" -> "At. Esp."
                                "special-defense" -> "Def. Esp."
                                "speed" -> "Velocidad"
                                else -> statEntry.stat.name.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
                            }
                            PokemonStat(name = statName, value = statEntry.baseStat)
                        }

                        val gen = when {
                            pokemonId <= 151 -> "Kanto"
                            pokemonId <= 251 -> "Johto"
                            pokemonId <= 386 -> "Hoenn"
                            else -> "Sinnoh"
                        }

                        val pokemon = Pokemon(
                            id = pokemonId,
                            name = detail.name.replaceFirstChar { it.uppercase() },
                            types = types,
                            imageUrl = imageUrl,
                            height = detail.height / 10f, // decimeters to meters
                            weight = detail.weight / 10f, // hectograms to kg
                            stats = stats,
                            isFavorite = favoriteIds.contains(pokemonId),
                            generation = gen,
                            description = "Pokémon conocido en la región de $gen. ID oficial #${pokemonId.toString().padStart(3, '0')}."
                        )
                        fetchedList.add(pokemon)
                    } catch (e: Exception) {
                        // If individual detail fails, construct basic item
                        val basicPokemon = createFallbackPokemon(pokemonId, item.name, favoriteIds)
                        fetchedList.add(basicPokemon)
                    }
                }

                if (fetchedList.isNotEmpty()) {
                    cacheManager.savePokemonList(fetchedList)
                    return@withContext RepositoryResult.Success(
                        data = fetchedList,
                        isFromCache = false,
                        timestamp = cacheManager.getLastSyncTimestamp()
                    )
                }
            } catch (networkError: Exception) {
                // 3. On Network Error: fallback to local cache or embedded offline catalog
                val cached = cacheManager.getCachedPokemonList()
                if (!cached.isNullOrEmpty()) {
                    val listWithFavs = cached.map { pokemon ->
                        pokemon.copy(isFavorite = favoriteIds.contains(pokemon.id))
                    }
                    return@withContext RepositoryResult.Success(
                        data = listWithFavs,
                        isFromCache = true,
                        timestamp = cacheManager.getLastSyncTimestamp() + " (Modo Offline)"
                    )
                }
            }

            // Fallback: Embedded Initial Offline Catalog
            val offlineCatalog = getEmbeddedOfflineCatalog(favoriteIds)
            cacheManager.savePokemonList(offlineCatalog)
            return@withContext RepositoryResult.Success(
                data = offlineCatalog,
                isFromCache = true,
                timestamp = "Caché Offline Inicial"
            )
        }

    /**
     * Toggle favorite state for a given Pokémon ID.
     */
    suspend fun toggleFavorite(pokemonId: Int): Set<Int> = withContext(Dispatchers.IO) {
        val currentFavs = cacheManager.getFavoriteIds().toMutableSet()
        if (currentFavs.contains(pokemonId)) {
            currentFavs.remove(pokemonId)
        } else {
            currentFavs.add(pokemonId)
        }
        cacheManager.saveFavorites(currentFavs)

        // Update cached list with new favorite status
        val cached = cacheManager.getCachedPokemonList()
        if (!cached.isNullOrEmpty()) {
            val updated = cached.map { p ->
                if (p.id == pokemonId) p.copy(isFavorite = currentFavs.contains(pokemonId)) else p
            }
            cacheManager.savePokemonList(updated)
        }
        currentFavs
    }

    private fun createFallbackPokemon(id: Int, rawName: String, favoriteIds: Set<Int>): Pokemon {
        val name = rawName.replaceFirstChar { it.uppercase() }
        val imageUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/$id.png"
        return Pokemon(
            id = id,
            name = name,
            types = listOf("Normal"),
            imageUrl = imageUrl,
            height = 1.0f,
            weight = 10.0f,
            stats = listOf(
                PokemonStat("HP", 60),
                PokemonStat("Ataque", 65),
                PokemonStat("Defensa", 60),
                PokemonStat("Velocidad", 70)
            ),
            isFavorite = favoriteIds.contains(id),
            generation = if (id <= 151) "Kanto" else "Johto"
        )
    }

    private fun getEmbeddedOfflineCatalog(favoriteIds: Set<Int>): List<Pokemon> {
        val rawData = listOf(
            Triple(1, "Bulbasaur", listOf("Planta", "Veneno")),
            Triple(2, "Ivysaur", listOf("Planta", "Veneno")),
            Triple(3, "Venusaur", listOf("Planta", "Veneno")),
            Triple(4, "Charmander", listOf("Fuego")),
            Triple(5, "Charmeleon", listOf("Fuego")),
            Triple(6, "Charizard", listOf("Fuego", "Volador")),
            Triple(7, "Squirtle", listOf("Agua")),
            Triple(8, "Wartortle", listOf("Agua")),
            Triple(9, "Blastoise", listOf("Agua")),
            Triple(10, "Caterpie", listOf("Bicho")),
            Triple(12, "Butterfree", listOf("Bicho", "Volador")),
            Triple(16, "Pidgey", listOf("Normal", "Volador")),
            Triple(25, "Pikachu", listOf("Eléctrico")),
            Triple(26, "Raichu", listOf("Eléctrico")),
            Triple(35, "Clefairy", listOf("Hada")),
            Triple(37, "Vulpix", listOf("Fuego")),
            Triple(39, "Jigglypuff", listOf("Normal", "Hada")),
            Triple(52, "Meowth", listOf("Normal")),
            Triple(54, "Psyduck", listOf("Agua")),
            Triple(63, "Abra", listOf("Psíquico")),
            Triple(64, "Kadabra", listOf("Psíquico")),
            Triple(65, "Alakazam", listOf("Psíquico")),
            Triple(66, "Machop", listOf("Lucha")),
            Triple(74, "Geodude", listOf("Roca", "Tierra")),
            Triple(92, "Gastly", listOf("Fantasma", "Veneno")),
            Triple(94, "Gengar", listOf("Fantasma", "Veneno")),
            Triple(95, "Onix", listOf("Roca", "Tierra")),
            Triple(104, "Cubone", listOf("Tierra")),
            Triple(129, "Magikarp", listOf("Agua")),
            Triple(130, "Gyarados", listOf("Agua", "Volador")),
            Triple(131, "Lapras", listOf("Agua", "Hielo")),
            Triple(133, "Eevee", listOf("Normal")),
            Triple(134, "Vaporeon", listOf("Agua")),
            Triple(135, "Jolteon", listOf("Eléctrico")),
            Triple(136, "Flareon", listOf("Fuego")),
            Triple(143, "Snorlax", listOf("Normal")),
            Triple(147, "Dratini", listOf("Dragón")),
            Triple(149, "Dragonite", listOf("Dragón", "Volador")),
            Triple(150, "Mewtwo", listOf("Psíquico")),
            Triple(151, "Mew", listOf("Psíquico"))
        )

        return rawData.map { (id, name, types) ->
            Pokemon(
                id = id,
                name = name,
                types = types,
                imageUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/$id.png",
                height = 0.5f + (id % 5) * 0.4f,
                weight = 5.0f + (id % 10) * 8.5f,
                stats = listOf(
                    PokemonStat("HP", 45 + (id % 50)),
                    PokemonStat("Ataque", 50 + (id % 60)),
                    PokemonStat("Defensa", 48 + (id % 55)),
                    PokemonStat("At. Esp.", 55 + (id % 65)),
                    PokemonStat("Def. Esp.", 50 + (id % 60)),
                    PokemonStat("Velocidad", 45 + (id % 70))
                ),
                isFavorite = favoriteIds.contains(id),
                generation = if (id <= 151) "Kanto" else "Johto",
                description = "$name es un Pokémon tipo ${types.joinToString("/")}. Datos precargados para uso offline."
            )
        }
    }
}

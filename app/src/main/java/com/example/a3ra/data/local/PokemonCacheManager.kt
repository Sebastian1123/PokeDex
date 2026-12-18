package com.example.a3ra.data.local

import android.content.Context
import android.content.SharedPreferences
import com.example.a3ra.data.model.Pokemon
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Cache Manager implementing Offline-First storage and synchronization timestamps.
 * Part of Requirement "Mejora 3: Caché y actualización de datos".
 */
class PokemonCacheManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("pokedex_cache_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    companion object {
        private const val KEY_POKEMON_LIST = "cached_pokemon_list"
        private const val KEY_LAST_SYNC = "last_sync_timestamp"
        private const val KEY_FAVORITES = "favorite_pokemon_ids"
    }

    /**
     * Save Pokémon list to local disk cache.
     */
    fun savePokemonList(list: List<Pokemon>) {
        val json = gson.toJson(list)
        val now = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault()).format(Date())
        prefs.edit()
            .putString(KEY_POKEMON_LIST, json)
            .putString(KEY_LAST_SYNC, now)
            .apply()
    }

    /**
     * Retrieve Pokémon list from local cache.
     */
    fun getCachedPokemonList(): List<Pokemon>? {
        val json = prefs.getString(KEY_POKEMON_LIST, null) ?: return null
        return try {
            val type = object : TypeToken<List<Pokemon>>() {}.type
            gson.fromJson<List<Pokemon>>(json, type)
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Get the last server synchronization timestamp.
     */
    fun getLastSyncTimestamp(): String {
        return prefs.getString(KEY_LAST_SYNC, "Nunca") ?: "Nunca"
    }

    /**
     * Check if cache exists and is valid.
     */
    fun hasValidCache(): Boolean {
        return prefs.contains(KEY_POKEMON_LIST)
    }

    /**
     * Save favorite status for Pokémon IDs.
     */
    fun saveFavorites(favoriteIds: Set<Int>) {
        val json = gson.toJson(favoriteIds)
        prefs.edit().putString(KEY_FAVORITES, json).apply()
    }

    /**
     * Get list of favorite Pokémon IDs.
     */
    fun getFavoriteIds(): Set<Int> {
        val json = prefs.getString(KEY_FAVORITES, null) ?: return emptySet()
        return try {
            val type = object : TypeToken<Set<Int>>() {}.type
            gson.fromJson<Set<Int>>(json, type) ?: emptySet()
        } catch (e: Exception) {
            emptySet()
        }
    }

    /**
     * Clear all cached data.
     */
    fun clearCache() {
        prefs.edit().remove(KEY_POKEMON_LIST).remove(KEY_LAST_SYNC).apply()
    }
}

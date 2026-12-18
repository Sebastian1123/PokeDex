package com.example.a3ra.data.model

import androidx.compose.ui.graphics.Color
import com.google.gson.annotations.SerializedName

/**
 * Domain entity representing a Pokémon.
 */
data class Pokemon(
    val id: Int,
    val name: String,
    val types: List<String>,
    val imageUrl: String,
    val height: Float = 0f, // in meters
    val weight: Float = 0f, // in kg
    val stats: List<PokemonStat> = emptyList(),
    val isFavorite: Boolean = false,
    val generation: String = "Kanto",
    val description: String = ""
)

/**
 * Represents a base stat for a Pokémon.
 */
data class PokemonStat(
    val name: String,
    val value: Int,
    val maxValue: Int = 255
)

/**
 * Enum for Pokémon Generations/Regions for dynamic filtering.
 */
enum class PokemonRegion(val displayName: String, val generationId: Int, val idRange: IntRange) {
    ALL("Todas las Regiones", 0, 1..1025),
    KANTO("Kanto (Gen 1)", 1, 1..151),
    JOHTO("Johto (Gen 2)", 2, 152..251),
    HOENN("Hoenn (Gen 3)", 3, 252..386),
    SINNOH("Sinnoh (Gen 4)", 4, 387..493),
    UNOVA("Unova (Gen 5)", 5, 494..649)
}

/**
 * Pokémon Element Types and associated Material3 theme color palette.
 */
enum class PokemonTypeColor(val typeName: String, val color: Color, val onColor: Color) {
    FIRE("Fuego", Color(0xFFFF5722), Color.White),
    WATER("Agua", Color(0xFF2196F3), Color.White),
    GRASS("Planta", Color(0xFF4CAF50), Color.White),
    ELECTRIC("Eléctrico", Color(0xFFFFEB3B), Color(0xFF333333)),
    ICE("Hielo", Color(0xFF00BCD4), Color.Black),
    FIGHTING("Lucha", Color(0xFFC62828), Color.White),
    POISON("Veneno", Color(0xFF9C27B0), Color.White),
    GROUND("Tierra", Color(0xFF795548), Color.White),
    FLYING("Volador", Color(0xFF90CAF9), Color.Black),
    PSYCHIC("Psíquico", Color(0xFFE91E63), Color.White),
    BUG("Bicho", Color(0xFF8BC34A), Color.Black),
    ROCK("Roca", Color(0xFF8D6E63), Color.White),
    GHOST("Fantasma", Color(0xFF673AB7), Color.White),
    DRAGON("Dragón", Color(0xFF3F51B5), Color.White),
    DARK("Siniestro", Color(0xFF424242), Color.White),
    STEEL("Acero", Color(0xFF78909C), Color.White),
    FAIRY("Hada", Color(0xFFF48FB1), Color.Black),
    NORMAL("Normal", Color(0xFF9E9E9E), Color.White);

    companion object {
        fun getColorForType(type: String): Color {
            val normalized = type.lowercase().trim()
            return when {
                normalized.contains("fire") || normalized.contains("fuego") -> FIRE.color
                normalized.contains("water") || normalized.contains("agua") -> WATER.color
                normalized.contains("grass") || normalized.contains("planta") -> GRASS.color
                normalized.contains("electric") || normalized.contains("eléctrico") || normalized.contains("electrico") -> ELECTRIC.color
                normalized.contains("ice") || normalized.contains("hielo") -> ICE.color
                normalized.contains("fighting") || normalized.contains("lucha") -> FIGHTING.color
                normalized.contains("poison") || normalized.contains("veneno") -> POISON.color
                normalized.contains("ground") || normalized.contains("tierra") -> GROUND.color
                normalized.contains("flying") || normalized.contains("volador") -> FLYING.color
                normalized.contains("psychic") || normalized.contains("psíquico") || normalized.contains("psiquico") -> PSYCHIC.color
                normalized.contains("bug") || normalized.contains("bicho") -> BUG.color
                normalized.contains("rock") || normalized.contains("roca") -> ROCK.color
                normalized.contains("ghost") || normalized.contains("fantasma") -> GHOST.color
                normalized.contains("dragon") || normalized.contains("dragón") || normalized.contains("dragon") -> DRAGON.color
                normalized.contains("dark") || normalized.contains("siniestro") -> DARK.color
                normalized.contains("steel") || normalized.contains("acero") -> STEEL.color
                normalized.contains("fairy") || normalized.contains("hada") -> FAIRY.color
                else -> NORMAL.color
            }
        }
    }
}

// Retrofit API Response DTOs
data class PokemonListResponse(
    val count: Int,
    val next: String?,
    val previous: String?,
    val results: List<NamedApiResource>
)

data class NamedApiResource(
    val name: String,
    val url: String
)

data class PokemonDetailResponse(
    val id: Int,
    val name: String,
    val height: Int,
    val weight: Int,
    val types: List<TypeEntry>,
    val stats: List<StatEntry>,
    val sprites: Sprites
)

data class TypeEntry(
    val slot: Int,
    val type: NamedApiResource
)

data class StatEntry(
    @SerializedName("base_stat") val baseStat: Int,
    val stat: NamedApiResource
)

data class Sprites(
    @SerializedName("front_default") val frontDefault: String?,
    val other: OtherSprites?
)

data class OtherSprites(
    @SerializedName("official-artwork") val officialArtwork: OfficialArtwork?
)

data class OfficialArtwork(
    @SerializedName("front_default") val frontDefault: String?
)

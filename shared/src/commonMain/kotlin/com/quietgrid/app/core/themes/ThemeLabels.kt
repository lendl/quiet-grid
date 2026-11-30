package com.quietgrid.app.core.themes

import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.theme_animals
import com.quietgrid.shared.resources.theme_art
import com.quietgrid.shared.resources.theme_bodyparts
import com.quietgrid.shared.resources.theme_clothing
import com.quietgrid.shared.resources.theme_emotions
import com.quietgrid.shared.resources.theme_fallback
import com.quietgrid.shared.resources.theme_fantasy
import com.quietgrid.shared.resources.theme_food
import com.quietgrid.shared.resources.theme_geography
import com.quietgrid.shared.resources.theme_halloween
import com.quietgrid.shared.resources.theme_home
import com.quietgrid.shared.resources.theme_music
import com.quietgrid.shared.resources.theme_nature
import com.quietgrid.shared.resources.theme_professions
import com.quietgrid.shared.resources.theme_school
import com.quietgrid.shared.resources.theme_space
import com.quietgrid.shared.resources.theme_sports
import com.quietgrid.shared.resources.theme_technology
import com.quietgrid.shared.resources.theme_transport
import com.quietgrid.shared.resources.theme_weather
import org.jetbrains.compose.resources.StringResource

fun themeLabelRes(themeId: String): StringResource = when (themeId) {
    "animals" -> Res.string.theme_animals
    "food" -> Res.string.theme_food
    "nature" -> Res.string.theme_nature
    "weather" -> Res.string.theme_weather
    "sports" -> Res.string.theme_sports
    "clothing" -> Res.string.theme_clothing
    "transport" -> Res.string.theme_transport
    "home" -> Res.string.theme_home
    "professions" -> Res.string.theme_professions
    "emotions" -> Res.string.theme_emotions
    "space" -> Res.string.theme_space
    "art" -> Res.string.theme_art
    "bodyparts" -> Res.string.theme_bodyparts
    "school" -> Res.string.theme_school
    "music" -> Res.string.theme_music
    "technology" -> Res.string.theme_technology
    "geography" -> Res.string.theme_geography
    "fantasy" -> Res.string.theme_fantasy
    "halloween" -> Res.string.theme_halloween
    else -> Res.string.theme_fallback
}

private val THEME_ICONS: Map<String, String> = mapOf(
    "animals" to "🐾",
    "food" to "🍎",
    "nature" to "🌿",
    "weather" to "⛅",
    "sports" to "⚽",
    "clothing" to "👕",
    "transport" to "🚗",
    "home" to "🏠",
    "professions" to "💼",
    "emotions" to "🙂",
    "space" to "🚀",
    "art" to "🎨",
    "bodyparts" to "🧍",
    "school" to "🏫",
    "music" to "🎵",
    "technology" to "💻",
    "geography" to "🗺️",
    "fantasy" to "🐉",
    "halloween" to "🎃",
)

fun themeIcon(themeId: String): String? = THEME_ICONS[themeId]

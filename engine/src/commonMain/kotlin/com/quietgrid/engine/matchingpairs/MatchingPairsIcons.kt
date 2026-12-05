package com.quietgrid.engine.matchingpairs

data class MatchingPairsIconCategory(val id: String, val icons: List<String>)

val MATCHINGPAIRS_ICON_CATEGORIES: List<MatchingPairsIconCategory> = listOf(
    MatchingPairsIconCategory(
        "animals",
        listOf("🐶", "🐱", "🐭", "🐹", "🐰", "🦊", "🐻", "🐼", "🐨", "🐯", "🦁", "🐮", "🐷", "🐸", "🐵", "🐔"),
    ),
    MatchingPairsIconCategory(
        "creatures",
        listOf("🐝", "🐞", "🦋", "🐌", "🐛", "🐜", "🐢", "🐍", "🐙", "🦀", "🐠", "🐬", "🐳", "🦑"),
    ),
    MatchingPairsIconCategory(
        "fruit",
        listOf("🍎", "🍐", "🍋", "🍌", "🍉", "🍇", "🍓", "🍒", "🍑", "🍍", "🥝", "🥑", "🍆", "🥕", "🌽"),
    ),
    MatchingPairsIconCategory(
        "food",
        listOf("🍕", "🍔", "🍟", "🌭", "🌮", "🍩", "🍪", "🎂", "🍰", "🍫", "🍿", "🧀", "🥐", "🍞", "🍦"),
    ),
    MatchingPairsIconCategory(
        "nature",
        listOf("🌙", "⭐", "🌈", "🌵", "🌲", "🌴", "🌻", "🌷", "🍀", "🍁", "🍄", "🌊", "🔥", "⛄", "⚡"),
    ),
    MatchingPairsIconCategory(
        "objects",
        listOf("🎈", "🎁", "🔑", "🔔", "💡", "📚", "📎", "🔒", "⏰", "📷", "🎸", "🎺", "🥁", "🎨", "🎲"),
    ),
    MatchingPairsIconCategory(
        "sports",
        listOf("⚽", "🏀", "🏈", "⚾", "🏐", "🏉", "🎱", "🏓", "🏸", "🥊", "⛳", "🎳", "🏒", "🎯", "🏆"),
    ),
    MatchingPairsIconCategory(
        "transport",
        listOf("🚗", "🚌", "🚑", "🚒", "🚓", "🚜", "🚲", "🛴", "🚂", "🚀", "🚁", "⛵", "🚢", "🚚", "🛵"),
    ),
)

private val CATEGORY_BY_ICON: Map<String, String> =
    MATCHINGPAIRS_ICON_CATEGORIES.flatMap { category -> category.icons.map { it to category.id } }.toMap()

fun matchingPairsIconCategory(icon: String): String? = CATEGORY_BY_ICON[icon]

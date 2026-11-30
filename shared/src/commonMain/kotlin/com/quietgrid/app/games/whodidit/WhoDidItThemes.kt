package com.quietgrid.app.games.whodidit

import com.quietgrid.engine.whodidit.WhoDidItTrait
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.whodidit_theme_bakery_case1_crime_item
import com.quietgrid.shared.resources.whodidit_theme_bakery_case1_crime_motive
import com.quietgrid.shared.resources.whodidit_theme_bakery_case1_crime_place
import com.quietgrid.shared.resources.whodidit_theme_bakery_case1_culprit
import com.quietgrid.shared.resources.whodidit_theme_bakery_case1_question
import com.quietgrid.shared.resources.whodidit_theme_bakery_case1_reveal
import com.quietgrid.shared.resources.whodidit_theme_bakery_case1_reveal_motive
import com.quietgrid.shared.resources.whodidit_theme_bakery_case1_title
import com.quietgrid.shared.resources.whodidit_theme_bakery_items
import com.quietgrid.shared.resources.whodidit_theme_bakery_motives
import com.quietgrid.shared.resources.whodidit_theme_bakery_place_preps
import com.quietgrid.shared.resources.whodidit_theme_bakery_places
import com.quietgrid.shared.resources.whodidit_theme_bakery_suspects
import com.quietgrid.shared.resources.whodidit_theme_bakery_title
import com.quietgrid.shared.resources.whodidit_theme_castle_case1_crime_item
import com.quietgrid.shared.resources.whodidit_theme_castle_case1_crime_motive
import com.quietgrid.shared.resources.whodidit_theme_castle_case1_crime_place
import com.quietgrid.shared.resources.whodidit_theme_castle_case1_culprit
import com.quietgrid.shared.resources.whodidit_theme_castle_case1_question
import com.quietgrid.shared.resources.whodidit_theme_castle_case1_reveal
import com.quietgrid.shared.resources.whodidit_theme_castle_case1_reveal_motive
import com.quietgrid.shared.resources.whodidit_theme_castle_case1_title
import com.quietgrid.shared.resources.whodidit_theme_castle_items
import com.quietgrid.shared.resources.whodidit_theme_castle_motives
import com.quietgrid.shared.resources.whodidit_theme_castle_place_preps
import com.quietgrid.shared.resources.whodidit_theme_castle_places
import com.quietgrid.shared.resources.whodidit_theme_castle_suspects
import com.quietgrid.shared.resources.whodidit_theme_castle_title
import com.quietgrid.shared.resources.whodidit_theme_farm_case1_crime_item
import com.quietgrid.shared.resources.whodidit_theme_farm_case1_crime_motive
import com.quietgrid.shared.resources.whodidit_theme_farm_case1_crime_place
import com.quietgrid.shared.resources.whodidit_theme_farm_case1_culprit
import com.quietgrid.shared.resources.whodidit_theme_farm_case1_question
import com.quietgrid.shared.resources.whodidit_theme_farm_case1_reveal
import com.quietgrid.shared.resources.whodidit_theme_farm_case1_reveal_motive
import com.quietgrid.shared.resources.whodidit_theme_farm_case1_title
import com.quietgrid.shared.resources.whodidit_theme_farm_items
import com.quietgrid.shared.resources.whodidit_theme_farm_motives
import com.quietgrid.shared.resources.whodidit_theme_farm_place_preps
import com.quietgrid.shared.resources.whodidit_theme_farm_places
import com.quietgrid.shared.resources.whodidit_theme_farm_suspects
import com.quietgrid.shared.resources.whodidit_theme_farm_title
import com.quietgrid.shared.resources.whodidit_theme_hotel_case1_crime_item
import com.quietgrid.shared.resources.whodidit_theme_hotel_case1_crime_motive
import com.quietgrid.shared.resources.whodidit_theme_hotel_case1_crime_place
import com.quietgrid.shared.resources.whodidit_theme_hotel_case1_culprit
import com.quietgrid.shared.resources.whodidit_theme_hotel_case1_question
import com.quietgrid.shared.resources.whodidit_theme_hotel_case1_reveal
import com.quietgrid.shared.resources.whodidit_theme_hotel_case1_reveal_motive
import com.quietgrid.shared.resources.whodidit_theme_hotel_case1_title
import com.quietgrid.shared.resources.whodidit_theme_hotel_items
import com.quietgrid.shared.resources.whodidit_theme_hotel_motives
import com.quietgrid.shared.resources.whodidit_theme_hotel_place_preps
import com.quietgrid.shared.resources.whodidit_theme_hotel_places
import com.quietgrid.shared.resources.whodidit_theme_hotel_suspects
import com.quietgrid.shared.resources.whodidit_theme_hotel_title
import com.quietgrid.shared.resources.whodidit_theme_manor_case1_crime_item
import com.quietgrid.shared.resources.whodidit_theme_manor_case1_crime_motive
import com.quietgrid.shared.resources.whodidit_theme_manor_case1_crime_place
import com.quietgrid.shared.resources.whodidit_theme_manor_case1_culprit
import com.quietgrid.shared.resources.whodidit_theme_manor_case1_question
import com.quietgrid.shared.resources.whodidit_theme_manor_case1_reveal
import com.quietgrid.shared.resources.whodidit_theme_manor_case1_reveal_motive
import com.quietgrid.shared.resources.whodidit_theme_manor_case1_title
import com.quietgrid.shared.resources.whodidit_theme_manor_items
import com.quietgrid.shared.resources.whodidit_theme_manor_motives
import com.quietgrid.shared.resources.whodidit_theme_manor_place_preps
import com.quietgrid.shared.resources.whodidit_theme_manor_places
import com.quietgrid.shared.resources.whodidit_theme_manor_suspects
import com.quietgrid.shared.resources.whodidit_theme_manor_title
import com.quietgrid.shared.resources.whodidit_theme_museum_case1_crime_item
import com.quietgrid.shared.resources.whodidit_theme_museum_case1_crime_motive
import com.quietgrid.shared.resources.whodidit_theme_museum_case1_crime_place
import com.quietgrid.shared.resources.whodidit_theme_museum_case1_culprit
import com.quietgrid.shared.resources.whodidit_theme_museum_case1_question
import com.quietgrid.shared.resources.whodidit_theme_museum_case1_reveal
import com.quietgrid.shared.resources.whodidit_theme_museum_case1_reveal_motive
import com.quietgrid.shared.resources.whodidit_theme_museum_case1_title
import com.quietgrid.shared.resources.whodidit_theme_museum_items
import com.quietgrid.shared.resources.whodidit_theme_museum_motives
import com.quietgrid.shared.resources.whodidit_theme_museum_place_preps
import com.quietgrid.shared.resources.whodidit_theme_museum_places
import com.quietgrid.shared.resources.whodidit_theme_museum_suspects
import com.quietgrid.shared.resources.whodidit_theme_museum_title
import com.quietgrid.shared.resources.whodidit_theme_train_case1_crime_item
import com.quietgrid.shared.resources.whodidit_theme_train_case1_crime_motive
import com.quietgrid.shared.resources.whodidit_theme_train_case1_crime_place
import com.quietgrid.shared.resources.whodidit_theme_train_case1_culprit
import com.quietgrid.shared.resources.whodidit_theme_train_case1_question
import com.quietgrid.shared.resources.whodidit_theme_train_case1_reveal
import com.quietgrid.shared.resources.whodidit_theme_train_case1_reveal_motive
import com.quietgrid.shared.resources.whodidit_theme_train_case1_title
import com.quietgrid.shared.resources.whodidit_theme_train_items
import com.quietgrid.shared.resources.whodidit_theme_train_motives
import com.quietgrid.shared.resources.whodidit_theme_train_place_preps
import com.quietgrid.shared.resources.whodidit_theme_train_places
import com.quietgrid.shared.resources.whodidit_theme_train_suspects
import com.quietgrid.shared.resources.whodidit_theme_train_title
import com.quietgrid.shared.resources.whodidit_trait_item_cloth_first
import com.quietgrid.shared.resources.whodidit_trait_item_cloth_first_neg
import com.quietgrid.shared.resources.whodidit_trait_item_cloth_label
import com.quietgrid.shared.resources.whodidit_trait_item_cloth_neg
import com.quietgrid.shared.resources.whodidit_trait_item_cloth_predicate
import com.quietgrid.shared.resources.whodidit_trait_item_heavy_first
import com.quietgrid.shared.resources.whodidit_trait_item_heavy_first_neg
import com.quietgrid.shared.resources.whodidit_trait_item_heavy_label
import com.quietgrid.shared.resources.whodidit_trait_item_heavy_neg
import com.quietgrid.shared.resources.whodidit_trait_item_heavy_predicate
import com.quietgrid.shared.resources.whodidit_trait_item_light_first
import com.quietgrid.shared.resources.whodidit_trait_item_light_first_neg
import com.quietgrid.shared.resources.whodidit_trait_item_light_label
import com.quietgrid.shared.resources.whodidit_trait_item_light_neg
import com.quietgrid.shared.resources.whodidit_trait_item_light_predicate
import com.quietgrid.shared.resources.whodidit_trait_item_metal_first
import com.quietgrid.shared.resources.whodidit_trait_item_metal_first_neg
import com.quietgrid.shared.resources.whodidit_trait_item_metal_label
import com.quietgrid.shared.resources.whodidit_trait_item_metal_neg
import com.quietgrid.shared.resources.whodidit_trait_item_metal_predicate
import com.quietgrid.shared.resources.whodidit_trait_item_wood_first
import com.quietgrid.shared.resources.whodidit_trait_item_wood_first_neg
import com.quietgrid.shared.resources.whodidit_trait_item_wood_label
import com.quietgrid.shared.resources.whodidit_trait_item_wood_neg
import com.quietgrid.shared.resources.whodidit_trait_item_wood_predicate
import com.quietgrid.shared.resources.whodidit_trait_place_indoor_first
import com.quietgrid.shared.resources.whodidit_trait_place_indoor_first_neg
import com.quietgrid.shared.resources.whodidit_trait_place_indoor_label
import com.quietgrid.shared.resources.whodidit_trait_place_indoor_neg
import com.quietgrid.shared.resources.whodidit_trait_place_indoor_predicate
import com.quietgrid.shared.resources.whodidit_trait_place_outdoor_first
import com.quietgrid.shared.resources.whodidit_trait_place_outdoor_first_neg
import com.quietgrid.shared.resources.whodidit_trait_place_outdoor_label
import com.quietgrid.shared.resources.whodidit_trait_place_outdoor_neg
import com.quietgrid.shared.resources.whodidit_trait_place_outdoor_predicate
import com.quietgrid.shared.resources.whodidit_trait_suspect_glasses_first
import com.quietgrid.shared.resources.whodidit_trait_suspect_glasses_first_neg
import com.quietgrid.shared.resources.whodidit_trait_suspect_glasses_label
import com.quietgrid.shared.resources.whodidit_trait_suspect_glasses_neg
import com.quietgrid.shared.resources.whodidit_trait_suspect_glasses_predicate
import com.quietgrid.shared.resources.whodidit_trait_suspect_hat_first
import com.quietgrid.shared.resources.whodidit_trait_suspect_hat_first_neg
import com.quietgrid.shared.resources.whodidit_trait_suspect_hat_label
import com.quietgrid.shared.resources.whodidit_trait_suspect_hat_neg
import com.quietgrid.shared.resources.whodidit_trait_suspect_hat_predicate
import com.quietgrid.shared.resources.whodidit_trait_suspect_scarf_first
import com.quietgrid.shared.resources.whodidit_trait_suspect_scarf_first_neg
import com.quietgrid.shared.resources.whodidit_trait_suspect_scarf_label
import com.quietgrid.shared.resources.whodidit_trait_suspect_scarf_neg
import com.quietgrid.shared.resources.whodidit_trait_suspect_scarf_predicate
import com.quietgrid.shared.resources.whodidit_trait_suspect_short_first
import com.quietgrid.shared.resources.whodidit_trait_suspect_short_first_neg
import com.quietgrid.shared.resources.whodidit_trait_suspect_short_label
import com.quietgrid.shared.resources.whodidit_trait_suspect_short_neg
import com.quietgrid.shared.resources.whodidit_trait_suspect_short_predicate
import com.quietgrid.shared.resources.whodidit_trait_suspect_tall_first
import com.quietgrid.shared.resources.whodidit_trait_suspect_tall_first_neg
import com.quietgrid.shared.resources.whodidit_trait_suspect_tall_label
import com.quietgrid.shared.resources.whodidit_trait_suspect_tall_neg
import com.quietgrid.shared.resources.whodidit_trait_suspect_tall_predicate
import org.jetbrains.compose.resources.StringArrayResource
import org.jetbrains.compose.resources.StringResource

data class WhoDidItCaseRes(
    val title: StringResource,
    val question: StringResource,
    val culpritNoun: StringResource,
    val crimePlace: StringResource,
    val crimeItem: StringResource,
    val crimeMotive: StringResource,
    val reveal: StringResource,
    val revealMotive: StringResource,
)

data class WhoDidItThemeRes(
    val title: StringResource,
    val suspects: StringArrayResource,
    val places: StringArrayResource,
    val placePreps: StringArrayResource,
    val items: StringArrayResource,
    val motives: StringArrayResource,
    val cases: List<WhoDidItCaseRes>,
)

data class WhoDidItTraitRes(
    val icon: String,
    val label: StringResource,
    val predicate: StringResource,
    val negPredicate: StringResource,
    val firstPerson: StringResource,
    val firstPersonNeg: StringResource,
)

private fun themeRes(title: StringResource, suspects: StringArrayResource, places: StringArrayResource, placePreps: StringArrayResource, items: StringArrayResource, motives: StringArrayResource, vararg cases: WhoDidItCaseRes) =
    WhoDidItThemeRes(title, suspects, places, placePreps, items, motives, cases.toList())

val WHODIDIT_THEME_RES: Map<String, WhoDidItThemeRes> = mapOf(
    "bakery" to themeRes(
        Res.string.whodidit_theme_bakery_title,
        Res.array.whodidit_theme_bakery_suspects,
        Res.array.whodidit_theme_bakery_places,
        Res.array.whodidit_theme_bakery_place_preps,
        Res.array.whodidit_theme_bakery_items,
        Res.array.whodidit_theme_bakery_motives,
        WhoDidItCaseRes(
            Res.string.whodidit_theme_bakery_case1_title, Res.string.whodidit_theme_bakery_case1_question, Res.string.whodidit_theme_bakery_case1_culprit, Res.string.whodidit_theme_bakery_case1_crime_place, Res.string.whodidit_theme_bakery_case1_crime_item, Res.string.whodidit_theme_bakery_case1_crime_motive, Res.string.whodidit_theme_bakery_case1_reveal, Res.string.whodidit_theme_bakery_case1_reveal_motive,
        ),
    ),
    "farm" to themeRes(
        Res.string.whodidit_theme_farm_title,
        Res.array.whodidit_theme_farm_suspects,
        Res.array.whodidit_theme_farm_places,
        Res.array.whodidit_theme_farm_place_preps,
        Res.array.whodidit_theme_farm_items,
        Res.array.whodidit_theme_farm_motives,
        WhoDidItCaseRes(
            Res.string.whodidit_theme_farm_case1_title, Res.string.whodidit_theme_farm_case1_question, Res.string.whodidit_theme_farm_case1_culprit, Res.string.whodidit_theme_farm_case1_crime_place, Res.string.whodidit_theme_farm_case1_crime_item, Res.string.whodidit_theme_farm_case1_crime_motive, Res.string.whodidit_theme_farm_case1_reveal, Res.string.whodidit_theme_farm_case1_reveal_motive,
        ),
    ),
    "castle" to themeRes(
        Res.string.whodidit_theme_castle_title,
        Res.array.whodidit_theme_castle_suspects,
        Res.array.whodidit_theme_castle_places,
        Res.array.whodidit_theme_castle_place_preps,
        Res.array.whodidit_theme_castle_items,
        Res.array.whodidit_theme_castle_motives,
        WhoDidItCaseRes(
            Res.string.whodidit_theme_castle_case1_title, Res.string.whodidit_theme_castle_case1_question, Res.string.whodidit_theme_castle_case1_culprit, Res.string.whodidit_theme_castle_case1_crime_place, Res.string.whodidit_theme_castle_case1_crime_item, Res.string.whodidit_theme_castle_case1_crime_motive, Res.string.whodidit_theme_castle_case1_reveal, Res.string.whodidit_theme_castle_case1_reveal_motive,
        ),
    ),
    "museum" to themeRes(
        Res.string.whodidit_theme_museum_title,
        Res.array.whodidit_theme_museum_suspects,
        Res.array.whodidit_theme_museum_places,
        Res.array.whodidit_theme_museum_place_preps,
        Res.array.whodidit_theme_museum_items,
        Res.array.whodidit_theme_museum_motives,
        WhoDidItCaseRes(
            Res.string.whodidit_theme_museum_case1_title, Res.string.whodidit_theme_museum_case1_question, Res.string.whodidit_theme_museum_case1_culprit, Res.string.whodidit_theme_museum_case1_crime_place, Res.string.whodidit_theme_museum_case1_crime_item, Res.string.whodidit_theme_museum_case1_crime_motive, Res.string.whodidit_theme_museum_case1_reveal, Res.string.whodidit_theme_museum_case1_reveal_motive,
        ),
    ),
    "hotel" to themeRes(
        Res.string.whodidit_theme_hotel_title,
        Res.array.whodidit_theme_hotel_suspects,
        Res.array.whodidit_theme_hotel_places,
        Res.array.whodidit_theme_hotel_place_preps,
        Res.array.whodidit_theme_hotel_items,
        Res.array.whodidit_theme_hotel_motives,
        WhoDidItCaseRes(
            Res.string.whodidit_theme_hotel_case1_title, Res.string.whodidit_theme_hotel_case1_question, Res.string.whodidit_theme_hotel_case1_culprit, Res.string.whodidit_theme_hotel_case1_crime_place, Res.string.whodidit_theme_hotel_case1_crime_item, Res.string.whodidit_theme_hotel_case1_crime_motive, Res.string.whodidit_theme_hotel_case1_reveal, Res.string.whodidit_theme_hotel_case1_reveal_motive,
        ),
    ),
    "manor" to themeRes(
        Res.string.whodidit_theme_manor_title,
        Res.array.whodidit_theme_manor_suspects,
        Res.array.whodidit_theme_manor_places,
        Res.array.whodidit_theme_manor_place_preps,
        Res.array.whodidit_theme_manor_items,
        Res.array.whodidit_theme_manor_motives,
        WhoDidItCaseRes(
            Res.string.whodidit_theme_manor_case1_title, Res.string.whodidit_theme_manor_case1_question, Res.string.whodidit_theme_manor_case1_culprit, Res.string.whodidit_theme_manor_case1_crime_place, Res.string.whodidit_theme_manor_case1_crime_item, Res.string.whodidit_theme_manor_case1_crime_motive, Res.string.whodidit_theme_manor_case1_reveal, Res.string.whodidit_theme_manor_case1_reveal_motive,
        ),
    ),
    "train" to themeRes(
        Res.string.whodidit_theme_train_title,
        Res.array.whodidit_theme_train_suspects,
        Res.array.whodidit_theme_train_places,
        Res.array.whodidit_theme_train_place_preps,
        Res.array.whodidit_theme_train_items,
        Res.array.whodidit_theme_train_motives,
        WhoDidItCaseRes(
            Res.string.whodidit_theme_train_case1_title, Res.string.whodidit_theme_train_case1_question, Res.string.whodidit_theme_train_case1_culprit, Res.string.whodidit_theme_train_case1_crime_place, Res.string.whodidit_theme_train_case1_crime_item, Res.string.whodidit_theme_train_case1_crime_motive, Res.string.whodidit_theme_train_case1_reveal, Res.string.whodidit_theme_train_case1_reveal_motive,
        ),
    ),
)

val WHODIDIT_TRAIT_RES: Map<WhoDidItTrait, WhoDidItTraitRes> = mapOf(
    WhoDidItTrait.SUSPECT_TALL to WhoDidItTraitRes("↑", Res.string.whodidit_trait_suspect_tall_label, Res.string.whodidit_trait_suspect_tall_predicate, Res.string.whodidit_trait_suspect_tall_neg, Res.string.whodidit_trait_suspect_tall_first, Res.string.whodidit_trait_suspect_tall_first_neg),
    WhoDidItTrait.SUSPECT_SHORT to WhoDidItTraitRes("↓", Res.string.whodidit_trait_suspect_short_label, Res.string.whodidit_trait_suspect_short_predicate, Res.string.whodidit_trait_suspect_short_neg, Res.string.whodidit_trait_suspect_short_first, Res.string.whodidit_trait_suspect_short_first_neg),
    WhoDidItTrait.SUSPECT_GLASSES to WhoDidItTraitRes("👓", Res.string.whodidit_trait_suspect_glasses_label, Res.string.whodidit_trait_suspect_glasses_predicate, Res.string.whodidit_trait_suspect_glasses_neg, Res.string.whodidit_trait_suspect_glasses_first, Res.string.whodidit_trait_suspect_glasses_first_neg),
    WhoDidItTrait.SUSPECT_HAT to WhoDidItTraitRes("🎩", Res.string.whodidit_trait_suspect_hat_label, Res.string.whodidit_trait_suspect_hat_predicate, Res.string.whodidit_trait_suspect_hat_neg, Res.string.whodidit_trait_suspect_hat_first, Res.string.whodidit_trait_suspect_hat_first_neg),
    WhoDidItTrait.SUSPECT_SCARF to WhoDidItTraitRes("🧣", Res.string.whodidit_trait_suspect_scarf_label, Res.string.whodidit_trait_suspect_scarf_predicate, Res.string.whodidit_trait_suspect_scarf_neg, Res.string.whodidit_trait_suspect_scarf_first, Res.string.whodidit_trait_suspect_scarf_first_neg),
    WhoDidItTrait.PLACE_INDOOR to WhoDidItTraitRes("🏠", Res.string.whodidit_trait_place_indoor_label, Res.string.whodidit_trait_place_indoor_predicate, Res.string.whodidit_trait_place_indoor_neg, Res.string.whodidit_trait_place_indoor_first, Res.string.whodidit_trait_place_indoor_first_neg),
    WhoDidItTrait.PLACE_OUTDOOR to WhoDidItTraitRes("🌳", Res.string.whodidit_trait_place_outdoor_label, Res.string.whodidit_trait_place_outdoor_predicate, Res.string.whodidit_trait_place_outdoor_neg, Res.string.whodidit_trait_place_outdoor_first, Res.string.whodidit_trait_place_outdoor_first_neg),
    WhoDidItTrait.ITEM_WOOD to WhoDidItTraitRes("🌲", Res.string.whodidit_trait_item_wood_label, Res.string.whodidit_trait_item_wood_predicate, Res.string.whodidit_trait_item_wood_neg, Res.string.whodidit_trait_item_wood_first, Res.string.whodidit_trait_item_wood_first_neg),
    WhoDidItTrait.ITEM_METAL to WhoDidItTraitRes("🔩", Res.string.whodidit_trait_item_metal_label, Res.string.whodidit_trait_item_metal_predicate, Res.string.whodidit_trait_item_metal_neg, Res.string.whodidit_trait_item_metal_first, Res.string.whodidit_trait_item_metal_first_neg),
    WhoDidItTrait.ITEM_CLOTH to WhoDidItTraitRes("🧵", Res.string.whodidit_trait_item_cloth_label, Res.string.whodidit_trait_item_cloth_predicate, Res.string.whodidit_trait_item_cloth_neg, Res.string.whodidit_trait_item_cloth_first, Res.string.whodidit_trait_item_cloth_first_neg),
    WhoDidItTrait.ITEM_HEAVY to WhoDidItTraitRes("⚖️", Res.string.whodidit_trait_item_heavy_label, Res.string.whodidit_trait_item_heavy_predicate, Res.string.whodidit_trait_item_heavy_neg, Res.string.whodidit_trait_item_heavy_first, Res.string.whodidit_trait_item_heavy_first_neg),
    WhoDidItTrait.ITEM_LIGHT to WhoDidItTraitRes("🍃", Res.string.whodidit_trait_item_light_label, Res.string.whodidit_trait_item_light_predicate, Res.string.whodidit_trait_item_light_neg, Res.string.whodidit_trait_item_light_first, Res.string.whodidit_trait_item_light_first_neg),
)

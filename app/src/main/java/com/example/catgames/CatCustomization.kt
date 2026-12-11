package com.example.catgames

import androidx.compose.ui.graphics.Color

/**
 * Color option for the Cat's Primary coat or for Props (Woolen Ball, Cat Tree, Cushion).
 */
data class ColorSwatch(
    val id: String,
    val name: String,
    val color: Color,
    val costCoins: Int = 0
)

/**
 * Selectable Cat profiles (Cat Types) where the pattern color and belly/paws accent
 * are chosen automatically depending on the cat type.
 */
data class CatProfile(
    val id: String,
    val name: String,
    val subtitle: String,
    val defaultPrimary: Color,
    val defaultSecondary: Color,
    val patternColor: Color,
    val eyeColor: Color = Color(0xFF2E4E1E),
    val rightEyeColor: Color = eyeColor,
    val headColor: Color = defaultPrimary,
    val costCoins: Int = 0
)

/**
 * Selectable interior House Rooms.
 */
enum class HouseRoom(
    val id: String,
    val title: String,
    val subtitle: String,
    val emoji: String,
    val wallColor: Color,
    val trimColor: Color,
    val floorColor: Color,
    val floorPlankColor: Color,
    val rugColor: Color,
    val costCoins: Int
) {
    LIVING_ROOM(
        id = "living_room",
        title = "Cozy Living Room",
        subtitle = "Sunny window, bookshelf, hardwood floor & cat tree",
        emoji = "🛋️",
        wallColor = Color(0xFFFFF3E2),
        trimColor = Color(0xFFE6C8A5),
        floorColor = Color(0xFFD9A773),
        floorPlankColor = Color(0xFFC08B57),
        rugColor = Color(0xFFFFB067),
        costCoins = 0
    ),
    SUNNY_BEDROOM(
        id = "sunny_bedroom",
        title = "Sunny Bedroom",
        subtitle = "Fluffy linen quilt bed, bedside lamp, pastel sky walls & cloud rug",
        emoji = "🛏️",
        wallColor = Color(0xFFE8F4FD),
        trimColor = Color(0xFFBBDDF7),
        floorColor = Color(0xFFE5C9A8),
        floorPlankColor = Color(0xFFCFAF8B),
        rugColor = Color(0xFFC5DFF4),
        costCoins = 0
    ),
    GARDEN_SUNROOM(
        id = "garden_sunroom",
        title = "Garden Sunroom",
        subtitle = "Hanging plants, garden post lamp, big windows & play mat",
        emoji = "🪴",
        wallColor = Color(0xFFEAF7EC),
        trimColor = Color(0xFFBFE3C6),
        floorColor = Color(0xFFDCC3A1),
        floorPlankColor = Color(0xFFC4A882),
        rugColor = Color(0xFFA5D6A7),
        costCoins = 20
    ),
    ROYAL_CASTLE(
        id = "royal_castle",
        title = "Royal Cat Palace",
        subtitle = "Velvet carpet, golden chandelier & royal crown cushions",
        emoji = "👑",
        wallColor = Color(0xFFF3E5F5),
        trimColor = Color(0xFFFFD54F),
        floorColor = Color(0xFFD1B399),
        floorPlankColor = Color(0xFFB8967A),
        rugColor = Color(0xFFCE93D8),
        costCoins = 35
    ),
    OUTDOOR_CATIO(
        id = "outdoor_catio",
        title = "Outdoor Catio Playroom",
        subtitle = "Open-air outdoor sky, stacked wooden shelf towers & overhead catwalk tube!",
        emoji = "🌿",
        wallColor = Color(0xFFB3E5FC),
        trimColor = Color(0xFF8D6E63),
        floorColor = Color(0xFFAED581),
        floorPlankColor = Color(0xFF7CB342),
        rugColor = Color(0xFFD7A86E),
        costCoins = 0
    )
}

object CatCustomizationCatalog {
    val primaryCatColors = listOf(
        ColorSwatch("orange_tabby", "Tangerine Orange", Color(0xFFFF8C24), 0),
        ColorSwatch("honey_gold", "Honey Gold", Color(0xFFF5A623), 0),
        ColorSwatch("cinnamon", "Cinnamon Ginger", Color(0xFFD96B27), 0),
        ColorSwatch("cream_van", "Sweet Cream", Color(0xFFF5DEC0), 0),
        ColorSwatch("charcoal", "Tuxedo Charcoal", Color(0xFF373A40), 0),
        ColorSwatch("cocoa", "Chocolate Cocoa", Color(0xFF6D4C41), 0),
        ColorSwatch("silver_mist", "Silver Mist", Color(0xFF90A4AE), 0),
        ColorSwatch("strawberry", "Strawberry Peach", Color(0xFFFF8A80), 15),
        ColorSwatch("lavender", "Lilac Mochi", Color(0xFFB39DDB), 20),
        ColorSwatch("sky_cat", "Cloud Blue", Color(0xFF81D4FA), 25),
        ColorSwatch("pure_white", "Pure White", Color.White, 0)
    )

    val DEFAULT_BED_COLOR = Color(0xFFE8DFD1)

    val bedColors = listOf(
        ColorSwatch("bed_warm_linen", "Warm Linen", Color(0xFFE8DFD1), 0),
        ColorSwatch("bed_soft_sage", "Soft Sage", Color(0xFFA5C8A1), 0),
        ColorSwatch("bed_terracotta", "Terracotta", Color(0xFFD88A6C), 0),
        ColorSwatch("bed_honey_cream", "Honey Cream", Color(0xFFEED39B), 0),
        ColorSwatch("bed_lavender", "Dusty Lilac", Color(0xFFC3B1D6), 0),
        ColorSwatch("bed_chambray", "Chambray Blue", Color(0xFF8FBCE0), 0),
        ColorSwatch("bed_slate", "Cozy Slate", Color(0xFF8A9AA6), 0),
        ColorSwatch("bed_mauve", "Warm Mauve", Color(0xFFC9A7B2), 0)
    )

    fun deriveBedBorderColor(bedColor: Color): Color = Color(
        red = (bedColor.red * 0.78f).coerceIn(0f, 1f),
        green = (bedColor.green * 0.78f).coerceIn(0f, 1f),
        blue = (bedColor.blue * 0.78f).coerceIn(0f, 1f),
        alpha = bedColor.alpha
    )

    val propColors = listOf(
        ColorSwatch("prop_berry", "Berry Wool", Color(0xFFE91E63), 0),
        ColorSwatch("prop_sky", "Sky Blue Wool", Color(0xFF29B6F6), 0),
        ColorSwatch("prop_mint", "Mint Leaf", Color(0xFF26A69A), 0),
        ColorSwatch("prop_sunny", "Sunny Gold", Color(0xFFFFB300), 0),
        ColorSwatch("prop_lavender", "Lavender", Color(0xFFAB47BC), 15),
        ColorSwatch("prop_coral", "Coral Sunset", Color(0xFFFF7043), 15),
        ColorSwatch("prop_emerald", "Emerald Green", Color(0xFF66BB6A), 20),
        ColorSwatch("prop_royal", "Royal Rose", Color(0xFFEC407A), 25)
    )

    val catProfiles = listOf(
        CatProfile(
            id = "sunny",
            name = "Sunny",
            subtitle = "Playful Orange Tabby • Tiger Stripe Pattern",
            defaultPrimary = Color(0xFFFF8C24),
            defaultSecondary = Color(0xFFFFE5B8),
            patternColor = Color(0xFFC65306),
            eyeColor = Color(0xFF2E5A27),
            costCoins = 0
        ),
        CatProfile(
            id = "mochi",
            name = "Mochi",
            subtitle = "Sweet Honey & Cream • Golden Caramel Pattern",
            defaultPrimary = Color(0xFFF5A623),
            defaultSecondary = Color(0xFFFFFBF5),
            patternColor = Color(0xFFB86B08),
            eyeColor = Color(0xFF1E88E5),
            costCoins = 0
        ),
        CatProfile(
            id = "oreo",
            name = "Oreo",
            subtitle = "Curious Tuxedo Cat • Jet Obsidian Pattern",
            defaultPrimary = Color(0xFF373A40),
            defaultSecondary = Color(0xFFFFFBF5),
            patternColor = Color(0xFF141619),
            eyeColor = Color(0xFFFFB300),
            costCoins = 0
        ),
        CatProfile(
            id = "cocoa",
            name = "Biscuit",
            subtitle = "Cozy Cinnamon Swirl • Espresso Swirl Pattern",
            defaultPrimary = Color(0xFFD96B27),
            defaultSecondary = Color(0xFFFFCCBC),
            patternColor = Color(0xFF7B320B),
            eyeColor = Color(0xFF43A047),
            costCoins = 15
        ),
        CatProfile(
            id = "luna",
            name = "Luna",
            subtitle = "Silver Mist Tabby • Grey Face & Slate Stripes",
            defaultPrimary = Color(0xFF90A4AE),
            defaultSecondary = Color(0xFFECEFF1),
            patternColor = Color(0xFF455A64),
            eyeColor = Color(0xFF00ACC1),
            headColor = Color(0xFF90A4AE),
            costCoins = 20
        ),
        CatProfile(
            id = "peaches",
            name = "Peaches",
            subtitle = "Fluffy Strawberry Cat • Rose Berry Pattern",
            defaultPrimary = Color(0xFFFF8A80),
            defaultSecondary = Color(0xFFFFFBF5),
            patternColor = Color(0xFFD32F2F),
            eyeColor = Color(0xFF8E24AA),
            costCoins = 25
        ),
        CatProfile(
            id = "lucy",
            name = "Lucy",
            subtitle = "Pure White Fur • Off-White Face, Blue Right & Green Left Eye",
            defaultPrimary = Color.White,
            defaultSecondary = Color.White,
            patternColor = Color.White,
            eyeColor = Color(0xFF2E9E48),
            rightEyeColor = Color(0xFF1E88E5),
            headColor = Color(0xFFEBE4D6),
            costCoins = 0
        )
    )

    /**
     * Automatically resolves the non-customizable pattern color (stripes, forehead M, tail bands)
     * based on the active Cat Type / primary coat color.
     */
    fun resolvePatternColorForCatType(primaryColor: Color): Color {
        val matchedProfile = catProfiles.firstOrNull { it.defaultPrimary == primaryColor }
        if (matchedProfile != null) {
            return matchedProfile.patternColor
        }
        return Color(
            red = (primaryColor.red * 0.68f).coerceIn(0f, 1f),
            green = (primaryColor.green * 0.62f).coerceIn(0f, 1f),
            blue = (primaryColor.blue * 0.58f).coerceIn(0f, 1f),
            alpha = 1f
        )
    }

    /**
     * Resolves the consistent head & face coat color for the active cat type
     * (e.g., Luna's warm off-white face) regardless of environment or lighting.
     */
    fun resolveHeadColorForCatType(primaryColor: Color, explicitHeadColor: Color? = null): Color {
        if (explicitHeadColor != null) return explicitHeadColor
        val matchedProfile = catProfiles.firstOrNull { it.defaultPrimary == primaryColor }
        return matchedProfile?.headColor ?: primaryColor
    }
}

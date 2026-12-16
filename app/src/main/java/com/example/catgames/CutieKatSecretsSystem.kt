package com.example.catgames

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Rarity tiers for Furrballs' hidden secret discoveries.
 * - Common: Grey
 * - Uncommon: Green
 * - Rare: Blue
 * - Epic: Purple
 * - Legendary: Gold
 * - Mythical: Animated rainbow / prismatic
 */
enum class SecretRarity(
    val label: String,
    val badgeColor: Color,
    val softSurfaceColor: Color,
    val isPrismatic: Boolean = false,
    val minSharePercent: Float,
    val maxSharePercent: Float
) {
    COMMON(
        label = "Common",
        badgeColor = Color(0xFF8A7F72),
        softSurfaceColor = Color(0xFFF2ECE3),
        minSharePercent = 15f,
        maxSharePercent = 35f
    ),
    UNCOMMON(
        label = "Uncommon",
        badgeColor = Color(0xFF43A047),
        softSurfaceColor = Color(0xFFE8F5E9),
        minSharePercent = 20f,
        maxSharePercent = 40f
    ),
    RARE(
        label = "Rare",
        badgeColor = Color(0xFF1E88E5),
        softSurfaceColor = Color(0xFFE3F2FD),
        minSharePercent = 12f,
        maxSharePercent = 28f
    ),
    EPIC(
        label = "Epic",
        badgeColor = Color(0xFF8E24AA),
        softSurfaceColor = Color(0xFFF3E5F5),
        minSharePercent = 8f,
        maxSharePercent = 22f
    ),
    LEGENDARY(
        label = "Legendary",
        badgeColor = Color(0xFFD9980B),
        softSurfaceColor = Color(0xFFFFF8E1),
        minSharePercent = 5f,
        maxSharePercent = 15f
    ),
    MYTHICAL(
        label = "Mythical",
        badgeColor = Color(0xFFE91E63),
        softSurfaceColor = Color(0xFFFDF2FA),
        isPrismatic = true,
        minSharePercent = 2f,
        maxSharePercent = 10f
    )
}

/**
 * Secret categories — ONLY visible after a secret has been discovered.
 */
enum class SecretCategory(
    val label: String,
    val shortLabel: String,
    val emoji: String
) {
    PETTING("Petting Secrets", "Petting", "🤚"),
    ROOM("Room Secrets", "Room", "🏠"),
    HIDE_AND_BURST("Hide & Burst Secrets", "Hide & Burst", "🫣"),
    FEEDING("Feeding Secrets", "Feeding", "🍽️"),
    TOY("Toy Secrets", "Toy", "🧶"),
    OUTFIT("Outfit Secrets", "Outfit", "👒"),
    BEHAVIOUR("Behaviour Secrets", "Behaviour", "🐾"),
    SEASONAL("Seasonal Secrets", "Seasonal", "🌸"),
    EVENT("Event Secrets", "Event", "✨"),
    EXPLORATION("Exploration Secrets", "Exploration", "🧭"),
    EASTER_EGG("Easter Egg Secrets", "Easter Egg", "🥚")
}

/**
 * Internal area classification used for catalog balance & future expansion rules.
 * NEVER displayed for undiscovered secrets.
 */
enum class SecretArea(val title: String) {
    LIVING_ROOM("Living Room"),
    BEDROOM("Bedroom"),
    GARDEN_SUNROOM("Garden Sunroom"),
    CAT_PALACE("Cat Palace"),
    OUTDOOR_CATIO("Outdoor Catio"),
    GLOBAL("Anywhere")
}

/**
 * Scalable data-driven definition for every secret in Furrballs.
 * Supports multi-category tagging, optional Chain Secret prerequisites, and rich rewards.
 * Undiscovered secrets NEVER reveal any of these fields to the UI.
 */
data class SecretDefinition(
    val id: String,
    val title: String,
    val emoji: String,
    val description: String,
    val rarity: SecretRarity,
    val categories: Set<SecretCategory>,
    val area: SecretArea,
    val rewardAffection: Int,
    val rewardCoins: Int,
    val bonusRewardLabel: String? = null,
    val bonusSticker: CollectibleSticker? = null,
    val bonusAccessory: CatAccessory? = null,
    val prerequisiteSecretIds: Set<String> = emptySet()
) {
    val isChainSecret: Boolean
        get() = prerequisiteSecretIds.isNotEmpty()
}

/**
 * Persisted timestamped record for a discovered secret (includes date AND time).
 */
data class SecretDiscoveryRecord(
    val secretId: String,
    val discoveredAtMillis: Long,
    val formattedDateTime: String
) {
    fun encode(): String = "$secretId|$discoveredAtMillis|$formattedDateTime"

    companion object {
        fun create(secretId: String, nowMillis: Long = System.currentTimeMillis()): SecretDiscoveryRecord {
            return SecretDiscoveryRecord(
                secretId = secretId,
                discoveredAtMillis = nowMillis,
                formattedDateTime = formatDiscoveryDateTime(nowMillis)
            )
        }

        fun decode(raw: String): SecretDiscoveryRecord? {
            val parts = raw.split("|", limit = 3)
            return when (parts.size) {
                3 -> SecretDiscoveryRecord(
                    secretId = parts[0],
                    discoveredAtMillis = parts[1].toLongOrNull() ?: 0L,
                    formattedDateTime = parts[2]
                )
                2 -> SecretDiscoveryRecord(
                    secretId = parts[0],
                    discoveredAtMillis = 0L,
                    formattedDateTime = parts[1]
                )
                else -> null
            }
        }

        fun formatDiscoveryDateTime(epochMillis: Long): String {
            val formatter = SimpleDateFormat("MMM d, yyyy • h:mm a", Locale.US)
            return formatter.format(Date(epochMillis))
        }
    }
}

/**
 * Filter modes for the Journal Secrets tab.
 * Rarity & Category filters strictly apply ONLY to discovered secrets so locked secrets never leak!
 */
enum class SecretStatusFilter(val label: String) {
    ALL("All"),
    DISCOVERED("Discovered"),
    UNDISCOVERED("Undiscovered")
}

/**
 * Spoiler-free progress summary: never exposes hidden rarity totals or undiscovered solutions.
 */
data class SecretProgressSummary(
    val foundCount: Int,
    val totalCount: Int,
    val remainingCount: Int,
    val completionPercent: Int,
    val discoveredByRarity: Map<SecretRarity, Int>,
    val discoveredByCategory: Map<SecretCategory, Int>
)

/**
 * Canonical IDs for all 117 secrets in Furrballs.
 */
object SecretIds {
    // ===== LIVING ROOM (25) =====
    const val LR_COUCH_POTATO = "lr_couch_potato"
    const val LR_CHANNEL_HOPPER = "lr_channel_hopper"
    const val LR_CUSHION_POUNCER = "lr_cushion_pouncer"
    const val LR_RUG_ROLLER = "lr_rug_roller"
    const val LR_WINDOW_WATCHER = "lr_window_watcher"
    const val LR_BEHIND_SOFA = "lr_behind_sofa"
    const val LR_COFFEE_TABLE_EXPLORER = "lr_coffee_table_explorer"
    const val LR_SNEAKY_SIDEBOARD = "lr_sneaky_sideboard"
    const val LR_REMOTE_INSPECTOR = "lr_remote_inspector"
    const val LR_LAMP_GUARDIAN = "lr_lamp_guardian"
    const val LR_ARMCHAIR_AMBUSH = "lr_armchair_ambush"
    const val LR_BLANKET_BURROW = "lr_blanket_burrow"
    const val LR_DUST_BUNNY_HUNTER = "lr_dust_bunny_hunter"
    const val LR_MIDNIGHT_MOVIE_CAT = "lr_midnight_movie_cat"
    const val LR_INVISIBLE_AUDIENCE = "lr_invisible_audience"
    const val LR_FORGOTTEN_TOY = "lr_forgotten_toy"
    const val LR_MASTER_LOUNGER = "lr_master_lounger"
    const val LR_SOFA_CIRCUIT = "lr_sofa_circuit"
    const val LR_SPEEDRUN = "lr_speedrun"
    const val LR_PHANTOM_PAWPRINTS = "lr_phantom_pawprints"
    const val LR_SECRET_NAP_CHAMPION = "lr_secret_nap_champion"
    const val LR_KING_OF_LIVING_ROOM = "lr_king_of_living_room"
    const val LR_HIDDEN_COMPARTMENT = "lr_hidden_compartment"
    const val LR_GHOST_OF_SOFA = "lr_ghost_of_sofa"
    const val LR_RAINY_LAMP_CUDDLE = "lr_rainy_lamp_cuddle"
    const val LR_SAKURA_CUSHION_BISCUITS = "lr_sakura_cushion_biscuits"

    // ===== BEDROOM (22) =====
    const val BR_UNDER_THE_BED = "br_under_the_bed"
    const val BR_PILLOW_TESTER = "br_pillow_tester"
    const val BR_CURTAIN_PEEK = "br_curtain_peek"
    const val BR_BLANKET_NEST = "br_blanket_nest"
    const val BR_MOONLIGHT_CAT = "br_moonlight_cat"
    const val BR_WARDROBE_WANDERER = "br_wardrobe_wanderer"
    const val BR_NIGHTSTAND_INVESTIGATOR = "br_nightstand_investigator"
    const val BR_DREAM_CHASER = "br_dream_chaser"
    const val BR_COZY_CORNER = "br_cozy_corner"
    const val BR_SLEEPY_STRETCH = "br_sleepy_stretch"
    const val BR_EARLY_BIRD = "br_early_bird"
    const val BR_MIDNIGHT_PATROL = "br_midnight_patrol"
    const val BR_DREAM_WALKER = "br_dream_walker"
    const val BR_BEDTIME_ACROBAT = "br_bedtime_acrobat"
    const val BR_LOST_SOCK_HUNTER = "br_lost_sock_hunter"
    const val BR_NIGHT_OWL = "br_night_owl"
    const val BR_MASTER_OF_NAPS = "br_master_of_naps"
    const val BR_SECRET_SLEEPER = "br_secret_sleeper"
    const val BR_STAR_GAZER = "br_star_gazer"
    const val BR_GUARDIAN_OF_DREAMS = "br_guardian_of_dreams"
    const val BR_CLOSET_CONQUEROR = "br_closet_conqueror"
    const val BR_DREAM_REALM_VISITOR = "br_dream_realm_visitor"
    const val BR_BEDTIME_MILK = "br_bedtime_milk"
    const val BR_STARLIT_GREEBLE_WATCH = "br_starlit_greeble_watch"

    // ===== GARDEN SUNROOM (22) =====
    const val GS_SUNBATHING_EXPERT = "gs_sunbathing_expert"
    const val GS_LEAF_CHASER = "gs_leaf_chaser"
    const val GS_PLANT_INSPECTOR = "gs_plant_inspector"
    const val GS_BUTTERFLY_WATCHER = "gs_butterfly_watcher"
    const val GS_WARM_SPOT_FINDER = "gs_warm_spot_finder"
    const val GS_POT_PEEK = "gs_pot_peek"
    const val GS_WATER_DROP_HUNTER = "gs_water_drop_hunter"
    const val GS_FERN_FRIEND = "gs_fern_friend"
    const val GS_GARDEN_EXPLORER = "gs_garden_explorer"
    const val GS_GREEN_PAWPRINTS = "gs_green_pawprints"
    const val GS_BLOOM_WATCHER = "gs_bloom_watcher"
    const val GS_POLLINATOR_PATROL = "gs_pollinator_patrol"
    const val GS_BUTTERFLY_WHISPERER = "gs_butterfly_whisperer"
    const val GS_SECRET_SPROUT = "gs_secret_sprout"
    const val GS_RAINY_DAY_CAT = "gs_rainy_day_cat"
    const val GS_HIDDEN_BLOOM = "gs_hidden_bloom"
    const val GS_JUNGLE_EXPLORER = "gs_jungle_explorer"
    const val GS_KEEPER_OF_SUNROOM = "gs_keeper_of_sunroom"
    const val GS_RARE_ORCHID_OBSERVER = "gs_rare_orchid_observer"
    const val GS_SPIRIT_OF_GARDEN = "gs_spirit_of_garden"
    const val GS_GOLDEN_BUTTERFLY = "gs_golden_butterfly"
    const val GS_RAINBOW_BLOOM = "gs_rainbow_bloom"
    const val GS_MOONBEAM_CONSERVATORY = "gs_moonbeam_conservatory"
    const val GS_SUNLIT_YAWN = "gs_sunlit_yawn"
    const val GS_SUNBEAM_MOTE_PAWS = "gs_sunbeam_mote_paws"
    const val GS_RAINLIT_FERN_SNIFF = "gs_rainlit_fern_sniff"

    // ===== CAT PALACE (18) =====
    const val CP_THRONE_TESTER = "cp_throne_tester"
    const val CP_TUNNEL_TRAVELLER = "cp_tunnel_traveller"
    const val CP_CASTLE_SCOUT = "cp_castle_scout"
    const val CP_ROYAL_NAPPER = "cp_royal_napper"
    const val CP_SECRET_TUNNEL_ROUTE = "cp_secret_tunnel_route"
    const val CP_PALACE_PARADE = "cp_palace_parade"
    const val CP_TOWER_CLIMBER = "cp_tower_climber"
    const val CP_HIDDEN_ALCOVE = "cp_hidden_alcove"
    const val CP_ROYAL_EXPLORER = "cp_royal_explorer"
    const val CP_BANNER_WATCHER = "cp_banner_watcher"
    const val CP_CASTLE_CHAMPION = "cp_castle_champion"
    const val CP_ROYAL_GUARD = "cp_royal_guard"
    const val CP_ANCIENT_PAWPRINT = "cp_ancient_pawprint"
    const val CP_HEIR_TO_THRONE = "cp_heir_to_throne"
    const val CP_PALACE_LEGEND = "cp_palace_legend"
    const val CP_CROWN_OF_CUTIE_KAT = "cp_crown_of_cutie_kat"
    const val CP_ROYAL_CORONATION = "cp_royal_coronation"
    const val CP_TRUE_RULER = "cp_true_ruler"
    const val CP_MOONLIT_CHANDELIER = "cp_moonlit_chandelier"
    const val CP_SAKURA_COURT_WALTZ = "cp_sakura_court_waltz"
    const val CP_VELVET_PLAY_BOW = "cp_velvet_play_bow"
    const val CP_RAINDROP_COURT_WATCH = "cp_raindrop_court_watch"
    const val CP_CHANDELIER_SHADOW_GLANCE = "cp_chandelier_shadow_glance"

    // ===== OUTDOOR CATIO (19) =====
    const val OC_SKYWAY_STROLLER = "oc_skyway_stroller"
    const val OC_WINTER_BARK_SCRATCHER = "oc_winter_bark_scratcher"
    const val OC_BREEZE_WHISKERS = "oc_breeze_whiskers"
    const val OC_SHELTER_PEEK = "oc_shelter_peek"
    const val OC_PLANTER_PROWLER = "oc_planter_prowler"
    const val OC_LANTERN_FIREFLIES = "oc_lantern_fireflies"
    const val OC_ROOFTOP_ACROBATS = "oc_rooftop_acrobats"
    const val OC_CATIO_RAIN_PUDDLES = "oc_catio_rain_puddles"
    const val OC_FRESH_AIR_ZOOMIES = "oc_fresh_air_zoomies"
    const val OC_CATIO_HIDE_MASTER = "oc_catio_hide_master"
    const val OC_GOLDEN_ROOFTOP_SUNSET = "oc_golden_rooftop_sunset"
    const val OC_WINTER_BRANCH_STALKER = "oc_winter_branch_stalker"
    const val OC_ROOFTOP_MOONWALK = "oc_rooftop_moonwalk"
    const val OC_PIRATE_OF_CATIO = "oc_pirate_of_catio"
    const val OC_BIRDWATCHERS_PARADISE = "oc_birdwatchers_paradise"
    const val OC_PHANTOM_ROOFTOP_SEEKER = "oc_phantom_rooftop_seeker"
    const val OC_VISITOR_FROM_STARS = "oc_visitor_from_stars"
    const val OC_CEDAR_NAP_BREEZE = "oc_cedar_nap_breeze"
    const val OC_STARDUST_LOOKOUT = "oc_stardust_lookout"
    const val OC_LANTERN_TAIL_CHASE = "oc_lantern_tail_chase"
    const val OC_ROOFTOP_BUNNY_HOPS = "oc_rooftop_bunny_hops"
    const val OC_TWILIGHT_BUTTERFLY_CHASE = "oc_twilight_butterfly_chase"
    const val OC_MOONLIT_CEDAR_STROLL = "oc_moonlit_cedar_stroll"

    // ===== GLOBAL / CROSS-ROOM / PERSONALITY (15) =====
    const val GL_HELLO_MEOW = "gl_hello_meow"
    const val GL_SQUEAKY_CLEAN = "gl_squeaky_clean"
    const val GL_LAP_NAPPER = "gl_lap_napper"
    const val GL_HEARTFELT_GIFT = "gl_heartfelt_gift"
    const val GL_YANAKA_EXPLORER = "gl_yanaka_explorer"
    const val GL_HEARTS_TRUE_NAME = "gl_hearts_true_name"
    const val GL_CHERISHED_FAVORITE = "gl_cherished_favorite"
    const val GL_HIDE_SEEK_PRO = "gl_hide_seek_pro"
    const val GL_GOURMET_KITTY = "gl_gourmet_kitty"
    const val GL_TAIL_MOONWALK = "gl_tail_moonwalk"
    const val GL_MOONLIGHT_ZOOMIES = "gl_moonlight_zoomies"
    const val GL_SPIRIT_MOUSE = "gl_spirit_mouse"
    const val GL_SPIRIT_OF_CAT_CITY = "gl_spirit_of_cat_city"
    const val GL_PRISMATIC_MIRACLE = "gl_prismatic_miracle"
    const val GL_MIDNIGHT_SNACK = "gl_midnight_snack"
    const val GL_AMBER_SANCTUARY = "gl_amber_sanctuary"
    const val GL_RAINDROP_KITTY_LOAF = "gl_raindrop_kitty_loaf"
    const val GL_WHISKER_SUNWASH = "gl_whisker_sunwash"
    const val GL_TWILIGHT_SIDE_FLOP = "gl_twilight_side_flop"
    const val GL_LANTERN_HEAD_TILT = "gl_lantern_head_tilt"
    const val GL_SUNRISE_YOGA_STRETCH = "gl_sunrise_yoga_stretch"
    const val GL_STARLIT_GUIDE_KITTY = "gl_starlit_guide_kitty"
}

/**
 * Authoritative scalable registry of all 117 secrets in Furrballs.
 * Includes built-in integrity validation, spoiler-free progress calculation, and safe filtering.
 */
object SecretCatalog {

    val builtInSecrets: List<SecretDefinition> = listOf(
        // =========================================================================
        // LIVING ROOM SECRETS (25): 5 Common, 8 Uncommon, 6 Rare, 3 Epic, 2 Legendary, 1 Mythical
        // =========================================================================
        SecretDefinition(
            id = SecretIds.LR_COUCH_POTATO,
            title = "Couch Potato",
            emoji = "🛋️",
            description = "Curled up for 60 total seconds of blissfully lazy sofa naps in the Living Room.",
            rarity = SecretRarity.COMMON,
            categories = setOf(SecretCategory.ROOM, SecretCategory.BEHAVIOUR),
            area = SecretArea.LIVING_ROOM,
            rewardAffection = 12,
            rewardCoins = 8
        ),
        SecretDefinition(
            id = SecretIds.LR_CHANNEL_HOPPER,
            title = "Channel Hopper",
            emoji = "📺",
            description = "Hopped in front of the TV five times to check every favorite cat channel!",
            rarity = SecretRarity.COMMON,
            categories = setOf(SecretCategory.ROOM, SecretCategory.BEHAVIOUR),
            area = SecretArea.LIVING_ROOM,
            rewardAffection = 12,
            rewardCoins = 8
        ),
        SecretDefinition(
            id = SecretIds.LR_CUSHION_POUNCER,
            title = "Cushion Pouncer",
            emoji = "🐾",
            description = "Sprang playfully across every soft cushion in the Living Room!",
            rarity = SecretRarity.COMMON,
            categories = setOf(SecretCategory.ROOM, SecretCategory.BEHAVIOUR),
            area = SecretArea.LIVING_ROOM,
            rewardAffection = 12,
            rewardCoins = 8
        ),
        SecretDefinition(
            id = SecretIds.LR_RUG_ROLLER,
            title = "Rug Roller",
            emoji = "🌀",
            description = "Rolled joyfully across the woven Living Room rug showing off a fluffy belly.",
            rarity = SecretRarity.COMMON,
            categories = setOf(SecretCategory.ROOM, SecretCategory.BEHAVIOUR),
            area = SecretArea.LIVING_ROOM,
            rewardAffection = 10,
            rewardCoins = 6
        ),
        SecretDefinition(
            id = SecretIds.LR_WINDOW_WATCHER,
            title = "Window Watcher",
            emoji = "🪟",
            description = "Watched the peaceful Japanese cat-city rooftops outside the Living Room window for 30 seconds.",
            rarity = SecretRarity.COMMON,
            categories = setOf(SecretCategory.ROOM, SecretCategory.EXPLORATION),
            area = SecretArea.LIVING_ROOM,
            rewardAffection = 12,
            rewardCoins = 8
        ),
        SecretDefinition(
            id = SecretIds.LR_BEHIND_SOFA,
            title = "Behind the Sofa",
            emoji = "🛋️",
            description = "Snuck silently behind the Plush Sofa and popped out with a playful burst!",
            rarity = SecretRarity.UNCOMMON,
            categories = setOf(SecretCategory.HIDE_AND_BURST, SecretCategory.ROOM),
            area = SecretArea.LIVING_ROOM,
            rewardAffection = 18,
            rewardCoins = 12
        ),
        SecretDefinition(
            id = SecretIds.LR_COFFEE_TABLE_EXPLORER,
            title = "Coffee Table Explorer",
            emoji = "☕",
            description = "Checked out the low tea table and mischievously nudged a water cup over!",
            rarity = SecretRarity.UNCOMMON,
            categories = setOf(SecretCategory.ROOM, SecretCategory.BEHAVIOUR),
            area = SecretArea.LIVING_ROOM,
            rewardAffection = 18,
            rewardCoins = 12
        ),
        SecretDefinition(
            id = SecretIds.LR_SNEAKY_SIDEBOARD,
            title = "Sneaky Sideboard",
            emoji = "🪵",
            description = "Slipped into the Shoji Cupboard sideboard without making a single creak.",
            rarity = SecretRarity.UNCOMMON,
            categories = setOf(SecretCategory.HIDE_AND_BURST, SecretCategory.ROOM),
            area = SecretArea.LIVING_ROOM,
            rewardAffection = 18,
            rewardCoins = 12
        ),
        SecretDefinition(
            id = SecretIds.LR_REMOTE_INSPECTOR,
            title = "Remote Inspector",
            emoji = "🎛️",
            description = "Inspected the Living Room console and decor until every curious knob was checked.",
            rarity = SecretRarity.UNCOMMON,
            categories = setOf(SecretCategory.ROOM, SecretCategory.EASTER_EGG),
            area = SecretArea.LIVING_ROOM,
            rewardAffection = 18,
            rewardCoins = 12
        ),
        SecretDefinition(
            id = SecretIds.LR_LAMP_GUARDIAN,
            title = "Lamp Guardian",
            emoji = "💡",
            description = "Stood watch over the paper floor lamp through five warm clicks of light and shadow.",
            rarity = SecretRarity.UNCOMMON,
            categories = setOf(SecretCategory.ROOM, SecretCategory.EASTER_EGG),
            area = SecretArea.LIVING_ROOM,
            rewardAffection = 18,
            rewardCoins = 12
        ),
        SecretDefinition(
            id = SecretIds.LR_ARMCHAIR_AMBUSH,
            title = "Armchair Ambush",
            emoji = "🐆",
            description = "Crouched right after hiding in the Living Room and launched an expert pounce!",
            rarity = SecretRarity.UNCOMMON,
            categories = setOf(SecretCategory.HIDE_AND_BURST, SecretCategory.BEHAVIOUR),
            area = SecretArea.LIVING_ROOM,
            rewardAffection = 20,
            rewardCoins = 14
        ),
        SecretDefinition(
            id = SecretIds.LR_BLANKET_BURROW,
            title = "Blanket Burrow",
            emoji = "🧶",
            description = "Burrowed cozily into the cardboard box & blanket fort inside the Living Room.",
            rarity = SecretRarity.UNCOMMON,
            categories = setOf(SecretCategory.TOY, SecretCategory.ROOM),
            area = SecretArea.LIVING_ROOM,
            rewardAffection = 18,
            rewardCoins = 12
        ),
        SecretDefinition(
            id = SecretIds.LR_DUST_BUNNY_HUNTER,
            title = "Dust Bunny Hunter",
            emoji = "✨",
            description = "Chased dancing shadows and floating sunbeam motes across the Living Room floor!",
            rarity = SecretRarity.UNCOMMON,
            categories = setOf(SecretCategory.TOY, SecretCategory.BEHAVIOUR),
            area = SecretArea.LIVING_ROOM,
            rewardAffection = 18,
            rewardCoins = 12
        ),
        SecretDefinition(
            id = SecretIds.LR_MIDNIGHT_MOVIE_CAT,
            title = "Midnight Movie Cat",
            emoji = "🌙",
            description = "Enjoyed a cozy lamp-off night lounge in the Living Room beneath the moonlight.",
            rarity = SecretRarity.RARE,
            categories = setOf(SecretCategory.ROOM, SecretCategory.EVENT),
            area = SecretArea.LIVING_ROOM,
            rewardAffection = 24,
            rewardCoins = 16
        ),
        SecretDefinition(
            id = SecretIds.LR_INVISIBLE_AUDIENCE,
            title = "Invisible Audience",
            emoji = "🎭",
            description = "Performed a dramatic stretch or moonwalk for an imaginary Living Room crowd at dusk!",
            rarity = SecretRarity.RARE,
            categories = setOf(SecretCategory.BEHAVIOUR, SecretCategory.EASTER_EGG),
            area = SecretArea.LIVING_ROOM,
            rewardAffection = 24,
            rewardCoins = 16
        ),
        SecretDefinition(
            id = SecretIds.LR_FORGOTTEN_TOY,
            title = "Forgotten Toy Discovery",
            emoji = "🧸",
            description = "Played with the yarn ball, feather wand, and cardboard box in the Living Room to unearth a classic!",
            rarity = SecretRarity.RARE,
            categories = setOf(SecretCategory.TOY, SecretCategory.EXPLORATION),
            area = SecretArea.LIVING_ROOM,
            rewardAffection = 24,
            rewardCoins = 16
        ),
        SecretDefinition(
            id = SecretIds.LR_MASTER_LOUNGER,
            title = "Master Lounger",
            emoji = "😌",
            description = "Perfected pure relaxation with purring, kneading, and belly rubs in the Living Room.",
            rarity = SecretRarity.RARE,
            categories = setOf(SecretCategory.PETTING, SecretCategory.BEHAVIOUR),
            area = SecretArea.LIVING_ROOM,
            rewardAffection = 26,
            rewardCoins = 16
        ),
        SecretDefinition(
            id = SecretIds.LR_SOFA_CIRCUIT,
            title = "Sofa Circuit",
            emoji = "⚡",
            description = "Climbed the cat tree straight into high-speed Living Room zoomies!",
            rarity = SecretRarity.RARE,
            categories = setOf(SecretCategory.BEHAVIOUR, SecretCategory.ROOM),
            area = SecretArea.LIVING_ROOM,
            rewardAffection = 24,
            rewardCoins = 16
        ),
        SecretDefinition(
            id = SecretIds.LR_SPEEDRUN,
            title = "Living Room Speedrun",
            emoji = "⏱️",
            description = "Chained five different playful activities in the Living Room in under 45 seconds!",
            rarity = SecretRarity.EPIC,
            categories = setOf(SecretCategory.BEHAVIOUR, SecretCategory.EXPLORATION),
            area = SecretArea.LIVING_ROOM,
            rewardAffection = 32,
            rewardCoins = 22
        ),
        SecretDefinition(
            id = SecretIds.LR_PHANTOM_PAWPRINTS,
            title = "Phantom Pawprints",
            emoji = "🐾",
            description = "Scratched the post, tipped a cup, and vanished behind furniture like a tiny phantom!",
            rarity = SecretRarity.EPIC,
            categories = setOf(SecretCategory.HIDE_AND_BURST, SecretCategory.EASTER_EGG),
            area = SecretArea.LIVING_ROOM,
            rewardAffection = 32,
            rewardCoins = 22
        ),
        SecretDefinition(
            id = SecretIds.LR_SECRET_NAP_CHAMPION,
            title = "Secret Nap Champion",
            emoji = "💤",
            description = "Followed Couch Potato mastery with a golden-hour or rainy-day Living Room cuddle nap!",
            rarity = SecretRarity.EPIC,
            categories = setOf(SecretCategory.ROOM, SecretCategory.SEASONAL),
            area = SecretArea.LIVING_ROOM,
            rewardAffection = 34,
            rewardCoins = 24,
            prerequisiteSecretIds = setOf(SecretIds.LR_COUCH_POTATO)
        ),
        SecretDefinition(
            id = SecretIds.LR_KING_OF_LIVING_ROOM,
            title = "King of the Living Room",
            emoji = "👑",
            description = "A true Master Lounger crowned in the Living Room with a royal stretch or tea feast!",
            rarity = SecretRarity.LEGENDARY,
            categories = setOf(SecretCategory.OUTFIT, SecretCategory.ROOM),
            area = SecretArea.LIVING_ROOM,
            rewardAffection = 46,
            rewardCoins = 32,
            bonusRewardLabel = "🍵 Matcha Cup Keepsake",
            bonusSticker = CollectibleSticker.MATCHA_TEACUP,
            prerequisiteSecretIds = setOf(SecretIds.LR_MASTER_LOUNGER)
        ),
        SecretDefinition(
            id = SecretIds.LR_HIDDEN_COMPARTMENT,
            title = "Hidden Compartment",
            emoji = "🗝️",
            description = "Returned to the Shoji Cupboard after dark with the lamp off to discover a secret nook!",
            rarity = SecretRarity.LEGENDARY,
            categories = setOf(SecretCategory.EXPLORATION, SecretCategory.EASTER_EGG),
            area = SecretArea.LIVING_ROOM,
            rewardAffection = 48,
            rewardCoins = 34,
            prerequisiteSecretIds = setOf(SecretIds.LR_SNEAKY_SIDEBOARD)
        ),
        SecretDefinition(
            id = SecretIds.LR_GHOST_OF_SOFA,
            title = "Ghost of the Sofa",
            emoji = "👻",
            description = "After hiding in every single Living Room spot, a playful ghostly rustle revealed the Sofa's mythical secret!",
            rarity = SecretRarity.MYTHICAL,
            categories = setOf(SecretCategory.HIDE_AND_BURST, SecretCategory.EASTER_EGG, SecretCategory.ROOM),
            area = SecretArea.LIVING_ROOM,
            rewardAffection = 80,
            rewardCoins = 60,
            bonusRewardLabel = "👻 Living Room Spirit Crest",
            prerequisiteSecretIds = setOf(SecretIds.LR_BEHIND_SOFA, SecretIds.LR_SNEAKY_SIDEBOARD)
        ),
        SecretDefinition(
            id = SecretIds.LR_RAINY_LAMP_CUDDLE,
            title = "Rainy Lamp Cuddle",
            emoji = "🏮",
            description = "Snuggled beside the warm glowing paper floor lamp in the Living Room for a gentle 3-pet purr while soft rain pattered outside.",
            rarity = SecretRarity.RARE,
            categories = setOf(SecretCategory.PETTING, SecretCategory.ROOM, SecretCategory.SEASONAL),
            area = SecretArea.LIVING_ROOM,
            rewardAffection = 24,
            rewardCoins = 16
        ),
        SecretDefinition(
            id = SecretIds.LR_SAKURA_CUSHION_BISCUITS,
            title = "Sakura Cushion Biscuits",
            emoji = "🌸",
            description = "Kneaded soft little biscuits on the plush Living Room cushion while wearing the Yanaka Sakura Bow in warm golden-breeze sunlight.",
            rarity = SecretRarity.RARE,
            categories = setOf(SecretCategory.BEHAVIOUR, SecretCategory.OUTFIT, SecretCategory.ROOM),
            area = SecretArea.LIVING_ROOM,
            rewardAffection = 26,
            rewardCoins = 18
        ),

        // =========================================================================
        // BEDROOM SECRETS (22): 5 Common, 7 Uncommon, 4 Rare, 3 Epic, 2 Legendary, 1 Mythical
        // =========================================================================
        SecretDefinition(
            id = SecretIds.BR_UNDER_THE_BED,
            title = "Under the Bed",
            emoji = "🛏️",
            description = "Ducked right under the cozy Patchwork Quilt bed in the Bedroom!",
            rarity = SecretRarity.COMMON,
            categories = setOf(SecretCategory.HIDE_AND_BURST, SecretCategory.ROOM),
            area = SecretArea.BEDROOM,
            rewardAffection = 12,
            rewardCoins = 8
        ),
        SecretDefinition(
            id = SecretIds.BR_PILLOW_TESTER,
            title = "Pillow Tester",
            emoji = "☁️",
            description = "Carefully kneaded the Bedroom pillows to verify maximum softness.",
            rarity = SecretRarity.COMMON,
            categories = setOf(SecretCategory.ROOM, SecretCategory.BEHAVIOUR),
            area = SecretArea.BEDROOM,
            rewardAffection = 10,
            rewardCoins = 6
        ),
        SecretDefinition(
            id = SecretIds.BR_CURTAIN_PEEK,
            title = "Curtain Peek",
            emoji = "🪟",
            description = "Peeked playfully from behind the Bedroom decor and soft evening curtains.",
            rarity = SecretRarity.COMMON,
            categories = setOf(SecretCategory.ROOM, SecretCategory.EASTER_EGG),
            area = SecretArea.BEDROOM,
            rewardAffection = 12,
            rewardCoins = 8
        ),
        SecretDefinition(
            id = SecretIds.BR_BLANKET_NEST,
            title = "Blanket Nest",
            emoji = "🧣",
            description = "Curled into a warm cinnamon-roll nest on the Bedroom quilt.",
            rarity = SecretRarity.COMMON,
            categories = setOf(SecretCategory.ROOM, SecretCategory.BEHAVIOUR),
            area = SecretArea.BEDROOM,
            rewardAffection = 12,
            rewardCoins = 8
        ),
        SecretDefinition(
            id = SecretIds.BR_MOONLIGHT_CAT,
            title = "Moonlight Cat",
            emoji = "🌙",
            description = "Shared gentle pets by the starry Bedroom window under silver moonlight.",
            rarity = SecretRarity.COMMON,
            categories = setOf(SecretCategory.PETTING, SecretCategory.ROOM),
            area = SecretArea.BEDROOM,
            rewardAffection = 12,
            rewardCoins = 8
        ),
        SecretDefinition(
            id = SecretIds.BR_WARDROBE_WANDERER,
            title = "Wardrobe Wanderer",
            emoji = "🚪",
            description = "Slipped into the Hinoki Wardrobe cabinet for a quiet Bedroom hideout!",
            rarity = SecretRarity.UNCOMMON,
            categories = setOf(SecretCategory.HIDE_AND_BURST, SecretCategory.ROOM),
            area = SecretArea.BEDROOM,
            rewardAffection = 18,
            rewardCoins = 12
        ),
        SecretDefinition(
            id = SecretIds.BR_NIGHTSTAND_INVESTIGATOR,
            title = "Nightstand Investigator",
            emoji = "🏮",
            description = "Clicked the warm Bedroom nightstand lamp four times like a curious detective.",
            rarity = SecretRarity.UNCOMMON,
            categories = setOf(SecretCategory.ROOM, SecretCategory.EXPLORATION),
            area = SecretArea.BEDROOM,
            rewardAffection = 18,
            rewardCoins = 12
        ),
        SecretDefinition(
            id = SecretIds.BR_DREAM_CHASER,
            title = "Dream Chaser",
            emoji = "💭",
            description = "Gently comforted a sleeping cat in the Bedroom and saw a floating fish dream bubble!",
            rarity = SecretRarity.UNCOMMON,
            categories = setOf(SecretCategory.PETTING, SecretCategory.ROOM),
            area = SecretArea.BEDROOM,
            rewardAffection = 20,
            rewardCoins = 14,
            bonusRewardLabel = "💭 Dream Cloud Stamp",
            bonusSticker = CollectibleSticker.DREAM_CLOUD_STAMP
        ),
        SecretDefinition(
            id = SecretIds.BR_COZY_CORNER,
            title = "Cozy Corner",
            emoji = "💕",
            description = "Combined soft purring and affectionate whisker rubs in the peaceful Bedroom.",
            rarity = SecretRarity.UNCOMMON,
            categories = setOf(SecretCategory.PETTING, SecretCategory.BEHAVIOUR),
            area = SecretArea.BEDROOM,
            rewardAffection = 18,
            rewardCoins = 12
        ),
        SecretDefinition(
            id = SecretIds.BR_SLEEPY_STRETCH,
            title = "Sleepy Stretch",
            emoji = "🌅",
            description = "Followed a cozy Bedroom nap with a luxurious big wake-up stretch!",
            rarity = SecretRarity.UNCOMMON,
            categories = setOf(SecretCategory.BEHAVIOUR, SecretCategory.ROOM),
            area = SecretArea.BEDROOM,
            rewardAffection = 18,
            rewardCoins = 12
        ),
        SecretDefinition(
            id = SecretIds.BR_EARLY_BIRD,
            title = "Early Bird",
            emoji = "☀️",
            description = "Greeted the switch from Bedroom night back to sunny morning with a cheerful meow!",
            rarity = SecretRarity.UNCOMMON,
            categories = setOf(SecretCategory.SEASONAL, SecretCategory.BEHAVIOUR),
            area = SecretArea.BEDROOM,
            rewardAffection = 20,
            rewardCoins = 12
        ),
        SecretDefinition(
            id = SecretIds.BR_MIDNIGHT_PATROL,
            title = "Midnight Patrol",
            emoji = "🌌",
            description = "Prowled and stalked shadows across the Bedroom once night fell outside.",
            rarity = SecretRarity.UNCOMMON,
            categories = setOf(SecretCategory.BEHAVIOUR, SecretCategory.EVENT),
            area = SecretArea.BEDROOM,
            rewardAffection = 20,
            rewardCoins = 14
        ),
        SecretDefinition(
            id = SecretIds.BR_DREAM_WALKER,
            title = "Dream Walker",
            emoji = "🌠",
            description = "After chasing Bedroom dreams, glided into a dreamy midnight moonwalk or galaxy purr!",
            rarity = SecretRarity.RARE,
            categories = setOf(SecretCategory.BEHAVIOUR, SecretCategory.EVENT),
            area = SecretArea.BEDROOM,
            rewardAffection = 26,
            rewardCoins = 18,
            prerequisiteSecretIds = setOf(SecretIds.BR_DREAM_CHASER)
        ),
        SecretDefinition(
            id = SecretIds.BR_BEDTIME_ACROBAT,
            title = "Bedtime Acrobat",
            emoji = "🤸",
            description = "Scaled the cat tree and bounded joyfully across the Bedroom before bedtime!",
            rarity = SecretRarity.RARE,
            categories = setOf(SecretCategory.BEHAVIOUR, SecretCategory.TOY),
            area = SecretArea.BEDROOM,
            rewardAffection = 24,
            rewardCoins = 16
        ),
        SecretDefinition(
            id = SecretIds.BR_LOST_SOCK_HUNTER,
            title = "Lost Sock Hunter",
            emoji = "🧦",
            description = "Emerged from Under the Bed straight into a playful ball or wand hunt!",
            rarity = SecretRarity.RARE,
            categories = setOf(SecretCategory.TOY, SecretCategory.HIDE_AND_BURST),
            area = SecretArea.BEDROOM,
            rewardAffection = 24,
            rewardCoins = 16,
            prerequisiteSecretIds = setOf(SecretIds.BR_UNDER_THE_BED)
        ),
        SecretDefinition(
            id = SecretIds.BR_NIGHT_OWL,
            title = "Night Owl",
            emoji = "🌃",
            description = "Shared quiet affection in a lamp-off room beneath a starry Japanese night sky.",
            rarity = SecretRarity.RARE,
            categories = setOf(SecretCategory.PETTING, SecretCategory.EVENT),
            area = SecretArea.BEDROOM,
            rewardAffection = 26,
            rewardCoins = 16
        ),
        SecretDefinition(
            id = SecretIds.BR_MASTER_OF_NAPS,
            title = "Master of Naps",
            emoji = "😴",
            description = "Turned the Blanket Nest into a true art form with five restful Bedroom naps!",
            rarity = SecretRarity.EPIC,
            categories = setOf(SecretCategory.ROOM, SecretCategory.BEHAVIOUR),
            area = SecretArea.BEDROOM,
            rewardAffection = 32,
            rewardCoins = 22,
            prerequisiteSecretIds = setOf(SecretIds.BR_BLANKET_NEST)
        ),
        SecretDefinition(
            id = SecretIds.BR_SECRET_SLEEPER,
            title = "Secret Sleeper",
            emoji = "🛌",
            description = "Tested every Bedroom hiding spot before settling into a secret undefeated nap!",
            rarity = SecretRarity.EPIC,
            categories = setOf(SecretCategory.HIDE_AND_BURST, SecretCategory.ROOM),
            area = SecretArea.BEDROOM,
            rewardAffection = 34,
            rewardCoins = 22
        ),
        SecretDefinition(
            id = SecretIds.BR_STAR_GAZER,
            title = "Star Gazer",
            emoji = "🌌",
            description = "Wore the Galaxy Purr Scarf and sang a stardust purr beneath the Bedroom night sky!",
            rarity = SecretRarity.EPIC,
            categories = setOf(SecretCategory.OUTFIT, SecretCategory.EVENT),
            area = SecretArea.BEDROOM,
            rewardAffection = 34,
            rewardCoins = 24,
            bonusRewardLabel = "🌌 Galaxy Star Charm",
            bonusSticker = CollectibleSticker.GALAXY_STAR_CHARM
        ),
        SecretDefinition(
            id = SecretIds.BR_GUARDIAN_OF_DREAMS,
            title = "Guardian of Dreams",
            emoji = "🛡️",
            description = "Reached deep harmony in a dark Full Moon Bedroom after mastering the Dream Walker path!",
            rarity = SecretRarity.LEGENDARY,
            categories = setOf(SecretCategory.PETTING, SecretCategory.EVENT),
            area = SecretArea.BEDROOM,
            rewardAffection = 46,
            rewardCoins = 34,
            prerequisiteSecretIds = setOf(SecretIds.BR_DREAM_WALKER)
        ),
        SecretDefinition(
            id = SecretIds.BR_CLOSET_CONQUEROR,
            title = "Closet Conqueror",
            emoji = "👒",
            description = "Discovered Furrballs wearing a favorite outfit while hiding in the Hinoki Wardrobe!",
            rarity = SecretRarity.LEGENDARY,
            categories = setOf(SecretCategory.HIDE_AND_BURST, SecretCategory.OUTFIT),
            area = SecretArea.BEDROOM,
            rewardAffection = 46,
            rewardCoins = 32,
            prerequisiteSecretIds = setOf(SecretIds.BR_WARDROBE_WANDERER)
        ),
        SecretDefinition(
            id = SecretIds.BR_DREAM_REALM_VISITOR,
            title = "Dream Realm Visitor",
            emoji = "🌈",
            description = "Drifted asleep in the Bedroom during a serene rainy night and crossed into the mythical Dream Realm!",
            rarity = SecretRarity.MYTHICAL,
            categories = setOf(SecretCategory.EVENT, SecretCategory.SEASONAL, SecretCategory.ROOM),
            area = SecretArea.BEDROOM,
            rewardAffection = 85,
            rewardCoins = 65,
            bonusRewardLabel = "💭 Mythical Dream Crest",
            prerequisiteSecretIds = setOf(SecretIds.BR_DREAM_CHASER)
        ),
        SecretDefinition(
            id = SecretIds.BR_BEDTIME_MILK,
            title = "Warm Bedtime Milk",
            emoji = "🍼",
            description = "Shared a cozy bowl of warm milk beside the glowing Bedroom nightstand lamp beneath the starry night sky.",
            rarity = SecretRarity.UNCOMMON,
            categories = setOf(SecretCategory.FEEDING, SecretCategory.ROOM),
            area = SecretArea.BEDROOM,
            rewardAffection = 20,
            rewardCoins = 14
        ),
        SecretDefinition(
            id = SecretIds.BR_STARLIT_GREEBLE_WATCH,
            title = "Starlit Greeble Watch",
            emoji = "😳",
            description = "Sat wide-eyed facing a darkened Bedroom corner under a starry night sky, intently tracking invisible midnight sprites!",
            rarity = SecretRarity.RARE,
            categories = setOf(SecretCategory.BEHAVIOUR, SecretCategory.ROOM, SecretCategory.EASTER_EGG),
            area = SecretArea.BEDROOM,
            rewardAffection = 24,
            rewardCoins = 16
        ),

        // =========================================================================
        // GARDEN SUNROOM SECRETS (22): 5 Common, 7 Uncommon, 4 Rare, 3 Epic, 2 Legendary, 1 Mythical
        // =========================================================================
        SecretDefinition(
            id = SecretIds.GS_SUNBATHING_EXPERT,
            title = "Sunbathing Expert",
            emoji = "☀️",
            description = "Soaked up warm sunbeams with a happy nap or roll in the Garden Sunroom.",
            rarity = SecretRarity.COMMON,
            categories = setOf(SecretCategory.ROOM, SecretCategory.SEASONAL),
            area = SecretArea.GARDEN_SUNROOM,
            rewardAffection = 12,
            rewardCoins = 8
        ),
        SecretDefinition(
            id = SecretIds.GS_LEAF_CHASER,
            title = "Leaf Chaser",
            emoji = "🍃",
            description = "Batted playfully at swaying foliage shadows with a feather wand in the Conservatory.",
            rarity = SecretRarity.COMMON,
            categories = setOf(SecretCategory.TOY, SecretCategory.ROOM),
            area = SecretArea.GARDEN_SUNROOM,
            rewardAffection = 10,
            rewardCoins = 6
        ),
        SecretDefinition(
            id = SecretIds.GS_PLANT_INSPECTOR,
            title = "Plant Inspector",
            emoji = "🪴",
            description = "Sniffed and inspected the lush potted Monstera leaves in the Garden Sunroom.",
            rarity = SecretRarity.COMMON,
            categories = setOf(SecretCategory.ROOM, SecretCategory.EXPLORATION),
            area = SecretArea.GARDEN_SUNROOM,
            rewardAffection = 10,
            rewardCoins = 6
        ),
        SecretDefinition(
            id = SecretIds.GS_BUTTERFLY_WATCHER,
            title = "Butterfly Watcher",
            emoji = "🦋",
            description = "Watched sunlit butterflies drift past the Garden Sunroom glass while getting pets.",
            rarity = SecretRarity.COMMON,
            categories = setOf(SecretCategory.PETTING, SecretCategory.SEASONAL),
            area = SecretArea.GARDEN_SUNROOM,
            rewardAffection = 12,
            rewardCoins = 8
        ),
        SecretDefinition(
            id = SecretIds.GS_WARM_SPOT_FINDER,
            title = "Warm Spot Finder",
            emoji = "🌼",
            description = "Claimed the warmest golden sunbeam patch in the Garden Sunroom for happy purrs.",
            rarity = SecretRarity.COMMON,
            categories = setOf(SecretCategory.BEHAVIOUR, SecretCategory.ROOM),
            area = SecretArea.GARDEN_SUNROOM,
            rewardAffection = 12,
            rewardCoins = 8
        ),
        SecretDefinition(
            id = SecretIds.GS_POT_PEEK,
            title = "Pot Peek",
            emoji = "🌿",
            description = "Peeked cheekily from behind the terracotta Monstera pot!",
            rarity = SecretRarity.UNCOMMON,
            categories = setOf(SecretCategory.HIDE_AND_BURST, SecretCategory.ROOM),
            area = SecretArea.GARDEN_SUNROOM,
            rewardAffection = 18,
            rewardCoins = 12
        ),
        SecretDefinition(
            id = SecretIds.GS_WATER_DROP_HUNTER,
            title = "Water Drop Hunter",
            emoji = "💧",
            description = "Petted Furrballs during soft Kyoto rain as she joyfully chased droplets on the conservatory glass!",
            rarity = SecretRarity.UNCOMMON,
            categories = setOf(SecretCategory.PETTING, SecretCategory.SEASONAL),
            area = SecretArea.GARDEN_SUNROOM,
            rewardAffection = 22,
            rewardCoins = 14,
            bonusRewardLabel = "💧 Raindrop Gem",
            bonusSticker = CollectibleSticker.RAINDROP_GEM
        ),
        SecretDefinition(
            id = SecretIds.GS_FERN_FRIEND,
            title = "Fern Friend",
            emoji = "🪴",
            description = "Tucked softly behind the botanical Wicker Bench inside the Garden Sunroom.",
            rarity = SecretRarity.UNCOMMON,
            categories = setOf(SecretCategory.HIDE_AND_BURST, SecretCategory.ROOM),
            area = SecretArea.GARDEN_SUNROOM,
            rewardAffection = 18,
            rewardCoins = 12
        ),
        SecretDefinition(
            id = SecretIds.GS_GARDEN_EXPLORER,
            title = "Garden Explorer",
            emoji = "🧭",
            description = "Explored every hiding nook of the Kyoto Garden Sunroom from pot to wicker bench!",
            rarity = SecretRarity.UNCOMMON,
            categories = setOf(SecretCategory.EXPLORATION, SecretCategory.HIDE_AND_BURST),
            area = SecretArea.GARDEN_SUNROOM,
            rewardAffection = 20,
            rewardCoins = 14
        ),
        SecretDefinition(
            id = SecretIds.GS_GREEN_PAWPRINTS,
            title = "Green Pawprints",
            emoji = "🌱",
            description = "Scratched and bounded energetically among the Garden Sunroom greenery!",
            rarity = SecretRarity.UNCOMMON,
            categories = setOf(SecretCategory.BEHAVIOUR, SecretCategory.ROOM),
            area = SecretArea.GARDEN_SUNROOM,
            rewardAffection = 18,
            rewardCoins = 12
        ),
        SecretDefinition(
            id = SecretIds.GS_BLOOM_WATCHER,
            title = "Bloom Watcher",
            emoji = "🌸",
            description = "Admired the conservatory blossoms wearing a Sakura Bow or bringing a floral gift!",
            rarity = SecretRarity.UNCOMMON,
            categories = setOf(SecretCategory.OUTFIT, SecretCategory.SEASONAL),
            area = SecretArea.GARDEN_SUNROOM,
            rewardAffection = 20,
            rewardCoins = 12
        ),
        SecretDefinition(
            id = SecretIds.GS_POLLINATOR_PATROL,
            title = "Pollinator Patrol",
            emoji = "🐝",
            description = "Crouched patiently and pounced along the sunlit Garden Sunroom border!",
            rarity = SecretRarity.UNCOMMON,
            categories = setOf(SecretCategory.BEHAVIOUR, SecretCategory.ROOM),
            area = SecretArea.GARDEN_SUNROOM,
            rewardAffection = 20,
            rewardCoins = 14
        ),
        SecretDefinition(
            id = SecretIds.GS_BUTTERFLY_WHISPERER,
            title = "Butterfly Whisperer",
            emoji = "🦋",
            description = "Built a gentle 5-pet streak in the sunlit Conservatory after becoming a Butterfly Watcher!",
            rarity = SecretRarity.RARE,
            categories = setOf(SecretCategory.PETTING, SecretCategory.SEASONAL),
            area = SecretArea.GARDEN_SUNROOM,
            rewardAffection = 26,
            rewardCoins = 16,
            prerequisiteSecretIds = setOf(SecretIds.GS_BUTTERFLY_WATCHER)
        ),
        SecretDefinition(
            id = SecretIds.GS_SECRET_SPROUT,
            title = "Secret Sprout",
            emoji = "🌿",
            description = "Checked the conservatory plants during gentle rain and spotted a tiny secret sprout!",
            rarity = SecretRarity.RARE,
            categories = setOf(SecretCategory.SEASONAL, SecretCategory.EASTER_EGG),
            area = SecretArea.GARDEN_SUNROOM,
            rewardAffection = 24,
            rewardCoins = 16
        ),
        SecretDefinition(
            id = SecretIds.GS_RAINY_DAY_CAT,
            title = "Rainy Day Cat",
            emoji = "🌧️",
            description = "Watched the watercolor rain and curled into a cozy Conservatory nap.",
            rarity = SecretRarity.RARE,
            categories = setOf(SecretCategory.SEASONAL, SecretCategory.BEHAVIOUR),
            area = SecretArea.GARDEN_SUNROOM,
            rewardAffection = 24,
            rewardCoins = 16
        ),
        SecretDefinition(
            id = SecretIds.GS_HIDDEN_BLOOM,
            title = "Hidden Bloom",
            emoji = "🌺",
            description = "Hid among the Conservatory botanicals while wearing the Yanaka Sakura Bow!",
            rarity = SecretRarity.RARE,
            categories = setOf(SecretCategory.OUTFIT, SecretCategory.HIDE_AND_BURST),
            area = SecretArea.GARDEN_SUNROOM,
            rewardAffection = 26,
            rewardCoins = 18
        ),
        SecretDefinition(
            id = SecretIds.GS_JUNGLE_EXPLORER,
            title = "Jungle Explorer",
            emoji = "🌴",
            description = "Climbed, stalked, and burst through the lush Garden Sunroom like a fearless mini-panther!",
            rarity = SecretRarity.EPIC,
            categories = setOf(SecretCategory.EXPLORATION, SecretCategory.BEHAVIOUR),
            area = SecretArea.GARDEN_SUNROOM,
            rewardAffection = 32,
            rewardCoins = 22,
            prerequisiteSecretIds = setOf(SecretIds.GS_GARDEN_EXPLORER)
        ),
        SecretDefinition(
            id = SecretIds.GS_KEEPER_OF_SUNROOM,
            title = "Keeper of the Sunroom",
            emoji = "🏮",
            description = "Shared a Golden Hour meal and tended the Conservatory lamp with quiet grace.",
            rarity = SecretRarity.EPIC,
            categories = setOf(SecretCategory.FEEDING, SecretCategory.ROOM),
            area = SecretArea.GARDEN_SUNROOM,
            rewardAffection = 34,
            rewardCoins = 22
        ),
        SecretDefinition(
            id = SecretIds.GS_RARE_ORCHID_OBSERVER,
            title = "Rare Orchid Observer",
            emoji = "🪻",
            description = "Inspected the Garden Sunroom foliage by lantern light under a luminous Full Moon!",
            rarity = SecretRarity.EPIC,
            categories = setOf(SecretCategory.EVENT, SecretCategory.EASTER_EGG),
            area = SecretArea.GARDEN_SUNROOM,
            rewardAffection = 34,
            rewardCoins = 24
        ),
        SecretDefinition(
            id = SecretIds.GS_SPIRIT_OF_GARDEN,
            title = "Spirit of the Garden",
            emoji = "🌸",
            description = "As Keeper of the Sunroom, received a magical blossom gift beneath golden or rainy skies!",
            rarity = SecretRarity.LEGENDARY,
            categories = setOf(SecretCategory.SEASONAL, SecretCategory.EVENT),
            area = SecretArea.GARDEN_SUNROOM,
            rewardAffection = 48,
            rewardCoins = 34,
            prerequisiteSecretIds = setOf(SecretIds.GS_KEEPER_OF_SUNROOM)
        ),
        SecretDefinition(
            id = SecretIds.GS_GOLDEN_BUTTERFLY,
            title = "Golden Butterfly Encounter",
            emoji = "🦋",
            description = "Encountered the legendary shimmering Golden Butterfly as it fluttered down to greet Furrballs!",
            rarity = SecretRarity.LEGENDARY,
            categories = setOf(SecretCategory.EVENT, SecretCategory.SEASONAL),
            area = SecretArea.GARDEN_SUNROOM,
            rewardAffection = 50,
            rewardCoins = 36,
            bonusRewardLabel = "🦋 Gold Butterfly Pin",
            bonusSticker = CollectibleSticker.GOLDEN_BUTTERFLY_PIN
        ),
        SecretDefinition(
            id = SecretIds.GS_RAINBOW_BLOOM,
            title = "Rainbow Bloom Discovery",
            emoji = "🌈",
            description = "After rain and sunshine graced the Conservatory, Rainbow Zoomies awakened the mythical Rainbow Bloom!",
            rarity = SecretRarity.MYTHICAL,
            categories = setOf(SecretCategory.SEASONAL, SecretCategory.EVENT, SecretCategory.BEHAVIOUR),
            area = SecretArea.GARDEN_SUNROOM,
            rewardAffection = 85,
            rewardCoins = 65,
            bonusRewardLabel = "🌈 Prismatic Petal Aura",
            prerequisiteSecretIds = setOf(SecretIds.GS_WATER_DROP_HUNTER, SecretIds.GS_BUTTERFLY_WHISPERER)
        ),
        SecretDefinition(
            id = SecretIds.GS_MOONBEAM_CONSERVATORY,
            title = "Moonbeam Conservatory",
            emoji = "🌙",
            description = "Curled up in the dark Garden Sunroom under a luminous Full Moon for a peaceful 3-pet moonbeam purr!",
            rarity = SecretRarity.RARE,
            categories = setOf(SecretCategory.PETTING, SecretCategory.ROOM, SecretCategory.EVENT),
            area = SecretArea.GARDEN_SUNROOM,
            rewardAffection = 26,
            rewardCoins = 18
        ),
        SecretDefinition(
            id = SecretIds.GS_SUNLIT_YAWN,
            title = "Sunlit Conservatory Yawn",
            emoji = "🥱",
            description = "Stretched out among the potted greenery in the Garden Sunroom for a huge, cozy afternoon yawn bathed in Yanaka Golden Hour light!",
            rarity = SecretRarity.UNCOMMON,
            categories = setOf(SecretCategory.BEHAVIOUR, SecretCategory.ROOM, SecretCategory.SEASONAL),
            area = SecretArea.GARDEN_SUNROOM,
            rewardAffection = 20,
            rewardCoins = 14
        ),
        SecretDefinition(
            id = SecretIds.GS_SUNBEAM_MOTE_PAWS,
            title = "Sunbeam Mote Paws",
            emoji = "✨",
            description = "Batted playfully with soft paws at golden dust motes drifting through the daytime Garden Sunroom sunbeams!",
            rarity = SecretRarity.UNCOMMON,
            categories = setOf(SecretCategory.BEHAVIOUR, SecretCategory.ROOM, SecretCategory.SEASONAL),
            area = SecretArea.GARDEN_SUNROOM,
            rewardAffection = 20,
            rewardCoins = 14
        ),
        SecretDefinition(
            id = SecretIds.GS_RAINLIT_FERN_SNIFF,
            title = "Rainlit Fern Sniff",
            emoji = "🌿",
            description = "Sniffed around the dewy ferns and potted greenery in the Garden Sunroom beside the warm glowing post lamp while soft Kyoto rain pattered on the glass!",
            rarity = SecretRarity.UNCOMMON,
            categories = setOf(SecretCategory.EXPLORATION, SecretCategory.ROOM, SecretCategory.SEASONAL),
            area = SecretArea.GARDEN_SUNROOM,
            rewardAffection = 20,
            rewardCoins = 14
        ),

        // =========================================================================
        // CAT PALACE SECRETS (18): 4 Common, 6 Uncommon, 3 Rare, 2 Epic, 2 Legendary, 1 Mythical
        // =========================================================================
        SecretDefinition(
            id = SecretIds.CP_THRONE_TESTER,
            title = "Throne Tester",
            emoji = "🪑",
            description = "Tested the plush crimson Royal Throne at the heart of the Grand Cat Palace.",
            rarity = SecretRarity.COMMON,
            categories = setOf(SecretCategory.ROOM, SecretCategory.EXPLORATION),
            area = SecretArea.CAT_PALACE,
            rewardAffection = 12,
            rewardCoins = 8
        ),
        SecretDefinition(
            id = SecretIds.CP_TUNNEL_TRAVELLER,
            title = "Tunnel Traveller",
            emoji = "🚂",
            description = "Rode the royal cardboard train tunnel straight across the Cat Palace hall!",
            rarity = SecretRarity.COMMON,
            categories = setOf(SecretCategory.TOY, SecretCategory.ROOM),
            area = SecretArea.CAT_PALACE,
            rewardAffection = 12,
            rewardCoins = 8
        ),
        SecretDefinition(
            id = SecretIds.CP_CASTLE_SCOUT,
            title = "Castle Scout",
            emoji = "🏰",
            description = "Scouted the Grand Cat Palace heights with bold climbs and joyful leaps.",
            rarity = SecretRarity.COMMON,
            categories = setOf(SecretCategory.EXPLORATION, SecretCategory.BEHAVIOUR),
            area = SecretArea.CAT_PALACE,
            rewardAffection = 12,
            rewardCoins = 8
        ),
        SecretDefinition(
            id = SecretIds.CP_ROYAL_NAPPER,
            title = "Royal Napper",
            emoji = "😴",
            description = "Claimed a regal afternoon nap right inside the Grand Cat Palace.",
            rarity = SecretRarity.COMMON,
            categories = setOf(SecretCategory.ROOM, SecretCategory.BEHAVIOUR),
            area = SecretArea.CAT_PALACE,
            rewardAffection = 12,
            rewardCoins = 8
        ),
        SecretDefinition(
            id = SecretIds.CP_SECRET_TUNNEL_ROUTE,
            title = "Secret Tunnel Route",
            emoji = "🟥",
            description = "Slipped behind the Left Velvet Drape pillar into a secret palace passageway!",
            rarity = SecretRarity.UNCOMMON,
            categories = setOf(SecretCategory.HIDE_AND_BURST, SecretCategory.EXPLORATION),
            area = SecretArea.CAT_PALACE,
            rewardAffection = 18,
            rewardCoins = 12
        ),
        SecretDefinition(
            id = SecretIds.CP_PALACE_PARADE,
            title = "Palace Parade",
            emoji = "🎺",
            description = "Announced arrival in the Cat Palace with both a royal stretch and a proud meow!",
            rarity = SecretRarity.UNCOMMON,
            categories = setOf(SecretCategory.BEHAVIOUR, SecretCategory.ROOM),
            area = SecretArea.CAT_PALACE,
            rewardAffection = 18,
            rewardCoins = 12
        ),
        SecretDefinition(
            id = SecretIds.CP_TOWER_CLIMBER,
            title = "Tower Climber",
            emoji = "🗼",
            description = "Scaled the Grand Cat Palace spire three times to survey the entire kingdom!",
            rarity = SecretRarity.UNCOMMON,
            categories = setOf(SecretCategory.EXPLORATION, SecretCategory.BEHAVIOUR),
            area = SecretArea.CAT_PALACE,
            rewardAffection = 20,
            rewardCoins = 14
        ),
        SecretDefinition(
            id = SecretIds.CP_HIDDEN_ALCOVE,
            title = "Hidden Alcove",
            emoji = "🏛️",
            description = "Tucked neatly behind the Right Velvet Drape alcove without a whisker showing!",
            rarity = SecretRarity.UNCOMMON,
            categories = setOf(SecretCategory.HIDE_AND_BURST, SecretCategory.ROOM),
            area = SecretArea.CAT_PALACE,
            rewardAffection = 18,
            rewardCoins = 12
        ),
        SecretDefinition(
            id = SecretIds.CP_ROYAL_EXPLORER,
            title = "Royal Explorer",
            emoji = "🗺️",
            description = "Mastered all three hiding spots across the Grand Cat Palace!",
            rarity = SecretRarity.UNCOMMON,
            categories = setOf(SecretCategory.EXPLORATION, SecretCategory.HIDE_AND_BURST),
            area = SecretArea.CAT_PALACE,
            rewardAffection = 22,
            rewardCoins = 14
        ),
        SecretDefinition(
            id = SecretIds.CP_BANNER_WATCHER,
            title = "Banner Watcher",
            emoji = "🕯️",
            description = "Toggled the sparkling Palace chandelier four times to watch golden reflections dance.",
            rarity = SecretRarity.UNCOMMON,
            categories = setOf(SecretCategory.ROOM, SecretCategory.EASTER_EGG),
            area = SecretArea.CAT_PALACE,
            rewardAffection = 18,
            rewardCoins = 12
        ),
        SecretDefinition(
            id = SecretIds.CP_CASTLE_CHAMPION,
            title = "Castle Champion",
            emoji = "🏆",
            description = "Tracked down Furrballs during a spirited Hide & Seek round inside the Cat Palace!",
            rarity = SecretRarity.RARE,
            categories = setOf(SecretCategory.HIDE_AND_BURST, SecretCategory.ROOM),
            area = SecretArea.CAT_PALACE,
            rewardAffection = 26,
            rewardCoins = 18
        ),
        SecretDefinition(
            id = SecretIds.CP_ROYAL_GUARD,
            title = "Royal Guard",
            emoji = "⚔️",
            description = "Performed a vigilant Wait & Pounce patrol in the Cat Palace wearing royal or pirate gear!",
            rarity = SecretRarity.RARE,
            categories = setOf(SecretCategory.OUTFIT, SecretCategory.BEHAVIOUR),
            area = SecretArea.CAT_PALACE,
            rewardAffection = 26,
            rewardCoins = 18,
            bonusRewardLabel = "🧭 Pirate Compass",
            bonusSticker = CollectibleSticker.PIRATE_COMPASS
        ),
        SecretDefinition(
            id = SecretIds.CP_ANCIENT_PAWPRINT,
            title = "Ancient Pawprint",
            emoji = "🐾",
            description = "Left royal claw marks and splashed the chalice to uncover an ancient palace pawprint!",
            rarity = SecretRarity.RARE,
            categories = setOf(SecretCategory.EASTER_EGG, SecretCategory.ROOM),
            area = SecretArea.CAT_PALACE,
            rewardAffection = 24,
            rewardCoins = 16
        ),
        SecretDefinition(
            id = SecretIds.CP_HEIR_TO_THRONE,
            title = "Heir to the Throne",
            emoji = "🎖️",
            description = "Earned a 5-pet devotion streak inside the Cat Palace after testing the Royal Throne!",
            rarity = SecretRarity.EPIC,
            categories = setOf(SecretCategory.PETTING, SecretCategory.ROOM),
            area = SecretArea.CAT_PALACE,
            rewardAffection = 32,
            rewardCoins = 22,
            prerequisiteSecretIds = setOf(SecretIds.CP_THRONE_TESTER)
        ),
        SecretDefinition(
            id = SecretIds.CP_PALACE_LEGEND,
            title = "Palace Legend",
            emoji = "📜",
            description = "Explored every Palace hideout, gathered gleaming royal keepsakes, and performed a legendary Royal Stretch!",
            rarity = SecretRarity.EPIC,
            categories = setOf(SecretCategory.EXPLORATION, SecretCategory.EASTER_EGG),
            area = SecretArea.CAT_PALACE,
            rewardAffection = 36,
            rewardCoins = 24,
            prerequisiteSecretIds = setOf(SecretIds.CP_ROYAL_EXPLORER)
        ),
        SecretDefinition(
            id = SecretIds.CP_CROWN_OF_CUTIE_KAT,
            title = "Crown of Furrballs",
            emoji = "👑",
            description = "Honored the Royal Throne in the Grand Cat Palace to unlock & equip the gleaming King Cutie Crown!",
            rarity = SecretRarity.LEGENDARY,
            categories = setOf(SecretCategory.OUTFIT, SecretCategory.ROOM, SecretCategory.EASTER_EGG),
            area = SecretArea.CAT_PALACE,
            rewardAffection = 48,
            rewardCoins = 34,
            bonusRewardLabel = "👑 King Cutie Crown Outfit",
            bonusSticker = CollectibleSticker.ROYAL_CROWN_CREST,
            bonusAccessory = CatAccessory.KING_CROWN,
            prerequisiteSecretIds = setOf(SecretIds.CP_THRONE_TESTER)
        ),
        SecretDefinition(
            id = SecretIds.CP_ROYAL_CORONATION,
            title = "Royal Coronation",
            emoji = "🍽️",
            description = "Celebrated the Crown of Furrballs with a royal milk or fish banquet in the Cat Palace!",
            rarity = SecretRarity.LEGENDARY,
            categories = setOf(SecretCategory.FEEDING, SecretCategory.OUTFIT),
            area = SecretArea.CAT_PALACE,
            rewardAffection = 48,
            rewardCoins = 35,
            prerequisiteSecretIds = setOf(SecretIds.CP_CROWN_OF_CUTIE_KAT)
        ),
        SecretDefinition(
            id = SecretIds.CP_TRUE_RULER,
            title = "True Ruler of the Palace",
            emoji = "👑",
            description = "Won a gilded Cat Palace Hide & Seek wearing the Crown after your Royal Coronation!",
            rarity = SecretRarity.MYTHICAL,
            categories = setOf(SecretCategory.OUTFIT, SecretCategory.HIDE_AND_BURST, SecretCategory.ROOM),
            area = SecretArea.CAT_PALACE,
            rewardAffection = 90,
            rewardCoins = 70,
            bonusRewardLabel = "👑 Sovereign of Cat City Crest",
            prerequisiteSecretIds = setOf(SecretIds.CP_ROYAL_CORONATION)
        ),
        SecretDefinition(
            id = SecretIds.CP_MOONLIT_CHANDELIER,
            title = "Moonlit Chandelier",
            emoji = "🌟",
            description = "Shared a gentle 3-pet cuddle beneath the Grand Cat Palace's glowing golden chandelier while a Full Moon shone outside.",
            rarity = SecretRarity.RARE,
            categories = setOf(SecretCategory.PETTING, SecretCategory.ROOM, SecretCategory.EVENT),
            area = SecretArea.CAT_PALACE,
            rewardAffection = 26,
            rewardCoins = 18
        ),
        SecretDefinition(
            id = SecretIds.CP_SAKURA_COURT_WALTZ,
            title = "Sakura Court Waltz",
            emoji = "🌸",
            description = "Wore the Yanaka Sakura Bow beneath the lit Grand Cat Palace chandelier at Golden Hour and danced a graceful royal waltz!",
            rarity = SecretRarity.EPIC,
            categories = setOf(SecretCategory.OUTFIT, SecretCategory.ROOM, SecretCategory.BEHAVIOUR),
            area = SecretArea.CAT_PALACE,
            rewardAffection = 34,
            rewardCoins = 22
        ),
        SecretDefinition(
            id = SecretIds.CP_VELVET_PLAY_BOW,
            title = "Velvet Court Play Bow",
            emoji = "🎀",
            description = "Dropped into a playful front-paw bow on the plush velvet carpet beneath the glowing Grand Cat Palace chandelier, puff-tail wagging like a royal court jester!",
            rarity = SecretRarity.UNCOMMON,
            categories = setOf(SecretCategory.BEHAVIOUR, SecretCategory.ROOM),
            area = SecretArea.CAT_PALACE,
            rewardAffection = 20,
            rewardCoins = 14
        ),
        SecretDefinition(
            id = SecretIds.CP_RAINDROP_COURT_WATCH,
            title = "Raindrop Court Watch",
            emoji = "🌧️",
            description = "Perched upright beneath the glowing Grand Cat Palace chandelier in a serene royal sit, watching soft raindrops shimmer past the tall windows!",
            rarity = SecretRarity.RARE,
            categories = setOf(SecretCategory.BEHAVIOUR, SecretCategory.ROOM, SecretCategory.SEASONAL),
            area = SecretArea.CAT_PALACE,
            rewardAffection = 24,
            rewardCoins = 16
        ),
        SecretDefinition(
            id = SecretIds.CP_CHANDELIER_SHADOW_GLANCE,
            title = "Chandelier Shadow Glance",
            emoji = "👀",
            description = "Glanced playfully back over her shoulder at her own flickering tail shadow beneath the glowing Grand Cat Palace chandelier on a starry night!",
            rarity = SecretRarity.RARE,
            categories = setOf(SecretCategory.BEHAVIOUR, SecretCategory.ROOM, SecretCategory.EVENT),
            area = SecretArea.CAT_PALACE,
            rewardAffection = 24,
            rewardCoins = 16
        ),

        // =========================================================================
        // OUTDOOR CATIO SECRETS (19): 5 Common, 5 Uncommon, 4 Rare, 2 Epic, 2 Legendary, 1 Mythical
        // =========================================================================
        SecretDefinition(
            id = SecretIds.OC_SKYWAY_STROLLER,
            title = "Skyway Stroller",
            emoji = "🪵",
            description = "Climbed the winter trees and strolled proudly across the high Outdoor Catio pipe!",
            rarity = SecretRarity.COMMON,
            categories = setOf(SecretCategory.EXPLORATION, SecretCategory.ROOM),
            area = SecretArea.OUTDOOR_CATIO,
            rewardAffection = 12,
            rewardCoins = 8
        ),
        SecretDefinition(
            id = SecretIds.OC_WINTER_BARK_SCRATCHER,
            title = "Winter Bark Scratcher",
            emoji = "🌳",
            description = "Sharpened playful claws along the dark winter tree trunks of the Outdoor Catio.",
            rarity = SecretRarity.COMMON,
            categories = setOf(SecretCategory.ROOM, SecretCategory.BEHAVIOUR),
            area = SecretArea.OUTDOOR_CATIO,
            rewardAffection = 10,
            rewardCoins = 6
        ),
        SecretDefinition(
            id = SecretIds.OC_BREEZE_WHISKERS,
            title = "Breeze Whiskers",
            emoji = "🍃",
            description = "Felt the crisp rooftop breeze with contented purrs and whisker rubs outdoors.",
            rarity = SecretRarity.COMMON,
            categories = setOf(SecretCategory.BEHAVIOUR, SecretCategory.SEASONAL),
            area = SecretArea.OUTDOOR_CATIO,
            rewardAffection = 10,
            rewardCoins = 6
        ),
        SecretDefinition(
            id = SecretIds.OC_SHELTER_PEEK,
            title = "Shelter Peek",
            emoji = "🏡",
            description = "Tucked inside the warm Cedar Cat Shelter and peeked out onto the rooftop deck!",
            rarity = SecretRarity.COMMON,
            categories = setOf(SecretCategory.HIDE_AND_BURST, SecretCategory.ROOM),
            area = SecretArea.OUTDOOR_CATIO,
            rewardAffection = 12,
            rewardCoins = 8
        ),
        SecretDefinition(
            id = SecretIds.OC_PLANTER_PROWLER,
            title = "Planter Prowler",
            emoji = "🌿",
            description = "Crouched behind the Garden Shrub Planter beside the right winter tree!",
            rarity = SecretRarity.UNCOMMON,
            categories = setOf(SecretCategory.HIDE_AND_BURST, SecretCategory.ROOM),
            area = SecretArea.OUTDOOR_CATIO,
            rewardAffection = 18,
            rewardCoins = 12
        ),
        SecretDefinition(
            id = SecretIds.OC_LANTERN_FIREFLIES,
            title = "Lantern Fireflies",
            emoji = "🏮",
            description = "Switched the Outdoor Catio solar lantern beneath a starry Japanese night sky!",
            rarity = SecretRarity.UNCOMMON,
            categories = setOf(SecretCategory.ROOM, SecretCategory.EVENT),
            area = SecretArea.OUTDOOR_CATIO,
            rewardAffection = 18,
            rewardCoins = 12
        ),
        SecretDefinition(
            id = SecretIds.OC_ROOFTOP_ACROBATS,
            title = "Rooftop Acrobats",
            emoji = "🤸",
            description = "Combined high-pipe strolling with energetic leaps across the Outdoor Catio!",
            rarity = SecretRarity.UNCOMMON,
            categories = setOf(SecretCategory.BEHAVIOUR, SecretCategory.EXPLORATION),
            area = SecretArea.OUTDOOR_CATIO,
            rewardAffection = 20,
            rewardCoins = 14
        ),
        SecretDefinition(
            id = SecretIds.OC_CATIO_RAIN_PUDDLES,
            title = "Catio Rain Puddles",
            emoji = "☔",
            description = "Splashed and watched rippling rain puddles collect on the cedar Catio deck!",
            rarity = SecretRarity.UNCOMMON,
            categories = setOf(SecretCategory.SEASONAL, SecretCategory.ROOM),
            area = SecretArea.OUTDOOR_CATIO,
            rewardAffection = 20,
            rewardCoins = 14
        ),
        SecretDefinition(
            id = SecretIds.OC_FRESH_AIR_ZOOMIES,
            title = "Fresh Air Zoomies",
            emoji = "💨",
            description = "Tore across the open cedar rooftop in an unstoppable burst of Ultra Zoomies!",
            rarity = SecretRarity.UNCOMMON,
            categories = setOf(SecretCategory.BEHAVIOUR, SecretCategory.ROOM),
            area = SecretArea.OUTDOOR_CATIO,
            rewardAffection = 18,
            rewardCoins = 12
        ),
        SecretDefinition(
            id = SecretIds.OC_CATIO_HIDE_MASTER,
            title = "Catio Hide Master",
            emoji = "🫣",
            description = "Found clever concealment inside both the Cedar Shelter and the Shrub Planter!",
            rarity = SecretRarity.RARE,
            categories = setOf(SecretCategory.HIDE_AND_BURST, SecretCategory.EXPLORATION),
            area = SecretArea.OUTDOOR_CATIO,
            rewardAffection = 26,
            rewardCoins = 18
        ),
        SecretDefinition(
            id = SecretIds.OC_GOLDEN_ROOFTOP_SUNSET,
            title = "Golden Rooftop Sunset",
            emoji = "🌇",
            description = "Shared warm pets on the Outdoor Catio as Yanaka's Golden Hour lit up the sky.",
            rarity = SecretRarity.RARE,
            categories = setOf(SecretCategory.PETTING, SecretCategory.SEASONAL),
            area = SecretArea.OUTDOOR_CATIO,
            rewardAffection = 24,
            rewardCoins = 16
        ),
        SecretDefinition(
            id = SecretIds.OC_WINTER_BRANCH_STALKER,
            title = "Winter Branch Stalker",
            emoji = "🐆",
            description = "Executed a crisp Wait & Pounce beneath the bare dark winter branches of the Catio!",
            rarity = SecretRarity.RARE,
            categories = setOf(SecretCategory.BEHAVIOUR, SecretCategory.ROOM),
            area = SecretArea.OUTDOOR_CATIO,
            rewardAffection = 24,
            rewardCoins = 16
        ),
        SecretDefinition(
            id = SecretIds.OC_ROOFTOP_MOONWALK,
            title = "Rooftop Moonwalk",
            emoji = "🌕",
            description = "A Skyway Stroller who celebrated beneath the Full Moon on the Outdoor Catio!",
            rarity = SecretRarity.EPIC,
            categories = setOf(SecretCategory.EVENT, SecretCategory.BEHAVIOUR),
            area = SecretArea.OUTDOOR_CATIO,
            rewardAffection = 34,
            rewardCoins = 22,
            prerequisiteSecretIds = setOf(SecretIds.OC_SKYWAY_STROLLER)
        ),
        SecretDefinition(
            id = SecretIds.OC_PIRATE_OF_CATIO,
            title = "Pirate of the Catio",
            emoji = "🏴‍☠️",
            description = "Braved the Outdoor Catio skyway pipe in a Pirate Hat during rain or Full Moon!",
            rarity = SecretRarity.EPIC,
            categories = setOf(SecretCategory.OUTFIT, SecretCategory.EXPLORATION),
            area = SecretArea.OUTDOOR_CATIO,
            rewardAffection = 34,
            rewardCoins = 24
        ),
        SecretDefinition(
            id = SecretIds.OC_BIRDWATCHERS_PARADISE,
            title = "Birdwatcher's Paradise",
            emoji = "🐦",
            description = "Chattered, stalked, and bonded beside the visiting Japanese songbird in the Outdoor Catio!",
            rarity = SecretRarity.LEGENDARY,
            categories = setOf(SecretCategory.EVENT, SecretCategory.BEHAVIOUR, SecretCategory.SEASONAL),
            area = SecretArea.OUTDOOR_CATIO,
            rewardAffection = 48,
            rewardCoins = 34
        ),
        SecretDefinition(
            id = SecretIds.OC_PHANTOM_ROOFTOP_SEEKER,
            title = "Phantom Rooftop Seeker",
            emoji = "🌠",
            description = "As Catio Hide Master, spotted Furrballs in a nighttime Outdoor Catio Hide & Seek!",
            rarity = SecretRarity.LEGENDARY,
            categories = setOf(SecretCategory.HIDE_AND_BURST, SecretCategory.EVENT),
            area = SecretArea.OUTDOOR_CATIO,
            rewardAffection = 48,
            rewardCoins = 34,
            prerequisiteSecretIds = setOf(SecretIds.OC_CATIO_HIDE_MASTER)
        ),
        SecretDefinition(
            id = SecretIds.OC_VISITOR_FROM_STARS,
            title = "Visitor from the Stars",
            emoji = "🛸",
            description = "Witnessed a once-in-a-blue-moon glowing celestial visitor descend into the Outdoor Catio while Furrballs gazed in wonder!",
            rarity = SecretRarity.MYTHICAL,
            categories = setOf(SecretCategory.EVENT, SecretCategory.EASTER_EGG, SecretCategory.EXPLORATION),
            area = SecretArea.OUTDOOR_CATIO,
            rewardAffection = 95,
            rewardCoins = 75,
            bonusRewardLabel = "🛸 Starlight Visitor Emblem"
        ),
        SecretDefinition(
            id = SecretIds.OC_CEDAR_NAP_BREEZE,
            title = "Cedar Breeze Napper",
            emoji = "🍃",
            description = "Curled up for a peaceful open-air nap on the Outdoor Catio cedar deck beneath a gentle sunlit breeze!",
            rarity = SecretRarity.COMMON,
            categories = setOf(SecretCategory.ROOM, SecretCategory.BEHAVIOUR, SecretCategory.SEASONAL),
            area = SecretArea.OUTDOOR_CATIO,
            rewardAffection = 12,
            rewardCoins = 8
        ),
        SecretDefinition(
            id = SecretIds.OC_STARDUST_LOOKOUT,
            title = "Stardust Lookout",
            emoji = "🌌",
            description = "Wore the Galaxy Purr Scarf on the Outdoor Catio under a starry night sky and shared a cozy 3-pet purr streak!",
            rarity = SecretRarity.RARE,
            categories = setOf(SecretCategory.OUTFIT, SecretCategory.PETTING, SecretCategory.ROOM),
            area = SecretArea.OUTDOOR_CATIO,
            rewardAffection = 26,
            rewardCoins = 18
        ),
        SecretDefinition(
            id = SecretIds.OC_LANTERN_TAIL_CHASE,
            title = "Lantern-Lit Tail Chase",
            emoji = "🏮",
            description = "Spun in joyful circles chasing her own fluffy tail beside the glowing solar lantern on the Outdoor Catio under a starry night sky!",
            rarity = SecretRarity.RARE,
            categories = setOf(SecretCategory.BEHAVIOUR, SecretCategory.ROOM, SecretCategory.EVENT),
            area = SecretArea.OUTDOOR_CATIO,
            rewardAffection = 24,
            rewardCoins = 16
        ),
        SecretDefinition(
            id = SecretIds.OC_ROOFTOP_BUNNY_HOPS,
            title = "Rooftop Bunny Hops",
            emoji = "🐇",
            description = "Bounced across the sunny Outdoor Catio cedar deck in springy little bunny hops of pure joy beneath a fresh daytime breeze!",
            rarity = SecretRarity.UNCOMMON,
            categories = setOf(SecretCategory.BEHAVIOUR, SecretCategory.ROOM, SecretCategory.SEASONAL),
            area = SecretArea.OUTDOOR_CATIO,
            rewardAffection = 20,
            rewardCoins = 14
        ),
        SecretDefinition(
            id = SecretIds.OC_TWILIGHT_BUTTERFLY_CHASE,
            title = "Twilight Butterfly Chase",
            emoji = "🦋",
            description = "Fluttered after an amber-winged butterfly drifting across the Outdoor Catio cedar deck beneath Yanaka's warm Golden Hour sky!",
            rarity = SecretRarity.RARE,
            categories = setOf(SecretCategory.BEHAVIOUR, SecretCategory.ROOM, SecretCategory.SEASONAL),
            area = SecretArea.OUTDOOR_CATIO,
            rewardAffection = 24,
            rewardCoins = 16
        ),
        SecretDefinition(
            id = SecretIds.OC_MOONLIT_CEDAR_STROLL,
            title = "Moonlit Cedar Stroll",
            emoji = "🐾",
            description = "Padded leisurely across the Outdoor Catio cedar deck by warm solar lantern light beneath a starry Yanaka night sky!",
            rarity = SecretRarity.UNCOMMON,
            categories = setOf(SecretCategory.BEHAVIOUR, SecretCategory.EXPLORATION, SecretCategory.ROOM),
            area = SecretArea.OUTDOOR_CATIO,
            rewardAffection = 20,
            rewardCoins = 14
        ),

        // =========================================================================
        // GLOBAL / CROSS-ROOM / PERSONALITY SECRETS (15)
        // 4 Common, 3 Uncommon, 3 Rare, 2 Epic, 1 Legendary, 2 Mythical
        // =========================================================================
        SecretDefinition(
            id = SecretIds.GL_HELLO_MEOW,
            title = "Hello, Meow!",
            emoji = "🎵",
            description = "Shared a cheerful musical meow conversation with Furrballs.",
            rarity = SecretRarity.COMMON,
            categories = setOf(SecretCategory.BEHAVIOUR),
            area = SecretArea.GLOBAL,
            rewardAffection = 10,
            rewardCoins = 6
        ),
        SecretDefinition(
            id = SecretIds.GL_SQUEAKY_CLEAN,
            title = "Squeaky Clean",
            emoji = "🛁",
            description = "Enjoyed a complete warm bubble shower from start to fluffy dry-off shake!",
            rarity = SecretRarity.COMMON,
            categories = setOf(SecretCategory.BEHAVIOUR),
            area = SecretArea.GLOBAL,
            rewardAffection = 14,
            rewardCoins = 10
        ),
        SecretDefinition(
            id = SecretIds.GL_LAP_NAPPER,
            title = "Lap Napper",
            emoji = "❤️",
            description = "Furrballs curled up warmly for an affectionate lap nap cuddle.",
            rarity = SecretRarity.COMMON,
            categories = setOf(SecretCategory.PETTING, SecretCategory.BEHAVIOUR),
            area = SecretArea.GLOBAL,
            rewardAffection = 16,
            rewardCoins = 10,
            bonusRewardLabel = "🌸 Sakura Petal Sticker",
            bonusSticker = CollectibleSticker.SAKURA_PETAL
        ),
        SecretDefinition(
            id = SecretIds.GL_HEARTFELT_GIFT,
            title = "Heartfelt Gift",
            emoji = "🌸",
            description = "Furrballs trotted up proudly carrying a hand-picked sakura gift just for you.",
            rarity = SecretRarity.COMMON,
            categories = setOf(SecretCategory.EVENT, SecretCategory.SEASONAL),
            area = SecretArea.GLOBAL,
            rewardAffection = 16,
            rewardCoins = 10,
            bonusRewardLabel = "🔔 Maneki Bell Sticker",
            bonusSticker = CollectibleSticker.LUCKY_MANEKI_BELL
        ),
        SecretDefinition(
            id = SecretIds.GL_YANAKA_EXPLORER,
            title = "Yanaka Home Explorer",
            emoji = "🏡",
            description = "Explored all five rooms of your chic Japanese cat-city home!",
            rarity = SecretRarity.UNCOMMON,
            categories = setOf(SecretCategory.EXPLORATION, SecretCategory.ROOM),
            area = SecretArea.GLOBAL,
            rewardAffection = 22,
            rewardCoins = 16
        ),
        SecretDefinition(
            id = SecretIds.GL_HEARTS_TRUE_NAME,
            title = "Heart's True Name",
            emoji = "💌",
            description = "Taught Furrballs a personal nickname she will lovingly remember.",
            rarity = SecretRarity.UNCOMMON,
            categories = setOf(SecretCategory.PETTING, SecretCategory.EASTER_EGG),
            area = SecretArea.GLOBAL,
            rewardAffection = 18,
            rewardCoins = 12
        ),
        SecretDefinition(
            id = SecretIds.GL_CHERISHED_FAVORITE,
            title = "Cherished Favorite",
            emoji = "🧸",
            description = "Played enough with one toy for Furrballs to remember it as her all-time favorite!",
            rarity = SecretRarity.UNCOMMON,
            categories = setOf(SecretCategory.TOY, SecretCategory.BEHAVIOUR),
            area = SecretArea.GLOBAL,
            rewardAffection = 20,
            rewardCoins = 12
        ),
        SecretDefinition(
            id = SecretIds.GL_HIDE_SEEK_PRO,
            title = "Hide & Seek Pro",
            emoji = "🔍",
            description = "Spotted Furrballs concealed in a real room hiding place and sparked a joyful burst!",
            rarity = SecretRarity.RARE,
            categories = setOf(SecretCategory.HIDE_AND_BURST, SecretCategory.EXPLORATION),
            area = SecretArea.GLOBAL,
            rewardAffection = 24,
            rewardCoins = 16,
            bonusRewardLabel = "🔍 Hide & Seek Star",
            bonusSticker = CollectibleSticker.HIDE_SEEK_RIBBON
        ),
        SecretDefinition(
            id = SecretIds.GL_GOURMET_KITTY,
            title = "Gourmet Kitty",
            emoji = "🐟",
            description = "Delighted Furrballs with both creamy warm milk and freshly served fish!",
            rarity = SecretRarity.RARE,
            categories = setOf(SecretCategory.FEEDING),
            area = SecretArea.GLOBAL,
            rewardAffection = 24,
            rewardCoins = 16
        ),
        SecretDefinition(
            id = SecretIds.GL_TAIL_MOONWALK,
            title = "Moonwalk Maestro",
            emoji = "🕺",
            description = "Petted Furrballs' tail ten times in the Living Room to unveil a silky moonwalk!",
            rarity = SecretRarity.EPIC,
            categories = setOf(SecretCategory.PETTING, SecretCategory.EASTER_EGG),
            area = SecretArea.GLOBAL,
            rewardAffection = 34,
            rewardCoins = 22,
            bonusRewardLabel = "🍵 Matcha Cup Sticker",
            bonusSticker = CollectibleSticker.MATCHA_TEACUP
        ),
        SecretDefinition(
            id = SecretIds.GL_MOONLIGHT_ZOOMIES,
            title = "Moonlight Zoomies",
            emoji = "🌕",
            description = "Unleashed radiant Rainbow Super Zoomies beneath a luminous Full Moon!",
            rarity = SecretRarity.EPIC,
            categories = setOf(SecretCategory.EVENT, SecretCategory.BEHAVIOUR),
            area = SecretArea.GLOBAL,
            rewardAffection = 34,
            rewardCoins = 24,
            bonusRewardLabel = "🌈 Rainbow Zoomies Badge",
            bonusSticker = CollectibleSticker.RAINBOW_TRAIL_BADGE
        ),
        SecretDefinition(
            id = SecretIds.GL_SPIRIT_MOUSE,
            title = "Spirit Mouse Sighting",
            emoji = "👻",
            description = "Encountered and caught the luminous Spirit Ghost Mouse tiptoeing through the night!",
            rarity = SecretRarity.LEGENDARY,
            categories = setOf(SecretCategory.EVENT, SecretCategory.EASTER_EGG),
            area = SecretArea.GLOBAL,
            rewardAffection = 46,
            rewardCoins = 32,
            bonusRewardLabel = "👻 Spirit Mouse Charm",
            bonusSticker = CollectibleSticker.GHOST_MOUSE_CHARM
        ),
        SecretDefinition(
            id = SecretIds.GL_SPIRIT_OF_CAT_CITY,
            title = "Spirit of Cat City",
            emoji = "🌈",
            description = "Forged a Level 10+ bond and uncovered at least 25 secrets across Yanaka — a truly mythical friendship!",
            rarity = SecretRarity.MYTHICAL,
            categories = setOf(SecretCategory.EXPLORATION, SecretCategory.PETTING),
            area = SecretArea.GLOBAL,
            rewardAffection = 90,
            rewardCoins = 70,
            bonusRewardLabel = "✨ Mythical Bond Crest",
            prerequisiteSecretIds = setOf(SecretIds.GL_YANAKA_EXPLORER)
        ),
        SecretDefinition(
            id = SecretIds.GL_PRISMATIC_MIRACLE,
            title = "Prismatic Midnight Miracle",
            emoji = "✨",
            description = "Reached a 15-pet harmony streak in today's Daily Favorite Room under a dark-lamp Full Moon!",
            rarity = SecretRarity.MYTHICAL,
            categories = setOf(SecretCategory.PETTING, SecretCategory.EVENT, SecretCategory.EASTER_EGG),
            area = SecretArea.GLOBAL,
            rewardAffection = 95,
            rewardCoins = 75,
            bonusRewardLabel = "🌈 Prismatic Rainbow Aura"
        ),
        SecretDefinition(
            id = SecretIds.GL_MIDNIGHT_SNACK,
            title = "Midnight Snack",
            emoji = "🥛",
            description = "Tiptoed up with the lamp off beneath a starry night sky for a quiet midnight snack of warm milk or fish!",
            rarity = SecretRarity.RARE,
            categories = setOf(SecretCategory.FEEDING, SecretCategory.EVENT),
            area = SecretArea.GLOBAL,
            rewardAffection = 24,
            rewardCoins = 16
        ),
        SecretDefinition(
            id = SecretIds.GL_AMBER_SANCTUARY,
            title = "Amber Sanctuary",
            emoji = "🌇",
            description = "Shared a gentle 3-pet purr streak in today's Daily Favorite Room bathed in warm Yanaka Golden Hour light.",
            rarity = SecretRarity.RARE,
            categories = setOf(SecretCategory.PETTING, SecretCategory.ROOM, SecretCategory.SEASONAL),
            area = SecretArea.GLOBAL,
            rewardAffection = 24,
            rewardCoins = 16
        ),
        SecretDefinition(
            id = SecretIds.GL_RAINDROP_KITTY_LOAF,
            title = "Raindrop Kitty Loaf",
            emoji = "🍞",
            description = "Tucked all four paws into a toasty, contented kitty loaf inside today's Daily Favorite Room while soft Yanaka rain pattered outside.",
            rarity = SecretRarity.UNCOMMON,
            categories = setOf(SecretCategory.BEHAVIOUR, SecretCategory.ROOM, SecretCategory.SEASONAL),
            area = SecretArea.GLOBAL,
            rewardAffection = 20,
            rewardCoins = 14
        ),
        SecretDefinition(
            id = SecretIds.GL_WHISKER_SUNWASH,
            title = "Whisker Sunwash",
            emoji = "🧼",
            description = "Tidied her ears and whiskers with gentle paw-licks inside today's Daily Favorite Room beneath a sunlit daytime Yanaka breeze!",
            rarity = SecretRarity.UNCOMMON,
            categories = setOf(SecretCategory.BEHAVIOUR, SecretCategory.ROOM, SecretCategory.SEASONAL),
            area = SecretArea.GLOBAL,
            rewardAffection = 20,
            rewardCoins = 14
        ),
        SecretDefinition(
            id = SecretIds.GL_TWILIGHT_SIDE_FLOP,
            title = "Twilight Side-Flop",
            emoji = "💤",
            description = "Melted into a dramatic comedic flop onto her side inside today's Daily Favorite Room while Yanaka's Golden Hour dusk glowed outside!",
            rarity = SecretRarity.UNCOMMON,
            categories = setOf(SecretCategory.BEHAVIOUR, SecretCategory.ROOM, SecretCategory.SEASONAL),
            area = SecretArea.GLOBAL,
            rewardAffection = 20,
            rewardCoins = 14
        ),
        SecretDefinition(
            id = SecretIds.GL_LANTERN_HEAD_TILT,
            title = "Lantern Head-Tilt",
            emoji = "🏮",
            description = "Tilted her head with perked ears and shimmering eyes beside a glowing warm lamp beneath a starry Japanese night sky!",
            rarity = SecretRarity.UNCOMMON,
            categories = setOf(SecretCategory.BEHAVIOUR, SecretCategory.EVENT),
            area = SecretArea.GLOBAL,
            rewardAffection = 20,
            rewardCoins = 14
        ),
        SecretDefinition(
            id = SecretIds.GL_SUNRISE_YOGA_STRETCH,
            title = "Morning Yoga Stretch",
            emoji = "🌟",
            description = "Paused inside today's Daily Favorite Room for a big, graceful full-body yoga stretch in the fresh daytime Yanaka sunbeams!",
            rarity = SecretRarity.UNCOMMON,
            categories = setOf(SecretCategory.BEHAVIOUR, SecretCategory.ROOM, SecretCategory.SEASONAL),
            area = SecretArea.GLOBAL,
            rewardAffection = 20,
            rewardCoins = 14
        ),
        SecretDefinition(
            id = SecretIds.GL_STARLIT_GUIDE_KITTY,
            title = "Starlit Guide Kitty",
            emoji = "💛",
            description = "Chirped softly and trotted ahead to guide you through today's Daily Favorite Room by warm lamplight beneath a starry Yanaka night sky!",
            rarity = SecretRarity.RARE,
            categories = setOf(SecretCategory.BEHAVIOUR, SecretCategory.EXPLORATION, SecretCategory.ROOM),
            area = SecretArea.GLOBAL,
            rewardAffection = 24,
            rewardCoins = 16
        )
    )

    private val builtInByIdMap: Map<String, SecretDefinition> = builtInSecrets.associateBy { it.id }

    var catalogVersion by mutableIntStateOf(0)
        private set

    @Volatile
    private var liveEntries: List<LiveSecretEntry> = emptyList()

    @Volatile
    private var mergedSecrets: List<SecretDefinition> = builtInSecrets

    @Volatile
    private var mergedByIdMap: Map<String, SecretDefinition> = builtInByIdMap

    val allSecrets: List<SecretDefinition>
        get() = mergedSecrets

    fun byId(id: String): SecretDefinition? = mergedByIdMap[id]

    fun liveSecretEntries(): List<LiveSecretEntry> = liveEntries

    @Synchronized
    fun registerLiveSecrets(entries: List<LiveSecretEntry>) {
        val seenIds = HashSet<String>(builtInByIdMap.keys)
        val uniqueEntries = ArrayList<LiveSecretEntry>()
        for (entry in entries) {
            if (seenIds.add(entry.definition.id)) {
                uniqueEntries.add(entry)
            }
        }
        liveEntries = uniqueEntries
        val merged = builtInSecrets + uniqueEntries.map { it.definition }
        mergedSecrets = merged
        mergedByIdMap = merged.associateBy { it.id }
        catalogVersion++
    }

    @Synchronized
    fun clearLiveSecrets() {
        liveEntries = emptyList()
        mergedSecrets = builtInSecrets
        mergedByIdMap = builtInByIdMap
        catalogVersion++
    }

    fun canUnlock(secret: SecretDefinition, discoveredIds: Set<String>): Boolean {
        if (secret.id in discoveredIds) return false
        return secret.prerequisiteSecretIds.all { it in discoveredIds }
    }

    /**
     * Computes strictly spoiler-free progress summary:
     * NEVER exposes how many undiscovered secrets belong to any rarity tier or category!
     */
    fun progressSummary(discoveredIds: Set<String>): SecretProgressSummary {
        val validDiscovered = allSecrets.filter { it.id in discoveredIds }
        val total = allSecrets.size
        val found = validDiscovered.size
        val remaining = (total - found).coerceAtLeast(0)
        val pct = if (total == 0) 0 else ((found * 100f) / total).toInt().coerceIn(0, 100)
        val byRarity = SecretRarity.entries.associateWith { tier ->
            validDiscovered.count { it.rarity == tier }
        }
        val byCategory = SecretCategory.entries.associateWith { cat ->
            validDiscovered.count { cat in it.categories }
        }
        return SecretProgressSummary(
            foundCount = found,
            totalCount = total,
            remainingCount = remaining,
            completionPercent = pct,
            discoveredByRarity = byRarity,
            discoveredByCategory = byCategory
        )
    }

    /**
     * Spoiler-safe Journal filtering:
     * - When [rarityFilter] or [categoryFilter] is set, returns ONLY discovered secrets matching the filter
     *   and `undiscoveredPlaceholderCount = 0` so locked secrets can NEVER leak their rarity or category!
     * - When no rarity/category filter is active, honors [statusFilter] (`ALL`, `DISCOVERED`, `UNDISCOVERED`)
     *   with identical neutral placeholders for undiscovered secrets.
     */
    data class FilteredSecretsView(
        val discoveredSecrets: List<SecretDefinition>,
        val undiscoveredPlaceholderCount: Int,
        val hiddenDueToSpoilerSafeFilter: Boolean
    )

    fun filterForJournal(
        discoveredIds: Set<String>,
        records: Map<String, SecretDiscoveryRecord>,
        statusFilter: SecretStatusFilter,
        rarityFilter: SecretRarity?,
        categoryFilter: SecretCategory?
    ): FilteredSecretsView {
        val discoveredOrdered = allSecrets
            .filter { it.id in discoveredIds }
            .sortedWith(
                compareByDescending<SecretDefinition> { it.rarity.ordinal }
                    .thenByDescending { records[it.id]?.discoveredAtMillis ?: 0L }
                    .thenBy { it.title }
            )
        val totalUndiscovered = (allSecrets.size - discoveredOrdered.size).coerceAtLeast(0)
        val hasAttributeFilter = rarityFilter != null || categoryFilter != null

        if (statusFilter == SecretStatusFilter.UNDISCOVERED) {
            return if (hasAttributeFilter) {
                // Never reveal which locked secrets match a rarity or category!
                FilteredSecretsView(
                    discoveredSecrets = emptyList(),
                    undiscoveredPlaceholderCount = 0,
                    hiddenDueToSpoilerSafeFilter = totalUndiscovered > 0
                )
            } else {
                FilteredSecretsView(
                    discoveredSecrets = emptyList(),
                    undiscoveredPlaceholderCount = totalUndiscovered,
                    hiddenDueToSpoilerSafeFilter = false
                )
            }
        }

        val matchingDiscovered = discoveredOrdered.filter { secret ->
            (rarityFilter == null || secret.rarity == rarityFilter) &&
                (categoryFilter == null || categoryFilter in secret.categories)
        }

        val showUndiscoveredCount = when {
            statusFilter == SecretStatusFilter.DISCOVERED -> 0
            hasAttributeFilter -> 0
            else -> totalUndiscovered
        }

        return FilteredSecretsView(
            discoveredSecrets = matchingDiscovered,
            undiscoveredPlaceholderCount = showUndiscoveredCount,
            hiddenDueToSpoilerSafeFilter = hasAttributeFilter && totalUndiscovered > 0
        )
    }

    /**
     * Returns up to [limit] most recently discovered secrets ordered newest-first.
     */
    fun recentlyDiscovered(
        discoveredIds: Set<String>,
        records: Map<String, SecretDiscoveryRecord>,
        limit: Int = 5
    ): List<Pair<SecretDefinition, SecretDiscoveryRecord?>> {
        return allSecrets
            .filter { it.id in discoveredIds }
            .sortedByDescending { records[it.id]?.discoveredAtMillis ?: 0L }
            .take(limit)
            .map { it to records[it.id] }
    }

    /**
     * Built-in scalability, integrity, and rarity-balancing validation suite.
     * Returns an empty list when the catalog passes every rule.
     */
    fun validateCatalog(): List<String> {
        val errors = mutableListOf<String>()
        val ids = mutableSetOf<String>()
        val titles = mutableSetOf<String>()

        if (allSecrets.size < 112) {
            errors += "Catalog should have at least 112 secrets (found ${allSecrets.size})."
        }

        allSecrets.forEach { s ->
            if (!ids.add(s.id)) errors += "Duplicate secret id: ${s.id}"
            if (!titles.add(s.title.lowercase(Locale.US))) errors += "Duplicate secret title: ${s.title}"
            if (s.title.isBlank()) errors += "Blank title on ${s.id}"
            if (s.emoji.isBlank()) errors += "Blank emoji on ${s.id}"
            if (s.description.isBlank()) errors += "Blank description on ${s.id}"
            if (s.categories.isEmpty()) errors += "Empty categories on ${s.id}"
            if (s.rewardAffection <= 0 || s.rewardCoins <= 0) errors += "Non-positive rewards on ${s.id}"
        }

        // Validate Chain Secret references & acyclicity
        allSecrets.forEach { s ->
            s.prerequisiteSecretIds.forEach { prereq ->
                if (prereq !in ids) {
                    errors += "Broken chain prerequisite '$prereq' on ${s.id}"
                }
                if (prereq == s.id) {
                    errors += "Self-referential chain prerequisite on ${s.id}"
                }
            }
        }
        val visiting = mutableSetOf<String>()
        val visited = mutableSetOf<String>()
        fun hasCycle(id: String): Boolean {
            if (id in visited) return false
            if (!visiting.add(id)) return true
            val secret = byId(id) ?: return false
            for (prereq in secret.prerequisiteSecretIds) {
                if (hasCycle(prereq)) return true
            }
            visiting.remove(id)
            visited.add(id)
            return false
        }
        allSecrets.forEach { s ->
            if (hasCycle(s.id)) errors += "Cycle detected in Chain Secret graph involving ${s.id}"
        }

        // Validate every major room area has Legendary and Mythical secrets
        listOf(
            SecretArea.LIVING_ROOM,
            SecretArea.BEDROOM,
            SecretArea.GARDEN_SUNROOM,
            SecretArea.CAT_PALACE,
            SecretArea.OUTDOOR_CATIO
        ).forEach { area ->
            val inArea = allSecrets.filter { it.area == area }
            if (inArea.none { it.rarity == SecretRarity.LEGENDARY }) {
                errors += "Area ${area.title} is missing a Legendary secret"
            }
            if (inArea.none { it.rarity == SecretRarity.MYTHICAL }) {
                errors += "Area ${area.title} is missing a Mythical secret"
            }
        }

        // Validate all 11 categories are represented
        SecretCategory.entries.forEach { cat ->
            if (allSecrets.none { cat in it.categories }) {
                errors += "Category ${cat.label} has 0 secrets"
            }
        }

        // Validate rarity balance guidelines
        val total = allSecrets.size.coerceAtLeast(1).toFloat()
        SecretRarity.entries.forEach { tier ->
            val count = allSecrets.count { it.rarity == tier }
            val sharePct = (count / total) * 100f
            if (sharePct < tier.minSharePercent || sharePct > tier.maxSharePercent) {
                errors += "Rarity ${tier.label} share (${"%.1f".format(Locale.US, sharePct)}%) out of balanced range ${tier.minSharePercent}%..${tier.maxSharePercent}%"
            }
        }

        return errors
    }
}

/**
 * Persistent & session progress counters powering Furrballs' 117 legitimate secret triggers.
 */
data class SecretTrackerState(
    val livingRoomSofaNapSec: Int = 0,
    val livingRoomWindowWatchSec: Int = 0,
    val tvVisitCount: Int = 0,
    val livingRoomCushionPounces: Int = 0,
    val livingRoomDecorTaps: Int = 0,
    val livingRoomLampToggles: Int = 0,
    val livingRoomToysPlayed: Set<String> = emptySet(),
    val livingRoomLoungerActions: Set<String> = emptySet(),
    val livingRoomSpeedrunEvents: List<Pair<String, Long>> = emptyList(),
    val livingRoomPhantomActions: Set<String> = emptySet(),
    val livingRoomHiddenSpots: Set<Int> = emptySet(),
    val bedroomLampToggles: Int = 0,
    val bedroomNapCount: Int = 0,
    val bedroomHiddenSpots: Set<Int> = emptySet(),
    val bedroomCozyActions: Set<String> = emptySet(),
    val bedroomAcrobatActions: Set<String> = emptySet(),
    val bedroomWasNight: Boolean = false,
    val sunroomHiddenSpots: Set<Int> = emptySet(),
    val sunroomGreenActions: Set<String> = emptySet(),
    val sunroomRainActions: Set<String> = emptySet(),
    val sunroomJungleActions: Set<String> = emptySet(),
    val sunroomWeathersSeen: Set<String> = emptySet(),
    val sunroomWatchedRain: Boolean = false,
    val sunroomKeeperFed: Boolean = false,
    val sunroomKeeperLamp: Boolean = false,
    val palaceHiddenSpots: Set<Int> = emptySet(),
    val palaceClimbs: Int = 0,
    val palaceLampToggles: Int = 0,
    val palaceParadeActions: Set<String> = emptySet(),
    val palaceAncientActions: Set<String> = emptySet(),
    val palaceThroneTaps: Int = 0,
    val palaceStretched: Boolean = false,
    val catioHiddenSpots: Set<Int> = emptySet(),
    val catioAcrobatActions: Set<String> = emptySet(),
    val catioBirdwatcherActions: Set<String> = emptySet(),
    val catioBirdwatcherPetStreakReached: Boolean = false,
    val fedFoods: Set<String> = emptySet(),
    val lastActionByRoom: Map<HouseRoom, PetAction> = emptyMap(),
    val lastHideRoom: HouseRoom? = null
) {
    fun encodeToPrefsMap(): Map<String, String> = mapOf(
        "lr_nap" to livingRoomSofaNapSec.toString(),
        "lr_win" to livingRoomWindowWatchSec.toString(),
        "tv_cnt" to tvVisitCount.toString(),
        "lr_pnc" to livingRoomCushionPounces.toString(),
        "lr_dec" to livingRoomDecorTaps.toString(),
        "lr_lmp" to livingRoomLampToggles.toString(),
        "lr_toy" to livingRoomToysPlayed.joinToString(","),
        "lr_lng" to livingRoomLoungerActions.joinToString(","),
        "lr_phn" to livingRoomPhantomActions.joinToString(","),
        "lr_hid" to livingRoomHiddenSpots.joinToString(","),
        "br_lmp" to bedroomLampToggles.toString(),
        "br_nap" to bedroomNapCount.toString(),
        "br_hid" to bedroomHiddenSpots.joinToString(","),
        "br_czy" to bedroomCozyActions.joinToString(","),
        "br_acr" to bedroomAcrobatActions.joinToString(","),
        "gs_hid" to sunroomHiddenSpots.joinToString(","),
        "gs_grn" to sunroomGreenActions.joinToString(","),
        "gs_rn" to sunroomRainActions.joinToString(","),
        "gs_jng" to sunroomJungleActions.joinToString(","),
        "gs_wth" to sunroomWeathersSeen.joinToString(","),
        "cp_hid" to palaceHiddenSpots.joinToString(","),
        "cp_clm" to palaceClimbs.toString(),
        "cp_lmp" to palaceLampToggles.toString(),
        "cp_prd" to palaceParadeActions.joinToString(","),
        "cp_anc" to palaceAncientActions.joinToString(","),
        "cp_thr" to palaceThroneTaps.toString(),
        "oc_hid" to catioHiddenSpots.joinToString(","),
        "oc_acr" to catioAcrobatActions.joinToString(","),
        "oc_brd" to catioBirdwatcherActions.joinToString(","),
        "fed" to fedFoods.joinToString(",")
    )

    companion object {
        private fun parseStrSet(v: String?): Set<String> =
            v?.split(",")?.map { it.trim() }?.filter { it.isNotEmpty() }?.toSet() ?: emptySet()

        private fun parseIntSet(v: String?): Set<Int> =
            v?.split(",")?.mapNotNull { it.trim().toIntOrNull() }?.toSet() ?: emptySet()

        fun decodeFromPrefsMap(map: Map<String, String>): SecretTrackerState = SecretTrackerState(
            livingRoomSofaNapSec = map["lr_nap"]?.toIntOrNull() ?: 0,
            livingRoomWindowWatchSec = map["lr_win"]?.toIntOrNull() ?: 0,
            tvVisitCount = map["tv_cnt"]?.toIntOrNull() ?: 0,
            livingRoomCushionPounces = map["lr_pnc"]?.toIntOrNull() ?: 0,
            livingRoomDecorTaps = map["lr_dec"]?.toIntOrNull() ?: 0,
            livingRoomLampToggles = map["lr_lmp"]?.toIntOrNull() ?: 0,
            livingRoomToysPlayed = parseStrSet(map["lr_toy"]),
            livingRoomLoungerActions = parseStrSet(map["lr_lng"]),
            livingRoomPhantomActions = parseStrSet(map["lr_phn"]),
            livingRoomHiddenSpots = parseIntSet(map["lr_hid"]),
            bedroomLampToggles = map["br_lmp"]?.toIntOrNull() ?: 0,
            bedroomNapCount = map["br_nap"]?.toIntOrNull() ?: 0,
            bedroomHiddenSpots = parseIntSet(map["br_hid"]),
            bedroomCozyActions = parseStrSet(map["br_czy"]),
            bedroomAcrobatActions = parseStrSet(map["br_acr"]),
            sunroomHiddenSpots = parseIntSet(map["gs_hid"]),
            sunroomGreenActions = parseStrSet(map["gs_grn"]),
            sunroomRainActions = parseStrSet(map["gs_rn"]),
            sunroomJungleActions = parseStrSet(map["gs_jng"]),
            sunroomWeathersSeen = parseStrSet(map["gs_wth"]),
            palaceHiddenSpots = parseIntSet(map["cp_hid"]),
            palaceClimbs = map["cp_clm"]?.toIntOrNull() ?: 0,
            palaceLampToggles = map["cp_lmp"]?.toIntOrNull() ?: 0,
            palaceParadeActions = parseStrSet(map["cp_prd"]),
            palaceAncientActions = parseStrSet(map["cp_anc"]),
            palaceThroneTaps = map["cp_thr"]?.toIntOrNull() ?: 0,
            catioHiddenSpots = parseIntSet(map["oc_hid"]),
            catioAcrobatActions = parseStrSet(map["oc_acr"]),
            catioBirdwatcherActions = parseStrSet(map["oc_brd"]),
            fedFoods = parseStrSet(map["fed"])
        )
    }
}

/**
 * Snapshot of current world/cat state supplied to [SecretEngine.evaluate].
 */
data class SecretContext(
    val room: HouseRoom,
    val weather: WorldWeather,
    val isLampOn: Boolean,
    val isWindowNight: Boolean,
    val equippedAccessory: CatAccessory,
    val isDailyFavoriteRoom: Boolean,
    val petStreak: Int,
    val livingRoomTailPetCount: Int,
    val affectionXp: Int,
    val visitedRooms: Set<String>,
    val collectedStickersCount: Int,
    val favoriteToy: PetAction?,
    val nowMillis: Long = System.currentTimeMillis()
) {
    val isNightSky: Boolean
        get() = isWindowNight || weather == WorldWeather.FULL_MOON
}

/**
 * Discrete legitimate gameplay events evaluated by [SecretEngine].
 */
sealed interface SecretEvent {
    data class ActionTriggered(val action: PetAction) : SecretEvent
    data class ActionCompleted(val action: PetAction) : SecretEvent
    data class Petted(val isTailPet: Boolean, val isSleeping: Boolean) : SecretEvent
    data class HidingSpotEntered(val spotIndex: Int, val isHideAndSeek: Boolean) : SecretEvent
    data class HideAndSeekFound(val spotIndex: Int) : SecretEvent
    data class LampToggled(val newLampOn: Boolean) : SecretEvent
    data class WindowToggled(val newWindowNight: Boolean) : SecretEvent
    data object DecorTapped : SecretEvent
    data class RareEventCaught(val event: RareWorldEvent) : SecretEvent
    data class RoomTickSecond(val isNapping: Boolean, val isWatchingWindow: Boolean = false) : SecretEvent
    data object CatTvVisited : SecretEvent
    data class NicknameSaved(val nickname: String) : SecretEvent
    data object RoomsVisitedUpdated : SecretEvent
    data object ProgressMilestoneCheck : SecretEvent
}

/**
 * Pure, deterministic Secrets evaluation engine powering all 117 secrets & Chain Secrets.
 */
object SecretEngine {

    fun evaluate(
        currentState: SecretTrackerState,
        event: SecretEvent,
        ctx: SecretContext,
        alreadyDiscoveredIds: Set<String>
    ): Pair<SecretTrackerState, List<SecretDefinition>> {
        var st = currentState
        val unlocked = mutableListOf<SecretDefinition>()
        val activeDiscovered = alreadyDiscoveredIds.toMutableSet()

        fun tryUnlock(secretId: String) {
            val def = SecretCatalog.byId(secretId) ?: return
            if (SecretCatalog.canUnlock(def, activeDiscovered)) {
                activeDiscovered.add(def.id)
                unlocked.add(def)
            }
        }

        // Track Sunroom weathers naturally whenever in Sunroom
        if (ctx.room == HouseRoom.GARDEN_SUNROOM) {
            st = st.copy(sunroomWeathersSeen = st.sunroomWeathersSeen + ctx.weather.name)
        }

        when (event) {
            is SecretEvent.RoomTickSecond -> {
                if (ctx.room == HouseRoom.LIVING_ROOM) {
                    if (event.isNapping && SecretIds.LR_COUCH_POTATO !in activeDiscovered && st.livingRoomSofaNapSec < 60) {
                        val nextNap = (st.livingRoomSofaNapSec + 1).coerceAtMost(60)
                        st = st.copy(livingRoomSofaNapSec = nextNap)
                        if (nextNap >= 60) tryUnlock(SecretIds.LR_COUCH_POTATO)
                    }
                    if ((event.isWatchingWindow || !event.isNapping) &&
                        SecretIds.LR_WINDOW_WATCHER !in activeDiscovered &&
                        st.livingRoomWindowWatchSec < 30
                    ) {
                        val nextWin = (st.livingRoomWindowWatchSec + 1).coerceAtMost(30)
                        st = st.copy(livingRoomWindowWatchSec = nextWin)
                        if (nextWin >= 30) tryUnlock(SecretIds.LR_WINDOW_WATCHER)
                    }
                }
            }

            is SecretEvent.CatTvVisited -> {
                val nextCount = st.tvVisitCount + 1
                st = st.copy(tvVisitCount = nextCount)
                if (nextCount >= 5) tryUnlock(SecretIds.LR_CHANNEL_HOPPER)
                if (ctx.room == HouseRoom.LIVING_ROOM && ctx.isNightSky && !ctx.isLampOn) {
                    tryUnlock(SecretIds.LR_MIDNIGHT_MOVIE_CAT)
                }
            }

            is SecretEvent.LampToggled -> {
                when (ctx.room) {
                    HouseRoom.LIVING_ROOM -> {
                        val cnt = st.livingRoomLampToggles + 1
                        st = st.copy(livingRoomLampToggles = cnt)
                        if (cnt >= 5) tryUnlock(SecretIds.LR_LAMP_GUARDIAN)
                        if (!event.newLampOn && ctx.isNightSky) tryUnlock(SecretIds.LR_MIDNIGHT_MOVIE_CAT)
                    }
                    HouseRoom.SUNNY_BEDROOM -> {
                        val cnt = st.bedroomLampToggles + 1
                        st = st.copy(bedroomLampToggles = cnt)
                        if (cnt >= 4) tryUnlock(SecretIds.BR_NIGHTSTAND_INVESTIGATOR)
                    }
                    HouseRoom.GARDEN_SUNROOM -> {
                        if (ctx.weather == WorldWeather.GOLDEN_HOUR) {
                            st = st.copy(sunroomKeeperLamp = true)
                            if (st.sunroomKeeperFed) tryUnlock(SecretIds.GS_KEEPER_OF_SUNROOM)
                        }
                    }
                    HouseRoom.ROYAL_CASTLE -> {
                        val cnt = st.palaceLampToggles + 1
                        st = st.copy(palaceLampToggles = cnt)
                        if (cnt >= 4) tryUnlock(SecretIds.CP_BANNER_WATCHER)
                    }
                    HouseRoom.OUTDOOR_CATIO -> {
                        if (ctx.isNightSky) tryUnlock(SecretIds.OC_LANTERN_FIREFLIES)
                    }
                }
            }

            is SecretEvent.WindowToggled -> {
                if (ctx.room == HouseRoom.SUNNY_BEDROOM) {
                    if (event.newWindowNight) {
                        st = st.copy(bedroomWasNight = true)
                    }
                }
                if (ctx.room == HouseRoom.LIVING_ROOM && event.newWindowNight && !ctx.isLampOn) {
                    tryUnlock(SecretIds.LR_MIDNIGHT_MOVIE_CAT)
                }
            }

            is SecretEvent.DecorTapped -> {
                when (ctx.room) {
                    HouseRoom.LIVING_ROOM -> {
                        val taps = st.livingRoomDecorTaps + 1
                        val tvCnt = st.tvVisitCount + 1
                        st = st.copy(livingRoomDecorTaps = taps, tvVisitCount = tvCnt)
                        if (taps >= 3) tryUnlock(SecretIds.LR_REMOTE_INSPECTOR)
                        if (tvCnt >= 5) tryUnlock(SecretIds.LR_CHANNEL_HOPPER)
                        if (ctx.isNightSky && !ctx.isLampOn) {
                            tryUnlock(SecretIds.LR_HIDDEN_COMPARTMENT)
                        }
                    }
                    HouseRoom.SUNNY_BEDROOM -> {
                        tryUnlock(SecretIds.BR_CURTAIN_PEEK)
                    }
                    HouseRoom.GARDEN_SUNROOM -> {
                        tryUnlock(SecretIds.GS_PLANT_INSPECTOR)
                        if (ctx.equippedAccessory == CatAccessory.SAKURA_RIBBON &&
                            (ctx.weather == WorldWeather.SUNNY_BREEZE || ctx.weather == WorldWeather.GOLDEN_HOUR)
                        ) {
                            tryUnlock(SecretIds.GS_BLOOM_WATCHER)
                        }
                        if (ctx.weather == WorldWeather.GENTLE_RAIN && st.sunroomWatchedRain) {
                            tryUnlock(SecretIds.GS_SECRET_SPROUT)
                        }
                        if (ctx.weather == WorldWeather.FULL_MOON && ctx.isLampOn) {
                            tryUnlock(SecretIds.GS_RARE_ORCHID_OBSERVER)
                        }
                    }
                    HouseRoom.ROYAL_CASTLE -> {
                        val throneTaps = st.palaceThroneTaps + 1
                        st = st.copy(palaceThroneTaps = throneTaps)
                        tryUnlock(SecretIds.CP_THRONE_TESTER)
                        if (throneTaps >= 2 || st.palaceStretched) {
                            tryUnlock(SecretIds.CP_CROWN_OF_CUTIE_KAT)
                        }
                    }
                    HouseRoom.OUTDOOR_CATIO -> {
                        tryUnlock(SecretIds.OC_SHELTER_PEEK)
                    }
                }
            }

            is SecretEvent.HidingSpotEntered -> {
                val spot = event.spotIndex
                st = st.copy(lastHideRoom = ctx.room)
                when (ctx.room) {
                    HouseRoom.LIVING_ROOM -> {
                        val spots = st.livingRoomHiddenSpots + spot
                        val phantom = st.livingRoomPhantomActions + "HIDE"
                        st = st.copy(livingRoomHiddenSpots = spots, livingRoomPhantomActions = phantom)
                        if (spot == 0) tryUnlock(SecretIds.LR_BEHIND_SOFA)
                        if (spot == 1) tryUnlock(SecretIds.LR_SNEAKY_SIDEBOARD)
                        if (phantom.containsAll(setOf("SCRATCH", "CUP", "HIDE"))) {
                            tryUnlock(SecretIds.LR_PHANTOM_PAWPRINTS)
                        }
                        // Mythical Chain Secret: Ghost of the Sofa — after hiding in EVERY Living Room hiding spot!
                        if (spots.containsAll(setOf(0, 1)) && spot == 0 &&
                            SecretIds.LR_BEHIND_SOFA in activeDiscovered &&
                            SecretIds.LR_SNEAKY_SIDEBOARD in activeDiscovered &&
                            ctx.isNightSky
                        ) {
                            tryUnlock(SecretIds.LR_GHOST_OF_SOFA)
                        }
                    }
                    HouseRoom.SUNNY_BEDROOM -> {
                        val spots = st.bedroomHiddenSpots + spot
                        st = st.copy(bedroomHiddenSpots = spots)
                        if (spot == 0) tryUnlock(SecretIds.BR_UNDER_THE_BED)
                        if (spot == 1) tryUnlock(SecretIds.BR_WARDROBE_WANDERER)
                    }
                    HouseRoom.GARDEN_SUNROOM -> {
                        val spots = st.sunroomHiddenSpots + spot
                        val jungle = st.sunroomJungleActions + "HIDE"
                        st = st.copy(sunroomHiddenSpots = spots, sunroomJungleActions = jungle)
                        if (spot == 0) tryUnlock(SecretIds.GS_POT_PEEK)
                        if (spot == 1) tryUnlock(SecretIds.GS_FERN_FRIEND)
                        if (spots.containsAll(setOf(0, 1))) tryUnlock(SecretIds.GS_GARDEN_EXPLORER)
                        if (ctx.equippedAccessory == CatAccessory.SAKURA_RIBBON) {
                            tryUnlock(SecretIds.GS_HIDDEN_BLOOM)
                        }
                        if (jungle.containsAll(setOf("CLIMB", "POUNCE", "HIDE"))) {
                            tryUnlock(SecretIds.GS_JUNGLE_EXPLORER)
                        }
                    }
                    HouseRoom.ROYAL_CASTLE -> {
                        val spots = st.palaceHiddenSpots + spot
                        st = st.copy(palaceHiddenSpots = spots)
                        if (spot == 1) tryUnlock(SecretIds.CP_SECRET_TUNNEL_ROUTE)
                        if (spot == 2) tryUnlock(SecretIds.CP_HIDDEN_ALCOVE)
                        if (spots.containsAll(setOf(0, 1, 2))) tryUnlock(SecretIds.CP_ROYAL_EXPLORER)
                    }
                    HouseRoom.OUTDOOR_CATIO -> {
                        val spots = st.catioHiddenSpots + spot
                        st = st.copy(catioHiddenSpots = spots)
                        if (spot == 0) tryUnlock(SecretIds.OC_SHELTER_PEEK)
                        if (spot == 1) tryUnlock(SecretIds.OC_PLANTER_PROWLER)
                        if (spots.containsAll(setOf(0, 1))) tryUnlock(SecretIds.OC_CATIO_HIDE_MASTER)
                    }
                }
            }

            is SecretEvent.HideAndSeekFound -> {
                tryUnlock(SecretIds.GL_HIDE_SEEK_PRO)
                when (ctx.room) {
                    HouseRoom.SUNNY_BEDROOM -> {
                        if (event.spotIndex == 1 && ctx.equippedAccessory != CatAccessory.NONE) {
                            tryUnlock(SecretIds.BR_CLOSET_CONQUEROR)
                        }
                    }
                    HouseRoom.ROYAL_CASTLE -> {
                        tryUnlock(SecretIds.CP_CASTLE_CHAMPION)
                        if (ctx.equippedAccessory == CatAccessory.KING_CROWN &&
                            (ctx.weather == WorldWeather.FULL_MOON || ctx.weather == WorldWeather.GOLDEN_HOUR)
                        ) {
                            tryUnlock(SecretIds.CP_TRUE_RULER)
                        }
                    }
                    HouseRoom.OUTDOOR_CATIO -> {
                        if (ctx.isNightSky) {
                            tryUnlock(SecretIds.OC_PHANTOM_ROOFTOP_SEEKER)
                        }
                    }
                    else -> Unit
                }
            }

            is SecretEvent.Petted -> {
                // Global / Cross-room Mythical & Epic petting triggers
                if (ctx.petStreak >= 15 && ctx.isDailyFavoriteRoom &&
                    ctx.weather == WorldWeather.FULL_MOON && !ctx.isLampOn
                ) {
                    tryUnlock(SecretIds.GL_PRISMATIC_MIRACLE)
                }
                if (ctx.petStreak >= 3 && ctx.isDailyFavoriteRoom &&
                    ctx.weather == WorldWeather.GOLDEN_HOUR
                ) {
                    tryUnlock(SecretIds.GL_AMBER_SANCTUARY)
                }
                if (ctx.room == HouseRoom.LIVING_ROOM && event.isTailPet && ctx.livingRoomTailPetCount >= 10) {
                    tryUnlock(SecretIds.GL_TAIL_MOONWALK)
                }
                if (!ctx.isLampOn && ctx.isNightSky) {
                    tryUnlock(SecretIds.BR_NIGHT_OWL)
                }

                when (ctx.room) {
                    HouseRoom.LIVING_ROOM -> {
                        if (ctx.isLampOn && ctx.weather == WorldWeather.GENTLE_RAIN && ctx.petStreak >= 3) {
                            tryUnlock(SecretIds.LR_RAINY_LAMP_CUDDLE)
                        }
                    }
                    HouseRoom.SUNNY_BEDROOM -> {
                        if (ctx.isNightSky) tryUnlock(SecretIds.BR_MOONLIGHT_CAT)
                        if (event.isSleeping) tryUnlock(SecretIds.BR_DREAM_CHASER)
                        if (!ctx.isLampOn && ctx.weather == WorldWeather.FULL_MOON && ctx.petStreak >= 10) {
                            tryUnlock(SecretIds.BR_GUARDIAN_OF_DREAMS)
                        }
                    }
                    HouseRoom.GARDEN_SUNROOM -> {
                        if (ctx.weather == WorldWeather.SUNNY_BREEZE || ctx.weather == WorldWeather.GOLDEN_HOUR) {
                            tryUnlock(SecretIds.GS_BUTTERFLY_WATCHER)
                        }
                        if (ctx.weather == WorldWeather.SUNNY_BREEZE && ctx.petStreak >= 5) {
                            tryUnlock(SecretIds.GS_BUTTERFLY_WHISPERER)
                        }
                        if (ctx.weather == WorldWeather.GENTLE_RAIN) {
                            tryUnlock(SecretIds.GS_WATER_DROP_HUNTER)
                        }
                        if (!ctx.isLampOn && ctx.weather == WorldWeather.FULL_MOON && ctx.petStreak >= 3) {
                            tryUnlock(SecretIds.GS_MOONBEAM_CONSERVATORY)
                        }
                    }
                    HouseRoom.ROYAL_CASTLE -> {
                        if (ctx.petStreak >= 5) {
                            tryUnlock(SecretIds.CP_HEIR_TO_THRONE)
                        }
                        if (ctx.isLampOn && ctx.weather == WorldWeather.FULL_MOON && ctx.petStreak >= 3) {
                            tryUnlock(SecretIds.CP_MOONLIT_CHANDELIER)
                        }
                    }
                    HouseRoom.OUTDOOR_CATIO -> {
                        if (ctx.weather == WorldWeather.GOLDEN_HOUR) {
                            tryUnlock(SecretIds.OC_GOLDEN_ROOFTOP_SUNSET)
                        }
                        if (ctx.equippedAccessory == CatAccessory.STARLIGHT_SCARF &&
                            ctx.isNightSky &&
                            ctx.petStreak >= 3
                        ) {
                            tryUnlock(SecretIds.OC_STARDUST_LOOKOUT)
                        }
                        if (ctx.petStreak >= 5 &&
                            (ctx.weather == WorldWeather.SUNNY_BREEZE || ctx.weather == WorldWeather.GOLDEN_HOUR)
                        ) {
                            st = st.copy(catioBirdwatcherPetStreakReached = true)
                            if (st.catioBirdwatcherActions.containsAll(setOf("POUNCE", "MEOW"))) {
                                tryUnlock(SecretIds.OC_BIRDWATCHERS_PARADISE)
                            }
                        }
                    }
                }
            }

            is SecretEvent.ActionTriggered -> {
                val action = event.action
                val prevRoomAction = st.lastActionByRoom[ctx.room]

                // Global actions
                if (action == PetAction.MEOW) tryUnlock(SecretIds.GL_HELLO_MEOW)
                if (action == PetAction.LAP_NAP) tryUnlock(SecretIds.GL_LAP_NAPPER)
                if (action == PetAction.BRING_GIFT) tryUnlock(SecretIds.GL_HEARTFELT_GIFT)
                if (ctx.favoriteToy != null && action == ctx.favoriteToy) {
                    tryUnlock(SecretIds.GL_CHERISHED_FAVORITE)
                }
                if (action == PetAction.FEED_MILK || action == PetAction.FEED_FISH) {
                    val fed = st.fedFoods + action.name
                    st = st.copy(fedFoods = fed)
                    if (fed.containsAll(setOf(PetAction.FEED_MILK.name, PetAction.FEED_FISH.name))) {
                        tryUnlock(SecretIds.GL_GOURMET_KITTY)
                    }
                    if (!ctx.isLampOn && ctx.isNightSky) {
                        tryUnlock(SecretIds.GL_MIDNIGHT_SNACK)
                    }
                }
                if (action == PetAction.RAINBOW_ZOOMIES && ctx.weather == WorldWeather.FULL_MOON) {
                    tryUnlock(SecretIds.GL_MOONLIGHT_ZOOMIES)
                }
                if (action == PetAction.CAT_LOAF && ctx.weather == WorldWeather.GENTLE_RAIN && ctx.isDailyFavoriteRoom) {
                    tryUnlock(SecretIds.GL_RAINDROP_KITTY_LOAF)
                }
                if (action == PetAction.GROOM_PAW &&
                    ctx.weather == WorldWeather.SUNNY_BREEZE &&
                    !ctx.isWindowNight &&
                    ctx.isDailyFavoriteRoom
                ) {
                    tryUnlock(SecretIds.GL_WHISKER_SUNWASH)
                }
                if (action == PetAction.SIDE_FLOP &&
                    ctx.weather == WorldWeather.GOLDEN_HOUR &&
                    ctx.isDailyFavoriteRoom
                ) {
                    tryUnlock(SecretIds.GL_TWILIGHT_SIDE_FLOP)
                }
                if (action == PetAction.CURIOUS_LOOK && ctx.isLampOn && ctx.isNightSky) {
                    tryUnlock(SecretIds.GL_LANTERN_HEAD_TILT)
                }
                if (action == PetAction.SUDDEN_STRETCH &&
                    ctx.weather == WorldWeather.SUNNY_BREEZE &&
                    !ctx.isWindowNight &&
                    ctx.isDailyFavoriteRoom
                ) {
                    tryUnlock(SecretIds.GL_SUNRISE_YOGA_STRETCH)
                }
                if (action == PetAction.LEAD_PLAYER &&
                    ctx.isLampOn &&
                    ctx.isNightSky &&
                    ctx.isDailyFavoriteRoom
                ) {
                    tryUnlock(SecretIds.GL_STARLIT_GUIDE_KITTY)
                }

                // Room-specific triggers
                when (ctx.room) {
                    HouseRoom.LIVING_ROOM -> {
                        // Living Room Speedrun (5 distinct playful actions within 45s)
                        if (action.isTapBehavior) {
                            val recent = (st.livingRoomSpeedrunEvents + (action.name to ctx.nowMillis))
                                .filter { ctx.nowMillis - it.second <= 45_000L }
                            st = st.copy(livingRoomSpeedrunEvents = recent)
                            if (recent.map { it.first }.toSet().size >= 5) {
                                tryUnlock(SecretIds.LR_SPEEDRUN)
                            }
                        }

                        if (action == PetAction.WINDOW_GAZE && SecretIds.LR_WINDOW_WATCHER !in activeDiscovered) {
                            val nextWin = (st.livingRoomWindowWatchSec + 8).coerceAtMost(30)
                            st = st.copy(livingRoomWindowWatchSec = nextWin)
                            if (nextWin >= 30) tryUnlock(SecretIds.LR_WINDOW_WATCHER)
                        }
                        if (action == PetAction.ROLL) tryUnlock(SecretIds.LR_RUG_ROLLER)
                        if (action == PetAction.WAIT_AND_POUNCE || action == PetAction.JUMPING_AROUND) {
                            val pounces = st.livingRoomCushionPounces + 1
                            st = st.copy(livingRoomCushionPounces = pounces)
                            if (pounces >= 3) tryUnlock(SecretIds.LR_CUSHION_POUNCER)
                        }
                        if (action == PetAction.KNOCK_WATER_CUP) {
                            tryUnlock(SecretIds.LR_COFFEE_TABLE_EXPLORER)
                            val ph = st.livingRoomPhantomActions + "CUP"
                            st = st.copy(livingRoomPhantomActions = ph)
                            if (ph.containsAll(setOf("SCRATCH", "CUP", "HIDE"))) tryUnlock(SecretIds.LR_PHANTOM_PAWPRINTS)
                        }
                        if (action == PetAction.SCRATCH_WALL) {
                            val ph = st.livingRoomPhantomActions + "SCRATCH"
                            st = st.copy(livingRoomPhantomActions = ph)
                            if (ph.containsAll(setOf("SCRATCH", "CUP", "HIDE"))) tryUnlock(SecretIds.LR_PHANTOM_PAWPRINTS)
                        }
                        if (action == PetAction.WAIT_AND_POUNCE &&
                            (prevRoomAction == PetAction.GO_HIDE_BURST || st.lastHideRoom == HouseRoom.LIVING_ROOM)
                        ) {
                            tryUnlock(SecretIds.LR_ARMCHAIR_AMBUSH)
                        }
                        if (action == PetAction.CARDBOARD_BOX) {
                            tryUnlock(SecretIds.LR_BLANKET_BURROW)
                        }
                        if (action == PetAction.CHASE_SHADOW || action == PetAction.CHASE_LASER) {
                            tryUnlock(SecretIds.LR_DUST_BUNNY_HUNTER)
                        }
                        if ((action == PetAction.MOONWALK || action == PetAction.ROYAL_STRETCH) &&
                            ctx.isLampOn && (ctx.weather == WorldWeather.GOLDEN_HOUR || ctx.isNightSky)
                        ) {
                            tryUnlock(SecretIds.LR_INVISIBLE_AUDIENCE)
                        }
                        if (action == PetAction.CATCH_BALL || action == PetAction.CARDBOARD_BOX || action == PetAction.FEATHER_WAND) {
                            val toys = st.livingRoomToysPlayed + action.name
                            st = st.copy(livingRoomToysPlayed = toys)
                            if (toys.containsAll(setOf(PetAction.CATCH_BALL.name, PetAction.CARDBOARD_BOX.name, PetAction.FEATHER_WAND.name))) {
                                tryUnlock(SecretIds.LR_FORGOTTEN_TOY)
                            }
                        }
                        if (action == PetAction.PURR || action == PetAction.KNEADING || action == PetAction.BELLY_RUB) {
                            val lounger = st.livingRoomLoungerActions + action.name
                            st = st.copy(livingRoomLoungerActions = lounger)
                            if (lounger.containsAll(setOf(PetAction.PURR.name, PetAction.KNEADING.name, PetAction.BELLY_RUB.name))) {
                                tryUnlock(SecretIds.LR_MASTER_LOUNGER)
                            }
                        }
                        if ((action == PetAction.ULTRA_ZOOMIES || action == PetAction.JUMPING_AROUND) &&
                            prevRoomAction == PetAction.CLIMB_WALL
                        ) {
                            tryUnlock(SecretIds.LR_SOFA_CIRCUIT)
                        }
                        if ((action == PetAction.SLEEP_NAP || action == PetAction.LAP_NAP) &&
                            (ctx.weather == WorldWeather.GOLDEN_HOUR || ctx.weather == WorldWeather.GENTLE_RAIN)
                        ) {
                            tryUnlock(SecretIds.LR_SECRET_NAP_CHAMPION)
                        }
                        if (ctx.equippedAccessory == CatAccessory.KING_CROWN &&
                            (action == PetAction.ROYAL_STRETCH || action == PetAction.FEED_MILK || action == PetAction.FEED_FISH)
                        ) {
                            tryUnlock(SecretIds.LR_KING_OF_LIVING_ROOM)
                        }
                        if (action == PetAction.KNEADING &&
                            ctx.equippedAccessory == CatAccessory.SAKURA_RIBBON &&
                            (ctx.weather == WorldWeather.SUNNY_BREEZE || ctx.weather == WorldWeather.GOLDEN_HOUR)
                        ) {
                            tryUnlock(SecretIds.LR_SAKURA_CUSHION_BISCUITS)
                        }
                    }

                    HouseRoom.SUNNY_BEDROOM -> {
                        if (action == PetAction.KNEADING || action == PetAction.BELLY_RUB) {
                            tryUnlock(SecretIds.BR_PILLOW_TESTER)
                        }
                        if (action == PetAction.ROLL || action == PetAction.SLEEP_NAP) {
                            tryUnlock(SecretIds.BR_BLANKET_NEST)
                        }
                        if (action == PetAction.PURR || action == PetAction.RUB_WHISKERS) {
                            val cozy = st.bedroomCozyActions + action.name
                            st = st.copy(bedroomCozyActions = cozy)
                            if (cozy.containsAll(setOf(PetAction.PURR.name, PetAction.RUB_WHISKERS.name))) {
                                tryUnlock(SecretIds.BR_COZY_CORNER)
                            }
                        }
                        if (action == PetAction.ROYAL_STRETCH && prevRoomAction == PetAction.SLEEP_NAP) {
                            tryUnlock(SecretIds.BR_SLEEPY_STRETCH)
                        }
                        if (action == PetAction.MEOW && st.bedroomWasNight && !ctx.isNightSky &&
                            ctx.weather == WorldWeather.SUNNY_BREEZE
                        ) {
                            tryUnlock(SecretIds.BR_EARLY_BIRD)
                        }
                        if ((action == PetAction.CHASE_SHADOW || action == PetAction.WAIT_AND_POUNCE) && ctx.isNightSky) {
                            tryUnlock(SecretIds.BR_MIDNIGHT_PATROL)
                        }
                        if ((action == PetAction.MOONWALK || action == PetAction.GALAXY_PURR) && ctx.isNightSky) {
                            tryUnlock(SecretIds.BR_DREAM_WALKER)
                        }
                        if (action == PetAction.CLIMB_WALL || action == PetAction.JUMPING_AROUND) {
                            val acr = st.bedroomAcrobatActions + action.name
                            st = st.copy(bedroomAcrobatActions = acr)
                            if (acr.containsAll(setOf(PetAction.CLIMB_WALL.name, PetAction.JUMPING_AROUND.name))) {
                                tryUnlock(SecretIds.BR_BEDTIME_ACROBAT)
                            }
                        }
                        if ((action == PetAction.CATCH_BALL || action == PetAction.FEATHER_WAND) &&
                            st.lastHideRoom == HouseRoom.SUNNY_BEDROOM
                        ) {
                            tryUnlock(SecretIds.BR_LOST_SOCK_HUNTER)
                        }
                        if (action == PetAction.SLEEP_NAP || action == PetAction.LAP_NAP) {
                            val naps = st.bedroomNapCount + 1
                            st = st.copy(bedroomNapCount = naps)
                            if (naps >= 5) tryUnlock(SecretIds.BR_MASTER_OF_NAPS)
                            if (st.bedroomHiddenSpots.containsAll(setOf(0, 1))) {
                                tryUnlock(SecretIds.BR_SECRET_SLEEPER)
                            }
                            // Mythical Chain Secret: Dream Realm Visitor — sleeping in Bedroom during rainy night!
                            if (action == PetAction.SLEEP_NAP && ctx.weather == WorldWeather.GENTLE_RAIN && ctx.isWindowNight) {
                                tryUnlock(SecretIds.BR_DREAM_REALM_VISITOR)
                            }
                        }
                        if (action == PetAction.GALAXY_PURR &&
                            ctx.equippedAccessory == CatAccessory.STARLIGHT_SCARF && ctx.isNightSky
                        ) {
                            tryUnlock(SecretIds.BR_STAR_GAZER)
                        }
                        if (action == PetAction.FEED_MILK && ctx.isLampOn && ctx.isNightSky) {
                            tryUnlock(SecretIds.BR_BEDTIME_MILK)
                        }
                        if (action == PetAction.STARE_AT_NOTHING && !ctx.isLampOn && ctx.isNightSky) {
                            tryUnlock(SecretIds.BR_STARLIT_GREEBLE_WATCH)
                        }
                    }

                    HouseRoom.GARDEN_SUNROOM -> {
                        if ((action == PetAction.SLEEP_NAP || action == PetAction.ROLL) &&
                            ctx.weather == WorldWeather.SUNNY_BREEZE
                        ) {
                            tryUnlock(SecretIds.GS_SUNBATHING_EXPERT)
                        }
                        if (action == PetAction.CHASE_BUTTERFLY &&
                            (ctx.weather == WorldWeather.SUNNY_BREEZE || ctx.weather == WorldWeather.GOLDEN_HOUR)
                        ) {
                            tryUnlock(SecretIds.GS_BUTTERFLY_WATCHER)
                        }
                        if (action == PetAction.FEATHER_WAND || action == PetAction.CHASE_SHADOW) {
                            tryUnlock(SecretIds.GS_LEAF_CHASER)
                        }
                        if (action == PetAction.PURR || action == PetAction.KNEADING) {
                            tryUnlock(SecretIds.GS_WARM_SPOT_FINDER)
                        }
                        if (action == PetAction.SCRATCH_WALL || action == PetAction.JUMPING_AROUND) {
                            val grn = st.sunroomGreenActions + action.name
                            st = st.copy(sunroomGreenActions = grn)
                            if (grn.containsAll(setOf(PetAction.SCRATCH_WALL.name, PetAction.JUMPING_AROUND.name))) {
                                tryUnlock(SecretIds.GS_GREEN_PAWPRINTS)
                            }
                        }
                        if (action == PetAction.BRING_GIFT) {
                            tryUnlock(SecretIds.GS_BLOOM_WATCHER)
                            if (ctx.weather == WorldWeather.GOLDEN_HOUR || ctx.weather == WorldWeather.GENTLE_RAIN) {
                                tryUnlock(SecretIds.GS_SPIRIT_OF_GARDEN)
                            }
                        }
                        if (action == PetAction.WAIT_AND_POUNCE) {
                            tryUnlock(SecretIds.GS_POLLINATOR_PATROL)
                            val jng = st.sunroomJungleActions + "POUNCE"
                            st = st.copy(sunroomJungleActions = jng)
                            if (jng.containsAll(setOf("CLIMB", "POUNCE", "HIDE"))) tryUnlock(SecretIds.GS_JUNGLE_EXPLORER)
                        }
                        if (action == PetAction.CLIMB_WALL) {
                            val jng = st.sunroomJungleActions + "CLIMB"
                            st = st.copy(sunroomJungleActions = jng)
                            if (jng.containsAll(setOf("CLIMB", "POUNCE", "HIDE"))) tryUnlock(SecretIds.GS_JUNGLE_EXPLORER)
                        }
                        if (action == PetAction.WINDOW_GAZE && ctx.weather == WorldWeather.GENTLE_RAIN) {
                            st = st.copy(sunroomWatchedRain = true)
                            val rn = st.sunroomRainActions + "RAIN_WATCH"
                            st = st.copy(sunroomRainActions = rn)
                            if (rn.containsAll(setOf("RAIN_WATCH", PetAction.SLEEP_NAP.name))) {
                                tryUnlock(SecretIds.GS_RAINY_DAY_CAT)
                            }
                        }
                        if (action == PetAction.SLEEP_NAP && ctx.weather == WorldWeather.GENTLE_RAIN) {
                            val rn = st.sunroomRainActions + action.name
                            st = st.copy(sunroomRainActions = rn)
                            if (rn.containsAll(setOf("RAIN_WATCH", PetAction.SLEEP_NAP.name))) {
                                tryUnlock(SecretIds.GS_RAINY_DAY_CAT)
                            }
                        }
                        if ((action == PetAction.FEED_FISH || action == PetAction.FEED_MILK) &&
                            ctx.weather == WorldWeather.GOLDEN_HOUR
                        ) {
                            st = st.copy(sunroomKeeperFed = true)
                            if (st.sunroomKeeperLamp) tryUnlock(SecretIds.GS_KEEPER_OF_SUNROOM)
                        }
                        if (action == PetAction.RAINBOW_ZOOMIES &&
                            st.sunroomWeathersSeen.containsAll(setOf(WorldWeather.GENTLE_RAIN.name, WorldWeather.SUNNY_BREEZE.name))
                        ) {
                            tryUnlock(SecretIds.GS_RAINBOW_BLOOM)
                        }
                        if (action == PetAction.BIG_YAWN && ctx.weather == WorldWeather.GOLDEN_HOUR) {
                            tryUnlock(SecretIds.GS_SUNLIT_YAWN)
                        }
                        if (action == PetAction.PAW_AIR &&
                            ctx.weather == WorldWeather.SUNNY_BREEZE &&
                            !ctx.isWindowNight
                        ) {
                            tryUnlock(SecretIds.GS_SUNBEAM_MOTE_PAWS)
                        }
                        if (action == PetAction.INVESTIGATE_FURNITURE &&
                            ctx.weather == WorldWeather.GENTLE_RAIN &&
                            ctx.isLampOn
                        ) {
                            tryUnlock(SecretIds.GS_RAINLIT_FERN_SNIFF)
                        }
                    }

                    HouseRoom.ROYAL_CASTLE -> {
                        if (action == PetAction.CARDBOARD_BOX) tryUnlock(SecretIds.CP_TUNNEL_TRAVELLER)
                        if (action == PetAction.CLIMB_WALL || action == PetAction.JUMPING_AROUND) {
                            tryUnlock(SecretIds.CP_CASTLE_SCOUT)
                        }
                        if (action == PetAction.CLIMB_WALL) {
                            val climbs = st.palaceClimbs + 1
                            st = st.copy(palaceClimbs = climbs)
                            if (climbs >= 3) tryUnlock(SecretIds.CP_TOWER_CLIMBER)
                        }
                        if (action == PetAction.SLEEP_NAP || action == PetAction.LAP_NAP) {
                            tryUnlock(SecretIds.CP_ROYAL_NAPPER)
                        }
                        if (action == PetAction.ROYAL_STRETCH || action == PetAction.MEOW) {
                            val prd = st.palaceParadeActions + action.name
                            st = st.copy(
                                palaceParadeActions = prd,
                                palaceStretched = st.palaceStretched || action == PetAction.ROYAL_STRETCH
                            )
                            if (prd.containsAll(setOf(PetAction.ROYAL_STRETCH.name, PetAction.MEOW.name))) {
                                tryUnlock(SecretIds.CP_PALACE_PARADE)
                            }
                            if (action == PetAction.ROYAL_STRETCH && ctx.collectedStickersCount >= 4) {
                                tryUnlock(SecretIds.CP_PALACE_LEGEND)
                            }
                        }
                        if (action == PetAction.WAIT_AND_POUNCE &&
                            (ctx.equippedAccessory == CatAccessory.KING_CROWN || ctx.equippedAccessory == CatAccessory.PIRATE_HAT)
                        ) {
                            tryUnlock(SecretIds.CP_ROYAL_GUARD)
                        }
                        if (action == PetAction.SCRATCH_WALL || action == PetAction.KNOCK_WATER_CUP) {
                            val anc = st.palaceAncientActions + action.name
                            st = st.copy(palaceAncientActions = anc)
                            if (anc.containsAll(setOf(PetAction.SCRATCH_WALL.name, PetAction.KNOCK_WATER_CUP.name))) {
                                tryUnlock(SecretIds.CP_ANCIENT_PAWPRINT)
                            }
                        }
                        if ((action == PetAction.FEED_FISH || action == PetAction.FEED_MILK) &&
                            ctx.equippedAccessory == CatAccessory.KING_CROWN
                        ) {
                            tryUnlock(SecretIds.CP_ROYAL_CORONATION)
                        }
                        if ((action == PetAction.ROYAL_STRETCH || action == PetAction.CIRCLE_SPIN || action == PetAction.MOONWALK) &&
                            ctx.equippedAccessory == CatAccessory.SAKURA_RIBBON &&
                            ctx.weather == WorldWeather.GOLDEN_HOUR &&
                            ctx.isLampOn
                        ) {
                            tryUnlock(SecretIds.CP_SAKURA_COURT_WALTZ)
                        }
                        if (action == PetAction.PLAY_BOW && ctx.isLampOn) {
                            tryUnlock(SecretIds.CP_VELVET_PLAY_BOW)
                        }
                        if (action == PetAction.SIT_AND_WATCH &&
                            ctx.weather == WorldWeather.GENTLE_RAIN &&
                            ctx.isLampOn
                        ) {
                            tryUnlock(SecretIds.CP_RAINDROP_COURT_WATCH)
                        }
                        if (action == PetAction.LOOK_BEHIND && ctx.isLampOn && ctx.isNightSky) {
                            tryUnlock(SecretIds.CP_CHANDELIER_SHADOW_GLANCE)
                        }
                    }

                    HouseRoom.OUTDOOR_CATIO -> {
                        if (action == PetAction.CATIO_TUBE) {
                            tryUnlock(SecretIds.OC_SKYWAY_STROLLER)
                            val acr = st.catioAcrobatActions + action.name
                            st = st.copy(catioAcrobatActions = acr)
                            if (acr.containsAll(setOf(PetAction.CATIO_TUBE.name, PetAction.JUMPING_AROUND.name))) {
                                tryUnlock(SecretIds.OC_ROOFTOP_ACROBATS)
                            }
                            if (ctx.equippedAccessory == CatAccessory.PIRATE_HAT &&
                                (ctx.weather == WorldWeather.GENTLE_RAIN || ctx.weather == WorldWeather.FULL_MOON)
                            ) {
                                tryUnlock(SecretIds.OC_PIRATE_OF_CATIO)
                            }
                        }
                        if (action == PetAction.JUMPING_AROUND) {
                            val acr = st.catioAcrobatActions + action.name
                            st = st.copy(catioAcrobatActions = acr)
                            if (acr.containsAll(setOf(PetAction.CATIO_TUBE.name, PetAction.JUMPING_AROUND.name))) {
                                tryUnlock(SecretIds.OC_ROOFTOP_ACROBATS)
                            }
                        }
                        if (action == PetAction.SCRATCH_WALL) tryUnlock(SecretIds.OC_WINTER_BARK_SCRATCHER)
                        if (action == PetAction.RUB_WHISKERS || action == PetAction.PURR) {
                            tryUnlock(SecretIds.OC_BREEZE_WHISKERS)
                        }
                        if ((action == PetAction.WATCH_RAIN || action == PetAction.KNOCK_WATER_CUP) &&
                            ctx.weather == WorldWeather.GENTLE_RAIN
                        ) {
                            tryUnlock(SecretIds.OC_CATIO_RAIN_PUDDLES)
                        }
                        if (action == PetAction.ULTRA_ZOOMIES) tryUnlock(SecretIds.OC_FRESH_AIR_ZOOMIES)
                        if (action == PetAction.WAIT_AND_POUNCE) {
                            if (ctx.weather == WorldWeather.SUNNY_BREEZE || ctx.weather == WorldWeather.GOLDEN_HOUR) {
                                tryUnlock(SecretIds.OC_WINTER_BRANCH_STALKER)
                                val brd = st.catioBirdwatcherActions + "POUNCE"
                                st = st.copy(catioBirdwatcherActions = brd)
                                if (brd.containsAll(setOf("POUNCE", "MEOW")) && st.catioBirdwatcherPetStreakReached) {
                                    tryUnlock(SecretIds.OC_BIRDWATCHERS_PARADISE)
                                }
                            }
                        }
                        if (action == PetAction.MEOW &&
                            (ctx.weather == WorldWeather.SUNNY_BREEZE || ctx.weather == WorldWeather.GOLDEN_HOUR)
                        ) {
                            val brd = st.catioBirdwatcherActions + "MEOW"
                            st = st.copy(catioBirdwatcherActions = brd)
                            if (brd.containsAll(setOf("POUNCE", "MEOW")) && st.catioBirdwatcherPetStreakReached) {
                                tryUnlock(SecretIds.OC_BIRDWATCHERS_PARADISE)
                            }
                        }
                        if ((action == PetAction.MOONWALK || action == PetAction.RAINBOW_ZOOMIES) &&
                            ctx.weather == WorldWeather.FULL_MOON
                        ) {
                            tryUnlock(SecretIds.OC_ROOFTOP_MOONWALK)
                        }
                        if ((action == PetAction.SLEEP_NAP || action == PetAction.LAP_NAP) &&
                            ctx.weather == WorldWeather.SUNNY_BREEZE
                        ) {
                            tryUnlock(SecretIds.OC_CEDAR_NAP_BREEZE)
                        }
                        if (action == PetAction.TAIL_CHASE && ctx.isLampOn && ctx.isNightSky) {
                            tryUnlock(SecretIds.OC_LANTERN_TAIL_CHASE)
                        }
                        if (action == PetAction.EXCITED_HOP &&
                            ctx.weather == WorldWeather.SUNNY_BREEZE &&
                            !ctx.isNightSky
                        ) {
                            tryUnlock(SecretIds.OC_ROOFTOP_BUNNY_HOPS)
                        }
                        if (action == PetAction.CHASE_BUTTERFLY &&
                            ctx.weather == WorldWeather.GOLDEN_HOUR &&
                            !ctx.isWindowNight
                        ) {
                            tryUnlock(SecretIds.OC_TWILIGHT_BUTTERFLY_CHASE)
                        }
                        if (action == PetAction.WANDER_EXPLORE && ctx.isLampOn && ctx.isNightSky) {
                            tryUnlock(SecretIds.OC_MOONLIT_CEDAR_STROLL)
                        }
                    }
                }

                st = st.copy(lastActionByRoom = st.lastActionByRoom + (ctx.room to action))
            }

            is SecretEvent.ActionCompleted -> {
                if (event.action == PetAction.SHOWER_BREAK) {
                    tryUnlock(SecretIds.GL_SQUEAKY_CLEAN)
                }
            }

            is SecretEvent.RareEventCaught -> {
                tryUnlock(event.event.secretId)
            }

            is SecretEvent.NicknameSaved -> {
                if (event.nickname.isNotBlank()) {
                    tryUnlock(SecretIds.GL_HEARTS_TRUE_NAME)
                }
            }

            is SecretEvent.RoomsVisitedUpdated -> {
                if (ctx.visitedRooms.size >= HouseRoom.entries.size) {
                    tryUnlock(SecretIds.GL_YANAKA_EXPLORER)
                }
            }

            is SecretEvent.ProgressMilestoneCheck -> Unit
        }

        // Cross-cutting milestone check: Mythical "Spirit of Cat City" (Bond Lv 10+ & 25+ discovered secrets)
        if (CutieKatProgression.bondLevelFromXp(ctx.affectionXp) >= 10 && activeDiscovered.size >= 25) {
            tryUnlock(SecretIds.GL_SPIRIT_OF_CAT_CITY)
        }

        // Evaluate Live OTA Secrets synced from GitHub live-secrets feed
        for (liveEntry in SecretCatalog.liveSecretEntries()) {
            val def = liveEntry.definition
            if (def.id !in activeDiscovered &&
                SecretCatalog.canUnlock(def, activeDiscovered) &&
                liveEntry.condition.matches(event, ctx, activeDiscovered)
            ) {
                activeDiscovered.add(def.id)
                unlocked.add(def)
            }
        }

        return st to unlocked
    }
}

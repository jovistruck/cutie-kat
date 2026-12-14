package com.example.catgames

import androidx.compose.ui.graphics.Color

/**
 * Living personality moods that shift across sessions so Furrballs always feels alive and surprising.
 */
enum class CatMood(
    val title: String,
    val emoji: String,
    val hint: String,
    val ignoreChance: Float,
    val affectionBonus: Int
) {
    HAPPY(
        title = "Happy Cat",
        emoji = "🌸",
        hint = "Purrs louder & craves extra pets!",
        ignoreChance = 0f,
        affectionBonus = 4
    ),
    MISCHIEVOUS(
        title = "Mischievous Cat",
        emoji = "😼",
        hint = "Loves sneaking behind furniture & playing tricks!",
        ignoreChance = 0.14f,
        affectionBonus = 2
    ),
    SLEEPY(
        title = "Sleepy Cat",
        emoji = "🌙",
        hint = "Craves sunlit naps & cozy dream bubbles...",
        ignoreChance = 0.11f,
        affectionBonus = 3
    ),
    CURIOUS(
        title = "Curious Cat",
        emoji = "🦋",
        hint = "Tracks butterflies, birds & raindrops outside!",
        ignoreChance = 0.05f,
        affectionBonus = 3
    ),
    ROYAL(
        title = "Regal Cat",
        emoji = "👑",
        hint = "Expects royal stretches, treats & admiration!",
        ignoreChance = 0.08f,
        affectionBonus = 4
    )
}

/**
 * Dynamic weather and sky mood outside the chic Japanese cat-city home.
 */
enum class WorldWeather(
    val title: String,
    val emoji: String,
    val ambientHint: String
) {
    SUNNY_BREEZE("Sunlit Breeze", "☀️", "Warm sunbeams & floating dust motes"),
    GENTLE_RAIN("Soft Rain", "🌧️", "Watercolor rain & garden puddles"),
    GOLDEN_HOUR("Golden Hour", "🌇", "Amber Yanaka sunset glow"),
    FULL_MOON("Full Moon", "🌕", "Luminous moonbeams & super zoomies!")
}

/**
 * Rare atmospheric visitors and special world moments that surprise returning players.
 */
enum class RareWorldEvent(
    val id: String,
    val title: String,
    val emoji: String,
    val bannerText: String,
    val rewardCoins: Int,
    val rewardAffection: Int,
    val secretId: String,
    val sticker: CollectibleSticker
) {
    GOLDEN_BUTTERFLY(
        id = "rare_golden_butterfly",
        title = "Golden Butterfly",
        emoji = "✨🦋",
        bannerText = "✨ Rare Visitor! A Golden Butterfly fluttered in — tap it!",
        rewardCoins = 25,
        rewardAffection = 30,
        secretId = SecretIds.GS_GOLDEN_BUTTERFLY,
        sticker = CollectibleSticker.GOLDEN_BUTTERFLY_PIN
    ),
    GHOST_MOUSE(
        id = "rare_ghost_mouse",
        title = "Spirit Ghost Mouse",
        emoji = "👻🐭",
        bannerText = "👻 Rare Night Event! A glowing Spirit Mouse appeared — tap it!",
        rewardCoins = 20,
        rewardAffection = 25,
        secretId = SecretIds.GL_SPIRIT_MOUSE,
        sticker = CollectibleSticker.GHOST_MOUSE_CHARM
    ),
    RAIN_WINDOW_WATCH(
        id = "rare_rain_watch",
        title = "Raindrop Serenade",
        emoji = "🌧️💧",
        bannerText = "🌧️ Raindrops trace the glass — tap or pet Furrballs!",
        rewardCoins = 12,
        rewardAffection = 18,
        secretId = SecretIds.GS_WATER_DROP_HUNTER,
        sticker = CollectibleSticker.RAINDROP_GEM
    ),
    FULL_MOON_ZOOMIES(
        id = "rare_full_moon",
        title = "Full Moon Super Zoomies",
        emoji = "🌕🌈",
        bannerText = "🌕 Full Moon Magic! Tap to unleash Rainbow Super Zoomies!",
        rewardCoins = 20,
        rewardAffection = 25,
        secretId = SecretIds.GL_MOONLIGHT_ZOOMIES,
        sticker = CollectibleSticker.RAINBOW_TRAIL_BADGE
    ),
    STAR_VISITOR(
        id = "rare_star_visitor",
        title = "Mysterious Starlight Orb",
        emoji = "🛸✨",
        bannerText = "✨ Something glowing drifted into the Outdoor Catio — tap it!",
        rewardCoins = 40,
        rewardAffection = 50,
        secretId = SecretIds.OC_VISITOR_FROM_STARS,
        sticker = CollectibleSticker.GALAXY_STAR_CHARM
    )
}

/**
 * Equippable Ghibli-inspired costumes & accessories rendered directly on Furrballs.
 */
enum class CatAccessory(
    val id: String,
    val title: String,
    val emoji: String,
    val subtitle: String,
    val costCoins: Int,
    val requiredDiscoveryId: String? = null
) {
    NONE(
        id = "acc_none",
        title = "Classic Bell Collar",
        emoji = "🔔",
        subtitle = "Timeless crimson collar & golden jingle bell",
        costCoins = 0
    ),
    SAKURA_RIBBON(
        id = "acc_sakura_ribbon",
        title = "Yanaka Sakura Bow",
        emoji = "🌸",
        subtitle = "Hand-tied cherry blossom silk ribbon",
        costCoins = 18
    ),
    PIRATE_HAT(
        id = "acc_pirate_hat",
        title = "Pirate Cutie",
        emoji = "🏴‍☠️",
        subtitle = "Playful felt tricorne & golden trim",
        costCoins = 28
    ),
    STARLIGHT_SCARF(
        id = "acc_starlight_scarf",
        title = "Galaxy Purr Scarf",
        emoji = "🌌",
        subtitle = "Woven midnight indigo stardust scarf",
        costCoins = 32
    ),
    KING_CROWN(
        id = "acc_king_crown",
        title = "King Cutie Crown",
        emoji = "👑",
        subtitle = "Gleaming golden crown fit for Cat City royalty",
        costCoins = 35,
        requiredDiscoveryId = SecretIds.CP_CROWN_OF_CUTIE_KAT
    )
}

/**
 * Collectible stickers & keepsakes displayed in the Collection Album & Cat Palace Trophy Wall.
 */
enum class CollectibleSticker(
    val id: String,
    val title: String,
    val emoji: String,
    val tint: Color
) {
    SAKURA_PETAL("stk_sakura", "Sakura Petal", "🌸", Color(0xFFF8BBD0)),
    MATCHA_TEACUP("stk_matcha", "Matcha Cup", "🍵", Color(0xFFC8E6C9)),
    LUCKY_MANEKI_BELL("stk_bell", "Maneki Bell", "🔔", Color(0xFFFFECB3)),
    GOLDEN_BUTTERFLY_PIN("stk_gold_bf", "Gold Butterfly", "🦋", Color(0xFFFFE082)),
    GHOST_MOUSE_CHARM("stk_ghost_mouse", "Spirit Mouse", "👻", Color(0xFFBBDEFB)),
    ROYAL_CROWN_CREST("stk_crown", "King Cutie Crest", "👑", Color(0xFFFFD54F)),
    RAINBOW_TRAIL_BADGE("stk_rainbow", "Rainbow Zoomies", "🌈", Color(0xFFE1BEE7)),
    GALAXY_STAR_CHARM("stk_galaxy", "Galaxy Purr", "🌌", Color(0xFFC5CAE9)),
    PIRATE_COMPASS("stk_pirate", "Pirate Compass", "🧭", Color(0xFFFFCCBC)),
    HIDE_SEEK_RIBBON("stk_hide_seek", "Hide & Seek Star", "🔍", Color(0xFFB2DFDB)),
    DREAM_CLOUD_STAMP("stk_dream", "Dream Cloud", "💭", Color(0xFFE0F7FA)),
    RAINDROP_GEM("stk_rain", "Raindrop Gem", "💧", Color(0xFFB3E5FC))
}

/**
 * Purpose identity for each room so players always have a reason to visit every room.
 */
data class RoomIdentity(
    val purposeBadge: String,
    val japaneseName: String,
    val ambianceNote: String
)

fun roomIdentityFor(room: HouseRoom): RoomIdentity = when (room) {
    HouseRoom.LIVING_ROOM -> RoomIdentity(
        purposeBadge = "🍵 Relaxation Lounge",
        japaneseName = "Yanaka Machiya Salon",
        ambianceNote = "Warm tatami light, plush sofa & quiet mystery"
    )
    HouseRoom.SUNNY_BEDROOM -> RoomIdentity(
        purposeBadge = "🌙 Sleep & Dream Events",
        japaneseName = "Kichijoji Loft Bedroom",
        ambianceNote = "Soft linen quilts & starlit midnight dreams"
    )
    HouseRoom.GARDEN_SUNROOM -> RoomIdentity(
        purposeBadge = "🦋 Bug Hunting & Rain",
        japaneseName = "Kyoto Conservatory",
        ambianceNote = "Sunbeams, drifting petals & gentle Kyoto rain"
    )
    HouseRoom.ROYAL_CASTLE -> RoomIdentity(
        purposeBadge = "🏆 Achievements & Trophies",
        japaneseName = "Grand Cat Palace",
        ambianceNote = "Crimson velvet drapes & gleaming keepsake plaques"
    )
    HouseRoom.OUTDOOR_CATIO -> RoomIdentity(
        purposeBadge = "🌿 Exploration & Visitors",
        japaneseName = "Cedar Rooftop Catio",
        ambianceNote = "Open sky breezes, winter branches & rare visitors"
    )
}

/**
 * Interactive Hide-and-Seek state where Furrballs physically walks into a real room object,
 * stays concealed with occasional peeks/wiggles, and bursts out joyfully when found!
 */
enum class HideAndSeekPhase {
    INACTIVE,
    ENTERING,
    HIDING_WAIT_FOR_PLAYER,
    FOUND_BURST
}

data class HideAndSeekState(
    val phase: HideAndSeekPhase = HideAndSeekPhase.INACTIVE,
    val spotIndex: Int = 0,
    val wrongGuessHint: String? = null,
    val cluePulseTick: Int = 0
)

/**
 * Anticipation-driven result of petting Furrballs (not a flat coin every tap).
 */
data class PetReactionOutcome(
    val affectionGain: Int,
    val bonusCoins: Int,
    val reactionBadge: String,
    val heartBurstCount: Int,
    val suggestedAction: PetAction?,
    val unlockedSecretId: String? = null,
    val unlockedSticker: CollectibleSticker? = null
)

object CutieKatProgression {

    const val MAX_BOND_LEVEL = 100

    private val bondTitles = listOf(
        "Shy New Friend",
        "Curious Neighbor",
        "Window Companion",
        "Matcha Buddy",
        "Sunbeam Pal",
        "Lap Napper",
        "Secret Keeper",
        "Yanaka Confidant",
        "Moonlight Playmate",
        "Ghibli Spirit Bond",
        "Lantern Hearth Keeper",
        "Sakura Breeze Guardian",
        "Starlight Whisker Sage",
        "Cat City Luminary",
        "Eternal Furrballs Legend"
    )

    /**
     * Smooth, non-regressive bond progression (Lv 1..100).
     * Early levels (1..19) retain the exact original XP thresholds so existing players never lose levels.
     */
    fun xpNeededForLevel(level: Int): Int {
        val l = level.coerceIn(1, MAX_BOND_LEVEL - 1)
        return when {
            l <= 19 -> 30 + (l - 1) * 15
            l <= 49 -> 300 + (l - 19) * 20
            l <= 74 -> 900 + (l - 49) * 30
            else -> 1650 + (l - 74) * 40
        }
    }

    fun totalXpForLevel(level: Int): Int {
        val target = level.coerceIn(1, MAX_BOND_LEVEL)
        var total = 0
        for (l in 1 until target) {
            total += xpNeededForLevel(l)
        }
        return total
    }

    fun bondLevelFromXp(affectionXp: Int): Int {
        var remaining = affectionXp.coerceAtLeast(0)
        var level = 1
        while (level < MAX_BOND_LEVEL) {
            val needed = xpNeededForLevel(level)
            if (remaining < needed) break
            remaining -= needed
            level++
        }
        return level
    }

    fun xpIntoCurrentLevel(affectionXp: Int): Int {
        var remaining = affectionXp.coerceAtLeast(0)
        var level = 1
        while (level < MAX_BOND_LEVEL) {
            val needed = xpNeededForLevel(level)
            if (remaining < needed) return remaining
            remaining -= needed
            level++
        }
        return 0
    }

    fun xpNeededForNextLevel(affectionXp: Int): Int {
        var remaining = affectionXp.coerceAtLeast(0)
        var level = 1
        while (level < MAX_BOND_LEVEL) {
            val needed = xpNeededForLevel(level)
            if (remaining < needed) return needed
            remaining -= needed
            level++
        }
        return 0
    }

    fun bondProgressInLevel(affectionXp: Int): Float {
        var remaining = affectionXp.coerceAtLeast(0)
        var level = 1
        while (level < MAX_BOND_LEVEL) {
            val needed = xpNeededForLevel(level)
            if (remaining < needed) {
                return (remaining.toFloat() / needed.toFloat()).coerceIn(0f, 1f)
            }
            remaining -= needed
            level++
        }
        return 1f
    }

    fun bondTitleIndexForLevel(level: Int): Int {
        val clamped = level.coerceIn(1, MAX_BOND_LEVEL)
        return when {
            clamped <= 20 -> ((clamped - 1) / 2) + 1
            clamped <= 35 -> 11
            clamped <= 50 -> 12
            clamped <= 65 -> 13
            clamped <= 84 -> 14
            else -> 15
        }
    }

    fun bondTitleForLevel(level: Int): String = bondTitles[bondTitleIndexForLevel(level) - 1]

    fun levelUpCoinBonus(reachedLevel: Int): Int = when {
        reachedLevel >= MAX_BOND_LEVEL -> 100
        reachedLevel % 10 == 0 -> 30
        reachedLevel % 5 == 0 -> 15
        else -> 5
    }

    /**
     * Daily rotating favorite room based on day-of-year so each day feels fresh.
     */
    fun dailyFavoriteRoom(dayOfYear: Int): HouseRoom {
        val rooms = HouseRoom.entries
        return rooms[((dayOfYear % rooms.size) + rooms.size) % rooms.size]
    }

    /**
     * Session mood seeded by calendar day + session seed so mood varies naturally across visits.
     */
    fun sessionMood(dayOfYear: Int, sessionSeed: Int): CatMood {
        val moods = CatMood.entries
        val idx = ((dayOfYear * 7 + sessionSeed * 3) % moods.size + moods.size) % moods.size
        return moods[idx]
    }

    /**
     * Occasionally ignores a non-locked playful command in Mischievous/Sleepy/Royal moods
     * so Furrballs feels like a real cat with her own mind (never blocks care or locked actions!).
     */
    fun shouldIgnoreCommand(mood: CatMood, action: PetAction, roll: Float): Boolean {
        if (action.isLockedActivity) return false
        if (action == PetAction.GO_HIDE_BURST || action == PetAction.MOONWALK || action == PetAction.LAP_NAP) {
            return false
        }
        return roll >= 0f && roll < mood.ignoreChance
    }

    /**
     * Evaluates a single pet interaction: builds affection & anticipation rather than paying flat coins every tap.
     */
    fun evaluatePetReaction(
        petStreak: Int,
        mood: CatMood,
        room: HouseRoom,
        isDailyFavoriteRoom: Boolean,
        weather: WorldWeather,
        isSleeping: Boolean,
        isTailPet: Boolean,
        livingRoomTailPetCount: Int,
        roll: Float,
        isLampOn: Boolean = true,
        isWindowNight: Boolean = false,
        discoveredSecretIds: Set<String> = emptySet()
    ): PetReactionOutcome {
        val baseAffection = 6 + mood.affectionBonus + (if (isDailyFavoriteRoom) 3 else 0)

        // Mythical Secret: 15+ pet streak in today's Favorite Room under dark-lamp Full Moon!
        if (petStreak >= 15 && isDailyFavoriteRoom && weather == WorldWeather.FULL_MOON && !isLampOn) {
            return PetReactionOutcome(
                affectionGain = baseAffection + 20,
                bonusCoins = 25,
                reactionBadge = "🌈 Mythical Harmony! Prismatic Midnight Miracle!",
                heartBurstCount = 10,
                suggestedAction = PetAction.RAINBOW_ZOOMIES,
                unlockedSecretId = SecretIds.GL_PRISMATIC_MIRACLE,
                unlockedSticker = CollectibleSticker.RAINBOW_TRAIL_BADGE
            )
        }

        // Epic Secret: Living Room — Pet the tail 10 times -> Moonwalk!
        if (room == HouseRoom.LIVING_ROOM && isTailPet && livingRoomTailPetCount >= 10) {
            return PetReactionOutcome(
                affectionGain = baseAffection + 12,
                bonusCoins = 10,
                reactionBadge = "🕺 Secret! Tail-Pet Moonwalk!",
                heartBurstCount = 7,
                suggestedAction = PetAction.MOONWALK,
                unlockedSecretId = SecretIds.GL_TAIL_MOONWALK,
                unlockedSticker = CollectibleSticker.MATCHA_TEACUP
            )
        }

        // Uncommon Secret: Bedroom — Gently pet while sleeping -> Dream Bubble!
        if (room == HouseRoom.SUNNY_BEDROOM && isSleeping) {
            return PetReactionOutcome(
                affectionGain = baseAffection + 10,
                bonusCoins = 6,
                reactionBadge = "💭 Sweet Dream Bubble!",
                heartBurstCount = 5,
                suggestedAction = null,
                unlockedSecretId = SecretIds.BR_DREAM_CHASER,
                unlockedSticker = CollectibleSticker.DREAM_CLOUD_STAMP
            )
        }

        // Outdoor Catio — Pet during rain -> Chase Raindrops (exclusive to Outdoor Catio!)
        if (room == HouseRoom.OUTDOOR_CATIO && weather == WorldWeather.GENTLE_RAIN) {
            return PetReactionOutcome(
                affectionGain = baseAffection + 10,
                bonusCoins = 8,
                reactionBadge = "💧 Chasing Raindrops in the Catio!",
                heartBurstCount = 6,
                suggestedAction = PetAction.WATCH_RAIN,
                unlockedSecretId = null,
                unlockedSticker = CollectibleSticker.RAINDROP_GEM
            )
        }

        // Uncommon Secret: Garden Sunroom — Pet during rain -> Watch raindrops on the glass!
        if (room == HouseRoom.GARDEN_SUNROOM && weather == WorldWeather.GENTLE_RAIN) {
            return PetReactionOutcome(
                affectionGain = baseAffection + 10,
                bonusCoins = 8,
                reactionBadge = "🌧️ Watching Raindrops on the Glass!",
                heartBurstCount = 6,
                suggestedAction = PetAction.WINDOW_GAZE,
                unlockedSecretId = SecretIds.GS_WATER_DROP_HUNTER,
                unlockedSticker = CollectibleSticker.RAINDROP_GEM
            )
        }

        // Rare Secret: Night Owl (lamp off + night sky; once discovered, resumes normal streaks)
        if (!isLampOn && (isWindowNight || weather == WorldWeather.FULL_MOON) &&
            SecretIds.BR_NIGHT_OWL !in discoveredSecretIds
        ) {
            return PetReactionOutcome(
                affectionGain = baseAffection + 8,
                bonusCoins = 5,
                reactionBadge = "🌃 Night Owl Purr Companion",
                heartBurstCount = 6,
                suggestedAction = PetAction.GALAXY_PURR,
                unlockedSecretId = SecretIds.BR_NIGHT_OWL
            )
        }

        // Milestone Heart Burst every 5th pet (creates "just one more pet..." anticipation!)
        if (petStreak > 0 && petStreak % 5 == 0) {
            val milestoneAction = when {
                weather == WorldWeather.FULL_MOON -> PetAction.RAINBOW_ZOOMIES
                mood == CatMood.ROYAL -> PetAction.ROYAL_STRETCH
                mood == CatMood.SLEEPY -> PetAction.LAP_NAP
                roll < 0.35f -> PetAction.GALAXY_PURR
                roll < 0.70f -> PetAction.RAINBOW_ZOOMIES
                else -> PetAction.ROYAL_STRETCH
            }
            return PetReactionOutcome(
                affectionGain = baseAffection + 8,
                bonusCoins = 8,
                reactionBadge = "💖 Heart Burst! +8 Paw Coins",
                heartBurstCount = 8,
                suggestedAction = milestoneAction
            )
        }

        // Variable playful reactions on ordinary pets (no guaranteed coin on every tap!)
        return when {
            roll < 0.24f -> PetReactionOutcome(
                affectionGain = baseAffection,
                bonusCoins = 0,
                reactionBadge = "💕 Soft Happy Purr",
                heartBurstCount = 3,
                suggestedAction = PetAction.PURR
            )
            roll < 0.46f -> PetReactionOutcome(
                affectionGain = baseAffection + 1,
                bonusCoins = 0,
                reactionBadge = "✨ Affectionate Head Bump",
                heartBurstCount = 4,
                suggestedAction = PetAction.RUB_WHISKERS
            )
            roll < 0.66f -> PetReactionOutcome(
                affectionGain = baseAffection + 2,
                bonusCoins = 0,
                reactionBadge = "🐾 Playful Roll Over!",
                heartBurstCount = 4,
                suggestedAction = PetAction.ROLL
            )
            roll < 0.80f -> PetReactionOutcome(
                affectionGain = baseAffection + 2,
                bonusCoins = 4,
                reactionBadge = "🌸 Cheeky Kneading +4 Coins",
                heartBurstCount = 5,
                suggestedAction = PetAction.KNEADING
            )
            roll < 0.92f -> PetReactionOutcome(
                affectionGain = baseAffection + 3,
                bonusCoins = 0,
                reactionBadge = if (mood == CatMood.MISCHIEVOUS) "🫣 Sneaky Hide & Burst!" else "⚡ Sudden Zoomies!",
                heartBurstCount = 5,
                suggestedAction = if (mood == CatMood.MISCHIEVOUS) PetAction.GO_HIDE_BURST else PetAction.JUMPING_AROUND
            )
            else -> PetReactionOutcome(
                affectionGain = baseAffection + 5,
                bonusCoins = 6,
                reactionBadge = "✨ Rare Reaction! Galaxy Purr!",
                heartBurstCount = 7,
                suggestedAction = PetAction.GALAXY_PURR,
                unlockedSticker = CollectibleSticker.GALAXY_STAR_CHARM
            )
        }
    }

    /**
     * Rolls rare atmospheric events cleanly:
     * - 0.5% chance (`roll < 0.005f`) for the legendary Golden Butterfly in any room!
     * - Rare night Ghost Mouse (`isNight && roll in 0.005f..0.045f`)
     * - Full Moon Super Zoomies (`weather == FULL_MOON && roll in 0.045f..0.11f`)
     * - Raindrop Serenade (`weather == GENTLE_RAIN && roll in 0.045f..0.11f`)
     */
    fun rollRareWorldEvent(
        isNight: Boolean,
        weather: WorldWeather,
        room: HouseRoom,
        roll: Float
    ): RareWorldEvent? {
        if (roll < 0f || roll >= 1f) return null
        // Once-in-a-blue-moon Mythical Visitor from the Stars in Outdoor Catio at night!
        if (room == HouseRoom.OUTDOOR_CATIO && (isNight || weather == WorldWeather.FULL_MOON) && roll < 0.008f) {
            return RareWorldEvent.STAR_VISITOR
        }
        if (roll < 0.005f) {
            return RareWorldEvent.GOLDEN_BUTTERFLY
        }
        // Higher chance in Garden Sunroom & Outdoor Catio for butterfly/nature visitors
        if ((room == HouseRoom.GARDEN_SUNROOM || room == HouseRoom.OUTDOOR_CATIO) && roll < 0.015f) {
            return RareWorldEvent.GOLDEN_BUTTERFLY
        }
        if (isNight && roll < 0.055f) {
            return RareWorldEvent.GHOST_MOUSE
        }
        if (weather == WorldWeather.FULL_MOON && roll < 0.12f) {
            return RareWorldEvent.FULL_MOON_ZOOMIES
        }
        if (weather == WorldWeather.GENTLE_RAIN && roll < 0.12f) {
            return RareWorldEvent.RAIN_WINDOW_WATCH
        }
        return null
    }

    /**
     * Resolves Furrballs' most-loved toy from play counts ("Cat remembers favourite toy").
     */
    fun favoriteToyFromCounts(counts: Map<String, Int>): PetAction? {
        val topEntry = counts.entries
            .filter { it.value >= 2 }
            .maxByOrNull { it.value } ?: return null
        return PetAction.entries.find { it.name == topEntry.key }
    }
}

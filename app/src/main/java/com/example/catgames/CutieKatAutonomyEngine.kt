package com.example.catgames

import kotlin.random.Random

/**
 * Natural time-of-day phases influencing Furrballs' autonomous rhythms and mood tendencies.
 */
enum class TimeOfDayPhase(val label: String) {
    MORNING("Morning Breeze"),
    AFTERNOON("Sunlit Afternoon"),
    EVENING("Golden Dusk"),
    NIGHT("Midnight Quiet");

    companion object {
        fun fromHour(hourOfDay: Int): TimeOfDayPhase = when (((hourOfDay % 24) + 24) % 24) {
            in 6..11 -> MORNING
            in 12..16 -> AFTERNOON
            in 17..20 -> EVENING
            else -> NIGHT
        }
    }
}

/**
 * Environmental events Furrballs naturally notices and reacts to like a living pet.
 */
enum class EnvironmentalCue {
    LAMP_OFF,
    LAMP_ON,
    NIGHT_FELL,
    MORNING_BROKE,
    RAIN_STARTED,
    SUN_RETURNED,
    FULL_MOON_ROSE,
    GOLDEN_HOUR_BEGAN,
    ENTERED_ROOM,
    EQUIPPED_OUTFIT
}

/**
 * Rare spontaneous behaviour tiers with exact probability rolls:
 * - Legendary Rare: 0.1% (`roll < 0.001f`)
 * - Epic Rare: 1.0% (`roll < 0.011f`)
 * - Uncommon Rare: 5.0% (`roll < 0.061f`)
 * - Common Rare: 10.0% (`roll < 0.161f`)
 */
enum class RareBehaviourTier(val label: String, val badgeEmoji: String, val probability: Float) {
    COMMON_RARE("Common Rare", "✨", 0.10f),
    UNCOMMON_RARE("Uncommon Rare", "🌟", 0.05f),
    EPIC_RARE("Epic Rare", "💫", 0.01f),
    LEGENDARY_RARE("Legendary Rare", "👑", 0.001f)
}

/**
 * Single step inside a multi-step cat behaviour chain, carrying tailored tail pose, sitting style,
 * movement pattern, and optional rare-behaviour tier badge.
 */
data class BehaviourStep(
    val action: PetAction,
    val whisper: String,
    val movementPattern: CatMovementPattern? = null,
    val tailPose: CatTailPose? = null,
    val sitStyle: CatSitStyle? = null,
    val rareTier: RareBehaviourTier? = null
)

/**
 * Multi-step organic cat behaviour sequence (1 to 3 flowing steps) so Furrballs combines
 * curiosity, hiding, grooming, hunting, and affection into hundreds of natural stories.
 */
data class BehaviourSequence(
    val title: String,
    val steps: List<BehaviourStep>,
    val isRareSurprise: Boolean = false
)

/**
 * Full snapshot of Furrballs' living world context used for unpredictable, non-repetitive decisions.
 */
data class AutonomyContext(
    val room: HouseRoom,
    val mood: CatMood,
    val weather: WorldWeather,
    val isWindowNight: Boolean,
    val isLampOn: Boolean,
    val hourOfDay: Int = 14,
    val equippedAccessory: CatAccessory = CatAccessory.NONE,
    val isDailyFavoriteRoom: Boolean = false,
    val hasActiveRareEvent: Boolean = false,
    val bondLevel: Int = 1,
    val petStreak: Int = 0,
    val recentActions: List<PetAction> = emptyList(),
    val favoriteToy: PetAction? = null
) {
    val timePhase: TimeOfDayPhase
        get() = TimeOfDayPhase.fromHour(hourOfDay)

    val isNightAtmosphere: Boolean
        get() = isWindowNight || weather == WorldWeather.FULL_MOON || timePhase == TimeOfDayPhase.NIGHT
}

/**
 * Outcome of tapping Furrballs — context-sensitive, unpredictable, and capable of launching
 * adorable single reactions or flowing multi-step behaviour sequences.
 */
data class TapBehaviourDecision(
    val sequence: BehaviourSequence,
    val reactionBadge: String,
    val affectionGain: Int,
    val bonusCoins: Int,
    val heartBurstCount: Int,
    val startHideAndSeekInstead: Boolean = false,
    val unlockedSticker: CollectibleSticker? = null,
    val suggestedMoodShift: CatMood? = null
)

/**
 * Decision produced by the autonomous living-cat brain when Furrballs acts on her own.
 */
sealed interface AutonomyDecision {
    data class RunSequence(
        val sequence: BehaviourSequence,
        val suggestedMoodShift: CatMood? = null
    ) : AutonomyDecision

    data class StartHideAndSeek(
        val whisper: String
    ) : AutonomyDecision

    data class TriggerRareVisitor(
        val event: RareWorldEvent,
        val reactionSequence: BehaviourSequence
    ) : AutonomyDecision
}

/**
 * Living Personality, Autonomy & Multi-Step Behaviour Chain Engine for Furrballs.
 *
 * Guarantees:
 * - Never commands locked care rituals (Shower/Milk/Fish/Toilet) autonomously.
 * - Strongly suppresses repetition via an anti-repetition memory buffer.
 * - Adapts naturally to room, mood, weather, time of day, lamp/night state, and outfits.
 * - Composes both signature multi-step stories and dynamic 2–3 step behaviour chains.
 */
object CutieKatAutonomyEngine {

    private val lockedCareSet = setOf(
        PetAction.FEED_MILK,
        PetAction.FEED_FISH,
        PetAction.TOILET_BREAK,
        PetAction.SHOWER_BREAK
    )

    /**
     * Normalizes an action for the current room (e.g. Outdoor Catio uses [PetAction.CATIO_TUBE]
     * instead of indoor [PetAction.CLIMB_WALL], and indoor rooms never run [PetAction.CATIO_TUBE]
     * or [PetAction.WATCH_RAIN] which is exclusive to the Outdoor Catio).
     */
    fun normalizeForRoom(action: PetAction, room: HouseRoom): PetAction = when {
        room == HouseRoom.OUTDOOR_CATIO && action == PetAction.CLIMB_WALL -> PetAction.CATIO_TUBE
        room != HouseRoom.OUTDOOR_CATIO && action == PetAction.CATIO_TUBE -> PetAction.CLIMB_WALL
        room != HouseRoom.OUTDOOR_CATIO && action == PetAction.WATCH_RAIN -> PetAction.WINDOW_GAZE
        else -> action
    }

    /**
     * Anti-repetition decay factor based on how recently [action] occurred in [recentActions].
     */
    fun antiRepetitionMultiplier(action: PetAction, recentActions: List<PetAction>): Float {
        if (recentActions.isEmpty()) return 1f
        val idxFromEnd = recentActions.asReversed().indexOf(action)
        return when {
            idxFromEnd < 0 -> 1.0f
            idxFromEnd == 0 -> 0.04f // Almost never repeats back-to-back
            idxFromEnd <= 2 -> 0.22f
            idxFromEnd <= 5 -> 0.52f
            else -> 0.80f
        }
    }

    /**
     * Computes context-sensitive selection weight for any non-locked action in [ctx].
     */
    fun computeActionWeight(action: PetAction, ctx: AutonomyContext): Float {
        if (action in lockedCareSet) return 0f
        if (ctx.room == HouseRoom.OUTDOOR_CATIO && action == PetAction.CLIMB_WALL) return 0f
        if (ctx.room != HouseRoom.OUTDOOR_CATIO && action == PetAction.CATIO_TUBE) return 0f
        if (ctx.room != HouseRoom.OUTDOOR_CATIO && action == PetAction.WATCH_RAIN) return 0f

        var w = when {
            action.isSpecialReaction -> 0.35f
            action == PetAction.SLEEP_NAP -> 0.70f
            else -> 1.0f
        }

        // 1. Room personality affinities (rich room-specific variety across all 5 rooms!)
        w *= when (ctx.room) {
            HouseRoom.LIVING_ROOM -> when (action) {
                PetAction.ROLL, PetAction.GO_HIDE_BURST, PetAction.KNOCK_WATER_CUP,
                PetAction.CARDBOARD_BOX, PetAction.CATCH_BALL, PetAction.WINDOW_GAZE,
                PetAction.INVESTIGATE_FURNITURE, PetAction.LEAD_PLAYER,
                PetAction.WANDER_EXPLORE, PetAction.PAW_AIR, PetAction.STARE_AT_NOTHING,
                PetAction.PLAY_BOW, PetAction.SIT_AND_WATCH, PetAction.CAT_LOAF -> 1.70f
                else -> 1.0f
            }
            HouseRoom.SUNNY_BEDROOM -> when (action) {
                PetAction.SLEEP_NAP, PetAction.KNEADING, PetAction.GROOM_PAW,
                PetAction.LAP_NAP, PetAction.GALAXY_PURR, PetAction.GO_HIDE_BURST,
                PetAction.PURR, PetAction.BELLY_RUB, PetAction.BIG_YAWN,
                PetAction.SIDE_FLOP, PetAction.FUNNY_SLEEP_POSE, PetAction.SUDDEN_STRETCH,
                PetAction.SIT_AND_WATCH, PetAction.CAT_LOAF -> 1.80f
                PetAction.CHASE_SHADOW, PetAction.STARE_AT_NOTHING -> if (ctx.isNightAtmosphere) 1.90f else 1.0f
                else -> 0.88f
            }
            HouseRoom.GARDEN_SUNROOM -> when (action) {
                PetAction.CHASE_BUTTERFLY, PetAction.WINDOW_GAZE,
                PetAction.INVESTIGATE_FURNITURE, PetAction.WAIT_AND_POUNCE,
                PetAction.FEATHER_WAND, PetAction.ROLL, PetAction.PAW_AIR,
                PetAction.EXCITED_HOP, PetAction.WANDER_EXPLORE, PetAction.LOOK_BEHIND -> 1.85f
                PetAction.CAT_LOAF -> 1.50f
                else -> 0.92f
            }
            HouseRoom.ROYAL_CASTLE -> when (action) {
                PetAction.ROYAL_STRETCH, PetAction.INVESTIGATE_FURNITURE, PetAction.CLIMB_WALL,
                PetAction.MEOW, PetAction.CARDBOARD_BOX, PetAction.GO_HIDE_BURST,
                PetAction.LEAD_PLAYER, PetAction.WANDER_EXPLORE, PetAction.SIT_AND_WATCH,
                PetAction.CIRCLE_SPIN, PetAction.SUDDEN_STRETCH, PetAction.LOOK_BEHIND,
                PetAction.CAT_LOAF -> 1.75f
                else -> 0.92f
            }
            HouseRoom.OUTDOOR_CATIO -> when (action) {
                PetAction.CATIO_TUBE, PetAction.WATCH_RAIN, PetAction.WINDOW_GAZE, PetAction.CHASE_BUTTERFLY,
                PetAction.WAIT_AND_POUNCE, PetAction.ULTRA_ZOOMIES, PetAction.SCRATCH_WALL,
                PetAction.GO_HIDE_BURST, PetAction.CURIOUS_LOOK, PetAction.WANDER_EXPLORE,
                PetAction.TAIL_CHASE, PetAction.EXCITED_HOP, PetAction.LOOK_BEHIND -> 1.90f
                PetAction.CAT_LOAF -> 1.45f
                else -> 0.88f
            }
        }

        // 2. Mood personality affinities
        w *= when (ctx.mood) {
            CatMood.HAPPY -> when (action) {
                PetAction.PURR, PetAction.ROLL, PetAction.BELLY_RUB, PetAction.RUB_WHISKERS,
                PetAction.KNEADING, PetAction.CHASE_BUTTERFLY, PetAction.BRING_GIFT,
                PetAction.LEAD_PLAYER, PetAction.JUMPING_AROUND, PetAction.CAT_LOAF -> 1.70f
                else -> 1.0f
            }
            CatMood.MISCHIEVOUS -> when (action) {
                PetAction.GO_HIDE_BURST, PetAction.KNOCK_WATER_CUP, PetAction.CHASE_LASER,
                PetAction.ULTRA_ZOOMIES, PetAction.WAIT_AND_POUNCE, PetAction.SCRATCH_WALL,
                PetAction.CARDBOARD_BOX, PetAction.CHASE_SHADOW -> 1.85f
                PetAction.SLEEP_NAP, PetAction.CAT_LOAF -> 0.45f
                else -> 0.95f
            }
            CatMood.SLEEPY -> when (action) {
                PetAction.SLEEP_NAP, PetAction.LAP_NAP, PetAction.GROOM_PAW, PetAction.PURR,
                PetAction.KNEADING, PetAction.ROYAL_STRETCH, PetAction.WINDOW_GAZE,
                PetAction.CAT_LOAF -> 1.90f
                PetAction.ULTRA_ZOOMIES, PetAction.JUMPING_AROUND -> 0.40f
                else -> 0.85f
            }
            CatMood.CURIOUS -> when (action) {
                PetAction.CURIOUS_LOOK, PetAction.INVESTIGATE_FURNITURE, PetAction.WINDOW_GAZE,
                PetAction.CHASE_BUTTERFLY, PetAction.CHASE_SHADOW, PetAction.LEAD_PLAYER,
                PetAction.CLIMB_WALL, PetAction.CATIO_TUBE, PetAction.FEATHER_WAND -> 1.85f
                else -> 0.95f
            }
            CatMood.ROYAL -> when (action) {
                PetAction.ROYAL_STRETCH, PetAction.GROOM_PAW, PetAction.MEOW, PetAction.PURR,
                PetAction.LEAD_PLAYER, PetAction.BRING_GIFT, PetAction.MOONWALK,
                PetAction.CAT_LOAF -> 1.85f
                else -> 0.90f
            }
        }

        // 3. Weather & Night affinities
        w *= when (ctx.weather) {
            WorldWeather.GENTLE_RAIN -> when (action) {
                PetAction.WATCH_RAIN, PetAction.WINDOW_GAZE, PetAction.SLEEP_NAP,
                PetAction.GROOM_PAW, PetAction.LAP_NAP, PetAction.KNOCK_WATER_CUP,
                PetAction.CAT_LOAF -> 1.85f
                PetAction.CHASE_BUTTERFLY -> 0.35f
                else -> 1.0f
            }
            WorldWeather.FULL_MOON -> when (action) {
                PetAction.RAINBOW_ZOOMIES, PetAction.GALAXY_PURR, PetAction.CHASE_SHADOW,
                PetAction.ULTRA_ZOOMIES, PetAction.WAIT_AND_POUNCE, PetAction.CURIOUS_LOOK,
                PetAction.MOONWALK -> 1.90f
                else -> 0.95f
            }
            WorldWeather.GOLDEN_HOUR -> when (action) {
                PetAction.WINDOW_GAZE, PetAction.ROYAL_STRETCH, PetAction.GROOM_PAW,
                PetAction.PURR, PetAction.ROLL, PetAction.BRING_GIFT,
                PetAction.CAT_LOAF -> 1.55f
                else -> 1.0f
            }
            WorldWeather.SUNNY_BREEZE -> when (action) {
                PetAction.CHASE_BUTTERFLY, PetAction.JUMPING_AROUND, PetAction.CATCH_BALL,
                PetAction.FEATHER_WAND, PetAction.CATIO_TUBE, PetAction.ROLL,
                PetAction.CAT_LOAF -> 1.50f
                else -> 1.0f
            }
        }

        // 4. Time-of-day rhythm
        w *= when (ctx.timePhase) {
            TimeOfDayPhase.MORNING -> when (action) {
                PetAction.ROYAL_STRETCH, PetAction.MEOW, PetAction.WINDOW_GAZE,
                PetAction.CHASE_BUTTERFLY, PetAction.JUMPING_AROUND -> 1.35f
                else -> 1.0f
            }
            TimeOfDayPhase.AFTERNOON -> when (action) {
                PetAction.GROOM_PAW, PetAction.SLEEP_NAP, PetAction.ROLL, PetAction.PURR,
                PetAction.CAT_LOAF -> 1.30f
                else -> 1.0f
            }
            TimeOfDayPhase.EVENING -> when (action) {
                PetAction.LEAD_PLAYER, PetAction.FEATHER_WAND, PetAction.CATCH_BALL,
                PetAction.GO_HIDE_BURST, PetAction.CAT_LOAF -> 1.35f
                else -> 1.0f
            }
            TimeOfDayPhase.NIGHT -> when (action) {
                PetAction.CHASE_SHADOW, PetAction.GALAXY_PURR, PetAction.WAIT_AND_POUNCE,
                PetAction.SLEEP_NAP, PetAction.ULTRA_ZOOMIES, PetAction.CAT_LOAF -> 1.40f
                else -> 1.0f
            }
        }

        // 5. Outfit flair & Favorite Toy fondness
        if (ctx.equippedAccessory == CatAccessory.KING_CROWN && action == PetAction.ROYAL_STRETCH) w *= 1.55f
        if (ctx.equippedAccessory == CatAccessory.STARLIGHT_SCARF && action == PetAction.GALAXY_PURR) w *= 1.65f
        if (ctx.equippedAccessory == CatAccessory.SAKURA_RIBBON && action == PetAction.BRING_GIFT) w *= 1.50f
        if (ctx.favoriteToy != null && action == ctx.favoriteToy) w *= 1.30f

        // 6. Anti-repetition suppression
        w *= antiRepetitionMultiplier(action, ctx.recentActions)

        return w.coerceAtLeast(0f)
    }

    /**
     * Dynamically selects an appropriate expressive [CatTailPose] based on mood, activity & randomness.
     */
    fun selectTailPoseForContext(
        mood: CatMood,
        action: PetAction? = null,
        random: Random = Random.Default
    ): CatTailPose {
        val pool = when {
            action == PetAction.CAT_LOAF -> listOf(CatTailPose.WRAPPED)
            action == PetAction.SLEEP_NAP || action == PetAction.LAP_NAP || action == PetAction.FUNNY_SLEEP_POSE ->
                listOf(CatTailPose.SLEEPING, CatTailPose.WRAPPED, CatTailPose.CURLED)
            action == PetAction.WAIT_AND_POUNCE || action == PetAction.CHASE_SHADOW ->
                listOf(CatTailPose.LOW_STALK, CatTailPose.SWISHING)
            action == PetAction.TAIL_CHASE || action == PetAction.ULTRA_ZOOMIES || action == PetAction.RAINBOW_ZOOMIES ->
                listOf(CatTailPose.PLAYFUL_WHIP, CatTailPose.EXCITED_PUFF)
            mood == CatMood.HAPPY -> listOf(
                CatTailPose.STRAIGHT_UP, CatTailPose.CURIOUS_QUESTION, CatTailPose.CURLED, CatTailPose.EXCITED_PUFF
            )
            mood == CatMood.MISCHIEVOUS -> listOf(
                CatTailPose.SWISHING, CatTailPose.PLAYFUL_WHIP, CatTailPose.LOW_STALK, CatTailPose.EXCITED_PUFF
            )
            mood == CatMood.SLEEPY -> listOf(
                CatTailPose.RELAXED, CatTailPose.WRAPPED, CatTailPose.SLEEPING, CatTailPose.CURLED
            )
            mood == CatMood.CURIOUS -> listOf(
                CatTailPose.CURIOUS_QUESTION, CatTailPose.STRAIGHT_UP, CatTailPose.SWISHING, CatTailPose.LOW_STALK
            )
            mood == CatMood.ROYAL -> listOf(
                CatTailPose.STRAIGHT_UP, CatTailPose.CURLED, CatTailPose.WRAPPED, CatTailPose.RELAXED
            )
            else -> CatTailPose.entries
        }
        return pool[random.nextInt(pool.size)]
    }

    /**
     * Picks one of the 8 feline [CatMovementPattern]s tailored to room & mood so Furrballs never moves identically.
     */
    fun pickMovementPattern(
        ctx: AutonomyContext,
        random: Random = Random.Default
    ): CatMovementPattern {
        val roomPreferred = when (ctx.room) {
            HouseRoom.LIVING_ROOM -> listOf(
                CatMovementPattern.SLOW_WANDER,
                CatMovementPattern.STOP_AND_LOOK,
                CatMovementPattern.SIT_BRIEFLY_THEN_CONTINUE,
                CatMovementPattern.STRETCH_BEFORE_MOVING
            )
            HouseRoom.SUNNY_BEDROOM -> listOf(
                CatMovementPattern.SLOW_WANDER,
                CatMovementPattern.STRETCH_BEFORE_MOVING,
                CatMovementPattern.SIT_BRIEFLY_THEN_CONTINUE,
                CatMovementPattern.STOP_AND_LOOK
            )
            HouseRoom.GARDEN_SUNROOM -> listOf(
                CatMovementPattern.CIRCLE_OBJECT,
                CatMovementPattern.STOP_AND_LOOK,
                CatMovementPattern.SUDDEN_DIRECTION_CHANGE,
                CatMovementPattern.SLOW_WANDER
            )
            HouseRoom.ROYAL_CASTLE -> listOf(
                CatMovementPattern.PACE_BACK_AND_FORTH,
                CatMovementPattern.STRETCH_BEFORE_MOVING,
                CatMovementPattern.CIRCLE_OBJECT,
                CatMovementPattern.SIT_BRIEFLY_THEN_CONTINUE
            )
            HouseRoom.OUTDOOR_CATIO -> listOf(
                CatMovementPattern.QUICK_BURST,
                CatMovementPattern.SUDDEN_DIRECTION_CHANGE,
                CatMovementPattern.PACE_BACK_AND_FORTH,
                CatMovementPattern.STOP_AND_LOOK
            )
        }
        return if (random.nextFloat() < 0.72f) {
            roomPreferred[random.nextInt(roomPreferred.size)]
        } else {
            CatMovementPattern.entries[random.nextInt(CatMovementPattern.entries.size)]
        }
    }

    /**
     * Rotates sitting silhouettes based on mood & room.
     */
    fun pickSitStyle(mood: CatMood, random: Random = Random.Default): CatSitStyle = when {
        mood == CatMood.SLEEPY && random.nextFloat() < 0.55f -> CatSitStyle.CAT_LOAF
        mood == CatMood.CURIOUS && random.nextFloat() < 0.50f -> CatSitStyle.TALL_WATCH
        mood == CatMood.ROYAL && random.nextFloat() < 0.45f -> CatSitStyle.TALL_WATCH
        else -> CatSitStyle.entries[random.nextInt(CatSitStyle.entries.size)]
    }

    /**
     * Rolls the 4-tier Rare Behaviour system with exact requested rarity rates:
     * - Legendary Rare: 0.1% (`roll < 0.001f`) -> Unique secret / celebratory / blossom-on-nose idle
     * - Epic Rare: 1.0% (`roll in 0.001f..0.011f`) -> Spinning in a circle, dramatic zoomies, funny sleeping pose
     * - Uncommon Rare: 5.0% (`roll in 0.011f..0.061f`) -> Tail chase, flop onto side, excited hopping
     * - Common Rare: 10.0% (`roll in 0.061f..0.161f`) -> Play bow, sudden stretch, big yawn
     */
    fun rollRareBehaviour(
        ctx: AutonomyContext,
        roll: Float,
        random: Random = Random.Default
    ): BehaviourStep? {
        if (roll < 0f || roll >= 0.161f) return null
        return when {
            roll < 0.001f -> {
                val pool = listOf(
                    PetAction.LEGENDARY_FLOAT_PURR,
                    PetAction.LEGENDARY_VICTORY_DANCE,
                    PetAction.LEGENDARY_ZEN_BLOSSOM
                )
                val act = pool[random.nextInt(pool.size)]
                BehaviourStep(
                    action = act,
                    whisper = "👑 Legendary Moment (0.1%)! ${whisperForAction(act, ctx)}",
                    tailPose = selectTailPoseForContext(ctx.mood, act, random),
                    rareTier = RareBehaviourTier.LEGENDARY_RARE
                )
            }
            roll < 0.011f -> {
                val pool = when (ctx.room) {
                    HouseRoom.SUNNY_BEDROOM -> listOf(PetAction.FUNNY_SLEEP_POSE, PetAction.CIRCLE_SPIN, PetAction.RAINBOW_ZOOMIES)
                    HouseRoom.OUTDOOR_CATIO -> listOf(PetAction.ULTRA_ZOOMIES, PetAction.CIRCLE_SPIN, PetAction.FUNNY_SLEEP_POSE)
                    else -> listOf(PetAction.CIRCLE_SPIN, PetAction.ULTRA_ZOOMIES, PetAction.FUNNY_SLEEP_POSE)
                }
                val act = pool[random.nextInt(pool.size)]
                BehaviourStep(
                    action = act,
                    whisper = "💫 Epic Rare (1%)! ${whisperForAction(act, ctx)}",
                    tailPose = selectTailPoseForContext(ctx.mood, act, random),
                    rareTier = RareBehaviourTier.EPIC_RARE
                )
            }
            roll < 0.061f -> {
                val pool = when (ctx.room) {
                    HouseRoom.SUNNY_BEDROOM -> listOf(PetAction.SIDE_FLOP, PetAction.TAIL_CHASE, PetAction.EXCITED_HOP)
                    HouseRoom.OUTDOOR_CATIO, HouseRoom.GARDEN_SUNROOM -> listOf(PetAction.EXCITED_HOP, PetAction.TAIL_CHASE, PetAction.SIDE_FLOP)
                    else -> listOf(PetAction.TAIL_CHASE, PetAction.SIDE_FLOP, PetAction.EXCITED_HOP)
                }
                val act = pool[random.nextInt(pool.size)]
                BehaviourStep(
                    action = act,
                    whisper = "🌟 Uncommon Rare (5%)! ${whisperForAction(act, ctx)}",
                    tailPose = selectTailPoseForContext(ctx.mood, act, random),
                    rareTier = RareBehaviourTier.UNCOMMON_RARE
                )
            }
            else -> {
                val pool = when (ctx.mood) {
                    CatMood.SLEEPY -> listOf(PetAction.BIG_YAWN, PetAction.SUDDEN_STRETCH, PetAction.PLAY_BOW)
                    CatMood.MISCHIEVOUS, CatMood.HAPPY -> listOf(PetAction.PLAY_BOW, PetAction.SUDDEN_STRETCH, PetAction.BIG_YAWN)
                    else -> listOf(PetAction.PLAY_BOW, PetAction.SUDDEN_STRETCH, PetAction.BIG_YAWN)
                }
                val act = pool[random.nextInt(pool.size)]
                BehaviourStep(
                    action = act,
                    whisper = "✨ Rare Moment! ${whisperForAction(act, ctx)}",
                    tailPose = selectTailPoseForContext(ctx.mood, act, random),
                    rareTier = RareBehaviourTier.COMMON_RARE
                )
            }
        }
    }

    /**
     * Picks one context-weighted, non-repetitive action from [candidates] using [random].
     */
    fun pickWeightedAction(
        candidates: List<PetAction>,
        ctx: AutonomyContext,
        random: Random = Random.Default
    ): PetAction {
        val weighted = candidates.mapNotNull { act ->
            val resolved = normalizeForRoom(act, ctx.room)
            val weight = computeActionWeight(resolved, ctx)
            if (weight > 0f) resolved to weight else null
        }.distinctBy { it.first }

        if (weighted.isEmpty()) {
            return if (ctx.room == HouseRoom.OUTDOOR_CATIO) PetAction.CURIOUS_LOOK else PetAction.PURR
        }
        val total = weighted.sumOf { it.second.toDouble() }.toFloat()
        var target = random.nextFloat() * total
        for ((act, weight) in weighted) {
            target -= weight
            if (target <= 0f) return act
        }
        return weighted.last().first
    }

    /**
     * Builds a rich library of signature multi-step behaviour chains tailored to [ctx], plus a
     * dynamic procedural 2–3 step composer so Furrballs stays fresh over months of play.
     */
    fun buildBehaviourSequence(
        ctx: AutonomyContext,
        random: Random = Random.Default,
        allowThreeStep: Boolean = true
    ): BehaviourSequence {
        val climbOrTube = normalizeForRoom(PetAction.CLIMB_WALL, ctx.room)

        val signatureChains = buildList {
            // Hide -> Peek -> Burst Out
            add(
                BehaviourSequence(
                    title = "Sneaky Ambush",
                    steps = listOf(
                        BehaviourStep(PetAction.CURIOUS_LOOK, "👀 Scanning the room for a sneaky spot..."),
                        BehaviourStep(PetAction.GO_HIDE_BURST, "🫣 Sneaking into hiding... wait for the burst!"),
                        BehaviourStep(PetAction.PURR, "💕 So proud of that surprise!")
                    )
                )
            )
            // Groom -> Stretch -> Nap
            add(
                BehaviourSequence(
                    title = "Cozy Self-Care Ritual",
                    steps = listOf(
                        BehaviourStep(PetAction.GROOM_PAW, "🧼 Tidying whiskers and fluffy paws..."),
                        BehaviourStep(PetAction.ROYAL_STRETCH, "👑 One big luxurious kitty stretch..."),
                        BehaviourStep(PetAction.SLEEP_NAP, "😴 Curling up into a warm croissant nap...")
                    )
                )
            )
            // Watch Bird / Window -> Tail Flick -> Pounce
            add(
                BehaviourSequence(
                    title = "Birdwatcher's Pounce",
                    steps = listOf(
                        BehaviourStep(PetAction.WINDOW_GAZE, "🪟 Watching outside with twitching ears..."),
                        BehaviourStep(PetAction.CURIOUS_LOOK, "👀 Tail flicking... locked onto something!"),
                        BehaviourStep(PetAction.WAIT_AND_POUNCE, "🐆 Crouching low... POUNCE!")
                    )
                )
            )
            // Watch Butterfly -> Chase Butterfly -> Happy Roll
            if (ctx.weather != WorldWeather.GENTLE_RAIN) {
                add(
                    BehaviourSequence(
                        title = "Butterfly Dance",
                        steps = listOf(
                            BehaviourStep(PetAction.CURIOUS_LOOK, "🦋 Spotted something fluttering in the sunbeam!"),
                            BehaviourStep(PetAction.CHASE_BUTTERFLY, "✨ Hopping playfully after the butterfly!"),
                            BehaviourStep(PetAction.ROLL, "🔄 Rolling happily across the rug!")
                        )
                    )
                )
            }
            // Explore -> Lead Player -> Meow
            add(
                BehaviourSequence(
                    title = "Follow Me, Friend!",
                    steps = listOf(
                        BehaviourStep(PetAction.INVESTIGATE_FURNITURE, "🐾 Sniffing around something interesting..."),
                        BehaviourStep(PetAction.LEAD_PLAYER, "💛 Glancing back — wants you to look too!"),
                        BehaviourStep(PetAction.MEOW, "🎵 A bright little chirp-meow!")
                    )
                )
            )
            // High Perch -> Zoomies -> Belly Roll
            add(
                BehaviourSequence(
                    title = "Acrobatic Zoomie Circuit",
                    steps = listOf(
                        BehaviourStep(climbOrTube, "${climbOrTube.emoji} Climbing up high to survey the room!"),
                        BehaviourStep(PetAction.JUMPING_AROUND, "⚡ Sudden burst of playful zoomies!"),
                        BehaviourStep(PetAction.BELLY_RUB, "🐾 Flopped over asking for belly pets!")
                    )
                )
            )
            // Raindrop Watch -> Water Cup Curiosity -> Groom (Chase Raindrops is exclusive to Outdoor Catio!)
            if (ctx.weather == WorldWeather.GENTLE_RAIN) {
                val rainAction = if (ctx.room == HouseRoom.OUTDOOR_CATIO) PetAction.WATCH_RAIN else PetAction.WINDOW_GAZE
                val rainWhisper = if (ctx.room == HouseRoom.OUTDOOR_CATIO) {
                    "🌧️ Batting softly at glistening raindrops in the Catio..."
                } else {
                    "🌧️ Watching soft raindrops trace the windowpane..."
                }
                add(
                    BehaviourSequence(
                        title = "Rainy Day Curiosity",
                        steps = listOf(
                            BehaviourStep(rainAction, rainWhisper),
                            BehaviourStep(PetAction.KNOCK_WATER_CUP, "🥛 Curious paw nudged the water cup!"),
                            BehaviourStep(PetAction.GROOM_PAW, "🧼 Shaking off tiny drops & grooming clean.")
                        )
                    )
                )
            }
            // Shadow Hunt -> Pounce
            if (ctx.isNightAtmosphere || ctx.mood == CatMood.MISCHIEVOUS || ctx.mood == CatMood.CURIOUS) {
                add(
                    BehaviourSequence(
                        title = "Midnight Shadow Hunt",
                        steps = listOf(
                            BehaviourStep(PetAction.CHASE_SHADOW, "👤🐾 Stalking dancing shadows across the floor..."),
                            BehaviourStep(PetAction.WAIT_AND_POUNCE, "🐆 Silent crouch... playful ambush!")
                        )
                    )
                )
            }
            // Kneading Biscuits -> Warm Lap Cuddle
            if (ctx.mood == CatMood.HAPPY || ctx.mood == CatMood.SLEEPY) {
                add(
                    BehaviourSequence(
                        title = "Bakery Biscuits",
                        steps = listOf(
                            BehaviourStep(PetAction.KNEADING, "🍞 Making the softest kitty biscuits..."),
                            BehaviourStep(PetAction.LAP_NAP, "❤️ Settling into a warm purring cuddle...")
                        )
                    )
                )
            }
            // Freshly Baked Loaf
            if (ctx.mood != CatMood.MISCHIEVOUS) {
                add(
                    BehaviourSequence(
                        title = "Freshly Baked Loaf",
                        steps = listOf(
                            BehaviourStep(PetAction.KNEADING, "🍞 Kneading the rug just right..."),
                            BehaviourStep(
                                action = PetAction.CAT_LOAF,
                                whisper = "🍞 Tucked all paws neatly underneath into an extra-fluffy kitty loaf!",
                                tailPose = CatTailPose.WRAPPED,
                                sitStyle = CatSitStyle.CAT_LOAF
                            )
                        )
                    )
                )
            }
            // Gift Surprise Chain
            add(
                BehaviourSequence(
                    title = "Sweet Keepsake Surprise",
                    steps = listOf(
                        BehaviourStep(PetAction.BRING_GIFT, "🌸 Trotting over with a special blossom gift!"),
                        BehaviourStep(PetAction.RUB_WHISKERS, "✨ Affectionate cheek bump!")
                    ),
                    isRareSurprise = true
                )
            )
            // Full Moon / Rare Magical Chain
            if (ctx.weather == WorldWeather.FULL_MOON || ctx.isNightAtmosphere) {
                add(
                    BehaviourSequence(
                        title = "Moonlit Stardust Dance",
                        steps = listOf(
                            BehaviourStep(PetAction.RAINBOW_ZOOMIES, "🌕🌈 Full Moon rainbow zoomies!"),
                            BehaviourStep(PetAction.GALAXY_PURR, "🌌 Settling into a dreamy stardust purr...")
                        ),
                        isRareSurprise = true
                    )
                )
            }
        }

        // 55% chance to pick a scored signature chain, 45% chance to dynamically compose a brand-new 2-3 step chain!
        if (random.nextFloat() < 0.55f && signatureChains.isNotEmpty()) {
            val scored = signatureChains.map { chain ->
                val avgWeight = chain.steps
                    .map { computeActionWeight(it.action, ctx) }
                    .average()
                    .toFloat()
                    .coerceAtLeast(0.05f)
                val rareFactor = if (chain.isRareSurprise) 0.35f else 1.0f
                chain to (avgWeight * rareFactor)
            }
            val total = scored.sumOf { it.second.toDouble() }.toFloat()
            var r = random.nextFloat() * total
            for ((chain, score) in scored) {
                r -= score
                if (r <= 0f) {
                    return if (!allowThreeStep && chain.steps.size > 2) {
                        chain.copy(steps = chain.steps.take(2))
                    } else {
                        chain
                    }
                }
            }
            return scored.last().first
        }

        // Dynamic procedural multi-step chain composer (thousands of unique contextual combinations!)
        val openerPool = listOf(
            PetAction.CURIOUS_LOOK,
            PetAction.LOOK_BEHIND,
            PetAction.WINDOW_GAZE,
            PetAction.INVESTIGATE_FURNITURE,
            PetAction.GROOM_PAW,
            PetAction.LEAD_PLAYER,
            PetAction.WANDER_EXPLORE,
            PetAction.STARE_AT_NOTHING,
            PetAction.RUB_WHISKERS,
            PetAction.KNEADING
        )
        val centerPool = listOf(
            PetAction.GO_HIDE_BURST,
            PetAction.WAIT_AND_POUNCE,
            PetAction.CHASE_BUTTERFLY,
            PetAction.WANDER_EXPLORE,
            PetAction.PAW_AIR,
            PetAction.PLAY_BOW,
            PetAction.TAIL_CHASE,
            PetAction.EXCITED_HOP,
            PetAction.CATCH_BALL,
            PetAction.FEATHER_WAND,
            PetAction.CHASE_SHADOW,
            PetAction.CHASE_LASER,
            PetAction.CARDBOARD_BOX,
            PetAction.KNOCK_WATER_CUP,
            PetAction.SCRATCH_WALL,
            climbOrTube,
            PetAction.JUMPING_AROUND,
            PetAction.ULTRA_ZOOMIES,
            PetAction.WATCH_RAIN,
            PetAction.ROLL
        )
        val closerPool = listOf(
            PetAction.PURR,
            PetAction.SIT_AND_WATCH,
            PetAction.CAT_LOAF,
            PetAction.SUDDEN_STRETCH,
            PetAction.BIG_YAWN,
            PetAction.SIDE_FLOP,
            PetAction.ROYAL_STRETCH,
            PetAction.GROOM_PAW,
            PetAction.BELLY_RUB,
            PetAction.MEOW,
            PetAction.SLEEP_NAP,
            PetAction.RUB_WHISKERS
        )

        val step1 = pickWeightedAction(openerPool, ctx, random)
        val ctxAfter1 = ctx.copy(recentActions = (ctx.recentActions + step1).takeLast(8))
        val step2 = pickWeightedAction(centerPool.filter { it != step1 }, ctxAfter1, random)
        val steps = mutableListOf(
            BehaviourStep(
                action = step1,
                whisper = whisperForAction(step1, ctx),
                movementPattern = if (step1 == PetAction.WANDER_EXPLORE) pickMovementPattern(ctx, random) else null,
                tailPose = selectTailPoseForContext(ctx.mood, step1, random),
                sitStyle = pickSitStyle(ctx.mood, random)
            ),
            BehaviourStep(
                action = step2,
                whisper = whisperForAction(step2, ctxAfter1),
                movementPattern = if (step2 == PetAction.WANDER_EXPLORE) pickMovementPattern(ctxAfter1, random) else null,
                tailPose = selectTailPoseForContext(ctx.mood, step2, random),
                sitStyle = pickSitStyle(ctx.mood, random)
            )
        )
        if (allowThreeStep && random.nextFloat() < 0.48f) {
            val ctxAfter2 = ctxAfter1.copy(recentActions = (ctxAfter1.recentActions + step2).takeLast(8))
            val step3 = pickWeightedAction(closerPool.filter { it != step1 && it != step2 }, ctxAfter2, random)
            steps += BehaviourStep(
                action = step3,
                whisper = whisperForAction(step3, ctxAfter2),
                movementPattern = if (step3 == PetAction.WANDER_EXPLORE) pickMovementPattern(ctxAfter2, random) else null,
                tailPose = selectTailPoseForContext(ctx.mood, step3, random),
                sitStyle = pickSitStyle(ctx.mood, random)
            )
        }
        return BehaviourSequence(
            title = "${step1.title} → ${step2.title}",
            steps = steps
        )
    }

    /**
     * Unpredictable, context-sensitive tap reaction when the player pets or taps Furrballs.
     * Supports single expressive moments, rare surprises, Hide & Seek invitations, and 2-step mini-chains!
     */
    fun decidePlayerTapReaction(
        ctx: AutonomyContext,
        isTailPet: Boolean,
        isSleeping: Boolean,
        livingRoomTailPetCount: Int,
        discoveredSecretIds: Set<String>,
        random: Random = Random.Default
    ): TapBehaviourDecision {
        // 1. Preserve all signature secret / milestone petting outcomes first!
        val coreOutcome = CutieKatProgression.evaluatePetReaction(
            petStreak = ctx.petStreak,
            mood = ctx.mood,
            room = ctx.room,
            isDailyFavoriteRoom = ctx.isDailyFavoriteRoom,
            weather = ctx.weather,
            isSleeping = isSleeping,
            isTailPet = isTailPet,
            livingRoomTailPetCount = livingRoomTailPetCount,
            roll = random.nextFloat(),
            isLampOn = ctx.isLampOn,
            isWindowNight = ctx.isWindowNight,
            discoveredSecretIds = discoveredSecretIds
        )

        // If a special secret, sleeping dream, or 5th-pet milestone triggered, honor it with rich polish!
        val isSpecialCore = coreOutcome.unlockedSecretId != null ||
            (ctx.petStreak > 0 && ctx.petStreak % 5 == 0) ||
            (isSleeping && ctx.room == HouseRoom.SUNNY_BEDROOM)
        if (isSpecialCore) {
            val suggested = coreOutcome.suggestedAction?.let { normalizeForRoom(it, ctx.room) }
            val steps = if (suggested != null) {
                listOf(BehaviourStep(suggested, coreOutcome.reactionBadge))
            } else {
                emptyList()
            }
            return TapBehaviourDecision(
                sequence = BehaviourSequence(title = coreOutcome.reactionBadge, steps = steps),
                reactionBadge = coreOutcome.reactionBadge,
                affectionGain = coreOutcome.affectionGain,
                bonusCoins = coreOutcome.bonusCoins,
                heartBurstCount = coreOutcome.heartBurstCount,
                unlockedSticker = coreOutcome.unlockedSticker,
                suggestedMoodShift = maybeShiftMood(ctx, suggested, random)
            )
        }

        // 2. Occasionally (10% in Mischievous/Curious/Happy mood) Furrballs playfully initiates Hide & Seek!
        if ((ctx.mood == CatMood.MISCHIEVOUS || ctx.mood == CatMood.CURIOUS) && random.nextFloat() < 0.10f) {
            return TapBehaviourDecision(
                sequence = BehaviourSequence("Playful Hide & Seek!", emptyList()),
                reactionBadge = "🫣 Cheeky grin — she darted off to play Hide & Seek!",
                affectionGain = coreOutcome.affectionGain + 2,
                bonusCoins = 0,
                heartBurstCount = 5,
                startHideAndSeekInstead = true
            )
        }

        // 2B. Roll 4-tier Rare Behaviour on tap (10% Common Rare, 5% Uncommon Rare, 1% Epic Rare, 0.1% Legendary Rare!)
        val rareTapStep = rollRareBehaviour(ctx, random.nextFloat(), random)
        if (rareTapStep != null) {
            val bonus = when (rareTapStep.rareTier) {
                RareBehaviourTier.LEGENDARY_RARE -> 20
                RareBehaviourTier.EPIC_RARE -> 10
                RareBehaviourTier.UNCOMMON_RARE -> 5
                else -> 2
            }
            return TapBehaviourDecision(
                sequence = BehaviourSequence(
                    title = rareTapStep.action.title,
                    steps = listOf(rareTapStep),
                    isRareSurprise = true
                ),
                reactionBadge = rareTapStep.whisper,
                affectionGain = coreOutcome.affectionGain + bonus,
                bonusCoins = coreOutcome.bonusCoins + (if (rareTapStep.rareTier == RareBehaviourTier.LEGENDARY_RARE || rareTapStep.rareTier == RareBehaviourTier.EPIC_RARE) bonus else 0),
                heartBurstCount = if (rareTapStep.rareTier == RareBehaviourTier.LEGENDARY_RARE) 10 else 7,
                suggestedMoodShift = maybeShiftMood(ctx, rareTapStep.action, random)
            )
        }

        // 3. 32% chance for a charming 2-step mini-chain on tap so tapping feels deeply alive & surprising!
        if (random.nextFloat() < 0.32f) {
            val miniChain = buildBehaviourSequence(ctx, random, allowThreeStep = false)
            val firstAct = miniChain.steps.first().action
            return TapBehaviourDecision(
                sequence = miniChain,
                reactionBadge = "${firstAct.emoji} ${miniChain.steps.first().whisper}",
                affectionGain = coreOutcome.affectionGain + 2,
                bonusCoins = coreOutcome.bonusCoins,
                heartBurstCount = maxOf(coreOutcome.heartBurstCount, 5),
                unlockedSticker = coreOutcome.unlockedSticker,
                suggestedMoodShift = maybeShiftMood(ctx, firstAct, random)
            )
        }

        // 4. Context-sensitive, anti-repetitive single reaction from the FULL expressive repertoire!
        val tapPool = buildList {
            addAll(
                listOf(
                    PetAction.PURR,
                    PetAction.ROLL,
                    PetAction.ROYAL_STRETCH,
                    PetAction.GROOM_PAW,
                    PetAction.RUB_WHISKERS,
                    PetAction.BELLY_RUB,
                    PetAction.KNEADING,
                    PetAction.MEOW,
                    PetAction.JUMPING_AROUND,
                    PetAction.CURIOUS_LOOK,
                    PetAction.LOOK_BEHIND,
                    PetAction.PAW_AIR,
                    PetAction.STARE_AT_NOTHING,
                    PetAction.SIT_AND_WATCH,
                    PetAction.CAT_LOAF,
                    PetAction.WANDER_EXPLORE,
                    PetAction.CHASE_BUTTERFLY,
                    PetAction.INVESTIGATE_FURNITURE,
                    PetAction.LEAD_PLAYER,
                    PetAction.GO_HIDE_BURST,
                    PetAction.WAIT_AND_POUNCE,
                    PetAction.CHASE_SHADOW,
                    PetAction.FEATHER_WAND,
                    PetAction.CATCH_BALL,
                    PetAction.KNOCK_WATER_CUP,
                    PetAction.WINDOW_GAZE,
                    PetAction.CARDBOARD_BOX,
                    PetAction.ULTRA_ZOOMIES,
                    normalizeForRoom(PetAction.CLIMB_WALL, ctx.room)
                )
            )
            // Rare magical delight reactions (small chance!)
            if (random.nextFloat() < 0.08f) {
                addAll(listOf(PetAction.BRING_GIFT, PetAction.GALAXY_PURR, PetAction.LAP_NAP, PetAction.MOONWALK))
            }
        }

        val chosen = pickWeightedAction(tapPool, ctx, random)
        val pattern = if (chosen == PetAction.WANDER_EXPLORE) pickMovementPattern(ctx, random) else null
        val whisper = if (pattern != null) {
            "🐾 ${pattern.label} across the ${ctx.room.title}!"
        } else {
            whisperForAction(chosen, ctx)
        }
        return TapBehaviourDecision(
            sequence = BehaviourSequence(
                title = chosen.title,
                steps = listOf(
                    BehaviourStep(
                        action = chosen,
                        whisper = whisper,
                        movementPattern = pattern,
                        tailPose = selectTailPoseForContext(ctx.mood, chosen, random),
                        sitStyle = pickSitStyle(ctx.mood, random)
                    )
                ),
                isRareSurprise = chosen.isSpecialReaction
            ),
            reactionBadge = whisper,
            affectionGain = coreOutcome.affectionGain + (if (chosen.isSpecialReaction) 3 else 0),
            bonusCoins = coreOutcome.bonusCoins,
            heartBurstCount = if (chosen.isSpecialReaction) 7 else coreOutcome.heartBurstCount,
            unlockedSticker = if (chosen == PetAction.GALAXY_PURR) CollectibleSticker.GALAXY_STAR_CHARM else coreOutcome.unlockedSticker,
            suggestedMoodShift = maybeShiftMood(ctx, chosen, random)
        )
    }

    /**
     * Autonomous decision brain called periodically when Furrballs is free to do whatever she pleases!
     */
    fun decideAutonomousAction(
        ctx: AutonomyContext,
        random: Random = Random.Default
    ): AutonomyDecision {
        // 1. Roll for a Rare World Visitor if none is currently active!
        if (!ctx.hasActiveRareEvent) {
            val rare = CutieKatProgression.rollRareWorldEvent(
                isNight = ctx.isWindowNight || ctx.weather == WorldWeather.FULL_MOON,
                weather = ctx.weather,
                room = ctx.room,
                roll = random.nextFloat()
            )
            if (rare != null) {
                val reactionAction = when (rare) {
                    RareWorldEvent.GOLDEN_BUTTERFLY -> PetAction.CHASE_BUTTERFLY
                    RareWorldEvent.GHOST_MOUSE -> PetAction.CURIOUS_LOOK
                    RareWorldEvent.RAIN_WINDOW_WATCH ->
                        if (ctx.room == HouseRoom.OUTDOOR_CATIO) PetAction.WATCH_RAIN else PetAction.WINDOW_GAZE
                    RareWorldEvent.FULL_MOON_ZOOMIES -> PetAction.CURIOUS_LOOK
                    RareWorldEvent.STAR_VISITOR -> PetAction.WINDOW_GAZE
                }
                return AutonomyDecision.TriggerRareVisitor(
                    event = rare,
                    reactionSequence = BehaviourSequence(
                        title = rare.title,
                        steps = listOf(BehaviourStep(reactionAction, rare.bannerText)),
                        isRareSurprise = true
                    )
                )
            }
        }

        // 2. Roll 4-tier Rare Spontaneous Behaviour (10% Common Rare, 5% Uncommon Rare, 1% Epic Rare, 0.1% Legendary Rare!)
        val rareAutoStep = rollRareBehaviour(ctx, random.nextFloat(), random)
        if (rareAutoStep != null) {
            return AutonomyDecision.RunSequence(
                sequence = BehaviourSequence(
                    title = rareAutoStep.action.title,
                    steps = listOf(rareAutoStep),
                    isRareSurprise = true
                ),
                suggestedMoodShift = maybeShiftMood(ctx, rareAutoStep.action, random)
            )
        }

        val decisionRoll = random.nextFloat()

        // 3. 13% chance to spontaneously play Hide-and-Seek inside a real room object!
        if (decisionRoll < 0.13f) {
            return AutonomyDecision.StartHideAndSeek(
                whisper = "🔍 Feeling sneaky — hiding somewhere in the ${ctx.room.title}!"
            )
        }

        // 4. 20% chance to express one of the 8 distinct feline Movement Patterns!
        if (decisionRoll < 0.33f) {
            val pattern = pickMovementPattern(ctx, random)
            val tail = selectTailPoseForContext(ctx.mood, PetAction.WANDER_EXPLORE, random)
            return AutonomyDecision.RunSequence(
                sequence = BehaviourSequence(
                    title = pattern.label,
                    steps = listOf(
                        BehaviourStep(
                            action = PetAction.WANDER_EXPLORE,
                            whisper = "🐾 ${pattern.label} around the ${ctx.room.title}...",
                            movementPattern = pattern,
                            tailPose = tail,
                            sitStyle = pickSitStyle(ctx.mood, random)
                        )
                    )
                ),
                suggestedMoodShift = maybeShiftMood(ctx, PetAction.WANDER_EXPLORE, random)
            )
        }

        // 4B. Dedicated autonomous Kitty Loaf (~13% when not just loafed)
        if (decisionRoll < 0.46f && PetAction.CAT_LOAF !in ctx.recentActions.takeLast(2)) {
            return AutonomyDecision.RunSequence(
                sequence = BehaviourSequence(
                    title = PetAction.CAT_LOAF.title,
                    steps = listOf(
                        BehaviourStep(
                            action = PetAction.CAT_LOAF,
                            whisper = whisperForAction(PetAction.CAT_LOAF, ctx),
                            tailPose = CatTailPose.WRAPPED,
                            sitStyle = CatSitStyle.CAT_LOAF
                        )
                    )
                ),
                suggestedMoodShift = maybeShiftMood(ctx, PetAction.CAT_LOAF, random)
            )
        }

        // 5. 32% chance to run a flowing 2-to-3 step organic Behaviour Chain!
        if (decisionRoll < 0.78f) {
            val seq = buildBehaviourSequence(ctx, random, allowThreeStep = true)
            return AutonomyDecision.RunSequence(
                sequence = seq,
                suggestedMoodShift = maybeShiftMood(ctx, seq.steps.lastOrNull()?.action, random)
            )
        }

        // 6. Otherwise pick a single rich context-aware autonomous activity (never locked care or Legendary-only)
        val autonomousPool = PetAction.entries.filter {
            it !in lockedCareSet &&
                it != PetAction.LEGENDARY_FLOAT_PURR &&
                it != PetAction.LEGENDARY_VICTORY_DANCE &&
                it != PetAction.LEGENDARY_ZEN_BLOSSOM
        }
        val chosen = pickWeightedAction(autonomousPool, ctx, random)
        val chosenPattern = if (chosen == PetAction.WANDER_EXPLORE) pickMovementPattern(ctx, random) else null
        return AutonomyDecision.RunSequence(
            sequence = BehaviourSequence(
                title = chosen.title,
                steps = listOf(
                    BehaviourStep(
                        action = chosen,
                        whisper = if (chosenPattern != null) "🐾 ${chosenPattern.label} around the ${ctx.room.title}..." else whisperForAction(chosen, ctx),
                        movementPattern = chosenPattern,
                        tailPose = selectTailPoseForContext(ctx.mood, chosen, random),
                        sitStyle = pickSitStyle(ctx.mood, random)
                    )
                ),
                isRareSurprise = chosen.isSpecialReaction
            ),
            suggestedMoodShift = maybeShiftMood(ctx, chosen, random)
        )
    }

    /**
     * Immediate charming reaction when the player changes the environment (lamp, window, weather, room, outfit).
     */
    fun reactToEnvironmentChange(
        cue: EnvironmentalCue,
        ctx: AutonomyContext,
        random: Random = Random.Default
    ): BehaviourSequence? {
        // React naturally most of the time, occasionally just watching calmly like a real cat
        if (cue != EnvironmentalCue.RAIN_STARTED &&
            cue != EnvironmentalCue.FULL_MOON_ROSE &&
            cue != EnvironmentalCue.EQUIPPED_OUTFIT &&
            random.nextFloat() < 0.25f
        ) {
            return null
        }

        return when (cue) {
            EnvironmentalCue.LAMP_OFF -> BehaviourSequence(
                title = "Dim Light Curiosity",
                steps = listOf(
                    BehaviourStep(
                        if (ctx.isNightAtmosphere) PetAction.CHASE_SHADOW else PetAction.CURIOUS_LOOK,
                        "🌙 Pupils went big & round as the lamp clicked off!"
                    )
                )
            )
            EnvironmentalCue.LAMP_ON -> BehaviourSequence(
                title = "Warm Glow",
                steps = listOf(
                    BehaviourStep(PetAction.CURIOUS_LOOK, "💡 Blinked warmly in the golden lamp glow!")
                )
            )
            EnvironmentalCue.NIGHT_FELL -> BehaviourSequence(
                title = "Starlit Night",
                steps = listOf(
                    BehaviourStep(PetAction.WINDOW_GAZE, "🌃 Watching the first evening stars twinkle outside...")
                )
            )
            EnvironmentalCue.MORNING_BROKE -> BehaviourSequence(
                title = "Morning Greet",
                steps = listOf(
                    BehaviourStep(PetAction.ROYAL_STRETCH, "☀️ Stretching tall to welcome the morning sun!"),
                    BehaviourStep(PetAction.MEOW, "🎵 A bright morning chirp!")
                )
            )
            EnvironmentalCue.RAIN_STARTED -> BehaviourSequence(
                title = "Soft Kyoto Rain",
                steps = listOf(
                    BehaviourStep(
                        if (ctx.room == HouseRoom.OUTDOOR_CATIO) PetAction.WATCH_RAIN else PetAction.WINDOW_GAZE,
                        if (ctx.room == HouseRoom.OUTDOOR_CATIO) {
                            "🌧️ Ears perked up — chasing soft raindrops in the Catio!"
                        } else {
                            "🌧️ Ears perked up — watching soft raindrops dance on the glass!"
                        }
                    )
                )
            )
            EnvironmentalCue.SUN_RETURNED -> BehaviourSequence(
                title = "Sunbeam Return",
                steps = listOf(
                    BehaviourStep(
                        if (ctx.room == HouseRoom.GARDEN_SUNROOM || ctx.room == HouseRoom.OUTDOOR_CATIO) {
                            PetAction.CHASE_BUTTERFLY
                        } else {
                            PetAction.ROLL
                        },
                        "☀️ Soaking up the fresh warm sunbeams!"
                    )
                )
            )
            EnvironmentalCue.FULL_MOON_ROSE -> BehaviourSequence(
                title = "Full Moon Energy",
                steps = listOf(
                    BehaviourStep(PetAction.CURIOUS_LOOK, "🌕 Eyes shimmering in silver Full Moon light!"),
                    BehaviourStep(PetAction.RAINBOW_ZOOMIES, "🌈 Full Moon magic sparked sudden zoomies!")
                ),
                isRareSurprise = true
            )
            EnvironmentalCue.GOLDEN_HOUR_BEGAN -> BehaviourSequence(
                title = "Amber Sunset",
                steps = listOf(
                    BehaviourStep(PetAction.WINDOW_GAZE, "🌇 Admiring the amber Yanaka rooftops at sunset...")
                )
            )
            EnvironmentalCue.ENTERED_ROOM -> BehaviourSequence(
                title = "Room Exploration",
                steps = listOf(
                    BehaviourStep(
                        if (ctx.room == HouseRoom.OUTDOOR_CATIO) PetAction.WINDOW_GAZE else PetAction.INVESTIGATE_FURNITURE,
                        "🐾 Exploring every cozy corner of the ${ctx.room.title}!"
                    )
                )
            )
            EnvironmentalCue.EQUIPPED_OUTFIT -> {
                val pose = when (ctx.equippedAccessory) {
                    CatAccessory.KING_CROWN -> PetAction.ROYAL_STRETCH
                    CatAccessory.STARLIGHT_SCARF -> PetAction.GALAXY_PURR
                    CatAccessory.SAKURA_RIBBON -> PetAction.PURR
                    CatAccessory.PIRATE_HAT -> PetAction.WAIT_AND_POUNCE
                    CatAccessory.NONE -> PetAction.GROOM_PAW
                }
                BehaviourSequence(
                    title = "Showing Off Outfit",
                    steps = listOf(BehaviourStep(pose, "${ctx.equippedAccessory.emoji} Strutting proudly in ${ctx.equippedAccessory.title}!"))
                )
            }
        }
    }

    /**
     * Occasionally shifts Furrballs' live mood organically based on what just happened.
     */
    fun maybeShiftMood(
        ctx: AutonomyContext,
        recentAction: PetAction?,
        random: Random = Random.Default
    ): CatMood? {
        if (random.nextFloat() >= 0.18f) return null
        val candidate = when {
            recentAction == PetAction.SLEEP_NAP || recentAction == PetAction.LAP_NAP ->
                if (random.nextBoolean()) CatMood.HAPPY else CatMood.CURIOUS
            recentAction == PetAction.ULTRA_ZOOMIES || recentAction == PetAction.RAINBOW_ZOOMIES ->
                if (random.nextBoolean()) CatMood.MISCHIEVOUS else CatMood.SLEEPY
            ctx.equippedAccessory == CatAccessory.KING_CROWN -> CatMood.ROYAL
            ctx.weather == WorldWeather.GENTLE_RAIN -> CatMood.SLEEPY
            ctx.weather == WorldWeather.FULL_MOON -> CatMood.MISCHIEVOUS
            recentAction == PetAction.CURIOUS_LOOK || recentAction == PetAction.WINDOW_GAZE -> CatMood.CURIOUS
            else -> CatMood.entries[random.nextInt(CatMood.entries.size)]
        }
        return if (candidate != ctx.mood) candidate else null
    }

    /**
     * Expressive, heartwarming story whispers that convey personality without robotic UI text.
     */
    fun whisperForAction(action: PetAction, ctx: AutonomyContext): String = when (action) {
        PetAction.GROOM_PAW -> "🧼 Gently licking a fluffy paw & tidying ears..."
        PetAction.CURIOUS_LOOK -> "👀 Head tilted — listening closely with perked ears!"
        PetAction.WINDOW_GAZE -> when {
            ctx.room == HouseRoom.OUTDOOR_CATIO -> "🐦 Watching the little songbird perch on the cedar beam..."
            ctx.weather == WorldWeather.GENTLE_RAIN -> "🌧️ Watching quiet raindrops race down the windowpane..."
            ctx.isNightAtmosphere -> "🌌 Gazing out at glowing Cat City windows under the stars..."
            else -> "🪟 Watching clouds drift across the Japanese rooftops..."
        }
        PetAction.INVESTIGATE_FURNITURE -> "🐾 Sniffing around the ${ctx.room.title} with curious whiskers!"
        PetAction.CHASE_BUTTERFLY -> "🦋 Fluttering after a delicate sunlit butterfly!"
        PetAction.LEAD_PLAYER -> "💛 Chirped & trotted ahead — wants you to explore with her!"
        PetAction.GO_HIDE_BURST -> "🫣 Sneaking off behind furniture... wait for it!"
        PetAction.WAIT_AND_POUNCE -> "🐆 Wiggling low in ambush... pounce!"
        PetAction.PURR -> "💕 Rumbling with warm, contented purrs..."
        PetAction.ROLL -> "🔄 Flopped over showing a super fluffy belly!"
        PetAction.BELLY_RUB -> "🐾 Paws curled up happily for cozy belly scritches!"
        PetAction.KNEADING -> "🍞 Kneading soft rhythmic kitty biscuits..."
        PetAction.RUB_WHISKERS -> "✨ Sweet affectionate head bump!"
        PetAction.MEOW -> "🎵 Offered a tiny musical meow just for you!"
        PetAction.JUMPING_AROUND -> "⚡ Sudden joyful hops across the rug!"
        PetAction.ULTRA_ZOOMIES -> "🌪️ Unstoppable fuzzy tornado zoomies!"
        PetAction.CATCH_BALL -> "🧶 Batting & chasing the woolen yarn ball!"
        PetAction.FEATHER_WAND -> "🪶 Leaping high for the fluttering feather!"
        PetAction.CHASE_LASER -> "🔴 Pouncing wildly after a dancing spark!"
        PetAction.CHASE_SHADOW -> "👤🐾 Stalking mysterious moving shadows!"
        PetAction.CARDBOARD_BOX -> "📦 Hopped into the cozy cardboard box!"
        PetAction.KNOCK_WATER_CUP -> "🥛 Mischievous little paw tapped the water cup..."
        PetAction.SCRATCH_WALL -> "🌴 Enjoying a hearty claw-sharpening scratch!"
        PetAction.CLIMB_WALL -> "🧗 Scaling the cat tree to inspect the top perch!"
        PetAction.CATIO_TUBE -> "🪵 Strolling proudly across the Outdoor Catio skyway pipe!"
        PetAction.SLEEP_NAP -> "😴 Curled up into a peaceful warm cat nap..."
        PetAction.ROYAL_STRETCH -> "👑 One majestic golden-sunbeam stretch!"
        PetAction.GALAXY_PURR -> "🌌 Purring softly in shimmering stardust..."
        PetAction.LAP_NAP -> "❤️ Curled up snugly for a cozy lap cuddle..."
        PetAction.WATCH_RAIN -> "💧 Playfully swatting at tumbling raindrops!"
        PetAction.BRING_GIFT -> "🌸 Brought you a hand-picked sakura keepsake!"
        PetAction.MOONWALK -> "🕺 Smoothly moonwalking across the floor?!"
        PetAction.RAINBOW_ZOOMIES -> "🌈 Zooming in a dazzling rainbow blur!"
        PetAction.FEED_MILK -> "🍼 Lapping up creamy warm milk..."
        PetAction.FEED_FISH -> "🐟 Munching happily on fresh fish..."
        PetAction.TOILET_BREAK -> "🚽 Taking a tidy litter box break..."
        PetAction.SHOWER_BREAK -> "🛁 Splashing in a warm bubble bath..."
        PetAction.WANDER_EXPLORE -> "🐾 Exploring around the ${ctx.room.title} at her own pace..."
        PetAction.LOOK_BEHIND -> "👀 Glanced back over her shoulder — did her tail just move?!"
        PetAction.PAW_AIR -> "✨ Batting playfully at dancing dust motes in mid-air!"
        PetAction.STARE_AT_NOTHING -> "😳 Staring intently at an empty corner... totally saw a greeble!"
        PetAction.SIT_AND_WATCH -> "🐱 Settled into a cozy kitty sit, peacefully watching the room..."
        PetAction.CAT_LOAF -> "🍞 Tucked all four paws neatly underneath into an extra-fluffy kitty loaf..."
        PetAction.PLAY_BOW -> "🎀 Dropped into an adorable play bow with wagging puff tail!"
        PetAction.SUDDEN_STRETCH -> "🌟 Big sudden full-body yoga stretch!"
        PetAction.BIG_YAWN -> "🥱 Released a huge, squeaky adorable kitty yawn!"
        PetAction.TAIL_CHASE -> "🌀 Spinning in dizzy circles chasing her own fluffy tail!"
        PetAction.SIDE_FLOP -> "💤 Dramatic comedic flop onto her side!"
        PetAction.EXCITED_HOP -> "🐇 Springy little bunny-hops of pure joy!"
        PetAction.CIRCLE_SPIN -> "💫 Dazzling twirling pirouette across the rug!"
        PetAction.FUNNY_SLEEP_POSE -> "🙃 Flopped belly-up with all four paws in the air snoozing!"
        PetAction.LEGENDARY_FLOAT_PURR -> "✨ A magical Ghibli breeze lifted her off the floor in golden stardust!"
        PetAction.LEGENDARY_VICTORY_DANCE -> "🎉 Ultra-rare celebratory kitty dance!"
        PetAction.LEGENDARY_ZEN_BLOSSOM -> "🌸 A drifting sakura blossom landed right on her tiny pink nose!"
    }
}

package com.example.catgames

import java.math.BigDecimal
import java.math.BigInteger
import java.math.RoundingMode
import java.util.Locale

data class CatDoublerState(
    val tapCount: Int = 0,
    val catCount: BigInteger = BigInteger.ONE,
    val catSizeDp: Float = INITIAL_CAT_SIZE_DP
) {
    /**
     * Single tap: Doubles the number of cats and halves their size.
     */
    fun onCatTapped(): CatDoublerState {
        return CatDoublerState(
            tapCount = tapCount + 1,
            catCount = catCount.multiply(TWO),
            catSizeDp = catSizeDp / 2f
        )
    }

    /**
     * Double tap: Divides the number of cats by 2 and doubles their size back (down to a minimum of 1 cat).
     */
    fun onCatDoubleTapped(): CatDoublerState {
        if (tapCount <= 0) return this
        val newTapCount = tapCount - 1
        return CatDoublerState(
            tapCount = newTapCount,
            catCount = catCount.divide(TWO).max(BigInteger.ONE),
            catSizeDp = (catSizeDp * 2f).coerceAtMost(INITIAL_CAT_SIZE_DP)
        )
    }

    /**
     * Visual size in Dp used for rendering, keeping a tiny floor so cats remain visible
     * after many halvings.
     */
    val renderSizeDp: Float
        get() = catSizeDp.coerceAtLeast(MIN_RENDER_CAT_SIZE_DP)

    /**
     * Formats the cat count using compact notation (k, m, b, t, etc.) so the counter stays small and readable.
     */
    fun formattedCount(locale: Locale = Locale.US): String {
        return formatCompactNumber(catCount, locale)
    }

    companion object {
        const val INITIAL_CAT_SIZE_DP = 256f
        const val MIN_RENDER_CAT_SIZE_DP = 4f
        const val MAX_RENDERED_CATS = 4096

        private val TWO = BigInteger.valueOf(2L)
        private val THOUSAND = BigInteger.valueOf(1_000L)
        private val SUFFIXES = listOf("", "k", "m", "b", "t", "qa", "qi", "sx", "sp", "oc", "no", "dc")

        fun formatCompactNumber(value: BigInteger, locale: Locale = Locale.US): String {
            if (value < THOUSAND) {
                return value.toString()
            }

            var dec = BigDecimal(value)
            val thousandDec = BigDecimal(1000)
            var suffixIndex = 0

            while (dec >= thousandDec && suffixIndex < SUFFIXES.lastIndex) {
                dec = dec.divide(thousandDec, 4, RoundingMode.HALF_UP)
                suffixIndex++
            }

            if (dec >= thousandDec) {
                val str = value.toString()
                val exponent = str.length - 1
                val lead = "${str[0]}.${str.substring(1, minOf(3, str.length))}"
                return "${lead}e$exponent"
            }

            val scale = when {
                dec >= BigDecimal(100) -> 0
                dec >= BigDecimal(10) -> 1
                else -> 2
            }

            val rounded = dec.setScale(scale, RoundingMode.DOWN).stripTrailingZeros()
            return String.format(locale, "%s%s", rounded.toPlainString(), SUFFIXES[suffixIndex])
        }
    }
}

/**
 * All interactive actions the cat can perform in Pet Mode.
 */
enum class PetAction(
    val title: String,
    val emoji: String,
    val statusBubble: String,
    val durationMs: Int,
    val isTapBehavior: Boolean,
    val isSpecialReaction: Boolean = false,
    val isCareAction: Boolean = false
) {
    // 10 Random Tap Behaviors (extended durations so every activity lasts longer)
    ROLL(
        title = "Roll",
        emoji = "🔄",
        statusBubble = "",
        durationMs = 3200,
        isTapBehavior = true
    ),
    PURR(
        title = "Purr",
        emoji = "💕",
        statusBubble = "",
        durationMs = 3400,
        isTapBehavior = true
    ),
    MEOW(
        title = "Meow",
        emoji = "🎵",
        statusBubble = "",
        durationMs = 2800,
        isTapBehavior = true
    ),
    BELLY_RUB(
        title = "Belly Rub",
        emoji = "🐾",
        statusBubble = "",
        durationMs = 3500,
        isTapBehavior = true
    ),
    RUB_WHISKERS(
        title = "Whiskers",
        emoji = "✨",
        statusBubble = "",
        durationMs = 3200,
        isTapBehavior = true
    ),
    KNEADING(
        title = "Kneading",
        emoji = "🍞",
        statusBubble = "",
        durationMs = 3500,
        isTapBehavior = true
    ),
    JUMPING_AROUND(
        title = "Zoomies",
        emoji = "⚡",
        statusBubble = "",
        durationMs = 3500,
        isTapBehavior = true
    ),
    ULTRA_ZOOMIES(
        title = "Ultra Zoomies",
        emoji = "🌪️",
        statusBubble = "",
        durationMs = 4800,
        isTapBehavior = true
    ),
    CATCH_BALL(
        title = "Wool Ball",
        emoji = "🧶",
        statusBubble = "",
        durationMs = 3800,
        isTapBehavior = true
    ),
    SCRATCH_WALL(
        title = "Scratch Post",
        emoji = "🌴",
        statusBubble = "",
        durationMs = 3500,
        isTapBehavior = true
    ),
    CLIMB_WALL(
        title = "Climb Tree",
        emoji = "🧗",
        statusBubble = "",
        durationMs = 4000,
        isTapBehavior = true
    ),

    // 5 Care Actions (Milk, Fish, Toilet, Shower, & Cat Nap)
    FEED_MILK(
        title = "Milk",
        emoji = "🍼",
        statusBubble = "",
        durationMs = 3600,
        isTapBehavior = false,
        isCareAction = true
    ),
    FEED_FISH(
        title = "Fish",
        emoji = "🐟",
        statusBubble = "",
        durationMs = 3600,
        isTapBehavior = false,
        isCareAction = true
    ),
    TOILET_BREAK(
        title = "Toilet",
        emoji = "🚽",
        statusBubble = "",
        durationMs = 3800,
        isTapBehavior = false,
        isCareAction = true
    ),
    SHOWER_BREAK(
        title = "Shower",
        emoji = "🛁",
        statusBubble = "",
        durationMs = 5600,
        isTapBehavior = false,
        isCareAction = true
    ),

    // Bonus Interactive Play Toys & Mischief
    CARDBOARD_BOX(
        title = "Box Train",
        emoji = "📦",
        statusBubble = "",
        durationMs = 5500,
        isTapBehavior = true
    ),
    KNOCK_WATER_CUP(
        title = "Knock Cup",
        emoji = "🥛",
        statusBubble = "",
        durationMs = 3800,
        isTapBehavior = true
    ),
    CHASE_LASER(
        title = "Laser Dot",
        emoji = "🔴",
        statusBubble = "",
        durationMs = 3500,
        isTapBehavior = true
    ),
    FEATHER_WAND(
        title = "Feather Play & Bite",
        emoji = "🪶",
        statusBubble = "",
        durationMs = 3800,
        isTapBehavior = true
    ),
    CHASE_SHADOW(
        title = "Chase Shadow",
        emoji = "👤🐾",
        statusBubble = "",
        durationMs = 4200,
        isTapBehavior = true
    ),
    SLEEP_NAP(
        title = "Cat Nap",
        emoji = "😴",
        statusBubble = "",
        durationMs = 4400,
        isTapBehavior = false,
        isCareAction = true
    ),
    CATIO_TUBE(
        title = "Tower & Tube",
        emoji = "🪵",
        statusBubble = "",
        durationMs = 5400,
        isTapBehavior = true
    ),
    WAIT_AND_POUNCE(
        title = "Wait & Pounce",
        emoji = "🐆",
        statusBubble = "",
        durationMs = 4400,
        isTapBehavior = true
    ),
    GO_HIDE_BURST(
        title = "Go, Hide & Burst",
        emoji = "🫣",
        statusBubble = "",
        durationMs = 6200,
        isTapBehavior = true
    ),

    // Expressive Autonomous, Curiosity & Affection Behaviours
    GROOM_PAW(
        title = "Grooming",
        emoji = "🧼",
        statusBubble = "",
        durationMs = 3600,
        isTapBehavior = true
    ),
    CURIOUS_LOOK(
        title = "Look Around",
        emoji = "👀",
        statusBubble = "",
        durationMs = 3200,
        isTapBehavior = true
    ),
    WINDOW_GAZE(
        title = "Window Gaze",
        emoji = "🪟",
        statusBubble = "",
        durationMs = 4200,
        isTapBehavior = true
    ),
    INVESTIGATE_FURNITURE(
        title = "Explore Spot",
        emoji = "🐾",
        statusBubble = "",
        durationMs = 3800,
        isTapBehavior = true
    ),
    CHASE_BUTTERFLY(
        title = "Follow Butterfly",
        emoji = "🦋",
        statusBubble = "",
        durationMs = 4000,
        isTapBehavior = true
    ),
    LEAD_PLAYER(
        title = "Follow Me!",
        emoji = "💛",
        statusBubble = "",
        durationMs = 3600,
        isTapBehavior = true
    ),

    // Spontaneous Movement, Body Language & Random Living Behaviours
    WANDER_EXPLORE(
        title = "Room Wander",
        emoji = "🐾",
        statusBubble = "",
        durationMs = 4600,
        isTapBehavior = true
    ),
    LOOK_BEHIND(
        title = "Look Behind",
        emoji = "👀",
        statusBubble = "",
        durationMs = 3000,
        isTapBehavior = true
    ),
    PAW_AIR(
        title = "Paw the Air",
        emoji = "✨",
        statusBubble = "",
        durationMs = 3400,
        isTapBehavior = true
    ),
    STARE_AT_NOTHING(
        title = "Greeble Stare",
        emoji = "😳",
        statusBubble = "",
        durationMs = 3800,
        isTapBehavior = true
    ),
    SIT_AND_WATCH(
        title = "Cozy Watch",
        emoji = "🐱",
        statusBubble = "",
        durationMs = 4200,
        isTapBehavior = true
    ),
    CAT_LOAF(
        title = "Kitty Loaf",
        emoji = "🍞",
        statusBubble = "",
        durationMs = 7200,
        isTapBehavior = true
    ),

    // Rare Behaviour Animations (Common Rare 10%, Uncommon Rare 5%, Epic Rare 1%, Legendary Rare 0.1%)
    PLAY_BOW(
        title = "Play Bow",
        emoji = "🎀",
        statusBubble = "",
        durationMs = 3400,
        isTapBehavior = true
    ),
    SUDDEN_STRETCH(
        title = "Sudden Stretch",
        emoji = "🌟",
        statusBubble = "",
        durationMs = 3600,
        isTapBehavior = true
    ),
    BIG_YAWN(
        title = "Big Yawn",
        emoji = "🥱",
        statusBubble = "",
        durationMs = 3400,
        isTapBehavior = true
    ),
    TAIL_CHASE(
        title = "Tail Chase",
        emoji = "🌀",
        statusBubble = "",
        durationMs = 4000,
        isTapBehavior = true
    ),
    SIDE_FLOP(
        title = "Side Flop",
        emoji = "💤",
        statusBubble = "",
        durationMs = 4000,
        isTapBehavior = true
    ),
    EXCITED_HOP(
        title = "Excited Hops",
        emoji = "🐇",
        statusBubble = "",
        durationMs = 3600,
        isTapBehavior = true
    ),
    CIRCLE_SPIN(
        title = "Joyful Pirouette",
        emoji = "💫",
        statusBubble = "",
        durationMs = 3800,
        isTapBehavior = false,
        isSpecialReaction = true
    ),
    FUNNY_SLEEP_POSE(
        title = "Belly-Up Snooze",
        emoji = "🙃",
        statusBubble = "",
        durationMs = 4800,
        isTapBehavior = false,
        isSpecialReaction = true
    ),
    LEGENDARY_FLOAT_PURR(
        title = "Spirit Breeze Float",
        emoji = "✨",
        statusBubble = "",
        durationMs = 4800,
        isTapBehavior = false,
        isSpecialReaction = true
    ),
    LEGENDARY_VICTORY_DANCE(
        title = "Celebration Dance",
        emoji = "🎉",
        statusBubble = "",
        durationMs = 4400,
        isTapBehavior = false,
        isSpecialReaction = true
    ),
    LEGENDARY_ZEN_BLOSSOM(
        title = "Blossom on Nose",
        emoji = "🌸",
        statusBubble = "",
        durationMs = 5200,
        isTapBehavior = false,
        isSpecialReaction = true
    ),

    // Rare, Secret & "Aww" Discovery Animations
    MOONWALK(
        title = "Moonwalk",
        emoji = "🕺",
        statusBubble = "",
        durationMs = 4200,
        isTapBehavior = false,
        isSpecialReaction = true
    ),
    RAINBOW_ZOOMIES(
        title = "Rainbow Zoomies",
        emoji = "🌈",
        statusBubble = "",
        durationMs = 4600,
        isTapBehavior = false,
        isSpecialReaction = true
    ),
    ROYAL_STRETCH(
        title = "Royal Stretch",
        emoji = "👑",
        statusBubble = "",
        durationMs = 3800,
        isTapBehavior = false,
        isSpecialReaction = true
    ),
    GALAXY_PURR(
        title = "Galaxy Purr",
        emoji = "🌌",
        statusBubble = "",
        durationMs = 4200,
        isTapBehavior = false,
        isSpecialReaction = true
    ),
    LAP_NAP(
        title = "Lap Nap",
        emoji = "❤️",
        statusBubble = "",
        durationMs = 4800,
        isTapBehavior = false,
        isSpecialReaction = true
    ),
    WATCH_RAIN(
        title = "Chase Raindrops",
        emoji = "💧",
        statusBubble = "",
        durationMs = 4200,
        isTapBehavior = false,
        isSpecialReaction = true
    ),
    BRING_GIFT(
        title = "Bring Gift",
        emoji = "🌸",
        statusBubble = "",
        durationMs = 3800,
        isTapBehavior = false,
        isSpecialReaction = true
    );

    /**
     * Activities during which the cat is busy and must not be moved, dragged, commanded, or interrupted.
     */
    val isLockedActivity: Boolean
        get() = this == SHOWER_BREAK || this == FEED_FISH || this == FEED_MILK || this == TOILET_BREAK

    val busyLabel: String
        get() = when (this) {
            SHOWER_BREAK -> "Showering"
            FEED_FISH -> "Eating"
            FEED_MILK -> "Drinking"
            TOILET_BREAK -> "Pooping"
            SLEEP_NAP -> "Napping"
            CAT_LOAF -> "Loafing"
            else -> title
        }

    companion object {
        val careActions: List<PetAction> = entries.filter { it.isCareAction }
        val tapBehaviors: List<PetAction> = entries.filter { it.isTapBehavior }
        val specialReactions: List<PetAction> = entries.filter { it.isSpecialReaction }
    }
}

/**
 * Strict single-action lock ensuring Furrballs can only perform ONE activity at a time.
 * While any activity is active, all new player-triggered and autonomous requests are rejected
 * (never queued, stacked, restarted, or interrupted) until the active token completes fully.
 */
class CatActionLock {
    data class ActiveEntry(
        val token: Long,
        val actionId: String,
        val busyLabel: String,
        val isAutonomous: Boolean
    )

    private var nextToken: Long = 1L
    var active: ActiveEntry? = null
        private set

    val isBusy: Boolean
        get() = active != null

    /**
     * Attempts to acquire the exclusive action lock for [actionId].
     * Returns a unique token if acquired, or `null` if the cat is already busy.
     */
    fun tryStart(actionId: String, busyLabel: String, isAutonomous: Boolean = false): Long? {
        if (active != null) return null
        val token = nextToken++
        active = ActiveEntry(
            token = token,
            actionId = actionId,
            busyLabel = busyLabel,
            isAutonomous = isAutonomous
        )
        return token
    }

    /**
     * Releases the lock ONLY when [token] matches the currently active entry.
     * Returns `true` if released, `false` if [token] is stale or no action was active.
     */
    fun complete(token: Long): Boolean {
        val cur = active ?: return false
        if (cur.token != token) return false
        active = null
        return true
    }

    /**
     * Resets the lock ONLY on screen/mode teardown or explicit cleanup.
     */
    fun reset() {
        active = null
    }
}

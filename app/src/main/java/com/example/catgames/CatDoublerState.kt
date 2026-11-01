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
            catCount = catCount.multiply(BigInteger.TWO),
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
            catCount = catCount.divide(BigInteger.TWO).max(BigInteger.ONE),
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
    val isTapBehavior: Boolean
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

    // 4 Care Sub-Menu Actions
    FEED_MILK(
        title = "Milk",
        emoji = "🍼",
        statusBubble = "",
        durationMs = 3600,
        isTapBehavior = false
    ),
    FEED_FISH(
        title = "Fish",
        emoji = "🐟",
        statusBubble = "",
        durationMs = 3600,
        isTapBehavior = false
    ),
    TOILET_BREAK(
        title = "Toilet",
        emoji = "🚽",
        statusBubble = "",
        durationMs = 3800,
        isTapBehavior = false
    ),
    SHOWER_BREAK(
        title = "Shower",
        emoji = "🛁",
        statusBubble = "",
        durationMs = 5600,
        isTapBehavior = false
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
        durationMs = 4000,
        isTapBehavior = true
    );

    companion object {
        val tapBehaviors: List<PetAction> = entries.filter { it.isTapBehavior }
    }
}

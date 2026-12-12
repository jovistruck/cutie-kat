package com.example.catgames

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.tanh
import kotlin.random.Random

const val COZY_SAMPLE_RATE = 44_100
const val SOFT_PEAK_CEILING = 0.68f

/**
 * 2-pole Butterworth biquad low-pass filter that keeps synthesized sounds
 * warm, woody, and free of harsh or metallic upper harmonics.
 */
class WarmLowPassFilter(
    cutoffHz: Double,
    sampleRate: Int = COZY_SAMPLE_RATE,
    q: Double = 0.707
) {
    private val b0: Double
    private val b1: Double
    private val b2: Double
    private val a1: Double
    private val a2: Double
    private var x1 = 0.0
    private var x2 = 0.0
    private var y1 = 0.0
    private var y2 = 0.0

    init {
        val clamped = cutoffHz.coerceIn(20.0, sampleRate * 0.45)
        val omega = 2.0 * PI * clamped / sampleRate
        val sn = sin(omega)
        val cs = cos(omega)
        val alpha = sn / (2.0 * q.coerceAtLeast(0.1))
        val a0 = 1.0 + alpha
        b0 = ((1.0 - cs) * 0.5) / a0
        b1 = (1.0 - cs) / a0
        b2 = ((1.0 - cs) * 0.5) / a0
        a1 = (-2.0 * cs) / a0
        a2 = (1.0 - alpha) / a0
    }

    fun process(input: Double): Double {
        val y = b0 * input + b1 * x1 + b2 * x2 - a1 * y1 - a2 * y2
        x2 = x1
        x1 = input
        y2 = y1
        y1 = y
        return y
    }

    fun reset() {
        x1 = 0.0
        x2 = 0.0
        y1 = 0.0
        y2 = 0.0
    }
}

/**
 * 2-pole Butterworth biquad high-pass filter that eliminates sub-sonic rumble,
 * DC offset, and harsh low-frequency mechanical excursion on device speakers.
 */
class WarmHighPassFilter(
    cutoffHz: Double,
    sampleRate: Int = COZY_SAMPLE_RATE,
    q: Double = 0.707
) {
    private val b0: Double
    private val b1: Double
    private val b2: Double
    private val a1: Double
    private val a2: Double
    private var x1 = 0.0
    private var x2 = 0.0
    private var y1 = 0.0
    private var y2 = 0.0

    init {
        val clamped = cutoffHz.coerceIn(10.0, sampleRate * 0.45)
        val omega = 2.0 * PI * clamped / sampleRate
        val sn = sin(omega)
        val cs = cos(omega)
        val alpha = sn / (2.0 * q.coerceAtLeast(0.1))
        val a0 = 1.0 + alpha
        b0 = ((1.0 + cs) * 0.5) / a0
        b1 = -(1.0 + cs) / a0
        b2 = b0
        a1 = (-2.0 * cs) / a0
        a2 = (1.0 - alpha) / a0
    }

    fun process(input: Double): Double {
        val y = b0 * input + b1 * x1 + b2 * x2 - a1 * y1 - a2 * y2
        x2 = x1
        x1 = input
        y2 = y1
        y1 = y
        return y
    }

    fun reset() {
        x1 = 0.0
        x2 = 0.0
        y1 = 0.0
        y2 = 0.0
    }
}

/**
 * 2-pole constant-skirt-gain band-pass filter for organic paper rustles,
 * linen folds, fur strokes, wooden resonances, and gentle wind whooshes.
 */
class WarmBandPassFilter(
    centerHz: Double,
    q: Double,
    private val sampleRate: Int = COZY_SAMPLE_RATE
) {
    private var b0 = 0.0
    private var b1 = 0.0
    private var b2 = 0.0
    private var a1 = 0.0
    private var a2 = 0.0
    private var x1 = 0.0
    private var x2 = 0.0
    private var y1 = 0.0
    private var y2 = 0.0

    init {
        setCenter(centerHz, q)
    }

    fun setCenter(centerHz: Double, q: Double) {
        val clamped = centerHz.coerceIn(25.0, sampleRate * 0.45)
        val omega = 2.0 * PI * clamped / sampleRate
        val sn = sin(omega)
        val cs = cos(omega)
        val alpha = sn / (2.0 * q.coerceAtLeast(0.2))
        val a0 = 1.0 + alpha
        b0 = alpha / a0
        b1 = 0.0
        b2 = -alpha / a0
        a1 = (-2.0 * cs) / a0
        a2 = (1.0 - alpha) / a0
    }

    fun process(input: Double): Double {
        val y = b0 * input + b1 * x1 + b2 * x2 - a1 * y1 - a2 * y2
        x2 = x1
        x1 = input
        y2 = y1
        y1 = y
        return y
    }

    fun reset() {
        x1 = 0.0
        x2 = 0.0
        y1 = 0.0
        y2 = 0.0
    }
}

/**
 * Deterministic organic noise generator producing Paul Kellet 7-pole pink noise
 * and smooth brown noise for paper, fabric, rain, and wind textures.
 */
class OrganicNoiseGenerator(seed: Long) {
    private val rng = Random(seed)
    private var b0 = 0.0
    private var b1 = 0.0
    private var b2 = 0.0
    private var b3 = 0.0
    private var b4 = 0.0
    private var b5 = 0.0
    private var b6 = 0.0
    private var brown = 0.0

    fun nextWhite(): Double = rng.nextDouble() * 2.0 - 1.0

    fun nextPink(): Double {
        val white = nextWhite()
        b0 = 0.99886 * b0 + white * 0.0555179
        b1 = 0.99332 * b1 + white * 0.0750759
        b2 = 0.96900 * b2 + white * 0.1538520
        b3 = 0.86650 * b3 + white * 0.3104856
        b4 = 0.55000 * b4 + white * 0.5329522
        b5 = -0.7616 * b5 - white * 0.0168980
        val pink = b0 + b1 + b2 + b3 + b4 + b5 + b6 + white * 0.5362
        b6 = white * 0.115926
        return (pink * 0.11).coerceIn(-1.0, 1.0)
    }

    fun nextBrown(): Double {
        val white = nextWhite()
        brown = (brown + 0.02 * white) / 1.02
        return (brown * 3.5).coerceIn(-1.0, 1.0)
    }
}

enum class CozySoundPreset {
    BUTTON_TAP,
    SOFT_POP,
    SWITCH_TOGGLE,
    MENU_WHOOSH,
    JOURNAL_OPEN,
    JOURNAL_CLOSE,
    PAGE_TURN,
    REWARD_CHIME_A,
    REWARD_CHIME_B,
    REWARD_CHIME_C,
    SECRET_COMMON,
    SECRET_RARE,
    SECRET_LEGENDARY,
    SECRET_MYTHICAL,
    COLLECTABLE_UNLOCK,
    MILESTONE_BLOOM,
    DISH_CLINK,
    PET_BRUSH,
    BLANKET_RUSTLE,
    SLEEP_BREATH_SIGH,
    SOFT_BUBBLE_POP,
    CATIO_BREEZE_CHIME,
    WATER_DROPLET,
    SOFT_THUMP
}

enum class CatVocalMood {
    GREETING,
    HAPPY,
    CURIOUS,
    AFFECTIONATE,
    PLAYFUL,
    SLEEPY,
    CONTENT
}

enum class CatVocalVariant {
    SOFT_MEOW,
    GENTLE_CHIRP,
    HAPPY_TRILL,
    CONTENT_PURR_SIGH,
    SLEEPY_MURMUR,
    PLAYFUL_CHATTER
}

data class CatVocalSelection(
    val variant: CatVocalVariant,
    val pitch: Float,
    val speed: Float,
    val volume: Float,
    val maxDurationMs: Long
)

/**
 * Prevents repetitive meows and audio fatigue by enforcing a natural cooldown,
 * avoiding immediate variant repetition, and adding subtle pitch/volume life.
 */
class VocalVarietyScheduler(
    private val minCooldownMs: Long = 650L
) {
    private var lastVariant: CatVocalVariant? = null
    private var lastTriggeredMs: Long = Long.MIN_VALUE / 4

    @Synchronized
    fun selectNext(
        mood: CatVocalMood,
        nowMs: Long,
        force: Boolean = false,
        random: Random = Random.Default
    ): CatVocalSelection? {
        if (!force && lastTriggeredMs != Long.MIN_VALUE / 4 && (nowMs - lastTriggeredMs) < minCooldownMs) {
            return null
        }

        val candidates = when (mood) {
            CatVocalMood.GREETING -> listOf(
                CatVocalVariant.HAPPY_TRILL to 3.0f,
                CatVocalVariant.GENTLE_CHIRP to 2.6f,
                CatVocalVariant.SOFT_MEOW to 1.8f,
                CatVocalVariant.CONTENT_PURR_SIGH to 1.2f
            )
            CatVocalMood.HAPPY -> listOf(
                CatVocalVariant.HAPPY_TRILL to 3.0f,
                CatVocalVariant.GENTLE_CHIRP to 2.5f,
                CatVocalVariant.PLAYFUL_CHATTER to 1.8f,
                CatVocalVariant.SOFT_MEOW to 1.2f
            )
            CatVocalMood.CURIOUS -> listOf(
                CatVocalVariant.GENTLE_CHIRP to 3.2f,
                CatVocalVariant.PLAYFUL_CHATTER to 2.2f,
                CatVocalVariant.HAPPY_TRILL to 1.8f,
                CatVocalVariant.SOFT_MEOW to 1.0f
            )
            CatVocalMood.AFFECTIONATE -> listOf(
                CatVocalVariant.CONTENT_PURR_SIGH to 3.2f,
                CatVocalVariant.HAPPY_TRILL to 2.6f,
                CatVocalVariant.SLEEPY_MURMUR to 1.6f,
                CatVocalVariant.SOFT_MEOW to 1.0f
            )
            CatVocalMood.PLAYFUL -> listOf(
                CatVocalVariant.PLAYFUL_CHATTER to 3.0f,
                CatVocalVariant.GENTLE_CHIRP to 2.8f,
                CatVocalVariant.HAPPY_TRILL to 2.0f,
                CatVocalVariant.SOFT_MEOW to 1.1f
            )
            CatVocalMood.SLEEPY -> listOf(
                CatVocalVariant.SLEEPY_MURMUR to 3.6f,
                CatVocalVariant.CONTENT_PURR_SIGH to 2.8f,
                CatVocalVariant.GENTLE_CHIRP to 0.7f
            )
            CatVocalMood.CONTENT -> listOf(
                CatVocalVariant.CONTENT_PURR_SIGH to 2.8f,
                CatVocalVariant.GENTLE_CHIRP to 2.4f,
                CatVocalVariant.HAPPY_TRILL to 2.2f,
                CatVocalVariant.SLEEPY_MURMUR to 1.4f,
                CatVocalVariant.SOFT_MEOW to 1.0f
            )
        }

        val filtered = if (candidates.size >= 2 && lastVariant != null) {
            candidates.filter { it.first != lastVariant }.ifEmpty { candidates }
        } else {
            candidates
        }

        val totalWeight = filtered.sumOf { it.second.toDouble() }.toFloat()
        var target = random.nextFloat() * totalWeight
        var chosen = filtered.last().first
        for ((variant, weight) in filtered) {
            target -= weight
            if (target <= 0f) {
                chosen = variant
                break
            }
        }

        lastVariant = chosen
        lastTriggeredMs = nowMs

        fun jitter(min: Float, max: Float): Float = min + random.nextFloat() * (max - min)

        return when (chosen) {
            CatVocalVariant.SOFT_MEOW -> CatVocalSelection(
                variant = chosen,
                pitch = jitter(0.95f, 1.08f),
                speed = jitter(0.96f, 1.04f),
                volume = jitter(0.11f, 0.15f),
                maxDurationMs = 1150L
            )
            CatVocalVariant.GENTLE_CHIRP -> CatVocalSelection(
                variant = chosen,
                pitch = jitter(0.94f, 1.10f),
                speed = jitter(0.96f, 1.06f),
                volume = jitter(0.12f, 0.16f),
                maxDurationMs = 950L
            )
            CatVocalVariant.HAPPY_TRILL -> CatVocalSelection(
                variant = chosen,
                pitch = jitter(1.02f, 1.13f),
                speed = jitter(1.00f, 1.08f),
                volume = jitter(0.12f, 0.16f),
                maxDurationMs = 1050L
            )
            CatVocalVariant.CONTENT_PURR_SIGH -> CatVocalSelection(
                variant = chosen,
                pitch = jitter(0.92f, 1.02f),
                speed = jitter(0.94f, 1.02f),
                volume = jitter(0.10f, 0.14f),
                maxDurationMs = 1400L
            )
            CatVocalVariant.SLEEPY_MURMUR -> CatVocalSelection(
                variant = chosen,
                pitch = jitter(0.86f, 0.96f),
                speed = jitter(0.88f, 0.96f),
                volume = jitter(0.08f, 0.12f),
                maxDurationMs = 1350L
            )
            CatVocalVariant.PLAYFUL_CHATTER -> CatVocalSelection(
                variant = chosen,
                pitch = jitter(1.04f, 1.14f),
                speed = jitter(1.04f, 1.12f),
                volume = jitter(0.12f, 0.16f),
                maxDurationMs = 900L
            )
        }
    }

    @Synchronized
    fun reset() {
        lastVariant = null
        lastTriggeredMs = Long.MIN_VALUE / 4
    }
}

/**
 * Pure-Kotlin acoustic DSP synthesizer producing warm wooden taps, soft felt pops,
 * linen/paper journal turns, delicate chimes, and soothing nature/sleep accents.
 */
object CozyAudioSynthesizer {

    fun synthesize(preset: CozySoundPreset, seed: Long = preset.ordinal.toLong() + 17L): ShortArray {
        val floats = synthesizeFloat(preset, seed)
        return ShortArray(floats.size) { i ->
            (floats[i].coerceIn(-1f, 1f) * 32767f).toInt().toShort()
        }
    }

    fun synthesizeFloat(preset: CozySoundPreset, seed: Long = preset.ordinal.toLong() + 17L): FloatArray {
        return when (preset) {
            CozySoundPreset.BUTTON_TAP -> buildWoodTap(seed, f0 = 365.0, durationMs = 68.0, peak = 0.22f)
            CozySoundPreset.SOFT_POP -> buildSoftPop(fStart = 295.0, fEnd = 465.0, durationMs = 60.0, peak = 0.20f)
            CozySoundPreset.SWITCH_TOGGLE -> buildSwitchToggle(seed)
            CozySoundPreset.MENU_WHOOSH -> buildMenuWhoosh(seed)
            CozySoundPreset.JOURNAL_OPEN -> buildJournalOpen(seed)
            CozySoundPreset.JOURNAL_CLOSE -> buildJournalClose(seed)
            CozySoundPreset.PAGE_TURN -> buildPageTurn(seed)
            CozySoundPreset.REWARD_CHIME_A -> buildChimeArpeggio(
                notesHz = doubleArrayOf(587.33, 880.00, 1174.66), // D5 A5 D6
                stepMs = 78.0,
                tailMs = 620.0,
                targetPeak = 0.30f,
                cutoffHz = 3600.0,
                seed = seed
            )
            CozySoundPreset.REWARD_CHIME_B -> buildChimeArpeggio(
                notesHz = doubleArrayOf(698.46, 1046.50, 1567.98), // F5 C6 G6
                stepMs = 75.0,
                tailMs = 630.0,
                targetPeak = 0.30f,
                cutoffHz = 3600.0,
                seed = seed
            )
            CozySoundPreset.REWARD_CHIME_C -> buildChimeArpeggio(
                notesHz = doubleArrayOf(659.25, 987.77, 1318.51), // E5 B5 E6
                stepMs = 80.0,
                tailMs = 620.0,
                targetPeak = 0.30f,
                cutoffHz = 3600.0,
                seed = seed
            )
            CozySoundPreset.SECRET_COMMON -> buildChimeArpeggio(
                notesHz = doubleArrayOf(523.25, 659.25, 783.99, 987.77), // C5 E5 G5 B5
                stepMs = 110.0,
                tailMs = 820.0,
                targetPeak = 0.44f,
                cutoffHz = 3800.0,
                seed = seed
            )
            CozySoundPreset.SECRET_RARE -> buildSecretLayered(
                notesHz = doubleArrayOf(587.33, 739.99, 880.00, 1108.73, 1318.51), // D5 F#5 A5 C#6 E6
                padHz = doubleArrayOf(293.66, 440.00),
                stepMs = 115.0,
                durationMs = 1520.0,
                targetPeak = 0.48f,
                seed = seed
            )
            CozySoundPreset.SECRET_LEGENDARY -> buildSecretLayered(
                notesHz = doubleArrayOf(392.00, 493.88, 587.33, 739.99, 880.00, 1174.66), // G4 B4 D5 F#5 A5 D6
                padHz = doubleArrayOf(196.00, 293.66, 493.88),
                stepMs = 125.0,
                durationMs = 2020.0,
                targetPeak = 0.54f,
                seed = seed
            )
            CozySoundPreset.SECRET_MYTHICAL -> buildSecretLayered(
                notesHz = doubleArrayOf(349.23, 440.00, 523.25, 659.25, 783.99, 987.77, 1174.66), // F4..D6
                padHz = doubleArrayOf(174.61, 261.63, 392.00, 523.25),
                stepMs = 132.0,
                durationMs = 2420.0,
                targetPeak = 0.58f,
                seed = seed
            )
            CozySoundPreset.COLLECTABLE_UNLOCK -> buildSecretLayered(
                notesHz = doubleArrayOf(659.25, 830.61, 987.77, 1318.51), // E5 G#5 B5 E6
                padHz = doubleArrayOf(329.63, 493.88),
                stepMs = 115.0,
                durationMs = 1180.0,
                targetPeak = 0.44f,
                seed = seed
            )
            CozySoundPreset.MILESTONE_BLOOM -> buildSecretLayered(
                notesHz = doubleArrayOf(523.25, 783.99, 987.77, 1174.66, 1318.51), // C5 G5 B5 D6 E6
                padHz = doubleArrayOf(261.63, 392.00),
                stepMs = 120.0,
                durationMs = 1450.0,
                targetPeak = 0.48f,
                seed = seed
            )
            CozySoundPreset.DISH_CLINK -> buildDishClink(seed)
            CozySoundPreset.PET_BRUSH -> buildPetBrush(seed)
            CozySoundPreset.BLANKET_RUSTLE -> buildBlanketRustle(seed)
            CozySoundPreset.SLEEP_BREATH_SIGH -> buildSleepBreathSigh(seed)
            CozySoundPreset.SOFT_BUBBLE_POP -> buildSoftPop(fStart = 420.0, fEnd = 680.0, durationMs = 76.0, peak = 0.18f)
            CozySoundPreset.CATIO_BREEZE_CHIME -> buildCatioBreezeChime(seed)
            CozySoundPreset.WATER_DROPLET -> buildSoftPop(fStart = 680.0, fEnd = 1120.0, durationMs = 130.0, peak = 0.19f)
            CozySoundPreset.SOFT_THUMP -> buildSoftThump(seed)
        }
    }

    fun softLimitAndNormalize(
        samples: FloatArray,
        targetPeak: Float,
        fadeInMs: Double,
        fadeOutMs: Double
    ): ShortArray {
        val normalized = softLimitAndNormalizeFloat(samples, targetPeak, fadeInMs, fadeOutMs)
        return ShortArray(normalized.size) { i ->
            (normalized[i].coerceIn(-1f, 1f) * 32767f).toInt().toShort()
        }
    }

    fun softLimitAndNormalizeFloat(
        samples: FloatArray,
        targetPeak: Float,
        fadeInMs: Double,
        fadeOutMs: Double
    ): FloatArray {
        if (samples.isEmpty()) return FloatArray(0)
        val n = samples.size
        // 1. Remove DC offset
        var sum = 0.0
        for (s in samples) {
            sum += if (s.isFinite()) s.toDouble() else 0.0
        }
        val mean = sum / n

        // 2. Apply smooth tanh soft-knee saturation and raised-cosine fade edges
        val fadeInSamples = ((fadeInMs / 1000.0) * COZY_SAMPLE_RATE).toInt().coerceIn(1, n / 2)
        val fadeOutSamples = ((fadeOutMs / 1000.0) * COZY_SAMPLE_RATE).toInt().coerceIn(1, n / 2)
        val shaped = DoubleArray(n)
        var maxAbs = 0.0

        for (i in 0 until n) {
            val raw = samples[i]
            val clean = if (raw.isFinite()) raw.toDouble() - mean else 0.0
            var env = 1.0
            if (i < fadeInSamples) {
                val u = i.toDouble() / fadeInSamples
                env *= 0.5 * (1.0 - cos(PI * u))
            }
            val distFromEnd = n - 1 - i
            if (distFromEnd < fadeOutSamples) {
                val u = distFromEnd.toDouble() / fadeOutSamples
                env *= 0.5 * (1.0 - cos(PI * u))
            }
            val saturated = tanh(clean * 1.15) * env
            shaped[i] = saturated
            val a = abs(saturated)
            if (a > maxAbs) maxAbs = a
        }

        // 3. Scale cleanly to targetPeak capped by SOFT_PEAK_CEILING
        val safeTarget = targetPeak.coerceIn(0.05f, SOFT_PEAK_CEILING).toDouble()
        val scale = if (maxAbs > 1e-9) safeTarget / maxAbs else 0.0
        return FloatArray(n) { i ->
            val v = (shaped[i] * scale).toFloat()
            if (v.isFinite()) v else 0f
        }
    }

    private fun msToSamples(ms: Double): Int =
        ((ms / 1000.0) * COZY_SAMPLE_RATE).toInt().coerceAtLeast(1)

    private fun buildWoodTap(seed: Long, f0: Double, durationMs: Double, peak: Float): FloatArray {
        val n = msToSamples(durationMs)
        val out = FloatArray(n)
        val lp = WarmLowPassFilter(1850.0)
        val noise = OrganicNoiseGenerator(seed)
        val puffFilter = WarmBandPassFilter(1050.0, 1.8)
        for (i in 0 until n) {
            val t = i.toDouble() / COZY_SAMPLE_RATE
            val body = sin(2.0 * PI * f0 * t) * exp(-t * 62.0)
            val woodOver = 0.28 * sin(2.0 * PI * (f0 * 2.75) * t) * exp(-t * 115.0)
            val feltPuff = 0.14 * puffFilter.process(noise.nextPink()) * exp(-t * 160.0)
            out[i] = lp.process(body + woodOver + feltPuff).toFloat()
        }
        return softLimitAndNormalizeFloat(out, peak, fadeInMs = 3.5, fadeOutMs = 14.0)
    }

    private fun buildSoftPop(fStart: Double, fEnd: Double, durationMs: Double, peak: Float): FloatArray {
        val n = msToSamples(durationMs)
        val out = FloatArray(n)
        val lp = WarmLowPassFilter(1700.0)
        var phase = 0.0
        for (i in 0 until n) {
            val u = i.toDouble() / n
            val freq = fStart + (fEnd - fStart) * (1.0 - (1.0 - u).pow(2.2))
            phase += 2.0 * PI * freq / COZY_SAMPLE_RATE
            val env = sin(PI * u).pow(0.85) * exp(-u * 1.4)
            val s = sin(phase) + 0.14 * sin(2.0 * phase)
            out[i] = lp.process(s * env).toFloat()
        }
        return softLimitAndNormalizeFloat(out, peak, fadeInMs = 5.0, fadeOutMs = 14.0)
    }

    private fun buildSwitchToggle(seed: Long): FloatArray {
        val n = msToSamples(88.0)
        val out = FloatArray(n)
        val lp = WarmLowPassFilter(1750.0)
        val noise = OrganicNoiseGenerator(seed)
        val offset = msToSamples(24.0)
        for (i in 0 until n) {
            val t1 = i.toDouble() / COZY_SAMPLE_RATE
            val first = sin(2.0 * PI * 310.0 * t1) * exp(-t1 * 72.0)
            val second = if (i >= offset) {
                val t2 = (i - offset).toDouble() / COZY_SAMPLE_RATE
                0.75 * sin(2.0 * PI * 470.0 * t2) * exp(-t2 * 78.0)
            } else 0.0
            val grain = 0.06 * noise.nextPink() * exp(-t1 * 90.0)
            out[i] = lp.process(first + second + grain).toFloat()
        }
        return softLimitAndNormalizeFloat(out, 0.21f, fadeInMs = 4.0, fadeOutMs = 16.0)
    }

    private fun buildMenuWhoosh(seed: Long): FloatArray {
        val n = msToSamples(195.0)
        val out = FloatArray(n)
        val noise = OrganicNoiseGenerator(seed)
        val bp = WarmBandPassFilter(420.0, 1.4)
        val lp = WarmLowPassFilter(1900.0)
        for (i in 0 until n) {
            val u = i.toDouble() / n
            val center = 360.0 + 520.0 * sin(PI * u)
            if (i % 16 == 0) bp.setCenter(center, 1.4)
            val env = sin(PI * u).pow(1.3)
            val air = bp.process(noise.nextPink())
            val breathTone = 0.14 * sin(2.0 * PI * (185.0 + 55.0 * sin(PI * u)) * (i.toDouble() / COZY_SAMPLE_RATE))
            out[i] = lp.process((air + breathTone) * env).toFloat()
        }
        return softLimitAndNormalizeFloat(out, 0.18f, fadeInMs = 18.0, fadeOutMs = 42.0)
    }

    private fun buildJournalOpen(seed: Long): FloatArray {
        val n = msToSamples(225.0)
        val out = FloatArray(n)
        val noise = OrganicNoiseGenerator(seed)
        val paperBp = WarmBandPassFilter(1150.0, 1.1)
        val lp = WarmLowPassFilter(2800.0)
        for (i in 0 until n) {
            val t = i.toDouble() / COZY_SAMPLE_RATE
            val u = i.toDouble() / n
            val center = 880.0 + 950.0 * sin(PI * u)
            if (i % 16 == 0) paperBp.setCenter(center, 1.1)
            val coverLift = 0.38 * sin(2.0 * PI * 145.0 * t) * exp(-t * 28.0)
            val rustleEnv = sin(PI * u).pow(0.95) * (0.65 + 0.35 * sin(2.0 * PI * u * 2.0))
            val paper = paperBp.process(noise.nextPink() * 0.8 + noise.nextBrown() * 0.2) * rustleEnv
            out[i] = lp.process(coverLift + paper).toFloat()
        }
        return softLimitAndNormalizeFloat(out, 0.20f, fadeInMs = 14.0, fadeOutMs = 38.0)
    }

    private fun buildJournalClose(seed: Long): FloatArray {
        val n = msToSamples(155.0)
        val out = FloatArray(n)
        val noise = OrganicNoiseGenerator(seed)
        val paperBp = WarmBandPassFilter(720.0, 1.2)
        val lp = WarmLowPassFilter(1800.0)
        val thumpStart = msToSamples(48.0)
        for (i in 0 until n) {
            val u = i.toDouble() / n
            val rustle = paperBp.process(noise.nextPink()) * sin(PI * u) * exp(-u * 1.8)
            val thump = if (i >= thumpStart) {
                val t = (i - thumpStart).toDouble() / COZY_SAMPLE_RATE
                0.70 * sin(2.0 * PI * 125.0 * t) * exp(-t * 36.0)
            } else 0.0
            out[i] = lp.process(rustle * 0.55 + thump).toFloat()
        }
        return softLimitAndNormalizeFloat(out, 0.20f, fadeInMs = 10.0, fadeOutMs = 28.0)
    }

    private fun buildPageTurn(seed: Long): FloatArray {
        val n = msToSamples(170.0)
        val out = FloatArray(n)
        val noise = OrganicNoiseGenerator(seed)
        val bp = WarmBandPassFilter(1050.0, 1.25)
        val lp = WarmLowPassFilter(2900.0)
        for (i in 0 until n) {
            val u = i.toDouble() / n
            val sweep = 950.0 + 1150.0 * sin(PI * u)
            if (i % 16 == 0) bp.setCenter(sweep, 1.25)
            val env = sin(PI * u).pow(1.1) * (0.78 + 0.22 * cos(2.0 * PI * u * 1.5))
            val s = bp.process(noise.nextPink() * 0.85 + noise.nextWhite() * 0.08) * env
            out[i] = lp.process(s).toFloat()
        }
        return softLimitAndNormalizeFloat(out, 0.20f, fadeInMs = 14.0, fadeOutMs = 34.0)
    }

    private fun buildChimeArpeggio(
        notesHz: DoubleArray,
        stepMs: Double,
        tailMs: Double,
        targetPeak: Float,
        cutoffHz: Double,
        seed: Long
    ): FloatArray {
        val totalMs = (notesHz.size - 1) * stepMs + tailMs
        val n = msToSamples(totalMs)
        val out = FloatArray(n)
        val lp = WarmLowPassFilter(cutoffHz)
        val noise = OrganicNoiseGenerator(seed)
        val noteDurSec = tailMs / 1000.0

        for (idx in notesHz.indices) {
            val startIdx = msToSamples(idx * stepMs)
            val freq = notesHz[idx]
            val endIdx = (startIdx + msToSamples(tailMs)).coerceAtMost(n)
            for (i in startIdx until endIdx) {
                val t = (i - startIdx).toDouble() / COZY_SAMPLE_RATE
                val attack = 1.0 - exp(-t / 0.014)
                val decay = exp(-t / (noteDurSec * 0.42))
                val bell = sin(2.0 * PI * freq * t) +
                    0.26 * sin(2.0 * PI * (freq * 2.0) * t) * exp(-t * 6.5) +
                    0.07 * sin(2.0 * PI * (freq * 3.0) * t) * exp(-t * 11.0)
                val felt = 0.02 * noise.nextPink() * exp(-t * 95.0)
                out[i] += ((bell + felt) * attack * decay).toFloat()
            }
        }
        for (i in 0 until n) {
            out[i] = lp.process(out[i].toDouble()).toFloat()
        }
        return softLimitAndNormalizeFloat(out, targetPeak, fadeInMs = 14.0, fadeOutMs = 95.0)
    }

    private fun buildSecretLayered(
        notesHz: DoubleArray,
        padHz: DoubleArray,
        stepMs: Double,
        durationMs: Double,
        targetPeak: Float,
        seed: Long
    ): FloatArray {
        val n = msToSamples(durationMs)
        val out = FloatArray(n)
        val lp = WarmLowPassFilter(3600.0)
        val noise = OrganicNoiseGenerator(seed)

        // Warm velvet pad bed with slow swell
        for (i in 0 until n) {
            val t = i.toDouble() / COZY_SAMPLE_RATE
            val u = i.toDouble() / n
            val padEnv = (1.0 - exp(-t / 0.16)) * exp(-u * 1.9) * sin(PI * u).pow(0.45)
            var padSum = 0.0
            for (pHz in padHz) {
                padSum += sin(2.0 * PI * pHz * t) + 0.18 * sin(2.0 * PI * (pHz * 2.0) * t)
            }
            out[i] += (padSum / padHz.size * 0.34 * padEnv).toFloat()
        }

        // Layered celesta + harp arpeggio notes with soft sparkle tail
        for (idx in notesHz.indices) {
            val startIdx = msToSamples(45.0 + idx * stepMs)
            val freq = notesHz[idx]
            for (i in startIdx until n) {
                val t = (i - startIdx).toDouble() / COZY_SAMPLE_RATE
                val attack = 1.0 - exp(-t / 0.016)
                val decay = exp(-t * 2.2)
                val note = sin(2.0 * PI * freq * t) +
                    0.28 * sin(2.0 * PI * (freq * 2.0) * t) * exp(-t * 5.0) +
                    0.06 * sin(2.0 * PI * (freq * 3.0) * t) * exp(-t * 9.0)
                val felt = 0.015 * noise.nextPink() * exp(-t * 85.0)
                out[i] += ((note + felt) * 0.42 * attack * decay).toFloat()
            }
        }

        // Delicate high glassy sparkle glints near peak
        val glintOffsetsMs = doubleArrayOf(durationMs * 0.36, durationMs * 0.50, durationMs * 0.64)
        val glintFreqs = doubleArrayOf(notesHz.last() * 2.0, notesHz[notesHz.size - 2] * 2.0, notesHz.last() * 1.5)
        for (g in glintOffsetsMs.indices) {
            val startIdx = msToSamples(glintOffsetsMs[g])
            val freq = glintFreqs[g].coerceAtMost(2650.0)
            for (i in startIdx until n) {
                val t = (i - startIdx).toDouble() / COZY_SAMPLE_RATE
                val env = (1.0 - exp(-t / 0.015)) * exp(-t * 5.2)
                out[i] += (0.14 * sin(2.0 * PI * freq * t) * env).toFloat()
            }
        }

        for (i in 0 until n) {
            out[i] = lp.process(out[i].toDouble()).toFloat()
        }
        return softLimitAndNormalizeFloat(out, targetPeak, fadeInMs = 24.0, fadeOutMs = 160.0)
    }

    private fun buildDishClink(seed: Long): FloatArray {
        val n = msToSamples(125.0)
        val out = FloatArray(n)
        val lp = WarmLowPassFilter(2800.0)
        val noise = OrganicNoiseGenerator(seed)
        for (i in 0 until n) {
            val t = i.toDouble() / COZY_SAMPLE_RATE
            val attack = 1.0 - exp(-t / 0.004)
            val ceramic = sin(2.0 * PI * 1140.0 * t) * exp(-t * 36.0) +
                0.35 * sin(2.0 * PI * 2290.0 * t) * exp(-t * 54.0)
            val touch = 0.04 * noise.nextPink() * exp(-t * 140.0)
            out[i] = lp.process((ceramic + touch) * attack).toFloat()
        }
        return softLimitAndNormalizeFloat(out, 0.20f, fadeInMs = 5.0, fadeOutMs = 24.0)
    }

    private fun buildPetBrush(seed: Long): FloatArray {
        val n = msToSamples(100.0)
        val out = FloatArray(n)
        val noise = OrganicNoiseGenerator(seed)
        val bp = WarmBandPassFilter(780.0, 1.0)
        val lp = WarmLowPassFilter(1650.0)
        for (i in 0 until n) {
            val u = i.toDouble() / n
            val env = sin(PI * u).pow(1.2)
            out[i] = lp.process(bp.process(noise.nextPink()) * env).toFloat()
        }
        return softLimitAndNormalizeFloat(out, 0.15f, fadeInMs = 12.0, fadeOutMs = 24.0)
    }

    private fun buildBlanketRustle(seed: Long): FloatArray {
        val n = msToSamples(350.0)
        val out = FloatArray(n)
        val noise = OrganicNoiseGenerator(seed)
        val bp = WarmBandPassFilter(520.0, 0.9)
        val lp = WarmLowPassFilter(1450.0)
        for (i in 0 until n) {
            val u = i.toDouble() / n
            val wave = 0.65 + 0.35 * sin(2.0 * PI * u * 2.0)
            val env = sin(PI * u).pow(1.1) * wave
            val fabric = bp.process(noise.nextPink() * 0.65 + noise.nextBrown() * 0.35)
            out[i] = lp.process(fabric * env).toFloat()
        }
        return softLimitAndNormalizeFloat(out, 0.17f, fadeInMs = 28.0, fadeOutMs = 70.0)
    }

    private fun buildSleepBreathSigh(seed: Long): FloatArray {
        val n = msToSamples(1600.0)
        val out = FloatArray(n)
        val noise = OrganicNoiseGenerator(seed)
        val breathBp = WarmBandPassFilter(430.0, 1.35)
        val chestBp = WarmBandPassFilter(155.0, 2.0)
        val hp = WarmHighPassFilter(42.0)
        val lp = WarmLowPassFilter(680.0)
        for (i in 0 until n) {
            val t = i.toDouble() / COZY_SAMPLE_RATE
            val u = i.toDouble() / n
            val breathEnv = sin(PI * u).pow(1.4)
            val puff = (0.5 - 0.5 * cos(2.0 * PI * 25.2 * t)).pow(1.4)
            val pink = noise.nextPink()
            val brown = noise.nextBrown()
            val breath = breathBp.process(pink) * 0.36 * breathEnv
            val warmPurrAir = chestBp.process((0.6 * brown + 0.4 * pink) * (0.28 + 0.72 * puff)) * 1.45 * breathEnv
            val cushion = 0.16 * sin(2.0 * PI * 50.4 * t) * breathEnv * (0.7 + 0.3 * puff)
            out[i] = lp.process(hp.process(breath + warmPurrAir + cushion)).toFloat()
        }
        return softLimitAndNormalizeFloat(out, 0.16f, fadeInMs = 110.0, fadeOutMs = 240.0)
    }

    private fun buildCatioBreezeChime(seed: Long): FloatArray {
        val n = msToSamples(960.0)
        val out = FloatArray(n)
        val noise = OrganicNoiseGenerator(seed)
        val windBp = WarmBandPassFilter(480.0, 1.2)
        val lp = WarmLowPassFilter(2200.0)

        for (i in 0 until n) {
            val u = i.toDouble() / n
            val windEnv = sin(PI * u).pow(1.2)
            val breeze = windBp.process(noise.nextPink() * 0.7 + noise.nextBrown() * 0.3) * 0.36 * windEnv
            out[i] = breeze.toFloat()
        }

        // Two gentle distant flute-like songbird notes + soft bamboo chime
        val notes = listOf(
            Triple(160.0, 1180.0, 1420.0),
            Triple(360.0, 1340.0, 1520.0)
        )
        for ((startMs, f0, f1) in notes) {
            val startIdx = msToSamples(startMs)
            val durSamples = msToSamples(165.0)
            val endIdx = (startIdx + durSamples).coerceAtMost(n)
            var phase = 0.0
            for (i in startIdx until endIdx) {
                val u = (i - startIdx).toDouble() / durSamples
                val freq = f0 + (f1 - f0) * sin(PI * u * 0.7)
                phase += 2.0 * PI * freq / COZY_SAMPLE_RATE
                val env = sin(PI * u).pow(1.4)
                out[i] += (0.32 * sin(phase) * env).toFloat()
            }
        }

        // Gentle wooden wind chime accent
        val chimeStart = msToSamples(240.0)
        for (i in chimeStart until n) {
            val t = (i - chimeStart).toDouble() / COZY_SAMPLE_RATE
            val env = (1.0 - exp(-t / 0.015)) * exp(-t * 3.8)
            out[i] += (0.28 * sin(2.0 * PI * 783.99 * t) * env).toFloat()
        }

        for (i in 0 until n) {
            out[i] = lp.process(out[i].toDouble()).toFloat()
        }
        return softLimitAndNormalizeFloat(out, 0.22f, fadeInMs = 55.0, fadeOutMs = 140.0)
    }

    private fun buildSoftThump(seed: Long): FloatArray {
        val n = msToSamples(320.0)
        val out = FloatArray(n)
        val noise = OrganicNoiseGenerator(seed)
        val lp = WarmLowPassFilter(820.0)
        var phase = 0.0
        for (i in 0 until n) {
            val t = i.toDouble() / COZY_SAMPLE_RATE
            val freq = 52.0 + 44.0 * exp(-t * 22.0)
            phase += 2.0 * PI * freq / COZY_SAMPLE_RATE
            val body = sin(phase) * exp(-t * 14.0)
            val cushion = 0.25 * noise.nextBrown() * exp(-t * 18.0)
            out[i] = lp.process(body + cushion).toFloat()
        }
        return softLimitAndNormalizeFloat(out, 0.26f, fadeInMs = 6.0, fadeOutMs = 45.0)
    }
}

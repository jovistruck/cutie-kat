package com.example.catgames

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.tanh
import kotlin.random.Random

const val PURR_SAMPLE_RATE = COZY_SAMPLE_RATE

/**
 * Pure-Kotlin continuous feline purr stream generator modeled after real domestic cat acoustics:
 * - Organic two-phase respiratory cadence (inhale -> soft turn -> exhale -> gentle rest)
 *   with continuous low-level throat glow so breath turns never drop to awkward silence.
 * - Soft rounded ~24.2-26.2 Hz glottal pulse modulation with organic cycle-to-cycle micro-jitter & shimmer.
 * - Dual chest & throat formant resonators (~132-305 Hz) plus warm thoracic harmonic cushion (~50-105 Hz)
 *   so the purr sounds velvety and natural on both mobile/tablet speakers and headphones/earbuds.
 * - 4-pole low-pass + high-pass mastering to completely eliminate metallic buzz, static, and sub-sonic rattle.
 */
class FelinePurrStreamGenerator(
    private val seed: Long = 202607L,
    private val sampleRate: Int = PURR_SAMPLE_RATE
) {
    private enum class BreathPhase {
        INHALE,
        TURN_PAUSE,
        EXHALE,
        REST_PAUSE
    }

    private var noise = OrganicNoiseGenerator(seed)
    private var rng = Random(seed + 1337L)

    // Pre-filtered dark velvet texture + dual formants + subtle breath air + 4-pole warm mastering
    private var preNoiseLp = WarmLowPassFilter(520.0, sampleRate)
    private var chestFormantBp = WarmBandPassFilter(144.0, 2.1, sampleRate)
    private var throatFormantBp = WarmBandPassFilter(280.0, 2.4, sampleRate)
    private var nasalAirBp = WarmBandPassFilter(435.0, 1.4, sampleRate)
    private var masterHp = WarmHighPassFilter(42.0, sampleRate)
    private var masterLp1 = WarmLowPassFilter(620.0, sampleRate)
    private var masterLp2 = WarmLowPassFilter(620.0, sampleRate)

    private var sampleCounter = 0L
    private var breathPhase = BreathPhase.INHALE
    private var phaseSample = 0
    private var phaseDurationSamples = (sampleRate * 1.12).toInt()
    private var inhaleColorTarget = 1.0
    private var inhaleColorCurrent = 1.0

    private var glottalPhase = 0.0
    private var cycleFreqJitter = 0.0
    private var shimmerTarget = 1.0
    private var shimmerCurrent = 1.0

    private var currentGain = 0.0

    fun reset() {
        noise = OrganicNoiseGenerator(seed)
        rng = Random(seed + 1337L)
        preNoiseLp.reset()
        chestFormantBp.reset()
        throatFormantBp.reset()
        nasalAirBp.reset()
        masterHp.reset()
        masterLp1.reset()
        masterLp2.reset()

        sampleCounter = 0L
        breathPhase = BreathPhase.INHALE
        phaseSample = 0
        phaseDurationSamples = (sampleRate * 1.12).toInt()
        inhaleColorTarget = 1.0
        inhaleColorCurrent = 1.0
        glottalPhase = 0.0
        cycleFreqJitter = 0.0
        shimmerTarget = 1.0
        shimmerCurrent = 1.0
        currentGain = 0.0
    }

    fun currentGainLevel(): Float = currentGain.toFloat()

    private fun advanceBreathState(): Double {
        phaseSample++
        if (phaseSample >= phaseDurationSamples) {
            phaseSample = 0
            when (breathPhase) {
                BreathPhase.INHALE -> {
                    breathPhase = BreathPhase.TURN_PAUSE
                    phaseDurationSamples = (sampleRate * (0.11 + rng.nextDouble() * 0.04)).toInt().coerceAtLeast(1)
                    inhaleColorTarget = 0.45
                }
                BreathPhase.TURN_PAUSE -> {
                    breathPhase = BreathPhase.EXHALE
                    phaseDurationSamples = (sampleRate * (1.16 + rng.nextDouble() * 0.28)).toInt().coerceAtLeast(1)
                    inhaleColorTarget = 0.0
                }
                BreathPhase.EXHALE -> {
                    breathPhase = BreathPhase.REST_PAUSE
                    phaseDurationSamples = (sampleRate * (0.13 + rng.nextDouble() * 0.05)).toInt().coerceAtLeast(1)
                    inhaleColorTarget = 0.35
                }
                BreathPhase.REST_PAUSE -> {
                    breathPhase = BreathPhase.INHALE
                    phaseDurationSamples = (sampleRate * (1.00 + rng.nextDouble() * 0.24)).toInt().coerceAtLeast(1)
                    inhaleColorTarget = 1.0
                }
            }
        }

        val u = (phaseSample.toDouble() / phaseDurationSamples).coerceIn(0.0, 1.0)
        return when (breathPhase) {
            BreathPhase.INHALE -> 0.24 + 0.76 * sin(PI * u).pow(0.82)
            BreathPhase.TURN_PAUSE -> 0.24 + 0.04 * cos(PI * u)
            BreathPhase.EXHALE -> 0.20 + 0.66 * sin(PI * u).pow(0.88)
            BreathPhase.REST_PAUSE -> 0.20 + 0.04 * cos(PI * (1.0 - u))
        }
    }

    fun renderNextBlockFloat(
        out: FloatArray,
        targetGain: Float,
        warmthBias: Float = 0f
    ) {
        if (out.isEmpty()) return

        val clampedTarget = targetGain.coerceIn(0f, 1.0f).toDouble()
        val safeWarmth = warmthBias.coerceIn(-0.4f, 0.4f).toDouble()
        val attackCoeff = 1.0 / (sampleRate * 0.24)
        val releaseCoeff = 1.0 / (sampleRate * 0.36)
        val colorSmoothCoeff = 1.0 / (sampleRate * 0.09)
        val shimmerSmoothCoeff = 1.0 / (sampleRate * 0.014)

        for (i in out.indices) {
            sampleCounter++
            val t = sampleCounter.toDouble() / sampleRate

            val breathEnv = advanceBreathState()
            inhaleColorCurrent += (inhaleColorTarget - inhaleColorCurrent) * colorSmoothCoeff
            shimmerCurrent += (shimmerTarget - shimmerCurrent) * shimmerSmoothCoeff

            val gainCoeff = if (clampedTarget >= currentGain) attackCoeff else releaseCoeff
            currentGain += (clampedTarget - currentGain) * gainCoeff

            // Slow incommensurate drift + per-cycle natural biological variation (~24.4 Hz exhale, ~25.8 Hz inhale)
            val driftHz = 0.35 * sin(2.0 * PI * t / 7.3) + 0.20 * sin(2.0 * PI * t / 13.1 + 0.9)
            val basePulseHz = 24.4 + 1.4 * inhaleColorCurrent + safeWarmth * 0.8 + driftHz + cycleFreqJitter
            glottalPhase += 2.0 * PI * basePulseHz.coerceIn(22.0, 28.5) / sampleRate
            if (glottalPhase >= 2.0 * PI) {
                glottalPhase -= 2.0 * PI
                cycleFreqJitter = (rng.nextDouble() * 2.0 - 1.0) * 0.55
                shimmerTarget = 0.94 + rng.nextDouble() * 0.12
            }

            // Smooth pillowy glottal airflow envelope (zero harsh impulse spikes or buzz edges)
            val puff = (0.5 - 0.5 * cos(glottalPhase)).pow(1.45)
            val glottalMod = 0.26 + 0.74 * puff * shimmerCurrent

            // Gently drift resonator formants during inhale vs exhale every 64 samples
            if ((sampleCounter and 63L) == 0L) {
                val pitchFactor = (1.0 + safeWarmth * 0.10).coerceIn(0.90, 1.12)
                val fChest = (132.0 + 24.0 * inhaleColorCurrent) * pitchFactor
                val fThroat = (255.0 + 50.0 * inhaleColorCurrent) * pitchFactor
                chestFormantBp.setCenter(fChest, 2.1)
                throatFormantBp.setCenter(fThroat, 2.4)
            }

            // Layer 1: Velvety throat & chest formants shaped by pre-filtered warm brown/pink breath
            val pink = noise.nextPink()
            val brown = noise.nextBrown()
            val warmAir = preNoiseLp.process(0.55 * brown + 0.45 * pink)
            val pulsedAir = warmAir * glottalMod * breathEnv
            val chestTone = chestFormantBp.process(pulsedAir) * 2.55
            val throatTone = throatFormantBp.process(pulsedAir) * 2.15

            // Layer 2: Warm thoracic harmonic body (50-105 Hz, clear on headphones without 25 Hz driver rattle)
            val thoracicBody = (
                0.50 * sin(2.0 * glottalPhase) +
                    0.35 * sin(3.0 * glottalPhase + 0.45) +
                    0.15 * sin(4.0 * glottalPhase + 0.90)
                ) * breathEnv * (0.72 + 0.28 * glottalMod) * 0.18

            // Layer 3: Subtle unmodulated nasal breath intimacy
            val nasalBreath = nasalAirBp.process(pink) * 0.34 * breathEnv * (0.65 + 0.35 * inhaleColorCurrent)

            val rawMix = chestTone + throatTone + thoracicBody + nasalBreath
            val clean = masterLp2.process(masterLp1.process(masterHp.process(rawMix)))
            val rounded = (tanh(clean * 1.18) / 1.18) * 1.12
            out[i] = (rounded * currentGain).coerceIn(-0.92, 0.92).toFloat()
        }
    }

    fun renderNextBlock(
        out: ShortArray,
        targetGain: Float,
        warmthBias: Float = 0f
    ) {
        if (out.isEmpty()) return
        val scratch = FloatArray(out.size)
        renderNextBlockFloat(scratch, targetGain = targetGain, warmthBias = warmthBias)
        for (i in out.indices) {
            out[i] = (scratch[i] * 32767f).toInt().coerceIn(-32768, 32767).toShort()
        }
    }
}

/**
 * Generates seamless loopable purr buffers for verification and offline inspection.
 */
object FelinePurrSynthesizer {
    fun synthesizeSeamlessLoop(
        durationSec: Double = 4.8,
        seed: Long = 202607L,
        targetGain: Float = 0.42f
    ): FloatArray {
        val sampleCount = (durationSec * PURR_SAMPLE_RATE).toInt().coerceAtLeast(PURR_SAMPLE_RATE)
        val crossfadeSamples = (0.65 * PURR_SAMPLE_RATE).toInt().coerceAtMost(sampleCount / 3)
        val warmupSamples = (0.45 * PURR_SAMPLE_RATE).toInt()

        val gen = FelinePurrStreamGenerator(seed = seed, sampleRate = PURR_SAMPLE_RATE)
        val warmup = FloatArray(warmupSamples)
        gen.renderNextBlockFloat(warmup, targetGain = targetGain)

        val totalRaw = FloatArray(sampleCount + crossfadeSamples)
        gen.renderNextBlockFloat(totalRaw, targetGain = targetGain)

        val out = FloatArray(sampleCount)
        for (i in out.indices) {
            out[i] = if (i < crossfadeSamples) {
                val u = i.toDouble() / crossfadeSamples
                val fadeIn = sin(0.5 * PI * u)
                val fadeOut = cos(0.5 * PI * u)
                (totalRaw[i] * fadeIn + totalRaw[sampleCount + i] * fadeOut).toFloat()
            } else {
                totalRaw[i]
            }
        }
        return out
    }
}

/**
 * Continuous streaming feline purr engine using a single dedicated [AudioTrack].
 * Guarantees seamless playback across any duration with smooth organic fades and zero loop seams,
 * overlapping comb artifacts, or MediaPlayer pitch-shift harshness.
 */
object CozyPurrEngine {
    private val generator = FelinePurrStreamGenerator()
    private val lock = Any()

    @Volatile
    private var enabled = true

    @Volatile
    private var playing = false

    @Volatile
    private var activeUntilMs = 0L

    @Volatile
    private var targetVolumeGain = 0.24f

    @Volatile
    private var warmthBias = 0f

    @Volatile
    private var isCurrentActionSound = false

    private var workerThread: Thread? = null

    fun setEnabled(isEnabled: Boolean) {
        enabled = isEnabled
        if (!isEnabled) {
            stopSmoothly()
        }
    }

    fun startPurr(
        durationMs: Long,
        targetVolume: Float = 0.11f,
        isActionSound: Boolean = false,
        warmthBias: Float = 0f
    ) {
        if (!enabled) return
        val now = System.currentTimeMillis()
        val safeDuration = durationMs.coerceIn(400L, 12_000L)
        val mappedGain = (targetVolume * 2.25f).coerceIn(0.10f, 0.46f)

        synchronized(lock) {
            activeUntilMs = maxOf(activeUntilMs, now + safeDuration)
            targetVolumeGain = mappedGain
            this.warmthBias = warmthBias.coerceIn(-0.35f, 0.35f)
            isCurrentActionSound = isActionSound
            if (playing) return
            playing = true
            // Reuse a still-fading purr thread instead of resetting shared DSP state mid-stream.
            if (workerThread?.isAlive == true) return
            val thread = Thread({
                runStreamLoop()
            }, "CozyPurrThread").apply {
                isDaemon = true
                priority = Thread.MIN_PRIORITY + 2
            }
            workerThread = thread
            thread.start()
        }
    }

    fun stopActionPurr() {
        synchronized(lock) {
            if (isCurrentActionSound) {
                activeUntilMs = 0L
                isCurrentActionSound = false
            }
        }
    }

    fun stopSmoothly() {
        synchronized(lock) {
            activeUntilMs = 0L
            isCurrentActionSound = false
            playing = false
        }
    }

    private fun runStreamLoop() {
        val minBufBytes = runCatching {
            AudioTrack.getMinBufferSize(
                PURR_SAMPLE_RATE,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
        }.getOrDefault(-1)

        if (minBufBytes <= 0) {
            playing = false
            return
        }

        val blockSamples = 1024
        val bufBytes = minBufBytes.coerceAtLeast(blockSamples * 2 * 2)
        val track = runCatching {
            AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(PURR_SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setTransferMode(AudioTrack.MODE_STREAM)
                .setBufferSizeInBytes(bufBytes)
                .build()
        }.getOrNull()

        if (track == null || track.state != AudioTrack.STATE_INITIALIZED) {
            runCatching { track?.release() }
            playing = false
            return
        }

        val buffer = ShortArray(blockSamples)
        generator.reset()

        try {
            track.play()
            while (true) {
                val now = System.currentTimeMillis()
                val shouldKeepActive = enabled && playing && now < activeUntilMs
                val goal = if (shouldKeepActive) targetVolumeGain else 0f
                if (!shouldKeepActive && generator.currentGainLevel() < 0.002f) {
                    break
                }
                generator.renderNextBlock(buffer, targetGain = goal, warmthBias = warmthBias)
                val written = track.write(buffer, 0, buffer.size)
                if (written < 0) break
            }
        } catch (_: Throwable) {
            // Gracefully silence if device audio state changes
        } finally {
            synchronized(lock) {
                if (workerThread === Thread.currentThread()) {
                    playing = false
                    workerThread = null
                }
            }
            runCatching { track.stop() }
            runCatching { track.release() }
        }
    }
}

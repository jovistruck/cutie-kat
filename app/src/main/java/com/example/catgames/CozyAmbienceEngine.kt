package com.example.catgames

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.random.Random

const val AMBIENCE_SAMPLE_RATE = 22_050
const val AMBIENCE_MAX_GAIN = 0.065f

data class AmbienceScene(
    val room: HouseRoom?,
    val weather: WorldWeather,
    val isNight: Boolean,
    val isSleeping: Boolean,
    val season: SeasonalTheme = SeasonalTheme.SPRING
)

/**
 * Pure-Kotlin continuous generative ambience renderer.
 * Uses incommensurate drifting LFOs, stochastic nature cues, and smooth parameter
 * interpolation so background soundscapes never have noticeable looping seams.
 */
class AmbienceStreamGenerator(seed: Long = 2026L) {
    private val noise = OrganicNoiseGenerator(seed)
    private val rng = Random(seed + 99L)

    private val roomLp = WarmLowPassFilter(240.0, AMBIENCE_SAMPLE_RATE)
    private val rainIndoorsBp = WarmBandPassFilter(680.0, 0.75, AMBIENCE_SAMPLE_RATE)
    private val rainOpenBp = WarmBandPassFilter(1120.0, 0.7, AMBIENCE_SAMPLE_RATE)
    private val breezeBp = WarmBandPassFilter(460.0, 1.15, AMBIENCE_SAMPLE_RATE)
    private val masterLp = WarmLowPassFilter(2400.0, AMBIENCE_SAMPLE_RATE)

    private var targetScene = AmbienceScene(
        room = null,
        weather = WorldWeather.SUNNY_BREEZE,
        isNight = false,
        isSleeping = false
    )

    // Smoothed weights (transition gently over ~1.5 seconds)
    private var wRoomTone = 0.35
    private var wRainSoft = 0.0
    private var wRainOpen = 0.0
    private var wBreeze = 0.0
    private var wBirds = 0.0
    private var wNightShimmer = 0.0
    private var duckTarget = 1.0
    private var duckCurrent = 1.0

    // Continuous non-looping LFO phases (incommensurate periods in seconds)
    private var sampleCounter = 0L
    private var nextBirdSample = (AMBIENCE_SAMPLE_RATE * 6L)
    private var activeBirdSample = -1
    private var birdDurationSamples = 0
    private var birdStartFreq = 1180.0
    private var birdEndFreq = 1420.0
    private var birdPhase = 0.0
    private var birdNoteGapSamples = 0

    // Stochastic raindrop plinks
    private var dropActive = false
    private var dropSample = 0
    private var dropDuration = 1
    private var dropFreqStart = 720.0
    private var dropFreqEnd = 1080.0
    private var dropPhase = 0.0
    private var dropGain = 0.0

    fun setTargetScene(scene: AmbienceScene) {
        targetScene = scene
    }

    fun setDuckFactor(factor: Float) {
        duckTarget = factor.coerceIn(0.35f, 1.0f).toDouble()
    }

    fun renderNextBlock(out: ShortArray, fadeMultiplier: Float = 1f) {
        if (out.isEmpty()) return

        val isOutdoor = targetScene.room == HouseRoom.OUTDOOR_CATIO
        val isSunroom = targetScene.room == HouseRoom.GARDEN_SUNROOM
        val isRaining = targetScene.weather == WorldWeather.GENTLE_RAIN
        val sleepDamp = if (targetScene.isSleeping) 0.55 else 1.0

        val tRoomTone = if (isOutdoor) 0.14 else 0.38
        val tRainSoft = if (isRaining && !isOutdoor && !isSunroom) 0.68 * sleepDamp else if (isRaining && isSunroom) 0.45 * sleepDamp else 0.0
        val tRainOpen = if (isRaining && isOutdoor) 0.72 * sleepDamp else if (isRaining && isSunroom) 0.35 * sleepDamp else 0.0
        val tBreeze = when {
            targetScene.isSleeping -> if (isOutdoor) 0.25 else 0.05
            isOutdoor -> if (isRaining) 0.35 else 0.65
            isSunroom -> 0.22
            else -> 0.0
        }
        val seasonBirdBoost = when (targetScene.season) {
            SeasonalTheme.SPRING -> 1.25
            SeasonalTheme.SAKURA_FLOWER -> 1.10
            SeasonalTheme.HOT_SUMMER -> 0.85
            SeasonalTheme.ROMANTIC_AUTUMN -> 0.65
            SeasonalTheme.SPOOKY_HALLOWEEN -> 0.35
            SeasonalTheme.SNOWY_WINTER -> 0.18
            SeasonalTheme.CHRISTMAS -> 0.30
        }
        val tBirds = if ((isOutdoor || isSunroom) && !isRaining && !targetScene.isNight && !targetScene.isSleeping) {
            (if (isOutdoor) 0.42 else 0.22) * seasonBirdBoost
        } else {
            0.0
        }
        val tNight = if ((targetScene.isNight || targetScene.weather == WorldWeather.FULL_MOON) && (isOutdoor || isSunroom)) {
            0.22 * sleepDamp
        } else if (targetScene.season == SeasonalTheme.SPOOKY_HALLOWEEN || targetScene.season == SeasonalTheme.CHRISTMAS) {
            0.14 * sleepDamp
        } else {
            0.0
        }
        val seasonShimmerGain = when (targetScene.season) {
            SeasonalTheme.CHRISTMAS -> 0.085
            SeasonalTheme.SPOOKY_HALLOWEEN -> 0.070
            SeasonalTheme.SNOWY_WINTER -> 0.055
            SeasonalTheme.SAKURA_FLOWER -> 0.045
            SeasonalTheme.ROMANTIC_AUTUMN -> 0.035
            SeasonalTheme.HOT_SUMMER -> 0.030
            SeasonalTheme.SPRING -> 0.025
        } * sleepDamp

        val alpha = 1.0 / (AMBIENCE_SAMPLE_RATE * 1.4)
        val safeFade = fadeMultiplier.coerceIn(0f, 1f).toDouble()

        for (i in out.indices) {
            sampleCounter++
            val t = sampleCounter.toDouble() / AMBIENCE_SAMPLE_RATE

            // Smooth crossfade weights
            wRoomTone += (tRoomTone - wRoomTone) * alpha
            wRainSoft += (tRainSoft - wRainSoft) * alpha
            wRainOpen += (tRainOpen - wRainOpen) * alpha
            wBreeze += (tBreeze - wBreeze) * alpha
            wBirds += (tBirds - wBirds) * alpha
            wNightShimmer += (tNight - wNightShimmer) * alpha
            duckCurrent += (duckTarget - duckCurrent) * (alpha * 4.5)

            // Incommensurate slow swells (periods 11.3s, 17.7s, 29.1s, 43.7s)
            val lfoA = 0.5 + 0.5 * sin(2.0 * PI * t / 11.3)
            val lfoB = 0.5 + 0.5 * sin(2.0 * PI * t / 17.7 + 1.1)
            val lfoC = 0.5 + 0.5 * sin(2.0 * PI * t / 29.1 + 2.4)
            val lfoD = 0.5 + 0.5 * sin(2.0 * PI * t / 43.7 + 0.5)

            val brown = noise.nextBrown()
            val pink = noise.nextPink()

            // Update breeze center frequency gently every 64 samples
            if ((sampleCounter and 63L) == 0L) {
                val breezeCenter = 320.0 + 380.0 * (0.6 * lfoA + 0.4 * lfoC)
                breezeBp.setCenter(breezeCenter, 1.15)
            }

            val roomLayer = roomLp.process(brown) * (0.75 + 0.25 * lfoD) * wRoomTone

            val rainMod = 0.72 + 0.28 * (0.5 * lfoA + 0.5 * lfoB)
            val rainSoftLayer = rainIndoorsBp.process(pink * 0.75 + brown * 0.25) * rainMod * wRainSoft
            val rainOpenLayer = rainOpenBp.process(pink) * rainMod * wRainOpen

            val breezeMod = 0.35 + 0.65 * (lfoA * 0.55 + lfoC * 0.45)
            val breezeLayer = breezeBp.process(pink * 0.65 + brown * 0.35) * breezeMod * wBreeze

            val nightTone = (0.5 * sin(2.0 * PI * 220.0 * t) + 0.3 * sin(2.0 * PI * 329.63 * t)) *
                (0.5 + 0.5 * lfoB) * 0.16 * wNightShimmer
            val seasonalHarmonicFreq = when (targetScene.season) {
                SeasonalTheme.CHRISTMAS -> 523.25
                SeasonalTheme.SPOOKY_HALLOWEEN -> 392.0
                SeasonalTheme.SNOWY_WINTER -> 440.0
                SeasonalTheme.SAKURA_FLOWER -> 493.88
                SeasonalTheme.ROMANTIC_AUTUMN -> 293.66
                SeasonalTheme.HOT_SUMMER -> 349.23
                SeasonalTheme.SPRING -> 440.0
            }
            val seasonalTexture = sin(2.0 * PI * seasonalHarmonicFreq * t) *
                (0.35 + 0.65 * lfoC) * seasonShimmerGain

            // Occasional stochastic soft raindrop plink when raining
            var dropletLayer = 0.0
            if (wRainSoft + wRainOpen > 0.12) {
                if (!dropActive && rng.nextDouble() < 0.00028) {
                    dropActive = true
                    dropSample = 0
                    dropDuration = (AMBIENCE_SAMPLE_RATE * (0.065 + rng.nextDouble() * 0.055)).toInt()
                    dropFreqStart = 640.0 + rng.nextDouble() * 260.0
                    dropFreqEnd = dropFreqStart * (1.35 + rng.nextDouble() * 0.25)
                    dropPhase = 0.0
                    dropGain = (0.14 + rng.nextDouble() * 0.12) * ((wRainSoft * 0.5 + wRainOpen).coerceAtMost(1.0))
                }
                if (dropActive) {
                    val u = dropSample.toDouble() / dropDuration
                    val freq = dropFreqStart + (dropFreqEnd - dropFreqStart) * u
                    dropPhase += 2.0 * PI * freq / AMBIENCE_SAMPLE_RATE
                    val env = sin(PI * u) * exp(-u * 2.2)
                    dropletLayer = sin(dropPhase) * env * dropGain
                    dropSample++
                    if (dropSample >= dropDuration) dropActive = false
                }
            }

            // Sparse, distant gentle flute-like songbird 2-note chirp
            var birdLayer = 0.0
            if (wBirds > 0.08 && sampleCounter >= nextBirdSample && activeBirdSample < 0) {
                activeBirdSample = 0
                birdDurationSamples = (AMBIENCE_SAMPLE_RATE * (0.13 + rng.nextDouble() * 0.06)).toInt()
                birdNoteGapSamples = (AMBIENCE_SAMPLE_RATE * 0.07).toInt()
                birdStartFreq = 1080.0 + rng.nextDouble() * 240.0
                birdEndFreq = birdStartFreq * (1.14 + rng.nextDouble() * 0.12)
                birdPhase = 0.0
                nextBirdSample = sampleCounter + (AMBIENCE_SAMPLE_RATE * (10 + rng.nextInt(10)))
            }
            if (activeBirdSample >= 0) {
                val totalBirdWindow = birdDurationSamples * 2 + birdNoteGapSamples
                if (activeBirdSample < birdDurationSamples) {
                    val u = activeBirdSample.toDouble() / birdDurationSamples
                    val freq = birdStartFreq + (birdEndFreq - birdStartFreq) * sin(PI * u * 0.65)
                    birdPhase += 2.0 * PI * freq / AMBIENCE_SAMPLE_RATE
                    birdLayer = sin(birdPhase) * sin(PI * u).pow(1.4) * 0.18 * wBirds
                } else if (activeBirdSample >= birdDurationSamples + birdNoteGapSamples && activeBirdSample < totalBirdWindow) {
                    val local = activeBirdSample - (birdDurationSamples + birdNoteGapSamples)
                    val u = local.toDouble() / birdDurationSamples
                    val freq = birdStartFreq * 1.08 + (birdEndFreq * 1.12 - birdStartFreq * 1.08) * sin(PI * u * 0.7)
                    birdPhase += 2.0 * PI * freq / AMBIENCE_SAMPLE_RATE
                    birdLayer = sin(birdPhase) * sin(PI * u).pow(1.4) * 0.15 * wBirds
                }
                activeBirdSample++
                if (activeBirdSample >= totalBirdWindow) {
                    activeBirdSample = -1
                }
            }

            val rawMix = roomLayer + rainSoftLayer + rainOpenLayer + breezeLayer + nightTone + seasonalTexture + dropletLayer + birdLayer
            val filtered = masterLp.process(rawMix)
            val leveled = (filtered * AMBIENCE_MAX_GAIN * duckCurrent * safeFade).coerceIn(-0.11, 0.11)
            out[i] = (leveled * 32767.0).toInt().toShort()
        }
    }
}

/**
 * Streams continuous, non-looping generative background ambience through a low-priority
 * AudioTrack without drawing attention or fatiguing the ears.
 */
object CozyAmbienceEngine {
    private val generator = AmbienceStreamGenerator()
    private val lock = Any()

    @Volatile
    private var enabled = true

    @Volatile
    private var playing = false

    @Volatile
    private var targetFade = 0f

    @Volatile
    private var duckUntilMs = 0L

    private var workerThread: Thread? = null

    fun setEnabled(isEnabled: Boolean) {
        enabled = isEnabled
        if (!isEnabled) {
            pause()
        } else {
            resume()
        }
    }

    fun updateScene(scene: AmbienceScene) {
        generator.setTargetScene(scene)
        if (enabled && !playing) {
            resume()
        }
    }

    fun duckTemporarily(durationMs: Long = 1200L) {
        val until = System.currentTimeMillis() + durationMs.coerceAtLeast(250L)
        if (until > duckUntilMs) {
            duckUntilMs = until
        }
        generator.setDuckFactor(0.45f)
    }

    fun resume() {
        if (!enabled) return
        synchronized(lock) {
            targetFade = 1f
            if (playing) return
            playing = true
            val thread = Thread({
                runStreamLoop()
            }, "CozyAmbienceThread").apply {
                isDaemon = true
                priority = Thread.MIN_PRIORITY + 1
            }
            workerThread = thread
            thread.start()
        }
    }

    fun pause() {
        synchronized(lock) {
            targetFade = 0f
            playing = false
            workerThread = null
        }
    }

    fun stop() {
        pause()
    }

    private fun runStreamLoop() {
        val minBufBytes = runCatching {
            AudioTrack.getMinBufferSize(
                AMBIENCE_SAMPLE_RATE,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
        }.getOrDefault(-1)

        if (minBufBytes <= 0) {
            playing = false
            return
        }

        val blockSamples = 1024
        val bufBytes = (minBufBytes.coerceAtLeast(blockSamples * 2 * 2))
        val track = runCatching {
            AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(AMBIENCE_SAMPLE_RATE)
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
        var currentFade = 0f

        try {
            track.play()
            while (playing || currentFade > 0.005f) {
                if (!enabled) break
                val now = System.currentTimeMillis()
                if (now >= duckUntilMs) {
                    generator.setDuckFactor(1.0f)
                }
                val goal = if (playing && enabled) targetFade else 0f
                currentFade += (goal - currentFade) * 0.14f
                if (goal == 0f && currentFade < 0.005f) {
                    currentFade = 0f
                }
                generator.renderNextBlock(buffer, fadeMultiplier = currentFade)
                val written = track.write(buffer, 0, buffer.size)
                if (written < 0) break
            }
        } catch (_: Throwable) {
            // Gracefully silence if device audio state changes
        } finally {
            runCatching { track.stop() }
            runCatching { track.release() }
        }
    }
}

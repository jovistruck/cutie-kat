package com.example.catgames

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

class CozyAudioSystemTest {

    @Test
    fun allCozyPresets_haveCleanEnvelopesSafePeakLevelsAndZeroArtifacts() {
        val edgeSamples = ((1.5 / 1000.0) * COZY_SAMPLE_RATE).toInt().coerceAtLeast(16)

        CozySoundPreset.entries.forEach { preset ->
            val floatSamples = CozyAudioSynthesizer.synthesizeFloat(preset)
            val pcmSamples = CozyAudioSynthesizer.synthesize(preset)

            assertTrue("$preset should not be empty", floatSamples.isNotEmpty())
            assertEquals("$preset float/short sizes must match", floatSamples.size, pcmSamples.size)
            assertTrue("$preset should have enough length for fade edges", floatSamples.size > edgeSamples * 2)

            var maxAbs = 0f
            for (s in floatSamples) {
                assertFalse("$preset contains NaN/Inf", !s.isFinite())
                val a = abs(s)
                if (a > maxAbs) maxAbs = a
            }
            assertTrue(
                "$preset peak $maxAbs exceeds gentle ceiling 0.72f",
                maxAbs <= 0.72f
            )
            assertTrue(
                "$preset peak $maxAbs is unexpectedly silent",
                maxAbs >= 0.12f
            )

            // Verify smooth raised-cosine fade-in & fade-out edges (zero clicks/pops)
            var headSq = 0.0
            var tailSq = 0.0
            for (i in 0 until edgeSamples) {
                val h = floatSamples[i].toDouble()
                val t = floatSamples[floatSamples.size - 1 - i].toDouble()
                headSq += h * h
                tailSq += t * t
            }
            val headRms = sqrt(headSq / edgeSamples)
            val tailRms = sqrt(tailSq / edgeSamples)
            assertTrue("$preset fade-in edge RMS too high ($headRms)", headRms < 0.08)
            assertTrue("$preset fade-out edge RMS too high ($tailRms)", tailRms < 0.08)
        }
    }

    @Test
    fun secretDiscoveryChimes_scaleMagicallyAcrossRaritiesWithoutHarshPeaks() {
        val common = CozyAudioSynthesizer.synthesizeFloat(CozySoundPreset.SECRET_COMMON)
        val rare = CozyAudioSynthesizer.synthesizeFloat(CozySoundPreset.SECRET_RARE)
        val legendary = CozyAudioSynthesizer.synthesizeFloat(CozySoundPreset.SECRET_LEGENDARY)
        val mythical = CozyAudioSynthesizer.synthesizeFloat(CozySoundPreset.SECRET_MYTHICAL)

        assertTrue(rare.size > common.size)
        assertTrue(legendary.size > rare.size)
        assertTrue(mythical.size > legendary.size)

        listOf(common, rare, legendary, mythical).forEach { buf ->
            val peak = buf.maxOf { abs(it) }
            assertTrue("Secret fanfare peak $peak exceeded SOFT_PEAK_CEILING", peak <= SOFT_PEAK_CEILING + 0.001f)
        }
    }

    @Test
    fun dynamicRangeContrast_everydaySoundsStayWhisperSoftWhileRareMomentsBloomRicher() {
        val everydayPresets = listOf(
            CozySoundPreset.BUTTON_TAP,
            CozySoundPreset.SOFT_POP,
            CozySoundPreset.SWITCH_TOGGLE,
            CozySoundPreset.MENU_WHOOSH,
            CozySoundPreset.JOURNAL_OPEN,
            CozySoundPreset.JOURNAL_CLOSE,
            CozySoundPreset.PAGE_TURN,
            CozySoundPreset.DISH_CLINK,
            CozySoundPreset.PET_BRUSH,
            CozySoundPreset.BLANKET_RUSTLE,
            CozySoundPreset.SLEEP_BREATH_SIGH,
            CozySoundPreset.SOFT_BUBBLE_POP,
            CozySoundPreset.CATIO_BREEZE_CHIME,
            CozySoundPreset.WATER_DROPLET,
            CozySoundPreset.SOFT_THUMP
        )
        val rareMomentPresets = listOf(
            CozySoundPreset.SECRET_COMMON,
            CozySoundPreset.SECRET_RARE,
            CozySoundPreset.SECRET_LEGENDARY,
            CozySoundPreset.SECRET_MYTHICAL,
            CozySoundPreset.COLLECTABLE_UNLOCK,
            CozySoundPreset.MILESTONE_BLOOM
        )

        val maxEverydayPeak = everydayPresets.maxOf { preset ->
            val peak = CozyAudioSynthesizer.synthesizeFloat(preset).maxOf { abs(it) }
            assertTrue("Everyday preset $preset peak $peak should stay whisper-soft (<= 0.28f)", peak <= 0.28f)
            peak
        }

        rareMomentPresets.forEach { preset ->
            val peak = CozyAudioSynthesizer.synthesizeFloat(preset).maxOf { abs(it) }
            assertTrue(
                "Rare moment $preset peak $peak should bloom noticeably richer (>= 1.5x) than everyday max $maxEverydayPeak",
                peak >= maxEverydayPeak * 1.5f
            )
            assertTrue(
                "Rare moment $preset peak $peak must still stay gentle (<= $SOFT_PEAK_CEILING)",
                peak <= SOFT_PEAK_CEILING + 0.001f
            )
        }
    }

    @Test
    fun vocalVarietyScheduler_avoidsRepetitionEnforcesCooldownAndBoundsPitchVolume() {
        val scheduler = VocalVarietyScheduler(minCooldownMs = 650L)
        val rng = Random(2026)

        // Cooldown suppression within 650ms unless forced
        val first = scheduler.selectNext(CatVocalMood.CONTENT, nowMs = 1_000L, force = false, random = rng)
        assertNotNull(first)
        val suppressed = scheduler.selectNext(CatVocalMood.CONTENT, nowMs = 1_400L, force = false, random = rng)
        assertNull("Vocal triggered within cooldown should be suppressed", suppressed)
        val afterCooldown = scheduler.selectNext(CatVocalMood.CONTENT, nowMs = 1_700L, force = false, random = rng)
        assertNotNull(afterCooldown)

        // Zero immediate repeats across 30 forced selections across moods
        val moods = CatVocalMood.entries
        var prevVariant: CatVocalVariant? = null
        val seenVariants = mutableSetOf<CatVocalVariant>()
        for (i in 0 until 30) {
            val mood = moods[i % moods.size]
            val pick = scheduler.selectNext(mood, nowMs = 2_000L + i * 100L, force = true, random = rng)!!
            if (prevVariant != null) {
                assertFalse(
                    "Vocal variant $prevVariant repeated back-to-back on step $i ($mood)",
                    pick.variant == prevVariant
                )
            }
            assertTrue("Pitch ${pick.pitch} out of natural range", pick.pitch in 0.85f..1.16f)
            assertTrue("Speed ${pick.speed} out of natural range", pick.speed in 0.85f..1.15f)
            assertTrue("Volume ${pick.volume} exceeds whisper-soft ceiling", pick.volume in 0.07f..0.18f)
            prevVariant = pick.variant
            seenVariants.add(pick.variant)
        }
        assertTrue("Expected rich vocal variety (saw ${seenVariants.size})", seenVariants.size >= 5)
    }

    @Test
    fun ambienceGenerator_producesSmoothNonLoopingGentleAudioAcrossAllRoomsAndWeathers() {
        val gen = AmbienceStreamGenerator(seed = 4242L)
        val rooms: List<HouseRoom?> = listOf(null) + HouseRoom.entries
        val blockA = ShortArray(1024)
        val blockB = ShortArray(1024)

        var lastSample = 0
        rooms.forEach { room ->
            WorldWeather.entries.forEach { weather ->
                listOf(false, true).forEach { isNight ->
                    listOf(false, true).forEach { isSleeping ->
                        gen.setTargetScene(AmbienceScene(room, weather, isNight, isSleeping))
                        gen.renderNextBlock(blockA, fadeMultiplier = 1f)
                        gen.renderNextBlock(blockB, fadeMultiplier = 1f)

                        var maxNorm = 0f
                        for (s in blockA) {
                            val norm = abs(s.toFloat() / 32767f)
                            if (norm > maxNorm) maxNorm = norm
                        }
                        assertTrue("Ambience peak $maxNorm too loud for $room/$weather", maxNorm <= 0.12f)

                        val deltaAtTransition = abs(blockA[0] - lastSample) / 32767f
                        assertTrue(
                            "Click discontinuity ($deltaAtTransition) at scene transition $room/$weather",
                            deltaAtTransition < 0.08f
                        )
                        assertFalse(
                            "Consecutive ambience blocks must never be identical loops",
                            blockA.contentEquals(blockB)
                        )
                        lastSample = blockB.last().toInt()
                    }
                }
            }
        }
    }

    @Test
    fun ambienceGenerator_containsZeroSustainedTonalDronesAcrossAllSeasonsAndRooms() {
        val droneFreqs = doubleArrayOf(220.0, 293.66, 329.63, 349.23, 392.0, 440.0, 493.88, 523.25)
        val totalSamples = AMBIENCE_SAMPLE_RATE * 2
        val block = ShortArray(1024)
        val scenes = buildList {
            SeasonalTheme.entries.forEach { season ->
                add(AmbienceScene(null, WorldWeather.SUNNY_BREEZE, isNight = false, isSleeping = false, season = season))
                add(AmbienceScene(HouseRoom.LIVING_ROOM, WorldWeather.FULL_MOON, isNight = true, isSleeping = false, season = season))
            }
            add(AmbienceScene(HouseRoom.OUTDOOR_CATIO, WorldWeather.GENTLE_RAIN, isNight = false, isSleeping = false, season = SeasonalTheme.CHRISTMAS))
        }

        scenes.forEach { scene ->
            val gen = AmbienceStreamGenerator(seed = 2026L)
            gen.setTargetScene(scene)
            // Warm up 1.5s so crossfade weights reach steady state
            repeat(32) {
                gen.renderNextBlock(block, fadeMultiplier = 1f)
            }

            val samples = DoubleArray(totalSamples)
            var idx = 0
            while (idx < totalSamples) {
                gen.renderNextBlock(block, fadeMultiplier = 1f)
                val take = minOf(block.size, totalSamples - idx)
                for (i in 0 until take) {
                    samples[idx++] = block[i].toDouble() / 32767.0
                }
            }

            val rms = sqrt(samples.sumOf { it * it } / totalSamples)
            assertTrue("Expected subtle non-zero ambience for $scene", rms in 0.0005..0.05)

            droneFreqs.forEach { freq ->
                var cosSum = 0.0
                var sinSum = 0.0
                val w = 2.0 * PI * freq / AMBIENCE_SAMPLE_RATE
                for (n in samples.indices) {
                    val s = samples[n]
                    cosSum += s * cos(w * n)
                    sinSum += s * sin(w * n)
                }
                val toneAmp = 2.0 * hypot(cosSum, sinSum) / totalSamples
                assertTrue(
                    "Unexpected sustained tonal drone at $freq Hz for $scene (amp=$toneAmp)",
                    toneAmp < 0.0012
                )
            }
        }
    }
}

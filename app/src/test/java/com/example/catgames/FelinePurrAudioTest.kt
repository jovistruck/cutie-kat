package com.example.catgames

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

class FelinePurrAudioTest {

    private fun computeBandEnergy(
        samples: FloatArray,
        startIdx: Int,
        length: Int,
        sampleRate: Int,
        minHz: Double,
        maxHz: Double
    ): Double {
        var total = 0.0
        val kMin = ((minHz * length) / sampleRate).toInt().coerceAtLeast(1)
        val kMax = ((maxHz * length) / sampleRate).toInt().coerceAtMost(length / 2 - 1)
        for (k in kMin..kMax) {
            val w = 2.0 * PI * k / length
            val coeff = 2.0 * cos(w)
            var s1 = 0.0
            var s2 = 0.0
            for (i in 0 until length) {
                val win = 0.5 - 0.5 * cos(2.0 * PI * i / (length - 1))
                val s0 = samples[startIdx + i] * win + coeff * s1 - s2
                s2 = s1
                s1 = s0
            }
            val magSq = (s1 * s1 + s2 * s2 - coeff * s1 * s2).coerceAtLeast(0.0)
            total += magSq
        }
        return total
    }

    @Test
    fun felinePurrSpectrum_isWarmBalancedAcrossDevicesWithNearZeroMetallicHarshness() {
        val gen = FelinePurrStreamGenerator(seed = 202607L)
        val warmup = FloatArray(PURR_SAMPLE_RATE)
        gen.renderNextBlockFloat(warmup, targetGain = 0.42f)

        val window = 8192
        val analysis = FloatArray(window * 2)
        gen.renderNextBlockFloat(analysis, targetGain = 0.42f)

        var mean = 0.0
        for (s in analysis) {
            mean += s
        }
        mean /= analysis.size
        assertTrue("DC offset too large: $mean", abs(mean) < 0.003)

        val eSubRattle = computeBandEnergy(analysis, window / 2, window, PURR_SAMPLE_RATE, 5.0, 35.0)
        val eLowWarm = computeBandEnergy(analysis, window / 2, window, PURR_SAMPLE_RATE, 60.0, 140.0)
        val eThroatFormant = computeBandEnergy(analysis, window / 2, window, PURR_SAMPLE_RATE, 140.0, 420.0)
        val eUpperWarm = computeBandEnergy(analysis, window / 2, window, PURR_SAMPLE_RATE, 420.0, 650.0)
        val eMetallic = computeBandEnergy(analysis, window / 2, window, PURR_SAMPLE_RATE, 1200.0, 8000.0)
        val eTotal = (computeBandEnergy(analysis, window / 2, window, PURR_SAMPLE_RATE, 5.0, 8000.0)).coerceAtLeast(1e-12)

        val warmFraction = (eLowWarm + eThroatFormant + eUpperWarm) / eTotal
        val lowWarmFraction = eLowWarm / eTotal
        val throatFraction = eThroatFormant / eTotal
        val metallicFraction = eMetallic / eTotal
        val subRattleFraction = eSubRattle / eTotal

        assertTrue(
            "Warm 60-650Hz band should dominate purr energy (got ${warmFraction * 100}%)",
            warmFraction >= 0.80
        )
        assertTrue(
            "Headphone chest warmth 60-140Hz should be balanced (>= 18%, got ${lowWarmFraction * 100}%)",
            lowWarmFraction >= 0.18
        )
        assertTrue(
            "Speaker-friendly throat formants 140-420Hz should be balanced (>= 18%, got ${throatFraction * 100}%)",
            throatFraction >= 0.18
        )
        assertTrue(
            "Metallic/harsh >1200Hz energy must be near-zero (< 1.5%, got ${metallicFraction * 100}%)",
            metallicFraction < 0.015
        )
        assertTrue(
            "Sub-35Hz mechanical speaker rattle should stay minimal (< 4%, got ${subRattleFraction * 100}%)",
            subRattleFraction < 0.04
        )
    }

    @Test
    fun felinePurrStream_hasNaturalTwoPhaseBreathingCadenceAndNoRepetitiveLooping() {
        val gen = FelinePurrStreamGenerator(seed = 9091L)
        val totalSeconds = 12
        val samples = FloatArray(PURR_SAMPLE_RATE * totalSeconds)
        val block = FloatArray(1024)
        var offset = 0
        while (offset < samples.size) {
            val count = minOf(block.size, samples.size - offset)
            val slice = if (count == block.size) block else FloatArray(count)
            gen.renderNextBlockFloat(slice, targetGain = 0.42f)
            slice.copyInto(samples, destinationOffset = offset)
            offset += count
        }

        // Skip initial 0.7s attack, measure 250ms RMS windows across the remaining stream
        val winSize = PURR_SAMPLE_RATE / 4
        val startOffset = (PURR_SAMPLE_RATE * 0.7).toInt()
        val rmsList = mutableListOf<Double>()
        var pos = startOffset
        while (pos + winSize <= samples.size) {
            var sq = 0.0
            for (i in 0 until winSize) {
                val v = samples[pos + i].toDouble()
                sq += v * v
            }
            rmsList.add(sqrt(sq / winSize))
            pos += winSize
        }

        val maxRms = rmsList.max()
        val minRms = rmsList.min()
        assertTrue("Purr must never drop to silent dead gaps (minRms=$minRms)", minRms >= 0.012)
        val dynamicRatio = maxRms / minRms.coerceAtLeast(1e-6)
        assertTrue(
            "Two-phase breathing should modulate naturally between inhale and exhale (ratio=$dynamicRatio)",
            dynamicRatio in 1.35..6.0
        )

        // Verify consecutive 2-second segments never repeat identically
        val twoSec = PURR_SAMPLE_RATE * 2
        val segA = samples.sliceArray(PURR_SAMPLE_RATE until PURR_SAMPLE_RATE + twoSec)
        val segB = samples.sliceArray(PURR_SAMPLE_RATE + twoSec until PURR_SAMPLE_RATE + twoSec * 2)
        assertFalse("Purr stream must evolve organically without fixed mechanical loops", segA.contentEquals(segB))
    }

    @Test
    fun felinePurrStream_isArtifactFreeHasSmoothFadesAndGlidesQuietlyOnStop() {
        val gen = FelinePurrStreamGenerator(seed = 4242L)
        val block = FloatArray(1024)

        var maxPeak = 0f
        var maxDelta = 0f
        var prevSample = 0f
        var startSq = 0.0
        val edgeCount = (0.015 * PURR_SAMPLE_RATE).toInt()

        // Render 4 seconds active purr
        for (b in 0 until 172) {
            gen.renderNextBlockFloat(block, targetGain = 0.44f, warmthBias = 0.1f)
            for (i in block.indices) {
                val s = block[i]
                assertTrue("Sample must be finite", s.isFinite())
                val a = abs(s)
                if (a > maxPeak) maxPeak = a
                val globalIdx = b * block.size + i
                if (globalIdx > 0) {
                    val delta = abs(s - prevSample)
                    if (delta > maxDelta) maxDelta = delta
                }
                if (globalIdx < edgeCount) {
                    startSq += s * s
                }
                prevSample = s
            }
        }

        val startRms = sqrt(startSq / edgeCount)
        assertTrue("Fade-in head must start gently without clicks (startRms=$startRms)", startRms < 0.02)
        assertTrue("Active purr peak $maxPeak must stay balanced in 0.12f..0.58f", maxPeak in 0.12f..0.58f)
        assertTrue("No pops or harsh step jumps allowed (maxDelta=$maxDelta)", maxDelta < 0.045f)

        // Trigger smooth fade-out (targetGain = 0f) and verify clean glide to < 0.002f with zero click
        for (b in 0 until 120) {
            gen.renderNextBlockFloat(block, targetGain = 0f, warmthBias = 0.1f)
            val transitionDelta = abs(block[0] - prevSample)
            assertTrue("Fade-out transition discontinuity ($transitionDelta)", transitionDelta < 0.03f)
            prevSample = block.last()
        }
        assertTrue("Current gain level must glide smoothly to near-zero", gen.currentGainLevel() < 0.002f)
    }

    @Test
    fun seamlessPurrLoop_wrapsCleanlyWithImperceptibleTransition() {
        val loop = FelinePurrSynthesizer.synthesizeSeamlessLoop(durationSec = 4.8, seed = 202607L)
        assertEquals((4.8 * PURR_SAMPLE_RATE).toInt(), loop.size)

        var peak = 0f
        var sq = 0.0
        for (s in loop) {
            assertTrue(s.isFinite())
            val a = abs(s)
            if (a > peak) peak = a
            sq += s * s
        }
        val rms = sqrt(sq / loop.size)
        val wrapDiscontinuity = abs(loop.first() - loop.last())

        assertTrue("Loop peak should remain clean and unclipped ($peak)", peak in 0.10f..0.55f)
        assertTrue("Loop should contain audible warm energy ($rms)", rms >= 0.03)
        assertTrue("Seamless loop seam must have near-zero discontinuity ($wrapDiscontinuity)", wrapDiscontinuity < 0.01f)
    }
}

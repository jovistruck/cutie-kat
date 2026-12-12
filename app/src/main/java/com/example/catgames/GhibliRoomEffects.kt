package com.example.catgames

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Hand-painted Studio Ghibli 2D sky, Japanese Yanaka/Kyoto rooftop silhouettes,
 * sunlit dust-mote shafts, soft watercolor rain, sakura petals, visiting songbirds,
 * rare events (Golden Butterfly & Spirit Ghost Mouse), and special reaction visuals.
 */
fun DrawScope.drawGhibliWindowSkyAndJapaneseRoofs(
    left: Float,
    top: Float,
    width: Float,
    height: Float,
    weather: WorldWeather,
    isWindowNight: Boolean,
    idleTimeSec: Float,
    season: SeasonalTheme = SeasonalTheme.SPRING
) {
    val palette = seasonalPaletteFor(season)
    val effectiveNight = isWindowNight || weather == WorldWeather.FULL_MOON
    val skyColors = when {
        effectiveNight && season == SeasonalTheme.SPOOKY_HALLOWEEN ->
            listOf(Color(0xFF1F183D), Color(0xFF3E2D6B), Color(0xFF6B4882))
        effectiveNight -> listOf(Color(0xFF172243), Color(0xFF2B3E6B), Color(0xFF475C8D))
        weather == WorldWeather.GENTLE_RAIN -> listOf(Color(0xFF7B93A4), Color(0xFFA6BBC7), Color(0xFFD5E1E6))
        weather == WorldWeather.GOLDEN_HOUR -> listOf(Color(0xFFE8936C), Color(0xFFF6BE8A), Color(0xFFFDE6B8))
        else -> listOf(palette.windowSkyDayTop, palette.windowSkyDayMid, palette.windowSkyDayBottom)
    }

    clipRect(left = left, top = top, right = left + width, bottom = top + height) {
        drawRect(
            brush = Brush.verticalGradient(skyColors, startY = top, endY = top + height),
            topLeft = Offset(left, top),
            size = Size(width, height)
        )

        // Moon / Sun
        val orbX = left + width * 0.72f
        val orbY = top + height * 0.28f
        if (effectiveNight) {
            val moonR = minOf(width, height) * 0.14f
            drawCircle(Color(0xFFFFF8D6).copy(alpha = 0.25f), radius = moonR * 1.9f, center = Offset(orbX, orbY))
            drawCircle(Color(0xFFFFF8DC), radius = moonR, center = Offset(orbX, orbY))
            if (weather != WorldWeather.FULL_MOON) {
                drawCircle(skyColors[0], radius = moonR * 0.80f, center = Offset(orbX - moonR * 0.36f, orbY - moonR * 0.20f))
            }
            // Soft twinkling stars
            for (s in 0..5) {
                val sx = left + width * (0.14f + s * 0.14f)
                val sy = top + height * (0.16f + (s % 3) * 0.14f)
                val tw = 0.35f + 0.65f * abs(sin(idleTimeSec * 2.2f + s * 1.3f))
                drawCircle(Color(0xFFFFFDE7).copy(alpha = tw), radius = 1.8.dp.toPx(), center = Offset(sx, sy))
            }
        } else {
            val sunR = minOf(width, height) * 0.13f
            drawCircle(Color(0xFFFFF1A8).copy(alpha = 0.32f), radius = sunR * 2.0f, center = Offset(orbX, orbY))
            drawCircle(Color(0xFFFFF3C4), radius = sunR, center = Offset(orbX, orbY))
            // Painterly drifting Ghibli clouds
            val drift = ((idleTimeSec * 3.dp.toPx()) % (width + 40.dp.toPx())) - 20.dp.toPx()
            val cx = left + drift
            val cy = top + height * 0.36f
            val cloudTint = if (weather == WorldWeather.GOLDEN_HOUR) Color(0xFFFFE5CC) else Color(0xFFFCFBF5)
            drawCircle(cloudTint.copy(alpha = 0.86f), radius = 10.dp.toPx(), center = Offset(cx, cy))
            drawCircle(cloudTint.copy(alpha = 0.90f), radius = 13.dp.toPx(), center = Offset(cx + 11.dp.toPx(), cy - 3.dp.toPx()))
            drawCircle(cloudTint.copy(alpha = 0.84f), radius = 9.dp.toPx(), center = Offset(cx + 22.dp.toPx(), cy))
        }

        // Distant lush Japanese hillside adapted per active season
        val hillColor = if (effectiveNight) Color(0xFF213748) else palette.hillFar
        drawOval(
            color = hillColor,
            topLeft = Offset(left - width * 0.1f, top + height * 0.66f),
            size = Size(width * 0.72f, height * 0.45f)
        )
        drawOval(
            color = if (effectiveNight) Color(0xFF1A2B3C) else palette.hillNear,
            topLeft = Offset(left + width * 0.32f, top + height * 0.62f),
            size = Size(width * 0.80f, height * 0.48f)
        )

        // Silhouetted chic Japanese curved kawara-tiled rooftops of Cat City!
        val roofColor = if (effectiveNight) Color(0xFF172033) else palette.roofColor.copy(alpha = 0.78f)
        val roofY = top + height * 0.82f
        val roof1 = Path().apply {
            moveTo(left + width * 0.06f, roofY + 12.dp.toPx())
            lineTo(left + width * 0.08f, roofY)
            quadraticTo(left + width * 0.24f, roofY - 10.dp.toPx(), left + width * 0.42f, roofY)
            lineTo(left + width * 0.44f, roofY + 12.dp.toPx())
            close()
        }
        drawPath(roof1, color = roofColor)
        val roof2 = Path().apply {
            moveTo(left + width * 0.56f, roofY + 14.dp.toPx())
            lineTo(left + width * 0.58f, roofY - 3.dp.toPx())
            quadraticTo(left + width * 0.76f, roofY - 14.dp.toPx(), left + width * 0.94f, roofY - 3.dp.toPx())
            lineTo(left + width * 0.96f, roofY + 14.dp.toPx())
            close()
        }
        drawPath(roof2, color = roofColor)
        // Seasonal window accents: snow-capped roofs (Winter/Christmas), cherry blossom canopy (Sakura),
        // or a cute perched black cat silhouette on the neighbor's moonlit roof (Halloween)!
        if (season == SeasonalTheme.SNOWY_WINTER || season == SeasonalTheme.CHRISTMAS) {
            drawLine(
                color = Color.White.copy(alpha = 0.88f),
                start = Offset(left + width * 0.08f, roofY),
                end = Offset(left + width * 0.42f, roofY),
                strokeWidth = 2.6.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color.White.copy(alpha = 0.88f),
                start = Offset(left + width * 0.58f, roofY - 3.dp.toPx()),
                end = Offset(left + width * 0.94f, roofY - 3.dp.toPx()),
                strokeWidth = 2.6.dp.toPx(),
                cap = StrokeCap.Round
            )
            for (s in 0..7) {
                val ph = ((idleTimeSec * 1.1f + s * 0.16f) % 1f)
                val sx = left + width * ((s * 0.14f + 0.06f) % 0.92f)
                val sy = top + ph * height
                drawCircle(Color.White.copy(alpha = 0.80f), 1.6.dp.toPx(), Offset(sx, sy))
            }
        } else if (season == SeasonalTheme.SAKURA_FLOWER) {
            drawCircle(Color(0xFFF8BBD0).copy(alpha = 0.85f), 8.dp.toPx(), Offset(left + width * 0.18f, roofY - 4.dp.toPx()))
            drawCircle(Color(0xFFF48FB1).copy(alpha = 0.75f), 6.dp.toPx(), Offset(left + width * 0.25f, roofY - 7.dp.toPx()))
        } else if (season == SeasonalTheme.SPOOKY_HALLOWEEN) {
            val silhouetteX = left + width * 0.25f
            val silhouetteY = roofY - 8.dp.toPx()
            drawCircle(Color(0xFF1F1A2E), 3.6.dp.toPx(), Offset(silhouetteX, silhouetteY))
            drawCircle(Color(0xFF1F1A2E), 2.5.dp.toPx(), Offset(silhouetteX, silhouetteY - 4.2.dp.toPx()))
            drawCircle(Color(0xFFFFD54F), 0.7.dp.toPx(), Offset(silhouetteX - 0.9.dp.toPx(), silhouetteY - 4.5.dp.toPx()))
            drawCircle(Color(0xFFFFD54F), 0.7.dp.toPx(), Offset(silhouetteX + 0.9.dp.toPx(), silhouetteY - 4.5.dp.toPx()))
        }
        // Tiny warm glowing shoji window light on distant neighbor's house at night
        if (effectiveNight) {
            drawRect(
                color = Color(0xFFFFD57E).copy(alpha = 0.85f),
                topLeft = Offset(left + width * 0.72f, roofY + 2.dp.toPx()),
                size = Size(6.dp.toPx(), 6.dp.toPx())
            )
        }

        // Gentle watercolor rain streaks visible outside window when raining
        if (weather == WorldWeather.GENTLE_RAIN) {
            val dropColor = Color(0xFFE3F2FD).copy(alpha = 0.65f)
            for (r in 0..10) {
                val phase = ((idleTimeSec * 2.4f + r * 0.17f) % 1f)
                val rx = left + width * ((r * 0.13f + 0.05f) % 0.92f)
                val ry = top + phase * height
                drawLine(
                    color = dropColor,
                    start = Offset(rx, ry),
                    end = Offset(rx - 3.dp.toPx(), ry + 10.dp.toPx()),
                    strokeWidth = 1.4.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

/**
 * Draws soft diagonal Studio Ghibli sunbeams, drifting golden dust motes, cherry-blossom petals,
 * visiting Japanese songbirds in the Outdoor Catio, and soft rain puddles during Soft Rain.
 */
fun DrawScope.drawGhibliAtmosphereLayer(
    room: HouseRoom,
    weather: WorldWeather,
    isWindowNight: Boolean,
    w: Float,
    h: Float,
    floorTop: Float,
    idleTimeSec: Float,
    collectedStickersCount: Int = 0,
    season: SeasonalTheme = SeasonalTheme.SPRING
) {
    val dpPx = 1.dp.toPx()
    val effectiveNight = isWindowNight || weather == WorldWeather.FULL_MOON

    // 1. Diagonal warm sunlit Ghibli light shafts & drifting golden dust motes
    if (!effectiveNight && weather != WorldWeather.GENTLE_RAIN) {
        val beamColor = if (weather == WorldWeather.GOLDEN_HOUR) {
            Color(0xFFFFCA80).copy(alpha = 0.18f)
        } else {
            Color(0xFFFFF6C8).copy(alpha = 0.16f)
        }
        val beamPath = Path().apply {
            moveTo(w * 0.56f, 0f)
            lineTo(w * 0.90f, 0f)
            lineTo(w * 0.54f, h)
            lineTo(w * 0.18f, h)
            close()
        }
        drawPath(beamPath, color = beamColor)

        // Lazily drifting golden dust motes catching the Ghibli sunbeam
        for (m in 0..9) {
            val mx = w * (0.24f + ((m * 0.13f + idleTimeSec * 0.012f) % 0.62f))
            val my = h * (0.14f + ((m * 0.17f + sin(idleTimeSec * 0.7f + m) * 0.04f) % 0.72f))
            val pulse = (0.35f + 0.55f * abs(sin(idleTimeSec * 1.5f + m))).coerceIn(0f, 0.85f)
            drawCircle(
                color = Color(0xFFFFF5C0).copy(alpha = pulse),
                radius = (1.6f + (m % 2) * 0.9f) * dpPx,
                center = Offset(mx, my)
            )
        }
    }

    // 2. Luminous silver moonbeam shaft on Full Moon nights
    if (weather == WorldWeather.FULL_MOON) {
        val moonBeam = Path().apply {
            moveTo(w * 0.58f, 0f)
            lineTo(w * 0.86f, 0f)
            lineTo(w * 0.50f, h)
            lineTo(w * 0.20f, h)
            close()
        }
        drawPath(moonBeam, color = Color(0xFFC5CAE9).copy(alpha = 0.15f))
    }

    // 3. Drifting seasonal cherry-blossom petals in Garden Sunroom & Outdoor Catio (during Spring & Sakura)
    if ((room == HouseRoom.GARDEN_SUNROOM || room == HouseRoom.OUTDOOR_CATIO) &&
        (season == SeasonalTheme.SPRING || season == SeasonalTheme.SAKURA_FLOWER)
    ) {
        for (pIdx in 0..5) {
            val fallT = ((idleTimeSec * 0.18f + pIdx * 0.19f) % 1f)
            val px = w * (0.10f + ((pIdx * 0.18f + sin(idleTimeSec * 1.1f + pIdx) * 0.06f) % 0.82f))
            val py = h * 0.08f + fallT * (h * 0.78f)
            withTransform({
                rotate(degrees = idleTimeSec * 35f + pIdx * 55f, pivot = Offset(px, py))
            }) {
                drawOval(
                    color = Color(0xFFF8BBD0).copy(alpha = 0.82f),
                    topLeft = Offset(px - 3.5f * dpPx, py - 2f * dpPx),
                    size = Size(7f * dpPx, 4f * dpPx)
                )
            }
        }
    }

    // 4. Outdoor Catio Dynamic Visitors: Perched Japanese Songbird + Rain Puddles
    if (room == HouseRoom.OUTDOOR_CATIO) {
        // Charming little Japanese bush-warbler perched near upper-right cedar frame
        val birdX = w * 0.91f
        val birdY = floorTop - 68f * dpPx + sin(idleTimeSec * 3.2f) * 2.5f * dpPx
        drawOval(Color(0xFF9CCC65), Offset(birdX - 8f * dpPx, birdY - 5f * dpPx), Size(15f * dpPx, 10f * dpPx))
        drawCircle(Color(0xFFAED581), radius = 5f * dpPx, center = Offset(birdX - 6f * dpPx, birdY - 4f * dpPx))
        drawCircle(Color(0xFF263238), radius = 1.2f * dpPx, center = Offset(birdX - 8f * dpPx, birdY - 5f * dpPx))
        // Tiny golden beak
        val beak = Path().apply {
            moveTo(birdX - 10.5f * dpPx, birdY - 4f * dpPx)
            lineTo(birdX - 14.5f * dpPx, birdY - 2.5f * dpPx)
            lineTo(birdX - 10.5f * dpPx, birdY - 1.5f * dpPx)
            close()
        }
        drawPath(beak, color = Color(0xFFFFB300))

        // Rain streaks & shimmering puddles on cedar deck when raining
        if (weather == WorldWeather.GENTLE_RAIN) {
            for (r in 0..14) {
                val rPhase = ((idleTimeSec * 2.8f + r * 0.13f) % 1f)
                val rx = w * ((r * 0.09f + 0.04f) % 0.94f)
                val ry = rPhase * floorTop
                drawLine(
                    color = Color(0xFFBBDEFB).copy(alpha = 0.55f),
                    start = Offset(rx, ry),
                    end = Offset(rx - 3f * dpPx, ry + 11f * dpPx),
                    strokeWidth = 1.3f * dpPx,
                    cap = StrokeCap.Round
                )
            }
            // Shimmering rain puddles on the patio deck
            val ripple = ((idleTimeSec * 1.4f) % 1f)
            val p1X = w * 0.24f
            val p1Y = floorTop + (h - floorTop) * 0.56f
            drawOval(Color(0xFF81D4FA).copy(alpha = 0.42f), Offset(p1X - 24f * dpPx, p1Y - 6f * dpPx), Size(48f * dpPx, 12f * dpPx))
            drawOval(
                Color.White.copy(alpha = (1f - ripple) * 0.55f),
                Offset(p1X - (8f + ripple * 14f) * dpPx, p1Y - (2f + ripple * 3.5f) * dpPx),
                Size((16f + ripple * 28f) * dpPx, (4f + ripple * 7f) * dpPx),
                style = Stroke(width = 1.2f * dpPx)
            )
        }
    }

    // 5. Cat Palace Achievement Wall Plaques (reflecting player's earned Keepsake Stickers!)
    if (room == HouseRoom.ROYAL_CASTLE && collectedStickersCount > 0) {
        val visiblePlaques = collectedStickersCount.coerceAtMost(5)
        for (idx in 0 until visiblePlaques) {
            val px = w * (0.14f + idx * 0.048f)
            val py = h * 0.20f
            drawRoundRect(
                color = Color(0xFFFFD54F),
                topLeft = Offset(px - 6f * dpPx, py - 8f * dpPx),
                size = Size(12f * dpPx, 16f * dpPx),
                cornerRadius = CornerRadius(3f * dpPx, 3f * dpPx)
            )
            drawCircle(
                color = Color(0xFF8E24AA),
                radius = 3.2f * dpPx,
                center = Offset(px, py)
            )
        }
    }
}

/**
 * Draws active rare events (Golden Butterfly & Spirit Ghost Mouse) and returns their current
 * normalized position `(nx, ny)` so tapping them cleanly catches/discovers them!
 */
fun computeRareEventNormalizedPosition(
    event: RareWorldEvent,
    idleTimeSec: Float
): Pair<Float, Float> = when (event) {
    RareWorldEvent.GOLDEN_BUTTERFLY -> {
        val nx = 0.50f + sin(idleTimeSec * 1.15f) * 0.30f
        val ny = 0.34f + cos(idleTimeSec * 2.1f) * 0.12f
        nx to ny
    }
    RareWorldEvent.GHOST_MOUSE -> {
        val nx = 0.50f + sin(idleTimeSec * 0.95f) * 0.32f
        val ny = 0.80f + sin(idleTimeSec * 4f) * 0.015f
        nx to ny
    }
    RareWorldEvent.RAIN_WINDOW_WATCH -> 0.65f to 0.25f
    RareWorldEvent.FULL_MOON_ZOOMIES -> 0.70f to 0.18f
    RareWorldEvent.STAR_VISITOR -> {
        val nx = 0.50f + sin(idleTimeSec * 0.85f) * 0.24f
        val ny = 0.28f + cos(idleTimeSec * 1.6f) * 0.06f
        nx to ny
    }
}

fun DrawScope.drawRareWorldEventOverlay(
    event: RareWorldEvent?,
    w: Float,
    h: Float,
    idleTimeSec: Float
) {
    if (event == null) return
    val dpPx = 1.dp.toPx()
    val (nx, ny) = computeRareEventNormalizedPosition(event, idleTimeSec)
    val ex = w * nx
    val ey = h * ny

    when (event) {
        RareWorldEvent.GOLDEN_BUTTERFLY -> {
            // Radiant shimmering Golden Butterfly (0.5% rare event!)
            val flap = 0.35f + 0.65f * abs(sin(idleTimeSec * 14f))
            val wingW = 13f * dpPx * flap
            drawCircle(Color(0xFFFFE082).copy(alpha = 0.32f), radius = 24f * dpPx, center = Offset(ex, ey))
            // Upper & lower golden wings
            drawOval(Color(0xFFFFD54F), Offset(ex - wingW - 1f * dpPx, ey - 10f * dpPx), Size(wingW, 13f * dpPx))
            drawOval(Color(0xFFFFD54F), Offset(ex + 1f * dpPx, ey - 10f * dpPx), Size(wingW, 13f * dpPx))
            drawOval(Color(0xFFFFB300), Offset(ex - wingW * 0.78f, ey + 1f * dpPx), Size(wingW * 0.75f, 9f * dpPx))
            drawOval(Color(0xFFFFB300), Offset(ex + 1f * dpPx, ey + 1f * dpPx), Size(wingW * 0.75f, 9f * dpPx))
            drawLine(Color(0xFF5D4037), Offset(ex, ey - 8f * dpPx), Offset(ex, ey + 8f * dpPx), strokeWidth = 2f * dpPx, cap = StrokeCap.Round)
            // Trailing golden stardust
            for (s in 1..3) {
                val sx = ex - s * 10f * dpPx * cos(idleTimeSec * 1.15f)
                val sy = ey + sin(idleTimeSec * 5f + s) * 6f * dpPx
                drawCircle(Color(0xFFFFF59D).copy(alpha = 0.85f - s * 0.22f), radius = (3.2f - s * 0.6f) * dpPx, center = Offset(sx, sy))
            }
        }

        RareWorldEvent.GHOST_MOUSE -> {
            // Luminous translucent Ghibli Spirit Ghost Mouse scurrying across the rug at night!
            val bob = sin(idleTimeSec * 6f) * 2.5f * dpPx
            drawCircle(Color(0xFF81D4FA).copy(alpha = 0.24f), radius = 24f * dpPx, center = Offset(ex, ey + bob))
            // Ethereal tail
            drawLine(
                color = Color(0xFFB3E5FC).copy(alpha = 0.72f),
                start = Offset(ex + 11f * dpPx, ey + bob),
                end = Offset(ex + 24f * dpPx, ey + bob - 6f * dpPx + sin(idleTimeSec * 10f) * 3f * dpPx),
                strokeWidth = 2.4f * dpPx,
                cap = StrokeCap.Round
            )
            // Translucent glowing body & ears
            drawOval(Color(0xFFE1F5FE).copy(alpha = 0.78f), Offset(ex - 13f * dpPx, ey - 8f * dpPx + bob), Size(26f * dpPx, 16f * dpPx))
            drawCircle(Color(0xFFB3E5FC).copy(alpha = 0.82f), radius = 5f * dpPx, center = Offset(ex - 8f * dpPx, ey - 9f * dpPx + bob))
            drawCircle(Color(0xFF00E5FF), radius = 2f * dpPx, center = Offset(ex - 8f * dpPx, ey - 1f * dpPx + bob))
        }

        RareWorldEvent.STAR_VISITOR -> {
            // Once-in-a-blue-moon glowing celestial orb drifting into the Outdoor Catio!
            val pulse = 0.85f + 0.20f * sin(idleTimeSec * 4.5f)
            val hue = (idleTimeSec * 72f) % 360f
            val auraColor = Color.hsv(hue, 0.62f, 0.98f)
            val auraColor2 = Color.hsv((hue + 120f) % 360f, 0.58f, 0.98f)
            // Outer shimmering prismatic aurora halo
            drawCircle(auraColor.copy(alpha = 0.22f), radius = 34f * dpPx * pulse, center = Offset(ex, ey))
            drawCircle(auraColor2.copy(alpha = 0.30f), radius = 22f * dpPx * pulse, center = Offset(ex, ey))
            // Luminous floating starlight disc & translucent dome
            drawOval(
                color = Color(0xFFE0F7FA).copy(alpha = 0.88f),
                topLeft = Offset(ex - 16f * dpPx, ey - 5f * dpPx),
                size = Size(32f * dpPx, 11f * dpPx)
            )
            drawCircle(Color(0xFFFFFDE7), radius = 8f * dpPx, center = Offset(ex, ey - 2f * dpPx))
            drawOval(
                color = auraColor.copy(alpha = 0.78f),
                topLeft = Offset(ex - 20f * dpPx, ey - 3f * dpPx),
                size = Size(40f * dpPx, 8f * dpPx),
                style = Stroke(width = 1.8f * dpPx)
            )
            // Orbiting starlight motes
            for (m in 0..4) {
                val angle = idleTimeSec * 2.6f + m * (2f * PI.toFloat() / 5f)
                val mx = ex + cos(angle) * 24f * dpPx
                val my = ey + sin(angle) * 10f * dpPx
                val moteColor = Color.hsv((hue + m * 68f) % 360f, 0.65f, 1f)
                drawCircle(moteColor.copy(alpha = 0.90f), radius = 2.4f * dpPx, center = Offset(mx, my))
            }
        }

        else -> Unit
    }
}

/**
 * Draws visual effects for rare & discovery animations (Moonwalk notes, Rainbow Zoomies ribbon,
 * Royal Stretch sun-glint, Galaxy Purr stardust, Lap Nap hearts, Raindrop Chase splashes,
 * Gift blossom, Bedroom Sleep Dream Bubble, and petting Heart Bursts).
 */
fun DrawScope.drawSpecialReactionAndAffectionEffects(
    action: PetAction?,
    progress: Float,
    w: Float,
    h: Float,
    catOffsetXDp: Float,
    catOffsetYDp: Float,
    showDreamBubble: Boolean,
    heartBurstProgress: Float,
    heartBurstCount: Int,
    idleTimeSec: Float
) {
    val dpPx = 1.dp.toPx()
    val catCenterX = w * 0.5f + catOffsetXDp * dpPx
    val catCenterY = h * 0.5f + catOffsetYDp * dpPx

    // 1. Floating Watercolor Affection Hearts when petting Cutie Kat
    if (heartBurstProgress in 0.01f..0.99f && heartBurstCount > 0) {
        val fade = (1f - heartBurstProgress).coerceIn(0f, 1f)
        for (i in 0 until heartBurstCount) {
            val spread = (i - (heartBurstCount - 1) * 0.5f) * 14f * dpPx
            val hx = catCenterX + spread + sin(heartBurstProgress * 8f + i) * 5f * dpPx
            val hy = catCenterY - 46f * dpPx - heartBurstProgress * 64f * dpPx - (i % 2) * 10f * dpPx
            val hColor = if (i % 2 == 0) Color(0xFFF06292).copy(alpha = fade) else Color(0xFFFFB74D).copy(alpha = fade)
            drawCircle(hColor, radius = 4.2f * dpPx, center = Offset(hx - 2.6f * dpPx, hy))
            drawCircle(hColor, radius = 4.2f * dpPx, center = Offset(hx + 2.6f * dpPx, hy))
            val tip = Path().apply {
                moveTo(hx - 6.4f * dpPx, hy + 1.5f * dpPx)
                lineTo(hx + 6.4f * dpPx, hy + 1.5f * dpPx)
                lineTo(hx, hy + 9f * dpPx)
                close()
            }
            drawPath(tip, color = hColor)
        }
    }

    // 2. Bedroom Sleep Dream Bubble (Secret: pet while sleeping in Bedroom!)
    if (showDreamBubble) {
        val bx = (catCenterX + 46f * dpPx).coerceAtMost(w - 48f * dpPx)
        val by = (catCenterY - 76f * dpPx + sin(idleTimeSec * 2.5f) * 4f * dpPx).coerceAtLeast(38f * dpPx)
        // Little thought dots leading up to the dream cloud
        drawCircle(Color.White.copy(alpha = 0.88f), radius = 4f * dpPx, center = Offset(bx - 24f * dpPx, by + 26f * dpPx))
        drawCircle(Color.White.copy(alpha = 0.90f), radius = 6f * dpPx, center = Offset(bx - 16f * dpPx, by + 18f * dpPx))
        // Fluffy Ghibli watercolor dream cloud
        drawCircle(Color.White.copy(alpha = 0.94f), radius = 22f * dpPx, center = Offset(bx, by))
        drawCircle(Color.White.copy(alpha = 0.94f), radius = 16f * dpPx, center = Offset(bx - 16f * dpPx, by + 3f * dpPx))
        drawCircle(Color.White.copy(alpha = 0.94f), radius = 16f * dpPx, center = Offset(bx + 16f * dpPx, by + 3f * dpPx))
        // Dreaming of a tiny blue fish & golden star inside the cloud!
        drawOval(Color(0xFF4FC3F7), Offset(bx - 12f * dpPx, by - 5f * dpPx), Size(18f * dpPx, 10f * dpPx))
        val fTail = Path().apply {
            moveTo(bx + 5f * dpPx, by)
            lineTo(bx + 13f * dpPx, by - 6f * dpPx)
            lineTo(bx + 13f * dpPx, by + 6f * dpPx)
            close()
        }
        drawPath(fTail, color = Color(0xFF0288D1))
        drawCircle(Color(0xFFFFD54F), radius = 3.5f * dpPx, center = Offset(bx - 14f * dpPx, by - 10f * dpPx))
    }

    // 3. Action-specific magical Ghibli visuals
    when (action) {
        PetAction.RAINBOW_ZOOMIES -> {
            // Flowing 5-band pastel watercolor Ghibli rainbow ribbon trailing behind Cutie Kat!
            val rainbow = listOf(
                Color(0xFFFF8A80),
                Color(0xFFFFD180),
                Color(0xFFFFFF8D),
                Color(0xFFA5D6A7),
                Color(0xFF81D4FA),
                Color(0xFFCE93D8)
            )
            rainbow.forEachIndexed { idx, col ->
                val bandY = catCenterY + (idx - 2.5f) * 5f * dpPx
                val ribbon = Path().apply {
                    moveTo(catCenterX, bandY)
                    quadraticTo(
                        w * 0.5f,
                        bandY + sin(progress * PI.toFloat() * 6f + idx) * 24f * dpPx,
                        w * 0.5f - (catCenterX - w * 0.5f) * 0.55f,
                        bandY + 12f * dpPx
                    )
                }
                drawPath(
                    path = ribbon,
                    color = col.copy(alpha = 0.62f),
                    style = Stroke(width = 4.5f * dpPx, cap = StrokeCap.Round)
                )
            }
        }

        PetAction.GALAXY_PURR -> {
            // Soft floating constellations, glowing stars & stardust aura
            val env = sin(progress * PI.toFloat()).coerceIn(0f, 1f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF7E57C2).copy(alpha = 0.28f * env), Color.Transparent),
                    center = Offset(catCenterX, catCenterY),
                    radius = 92f * dpPx
                ),
                radius = 92f * dpPx,
                center = Offset(catCenterX, catCenterY)
            )
            for (s in 0..9) {
                val ang = (s * 36f + progress * 240f) * (PI.toFloat() / 180f)
                val dist = (46f + (s % 3) * 18f) * dpPx
                val sx = catCenterX + cos(ang) * dist
                val sy = catCenterY + sin(ang) * dist * 0.65f
                drawCircle(
                    color = if (s % 2 == 0) Color(0xFFFFF59D).copy(alpha = env) else Color(0xFFB3E5FC).copy(alpha = env),
                    radius = (2.8f + (s % 2) * 1.4f) * dpPx,
                    center = Offset(sx, sy)
                )
            }
        }

        PetAction.MOONWALK -> {
            // Floating musical notes & shimmering floor sparkle trail under her gliding paws
            for (n in 0..4) {
                val nx = catCenterX + (n - 2) * 20f * dpPx
                val ny = catCenterY - 52f * dpPx - ((progress * 90f + n * 18f) % 36f) * dpPx
                drawCircle(Color(0xFFFFCA28).copy(alpha = 0.85f), radius = 3.5f * dpPx, center = Offset(nx, ny))
                drawLine(Color(0xFFFFCA28).copy(alpha = 0.85f), Offset(nx + 3f * dpPx, ny), Offset(nx + 3f * dpPx, ny - 10f * dpPx), strokeWidth = 2f * dpPx)
            }
        }

        PetAction.ROYAL_STRETCH -> {
            // Golden sunlit shimmer stars around majestic stretching cat
            val env = sin(progress * PI.toFloat()).coerceIn(0f, 1f)
            for (i in 0..5) {
                val ang = (i * 60f + progress * 120f) * (PI.toFloat() / 180f)
                val sx = catCenterX + cos(ang) * 56f * dpPx
                val sy = catCenterY - 12f * dpPx + sin(ang) * 38f * dpPx
                drawCircle(Color(0xFFFFD54F).copy(alpha = 0.85f * env), radius = 3.2f * dpPx, center = Offset(sx, sy))
            }
        }

        PetAction.LAP_NAP -> {
            // Warm hearth glow & floating sleepy pink hearts
            val env = sin(progress * PI.toFloat()).coerceIn(0f, 1f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFF8BBD0).copy(alpha = 0.30f * env), Color.Transparent),
                    center = Offset(catCenterX, catCenterY + 12f * dpPx),
                    radius = 86f * dpPx
                ),
                radius = 86f * dpPx,
                center = Offset(catCenterX, catCenterY + 12f * dpPx)
            )
            for (k in 0..2) {
                val hy = catCenterY - 40f * dpPx - ((progress * 60f + k * 20f) % 44f) * dpPx
                val hx = catCenterX + (k - 1) * 18f * dpPx
                drawCircle(Color(0xFFF06292).copy(alpha = 0.72f * env), radius = 4f * dpPx, center = Offset(hx, hy))
            }
        }

        PetAction.WATCH_RAIN -> {
            // Playful glistening raindrops tumbling down where Cutie Kat bats at them!
            for (d in 0..7) {
                val dropPhase = ((progress * 3.5f + d * 0.17f) % 1f)
                val dx = w * (0.28f + d * 0.065f)
                val dy = h * 0.14f + dropPhase * (h * 0.64f)
                drawOval(Color(0xFF4FC3F7).copy(alpha = 0.82f), Offset(dx - 3f * dpPx, dy - 5f * dpPx), Size(6f * dpPx, 10f * dpPx))
            }
        }

        PetAction.BRING_GIFT -> {
            // Hand-painted Sakura Blossom Gift carried lovingly in mouth & placed at your feet!
            val giftX = if (progress < 0.56f) catCenterX - 6f * dpPx else w * 0.50f
            val giftY = if (progress < 0.56f) catCenterY + 10f * dpPx else h * 0.87f
            drawCircle(Color(0xFFFFE082).copy(alpha = 0.40f), radius = 16f * dpPx, center = Offset(giftX, giftY))
            for (p in 0..4) {
                val ang = p * (2f * PI.toFloat() / 5f)
                drawCircle(
                    color = Color(0xFFF48FB1),
                    radius = 5.5f * dpPx,
                    center = Offset(giftX + cos(ang) * 5.5f * dpPx, giftY + sin(ang) * 5.5f * dpPx)
                )
            }
            drawCircle(Color(0xFFFFF59D), radius = 3.5f * dpPx, center = Offset(giftX, giftY))
        }

        PetAction.CHASE_BUTTERFLY -> {
            // Delicate hand-painted Ghibli pastel butterfly fluttering right above Cutie Kat's batting paws!
            val env = sin(progress * PI.toFloat()).coerceIn(0f, 1f)
            val bx = catCenterX + sin(progress * PI.toFloat() * 3f) * 34f * dpPx
            val by = catCenterY - 62f * dpPx - abs(cos(progress * PI.toFloat() * 4f)) * 20f * dpPx
            val flap = (0.35f + 0.65f * abs(sin(idleTimeSec * 15f))) * 9f * dpPx
            drawCircle(Color(0xFFFFF59D).copy(alpha = 0.25f * env), radius = 16f * dpPx, center = Offset(bx, by))
            drawOval(Color(0xFF81D4FA).copy(alpha = 0.90f * env), Offset(bx - flap - 1f * dpPx, by - 7f * dpPx), Size(flap, 9f * dpPx))
            drawOval(Color(0xFF81D4FA).copy(alpha = 0.90f * env), Offset(bx + 1f * dpPx, by - 7f * dpPx), Size(flap, 9f * dpPx))
            drawOval(Color(0xFFF48FB1).copy(alpha = 0.85f * env), Offset(bx - flap * 0.72f, by + 1f * dpPx), Size(flap * 0.7f, 6f * dpPx))
            drawOval(Color(0xFFF48FB1).copy(alpha = 0.85f * env), Offset(bx + 1f * dpPx, by + 1f * dpPx), Size(flap * 0.7f, 6f * dpPx))
            drawLine(Color(0xFF4E342E).copy(alpha = env), Offset(bx, by - 5f * dpPx), Offset(bx, by + 5f * dpPx), strokeWidth = 1.6f * dpPx)
        }

        PetAction.GROOM_PAW -> {
            // Tiny clean grooming sparkles shimmering gently near Cutie Kat's fluffy cheek
            val env = sin(progress * PI.toFloat()).coerceIn(0f, 1f)
            for (s in 0..3) {
                val sx = catCenterX + (if (s % 2 == 0) -30f else 30f) * dpPx + sin(progress * 10f + s) * 6f * dpPx
                val sy = catCenterY - 24f * dpPx - ((progress * 44f + s * 14f) % 28f) * dpPx
                drawCircle(Color(0xFFFFF8E1).copy(alpha = 0.85f * env), radius = 2.6f * dpPx, center = Offset(sx, sy))
            }
        }

        PetAction.CURIOUS_LOOK, PetAction.INVESTIGATE_FURNITURE -> {
            // Warm curious floating twinkle dots above Cutie Kat's perked ears
            val env = sin(progress * PI.toFloat()).coerceIn(0f, 1f)
            val tx = catCenterX + sin(progress * PI.toFloat() * 2f) * 14f * dpPx
            val ty = catCenterY - 62f * dpPx - sin(progress * PI.toFloat() * 4f) * 5f * dpPx
            drawCircle(Color(0xFFFFE082).copy(alpha = 0.88f * env), radius = 3.5f * dpPx, center = Offset(tx, ty))
            drawCircle(Color(0xFFFFCA28).copy(alpha = 0.75f * env), radius = 2.2f * dpPx, center = Offset(tx + 9f * dpPx, ty - 7f * dpPx))
        }

        PetAction.LEAD_PLAYER -> {
            // Inviting golden heart & little sparkle trail beckoning the player!
            val env = sin(progress * PI.toFloat()).coerceIn(0f, 1f)
            for (k in 0..2) {
                val lx = catCenterX + (k - 1) * 16f * dpPx
                val ly = catCenterY - 52f * dpPx - ((progress * 50f + k * 14f) % 30f) * dpPx
                drawCircle(Color(0xFFFFB74D).copy(alpha = 0.85f * env), radius = 3.4f * dpPx, center = Offset(lx, ly))
            }
        }

        PetAction.PAW_AIR -> {
            // Sparkling floating sunbeam dust motes right above Cutie Kat's batting paws!
            val env = sin(progress * PI.toFloat()).coerceIn(0f, 1f)
            for (m in 0..4) {
                val mx = catCenterX + (m - 2) * 16f * dpPx + sin(progress * 9f + m) * 7f * dpPx
                val my = catCenterY - 58f * dpPx - abs(cos(progress * 6f + m)) * 18f * dpPx
                drawCircle(Color(0xFFFFF59D).copy(alpha = 0.90f * env), radius = (2.4f + (m % 2)) * dpPx, center = Offset(mx, my))
            }
        }

        PetAction.STARE_AT_NOTHING -> {
            // Mysterious tiny floating sparkle glint in the upper-left corner ("greebles!")
            val env = sin(progress * PI.toFloat()).coerceIn(0f, 1f)
            val gx = catCenterX - 58f * dpPx
            val gy = catCenterY - 72f * dpPx + sin(idleTimeSec * 4f) * 3f * dpPx
            drawCircle(Color(0xFFE1F5FE).copy(alpha = 0.72f * env), radius = 5f * dpPx, center = Offset(gx, gy))
            drawCircle(Color.White.copy(alpha = 0.90f * env), radius = 2.2f * dpPx, center = Offset(gx, gy))
        }

        PetAction.CIRCLE_SPIN, PetAction.TAIL_CHASE, PetAction.EXCITED_HOP -> {
            // Joyful orbiting starlight sparkles around energetic spins & hops
            val env = sin(progress * PI.toFloat()).coerceIn(0f, 1f)
            for (i in 0..5) {
                val ang = (progress * 360f + i * 60f) * (PI.toFloat() / 180f)
                val sx = catCenterX + cos(ang) * 52f * dpPx
                val sy = catCenterY - 12f * dpPx + sin(ang) * 34f * dpPx
                val col = if (i % 2 == 0) Color(0xFFFFD54F) else Color(0xFF81D4FA)
                drawCircle(col.copy(alpha = 0.85f * env), radius = 3.2f * dpPx, center = Offset(sx, sy))
            }
        }

        PetAction.FUNNY_SLEEP_POSE -> {
            // Cozy floating sleepy bubble puffs rising from upside-down snoring belly-up Cutie Kat!
            val env = sin(progress * PI.toFloat()).coerceIn(0f, 1f)
            for (z in 0..2) {
                val zPhase = ((progress * 2.2f + z * 0.33f) % 1f)
                val zx = catCenterX + 18f * dpPx + z * 10f * dpPx
                val zy = catCenterY - 20f * dpPx - zPhase * 52f * dpPx
                drawCircle(
                    Color(0xFFE3F2FD).copy(alpha = (1f - zPhase) * 0.85f * env),
                    radius = (4.5f + z * 2.2f) * dpPx,
                    center = Offset(zx, zy)
                )
            }
        }

        PetAction.LEGENDARY_FLOAT_PURR -> {
            // Legendary (0.1%) Ghibli Spirit Breeze: luminous golden-prismatic updraft & stardust halo!
            val env = sin(progress * PI.toFloat()).coerceIn(0f, 1f)
            val hue = (idleTimeSec * 90f) % 360f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFF59D).copy(alpha = 0.42f * env), Color.Transparent),
                    center = Offset(catCenterX, catCenterY),
                    radius = 96f * dpPx
                ),
                radius = 96f * dpPx,
                center = Offset(catCenterX, catCenterY)
            )
            for (s in 0..11) {
                val ang = (s * 30f + progress * 300f) * (PI.toFloat() / 180f)
                val dist = (48f + (s % 3) * 16f) * dpPx
                val sx = catCenterX + cos(ang) * dist
                val sy = catCenterY + sin(ang) * dist * 0.7f
                val col = Color.hsv((hue + s * 30f) % 360f, 0.58f, 1f)
                drawCircle(col.copy(alpha = 0.90f * env), radius = 3.6f * dpPx, center = Offset(sx, sy))
            }
        }

        PetAction.LEGENDARY_VICTORY_DANCE -> {
            // Legendary (0.1%) Celebration Dance: cascading golden & rainbow starburst confetti!
            val env = sin(progress * PI.toFloat()).coerceIn(0f, 1f)
            for (c in 0..11) {
                val ang = (c * 30f + progress * 220f) * (PI.toFloat() / 180f)
                val rad = (36f + ((progress * 80f + c * 13f) % 52f)) * dpPx
                val cx = catCenterX + cos(ang) * rad
                val cy = catCenterY - 22f * dpPx + sin(ang) * rad * 0.72f
                val col = Color.hsv((c * 30f + progress * 360f) % 360f, 0.72f, 1f)
                drawCircle(col.copy(alpha = 0.90f * env), radius = 3.8f * dpPx, center = Offset(cx, cy))
            }
        }

        PetAction.LEGENDARY_ZEN_BLOSSOM -> {
            // Legendary (0.1%) Extremely Rare Idle: a single sakura blossom drifts gently down onto Cutie Kat's nose!
            val env = sin(progress * PI.toFloat()).coerceIn(0f, 1f)
            val landT = (progress / 0.30f).coerceIn(0f, 1f)
            val noseX = catCenterX
            val noseY = catCenterY + 2f * dpPx
            val petalX = noseX + (1f - landT) * sin(progress * 18f) * 26f * dpPx
            val petalY = noseY - (1f - landT) * 86f * dpPx
            // Soft golden serenity aura
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFE082).copy(alpha = 0.28f * env), Color.Transparent),
                    center = Offset(catCenterX, catCenterY),
                    radius = 84f * dpPx
                ),
                radius = 84f * dpPx,
                center = Offset(catCenterX, catCenterY)
            )
            for (pIdx in 0..4) {
                val a = pIdx * (2f * PI.toFloat() / 5f)
                drawCircle(
                    color = Color(0xFFF48FB1).copy(alpha = 0.95f * env),
                    radius = 4.2f * dpPx,
                    center = Offset(petalX + cos(a) * 4.2f * dpPx, petalY + sin(a) * 4.2f * dpPx)
                )
            }
            drawCircle(Color(0xFFFFF59D).copy(alpha = env), radius = 2.6f * dpPx, center = Offset(petalX, petalY))
        }

        else -> Unit
    }
}

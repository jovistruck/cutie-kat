package com.example.catgames

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.dp
import com.example.catgames.ui.theme.WarmBorder
import com.example.catgames.ui.theme.WarmElevatedSurface
import com.example.catgames.ui.theme.WarmMainBackground
import com.example.catgames.ui.theme.WarmSecondarySurface
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Unified UI & room color palette for each of the 7 rotating seasonal themes.
 */
data class SeasonalPalette(
    val background: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val primary: Color,
    val primaryDark: Color,
    val secondary: Color,
    val accentSoft: Color,
    val border: Color,
    val badgeContainer: Color,
    val badgeContent: Color,
    val windowSkyDayTop: Color,
    val windowSkyDayMid: Color,
    val windowSkyDayBottom: Color,
    val hillFar: Color,
    val hillNear: Color,
    val roofColor: Color,
    val roomWashTint: Color
)

fun seasonalPaletteFor(season: SeasonalTheme): SeasonalPalette = when (season) {
    SeasonalTheme.SPRING -> SeasonalPalette(
        background = WarmMainBackground,
        surface = WarmElevatedSurface,
        surfaceVariant = WarmSecondarySurface,
        primary = Color(0xFF4F9D69),
        primaryDark = Color(0xFF337349),
        secondary = Color(0xFF5D6B58),
        accentSoft = Color(0xFFEAF7EB),
        border = WarmBorder,
        badgeContainer = Color(0xFFE1F3E2),
        badgeContent = Color(0xFF214A2E),
        windowSkyDayTop = Color(0xFF5FBBE8),
        windowSkyDayMid = Color(0xFFA7E3F5),
        windowSkyDayBottom = Color(0xFFF3FBE8),
        hillFar = Color(0xFF7CB87C),
        hillNear = Color(0xFF5E9B63),
        roofColor = Color(0xFF4B5E55),
        roomWashTint = Color(0xFF81C784).copy(alpha = 0.06f)
    )
    SeasonalTheme.SAKURA_FLOWER -> SeasonalPalette(
        background = WarmMainBackground,
        surface = WarmElevatedSurface,
        surfaceVariant = WarmSecondarySurface,
        primary = Color(0xFFD66A8B),
        primaryDark = Color(0xFFA84565),
        secondary = Color(0xFF6B535D),
        accentSoft = Color(0xFFFBEAF0),
        border = WarmBorder,
        badgeContainer = Color(0xFFFCE2EB),
        badgeContent = Color(0xFF69243B),
        windowSkyDayTop = Color(0xFF7CBBE8),
        windowSkyDayMid = Color(0xFFF2D6E4),
        windowSkyDayBottom = Color(0xFFFDF3F6),
        hillFar = Color(0xFFD19BB1),
        hillNear = Color(0xFFA87D93),
        roofColor = Color(0xFF594A54),
        roomWashTint = Color(0xFFF48FB1).copy(alpha = 0.08f)
    )
    SeasonalTheme.HOT_SUMMER -> SeasonalPalette(
        background = WarmMainBackground,
        surface = WarmElevatedSurface,
        surfaceVariant = WarmSecondarySurface,
        primary = Color(0xFFE87A24),
        primaryDark = Color(0xFFB8560C),
        secondary = Color(0xFF5E4A35),
        accentSoft = Color(0xFFFFF3DD),
        border = WarmBorder,
        badgeContainer = Color(0xFFFFEDC9),
        badgeContent = Color(0xFF663806),
        windowSkyDayTop = Color(0xFF2A9DF4),
        windowSkyDayMid = Color(0xFF7CD4FA),
        windowSkyDayBottom = Color(0xFFFFF6C7),
        hillFar = Color(0xFF6AB06D),
        hillNear = Color(0xFF498E55),
        roofColor = Color(0xFF475461),
        roomWashTint = Color(0xFFFFB74D).copy(alpha = 0.08f)
    )
    SeasonalTheme.ROMANTIC_AUTUMN -> SeasonalPalette(
        background = WarmMainBackground,
        surface = WarmElevatedSurface,
        surfaceVariant = WarmSecondarySurface,
        primary = Color(0xFFC86232),
        primaryDark = Color(0xFF943F18),
        secondary = Color(0xFF5B4136),
        accentSoft = Color(0xFFFBECE2),
        border = WarmBorder,
        badgeContainer = Color(0xFFF8DEC9),
        badgeContent = Color(0xFF5B2610),
        windowSkyDayTop = Color(0xFFD9876C),
        windowSkyDayMid = Color(0xFFF3BA8A),
        windowSkyDayBottom = Color(0xFFFDE6C4),
        hillFar = Color(0xFFC97B4A),
        hillNear = Color(0xFFA15836),
        roofColor = Color(0xFF4D3E3B),
        roomWashTint = Color(0xFFE57342).copy(alpha = 0.07f)
    )
    SeasonalTheme.SPOOKY_HALLOWEEN -> SeasonalPalette(
        background = WarmMainBackground,
        surface = WarmElevatedSurface,
        surfaceVariant = WarmSecondarySurface,
        primary = Color(0xFF7B52AB),
        primaryDark = Color(0xFF53317D),
        secondary = Color(0xFFD97228),
        accentSoft = Color(0xFFF3EAFA),
        border = WarmBorder,
        badgeContainer = Color(0xFFEDE2F8),
        badgeContent = Color(0xFF3F2163),
        windowSkyDayTop = Color(0xFF3E356B),
        windowSkyDayMid = Color(0xFF7C5A9E),
        windowSkyDayBottom = Color(0xFFF5AD6E),
        hillFar = Color(0xFF4F4670),
        hillNear = Color(0xFF393254),
        roofColor = Color(0xFF28223D),
        roomWashTint = Color(0xFF7E57C2).copy(alpha = 0.08f)
    )
    SeasonalTheme.SNOWY_WINTER -> SeasonalPalette(
        background = WarmMainBackground,
        surface = WarmElevatedSurface,
        surfaceVariant = WarmSecondarySurface,
        primary = Color(0xFF4B84B4),
        primaryDark = Color(0xFF2E5C85),
        secondary = Color(0xFF4B5C6B),
        accentSoft = Color(0xFFE8F2FA),
        border = WarmBorder,
        badgeContainer = Color(0xFFDFEEFA),
        badgeContent = Color(0xFF1E405E),
        windowSkyDayTop = Color(0xFF7EA7C9),
        windowSkyDayMid = Color(0xFFBBD6EB),
        windowSkyDayBottom = Color(0xFFF1F8FD),
        hillFar = Color(0xFFCFDCE8),
        hillNear = Color(0xFFB3C7D9),
        roofColor = Color(0xFF6E8296),
        roomWashTint = Color(0xFF90CAF9).copy(alpha = 0.07f)
    )
    SeasonalTheme.CHRISTMAS -> SeasonalPalette(
        background = WarmMainBackground,
        surface = WarmElevatedSurface,
        surfaceVariant = WarmSecondarySurface,
        primary = Color(0xFFC0392B),
        primaryDark = Color(0xFF8F2419),
        secondary = Color(0xFF2D6A4F),
        accentSoft = Color(0xFFF9ECE9),
        border = WarmBorder,
        badgeContainer = Color(0xFFF8E0DC),
        badgeContent = Color(0xFF691811),
        windowSkyDayTop = Color(0xFF5D89B3),
        windowSkyDayMid = Color(0xFF9BBFD9),
        windowSkyDayBottom = Color(0xFFF5F3EB),
        hillFar = Color(0xFFD7E2EC),
        hillNear = Color(0xFF6B9377),
        roofColor = Color(0xFF4A5966),
        roomWashTint = Color(0xFFE53935).copy(alpha = 0.05f)
    )
}

/**
 * Playful, charming, family-friendly Ghibli black cat featured prominently during Spooky Halloween.
 */
fun DrawScope.drawCuteHalloweenBlackCat(
    centerX: Float,
    baseY: Float,
    scalePx: Float,
    idleTimeSec: Float,
    facingRight: Boolean = true,
    wearingMiniWitchHat: Boolean = true
) {
    val furDark = Color(0xFF23212B)
    val furSheen = Color(0xFF393548)
    val earPink = Color(0xFFF48FB1)
    val eyeGold = Color(0xFFFFD54F)
    val eyeAmber = Color(0xFFFFA000)
    val dir = if (facingRight) 1f else -1f

    val bob = sin(idleTimeSec * 2.4f) * scalePx * 0.03f
    val blink = (idleTimeSec % 4.2f) in 3.95f..4.10f
    val tailWag = sin(idleTimeSec * 3.1f) * 14f

    // Soft ground shadow
    drawOval(
        color = Color(0xFF1A1625).copy(alpha = 0.22f),
        topLeft = Offset(centerX - scalePx * 0.72f, baseY - scalePx * 0.14f),
        size = Size(scalePx * 1.44f, scalePx * 0.28f)
    )

    // Swishing curved tail
    withTransform({
        rotate(degrees = tailWag * dir, pivot = Offset(centerX - dir * scalePx * 0.35f, baseY - scalePx * 0.22f))
    }) {
        val tail = Path().apply {
            moveTo(centerX - dir * scalePx * 0.34f, baseY - scalePx * 0.22f)
            cubicTo(
                centerX - dir * scalePx * 1.05f, baseY - scalePx * 0.18f,
                centerX - dir * scalePx * 1.15f, baseY - scalePx * 0.95f,
                centerX - dir * scalePx * 0.74f, baseY - scalePx * 1.02f
            )
        }
        drawPath(
            path = tail,
            color = furDark,
            style = Stroke(width = scalePx * 0.20f, cap = StrokeCap.Round)
        )
    }

    // Chubby seated cat torso
    drawOval(
        color = furDark,
        topLeft = Offset(centerX - scalePx * 0.50f, baseY - scalePx * 0.95f + bob),
        size = Size(scalePx * 1.00f, scalePx * 0.95f)
    )
    // Soft moonlit fur highlight + cute chestnut chest tuft
    drawOval(
        color = furSheen,
        topLeft = Offset(centerX - scalePx * 0.28f, baseY - scalePx * 0.76f + bob),
        size = Size(scalePx * 0.56f, scalePx * 0.52f)
    )

    // Tiny adorable front paws
    drawOval(
        color = furDark,
        topLeft = Offset(centerX - scalePx * 0.36f, baseY - scalePx * 0.19f),
        size = Size(scalePx * 0.28f, scalePx * 0.20f)
    )
    drawOval(
        color = furDark,
        topLeft = Offset(centerX + scalePx * 0.08f, baseY - scalePx * 0.19f),
        size = Size(scalePx * 0.28f, scalePx * 0.20f)
    )

    val headCx = centerX + dir * scalePx * 0.06f
    val headCy = baseY - scalePx * 1.18f + bob
    val headR = scalePx * 0.44f

    // Pointy expressive cat ears
    val leftEar = Path().apply {
        moveTo(headCx - headR * 0.85f, headCy - headR * 0.30f)
        lineTo(headCx - headR * 0.96f, headCy - headR * 1.45f)
        lineTo(headCx - headR * 0.16f, headCy - headR * 0.78f)
        close()
    }
    val rightEar = Path().apply {
        moveTo(headCx + headR * 0.85f, headCy - headR * 0.30f)
        lineTo(headCx + headR * 0.96f, headCy - headR * 1.45f)
        lineTo(headCx + headR * 0.16f, headCy - headR * 0.78f)
        close()
    }
    drawPath(leftEar, color = furDark)
    drawPath(rightEar, color = furDark)

    // Blush inner ears
    val innerL = Path().apply {
        moveTo(headCx - headR * 0.74f, headCy - headR * 0.45f)
        lineTo(headCx - headR * 0.82f, headCy - headR * 1.18f)
        lineTo(headCx - headR * 0.32f, headCy - headR * 0.72f)
        close()
    }
    val innerR = Path().apply {
        moveTo(headCx + headR * 0.74f, headCy - headR * 0.45f)
        lineTo(headCx + headR * 0.82f, headCy - headR * 1.18f)
        lineTo(headCx + headR * 0.32f, headCy - headR * 0.72f)
        close()
    }
    drawPath(innerL, color = earPink.copy(alpha = 0.75f))
    drawPath(innerR, color = earPink.copy(alpha = 0.75f))

    // Round Ghibli head
    val headLeft = headCx - headR * 1.06f
    val headTop = headCy - headR * 0.92f
    val headWidth = headR * 2.12f
    val headHeight = headR * 1.84f
    drawOval(
        color = furDark,
        topLeft = Offset(headLeft, headTop),
        size = Size(headWidth, headHeight)
    )

    // Soft white oval muzzle harmonizing with dark Halloween fur
    val muzzleStyle = computeCatMuzzleStyle(furDark, isPureWhite = false)
    val muzzleGeo = computeCatMuzzleGeometry(
        headLeft = headLeft,
        headTop = headTop,
        headWidth = headWidth,
        headHeight = headHeight
    )
    drawSoftWhiteCatMuzzle(muzzleStyle, muzzleGeo, isPureWhite = false)

    // Optional cute purple-and-gold felt witch hat
    if (wearingMiniWitchHat) {
        val hatCy = headCy - headR * 0.82f
        val brim = Path().apply {
            addOval(
                androidx.compose.ui.geometry.Rect(
                    left = headCx - headR * 0.85f,
                    top = hatCy - headR * 0.16f,
                    right = headCx + headR * 0.85f,
                    bottom = hatCy + headR * 0.22f
                )
            )
        }
        drawPath(brim, color = Color(0xFF4A2E7A))
        val cone = Path().apply {
            moveTo(headCx - headR * 0.48f, hatCy + headR * 0.04f)
            lineTo(headCx + dir * headR * 0.18f, hatCy - headR * 1.05f)
            lineTo(headCx + headR * 0.48f, hatCy + headR * 0.04f)
            close()
        }
        drawPath(cone, color = Color(0xFF6A4C93))
        drawRect(
            color = Color(0xFFFFB703),
            topLeft = Offset(headCx - headR * 0.44f, hatCy - headR * 0.12f),
            size = Size(headR * 0.88f, headR * 0.16f)
        )
    }

    // Bright friendly golden eyes
    val eyeOffX = headR * 0.42f
    val eyeY = headCy - headR * 0.04f
    if (blink) {
        drawLine(
            color = eyeGold,
            start = Offset(headCx - eyeOffX - headR * 0.18f, eyeY),
            end = Offset(headCx - eyeOffX + headR * 0.18f, eyeY),
            strokeWidth = (scalePx * 0.06f).coerceAtLeast(1.5f),
            cap = StrokeCap.Round
        )
        drawLine(
            color = eyeGold,
            start = Offset(headCx + eyeOffX - headR * 0.18f, eyeY),
            end = Offset(headCx + eyeOffX + headR * 0.18f, eyeY),
            strokeWidth = (scalePx * 0.06f).coerceAtLeast(1.5f),
            cap = StrokeCap.Round
        )
    } else {
        for (sign in listOf(-1f, 1f)) {
            val ex = headCx + sign * eyeOffX
            drawCircle(eyeAmber, radius = headR * 0.23f, center = Offset(ex, eyeY))
            drawCircle(eyeGold, radius = headR * 0.19f, center = Offset(ex, eyeY))
            drawCircle(Color(0xFF1A1625), radius = headR * 0.11f, center = Offset(ex + dir * headR * 0.03f, eyeY))
            drawCircle(Color.White, radius = headR * 0.06f, center = Offset(ex - headR * 0.06f, eyeY - headR * 0.06f))
        }
    }

    // Sweet nose, little `:3` smile & soft whiskers originating from the white muzzle
    val noseY = headCy + headR * 0.24f
    drawCircle(earPink, radius = headR * 0.09f, center = Offset(headCx, noseY))
    val smilePath = Path().apply {
        moveTo(headCx - headR * 0.16f, noseY + headR * 0.16f)
        quadraticTo(headCx - headR * 0.08f, noseY + headR * 0.25f, headCx, noseY + headR * 0.11f)
        quadraticTo(headCx + headR * 0.08f, noseY + headR * 0.25f, headCx + headR * 0.16f, noseY + headR * 0.16f)
    }
    drawPath(
        path = smilePath,
        color = Color(0xFF2D221B),
        style = Stroke(width = (scalePx * 0.045f).coerceAtLeast(1.1f), cap = StrokeCap.Round)
    )
    val whiskerWidth = (scalePx * 0.036f).coerceAtLeast(1.0f)
    listOf(
        muzzleGeo.leftWhiskerOrigins[0] to Offset(headCx - headR * 1.18f, headCy + headR * 0.12f),
        muzzleGeo.leftWhiskerOrigins[1] to Offset(headCx - headR * 1.20f, headCy + headR * 0.34f),
        muzzleGeo.rightWhiskerOrigins[0] to Offset(headCx + headR * 1.18f, headCy + headR * 0.12f),
        muzzleGeo.rightWhiskerOrigins[1] to Offset(headCx + headR * 1.20f, headCy + headR * 0.34f)
    ).forEach { (origin, tip) ->
        drawLine(
            brush = Brush.linearGradient(
                colors = listOf(muzzleStyle.whiskerRootColor, muzzleStyle.whiskerTipColor),
                start = origin,
                end = tip
            ),
            start = origin,
            end = tip,
            strokeWidth = whiskerWidth,
            cap = StrokeCap.Round
        )
    }
}

/**
 * Cheerful, cute candlelit smiling pumpkin for Spooky Halloween (zero scary/gore visuals).
 */
fun DrawScope.drawCuteSmilingPumpkin(
    centerX: Float,
    baseY: Float,
    radiusPx: Float,
    idleTimeSec: Float
) {
    val glowAlpha = 0.22f + 0.12f * abs(sin(idleTimeSec * 2.5f + centerX * 0.01f))
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFD54F).copy(alpha = glowAlpha), Color.Transparent),
            center = Offset(centerX, baseY - radiusPx * 0.85f),
            radius = radiusPx * 2.1f
        ),
        radius = radiusPx * 2.1f,
        center = Offset(centerX, baseY - radiusPx * 0.85f)
    )

    val cy = baseY - radiusPx * 0.78f
    // Curly green vine stem
    drawLine(
        color = Color(0xFF558B2F),
        start = Offset(centerX, cy - radiusPx * 0.65f),
        end = Offset(centerX + radiusPx * 0.16f, cy - radiusPx * 1.08f),
        strokeWidth = (radiusPx * 0.22f).coerceAtLeast(2f),
        cap = StrokeCap.Round
    )
    // Ribbed pumpkin body
    drawOval(
        color = Color(0xFFE65100),
        topLeft = Offset(centerX - radiusPx * 1.12f, cy - radiusPx * 0.78f),
        size = Size(radiusPx * 2.24f, radiusPx * 1.56f)
    )
    drawOval(
        color = Color(0xFFFB8C00),
        topLeft = Offset(centerX - radiusPx * 0.82f, cy - radiusPx * 0.80f),
        size = Size(radiusPx * 1.64f, radiusPx * 1.60f)
    )
    drawOval(
        color = Color(0xFFFFA726),
        topLeft = Offset(centerX - radiusPx * 0.42f, cy - radiusPx * 0.80f),
        size = Size(radiusPx * 0.84f, radiusPx * 1.60f)
    )

    // Friendly warm glowing eyes & cute smile
    val glow = Color(0xFFFFF176)
    drawCircle(glow, radius = radiusPx * 0.14f, center = Offset(centerX - radiusPx * 0.34f, cy - radiusPx * 0.12f))
    drawCircle(glow, radius = radiusPx * 0.14f, center = Offset(centerX + radiusPx * 0.34f, cy - radiusPx * 0.12f))
    val smile = Path().apply {
        moveTo(centerX - radiusPx * 0.38f, cy + radiusPx * 0.18f)
        quadraticTo(centerX, cy + radiusPx * 0.50f, centerX + radiusPx * 0.38f, cy + radiusPx * 0.18f)
    }
    drawPath(
        path = smile,
        color = glow,
        style = Stroke(width = (radiusPx * 0.15f).coerceAtLeast(2f), cap = StrokeCap.Round)
    )
}

/**
 * Full-screen atmospheric Home backdrop rendered behind UI cards for every season.
 */
fun DrawScope.drawSeasonalHomeBackdrop(
    season: SeasonalTheme,
    idleTimeSec: Float
) {
    val w = size.width
    val h = size.height
    val dpPx = 1.dp.toPx()
    val palette = seasonalPaletteFor(season)

    // Soft top-to-bottom seasonal sky-linen wash blending into WarmMainBackground (#F8F5F0)
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(palette.accentSoft.copy(alpha = 0.26f), palette.background),
            startY = 0f,
            endY = h
        )
    )

    when (season) {
        SeasonalTheme.SPRING -> {
            // Soft daisies in lower corners + drifting spring pollen & pastel butterflies
            for (i in 0..7) {
                val px = w * ((0.10f + i * 0.13f + sin(idleTimeSec * 0.6f + i) * 0.04f) % 0.92f)
                val py = h * ((0.12f + i * 0.11f + idleTimeSec * 0.02f) % 0.88f)
                drawCircle(Color(0xFFA5D6A7).copy(alpha = 0.45f), radius = 3.dp.toPx(), center = Offset(px, py))
            }
            for (b in 0..1) {
                val bx = w * (0.14f + b * 0.72f) + sin(idleTimeSec * 1.4f + b) * 14f * dpPx
                val by = h * (0.22f + b * 0.10f) + cos(idleTimeSec * 1.9f + b) * 8f * dpPx
                val flap = abs(sin(idleTimeSec * 9f + b)) * 3.5f * dpPx + 2.5f * dpPx
                drawCircle(Color(0xFFFFD54F).copy(alpha = 0.72f), flap, Offset(bx - 4f * dpPx, by))
                drawCircle(Color(0xFFFFD54F).copy(alpha = 0.72f), flap, Offset(bx + 4f * dpPx, by))
            }
        }
        SeasonalTheme.SAKURA_FLOWER -> {
            // Soft overhanging sakura clusters at top corners + gentle drifting petals
            drawCircle(Color(0xFFF8BBD0).copy(alpha = 0.45f), 46f * dpPx, Offset(18f * dpPx, 16f * dpPx))
            drawCircle(Color(0xFFF48FB1).copy(alpha = 0.35f), 32f * dpPx, Offset(w - 18f * dpPx, 24f * dpPx))
            for (p in 0..11) {
                val fallT = ((idleTimeSec * 0.08f + p * 0.09f) % 1f)
                val px = w * ((0.06f + p * 0.09f + sin(idleTimeSec * 0.9f + p) * 0.05f) % 0.95f)
                val py = fallT * h
                withTransform({
                    rotate(idleTimeSec * 32f + p * 45f, Offset(px, py))
                }) {
                    drawOval(
                        color = Color(0xFFF48FB1).copy(alpha = 0.65f),
                        topLeft = Offset(px - 4f * dpPx, py - 2.2f * dpPx),
                        size = Size(8f * dpPx, 4.4f * dpPx)
                    )
                }
            }
        }
        SeasonalTheme.HOT_SUMMER -> {
            // Warm glowing summer sun corner + floating golden firefly sparks
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFE082).copy(alpha = 0.48f), Color.Transparent),
                    center = Offset(w * 0.88f, h * 0.08f),
                    radius = w * 0.42f
                ),
                radius = w * 0.42f,
                center = Offset(w * 0.88f, h * 0.08f)
            )
            for (i in 0..8) {
                val fx = w * (0.12f + ((i * 0.11f + sin(idleTimeSec * 0.7f + i) * 0.04f) % 0.82f))
                val fy = h * (0.16f + ((i * 0.12f + cos(idleTimeSec * 0.6f + i) * 0.04f) % 0.76f))
                val a = 0.25f + 0.45f * abs(sin(idleTimeSec * 2.2f + i))
                drawCircle(Color(0xFFFFCA28).copy(alpha = a), 3.2f * dpPx, Offset(fx, fy))
            }
        }
        SeasonalTheme.ROMANTIC_AUTUMN -> {
            // Falling crimson, amber, and golden maple leaves
            val leafColors = listOf(Color(0xFFD84315), Color(0xFFEF6C00), Color(0xFFF9A825), Color(0xFFC62828))
            for (l in 0..10) {
                val fallT = ((idleTimeSec * 0.07f + l * 0.10f) % 1f)
                val lx = w * ((0.08f + l * 0.09f + sin(idleTimeSec * 0.8f + l) * 0.06f) % 0.94f)
                val ly = fallT * h
                withTransform({
                    rotate(idleTimeSec * 28f + l * 40f, Offset(lx, ly))
                }) {
                    drawOval(
                        color = leafColors[l % leafColors.size].copy(alpha = 0.62f),
                        topLeft = Offset(lx - 4.5f * dpPx, ly - 3f * dpPx),
                        size = Size(9f * dpPx, 6f * dpPx)
                    )
                }
            }
        }
        SeasonalTheme.SPOOKY_HALLOWEEN -> {
            // Luminous warm harvest moon + twinkling stars + two prominent playful black cats + smiling pumpkins
            val moonX = w * 0.85f
            val moonY = h * 0.14f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFE082).copy(alpha = 0.45f), Color.Transparent),
                    center = Offset(moonX, moonY),
                    radius = 68f * dpPx
                ),
                radius = 68f * dpPx,
                center = Offset(moonX, moonY)
            )
            drawCircle(Color(0xFFFFECB3).copy(alpha = 0.85f), 26f * dpPx, Offset(moonX, moonY))
            for (s in 0..8) {
                val sx = w * (0.08f + s * 0.10f)
                val sy = h * (0.09f + (s % 3) * 0.08f)
                val tw = 0.25f + 0.55f * abs(sin(idleTimeSec * 2f + s))
                drawCircle(Color(0xFFB39DDB).copy(alpha = tw), 2.2f * dpPx, Offset(sx, sy))
            }
            // Prominent adorable black cats in bottom corners flanking Home cards!
            drawCuteHalloweenBlackCat(
                centerX = 36f * dpPx,
                baseY = h - 14f * dpPx,
                scalePx = 24f * dpPx,
                idleTimeSec = idleTimeSec,
                facingRight = true,
                wearingMiniWitchHat = true
            )
            drawCuteHalloweenBlackCat(
                centerX = w - 38f * dpPx,
                baseY = h - 14f * dpPx,
                scalePx = 22f * dpPx,
                idleTimeSec = idleTimeSec + 1.2f,
                facingRight = false,
                wearingMiniWitchHat = false
            )
            drawCuteSmilingPumpkin(
                centerX = 76f * dpPx,
                baseY = h - 12f * dpPx,
                radiusPx = 12f * dpPx,
                idleTimeSec = idleTimeSec
            )
        }
        SeasonalTheme.SNOWY_WINTER -> {
            // Soft icy frost corners + gently drifting snowflakes
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFBBDEFB).copy(alpha = 0.40f), Color.Transparent),
                    center = Offset(0f, 0f),
                    radius = 90f * dpPx
                ),
                radius = 90f * dpPx,
                center = Offset(0f, 0f)
            )
            for (s in 0..14) {
                val fallT = ((idleTimeSec * 0.09f + s * 0.08f) % 1f)
                val sx = w * ((0.05f + s * 0.07f + sin(idleTimeSec * 0.7f + s) * 0.03f) % 0.96f)
                val sy = fallT * h
                drawCircle(Color.White.copy(alpha = 0.85f), (2.2f + (s % 3) * 0.9f) * dpPx, Offset(sx, sy))
                drawCircle(Color(0xFF90CAF9).copy(alpha = 0.45f), (3.2f + (s % 3)) * dpPx, Offset(sx, sy))
            }
        }
        SeasonalTheme.CHRISTMAS -> {
            // Warm holiday string lights across the very top + gentle holiday snow + golden stars
            val lightColors = listOf(Color(0xFFE53935), Color(0xFF43A047), Color(0xFFFFB300), Color(0xFF1E88E5))
            drawLine(
                color = Color(0xFF2E5C3E).copy(alpha = 0.55f),
                start = Offset(0f, 8f * dpPx),
                end = Offset(w, 8f * dpPx),
                strokeWidth = 1.6f * dpPx
            )
            for (i in 0..9) {
                val lx = w * (0.06f + i * 0.098f)
                val ly = (10f + sin(i * 0.9f) * 4f) * dpPx
                val col = lightColors[i % lightColors.size]
                val glow = 0.55f + 0.45f * abs(sin(idleTimeSec * 2.8f + i * 0.8f))
                drawCircle(col.copy(alpha = glow * 0.35f), 8f * dpPx, Offset(lx, ly))
                drawCircle(col.copy(alpha = 0.92f), 3.2f * dpPx, Offset(lx, ly))
            }
            for (s in 0..10) {
                val fallT = ((idleTimeSec * 0.07f + s * 0.11f) % 1f)
                val sx = w * ((0.08f + s * 0.09f) % 0.94f)
                val sy = fallT * h
                drawCircle(Color.White.copy(alpha = 0.80f), 2.4f * dpPx, Offset(sx, sy))
            }
        }
    }
}

/**
 * Rich Ghibli 2D seasonal decorations & ambient effects drawn inside every Pet Mode room and Cat TV Lounge.
 */
fun DrawScope.drawSeasonalRoomDecorations(
    season: SeasonalTheme,
    room: HouseRoom?,
    w: Float,
    h: Float,
    floorTop: Float,
    idleTimeSec: Float,
    isWindowNight: Boolean = false
) {
    val dpPx = 1.dp.toPx()
    val palette = seasonalPaletteFor(season)

    // Subtle cohesive seasonal light wash across room
    drawRect(
        color = palette.roomWashTint,
        topLeft = Offset.Zero,
        size = Size(w, h)
    )

    when (season) {
        SeasonalTheme.SPRING -> {
            // Fresh botanical flower garland draping across upper wall
            val vine = Path().apply {
                moveTo(0f, 12f * dpPx)
                quadraticTo(w * 0.25f, 24f * dpPx, w * 0.50f, 14f * dpPx)
                quadraticTo(w * 0.75f, 24f * dpPx, w, 12f * dpPx)
            }
            drawPath(vine, color = Color(0xFF66BB6A).copy(alpha = 0.72f), style = Stroke(2.2f * dpPx))
            val flowerColors = listOf(Color(0xFFFFF176), Color(0xFFF48FB1), Color(0xFFFFFFFF), Color(0xFFCE93D8))
            for (i in 0..7) {
                val t = (i + 0.5f) / 8f
                val fx = w * t
                val fy = (15f + sin(t * PI.toFloat() * 2f) * 4f) * dpPx
                val col = flowerColors[i % flowerColors.size]
                drawCircle(col, 4f * dpPx, Offset(fx, fy))
                drawCircle(Color(0xFFFFB300), 1.6f * dpPx, Offset(fx, fy))
            }
            // Bright springtime butterfly fluttering indoors
            val bx = w * 0.26f + sin(idleTimeSec * 1.7f) * 26f * dpPx
            val by = h * 0.28f + cos(idleTimeSec * 2.1f) * 12f * dpPx
            val wing = 3.5f * dpPx + abs(sin(idleTimeSec * 11f)) * 2.5f * dpPx
            drawCircle(Color(0xFFFFD54F).copy(alpha = 0.85f), wing, Offset(bx - 3.5f * dpPx, by))
            drawCircle(Color(0xFFFFD54F).copy(alpha = 0.85f), wing, Offset(bx + 3.5f * dpPx, by))
        }

        SeasonalTheme.SAKURA_FLOWER -> {
            // Overhanging sakura branches + dense gentle falling cherry blossom petals across all rooms
            drawCircle(Color(0xFFF8BBD0).copy(alpha = 0.72f), 26f * dpPx, Offset(18f * dpPx, 16f * dpPx))
            drawCircle(Color(0xFFF48FB1).copy(alpha = 0.65f), 20f * dpPx, Offset(42f * dpPx, 12f * dpPx))
            drawCircle(Color(0xFFF8BBD0).copy(alpha = 0.68f), 24f * dpPx, Offset(w - 22f * dpPx, 18f * dpPx))
            for (p in 0..10) {
                val fallT = ((idleTimeSec * 0.14f + p * 0.11f) % 1f)
                val px = w * ((0.06f + p * 0.095f + sin(idleTimeSec * 1.1f + p) * 0.05f) % 0.94f)
                val py = h * 0.06f + fallT * (h * 0.82f)
                withTransform({
                    rotate(idleTimeSec * 40f + p * 48f, Offset(px, py))
                }) {
                    drawOval(
                        color = Color(0xFFF48FB1).copy(alpha = 0.78f),
                        topLeft = Offset(px - 3.6f * dpPx, py - 2f * dpPx),
                        size = Size(7.2f * dpPx, 4f * dpPx)
                    )
                }
            }
        }

        SeasonalTheme.HOT_SUMMER -> {
            // Traditional Japanese glass wind-chime (furin) swaying gently in upper left + golden summer shimmer
            val chimeX = w * 0.20f
            val chimeY = 18f * dpPx
            val sway = sin(idleTimeSec * 2.3f) * 7f
            withTransform({ rotate(sway, Offset(chimeX, 0f)) }) {
                drawLine(Color(0xFF8D6E63), Offset(chimeX, 0f), Offset(chimeX, chimeY), 1.5f * dpPx)
                drawCircle(Color(0xFF81D4FA).copy(alpha = 0.68f), 9f * dpPx, Offset(chimeX, chimeY + 7f * dpPx))
                drawCircle(Color.White.copy(alpha = 0.55f), 3f * dpPx, Offset(chimeX - 3f * dpPx, chimeY + 4f * dpPx))
                drawRect(
                    color = Color(0xFFFF7043),
                    topLeft = Offset(chimeX - 3.5f * dpPx, chimeY + 17f * dpPx),
                    size = Size(7f * dpPx, 16f * dpPx)
                )
            }
            // Summer golden sparkles
            for (i in 0..5) {
                val sx = w * (0.18f + i * 0.14f)
                val sy = h * (0.20f + (i % 2) * 0.16f + sin(idleTimeSec * 1.4f + i) * 0.03f)
                val a = 0.30f + 0.55f * abs(sin(idleTimeSec * 2.5f + i))
                drawCircle(Color(0xFFFFD54F).copy(alpha = a), 2.6f * dpPx, Offset(sx, sy))
            }
        }

        SeasonalTheme.ROMANTIC_AUTUMN -> {
            // Cozy maple garland + drifting amber/crimson/golden autumn leaves
            val vine = Path().apply {
                moveTo(0f, 10f * dpPx)
                quadraticTo(w * 0.5f, 22f * dpPx, w, 10f * dpPx)
            }
            drawPath(vine, color = Color(0xFF8D6E63).copy(alpha = 0.72f), style = Stroke(2f * dpPx))
            val autumnPalette = listOf(Color(0xFFD84315), Color(0xFFEF6C00), Color(0xFFF9A825), Color(0xFFC62828))
            for (i in 0..7) {
                val t = (i + 0.5f) / 8f
                val mx = w * t
                val my = (12f + sin(t * PI.toFloat()) * 8f) * dpPx
                drawCircle(autumnPalette[i % autumnPalette.size], 4.2f * dpPx, Offset(mx, my))
            }
            for (l in 0..9) {
                val fallT = ((idleTimeSec * 0.12f + l * 0.12f) % 1f)
                val lx = w * ((0.07f + l * 0.095f + sin(idleTimeSec * 0.9f + l) * 0.05f) % 0.93f)
                val ly = h * 0.08f + fallT * (h * 0.80f)
                withTransform({
                    rotate(idleTimeSec * 34f + l * 38f, Offset(lx, ly))
                }) {
                    drawOval(
                        color = autumnPalette[l % autumnPalette.size].copy(alpha = 0.78f),
                        topLeft = Offset(lx - 4f * dpPx, ly - 2.6f * dpPx),
                        size = Size(8f * dpPx, 5.2f * dpPx)
                    )
                }
            }
        }

        SeasonalTheme.SPOOKY_HALLOWEEN -> {
            // Playful, cute, mild Halloween bunting across upper trim
            val cord = Path().apply {
                moveTo(0f, 10f * dpPx)
                quadraticTo(w * 0.5f, 22f * dpPx, w, 10f * dpPx)
            }
            drawPath(cord, color = Color(0xFF4A2E7A).copy(alpha = 0.75f), style = Stroke(1.8f * dpPx))
            for (i in 0..6) {
                val t = (i + 0.5f) / 7f
                val bx = w * t
                val by = (13f + sin(t * PI.toFloat()) * 7f) * dpPx
                if (i % 2 == 0) {
                    // Mini purple black-cat bunting badge with cute triangular ears
                    drawCircle(Color(0xFF23212B), 4.6f * dpPx, Offset(bx, by + 3f * dpPx))
                    drawCircle(Color(0xFFFFD54F), 1f * dpPx, Offset(bx - 1.6f * dpPx, by + 2.8f * dpPx))
                    drawCircle(Color(0xFFFFD54F), 1f * dpPx, Offset(bx + 1.6f * dpPx, by + 2.8f * dpPx))
                } else {
                    // Mini smiling orange pumpkin charm
                    drawCircle(Color(0xFFFB8C00), 4.8f * dpPx, Offset(bx, by + 3f * dpPx))
                }
            }

            // Twinkling friendly harvest stars
            for (s in 0..6) {
                val sx = w * (0.12f + s * 0.13f)
                val sy = h * (0.14f + (s % 2) * 0.09f)
                val tw = 0.35f + 0.65f * abs(sin(idleTimeSec * 2.2f + s * 0.9f))
                drawCircle(Color(0xFFFFE082).copy(alpha = tw), 2f * dpPx, Offset(sx, sy))
            }

            // PROMINENT CUTE BLACK CAT #1 (wearing mini violet-gold witch hat) near left-front floor edge
            val cat1X = if (room == HouseRoom.OUTDOOR_CATIO) w * 0.25f else w * 0.19f
            drawCuteHalloweenBlackCat(
                centerX = cat1X,
                baseY = floorTop + (h - floorTop) * 0.44f,
                scalePx = 17f * dpPx,
                idleTimeSec = idleTimeSec,
                facingRight = true,
                wearingMiniWitchHat = true
            )

            // PROMINENT CUTE BLACK CAT #2 perched cheerfully on right floor side beside smiling pumpkins!
            drawCuteHalloweenBlackCat(
                centerX = w * 0.86f,
                baseY = floorTop + (h - floorTop) * 0.24f,
                scalePx = 13.5f * dpPx,
                idleTimeSec = idleTimeSec + 1.4f,
                facingRight = false,
                wearingMiniWitchHat = false
            )

            // Cheerful glowing smiling pumpkins on floor corners
            drawCuteSmilingPumpkin(
                centerX = cat1X - 24f * dpPx,
                baseY = floorTop + (h - floorTop) * 0.50f,
                radiusPx = 10f * dpPx,
                idleTimeSec = idleTimeSec
            )
            drawCuteSmilingPumpkin(
                centerX = w * 0.93f,
                baseY = floorTop + (h - floorTop) * 0.36f,
                radiusPx = 8.5f * dpPx,
                idleTimeSec = idleTimeSec + 0.7f
            )
        }

        SeasonalTheme.SNOWY_WINTER -> {
            // Soft frost arcs in top corners
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.48f), Color.Transparent),
                    center = Offset(0f, 0f),
                    radius = 52f * dpPx
                ),
                radius = 52f * dpPx,
                center = Offset(0f, 0f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.48f), Color.Transparent),
                    center = Offset(w, 0f),
                    radius = 52f * dpPx
                ),
                radius = 52f * dpPx,
                center = Offset(w, 0f)
            )
            if (room == HouseRoom.OUTDOOR_CATIO) {
                // Soft snow blanket along lower catio foreground edge
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.62f),
                    topLeft = Offset(0f, floorTop - 4f * dpPx),
                    size = Size(w, 8f * dpPx),
                    cornerRadius = CornerRadius(4f * dpPx, 4f * dpPx)
                )
            }
            for (s in 0..14) {
                val fallT = ((idleTimeSec * 0.14f + s * 0.09f) % 1f)
                val sx = w * ((0.04f + s * 0.068f + sin(idleTimeSec * 0.8f + s) * 0.03f) % 0.96f)
                val sy = h * 0.04f + fallT * (h * 0.88f)
                drawCircle(Color.White.copy(alpha = 0.88f), (2f + (s % 3) * 0.8f) * dpPx, Offset(sx, sy))
            }
        }

        SeasonalTheme.CHRISTMAS -> {
            // Festive holly wreath with cheerful red bow in top-left wall
            val wreathX = w * 0.12f
            val wreathY = h * 0.20f
            drawCircle(Color(0xFF2E7D32), 14f * dpPx, Offset(wreathX, wreathY), style = Stroke(6f * dpPx))
            drawCircle(Color(0xFFD32F2F), 3.4f * dpPx, Offset(wreathX, wreathY + 13f * dpPx))
            drawCircle(Color(0xFFD32F2F), 2.2f * dpPx, Offset(wreathX - 9f * dpPx, wreathY - 9f * dpPx))
            drawCircle(Color(0xFFD32F2F), 2.2f * dpPx, Offset(wreathX + 9f * dpPx, wreathY - 9f * dpPx))

            // Twinkling holiday string lights across top ceiling edge
            val bulbColors = listOf(Color(0xFFE53935), Color(0xFFFFB300), Color(0xFF43A047), Color(0xFF29B6F6))
            val garland = Path().apply {
                moveTo(0f, 8f * dpPx)
                quadraticTo(w * 0.25f, 18f * dpPx, w * 0.50f, 8f * dpPx)
                quadraticTo(w * 0.75f, 18f * dpPx, w, 8f * dpPx)
            }
            drawPath(garland, color = Color(0xFF2E5C3E).copy(alpha = 0.85f), style = Stroke(2f * dpPx))
            for (i in 0..9) {
                val t = (i + 0.5f) / 10f
                val lx = w * t
                val ly = (10f + abs(sin(t * PI.toFloat() * 2f)) * 5f) * dpPx
                val col = bulbColors[i % bulbColors.size]
                val pulse = 0.5f + 0.5f * abs(sin(idleTimeSec * 3.1f + i))
                drawCircle(col.copy(alpha = pulse * 0.42f), 7f * dpPx, Offset(lx, ly))
                drawCircle(col, 3f * dpPx, Offset(lx, ly))
            }

            // Charming corner miniature Christmas tree on right floor edge
            val treeX = w * 0.90f
            val treeBaseY = floorTop + (h - floorTop) * 0.26f
            drawRect(
                color = Color(0xFF6D4C41),
                topLeft = Offset(treeX - 4f * dpPx, treeBaseY - 8f * dpPx),
                size = Size(8f * dpPx, 10f * dpPx)
            )
            val tier1 = Path().apply {
                moveTo(treeX, treeBaseY - 48f * dpPx)
                lineTo(treeX - 18f * dpPx, treeBaseY - 8f * dpPx)
                lineTo(treeX + 18f * dpPx, treeBaseY - 8f * dpPx)
                close()
            }
            val tier2 = Path().apply {
                moveTo(treeX, treeBaseY - 58f * dpPx)
                lineTo(treeX - 14f * dpPx, treeBaseY - 24f * dpPx)
                lineTo(treeX + 14f * dpPx, treeBaseY - 24f * dpPx)
                close()
            }
            drawPath(tier1, color = Color(0xFF2E7D32))
            drawPath(tier2, color = Color(0xFF388E3C))
            // Ornaments & golden star topper
            drawCircle(Color(0xFFE53935), 2.5f * dpPx, Offset(treeX - 6f * dpPx, treeBaseY - 18f * dpPx))
            drawCircle(Color(0xFF42A5F5), 2.5f * dpPx, Offset(treeX + 7f * dpPx, treeBaseY - 16f * dpPx))
            drawCircle(Color(0xFFFFD54F), 2.5f * dpPx, Offset(treeX - 3f * dpPx, treeBaseY - 32f * dpPx))
            val starGlow = 0.5f + 0.5f * abs(sin(idleTimeSec * 2.5f))
            drawCircle(Color(0xFFFFD54F).copy(alpha = starGlow * 0.45f), 8f * dpPx, Offset(treeX, treeBaseY - 60f * dpPx))
            drawCircle(Color(0xFFFFCA28), 4.2f * dpPx, Offset(treeX, treeBaseY - 60f * dpPx))

            // Gentle holiday snow dust
            for (s in 0..8) {
                val fallT = ((idleTimeSec * 0.11f + s * 0.13f) % 1f)
                val sx = w * ((0.06f + s * 0.105f) % 0.94f)
                val sy = h * 0.06f + fallT * (h * 0.85f)
                drawCircle(Color.White.copy(alpha = 0.78f), 2.1f * dpPx, Offset(sx, sy))
            }
        }
    }
}

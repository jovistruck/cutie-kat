package com.example.catgames

import androidx.compose.ui.graphics.Color
import com.example.catgames.ui.components.stripUiEmojis
import com.example.catgames.ui.theme.CatBrownText
import com.example.catgames.ui.theme.CatCream
import com.example.catgames.ui.theme.CatOrange
import com.example.catgames.ui.theme.CatSurface
import com.example.catgames.ui.theme.GhibliWashi
import com.example.catgames.ui.theme.MutedSlateText
import com.example.catgames.ui.theme.MutedText
import com.example.catgames.ui.theme.ShellBorder
import com.example.catgames.ui.theme.StrongBorder
import com.example.catgames.ui.theme.WarmAmberSoft
import com.example.catgames.ui.theme.WarmBorder
import com.example.catgames.ui.theme.WarmElevatedSurface
import com.example.catgames.ui.theme.WarmMainBackground
import com.example.catgames.ui.theme.WarmMutedText
import com.example.catgames.ui.theme.WarmPrimaryText
import com.example.catgames.ui.theme.WarmSecondarySurface
import com.example.catgames.ui.theme.WarmSecondaryText
import com.example.catgames.ui.theme.WarmStrongBorder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.pow

class PolishAndLayoutTest {

    private val deviceStageProfiles = listOf(
        412f to 620f, // Galaxy S26 Ultra portrait stage
        580f to 360f, // Galaxy S26 Ultra landscape split stage
        430f to 640f, // iPhone 16 Pro Max portrait stage
        360f to 340f, // Compact phone stage
        768f to 420f  // Tablet / fold stage
    )

    @Test
    fun sunroomMonsteraAndAllRooms_stayProportionallyBalancedAcrossDevices() {
        deviceStageProfiles.forEach { (w, h) ->
            val sunroomSpots = computeRoomHidingSpotsDp(HouseRoom.GARDEN_SUNROOM, w, h)
            val monstera = sunroomSpots.first { it.spotId == "sunroom_monstera" }
            assertTrue(
                "Monstera width ${monstera.objectWidthDp} should stay <= 118dp on ${w}x$h",
                monstera.objectWidthDp <= 118f
            )
            assertTrue(
                "Monstera height ${monstera.objectHeightDp} should stay <= 118dp on ${w}x$h",
                monstera.objectHeightDp <= 118f
            )

            HouseRoom.entries.forEach { room ->
                val spots = computeRoomHidingSpotsDp(room, w, h)
                assertTrue("$room must provide at least 2 hiding spots", spots.size >= 2)
                spots.forEach { spot ->
                    assertTrue(
                        "${spot.spotId} top (${spot.objectTopDp}) must stay inside stage ($w x $h)",
                        spot.objectTopDp >= 0f && spot.objectRightBound(w)
                    )
                    assertTrue(
                        "${spot.spotId} concealed cat (${spot.concealedCatCenterYDp - 36f}) must hide behind top (${spot.objectTopDp})",
                        spot.concealedCatCenterYDp - 36f >= spot.objectTopDp - 4f
                    )
                }
            }
        }
    }

    private fun RoomHidingSpotDp.objectRightBound(stageW: Float): Boolean =
        objectLeftDp >= 0f && objectLeftDp + objectWidthDp <= stageW + 1f

    @Test
    fun bedroomLampHitBox_matchesBedsideLampAndHasGenerousTouchAreaAcrossDevices() {
        deviceStageProfiles.forEach { (w, h) ->
            val wardrobe = computeRoomHidingSpotsDp(HouseRoom.SUNNY_BEDROOM, w, h)
                .first { it.spotId == "bedroom_wardrobe" }
            val lampCenterX = wardrobe.objectLeftDp + wardrobe.objectWidthDp * 0.5f
            val lampShadeCenterY = wardrobe.objectTopDp - 16f

            val bedroomLamp = computeRoomLampHitBoxDp(HouseRoom.SUNNY_BEDROOM, w, h)
            assertTrue(
                "Bedroom lamp hitbox must contain drawn lamp center ($lampCenterX, $lampShadeCenterY) on ${w}x$h",
                bedroomLamp.contains(lampCenterX, lampShadeCenterY)
            )
            assertTrue(
                "Bedroom lamp touch width ${bedroomLamp.rightDp - bedroomLamp.leftDp} >= 48dp",
                bedroomLamp.rightDp - bedroomLamp.leftDp >= 48f
            )
            assertTrue(
                "Bedroom lamp touch height ${bedroomLamp.bottomDp - bedroomLamp.topDp} >= 36dp",
                bedroomLamp.bottomDp - bedroomLamp.topDp >= 36f
            )

            HouseRoom.entries.forEach { room ->
                val box = computeRoomLampHitBoxDp(room, w, h)
                assertTrue("$room lamp left >= 0", box.leftDp >= 0f)
                assertTrue("$room lamp right <= $w", box.rightDp <= w + 0.01f)
                assertTrue("$room lamp top >= 0", box.topDp >= 0f)
                assertTrue("$room lamp bottom <= $h", box.bottomDp <= h + 0.01f)
            }
        }
    }

    @Test
    fun bellyRollAndBellyRubShadows_remainFloorAnchoredAndNeverRotate() {
        listOf(PetAction.ROLL, PetAction.BELLY_RUB).forEach { action ->
            for (step in 0..20) {
                val p = step / 20f
                val pose = computeRealisticCatPose(
                    action = action,
                    progress = p,
                    idleTimeSec = 0f,
                    stageWidthDp = 412f,
                    stageHeightDp = 620f
                )
                val shadow = computeCatShadowGeometry(pose)
                assertEquals(
                    "Shadow rotation must remain 0f during $action at p=$p (cat rot=${pose.bodyRotationDeg})",
                    0f,
                    shadow.rotationDeg,
                    0.0001f
                )
                assertTrue("Shadow top must remain on floor at p=$p", shadow.top in 160f..178f)
                assertTrue("Shadow width must remain positive at p=$p", shadow.width in 45f..135f)
            }
        }
    }

    @Test
    fun allCatProfiles_haveMatchingFaceAndBodyCoatColors() {
        CatCustomizationCatalog.catProfiles.forEach { profile ->
            assertEquals(
                "Profile ${profile.id} headColor must match defaultPrimary",
                profile.defaultPrimary,
                profile.headColor
            )
            assertEquals(
                "Resolved head color for ${profile.id} must match primary coat",
                profile.defaultPrimary,
                CatCustomizationCatalog.resolveHeadColorForCatType(profile.defaultPrimary)
            )
        }
        assertEquals(Color.White, CatCustomizationCatalog.resolveHeadColorForCatType(Color.White))
    }

    @Test
    fun stripUiEmojis_removesPictographsWhilePreservingMultilingualText() {
        val samples = listOf(
            "🏡 Pet Mode • Home" to "Pet Mode • Home",
            "🔓 🐾15" to "15",
            "🌸 桜の部屋" to "桜の部屋",
            "🐾 مرحباً بالعالم" to "مرحباً بالعالم",
            "🔥 고양이 튜브" to "고양이 튜브",
            "🌿 Скрытый тайник" to "Скрытый тайник",
            "🌻 बगीचा कमरा" to "बगीचा कमरा",
            "🍋 ห้องนั่งเล่น" to "ห้องนั่งเล่น",
            "⚡ Café & Crème" to "Café & Crème"
        )
        samples.forEach { (raw, expectedContains) ->
            val stripped = stripUiEmojis(raw)
            assertFalse("No pictograph emojis should remain in '$stripped'", stripped.contains("🏡"))
            assertFalse("No paw emoji should remain in '$stripped'", stripped.contains("🐾"))
            assertFalse("No lock emoji should remain in '$stripped'", stripped.contains("🔒"))
            assertFalse("No flower emoji should remain in '$stripped'", stripped.contains("🌸"))
            assertEquals(expectedContains, stripped)
        }
    }

    @Test
    fun expressiveAnimations_keepFullScaleAndBoundedSquashStretch() {
        val actionsToCheck = listOf(
            null,
            PetAction.ROLL,
            PetAction.JUMPING_AROUND,
            PetAction.KNEADING,
            PetAction.WAIT_AND_POUNCE
        )
        actionsToCheck.forEach { action ->
            for (step in 0..20) {
                val p = step / 20f
                val pose = computeRealisticCatPose(
                    action = action,
                    progress = p,
                    idleTimeSec = step * 0.4f,
                    stageWidthDp = 412f,
                    stageHeightDp = 620f
                )
                assertEquals(1f, pose.scaleX, 0.0001f)
                assertEquals(1f, pose.scaleY, 0.0001f)
                assertTrue(
                    "squashX out of range for $action at p=$p: ${pose.squashX}",
                    pose.squashX in 0.80f..1.20f
                )
                assertTrue(
                    "squashY out of range for $action at p=$p: ${pose.squashY}",
                    pose.squashY in 0.80f..1.20f
                )
            }
        }
    }

    @Test
    fun brandPalette_retainsSubtleOrangeWhiteBeigeWithNeutralFoundation() {
        fun hsvOf(c: Color): Triple<Float, Float, Float> {
            val r = c.red
            val g = c.green
            val b = c.blue
            val maxC = maxOf(r, g, b)
            val minC = minOf(r, g, b)
            val delta = maxC - minC
            val hue = when {
                delta < 1e-5f -> 0f
                maxC == r -> 60f * (((g - b) / delta) % 6f)
                maxC == g -> 60f * (((b - r) / delta) + 2f)
                else -> 60f * (((r - g) / delta) + 4f)
            }.let { if (it < 0f) it + 360f else it }
            val sat = if (maxC < 1e-5f) 0f else delta / maxC
            return Triple(hue, sat, maxC)
        }

        fun relativeLuminance(c: Color): Double {
            fun chan(v: Float): Double =
                if (v <= 0.03928f) v / 12.92 else ((v + 0.055) / 1.055).pow(2.4)
            return 0.2126 * chan(c.red) + 0.7152 * chan(c.green) + 0.0722 * chan(c.blue)
        }

        fun contrastRatio(a: Color, b: Color): Double {
            val l1 = relativeLuminance(a)
            val l2 = relativeLuminance(b)
            return (maxOf(l1, l2) + 0.05) / (minOf(l1, l2) + 0.05)
        }

        // Verify exact Warm Cosy UI Palette hex tokens & aliases
        assertEquals(Color(0xFFF8F5F0), WarmMainBackground)
        assertEquals(Color(0xFFF2ECE3), WarmSecondarySurface)
        assertEquals(Color(0xFFFFFDF9), WarmElevatedSurface)
        assertEquals(Color(0xFFD8CEC0), WarmBorder)
        assertEquals(Color(0xFFC4B8A7), WarmStrongBorder)
        assertEquals(Color(0xFF36312B), WarmPrimaryText)
        assertEquals(Color(0xFF6C645B), WarmSecondaryText)
        assertEquals(Color(0xFF9A9288), WarmMutedText)

        assertEquals(WarmMainBackground, CatCream)
        assertEquals(WarmSecondarySurface, CatSurface)
        assertEquals(WarmElevatedSurface, GhibliWashi)
        assertEquals(WarmBorder, ShellBorder)
        assertEquals(WarmStrongBorder, StrongBorder)
        assertEquals(WarmPrimaryText, CatBrownText)
        assertEquals(WarmSecondaryText, MutedSlateText)
        assertEquals(WarmMutedText, MutedText)

        // All 7 seasonal palettes share the warm cosy background/surface/border foundation without pure white
        SeasonalTheme.entries.forEach { season ->
            val sp = seasonalPaletteFor(season)
            assertEquals("Season $season background must match WarmMainBackground", WarmMainBackground, sp.background)
            assertEquals("Season $season surface must match WarmElevatedSurface", WarmElevatedSurface, sp.surface)
            assertEquals("Season $season surfaceVariant must match WarmSecondarySurface", WarmSecondarySurface, sp.surfaceVariant)
            assertEquals("Season $season border must match WarmBorder", WarmBorder, sp.border)
            assertFalse("Season $season background must not be pure #FFFFFF", sp.background == Color.White)
            assertFalse("Season $season surface must not be pure #FFFFFF", sp.surface == Color.White)
        }

        val (_, creamSat, creamVal) = hsvOf(CatCream)
        val (_, surfaceSat, surfaceVal) = hsvOf(CatSurface)
        assertTrue("CatCream must stay low-saturation neutral ($creamSat)", creamSat < 0.10f && creamVal > 0.90f)
        assertTrue("CatSurface must stay low-saturation neutral ($surfaceSat)", surfaceSat < 0.10f && surfaceVal > 0.85f)

        val (orangeHue, orangeSat, orangeVal) = hsvOf(CatOrange)
        assertTrue("CatOrange hue must stay warm orange ($orangeHue deg)", orangeHue in 18f..38f)
        assertTrue("CatOrange saturation must stay sophisticated ($orangeSat)", orangeSat in 0.55f..0.82f)
        assertTrue("CatOrange value must stay balanced ($orangeVal)", orangeVal in 0.70f..0.92f)

        val (beigeHue, beigeSat, beigeVal) = hsvOf(WarmAmberSoft)
        assertTrue("WarmAmberSoft hue must stay warm beige ($beigeHue deg)", beigeHue in 20f..48f)
        assertTrue("WarmAmberSoft must remain whisper-soft ($beigeSat, $beigeVal)", beigeSat < 0.14f && beigeVal > 0.90f)

        assertTrue("Primary ink on elevated surface contrast >= 10.0", contrastRatio(CatBrownText, GhibliWashi) >= 10.0)
        assertTrue("Primary ink on main background contrast >= 10.0", contrastRatio(CatBrownText, CatCream) >= 10.0)
        assertTrue("Primary ink on secondary surface contrast >= 10.0", contrastRatio(CatBrownText, CatSurface) >= 10.0)
        assertTrue("Secondary text on elevated surface WCAG AA >= 4.5", contrastRatio(MutedSlateText, GhibliWashi) >= 4.5)
        assertTrue("Secondary text on main background WCAG AA >= 4.5", contrastRatio(MutedSlateText, CatCream) >= 4.5)
        assertTrue("Secondary text on secondary surface WCAG AA >= 4.5", contrastRatio(MutedSlateText, CatSurface) >= 4.5)
    }

    @Test
    fun whiteMuzzleSystem_producesHarmoniousStyleAndAlignedWhiskersForAllCatsAndPoses() {
        fun relLuminance(c: Color): Float =
            0.2126f * c.red + 0.7152f * c.green + 0.0722f * c.blue

        fun saturation(c: Color): Float {
            val maxC = maxOf(c.red, c.green, c.blue)
            val minC = minOf(c.red, c.green, c.blue)
            return if (maxC < 1e-5f) 0f else (maxC - minC) / maxC
        }

        // Verify all 7 cat profiles and all 11 coat colors receive a clean, harmonious white muzzle
        val colorsToVerify = (CatCustomizationCatalog.catProfiles.map { it.defaultPrimary } +
            CatCustomizationCatalog.primaryCatColors.map { it.color }).distinct()

        colorsToVerify.forEach { primary ->
            val resolvedHead = CatCustomizationCatalog.resolveHeadColorForCatType(primary)
            val isPureWhite = primary.red > 0.96f && primary.green > 0.96f && primary.blue > 0.96f
            val style = computeCatMuzzleStyle(resolvedHead, isPureWhite)
            val coreLum = relLuminance(style.coreWhiteColor)
            val coreSat = saturation(style.coreWhiteColor)

            assertTrue("Muzzle core must remain soft white (lum=$coreLum)", coreLum >= 0.84f)
            assertTrue("Muzzle core must remain low saturation white (sat=$coreSat)", coreSat <= 0.12f)

            val headLum = relLuminance(resolvedHead)
            if (headLum < 0.28f) {
                // Dark coats (Oreo, Chocolate Cocoa) soften white slightly so it isn't harsh or glaring
                assertTrue("Dark fur muzzle must be softly toned (lum=$coreLum)", coreLum < 0.985f)
            }
            if (isPureWhite) {
                assertTrue(
                    "Pure white coats (Lucy) must have visible soft chin shading",
                    style.chinShadeColor != Color.White
                )
            }
        }

        // Verify muzzle geometry fits inside every face shape and anchors all whiskers inside the muzzle oval
        val faceShapes = listOf(
            listOf(38f, 42f, 124f, 94f, 0f),   // Standard articulated cat face
            listOf(38f, 42f, 124f, 94f, 1f),   // Loafing articulated cat face
            listOf(40f, 45f, 120f, 93f, 0f),   // Classic Doubler icon face
            listOf(50f, 52f, 84f, 74f, 0f)     // Halloween companion cat face
        )
        faceShapes.forEach { shape ->
            val hLeft = shape[0]
            val hTop = shape[1]
            val hW = shape[2]
            val hH = shape[3]
            val loaf = shape[4] > 0.5f
            val geo = computeCatMuzzleGeometry(hLeft, hTop, hW, hH, isLoafing = loaf)

            assertTrue("Muzzle left must sit inside head", geo.ovalLeft > hLeft)
            assertTrue("Muzzle right must sit inside head", geo.ovalLeft + geo.ovalWidth < hLeft + hW)
            assertTrue("Muzzle top must sit inside head", geo.ovalTop > hTop)
            assertTrue("Muzzle bottom must sit inside head", geo.ovalTop + geo.ovalHeight <= hTop + hH)

            val rx = geo.ovalWidth * 0.5f
            val ry = geo.ovalHeight * 0.5f
            val cx = geo.ovalLeft + rx
            val cy = geo.ovalTop + ry
            (geo.leftWhiskerOrigins + geo.rightWhiskerOrigins).forEach { pt ->
                val dx = (pt.x - cx) / rx
                val dy = (pt.y - cy) / ry
                assertTrue(
                    "Whisker origin $pt must originate inside white muzzle ellipse ($cx,$cy rx=$rx ry=$ry)",
                    dx * dx + dy * dy < 1.0f
                )
            }
        }
    }

    @Test
    fun loafActivity_maintainsLoafSilhouetteTuckedPawsSubtleAnimationsAutonomyAndNonOverlap() {
        val tailSet = mutableSetOf<Int>()
        val squashYSet = mutableSetOf<Int>()
        val blinkPeaks = mutableListOf<Float>()
        val headTiltSet = mutableSetOf<Int>()
        val earTwitchSet = mutableSetOf<Int>()

        HouseRoom.entries.forEach { room ->
            deviceStageProfiles.forEach { (w, h) ->
                for (step in 0..20) {
                    val p = step / 20f
                    val pose = computeRealisticCatPose(
                        action = PetAction.CAT_LOAF,
                        progress = p,
                        idleTimeSec = step * 0.35f,
                        stageWidthDp = w,
                        stageHeightDp = h,
                        selectedRoom = room,
                        hideVariantIndex = room.ordinal
                    )
                    assertEquals("CAT_LOAF must stay in CAT_LOAF silhouette at p=$p", CatSitStyle.CAT_LOAF, pose.sitStyle)
                    assertEquals("CAT_LOAF must wrap tail at p=$p", CatTailPose.WRAPPED, pose.tailPose)
                    assertEquals(0f, pose.frontLeftPawLift, 0.0001f)
                    assertEquals(0f, pose.frontRightPawLift, 0.0001f)
                    assertEquals(0f, pose.frontLeftLegDeg, 0.0001f)
                    assertEquals(0f, pose.frontRightLegDeg, 0.0001f)
                    assertEquals(0f, pose.backLeftLegDeg, 0.0001f)
                    assertEquals(0f, pose.backRightLegDeg, 0.0001f)
                    assertEquals(1f, pose.scaleX, 0.0001f)
                    assertEquals(1f, pose.scaleY, 0.0001f)
                    assertFalse(pose.offsetXDp.isNaN())
                    assertFalse(pose.offsetYDp.isNaN())
                    assertTrue("CAT_LOAF X bounded in stage $w", kotlin.math.abs(pose.offsetXDp) <= w * 0.5f)
                    assertTrue("CAT_LOAF squashX bounded", pose.squashX in 0.85f..1.15f)
                    assertTrue("CAT_LOAF squashY bounded", pose.squashY in 0.85f..1.15f)

                    val tailPts = computeTailCurvePoints(pose, -pose.spineArch * 18f, pose.bodyStretch * 22f)
                    listOf(tailPts.c1, tailPts.c2, tailPts.tip).forEach { pt ->
                        assertTrue("Loaf tail X inside safe canvas", pt.x in 16f..184f)
                        assertTrue("Loaf tail Y inside safe canvas", pt.y in 16f..184f)
                    }

                    if (room == HouseRoom.LIVING_ROOM && w == 412f) {
                        tailSet.add((pose.tailPhase * 10f).toInt())
                        squashYSet.add((pose.squashY * 1000f).toInt())
                        blinkPeaks.add(pose.slowBlinkAmount)
                        headTiltSet.add((pose.headTiltDeg * 10f).toInt())
                        earTwitchSet.add((pose.earTwitchDeg * 10f).toInt())
                    }
                }
            }
        }

        // Verify subtle breathing, blinking, ear twitches, head tilts & tail motion occur during loafing
        assertTrue("Breathing should gently modulate loaf squashY", squashYSet.size >= 4)
        assertTrue("Blinking should peak smoothly during loafing", blinkPeaks.max() > 0.7f)
        assertTrue("Eyes should stay open between blinks while loafing", blinkPeaks.min() < 0.05f)
        assertTrue("Head should move gently during loafing", headTiltSet.size >= 4)
        assertTrue("Ears should subtly twitch during loafing", earTwitchSet.size >= 3)
        assertTrue("Tail should subtly shift during loafing", tailSet.size >= 4)

        // Verify wider grounded shadow for loaf vs standard sit
        val loafPose = computeRealisticCatPose(PetAction.CAT_LOAF, 0.5f, 0f, 412f, 620f)
        val sitPose = CatArticulationPose(sitStyle = CatSitStyle.STANDARD_SIT)
        val loafShadow = computeCatShadowGeometry(loafPose)
        val sitShadow = computeCatShadowGeometry(sitPose)
        assertEquals(0f, loafShadow.rotationDeg, 0.0001f)
        assertTrue("Loaf shadow should be wider than standard sit", loafShadow.width > sitShadow.width)

        // Verify autonomy supports Kitty Loaf across all 5 rooms and picks it autonomously
        var autonomousLoafCount = 0
        HouseRoom.entries.forEach { room ->
            val ctx = AutonomyContext(
                room = room,
                mood = CatMood.SLEEPY,
                weather = WorldWeather.GENTLE_RAIN,
                isWindowNight = false,
                isLampOn = true,
                hourOfDay = 15
            )
            assertTrue(
                "CAT_LOAF weight must be > 0 in $room",
                CutieKatAutonomyEngine.computeActionWeight(PetAction.CAT_LOAF, ctx) > 0f
            )
            for (seed in 1..40) {
                val dec = CutieKatAutonomyEngine.decideAutonomousAction(ctx, kotlin.random.Random(seed + room.ordinal * 100))
                if (dec is AutonomyDecision.RunSequence &&
                    dec.sequence.steps.any { it.action == PetAction.CAT_LOAF }
                ) {
                    autonomousLoafCount++
                }
            }
        }
        assertTrue("Autonomy should naturally choose Kitty Loaf across rooms", autonomousLoafCount >= 5)

        // Verify strict single-action lock prevents overlap while loafing
        val lock = CatActionLock()
        val loafToken = lock.tryStart(PetAction.CAT_LOAF.name, PetAction.CAT_LOAF.busyLabel, isAutonomous = true)
        assertTrue(loafToken != null && lock.isBusy)
        assertEquals("Loafing", lock.active?.busyLabel)
        assertEquals(null, lock.tryStart(PetAction.FEED_FISH.name, PetAction.FEED_FISH.busyLabel, isAutonomous = false))
        assertEquals(null, lock.tryStart(PetAction.SLEEP_NAP.name, PetAction.SLEEP_NAP.busyLabel, isAutonomous = false))
        assertEquals(null, lock.tryStart("HIDE_AND_SEEK", "Hiding", isAutonomous = true))
        assertTrue(lock.complete(loafToken!!))
        assertFalse(lock.isBusy)
    }
}

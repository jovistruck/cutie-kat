package com.example.catgames

import androidx.compose.ui.graphics.Color
import com.example.catgames.ui.components.stripUiEmojis
import com.example.catgames.ui.theme.CatBrownText
import com.example.catgames.ui.theme.CatCream
import com.example.catgames.ui.theme.CatOrange
import com.example.catgames.ui.theme.CatSurface
import com.example.catgames.ui.theme.GhibliWashi
import com.example.catgames.ui.theme.WarmAmberSoft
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

        assertEquals(Color.White, GhibliWashi)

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

        assertTrue("Ink on white contrast >= 10.0", contrastRatio(CatBrownText, GhibliWashi) >= 10.0)
        assertTrue("Ink on CatCream contrast >= 10.0", contrastRatio(CatBrownText, CatCream) >= 10.0)
    }
}

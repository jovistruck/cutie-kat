package com.example.catgames

import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigInteger
import java.util.Locale

class CatDoublerStateTest {

    @Test
    fun initialState_hasOneCatAtFullSize() {
        val state = CatDoublerState()
        assertEquals(BigInteger.ONE, state.catCount)
        assertEquals(256f, state.catSizeDp, 0.001f)
        assertEquals("1", state.formattedCount(Locale.US))
    }

    @Test
    fun onCatTapped_doublesCatsAndHalvesSize() {
        var state = CatDoublerState()

        // 1st tap -> 2 cats, 128dp
        state = state.onCatTapped()
        assertEquals(BigInteger.valueOf(2), state.catCount)
        assertEquals(128f, state.catSizeDp, 0.001f)

        // 2nd tap -> 4 cats, 64dp
        state = state.onCatTapped()
        assertEquals(BigInteger.valueOf(4), state.catCount)
        assertEquals(64f, state.catSizeDp, 0.001f)

        // 3rd tap -> 8 cats, 32dp
        state = state.onCatTapped()
        assertEquals(BigInteger.valueOf(8), state.catCount)
        assertEquals(32f, state.catSizeDp, 0.001f)
    }

    @Test
    fun onCatDoubleTapped_dividesCatsByTwoAndDoublesSize() {
        var state = CatDoublerState()
        // Tap twice -> 4 cats at 64dp
        state = state.onCatTapped().onCatTapped()
        assertEquals(BigInteger.valueOf(4), state.catCount)
        assertEquals(64f, state.catSizeDp, 0.001f)

        // Double tap -> 2 cats at 128dp
        state = state.onCatDoubleTapped()
        assertEquals(BigInteger.valueOf(2), state.catCount)
        assertEquals(128f, state.catSizeDp, 0.001f)

        // Double tap again -> 1 cat at 256dp
        state = state.onCatDoubleTapped()
        assertEquals(BigInteger.ONE, state.catCount)
        assertEquals(256f, state.catSizeDp, 0.001f)

        // Double tap at 1 cat stays at 1 cat
        state = state.onCatDoubleTapped()
        assertEquals(BigInteger.ONE, state.catCount)
        assertEquals(256f, state.catSizeDp, 0.001f)
    }

    @Test
    fun formattedCount_usesCompactKMBTNotation() {
        assertEquals("999", CatDoublerState.formatCompactNumber(BigInteger.valueOf(999), Locale.US))
        assertEquals("1k", CatDoublerState.formatCompactNumber(BigInteger.valueOf(1_000), Locale.US))
        assertEquals("1.02k", CatDoublerState.formatCompactNumber(BigInteger.valueOf(1_024), Locale.US))
        assertEquals("1.04m", CatDoublerState.formatCompactNumber(BigInteger.valueOf(1_048_576), Locale.US))
        assertEquals("1.07b", CatDoublerState.formatCompactNumber(BigInteger.valueOf(1_073_741_824L), Locale.US))
    }

    @Test
    fun renderSizeDp_respectsMinimumFloorAfterManyTaps() {
        var state = CatDoublerState()
        repeat(10) {
            state = state.onCatTapped()
        }
        assertEquals(BigInteger.valueOf(1024), state.catCount)
        assertEquals(0.25f, state.catSizeDp, 0.0001f)
        assertEquals(CatDoublerState.MIN_RENDER_CAT_SIZE_DP, state.renderSizeDp, 0.0001f)
    }

    @Test
    fun petAction_classifiesCatNapAsCareAndPreservesAllBehaviors() {
        org.junit.Assert.assertEquals(5, PetAction.careActions.size)
        org.junit.Assert.assertTrue(PetAction.SLEEP_NAP.isCareAction)
        org.junit.Assert.assertFalse(PetAction.SLEEP_NAP.isTapBehavior)
        org.junit.Assert.assertTrue(PetAction.SLEEP_NAP in PetAction.careActions)
        org.junit.Assert.assertEquals(37, PetAction.tapBehaviors.size)
        org.junit.Assert.assertEquals(12, PetAction.specialReactions.size)
        org.junit.Assert.assertEquals(54, PetAction.entries.size)
        org.junit.Assert.assertEquals(4, PetAction.entries.count { it.isLockedActivity })
        org.junit.Assert.assertTrue(PetAction.SHOWER_BREAK.isLockedActivity)
        org.junit.Assert.assertTrue(PetAction.FEED_FISH.isLockedActivity)
        org.junit.Assert.assertTrue(PetAction.FEED_MILK.isLockedActivity)
        org.junit.Assert.assertTrue(PetAction.TOILET_BREAK.isLockedActivity)
        org.junit.Assert.assertFalse(PetAction.SLEEP_NAP.isLockedActivity)
        org.junit.Assert.assertFalse(PetAction.WAIT_AND_POUNCE.isLockedActivity)
        org.junit.Assert.assertFalse(PetAction.GO_HIDE_BURST.isLockedActivity)
        org.junit.Assert.assertFalse(PetAction.MOONWALK.isLockedActivity)
        org.junit.Assert.assertTrue(PetAction.GROOM_PAW in PetAction.tapBehaviors)
        org.junit.Assert.assertTrue(PetAction.CURIOUS_LOOK in PetAction.tapBehaviors)
        org.junit.Assert.assertTrue(PetAction.WINDOW_GAZE in PetAction.tapBehaviors)
        org.junit.Assert.assertTrue(PetAction.INVESTIGATE_FURNITURE in PetAction.tapBehaviors)
        org.junit.Assert.assertTrue(PetAction.CHASE_BUTTERFLY in PetAction.tapBehaviors)
        org.junit.Assert.assertTrue(PetAction.LEAD_PLAYER in PetAction.tapBehaviors)
        // New living & rare behaviours
        listOf(
            PetAction.WANDER_EXPLORE, PetAction.LOOK_BEHIND, PetAction.PAW_AIR,
            PetAction.STARE_AT_NOTHING, PetAction.SIT_AND_WATCH, PetAction.PLAY_BOW,
            PetAction.SUDDEN_STRETCH, PetAction.BIG_YAWN, PetAction.TAIL_CHASE,
            PetAction.SIDE_FLOP, PetAction.EXCITED_HOP
        ).forEach { org.junit.Assert.assertTrue("$it should be a tap behavior", it in PetAction.tapBehaviors) }
        org.junit.Assert.assertTrue(PetAction.CAT_LOAF in PetAction.tapBehaviors)
        org.junit.Assert.assertFalse(PetAction.CAT_LOAF.isCareAction)
        org.junit.Assert.assertFalse(PetAction.CAT_LOAF.isLockedActivity)
        listOf(
            PetAction.CIRCLE_SPIN, PetAction.FUNNY_SLEEP_POSE,
            PetAction.LEGENDARY_FLOAT_PURR, PetAction.LEGENDARY_VICTORY_DANCE, PetAction.LEGENDARY_ZEN_BLOSSOM
        ).forEach { org.junit.Assert.assertTrue("$it should be a special reaction", it in PetAction.specialReactions) }
    }

    @Test
    fun bondProgression_moods_secrets_rareEvents_andFavoriteToyMemoryWorkReliably() {
        // Bond progression
        org.junit.Assert.assertEquals(1, CutieKatProgression.bondLevelFromXp(0))
        org.junit.Assert.assertTrue(CutieKatProgression.bondLevelFromXp(120) >= 3)
        org.junit.Assert.assertTrue(CutieKatProgression.bondProgressInLevel(15) in 0.1f..0.9f)

        // Daily favorite room rotates across days
        val uniqueRooms = (0..4).map { CutieKatProgression.dailyFavoriteRoom(it) }.toSet()
        org.junit.Assert.assertEquals(HouseRoom.entries.size, uniqueRooms.size)

        // Locked care actions are NEVER ignored even in Mischievous mood
        org.junit.Assert.assertFalse(
            CutieKatProgression.shouldIgnoreCommand(CatMood.MISCHIEVOUS, PetAction.SHOWER_BREAK, 0f)
        )
        org.junit.Assert.assertTrue(
            CutieKatProgression.shouldIgnoreCommand(CatMood.MISCHIEVOUS, PetAction.ROLL, 0.02f)
        )

        // Anticipation petting: normal tap gives affection (not flat coin every tap); 5th streak gives Heart Burst bonus
        val normalPet = CutieKatProgression.evaluatePetReaction(
            petStreak = 1,
            mood = CatMood.HAPPY,
            room = HouseRoom.LIVING_ROOM,
            isDailyFavoriteRoom = false,
            weather = WorldWeather.SUNNY_BREEZE,
            isSleeping = false,
            isTailPet = false,
            livingRoomTailPetCount = 0,
            roll = 0.10f
        )
        org.junit.Assert.assertEquals(0, normalPet.bonusCoins)
        org.junit.Assert.assertTrue(normalPet.affectionGain > 0)

        val milestonePet = CutieKatProgression.evaluatePetReaction(
            petStreak = 5,
            mood = CatMood.HAPPY,
            room = HouseRoom.LIVING_ROOM,
            isDailyFavoriteRoom = true,
            weather = WorldWeather.SUNNY_BREEZE,
            isSleeping = false,
            isTailPet = false,
            livingRoomTailPetCount = 0,
            roll = 0.20f
        )
        org.junit.Assert.assertTrue(milestonePet.bonusCoins > 0)

        // Room Secrets: 10 tail pets -> Moonwalk, Bedroom sleep -> Dream Bubble, Sunroom rain -> Water Drops
        val moonwalk = CutieKatProgression.evaluatePetReaction(
            petStreak = 3,
            mood = CatMood.HAPPY,
            room = HouseRoom.LIVING_ROOM,
            isDailyFavoriteRoom = false,
            weather = WorldWeather.SUNNY_BREEZE,
            isSleeping = false,
            isTailPet = true,
            livingRoomTailPetCount = 10,
            roll = 0.50f
        )
        org.junit.Assert.assertEquals(SecretIds.GL_TAIL_MOONWALK, moonwalk.unlockedSecretId)
        org.junit.Assert.assertEquals(PetAction.MOONWALK, moonwalk.suggestedAction)

        val dream = CutieKatProgression.evaluatePetReaction(
            petStreak = 2,
            mood = CatMood.SLEEPY,
            room = HouseRoom.SUNNY_BEDROOM,
            isDailyFavoriteRoom = false,
            weather = WorldWeather.SUNNY_BREEZE,
            isSleeping = true,
            isTailPet = false,
            livingRoomTailPetCount = 0,
            roll = 0.50f
        )
        org.junit.Assert.assertEquals(SecretIds.BR_DREAM_CHASER, dream.unlockedSecretId)

        val rain = CutieKatProgression.evaluatePetReaction(
            petStreak = 2,
            mood = CatMood.CURIOUS,
            room = HouseRoom.GARDEN_SUNROOM,
            isDailyFavoriteRoom = false,
            weather = WorldWeather.GENTLE_RAIN,
            isSleeping = false,
            isTailPet = false,
            livingRoomTailPetCount = 0,
            roll = 0.50f
        )
        org.junit.Assert.assertEquals(SecretIds.GS_WATER_DROP_HUNTER, rain.unlockedSecretId)
        org.junit.Assert.assertEquals(PetAction.WINDOW_GAZE, rain.suggestedAction)

        val catioRain = CutieKatProgression.evaluatePetReaction(
            petStreak = 2,
            mood = CatMood.CURIOUS,
            room = HouseRoom.OUTDOOR_CATIO,
            isDailyFavoriteRoom = false,
            weather = WorldWeather.GENTLE_RAIN,
            isSleeping = false,
            isTailPet = false,
            livingRoomTailPetCount = 0,
            roll = 0.50f
        )
        org.junit.Assert.assertEquals(PetAction.WATCH_RAIN, catioRain.suggestedAction)

        // Rare events (0.5% Golden Butterfly, Night Ghost Mouse, Full Moon Super Zoomies, Star Visitor)
        org.junit.Assert.assertEquals(
            RareWorldEvent.STAR_VISITOR,
            CutieKatProgression.rollRareWorldEvent(true, WorldWeather.FULL_MOON, HouseRoom.OUTDOOR_CATIO, 0.004f)
        )
        org.junit.Assert.assertEquals(
            RareWorldEvent.GOLDEN_BUTTERFLY,
            CutieKatProgression.rollRareWorldEvent(false, WorldWeather.SUNNY_BREEZE, HouseRoom.LIVING_ROOM, 0.004f)
        )
        org.junit.Assert.assertEquals(
            RareWorldEvent.GHOST_MOUSE,
            CutieKatProgression.rollRareWorldEvent(true, WorldWeather.SUNNY_BREEZE, HouseRoom.LIVING_ROOM, 0.03f)
        )
        org.junit.Assert.assertEquals(
            RareWorldEvent.FULL_MOON_ZOOMIES,
            CutieKatProgression.rollRareWorldEvent(false, WorldWeather.FULL_MOON, HouseRoom.LIVING_ROOM, 0.08f)
        )

        // Favorite toy memory
        val fav = CutieKatProgression.favoriteToyFromCounts(mapOf("FEATHER_WAND" to 4, "CATCH_BALL" to 2))
        org.junit.Assert.assertEquals(PetAction.FEATHER_WAND, fav)
    }

    @Test
    fun multiSpotHideAndSeekAndSpecialReactions_remainBoundedAndPhysicalAcrossAllRooms() {
        HouseRoom.entries.forEach { room ->
            val spots = computeRoomHidingSpotsDp(room, 360f, 340f)
            org.junit.Assert.assertTrue("Every room must have >= 2 persistent hiding spots", spots.size >= 2)
            spots.indices.forEach { idx ->
                val entering = computeHideAndSeekCatPose(HideAndSeekPhase.ENTERING, 0.9f, 0f, room, idx, 360f, 340f)
                val waiting = computeHideAndSeekCatPose(HideAndSeekPhase.HIDING_WAIT_FOR_PLAYER, 0f, 1.0f, room, idx, 360f, 340f)
                val foundEnd = computeHideAndSeekCatPose(HideAndSeekPhase.FOUND_BURST, 1.0f, 0f, room, idx, 360f, 340f)
                org.junit.Assert.assertTrue(isCatBehindHideAndSeekSpot(HideAndSeekPhase.HIDING_WAIT_FOR_PLAYER, 0f))
                org.junit.Assert.assertFalse(isCatBehindHideAndSeekSpot(HideAndSeekPhase.FOUND_BURST, 1.0f))
                org.junit.Assert.assertEquals(1f, entering.scaleX, 0.001f)
                org.junit.Assert.assertEquals(1f, waiting.tailTuck, 0.01f)
                org.junit.Assert.assertEquals(0f, foundEnd.offsetXDp, 0.01f)
            }
        }

        // All 7 new special/discovery animations keep full 1:1 cat scale and stay bounded
        PetAction.specialReactions.forEach { action ->
            listOf(0f, 0.25f, 0.5f, 0.75f, 1f).forEach { p ->
                val pose = computeRealisticCatPose(action, p, 0f, 360f, 340f)
                org.junit.Assert.assertEquals(1f, pose.scaleX, 0.001f)
                org.junit.Assert.assertEquals(1f, pose.scaleY, 0.001f)
                org.junit.Assert.assertTrue(kotlin.math.abs(pose.offsetXDp) <= 130f)
            }
        }
    }

    @Test
    fun lunaProfile_hasConsistentGreyHeadColor() {
        val luna = CatCustomizationCatalog.catProfiles.firstOrNull { it.id == "luna" }
        org.junit.Assert.assertNotNull(luna)
        luna!!
        org.junit.Assert.assertEquals("Luna", luna.name)
        val expectedGrey = androidx.compose.ui.graphics.Color(0xFF90A4AE)
        org.junit.Assert.assertEquals(expectedGrey, luna.headColor)
        org.junit.Assert.assertEquals(
            expectedGrey,
            CatCustomizationCatalog.resolveHeadColorForCatType(luna.defaultPrimary)
        )
    }

    @Test
    fun waitAndPounce_transitionsSmoothlyFromCrouchToPounceToIdle() {
        val idle = computeRealisticCatPose(null, 0f, 0f, 360f, 340f)
        val crouch = computeRealisticCatPose(PetAction.WAIT_AND_POUNCE, 0.30f, 0f, 360f, 340f)
        val leap = computeRealisticCatPose(PetAction.WAIT_AND_POUNCE, 0.62f, 0f, 360f, 340f)
        val caught = computeRealisticCatPose(PetAction.WAIT_AND_POUNCE, 0.78f, 0f, 360f, 340f)
        val recovered = computeRealisticCatPose(PetAction.WAIT_AND_POUNCE, 1.0f, 0f, 360f, 340f)

        org.junit.Assert.assertTrue(crouch.offsetXDp < 0f)
        org.junit.Assert.assertTrue(crouch.headDipY > 10f)
        org.junit.Assert.assertTrue(leap.offsetYDp < idle.offsetYDp)
        org.junit.Assert.assertTrue(leap.showClaws)
        org.junit.Assert.assertTrue(caught.offsetXDp > 0f)
        org.junit.Assert.assertEquals(0f, recovered.offsetXDp, 0.01f)
    }

    @Test
    fun goHideBurst_usesPersistentRoomObjectsWithContinuousMotionConcealmentPeekShakeAndPlayfulBurst() {
        val stages = listOf(360f to 340f, 768f to 420f)
        stages.forEach { (stageW, stageH) ->
            val idle = computeRealisticCatPose(null, 0f, 0f, stageW, stageH)
            HouseRoom.entries.forEach { room ->
                val spot = computeRoomHidingSpotDp(room, stageW, stageH)
                if (room == HouseRoom.OUTDOOR_CATIO) {
                    val catio = computeCatioLayoutDp(stageW, stageH)
                    org.junit.Assert.assertTrue(
                        "Outdoor shelter top (${spot.objectTopDp}) must stay cleanly below overhead pipe bottom (${catio.tubeBottomYDp})",
                        spot.objectTopDp >= catio.tubeBottomYDp
                    )
                }

                for (variant in 0..2) {
                    // 1. Continuity check: zero teleportation across 100 time steps
                    var prev = computeRealisticCatPose(
                        action = PetAction.GO_HIDE_BURST,
                        progress = 0f,
                        idleTimeSec = 0f,
                        stageWidthDp = stageW,
                        stageHeightDp = stageH,
                        selectedRoom = room,
                        hideVariantIndex = variant
                    )
                    for (step in 1..100) {
                        val p = step / 100f
                        val cur = computeRealisticCatPose(
                            action = PetAction.GO_HIDE_BURST,
                            progress = p,
                            idleTimeSec = 0f,
                            stageWidthDp = stageW,
                            stageHeightDp = stageH,
                            selectedRoom = room,
                            hideVariantIndex = variant
                        )
                        val dx = kotlin.math.abs(cur.offsetXDp - prev.offsetXDp)
                        val dy = kotlin.math.abs(cur.offsetYDp - prev.offsetYDp)
                        org.junit.Assert.assertTrue(
                            "Teleport detected in $room variant $variant at p=$p: dx=$dx, dy=$dy",
                            dx < 45f && dy < 45f
                        )
                        org.junit.Assert.assertFalse(
                            "Hide & Burst must feel playful, never aggressive claws (room=$room, p=$p)",
                            cur.showClaws
                        )
                        prev = cur
                    }

                    // 2. Curious look-around at start before moving
                    val lookLeft = computeRealisticCatPose(PetAction.GO_HIDE_BURST, 0.03f, 0f, stageW, stageH, selectedRoom = room, hideVariantIndex = variant)
                    org.junit.Assert.assertEquals(0f, lookLeft.offsetXDp, 0.01f)
                    org.junit.Assert.assertTrue(lookLeft.headTiltDeg < 0f)

                    // 3. Fully concealed physically behind/inside persistent room object
                    org.junit.Assert.assertTrue(isCatBehindRoomHidingObject(PetAction.GO_HIDE_BURST, 0.45f))
                    val hidden = computeRealisticCatPose(PetAction.GO_HIDE_BURST, 0.45f, 0f, stageW, stageH, selectedRoom = room, hideVariantIndex = variant)
                    org.junit.Assert.assertEquals(1f, hidden.tailTuck, 0.01f)
                    val hiddenCenterY = stageH * 0.5f + hidden.offsetYDp
                    org.junit.Assert.assertTrue(
                        "Concealed ear tips (${hiddenCenterY - 36f}) should fit within object top (${spot.objectTopDp}) in $room",
                        hiddenCenterY - 36f >= spot.objectTopDp - 4f
                    )

                    // 4. Mischievous peek rises above concealed crouch
                    val peek = computeRealisticCatPose(PetAction.GO_HIDE_BURST, 0.535f, 0f, stageW, stageH, selectedRoom = room, hideVariantIndex = variant)
                    org.junit.Assert.assertTrue(peek.headDipY < hidden.headDipY)
                    org.junit.Assert.assertTrue(peek.offsetYDp < hidden.offsetYDp)

                    // 5. Anticipation shakes persistent object & ears/tail/paws appear first
                    val shakeValues = (64..74).map { kotlin.math.abs(computeHidingObjectShakeDp(PetAction.GO_HIDE_BURST, it / 100f)) }
                    org.junit.Assert.assertTrue(shakeValues.max() > 1f)
                    val preBurst = computeRealisticCatPose(PetAction.GO_HIDE_BURST, 0.72f, 0f, stageW, stageH, selectedRoom = room, hideVariantIndex = variant)
                    org.junit.Assert.assertTrue(preBurst.frontLeftPawLift > 0.3f)
                    org.junit.Assert.assertTrue(preBurst.tailTuck < 0.7f)

                    // 6. Playful burst out into open room
                    org.junit.Assert.assertFalse(isCatBehindRoomHidingObject(PetAction.GO_HIDE_BURST, 0.80f))
                    val burst = computeRealisticCatPose(PetAction.GO_HIDE_BURST, 0.80f, 0f, stageW, stageH, selectedRoom = room, hideVariantIndex = variant)
                    org.junit.Assert.assertTrue(burst.offsetYDp < idle.offsetYDp)
                    org.junit.Assert.assertTrue(burst.mouthOpen > 0.3f)

                    // 7. Smooth settle back to idle
                    val end = computeRealisticCatPose(PetAction.GO_HIDE_BURST, 1.0f, 0f, stageW, stageH, selectedRoom = room, hideVariantIndex = variant)
                    org.junit.Assert.assertEquals(0f, end.offsetXDp, 0.01f)
                    org.junit.Assert.assertEquals(0f, computeHidingObjectShakeDp(PetAction.GO_HIDE_BURST, 1.0f), 0.001f)
                    org.junit.Assert.assertEquals(0f, computeHidingObjectDisturbance(PetAction.GO_HIDE_BURST, 1.0f), 0.001f)
                }
            }
        }
    }

    @Test
    fun lucyProfile_hasPureWhiteFurOffWhiteFaceGreenLeftEyeAndBlueRightEye() {
        val lucy = CatCustomizationCatalog.catProfiles.firstOrNull { it.id == "lucy" }
        org.junit.Assert.assertNotNull(lucy)
        lucy!!
        org.junit.Assert.assertEquals("Lucy", lucy.name)
        org.junit.Assert.assertEquals(androidx.compose.ui.graphics.Color.White, lucy.defaultPrimary)
        org.junit.Assert.assertEquals(androidx.compose.ui.graphics.Color.White, lucy.defaultSecondary)
        org.junit.Assert.assertEquals(androidx.compose.ui.graphics.Color.White, lucy.headColor)
        org.junit.Assert.assertEquals(
            androidx.compose.ui.graphics.Color.White,
            CatCustomizationCatalog.resolveHeadColorForCatType(lucy.defaultPrimary)
        )
        // Verify pure white coat remains visibly distinct from Nordic mist shell surfaces
        val cream = com.example.catgames.ui.theme.CatCream
        val surface = com.example.catgames.ui.theme.CatSurface
        fun rgbDist(a: androidx.compose.ui.graphics.Color, b: androidx.compose.ui.graphics.Color): Float {
            val dr = (a.red - b.red) * 255f
            val dg = (a.green - b.green) * 255f
            val db = (a.blue - b.blue) * 255f
            return kotlin.math.sqrt(dr * dr + dg * dg + db * db)
        }
        org.junit.Assert.assertTrue(
            "Lucy white face must stay visibly distinct from shell CatCream",
            rgbDist(lucy.headColor, cream) >= 18f
        )
        org.junit.Assert.assertTrue(
            "Lucy white face must stay visibly distinct from shell CatSurface",
            rgbDist(lucy.headColor, surface) >= 24f
        )
        org.junit.Assert.assertEquals(
            androidx.compose.ui.graphics.Color(0xFF2E9E48),
            lucy.eyeColor
        )
        org.junit.Assert.assertEquals(
            androidx.compose.ui.graphics.Color(0xFF1E88E5),
            lucy.rightEyeColor
        )
        org.junit.Assert.assertEquals(
            androidx.compose.ui.graphics.Color.White,
            CatCustomizationCatalog.resolvePatternColorForCatType(lucy.defaultPrimary)
        )
    }

    @Test
    fun catioPipe_fitsFullSizedCatWithoutShrinkingAcrossDeviceSizes() {
        val stages = listOf(
            360f to 340f, // Standard compact phone stage
            768f to 420f  // OPD2406 tablet stage
        )
        stages.forEach { (stageW, stageH) ->
            val layout = computeCatioLayoutDp(stageW, stageH)
            org.junit.Assert.assertTrue(
                "Pipe inner height ${layout.tubeInnerClearHeightDp}dp must accommodate full cat height cleanly",
                layout.tubeInnerClearHeightDp >= 145f
            )
            org.junit.Assert.assertTrue(
                layout.tubeOuterHeightDp > layout.tubeInnerClearHeightDp
            )
            org.junit.Assert.assertTrue(
                "Stage cat box size ($CAT_STAGE_BOX_SIZE_DP) must stay full 1:1 in pipe",
                CAT_STAGE_BOX_SIZE_DP >= 150f
            )
            listOf(0.05f, 0.25f, 0.50f, 0.75f, 0.95f).forEach { progress ->
                val pose = computeRealisticCatPose(
                    action = PetAction.CATIO_TUBE,
                    progress = progress,
                    idleTimeSec = 0f,
                    stageWidthDp = stageW,
                    stageHeightDp = stageH
                )
                org.junit.Assert.assertEquals(1f, pose.scaleX, 0.0001f)
                org.junit.Assert.assertEquals(1f, pose.scaleY, 0.0001f)
            }
        }
    }

    @Test
    fun secretCatalog_passesAllIntegrityBalanceChainAndAreaValidationRules() {
        val validationErrors = SecretCatalog.validateCatalog()
        org.junit.Assert.assertTrue(
            "SecretCatalog validation failed: ${validationErrors.joinToString("; ")}",
            validationErrors.isEmpty()
        )
        org.junit.Assert.assertEquals(144, SecretCatalog.allSecrets.size)
        org.junit.Assert.assertEquals(6, SecretRarity.entries.size)
        org.junit.Assert.assertEquals(11, SecretCategory.entries.size)
        org.junit.Assert.assertTrue(SecretRarity.MYTHICAL.isPrismatic)
        org.junit.Assert.assertEquals(1, SecretRarity.entries.count { it.isPrismatic })

        // Verify all explicitly requested flagship secret titles exist across every room
        val titles = SecretCatalog.allSecrets.map { it.title }.toSet()
        listOf(
            "Couch Potato", "Channel Hopper", "Cushion Pouncer", "Rug Roller", "Window Watcher",
            "Behind the Sofa", "Coffee Table Explorer", "Sneaky Sideboard", "Remote Inspector",
            "Lamp Guardian", "Armchair Ambush", "Blanket Burrow", "Dust Bunny Hunter",
            "Midnight Movie Cat", "Invisible Audience", "Forgotten Toy Discovery", "Master Lounger",
            "Sofa Circuit", "Living Room Speedrun", "Phantom Pawprints", "Secret Nap Champion",
            "King of the Living Room", "Hidden Compartment", "Ghost of the Sofa", "Rainy Lamp Cuddle",
            "Sakura Cushion Biscuits", "Moonlit Rooftop Gaze",
            "Under the Bed", "Pillow Tester", "Curtain Peek", "Blanket Nest", "Moonlight Cat",
            "Wardrobe Wanderer", "Nightstand Investigator", "Dream Chaser", "Cozy Corner",
            "Sleepy Stretch", "Early Bird", "Midnight Patrol", "Dream Walker", "Bedtime Acrobat",
            "Lost Sock Hunter", "Night Owl", "Master of Naps", "Secret Sleeper", "Star Gazer",
            "Guardian of Dreams", "Closet Conqueror", "Dream Realm Visitor", "Warm Bedtime Milk",
            "Starlit Greeble Watch",
            "Sunbathing Expert", "Leaf Chaser", "Plant Inspector", "Butterfly Watcher",
            "Warm Spot Finder", "Pot Peek", "Water Drop Hunter", "Fern Friend", "Garden Explorer",
            "Green Pawprints", "Bloom Watcher", "Pollinator Patrol", "Butterfly Whisperer",
            "Secret Sprout", "Rainy Day Cat", "Hidden Bloom", "Jungle Explorer",
            "Keeper of the Sunroom", "Rare Orchid Observer", "Spirit of the Garden",
            "Golden Butterfly Encounter", "Rainbow Bloom Discovery", "Moonbeam Conservatory",
            "Sunlit Conservatory Yawn", "Sunbeam Mote Paws",
            "Throne Tester", "Tunnel Traveller", "Castle Scout", "Royal Napper",
            "Secret Tunnel Route", "Palace Parade", "Tower Climber", "Hidden Alcove",
            "Royal Explorer", "Banner Watcher", "Castle Champion", "Royal Guard",
            "Ancient Pawprint", "Heir to the Throne", "Palace Legend", "Crown of Furrballs",
            "Royal Coronation", "True Ruler of the Palace", "Moonlit Chandelier", "Sakura Court Waltz",
            "Velvet Court Play Bow", "Raindrop Court Watch", "Chandelier Shadow Glance",
            "Birdwatcher's Paradise", "Visitor from the Stars",
            "Cedar Breeze Napper", "Stardust Lookout", "Lantern-Lit Tail Chase",
            "Rooftop Bunny Hops", "Twilight Butterfly Chase", "Moonlit Cedar Stroll",
            "Amber Sanctuary", "Raindrop Kitty Loaf", "Whisker Sunwash", "Twilight Side-Flop",
            "Lantern Head-Tilt", "Morning Yoga Stretch", "Starlit Guide Kitty"
        ).forEach { expectedTitle ->
            org.junit.Assert.assertTrue("Missing expected secret: $expectedTitle", expectedTitle in titles)
        }
    }

    @Test
    fun secretFilteringProgressAndPersistence_neverLeakLockedSecrets() {
        val discovered = setOf(SecretIds.LR_RUG_ROLLER, SecretIds.OC_VISITOR_FROM_STARS)
        val records = mapOf(
            SecretIds.LR_RUG_ROLLER to SecretDiscoveryRecord.create(SecretIds.LR_RUG_ROLLER, 1_700_000_000_000L),
            SecretIds.OC_VISITOR_FROM_STARS to SecretDiscoveryRecord.create(SecretIds.OC_VISITOR_FROM_STARS, 1_700_000_500_000L)
        )

        // Progress math
        val summary = SecretCatalog.progressSummary(discovered)
        org.junit.Assert.assertEquals(2, summary.foundCount)
        org.junit.Assert.assertEquals(144, summary.totalCount)
        org.junit.Assert.assertEquals(142, summary.remainingCount)
        org.junit.Assert.assertEquals(1, summary.discoveredByRarity[SecretRarity.COMMON])
        org.junit.Assert.assertEquals(1, summary.discoveredByRarity[SecretRarity.MYTHICAL])
        org.junit.Assert.assertEquals(0, summary.discoveredByRarity[SecretRarity.LEGENDARY])

        // All view shows 2 discovered + 142 uniform undiscovered placeholders
        val allView = SecretCatalog.filterForJournal(discovered, records, SecretStatusFilter.ALL, null, null)
        org.junit.Assert.assertEquals(2, allView.discoveredSecrets.size)
        org.junit.Assert.assertEquals(142, allView.undiscoveredPlaceholderCount)
        org.junit.Assert.assertFalse(allView.hiddenDueToSpoilerSafeFilter)

        // Filtering by Mythical MUST show ONLY discovered Mythical secrets and ZERO locked placeholders!
        val mythicalView = SecretCatalog.filterForJournal(
            discovered, records, SecretStatusFilter.ALL, SecretRarity.MYTHICAL, null
        )
        org.junit.Assert.assertEquals(1, mythicalView.discoveredSecrets.size)
        org.junit.Assert.assertEquals(SecretIds.OC_VISITOR_FROM_STARS, mythicalView.discoveredSecrets.first().id)
        org.junit.Assert.assertEquals(0, mythicalView.undiscoveredPlaceholderCount)
        org.junit.Assert.assertTrue(mythicalView.hiddenDueToSpoilerSafeFilter)

        // Filtering Undiscovered + Legendary MUST NOT leak how many locked Legendary secrets exist!
        val lockedLegend = SecretCatalog.filterForJournal(
            discovered, records, SecretStatusFilter.UNDISCOVERED, SecretRarity.LEGENDARY, null
        )
        org.junit.Assert.assertEquals(0, lockedLegend.discoveredSecrets.size)
        org.junit.Assert.assertEquals(0, lockedLegend.undiscoveredPlaceholderCount)
        org.junit.Assert.assertTrue(lockedLegend.hiddenDueToSpoilerSafeFilter)

        // Record & Tracker round-trip persistence
        val encodedRec = records.getValue(SecretIds.OC_VISITOR_FROM_STARS).encode()
        val decodedRec = SecretDiscoveryRecord.decode(encodedRec)
        org.junit.Assert.assertNotNull(decodedRec)
        org.junit.Assert.assertEquals(SecretIds.OC_VISITOR_FROM_STARS, decodedRec!!.secretId)
        org.junit.Assert.assertTrue(decodedRec.formattedDateTime.contains("•"))

        val tracker = SecretTrackerState(
            livingRoomSofaNapSec = 42,
            livingRoomHiddenSpots = setOf(0, 1),
            palaceClimbs = 2,
            fedFoods = setOf(PetAction.FEED_MILK.name)
        )
        val restored = SecretTrackerState.decodeFromPrefsMap(tracker.encodeToPrefsMap())
        org.junit.Assert.assertEquals(42, restored.livingRoomSofaNapSec)
        org.junit.Assert.assertEquals(setOf(0, 1), restored.livingRoomHiddenSpots)
        org.junit.Assert.assertEquals(2, restored.palaceClimbs)
        org.junit.Assert.assertEquals(setOf(PetAction.FEED_MILK.name), restored.fedFoods)
    }

    @Test
    fun chainSecrets_enforcePrerequisitesBeforeUnlocking() {
        val baseCtx = SecretContext(
            room = HouseRoom.SUNNY_BEDROOM,
            weather = WorldWeather.GENTLE_RAIN,
            isLampOn = true,
            isWindowNight = true,
            equippedAccessory = CatAccessory.NONE,
            isDailyFavoriteRoom = false,
            petStreak = 1,
            livingRoomTailPetCount = 0,
            affectionXp = 0,
            visitedRooms = setOf(HouseRoom.SUNNY_BEDROOM.name),
            collectedStickersCount = 0,
            favoriteToy = null
        )
        // Before Dream Chaser is discovered, sleeping on a rainy night must NOT unlock Dream Realm Visitor yet!
        val (st1, unlockedBefore) = SecretEngine.evaluate(
            SecretTrackerState(),
            SecretEvent.ActionTriggered(PetAction.SLEEP_NAP),
            baseCtx,
            emptySet()
        )
        org.junit.Assert.assertFalse(unlockedBefore.any { it.id == SecretIds.BR_DREAM_REALM_VISITOR })

        // Once Dream Chaser IS discovered, sleeping on a rainy night unlocks Mythical Dream Realm Visitor!
        val (_, unlockedAfter) = SecretEngine.evaluate(
            st1,
            SecretEvent.ActionTriggered(PetAction.SLEEP_NAP),
            baseCtx,
            setOf(SecretIds.BR_DREAM_CHASER)
        )
        org.junit.Assert.assertTrue(unlockedAfter.any { it.id == SecretIds.BR_DREAM_REALM_VISITOR })
    }

    @Test
    fun all117Secrets_areLegitimatelyUnlockableThroughGameplayEvents() {
        var tracker = SecretTrackerState()
        val discovered = mutableSetOf<String>()
        var time = 1_700_000_000_000L

        fun run(
            event: SecretEvent,
            room: HouseRoom = HouseRoom.LIVING_ROOM,
            weather: WorldWeather = WorldWeather.SUNNY_BREEZE,
            lampOn: Boolean = true,
            night: Boolean = false,
            acc: CatAccessory = CatAccessory.NONE,
            favRoom: Boolean = false,
            streak: Int = 1,
            tailPets: Int = 0,
            xp: Int = 0,
            visited: Set<String> = setOf(room.name),
            stickers: Int = 0,
            favToy: PetAction? = null
        ) {
            time += 1000L
            val ctx = SecretContext(
                room = room,
                weather = weather,
                isLampOn = lampOn,
                isWindowNight = night,
                equippedAccessory = acc,
                isDailyFavoriteRoom = favRoom,
                petStreak = streak,
                livingRoomTailPetCount = tailPets,
                affectionXp = xp,
                visitedRooms = visited,
                collectedStickersCount = stickers,
                favoriteToy = favToy,
                nowMillis = time
            )
            val (nextSt, newlyUnlocked) = SecretEngine.evaluate(tracker, event, ctx, discovered)
            tracker = nextSt
            newlyUnlocked.forEach { discovered.add(it.id) }
        }

        // ===== 1. LIVING ROOM (25) =====
        repeat(60) { run(SecretEvent.RoomTickSecond(isNapping = true, isWatchingWindow = true), HouseRoom.LIVING_ROOM) }
        repeat(5) { run(SecretEvent.CatTvVisited, HouseRoom.LIVING_ROOM) }
        repeat(3) { run(SecretEvent.ActionTriggered(PetAction.WAIT_AND_POUNCE), HouseRoom.LIVING_ROOM) }
        run(SecretEvent.ActionTriggered(PetAction.ROLL), HouseRoom.LIVING_ROOM)
        run(SecretEvent.HidingSpotEntered(0, false), HouseRoom.LIVING_ROOM)
        run(SecretEvent.ActionTriggered(PetAction.KNOCK_WATER_CUP), HouseRoom.LIVING_ROOM)
        run(SecretEvent.HidingSpotEntered(1, false), HouseRoom.LIVING_ROOM)
        repeat(3) { run(SecretEvent.DecorTapped, HouseRoom.LIVING_ROOM) }
        repeat(5) { run(SecretEvent.LampToggled(it % 2 == 0), HouseRoom.LIVING_ROOM) }
        run(SecretEvent.ActionTriggered(PetAction.WAIT_AND_POUNCE), HouseRoom.LIVING_ROOM) // Armchair Ambush after hiding
        run(SecretEvent.ActionTriggered(PetAction.CARDBOARD_BOX), HouseRoom.LIVING_ROOM)
        run(SecretEvent.ActionTriggered(PetAction.CHASE_SHADOW), HouseRoom.LIVING_ROOM)
        run(SecretEvent.LampToggled(false), HouseRoom.LIVING_ROOM, night = true, lampOn = false)
        run(SecretEvent.ActionTriggered(PetAction.MOONWALK), HouseRoom.LIVING_ROOM, weather = WorldWeather.GOLDEN_HOUR, lampOn = true)
        run(SecretEvent.ActionTriggered(PetAction.CATCH_BALL), HouseRoom.LIVING_ROOM)
        run(SecretEvent.ActionTriggered(PetAction.FEATHER_WAND), HouseRoom.LIVING_ROOM)
        run(SecretEvent.ActionTriggered(PetAction.PURR), HouseRoom.LIVING_ROOM)
        run(SecretEvent.ActionTriggered(PetAction.KNEADING), HouseRoom.LIVING_ROOM)
        run(SecretEvent.ActionTriggered(PetAction.BELLY_RUB), HouseRoom.LIVING_ROOM)
        run(SecretEvent.ActionTriggered(PetAction.CLIMB_WALL), HouseRoom.LIVING_ROOM)
        run(SecretEvent.ActionTriggered(PetAction.ULTRA_ZOOMIES), HouseRoom.LIVING_ROOM)
        run(SecretEvent.ActionTriggered(PetAction.SCRATCH_WALL), HouseRoom.LIVING_ROOM)
        run(SecretEvent.ActionTriggered(PetAction.SLEEP_NAP), HouseRoom.LIVING_ROOM, weather = WorldWeather.GOLDEN_HOUR)
        run(SecretEvent.ActionTriggered(PetAction.ROYAL_STRETCH), HouseRoom.LIVING_ROOM, acc = CatAccessory.KING_CROWN)
        run(SecretEvent.DecorTapped, HouseRoom.LIVING_ROOM, night = true, lampOn = false)
        run(SecretEvent.HidingSpotEntered(0, false), HouseRoom.LIVING_ROOM, night = true) // Ghost of the Sofa!
        run(SecretEvent.Petted(isTailPet = false, isSleeping = false), HouseRoom.LIVING_ROOM, weather = WorldWeather.GENTLE_RAIN, lampOn = true, streak = 3) // Rainy Lamp Cuddle!
        run(SecretEvent.ActionTriggered(PetAction.KNEADING), HouseRoom.LIVING_ROOM, weather = WorldWeather.SUNNY_BREEZE, acc = CatAccessory.SAKURA_RIBBON) // Sakura Cushion Biscuits!
        run(SecretEvent.ActionTriggered(PetAction.WINDOW_GAZE), HouseRoom.LIVING_ROOM, weather = WorldWeather.FULL_MOON, lampOn = false) // Moonlit Rooftop Gaze!

        // ===== 2. BEDROOM (22) =====
        run(SecretEvent.HidingSpotEntered(0, false), HouseRoom.SUNNY_BEDROOM)
        run(SecretEvent.ActionTriggered(PetAction.KNEADING), HouseRoom.SUNNY_BEDROOM)
        run(SecretEvent.DecorTapped, HouseRoom.SUNNY_BEDROOM)
        run(SecretEvent.ActionTriggered(PetAction.SLEEP_NAP), HouseRoom.SUNNY_BEDROOM)
        run(SecretEvent.Petted(isTailPet = false, isSleeping = true), HouseRoom.SUNNY_BEDROOM, night = true)
        run(SecretEvent.HidingSpotEntered(1, false), HouseRoom.SUNNY_BEDROOM)
        repeat(4) { run(SecretEvent.LampToggled(it % 2 == 0), HouseRoom.SUNNY_BEDROOM) }
        run(SecretEvent.ActionTriggered(PetAction.PURR), HouseRoom.SUNNY_BEDROOM)
        run(SecretEvent.ActionTriggered(PetAction.RUB_WHISKERS), HouseRoom.SUNNY_BEDROOM)
        run(SecretEvent.ActionTriggered(PetAction.SLEEP_NAP), HouseRoom.SUNNY_BEDROOM)
        run(SecretEvent.ActionTriggered(PetAction.ROYAL_STRETCH), HouseRoom.SUNNY_BEDROOM)
        run(SecretEvent.WindowToggled(true), HouseRoom.SUNNY_BEDROOM, night = true)
        run(SecretEvent.ActionTriggered(PetAction.MEOW), HouseRoom.SUNNY_BEDROOM, weather = WorldWeather.SUNNY_BREEZE, night = false)
        run(SecretEvent.ActionTriggered(PetAction.CHASE_SHADOW), HouseRoom.SUNNY_BEDROOM, night = true)
        run(SecretEvent.ActionTriggered(PetAction.GALAXY_PURR), HouseRoom.SUNNY_BEDROOM, night = true, acc = CatAccessory.STARLIGHT_SCARF)
        run(SecretEvent.ActionTriggered(PetAction.CLIMB_WALL), HouseRoom.SUNNY_BEDROOM)
        run(SecretEvent.ActionTriggered(PetAction.JUMPING_AROUND), HouseRoom.SUNNY_BEDROOM)
        run(SecretEvent.HidingSpotEntered(0, false), HouseRoom.SUNNY_BEDROOM)
        run(SecretEvent.ActionTriggered(PetAction.CATCH_BALL), HouseRoom.SUNNY_BEDROOM)
        run(SecretEvent.Petted(isTailPet = false, isSleeping = false), HouseRoom.SUNNY_BEDROOM, weather = WorldWeather.FULL_MOON, lampOn = false, night = true, streak = 10)
        repeat(4) { run(SecretEvent.ActionTriggered(PetAction.SLEEP_NAP), HouseRoom.SUNNY_BEDROOM) }
        run(SecretEvent.HideAndSeekFound(1), HouseRoom.SUNNY_BEDROOM, acc = CatAccessory.SAKURA_RIBBON)
        run(SecretEvent.ActionTriggered(PetAction.SLEEP_NAP), HouseRoom.SUNNY_BEDROOM, weather = WorldWeather.GENTLE_RAIN, night = true)
        run(SecretEvent.ActionTriggered(PetAction.FEED_MILK), HouseRoom.SUNNY_BEDROOM, lampOn = true, night = true)
        run(SecretEvent.ActionTriggered(PetAction.STARE_AT_NOTHING), HouseRoom.SUNNY_BEDROOM, lampOn = false, night = true)

        // ===== 3. GARDEN SUNROOM (22) =====
        run(SecretEvent.ActionTriggered(PetAction.ROLL), HouseRoom.GARDEN_SUNROOM, weather = WorldWeather.SUNNY_BREEZE)
        run(SecretEvent.ActionTriggered(PetAction.FEATHER_WAND), HouseRoom.GARDEN_SUNROOM)
        run(SecretEvent.DecorTapped, HouseRoom.GARDEN_SUNROOM)
        run(SecretEvent.Petted(false, false), HouseRoom.GARDEN_SUNROOM, weather = WorldWeather.SUNNY_BREEZE, streak = 1)
        run(SecretEvent.Petted(false, false), HouseRoom.GARDEN_SUNROOM, weather = WorldWeather.SUNNY_BREEZE, streak = 5)
        run(SecretEvent.ActionTriggered(PetAction.PURR), HouseRoom.GARDEN_SUNROOM)
        run(SecretEvent.HidingSpotEntered(0, false), HouseRoom.GARDEN_SUNROOM, acc = CatAccessory.SAKURA_RIBBON)
        run(SecretEvent.Petted(false, false), HouseRoom.GARDEN_SUNROOM, weather = WorldWeather.GENTLE_RAIN)
        run(SecretEvent.HidingSpotEntered(1, false), HouseRoom.GARDEN_SUNROOM)
        run(SecretEvent.ActionTriggered(PetAction.SCRATCH_WALL), HouseRoom.GARDEN_SUNROOM)
        run(SecretEvent.ActionTriggered(PetAction.JUMPING_AROUND), HouseRoom.GARDEN_SUNROOM)
        run(SecretEvent.ActionTriggered(PetAction.BRING_GIFT), HouseRoom.GARDEN_SUNROOM, weather = WorldWeather.SUNNY_BREEZE)
        run(SecretEvent.ActionTriggered(PetAction.WAIT_AND_POUNCE), HouseRoom.GARDEN_SUNROOM)
        run(SecretEvent.ActionTriggered(PetAction.CLIMB_WALL), HouseRoom.GARDEN_SUNROOM)
        run(SecretEvent.ActionTriggered(PetAction.WINDOW_GAZE), HouseRoom.GARDEN_SUNROOM, weather = WorldWeather.GENTLE_RAIN)
        run(SecretEvent.DecorTapped, HouseRoom.GARDEN_SUNROOM, weather = WorldWeather.GENTLE_RAIN)
        run(SecretEvent.ActionTriggered(PetAction.SLEEP_NAP), HouseRoom.GARDEN_SUNROOM, weather = WorldWeather.GENTLE_RAIN)
        run(SecretEvent.ActionTriggered(PetAction.FEED_FISH), HouseRoom.GARDEN_SUNROOM, weather = WorldWeather.GOLDEN_HOUR)
        run(SecretEvent.LampToggled(true), HouseRoom.GARDEN_SUNROOM, weather = WorldWeather.GOLDEN_HOUR)
        run(SecretEvent.DecorTapped, HouseRoom.GARDEN_SUNROOM, weather = WorldWeather.FULL_MOON, lampOn = true)
        run(SecretEvent.ActionTriggered(PetAction.BRING_GIFT), HouseRoom.GARDEN_SUNROOM, weather = WorldWeather.GOLDEN_HOUR)
        run(SecretEvent.RareEventCaught(RareWorldEvent.GOLDEN_BUTTERFLY), HouseRoom.GARDEN_SUNROOM)
        run(SecretEvent.ActionTriggered(PetAction.RAINBOW_ZOOMIES), HouseRoom.GARDEN_SUNROOM, weather = WorldWeather.SUNNY_BREEZE)
        run(SecretEvent.Petted(false, false), HouseRoom.GARDEN_SUNROOM, weather = WorldWeather.FULL_MOON, lampOn = false, streak = 3)
        run(SecretEvent.ActionTriggered(PetAction.BIG_YAWN), HouseRoom.GARDEN_SUNROOM, weather = WorldWeather.GOLDEN_HOUR)
        run(SecretEvent.ActionTriggered(PetAction.PAW_AIR), HouseRoom.GARDEN_SUNROOM, weather = WorldWeather.SUNNY_BREEZE, night = false)

        // ===== 4. CAT PALACE (18) =====
        run(SecretEvent.DecorTapped, HouseRoom.ROYAL_CASTLE) // Throne Tester
        run(SecretEvent.DecorTapped, HouseRoom.ROYAL_CASTLE) // Crown of Furrballs!
        run(SecretEvent.ActionTriggered(PetAction.CARDBOARD_BOX), HouseRoom.ROYAL_CASTLE)
        repeat(3) { run(SecretEvent.ActionTriggered(PetAction.CLIMB_WALL), HouseRoom.ROYAL_CASTLE) }
        run(SecretEvent.ActionTriggered(PetAction.SLEEP_NAP), HouseRoom.ROYAL_CASTLE)
        run(SecretEvent.HidingSpotEntered(0, false), HouseRoom.ROYAL_CASTLE)
        run(SecretEvent.HidingSpotEntered(1, false), HouseRoom.ROYAL_CASTLE)
        run(SecretEvent.HidingSpotEntered(2, false), HouseRoom.ROYAL_CASTLE)
        run(SecretEvent.ActionTriggered(PetAction.ROYAL_STRETCH), HouseRoom.ROYAL_CASTLE, stickers = 5)
        run(SecretEvent.ActionTriggered(PetAction.MEOW), HouseRoom.ROYAL_CASTLE)
        repeat(4) { run(SecretEvent.LampToggled(it % 2 == 0), HouseRoom.ROYAL_CASTLE) }
        run(SecretEvent.ActionTriggered(PetAction.WAIT_AND_POUNCE), HouseRoom.ROYAL_CASTLE, acc = CatAccessory.KING_CROWN)
        run(SecretEvent.ActionTriggered(PetAction.SCRATCH_WALL), HouseRoom.ROYAL_CASTLE)
        run(SecretEvent.ActionTriggered(PetAction.KNOCK_WATER_CUP), HouseRoom.ROYAL_CASTLE)
        run(SecretEvent.Petted(false, false), HouseRoom.ROYAL_CASTLE, streak = 5)
        run(SecretEvent.Petted(false, false), HouseRoom.ROYAL_CASTLE, weather = WorldWeather.FULL_MOON, lampOn = true, streak = 3)
        run(SecretEvent.ActionTriggered(PetAction.FEED_MILK), HouseRoom.ROYAL_CASTLE, acc = CatAccessory.KING_CROWN)
        run(SecretEvent.HideAndSeekFound(0), HouseRoom.ROYAL_CASTLE, acc = CatAccessory.KING_CROWN, weather = WorldWeather.FULL_MOON)
        run(SecretEvent.ActionTriggered(PetAction.ROYAL_STRETCH), HouseRoom.ROYAL_CASTLE, weather = WorldWeather.GOLDEN_HOUR, lampOn = true, acc = CatAccessory.SAKURA_RIBBON)
        run(SecretEvent.ActionTriggered(PetAction.PLAY_BOW), HouseRoom.ROYAL_CASTLE, lampOn = true)
        run(SecretEvent.ActionTriggered(PetAction.SIT_AND_WATCH), HouseRoom.ROYAL_CASTLE, weather = WorldWeather.GENTLE_RAIN, lampOn = true)
        run(SecretEvent.ActionTriggered(PetAction.LOOK_BEHIND), HouseRoom.ROYAL_CASTLE, lampOn = true, night = true)

        // ===== 5. OUTDOOR CATIO (19) =====
        run(SecretEvent.ActionTriggered(PetAction.CATIO_TUBE), HouseRoom.OUTDOOR_CATIO)
        run(SecretEvent.ActionTriggered(PetAction.SCRATCH_WALL), HouseRoom.OUTDOOR_CATIO)
        run(SecretEvent.ActionTriggered(PetAction.RUB_WHISKERS), HouseRoom.OUTDOOR_CATIO)
        run(SecretEvent.HidingSpotEntered(0, false), HouseRoom.OUTDOOR_CATIO)
        run(SecretEvent.HidingSpotEntered(1, false), HouseRoom.OUTDOOR_CATIO)
        run(SecretEvent.LampToggled(false), HouseRoom.OUTDOOR_CATIO, night = true)
        run(SecretEvent.ActionTriggered(PetAction.JUMPING_AROUND), HouseRoom.OUTDOOR_CATIO)
        run(SecretEvent.ActionTriggered(PetAction.WATCH_RAIN), HouseRoom.OUTDOOR_CATIO, weather = WorldWeather.GENTLE_RAIN)
        run(SecretEvent.ActionTriggered(PetAction.ULTRA_ZOOMIES), HouseRoom.OUTDOOR_CATIO)
        run(SecretEvent.Petted(false, false), HouseRoom.OUTDOOR_CATIO, weather = WorldWeather.GOLDEN_HOUR, streak = 5)
        run(SecretEvent.ActionTriggered(PetAction.WAIT_AND_POUNCE), HouseRoom.OUTDOOR_CATIO, weather = WorldWeather.GOLDEN_HOUR)
        run(SecretEvent.ActionTriggered(PetAction.MEOW), HouseRoom.OUTDOOR_CATIO, weather = WorldWeather.GOLDEN_HOUR)
        run(SecretEvent.ActionTriggered(PetAction.RAINBOW_ZOOMIES), HouseRoom.OUTDOOR_CATIO, weather = WorldWeather.FULL_MOON)
        run(SecretEvent.ActionTriggered(PetAction.CATIO_TUBE), HouseRoom.OUTDOOR_CATIO, acc = CatAccessory.PIRATE_HAT, weather = WorldWeather.GENTLE_RAIN)
        run(SecretEvent.HideAndSeekFound(0), HouseRoom.OUTDOOR_CATIO, night = true)
        run(SecretEvent.RareEventCaught(RareWorldEvent.STAR_VISITOR), HouseRoom.OUTDOOR_CATIO, night = true)
        run(SecretEvent.ActionTriggered(PetAction.SLEEP_NAP), HouseRoom.OUTDOOR_CATIO, weather = WorldWeather.SUNNY_BREEZE)
        run(SecretEvent.Petted(false, false), HouseRoom.OUTDOOR_CATIO, night = true, acc = CatAccessory.STARLIGHT_SCARF, streak = 3)
        run(SecretEvent.ActionTriggered(PetAction.TAIL_CHASE), HouseRoom.OUTDOOR_CATIO, lampOn = true, night = true)
        run(SecretEvent.ActionTriggered(PetAction.EXCITED_HOP), HouseRoom.OUTDOOR_CATIO, weather = WorldWeather.SUNNY_BREEZE, night = false)
        run(SecretEvent.ActionTriggered(PetAction.CHASE_BUTTERFLY), HouseRoom.OUTDOOR_CATIO, weather = WorldWeather.GOLDEN_HOUR, night = false)
        run(SecretEvent.ActionTriggered(PetAction.WANDER_EXPLORE), HouseRoom.OUTDOOR_CATIO, lampOn = true, night = true)

        // ===== 6. GLOBAL / CROSS-ROOM (15) =====
        run(SecretEvent.ActionCompleted(PetAction.SHOWER_BREAK), HouseRoom.LIVING_ROOM)
        run(SecretEvent.ActionTriggered(PetAction.LAP_NAP), HouseRoom.LIVING_ROOM)
        run(SecretEvent.RoomsVisitedUpdated, HouseRoom.LIVING_ROOM, visited = HouseRoom.entries.map { it.name }.toSet())
        run(SecretEvent.NicknameSaved("Mochi"), HouseRoom.LIVING_ROOM)
        run(SecretEvent.ActionTriggered(PetAction.FEATHER_WAND), HouseRoom.LIVING_ROOM, favToy = PetAction.FEATHER_WAND)
        run(SecretEvent.Petted(isTailPet = true, isSleeping = false), HouseRoom.LIVING_ROOM, tailPets = 10)
        run(SecretEvent.RareEventCaught(RareWorldEvent.GHOST_MOUSE), HouseRoom.LIVING_ROOM, night = true)
        run(SecretEvent.Petted(false, false), HouseRoom.LIVING_ROOM, weather = WorldWeather.FULL_MOON, lampOn = false, favRoom = true, streak = 15)
        run(SecretEvent.ActionTriggered(PetAction.FEED_MILK), HouseRoom.LIVING_ROOM, lampOn = false, night = true)
        run(SecretEvent.Petted(false, false), HouseRoom.LIVING_ROOM, weather = WorldWeather.GOLDEN_HOUR, favRoom = true, streak = 3)
        run(SecretEvent.ActionTriggered(PetAction.CAT_LOAF), HouseRoom.LIVING_ROOM, weather = WorldWeather.GENTLE_RAIN, favRoom = true)
        run(SecretEvent.ActionTriggered(PetAction.GROOM_PAW), HouseRoom.LIVING_ROOM, weather = WorldWeather.SUNNY_BREEZE, night = false, favRoom = true)
        run(SecretEvent.ActionTriggered(PetAction.SIDE_FLOP), HouseRoom.LIVING_ROOM, weather = WorldWeather.GOLDEN_HOUR, favRoom = true)
        run(SecretEvent.ActionTriggered(PetAction.CURIOUS_LOOK), HouseRoom.LIVING_ROOM, lampOn = true, night = true)
        run(SecretEvent.ActionTriggered(PetAction.SUDDEN_STRETCH), HouseRoom.LIVING_ROOM, weather = WorldWeather.SUNNY_BREEZE, night = false, favRoom = true)
        run(SecretEvent.ActionTriggered(PetAction.LEAD_PLAYER), HouseRoom.LIVING_ROOM, lampOn = true, night = true, favRoom = true)
        run(SecretEvent.ProgressMilestoneCheck, HouseRoom.LIVING_ROOM, xp = 2500) // Bond Lv 10+ & 25+ secrets!

        val missing = SecretCatalog.allSecrets.map { it.id }.toSet() - discovered
        org.junit.Assert.assertTrue(
            "Every secret must be legitimately unlockable! Unreachable secrets (${missing.size}): $missing",
            missing.isEmpty()
        )
        org.junit.Assert.assertEquals(SecretCatalog.allSecrets.size, discovered.size)
    }

    @Test
    fun newCuteBehavioursAndLivingIdleMicroAnimations_stayFullScaleBoundedAndExpressive() {
        val newBehaviours = listOf(
            PetAction.GROOM_PAW,
            PetAction.CURIOUS_LOOK,
            PetAction.WINDOW_GAZE,
            PetAction.INVESTIGATE_FURNITURE,
            PetAction.CHASE_BUTTERFLY,
            PetAction.LEAD_PLAYER
        )
        val stages = listOf(360f to 340f, 768f to 420f)
        stages.forEach { (w, h) ->
            HouseRoom.entries.forEach { room ->
                newBehaviours.forEach { action ->
                    listOf(0f, 0.25f, 0.5f, 0.75f, 1f).forEach { p ->
                        val pose = computeRealisticCatPose(
                            action = action,
                            progress = p,
                            idleTimeSec = 2f,
                            stageWidthDp = w,
                            stageHeightDp = h,
                            selectedRoom = room
                        )
                        org.junit.Assert.assertEquals(1f, pose.scaleX, 0.0001f)
                        org.junit.Assert.assertEquals(1f, pose.scaleY, 0.0001f)
                        org.junit.Assert.assertFalse(pose.offsetXDp.isNaN())
                        org.junit.Assert.assertFalse(pose.offsetYDp.isNaN())
                        org.junit.Assert.assertTrue(kotlin.math.abs(pose.offsetXDp) <= w * 0.5f)
                    }
                }
            }
        }

        // Verify adorable idle micro-behaviours: slow blink, curious asymmetric ear tilt, yawn, stretch, eye-tracking!
        val slowBlinkPose = computeRealisticCatPose(null, 0f, 2.4f, 360f, 340f)
        org.junit.Assert.assertTrue("Slow blink should droop eyelids smoothly", slowBlinkPose.slowBlinkAmount > 0.5f)

        val curiousPose = computeRealisticCatPose(null, 0f, 6.8f, 360f, 340f)
        org.junit.Assert.assertTrue(kotlin.math.abs(curiousPose.headTiltDeg) > 8f)
        org.junit.Assert.assertTrue(curiousPose.leftEarTiltDeg != curiousPose.rightEarTiltDeg)
        org.junit.Assert.assertTrue(curiousPose.tailTipCurl > 0.5f)

        val yawnPose = computeRealisticCatPose(null, 0f, 15.9f, 360f, 340f)
        org.junit.Assert.assertTrue("Idle cycle should include adorable kitty yawn", yawnPose.isYawning)
        org.junit.Assert.assertTrue(yawnPose.mouthOpen > 0.5f)

        val stretchPose = computeRealisticCatPose(null, 0f, 20.6f, 360f, 340f)
        org.junit.Assert.assertTrue(stretchPose.bodyStretch > 0.1f)

        val gazeRight = computeRealisticCatPose(null, 0f, 35.0f, 360f, 340f, gazeTargetX = 1f, gazeTargetY = -0.8f)
        val gazeLeft = computeRealisticCatPose(null, 0f, 35.0f, 360f, 340f, gazeTargetX = -1f, gazeTargetY = 0.8f)
        org.junit.Assert.assertTrue("Eye tracking should follow horizontal targets", gazeRight.pupilOffsetX > gazeLeft.pupilOffsetX + 4f)
        org.junit.Assert.assertTrue("Eye tracking should follow vertical targets", gazeRight.pupilOffsetY < gazeLeft.pupilOffsetY - 2f)
    }

    @Test
    fun autonomyEngine_preventsRepetitionGeneratesMultiStepChainsAndAdaptsToContext() {
        val rng = kotlin.random.Random(2026)
        val recent = mutableListOf<PetAction>()
        val seenActions = mutableSetOf<PetAction>()
        var multiStepCount = 0
        var backToBackRepeats = 0
        var previousFirst: PetAction? = null

        for (step in 0 until 60) {
            val room = HouseRoom.entries[step % HouseRoom.entries.size]
            val mood = CatMood.entries[(step / 2) % CatMood.entries.size]
            val weather = WorldWeather.entries[(step / 3) % WorldWeather.entries.size]
            val ctx = AutonomyContext(
                room = room,
                mood = mood,
                weather = weather,
                isWindowNight = weather == WorldWeather.FULL_MOON,
                isLampOn = step % 4 != 0,
                hourOfDay = (step * 3) % 24,
                recentActions = recent.takeLast(8)
            )
            when (val dec = CutieKatAutonomyEngine.decideAutonomousAction(ctx, rng)) {
                is AutonomyDecision.RunSequence -> {
                    org.junit.Assert.assertTrue(dec.sequence.steps.isNotEmpty())
                    if (dec.sequence.steps.size >= 2) multiStepCount++
                    dec.sequence.steps.forEach { s ->
                        org.junit.Assert.assertFalse("Autonomous engine must never trigger locked care rituals", s.action.isLockedActivity)
                        org.junit.Assert.assertTrue(s.whisper.isNotBlank())
                        if (room == HouseRoom.OUTDOOR_CATIO) {
                            org.junit.Assert.assertNotEquals(PetAction.CLIMB_WALL, s.action)
                        } else {
                            org.junit.Assert.assertNotEquals(PetAction.CATIO_TUBE, s.action)
                        }
                        seenActions.add(s.action)
                    }
                    val first = dec.sequence.steps.first().action
                    if (first == previousFirst) backToBackRepeats++
                    previousFirst = first
                    recent.addAll(dec.sequence.steps.map { it.action })
                }
                is AutonomyDecision.StartHideAndSeek -> {
                    org.junit.Assert.assertTrue(dec.whisper.isNotBlank())
                }
                is AutonomyDecision.TriggerRareVisitor -> {
                    org.junit.Assert.assertTrue(dec.reactionSequence.steps.isNotEmpty())
                }
            }
        }

        org.junit.Assert.assertTrue(
            "Autonomy engine must show rich variety across 60 steps (saw ${seenActions.size})",
            seenActions.size >= 14
        )
        org.junit.Assert.assertTrue(
            "Autonomy engine must regularly produce multi-step behaviour chains (saw $multiStepCount)",
            multiStepCount >= 10
        )
        org.junit.Assert.assertTrue(
            "Anti-repetition must keep back-to-back repeats rare (saw $backToBackRepeats)",
            backToBackRepeats <= 5
        )

        // Verify context-sensitive unpredictable tap reactions produce wide variety across 25 taps
        val tapRng = kotlin.random.Random(77)
        val tapRecent = mutableListOf<PetAction>()
        val tapOutcomes = mutableSetOf<PetAction>()
        for (t in 1..25) {
            val tapCtx = AutonomyContext(
                room = HouseRoom.GARDEN_SUNROOM,
                mood = CatMood.CURIOUS,
                weather = WorldWeather.SUNNY_BREEZE,
                isWindowNight = false,
                isLampOn = true,
                petStreak = t,
                recentActions = tapRecent.takeLast(8)
            )
            val tapDec = CutieKatAutonomyEngine.decidePlayerTapReaction(
                ctx = tapCtx,
                isTailPet = false,
                isSleeping = false,
                livingRoomTailPetCount = 0,
                discoveredSecretIds = emptySet(),
                random = tapRng
            )
            org.junit.Assert.assertTrue(tapDec.affectionGain > 0)
            tapDec.sequence.steps.forEach {
                tapOutcomes.add(it.action)
                tapRecent.add(it.action)
            }
        }
        org.junit.Assert.assertTrue(
            "Tapping the cat must produce unpredictable variety (saw ${tapOutcomes.size} distinct reactions)",
            tapOutcomes.size >= 8
        )

        // Verify environmental reactivity (Chase Raindrops is exclusive to Outdoor Catio!)
        val sunroomRainReact = CutieKatAutonomyEngine.reactToEnvironmentChange(
            EnvironmentalCue.RAIN_STARTED,
            AutonomyContext(HouseRoom.GARDEN_SUNROOM, CatMood.CURIOUS, WorldWeather.GENTLE_RAIN, false, true),
            kotlin.random.Random(1)
        )
        org.junit.Assert.assertNotNull(sunroomRainReact)
        org.junit.Assert.assertEquals(PetAction.WINDOW_GAZE, sunroomRainReact!!.steps.first().action)

        val catioRainReact = CutieKatAutonomyEngine.reactToEnvironmentChange(
            EnvironmentalCue.RAIN_STARTED,
            AutonomyContext(HouseRoom.OUTDOOR_CATIO, CatMood.CURIOUS, WorldWeather.GENTLE_RAIN, false, true),
            kotlin.random.Random(1)
        )
        org.junit.Assert.assertNotNull(catioRainReact)
        org.junit.Assert.assertEquals(PetAction.WATCH_RAIN, catioRainReact!!.steps.first().action)
    }

    @Test
    fun chaseRaindrops_isStrictlyRestrictedToOutdoorCatioOnly() {
        val nonCatioRooms = HouseRoom.entries.filter { it != HouseRoom.OUTDOOR_CATIO }
        val rng = kotlin.random.Random(4242)

        nonCatioRooms.forEach { room ->
            val rainCtx = AutonomyContext(
                room = room,
                mood = CatMood.CURIOUS,
                weather = WorldWeather.GENTLE_RAIN,
                isWindowNight = false,
                isLampOn = true
            )
            org.junit.Assert.assertEquals(
                "WATCH_RAIN weight must be 0 in $room",
                0f,
                CutieKatAutonomyEngine.computeActionWeight(PetAction.WATCH_RAIN, rainCtx),
                0.0001f
            )
            org.junit.Assert.assertNotEquals(
                "normalizeForRoom must never keep WATCH_RAIN in $room",
                PetAction.WATCH_RAIN,
                CutieKatAutonomyEngine.normalizeForRoom(PetAction.WATCH_RAIN, room)
            )
            val envSeq = CutieKatAutonomyEngine.reactToEnvironmentChange(EnvironmentalCue.RAIN_STARTED, rainCtx, rng)
            org.junit.Assert.assertFalse(
                "RAIN_STARTED must never trigger WATCH_RAIN in $room",
                envSeq?.steps?.any { it.action == PetAction.WATCH_RAIN } == true
            )
            val petOutcome = CutieKatProgression.evaluatePetReaction(
                petStreak = 2,
                mood = CatMood.CURIOUS,
                room = room,
                isDailyFavoriteRoom = false,
                weather = WorldWeather.GENTLE_RAIN,
                isSleeping = false,
                isTailPet = false,
                livingRoomTailPetCount = 0,
                roll = 0.50f
            )
            org.junit.Assert.assertNotEquals(
                "Petting in rainy $room must never suggest WATCH_RAIN",
                PetAction.WATCH_RAIN,
                petOutcome.suggestedAction
            )
            repeat(20) {
                val dec = CutieKatAutonomyEngine.decideAutonomousAction(rainCtx, rng)
                if (dec is AutonomyDecision.RunSequence) {
                    org.junit.Assert.assertFalse(
                        "Autonomous engine must never schedule WATCH_RAIN in $room",
                        dec.sequence.steps.any { it.action == PetAction.WATCH_RAIN }
                    )
                }
            }
        }

        // Outdoor Catio MUST allow Chase Raindrops (WATCH_RAIN)!
        val catioCtx = AutonomyContext(
            room = HouseRoom.OUTDOOR_CATIO,
            mood = CatMood.CURIOUS,
            weather = WorldWeather.GENTLE_RAIN,
            isWindowNight = false,
            isLampOn = true
        )
        org.junit.Assert.assertTrue(CutieKatAutonomyEngine.computeActionWeight(PetAction.WATCH_RAIN, catioCtx) > 0f)
        org.junit.Assert.assertEquals(
            PetAction.WATCH_RAIN,
            CutieKatAutonomyEngine.normalizeForRoom(PetAction.WATCH_RAIN, HouseRoom.OUTDOOR_CATIO)
        )
        org.junit.Assert.assertEquals(
            PetAction.WATCH_RAIN,
            CutieKatAutonomyEngine.reactToEnvironmentChange(EnvironmentalCue.RAIN_STARTED, catioCtx, rng)!!.steps.first().action
        )
        // Verify all 5 core Care actions remain available for Cat TV Mode
        org.junit.Assert.assertEquals(
            setOf(
                PetAction.FEED_MILK,
                PetAction.FEED_FISH,
                PetAction.TOILET_BREAK,
                PetAction.SHOWER_BREAK,
                PetAction.SLEEP_NAP
            ),
            PetAction.careActions.toSet()
        )
    }

    @Test
    fun sunnyBedroom_usesIntendedNonPinkBedsheetCarpetAndPaletteColors() {
        val bedroom = HouseRoom.SUNNY_BEDROOM
        // Bedroom carpet (rugColor) must be serene cloud blue, never pink
        org.junit.Assert.assertEquals(androidx.compose.ui.graphics.Color(0xFFC5DFF4), bedroom.rugColor)
        org.junit.Assert.assertTrue("Bedroom carpet must not be pink", bedroom.rugColor.blue > bedroom.rugColor.red)

        // Default bedsheet must be neutral Warm Linen (never auto-forced blue or pink),
        // and any player-selected bed color must preserve its exact shade & derived border!
        org.junit.Assert.assertEquals(androidx.compose.ui.graphics.Color(0xFFE8DFD1), CatCustomizationCatalog.DEFAULT_BED_COLOR)
        org.junit.Assert.assertEquals(CatCustomizationCatalog.DEFAULT_BED_COLOR, BEDROOM_BEDSHEET_COLOR)
        org.junit.Assert.assertFalse(
            "Default bedsheet must not default to blue",
            BEDROOM_BEDSHEET_COLOR.blue > BEDROOM_BEDSHEET_COLOR.red
        )
        org.junit.Assert.assertTrue(CatCustomizationCatalog.bedColors.size >= 6)
        CatCustomizationCatalog.bedColors.forEach { swatch ->
            val border = CatCustomizationCatalog.deriveBedBorderColor(swatch.color)
            org.junit.Assert.assertTrue(border.red <= swatch.color.red && border.green <= swatch.color.green && border.blue <= swatch.color.blue)
        }

        // Bedroom wall, trim & sheer drapes must harmonize without unintended pink
        org.junit.Assert.assertTrue(bedroom.wallColor.blue >= bedroom.wallColor.red)
        org.junit.Assert.assertTrue(bedroom.trimColor.blue >= bedroom.trimColor.red)
        org.junit.Assert.assertEquals(androidx.compose.ui.graphics.Color(0xFFF4EFE4), BEDROOM_CURTAIN_COLOR)

        // Only the 5 core Care actions are flagged isCareAction (activity labels hidden for all other 48 actions)
        org.junit.Assert.assertEquals(5, PetAction.entries.count { it.isCareAction })
        org.junit.Assert.assertEquals(PetAction.entries.size - 5, PetAction.entries.count { !it.isCareAction })
    }

    @Test
    fun all10TailPoses_stayInsideCanvasBoundsWithZeroClippingAcrossAllPhases() {
        org.junit.Assert.assertEquals(10, CatTailPose.entries.size)
        val tipPositions = mutableSetOf<Pair<Int, Int>>()
        CatTailPose.entries.forEach { tailPose ->
            listOf(0f, 1.5f, 3.14f, 6.28f, 14f).forEach { phase ->
                listOf(0.5f, 1.4f, 2.4f).forEach { excitement ->
                    val pose = CatArticulationPose(
                        tailPose = tailPose,
                        tailPhase = phase,
                        tailExcitement = excitement,
                        tailTipCurl = 0.8f
                    )
                    val pts = computeTailCurvePoints(pose = pose, archY = -6f, stretchX = 12f)
                    listOf(pts.c1, pts.c2, pts.tip).forEach { pt ->
                        org.junit.Assert.assertFalse("Tail X must never be NaN for $tailPose", pt.x.isNaN())
                        org.junit.Assert.assertFalse("Tail Y must never be NaN for $tailPose", pt.y.isNaN())
                        org.junit.Assert.assertTrue(
                            "Tail X (${pt.x}) clipped outside 16..184 safe canvas margin for $tailPose!",
                            pt.x in 16f..184f
                        )
                        org.junit.Assert.assertTrue(
                            "Tail Y (${pt.y}) clipped outside 16..184 safe canvas margin for $tailPose!",
                            pt.y in 16f..184f
                        )
                    }
                    if (phase == 0f && excitement == 1.4f) {
                        tipPositions.add((pts.tip.x / 4f).toInt() to (pts.tip.y / 4f).toInt())
                    }
                }
            }
        }
        org.junit.Assert.assertTrue(
            "All 10 tail poses should produce visibly distinct silhouettes (saw ${tipPositions.size} distinct tip buckets)",
            tipPositions.size >= 7
        )
    }

    @Test
    fun all8MovementPatterns4SitStylesAnd16NewActions_stayFullScaleBoundedAndExpressive() {
        org.junit.Assert.assertEquals(8, CatMovementPattern.entries.size)
        org.junit.Assert.assertEquals(4, CatSitStyle.entries.size)

        val newActions = listOf(
            PetAction.WANDER_EXPLORE, PetAction.LOOK_BEHIND, PetAction.PAW_AIR,
            PetAction.STARE_AT_NOTHING, PetAction.SIT_AND_WATCH, PetAction.PLAY_BOW,
            PetAction.SUDDEN_STRETCH, PetAction.BIG_YAWN, PetAction.TAIL_CHASE,
            PetAction.SIDE_FLOP, PetAction.EXCITED_HOP, PetAction.CIRCLE_SPIN,
            PetAction.FUNNY_SLEEP_POSE, PetAction.LEGENDARY_FLOAT_PURR,
            PetAction.LEGENDARY_VICTORY_DANCE, PetAction.LEGENDARY_ZEN_BLOSSOM
        )
        val stages = listOf(360f to 340f, 768f to 420f)

        stages.forEach { (w, h) ->
            // All 16 new actions stay 1:1 scale, NaN-free, and stage-bounded
            newActions.forEach { action ->
                listOf(0f, 0.20f, 0.50f, 0.78f, 1f).forEach { p ->
                    val pose = computeRealisticCatPose(action, p, 2f, w, h)
                    org.junit.Assert.assertEquals(1f, pose.scaleX, 0.0001f)
                    org.junit.Assert.assertEquals(1f, pose.scaleY, 0.0001f)
                    org.junit.Assert.assertFalse(pose.offsetXDp.isNaN())
                    org.junit.Assert.assertFalse(pose.offsetYDp.isNaN())
                    org.junit.Assert.assertTrue(
                        "Action $action at p=$p exceeded stage width ($w): offsetX=${pose.offsetXDp}",
                        kotlin.math.abs(pose.offsetXDp) <= w * 0.5f
                    )
                }
            }

            // All 8 movement patterns in WANDER_EXPLORE produce distinct, bounded trajectories
            val midOffsets = mutableSetOf<Int>()
            CatMovementPattern.entries.forEach { pattern ->
                listOf(0f, 0.30f, 0.55f, 0.85f, 1f).forEach { p ->
                    val pose = computeRealisticCatPose(
                        action = PetAction.WANDER_EXPLORE,
                        progress = p,
                        idleTimeSec = 1f,
                        stageWidthDp = w,
                        stageHeightDp = h,
                        movementPattern = pattern
                    )
                    org.junit.Assert.assertEquals(1f, pose.scaleX, 0.0001f)
                    org.junit.Assert.assertTrue(kotlin.math.abs(pose.offsetXDp) <= w * 0.5f)
                    if (w == 360f && p == 0.30f) {
                        midOffsets.add((pose.offsetXDp / 5f).toInt())
                    }
                }
            }
            if (w == 360f) {
                org.junit.Assert.assertTrue(
                    "Movement patterns should produce varied trajectories (saw ${midOffsets.size} distinct positions)",
                    midOffsets.size >= 4
                )
            }
        }

        // Verify expressive specifics of signature rare poses & sitting styles
        val zenBlossom = computeRealisticCatPose(PetAction.LEGENDARY_ZEN_BLOSSOM, 0.50f, 0f, 360f, 340f)
        org.junit.Assert.assertTrue("Zen Blossom legendary pose should look cross-eyed at the petal on nose!", zenBlossom.crossEyed)

        val playBow = computeRealisticCatPose(PetAction.PLAY_BOW, 0.50f, 0f, 360f, 340f)
        org.junit.Assert.assertTrue("Play bow should dip chest/head forward eagerly", playBow.headDipY > 14f)

        val bigYawn = computeRealisticCatPose(PetAction.BIG_YAWN, 0.50f, 0f, 360f, 340f)
        org.junit.Assert.assertTrue("Big yawn should open mouth wide with isYawning=true", bigYawn.isYawning && bigYawn.mouthOpen > 0.7f)

        val loafSit = computeRealisticCatPose(null, 0f, 35f, 360f, 340f, preferredSitStyle = CatSitStyle.CAT_LOAF)
        val tallSit = computeRealisticCatPose(null, 0f, 35f, 360f, 340f, preferredSitStyle = CatSitStyle.TALL_WATCH)
        org.junit.Assert.assertEquals(CatSitStyle.CAT_LOAF, loafSit.sitStyle)
        org.junit.Assert.assertTrue("Loaf sit should rest lower than tall watch", loafSit.offsetYDp > tallSit.offsetYDp)
    }

    @Test
    fun lerpCatPose_blendsSmoothlyAndNormalizes360DegreeRotations() {
        val from = CatArticulationPose(
            offsetXDp = -40f,
            offsetYDp = 60f,
            bodyRotationDeg = 350f,
            headTiltDeg = -10f,
            tailPose = CatTailPose.RELAXED,
            sitStyle = CatSitStyle.STANDARD_SIT
        )
        val to = CatArticulationPose(
            offsetXDp = 40f,
            offsetYDp = 20f,
            bodyRotationDeg = 10f,
            headTiltDeg = 10f,
            tailPose = CatTailPose.STRAIGHT_UP,
            sitStyle = CatSitStyle.CAT_LOAF
        )

        org.junit.Assert.assertEquals(from, lerpCatPose(from, to, 0f))
        org.junit.Assert.assertEquals(to, lerpCatPose(from, to, 1f))

        val mid = lerpCatPose(from, to, 0.5f)
        org.junit.Assert.assertEquals(0f, mid.offsetXDp, 0.01f)
        org.junit.Assert.assertEquals(40f, mid.offsetYDp, 0.01f)
        org.junit.Assert.assertEquals(0f, mid.headTiltDeg, 0.01f)
        // Shortest path from 350° to 10° passes cleanly through 360°/0°, NOT 180°!
        val normalizedMidRot = ((mid.bodyRotationDeg % 360f) + 360f) % 360f
        org.junit.Assert.assertTrue(
            "Rotation midpoint from 350° to 10° should be near 0°/360°, got $normalizedMidRot",
            normalizedMidRot < 1f || normalizedMidRot > 359f
        )
        org.junit.Assert.assertEquals(CatTailPose.STRAIGHT_UP, mid.tailPose)
        org.junit.Assert.assertEquals(CatSitStyle.CAT_LOAF, mid.sitStyle)
    }

    @Test
    fun rareBehaviourTiers_roomVariationAndBodyLanguage_workDeterministically() {
        val ctx = AutonomyContext(
            room = HouseRoom.GARDEN_SUNROOM,
            mood = CatMood.HAPPY,
            weather = WorldWeather.SUNNY_BREEZE,
            isWindowNight = false,
            isLampOn = true
        )

        // Exact 4-tier rare probability gates: 0.1% Legendary, 1% Epic, 5% Uncommon, 10% Common
        val legendary = CutieKatAutonomyEngine.rollRareBehaviour(ctx, roll = 0.0005f, random = kotlin.random.Random(1))
        val epic = CutieKatAutonomyEngine.rollRareBehaviour(ctx, roll = 0.005f, random = kotlin.random.Random(2))
        val uncommon = CutieKatAutonomyEngine.rollRareBehaviour(ctx, roll = 0.03f, random = kotlin.random.Random(3))
        val common = CutieKatAutonomyEngine.rollRareBehaviour(ctx, roll = 0.10f, random = kotlin.random.Random(4))
        val none = CutieKatAutonomyEngine.rollRareBehaviour(ctx, roll = 0.50f, random = kotlin.random.Random(5))

        org.junit.Assert.assertNotNull(legendary)
        org.junit.Assert.assertEquals(RareBehaviourTier.LEGENDARY_RARE, legendary!!.rareTier)
        org.junit.Assert.assertNotNull(epic)
        org.junit.Assert.assertEquals(RareBehaviourTier.EPIC_RARE, epic!!.rareTier)
        org.junit.Assert.assertNotNull(uncommon)
        org.junit.Assert.assertEquals(RareBehaviourTier.UNCOMMON_RARE, uncommon!!.rareTier)
        org.junit.Assert.assertNotNull(common)
        org.junit.Assert.assertEquals(RareBehaviourTier.COMMON_RARE, common!!.rareTier)
        org.junit.Assert.assertNull(none)

        // All 3 Legendary animations are reachable across rolls
        val legendarySet = (1..40).map { seed ->
            CutieKatAutonomyEngine.rollRareBehaviour(ctx, roll = 0.0002f, random = kotlin.random.Random(seed))!!.action
        }.toSet()
        org.junit.Assert.assertEquals(
            setOf(
                PetAction.LEGENDARY_FLOAT_PURR,
                PetAction.LEGENDARY_VICTORY_DANCE,
                PetAction.LEGENDARY_ZEN_BLOSSOM
            ),
            legendarySet
        )

        // Movement patterns, tail poses, and sit styles vary across rooms & moods
        val tailSet = CatMood.entries.map { mood ->
            CutieKatAutonomyEngine.selectTailPoseForContext(
                mood = mood,
                action = null,
                random = kotlin.random.Random(mood.ordinal + 11)
            )
        }.toSet()
        org.junit.Assert.assertTrue("Tail poses should adapt across moods (saw ${tailSet.size})", tailSet.size >= 4)

        val moveSet = HouseRoom.entries.flatMap { room ->
            (0..5).map { s ->
                CutieKatAutonomyEngine.pickMovementPattern(ctx.copy(room = room), kotlin.random.Random(room.ordinal * 31 + s))
            }
        }.toSet()
        org.junit.Assert.assertTrue("Movement patterns should cover rich variety across rooms (saw ${moveSet.size})", moveSet.size >= 6)
    }

    @Test
    fun catActionLock_strictlyPreventsOverlappingPlayerAndAutonomousActions() {
        val lock = CatActionLock()
        org.junit.Assert.assertFalse(lock.isBusy)
        org.junit.Assert.assertNull(lock.active)

        // 1. Player starts a care action -> cat is strictly busy
        val napToken = lock.tryStart(PetAction.SLEEP_NAP.name, PetAction.SLEEP_NAP.busyLabel, isAutonomous = false)
        org.junit.Assert.assertNotNull(napToken)
        org.junit.Assert.assertTrue(lock.isBusy)
        org.junit.Assert.assertEquals("Napping", lock.active?.busyLabel)

        // 2. While busy, autonomous actions, other care actions, mini-games, and restarts MUST all be rejected
        org.junit.Assert.assertNull(lock.tryStart(PetAction.WANDER_EXPLORE.name, PetAction.WANDER_EXPLORE.busyLabel, isAutonomous = true))
        org.junit.Assert.assertNull(lock.tryStart(PetAction.FEED_FISH.name, PetAction.FEED_FISH.busyLabel, isAutonomous = false))
        org.junit.Assert.assertNull(lock.tryStart("HIDE_AND_SEEK", "Hiding", isAutonomous = true))
        org.junit.Assert.assertNull(lock.tryStart(PetAction.SLEEP_NAP.name, PetAction.SLEEP_NAP.busyLabel, isAutonomous = false))
        org.junit.Assert.assertEquals(PetAction.SLEEP_NAP.name, lock.active?.actionId)

        // 3. Stale/wrong token CANNOT unlock the active action
        org.junit.Assert.assertFalse(lock.complete(napToken!! + 99L))
        org.junit.Assert.assertTrue(lock.isBusy)

        // 4. Completing with the matching token cleanly releases the cat
        org.junit.Assert.assertTrue(lock.complete(napToken))
        org.junit.Assert.assertFalse(lock.isBusy)
        org.junit.Assert.assertNull(lock.active)

        // 5. Autonomous action acquires lock -> player-initiated action CANNOT interrupt it until complete
        val autoToken = lock.tryStart(PetAction.PLAY_BOW.name, PetAction.PLAY_BOW.busyLabel, isAutonomous = true)
        org.junit.Assert.assertNotNull(autoToken)
        org.junit.Assert.assertTrue(lock.isBusy)
        org.junit.Assert.assertTrue(lock.active?.isAutonomous == true)
        org.junit.Assert.assertNull(lock.tryStart(PetAction.SHOWER_BREAK.name, PetAction.SHOWER_BREAK.busyLabel, isAutonomous = false))
        org.junit.Assert.assertNull(lock.tryStart("TV_SLAP_SCREEN", "Slap Screen", isAutonomous = false))

        // 6. Completing autonomous action frees cat for the next action with a strictly new token
        org.junit.Assert.assertTrue(lock.complete(autoToken!!))
        val nextToken = lock.tryStart(PetAction.SHOWER_BREAK.name, PetAction.SHOWER_BREAK.busyLabel, isAutonomous = false)
        org.junit.Assert.assertNotNull(nextToken)
        org.junit.Assert.assertNotEquals(autoToken, nextToken)
        org.junit.Assert.assertTrue(lock.complete(nextToken!!))
        org.junit.Assert.assertFalse(lock.isBusy)

        // 7. Every PetAction provides a non-blank busy label
        PetAction.entries.forEach { action ->
            org.junit.Assert.assertTrue("busyLabel for $action must not be blank", action.busyLabel.isNotBlank())
        }
    }

    @Test
    fun expandedBondProgression_scalesSmoothlyTo100AndPreservesAllExistingPlayers() {
        assertEquals(100, CutieKatProgression.MAX_BOND_LEVEL)

        // Strictly increasing per-level XP without abrupt spikes across Lv 1..99
        for (lvl in 1 until CutieKatProgression.MAX_BOND_LEVEL - 1) {
            val cur = CutieKatProgression.xpNeededForLevel(lvl)
            val next = CutieKatProgression.xpNeededForLevel(lvl + 1)
            org.junit.Assert.assertTrue("Level ${lvl + 1} XP ($next) must exceed Level $lvl XP ($cur)", next > cur)
            val ratio = next.toFloat() / cur.toFloat()
            org.junit.Assert.assertTrue("Level $lvl -> ${lvl + 1} spike too steep (ratio=$ratio)", ratio <= 1.50f)
            if (lvl >= 10) {
                org.junit.Assert.assertTrue("Mid/late transition $lvl -> ${lvl + 1} must stay smooth (ratio=$ratio)", ratio <= 1.10f)
            }
        }

        // Exact backward compatibility against the legacy 20-level linear curve for every XP value
        fun legacy20LevelFromXp(xp: Int): Int {
            var remaining = xp.coerceAtLeast(0)
            var level = 1
            while (level < 20) {
                val needed = 30 + (level - 1) * 15
                if (remaining < needed) break
                remaining -= needed
                level++
            }
            return level
        }

        val boundaryXps = (0..120_000 step 15).toList() + listOf(29, 30, 3134, 3135, 3136, 107_934, 107_935, 999_999)
        boundaryXps.forEach { xp ->
            val oldLvl = legacy20LevelFromXp(xp)
            val newLvl = CutieKatProgression.bondLevelFromXp(xp)
            org.junit.Assert.assertTrue(
                "Existing player with $xp XP must never lose levels (old=$oldLvl, new=$newLvl)",
                newLvl >= oldLvl
            )
            if (xp < 3135) {
                assertEquals("Pre-Lv20 boundary must stay exact at xp=$xp", oldLvl, newLvl)
            }
        }

        assertEquals(0, CutieKatProgression.totalXpForLevel(1))
        assertEquals(3135, CutieKatProgression.totalXpForLevel(20))
        val maxTotalXp = CutieKatProgression.totalXpForLevel(100)
        assertEquals(107_935, maxTotalXp)
        assertEquals(100, CutieKatProgression.bondLevelFromXp(maxTotalXp))
        assertEquals(100, CutieKatProgression.bondLevelFromXp(maxTotalXp + 50_000))
        assertEquals(1f, CutieKatProgression.bondProgressInLevel(maxTotalXp), 0.0001f)
        assertEquals(0, CutieKatProgression.xpNeededForNextLevel(maxTotalXp))
        assertEquals(0, CutieKatProgression.xpIntoCurrentLevel(maxTotalXp))

        val seenTitleIndices = (1..100).map { lvl ->
            val idx = CutieKatProgression.bondTitleIndexForLevel(lvl)
            org.junit.Assert.assertTrue("Bond title must be non-blank for Lv $lvl", CutieKatProgression.bondTitleForLevel(lvl).isNotBlank())
            org.junit.Assert.assertTrue("Coin bonus must be positive at Lv $lvl", CutieKatProgression.levelUpCoinBonus(lvl) >= 5)
            idx
        }
        assertEquals((1..15).toList(), seenTitleIndices.distinct())
    }

    @Test
    fun sessionMood_isDeterministicAndRoundTripsSafelyAcrossRotationSaveableState() {
        for (day in listOf(1, 42, 180, 347, 365)) {
            for (seed in listOf(1, 77, 420, 998)) {
                val first = CutieKatProgression.sessionMood(day, seed)
                val second = CutieKatProgression.sessionMood(day, seed)
                assertEquals("Same day+seed must produce stable mood across recreations", first, second)
            }
        }
        CatMood.entries.forEach { mood ->
            val savedName = mood.name
            val restored = CatMood.entries.firstOrNull { it.name == savedName }
            assertEquals("Mood $mood must survive saveable name round-trip unchanged", mood, restored)
        }
    }
}

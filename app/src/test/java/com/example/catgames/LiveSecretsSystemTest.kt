package com.example.catgames

import com.example.catgames.i18n.AppLanguage
import com.example.catgames.i18n.LocalizationRepository
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class LiveSecretsSystemTest {

    @Before
    fun setUp() {
        SecretCatalog.clearLiveSecrets()
        LocalizationRepository.clearDynamicOverrides()
    }

    @After
    fun tearDown() {
        SecretCatalog.clearLiveSecrets()
        LocalizationRepository.clearDynamicOverrides()
    }

    @Test
    fun parseFeed_parsesUnicodeTranslationsConditionsAndChainPrerequisites() {
        val rawJson = """
            {
              "version": 1,
              "secrets": [
                {
                  "id": "live_tea_lantern",
                  "title": "Tea Lantern Glow",
                  "emoji": "🍵",
                  "description": "Purred beside a glowing paper lantern in the Living Room at dusk.",
                  "rarity": "RARE",
                  "categories": ["ROOM", "EVENT"],
                  "area": "LIVING_ROOM",
                  "rewardAffection": 24,
                  "rewardCoins": 16,
                  "bonusRewardLabel": "🍵 Lantern Tea Badge",
                  "prerequisiteSecretIds": ["lr_lamp_guardian"],
                  "publishedAt": "2026-12-12T16:00:00Z",
                  "condition": {
                    "eventType": "ACTION_TRIGGERED",
                    "actionsAnyOf": ["PURR", "KNEADING"],
                    "roomsAnyOf": ["LIVING_ROOM"],
                    "weathersAnyOf": ["GOLDEN_HOUR"],
                    "requireLampOn": true
                  },
                  "translations": {
                    "en": {
                      "title": "Tea Lantern Glow",
                      "desc": "Purred beside a glowing paper lantern in the Living Room at dusk.",
                      "bonus": "🍵 Lantern Tea Badge"
                    },
                    "ja": {
                      "title": "お茶と灯籠のぬくもり",
                      "desc": "夕暮れのリビングで灯る和紙ランプのそばでごろごろ喉を鳴らしました。",
                      "bonus": "🍵 提灯お茶バッジ"
                    },
                    "zh-CN": {
                      "title": "茶香纸灯暖",
                      "desc": "黄昏时分在客厅亮起的纸灯旁惬意地呼噜着。"
                    },
                    "ar": {
                      "title": "توهج فانوس الشاي",
                      "desc": "خرخرت بهدوء بجانب الفانوس الورقي المضيء عند الغسق."
                    }
                  }
                }
              ]
            }
        """.trimIndent()

        val entries = LiveSecretsFeedParser.parseFeed(rawJson)
        assertEquals(1, entries.size)
        val entry = entries.single()
        assertEquals("live_tea_lantern", entry.definition.id)
        assertEquals("Tea Lantern Glow", entry.definition.title)
        assertEquals(SecretRarity.RARE, entry.definition.rarity)
        assertEquals(setOf(SecretCategory.ROOM, SecretCategory.EVENT), entry.definition.categories)
        assertEquals(SecretArea.LIVING_ROOM, entry.definition.area)
        assertEquals(setOf("lr_lamp_guardian"), entry.definition.prerequisiteSecretIds)
        assertEquals("🍵 Lantern Tea Badge", entry.definition.bonusRewardLabel)
        assertEquals(LiveSecretEventType.ACTION_TRIGGERED, entry.condition.eventType)
        assertEquals(setOf(PetAction.PURR, PetAction.KNEADING), entry.condition.actionsAnyOf)
        assertEquals(setOf(HouseRoom.LIVING_ROOM), entry.condition.roomsAnyOf)
        assertEquals(setOf(WorldWeather.GOLDEN_HOUR), entry.condition.weathersAnyOf)
        assertEquals(true, entry.condition.requireLampOn)
        assertEquals("お茶と灯籠のぬくもり", entry.translations["ja"]?.title)
        assertEquals("🍵 提灯お茶バッジ", entry.translations["ja"]?.bonusRewardLabel)
        assertEquals("茶香纸灯暖", entry.translations["zh-CN"]?.title)
        assertEquals("توهج فانوس الشاي", entry.translations["ar"]?.title)
    }

    @Test
    fun catalogMerge_deduplicatesBuiltInsAndPreservesSpoilerSafeFiltering() {
        val baseCount = SecretCatalog.builtInSecrets.size
        assertEquals(baseCount, SecretCatalog.allSecrets.size)

        val feedJson = """
            {
              "version": 1,
              "secrets": [
                {
                  "id": "${SecretIds.GL_MIDNIGHT_SNACK}",
                  "title": "Duplicate Should Be Ignored",
                  "emoji": "❌",
                  "description": "Should not override built-in secret",
                  "rarity": "COMMON",
                  "categories": ["ROOM"],
                  "area": "GLOBAL",
                  "rewardAffection": 10,
                  "rewardCoins": 5,
                  "condition": { "eventType": "DECOR_TAPPED" }
                },
                {
                  "id": "live_moon_whiskers",
                  "title": "Moon Whiskers",
                  "emoji": "🌙",
                  "description": "Tapped the window under a full moon.",
                  "rarity": "EPIC",
                  "categories": ["EVENT"],
                  "area": "OUTDOOR_CATIO",
                  "rewardAffection": 34,
                  "rewardCoins": 22,
                  "condition": {
                    "eventType": "WINDOW_TOGGLED",
                    "roomsAnyOf": ["OUTDOOR_CATIO"],
                    "requireNightSky": true
                  }
                }
              ]
            }
        """.trimIndent()

        val entries = LiveSecretsFeedParser.parseFeed(feedJson)
        LiveSecretsSyncManager.applyEntriesToRuntime(entries)

        assertEquals(baseCount + 1, SecretCatalog.allSecrets.size)
        assertEquals("Midnight Snack", SecretCatalog.byId(SecretIds.GL_MIDNIGHT_SNACK)?.title)
        assertNotNull(SecretCatalog.byId("live_moon_whiskers"))

        // Spoiler-safe filtering must still hide locked live secret's rarity/category
        val summaryBefore = SecretCatalog.progressSummary(emptySet())
        assertEquals(baseCount + 1, summaryBefore.totalCount)
        assertEquals(baseCount + 1, summaryBefore.remainingCount)
        assertEquals(0, summaryBefore.discoveredByRarity[SecretRarity.EPIC])

        val lockedEpicView = SecretCatalog.filterForJournal(
            discoveredIds = emptySet(),
            records = emptyMap(),
            statusFilter = SecretStatusFilter.UNDISCOVERED,
            rarityFilter = SecretRarity.EPIC,
            categoryFilter = null
        )
        assertEquals(0, lockedEpicView.discoveredSecrets.size)
        assertEquals(0, lockedEpicView.undiscoveredPlaceholderCount)
        assertTrue(lockedEpicView.hiddenDueToSpoilerSafeFilter)
    }

    @Test
    fun secretEngine_unlocksLiveSecretOnlyWhenAllCriteriaMatch_andResolvesTranslationsWithFallback() {
        val feedJson = """
            {
              "version": 1,
              "secrets": [
                {
                  "id": "live_starry_window_song",
                  "title": "Starry Window Song",
                  "emoji": "🎶",
                  "description": "Sang a gentle meow by the dark Bedroom window under a starry night sky.",
                  "rarity": "RARE",
                  "categories": ["BEHAVIOUR", "EVENT"],
                  "area": "BEDROOM",
                  "rewardAffection": 24,
                  "rewardCoins": 16,
                  "prerequisiteSecretIds": ["${SecretIds.GL_LAP_NAPPER}"],
                  "condition": {
                    "eventType": "ACTION_TRIGGERED",
                    "actionsAnyOf": ["MEOW"],
                    "roomsAnyOf": ["SUNNY_BEDROOM"],
                    "requireLampOn": false,
                    "requireNightSky": true,
                    "minPetStreak": 3
                  },
                  "translations": {
                    "en": {
                      "title": "Starry Window Song",
                      "desc": "Sang a gentle meow by the dark Bedroom window under a starry night sky."
                    },
                    "fr": {
                      "title": "Chanson de la Fenêtre Étoilée",
                      "desc": "A miaulé doucement près de la fenêtre sombre de la chambre sous un ciel étoilé."
                    }
                  }
                }
              ]
            }
        """.trimIndent()

        val entries = LiveSecretsFeedParser.parseFeed(feedJson)
        LiveSecretsSyncManager.applyEntriesToRuntime(entries)

        val liveDef = SecretCatalog.byId("live_starry_window_song")!!
        val frStrings = LocalizationRepository.getStrings(AppLanguage.FRENCH)
        val esStrings = LocalizationRepository.getStrings(AppLanguage.SPANISH)
        assertEquals("Chanson de la Fenêtre Étoilée", frStrings.secretTitle(liveDef))
        // Spanish wasn't included in this mock payload; falls back cleanly to English / definition text
        assertEquals("Starry Window Song", esStrings.secretTitle(liveDef))

        val baseCtx = SecretContext(
            room = HouseRoom.SUNNY_BEDROOM,
            weather = WorldWeather.SUNNY_BREEZE,
            isLampOn = false,
            isWindowNight = true,
            equippedAccessory = CatAccessory.NONE,
            isDailyFavoriteRoom = false,
            petStreak = 3,
            livingRoomTailPetCount = 0,
            affectionXp = 0,
            visitedRooms = setOf(HouseRoom.SUNNY_BEDROOM.name),
            collectedStickersCount = 0,
            favoriteToy = null
        )

        // Missing prerequisite GL_LAP_NAPPER -> must NOT unlock
        val (_, unlockedNoPrereq) = SecretEngine.evaluate(
            SecretTrackerState(),
            SecretEvent.ActionTriggered(PetAction.MEOW),
            baseCtx,
            emptySet()
        )
        assertFalse(unlockedNoPrereq.any { it.id == "live_starry_window_song" })

        // Wrong condition (lamp is on) -> must NOT unlock
        val (_, unlockedLampOn) = SecretEngine.evaluate(
            SecretTrackerState(),
            SecretEvent.ActionTriggered(PetAction.MEOW),
            baseCtx.copy(isLampOn = true),
            setOf(SecretIds.GL_LAP_NAPPER)
        )
        assertFalse(unlockedLampOn.any { it.id == "live_starry_window_song" })

        // Streak too low -> must NOT unlock
        val (_, unlockedLowStreak) = SecretEngine.evaluate(
            SecretTrackerState(),
            SecretEvent.ActionTriggered(PetAction.MEOW),
            baseCtx.copy(petStreak = 2),
            setOf(SecretIds.GL_LAP_NAPPER)
        )
        assertFalse(unlockedLowStreak.any { it.id == "live_starry_window_song" })

        // All conditions + prerequisite satisfied -> unlocks!
        val (_, unlockedOk) = SecretEngine.evaluate(
            SecretTrackerState(),
            SecretEvent.ActionTriggered(PetAction.MEOW),
            baseCtx,
            setOf(SecretIds.GL_LAP_NAPPER)
        )
        assertTrue(unlockedOk.any { it.id == "live_starry_window_song" })
    }

    @Test
    fun parseFeed_skipsInvalidEntries_andRejectsMalformedRootJson() {
        val mixedJson = """
            {
              "version": 1,
              "secrets": [
                {
                  "id": "live_unknown_enum",
                  "title": "Bad Enum",
                  "emoji": "❓",
                  "description": "Uses invalid rarity",
                  "rarity": "CELESTIAL_TIER",
                  "categories": ["ROOM"],
                  "area": "GLOBAL",
                  "rewardAffection": 10,
                  "rewardCoins": 10,
                  "condition": { "eventType": "DECOR_TAPPED" }
                },
                {
                  "id": "live_valid_one",
                  "title": "Valid Secret",
                  "emoji": "✨",
                  "description": "Valid entry survives malformed sibling.",
                  "rarity": "COMMON",
                  "categories": ["ROOM"],
                  "area": "LIVING_ROOM",
                  "rewardAffection": 10,
                  "rewardCoins": 8,
                  "condition": { "eventType": "DECOR_TAPPED" }
                }
              ]
            }
        """.trimIndent()

        val entries = LiveSecretsFeedParser.parseFeed(mixedJson)
        assertEquals(1, entries.size)
        assertEquals("live_valid_one", entries.single().definition.id)

        // Malformed root JSON or HTML error page throws so cached secrets aren't wiped
        val invalidResult = runCatching {
            LiveSecretsFeedParser.parseFeed("<html><body>502 Bad Gateway</body></html>")
        }
        assertTrue(invalidResult.isFailure)
        assertNull(SecretCatalog.byId("live_unknown_enum"))
    }
}

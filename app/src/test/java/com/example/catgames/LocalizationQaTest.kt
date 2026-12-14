package com.example.catgames

import com.example.catgames.i18n.AppLanguage
import com.example.catgames.i18n.LocalizationRepository
import com.example.catgames.i18n.LocalizedStrings
import com.example.catgames.i18n.PluralCategory
import com.example.catgames.i18n.parseFlatJsonStringMap
import com.example.catgames.i18n.pluralCategoryFor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File

/**
 * Comprehensive Localisation QA & Integrity Test Suite covering all 18 languages:
 * - JSON syntax, UTF-8 without BOM, zero replacement chars
 * - 100% key parity & placeholder parity against English reference (`en.json`)
 * - Genuine translation coverage & compact UI label length checks
 * - English as strict default + automatic fallback to English for missing keys
 * - Arabic RTL layout & CLDR pluralisation rules
 * - Full resolution of all domain objects and all 117 secrets in every language
 */
class LocalizationQaTest {

    private val placeholderRegex = Regex("\\{([a-zA-Z0-9_]+)\\}")

    private fun resolveI18nDir(): File {
        val candidates = listOf(
            File("app/src/main/assets/i18n"),
            File("src/main/assets/i18n"),
            File("../app/src/main/assets/i18n")
        )
        return candidates.firstOrNull { it.isDirectory }
            ?: error("Could not locate i18n assets directory from working dir: ${File(".").absolutePath}")
    }

    @Before
    fun clearRepoCache() {
        LocalizationRepository.clearCache()
    }

    @Test
    fun all18LanguagesPresentAndDefaultIsEnglish() {
        assertEquals(18, AppLanguage.entries.size)
        assertEquals(AppLanguage.ENGLISH, AppLanguage.DEFAULT)
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromCode(null))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromCode(""))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromCode("unknown-XX"))
        assertEquals(AppLanguage.CHINESE_SIMPLIFIED, AppLanguage.fromCode("zh-CN"))
        assertEquals(AppLanguage.PORTUGUESE_BRAZIL, AppLanguage.fromCode("pt-BR"))

        val dir = resolveI18nDir()
        AppLanguage.entries.forEach { lang ->
            val file = File(dir, "${lang.code}.json")
            assertTrue("Missing translation asset for ${lang.code}: ${file.path}", file.isFile)
            val bytes = file.readBytes()
            // Verify UTF-8 without BOM (EF BB BF)
            val hasBom = bytes.size >= 3 &&
                bytes[0] == 0xEF.toByte() &&
                bytes[1] == 0xBB.toByte() &&
                bytes[2] == 0xBF.toByte()
            assertFalse("${lang.code}.json must not contain a UTF-8 BOM", hasBom)
        }
    }

    @Test
    fun all18LanguagesHaveExactKeyParityNoEmptyAndMatchingPlaceholders() {
        val dir = resolveI18nDir()
        val enMap = parseFlatJsonStringMap(File(dir, "en.json").readText(Charsets.UTF_8))
        assertTrue("en.json should contain all core + 117 secret keys (>= 580)", enMap.size >= 580)

        AppLanguage.entries.forEach { lang ->
            val raw = File(dir, "${lang.code}.json").readText(Charsets.UTF_8)
            assertFalse("${lang.code}.json contains U+FFFD replacement char", raw.contains('\uFFFD'))

            val map = parseFlatJsonStringMap(raw)
            val missing = enMap.keys - map.keys
            val extra = map.keys - enMap.keys
            assertTrue("${lang.code}.json missing keys: $missing", missing.isEmpty())
            assertTrue("${lang.code}.json extra keys: $extra", extra.isEmpty())

            var sameAsEnglishCount = 0
            enMap.forEach { (key, enValue) ->
                val value = map[key]
                assertNotNull("${lang.code}.json value null for $key", value)
                assertTrue("${lang.code}.json has blank value for $key", value!!.isNotBlank())

                val expectedPlaceholders = placeholderRegex.findAll(enValue).map { it.groupValues[1] }.toSet()
                val actualPlaceholders = placeholderRegex.findAll(value).map { it.groupValues[1] }.toSet()
                assertEquals(
                    "Placeholder mismatch in ${lang.code}.json for key '$key'",
                    expectedPlaceholders,
                    actualPlaceholders
                )

                if (lang != AppLanguage.ENGLISH && value == enValue) {
                    sameAsEnglishCount++
                }
            }

            if (lang != AppLanguage.ENGLISH) {
                // Allow a tiny fraction of universal symbols/brand names like "?" or "Furrballs"
                val untranslatedRatio = sameAsEnglishCount.toDouble() / enMap.size.toDouble()
                assertTrue(
                    "${lang.code}.json has too many untranslated strings: $sameAsEnglishCount / ${enMap.size}",
                    untranslatedRatio < 0.05
                )
            }
        }
    }

    @Test
    fun compactCareDockAndTopNavStayConciseAcrossAll18Languages() {
        val compactDockKeys = listOf(
            "action.feed_milk.title",
            "action.feed_fish.title",
            "action.toilet_break.title",
            "action.shower_break.title",
            "action.sleep_nap.title"
        )
        val topNavKeys = listOf(
            "pet.nav.home",
            "pet.nav.journal",
            "pet.nav.rooms",
            "pet.nav.catio",
            "pet.nav.cat_tv",
            "pet.nav.studio"
        )

        AppLanguage.entries.forEach { lang ->
            val strings = LocalizationRepository.getStrings(lang)
            compactDockKeys.forEach { key ->
                val text = strings[key]
                assertTrue(
                    "Care dock label '$key' in ${lang.code} too long (${text.length} chars): '$text'",
                    text.length <= 24
                )
            }
            topNavKeys.forEach { key ->
                val text = strings[key]
                assertTrue(
                    "Top nav label '$key' in ${lang.code} too long (${text.length} chars): '$text'",
                    text.length <= 24
                )
            }
        }
    }

    @Test
    fun automaticFallbackToEnglishWorksForMissingKeys() {
        val enMap = LocalizationRepository.getEntriesFor(AppLanguage.ENGLISH)
        val partialJapanese = enMap.entries.take(5).associate { it.key to "テスト_${it.key}" }
        val strings = LocalizedStrings(
            language = AppLanguage.JAPANESE,
            entries = partialJapanese,
            fallbackEntries = enMap
        )

        // Present key returns translated text
        assertTrue(strings[enMap.keys.first()].startsWith("テスト_"))
        // Missing key automatically falls back to English rather than returning blank/key ID
        assertEquals(enMap["onboarding.welcome_title"], strings["onboarding.welcome_title"])
        assertEquals(enMap["action.feed_milk.title"], strings.actionTitle(PetAction.FEED_MILK))
    }

    @Test
    fun rtlAndCldrPluralRulesWorkAcrossAll18Languages() {
        assertTrue(AppLanguage.ARABIC.isRtl)
        AppLanguage.entries.filter { it != AppLanguage.ARABIC }.forEach { lang ->
            assertFalse("${lang.code} should be LTR", lang.isRtl)
        }

        // Arabic 6-form plural categories
        assertEquals(PluralCategory.ZERO, pluralCategoryFor(AppLanguage.ARABIC, 0))
        assertEquals(PluralCategory.ONE, pluralCategoryFor(AppLanguage.ARABIC, 1))
        assertEquals(PluralCategory.TWO, pluralCategoryFor(AppLanguage.ARABIC, 2))
        assertEquals(PluralCategory.FEW, pluralCategoryFor(AppLanguage.ARABIC, 5))
        assertEquals(PluralCategory.MANY, pluralCategoryFor(AppLanguage.ARABIC, 11))
        assertEquals(PluralCategory.OTHER, pluralCategoryFor(AppLanguage.ARABIC, 100))

        // Russian / Polish East & West Slavic plural categories
        assertEquals(PluralCategory.ONE, pluralCategoryFor(AppLanguage.RUSSIAN, 1))
        assertEquals(PluralCategory.FEW, pluralCategoryFor(AppLanguage.RUSSIAN, 2))
        assertEquals(PluralCategory.MANY, pluralCategoryFor(AppLanguage.RUSSIAN, 5))
        assertEquals(PluralCategory.ONE, pluralCategoryFor(AppLanguage.RUSSIAN, 21))
        assertEquals(PluralCategory.ONE, pluralCategoryFor(AppLanguage.POLISH, 1))
        assertEquals(PluralCategory.FEW, pluralCategoryFor(AppLanguage.POLISH, 3))
        assertEquals(PluralCategory.MANY, pluralCategoryFor(AppLanguage.POLISH, 12))

        // French / Portuguese-BR 0..1 singular rule
        assertEquals(PluralCategory.ONE, pluralCategoryFor(AppLanguage.FRENCH, 0))
        assertEquals(PluralCategory.ONE, pluralCategoryFor(AppLanguage.FRENCH, 1))
        assertEquals(PluralCategory.OTHER, pluralCategoryFor(AppLanguage.FRENCH, 2))
        assertEquals(PluralCategory.ONE, pluralCategoryFor(AppLanguage.PORTUGUESE_BRAZIL, 0))

        val sampleCounts = listOf(0, 1, 2, 3, 5, 11, 21, 100)
        AppLanguage.entries.forEach { lang ->
            val strings = LocalizationRepository.getStrings(lang)
            sampleCounts.forEach { c ->
                val coins = strings.plural("plural.coins", c)
                val secrets = strings.plural("plural.secrets_found", c)
                assertTrue("Empty plural.coins($c) for ${lang.code}", coins.isNotBlank())
                assertTrue("Unresolved {count} in plural.coins($c) for ${lang.code}", !coins.contains("{count}"))
                assertTrue("Empty plural.secrets_found($c) for ${lang.code}", secrets.isNotBlank())
                assertTrue("Unresolved {count} in plural.secrets_found($c) for ${lang.code}", !secrets.contains("{count}"))
            }
        }
    }

    @Test
    fun allDomainEnumsAndAll117SecretsResolveInEveryLanguage() {
        val allSpotTitles = listOf(
            "Plush Sofa",
            "Shoji Cupboard",
            "Patchwork Quilt",
            "Hinoki Cabinet",
            "Monstera Plant",
            "Wicker Bench",
            "Royal Throne",
            "Left Velvet Drape",
            "Right Velvet Drape",
            "Cedar Cat Shelter",
            "Garden Shrub Planter"
        )

        AppLanguage.entries.forEach { lang ->
            val strings = LocalizationRepository.getStrings(lang)

            fun assertResolved(label: String, keyPrefix: String, value: String) {
                assertTrue("$label blank for ${lang.code}", value.isNotBlank())
                assertFalse(
                    "$label returned unresolved key '$value' for ${lang.code}",
                    value.startsWith(keyPrefix)
                )
            }

            HouseRoom.entries.forEach { room ->
                assertResolved("roomTitle($room)", "room.", strings.roomTitle(room))
                assertResolved("roomSubtitle($room)", "room.", strings.roomSubtitle(room))
                assertResolved("roomPurpose($room)", "room.", strings.roomPurpose(room))
                assertResolved("roomSalon($room)", "room.", strings.roomSalon(room))
            }

            allSpotTitles.forEach { spot ->
                assertResolved("spotTitle($spot)", "spot.", strings.spotTitle(spot))
            }

            CatCustomizationCatalog.catProfiles.forEach { profile ->
                assertResolved("catSubtitle(${profile.id})", "cat.", strings.catSubtitle(profile))
            }
            (CatCustomizationCatalog.propColors + CatCustomizationCatalog.bedColors).forEach { swatch ->
                assertResolved("swatchName(${swatch.id})", "swatch.", strings.swatchName(swatch))
            }

            CatMood.entries.forEach { mood ->
                assertResolved("moodTitle($mood)", "mood.", strings.moodTitle(mood))
                assertResolved("moodHint($mood)", "mood.", strings.moodHint(mood))
            }
            WorldWeather.entries.forEach { w ->
                assertResolved("weatherTitle($w)", "weather.", strings.weatherTitle(w))
                assertResolved("weatherHint($w)", "weather.", strings.weatherHint(w))
            }
            SeasonalTheme.entries.forEach { s ->
                assertResolved("seasonTitle($s)", "season.", strings.seasonTitle(s))
            }
            (1..CutieKatProgression.MAX_BOND_LEVEL).forEach { lvl ->
                assertResolved("bondTitle($lvl)", "bond.", strings.bondTitle(lvl))
            }
            RareWorldEvent.entries.forEach { ev ->
                assertResolved("rareTitle(${ev.id})", "rare.", strings.rareEventTitle(ev))
                assertResolved("rareBanner(${ev.id})", "rare.", strings.rareEventBanner(ev))
            }
            CatAccessory.entries.forEach { acc ->
                assertResolved("accTitle(${acc.id})", "acc.", strings.accessoryTitle(acc))
                assertResolved("accSub(${acc.id})", "acc.", strings.accessorySubtitle(acc))
            }
            CollectibleSticker.entries.forEach { stk ->
                assertResolved("sticker(${stk.id})", "sticker.", strings.stickerTitle(stk))
            }
            CatTvChannel.entries.forEach { ch ->
                assertResolved("tvChannel($ch)", "tv.", strings.tvChannelTitle(ch))
            }
            CatTvAntic.entries.forEach { antic ->
                assertResolved("tvAntic($antic)", "tv.", strings.tvAnticTitle(antic))
            }
            PetAction.entries.forEach { action ->
                assertResolved("actionTitle($action)", "action.", strings.actionTitle(action))
                if (action.isCareAction) {
                    assertResolved("actionBusy($action)", "action.", strings.actionBusyLabel(action))
                }
            }
            SecretRarity.entries.forEach { rarity ->
                assertResolved("rarityLabel($rarity)", "rarity.", strings.rarityLabel(rarity))
                assertResolved("rarityRevealHeader($rarity)", "reveal.", strings.rarityRevealHeader(rarity))
            }
            SecretCategory.entries.forEach { cat ->
                assertResolved("categoryLabel($cat)", "category.", strings.categoryLabel(cat))
                assertResolved("categoryShortLabel($cat)", "category.", strings.categoryShortLabel(cat))
            }
            SecretStatusFilter.entries.forEach { sf ->
                assertResolved("statusFilter($sf)", "filter.", strings.statusFilterLabel(sf))
            }

            assertEquals(136, SecretCatalog.allSecrets.size)
            SecretCatalog.allSecrets.forEach { secret ->
                assertResolved("secretTitle(${secret.id})", "secret.", strings.secretTitle(secret))
                assertResolved("secretDesc(${secret.id})", "secret.", strings.secretDescription(secret))
                if (secret.bonusRewardLabel != null) {
                    val bonus = strings.secretBonusReward(secret)
                    assertNotNull("secretBonusReward(${secret.id}) null for ${lang.code}", bonus)
                    assertResolved("secretBonus(${secret.id})", "secret.", bonus!!)
                }
            }

            // Formatted date time works cleanly without exceptions
            assertTrue(strings.formatDateTime(1_735_689_600_000L).isNotBlank())
        }
    }

    @Test
    fun appRenameToFurrballs_appliedAcrossAll18LanguagesWithNoLegacyBranding() {
        val dir = resolveI18nDir()
        val legacyBrandRegex = Regex("cutie\\s+kat", RegexOption.IGNORE_CASE)

        AppLanguage.entries.forEach { lang ->
            val strings = LocalizationRepository.getStrings(lang)
            assertEquals("app.name must be Furrballs in ${lang.code}", "Furrballs", strings["app.name"])

            val entries = parseFlatJsonStringMap(File(dir, "${lang.code}.json").readText(Charsets.UTF_8))
            entries.forEach { (key, value) ->
                assertFalse(
                    "Legacy brand 'Cutie Kat' remained in ${lang.code}.json key '$key': $value",
                    legacyBrandRegex.containsMatchIn(value)
                )
                assertFalse(
                    "Legacy Arabic transliteration remained in ${lang.code}.json key '$key': $value",
                    value.contains("كيوتي كات")
                )
            }
        }

        // Verify persisted secret ID is preserved while user-facing titles/descriptions use Furrballs
        assertEquals("cp_crown_of_cutie_kat", SecretIds.CP_CROWN_OF_CUTIE_KAT)
        SecretCatalog.allSecrets.forEach { secret ->
            assertFalse(
                "Legacy brand in secret title ${secret.id}: ${secret.title}",
                legacyBrandRegex.containsMatchIn(secret.title)
            )
            assertFalse(
                "Legacy brand in secret description ${secret.id}: ${secret.description}",
                legacyBrandRegex.containsMatchIn(secret.description)
            )
        }
        RareWorldEvent.entries.forEach { ev ->
            assertFalse(
                "Legacy brand in rare banner ${ev.id}: ${ev.bannerText}",
                legacyBrandRegex.containsMatchIn(ev.bannerText)
            )
        }
    }
}

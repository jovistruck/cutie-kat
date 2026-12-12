package com.example.catgames

import android.content.SharedPreferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

class SeasonalThemeSystemTest {

    private class InMemorySharedPreferences : SharedPreferences {
        private val data = linkedMapOf<String, Any?>()

        override fun getAll(): MutableMap<String, *> = data.toMutableMap()
        override fun getString(key: String?, defValue: String?): String? =
            (data[key] as? String) ?: defValue

        @Suppress("UNCHECKED_CAST")
        override fun getStringSet(key: String?, defValues: MutableSet<String>?): MutableSet<String>? =
            (data[key] as? Set<String>)?.toMutableSet() ?: defValues

        override fun getInt(key: String?, defValue: Int): Int = (data[key] as? Int) ?: defValue
        override fun getLong(key: String?, defValue: Long): Long = (data[key] as? Long) ?: defValue
        override fun getFloat(key: String?, defValue: Float): Float = (data[key] as? Float) ?: defValue
        override fun getBoolean(key: String?, defValue: Boolean): Boolean = (data[key] as? Boolean) ?: defValue
        override fun contains(key: String?): Boolean = data.containsKey(key)

        override fun edit(): SharedPreferences.Editor = object : SharedPreferences.Editor {
            private val pending = linkedMapOf<String, Any?>()
            private val removals = linkedSetOf<String>()
            private var clearAll = false

            override fun putString(key: String?, value: String?): SharedPreferences.Editor = apply {
                if (key != null) pending[key] = value
            }

            override fun putStringSet(key: String?, values: MutableSet<String>?): SharedPreferences.Editor = apply {
                if (key != null) pending[key] = values?.toSet()
            }

            override fun putInt(key: String?, value: Int): SharedPreferences.Editor = apply {
                if (key != null) pending[key] = value
            }

            override fun putLong(key: String?, value: Long): SharedPreferences.Editor = apply {
                if (key != null) pending[key] = value
            }

            override fun putFloat(key: String?, value: Float): SharedPreferences.Editor = apply {
                if (key != null) pending[key] = value
            }

            override fun putBoolean(key: String?, value: Boolean): SharedPreferences.Editor = apply {
                if (key != null) pending[key] = value
            }

            override fun remove(key: String?): SharedPreferences.Editor = apply {
                if (key != null) removals.add(key)
            }

            override fun clear(): SharedPreferences.Editor = apply {
                clearAll = true
            }

            override fun commit(): Boolean {
                apply()
                return true
            }

            override fun apply() {
                if (clearAll) data.clear()
                removals.forEach { data.remove(it) }
                pending.forEach { (k, v) -> data[k] = v }
            }
        }

        override fun registerOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) {}
        override fun unregisterOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) {}
    }

    private fun utcMillis(iso: String): Long {
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        sdf.isLenient = false
        return sdf.parse(iso)!!.time
    }

    private fun resolveRemoteConfigFile(): File {
        val candidates = listOf(
            File("remote/seasonal_theme_config.json"),
            File("../remote/seasonal_theme_config.json")
        )
        return candidates.firstOrNull { it.isFile }
            ?: error("Could not locate remote/seasonal_theme_config.json from ${File(".").absolutePath}")
    }

    @Before
    fun resetManager() {
        SeasonalThemeManager.resetForTesting(SeasonalTheme.SPRING)
    }

    @Test
    fun rotationOrderMatchesExact7SeasonsAndWrapsCleanly() {
        val expected = listOf(
            SeasonalTheme.SPRING,
            SeasonalTheme.SAKURA_FLOWER,
            SeasonalTheme.HOT_SUMMER,
            SeasonalTheme.ROMANTIC_AUTUMN,
            SeasonalTheme.SPOOKY_HALLOWEEN,
            SeasonalTheme.SNOWY_WINTER,
            SeasonalTheme.CHRISTMAS
        )
        assertEquals(expected, SeasonalTheme.entries.toList())
        assertEquals(SeasonalTheme.SAKURA_FLOWER, SeasonalTheme.SPRING.nextSeason())
        assertEquals(SeasonalTheme.SPRING, SeasonalTheme.CHRISTMAS.nextSeason())
    }

    @Test
    fun remoteConfigFileParsesCleanlyAndCoversAll366DaysWithZeroOverlapsOrGaps() {
        val raw = resolveRemoteConfigFile().readText(Charsets.UTF_8)
        val parsed = SeasonalConfigParser.parseOrNull(raw)
        assertNotNull("remote/seasonal_theme_config.json failed to parse or validate", parsed)
        val validationErrors = SeasonalConfigValidator.validate(parsed!!)
        assertTrue("Unexpected validation errors: $validationErrors", validationErrors.isEmpty())
    }

    @Test
    fun scheduledBoundariesActivateExactExpectedSeasonInOrder() {
        val cfg = SeasonalConfigParser.parseOrNull(resolveRemoteConfigFile().readText(Charsets.UTF_8))!!

        val checks = listOf(
            "2026-02-14T23:59:59Z" to SeasonalTheme.SNOWY_WINTER,
            "2026-02-15T00:00:00Z" to SeasonalTheme.SPRING,
            "2026-03-24T23:59:59Z" to SeasonalTheme.SPRING,
            "2026-03-25T00:00:00Z" to SeasonalTheme.SAKURA_FLOWER,
            "2026-05-15T23:59:59Z" to SeasonalTheme.SAKURA_FLOWER,
            "2026-05-16T00:00:00Z" to SeasonalTheme.HOT_SUMMER,
            "2026-09-15T23:59:59Z" to SeasonalTheme.HOT_SUMMER,
            "2026-09-16T00:00:00Z" to SeasonalTheme.ROMANTIC_AUTUMN,
            "2026-10-18T23:59:59Z" to SeasonalTheme.ROMANTIC_AUTUMN,
            "2026-10-19T00:00:00Z" to SeasonalTheme.SPOOKY_HALLOWEEN,
            "2026-11-05T23:59:59Z" to SeasonalTheme.SPOOKY_HALLOWEEN,
            "2026-11-06T00:00:00Z" to SeasonalTheme.SNOWY_WINTER,
            "2026-12-10T23:59:59Z" to SeasonalTheme.SNOWY_WINTER,
            "2026-12-11T00:00:00Z" to SeasonalTheme.CHRISTMAS,
            "2026-12-31T23:59:59Z" to SeasonalTheme.CHRISTMAS,
            "2027-01-05T23:59:59Z" to SeasonalTheme.CHRISTMAS,
            "2027-01-06T00:00:00Z" to SeasonalTheme.SNOWY_WINTER,
            "2028-02-29T12:00:00Z" to SeasonalTheme.SPRING
        )

        checks.forEach { (iso, expectedSeason) ->
            val resolved = SeasonalScheduleEvaluator.resolveSeason(cfg, utcMillis(iso))
            assertEquals("Mismatch at $iso", expectedSeason, resolved)
        }
    }

    @Test
    fun intervalRotationModeCyclesThroughAll7SeasonsInOrder() {
        val anchor = utcMillis("2026-01-01T00:00:00Z")
        val cfg = RemoteSeasonalConfig.defaultBundledConfig().copy(
            mode = "interval",
            intervalRotation = SeasonalIntervalConfig(
                enabled = true,
                anchorUtcMillis = anchor,
                daysPerSeason = 7
            )
        )
        val dayMs = 24L * 60L * 60L * 1000L
        SeasonalTheme.entries.forEachIndexed { idx, expected ->
            val t = anchor + idx.toLong() * 7L * dayMs + 1000L
            assertEquals(expected, SeasonalScheduleEvaluator.resolveSeason(cfg, t))
        }
        // Wraps back to Spring after 7 seasons
        assertEquals(
            SeasonalTheme.SPRING,
            SeasonalScheduleEvaluator.resolveSeason(cfg, anchor + 49L * dayMs)
        )
    }

    @Test
    fun invalidRemoteConfigsAndOverlapsAreSafelyRejected() {
        assertEquals(null, SeasonalConfigParser.parseOrNull("{broken json"))
        assertEquals(
            null,
            SeasonalConfigParser.parseOrNull(
                """{"schemaVersion":1,"configVersion":2,"activeSeason":"unknown_season","mode":"schedule","rotationOrder":["spring"]}"""
            )
        )

        val overlapping = RemoteSeasonalConfig.defaultBundledConfig().copy(
            schedule = listOf(
                SeasonalWindow(SeasonalTheme.SPRING, 1, 1, 6, 30),
                SeasonalWindow(SeasonalTheme.HOT_SUMMER, 6, 15, 12, 31)
            )
        )
        val errors = SeasonalConfigValidator.validate(overlapping)
        assertTrue("Expected overlap validation failure", errors.any { it.contains("Overlapping") })
    }

    @Test
    fun persistenceOfflineFallbackAndAntiRapidSwitchCooldownWorkReliably() {
        val prefs = InMemorySharedPreferences()
        val dec12 = utcMillis("2026-12-12T12:00:00Z")

        // 1. First launch activates Christmas for Dec 12 and persists it
        val initial = SeasonalThemeManager.initializeFromPrefs(prefs, nowMillis = dec12)
        assertEquals(SeasonalTheme.CHRISTMAS, initial)
        assertEquals(SeasonalTheme.CHRISTMAS.id, prefs.getString(SeasonalThemeConfig.PREF_ACTIVE_THEME_ID, null))

        // 2. Simulate app restart with offline/no cached remote config — persisted theme remains intact
        SeasonalThemeManager.resetForTesting(SeasonalTheme.SPRING)
        val restored = SeasonalThemeManager.initializeFromPrefs(prefs, nowMillis = dec12 + 5_000L)
        assertEquals(SeasonalTheme.CHRISTMAS, restored)

        // 3. Offline & unreachable cached remote override stays preserved safely across restarts
        prefs.edit().putString(SeasonalThemeConfig.PREF_ACTIVE_THEME_ID, SeasonalTheme.SPOOKY_HALLOWEEN.id).apply()
        prefs.edit().putLong(SeasonalThemeConfig.PREF_LAST_SWITCH_MS, dec12).apply()
        SeasonalThemeManager.resetForTesting(SeasonalTheme.SPRING)
        assertEquals(
            SeasonalTheme.SPOOKY_HALLOWEEN,
            SeasonalThemeManager.initializeFromPrefs(prefs, nowMillis = dec12 + 10_000L)
        )

        // 4. Anti-rapid-switch cooldown blocks non-override flips inside 30-min window
        val bundled = RemoteSeasonalConfig.defaultBundledConfig()
        val blocked = SeasonalThemeManager.evaluateAndApply(
            config = bundled,
            prefs = prefs,
            nowMillis = dec12 + 60_000L, // 1 min < 30 min cooldown
            isRemoteConfigUpdate = false
        )
        assertFalse(blocked)
        assertEquals(SeasonalTheme.SPOOKY_HALLOWEEN, SeasonalThemeManager.activeTheme)

        // 5. After cooldown elapses, scheduled season activates cleanly
        val switchedAfterCooldown = SeasonalThemeManager.evaluateAndApply(
            config = bundled,
            prefs = prefs,
            nowMillis = dec12 + 31L * 60_000L,
            isRemoteConfigUpdate = false
        )
        assertTrue(switchedAfterCooldown)
        assertEquals(SeasonalTheme.CHRISTMAS, SeasonalThemeManager.activeTheme)

        // 6. Remote intentional override with newer configVersion activates even inside cooldown window
        val remoteOverride = bundled.copy(
            configVersion = 2,
            overrideSeason = SeasonalTheme.SAKURA_FLOWER
        )
        val switchedOverride = SeasonalThemeManager.evaluateAndApply(
            config = remoteOverride,
            prefs = prefs,
            nowMillis = dec12 + 32L * 60_000L,
            isRemoteConfigUpdate = true
        )
        assertTrue(switchedOverride)
        assertEquals(SeasonalTheme.SAKURA_FLOWER, SeasonalThemeManager.activeTheme)
    }

    @Test
    fun all7PalettesAndSeasonalAudioRenderCleanlyWithoutExceptions() {
        val generator = AmbienceStreamGenerator(seed = 777L)
        val buffer = ShortArray(512)

        SeasonalTheme.entries.forEach { season ->
            val palette = seasonalPaletteFor(season)
            assertTrue(palette.primary.alpha > 0.9f)
            assertTrue(palette.background.alpha > 0.9f)

            generator.setTargetScene(
                AmbienceScene(
                    room = HouseRoom.OUTDOOR_CATIO,
                    weather = WorldWeather.SUNNY_BREEZE,
                    isNight = false,
                    isSleeping = false,
                    season = season
                )
            )
            generator.renderNextBlock(buffer)
            assertTrue(buffer.all { it in Short.MIN_VALUE..Short.MAX_VALUE })
        }
    }
}

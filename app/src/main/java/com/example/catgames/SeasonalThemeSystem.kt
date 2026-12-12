package com.example.catgames

import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

/**
 * The 7 rotating seasonal themes of Cutie Kat in exact rotation order.
 */
enum class SeasonalTheme(
    val id: String,
    val orderIndex: Int,
    val defaultTitle: String,
    val emoji: String
) {
    SPRING("spring", 0, "Spring Season", "🌱"),
    SAKURA_FLOWER("sakura_flower", 1, "Sakura Flower Season", "🌸"),
    HOT_SUMMER("hot_summer", 2, "Hot Summer Season", "☀️"),
    ROMANTIC_AUTUMN("romantic_autumn", 3, "Romantic Autumn Season", "🍂"),
    SPOOKY_HALLOWEEN("spooky_halloween", 4, "Spooky Halloween Season", "🎃"),
    SNOWY_WINTER("snowy_winter", 5, "Snowy Winter Season", "❄️"),
    CHRISTMAS("christmas", 6, "Christmas Season", "🎄");

    fun nextSeason(): SeasonalTheme = entries[(orderIndex + 1) % entries.size]

    companion object {
        fun fromId(raw: String?): SeasonalTheme? {
            val clean = raw?.trim()?.lowercase(Locale.US) ?: return null
            return entries.firstOrNull { it.id == clean }
        }
    }
}

data class SeasonalWindow(
    val season: SeasonalTheme,
    val startMonth: Int,
    val startDay: Int,
    val endMonth: Int,
    val endDay: Int
)

data class SeasonalIntervalConfig(
    val enabled: Boolean,
    val anchorUtcMillis: Long,
    val daysPerSeason: Int
)

data class RemoteSeasonalConfig(
    val schemaVersion: Int,
    val configVersion: Int,
    val updatedAtUtc: String,
    val activeSeason: SeasonalTheme,
    val mode: String,
    val overrideSeason: SeasonalTheme?,
    val minSwitchCooldownMinutes: Int,
    val rotationOrder: List<SeasonalTheme>,
    val schedule: List<SeasonalWindow>,
    val intervalRotation: SeasonalIntervalConfig?
) {
    companion object {
        fun defaultBundledConfig(): RemoteSeasonalConfig = RemoteSeasonalConfig(
            schemaVersion = 1,
            configVersion = 1,
            updatedAtUtc = "2026-12-12T20:45:00Z",
            activeSeason = SeasonalTheme.CHRISTMAS,
            mode = "schedule",
            overrideSeason = null,
            minSwitchCooldownMinutes = 30,
            rotationOrder = SeasonalTheme.entries.toList(),
            schedule = listOf(
                SeasonalWindow(SeasonalTheme.SPRING, 2, 15, 3, 24),
                SeasonalWindow(SeasonalTheme.SAKURA_FLOWER, 3, 25, 5, 15),
                SeasonalWindow(SeasonalTheme.HOT_SUMMER, 5, 16, 9, 15),
                SeasonalWindow(SeasonalTheme.ROMANTIC_AUTUMN, 9, 16, 10, 18),
                SeasonalWindow(SeasonalTheme.SPOOKY_HALLOWEEN, 10, 19, 11, 5),
                SeasonalWindow(SeasonalTheme.SNOWY_WINTER, 11, 6, 12, 10),
                SeasonalWindow(SeasonalTheme.CHRISTMAS, 12, 11, 1, 5),
                SeasonalWindow(SeasonalTheme.SNOWY_WINTER, 1, 6, 2, 14)
            ),
            intervalRotation = SeasonalIntervalConfig(
                enabled = false,
                anchorUtcMillis = parseUtcIsoMillis("2026-01-01T00:00:00Z") ?: 1_767_225_600_000L,
                daysPerSeason = 7
            )
        )

        internal fun parseUtcIsoMillis(raw: String?): Long? {
            if (raw.isNullOrBlank()) return null
            return runCatching {
                val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
                sdf.timeZone = TimeZone.getTimeZone("UTC")
                sdf.isLenient = false
                sdf.parse(raw.trim())?.time
            }.getOrNull()
        }
    }
}

object SeasonalConfigValidator {

    private val leapDaysInMonth = intArrayOf(31, 29, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31)

    fun validate(config: RemoteSeasonalConfig): List<String> {
        val errors = mutableListOf<String>()

        if (config.schemaVersion < 1) {
            errors += "schemaVersion must be >= 1"
        }
        if (config.configVersion < 1) {
            errors += "configVersion must be >= 1"
        }
        if (config.minSwitchCooldownMinutes < 0) {
            errors += "minSwitchCooldownMinutes must be >= 0"
        }
        if (config.rotationOrder.size != SeasonalTheme.entries.size ||
            config.rotationOrder.toSet().size != SeasonalTheme.entries.size
        ) {
            errors += "rotationOrder must contain all ${SeasonalTheme.entries.size} seasons without duplicates"
        }
        if (config.mode !in setOf("schedule", "interval", "manual")) {
            errors += "Unsupported mode '${config.mode}'"
        }
        if ((config.mode == "interval" || config.intervalRotation?.enabled == true)) {
            val interval = config.intervalRotation
            if (interval == null || interval.daysPerSeason < 1) {
                errors += "intervalRotation requires daysPerSeason >= 1"
            }
        }

        if (config.schedule.isEmpty()) {
            if (config.mode == "schedule") {
                errors += "Schedule windows cannot be empty in schedule mode"
            }
            return errors
        }

        val coverage = hashMapOf<Int, SeasonalTheme>()
        config.schedule.forEachIndexed { idx, w ->
            if (!isValidMonthDay(w.startMonth, w.startDay) || !isValidMonthDay(w.endMonth, w.endDay)) {
                errors += "Invalid date in schedule window #$idx (${w.season.id})"
            } else {
                val startDoy = leapDayOfYear(w.startMonth, w.startDay)
                val endDoy = leapDayOfYear(w.endMonth, w.endDay)
                val days = if (startDoy <= endDoy) {
                    (startDoy..endDoy).toList()
                } else {
                    (startDoy..366).toList() + (1..endDoy).toList()
                }
                for (d in days) {
                    val prev = coverage.put(d, w.season)
                    if (prev != null) {
                        errors += "Overlapping schedule on leap day $d: ${prev.id} and ${w.season.id}"
                        break
                    }
                }
            }
        }

        if (config.mode == "schedule" && coverage.size != 366) {
            errors += "Schedule must cover all 366 calendar days cleanly (covered ${coverage.size})"
        }

        return errors
    }

    internal fun isValidMonthDay(month: Int, day: Int): Boolean {
        if (month !in 1..12) return false
        return day in 1..leapDaysInMonth[month - 1]
    }

    internal fun leapDayOfYear(month: Int, day: Int): Int {
        var sum = 0
        for (m in 1 until month) {
            sum += leapDaysInMonth[m - 1]
        }
        return sum + day
    }
}

object SeasonalConfigParser {

    fun parseOrNull(raw: String): RemoteSeasonalConfig? {
        return runCatching {
            val root = MiniJsonParser.parse(raw) as? Map<*, *> ?: return null
            val schemaVersion = (root["schemaVersion"] as? Number)?.toInt() ?: return null
            val configVersion = (root["configVersion"] as? Number)?.toInt() ?: return null
            val updatedAtUtc = root["updatedAtUtc"] as? String ?: ""
            val activeSeason = SeasonalTheme.fromId(root["activeSeason"] as? String) ?: return null
            val mode = (root["mode"] as? String)?.trim()?.lowercase(Locale.US) ?: "schedule"
            val overrideRaw = root["overrideSeason"] as? String
            val overrideSeason = if (overrideRaw != null) {
                SeasonalTheme.fromId(overrideRaw) ?: return null
            } else {
                null
            }
            val cooldownMin = (root["minSwitchCooldownMinutes"] as? Number)?.toInt() ?: 30

            val orderRaw = root["rotationOrder"] as? List<*> ?: return null
            val rotationOrder = orderRaw.mapNotNull { SeasonalTheme.fromId(it as? String) }
            if (rotationOrder.size != orderRaw.size) return null

            val scheduleRaw = root["schedule"] as? List<*> ?: emptyList<Any?>()
            val schedule = mutableListOf<SeasonalWindow>()
            for (item in scheduleRaw) {
                val obj = item as? Map<*, *> ?: return null
                val season = SeasonalTheme.fromId(obj["season"] as? String) ?: return null
                val sm = (obj["startMonth"] as? Number)?.toInt() ?: return null
                val sd = (obj["startDay"] as? Number)?.toInt() ?: return null
                val em = (obj["endMonth"] as? Number)?.toInt() ?: return null
                val ed = (obj["endDay"] as? Number)?.toInt() ?: return null
                schedule += SeasonalWindow(season, sm, sd, em, ed)
            }

            val intervalObj = root["intervalRotation"] as? Map<*, *>
            val interval = if (intervalObj != null) {
                val enabled = (intervalObj["enabled"] as? Boolean) ?: false
                val anchor = RemoteSeasonalConfig.parseUtcIsoMillis(intervalObj["anchorUtc"] as? String) ?: return null
                val daysPer = (intervalObj["daysPerSeason"] as? Number)?.toInt() ?: return null
                SeasonalIntervalConfig(enabled = enabled, anchorUtcMillis = anchor, daysPerSeason = daysPer)
            } else {
                null
            }

            val parsed = RemoteSeasonalConfig(
                schemaVersion = schemaVersion,
                configVersion = configVersion,
                updatedAtUtc = updatedAtUtc,
                activeSeason = activeSeason,
                mode = mode,
                overrideSeason = overrideSeason,
                minSwitchCooldownMinutes = cooldownMin,
                rotationOrder = rotationOrder,
                schedule = schedule,
                intervalRotation = interval
            )
            if (SeasonalConfigValidator.validate(parsed).isNotEmpty()) {
                return null
            }
            parsed
        }.getOrNull()
    }
}

object SeasonalScheduleEvaluator {

    private const val DAY_MS = 24L * 60L * 60L * 1000L

    fun resolveSeason(
        config: RemoteSeasonalConfig,
        nowMillis: Long,
        timeZone: TimeZone = TimeZone.getTimeZone("UTC")
    ): SeasonalTheme {
        config.overrideSeason?.let { return it }

        val interval = config.intervalRotation
        if ((config.mode == "interval" || interval?.enabled == true) &&
            interval != null &&
            interval.daysPerSeason > 0 &&
            config.rotationOrder.isNotEmpty()
        ) {
            val elapsedDays = ((nowMillis - interval.anchorUtcMillis) / DAY_MS).coerceAtLeast(0L)
            val index = ((elapsedDays / interval.daysPerSeason.toLong()) % config.rotationOrder.size.toLong()).toInt()
            return config.rotationOrder[index]
        }

        if (config.mode == "schedule" && config.schedule.isNotEmpty()) {
            val cal = Calendar.getInstance(timeZone, Locale.US).apply {
                timeInMillis = nowMillis
            }
            val month = cal.get(Calendar.MONTH) + 1
            val day = cal.get(Calendar.DAY_OF_MONTH)
            val doy = SeasonalConfigValidator.leapDayOfYear(month, day)

            for (window in config.schedule) {
                val startDoy = SeasonalConfigValidator.leapDayOfYear(window.startMonth, window.startDay)
                val endDoy = SeasonalConfigValidator.leapDayOfYear(window.endMonth, window.endDay)
                val matches = if (startDoy <= endDoy) {
                    doy in startDoy..endDoy
                } else {
                    doy >= startDoy || doy <= endDoy
                }
                if (matches) {
                    return window.season
                }
            }
        }

        return config.activeSeason
    }
}

object SeasonalThemeConfig {
    const val FEED_URL =
        "https://raw.githubusercontent.com/jovistruck/cutie-kat/main/remote/seasonal_theme_config.json"
    const val POLL_INTERVAL_MS = 60L * 60L * 1000L
    const val SCHEDULE_RECHECK_INTERVAL_MS = 15L * 60L * 1000L
    const val CONNECT_TIMEOUT_MS = 8_000
    const val READ_TIMEOUT_MS = 8_000

    const val PREF_ACTIVE_THEME_ID = "seasonal_active_theme_id"
    const val PREF_CACHED_CONFIG_JSON = "seasonal_cached_config_json"
    const val PREF_LAST_SWITCH_MS = "seasonal_last_switch_ms"
    const val PREF_LAST_SYNC_MS = "seasonal_last_sync_ms"
    const val PREF_LAST_APPLIED_VERSION = "seasonal_last_applied_version"
}

/**
 * Coordinates remote seasonal config fetching, schedule activation, offline persistence,
 * fallback safety, and anti-rapid-switch cooldown protection.
 * Only ONE [SeasonalTheme] is active at any time.
 */
object SeasonalThemeManager {

    var activeTheme by mutableStateOf(SeasonalTheme.CHRISTMAS)
        private set

    var activeConfig by mutableStateOf(RemoteSeasonalConfig.defaultBundledConfig())
        private set

    var lastSyncSucceeded by mutableStateOf(false)
        private set

    fun initializeFromPrefs(
        prefs: SharedPreferences,
        nowMillis: Long = System.currentTimeMillis()
    ): SeasonalTheme {
        val persistedTheme = SeasonalTheme.fromId(
            prefs.getString(SeasonalThemeConfig.PREF_ACTIVE_THEME_ID, null)
        )
        val cachedRaw = prefs.getString(SeasonalThemeConfig.PREF_CACHED_CONFIG_JSON, null)
            ?.takeIf { it.isNotBlank() }
        val parsedCached = cachedRaw?.let { SeasonalConfigParser.parseOrNull(it) }

        if (persistedTheme != null) {
            activeTheme = persistedTheme
            if (parsedCached == null) {
                // Offline / no cached remote config yet: preserve the persisted active theme safely
                activeConfig = RemoteSeasonalConfig.defaultBundledConfig()
                return persistedTheme
            }
        }

        val effectiveConfig = parsedCached ?: RemoteSeasonalConfig.defaultBundledConfig()
        activeConfig = effectiveConfig

        // On true first launch (no persisted theme), activate from bundled/cached schedule cleanly.
        // If we already have a persisted theme, evaluate schedule transitions while respecting cooldown.
        evaluateAndApply(
            config = effectiveConfig,
            prefs = prefs,
            nowMillis = nowMillis,
            isRemoteConfigUpdate = false,
            forceBypassCooldown = persistedTheme == null
        )
        return activeTheme
    }

    fun evaluateAndApply(
        config: RemoteSeasonalConfig,
        prefs: SharedPreferences,
        nowMillis: Long = System.currentTimeMillis(),
        isRemoteConfigUpdate: Boolean = false,
        forceBypassCooldown: Boolean = false
    ): Boolean {
        if (SeasonalConfigValidator.validate(config).isNotEmpty()) {
            return false
        }

        activeConfig = config
        val targetSeason = SeasonalScheduleEvaluator.resolveSeason(config, nowMillis)
        val persistedId = prefs.getString(SeasonalThemeConfig.PREF_ACTIVE_THEME_ID, null)
        val prevSeason = SeasonalTheme.fromId(persistedId)
        val lastSwitchMs = prefs.getLong(SeasonalThemeConfig.PREF_LAST_SWITCH_MS, 0L)
        val prevVersion = prefs.getInt(SeasonalThemeConfig.PREF_LAST_APPLIED_VERSION, 0)
        val cooldownMs = config.minSwitchCooldownMinutes.toLong() * 60_000L

        if (prevSeason == targetSeason && activeTheme == targetSeason) {
            if (config.configVersion > prevVersion) {
                prefs.edit().putInt(SeasonalThemeConfig.PREF_LAST_APPLIED_VERSION, config.configVersion).apply()
            }
            return false
        }

        val isIntentionalRemoteOverride = isRemoteConfigUpdate &&
            config.overrideSeason != null &&
            config.configVersion > prevVersion

        val cooldownElapsed = lastSwitchMs <= 0L || (nowMillis - lastSwitchMs) >= cooldownMs
        if (!forceBypassCooldown && !isIntentionalRemoteOverride && prevSeason != null && !cooldownElapsed) {
            // Preserve stable active season during rapid flapping window
            activeTheme = prevSeason
            return false
        }

        activeTheme = targetSeason
        prefs.edit()
            .putString(SeasonalThemeConfig.PREF_ACTIVE_THEME_ID, targetSeason.id)
            .putLong(SeasonalThemeConfig.PREF_LAST_SWITCH_MS, nowMillis)
            .putInt(SeasonalThemeConfig.PREF_LAST_APPLIED_VERSION, config.configVersion)
            .apply()
        return prevSeason != null && prevSeason != targetSeason
    }

    fun recheckCachedSchedule(
        prefs: SharedPreferences,
        nowMillis: Long = System.currentTimeMillis()
    ): Boolean {
        return evaluateAndApply(
            config = activeConfig,
            prefs = prefs,
            nowMillis = nowMillis,
            isRemoteConfigUpdate = false,
            forceBypassCooldown = false
        )
    }

    suspend fun syncFromRemote(
        prefs: SharedPreferences,
        feedUrl: String = SeasonalThemeConfig.FEED_URL,
        nowMillis: Long = System.currentTimeMillis()
    ): Boolean {
        val result = runCatching {
            val (rawBody, parsedConfig) = withContext(Dispatchers.IO) {
                val sep = if ('?' in feedUrl) "&" else "?"
                val url = URL("$feedUrl${sep}t=$nowMillis")
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = SeasonalThemeConfig.CONNECT_TIMEOUT_MS
                    readTimeout = SeasonalThemeConfig.READ_TIMEOUT_MS
                    useCaches = false
                    setRequestProperty("Cache-Control", "no-cache")
                    setRequestProperty("Accept", "application/json")
                }
                try {
                    val code = conn.responseCode
                    if (code !in 200..299) {
                        error("Unexpected HTTP status $code")
                    }
                    val body = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                    val config = SeasonalConfigParser.parseOrNull(body)
                        ?: error("Invalid remote seasonal config payload")
                    body to config
                } finally {
                    conn.disconnect()
                }
            }

            prefs.edit()
                .putString(SeasonalThemeConfig.PREF_CACHED_CONFIG_JSON, rawBody)
                .putLong(SeasonalThemeConfig.PREF_LAST_SYNC_MS, nowMillis)
                .apply()

            withContext(Dispatchers.Main.immediate) {
                evaluateAndApply(
                    config = parsedConfig,
                    prefs = prefs,
                    nowMillis = nowMillis,
                    isRemoteConfigUpdate = true,
                    forceBypassCooldown = false
                )
            }
            true
        }

        val ok = result.getOrDefault(false)
        lastSyncSucceeded = ok
        return ok
    }

    internal fun resetForTesting(initialTheme: SeasonalTheme = SeasonalTheme.SPRING) {
        activeTheme = initialTheme
        activeConfig = RemoteSeasonalConfig.defaultBundledConfig()
        lastSyncSucceeded = false
    }
}

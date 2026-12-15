package com.example.catgames

import android.content.SharedPreferences
import com.example.catgames.i18n.LocalizationRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

object LiveSecretsConfig {
    const val FEED_URL =
        "https://raw.githubusercontent.com/jovistruck/furrballs/live-secrets/live_secrets.json"
    const val POLL_INTERVAL_MS = 60L * 60L * 1000L
    const val CONNECT_TIMEOUT_MS = 8_000
    const val READ_TIMEOUT_MS = 8_000
    const val PREF_KEY_CACHED_FEED_JSON = "live_secrets_cached_json"
    const val PREF_KEY_LAST_SYNC_MILLIS = "live_secrets_last_sync_millis"
}

enum class LiveSecretEventType {
    ACTION_TRIGGERED,
    ACTION_COMPLETED,
    PETTED,
    HIDING_SPOT_ENTERED,
    HIDE_AND_SEEK_FOUND,
    LAMP_TOGGLED,
    WINDOW_TOGGLED,
    DECOR_TAPPED,
    RARE_EVENT_CAUGHT,
    CAT_TV_VISITED,
    NICKNAME_SAVED,
    ROOMS_VISITED_UPDATED,
    PROGRESS_MILESTONE
}

data class LiveSecretCondition(
    val eventType: LiveSecretEventType,
    val actionsAnyOf: Set<PetAction> = emptySet(),
    val roomsAnyOf: Set<HouseRoom> = emptySet(),
    val weathersAnyOf: Set<WorldWeather> = emptySet(),
    val accessoriesAnyOf: Set<CatAccessory> = emptySet(),
    val requireLampOn: Boolean? = null,
    val requireNightSky: Boolean? = null,
    val requireWindowNight: Boolean? = null,
    val requireDailyFavoriteRoom: Boolean? = null,
    val requireTailPet: Boolean? = null,
    val requireSleepingPet: Boolean? = null,
    val hidingSpotIndex: Int? = null,
    val rareEvent: RareWorldEvent? = null,
    val minPetStreak: Int = 0,
    val minBondLevel: Int = 0,
    val minDiscoveredSecrets: Int = 0,
    val minStickers: Int = 0,
    val requireFavoriteToyMatch: Boolean = false
) {
    fun matches(
        event: SecretEvent,
        ctx: SecretContext,
        activeDiscovered: Set<String>
    ): Boolean {
        var eventAction: PetAction? = null
        var effectiveLampOn = ctx.isLampOn
        var effectiveWindowNight = ctx.isWindowNight
        var effectiveNightSky = ctx.isNightSky

        when (eventType) {
            LiveSecretEventType.ACTION_TRIGGERED -> {
                val triggered = event as? SecretEvent.ActionTriggered ?: return false
                eventAction = triggered.action
            }
            LiveSecretEventType.ACTION_COMPLETED -> {
                val completed = event as? SecretEvent.ActionCompleted ?: return false
                eventAction = completed.action
            }
            LiveSecretEventType.PETTED -> {
                val petted = event as? SecretEvent.Petted ?: return false
                if (requireTailPet != null && petted.isTailPet != requireTailPet) return false
                if (requireSleepingPet != null && petted.isSleeping != requireSleepingPet) return false
            }
            LiveSecretEventType.HIDING_SPOT_ENTERED -> {
                val spot = event as? SecretEvent.HidingSpotEntered ?: return false
                if (hidingSpotIndex != null && spot.spotIndex != hidingSpotIndex) return false
            }
            LiveSecretEventType.HIDE_AND_SEEK_FOUND -> {
                val found = event as? SecretEvent.HideAndSeekFound ?: return false
                if (hidingSpotIndex != null && found.spotIndex != hidingSpotIndex) return false
            }
            LiveSecretEventType.LAMP_TOGGLED -> {
                val lamp = event as? SecretEvent.LampToggled ?: return false
                effectiveLampOn = lamp.newLampOn
            }
            LiveSecretEventType.WINDOW_TOGGLED -> {
                val win = event as? SecretEvent.WindowToggled ?: return false
                effectiveWindowNight = win.newWindowNight
                effectiveNightSky = win.newWindowNight || ctx.weather == WorldWeather.FULL_MOON
            }
            LiveSecretEventType.DECOR_TAPPED -> {
                if (event !is SecretEvent.DecorTapped) return false
            }
            LiveSecretEventType.RARE_EVENT_CAUGHT -> {
                val rare = event as? SecretEvent.RareEventCaught ?: return false
                if (rareEvent != null && rare.event != rareEvent) return false
            }
            LiveSecretEventType.CAT_TV_VISITED -> {
                if (event !is SecretEvent.CatTvVisited) return false
            }
            LiveSecretEventType.NICKNAME_SAVED -> {
                val nick = event as? SecretEvent.NicknameSaved ?: return false
                if (nick.nickname.isBlank()) return false
            }
            LiveSecretEventType.ROOMS_VISITED_UPDATED -> {
                if (event !is SecretEvent.RoomsVisitedUpdated) return false
            }
            LiveSecretEventType.PROGRESS_MILESTONE -> {
                if (event !is SecretEvent.ProgressMilestoneCheck) return false
            }
        }

        if (actionsAnyOf.isNotEmpty() && (eventAction == null || eventAction !in actionsAnyOf)) {
            return false
        }
        if (roomsAnyOf.isNotEmpty() && ctx.room !in roomsAnyOf) {
            return false
        }
        if (weathersAnyOf.isNotEmpty() && ctx.weather !in weathersAnyOf) {
            return false
        }
        if (accessoriesAnyOf.isNotEmpty() && ctx.equippedAccessory !in accessoriesAnyOf) {
            return false
        }
        if (requireLampOn != null && effectiveLampOn != requireLampOn) {
            return false
        }
        if (requireWindowNight != null && effectiveWindowNight != requireWindowNight) {
            return false
        }
        if (requireNightSky != null && effectiveNightSky != requireNightSky) {
            return false
        }
        if (requireDailyFavoriteRoom != null && ctx.isDailyFavoriteRoom != requireDailyFavoriteRoom) {
            return false
        }
        if (ctx.petStreak < minPetStreak) {
            return false
        }
        if (minBondLevel > 0 && CutieKatProgression.bondLevelFromXp(ctx.affectionXp) < minBondLevel) {
            return false
        }
        if (activeDiscovered.size < minDiscoveredSecrets) {
            return false
        }
        if (ctx.collectedStickersCount < minStickers) {
            return false
        }
        if (requireFavoriteToyMatch && (ctx.favoriteToy == null || eventAction != ctx.favoriteToy)) {
            return false
        }
        return true
    }
}

data class LiveSecretLocalizedText(
    val title: String,
    val description: String,
    val bonusRewardLabel: String? = null
)

data class LiveSecretEntry(
    val definition: SecretDefinition,
    val condition: LiveSecretCondition,
    val translations: Map<String, LiveSecretLocalizedText> = emptyMap(),
    val publishedAtIso: String = ""
)

internal object MiniJsonParser {
    fun parse(raw: String): Any? {
        val text = raw.removePrefix("\uFEFF")
        val state = ParserState(text)
        state.skipWhitespace()
        val value = state.readValue()
        state.skipWhitespace()
        if (!state.isAtEnd()) {
            throw IllegalArgumentException("Unexpected trailing JSON content at index ${state.index}")
        }
        return value
    }

    private class ParserState(private val text: String) {
        var index: Int = 0
        private val length: Int = text.length

        fun isAtEnd(): Boolean = index >= length

        fun skipWhitespace() {
            while (index < length && text[index].isWhitespace()) {
                index++
            }
        }

        fun readValue(): Any? {
            skipWhitespace()
            if (index >= length) {
                throw IllegalArgumentException("Unexpected end of JSON input")
            }
            return when (val ch = text[index]) {
                '{' -> readObject()
                '[' -> readArray()
                '"' -> readString()
                't' -> readLiteral("true", true)
                'f' -> readLiteral("false", false)
                'n' -> readLiteral("null", null)
                '-', in '0'..'9' -> readNumber()
                else -> throw IllegalArgumentException("Unexpected JSON char '$ch' at index $index")
            }
        }

        private fun readObject(): Map<String, Any?> {
            index++ // '{'
            skipWhitespace()
            val map = LinkedHashMap<String, Any?>()
            if (index < length && text[index] == '}') {
                index++
                return map
            }
            while (index < length) {
                skipWhitespace()
                val key = readString()
                skipWhitespace()
                if (index >= length || text[index] != ':') {
                    throw IllegalArgumentException("Expected ':' after key '$key' at index $index")
                }
                index++
                val value = readValue()
                map[key] = value
                skipWhitespace()
                if (index >= length) {
                    throw IllegalArgumentException("Unterminated JSON object")
                }
                when (text[index]) {
                    ',' -> index++
                    '}' -> {
                        index++
                        return map
                    }
                    else -> throw IllegalArgumentException("Expected ',' or '}' at index $index")
                }
            }
            throw IllegalArgumentException("Unterminated JSON object")
        }

        private fun readArray(): List<Any?> {
            index++ // '['
            skipWhitespace()
            val list = ArrayList<Any?>()
            if (index < length && text[index] == ']') {
                index++
                return list
            }
            while (index < length) {
                list.add(readValue())
                skipWhitespace()
                if (index >= length) {
                    throw IllegalArgumentException("Unterminated JSON array")
                }
                when (text[index]) {
                    ',' -> index++
                    ']' -> {
                        index++
                        return list
                    }
                    else -> throw IllegalArgumentException("Expected ',' or ']' at index $index")
                }
            }
            throw IllegalArgumentException("Unterminated JSON array")
        }

        private fun readString(): String {
            if (index >= length || text[index] != '"') {
                throw IllegalArgumentException("Expected '\"' at index $index")
            }
            index++
            val sb = StringBuilder()
            while (index < length) {
                val ch = text[index++]
                when (ch) {
                    '"' -> return sb.toString()
                    '\\' -> {
                        if (index >= length) {
                            throw IllegalArgumentException("Unterminated escape in JSON string")
                        }
                        when (val esc = text[index++]) {
                            '"' -> sb.append('"')
                            '\\' -> sb.append('\\')
                            '/' -> sb.append('/')
                            'b' -> sb.append('\b')
                            'f' -> sb.append('\u000C')
                            'n' -> sb.append('\n')
                            'r' -> sb.append('\r')
                            't' -> sb.append('\t')
                            'u' -> {
                                if (index + 4 > length) {
                                    throw IllegalArgumentException("Invalid \\u escape at index $index")
                                }
                                val hex = text.substring(index, index + 4)
                                sb.append(hex.toInt(16).toChar())
                                index += 4
                            }
                            else -> throw IllegalArgumentException("Unknown escape '\\$esc' at index ${index - 1}")
                        }
                    }
                    else -> sb.append(ch)
                }
            }
            throw IllegalArgumentException("Unterminated JSON string literal")
        }

        private fun readLiteral(literal: String, result: Any?): Any? {
            if (!text.startsWith(literal, index)) {
                throw IllegalArgumentException("Expected '$literal' at index $index")
            }
            index += literal.length
            return result
        }

        private fun readNumber(): Double {
            val start = index
            if (text[index] == '-') index++
            if (index >= length || !text[index].isDigit()) {
                throw IllegalArgumentException("Invalid number at index $start")
            }
            while (index < length && text[index].isDigit()) index++
            if (index < length && text[index] == '.') {
                index++
                if (index >= length || !text[index].isDigit()) {
                    throw IllegalArgumentException("Invalid fractional number at index $start")
                }
                while (index < length && text[index].isDigit()) index++
            }
            if (index < length && (text[index] == 'e' || text[index] == 'E')) {
                index++
                if (index < length && (text[index] == '+' || text[index] == '-')) index++
                if (index >= length || !text[index].isDigit()) {
                    throw IllegalArgumentException("Invalid exponent in number at index $start")
                }
                while (index < length && text[index].isDigit()) index++
            }
            return text.substring(start, index).toDouble()
        }
    }
}

object LiveSecretsFeedParser {

    @Suppress("UNCHECKED_CAST")
    fun parseFeed(rawJson: String): List<LiveSecretEntry> {
        val root = MiniJsonParser.parse(rawJson) as? Map<String, Any?>
            ?: throw IllegalArgumentException("Live secrets feed root must be a JSON object")
        val rawSecrets = root["secrets"] as? List<Any?>
            ?: throw IllegalArgumentException("Live secrets feed must contain a 'secrets' array")

        val parsed = mutableListOf<LiveSecretEntry>()
        for (item in rawSecrets) {
            val obj = item as? Map<String, Any?> ?: continue
            parseEntry(obj)?.let { parsed.add(it) }
        }
        return parsed
    }

    fun buildDynamicTranslationMap(entries: List<LiveSecretEntry>): Map<String, Map<String, String>> {
        val result = HashMap<String, MutableMap<String, String>>()
        for (entry in entries) {
            val id = entry.definition.id
            for ((langCode, text) in entry.translations) {
                val langMap = result.getOrPut(langCode) { HashMap() }
                if (text.title.isNotBlank()) {
                    langMap["secret.$id.title"] = text.title
                }
                if (text.description.isNotBlank()) {
                    langMap["secret.$id.desc"] = text.description
                }
                if (!text.bonusRewardLabel.isNullOrBlank()) {
                    langMap["secret.$id.bonus"] = text.bonusRewardLabel
                }
            }
        }
        return result
    }

    @Suppress("UNCHECKED_CAST")
    private fun parseEntry(obj: Map<String, Any?>): LiveSecretEntry? {
        val id = (obj["id"] as? String)?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        val title = (obj["title"] as? String)?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        val emoji = (obj["emoji"] as? String)?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        val description = (obj["description"] as? String)?.trim()?.takeIf { it.isNotEmpty() } ?: return null

        val rarity = parseEnum<SecretRarity>(obj["rarity"] as? String) ?: return null
        val area = parseEnum<SecretArea>(obj["area"] as? String) ?: return null

        val rawCategories = obj["categories"] as? List<Any?> ?: return null
        val categories = rawCategories.mapNotNull { parseEnum<SecretCategory>(it as? String) }.toSet()
        if (categories.isEmpty() || categories.size != rawCategories.size) return null

        val rewardAffection = (obj["rewardAffection"] as? Number)?.toInt()?.takeIf { it > 0 } ?: return null
        val rewardCoins = (obj["rewardCoins"] as? Number)?.toInt()?.takeIf { it > 0 } ?: return null

        val bonusRewardLabel = (obj["bonusRewardLabel"] as? String)?.trim()?.takeIf { it.isNotEmpty() }
        val bonusStickerRaw = (obj["bonusSticker"] as? String)?.trim()?.takeIf { it.isNotEmpty() }
        val bonusSticker = if (bonusStickerRaw != null) {
            parseSticker(bonusStickerRaw) ?: return null
        } else {
            null
        }
        val bonusAccessoryRaw = (obj["bonusAccessory"] as? String)?.trim()?.takeIf { it.isNotEmpty() }
        val bonusAccessory = if (bonusAccessoryRaw != null) {
            parseAccessory(bonusAccessoryRaw) ?: return null
        } else {
            null
        }

        val prerequisiteSecretIds = (obj["prerequisiteSecretIds"] as? List<Any?>)
            ?.mapNotNull { (it as? String)?.trim()?.takeIf { s -> s.isNotEmpty() } }
            ?.toSet()
            ?: emptySet()

        val conditionObj = obj["condition"] as? Map<String, Any?> ?: return null
        val condition = parseCondition(conditionObj) ?: return null

        val translations = LinkedHashMap<String, LiveSecretLocalizedText>()
        val rawTranslations = obj["translations"] as? Map<String, Any?>
        if (rawTranslations != null) {
            for ((langCode, value) in rawTranslations) {
                val tMap = value as? Map<String, Any?> ?: continue
                val tTitle = (tMap["title"] as? String)?.trim()?.takeIf { it.isNotEmpty() } ?: continue
                val tDesc = (tMap["desc"] as? String)?.trim()?.takeIf { it.isNotEmpty() } ?: continue
                val tBonus = (tMap["bonus"] as? String)?.trim()?.takeIf { it.isNotEmpty() }
                translations[langCode] = LiveSecretLocalizedText(
                    title = tTitle,
                    description = tDesc,
                    bonusRewardLabel = tBonus
                )
            }
        }

        val publishedAt = (obj["publishedAt"] as? String)?.trim() ?: ""

        val definition = SecretDefinition(
            id = id,
            title = title,
            emoji = emoji,
            description = description,
            rarity = rarity,
            categories = categories,
            area = area,
            rewardAffection = rewardAffection,
            rewardCoins = rewardCoins,
            bonusRewardLabel = bonusRewardLabel,
            bonusSticker = bonusSticker,
            bonusAccessory = bonusAccessory,
            prerequisiteSecretIds = prerequisiteSecretIds
        )

        return LiveSecretEntry(
            definition = definition,
            condition = condition,
            translations = translations,
            publishedAtIso = publishedAt
        )
    }

    private fun parseCondition(obj: Map<String, Any?>): LiveSecretCondition? {
        val eventType = parseEnum<LiveSecretEventType>(obj["eventType"] as? String) ?: return null

        val actionsAnyOf = parseEnumSet<PetAction>(obj["actionsAnyOf"]) ?: return null
        val roomsAnyOf = parseEnumSet<HouseRoom>(obj["roomsAnyOf"]) ?: return null
        val weathersAnyOf = parseEnumSet<WorldWeather>(obj["weathersAnyOf"]) ?: return null
        val accessoriesAnyOf = parseEnumSet<CatAccessory>(obj["accessoriesAnyOf"]) ?: return null

        val rareEventRaw = (obj["rareEvent"] as? String)?.trim()?.takeIf { it.isNotEmpty() }
        val rareEvent = if (rareEventRaw != null) {
            parseEnum<RareWorldEvent>(rareEventRaw) ?: return null
        } else {
            null
        }

        return LiveSecretCondition(
            eventType = eventType,
            actionsAnyOf = actionsAnyOf,
            roomsAnyOf = roomsAnyOf,
            weathersAnyOf = weathersAnyOf,
            accessoriesAnyOf = accessoriesAnyOf,
            requireLampOn = obj["requireLampOn"] as? Boolean,
            requireNightSky = obj["requireNightSky"] as? Boolean,
            requireWindowNight = obj["requireWindowNight"] as? Boolean,
            requireDailyFavoriteRoom = obj["requireDailyFavoriteRoom"] as? Boolean,
            requireTailPet = obj["requireTailPet"] as? Boolean,
            requireSleepingPet = obj["requireSleepingPet"] as? Boolean,
            hidingSpotIndex = (obj["hidingSpotIndex"] as? Number)?.toInt(),
            rareEvent = rareEvent,
            minPetStreak = ((obj["minPetStreak"] as? Number)?.toInt() ?: 0).coerceAtLeast(0),
            minBondLevel = ((obj["minBondLevel"] as? Number)?.toInt() ?: 0).coerceAtLeast(0),
            minDiscoveredSecrets = ((obj["minDiscoveredSecrets"] as? Number)?.toInt() ?: 0).coerceAtLeast(0),
            minStickers = ((obj["minStickers"] as? Number)?.toInt() ?: 0).coerceAtLeast(0),
            requireFavoriteToyMatch = (obj["requireFavoriteToyMatch"] as? Boolean) ?: false
        )
    }

    private inline fun <reified T : Enum<T>> parseEnum(raw: String?): T? {
        val normalized = raw?.trim()?.uppercase(Locale.US) ?: return null
        return enumValues<T>().firstOrNull { it.name.equals(normalized, ignoreCase = true) }
    }

    private inline fun <reified T : Enum<T>> parseEnumSet(raw: Any?): Set<T>? {
        if (raw == null) return emptySet()
        val list = raw as? List<Any?> ?: return null
        val result = LinkedHashSet<T>()
        for (item in list) {
            val enumVal = parseEnum<T>(item as? String) ?: return null
            result.add(enumVal)
        }
        return result
    }

    private fun parseSticker(raw: String): CollectibleSticker? =
        CollectibleSticker.entries.firstOrNull {
            it.name.equals(raw, ignoreCase = true) || it.id.equals(raw, ignoreCase = true)
        }

    private fun parseAccessory(raw: String): CatAccessory? =
        CatAccessory.entries.firstOrNull {
            it.name.equals(raw, ignoreCase = true) || it.id.equals(raw, ignoreCase = true)
        }
}

object LiveSecretsSyncManager {

    fun applyEntriesToRuntime(entries: List<LiveSecretEntry>) {
        LocalizationRepository.setDynamicOverrides(
            LiveSecretsFeedParser.buildDynamicTranslationMap(entries)
        )
        SecretCatalog.registerLiveSecrets(entries)
    }

    fun loadCachedIntoCatalog(prefs: SharedPreferences): Int {
        return runCatching {
            val cachedJson = prefs.getString(LiveSecretsConfig.PREF_KEY_CACHED_FEED_JSON, null)
                ?.takeIf { it.isNotBlank() }
                ?: return 0
            val entries = LiveSecretsFeedParser.parseFeed(cachedJson)
            applyEntriesToRuntime(entries)
            entries.size
        }.getOrDefault(0)
    }

    suspend fun syncFromRemote(
        prefs: SharedPreferences,
        feedUrl: String = LiveSecretsConfig.FEED_URL
    ): Boolean {
        return runCatching {
            val (body, entries) = withContext(Dispatchers.IO) {
                val sep = if ('?' in feedUrl) "&" else "?"
                val url = URL("$feedUrl${sep}t=${System.currentTimeMillis()}")
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = LiveSecretsConfig.CONNECT_TIMEOUT_MS
                    readTimeout = LiveSecretsConfig.READ_TIMEOUT_MS
                    useCaches = false
                    setRequestProperty("Cache-Control", "no-cache")
                    setRequestProperty("Accept", "application/json")
                }
                try {
                    val code = conn.responseCode
                    if (code !in 200..299) {
                        error("Unexpected HTTP status $code")
                    }
                    val rawBody = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                    val parsed = LiveSecretsFeedParser.parseFeed(rawBody)
                    rawBody to parsed
                } finally {
                    conn.disconnect()
                }
            }

            prefs.edit()
                .putString(LiveSecretsConfig.PREF_KEY_CACHED_FEED_JSON, body)
                .putLong(LiveSecretsConfig.PREF_KEY_LAST_SYNC_MILLIS, System.currentTimeMillis())
                .apply()

            withContext(Dispatchers.Main) {
                applyEntriesToRuntime(entries)
            }
            true
        }.getOrDefault(false)
    }
}

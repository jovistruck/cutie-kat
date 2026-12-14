package com.example.catgames.i18n

import android.content.Context
import androidx.compose.runtime.compositionLocalOf
import com.example.catgames.CatAccessory
import com.example.catgames.CatMood
import com.example.catgames.CatProfile
import com.example.catgames.CatTvAntic
import com.example.catgames.CatTvChannel
import com.example.catgames.CollectibleSticker
import com.example.catgames.ColorSwatch
import com.example.catgames.CutieKatProgression
import com.example.catgames.HouseRoom
import com.example.catgames.PetAction
import com.example.catgames.RareWorldEvent
import com.example.catgames.SeasonalTheme
import com.example.catgames.SecretCategory
import com.example.catgames.SecretDefinition
import com.example.catgames.SecretRarity
import com.example.catgames.SecretStatusFilter
import com.example.catgames.WorldWeather
import java.io.File
import java.text.DateFormat
import java.text.NumberFormat
import java.util.Date
import java.util.Locale

/**
 * All 18 languages supported by Furrballs.
 * Default language is strictly [ENGLISH] with automatic fallback when any translation is unavailable.
 */
enum class AppLanguage(
    val code: String,
    val nativeName: String,
    val englishName: String,
    val flag: String,
    val localeTag: String,
    val isRtl: Boolean = false
) {
    ENGLISH("en", "English", "English", "🇺🇸", "en-US", isRtl = false),
    CHINESE_SIMPLIFIED("zh-CN", "简体中文", "Chinese (Simplified)", "🇨🇳", "zh-CN", isRtl = false),
    HINDI("hi", "हिन्दी", "Hindi", "🇮🇳", "hi-IN", isRtl = false),
    SPANISH("es", "Español", "Spanish", "🇪🇸", "es-ES", isRtl = false),
    ARABIC("ar", "العربية", "Arabic", "🇸🇦", "ar-SA", isRtl = true),
    PORTUGUESE_BRAZIL("pt-BR", "Português (Brasil)", "Portuguese (Brazil)", "🇧🇷", "pt-BR", isRtl = false),
    RUSSIAN("ru", "Русский", "Russian", "🇷🇺", "ru-RU", isRtl = false),
    JAPANESE("ja", "日本語", "Japanese", "🇯🇵", "ja-JP", isRtl = false),
    KOREAN("ko", "한국어", "Korean", "🇰🇷", "ko-KR", isRtl = false),
    FRENCH("fr", "Français", "French", "🇫🇷", "fr-FR", isRtl = false),
    GERMAN("de", "Deutsch", "German", "🇩🇪", "de-DE", isRtl = false),
    INDONESIAN("id", "Bahasa Indonesia", "Indonesian", "🇮🇩", "id-ID", isRtl = false),
    TURKISH("tr", "Türkçe", "Turkish", "🇹🇷", "tr-TR", isRtl = false),
    VIETNAMESE("vi", "Tiếng Việt", "Vietnamese", "🇻🇳", "vi-VN", isRtl = false),
    THAI("th", "ไทย", "Thai", "🇹🇭", "th-TH", isRtl = false),
    ITALIAN("it", "Italiano", "Italian", "🇮🇹", "it-IT", isRtl = false),
    POLISH("pl", "Polski", "Polish", "🇵🇱", "pl-PL", isRtl = false),
    DUTCH("nl", "Nederlands", "Dutch", "🇳🇱", "nl-NL", isRtl = false);

    val locale: Locale
        get() = Locale.forLanguageTag(localeTag)

    companion object {
        val DEFAULT: AppLanguage = ENGLISH

        /**
         * Resolves a persisted language code cleanly, always falling back to [ENGLISH]
         * when null, blank, or unsupported.
         */
        fun fromCode(code: String?): AppLanguage {
            if (code.isNullOrBlank()) return DEFAULT
            val normalized = code.trim().replace('_', '-')
            return entries.firstOrNull { it.code.equals(normalized, ignoreCase = true) }
                ?: when (normalized.lowercase(Locale.ROOT).substringBefore('-')) {
                    "zh" -> CHINESE_SIMPLIFIED
                    "pt" -> PORTUGUESE_BRAZIL
                    "in", "id" -> INDONESIAN
                    else -> entries.firstOrNull {
                        it.code.substringBefore('-').equals(normalized.substringBefore('-'), ignoreCase = true)
                    } ?: DEFAULT
                }
        }
    }
}

enum class PluralCategory(val suffix: String) {
    ZERO("zero"),
    ONE("one"),
    TWO("two"),
    FEW("few"),
    MANY("many"),
    OTHER("other")
}

/**
 * CLDR plural category selection for integer counts across all 18 supported languages.
 */
fun pluralCategoryFor(language: AppLanguage, rawCount: Int): PluralCategory {
    val n = kotlin.math.abs(rawCount)
    val mod10 = n % 10
    val mod100 = n % 100
    return when (language) {
        AppLanguage.CHINESE_SIMPLIFIED,
        AppLanguage.JAPANESE,
        AppLanguage.KOREAN,
        AppLanguage.INDONESIAN,
        AppLanguage.TURKISH,
        AppLanguage.VIETNAMESE,
        AppLanguage.THAI -> PluralCategory.OTHER

        AppLanguage.ENGLISH,
        AppLanguage.GERMAN,
        AppLanguage.SPANISH,
        AppLanguage.ITALIAN,
        AppLanguage.DUTCH -> if (n == 1) PluralCategory.ONE else PluralCategory.OTHER

        AppLanguage.HINDI,
        AppLanguage.FRENCH,
        AppLanguage.PORTUGUESE_BRAZIL -> if (n == 0 || n == 1) PluralCategory.ONE else PluralCategory.OTHER

        AppLanguage.RUSSIAN -> when {
            mod10 == 1 && mod100 != 11 -> PluralCategory.ONE
            mod10 in 2..4 && mod100 !in 12..14 -> PluralCategory.FEW
            mod10 == 0 || mod10 in 5..9 || mod100 in 11..14 -> PluralCategory.MANY
            else -> PluralCategory.OTHER
        }

        AppLanguage.POLISH -> when {
            n == 1 -> PluralCategory.ONE
            mod10 in 2..4 && mod100 !in 12..14 -> PluralCategory.FEW
            else -> PluralCategory.MANY
        }

        AppLanguage.ARABIC -> when {
            n == 0 -> PluralCategory.ZERO
            n == 1 -> PluralCategory.ONE
            n == 2 -> PluralCategory.TWO
            mod100 in 3..10 -> PluralCategory.FEW
            mod100 in 11..99 -> PluralCategory.MANY
            else -> PluralCategory.OTHER
        }
    }
}

/**
 * Pure-Kotlin flat JSON object parser (`{"key": "value", ...}`) that works identically on Android
 * and in plain JVM unit tests without depending on Android's mocked `org.json.JSONObject`.
 */
fun parseFlatJsonStringMap(raw: String): Map<String, String> {
    val text = raw.removePrefix("\uFEFF")
    val result = LinkedHashMap<String, String>()
    var i = 0
    val n = text.length

    fun skipWhitespace() {
        while (i < n && text[i].isWhitespace()) i++
    }

    fun readJsonString(): String {
        if (i >= n || text[i] != '"') {
            throw IllegalArgumentException("Expected '\"' at index $i")
        }
        i++ // consume opening quote
        val sb = StringBuilder()
        while (i < n) {
            val ch = text[i++]
            when (ch) {
                '"' -> return sb.toString()
                '\\' -> {
                    if (i >= n) throw IllegalArgumentException("Unterminated escape at end of JSON")
                    when (val esc = text[i++]) {
                        '"' -> sb.append('"')
                        '\\' -> sb.append('\\')
                        '/' -> sb.append('/')
                        'b' -> sb.append('\b')
                        'f' -> sb.append('\u000C')
                        'n' -> sb.append('\n')
                        'r' -> sb.append('\r')
                        't' -> sb.append('\t')
                        'u' -> {
                            if (i + 4 > n) throw IllegalArgumentException("Invalid \\u escape at $i")
                            val hex = text.substring(i, i + 4)
                            sb.append(hex.toInt(16).toChar())
                            i += 4
                        }
                        else -> throw IllegalArgumentException("Unknown escape '\\$esc' at index ${i - 1}")
                    }
                }
                else -> sb.append(ch)
            }
        }
        throw IllegalArgumentException("Unterminated JSON string literal")
    }

    skipWhitespace()
    if (i >= n || text[i] != '{') {
        throw IllegalArgumentException("Expected '{' at start of JSON object")
    }
    i++
    skipWhitespace()
    if (i < n && text[i] == '}') {
        i++
        return result
    }

    while (i < n) {
        skipWhitespace()
        val key = readJsonString()
        skipWhitespace()
        if (i >= n || text[i] != ':') {
            throw IllegalArgumentException("Expected ':' after key '$key' at index $i")
        }
        i++
        skipWhitespace()
        val value = readJsonString()
        result[key] = value
        skipWhitespace()
        if (i >= n) break
        when (text[i]) {
            ',' -> {
                i++
                skipWhitespace()
            }
            '}' -> {
                i++
                break
            }
            else -> throw IllegalArgumentException("Expected ',' or '}' after entry '$key' at index $i")
        }
    }
    return result
}

/**
 * Loads and caches external JSON translation bundles from `assets/i18n/<code>.json` (Android)
 * or from disk during JVM verification tests.
 */
object LocalizationRepository {
    private val cache = HashMap<String, Map<String, String>>()
    private val dynamicOverrides = HashMap<String, Map<String, String>>()

    @Synchronized
    fun clearCache() {
        cache.clear()
    }

    @Synchronized
    fun setDynamicOverrides(overridesByLang: Map<String, Map<String, String>>) {
        dynamicOverrides.clear()
        overridesByLang.forEach { (langCode, map) ->
            if (map.isNotEmpty()) {
                dynamicOverrides[langCode] = HashMap(map)
            }
        }
        cache.clear()
    }

    @Synchronized
    fun clearDynamicOverrides() {
        dynamicOverrides.clear()
        cache.clear()
    }

    @Synchronized
    fun getEntriesFor(language: AppLanguage, context: Context? = null): Map<String, String> {
        cache[language.code]?.let { return it }
        val base = loadRawMap(language, context)
        val overrides = dynamicOverrides[language.code]
        val loaded = if (overrides.isNullOrEmpty()) {
            base
        } else {
            LinkedHashMap(base).apply { putAll(overrides) }
        }
        cache[language.code] = loaded
        return loaded
    }

    fun getStrings(language: AppLanguage, context: Context? = null): LocalizedStrings {
        val fallbackMap = getEntriesFor(AppLanguage.ENGLISH, context)
        val activeMap = if (language == AppLanguage.ENGLISH) {
            fallbackMap
        } else {
            getEntriesFor(language, context)
        }
        return LocalizedStrings(
            language = language,
            entries = activeMap,
            fallbackEntries = fallbackMap
        )
    }

    private fun loadRawMap(language: AppLanguage, context: Context?): Map<String, String> {
        val fileName = "${language.code}.json"
        if (context != null) {
            runCatching {
                context.assets.open("i18n/$fileName").bufferedReader(Charsets.UTF_8).use { reader ->
                    return parseFlatJsonStringMap(reader.readText())
                }
            }
        }
        val candidateDirs = listOf(
            "app/src/main/assets/i18n",
            "src/main/assets/i18n",
            "../app/src/main/assets/i18n"
        )
        for (dir in candidateDirs) {
            val file = File(dir, fileName)
            if (file.isFile) {
                return parseFlatJsonStringMap(file.readText(Charsets.UTF_8))
            }
        }
        return emptyMap()
    }
}

/**
 * Runtime translation accessor with guaranteed English fallback, placeholder formatting,
 * CLDR pluralisation, and cultural number/date formatting.
 */
class LocalizedStrings(
    val language: AppLanguage,
    private val entries: Map<String, String>,
    private val fallbackEntries: Map<String, String> = entries
) {
    val isRtl: Boolean
        get() = language.isRtl

    operator fun get(key: String): String {
        val candidate = entries[key]
        if (!candidate.isNullOrBlank()) return candidate
        val fallback = fallbackEntries[key]
        if (!fallback.isNullOrBlank()) return fallback
        return key
    }

    fun getOrNull(key: String): String? {
        val candidate = entries[key]
        if (!candidate.isNullOrBlank()) return candidate
        return fallbackEntries[key]?.takeIf { it.isNotBlank() }
    }

    fun format(key: String, vararg args: Pair<String, Any>): String {
        var resolved = get(key)
        for ((name, value) in args) {
            resolved = resolved.replace("{$name}", value.toString())
        }
        return resolved
    }

    fun plural(baseKey: String, count: Int, vararg args: Pair<String, Any>): String {
        val category = pluralCategoryFor(language, count)
        val exactKey = "$baseKey.${category.suffix}"
        val otherKey = "$baseKey.other"
        val template = entries[exactKey]?.takeIf { it.isNotBlank() }
            ?: entries[otherKey]?.takeIf { it.isNotBlank() }
            ?: fallbackEntries[exactKey]?.takeIf { it.isNotBlank() }
            ?: fallbackEntries[otherKey]?.takeIf { it.isNotBlank() }
            ?: baseKey
        var resolved = template.replace("{count}", formatNumber(count))
        for ((name, value) in args) {
            resolved = resolved.replace("{$name}", value.toString())
        }
        return resolved
    }

    fun formatNumber(value: Int): String = NumberFormat.getIntegerInstance(language.locale).format(value)

    fun formatPercent(percent: Int): String {
        val num = NumberFormat.getIntegerInstance(language.locale).format(percent)
        return "$num%"
    }

    fun formatDateTime(epochMillis: Long): String {
        val formatter = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT, language.locale)
        return formatter.format(Date(epochMillis))
    }

    // ---- Domain Translation Helpers ----

    fun roomKey(room: HouseRoom): String = when (room) {
        HouseRoom.LIVING_ROOM -> "living_room"
        HouseRoom.SUNNY_BEDROOM -> "sunny_bedroom"
        HouseRoom.GARDEN_SUNROOM -> "garden_sunroom"
        HouseRoom.ROYAL_CASTLE -> "royal_castle"
        HouseRoom.OUTDOOR_CATIO -> "outdoor_catio"
    }

    fun roomTitle(room: HouseRoom): String = get("room.${roomKey(room)}.title")
    fun roomSubtitle(room: HouseRoom): String = get("room.${roomKey(room)}.subtitle")
    fun roomPurpose(room: HouseRoom): String = get("room.${roomKey(room)}.purpose")
    fun roomSalon(room: HouseRoom): String = get("room.${roomKey(room)}.salon")

    fun spotTitle(englishSpotTitle: String): String {
        val key = when (englishSpotTitle) {
            "Plush Sofa" -> "spot.plush_sofa"
            "Shoji Cupboard" -> "spot.shoji_cupboard"
            "Patchwork Quilt" -> "spot.patchwork_quilt"
            "Hinoki Cabinet" -> "spot.hinoki_cabinet"
            "Monstera Plant" -> "spot.monstera_plant"
            "Wicker Bench" -> "spot.wicker_bench"
            "Royal Throne" -> "spot.royal_throne"
            "Left Velvet Drape" -> "spot.left_velvet_drape"
            "Right Velvet Drape" -> "spot.right_velvet_drape"
            "Cedar Cat Shelter" -> "spot.cedar_cat_shelter"
            "Garden Shrub Planter" -> "spot.garden_shrub_planter"
            else -> return englishSpotTitle
        }
        return get(key)
    }

    fun catSubtitle(profile: CatProfile): String = get("cat.${profile.id}.subtitle")

    fun swatchName(swatch: ColorSwatch): String = get("swatch.${swatch.id}")
    fun swatchShortName(swatch: ColorSwatch): String = swatchName(swatch).substringBefore(" ")

    fun moodTitle(mood: CatMood): String = get("mood.${mood.name.lowercase(Locale.ROOT)}.title")
    fun moodHint(mood: CatMood): String = get("mood.${mood.name.lowercase(Locale.ROOT)}.hint")

    fun weatherTitle(weather: WorldWeather): String = get("weather.${weather.name.lowercase(Locale.ROOT)}.title")
    fun weatherHint(weather: WorldWeather): String = get("weather.${weather.name.lowercase(Locale.ROOT)}.hint")

    fun seasonTitle(season: SeasonalTheme): String = get("season.${season.id}")

    fun bondTitle(level: Int): String {
        val idx = CutieKatProgression.bondTitleIndexForLevel(level)
        return get("bond.title.$idx")
    }

    fun rareEventTitle(event: RareWorldEvent): String = get("rare.${event.id}.title")
    fun rareEventBanner(event: RareWorldEvent): String = get("rare.${event.id}.banner")

    fun accessoryTitle(acc: CatAccessory): String = get("acc.${acc.id}.title")
    fun accessorySubtitle(acc: CatAccessory): String = get("acc.${acc.id}.subtitle")

    fun stickerTitle(sticker: CollectibleSticker): String = get("sticker.${sticker.id}")

    fun tvChannelTitle(channel: CatTvChannel): String = get("tv.channel.${channel.channelNum}")
    fun tvAnticTitle(antic: CatTvAntic): String = get("tv.antic.${antic.name.lowercase(Locale.ROOT)}")

    fun actionTitle(action: PetAction): String = get("action.${action.name.lowercase(Locale.ROOT)}.title")
    fun actionBusyLabel(action: PetAction): String {
        val key = "action.${action.name.lowercase(Locale.ROOT)}.busy"
        return getOrNull(key) ?: actionTitle(action)
    }

    fun rarityLabel(rarity: SecretRarity): String = get("rarity.${rarity.name.lowercase(Locale.ROOT)}")
    fun rarityRevealHeader(rarity: SecretRarity): String = get("reveal.header.${rarity.name.lowercase(Locale.ROOT)}")

    fun categoryLabel(cat: SecretCategory): String = get("category.${cat.name.lowercase(Locale.ROOT)}.label")
    fun categoryShortLabel(cat: SecretCategory): String = get("category.${cat.name.lowercase(Locale.ROOT)}.short")

    fun statusFilterLabel(filter: SecretStatusFilter): String = get("filter.${filter.name.lowercase(Locale.ROOT)}")

    fun secretTitle(secret: SecretDefinition): String =
        getOrNull("secret.${secret.id}.title") ?: secret.title

    fun secretDescription(secret: SecretDefinition): String =
        getOrNull("secret.${secret.id}.desc") ?: secret.description
    fun secretBonusReward(secret: SecretDefinition): String? {
        if (secret.bonusRewardLabel == null) return null
        return getOrNull("secret.${secret.id}.bonus") ?: secret.bonusRewardLabel
    }
}

val LocalStrings = compositionLocalOf {
    LocalizedStrings(
        language = AppLanguage.DEFAULT,
        entries = emptyMap(),
        fallbackEntries = emptyMap()
    )
}

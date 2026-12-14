package com.example.catgames

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.catgames.i18n.AppLanguage
import com.example.catgames.i18n.LanguageSelectionDialog
import com.example.catgames.i18n.LocalStrings
import com.example.catgames.i18n.LocalizationRepository
import com.example.catgames.ui.components.AppIcons
import com.example.catgames.ui.components.ModernModeCardButton
import com.example.catgames.ui.components.ModernTopPillButton
import com.example.catgames.ui.components.stripUiEmojis
import com.example.catgames.ui.theme.CatBrownText
import com.example.catgames.ui.theme.CatGamesTheme
import com.example.catgames.ui.theme.CatOrange
import com.example.catgames.ui.theme.CatOrangeDark
import com.example.catgames.ui.theme.CatSurface
import com.example.catgames.ui.theme.GhibliGold
import com.example.catgames.ui.theme.GhibliMatchaSoft
import com.example.catgames.ui.theme.GhibliSakuraSoft
import com.example.catgames.ui.theme.GhibliWalnut
import com.example.catgames.ui.theme.GhibliWashi
import com.example.catgames.ui.theme.LocalSeasonalPalette
import com.example.catgames.ui.theme.LocalSeasonalTheme
import com.example.catgames.ui.theme.MutedSlateText
import com.example.catgames.ui.theme.ShellBorder
import com.example.catgames.ui.theme.StrongBorder
import com.example.catgames.ui.theme.WarmAmberSoft
import kotlinx.coroutines.delay
import java.util.Calendar
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

private const val PREFS_NAME = "cutie_kat_prefs"
private const val KEY_CAT_NAME = "cat_name"
private const val KEY_CAT_NICKNAME = "cat_nickname"
private const val KEY_PRIMARY_COLOR = "primary_color_argb"
private const val KEY_SECONDARY_COLOR = "secondary_color_argb"
private const val KEY_EYE_COLOR = "eye_color_argb"
private const val KEY_RIGHT_EYE_COLOR = "right_eye_color_argb"
private const val KEY_PROP_COLOR = "prop_color_argb"
private const val KEY_BED_COLOR = "bedroom_bed_color_argb"
private const val KEY_SELECTED_ROOM = "selected_room"
private const val KEY_PAW_COINS = "paw_coins"
private const val KEY_UNLOCKED_IDS = "unlocked_ids"
private const val KEY_SOUND_ENABLED = "sound_enabled"
private const val KEY_AFFECTION_XP = "affection_xp"
private const val KEY_EQUIPPED_ACCESSORY = "equipped_accessory"
private const val KEY_DISCOVERED_SECRETS = "discovered_secrets"
private const val KEY_DISCOVERED_SECRET_DATES = "discovered_secret_dates"
private const val KEY_SECRET_TRACKER_STATE = "secret_tracker_state"
private const val KEY_COLLECTED_STICKERS = "collected_stickers"
private const val KEY_VISITED_ROOMS = "visited_rooms"
private const val KEY_TOY_COUNTS = "toy_usage_counts"
private const val KEY_APP_LANGUAGE = "app_language_code"
private const val KEY_HAS_CHOSEN_LANGUAGE = "has_chosen_language"

enum class AppMode {
    HOME,
    PET,
    TV
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        CatSoundEngine.init(applicationContext)
        val startupPrefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        SeasonalThemeManager.initializeFromPrefs(startupPrefs)
        enableEdgeToEdge()
        setContent {
            CatGamesTheme(seasonalTheme = SeasonalThemeManager.activeTheme) {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = MaterialTheme.colorScheme.background
                ) { innerPadding ->
                    CatGamesApp(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        CatSoundEngine.resumeAmbience()
    }

    override fun onStop() {
        super.onStop()
        CatSoundEngine.stopAll()
    }
}

private data class LevelUpNotice(
    val level: Int,
    val bonusCoins: Int,
    val triggerId: Long
)

@Composable
fun CatGamesApp(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val prefs = remember(context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    remember(prefs) {
        LiveSecretsSyncManager.loadCachedIntoCatalog(prefs)
        SeasonalThemeManager.initializeFromPrefs(prefs)
    }
    val secretsCatalogVersion = SecretCatalog.catalogVersion
    val activeSeason = SeasonalThemeManager.activeTheme

    var currentMode by rememberSaveable { mutableStateOf(AppMode.HOME) }

    // Language state: defaults strictly to English, persists across sessions, and offers first-launch picker!
    var appLanguage by remember {
        mutableStateOf(
            AppLanguage.fromCode(prefs.getString(KEY_APP_LANGUAGE, AppLanguage.DEFAULT.code))
        )
    }
    var hasChosenLanguage by remember {
        mutableStateOf(prefs.getBoolean(KEY_HAS_CHOSEN_LANGUAGE, false))
    }
    var showHomeLanguageDialog by rememberSaveable { mutableStateOf(false) }
    var pendingJournalTab by rememberSaveable { mutableStateOf<Int?>(null) }

    val selectLanguage: (AppLanguage) -> Unit = { lang ->
        appLanguage = lang
        prefs.edit().putString(KEY_APP_LANGUAGE, lang.code).apply()
    }
    val localizedStrings = remember(appLanguage, secretsCatalogVersion) {
        LocalizationRepository.getStrings(appLanguage, context)
    }
    val layoutDirection = if (appLanguage.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    // Load saved Cat Type, Room, Sound, Coins & Unlockables from SharedPreferences so closing the app preserves everything!
    val defaultSunny = CatCustomizationCatalog.catProfiles.first()
    val savedCatName = remember {
        prefs.getString(KEY_CAT_NAME, defaultSunny.name) ?: defaultSunny.name
    }
    val matchedProfile = remember(savedCatName) {
        CatCustomizationCatalog.catProfiles.find { it.name == savedCatName } ?: defaultSunny
    }

    var catName by remember { mutableStateOf(savedCatName) }
    var primaryColor by remember {
        mutableStateOf(
            Color(prefs.getInt(KEY_PRIMARY_COLOR, matchedProfile.defaultPrimary.toArgb()))
        )
    }
    var secondaryColor by remember {
        mutableStateOf(
            Color(prefs.getInt(KEY_SECONDARY_COLOR, matchedProfile.defaultSecondary.toArgb()))
        )
    }
    var eyeColor by remember {
        mutableStateOf(
            Color(prefs.getInt(KEY_EYE_COLOR, matchedProfile.eyeColor.toArgb()))
        )
    }
    var rightEyeColor by remember {
        mutableStateOf(
            Color(prefs.getInt(KEY_RIGHT_EYE_COLOR, matchedProfile.rightEyeColor.toArgb()))
        )
    }
    var propColor by remember {
        mutableStateOf(
            Color(prefs.getInt(KEY_PROP_COLOR, Color(0xFFE91E63).toArgb()))
        )
    }
    var bedColor by remember {
        mutableStateOf(
            Color(prefs.getInt(KEY_BED_COLOR, CatCustomizationCatalog.DEFAULT_BED_COLOR.toArgb()))
        )
    }
    var selectedRoom by remember {
        val savedRoomName = prefs.getString(KEY_SELECTED_ROOM, HouseRoom.LIVING_ROOM.name)
        val room = HouseRoom.entries.find { it.name == savedRoomName } ?: HouseRoom.LIVING_ROOM
        mutableStateOf(room)
    }
    var pawCoins by remember {
        mutableIntStateOf(prefs.getInt(KEY_PAW_COINS, 60))
    }
    var unlockedIds by remember {
        val savedSet = prefs.getStringSet(KEY_UNLOCKED_IDS, emptySet())?.toSet() ?: emptySet()
        mutableStateOf(savedSet)
    }
    var isSoundEnabled by remember {
        mutableStateOf(prefs.getBoolean(KEY_SOUND_ENABLED, true))
    }
    var affectionXp by remember {
        mutableIntStateOf(prefs.getInt(KEY_AFFECTION_XP, 0))
    }
    var catNickname by remember {
        mutableStateOf(prefs.getString(KEY_CAT_NICKNAME, "") ?: "")
    }
    var equippedAccessory by remember {
        val savedId = prefs.getString(KEY_EQUIPPED_ACCESSORY, CatAccessory.NONE.id)
        val acc = CatAccessory.entries.find { it.id == savedId } ?: CatAccessory.NONE
        mutableStateOf(acc)
    }
    val migrateLegacySecretId: (String) -> String = remember {
        { id ->
            when (id) {
                "secret_first_meow" -> SecretIds.GL_HELLO_MEOW
                "secret_bubble_bath" -> SecretIds.GL_SQUEAKY_CLEAN
                "secret_lap_nap" -> SecretIds.GL_LAP_NAPPER
                "secret_cat_gift" -> SecretIds.GL_HEARTFELT_GIFT
                "secret_sleep_dream" -> SecretIds.BR_DREAM_CHASER
                "secret_hide_seek" -> SecretIds.GL_HIDE_SEEK_PRO
                "secret_all_rooms" -> SecretIds.GL_YANAKA_EXPLORER
                "secret_nickname_bond" -> SecretIds.GL_HEARTS_TRUE_NAME
                "secret_favorite_toy" -> SecretIds.GL_CHERISHED_FAVORITE
                "secret_rain_drops" -> SecretIds.GS_WATER_DROP_HUNTER
                "secret_king_cutie" -> SecretIds.CP_CROWN_OF_CUTIE_KAT
                "secret_night_owl" -> SecretIds.BR_NIGHT_OWL
                "secret_catio_pipe" -> SecretIds.OC_SKYWAY_STROLLER
                "secret_wait_pounce" -> SecretIds.GS_POLLINATOR_PATROL
                "secret_tail_moonwalk" -> SecretIds.GL_TAIL_MOONWALK
                "secret_full_moon_zoomies" -> SecretIds.GL_MOONLIGHT_ZOOMIES
                "secret_royal_tea" -> SecretIds.LR_KING_OF_LIVING_ROOM
                "secret_galaxy_dreamer" -> SecretIds.BR_STAR_GAZER
                "secret_ghost_mouse" -> SecretIds.GL_SPIRIT_MOUSE
                "secret_golden_butterfly" -> SecretIds.GS_GOLDEN_BUTTERFLY
                "secret_spirit_soulmate" -> SecretIds.GL_SPIRIT_OF_CAT_CITY
                "secret_prismatic_miracle" -> SecretIds.GL_PRISMATIC_MIRACLE
                else -> id
            }
        }
    }
    var discoveredSecrets by remember {
        val raw = prefs.getStringSet(KEY_DISCOVERED_SECRETS, emptySet())?.toSet() ?: emptySet()
        val migrated = raw.mapNotNull { id ->
            val mapped = migrateLegacySecretId(id)
            if (SecretCatalog.byId(mapped) != null || mapped.startsWith("live_")) mapped else null
        }.toSet()
        mutableStateOf(migrated)
    }
    var discoveredSecretRecords by remember {
        val raw = prefs.getStringSet(KEY_DISCOVERED_SECRET_DATES, emptySet()) ?: emptySet()
        val parsed = raw.mapNotNull { entry ->
            SecretDiscoveryRecord.decode(entry)?.let { rec ->
                val mappedId = migrateLegacySecretId(rec.secretId)
                if (SecretCatalog.byId(mappedId) != null || mappedId.startsWith("live_")) {
                    mappedId to rec.copy(secretId = mappedId)
                } else null
            }
        }.toMap()
        mutableStateOf(parsed)
    }
    var secretTrackerState by remember {
        val raw = prefs.getStringSet(KEY_SECRET_TRACKER_STATE, emptySet()) ?: emptySet()
        val map = raw.mapNotNull { entry ->
            val parts = entry.split("=", limit = 2)
            if (parts.size == 2) parts[0] to parts[1] else null
        }.toMap()
        mutableStateOf(SecretTrackerState.decodeFromPrefsMap(map))
    }
    var collectedStickers by remember {
        val set = prefs.getStringSet(KEY_COLLECTED_STICKERS, emptySet())?.toSet() ?: emptySet()
        mutableStateOf(set)
    }
    var visitedRooms by remember {
        val set = prefs.getStringSet(KEY_VISITED_ROOMS, setOf(selectedRoom.name))?.toSet()
            ?: setOf(selectedRoom.name)
        mutableStateOf(set)
    }
    var toyUsageCounts by remember {
        val raw = prefs.getStringSet(KEY_TOY_COUNTS, emptySet()) ?: emptySet()
        val parsed = raw.mapNotNull { entry ->
            val parts = entry.split(":")
            if (parts.size == 2) parts[0] to (parts[1].toIntOrNull() ?: 0) else null
        }.toMap()
        mutableStateOf(parsed)
    }

    val dayOfYear = rememberSaveable { Calendar.getInstance().get(Calendar.DAY_OF_YEAR) }
    val sessionSeed = rememberSaveable { Random.nextInt(1, 999) }
    var activeMoodName by rememberSaveable {
        mutableStateOf(CutieKatProgression.sessionMood(dayOfYear, sessionSeed).name)
    }
    val sessionMood = remember(activeMoodName) {
        CatMood.entries.firstOrNull { it.name == activeMoodName } ?: CatMood.HAPPY
    }
    val onMoodChanged: (CatMood) -> Unit = remember {
        { nextMood -> activeMoodName = nextMood.name }
    }
    val dailyFavoriteRoom = remember(dayOfYear) {
        CutieKatProgression.dailyFavoriteRoom(dayOfYear)
    }
    var levelUpNotice by remember { mutableStateOf<LevelUpNotice?>(null) }
    LaunchedEffect(levelUpNotice?.triggerId) {
        if (levelUpNotice != null) {
            delay(3_600L)
            levelUpNotice = null
        }
    }

    LaunchedEffect(isSoundEnabled) {
        CatSoundEngine.setSoundEnabled(isSoundEnabled)
    }

    LaunchedEffect(currentMode, isSoundEnabled, activeSeason) {
        if (isSoundEnabled && currentMode != AppMode.PET) {
            CatSoundEngine.updateAmbience(
                room = null,
                weather = WorldWeather.SUNNY_BREEZE,
                isNight = false,
                isSleeping = false,
                season = activeSeason
            )
        }
    }

    LaunchedEffect(prefs) {
        while (true) {
            val prevSeason = SeasonalThemeManager.activeTheme
            SeasonalThemeManager.syncFromRemote(prefs)
            if (SeasonalThemeManager.activeTheme != prevSeason && isSoundEnabled) {
                CatSoundEngine.playSeasonTransitionChime(SeasonalThemeManager.activeTheme)
            }
            delay(SeasonalThemeConfig.POLL_INTERVAL_MS)
        }
    }

    LaunchedEffect(prefs) {
        while (true) {
            delay(SeasonalThemeConfig.SCHEDULE_RECHECK_INTERVAL_MS)
            if (SeasonalThemeManager.recheckCachedSchedule(prefs) && isSoundEnabled) {
                CatSoundEngine.playSeasonTransitionChime(SeasonalThemeManager.activeTheme)
            }
        }
    }

    LaunchedEffect(prefs) {
        while (true) {
            LiveSecretsSyncManager.syncFromRemote(prefs)
            delay(LiveSecretsConfig.POLL_INTERVAL_MS)
        }
    }

    val earnPawCoins: (Int) -> Unit = remember(prefs) {
        { delta ->
            val clamped = (pawCoins + delta).coerceAtLeast(0)
            pawCoins = clamped
            prefs.edit().putInt(KEY_PAW_COINS, clamped).apply()
        }
    }

    val addAffectionXp: (Int) -> Unit = remember(prefs) {
        { delta ->
            val prevLevel = CutieKatProgression.bondLevelFromXp(affectionXp)
            val next = (affectionXp + delta).coerceAtLeast(0)
            val nextLevel = CutieKatProgression.bondLevelFromXp(next)
            affectionXp = next
            val editor = prefs.edit().putInt(KEY_AFFECTION_XP, next)
            if (nextLevel > prevLevel) {
                val bonusCoins = ((prevLevel + 1)..nextLevel).sumOf {
                    CutieKatProgression.levelUpCoinBonus(it)
                }
                val updatedCoins = (pawCoins + bonusCoins).coerceAtLeast(0)
                pawCoins = updatedCoins
                editor.putInt(KEY_PAW_COINS, updatedCoins)
                CatSoundEngine.playMilestoneChime()
                levelUpNotice = LevelUpNotice(
                    level = nextLevel,
                    bonusCoins = bonusCoins,
                    triggerId = System.nanoTime()
                )
            }
            editor.apply()
        }
    }

    val updateSecretTrackerState: (SecretTrackerState) -> Unit = remember(prefs) {
        { nextTracker ->
            secretTrackerState = nextTracker
            val encoded = nextTracker.encodeToPrefsMap().entries.mapTo(HashSet()) { "${it.key}=${it.value}" }
            prefs.edit().putStringSet(KEY_SECRET_TRACKER_STATE, encoded).apply()
        }
    }

    val recordDiscovery: (SecretDefinition) -> Boolean = remember(prefs) {
        { secret ->
            if (discoveredSecrets.contains(secret.id)) {
                false
            } else {
                val next = discoveredSecrets + secret.id
                val record = SecretDiscoveryRecord.create(secret.id)
                val nextRecords = discoveredSecretRecords + (secret.id to record)
                discoveredSecrets = next
                discoveredSecretRecords = nextRecords
                val prevLevel = CutieKatProgression.bondLevelFromXp(affectionXp)
                val nextXp = affectionXp + secret.rewardAffection
                val nextLevel = CutieKatProgression.bondLevelFromXp(nextXp)
                val levelUpBonusCoins = if (nextLevel > prevLevel) {
                    ((prevLevel + 1)..nextLevel).sumOf { CutieKatProgression.levelUpCoinBonus(it) }
                } else {
                    0
                }
                val nextCoins = pawCoins + secret.rewardCoins + levelUpBonusCoins
                affectionXp = nextXp
                pawCoins = nextCoins
                if (nextLevel > prevLevel) {
                    CatSoundEngine.playMilestoneChime()
                    levelUpNotice = LevelUpNotice(
                        level = nextLevel,
                        bonusCoins = levelUpBonusCoins,
                        triggerId = System.nanoTime()
                    )
                }
                val editor = prefs.edit()
                    .putStringSet(KEY_DISCOVERED_SECRETS, HashSet(next))
                    .putStringSet(
                        KEY_DISCOVERED_SECRET_DATES,
                        nextRecords.values.mapTo(HashSet()) { it.encode() }
                    )
                    .putInt(KEY_AFFECTION_XP, nextXp)
                    .putInt(KEY_PAW_COINS, nextCoins)
                // Immediately award any bonus sticker or outfit unlocked by this secret!
                secret.bonusSticker?.let { stk ->
                    if (!collectedStickers.contains(stk.id)) {
                        val nextStickers = collectedStickers + stk.id
                        collectedStickers = nextStickers
                        editor.putStringSet(KEY_COLLECTED_STICKERS, HashSet(nextStickers))
                    }
                }
                secret.bonusAccessory?.let { acc ->
                    val nextUnlocked = unlockedIds + acc.id
                    unlockedIds = nextUnlocked
                    equippedAccessory = acc
                    editor.putStringSet(KEY_UNLOCKED_IDS, HashSet(nextUnlocked))
                    editor.putString(KEY_EQUIPPED_ACCESSORY, acc.id)
                }
                editor.apply()
                true
            }
        }
    }

    val collectSticker: (CollectibleSticker) -> Boolean = remember(prefs) {
        { sticker ->
            if (collectedStickers.contains(sticker.id)) {
                false
            } else {
                val next = collectedStickers + sticker.id
                collectedStickers = next
                prefs.edit().putStringSet(KEY_COLLECTED_STICKERS, HashSet(next)).apply()
                CatSoundEngine.playCollectableUnlockChime()
                true
            }
        }
    }

    val recordToyPlay: (PetAction) -> Unit = remember(prefs) {
        { action ->
            if (action.isTapBehavior) {
                val nextMap = toyUsageCounts.toMutableMap()
                nextMap[action.name] = (nextMap[action.name] ?: 0) + 1
                toyUsageCounts = nextMap
                val encoded = nextMap.entries.mapTo(HashSet()) { "${it.key}:${it.value}" }
                prefs.edit().putStringSet(KEY_TOY_COUNTS, encoded).apply()
            }
        }
    }

    val updateNickname: (String) -> Unit = remember(prefs) {
        { name ->
            val trimmed = name.trim().take(18)
            catNickname = trimmed
            prefs.edit().putString(KEY_CAT_NICKNAME, trimmed).apply()
        }
    }

    val selectAccessory: (CatAccessory) -> Unit = remember(prefs) {
        { acc ->
            equippedAccessory = acc
            prefs.edit().putString(KEY_EQUIPPED_ACCESSORY, acc.id).apply()
        }
    }

    val toggleSound: () -> Unit = remember(prefs) {
        {
            val next = !isSoundEnabled
            isSoundEnabled = next
            prefs.edit().putBoolean(KEY_SOUND_ENABLED, next).apply()
            CatSoundEngine.setSoundEnabled(next)
            if (next) {
                CatSoundEngine.playSoftPop()
            }
        }
    }

    val unlockItem: (String, Int) -> Boolean = remember(prefs) {
        { id, cost ->
            if (unlockedIds.contains(id)) {
                true
            } else if (pawCoins >= cost) {
                val nextCoins = pawCoins - cost
                val nextUnlocked = unlockedIds + id
                pawCoins = nextCoins
                unlockedIds = nextUnlocked
                prefs.edit()
                    .putInt(KEY_PAW_COINS, nextCoins)
                    .putStringSet(KEY_UNLOCKED_IDS, HashSet(nextUnlocked))
                    .apply()
                true
            } else {
                false
            }
        }
    }

    val selectCatProfile: (CatProfile) -> Unit = remember(prefs) {
        { profile ->
            catName = profile.name
            primaryColor = profile.defaultPrimary
            secondaryColor = profile.defaultSecondary
            eyeColor = profile.eyeColor
            rightEyeColor = profile.rightEyeColor
            prefs.edit()
                .putString(KEY_CAT_NAME, profile.name)
                .putInt(KEY_PRIMARY_COLOR, profile.defaultPrimary.toArgb())
                .putInt(KEY_SECONDARY_COLOR, profile.defaultSecondary.toArgb())
                .putInt(KEY_EYE_COLOR, profile.eyeColor.toArgb())
                .putInt(KEY_RIGHT_EYE_COLOR, profile.rightEyeColor.toArgb())
                .apply()
        }
    }

    BackHandler(enabled = currentMode != AppMode.HOME) {
        currentMode = AppMode.HOME
    }

    CompositionLocalProvider(
        LocalStrings provides localizedStrings,
        LocalLayoutDirection provides layoutDirection
    ) {
    Box(modifier = modifier.fillMaxSize()) {
    Crossfade(
        targetState = currentMode,
        modifier = Modifier.fillMaxSize(),
        label = "modeCrossfade"
    ) { mode ->
        when (mode) {
            AppMode.HOME -> HomeScreen(
                catName = catName,
                catNickname = catNickname,
                primaryColor = primaryColor,
                secondaryColor = secondaryColor,
                eyeColor = eyeColor,
                rightEyeColor = rightEyeColor,
                equippedAccessory = equippedAccessory,
                affectionXp = affectionXp,
                sessionMood = sessionMood,
                dailyFavoriteRoom = dailyFavoriteRoom,
                discoveredCount = discoveredSecrets.size,
                pawCoins = pawCoins,
                unlockedIds = unlockedIds,
                isSoundEnabled = isSoundEnabled,
                appLanguage = appLanguage,
                onOpenLanguagePicker = { showHomeLanguageDialog = true },
                onOpenJournalTab = { tab ->
                    pendingJournalTab = tab
                    currentMode = AppMode.PET
                },
                onToggleSound = toggleSound,
                onUnlockItem = unlockItem,
                onSelectCatProfile = selectCatProfile,
                onSelectMode = { selected -> currentMode = selected }
            )

            AppMode.PET -> PetModeScreen(
                catName = catName,
                catNickname = catNickname,
                primaryColor = primaryColor,
                secondaryColor = secondaryColor,
                eyeColor = eyeColor,
                rightEyeColor = rightEyeColor,
                equippedAccessory = equippedAccessory,
                propColor = propColor,
                bedColor = bedColor,
                selectedRoom = selectedRoom,
                dailyFavoriteRoom = dailyFavoriteRoom,
                sessionMood = sessionMood,
                onMoodChanged = onMoodChanged,
                initialJournalTabToOpen = pendingJournalTab,
                onConsumedInitialJournalTab = { pendingJournalTab = null },
                affectionXp = affectionXp,
                discoveredSecrets = discoveredSecrets,
                discoveredSecretRecords = discoveredSecretRecords,
                visitedRooms = visitedRooms,
                secretTrackerState = secretTrackerState,
                collectedStickers = collectedStickers,
                toyUsageCounts = toyUsageCounts,
                pawCoins = pawCoins,
                unlockedIds = unlockedIds,
                isSoundEnabled = isSoundEnabled,
                appLanguage = appLanguage,
                onSelectLanguage = selectLanguage,
                onToggleSound = toggleSound,
                onEarnCoins = earnPawCoins,
                onAddAffection = addAffectionXp,
                onRecordDiscovery = recordDiscovery,
                onUpdateSecretTrackerState = updateSecretTrackerState,
                onCollectSticker = collectSticker,
                onRecordToyPlay = recordToyPlay,
                onUpdateNickname = updateNickname,
                onSelectAccessory = selectAccessory,
                onUnlockItem = unlockItem,
                onSelectCatProfile = selectCatProfile,
                onSelectPropColor = { color ->
                    propColor = color
                    prefs.edit().putInt(KEY_PROP_COLOR, color.toArgb()).apply()
                },
                onSelectBedColor = { color ->
                    bedColor = color
                    prefs.edit().putInt(KEY_BED_COLOR, color.toArgb()).apply()
                },
                onSelectRoom = { room ->
                    selectedRoom = room
                    val nextVisited = visitedRooms + room.name
                    visitedRooms = nextVisited
                    prefs.edit()
                        .putString(KEY_SELECTED_ROOM, room.name)
                        .putStringSet(KEY_VISITED_ROOMS, HashSet(nextVisited))
                        .apply()
                },
                onNavigateCatTv = { currentMode = AppMode.TV },
                onNavigateHome = { currentMode = AppMode.HOME }
            )

            AppMode.TV -> CatTvModeScreen(
                catName = catName,
                catNickname = catNickname,
                primaryColor = primaryColor,
                secondaryColor = secondaryColor,
                eyeColor = eyeColor,
                rightEyeColor = rightEyeColor,
                equippedAccessory = equippedAccessory,
                propColor = propColor,
                bedColor = bedColor,
                selectedRoom = selectedRoom,
                dailyFavoriteRoom = dailyFavoriteRoom,
                sessionMood = sessionMood,
                affectionXp = affectionXp,
                discoveredSecrets = discoveredSecrets,
                discoveredSecretRecords = discoveredSecretRecords,
                visitedRooms = visitedRooms,
                secretTrackerState = secretTrackerState,
                collectedStickers = collectedStickers,
                toyUsageCounts = toyUsageCounts,
                pawCoins = pawCoins,
                unlockedIds = unlockedIds,
                isSoundEnabled = isSoundEnabled,
                appLanguage = appLanguage,
                onSelectLanguage = selectLanguage,
                onToggleSound = toggleSound,
                onEarnCoins = earnPawCoins,
                onAddAffection = addAffectionXp,
                onRecordDiscovery = recordDiscovery,
                onUpdateSecretTrackerState = updateSecretTrackerState,
                onCollectSticker = collectSticker,
                onRecordToyPlay = recordToyPlay,
                onUpdateNickname = updateNickname,
                onSelectAccessory = selectAccessory,
                onUnlockItem = unlockItem,
                onSelectCatProfile = selectCatProfile,
                onSelectPropColor = { color ->
                    propColor = color
                    prefs.edit().putInt(KEY_PROP_COLOR, color.toArgb()).apply()
                },
                onSelectBedColor = { color ->
                    bedColor = color
                    prefs.edit().putInt(KEY_BED_COLOR, color.toArgb()).apply()
                },
                onSelectRoom = { room ->
                    selectedRoom = room
                    val nextVisited = visitedRooms + room.name
                    visitedRooms = nextVisited
                    prefs.edit()
                        .putString(KEY_SELECTED_ROOM, room.name)
                        .putStringSet(KEY_VISITED_ROOMS, HashSet(nextVisited))
                        .apply()
                },
                onNavigateHome = { currentMode = AppMode.HOME },
                onNavigatePetMode = { currentMode = AppMode.PET }
            )
        }
    }

    AnimatedVisibility(
        visible = levelUpNotice != null,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = Modifier
            .align(Alignment.TopCenter)
            .padding(top = 12.dp, start = 16.dp, end = 16.dp)
    ) {
        levelUpNotice?.let { notice ->
            val title = localizedStrings.bondTitle(notice.level)
            val label = stripUiEmojis(
                localizedStrings.format(
                    "pet.level_up_toast",
                    "level" to localizedStrings.formatNumber(notice.level),
                    "title" to title,
                    "coins" to localizedStrings.formatNumber(notice.bonusCoins)
                )
            )
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = GhibliWashi,
                shadowElevation = 6.dp,
                modifier = Modifier
                    .border(1.5.dp, StrongBorder, RoundedCornerShape(20.dp))
                    .clickable { levelUpNotice = null }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = AppIcons.Favorite,
                        contentDescription = null,
                        tint = CatOrangeDark,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = label,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = CatBrownText
                    )
                }
            }
        }
    }

    if (showHomeLanguageDialog) {
        LanguageSelectionDialog(
            selectedLanguage = appLanguage,
            isFirstLaunch = false,
            onSelectLanguage = selectLanguage,
            onConfirm = {
                if (!hasChosenLanguage) {
                    hasChosenLanguage = true
                    prefs.edit()
                        .putString(KEY_APP_LANGUAGE, appLanguage.code)
                        .putBoolean(KEY_HAS_CHOSEN_LANGUAGE, true)
                        .apply()
                }
                showHomeLanguageDialog = false
            }
        )
    }
    }
    }
}

@Composable
fun HomeScreen(
    catName: String,
    catNickname: String = "",
    primaryColor: Color,
    secondaryColor: Color,
    eyeColor: Color,
    rightEyeColor: Color = eyeColor,
    equippedAccessory: CatAccessory = CatAccessory.NONE,
    affectionXp: Int = 0,
    sessionMood: CatMood = CatMood.HAPPY,
    dailyFavoriteRoom: HouseRoom = HouseRoom.LIVING_ROOM,
    discoveredCount: Int = 0,
    pawCoins: Int,
    unlockedIds: Set<String>,
    isSoundEnabled: Boolean,
    appLanguage: AppLanguage = AppLanguage.DEFAULT,
    onOpenLanguagePicker: () -> Unit = {},
    onOpenJournalTab: (Int) -> Unit = {},
    onToggleSound: () -> Unit,
    onUnlockItem: (String, Int) -> Boolean,
    onSelectCatProfile: (CatProfile) -> Unit,
    onSelectMode: (AppMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val activeSeason = LocalSeasonalTheme.current
    val seasonalPalette = LocalSeasonalPalette.current
    val displayName = catNickname.ifBlank { catName }
    val bondLevel = CutieKatProgression.bondLevelFromXp(affectionXp)
    val bondTitle = strings.bondTitle(bondLevel)
    var unlockHint by remember { mutableStateOf<String?>(null) }

    // Living Home Screen idle clock + playful greeting hop when tapped
    val homeIdleClock = remember { Animatable(0f) }
    var homeGreetTick by remember { mutableIntStateOf(0) }
    val homeGreetAnim = remember { Animatable(1f) }
    LaunchedEffect(Unit) {
        homeIdleClock.animateTo(
            targetValue = 60f,
            animationSpec = infiniteRepeatable(
                animation = tween(60_000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            )
        )
    }
    LaunchedEffect(homeGreetTick) {
        if (homeGreetTick > 0) {
            homeGreetAnim.snapTo(0f)
            homeGreetAnim.animateTo(1f, animationSpec = tween(780, easing = LinearEasing))
        }
    }
    val homeCatPose = remember(homeIdleClock.value, homeGreetAnim.value, sessionMood) {
        val t = homeIdleClock.value
        val g = homeGreetAnim.value
        val greetEnv = if (g < 0.999f) sin(g * PI.toFloat()) else 0f
        val blink = (t % 3.8f) in 3.60f..3.74f
        val moodTail = when (sessionMood) {
            CatMood.HAPPY -> CatTailPose.STRAIGHT_UP
            CatMood.MISCHIEVOUS -> CatTailPose.PLAYFUL_WHIP
            CatMood.CURIOUS -> CatTailPose.CURIOUS_QUESTION
            CatMood.SLEEPY -> CatTailPose.WRAPPED
            CatMood.ROYAL -> CatTailPose.CURLED
        }
        CatArticulationPose(
            offsetYDp = -greetEnv * 6f,
            spineArch = sin(t * 2.2f) * 0.12f + greetEnv * 0.18f,
            headTiltDeg = sin(t * 1.0f) * 6f + sin(g * PI.toFloat() * 2f) * 10f * greetEnv,
            earTwitchDeg = sin(t * 3.4f) * 3.5f + greetEnv * 6f,
            frontRightPawLift = greetEnv * 0.65f,
            mouthOpen = greetEnv * 0.55f,
            tailPhase = t * 2.5f + greetEnv * 6f,
            tailExcitement = 0.85f + greetEnv * 0.7f,
            tailPose = if (greetEnv > 0.1f) CatTailPose.STRAIGHT_UP else moodTail,
            eyeState = when {
                greetEnv > 0.25f -> CatEyeState.HAPPY_CLOSED
                blink -> CatEyeState.HAPPY_CLOSED
                else -> CatEyeState.NORMAL
            },
            blushIntensity = 0.50f + greetEnv * 0.45f
        )
    }

    LaunchedEffect(unlockHint) {
        if (unlockHint != null) {
            kotlinx.coroutines.delay(2500L)
            unlockHint = null
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawSeasonalHomeBackdrop(
                season = activeSeason,
                idleTimeSec = homeIdleClock.value
            )
        }
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
        val isLandscapeSplit = maxWidth > maxHeight && maxWidth >= 600.dp

        val topStatusRow: @Composable () -> Unit = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = GhibliWashi,
                    modifier = Modifier.border(1.dp, ShellBorder, RoundedCornerShape(18.dp)),
                    shadowElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = AppIcons.Coins,
                            contentDescription = null,
                            tint = GhibliGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = stripUiEmojis(strings.plural("plural.coins", pawCoins)),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            color = CatBrownText
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f, fill = true))

                ModernTopPillButton(
                    text = appLanguage.code.uppercase(),
                    onClick = {
                        CatSoundEngine.playButtonTap()
                        onOpenLanguagePicker()
                    },
                    containerColor = GhibliWashi,
                    borderColor = ShellBorder,
                    leadingIcon = AppIcons.Language
                )

                ModernTopPillButton(
                    text = stripUiEmojis(if (isSoundEnabled) strings["common.sound_on"] else strings["common.sound_off"]),
                    onClick = onToggleSound,
                    containerColor = if (isSoundEnabled) GhibliWashi else CatSurface,
                    borderColor = ShellBorder,
                    leadingIcon = if (isSoundEnabled) AppIcons.VolumeUp else AppIcons.VolumeOff
                )
            }
        }

        val heroSection: @Composable (Modifier) -> Unit = { colModifier ->
            Column(
                modifier = colModifier,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(140.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(GhibliWashi)
                        .border(1.5.dp, StrongBorder, RoundedCornerShape(28.dp))
                        .clickable(role = Role.Button) {
                            homeGreetTick++
                            CatSoundEngine.playNaturalCatVocal(CatVocalMood.GREETING, force = true)
                        }
                        .padding(10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    RealisticCatView(
                        primaryColor = primaryColor,
                        secondaryColor = secondaryColor,
                        eyeColor = eyeColor,
                        rightEyeColor = rightEyeColor,
                        accessory = equippedAccessory,
                        pose = homeCatPose,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = stripUiEmojis(strings["app.name"]),
                    fontSize = 27.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = CatBrownText,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = seasonalPalette.badgeContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "${activeSeason.emoji} ${stripUiEmojis(strings.seasonTitle(activeSeason))}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = seasonalPalette.badgeContent
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = GhibliSakuraSoft,
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(role = Role.Button) {
                                CatSoundEngine.playMenuNavigate()
                                onOpenJournalTab(0)
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = AppIcons.Favorite,
                                contentDescription = null,
                                tint = CatOrangeDark,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = stripUiEmojis(strings.format("home.bond_pill", "level" to strings.formatNumber(bondLevel), "title" to bondTitle)),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = CatBrownText
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = GhibliMatchaSoft,
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(role = Role.Button) {
                                CatSoundEngine.playMenuNavigate()
                                onOpenJournalTab(2)
                            }
                    ) {
                        val totalSecretsCount = remember(SecretCatalog.catalogVersion) { SecretCatalog.allSecrets.size }
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = AppIcons.iconForMood(sessionMood),
                                contentDescription = null,
                                tint = CatOrangeDark,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = stripUiEmojis(
                                    strings.format(
                                        "home.mood_secrets_pill",
                                        "emoji" to "",
                                        "mood" to strings.moodTitle(sessionMood),
                                        "discovered" to strings.formatNumber(discoveredCount),
                                        "total" to strings.formatNumber(totalSecretsCount)
                                    )
                                ),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = CatBrownText
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = stripUiEmojis(
                        strings.format(
                            "home.tap_greeting",
                            "name" to displayName,
                            "emoji" to "",
                            "room" to strings.roomTitle(dailyFavoriteRoom)
                        )
                    ),
                    fontSize = 12.sp,
                    color = MutedSlateText,
                    textAlign = TextAlign.Center
                )
            }
        }

        val actionsAndRosterSection: @Composable (Modifier) -> Unit = { colModifier ->
            Column(
                modifier = colModifier,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                ModeSelectionCard(
                    icon = AppIcons.Pets,
                    title = stripUiEmojis(strings["home.pet_mode_title"]),
                    subtitle = stripUiEmojis(strings["home.pet_mode_subtitle"]),
                    accentColor = seasonalPalette.primary,
                    onClick = {
                        CatSoundEngine.playMenuNavigate()
                        onSelectMode(AppMode.PET)
                    }
                )

                Spacer(modifier = Modifier.height(12.dp))

                ModeSelectionCard(
                    icon = AppIcons.LiveTv,
                    title = stripUiEmojis(strings["home.cat_tv_title"]),
                    subtitle = stripUiEmojis(strings.format("home.cat_tv_subtitle", "name" to displayName)),
                    accentColor = GhibliWalnut,
                    onClick = {
                        CatSoundEngine.playMenuNavigate()
                        onSelectMode(AppMode.TV)
                    }
                )

                Spacer(modifier = Modifier.height(14.dp))

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, ShellBorder, RoundedCornerShape(22.dp)),
                    shape = RoundedCornerShape(22.dp),
                    color = CatSurface
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = stripUiEmojis(strings["home.choose_cat_title"]),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = CatBrownText
                        )
                        if (unlockHint != null) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stripUiEmojis(unlockHint.orEmpty()),
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                color = Color(0xFFC62828)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CatCustomizationCatalog.catProfiles.forEach { profile ->
                                val isUnlocked = profile.costCoins == 0 ||
                                    unlockedIds.contains("cat_${profile.id}") ||
                                    unlockedIds.contains(profile.id)
                                val selected = profile.name == catName
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(16.dp))
                                        .border(
                                            width = if (selected) 1.8.dp else 1.dp,
                                            color = if (selected) StrongBorder else ShellBorder,
                                            shape = RoundedCornerShape(16.dp)
                                        )
                                        .clickable(role = Role.Button) {
                                            if (isUnlocked) {
                                                onSelectCatProfile(profile)
                                                CatSoundEngine.playPettingFeedback()
                                            } else if (onUnlockItem("cat_${profile.id}", profile.costCoins)) {
                                                CatSoundEngine.playCollectableUnlockChime()
                                                onSelectCatProfile(profile)
                                            } else {
                                                val needed = (profile.costCoins - pawCoins).coerceAtLeast(1)
                                                unlockHint = strings.format(
                                                    "home.need_more_coins_unlock",
                                                    "count" to strings.formatNumber(needed),
                                                    "name" to profile.name
                                                )
                                            }
                                        },
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (selected) WarmAmberSoft else GhibliWashi
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(modifier = Modifier.size(34.dp)) {
                                            RealisticCatView(
                                                primaryColor = profile.defaultPrimary,
                                                secondaryColor = profile.defaultSecondary,
                                                eyeColor = profile.eyeColor,
                                                rightEyeColor = profile.rightEyeColor,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = profile.name,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = CatBrownText
                                        )
                                        if (!isUnlocked) {
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Icon(
                                                imageVector = AppIcons.Lock,
                                                contentDescription = null,
                                                tint = CatOrangeDark,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Text(
                                                text = strings.formatNumber(profile.costCoins),
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = CatOrangeDark
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (isLandscapeSplit) {
            Column(modifier = Modifier.fillMaxSize()) {
                topStatusRow()
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    heroSection(
                        Modifier
                            .weight(0.95f)
                            .verticalScroll(rememberScrollState())
                    )
                    actionsAndRosterSection(
                        Modifier
                            .weight(1.05f)
                            .verticalScroll(rememberScrollState())
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                topStatusRow()
                Spacer(modifier = Modifier.height(14.dp))
                heroSection(Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(14.dp))
                actionsAndRosterSection(Modifier.fillMaxWidth())
            }
        }
        }
    }
}

@Composable
private fun ModeSelectionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    ModernModeCardButton(
        icon = icon,
        title = title,
        subtitle = subtitle,
        accentColor = accentColor,
        onClick = onClick,
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    CatGamesTheme {
        CatGamesApp()
    }
}

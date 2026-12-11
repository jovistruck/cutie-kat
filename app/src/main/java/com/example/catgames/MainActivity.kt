package com.example.catgames

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.catgames.ui.theme.CatBrownText
import com.example.catgames.ui.theme.CatGamesTheme
import com.example.catgames.ui.theme.CatOrange
import com.example.catgames.ui.theme.CatOrangeDark
import com.example.catgames.ui.theme.CatSurface
import com.example.catgames.ui.theme.GhibliMatchaSoft
import com.example.catgames.ui.theme.GhibliSakuraSoft
import com.example.catgames.ui.theme.GhibliWashi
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

enum class AppMode {
    HOME,
    PET,
    TV
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        CatSoundEngine.init(applicationContext)
        enableEdgeToEdge()
        setContent {
            CatGamesTheme {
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

    override fun onStop() {
        super.onStop()
        CatSoundEngine.stopAll()
    }
}

@Composable
fun CatGamesApp(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val prefs = remember(context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    var currentMode by rememberSaveable { mutableStateOf(AppMode.HOME) }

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
            if (SecretCatalog.byId(mapped) != null) mapped else null
        }.toSet()
        mutableStateOf(migrated)
    }
    var discoveredSecretRecords by remember {
        val raw = prefs.getStringSet(KEY_DISCOVERED_SECRET_DATES, emptySet()) ?: emptySet()
        val parsed = raw.mapNotNull { entry ->
            SecretDiscoveryRecord.decode(entry)?.let { rec ->
                val mappedId = migrateLegacySecretId(rec.secretId)
                if (SecretCatalog.byId(mappedId) != null) {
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

    val dayOfYear = remember { Calendar.getInstance().get(Calendar.DAY_OF_YEAR) }
    val sessionSeed = remember { Random.nextInt(1, 999) }
    val sessionMood = remember(dayOfYear, sessionSeed) {
        CutieKatProgression.sessionMood(dayOfYear, sessionSeed)
    }
    val dailyFavoriteRoom = remember(dayOfYear) {
        CutieKatProgression.dailyFavoriteRoom(dayOfYear)
    }

    LaunchedEffect(isSoundEnabled) {
        CatSoundEngine.setSoundEnabled(isSoundEnabled)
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
            val next = (affectionXp + delta).coerceAtLeast(0)
            affectionXp = next
            prefs.edit().putInt(KEY_AFFECTION_XP, next).apply()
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
                val nextXp = affectionXp + secret.rewardAffection
                val nextCoins = pawCoins + secret.rewardCoins
                affectionXp = nextXp
                pawCoins = nextCoins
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
                CatSoundEngine.playMeow()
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

    Crossfade(
        targetState = currentMode,
        modifier = modifier,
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
                affectionXp = affectionXp,
                discoveredSecrets = discoveredSecrets,
                visitedRooms = visitedRooms,
                secretTrackerState = secretTrackerState,
                collectedStickers = collectedStickers,
                toyUsageCounts = toyUsageCounts,
                pawCoins = pawCoins,
                unlockedIds = unlockedIds,
                isSoundEnabled = isSoundEnabled,
                onToggleSound = toggleSound,
                onEarnCoins = earnPawCoins,
                onAddAffection = addAffectionXp,
                onRecordDiscovery = recordDiscovery,
                onUpdateSecretTrackerState = updateSecretTrackerState,
                onRecordToyPlay = recordToyPlay,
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
    onToggleSound: () -> Unit,
    onUnlockItem: (String, Int) -> Boolean,
    onSelectCatProfile: (CatProfile) -> Unit,
    onSelectMode: (AppMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val displayName = catNickname.ifBlank { catName }
    val bondLevel = CutieKatProgression.bondLevelFromXp(affectionXp)
    val bondTitle = CutieKatProgression.bondTitleForLevel(bondLevel)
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

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Row: Paw Coins + Sound On/Off Setting (with emojis)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color(0xFFFFF8E1),
                modifier = Modifier.border(1.5.dp, Color(0xFFFFB300), RoundedCornerShape(18.dp)),
                shadowElevation = 2.dp
            ) {
                Text(
                    text = "🐾 $pawCoins Paw Coins",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                    color = CatBrownText,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }

            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(18.dp))
                    .border(1.5.dp, CatOrangeDark, RoundedCornerShape(18.dp))
                    .clickable(role = Role.Button, onClick = onToggleSound),
                shape = RoundedCornerShape(18.dp),
                color = if (isSoundEnabled) CatSurface else Color(0xFFCFD8DC)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isSoundEnabled) "🔊 Sound ON" else "🔇 Sound OFF",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = CatBrownText
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Interactive Living Cat Preview on Home Screen (breathes, blinks, greets on tap, wears active Ghibli accessory!)
        Box(
            modifier = Modifier
                .size(144.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(GhibliWashi)
                .border(2.dp, CatOrange.copy(alpha = 0.55f), RoundedCornerShape(28.dp))
                .clickable(role = Role.Button) {
                    homeGreetTick++
                    CatSoundEngine.playMeow()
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
            text = stringResource(id = R.string.app_name),
            fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold,
            color = CatBrownText,
            textAlign = TextAlign.Center
        )

        // Today's Mood, Bond Level & Daily Favorite Room preview strip (Yanaka Japan Home)
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = GhibliSakuraSoft
            ) {
                Text(
                    text = "❤️ Lv.$bondLevel $bondTitle",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = CatBrownText,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = GhibliMatchaSoft
            ) {
                Text(
                    text = "${sessionMood.emoji} ${sessionMood.title} • ✨$discoveredCount/${SecretCatalog.allSecrets.size}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = CatBrownText,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Tap $displayName to say hi • Today's favorite spot: ${dailyFavoriteRoom.emoji} ${dailyFavoriteRoom.title}",
            fontSize = 12.sp,
            color = CatBrownText.copy(alpha = 0.80f),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Primary Mode Cards with Emojis: Pet Mode + Cat TV Lounge
        ModeSelectionCard(
            emojiIcon = "🏡🌸",
            title = "🏡 " + stringResource(id = R.string.pet_mode_title),
            subtitle = "Build your bond, discover secrets, play Hide & Seek, collect costumes & explore your chic Japanese home!",
            accentColor = CatOrange,
            onClick = { onSelectMode(AppMode.PET) }
        )

        Spacer(modifier = Modifier.height(12.dp))

        ModeSelectionCard(
            emojiIcon = "📺🍿",
            title = "📺 Cat TV Lounge",
            subtitle = "Watch $displayName slap at randomized TV shows, step on the remote, peek behind the TV, or knock the TV down!",
            accentColor = CatOrangeDark,
            onClick = { onSelectMode(AppMode.TV) }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Cat Type Selector (Pattern color is automatically determined by Cat Type and not manually customizable)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, CatOrange.copy(alpha = 0.25f), RoundedCornerShape(22.dp)),
            shape = RoundedCornerShape(22.dp),
            color = CatSurface.copy(alpha = 0.75f)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "🐱 Choose Cat Type (Saved Automatically)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = CatBrownText
                )
                if (unlockHint != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = unlockHint.orEmpty(),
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
                                    width = if (selected) 2.5.dp else 1.dp,
                                    color = if (selected) CatOrangeDark else Color.Gray.copy(alpha = 0.35f),
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .clickable(role = Role.Button) {
                                    if (isUnlocked) {
                                        onSelectCatProfile(profile)
                                        CatSoundEngine.playPurr()
                                    } else if (onUnlockItem("cat_${profile.id}", profile.costCoins)) {
                                        CatSoundEngine.playUnlockChime()
                                        onSelectCatProfile(profile)
                                    } else {
                                        val needed = (profile.costCoins - pawCoins).coerceAtLeast(1)
                                        unlockHint = "Need $needed more 🐾 Paw Coins to unlock ${profile.name}!"
                                    }
                                },
                            shape = RoundedCornerShape(16.dp),
                            color = if (selected) Color(0xFFFFF8E1) else Color.White.copy(alpha = 0.75f)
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
                                    text = if (isUnlocked) profile.name else "${profile.name} 🔒${profile.costCoins}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = CatBrownText
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ModeSelectionCard(
    emojiIcon: String,
    title: String,
    subtitle: String,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = CatSurface),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(58.dp),
                shape = CircleShape,
                color = accentColor.copy(alpha = 0.18f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = emojiIcon,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = CatBrownText
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    fontSize = 13.sp,
                    color = CatBrownText.copy(alpha = 0.8f)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    CatGamesTheme {
        CatGamesApp()
    }
}

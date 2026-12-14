package com.example.catgames

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.catgames.i18n.AppLanguage
import com.example.catgames.i18n.LanguagePickerGrid
import com.example.catgames.i18n.LocalStrings
import com.example.catgames.ui.components.AppIcons
import com.example.catgames.ui.components.ModernCareDockButton
import com.example.catgames.ui.components.ModernFilterChip
import com.example.catgames.ui.components.ModernPrimaryButton
import com.example.catgames.ui.components.ModernTopNavButton
import com.example.catgames.ui.components.stripUiEmojis
import com.example.catgames.ui.theme.CatBrownText
import com.example.catgames.ui.theme.CatCream
import com.example.catgames.ui.theme.CatOrange
import com.example.catgames.ui.theme.CatOrangeDark
import com.example.catgames.ui.theme.CatSurface
import com.example.catgames.ui.theme.GhibliGold
import com.example.catgames.ui.theme.GhibliMatchaSoft
import com.example.catgames.ui.theme.GhibliSakura
import com.example.catgames.ui.theme.GhibliSakuraSoft
import com.example.catgames.ui.theme.GhibliWashi
import com.example.catgames.ui.theme.LocalSeasonalPalette
import com.example.catgames.ui.theme.LocalSeasonalTheme
import com.example.catgames.ui.theme.MutedSlateText
import com.example.catgames.ui.theme.MutedText
import com.example.catgames.ui.theme.ShellBorder
import com.example.catgames.ui.theme.SoftIndigoSurface
import com.example.catgames.ui.theme.StrongBorder
import com.example.catgames.ui.theme.WarmAmberSoft
import java.util.Calendar
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random
import kotlinx.coroutines.delay

@Composable
fun PetModeScreen(
    catName: String,
    catNickname: String = "",
    primaryColor: Color,
    secondaryColor: Color,
    eyeColor: Color,
    rightEyeColor: Color = eyeColor,
    equippedAccessory: CatAccessory = CatAccessory.NONE,
    propColor: Color,
    bedColor: Color = CatCustomizationCatalog.DEFAULT_BED_COLOR,
    selectedRoom: HouseRoom,
    dailyFavoriteRoom: HouseRoom = HouseRoom.LIVING_ROOM,
    sessionMood: CatMood = CatMood.HAPPY,
    onMoodChanged: (CatMood) -> Unit = {},
    initialJournalTabToOpen: Int? = null,
    onConsumedInitialJournalTab: () -> Unit = {},
    affectionXp: Int = 0,
    discoveredSecrets: Set<String> = emptySet(),
    discoveredSecretRecords: Map<String, SecretDiscoveryRecord> = emptyMap(),
    visitedRooms: Set<String> = emptySet(),
    secretTrackerState: SecretTrackerState = SecretTrackerState(),
    collectedStickers: Set<String> = emptySet(),
    toyUsageCounts: Map<String, Int> = emptyMap(),
    pawCoins: Int,
    unlockedIds: Set<String>,
    isSoundEnabled: Boolean,
    appLanguage: AppLanguage = AppLanguage.DEFAULT,
    onSelectLanguage: (AppLanguage) -> Unit = {},
    onToggleSound: () -> Unit,
    onEarnCoins: (Int) -> Unit,
    onAddAffection: (Int) -> Unit = {},
    onRecordDiscovery: (SecretDefinition) -> Boolean = { false },
    onUpdateSecretTrackerState: (SecretTrackerState) -> Unit = {},
    onCollectSticker: (CollectibleSticker) -> Boolean = { false },
    onRecordToyPlay: (PetAction) -> Unit = {},
    onUpdateNickname: (String) -> Unit = {},
    onSelectAccessory: (CatAccessory) -> Unit = {},
    onUnlockItem: (String, Int) -> Boolean,
    onSelectCatProfile: (CatProfile) -> Unit,
    onSelectPropColor: (Color) -> Unit,
    onSelectBedColor: (Color) -> Unit = {},
    onSelectRoom: (HouseRoom) -> Unit,
    onNavigateCatTv: () -> Unit = {},
    onNavigateHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val strings = LocalStrings.current
    val latestStrings by rememberUpdatedState(strings)
    val activeSeason = LocalSeasonalTheme.current
    val seasonalPalette = LocalSeasonalPalette.current
    val displayName = catNickname.ifBlank { catName }

    var currentAction by remember { mutableStateOf<PetAction?>(null) }
    var actionTriggerId by remember { mutableIntStateOf(0) }
    val progress = remember { Animatable(0f) }
    var showCustomizeDialog by rememberSaveable { mutableStateOf(false) }
    var studioInitialTab by rememberSaveable { mutableIntStateOf(0) }
    var showJournalDialog by rememberSaveable { mutableStateOf(false) }
    var journalInitialTab by rememberSaveable { mutableIntStateOf(0) }
    LaunchedEffect(initialJournalTabToOpen) {
        if (initialJournalTabToOpen != null) {
            journalInitialTab = initialJournalTabToOpen
            showJournalDialog = true
            onConsumedInitialJournalTab()
        }
    }

    // Discovery presentation queue so multi-secret combos & Chain Secrets NEVER overwrite one another!
    var discoveryRevealQueue by remember { mutableStateOf<List<SecretDefinition>>(emptyList()) }
    val activeDiscoveryReveal = discoveryRevealQueue.firstOrNull()
    var localTrackerState by remember { mutableStateOf(secretTrackerState) }
    var localDiscoveredIds by remember { mutableStateOf(discoveredSecrets) }
    LaunchedEffect(secretTrackerState) {
        localTrackerState = secretTrackerState
    }
    LaunchedEffect(discoveredSecrets) {
        localDiscoveredIds = localDiscoveredIds + discoveredSecrets
    }

    // Interactive Room Props & Living Japanese Neighborhood Atmosphere
    var isLampOn by rememberSaveable { mutableStateOf(true) }
    var isWindowNight by rememberSaveable { mutableStateOf(false) }
    var isDecorActive by remember { mutableStateOf(false) }
    val defaultWeatherForMood = remember(sessionMood) {
        when (sessionMood) {
            CatMood.SLEEPY -> WorldWeather.GOLDEN_HOUR
            CatMood.CURIOUS -> WorldWeather.GENTLE_RAIN
            else -> WorldWeather.SUNNY_BREEZE
        }
    }
    var weather by rememberSaveable { mutableStateOf(defaultWeatherForMood) }
    var activeRareEvent by remember { mutableStateOf<RareWorldEvent?>(null) }

    // Interactive Cardboard Box Train rope-pull state, Water Cup prop index, & Hide/Burst spot + variant
    var boxTrainXFraction by remember { mutableFloatStateOf(0f) }
    var boxTrainDirection by remember { mutableFloatStateOf(1f) }
    var isDraggingTrain by remember { mutableStateOf(false) }
    var waterCupPropIndex by remember { mutableIntStateOf(1) }
    var hideVariantIndex by remember { mutableIntStateOf(0) }
    var hideSpotIndex by remember { mutableIntStateOf(0) }

    // Interactive Physical Hide-and-Seek state (uses ONLY persistent objects already in the room!)
    var hideAndSeekState by remember { mutableStateOf(HideAndSeekState()) }
    val hideAndSeekAnim = remember { Animatable(0f) }

    // Living Personality, Autonomous Behaviour Chains, Eye Tracking & Anti-Repetition History
    var liveMoodName by rememberSaveable { mutableStateOf(sessionMood.name) }
    LaunchedEffect(sessionMood) {
        liveMoodName = sessionMood.name
    }
    val liveMood = remember(liveMoodName, sessionMood) {
        CatMood.entries.firstOrNull { it.name == liveMoodName } ?: sessionMood
    }
    var pendingChainSteps by remember { mutableStateOf<List<BehaviourStep>>(emptyList()) }
    var recentActions by remember { mutableStateOf<List<PetAction>>(emptyList()) }
    var activeMovementPattern by remember { mutableStateOf(CatMovementPattern.SLOW_WANDER) }
    var activeTailPose by remember { mutableStateOf<CatTailPose?>(null) }
    var activeSitStyle by remember { mutableStateOf(CatSitStyle.STANDARD_SIT) }
    var gazeTargetX by remember { mutableFloatStateOf(0f) }
    var gazeTargetY by remember { mutableFloatStateOf(0f) }
    var gazeResetTick by remember { mutableIntStateOf(0) }
    var hasEnteredInitialRoom by remember { mutableStateOf(false) }

    // Smooth cross-fade blending state between idle, actions, chain steps, and Hide & Seek phases (zero animation snaps!)
    val poseBlendHolder = remember { PoseBlendHolder() }
    val poseBlendAnim = remember { Animatable(1f) }
    val poseBlendKey = Triple(currentAction, actionTriggerId, hideAndSeekState.phase)
    var activeBlendKey by remember { mutableStateOf<Any>(poseBlendKey) }
    LaunchedEffect(poseBlendKey) {
        if (activeBlendKey != poseBlendKey) {
            poseBlendAnim.snapTo(0f)
            activeBlendKey = poseBlendKey
            poseBlendAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 210, easing = LinearEasing)
            )
        }
    }

    // Anticipation-based petting, Bedroom Dream Bubble, Watercolor Heart Bursts & Discovery Banner
    var petStreak by rememberSaveable { mutableIntStateOf(0) }
    var livingRoomTailPetCount by remember { mutableIntStateOf(0) }
    var showDreamBubble by remember { mutableStateOf(false) }
    var heartBurstCount by remember { mutableIntStateOf(0) }
    var heartBurstTriggerId by remember { mutableIntStateOf(0) }
    val heartBurstAnim = remember { Animatable(1f) }
    var busyNotice by remember { mutableStateOf<String?>(null) }
    var storyToast by remember { mutableStateOf<String?>(null) }
    var stageCatOffsetXDp by remember { mutableFloatStateOf(0f) }
    var stageCatOffsetYDp by remember { mutableFloatStateOf(0f) }

    // Strict single-action lock ensuring the cat only performs ONE activity at a time (zero overlaps/interruptions!)
    val actionLock = remember { CatActionLock() }
    var activeActionToken by remember { mutableStateOf<Long?>(null) }
    var hideAndSeekToken by remember { mutableStateOf<Long?>(null) }

    val isBusyLocked = currentAction != null || hideAndSeekState.phase != HideAndSeekPhase.INACTIVE
    val isNavLocked = currentAction?.isLockedActivity == true || hideAndSeekState.phase != HideAndSeekPhase.INACTIVE
    val bondLevel = CutieKatProgression.bondLevelFromXp(affectionXp)
    val bondProgress = CutieKatProgression.bondProgressInLevel(affectionXp)
    val bondTitle = strings.bondTitle(bondLevel)
    val xpInLevel = CutieKatProgression.xpIntoCurrentLevel(affectionXp)
    val xpForNext = CutieKatProgression.xpNeededForNextLevel(affectionXp)
    val favoriteToy = remember(toyUsageCounts) { CutieKatProgression.favoriteToyFromCounts(toyUsageCounts) }
    val isTodayFavoriteRoom = selectedRoom == dailyFavoriteRoom

    val latestCurrentAction by rememberUpdatedState(currentAction)
    val latestSelectedRoom by rememberUpdatedState(selectedRoom)
    val latestWeather by rememberUpdatedState(weather)
    val latestMood by rememberUpdatedState(liveMood)
    val latestIsLampOn by rememberUpdatedState(isLampOn)
    val latestIsWindowNight by rememberUpdatedState(isWindowNight)
    val latestEquippedAccessory by rememberUpdatedState(equippedAccessory)
    val latestAffectionXp by rememberUpdatedState(affectionXp)
    val latestVisitedRooms by rememberUpdatedState(visitedRooms)
    val latestCollectedStickersCount by rememberUpdatedState(collectedStickers.size)
    val latestFavoriteToy by rememberUpdatedState(favoriteToy)
    val latestRareEvent by rememberUpdatedState(activeRareEvent)
    val latestHideAndSeek by rememberUpdatedState(hideAndSeekState)
    val latestRecentActions by rememberUpdatedState(recentActions)
    val latestPendingChainSteps by rememberUpdatedState(pendingChainSteps)
    val latestOnEarnCoins by rememberUpdatedState(onEarnCoins)
    val latestOnAddAffection by rememberUpdatedState(onAddAffection)
    val latestOnRecordDiscovery by rememberUpdatedState(onRecordDiscovery)
    val latestOnUpdateSecretTrackerState by rememberUpdatedState(onUpdateSecretTrackerState)
    val latestOnCollectSticker by rememberUpdatedState(onCollectSticker)
    val latestOnRecordToyPlay by rememberUpdatedState(onRecordToyPlay)
    val latestOnSelectRoom by rememberUpdatedState(onSelectRoom)

    fun buildAutonomyContext(
        roomOverride: HouseRoom? = null,
        weatherOverride: WorldWeather? = null,
        lampOverride: Boolean? = null,
        nightOverride: Boolean? = null,
        accessoryOverride: CatAccessory? = null
    ): AutonomyContext {
        val roomNow = roomOverride ?: latestSelectedRoom
        return AutonomyContext(
            room = roomNow,
            mood = latestMood,
            weather = weatherOverride ?: latestWeather,
            isWindowNight = nightOverride ?: latestIsWindowNight,
            isLampOn = lampOverride ?: latestIsLampOn,
            hourOfDay = Calendar.getInstance().get(Calendar.HOUR_OF_DAY),
            equippedAccessory = accessoryOverride ?: latestEquippedAccessory,
            isDailyFavoriteRoom = roomNow == dailyFavoriteRoom,
            hasActiveRareEvent = latestRareEvent != null,
            bondLevel = CutieKatProgression.bondLevelFromXp(latestAffectionXp),
            petStreak = petStreak,
            recentActions = latestRecentActions,
            favoriteToy = latestFavoriteToy
        )
    }

    fun applyOptionalMoodShift(nextMood: CatMood?) {
        if (nextMood != null && nextMood != latestMood) {
            liveMoodName = nextMood.name
            onMoodChanged(nextMood)
        }
    }

    fun lookTowardNormalized(nx: Float, ny: Float) {
        gazeTargetX = ((nx - 0.50f) * 2.2f).coerceIn(-1f, 1f)
        gazeTargetY = ((ny - 0.62f) * 2.2f).coerceIn(-1f, 1f)
        gazeResetTick++
    }

    fun showBusyFeedback(active: PetAction? = null) {
        // Subtle tactile cue instead of nagging popup text when an action is already running.
        if (active != null || latestCurrentAction != null) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    fun announceDiscovery(secret: SecretDefinition, extraSticker: CollectibleSticker? = null) {
        val isNew = latestOnRecordDiscovery(secret)
        extraSticker?.let { latestOnCollectSticker(it) }
        if (isNew) {
            localDiscoveredIds = localDiscoveredIds + secret.id
            CatSoundEngine.playSecretDiscoveryFanfare(secret.rarity)
            if (discoveryRevealQueue.none { it.id == secret.id }) {
                discoveryRevealQueue = discoveryRevealQueue + secret
            }
        }
    }

    fun dispatchSecretEvent(
        event: SecretEvent,
        roomOverride: HouseRoom? = null,
        lampOverride: Boolean? = null,
        nightOverride: Boolean? = null
    ): List<SecretDefinition> {
        val roomNow = roomOverride ?: latestSelectedRoom
        val ctx = SecretContext(
            room = roomNow,
            weather = latestWeather,
            isLampOn = lampOverride ?: latestIsLampOn,
            isWindowNight = nightOverride ?: latestIsWindowNight,
            equippedAccessory = latestEquippedAccessory,
            isDailyFavoriteRoom = roomNow == dailyFavoriteRoom,
            petStreak = petStreak,
            livingRoomTailPetCount = livingRoomTailPetCount,
            affectionXp = latestAffectionXp,
            visitedRooms = latestVisitedRooms,
            collectedStickersCount = latestCollectedStickersCount,
            favoriteToy = latestFavoriteToy
        )
        val (nextTracker, unlockedList) = SecretEngine.evaluate(
            currentState = localTrackerState,
            event = event,
            ctx = ctx,
            alreadyDiscoveredIds = localDiscoveredIds
        )
        if (nextTracker != localTrackerState) {
            localTrackerState = nextTracker
            latestOnUpdateSecretTrackerState(nextTracker)
        }
        unlockedList.forEach { secret ->
            announceDiscovery(secret)
        }
        return unlockedList
    }

    fun triggerAction(
        action: PetAction,
        isAutonomous: Boolean = false,
        bypassMoodIgnore: Boolean = false,
        clearPendingChain: Boolean = !isAutonomous,
        whisperOverride: String? = null,
        movementPatternOverride: CatMovementPattern? = null,
        tailPoseOverride: CatTailPose? = null,
        sitStyleOverride: CatSitStyle? = null
    ) {
        // Strict Single Active Action Rule: block ALL player & autonomous actions while busy!
        if (actionLock.isBusy || latestCurrentAction != null || latestHideAndSeek.phase != HideAndSeekPhase.INACTIVE) {
            if (!isAutonomous) {
                if (latestHideAndSeek.phase == HideAndSeekPhase.HIDING_WAIT_FOR_PLAYER) {
                    storyToast = latestStrings.format("pet.find_first_toast", "name" to displayName)
                } else {
                    showBusyFeedback()
                }
            }
            return
        }
        if (clearPendingChain || action.isCareAction) {
            pendingChainSteps = emptyList()
        }

        val activeRoom = latestSelectedRoom
        val resolvedAction = if (activeRoom == HouseRoom.OUTDOOR_CATIO && action == PetAction.CLIMB_WALL) {
            PetAction.CATIO_TUBE
        } else {
            action
        }
        val effectiveRoom = if (resolvedAction == PetAction.CATIO_TUBE && activeRoom != HouseRoom.OUTDOOR_CATIO) {
            if (isAutonomous) return
            latestOnSelectRoom(HouseRoom.OUTDOOR_CATIO)
            HouseRoom.OUTDOOR_CATIO
        } else {
            activeRoom
        }
        // Chase Raindrops (WATCH_RAIN) is strictly restricted to the Outdoor Catio!
        if (resolvedAction == PetAction.WATCH_RAIN && effectiveRoom != HouseRoom.OUTDOOR_CATIO) {
            return
        }

        // Real Cat Personality: occasionally ignores non-care playful commands with cheeky charm!
        if (!isAutonomous && !bypassMoodIgnore && !resolvedAction.isCareAction &&
            CutieKatProgression.shouldIgnoreCommand(latestMood, resolvedAction, Random.nextFloat())
        ) {
            storyToast = latestStrings.format(
                "pet.tail_flick_ignore",
                "emoji" to latestMood.emoji,
                "name" to displayName
            )
            CatSoundEngine.playChirp()
            return
        }

        // Atomically acquire the exclusive single-action lock before mutating state
        val token = actionLock.tryStart(
            actionId = resolvedAction.name,
            busyLabel = resolvedAction.busyLabel,
            isAutonomous = isAutonomous
        ) ?: return
        activeActionToken = token

        if (resolvedAction.isLockedActivity) {
            isDraggingTrain = false
            busyNotice = null
            showDreamBubble = false
        }
        if (resolvedAction != PetAction.SLEEP_NAP) {
            showDreamBubble = false
        }

        if (!isAutonomous) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            val favBonus = if (isTodayFavoriteRoom) 4 else 0
            latestOnAddAffection(8 + favBonus)
            latestOnRecordToyPlay(resolvedAction)
            if (favoriteToy != null && resolvedAction == favoriteToy) {
                storyToast = latestStrings.format(
                    "pet.favorite_toy_toast",
                    "name" to displayName,
                    "emoji" to resolvedAction.emoji,
                    "toy" to latestStrings.actionTitle(resolvedAction)
                )
                latestOnAddAffection(5)
            }
            if (resolvedAction.isLockedActivity) {
                latestOnEarnCoins(5)
            }
        }
        if (resolvedAction == PetAction.KNOCK_WATER_CUP) {
            waterCupPropIndex = Random.nextInt(3)
        }
        if (resolvedAction == PetAction.GO_HIDE_BURST || resolvedAction == PetAction.INVESTIGATE_FURNITURE) {
            val spotCount = computeRoomHidingSpotsDp(effectiveRoom, 360f, 340f).size
            val chosenSpot = Random.nextInt(spotCount)
            hideSpotIndex = chosenSpot
            hideVariantIndex = Random.nextInt(3)
            if (resolvedAction == PetAction.GO_HIDE_BURST) {
                dispatchSecretEvent(
                    SecretEvent.HidingSpotEntered(spotIndex = chosenSpot, isHideAndSeek = false),
                    roomOverride = effectiveRoom
                )
            }
        }
        if (resolvedAction == PetAction.LEAD_PLAYER) {
            hideVariantIndex = Random.nextInt(3)
        }
        if (resolvedAction.isCareAction) {
            if (whisperOverride != null) {
                storyToast = whisperOverride
            }
        } else {
            // Do not display activity/status text while the cat is busy performing non-care behaviours
            storyToast = null
        }

        val ctxForStyle = buildAutonomyContext(roomOverride = effectiveRoom)
        activeMovementPattern = movementPatternOverride
            ?: CutieKatAutonomyEngine.pickMovementPattern(ctxForStyle)
        activeTailPose = tailPoseOverride
            ?: CutieKatAutonomyEngine.selectTailPoseForContext(ctxForStyle.mood, resolvedAction)
        activeSitStyle = when {
            resolvedAction == PetAction.CAT_LOAF -> CatSitStyle.CAT_LOAF
            sitStyleOverride != null -> sitStyleOverride
            else -> CutieKatAutonomyEngine.pickSitStyle(ctxForStyle.mood)
        }

        recentActions = (recentActions + resolvedAction).takeLast(8)
        dispatchSecretEvent(SecretEvent.ActionTriggered(resolvedAction), roomOverride = effectiveRoom)

        currentAction = resolvedAction
        actionTriggerId++
        CatSoundEngine.playForAction(resolvedAction)
    }

    fun startBehaviourSequence(sequence: BehaviourSequence, isAutonomous: Boolean = true) {
        if (actionLock.isBusy || latestCurrentAction != null || latestHideAndSeek.phase != HideAndSeekPhase.INACTIVE) return
        val first = sequence.steps.firstOrNull() ?: return
        // Never queue follow-up actions while busy; run one complete atomic action at a time!
        pendingChainSteps = emptyList()
        triggerAction(
            action = first.action,
            isAutonomous = isAutonomous,
            bypassMoodIgnore = true,
            clearPendingChain = true,
            whisperOverride = first.whisper,
            movementPatternOverride = first.movementPattern,
            tailPoseOverride = first.tailPose,
            sitStyleOverride = first.sitStyle
        )
    }

    fun reactToEnvironment(
        cue: EnvironmentalCue,
        roomOverride: HouseRoom? = null,
        weatherOverride: WorldWeather? = null,
        lampOverride: Boolean? = null,
        nightOverride: Boolean? = null,
        accessoryOverride: CatAccessory? = null
    ) {
        if (actionLock.isBusy || latestCurrentAction != null || latestHideAndSeek.phase != HideAndSeekPhase.INACTIVE) return
        val ctx = buildAutonomyContext(
            roomOverride = roomOverride,
            weatherOverride = weatherOverride,
            lampOverride = lampOverride,
            nightOverride = nightOverride,
            accessoryOverride = accessoryOverride
        )
        val seq = CutieKatAutonomyEngine.reactToEnvironmentChange(cue, ctx)
        if (seq != null) {
            startBehaviourSequence(seq, isAutonomous = true)
        }
    }

    fun startHideAndSeek(isAutonomous: Boolean = false, customWhisper: String? = null) {
        if (actionLock.isBusy || latestCurrentAction != null || latestHideAndSeek.phase != HideAndSeekPhase.INACTIVE) {
            if (!isAutonomous) showBusyFeedback()
            return
        }
        val token = actionLock.tryStart("HIDE_AND_SEEK", "Hiding", isAutonomous) ?: return
        hideAndSeekToken = token
        pendingChainSteps = emptyList()
        val spotCount = computeRoomHidingSpotsDp(latestSelectedRoom, 360f, 340f).size
        val chosenSpot = Random.nextInt(spotCount)
        showDreamBubble = false
        hideSpotIndex = chosenSpot
        hideAndSeekState = HideAndSeekState(
            phase = HideAndSeekPhase.ENTERING,
            spotIndex = chosenSpot
        )
        dispatchSecretEvent(SecretEvent.HidingSpotEntered(spotIndex = chosenSpot, isHideAndSeek = true))
        storyToast = null
        CatSoundEngine.playChirp()
    }

    fun handleCatPet(isTailPet: Boolean) {
        if (actionLock.isBusy || latestCurrentAction != null || latestHideAndSeek.phase != HideAndSeekPhase.INACTIVE) {
            showBusyFeedback()
            return
        }

        // Look affectionately right back at the player when petted!
        gazeTargetX = 0f
        gazeTargetY = -0.15f
        gazeResetTick++

        val activeRoom = latestSelectedRoom
        petStreak++
        if (activeRoom == HouseRoom.LIVING_ROOM && isTailPet) {
            livingRoomTailPetCount++
        }

        val autonomyCtx = buildAutonomyContext()
        val decision = CutieKatAutonomyEngine.decidePlayerTapReaction(
            ctx = autonomyCtx,
            isTailPet = isTailPet,
            isSleeping = false,
            livingRoomTailPetCount = livingRoomTailPetCount,
            discoveredSecretIds = localDiscoveredIds
        )

        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        latestOnAddAffection(decision.affectionGain)
        if (decision.bonusCoins > 0) {
            latestOnEarnCoins(decision.bonusCoins)
        }
        heartBurstCount = decision.heartBurstCount
        heartBurstTriggerId++
        storyToast = null
        applyOptionalMoodShift(decision.suggestedMoodShift)

        decision.unlockedSticker?.let { stk -> latestOnCollectSticker(stk) }
        val newlyUnlocked = dispatchSecretEvent(SecretEvent.Petted(isTailPet = isTailPet, isSleeping = false))
        if (newlyUnlocked.any { it.id == SecretIds.GL_TAIL_MOONWALK }) {
            livingRoomTailPetCount = 0
        }

        if (decision.startHideAndSeekInstead) {
            startHideAndSeek(isAutonomous = false, customWhisper = decision.reactionBadge)
            return
        }

        if (decision.sequence.steps.isNotEmpty()) {
            if (decision.bonusCoins > 0) {
                CatSoundEngine.playRewardCollect()
            }
            startBehaviourSequence(decision.sequence, isAutonomous = false)
        } else {
            if (decision.bonusCoins > 0) {
                CatSoundEngine.playRewardCollect()
            }
            CatSoundEngine.playPettingFeedback(isSleeping = false, petStreak = petStreak)
        }
    }

    LaunchedEffect(selectedRoom, weather, isWindowNight, currentAction, isSoundEnabled, activeSeason) {
        if (isSoundEnabled) {
            val sleeping = currentAction == PetAction.SLEEP_NAP ||
                currentAction == PetAction.LAP_NAP ||
                currentAction == PetAction.FUNNY_SLEEP_POSE
            CatSoundEngine.updateAmbience(
                room = selectedRoom,
                weather = weather,
                isNight = isWindowNight || weather == WorldWeather.FULL_MOON,
                isSleeping = sleeping,
                season = activeSeason
            )
        }
    }

    LaunchedEffect(busyNotice) {
        if (busyNotice != null) {
            delay(1800L)
            busyNotice = null
        }
    }

    LaunchedEffect(storyToast) {
        if (storyToast != null) {
            delay(3200L)
            storyToast = null
        }
    }

    LaunchedEffect(heartBurstTriggerId) {
        if (heartBurstTriggerId > 0) {
            heartBurstAnim.snapTo(0f)
            heartBurstAnim.animateTo(1f, animationSpec = tween(1100, easing = LinearEasing))
        }
    }

    // Softly relax eye-tracking gaze back toward the player after a few seconds
    LaunchedEffect(gazeResetTick) {
        if (gazeResetTick > 0) {
            delay(4_200L)
            gazeTargetX = 0f
            gazeTargetY = 0f
        }
    }

    // Cancel active Hide-and-Seek cleanly if user changes rooms, check rare visitors, & react naturally!
    LaunchedEffect(selectedRoom) {
        if (hideAndSeekState.phase != HideAndSeekPhase.INACTIVE) {
            hideAndSeekToken?.let { actionLock.complete(it) }
            hideAndSeekToken = null
            hideAndSeekState = HideAndSeekState()
        }
        pendingChainSteps = emptyList()
        val roomCtx = buildAutonomyContext(roomOverride = selectedRoom)
        activeSitStyle = CutieKatAutonomyEngine.pickSitStyle(roomCtx.mood)
        activeTailPose = CutieKatAutonomyEngine.selectTailPoseForContext(roomCtx.mood, null)
        if (activeRareEvent == null) {
            val rolled = CutieKatProgression.rollRareWorldEvent(
                isNight = isWindowNight || weather == WorldWeather.FULL_MOON,
                weather = weather,
                room = selectedRoom,
                roll = Random.nextFloat()
            )
            if (rolled != null) {
                activeRareEvent = rolled
                storyToast = latestStrings.rareEventBanner(rolled)
            }
        }
        if (hasEnteredInitialRoom) {
            delay(450L)
            reactToEnvironment(EnvironmentalCue.ENTERED_ROOM, roomOverride = selectedRoom)
        } else {
            hasEnteredInitialRoom = true
        }
    }

    // Physical Hide-and-Seek state machine (ENTERING -> HIDING_WAIT_FOR_PLAYER -> FOUND_BURST -> INACTIVE)
    LaunchedEffect(hideAndSeekState.phase) {
        when (hideAndSeekState.phase) {
            HideAndSeekPhase.ENTERING -> {
                hideAndSeekAnim.snapTo(0f)
                hideAndSeekAnim.animateTo(1f, animationSpec = tween(2200, easing = LinearEasing))
                if (hideAndSeekState.phase == HideAndSeekPhase.ENTERING) {
                    hideAndSeekState = hideAndSeekState.copy(phase = HideAndSeekPhase.HIDING_WAIT_FOR_PLAYER)
                }
            }
            HideAndSeekPhase.HIDING_WAIT_FOR_PLAYER -> {
                // Fail-safe: periodically give playful wiggle clues, and auto-burst after 24s so she never gets stuck
                repeat(6) { tick ->
                    delay(4_000L)
                    if (hideAndSeekState.phase != HideAndSeekPhase.HIDING_WAIT_FOR_PLAYER) return@LaunchedEffect
                    hideAndSeekState = hideAndSeekState.copy(cluePulseTick = tick + 1)
                }
                if (hideAndSeekState.phase == HideAndSeekPhase.HIDING_WAIT_FOR_PLAYER) {
                    storyToast = null
                    hideAndSeekState = hideAndSeekState.copy(phase = HideAndSeekPhase.FOUND_BURST)
                }
            }
            HideAndSeekPhase.FOUND_BURST -> {
                CatSoundEngine.playNaturalCatVocal(CatVocalMood.HAPPY, force = true)
                hideAndSeekAnim.snapTo(0f)
                hideAndSeekAnim.animateTo(1f, animationSpec = tween(2300, easing = LinearEasing))
                busyNotice = null
                hideAndSeekToken?.let { actionLock.complete(it) } ?: actionLock.reset()
                hideAndSeekToken = null
                hideAndSeekState = HideAndSeekState()
            }
            HideAndSeekPhase.INACTIVE -> Unit
        }
    }

    LaunchedEffect(actionTriggerId) {
        val action = currentAction ?: return@LaunchedEffect
        val token = activeActionToken
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = action.durationMs,
                easing = LinearEasing
            )
        )
        // If user is actively pulling the Cardboard Box Train by scrolling, keep it active until they release!
        while (action == PetAction.CARDBOARD_BOX && isDraggingTrain) {
            delay(150L)
        }
        // Complete ALL state updates, rewards, secrets, and idle posture BEFORE releasing the action lock!
        isDraggingTrain = false
        showDreamBubble = false
        dispatchSecretEvent(SecretEvent.ActionCompleted(action))

        val idleCtx = buildAutonomyContext()
        activeSitStyle = CutieKatAutonomyEngine.pickSitStyle(idleCtx.mood)
        activeTailPose = if (Random.nextFloat() < 0.55f) {
            CutieKatAutonomyEngine.selectTailPoseForContext(idleCtx.mood, null)
        } else {
            null
        }
        busyNotice = null
        pendingChainSteps = emptyList()
        if (token != null) actionLock.complete(token) else actionLock.reset()
        activeActionToken = null
        currentAction = null
    }

    // Check visited rooms & Bond Level milestone secrets reactively
    LaunchedEffect(visitedRooms) {
        if (visitedRooms.size >= HouseRoom.entries.size) {
            dispatchSecretEvent(SecretEvent.RoomsVisitedUpdated)
        }
    }
    LaunchedEffect(affectionXp, discoveredSecrets.size) {
        dispatchSecretEvent(SecretEvent.ProgressMilestoneCheck)
    }

    // 1-second ambient room timer for Sofa Nap (Couch Potato) & Window Watching (Window Watcher)
    LaunchedEffect(selectedRoom, showCustomizeDialog, showJournalDialog) {
        if (selectedRoom == HouseRoom.LIVING_ROOM && !showCustomizeDialog && !showJournalDialog) {
            while (true) {
                delay(1_000L)
                val act = latestCurrentAction
                val napping = act == PetAction.SLEEP_NAP || act == PetAction.LAP_NAP
                val watching = act == null || act == PetAction.WATCH_RAIN || act == PetAction.PURR
                dispatchSecretEvent(
                    SecretEvent.RoomTickSecond(isNapping = napping, isWatchingWindow = watching)
                )
            }
        }
    }

    // Auto-advance discovery reveal overlay comfortably (longer celebration for higher rarities!)
    LaunchedEffect(activeDiscoveryReveal?.id) {
        val reveal = activeDiscoveryReveal ?: return@LaunchedEffect
        val displayMs = when (reveal.rarity) {
            SecretRarity.COMMON, SecretRarity.UNCOMMON -> 4_800L
            SecretRarity.RARE, SecretRarity.EPIC -> 6_000L
            SecretRarity.LEGENDARY -> 7_800L
            SecretRarity.MYTHICAL -> 9_500L
        }
        delay(displayMs)
        if (discoveryRevealQueue.firstOrNull()?.id == reveal.id) {
            discoveryRevealQueue = discoveryRevealQueue.drop(1)
        }
    }

    // Active Living Autonomous Cat Brain:
    // Furrballs makes her own curious, playful, unpredictable decisions & multi-step chains even when idle!
    LaunchedEffect(
        currentAction,
        pendingChainSteps.size,
        showCustomizeDialog,
        showJournalDialog,
        selectedRoom,
        hideAndSeekState.phase
    ) {
        if (currentAction == null && pendingChainSteps.isEmpty() &&
            !showCustomizeDialog && !showJournalDialog &&
            hideAndSeekState.phase == HideAndSeekPhase.INACTIVE
        ) {
            delay(Random.nextLong(4_200L, 7_400L))
            if (!actionLock.isBusy && latestCurrentAction == null && latestPendingChainSteps.isEmpty() &&
                !showCustomizeDialog && !showJournalDialog &&
                latestHideAndSeek.phase == HideAndSeekPhase.INACTIVE
            ) {
                val ctx = buildAutonomyContext()
                when (val decision = CutieKatAutonomyEngine.decideAutonomousAction(ctx)) {
                    is AutonomyDecision.StartHideAndSeek -> {
                        startHideAndSeek(isAutonomous = true, customWhisper = decision.whisper)
                    }
                    is AutonomyDecision.TriggerRareVisitor -> {
                        activeRareEvent = decision.event
                        startBehaviourSequence(decision.reactionSequence, isAutonomous = true)
                    }
                    is AutonomyDecision.RunSequence -> {
                        applyOptionalMoodShift(decision.suggestedMoodShift)
                        startBehaviourSequence(decision.sequence, isAutonomous = true)
                    }
                }
            }
        }
    }

    // Continuous clock for realistic idle breathing, blinking, ear twitches, clouds, sunbeams, and tail swishing
    val idleClock = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        idleClock.animateTo(
            targetValue = 60f,
            animationSpec = infiniteRepeatable(
                animation = tween(60_000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            )
        )
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(seasonalPalette.background)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        val isLandscapeSplit = maxWidth > maxHeight && maxWidth >= 600.dp

        val topNavBar: @Composable () -> Unit = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RoundTopMenuButton(
                    icon = AppIcons.Home,
                    label = strings["pet.nav.home"],
                    backgroundColor = GhibliWashi,
                    borderColor = ShellBorder,
                    onClick = {
                        CatSoundEngine.playMenuNavigate()
                        onNavigateHome()
                    }
                )

                Spacer(modifier = Modifier.width(8.dp))

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RoundTopMenuButton(
                        icon = AppIcons.Journal,
                        label = strings["pet.nav.journal"],
                        backgroundColor = GhibliWashi,
                        borderColor = ShellBorder,
                        enabled = !isNavLocked,
                        onClick = {
                            if (isNavLocked) {
                                showBusyFeedback()
                            } else {
                                CatSoundEngine.playJournalOpen()
                                journalInitialTab = 0
                                showJournalDialog = true
                            }
                        }
                    )
                    RoundTopMenuButton(
                        icon = AppIcons.iconForRoom(selectedRoom),
                        label = strings["pet.nav.rooms"],
                        backgroundColor = GhibliWashi,
                        borderColor = ShellBorder,
                        enabled = !isNavLocked,
                        onClick = {
                            if (isNavLocked) {
                                showBusyFeedback()
                                return@RoundTopMenuButton
                            }
                            val unlockedRooms = HouseRoom.entries.filter {
                                it.costCoins == 0 || unlockedIds.contains(it.id)
                            }
                            if (unlockedRooms.size <= 1) {
                                studioInitialTab = 1
                                showCustomizeDialog = true
                                CatSoundEngine.playMenuNavigate()
                                return@RoundTopMenuButton
                            }
                            if (currentAction?.isLockedActivity == false) {
                                activeActionToken?.let { actionLock.complete(it) } ?: actionLock.reset()
                                activeActionToken = null
                                currentAction = null
                                pendingChainSteps = emptyList()
                            }
                            val currentIdx = unlockedRooms.indexOf(selectedRoom).coerceAtLeast(0)
                            val nextRoom = unlockedRooms[(currentIdx + 1) % unlockedRooms.size]
                            onSelectRoom(nextRoom)
                            CatSoundEngine.playMenuNavigate()
                            if (nextRoom == HouseRoom.OUTDOOR_CATIO) {
                                CatSoundEngine.playCatioBreezeCue()
                            }
                        }
                    )
                    RoundTopMenuButton(
                        icon = AppIcons.Catio,
                        label = strings["pet.nav.catio"],
                        backgroundColor = if (selectedRoom == HouseRoom.OUTDOOR_CATIO) WarmAmberSoft else GhibliWashi,
                        borderColor = if (selectedRoom == HouseRoom.OUTDOOR_CATIO) StrongBorder else ShellBorder,
                        isActive = selectedRoom == HouseRoom.OUTDOOR_CATIO,
                        enabled = !isNavLocked,
                        onClick = {
                            if (isNavLocked) {
                                showBusyFeedback()
                                return@RoundTopMenuButton
                            }
                            if (currentAction?.isLockedActivity == false) {
                                activeActionToken?.let { actionLock.complete(it) } ?: actionLock.reset()
                                activeActionToken = null
                                currentAction = null
                                pendingChainSteps = emptyList()
                            }
                            val nextRoom = if (selectedRoom == HouseRoom.OUTDOOR_CATIO) {
                                HouseRoom.LIVING_ROOM
                            } else {
                                HouseRoom.OUTDOOR_CATIO
                            }
                            onSelectRoom(nextRoom)
                            CatSoundEngine.playMenuNavigate()
                            if (nextRoom == HouseRoom.OUTDOOR_CATIO) {
                                CatSoundEngine.playCatioBreezeCue()
                            }
                        }
                    )
                    RoundTopMenuButton(
                        icon = AppIcons.LiveTv,
                        label = strings["pet.nav.cat_tv"],
                        backgroundColor = GhibliWashi,
                        borderColor = ShellBorder,
                        enabled = !isNavLocked,
                        onClick = {
                            if (isNavLocked) {
                                showBusyFeedback()
                            } else {
                                CatSoundEngine.playMenuNavigate()
                                onNavigateCatTv()
                            }
                        }
                    )
                    RoundTopMenuButton(
                        icon = AppIcons.Studio,
                        label = strings["pet.nav.studio"],
                        backgroundColor = WarmAmberSoft,
                        borderColor = ShellBorder,
                        enabled = !isNavLocked,
                        onClick = {
                            if (isNavLocked) {
                                showBusyFeedback()
                            } else {
                                CatSoundEngine.playMenuNavigate()
                                studioInitialTab = 0
                                showCustomizeDialog = true
                            }
                        }
                    )
                    RoundTopMenuButton(
                        icon = if (isSoundEnabled) AppIcons.VolumeUp else AppIcons.VolumeOff,
                        label = if (isSoundEnabled) strings["common.sound"] else strings["common.muted"],
                        backgroundColor = if (isSoundEnabled) GhibliWashi else CatSurface,
                        borderColor = ShellBorder,
                        onClick = onToggleSound
                    )
                }
            }
        }

        val bondWeatherStrip: @Composable () -> Unit = {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ShellBorder, RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                color = CatSurface
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = WarmAmberSoft,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(role = Role.Button) {
                                if (isNavLocked) {
                                    showBusyFeedback()
                                } else {
                                    CatSoundEngine.playMenuNavigate()
                                    studioInitialTab = 0
                                    showCustomizeDialog = true
                                }
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = AppIcons.Coins,
                                contentDescription = null,
                                tint = GhibliGold,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = strings.formatNumber(pawCoins),
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp,
                                color = CatBrownText
                            )
                        }
                    }

                    // Bond Level & Affection Progress (tappable -> Journal)
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(role = Role.Button) {
                                if (isNavLocked) {
                                    showBusyFeedback()
                                } else {
                                    CatSoundEngine.playJournalOpen()
                                    journalInitialTab = 0
                                    showJournalDialog = true
                                }
                            }
                            .padding(vertical = 2.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stripUiEmojis(strings.format("home.bond_pill", "level" to strings.formatNumber(bondLevel), "title" to bondTitle)),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = CatBrownText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = AppIcons.iconForMood(liveMood),
                                    contentDescription = null,
                                    tint = CatOrangeDark,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = stripUiEmojis(strings.moodTitle(liveMood)),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MutedSlateText,
                                    maxLines = 1
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            LinearProgressIndicator(
                                progress = { bondProgress },
                                color = GhibliSakura,
                                trackColor = GhibliSakuraSoft,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp))
                            )
                            Text(
                                text = if (bondLevel >= CutieKatProgression.MAX_BOND_LEVEL) {
                                    "MAX"
                                } else {
                                    "${strings.formatNumber(xpInLevel)}/${strings.formatNumber(xpForNext)}"
                                },
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = MutedText,
                                maxLines = 1
                            )
                        }
                    }

                    // Dynamic Weather Toggle Pill (Sunny Breeze -> Soft Rain -> Golden Hour -> Full Moon)
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = GhibliMatchaSoft,
                        modifier = Modifier
                            .defaultMinSize(minWidth = 44.dp, minHeight = 36.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(role = Role.Button) {
                                val all = WorldWeather.entries
                                val nextWeather = all[(all.indexOf(weather) + 1) % all.size]
                                weather = nextWeather
                                val nextNight = when (nextWeather) {
                                    WorldWeather.FULL_MOON -> true
                                    WorldWeather.SUNNY_BREEZE -> false
                                    else -> isWindowNight
                                }
                                isWindowNight = nextNight
                                CatSoundEngine.playSoftPop()
                                storyToast = strings.format(
                                    "pet.weather_toast",
                                    "emoji" to "",
                                    "title" to strings.weatherTitle(nextWeather),
                                    "hint" to strings.weatherHint(nextWeather)
                                )
                                if (nextWeather == WorldWeather.FULL_MOON) {
                                    activeRareEvent = if (selectedRoom == HouseRoom.OUTDOOR_CATIO && Random.nextFloat() < 0.25f) {
                                        RareWorldEvent.STAR_VISITOR
                                    } else {
                                        RareWorldEvent.FULL_MOON_ZOOMIES
                                    }
                                } else if (nextWeather == WorldWeather.GENTLE_RAIN && selectedRoom == HouseRoom.GARDEN_SUNROOM) {
                                    activeRareEvent = RareWorldEvent.RAIN_WINDOW_WATCH
                                }
                                val weatherCue = when (nextWeather) {
                                    WorldWeather.GENTLE_RAIN -> EnvironmentalCue.RAIN_STARTED
                                    WorldWeather.SUNNY_BREEZE -> EnvironmentalCue.SUN_RETURNED
                                    WorldWeather.FULL_MOON -> EnvironmentalCue.FULL_MOON_ROSE
                                    WorldWeather.GOLDEN_HOUR -> EnvironmentalCue.GOLDEN_HOUR_BEGAN
                                }
                                reactToEnvironment(weatherCue, weatherOverride = nextWeather, nightOverride = nextNight)
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = AppIcons.iconForWeather(weather),
                                contentDescription = stripUiEmojis(strings.weatherTitle(weather)),
                                tint = CatBrownText,
                                modifier = Modifier
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                    .size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        val roomStage: @Composable (Modifier) -> Unit = { stageModifier ->
        // 3. INTERACTIVE HOUSE ROOM STAGE (Tap Lamp to toggle light, Window for Day/Night, Cat, Wool Ball, or Drag Box Train!)
        BoxWithConstraints(
            modifier = stageModifier
                .clip(RoundedCornerShape(26.dp))
                .background(selectedRoom.wallColor)
                .border(2.dp, selectedRoom.trimColor, RoundedCornerShape(26.dp))
                .pointerInput(Unit) {
                    detectTapGestures { tapOffset ->
                        val wPx = size.width.coerceAtLeast(1).toFloat()
                        val hPx = size.height.coerceAtLeast(1).toFloat()
                        val nx = tapOffset.x / wPx
                        val ny = tapOffset.y / hPx
                        lookTowardNormalized(nx, ny)
                        val activeRoom = latestSelectedRoom
                        val catio = computeCatioLayoutDp(wPx / density, hPx / density)
                        val tubeTopNorm = (catio.tubeTopYDp.dp.toPx() / hPx).coerceIn(0.02f, 0.45f)
                        val tubeBottomNorm = (catio.tubeBottomYDp.dp.toPx() / hPx).coerceIn(tubeTopNorm + 0.05f, 0.65f)
                        val tubeLeftNorm = (catio.tubeLeftXDp.dp.toPx() / wPx).coerceIn(0.05f, 0.45f)
                        val tubeRightNorm = (catio.tubeRightXDp.dp.toPx() / wPx).coerceIn(0.55f, 0.95f)

                        val tapDpX = tapOffset.x / density
                        val tapDpY = tapOffset.y / density
                        val stageWDp = wPx / density
                        val stageHDp = hPx / density

                        // 1. Clicking on the Lamp / Chandelier / Catio Solar Lantern ALWAYS toggles the light on/off!
                        val lampBox = computeRoomLampHitBoxDp(activeRoom, stageWDp, stageHDp)
                        val hitLamp = lampBox.contains(tapDpX, tapDpY)
                        // 2. Clicking on the Window / Outdoor Sun toggles Sunny Day <-> Starry Night!
                        val hitWindow = when (activeRoom) {
                            HouseRoom.LIVING_ROOM -> nx in 0.60f..0.90f && ny in 0.06f..0.32f
                            HouseRoom.SUNNY_BEDROOM -> nx in 0.34f..0.56f && ny in 0.06f..0.34f
                            HouseRoom.GARDEN_SUNROOM -> nx in 0.30f..0.94f && ny in 0.04f..0.42f
                            HouseRoom.ROYAL_CASTLE -> nx in 0.66f..0.84f && ny in 0.07f..0.34f
                            HouseRoom.OUTDOOR_CATIO -> nx in 0.58f..0.76f && ny in 0.01f..tubeTopNorm.coerceAtMost(0.18f)
                        }
                        // 3. Direct Cat Tap hitbox computed inside stage gestures so it never blocks the Bedroom lamp!
                        val catCenterXDp = stageWDp * 0.5f + stageCatOffsetXDp
                        val catCenterYDp = stageHDp * 0.5f + stageCatOffsetYDp
                        val hitCat = abs(tapDpX - catCenterXDp) <= 64f && abs(tapDpY - catCenterYDp) <= 64f
                        // 4. In Outdoor Catio, clicking the Overhead Pipe or Right Winter Tree Tower runs CATIO_TUBE!
                        val hitCatioTubeOrRightTower = activeRoom == HouseRoom.OUTDOOR_CATIO &&
                            ((nx in tubeLeftNorm..tubeRightNorm && ny in tubeTopNorm..tubeBottomNorm) ||
                                (nx in 0.70f..0.95f && ny in (tubeTopNorm - 0.05f).coerceAtLeast(0.05f)..0.86f))
                        // 5. Clicking on the Left Winter Tree / Cat Tree triggers climbing or scratching!
                        val hitCatTree = nx in 0.04f..0.30f && ny in 0.14f..0.88f
                        // 6. Clicking on the Woolen Yarn Ball on the floor triggers Wool Ball play!
                        val hitWoolBall = nx in 0.72f..0.90f && ny in 0.74f..0.95f
                        // 7. Clicking on interactive room decor (bookshelf, bed, monstera plant, throne, catio shelter/planter)!
                        val hitDecor = when (activeRoom) {
                            HouseRoom.LIVING_ROOM -> nx in 0.29f..0.46f && ny in 0.42f..0.72f
                            HouseRoom.SUNNY_BEDROOM -> nx in 0.56f..0.96f && ny in 0.40f..0.74f
                            HouseRoom.GARDEN_SUNROOM -> nx in 0.66f..0.98f && ny in 0.36f..0.76f
                            HouseRoom.ROYAL_CASTLE -> nx in 0.40f..0.76f && ny in 0.40f..0.74f
                            HouseRoom.OUTDOOR_CATIO -> nx in 0.32f..0.68f && ny in 0.48f..0.86f
                        }

                        val activeAction = latestCurrentAction
                        val hsState = latestHideAndSeek
                        val catBusy = actionLock.isBusy || activeAction != null || hsState.phase != HideAndSeekPhase.INACTIVE
                        val rareNow = latestRareEvent

                        // A. Interactive Hide-and-Seek search tap!
                        if (hsState.phase == HideAndSeekPhase.HIDING_WAIT_FOR_PLAYER) {
                            val spots = computeRoomHidingSpotsDp(activeRoom, wPx / density, hPx / density)
                            val tappedIndex = spots.indexOfFirst { spot ->
                                tapDpX in (spot.objectLeftDp - 14f)..(spot.objectLeftDp + spot.objectWidthDp + 14f) &&
                                    tapDpY in (spot.objectTopDp - 18f)..(spot.objectBottomDp + 18f)
                            }
                            if (tappedIndex >= 0) {
                                if (tappedIndex == hsState.spotIndex) {
                                    // FOUND Furrballs! Burst out right from that hiding spot!
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    CatSoundEngine.playRewardCollect()
                                    latestOnEarnCoins(15)
                                    latestOnAddAffection(22)
                                    dispatchSecretEvent(SecretEvent.HideAndSeekFound(spotIndex = tappedIndex))
                                    storyToast = latestStrings.format(
                                        "pet.found_hiding_toast",
                                        "name" to displayName,
                                        "spot" to latestStrings.spotTitle(spots[tappedIndex].spotTitle),
                                        "coins" to latestStrings.formatNumber(15)
                                    )
                                    hideAndSeekState = hsState.copy(
                                        phase = HideAndSeekPhase.FOUND_BURST,
                                        wrongGuessHint = null
                                    )
                                } else {
                                    CatSoundEngine.playSoftPop()
                                    storyToast = latestStrings.format(
                                        "pet.wrong_spot_toast",
                                        "spot" to latestStrings.spotTitle(spots[tappedIndex].spotTitle)
                                    )
                                    hideAndSeekState = hsState.copy(
                                        wrongGuessHint = spots[tappedIndex].spotTitle
                                    )
                                }
                                return@detectTapGestures
                            }
                        }

                        // B. Tap to catch Rare Visitors (only when cat is available so actions never overlap!)
                        if (!catBusy && rareNow != null) {
                            val (rx, ry) = computeRareEventNormalizedPosition(rareNow, idleClock.value)
                            val distSq = (nx - rx) * (nx - rx) + (ny - ry) * (ny - ry)
                            if (distSq < 0.030f) {
                                activeRareEvent = null
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                latestOnEarnCoins(rareNow.rewardCoins)
                                latestOnAddAffection(rareNow.rewardAffection)
                                latestOnCollectSticker(rareNow.sticker)
                                dispatchSecretEvent(SecretEvent.RareEventCaught(rareNow))
                                storyToast = latestStrings.format(
                                    "pet.rare_caught_toast",
                                    "emoji" to rareNow.emoji,
                                    "title" to latestStrings.rareEventTitle(rareNow),
                                    "coins" to latestStrings.formatNumber(rareNow.rewardCoins)
                                )
                                when (rareNow) {
                                    RareWorldEvent.FULL_MOON_ZOOMIES -> {
                                        CatSoundEngine.playRewardCollect()
                                        triggerAction(PetAction.RAINBOW_ZOOMIES, bypassMoodIgnore = true)
                                    }
                                    RareWorldEvent.RAIN_WINDOW_WATCH -> {
                                        CatSoundEngine.playRewardCollect()
                                        triggerAction(
                                            if (activeRoom == HouseRoom.OUTDOOR_CATIO) PetAction.WATCH_RAIN else PetAction.WINDOW_GAZE,
                                            bypassMoodIgnore = true
                                        )
                                    }
                                    RareWorldEvent.STAR_VISITOR -> {
                                        CatSoundEngine.playRewardCollect()
                                        triggerAction(PetAction.GALAXY_PURR, bypassMoodIgnore = true)
                                    }
                                    else -> CatSoundEngine.playRewardCollect()
                                }
                                return@detectTapGestures
                            }
                        }

                        when {
                            hitLamp -> {
                                val nextLamp = !isLampOn
                                isLampOn = nextLamp
                                CatSoundEngine.playSwitchClick()
                                latestOnEarnCoins(2)
                                dispatchSecretEvent(SecretEvent.LampToggled(nextLamp), lampOverride = nextLamp)
                                if (!catBusy) {
                                    reactToEnvironment(
                                        if (nextLamp) EnvironmentalCue.LAMP_ON else EnvironmentalCue.LAMP_OFF,
                                        lampOverride = nextLamp
                                    )
                                }
                            }
                            !catBusy && hitWindow -> {
                                val nextNight = !isWindowNight
                                isWindowNight = nextNight
                                val nextWeather = if (nextNight && weather != WorldWeather.FULL_MOON && weather != WorldWeather.GENTLE_RAIN) {
                                    WorldWeather.FULL_MOON
                                } else if (!nextNight && weather == WorldWeather.FULL_MOON) {
                                    WorldWeather.SUNNY_BREEZE
                                } else {
                                    weather
                                }
                                weather = nextWeather
                                CatSoundEngine.playSoftPop()
                                latestOnEarnCoins(2)
                                dispatchSecretEvent(SecretEvent.WindowToggled(nextNight), nightOverride = nextNight)
                                reactToEnvironment(
                                    if (nextNight) EnvironmentalCue.NIGHT_FELL else EnvironmentalCue.MORNING_BROKE,
                                    weatherOverride = nextWeather,
                                    nightOverride = nextNight
                                )
                            }
                            hitCat && hsState.phase == HideAndSeekPhase.INACTIVE -> {
                                handleCatPet(isTailPet = tapDpX > catCenterXDp + 14f)
                            }
                            hitWoolBall -> {
                                if (catBusy) showBusyFeedback() else triggerAction(PetAction.CATCH_BALL)
                            }
                            hitCatioTubeOrRightTower -> {
                                if (catBusy) showBusyFeedback() else triggerAction(PetAction.CATIO_TUBE)
                            }
                            hitCatTree -> {
                                if (catBusy) {
                                    showBusyFeedback()
                                } else {
                                    val treeAction = if (activeRoom == HouseRoom.OUTDOOR_CATIO) {
                                        if (ny < 0.58f) PetAction.CATIO_TUBE else PetAction.SCRATCH_WALL
                                    } else {
                                        if (ny < 0.50f) PetAction.CLIMB_WALL else PetAction.SCRATCH_WALL
                                    }
                                    triggerAction(treeAction)
                                }
                            }
                            !catBusy && hitDecor -> {
                                isDecorActive = !isDecorActive
                                CatSoundEngine.playSoftPop()
                                latestOnEarnCoins(2)
                                latestOnAddAffection(5)
                                dispatchSecretEvent(SecretEvent.DecorTapped)
                                if (activeRoom == HouseRoom.ROYAL_CASTLE) {
                                    triggerAction(PetAction.ROYAL_STRETCH, bypassMoodIgnore = true)
                                } else {
                                    triggerAction(PetAction.INVESTIGATE_FURNITURE, isAutonomous = true)
                                }
                            }
                            catBusy -> showBusyFeedback()
                        }
                    }
                }
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onDragStart = {
                            if (actionLock.isBusy || latestCurrentAction != null || latestHideAndSeek.phase != HideAndSeekPhase.INACTIVE) {
                                showBusyFeedback()
                                return@detectHorizontalDragGestures
                            }
                            isDraggingTrain = true
                            triggerAction(PetAction.CARDBOARD_BOX, bypassMoodIgnore = true)
                        },
                        onDragEnd = { isDraggingTrain = false },
                        onDragCancel = { isDraggingTrain = false },
                        onHorizontalDrag = { change, dragAmount ->
                            if (latestCurrentAction != PetAction.CARDBOARD_BOX || !isDraggingTrain) return@detectHorizontalDragGestures
                            if (latestHideAndSeek.phase != HideAndSeekPhase.INACTIVE) return@detectHorizontalDragGestures
                            change.consume()
                            if (abs(dragAmount) > 0.5f) {
                                boxTrainDirection = if (dragAmount >= 0f) 1f else -1f
                            }
                            val widthPx = size.width.coerceAtLeast(1).toFloat()
                            boxTrainXFraction = (boxTrainXFraction + (dragAmount / widthPx) * 0.85f)
                                .coerceIn(-0.28f, 0.28f)
                        }
                    )
                }
        ) {
            val stageWidthDp = maxWidth
            val stageHeightDp = maxHeight
            val p = progress.value
            val hsPhase = hideAndSeekState.phase
            val hsProg = hideAndSeekAnim.value

            // Camera scrolls 100% to the LEFT when the cat takes a shower in the bathtub so the Bathroom fills the screen!
            val cameraPanFraction = if (currentAction == PetAction.SHOWER_BREAK) {
                when {
                    p < 0.14f -> (p / 0.14f).coerceIn(0f, 1f)
                    p < 0.86f -> 1f
                    else -> ((1f - p) / 0.14f).coerceIn(0f, 1f)
                }
            } else {
                0f
            }

            val activeSpotIndex = if (hsPhase != HideAndSeekPhase.INACTIVE) hideAndSeekState.spotIndex else hideSpotIndex
            val isBehindHidingObject = if (hsPhase != HideAndSeekPhase.INACTIVE) {
                isCatBehindHideAndSeekSpot(hsPhase, hsProg)
            } else {
                isCatBehindRoomHidingObject(currentAction, p)
            }
            val hidingShakeDp = when {
                hsPhase == HideAndSeekPhase.HIDING_WAIT_FOR_PLAYER -> {
                    val pulseWindow = (idleClock.value % 4.0f)
                    if (pulseWindow < 0.65f) sin(pulseWindow * PI.toFloat() * 12f) * 3.0f else 0f
                }
                hsPhase == HideAndSeekPhase.FOUND_BURST -> {
                    computeHidingObjectShakeDp(PetAction.GO_HIDE_BURST, 0.64f + hsProg * 0.36f)
                }
                else -> computeHidingObjectShakeDp(currentAction, p)
            }
            val hidingDisturbance = when (hsPhase) {
                HideAndSeekPhase.HIDING_WAIT_FOR_PLAYER -> 1f
                HideAndSeekPhase.ENTERING -> if (hsProg > 0.75f) ((hsProg - 0.75f) / 0.25f).coerceIn(0f, 1f) else 0f
                HideAndSeekPhase.FOUND_BURST -> (1f - hsProg * 2f).coerceIn(0f, 1f)
                HideAndSeekPhase.INACTIVE -> computeHidingObjectDisturbance(currentAction, p)
            }

            val effectiveGaze = remember(activeRareEvent, idleClock.value, gazeTargetX, gazeTargetY) {
                val rare = activeRareEvent
                if (rare != null) {
                    val (rx, ry) = computeRareEventNormalizedPosition(rare, idleClock.value)
                    ((rx - 0.5f) * 2.1f).coerceIn(-1f, 1f) to ((ry - 0.62f) * 2.1f).coerceIn(-1f, 1f)
                } else {
                    gazeTargetX to gazeTargetY
                }
            }

            val rawCatPose = remember(
                currentAction,
                p,
                hsPhase,
                hsProg,
                idleClock.value,
                stageWidthDp,
                stageHeightDp,
                boxTrainXFraction,
                boxTrainDirection,
                waterCupPropIndex,
                selectedRoom,
                hideVariantIndex,
                activeSpotIndex,
                effectiveGaze,
                activeTailPose,
                activeSitStyle,
                activeMovementPattern
            ) {
                if (hsPhase != HideAndSeekPhase.INACTIVE) {
                    computeHideAndSeekCatPose(
                        phase = hsPhase,
                        phaseProgress = hsProg,
                        idleTimeSec = idleClock.value,
                        room = selectedRoom,
                        spotIndex = activeSpotIndex,
                        stageWidthDp = stageWidthDp.value,
                        stageHeightDp = stageHeightDp.value
                    )
                } else {
                    computeRealisticCatPose(
                        action = currentAction,
                        progress = p,
                        idleTimeSec = idleClock.value,
                        stageWidthDp = stageWidthDp.value,
                        stageHeightDp = stageHeightDp.value,
                        boxTrainXFraction = boxTrainXFraction,
                        boxTrainDirection = boxTrainDirection,
                        waterCupPropIndex = waterCupPropIndex,
                        selectedRoom = selectedRoom,
                        hideVariantIndex = hideVariantIndex,
                        hideSpotIndex = activeSpotIndex,
                        gazeTargetX = effectiveGaze.first,
                        gazeTargetY = effectiveGaze.second,
                        preferredTailPose = activeTailPose,
                        preferredSitStyle = activeSitStyle,
                        movementPattern = activeMovementPattern
                    )
                }
            }
            // Capture the previous rendered pose on the exact frame a state key changes so transitions NEVER snap!
            if (poseBlendHolder.lastKey != null && poseBlendHolder.lastKey != poseBlendKey) {
                poseBlendHolder.fromPose = poseBlendHolder.lastPose
                poseBlendHolder.lastKey = poseBlendKey
            } else if (poseBlendHolder.lastKey == null) {
                poseBlendHolder.lastKey = poseBlendKey
            }
            val effectiveBlendT = if (activeBlendKey != poseBlendKey) 0f else poseBlendAnim.value
            val catPose = poseBlendHolder.fromPose?.let { from ->
                if (effectiveBlendT < 0.999f) lerpCatPose(from, rawCatPose, effectiveBlendT) else rawCatPose
            } ?: rawCatPose
            poseBlendHolder.lastPose = catPose
            SideEffect {
                stageCatOffsetXDp = catPose.offsetXDp
                stageCatOffsetYDp = catPose.offsetYDp
            }

            // House Interior Background + Ghibli Atmosphere + Bathroom Transition + Cat Tree + Yarn Ball + Background Action Props
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val floorTop = h * 0.70f
                val cameraScrollRightPx = w * cameraPanFraction
                val hidingShakePx = hidingShakeDp.dp.toPx()

                // 1. HOUSE ROOM (Slides completely to the right when panning left to the Bathroom)
                if (cameraPanFraction < 1f) {
                    withTransform({
                        translate(left = cameraScrollRightPx, top = 0f)
                    }) {
                        drawHouseRoomInterior(
                            room = selectedRoom,
                            w = w,
                            h = h,
                            floorTop = floorTop,
                            isLampOn = isLampOn,
                            isWindowNight = isWindowNight,
                            isDecorActive = isDecorActive,
                            idleTimeSec = idleClock.value,
                            weather = weather,
                            bedColor = bedColor,
                            occludingSpotIndex = if (isBehindHidingObject) activeSpotIndex else -1,
                            hidingShakePx = if (!isBehindHidingObject) hidingShakePx else 0f,
                            hidingDisturbance = hidingDisturbance,
                            season = activeSeason
                        )

                        // Seasonal theme decorations, blossoms/leaves/snow/holiday lights & Halloween black cats!
                        drawSeasonalRoomDecorations(
                            season = activeSeason,
                            room = selectedRoom,
                            w = w,
                            h = h,
                            floorTop = floorTop,
                            idleTimeSec = idleClock.value,
                            isWindowNight = isWindowNight
                        )

                        // Studio Ghibli sunlit shafts, dust motes, sakura petals, Catio birds & puddles, Palace trophies
                        drawGhibliAtmosphereLayer(
                            room = selectedRoom,
                            weather = weather,
                            isWindowNight = isWindowNight,
                            w = w,
                            h = h,
                            floorTop = floorTop,
                            idleTimeSec = idleClock.value,
                            collectedStickersCount = collectedStickers.size,
                            season = activeSeason
                        )

                        val pomSwing = if (
                            currentAction == PetAction.CLIMB_WALL ||
                            currentAction == PetAction.SCRATCH_WALL ||
                            currentAction == PetAction.CATIO_TUBE
                        ) {
                            sin(p * PI.toFloat() * 10f) * 12.dp.toPx()
                        } else {
                            sin(idleClock.value * 2f) * 3.dp.toPx()
                        }
                        if (selectedRoom == HouseRoom.OUTDOOR_CATIO) {
                            drawOutdoorCatioTowersAndTube(
                                w = w,
                                h = h,
                                floorTop = floorTop,
                                propColor = propColor,
                                pomSwing = pomSwing,
                                showScratchMarks = currentAction == PetAction.SCRATCH_WALL,
                                scratchProgress = p
                            )
                        } else {
                            drawMultiTierCatTree(
                                w = w,
                                h = h,
                                floorTop = floorTop,
                                propColor = propColor,
                                pomSwing = pomSwing,
                                showScratchMarks = currentAction == PetAction.SCRATCH_WALL,
                                scratchProgress = p
                            )
                        }

                        val woolBallX: Float
                        val woolBallY: Float
                        val woolBallRotation: Float
                        if (currentAction == PetAction.CATCH_BALL) {
                            val pounceDone = p >= 0.32f
                            woolBallX = if (!pounceDone) {
                                w * (0.80f - (p / 0.32f) * 0.16f)
                            } else {
                                w * 0.64f + sin((p - 0.32f) * PI.toFloat() * 10f) * 10.dp.toPx()
                            }
                            woolBallY = if (!pounceDone) {
                                val t = p / 0.32f
                                h * 0.85f - abs(sin(t * PI.toFloat() * 2f)) * 22.dp.toPx()
                            } else {
                                h * 0.86f
                            }
                            woolBallRotation = p * 720f
                        } else {
                            woolBallX = w * 0.80f
                            woolBallY = floorTop + (h - floorTop) * 0.52f
                            woolBallRotation = 0f
                        }
                        drawWoolenYarnBall(
                            center = Offset(woolBallX, woolBallY),
                            radius = 18.dp.toPx(),
                            woolColor = propColor,
                            rotationDeg = woolBallRotation
                        )

                        // Cozy Evening Dim Overlay when user clicks the Lamp to turn it OFF!
                        if (!isLampOn) {
                            drawRect(
                                color = Color(0xFF1A237E).copy(alpha = 0.24f),
                                topLeft = Offset.Zero,
                                size = Size(w, h)
                            )
                        }
                    }
                }

                // 2. FULL BATHROOM ROOM (Slides in from the left to fill 100% of wall & floor during SHOWER_BREAK)
                if (cameraPanFraction > 0f) {
                    withTransform({
                        translate(left = -w * (1f - cameraPanFraction), top = 0f)
                    }) {
                        drawFullBathroomScene(
                            w = w,
                            h = h,
                            floorTop = floorTop,
                            propColor = propColor
                        )
                    }
                }

                // 3. BACKGROUND LAYER OF ACTIVE PROPS (Bathtub back basin, Toilet tray, Box back wall, Cushion)
                drawActivePropBackgroundLayer(
                    action = currentAction,
                    progress = p,
                    w = w,
                    h = h,
                    floorTop = floorTop,
                    propColor = propColor,
                    cameraPanFraction = cameraPanFraction,
                    boxTrainXFraction = boxTrainXFraction,
                    waterCupPropIndex = waterCupPropIndex
                )
            }

            // THE ARTICULATED REALISTIC CAT (150.dp full size, tail-aware petting & equipped Ghibli accessory!)
            // Taps are handled inside the stage detector after lamp & window hitboxes so overlapping zones never block controls.
            RealisticCatView(
                primaryColor = primaryColor,
                secondaryColor = secondaryColor,
                eyeColor = eyeColor,
                rightEyeColor = rightEyeColor,
                accessory = equippedAccessory,
                pose = catPose,
                modifier = Modifier
                    .size(150.dp)
                    .align(Alignment.Center)
                    .offset {
                        IntOffset(
                            x = catPose.offsetXDp.dp.roundToPx(),
                            y = catPose.offsetYDp.dp.roundToPx()
                        )
                    }
            )

            // E. FOREGROUND LAYER OF PERSISTENT OCCLUDING ROOM OBJECTS + RARE EVENTS + SPECIAL EFFECTS + PROPS
            Canvas(modifier = Modifier.fillMaxSize()) {
                val floorTop = size.height * 0.70f
                if (isBehindHidingObject && cameraPanFraction < 1f) {
                    withTransform({
                        translate(left = size.width * cameraPanFraction, top = 0f)
                    }) {
                        drawRoomHidingObjectForeground(
                            room = selectedRoom,
                            spotIndex = activeSpotIndex,
                            w = size.width,
                            h = size.height,
                            floorTop = floorTop,
                            isLampOn = isLampOn,
                            isDecorActive = isDecorActive,
                            idleTimeSec = idleClock.value,
                            shakePx = hidingShakeDp.dp.toPx(),
                            disturbance = hidingDisturbance,
                            applyNightTint = !isLampOn,
                            bedColor = bedColor
                        )
                    }
                }
                if (selectedRoom == HouseRoom.OUTDOOR_CATIO && cameraPanFraction < 1f) {
                    withTransform({
                        translate(left = size.width * cameraPanFraction, top = 0f)
                    }) {
                        drawOutdoorCatioTubeForegroundOverlay(
                            w = size.width,
                            h = size.height
                        )
                    }
                }
                drawActivePropForegroundLayer(
                    action = currentAction,
                    progress = p,
                    w = size.width,
                    h = size.height,
                    floorTop = floorTop,
                    propColor = propColor,
                    selectedRoom = selectedRoom,
                    cameraPanFraction = cameraPanFraction,
                    boxTrainXFraction = boxTrainXFraction,
                    boxTrainDirection = boxTrainDirection,
                    waterCupPropIndex = waterCupPropIndex
                )
                drawSpecialReactionAndAffectionEffects(
                    action = currentAction,
                    progress = p,
                    w = size.width,
                    h = size.height,
                    catOffsetXDp = catPose.offsetXDp,
                    catOffsetYDp = catPose.offsetYDp,
                    showDreamBubble = showDreamBubble && currentAction == PetAction.SLEEP_NAP,
                    heartBurstProgress = heartBurstAnim.value,
                    heartBurstCount = heartBurstCount,
                    idleTimeSec = idleClock.value
                )
                if (cameraPanFraction < 0.2f) {
                    drawRareWorldEventOverlay(
                        event = activeRareEvent,
                        w = size.width,
                        h = size.height,
                        idleTimeSec = idleClock.value
                    )
                }
            }

            // Room identity & purpose pill in top-left corner (tappable -> Rooms tab in Studio!)
            if (cameraPanFraction < 0.3f) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = GhibliWashi.copy(alpha = 0.94f),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                        .border(1.dp, ShellBorder, RoundedCornerShape(12.dp))
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(role = Role.Button) {
                            if (isNavLocked) {
                                showBusyFeedback()
                            } else {
                                CatSoundEngine.playMenuNavigate()
                                studioInitialTab = 1
                                showCustomizeDialog = true
                            }
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = AppIcons.iconForRoom(selectedRoom),
                            contentDescription = null,
                            tint = CatOrangeDark,
                            modifier = Modifier.size(14.dp)
                        )
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = stripUiEmojis(strings.roomTitle(selectedRoom)),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = CatBrownText
                                )
                                if (isTodayFavoriteRoom) {
                                    Icon(
                                        imageVector = AppIcons.Star,
                                        contentDescription = null,
                                        tint = GhibliGold,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                            Text(
                                text = stripUiEmojis(strings.roomPurpose(selectedRoom)),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MutedSlateText
                            )
                        }
                    }
                }
            }

            // Passive Hide-and-Seek prompt banner (when actively waiting for player to tap hiding object)
            if (hsPhase == HideAndSeekPhase.HIDING_WAIT_FOR_PLAYER) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = GhibliWashi.copy(alpha = 0.94f),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .border(1.dp, ShellBorder, RoundedCornerShape(16.dp))
                ) {
                    Text(
                        text = stripUiEmojis(strings.format("pet.hiding_banner", "name" to displayName)),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = CatBrownText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            // Story, weather & reward feedback toast at bottom of room stage
            AnimatedVisibility(
                visible = storyToast != null && hsPhase != HideAndSeekPhase.HIDING_WAIT_FOR_PLAYER,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                storyToast?.let { toastMsg ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = GhibliWashi.copy(alpha = 0.95f),
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .border(1.dp, ShellBorder, RoundedCornerShape(16.dp))
                            .clickable { storyToast = null }
                    ) {
                        Text(
                            text = stripUiEmojis(toastMsg),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = CatBrownText,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            // Display activity/status pill ONLY for the 5 core Care actions (Cat Nap, Fish, Milk, Toilet, Shower);
            // hide all non-care activity labels cleanly with zero empty placeholders or gaps!
            val activeCareForPill = currentAction?.takeIf { it.isCareAction }
            if (activeCareForPill != null) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = WarmAmberSoft.copy(alpha = 0.95f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                        .border(1.dp, ShellBorder, RoundedCornerShape(16.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = AppIcons.iconForCareAction(activeCareForPill),
                                contentDescription = null,
                                tint = CatOrangeDark,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = stripUiEmojis(
                                    strings.format(
                                        "pet.care_pill",
                                        "emoji" to "",
                                        "name" to displayName,
                                        "activity" to strings.actionBusyLabel(activeCareForPill)
                                    )
                                ),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = CatBrownText
                            )
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        LinearProgressIndicator(
                            progress = { p.coerceIn(0f, 1f) },
                            color = CatOrange,
                            trackColor = CatSurface,
                            modifier = Modifier
                                .width(120.dp)
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                        )
                    }
                }
            }
        }
        }

        val playfulActionPool = remember {
            listOf(
                PetAction.ROLL,
                PetAction.JUMPING_AROUND,
                PetAction.WAIT_AND_POUNCE,
                PetAction.KNEADING,
                PetAction.PURR,
                PetAction.MEOW,
                PetAction.BELLY_RUB,
                PetAction.CATCH_BALL,
                PetAction.RUB_WHISKERS,
                PetAction.BIG_YAWN,
                PetAction.PLAY_BOW,
                PetAction.CAT_LOAF
            )
        }
        val playButtonLabel = remember(strings) {
            val localized = strings["pet.nav.play"]
            stripUiEmojis(localized).takeIf { it.isNotBlank() && !localized.startsWith("pet.") } ?: "Play"
        }

        val carePlayDock: @Composable (Boolean) -> Unit = { isVerticalGrid ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ShellBorder, RoundedCornerShape(22.dp)),
                shape = RoundedCornerShape(22.dp),
                color = CatSurface
            ) {
                if (isVerticalGrid) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val gridItems: List<PetAction?> = PetAction.careActions + listOf(null)
                        gridItems.chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                pair.forEach { maybeAction ->
                                    if (maybeAction != null) {
                                        ModernCareDockButton(
                                            icon = AppIcons.iconForCareAction(maybeAction),
                                            title = stripUiEmojis(strings.actionTitle(maybeAction)),
                                            isSelected = currentAction == maybeAction,
                                            enabled = !isBusyLocked,
                                            onClick = { triggerAction(maybeAction, bypassMoodIgnore = true) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    } else {
                                        ModernCareDockButton(
                                            icon = AppIcons.PlayAction,
                                            title = playButtonLabel,
                                            isSelected = currentAction != null && !currentAction!!.isCareAction,
                                            enabled = !isBusyLocked,
                                            onClick = {
                                                val chosen = playfulActionPool.random()
                                                triggerAction(chosen, bypassMoodIgnore = true)
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PetAction.careActions.forEach { careAction ->
                            val isSelected = currentAction == careAction
                            val enabled = !isBusyLocked
                            ModernCareDockButton(
                                icon = AppIcons.iconForCareAction(careAction),
                                title = stripUiEmojis(strings.actionTitle(careAction)),
                                isSelected = isSelected,
                                enabled = enabled,
                                onClick = { triggerAction(careAction, bypassMoodIgnore = true) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        ModernCareDockButton(
                            icon = AppIcons.PlayAction,
                            title = playButtonLabel,
                            isSelected = currentAction != null && !currentAction!!.isCareAction,
                            enabled = !isBusyLocked,
                            onClick = {
                                val chosen = playfulActionPool.random()
                                triggerAction(chosen, bypassMoodIgnore = true)
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        if (isLandscapeSplit) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    topNavBar()
                    Spacer(modifier = Modifier.height(6.dp))
                    roomStage(
                        Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    )
                }
                Column(
                    modifier = Modifier
                        .width(220.dp)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    bondWeatherStrip()
                    carePlayDock(true)
                }
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                topNavBar()
                Spacer(modifier = Modifier.height(6.dp))
                bondWeatherStrip()
                Spacer(modifier = Modifier.height(6.dp))
                roomStage(
                    Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
                Spacer(modifier = Modifier.height(8.dp))
                carePlayDock(false)
            }
        }

        // Passive, non-blocking auto-dismissing discovery toast at top of screen
        SecretDiscoveryBanner(
            secret = activeDiscoveryReveal,
            queuedRemainingCount = (discoveryRevealQueue.size - 1).coerceAtLeast(0),
            onOpenJournal = {
                discoveryRevealQueue = discoveryRevealQueue.drop(1)
                journalInitialTab = 2
                showJournalDialog = true
            },
            onDismiss = {
                discoveryRevealQueue = discoveryRevealQueue.drop(1)
            },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 6.dp)
        )
    }

    if (showCustomizeDialog) {
        CatCustomizationDialog(
            catName = catName,
            primaryColor = primaryColor,
            secondaryColor = secondaryColor,
            eyeColor = eyeColor,
            rightEyeColor = rightEyeColor,
            equippedAccessory = equippedAccessory,
            propColor = propColor,
            bedColor = bedColor,
            selectedRoom = selectedRoom,
            pawCoins = pawCoins,
            unlockedIds = unlockedIds,
            initialTab = studioInitialTab,
            appLanguage = appLanguage,
            onSelectLanguage = onSelectLanguage,
            onUnlockItem = onUnlockItem,
            onSelectCatProfile = onSelectCatProfile,
            onSelectPropColor = onSelectPropColor,
            onSelectBedColor = onSelectBedColor,
            onSelectRoom = onSelectRoom,
            onDismiss = { showCustomizeDialog = false }
        )
    }

    if (showJournalDialog) {
        CutieKatJournalDialog(
            catName = catName,
            catNickname = catNickname,
            primaryColor = primaryColor,
            secondaryColor = secondaryColor,
            eyeColor = eyeColor,
            rightEyeColor = rightEyeColor,
            equippedAccessory = equippedAccessory,
            selectedRoom = selectedRoom,
            dailyFavoriteRoom = dailyFavoriteRoom,
            sessionMood = liveMood,
            affectionXp = affectionXp,
            pawCoins = pawCoins,
            unlockedIds = unlockedIds,
            discoveredSecrets = discoveredSecrets,
            discoveredSecretRecords = discoveredSecretRecords,
            collectedStickers = collectedStickers,
            toyUsageCounts = toyUsageCounts,
            initialTab = journalInitialTab,
            onUpdateNickname = { newName ->
                onUpdateNickname(newName)
                if (newName.trim().isNotEmpty()) {
                    dispatchSecretEvent(SecretEvent.NicknameSaved(newName.trim()))
                }
            },
            onUnlockItem = onUnlockItem,
            onSelectAccessory = { acc ->
                onSelectAccessory(acc)
                reactToEnvironment(EnvironmentalCue.EQUIPPED_OUTFIT, accessoryOverride = acc)
            },
            onTriggerSpecialReaction = { special ->
                triggerAction(special, bypassMoodIgnore = true)
            },
            onDismiss = { showJournalDialog = false }
        )
    }
}

internal val BEDROOM_BEDSHEET_COLOR = CatCustomizationCatalog.DEFAULT_BED_COLOR
internal val BEDROOM_BEDSHEET_BORDER = CatCustomizationCatalog.deriveBedBorderColor(CatCustomizationCatalog.DEFAULT_BED_COLOR)
internal val BEDROOM_CURTAIN_COLOR = Color(0xFFF4EFE4)

private fun Color.applyRoomLampTint(dim: Boolean): Color {
    if (!dim) return this
    val k = 0.36f
    return Color(
        red = red * (1f - k) + 0.10f * k,
        green = green * (1f - k) + 0.12f * k,
        blue = blue * (1f - k) + 0.36f * k,
        alpha = alpha
    )
}

private fun DrawScope.drawHouseRoomInterior(
    room: HouseRoom,
    w: Float,
    h: Float,
    floorTop: Float,
    isLampOn: Boolean,
    isWindowNight: Boolean,
    isDecorActive: Boolean,
    idleTimeSec: Float,
    weather: WorldWeather = WorldWeather.SUNNY_BREEZE,
    bedColor: Color = CatCustomizationCatalog.DEFAULT_BED_COLOR,
    occludingSpotIndex: Int = -1,
    hidingShakePx: Float = 0f,
    hidingDisturbance: Float = 0f,
    season: SeasonalTheme = SeasonalTheme.SPRING
) {
    when (room) {
        HouseRoom.LIVING_ROOM -> drawLivingRoomEnvironment(room, w, h, floorTop, isLampOn, isWindowNight, isDecorActive, weather, idleTimeSec, season)
        HouseRoom.SUNNY_BEDROOM -> drawSunnyBedroomEnvironment(room, w, h, floorTop, isLampOn, isWindowNight, isDecorActive, weather, idleTimeSec, bedColor, season)
        HouseRoom.GARDEN_SUNROOM -> drawGardenSunroomEnvironment(room, w, h, floorTop, isLampOn, isWindowNight, isDecorActive, weather, idleTimeSec, season)
        HouseRoom.ROYAL_CASTLE -> drawRoyalPalaceEnvironment(room, w, h, floorTop, isLampOn, isWindowNight, isDecorActive, weather, idleTimeSec, season)
        HouseRoom.OUTDOOR_CATIO -> drawOutdoorCatioEnvironment(room, w, h, floorTop, isLampOn, isWindowNight, isDecorActive, idleTimeSec, weather, season)
    }
    // Draw EVERY persistent room hiding object that is not currently occluding Furrballs in Layer 3
    val dpPx = 1.dp.toPx()
    val spotsCount = computeRoomHidingSpotsDp(room, w / dpPx, h / dpPx).size
    for (idx in 0 until spotsCount) {
        if (idx != occludingSpotIndex) {
            drawRoomHidingObjectForeground(
                room = room,
                spotIndex = idx,
                w = w,
                h = h,
                floorTop = floorTop,
                isLampOn = isLampOn,
                isDecorActive = isDecorActive,
                idleTimeSec = idleTimeSec,
                shakePx = hidingShakePx,
                disturbance = hidingDisturbance,
                applyNightTint = false,
                bedColor = bedColor
            )
        }
    }
}

/**
 * Draws the persistent occluding hiding object (`spotIndex`) that ALREADY exists in each room.
 * Rendered behind the cat during normal play and in front of the cat while Furrballs physically
 * enters, conceals behind/inside, shakes, peeks from, and bursts out of it.
 */
private fun DrawScope.drawRoomHidingObjectForeground(
    room: HouseRoom,
    spotIndex: Int = 0,
    w: Float,
    h: Float,
    floorTop: Float,
    isLampOn: Boolean,
    isDecorActive: Boolean,
    idleTimeSec: Float,
    shakePx: Float,
    disturbance: Float,
    applyNightTint: Boolean,
    bedColor: Color = CatCustomizationCatalog.DEFAULT_BED_COLOR
) {
    val dpPx = 1.dp.toPx()
    val spot = computeRoomHidingSpotDp(room, w / dpPx, h / dpPx, spotIndex)
    val left = spot.objectLeftDp * dpPx
    val top = spot.objectTopDp * dpPx
    val objW = spot.objectWidthDp * dpPx
    val objH = spot.objectHeightDp * dpPx
    val bottom = spot.objectBottomDp * dpPx
    val wobbleDeg = (shakePx / dpPx) * 0.45f

    withTransform({
        translate(left = shakePx, top = 0f)
        if (wobbleDeg != 0f) {
            rotate(degrees = wobbleDeg, pivot = Offset(left + objW * 0.5f, bottom))
        }
    }) {
        when (spot.spotId) {
            "living_cupboard" -> {
                // Chic Japanese Walnut Bookshelf with Sliding Shoji Cupboard below & Golden Cat Trophy Easter Egg!
                val wood = Color(0xFF7A563E).applyRoomLampTint(applyNightTint)
                val darkWood = Color(0xFF4E342E).applyRoomLampTint(applyNightTint)
                val washiPaper = Color(0xFFFAF3E3).applyRoomLampTint(applyNightTint)
                val bookCols = listOf(
                    Color(0xFFD86B56).applyRoomLampTint(applyNightTint),
                    Color(0xFF5D8AA8).applyRoomLampTint(applyNightTint),
                    Color(0xFFE5B552).applyRoomLampTint(applyNightTint),
                    Color(0xFF6B8E68).applyRoomLampTint(applyNightTint)
                )
                drawRoundRect(wood, Offset(left, top), Size(objW, objH), CornerRadius(6f * dpPx, 6f * dpPx))
                // Upper bookshelf alcove with Ghibli art books & ceramic matcha teacup
                val upperH = objH * 0.42f
                drawRect(darkWood, Offset(left + 5f * dpPx, top + 6f * dpPx), Size(objW - 10f * dpPx, upperH))
                bookCols.forEachIndexed { idx, bColor ->
                    val popY = if (isDecorActive && idx == 1) -4f * dpPx else 0f
                    drawRect(
                        bColor,
                        Offset(left + 9f * dpPx + idx * 10f * dpPx, top + 10f * dpPx + popY),
                        Size(8f * dpPx, upperH - 6f * dpPx)
                    )
                }
                // Ceramic Matcha Teapot resting on right side of shelf
                drawCircle(Color(0xFF7CB342).applyRoomLampTint(applyNightTint), radius = 5.5f * dpPx, center = Offset(left + objW - 14f * dpPx, top + upperH - 2f * dpPx))
                // Lower Sliding Shoji Paper Cupboard (visibly slides slightly open when Furrballs peeks/hides inside!)
                val cupTop = top + upperH + 10f * dpPx
                val cupH = (bottom - cupTop - 4f * dpPx).coerceAtLeast(24f * dpPx)
                val slideOffset = disturbance * 5f * dpPx
                drawRect(darkWood, Offset(left + 5f * dpPx, cupTop), Size(objW - 10f * dpPx, cupH))
                drawRoundRect(
                    washiPaper,
                    Offset(left + 7f * dpPx - slideOffset, cupTop + 2f * dpPx),
                    Size(objW - 14f * dpPx, cupH - 4f * dpPx),
                    CornerRadius(3f * dpPx, 3f * dpPx)
                )
                // Shoji wooden kumiko lattice lines
                drawLine(wood, Offset(left + objW * 0.5f - slideOffset, cupTop + 2f * dpPx), Offset(left + objW * 0.5f - slideOffset, cupTop + cupH - 2f * dpPx), strokeWidth = 1.6f * dpPx)
                drawLine(wood, Offset(left + 7f * dpPx - slideOffset, cupTop + cupH * 0.5f), Offset(left + objW - 7f * dpPx - slideOffset, cupTop + cupH * 0.5f), strokeWidth = 1.6f * dpPx)
                if (isDecorActive) {
                    // Easter egg: Golden Cat Trophy pops atop the walnut bookshelf!
                    drawCircle(Color(0xFFFFD54F), radius = 7f * dpPx, center = Offset(left + objW * 0.5f, top - 7f * dpPx))
                }
                return@withTransform
            }

            "bedroom_wardrobe" -> {
                // Chic Hinoki Wood Low Wardrobe / Nightstand Cabinet with Glowing Washi Bedside Lamp!
                val hinoki = Color(0xFFA1826A).applyRoomLampTint(applyNightTint)
                val drawer = Color(0xFF84644E).applyRoomLampTint(applyNightTint)
                val knob = Color(0xFFFFD54F).applyRoomLampTint(applyNightTint)
                drawRoundRect(hinoki, Offset(left, top), Size(objW, objH), CornerRadius(6f * dpPx, 6f * dpPx))
                drawRoundRect(drawer, Offset(left + 6f * dpPx, top + 8f * dpPx), Size(objW - 12f * dpPx, objH * 0.36f), CornerRadius(4f * dpPx, 4f * dpPx))
                drawRoundRect(drawer, Offset(left + 6f * dpPx, top + objH * 0.52f), Size(objW - 12f * dpPx, objH * 0.38f), CornerRadius(4f * dpPx, 4f * dpPx))
                drawCircle(knob, radius = 3f * dpPx, center = Offset(left + objW * 0.5f, top + objH * 0.26f))
                drawCircle(knob, radius = 3f * dpPx, center = Offset(left + objW * 0.5f, top + objH * 0.71f))
                // Glowing Ceramic Washi Bedside Lamp perched on top
                val lampCX = left + objW * 0.5f
                if (isLampOn) {
                    drawCircle(Color(0xFFFFF59D).copy(alpha = 0.42f), radius = 24f * dpPx, center = Offset(lampCX, top - 16f * dpPx))
                }
                drawRoundRect(Color(0xFFD7C8B6).applyRoomLampTint(applyNightTint), Offset(lampCX - 6f * dpPx, top - 11f * dpPx), Size(12f * dpPx, 11f * dpPx), CornerRadius(4f * dpPx, 4f * dpPx))
                val shade = Path().apply {
                    moveTo(lampCX - 10f * dpPx, top - 26f * dpPx)
                    lineTo(lampCX + 10f * dpPx, top - 26f * dpPx)
                    lineTo(lampCX + 15f * dpPx, top - 10f * dpPx)
                    lineTo(lampCX - 15f * dpPx, top - 10f * dpPx)
                    close()
                }
                drawPath(shade, color = if (isLampOn) Color(0xFFFFF8DC) else Color(0xFFB0BEC5).applyRoomLampTint(applyNightTint))
                drawPath(shade, color = Color(0xFFC5A888).applyRoomLampTint(applyNightTint), style = Stroke(width = 1.8f * dpPx))
                return@withTransform
            }

            "sunroom_bench" -> {
                // Woven Rattan Sunroom Conservatory Bench with Draped Botanical Linen Skirt!
                val rattan = Color(0xFFC29563).applyRoomLampTint(applyNightTint)
                val rattanDark = Color(0xFF9C7245).applyRoomLampTint(applyNightTint)
                val cushion = Color(0xFF88B085).applyRoomLampTint(applyNightTint)
                val skirt = Color(0xFFA5C8A0).applyRoomLampTint(applyNightTint)
                drawRoundRect(rattan, Offset(left + 4f * dpPx, top), Size(objW - 8f * dpPx, objH * 0.52f), CornerRadius(10f * dpPx, 10f * dpPx), style = Stroke(width = 4.5f * dpPx))
                for (slat in 1..5) {
                    val sx = left + 4f * dpPx + (objW - 8f * dpPx) * (slat / 6f)
                    drawLine(rattan, Offset(sx, top + 2f * dpPx), Offset(sx, top + objH * 0.50f), strokeWidth = 2.4f * dpPx)
                }
                // Botanical seat cushion & draped linen skirt concealing hiding cat underneath
                val sway = disturbance * sin(idleTimeSec * 9f) * 2.5f * dpPx
                drawRoundRect(cushion, Offset(left, top + objH * 0.42f), Size(objW, objH * 0.22f), CornerRadius(8f * dpPx, 8f * dpPx))
                drawRoundRect(skirt, Offset(left + 4f * dpPx + sway * 0.4f, top + objH * 0.56f), Size(objW - 8f * dpPx, objH * 0.40f), CornerRadius(6f * dpPx, 6f * dpPx))
                drawLine(rattanDark, Offset(left + 8f * dpPx, top + objH * 0.62f), Offset(left + 8f * dpPx, bottom + 2f * dpPx), strokeWidth = 4f * dpPx, cap = StrokeCap.Round)
                drawLine(rattanDark, Offset(left + objW - 8f * dpPx, top + objH * 0.62f), Offset(left + objW - 8f * dpPx, bottom + 2f * dpPx), strokeWidth = 4f * dpPx, cap = StrokeCap.Round)
                return@withTransform
            }

            "palace_left_drape", "palace_right_drape" -> {
                // Fluted Marble Palace Column Draped with Lush Plum-Velvet Curtain & Golden Tieback!
                val marble = Color(0xFFF3EFE8).applyRoomLampTint(applyNightTint)
                val gold = Color(0xFFD9A33E).applyRoomLampTint(applyNightTint)
                val velvet = Color(0xFF7B2D8E).applyRoomLampTint(applyNightTint)
                val velvetLight = Color(0xFF9C42B0).applyRoomLampTint(applyNightTint)
                val cx = left + objW * 0.5f
                drawRect(marble, Offset(cx - 12f * dpPx, top - 16f * dpPx), Size(24f * dpPx, objH + 16f * dpPx))
                drawRoundRect(gold, Offset(cx - 18f * dpPx, bottom - 12f * dpPx), Size(36f * dpPx, 12f * dpPx), CornerRadius(4f * dpPx, 4f * dpPx))
                // Sweeping plum-velvet curtain folds concealing Furrballs behind the column
                val rustle = disturbance * sin(idleTimeSec * 9f) * 3f * dpPx
                drawRoundRect(velvet, Offset(left + 2f * dpPx + rustle * 0.4f, top), Size(objW - 4f * dpPx, objH - 2f * dpPx), CornerRadius(14f * dpPx, 14f * dpPx))
                drawRoundRect(velvetLight, Offset(left + objW * 0.22f + rustle * 0.3f, top + 4f * dpPx), Size(objW * 0.28f, objH - 10f * dpPx), CornerRadius(8f * dpPx, 8f * dpPx))
                // Golden rope sash tieback
                drawLine(gold, Offset(left + 4f * dpPx, top + objH * 0.54f), Offset(left + objW - 4f * dpPx, top + objH * 0.54f), strokeWidth = 3.5f * dpPx, cap = StrokeCap.Round)
                drawCircle(gold, radius = 4.5f * dpPx, center = Offset(cx, top + objH * 0.56f))
                return@withTransform
            }

            "catio_planter" -> {
                // Cozy Cedar Garden Shrub Planter nestled beside the right winter tree base!
                val cedar = Color(0xFF8D6E63).applyRoomLampTint(applyNightTint)
                val cedarDark = Color(0xFF4E342E).applyRoomLampTint(applyNightTint)
                val bushDark = Color(0xFF388E3C).applyRoomLampTint(applyNightTint)
                val bushLight = Color(0xFF66BB6A).applyRoomLampTint(applyNightTint)
                val rustle = disturbance * sin(idleTimeSec * 10f) * 3f * dpPx
                val boxH = objH * 0.44f
                val boxTop = bottom - boxH
                drawOval(bushDark, Offset(left + rustle * 0.5f, top + 8f * dpPx), Size(objW * 0.65f, objH * 0.62f))
                drawOval(bushLight, Offset(left + objW * 0.32f - rustle * 0.5f, top + 4f * dpPx), Size(objW * 0.68f, objH * 0.64f))
                drawOval(bushLight, Offset(left + objW * 0.16f, top), Size(objW * 0.68f, objH * 0.56f))
                drawRoundRect(cedar, Offset(left + 4f * dpPx, boxTop), Size(objW - 8f * dpPx, boxH), CornerRadius(6f * dpPx, 6f * dpPx))
                drawRoundRect(cedarDark, Offset(left + 4f * dpPx, boxTop), Size(objW - 8f * dpPx, boxH), CornerRadius(6f * dpPx, 6f * dpPx), style = Stroke(width = 2f * dpPx))
                return@withTransform
            }
        }

        when (room) {
            HouseRoom.LIVING_ROOM -> {
                // Persistent Plush Living Room Sofa with cushions, armrests & throw pillows
                val legColor = Color(0xFF4E342E).applyRoomLampTint(applyNightTint)
                val backColor = Color(0xFFD87A56).applyRoomLampTint(applyNightTint)
                val seatColor = Color(0xFFE68A65).applyRoomLampTint(applyNightTint)
                val armColor = Color(0xFFC86946).applyRoomLampTint(applyNightTint)
                val yellowPillow = Color(0xFFFFD54F).applyRoomLampTint(applyNightTint)
                val tealPillow = Color(0xFF4DB6AC).applyRoomLampTint(applyNightTint)

                // Sofa legs
                drawLine(legColor, Offset(left + 12f * dpPx, bottom - 8f * dpPx), Offset(left + 12f * dpPx, bottom + 2f * dpPx), strokeWidth = 4.5f * dpPx, cap = StrokeCap.Round)
                drawLine(legColor, Offset(left + objW - 12f * dpPx, bottom - 8f * dpPx), Offset(left + objW - 12f * dpPx, bottom + 2f * dpPx), strokeWidth = 4.5f * dpPx, cap = StrokeCap.Round)
                // Tall plush backrest (fully conceals tucked cat behind it!)
                drawRoundRect(backColor, Offset(left + 5f * dpPx, top), Size(objW - 10f * dpPx, objH * 0.72f), CornerRadius(12f * dpPx, 12f * dpPx))
                // Lower front base skirt & seat cushions
                drawRoundRect(armColor, Offset(left + 6f * dpPx, top + objH * 0.66f), Size(objW - 12f * dpPx, objH * 0.28f), CornerRadius(6f * dpPx, 6f * dpPx))
                drawRoundRect(seatColor, Offset(left + 7f * dpPx, top + objH * 0.46f), Size((objW - 16f * dpPx) / 2f, objH * 0.42f), CornerRadius(9f * dpPx, 9f * dpPx))
                drawRoundRect(seatColor, Offset(left + objW / 2f + 1f * dpPx, top + objH * 0.46f), Size((objW - 16f * dpPx) / 2f, objH * 0.42f), CornerRadius(9f * dpPx, 9f * dpPx))
                // Rolled armrests
                drawRoundRect(armColor, Offset(left - 2f * dpPx, top + objH * 0.28f), Size(16f * dpPx, objH * 0.66f), CornerRadius(8f * dpPx, 8f * dpPx))
                drawRoundRect(armColor, Offset(left + objW - 14f * dpPx, top + objH * 0.28f), Size(16f * dpPx, objH * 0.66f), CornerRadius(8f * dpPx, 8f * dpPx))
                // Throw pillows (wiggle slightly when Furrballs hides behind them!)
                val pillowJiggle = disturbance * sin(idleTimeSec * 8f) * 2f * dpPx
                drawRoundRect(yellowPillow, Offset(left + 16f * dpPx, top + objH * 0.22f + pillowJiggle), Size(20f * dpPx, 20f * dpPx), CornerRadius(6f * dpPx, 6f * dpPx))
                drawRoundRect(tealPillow, Offset(left + objW - 36f * dpPx, top + objH * 0.22f - pillowJiggle), Size(20f * dpPx, 20f * dpPx), CornerRadius(6f * dpPx, 6f * dpPx))
            }

            HouseRoom.SUNNY_BEDROOM -> {
                // Persistent Patchwork Quilted Bedsheet always honoring the player's saved bedColor!
                // (Bed headboard, mattress & fluffed pillows remain behind Furrballs so she dives right under the quilt!)
                val quiltColor = bedColor.applyRoomLampTint(applyNightTint)
                val quiltBorder = CatCustomizationCatalog.deriveBedBorderColor(bedColor).copy(alpha = 0.55f).applyRoomLampTint(applyNightTint)
                val stitchColor = Color(0xFFFDFBF7).copy(alpha = 0.65f).applyRoomLampTint(applyNightTint)
                val frameColor = Color(0xFF6D4C41).applyRoomLampTint(applyNightTint)

                val quiltLeft = left + 6f * dpPx
                val quiltW = objW * 0.80f
                val bulgeUp = disturbance * 10f * dpPx
                val quiltTop = top + objH * 0.14f - bulgeUp * 0.5f
                val quiltH = (bottom - quiltTop - 2f * dpPx).coerceAtLeast(objH * 0.68f)

                // Soft quilt dome mound when Furrballs is tucked underneath
                if (disturbance > 0.02f) {
                    drawOval(
                        color = quiltColor,
                        topLeft = Offset(quiltLeft + quiltW * 0.14f, quiltTop - bulgeUp * 0.7f),
                        size = Size(quiltW * 0.72f, 24f * dpPx)
                    )
                }
                drawRoundRect(quiltColor, Offset(quiltLeft, quiltTop), Size(quiltW, quiltH), CornerRadius(10f * dpPx, 10f * dpPx))
                drawRoundRect(quiltBorder, Offset(quiltLeft, quiltTop), Size(quiltW, quiltH), CornerRadius(10f * dpPx, 10f * dpPx), style = Stroke(width = 1.6f * dpPx))
                for (q in 1..3) {
                    val qx = quiltLeft + quiltW * (q / 4f)
                    drawLine(stitchColor, Offset(qx, quiltTop + 4f * dpPx), Offset(qx, quiltTop + quiltH - 4f * dpPx), strokeWidth = 1.6f * dpPx)
                }
                drawLine(stitchColor, Offset(quiltLeft + 5f * dpPx, quiltTop + quiltH * 0.5f), Offset(quiltLeft + quiltW - 5f * dpPx, quiltTop + quiltH * 0.5f), strokeWidth = 1.6f * dpPx)
                // Bed rail base strip anchoring bottom edge
                drawRoundRect(frameColor, Offset(left + 4f * dpPx, bottom - 7f * dpPx), Size(objW - 10f * dpPx, 7f * dpPx), CornerRadius(3f * dpPx, 3f * dpPx))
            }

            HouseRoom.GARDEN_SUNROOM -> {
                // Balanced Potted Monstera Plant (compact foliage and proportional terracotta planter)
                val centerX = left + objW * 0.5f
                val leafDark = Color(0xFF2E7D32).applyRoomLampTint(applyNightTint)
                val leafMid = Color(0xFF388E3C).applyRoomLampTint(applyNightTint)
                val leafLight = Color(0xFF4CAF50).applyRoomLampTint(applyNightTint)
                val potBody = Color(0xFFD87A56).applyRoomLampTint(applyNightTint)
                val potRim = Color(0xFFC86946).applyRoomLampTint(applyNightTint)
                val rustle = disturbance * sin(idleTimeSec * 10f) * 2.5f * dpPx

                val potH = objH * 0.34f
                val potW = objW * 0.50f
                val potTop = bottom - potH

                // Balanced tropical Monstera leaves scaled proportionally to the pot
                drawOval(leafDark, Offset(left + objW * 0.04f + rustle, top + objH * 0.16f), Size(objW * 0.50f, objH * 0.56f))
                drawOval(leafMid, Offset(left + objW * 0.46f - rustle, top + objH * 0.12f), Size(objW * 0.50f, objH * 0.58f))
                drawOval(leafLight, Offset(left + objW * 0.22f + rustle * 0.5f, top + 2f * dpPx), Size(objW * 0.56f, objH * 0.60f))
                drawOval(leafMid, Offset(left + objW * 0.14f, top + objH * 0.32f), Size(objW * 0.72f, objH * 0.42f))
                // Leaf center veins
                drawLine(Color(0xFFA5D6A7).applyRoomLampTint(applyNightTint), Offset(centerX, potTop + 2f * dpPx), Offset(centerX + rustle * 0.5f, top + 14f * dpPx), strokeWidth = 1.8f * dpPx, cap = StrokeCap.Round)
                drawLine(Color(0xFF81C784).applyRoomLampTint(applyNightTint), Offset(centerX - 6f * dpPx, potTop + 4f * dpPx), Offset(left + objW * 0.18f + rustle, top + objH * 0.28f), strokeWidth = 1.6f * dpPx, cap = StrokeCap.Round)
                drawLine(Color(0xFF81C784).applyRoomLampTint(applyNightTint), Offset(centerX + 6f * dpPx, potTop + 4f * dpPx), Offset(left + objW * 0.82f - rustle, top + objH * 0.25f), strokeWidth = 1.6f * dpPx, cap = StrokeCap.Round)

                if (isDecorActive) {
                    // Easter egg: Tropical pink & yellow flower blooms atop the Monstera when tapped!
                    drawCircle(Color(0xFFFF80AB).applyRoomLampTint(applyNightTint), radius = 8.5f * dpPx, center = Offset(centerX + rustle * 0.4f, top + 12f * dpPx))
                    drawCircle(Color(0xFFFFF59D).applyRoomLampTint(applyNightTint), radius = 3.8f * dpPx, center = Offset(centerX + rustle * 0.4f, top + 12f * dpPx))
                }
                // Terracotta pot
                drawRoundRect(potBody, Offset(centerX - potW * 0.5f, potTop), Size(potW, potH), CornerRadius(6f * dpPx, 6f * dpPx))
                drawRoundRect(potRim, Offset(centerX - potW * 0.56f, potTop - 3f * dpPx), Size(potW * 1.12f, 8.5f * dpPx), CornerRadius(4f * dpPx, 4f * dpPx))
            }

            HouseRoom.ROYAL_CASTLE -> {
                // Persistent Royal Velvet Throne with Golden Frame, Diamond Tufting & Crown Crest (with jewel easter egg!)
                val goldFrame = Color(0xFFFFB300).applyRoomLampTint(applyNightTint)
                val goldBright = Color(0xFFFFD54F).applyRoomLampTint(applyNightTint)
                val velvetDeep = Color(0xFF8E24AA).applyRoomLampTint(applyNightTint)
                val velvetSeat = Color(0xFFAB47BC).applyRoomLampTint(applyNightTint)

                // Tall golden-framed velvet backrest
                drawRoundRect(goldFrame, Offset(left, top), Size(objW, objH * 0.90f), CornerRadius(18f * dpPx, 18f * dpPx))
                drawRoundRect(velvetDeep, Offset(left + 4.5f * dpPx, top + 4.5f * dpPx), Size(objW - 9f * dpPx, objH * 0.80f), CornerRadius(14f * dpPx, 14f * dpPx))
                for (b in 1..3) {
                    val bx = left + objW * (b / 4f)
                    drawCircle(goldBright, radius = 2.5f * dpPx, center = Offset(bx, top + objH * 0.28f))
                    drawCircle(goldBright, radius = 2.5f * dpPx, center = Offset(bx, top + objH * 0.48f))
                }
                // Royal Crown Crest atop throne
                val crownX = left + objW / 2f
                val crownPath = Path().apply {
                    moveTo(crownX - 12f * dpPx, top + 2f * dpPx)
                    lineTo(crownX - 15f * dpPx, top - 11f * dpPx)
                    lineTo(crownX - 6f * dpPx, top - 5f * dpPx)
                    lineTo(crownX, top - 14f * dpPx)
                    lineTo(crownX + 6f * dpPx, top - 5f * dpPx)
                    lineTo(crownX + 15f * dpPx, top - 11f * dpPx)
                    lineTo(crownX + 12f * dpPx, top + 2f * dpPx)
                    close()
                }
                drawPath(crownPath, color = goldBright)
                if (isDecorActive) {
                    // Easter egg: Glowing ruby & emerald jewels on the royal crown!
                    drawCircle(Color(0xFFFF1744), radius = 3.5f * dpPx, center = Offset(crownX, top - 14f * dpPx))
                    drawCircle(Color(0xFF00E676), radius = 2.8f * dpPx, center = Offset(crownX - 14f * dpPx, top - 11f * dpPx))
                    drawCircle(Color(0xFF00E676), radius = 2.8f * dpPx, center = Offset(crownX + 14f * dpPx, top - 11f * dpPx))
                }
                // Plush velvet seat & golden legs
                drawRoundRect(velvetSeat, Offset(left - 3f * dpPx, top + objH * 0.56f), Size(objW + 6f * dpPx, objH * 0.34f), CornerRadius(9f * dpPx, 9f * dpPx))
                drawLine(goldFrame, Offset(left + 7f * dpPx, bottom - 10f * dpPx), Offset(left + 7f * dpPx, bottom + 2f * dpPx), strokeWidth = 4.5f * dpPx, cap = StrokeCap.Round)
                drawLine(goldFrame, Offset(left + objW - 7f * dpPx, bottom - 10f * dpPx), Offset(left + objW - 7f * dpPx, bottom + 2f * dpPx), strokeWidth = 4.5f * dpPx, cap = StrokeCap.Round)
            }

            HouseRoom.OUTDOOR_CATIO -> {
                // Persistent Cedar Outdoor Cat Shelter (solid left hideaway cubby + open right arched doorway!)
                // topped with the interactive Cat Grass Planter & Butterfly Easter Egg!
                val cedarWall = Color(0xFF8D6E63).applyRoomLampTint(applyNightTint)
                val cedarPlank = Color(0xFF6D4C41).applyRoomLampTint(applyNightTint)
                val cedarDark = Color(0xFF4E342E).applyRoomLampTint(applyNightTint)
                val planterColor = Color(0xFFBCAAA4).applyRoomLampTint(applyNightTint)
                val grassColor = Color(0xFF66BB6A).applyRoomLampTint(applyNightTint)

                val roofPlanterH = 16f * dpPx
                val cabinTop = top + roofPlanterH
                val cabinH = (bottom - cabinTop).coerceAtLeast(48f * dpPx)

                // Doorway spans x = left + objW*0.58 .. left + objW*0.92 so the cat visibly walks IN and OUT!
                val doorLeft = left + objW * 0.58f
                val doorRight = left + objW * 0.92f
                val doorTop = cabinTop + 14f * dpPx

                // 1. Solid Left Hideaway Cabin Wall (completely conceals Furrballs inside!)
                drawRoundRect(
                    color = cedarWall,
                    topLeft = Offset(left, cabinTop),
                    size = Size(doorLeft - left + 4f * dpPx, cabinH),
                    cornerRadius = CornerRadius(6f * dpPx, 6f * dpPx)
                )
                // 2. Top Lintel Beam above the open arched doorway
                drawRoundRect(
                    color = cedarWall,
                    topLeft = Offset(doorLeft - 2f * dpPx, cabinTop),
                    size = Size(left + objW - doorLeft + 2f * dpPx, doorTop - cabinTop + 4f * dpPx),
                    cornerRadius = CornerRadius(4f * dpPx, 4f * dpPx)
                )
                // 3. Right Side Post framing the open doorway
                drawRoundRect(
                    color = cedarWall,
                    topLeft = Offset(doorRight, cabinTop),
                    size = Size(left + objW - doorRight, cabinH),
                    cornerRadius = CornerRadius(4f * dpPx, 4f * dpPx)
                )
                // Horizontal cedar plank lines on the solid left hideaway wall
                for (pl in 1..4) {
                    val py = cabinTop + cabinH * (pl / 5f)
                    drawLine(cedarPlank, Offset(left + 3f * dpPx, py), Offset(doorLeft - 2f * dpPx, py), strokeWidth = 1.4f * dpPx)
                }
                // Cute carved cat-head emblem on the cedar hideaway wall
                val emblemX = left + (doorLeft - left) * 0.48f
                val emblemY = cabinTop + cabinH * 0.52f
                drawCircle(cedarDark.copy(alpha = 0.55f), radius = 9f * dpPx, center = Offset(emblemX, emblemY))
                // Outer cedar frame trim & doorway trim
                drawRoundRect(cedarDark, Offset(left, cabinTop), Size(objW, cabinH), CornerRadius(6f * dpPx, 6f * dpPx), style = Stroke(width = 2.2f * dpPx))
                drawLine(cedarDark, Offset(doorLeft, doorTop), Offset(doorLeft, bottom), strokeWidth = 2.2f * dpPx)
                drawLine(cedarDark, Offset(doorRight, doorTop), Offset(doorRight, bottom), strokeWidth = 2.2f * dpPx)
                drawLine(cedarDark, Offset(doorLeft, doorTop), Offset(doorRight, doorTop), strokeWidth = 2.4f * dpPx)

                // 4. Roof Cat Grass Planter Box integrated right on top of the Cedar Shelter
                drawRoundRect(planterColor, Offset(left - 4f * dpPx, top), Size(objW + 8f * dpPx, roofPlanterH + 2f * dpPx), CornerRadius(4f * dpPx, 4f * dpPx))
                drawRoundRect(cedarDark, Offset(left - 4f * dpPx, top), Size(objW + 8f * dpPx, roofPlanterH + 2f * dpPx), CornerRadius(4f * dpPx, 4f * dpPx), style = Stroke(width = 1.6f * dpPx))

                for (g in 0..14) {
                    val gx = left + 4f * dpPx + g * (objW - 8f * dpPx) / 14f
                    val bladeH = 11f * dpPx + sin(g * 1.5f) * 3.5f * dpPx
                    val sway = sin(idleTimeSec * 2f + g) * 2f * dpPx + shakePx * 0.5f
                    drawLine(
                        color = grassColor,
                        start = Offset(gx, top + 2f * dpPx),
                        end = Offset(gx + sway, top - bladeH),
                        strokeWidth = 2f * dpPx,
                        cap = StrokeCap.Round
                    )
                }

                // Easter egg: Fluttering butterflies above the shelter's Cat Grass Planter when tapped!
                if (isDecorActive) {
                    val decorCenterX = left + objW * 0.5f
                    for (b in 0..2) {
                        val flap = sin(idleTimeSec * 12f + b * 2f) * 4f * dpPx
                        val bx = decorCenterX - 28f * dpPx + b * 28f * dpPx + sin(idleTimeSec * 2f + b) * 9f * dpPx
                        val by = top - 24f * dpPx - b * 9f * dpPx + cos(idleTimeSec * 2.5f + b) * 5f * dpPx
                        val wingColor = if (b == 0) Color(0xFFFF4081) else if (b == 1) Color(0xFFFFB300) else Color(0xFF00E5FF)
                        drawCircle(wingColor, radius = 4.5f * dpPx, center = Offset(bx - 3f * dpPx, by - flap / 2f))
                        drawCircle(wingColor, radius = 4.5f * dpPx, center = Offset(bx + 3f * dpPx, by - flap / 2f))
                        drawCircle(Color(0xFF212121), radius = 1.6f * dpPx, center = Offset(bx, by))
                    }
                }
            }
        }
    }
}

/**
 * Draws the FULL 100% Bathroom Scene (both wall and tiled floor) when the camera scrolls left for SHOWER_BREAK,
 * preventing any house room floor overlap.
 */
internal fun DrawScope.drawFullBathroomScene(
    w: Float,
    h: Float,
    floorTop: Float,
    propColor: Color
) {
    // 1. Full Bathroom Wall (0..floorTop) with glossy aqua ceramic tiles
    drawRect(
        color = Color(0xFFE0F7FA),
        topLeft = Offset(0f, 0f),
        size = Size(w, floorTop)
    )
    val tileStep = 32f
    var tx = 0f
    while (tx <= w) {
        drawLine(Color(0xFFB2EBF2), Offset(tx, 0f), Offset(tx, floorTop), strokeWidth = 2f)
        tx += tileStep
    }
    var ty = 0f
    while (ty <= floorTop) {
        drawLine(Color(0xFFB2EBF2), Offset(0f, ty), Offset(w, ty), strokeWidth = 2f)
        ty += tileStep
    }
    // Decorative mosaic accent border strip along the mid-wall
    val mosaicY = floorTop * 0.45f
    drawRect(Color(0xFF4DD0E1).copy(alpha = 0.45f), Offset(0f, mosaicY), Size(w, 16f))

    // 2. Bathroom Vanity Mirror (left wall) & Towel Rack (right wall) + Shelf with Shampoo & Rubber Ducky
    val mirrorLeft = w * 0.10f
    val mirrorTop = h * 0.10f
    val mirrorW = w * 0.20f
    val mirrorH = h * 0.28f
    drawRoundRect(Color(0xFFB3E5FC), Offset(mirrorLeft, mirrorTop), Size(mirrorW, mirrorH), CornerRadius(mirrorW / 2f, mirrorW / 2f))
    drawLine(Color.White.copy(alpha = 0.7f), Offset(mirrorLeft + 14f, mirrorTop + 26f), Offset(mirrorLeft + mirrorW - 18f, mirrorTop + mirrorH - 28f), strokeWidth = 5f, cap = StrokeCap.Round)
    drawRoundRect(Color.White, Offset(mirrorLeft, mirrorTop), Size(mirrorW, mirrorH), CornerRadius(mirrorW / 2f, mirrorW / 2f), style = Stroke(width = 6f))

    // Bathroom Shelf on right wall with Shampoo Bottles & Cute Yellow Rubber Ducky
    val shelfLeft = w * 0.70f
    val shelfY = h * 0.28f
    val shelfW = w * 0.22f
    drawRoundRect(Color.White, Offset(shelfLeft, shelfY), Size(shelfW, 10f), CornerRadius(5f, 5f))
    // Pink & Blue Shampoo bottles
    drawRoundRect(Color(0xFFF48FB1), Offset(shelfLeft + 12f, shelfY - 34f), Size(18f, 34f), CornerRadius(6f, 6f))
    drawRect(Color.White, Offset(shelfLeft + 17f, shelfY - 40f), Size(8f, 6f))
    drawRoundRect(Color(0xFF4FC3F7), Offset(shelfLeft + 36f, shelfY - 28f), Size(16f, 28f), CornerRadius(5f, 5f))
    // Cute Yellow Rubber Ducky on shelf
    drawOval(Color(0xFFFFEE58), Offset(shelfLeft + 60f, shelfY - 20f), Size(24f, 18f))
    drawCircle(Color(0xFFFFEE58), radius = 8f, center = Offset(shelfLeft + 78f, shelfY - 22f))
    drawOval(Color(0xFFFF7043), Offset(shelfLeft + 82f, shelfY - 24f), Size(8f, 5f))

    // Soft hanging bath towel on right wall
    val towelX = w * 0.78f
    val towelY = h * 0.40f
    drawLine(Color(0xFF90A4AE), Offset(towelX - 28f, towelY), Offset(towelX + 28f, towelY), strokeWidth = 5f, cap = StrokeCap.Round)
    drawRoundRect(propColor, Offset(towelX - 20f, towelY + 2f), Size(40f, 56f), CornerRadius(8f, 8f))
    drawLine(Color.White.copy(alpha = 0.6f), Offset(towelX - 18f, towelY + 46f), Offset(towelX + 18f, towelY + 46f), strokeWidth = 4f)

    // 3. Full Waterproof Checkered Bathroom Tile Floor (floorTop..h) — completely replaces room flooring!
    drawRect(
        color = Color(0xFFB2EBF2),
        topLeft = Offset(0f, floorTop - 8f),
        size = Size(w, 8f)
    )
    drawRect(
        color = Color(0xFFE0F2F1),
        topLeft = Offset(0f, floorTop),
        size = Size(w, h - floorTop)
    )
    val floorH = h - floorTop
    val fRows = 4
    val fCols = 10
    val fTileW = w / fCols
    val fTileH = floorH / fRows
    for (r in 0 until fRows) {
        for (c in 0 until fCols) {
            if ((r + c) % 2 == 0) {
                drawRect(
                    color = Color(0xFFB2DFDB).copy(alpha = 0.65f),
                    topLeft = Offset(c * fTileW, floorTop + r * fTileH),
                    size = Size(fTileW, fTileH)
                )
            }
        }
    }
    // Plush non-slip bathroom mat under the bathtub
    val matW = w * 0.54f
    val matH = floorH * 0.56f
    val matLeft = (w - matW) / 2f
    val matTop = floorTop + floorH * 0.28f
    drawRoundRect(propColor.copy(alpha = 0.85f), Offset(matLeft, matTop), Size(matW, matH), CornerRadius(24f, 24f))
    drawRoundRect(Color.White.copy(alpha = 0.45f), Offset(matLeft + 10f, matTop + 8f), Size(matW - 20f, matH - 16f), CornerRadius(18f, 18f), style = Stroke(width = 3f))
}

private fun DrawScope.drawLivingRoomEnvironment(
    room: HouseRoom,
    w: Float,
    h: Float,
    floorTop: Float,
    isLampOn: Boolean,
    isWindowNight: Boolean,
    isDecorActive: Boolean,
    weather: WorldWeather = WorldWeather.SUNNY_BREEZE,
    idleTimeSec: Float = 0f,
    season: SeasonalTheme = SeasonalTheme.SPRING
) {
    // 1. Hand-painted Ghibli sunlit plaster wall gradient + warm Hinoki wainscoting panels
    drawRect(
        brush = Brush.verticalGradient(
            listOf(Color(0xFFFCF5E8), Color(0xFFF3E4CE)),
            startY = 0f,
            endY = floorTop
        ),
        topLeft = Offset.Zero,
        size = Size(w, floorTop)
    )
    val wainscotTop = floorTop * 0.68f
    val stripeStep = w / 12f
    for (i in 0..12) {
        drawLine(
            color = room.trimColor.copy(alpha = 0.18f),
            start = Offset(i * stripeStep, 0f),
            end = Offset(i * stripeStep, wainscotTop),
            strokeWidth = 4f
        )
    }
    drawRect(
        color = Color(0xFFEFDEC4),
        topLeft = Offset(0f, wainscotTop),
        size = Size(w, floorTop - wainscotTop)
    )
    drawLine(
        color = Color(0xFF8D6E63),
        start = Offset(0f, wainscotTop),
        end = Offset(w, wainscotTop),
        strokeWidth = 4.5f
    )
    val panelW = w / 5f
    for (i in 0..4) {
        drawRoundRect(
            color = Color(0xFF8D6E63).copy(alpha = 0.55f),
            topLeft = Offset(i * panelW + 12f, wainscotTop + 12f),
            size = Size(panelW - 24f, (floorTop - wainscotTop) - 28f),
            cornerRadius = CornerRadius(4f, 4f),
            style = Stroke(width = 2.2f)
        )
    }

    // 2. Chic Japanese Shoji-Framed Window overlooking Cat City tiled roofs & Ghibli sky!
    val winLeft = w * 0.60f
    val winTop = h * 0.06f
    val winW = w * 0.30f
    val winH = h * 0.26f
    drawGhibliWindowSkyAndJapaneseRoofs(
        left = winLeft,
        top = winTop,
        width = winW,
        height = winH,
        weather = weather,
        isWindowNight = isWindowNight,
        idleTimeSec = idleTimeSec,
        season = season
    )
    drawRoundRect(
        color = Color(0xFF6D4C41),
        topLeft = Offset(winLeft, winTop),
        size = Size(winW, winH),
        cornerRadius = CornerRadius(10f, 10f),
        style = Stroke(width = 6f)
    )
    drawLine(Color(0xFF6D4C41), Offset(winLeft + winW / 2f, winTop), Offset(winLeft + winW / 2f, winTop + winH), strokeWidth = 4f)
    drawLine(Color(0xFF6D4C41), Offset(winLeft, winTop + winH / 2f), Offset(winLeft + winW, winTop + winH / 2f), strokeWidth = 4f)
    // Curtain rod & linen side drapes
    drawLine(Color(0xFF5D4037), Offset(winLeft - 14f, winTop - 4f), Offset(winLeft + winW + 14f, winTop - 4f), strokeWidth = 5.5f, cap = StrokeCap.Round)
    drawRoundRect(Color(0xFFD98A7C).copy(alpha = 0.85f), Offset(winLeft - 10f, winTop), Size(20f, winH + 10f), CornerRadius(8f, 8f))
    drawRoundRect(Color(0xFFD98A7C).copy(alpha = 0.85f), Offset(winLeft + winW - 10f, winTop), Size(20f, winH + 10f), CornerRadius(8f, 8f))

    // (3. Walnut Bookshelf & Shoji Cupboard + 5. Plush Designer Sofa are drawn by drawRoomHidingObjectForeground!)

    // 4. Chic Akari-Inspired Washi Paper Standing Floor Lamp (right background) - Tap to toggle Lamp!
    val lampX = w * 0.88f
    val lampBaseY = floorTop - 4f
    val lampTopY = floorTop - h * 0.34f
    if (isLampOn) {
        val glowPath = Path().apply {
            moveTo(lampX - 20f, lampTopY + 26f)
            lineTo(lampX + 20f, lampTopY + 26f)
            lineTo(lampX + 58f, floorTop)
            lineTo(lampX - 58f, floorTop)
            close()
        }
        drawPath(glowPath, color = Color(0xFFFFF59D).copy(alpha = 0.35f))
        drawCircle(Color(0xFFFFF59D).copy(alpha = 0.45f), radius = 32f, center = Offset(lampX, lampTopY + 18f))
    }
    drawLine(Color(0xFFB8860B), Offset(lampX, lampTopY + 20f), Offset(lampX, lampBaseY), strokeWidth = 6f)
    // Little pull-chain switch under the lampshade
    drawLine(Color(0xFFD7CCC8), Offset(lampX + 10f, lampTopY + 28f), Offset(lampX + 10f, lampTopY + 42f), strokeWidth = 2.5f)
    drawCircle(Color(0xFFFFD54F), radius = 3.5f, center = Offset(lampX + 10f, lampTopY + 43f))
    drawOval(Color(0xFFB8860B), Offset(lampX - 22f, lampBaseY - 6f), Size(44f, 12f))
    val shadePath = Path().apply {
        moveTo(lampX - 18f, lampTopY)
        lineTo(lampX + 18f, lampTopY)
        lineTo(lampX + 28f, lampTopY + 30f)
        lineTo(lampX - 28f, lampTopY + 30f)
        close()
    }
    drawPath(shadePath, color = if (isLampOn) Color(0xFFFFF8E1) else Color(0xFFB0BEC5))
    drawPath(shadePath, color = Color(0xFFE65100), style = Stroke(width = 3f))

    // 5. Oak Hardwood Plank Floor with staggered joints & braided oval rug with fringe
    // (The persistent Plush Living Room Sofa is rendered by drawRoomHidingObjectForeground so Furrballs can hide behind it!)
    drawRect(room.floorColor, Offset(0f, floorTop), Size(w, h - floorTop))
    val floorH = h - floorTop
    for (row in 1..4) {
        val py = floorTop + floorH * (row / 4.5f)
        drawLine(room.floorPlankColor, Offset(0f, py), Offset(w, py), strokeWidth = 3f)
        for (col in 1..4) {
            val jx = ((col * w / 4.5f) + (row % 2) * (w * 0.11f)) % w
            val prevPy = floorTop + floorH * ((row - 1) / 4.5f)
            drawLine(room.floorPlankColor.copy(alpha = 0.7f), Offset(jx, prevPy), Offset(jx, py), strokeWidth = 2.5f)
        }
    }
    // Braided oval rug with concentric weave rings and side tassels
    val rugLeft = w * 0.22f
    val rugTop = floorTop + floorH * 0.16f
    val rugW = w * 0.56f
    val rugH = floorH * 0.68f
    for (t in 0..4) {
        val ty = rugTop + rugH * (0.2f + t * 0.15f)
        drawLine(Color(0xFFFFF8E1), Offset(rugLeft - 10f, ty), Offset(rugLeft + 4f, ty), strokeWidth = 3f, cap = StrokeCap.Round)
        drawLine(Color(0xFFFFF8E1), Offset(rugLeft + rugW - 4f, ty), Offset(rugLeft + rugW + 10f, ty), strokeWidth = 3f, cap = StrokeCap.Round)
    }
    drawOval(room.rugColor, Offset(rugLeft, rugTop), Size(rugW, rugH))
    drawOval(Color.White.copy(alpha = 0.35f), Offset(rugLeft + rugW * 0.08f, rugTop + rugH * 0.14f), Size(rugW * 0.84f, rugH * 0.72f), style = Stroke(width = 4f))
    drawOval(Color(0xFFE65100).copy(alpha = 0.25f), Offset(rugLeft + rugW * 0.18f, rugTop + rugH * 0.28f), Size(rugW * 0.64f, rugH * 0.44f), style = Stroke(width = 3f))
}

private fun DrawScope.drawSunnyBedroomEnvironment(
    room: HouseRoom,
    w: Float,
    h: Float,
    floorTop: Float,
    isLampOn: Boolean,
    isWindowNight: Boolean,
    isDecorActive: Boolean,
    weather: WorldWeather = WorldWeather.SUNNY_BREEZE,
    idleTimeSec: Float = 0f,
    bedColor: Color = CatCustomizationCatalog.DEFAULT_BED_COLOR,
    season: SeasonalTheme = SeasonalTheme.SPRING
) {
    // 1. Soft watercolor Ghibli sunlit loft bedroom wallpaper gradient honoring room.wallColor & delicate dots
    drawRect(
        brush = Brush.verticalGradient(
            listOf(Color(0xFFF3F9FE), room.wallColor),
            startY = 0f,
            endY = floorTop
        ),
        topLeft = Offset.Zero,
        size = Size(w, floorTop)
    )
    val cols = 10
    val rows = 5
    for (r in 0..rows) {
        for (c in 0..cols) {
            val dx = (c + (r % 2) * 0.5f) * (w / cols)
            val dy = r * (floorTop / (rows + 0.5f)) + 18f
            drawCircle(room.trimColor.copy(alpha = 0.35f), radius = 3.5f, center = Offset(dx, dy))
        }
    }

    // 2. Arched Kichijoji Loft Window with Studio Ghibli sky & Japanese rooftops!
    val winLeft = w * 0.34f
    val winTop = h * 0.06f
    val winW = w * 0.22f
    val winH = h * 0.28f
    drawGhibliWindowSkyAndJapaneseRoofs(
        left = winLeft,
        top = winTop,
        width = winW,
        height = winH,
        weather = weather,
        isWindowNight = isWindowNight,
        idleTimeSec = idleTimeSec,
        season = season
    )
    drawRoundRect(Color(0xFFFFFBF5), Offset(winLeft, winTop), Size(winW, winH), CornerRadius(14f, 14f), style = Stroke(width = 6f))
    drawLine(Color(0xFFFFFBF5), Offset(winLeft + winW / 2f, winTop), Offset(winLeft + winW / 2f, winTop + winH), strokeWidth = 4f)
    drawLine(Color(0xFFFFFBF5), Offset(winLeft, winTop + winH * 0.55f), Offset(winLeft + winW, winTop + winH * 0.55f), strokeWidth = 4f)
    // Soft sunlit cream-linen sheer drapes
    drawRoundRect(BEDROOM_CURTAIN_COLOR.copy(alpha = 0.88f), Offset(winLeft - 8f, winTop + 10f), Size(18f, winH - 4f), CornerRadius(9f, 9f))
    drawRoundRect(BEDROOM_CURTAIN_COLOR.copy(alpha = 0.88f), Offset(winLeft + winW - 10f, winTop + 10f), Size(18f, winH - 4f), CornerRadius(9f, 9f))

    // (3. Hinoki Bedside Wardrobe + Washi Lamp & 4B. Patchwork Quilt are drawn by drawRoomHidingObjectForeground!)

    // 4. Cozy Bedroom Bed Back Layer: Carved Wooden Headboard, Mattress & Plump Fluffed Pillows
    // (The persistent Linen Patchwork Quilt Blanket is drawn by drawRoomHidingObjectForeground so Furrballs dives right under it!)
    val bedSpot = computeRoomHidingSpotDp(HouseRoom.SUNNY_BEDROOM, w / density, h / density)
    val bedLeft = bedSpot.objectLeftDp.dp.toPx()
    val bedW = bedSpot.objectWidthDp.dp.toPx()
    val bedH = bedSpot.objectHeightDp.dp.toPx()
    val bedTop = bedSpot.objectTopDp.dp.toPx()
    val bedBottom = bedSpot.objectBottomDp.dp.toPx()
    // Carved wooden headboard (right side) & footboard (left side)
    drawRoundRect(Color(0xFF8D6E63), Offset(bedLeft + bedW - 14.dp.toPx(), bedTop - 12.dp.toPx()), Size(14.dp.toPx(), bedH + 12.dp.toPx()), CornerRadius(6.dp.toPx(), 6.dp.toPx()))
    drawRoundRect(Color(0xFF8D6E63), Offset(bedLeft, bedTop + bedH * 0.22f), Size(10.dp.toPx(), bedH * 0.78f), CornerRadius(5.dp.toPx(), 5.dp.toPx()))
    // Crisp white mattress sheet
    drawRoundRect(Color.White, Offset(bedLeft + 6.dp.toPx(), bedTop + bedH * 0.24f), Size(bedW - 16.dp.toPx(), bedH * 0.66f), CornerRadius(8.dp.toPx(), 8.dp.toPx()))
    // Plump bedroom pillows against headboard (fluffed up higher if decor tapped!)
    val pillowPop = if (isDecorActive) -7.dp.toPx() else 0f
    drawRoundRect(Color(0xFFFFFBF5), Offset(bedLeft + bedW - 44.dp.toPx(), bedTop + bedH * 0.04f + pillowPop), Size(32.dp.toPx(), bedH * 0.26f), CornerRadius(9.dp.toPx(), 9.dp.toPx()))
    drawRoundRect(CatCustomizationCatalog.deriveBedBorderColor(bedColor).copy(alpha = 0.65f), Offset(bedLeft + bedW - 47.dp.toPx(), bedTop + bedH * 0.04f + pillowPop), Size(32.dp.toPx(), bedH * 0.26f), CornerRadius(9.dp.toPx(), 9.dp.toPx()), style = Stroke(width = 2.dp.toPx()))
    // Wooden bed frame base
    drawRect(Color(0xFF6D4C41), Offset(bedLeft + 4.dp.toPx(), bedBottom - 8.dp.toPx()), Size(bedW - 10.dp.toPx(), 8.dp.toPx()))

    // 5. Baseboard + Herringbone Parquet Floor + Fluffy Cloud Faux-Fur Rug
    drawRect(Color.White, Offset(0f, floorTop - 14f), Size(w, 14f))
    drawRect(room.floorColor, Offset(0f, floorTop), Size(w, h - floorTop))
    val floorH = h - floorTop
    val zigCols = 8
    for (c in 0 until zigCols) {
        val x0 = c * (w / zigCols)
        val xMid = x0 + (w / zigCols) * 0.5f
        val x1 = x0 + (w / zigCols)
        for (r in 0..2) {
            val y0 = floorTop + r * (floorH / 3f)
            val y1 = y0 + (floorH / 3f) * 0.6f
            drawLine(room.floorPlankColor, Offset(x0, y1), Offset(xMid, y0), strokeWidth = 2.5f)
            drawLine(room.floorPlankColor, Offset(xMid, y0), Offset(x1, y1), strokeWidth = 2.5f)
        }
    }
    // Fluffy scalloped cloud-shaped bedroom rug
    val rugCenterX = w * 0.50f
    val rugCenterY = floorTop + floorH * 0.50f
    val rugRx = w * 0.27f
    val rugRy = floorH * 0.34f
    for (i in 0..7) {
        val ang = i * (PI.toFloat() / 4f)
        val puffX = rugCenterX + cos(ang) * (rugRx * 0.78f)
        val puffY = rugCenterY + sin(ang) * (rugRy * 0.72f)
        drawOval(room.rugColor, Offset(puffX - 42f, puffY - 22f), Size(84f, 44f))
    }
    drawOval(room.rugColor, Offset(rugCenterX - rugRx, rugCenterY - rugRy), Size(rugRx * 2f, rugRy * 2f))
    drawOval(Color.White.copy(alpha = 0.45f), Offset(rugCenterX - rugRx * 0.75f, rugCenterY - rugRy * 0.70f), Size(rugRx * 1.5f, rugRy * 1.4f))
}

private fun DrawScope.drawGardenSunroomEnvironment(
    room: HouseRoom,
    w: Float,
    h: Float,
    floorTop: Float,
    isLampOn: Boolean,
    isWindowNight: Boolean,
    isDecorActive: Boolean,
    weather: WorldWeather = WorldWeather.SUNNY_BREEZE,
    idleTimeSec: Float = 0f,
    season: SeasonalTheme = SeasonalTheme.SPRING
) {
    // 1. Panoramic Glass Kyoto Conservatory Windows (upper wall) + Warm Painted Brick lower wall
    val brickTop = floorTop * 0.62f
    val glassLeft = w * 0.30f
    val glassW = w * 0.64f
    val glassH = brickTop - h * 0.04f
    drawGhibliWindowSkyAndJapaneseRoofs(
        left = glassLeft,
        top = h * 0.04f,
        width = glassW,
        height = glassH,
        weather = weather,
        isWindowNight = isWindowNight,
        idleTimeSec = idleTimeSec,
        season = season
    )
    // Conservatory mullion bars
    drawRoundRect(Color(0xFFFFFBF5), Offset(glassLeft, h * 0.04f), Size(glassW, glassH), CornerRadius(12f, 12f), style = Stroke(width = 6f))
    for (p in 1..3) {
        val gx = glassLeft + glassW * (p / 4f)
        drawLine(Color(0xFFFFFBF5), Offset(gx, h * 0.04f), Offset(gx, brickTop), strokeWidth = 5f)
    }

    // Exposed painted brick lower wall texture
    drawRect(Color(0xFFD7CCC8), Offset(0f, brickTop), Size(w, floorTop - brickTop))
    val brickRows = 4
    val brickCols = 9
    val brickH = (floorTop - brickTop) / brickRows
    val brickW = w / brickCols
    for (r in 0 until brickRows) {
        val by = brickTop + r * brickH
        drawLine(Color(0xFFBCAAA4), Offset(0f, by), Offset(w, by), strokeWidth = 2.5f)
        val xOffset = if (r % 2 == 1) brickW * 0.5f else 0f
        for (c in 0..brickCols) {
            val bx = c * brickW - xOffset
            drawLine(Color(0xFFBCAAA4), Offset(bx, by), Offset(bx, by + brickH), strokeWidth = 2.5f)
        }
    }

    // 2. Hanging Macramé Potted Plants scaled proportionally to density
    val dpPx = density
    val potHalfW = 12f * dpPx
    val potH = 16f * dpPx
    val potTopY = h * 0.10f
    val hangerXs = listOf(w * 0.46f, w * 0.72f)
    hangerXs.forEach { hx ->
        drawLine(Color(0xFF8D6E63), Offset(hx, 0f), Offset(hx - potHalfW * 0.75f, potTopY + 2f * dpPx), strokeWidth = 1.8f * dpPx)
        drawLine(Color(0xFF8D6E63), Offset(hx, 0f), Offset(hx + potHalfW * 0.75f, potTopY + 2f * dpPx), strokeWidth = 1.8f * dpPx)
        drawRoundRect(Color(0xFFD87A56), Offset(hx - potHalfW, potTopY), Size(potHalfW * 2f, potH), CornerRadius(5f * dpPx, 5f * dpPx))
        for (v in -1..1) {
            val vx = hx + v * (6f * dpPx)
            drawLine(Color(0xFF388E3C), Offset(vx, potTopY + potH * 0.5f), Offset(vx + v * (3f * dpPx), potTopY + potH + 14f * dpPx), strokeWidth = 2.2f * dpPx, cap = StrokeCap.Round)
            drawOval(Color(0xFF4CAF50), Offset(vx - 3.5f * dpPx, potTopY + potH + 3f * dpPx), Size(7f * dpPx, 4.5f * dpPx))
            drawOval(Color(0xFF66BB6A), Offset(vx - 3f * dpPx + v * (2.5f * dpPx), potTopY + potH + 10f * dpPx), Size(7f * dpPx, 4.5f * dpPx))
        }
    }

    // 2B. Wrought-Iron Garden Lantern Post Lamp on Left-Center (x = 0.35w, y = 0.36h..floorTop) - Tap to toggle Lamp!
    val gLampX = w * 0.35f
    val gLampTopY = floorTop - h * 0.33f
    if (isLampOn) {
        val gCone = Path().apply {
            moveTo(gLampX - 18f, gLampTopY + 26f)
            lineTo(gLampX + 18f, gLampTopY + 26f)
            lineTo(gLampX + 48f, floorTop)
            lineTo(gLampX - 48f, floorTop)
            close()
        }
        drawPath(gCone, color = Color(0xFFFFF59D).copy(alpha = 0.35f))
        drawCircle(Color(0xFFFFF59D).copy(alpha = 0.45f), radius = 28f, center = Offset(gLampX, gLampTopY + 16f))
    }
    drawLine(Color(0xFF37474F), Offset(gLampX, gLampTopY + 24f), Offset(gLampX, floorTop - 2f), strokeWidth = 6f)
    drawOval(Color(0xFF37474F), Offset(gLampX - 20f, floorTop - 8f), Size(40f, 12f))
    drawRoundRect(
        color = if (isLampOn) Color(0xFFFFF9C4) else Color(0xFFB0BEC5),
        topLeft = Offset(gLampX - 15f, gLampTopY + 4f),
        size = Size(30f, 24f),
        cornerRadius = CornerRadius(6f, 6f)
    )
    drawRoundRect(
        color = Color(0xFF37474F),
        topLeft = Offset(gLampX - 15f, gLampTopY + 4f),
        size = Size(30f, 24f),
        cornerRadius = CornerRadius(6f, 6f),
        style = Stroke(width = 3f)
    )
    val lanternRoof = Path().apply {
        moveTo(gLampX - 20f, gLampTopY + 6f)
        lineTo(gLampX, gLampTopY - 8f)
        lineTo(gLampX + 20f, gLampTopY + 6f)
        close()
    }
    drawPath(lanternRoof, color = Color(0xFF37474F))

    // (3. Wicker Sunroom Bench & 4. Lush Potted Monstera Plant are rendered by drawRoomHidingObjectForeground!)

    // 4. Square Terracotta Patio Tile Floor with Mortar Grout Grid + Woven Bamboo Jute Mat
    // (The persistent Lush Potted Monstera Plant is drawn by drawRoomHidingObjectForeground so Furrballs can hide behind its leaves!)
    drawRect(room.floorColor, Offset(0f, floorTop), Size(w, h - floorTop))
    val floorH = h - floorTop
    for (r in 1..4) {
        val ty = floorTop + floorH * (r / 4f)
        drawLine(room.floorPlankColor, Offset(0f, ty), Offset(w, ty), strokeWidth = 3f)
    }
    for (c in 1..7) {
        val tx = w * (c / 7f)
        drawLine(room.floorPlankColor, Offset(tx, floorTop), Offset(tx, h), strokeWidth = 3f)
    }
    // Rectangular woven bamboo/jute garden mat with horizontal reed texture
    val matLeft = w * 0.23f
    val matTop = floorTop + floorH * 0.16f
    val matW = w * 0.54f
    val matH = floorH * 0.68f
    drawRoundRect(room.rugColor, Offset(matLeft, matTop), Size(matW, matH), CornerRadius(12f, 12f))
    drawRoundRect(Color(0xFF558B2F), Offset(matLeft, matTop), Size(matW, matH), CornerRadius(12f, 12f), style = Stroke(width = 4f))
    for (s in 1..5) {
        val sy = matTop + matH * (s / 6f)
        drawLine(Color.White.copy(alpha = 0.30f), Offset(matLeft + 8f, sy), Offset(matLeft + matW - 8f, sy), strokeWidth = 2.5f)
    }
}

private fun DrawScope.drawRoyalPalaceEnvironment(
    room: HouseRoom,
    w: Float,
    h: Float,
    floorTop: Float,
    isLampOn: Boolean,
    isWindowNight: Boolean,
    isDecorActive: Boolean,
    weather: WorldWeather = WorldWeather.SUNNY_BREEZE,
    idleTimeSec: Float = 0f,
    season: SeasonalTheme = SeasonalTheme.SPRING
) {
    // 1. Hand-painted Ghibli pastel-lavender salon gradient + Regal Damask Diamond Wallpaper Texture
    drawRect(
        brush = Brush.verticalGradient(
            listOf(Color(0xFFF6EEFA), Color(0xFFE7D8F0)),
            startY = 0f,
            endY = floorTop
        ),
        topLeft = Offset.Zero,
        size = Size(w, floorTop)
    )
    val dCols = 8
    val dRows = 4
    for (r in 0..dRows) {
        for (c in 0..dCols) {
            val cx = (c + 0.5f) * (w / dCols)
            val cy = (r + 0.5f) * (floorTop / (dRows + 1f))
            val diamond = Path().apply {
                moveTo(cx, cy - 10f)
                lineTo(cx + 8f, cy)
                lineTo(cx, cy + 10f)
                lineTo(cx - 8f, cy)
                close()
            }
            drawPath(diamond, color = room.trimColor.copy(alpha = 0.25f), style = Stroke(width = 2f))
        }
    }

    // 2. Upper Fluted Marble Palace Columns on Left-Center & Right with Golden Capitals
    val pillarXs = listOf(w * 0.33f, w * 0.89f)
    pillarXs.forEach { px ->
        drawRect(Color(0xFFF5F1EB), Offset(px - 14f, 0f), Size(28f, floorTop))
        drawLine(Color(0xFFD1C4E9), Offset(px - 6f, 14f), Offset(px - 6f, floorTop - 16f), strokeWidth = 2.5f)
        drawLine(Color(0xFFD1C4E9), Offset(px + 6f, 14f), Offset(px + 6f, floorTop - 16f), strokeWidth = 2.5f)
        drawRoundRect(Color(0xFFFFD54F), Offset(px - 20f, 0f), Size(40f, 14f), CornerRadius(6f, 6f))
        drawRoundRect(Color(0xFFFFD54F), Offset(px - 20f, floorTop - 22f), Size(40f, 16f), CornerRadius(6f, 6f))
    }

    // 3. Sparkling Crystal Chandelier Hanging from the Palace Ceiling (Tap to toggle Chandelier candles!)
    val chanX = w * 0.52f
    drawLine(Color(0xFFFFB300), Offset(chanX, 0f), Offset(chanX, h * 0.12f), strokeWidth = 4f)
    drawLine(Color(0xFFFFB300), Offset(chanX - 38f, h * 0.12f), Offset(chanX + 38f, h * 0.12f), strokeWidth = 4.5f, cap = StrokeCap.Round)
    if (isLampOn) {
        drawCircle(Color(0xFFFFF59D).copy(alpha = 0.35f), radius = 48f, center = Offset(chanX, h * 0.11f))
    }
    for (i in -2..2) {
        val candleX = chanX + i * 17f
        drawCircle(
            color = if (isLampOn) Color(0xFFFFF59D) else Color(0xFFB0BEC5),
            radius = 6f,
            center = Offset(candleX, h * 0.09f)
        )
        drawCircle(Color(0xFFE1BEE7), radius = 4f, center = Offset(candleX, h * 0.15f))
    }

    // 4. Gothic Arched Palace Window with Ghibli Japanese Cat-City Sky & Golden Tracery!
    val winLeft = w * 0.66f
    val winTop = h * 0.07f
    val winW = w * 0.18f
    val winH = h * 0.27f
    drawGhibliWindowSkyAndJapaneseRoofs(
        left = winLeft,
        top = winTop,
        width = winW,
        height = winH,
        weather = weather,
        isWindowNight = isWindowNight,
        idleTimeSec = idleTimeSec,
        season = season
    )
    drawRoundRect(Color(0xFFFFD54F), Offset(winLeft, winTop), Size(winW, winH), CornerRadius(14f, 14f), style = Stroke(width = 6f))
    drawLine(Color(0xFFFFD54F), Offset(winLeft + winW / 2f, winTop), Offset(winLeft + winW / 2f, winTop + winH), strokeWidth = 4f)
    drawLine(Color(0xFFFFD54F), Offset(winLeft, winTop + winH * 0.55f), Offset(winLeft + winW, winTop + winH * 0.55f), strokeWidth = 4f)

    // 5. Checkered Marble Palace Floor + Royal Velvet Carpet Runner with Golden Corner Tassels
    // (The persistent Royal Velvet Throne is drawn by drawRoomHidingObjectForeground so Furrballs can hide behind it!)
    drawRect(Color(0xFFFFD54F), Offset(0f, floorTop - 10f), Size(w, 10f))
    drawRect(room.floorColor, Offset(0f, floorTop), Size(w, h - floorTop))
    val floorH = h - floorTop
    val mRows = 3
    val mCols = 8
    val tileW = w / mCols
    val tileH = floorH / mRows
    for (r in 0 until mRows) {
        for (c in 0 until mCols) {
            if ((r + c) % 2 == 0) {
                drawRect(
                    color = Color.White.copy(alpha = 0.38f),
                    topLeft = Offset(c * tileW, floorTop + r * tileH),
                    size = Size(tileW, tileH)
                )
            }
        }
    }
    // Royal Velvet Carpet Runner with ornate golden border & tassels
    val rugLeft = w * 0.21f
    val rugTop = floorTop + floorH * 0.15f
    val rugW = w * 0.58f
    val rugH = floorH * 0.70f
    drawRoundRect(room.rugColor, Offset(rugLeft, rugTop), Size(rugW, rugH), CornerRadius(10f, 10f))
    drawRoundRect(Color(0xFFFFD54F), Offset(rugLeft + 6f, rugTop + 6f), Size(rugW - 12f, rugH - 12f), CornerRadius(8f, 8f), style = Stroke(width = 4f))
    // Golden corner tassels
    drawCircle(Color(0xFFFFD54F), radius = 6f, center = Offset(rugLeft - 4f, rugTop + 4f))
    drawCircle(Color(0xFFFFD54F), radius = 6f, center = Offset(rugLeft + rugW + 4f, rugTop + 4f))
    drawCircle(Color(0xFFFFD54F), radius = 6f, center = Offset(rugLeft - 4f, rugTop + rugH - 4f))
    drawCircle(Color(0xFFFFD54F), radius = 6f, center = Offset(rugLeft + rugW + 4f, rugTop + rugH - 4f))
}

/**
 * Draws the Outdoor Catio Environment:
 * - Sunny outdoor sky with drifting clouds & sun (or starry night sky with crescent moon)
 * - Distant rolling garden hills & cedar wood outdoor safety wire-mesh cage frame
 * - Center hanging solar patio lantern & fairy string lights
 * - Interactive cat grass planter with fluttering butterflies
 * - Lush green lawn & cedar deck patio floor with woven sisal play rug
 */
private fun DrawScope.drawOutdoorCatioEnvironment(
    room: HouseRoom,
    w: Float,
    h: Float,
    floorTop: Float,
    isLampOn: Boolean,
    isWindowNight: Boolean,
    isDecorActive: Boolean,
    idleTimeSec: Float,
    weather: WorldWeather = WorldWeather.SUNNY_BREEZE,
    season: SeasonalTheme = SeasonalTheme.SPRING
) {
    val catio = computeCatioLayoutDp(w / density, h / density)
    val tubeTopPx = catio.tubeTopYDp.dp.toPx()
    val effectiveNight = isWindowNight || weather == WorldWeather.FULL_MOON
    val seasonPalette = seasonalPaletteFor(season)

    // 1. Hand-painted Studio Ghibli watercolor outdoor sky gradient adapted to active season
    val skyColors = when {
        effectiveNight && season == SeasonalTheme.SPOOKY_HALLOWEEN ->
            listOf(Color(0xFF1B1436), Color(0xFF34245C), Color(0xFF5D3E78))
        effectiveNight -> listOf(Color(0xFF101C36), Color(0xFF21345C), Color(0xFF3E517D))
        weather == WorldWeather.GENTLE_RAIN -> listOf(Color(0xFF7B93A4), Color(0xFFA7BDC9), Color(0xFFDCE7EB))
        weather == WorldWeather.GOLDEN_HOUR -> listOf(Color(0xFFE78E68), Color(0xFFF6BD88), Color(0xFFFEE8BC))
        else -> listOf(seasonPalette.windowSkyDayTop, seasonPalette.windowSkyDayMid, seasonPalette.windowSkyDayBottom)
    }
    val skyColor = skyColors[0]
    drawRect(
        brush = Brush.verticalGradient(skyColors, startY = 0f, endY = floorTop),
        topLeft = Offset.Zero,
        size = Size(w, floorTop)
    )

    val skyFeatureY = minOf(h * 0.08f, (tubeTopPx * 0.48f).coerceAtLeast(18.dp.toPx()))

    if (effectiveNight) {
        // Moon & Twinkling Stars above the overhead pipe
        val moonX = w * 0.66f
        val moonR = 12.dp.toPx()
        drawCircle(Color(0xFFFFF8D6).copy(alpha = 0.25f), radius = moonR * 1.9f, center = Offset(moonX, skyFeatureY))
        drawCircle(Color(0xFFFFF9C4), radius = moonR, center = Offset(moonX, skyFeatureY))
        if (weather != WorldWeather.FULL_MOON) {
            drawCircle(skyColor, radius = moonR * 0.8f, center = Offset(moonX - moonR * 0.35f, skyFeatureY - moonR * 0.25f))
        }
        val stars = listOf(
            Offset(w * 0.12f, skyFeatureY * 0.85f),
            Offset(w * 0.28f, skyFeatureY * 1.15f),
            Offset(w * 0.42f, skyFeatureY * 0.65f),
            Offset(w * 0.78f, skyFeatureY * 0.90f),
            Offset(w * 0.88f, skyFeatureY * 1.25f),
            Offset(w * 0.35f, skyFeatureY * 1.35f)
        )
        stars.forEachIndexed { i, s ->
            val twinkle = (0.5f + 0.5f * sin(idleTimeSec * 3f + i)).coerceIn(0.2f, 1f)
            drawCircle(Color.White.copy(alpha = twinkle), radius = 1.6.dp.toPx(), center = s)
        }
    } else {
        // Daytime Sun & Fluffy Painted Ghibli Clouds above the overhead pipe
        val sunX = w * 0.66f
        drawCircle(Color(0xFFFFEE58).copy(alpha = 0.35f), radius = 20.dp.toPx(), center = Offset(sunX, skyFeatureY))
        drawCircle(Color(0xFFFFD54F), radius = 13.dp.toPx(), center = Offset(sunX, skyFeatureY))

        // Puffy outdoor clouds
        val cloudOffsets = listOf(
            Offset(w * 0.15f + (idleTimeSec * 4.dp.toPx()) % (w * 1.2f) - w * 0.1f, skyFeatureY * 0.75f),
            Offset(w * 0.52f + (idleTimeSec * 2.5.dp.toPx()) % (w * 1.2f) - w * 0.1f, skyFeatureY * 1.05f)
        )
        cloudOffsets.forEach { pos ->
            drawCircle(Color(0xFFFCFBF5).copy(alpha = 0.82f), radius = 10.dp.toPx(), center = Offset(pos.x, pos.y))
            drawCircle(Color(0xFFFCFBF5).copy(alpha = 0.86f), radius = 13.dp.toPx(), center = Offset(pos.x + 11.dp.toPx(), pos.y - 2.5.dp.toPx()))
            drawCircle(Color(0xFFFCFBF5).copy(alpha = 0.80f), radius = 10.dp.toPx(), center = Offset(pos.x + 22.dp.toPx(), pos.y))
            drawRoundRect(
                Color(0xFFFCFBF5).copy(alpha = 0.80f),
                Offset(pos.x - 2.dp.toPx(), pos.y + 2.dp.toPx()),
                Size(26.dp.toPx(), 9.dp.toPx()),
                CornerRadius(4.5.dp.toPx(), 4.5.dp.toPx())
            )
        }
    }

    // 2. Rolling misty Japanese hillsides & distant Cat-City curved tiled rooftops behind the catio!
    val hillPath = Path().apply {
        moveTo(0f, floorTop * 0.78f)
        quadraticTo(w * 0.25f, floorTop * 0.65f, w * 0.55f, floorTop * 0.75f)
        quadraticTo(w * 0.80f, floorTop * 0.82f, w, floorTop * 0.70f)
        lineTo(w, floorTop)
        lineTo(0f, floorTop)
        close()
    }
    drawPath(hillPath, color = if (effectiveNight) Color(0xFF213647) else seasonPalette.hillFar.copy(alpha = 0.85f))
    // Distant silhouetted Japanese tiled roof ridge peeking over the garden hill
    val distRoofColor = if (effectiveNight) Color(0xFF172235) else seasonPalette.roofColor.copy(alpha = 0.68f)
    val dRoof = Path().apply {
        moveTo(w * 0.34f, floorTop * 0.88f)
        lineTo(w * 0.36f, floorTop * 0.81f)
        quadraticTo(w * 0.44f, floorTop * 0.77f, w * 0.52f, floorTop * 0.81f)
        lineTo(w * 0.54f, floorTop * 0.88f)
        close()
    }
    drawPath(dRoof, color = distRoofColor)

    // 3. Catio Enclosure Wire Mesh & Timber Frame
    val meshStep = 15.dp.toPx()
    var mx = 0f
    while (mx <= w) {
        drawLine(Color.White.copy(alpha = 0.25f), Offset(mx, 0f), Offset(mx, floorTop), strokeWidth = 0.8.dp.toPx())
        mx += meshStep
    }
    var my = 0f
    while (my <= floorTop) {
        drawLine(Color.White.copy(alpha = 0.25f), Offset(0f, my), Offset(w, my), strokeWidth = 0.8.dp.toPx())
        my += meshStep
    }

    // Cedar wood frame beams
    val cedarWood = room.trimColor
    val cedarDark = Color(0xFF5D4037)
    val beamH = 8.dp.toPx()
    val postW = 7.dp.toPx()
    drawRect(cedarWood, Offset(0f, 0f), Size(w, beamH))
    drawRect(cedarDark, Offset(0f, beamH - 1.5.dp.toPx()), Size(w, 1.5.dp.toPx()))
    drawRect(cedarWood, Offset(0f, 0f), Size(postW, floorTop))
    drawRect(cedarWood, Offset(w - postW, 0f), Size(postW, floorTop))

    // Climbing ivy vines on posts
    for (i in 0..5) {
        val vy = 22.dp.toPx() + i * 32.dp.toPx()
        if (vy < floorTop - 12.dp.toPx()) {
            drawCircle(Color(0xFF4CAF50), radius = 4.dp.toPx(), center = Offset(postW + (i % 2) * 3.dp.toPx(), vy))
            drawCircle(Color(0xFF388E3C), radius = 3.5.dp.toPx(), center = Offset(w - postW - (i % 2) * 3.dp.toPx(), vy + 8.dp.toPx()))
        }
    }

    // 4. Center Overhead Solar Patio Lantern & Fairy String Lights (positioned strictly above tubeTopPx!)
    val lanternX = w * 0.50f
    val lanternHangerY = beamH
    val lanternBottomY = minOf(h * 0.11f, (tubeTopPx - 8.dp.toPx()).coerceAtLeast(beamH + 18.dp.toPx()))
    val lanternBoxH = (lanternBottomY - lanternHangerY - 6.dp.toPx()).coerceIn(10.dp.toPx(), 16.dp.toPx())
    val lanternBoxW = 16.dp.toPx()

    // Fairy light string across top beam
    for (f in 1..9) {
        val fx = w * (f / 10f)
        val fy = beamH + 2.dp.toPx() + sin(f * 0.8f) * 3.dp.toPx()
        val bulbColor = if (isLampOn) Color(0xFFFFF59D) else Color(0xFFB0BEC5)
        drawCircle(bulbColor, radius = 2.2.dp.toPx(), center = Offset(fx, fy))
        if (isLampOn) {
            drawCircle(Color(0xFFFFD54F).copy(alpha = 0.35f), radius = 4.5.dp.toPx(), center = Offset(fx, fy))
        }
    }

    // Solar Lantern
    val lanternTopY = lanternBottomY - lanternBoxH
    drawLine(cedarDark, Offset(lanternX, lanternHangerY), Offset(lanternX, lanternTopY), strokeWidth = 1.6.dp.toPx())
    if (isLampOn) {
        drawCircle(Color(0xFFFFF59D).copy(alpha = 0.42f), radius = 20.dp.toPx(), center = Offset(lanternX, lanternTopY + lanternBoxH * 0.5f))
    }
    drawRoundRect(
        color = Color(0xFF37474F),
        topLeft = Offset(lanternX - lanternBoxW / 2f, lanternTopY),
        size = Size(lanternBoxW, lanternBoxH),
        cornerRadius = CornerRadius(3.5.dp.toPx(), 3.5.dp.toPx()),
        style = Stroke(width = 1.8.dp.toPx())
    )
    drawRoundRect(
        color = if (isLampOn) Color(0xFFFFF9C4) else Color(0xFFCFD8DC),
        topLeft = Offset(lanternX - lanternBoxW / 2f + 2.dp.toPx(), lanternTopY + 2.dp.toPx()),
        size = Size(lanternBoxW - 4.dp.toPx(), lanternBoxH - 4.dp.toPx()),
        cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
    )
    val lanternCap = Path().apply {
        moveTo(lanternX - lanternBoxW * 0.65f, lanternTopY)
        lineTo(lanternX, lanternTopY - 5.dp.toPx())
        lineTo(lanternX + lanternBoxW * 0.65f, lanternTopY)
        close()
    }
    drawPath(lanternCap, color = Color(0xFF263238))

    // 5. Lush Lawn Grass & Cedar Patio Decking Floor
    drawRect(room.floorColor, Offset(0f, floorTop), Size(w, h - floorTop))
    val floorH = h - floorTop

    val deckLeft = w * 0.12f
    val deckW = w * 0.76f
    drawRoundRect(Color(0xFFC49A6C), Offset(deckLeft, floorTop + 4.dp.toPx()), Size(deckW, floorH - 8.dp.toPx()), CornerRadius(6.dp.toPx(), 6.dp.toPx()))
    val plankStep = floorH / 5f
    for (p in 1..4) {
        val py = floorTop + 4.dp.toPx() + p * plankStep
        drawLine(Color(0xFF8D6E63), Offset(deckLeft, py), Offset(deckLeft + deckW, py), strokeWidth = 1.6.dp.toPx())
    }

    // Play mat / jute rug in center
    val rugLeft = w * 0.28f
    val rugTop = floorTop + floorH * 0.20f
    val rugW = w * 0.44f
    val rugH = floorH * 0.60f
    drawRoundRect(room.rugColor, Offset(rugLeft, rugTop), Size(rugW, rugH), CornerRadius(10.dp.toPx(), 10.dp.toPx()))
    drawRoundRect(Color(0xFFB58E52), Offset(rugLeft, rugTop), Size(rugW, rugH), CornerRadius(10.dp.toPx(), 10.dp.toPx()), style = Stroke(width = 2.2.dp.toPx()))
    for (sw in 1..4) {
        val sy = rugTop + rugH * (sw / 5f)
        drawLine(Color.White.copy(alpha = 0.35f), Offset(rugLeft + 6.dp.toPx(), sy), Offset(rugLeft + rugW - 6.dp.toPx(), sy), strokeWidth = 1.4.dp.toPx())
    }

    // 6. Dark Cozy Interior Back Wall of the Persistent Cedar Outdoor Cat Shelter
    // (The Cedar Shelter front wall, open arched doorway & Roof Cat Grass Planter are rendered by drawRoomHidingObjectForeground!)
    val shelterSpot = computeRoomHidingSpotDp(HouseRoom.OUTDOOR_CATIO, w / density, h / density)
    val shelterLeft = shelterSpot.objectLeftDp.dp.toPx()
    val shelterTop = shelterSpot.objectTopDp.dp.toPx() + 16.dp.toPx()
    val shelterW = shelterSpot.objectWidthDp.dp.toPx()
    val shelterH = (shelterSpot.objectBottomDp.dp.toPx() - shelterTop).coerceAtLeast(48.dp.toPx())
    drawRoundRect(
        color = Color(0xFF2B1B17),
        topLeft = Offset(shelterLeft + 2.dp.toPx(), shelterTop + 2.dp.toPx()),
        size = Size(shelterW - 4.dp.toPx(), shelterH - 2.dp.toPx()),
        cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx())
    )
    // Soft warm straw floor inside the outdoor shelter visible through the open doorway
    drawRoundRect(
        color = Color(0xFF5D4037),
        topLeft = Offset(shelterLeft + 4.dp.toPx(), shelterTop + shelterH - 10.dp.toPx()),
        size = Size(shelterW - 8.dp.toPx(), 8.dp.toPx()),
        cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
    )
}

/**
 * Draws a realistic Multi-Tier Cat Tree on the left side of the house room:
 * - Plush base board
 * - Sisal rope scratching posts with diagonal rope texture
 * - Mid-tier platform & cozy top lookout bed
 * - Dangling woolen pom-pom toy on an elastic string
 */
private fun DrawScope.drawMultiTierCatTree(
    w: Float,
    h: Float,
    floorTop: Float,
    propColor: Color,
    pomSwing: Float,
    showScratchMarks: Boolean,
    scratchProgress: Float
) {
    val treeCenterX = w * 0.20f
    val baseBottomY = h * 0.85f
    val topPlatformY = h * 0.30f
    val midPlatformY = h * 0.52f
    val sisalColor = Color(0xFFD7B377)
    val sisalRopeLine = Color(0xFFB58E52)

    // 1. Main tall sisal scratching post
    val postWidth = 24.dp.toPx()
    val postLeft = treeCenterX - postWidth / 2f
    drawRoundRect(
        color = sisalColor,
        topLeft = Offset(postLeft, topPlatformY),
        size = Size(postWidth, baseBottomY - topPlatformY),
        cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx())
    )
    // Horizontal/diagonal sisal rope texture lines
    var ry = topPlatformY + 8.dp.toPx()
    while (ry < baseBottomY - 8.dp.toPx()) {
        drawLine(
            color = sisalRopeLine,
            start = Offset(postLeft + 1.5.dp.toPx(), ry),
            end = Offset(postLeft + postWidth - 1.5.dp.toPx(), ry + 3.dp.toPx()),
            strokeWidth = 1.8.dp.toPx()
        )
        ry += 7.dp.toPx()
    }

    // 2. Plush Base Platform
    val baseW = minOf(w * 0.32f, 108.dp.toPx())
    val baseH = 16.dp.toPx()
    drawRoundRect(
        color = propColor,
        topLeft = Offset(treeCenterX - baseW / 2f, baseBottomY - baseH + 2.dp.toPx()),
        size = Size(baseW, baseH),
        cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
    )

    // 3. Mid-Tier Stepping Perch
    val midW = minOf(w * 0.26f, 92.dp.toPx())
    val midH = 14.dp.toPx()
    drawRoundRect(
        color = propColor,
        topLeft = Offset(treeCenterX - midW / 2f, midPlatformY),
        size = Size(midW, midH),
        cornerRadius = CornerRadius(7.dp.toPx(), 7.dp.toPx())
    )

    // 4. Top Lookout Cozy Bed Perch with raised rim
    val topW = minOf(w * 0.30f, 100.dp.toPx())
    val topH = 20.dp.toPx()
    drawRoundRect(
        color = propColor,
        topLeft = Offset(treeCenterX - topW / 2f, topPlatformY - 10.dp.toPx()),
        size = Size(topW, topH),
        cornerRadius = CornerRadius(9.dp.toPx(), 9.dp.toPx())
    )
    drawRoundRect(
        color = Color.White.copy(alpha = 0.45f),
        topLeft = Offset(treeCenterX - topW * 0.42f, topPlatformY - 6.dp.toPx()),
        size = Size(topW * 0.84f, 9.dp.toPx()),
        cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx())
    )

    // 5. Dangling Yarn Pom-Pom Toy hanging from top platform
    val stringStart = Offset(treeCenterX + topW * 0.40f, topPlatformY + 8.dp.toPx())
    val pomCenter = Offset(treeCenterX + topW * 0.43f + pomSwing, topPlatformY + 46.dp.toPx())
    drawLine(
        color = Color(0xFF5D4037),
        start = stringStart,
        end = pomCenter,
        strokeWidth = 2.dp.toPx()
    )
    drawCircle(
        color = propColor,
        radius = 9.5.dp.toPx(),
        center = pomCenter
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.5f),
        radius = 5.5.dp.toPx(),
        center = pomCenter,
        style = Stroke(width = 1.6.dp.toPx())
    )

    // Scratch effects aligned right where the cat's claws meet the sisal post!
    if (showScratchMarks) {
        val sparkY = midPlatformY + 18.dp.toPx() + sin(scratchProgress * PI.toFloat() * 14f) * 10.dp.toPx()
        for (i in 0..2) {
            drawLine(
                color = Color(0xFFFFF59D),
                start = Offset(treeCenterX + 12.dp.toPx(), sparkY + i * 6.dp.toPx()),
                end = Offset(treeCenterX + 24.dp.toPx(), sparkY + i * 6.dp.toPx() - 5.dp.toPx()),
                strokeWidth = 2.6.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}

/**
 * Draws the Outdoor Catio playground elements:
 * - Left side: Fully dark-brown natural tree like trees we see in winter, constructed of thick dark-brown lines,
 *   with bare winter branches (strictly NO snow), sisal scratching wrap, and sturdy climbing shelves nestled in the branches.
 * - Right side: Matching dark-brown winter tree and tower supporting the tube catwalk and dangling toy.
 * - Big Overhead Catio Navigation Pipe/Tube: Resized around the full 150.dp cat (148.dp inner clearance + 12.dp wooden slats)
 *   so every cat type including Lucy fits naturally without shrinking or clipping.
 */
private fun DrawScope.drawOutdoorCatioTowersAndTube(
    w: Float,
    h: Float,
    floorTop: Float,
    propColor: Color,
    pomSwing: Float,
    showScratchMarks: Boolean,
    scratchProgress: Float
) {
    val catio = computeCatioLayoutDp(w / density, h / density)
    val leftCenterX = catio.leftCenterXDp.dp.toPx()
    val rightCenterX = catio.rightCenterXDp.dp.toPx()
    val baseY = catio.catFloorPawsYDp.dp.toPx()
    val topShelfY = catio.topShelfYDp.dp.toPx()
    val midShelfY = catio.midShelfYDp.dp.toPx()
    val lowShelfY = catio.lowShelfYDp.dp.toPx()
    val towerWidth = catio.towerShelfWidthDp.dp.toPx()

    // Dark-brown timber and winter bark colors (no snow allowed!)
    val treeDarkBrown = Color(0xFF3E2723)
    val treeDeepBrown = Color(0xFF2C1B18)
    val branchBrown = Color(0xFF4E342E)
    val woodBase = Color(0xFFC49A6C)
    val woodHighlight = Color(0xFFE2C49B)
    val sisalColor = Color(0xFFD7B377)
    val sisalLine = Color(0xFFB58E52)

    // =========================================================================
    // 1. LEFT SIDE: FULLY DARK-BROWN WINTER TREE (Made of thick dark-brown lines)
    // =========================================================================

    // Spreading root base anchoring into the lawn
    drawLine(treeDeepBrown, Offset(leftCenterX, baseY - 10.dp.toPx()), Offset(leftCenterX - 28.dp.toPx(), baseY + 4.dp.toPx()), strokeWidth = 10.dp.toPx(), cap = StrokeCap.Round)
    drawLine(treeDarkBrown, Offset(leftCenterX, baseY - 10.dp.toPx()), Offset(leftCenterX + 24.dp.toPx(), baseY + 4.dp.toPx()), strokeWidth = 9.dp.toPx(), cap = StrokeCap.Round)
    drawLine(treeDeepBrown, Offset(leftCenterX, baseY - 10.dp.toPx()), Offset(leftCenterX - 4.dp.toPx(), baseY + 5.dp.toPx()), strokeWidth = 12.dp.toPx(), cap = StrokeCap.Round)

    // Main Trunk (Thick dark-brown lines)
    drawLine(treeDeepBrown, Offset(leftCenterX, baseY - 10.dp.toPx()), Offset(leftCenterX - 4.dp.toPx(), midShelfY + 16.dp.toPx()), strokeWidth = 18.dp.toPx(), cap = StrokeCap.Round)
    drawLine(treeDarkBrown, Offset(leftCenterX - 4.dp.toPx(), midShelfY + 16.dp.toPx()), Offset(leftCenterX - 2.dp.toPx(), midShelfY - 12.dp.toPx()), strokeWidth = 15.dp.toPx(), cap = StrokeCap.Round)

    // Sisal scratching post wrap on the lower trunk of the winter tree
    val sisalTop = lowShelfY + 8.dp.toPx()
    val sisalBottom = baseY - 8.dp.toPx()
    val sisalW = 20.dp.toPx()
    if (sisalBottom > sisalTop + 10.dp.toPx()) {
        drawRoundRect(sisalColor, Offset(leftCenterX - sisalW / 2f, sisalTop), Size(sisalW, sisalBottom - sisalTop), CornerRadius(5.dp.toPx(), 5.dp.toPx()))
        var sRopeY = sisalTop + 5.dp.toPx()
        while (sRopeY < sisalBottom - 4.dp.toPx()) {
            drawLine(sisalLine, Offset(leftCenterX - sisalW / 2f + 1.5.dp.toPx(), sRopeY), Offset(leftCenterX + sisalW / 2f - 1.5.dp.toPx(), sRopeY + 2.5.dp.toPx()), strokeWidth = 1.6.dp.toPx())
            sRopeY += 5.5.dp.toPx()
        }
    }

    // Bare Winter Branches (Thick dark-brown lines branching naturally, NO snow)
    // Branch 1: Leftward low limb
    drawLine(treeDarkBrown, Offset(leftCenterX - 3.dp.toPx(), lowShelfY + 14.dp.toPx()), Offset(leftCenterX - 32.dp.toPx(), lowShelfY - 6.dp.toPx()), strokeWidth = 9.5.dp.toPx(), cap = StrokeCap.Round)
    drawLine(branchBrown, Offset(leftCenterX - 32.dp.toPx(), lowShelfY - 6.dp.toPx()), Offset(leftCenterX - 44.dp.toPx(), lowShelfY - 22.dp.toPx()), strokeWidth = 6.dp.toPx(), cap = StrokeCap.Round)
    drawLine(branchBrown, Offset(leftCenterX - 32.dp.toPx(), lowShelfY - 6.dp.toPx()), Offset(leftCenterX - 30.dp.toPx(), lowShelfY - 30.dp.toPx()), strokeWidth = 5.dp.toPx(), cap = StrokeCap.Round)

    // Branch 2: Mid-height fork branching left & upward
    drawLine(treeDarkBrown, Offset(leftCenterX - 2.dp.toPx(), midShelfY - 12.dp.toPx()), Offset(leftCenterX - 28.dp.toPx(), midShelfY - 42.dp.toPx()), strokeWidth = 11.dp.toPx(), cap = StrokeCap.Round)
    drawLine(branchBrown, Offset(leftCenterX - 28.dp.toPx(), midShelfY - 42.dp.toPx()), Offset(leftCenterX - 38.dp.toPx(), topShelfY + 14.dp.toPx()), strokeWidth = 8.5.dp.toPx(), cap = StrokeCap.Round)
    drawLine(branchBrown, Offset(leftCenterX - 38.dp.toPx(), topShelfY + 14.dp.toPx()), Offset(leftCenterX - 48.dp.toPx(), topShelfY - 18.dp.toPx()), strokeWidth = 6.5.dp.toPx(), cap = StrokeCap.Round)
    drawLine(branchBrown, Offset(leftCenterX - 48.dp.toPx(), topShelfY - 18.dp.toPx()), Offset(leftCenterX - 56.dp.toPx(), topShelfY - 40.dp.toPx()), strokeWidth = 4.5.dp.toPx(), cap = StrokeCap.Round)
    drawLine(branchBrown, Offset(leftCenterX - 48.dp.toPx(), topShelfY - 18.dp.toPx()), Offset(leftCenterX - 40.dp.toPx(), topShelfY - 44.dp.toPx()), strokeWidth = 4.5.dp.toPx(), cap = StrokeCap.Round)

    // Branch 3: Central upward main limb supporting top shelf
    drawLine(treeDarkBrown, Offset(leftCenterX - 2.dp.toPx(), midShelfY - 12.dp.toPx()), Offset(leftCenterX + 8.dp.toPx(), topShelfY + 26.dp.toPx()), strokeWidth = 12.dp.toPx(), cap = StrokeCap.Round)
    drawLine(branchBrown, Offset(leftCenterX + 8.dp.toPx(), topShelfY + 26.dp.toPx()), Offset(leftCenterX + 14.dp.toPx(), topShelfY - 10.dp.toPx()), strokeWidth = 9.dp.toPx(), cap = StrokeCap.Round)
    drawLine(branchBrown, Offset(leftCenterX + 14.dp.toPx(), topShelfY - 10.dp.toPx()), Offset(leftCenterX + 22.dp.toPx(), topShelfY - 46.dp.toPx()), strokeWidth = 6.dp.toPx(), cap = StrokeCap.Round)
    drawLine(branchBrown, Offset(leftCenterX + 14.dp.toPx(), topShelfY - 10.dp.toPx()), Offset(leftCenterX + 4.dp.toPx(), topShelfY - 50.dp.toPx()), strokeWidth = 5.dp.toPx(), cap = StrokeCap.Round)

    // Branch 4: Rightward upper branch reaching toward the tube entrance
    drawLine(branchBrown, Offset(leftCenterX + 8.dp.toPx(), topShelfY + 26.dp.toPx()), Offset(leftCenterX + 34.dp.toPx(), topShelfY + 12.dp.toPx()), strokeWidth = 8.5.dp.toPx(), cap = StrokeCap.Round)
    drawLine(branchBrown, Offset(leftCenterX + 34.dp.toPx(), topShelfY + 12.dp.toPx()), Offset(leftCenterX + 48.dp.toPx(), topShelfY + 5.dp.toPx()), strokeWidth = 6.5.dp.toPx(), cap = StrokeCap.Round)

    // Climbing Shelves nestled on the Left Winter Tree
    val shelfH = 12.dp.toPx()
    val leftShelves = listOf(
        Triple(lowShelfY, towerWidth * 0.88f, shelfH),
        Triple(midShelfY, towerWidth * 0.92f, shelfH),
        Triple(topShelfY, towerWidth * 0.98f, shelfH)
    )
    leftShelves.forEachIndexed { idx, (sy, sw, sh) ->
        val sLeft = leftCenterX - sw / 2f
        drawRoundRect(treeDarkBrown, Offset(sLeft, sy + 2.dp.toPx()), Size(sw, sh), CornerRadius(5.dp.toPx(), 5.dp.toPx()))
        drawRoundRect(woodBase, Offset(sLeft, sy), Size(sw, sh), CornerRadius(5.dp.toPx(), 5.dp.toPx()))
        drawRoundRect(woodHighlight, Offset(sLeft + 1.5.dp.toPx(), sy + 1.5.dp.toPx()), Size(sw - 3.dp.toPx(), 2.5.dp.toPx()), CornerRadius(2.5.dp.toPx(), 2.5.dp.toPx()))
        drawLine(treeDarkBrown.copy(alpha = 0.35f), Offset(sLeft + 5.dp.toPx(), sy + sh * 0.5f), Offset(sLeft + sw - 5.dp.toPx(), sy + sh * 0.5f), strokeWidth = 1.dp.toPx())

        // Cat paw cutout emblem on mid shelf
        if (idx == 1) {
            val pawX = sLeft + 12.dp.toPx()
            drawCircle(treeDarkBrown, radius = 2.5.dp.toPx(), center = Offset(pawX, sy + sh * 0.5f))
            drawCircle(treeDarkBrown, radius = 1.3.dp.toPx(), center = Offset(pawX - 2.5.dp.toPx(), sy + sh * 0.5f - 2.5.dp.toPx()))
            drawCircle(treeDarkBrown, radius = 1.3.dp.toPx(), center = Offset(pawX, sy + sh * 0.5f - 3.5.dp.toPx()))
            drawCircle(treeDarkBrown, radius = 1.3.dp.toPx(), center = Offset(pawX + 2.5.dp.toPx(), sy + sh * 0.5f - 2.5.dp.toPx()))
        }
    }

    // =========================================================================
    // 2. RIGHT SIDE: MATCHING DARK-BROWN WINTER TREE & TOWER
    // =========================================================================

    // Roots
    drawLine(treeDeepBrown, Offset(rightCenterX, baseY - 10.dp.toPx()), Offset(rightCenterX - 24.dp.toPx(), baseY + 4.dp.toPx()), strokeWidth = 9.5.dp.toPx(), cap = StrokeCap.Round)
    drawLine(treeDarkBrown, Offset(rightCenterX, baseY - 10.dp.toPx()), Offset(rightCenterX + 28.dp.toPx(), baseY + 4.dp.toPx()), strokeWidth = 10.5.dp.toPx(), cap = StrokeCap.Round)

    // Trunk made of thick dark-brown lines
    drawLine(treeDeepBrown, Offset(rightCenterX, baseY - 10.dp.toPx()), Offset(rightCenterX + 4.dp.toPx(), midShelfY + 16.dp.toPx()), strokeWidth = 17.dp.toPx(), cap = StrokeCap.Round)
    drawLine(treeDarkBrown, Offset(rightCenterX + 4.dp.toPx(), midShelfY + 16.dp.toPx()), Offset(rightCenterX + 2.dp.toPx(), topShelfY), strokeWidth = 14.dp.toPx(), cap = StrokeCap.Round)

    // Bare winter branches extending rightward and upward (NO snow)
    drawLine(treeDarkBrown, Offset(rightCenterX + 3.dp.toPx(), midShelfY), Offset(rightCenterX + 30.dp.toPx(), midShelfY - 28.dp.toPx()), strokeWidth = 9.5.dp.toPx(), cap = StrokeCap.Round)
    drawLine(branchBrown, Offset(rightCenterX + 30.dp.toPx(), midShelfY - 28.dp.toPx()), Offset(rightCenterX + 44.dp.toPx(), midShelfY - 50.dp.toPx()), strokeWidth = 6.5.dp.toPx(), cap = StrokeCap.Round)
    drawLine(branchBrown, Offset(rightCenterX + 30.dp.toPx(), midShelfY - 28.dp.toPx()), Offset(rightCenterX + 52.dp.toPx(), midShelfY - 20.dp.toPx()), strokeWidth = 5.dp.toPx(), cap = StrokeCap.Round)

    drawLine(treeDarkBrown, Offset(rightCenterX + 2.dp.toPx(), topShelfY), Offset(rightCenterX + 20.dp.toPx(), topShelfY - 30.dp.toPx()), strokeWidth = 9.dp.toPx(), cap = StrokeCap.Round)
    drawLine(branchBrown, Offset(rightCenterX + 20.dp.toPx(), topShelfY - 30.dp.toPx()), Offset(rightCenterX + 32.dp.toPx(), topShelfY - 56.dp.toPx()), strokeWidth = 6.dp.toPx(), cap = StrokeCap.Round)
    drawLine(branchBrown, Offset(rightCenterX + 20.dp.toPx(), topShelfY - 30.dp.toPx()), Offset(rightCenterX + 14.dp.toPx(), topShelfY - 52.dp.toPx()), strokeWidth = 5.dp.toPx(), cap = StrokeCap.Round)

    // Leftward branch holding dangling toy
    drawLine(branchBrown, Offset(rightCenterX + 2.dp.toPx(), topShelfY), Offset(rightCenterX - 18.dp.toPx(), topShelfY - 12.dp.toPx()), strokeWidth = 8.dp.toPx(), cap = StrokeCap.Round)

    // Right Tower stacked wooden shelves
    val rightShelves = listOf(
        Triple(baseY - shelfH, towerWidth * 1.05f, shelfH + 2.dp.toPx()),
        Triple(lowShelfY, towerWidth * 0.92f, shelfH),
        Triple(midShelfY, towerWidth * 0.88f, shelfH),
        Triple(topShelfY, towerWidth * 0.96f, shelfH)
    )
    rightShelves.forEach { (sy, sw, sh) ->
        val sLeft = rightCenterX - sw / 2f
        drawRoundRect(treeDarkBrown, Offset(sLeft, sy + 2.dp.toPx()), Size(sw, sh), CornerRadius(5.dp.toPx(), 5.dp.toPx()))
        drawRoundRect(woodBase, Offset(sLeft, sy), Size(sw, sh), CornerRadius(5.dp.toPx(), 5.dp.toPx()))
        drawRoundRect(woodHighlight, Offset(sLeft + 1.5.dp.toPx(), sy + 1.5.dp.toPx()), Size(sw - 3.dp.toPx(), 2.5.dp.toPx()), CornerRadius(2.5.dp.toPx(), 2.5.dp.toPx()))
        drawLine(treeDarkBrown.copy(alpha = 0.35f), Offset(sLeft + 5.dp.toPx(), sy + sh * 0.5f), Offset(sLeft + sw - 5.dp.toPx(), sy + sh * 0.5f), strokeWidth = 1.dp.toPx())
    }

    // Top lookout guard rail on right tree tower
    val railLeft = rightCenterX - towerWidth * 0.40f
    val railW = towerWidth * 0.80f
    drawRoundRect(treeDarkBrown, Offset(railLeft, topShelfY - 9.dp.toPx()), Size(railW, 4.dp.toPx()), CornerRadius(2.dp.toPx(), 2.dp.toPx()))
    drawLine(treeDarkBrown, Offset(railLeft + 4.dp.toPx(), topShelfY - 9.dp.toPx()), Offset(railLeft + 4.dp.toPx(), topShelfY), strokeWidth = 2.dp.toPx())
    drawLine(treeDarkBrown, Offset(railLeft + railW - 4.dp.toPx(), topShelfY - 9.dp.toPx()), Offset(railLeft + railW - 4.dp.toPx(), topShelfY), strokeWidth = 2.dp.toPx())

    // Dangling Yarn Pom-Pom toy swinging from bare winter branch
    val stringStart = Offset(rightCenterX - 18.dp.toPx(), topShelfY - 12.dp.toPx())
    val pomCenter = Offset(rightCenterX - 20.dp.toPx() + pomSwing, topShelfY + 40.dp.toPx())
    drawLine(color = treeDarkBrown, start = stringStart, end = pomCenter, strokeWidth = 1.8.dp.toPx())
    drawCircle(color = propColor, radius = 8.5.dp.toPx(), center = pomCenter)
    drawCircle(color = Color.White.copy(alpha = 0.55f), radius = 4.5.dp.toPx(), center = pomCenter, style = Stroke(width = 1.5.dp.toPx()))

    // Scratch spark marks on Left Winter Tree when cat scratches
    if (showScratchMarks) {
        val sparkY = midShelfY + 24.dp.toPx() + sin(scratchProgress * PI.toFloat() * 14f) * 10.dp.toPx()
        for (i in 0..2) {
            drawLine(
                color = Color(0xFFFFF59D),
                start = Offset(leftCenterX - 4.dp.toPx(), sparkY + i * 6.dp.toPx()),
                end = Offset(leftCenterX + 10.dp.toPx(), sparkY + i * 6.dp.toPx() - 5.dp.toPx()),
                strokeWidth = 2.6.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }

    // =========================================================================
    // 3. BIG OVERHEAD CAT NAVIGATION TUBE (160.dp outer / 148.dp inner clearance!)
    // =========================================================================
    val tubeLeft = catio.tubeLeftXDp.dp.toPx()
    val tubeRight = catio.tubeRightXDp.dp.toPx()
    val tubeW = (tubeRight - tubeLeft).coerceAtLeast(40.dp.toPx())
    val tubeTop = catio.tubeTopYDp.dp.toPx()
    val tubeBottom = catio.tubeBottomYDp.dp.toPx()
    val tubeH = tubeBottom - tubeTop
    val slatH = catio.tubeSlatsHeightDp.dp.toPx()

    // Tube background: back transparent clear acrylic wall
    drawRoundRect(
        color = Color(0xFFE1F5FE).copy(alpha = 0.45f),
        topLeft = Offset(tubeLeft, tubeTop),
        size = Size(tubeW, tubeH),
        cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx())
    )

    // Inside wooden catwalk floor slats along the bottom of the big tube
    drawRoundRect(
        color = woodBase,
        topLeft = Offset(tubeLeft + 4.dp.toPx(), tubeBottom - slatH),
        size = Size(tubeW - 8.dp.toPx(), slatH),
        cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
    )
    // Slat wood dividers
    var sx = tubeLeft + 12.dp.toPx()
    while (sx < tubeRight - 10.dp.toPx()) {
        drawLine(treeDarkBrown, Offset(sx, tubeBottom - slatH), Offset(sx, tubeBottom), strokeWidth = 1.6.dp.toPx())
        sx += 16.dp.toPx()
    }

    // Back half of the circular hoop ribs (thick dark-brown ribs)
    val ribStep = 34.dp.toPx()
    val ribW = 16.dp.toPx()
    var rx = tubeLeft + 20.dp.toPx()
    while (rx < tubeRight - 14.dp.toPx()) {
        drawArc(
            color = treeDarkBrown.copy(alpha = 0.55f),
            startAngle = 90f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(rx - ribW / 2f, tubeTop),
            size = Size(ribW, tubeH),
            style = Stroke(width = 3.5.dp.toPx())
        )
        rx += ribStep
    }

    // Large dark-brown entrance collar portals at each tree
    val portalW = 11.dp.toPx()
    val portalExtraH = 4.dp.toPx()
    drawRoundRect(treeDarkBrown, Offset(tubeLeft - portalW / 2f, tubeTop - portalExtraH), Size(portalW, tubeH + portalExtraH * 2f), CornerRadius(5.dp.toPx(), 5.dp.toPx()))
    drawRoundRect(treeDarkBrown, Offset(tubeRight - portalW / 2f, tubeTop - portalExtraH), Size(portalW, tubeH + portalExtraH * 2f), CornerRadius(5.dp.toPx(), 5.dp.toPx()))
}

/**
 * Draws the front layer of the Big Catio Tube in the foreground, overlaying the cat strictly within
 * the tube span so that when the cat walks through the pipe, it appears enclosed inside the spacious clear tube
 * without clipping or overlapping on the tower shelves.
 */
private fun DrawScope.drawOutdoorCatioTubeForegroundOverlay(
    w: Float,
    h: Float
) {
    val catio = computeCatioLayoutDp(w / density, h / density)
    val tubeLeft = catio.tubeLeftXDp.dp.toPx()
    val tubeRight = catio.tubeRightXDp.dp.toPx()
    val tubeW = (tubeRight - tubeLeft).coerceAtLeast(40.dp.toPx())
    val tubeTop = catio.tubeTopYDp.dp.toPx()
    val tubeBottom = catio.tubeBottomYDp.dp.toPx()
    val tubeH = tubeBottom - tubeTop

    val treeDarkBrown = Color(0xFF3E2723)
    val portalW = 11.dp.toPx()
    val portalExtraH = 4.dp.toPx()

    clipRect(
        left = tubeLeft - portalW,
        top = tubeTop - portalExtraH - 2.dp.toPx(),
        right = tubeRight + portalW,
        bottom = tubeBottom + portalExtraH + 2.dp.toPx()
    ) {
        // Front transparent sheen highlight across the top curved surface of the big cylinder
        drawRoundRect(
            color = Color.White.copy(alpha = 0.28f),
            topLeft = Offset(tubeLeft + 6.dp.toPx(), tubeTop + 6.dp.toPx()),
            size = Size(tubeW - 12.dp.toPx(), 12.dp.toPx()),
            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
        )
        // Lower subtle glass reflection
        drawRoundRect(
            color = Color(0xFF81D4FA).copy(alpha = 0.18f),
            topLeft = Offset(tubeLeft + 6.dp.toPx(), tubeBottom - 20.dp.toPx()),
            size = Size(tubeW - 12.dp.toPx(), 10.dp.toPx()),
            cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx())
        )

        // Front half of circular hoop ribs (thick dark-brown lines)
        val ribStep = 34.dp.toPx()
        val ribW = 16.dp.toPx()
        var rx = tubeLeft + 20.dp.toPx()
        while (rx < tubeRight - 14.dp.toPx()) {
            drawArc(
                color = treeDarkBrown,
                startAngle = 270f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(rx - ribW / 2f, tubeTop),
                size = Size(ribW, tubeH),
                style = Stroke(width = 3.5.dp.toPx())
            )
            rx += ribStep
        }

        // Outer entrance collar front rims
        drawRoundRect(
            color = treeDarkBrown,
            topLeft = Offset(tubeLeft - portalW / 2f, tubeTop - portalExtraH),
            size = Size(portalW * 0.65f, tubeH + portalExtraH * 2f),
            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
            style = Stroke(width = 2.dp.toPx())
        )
        drawRoundRect(
            color = treeDarkBrown,
            topLeft = Offset(tubeRight - portalW * 0.15f, tubeTop - portalExtraH),
            size = Size(portalW * 0.65f, tubeH + portalExtraH * 2f),
            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
            style = Stroke(width = 2.dp.toPx())
        )
    }
}

/**
 * Draws a detailed Woolen Yarn Ball with criss-crossing wound wool strands and a trailing yarn thread.
 */
private fun DrawScope.drawWoolenYarnBall(
    center: Offset,
    radius: Float,
    woolColor: Color,
    rotationDeg: Float
) {
    // Trailing loose wool thread on the floor
    val tailPath = Path().apply {
        moveTo(center.x, center.y + radius * 0.7f)
        cubicTo(
            center.x + radius * 1.2f, center.y + radius * 1.1f,
            center.x + radius * 1.8f, center.y + radius * 0.4f,
            center.x + radius * 2.5f, center.y + radius * 0.9f
        )
    }
    drawPath(
        path = tailPath,
        color = woolColor,
        style = Stroke(width = 5.5f, cap = StrokeCap.Round)
    )

    // Main wool sphere
    drawCircle(
        color = woolColor,
        radius = radius,
        center = center
    )

    // Wound wool strand lines across the ball
    val lighterWool = Color(
        red = (woolColor.red + 0.22f).coerceAtMost(1f),
        green = (woolColor.green + 0.22f).coerceAtMost(1f),
        blue = (woolColor.blue + 0.22f).coerceAtMost(1f),
        alpha = 0.85f
    )
    val darkerWool = Color(
        red = (woolColor.red * 0.75f).coerceIn(0f, 1f),
        green = (woolColor.green * 0.75f).coerceIn(0f, 1f),
        blue = (woolColor.blue * 0.75f).coerceIn(0f, 1f),
        alpha = 0.85f
    )

    val radOffset = rotationDeg * (PI.toFloat() / 180f)
    for (i in 0..3) {
        val angle = radOffset + i * (PI.toFloat() / 4f)
        val dx = cos(angle) * radius * 0.78f
        val dy = sin(angle) * radius * 0.78f
        val strand = Path().apply {
            moveTo(center.x - dx, center.y - dy)
            quadraticTo(
                center.x + dy * 0.45f,
                center.y - dx * 0.45f,
                center.x + dx,
                center.y + dy
            )
        }
        drawPath(
            path = strand,
            color = if (i % 2 == 0) lighterWool else darkerWool,
            style = Stroke(width = 4.2f, cap = StrokeCap.Round)
        )
    }
}

internal fun DrawScope.drawActivePropBackgroundLayer(
    action: PetAction?,
    progress: Float,
    w: Float,
    h: Float,
    floorTop: Float,
    propColor: Color,
    cameraPanFraction: Float,
    boxTrainXFraction: Float,
    waterCupPropIndex: Int
) {
    val p = progress
    val catPawsY = h * 0.86f
    val dpPx = 1.dp.toPx()

    when (action) {
        PetAction.KNEADING -> {
            // Plush kneading cushion aligned right under the cat's front paws on the floor!
            drawRoundRect(
                color = propColor.copy(alpha = 0.90f),
                topLeft = Offset(w * 0.35f, catPawsY - 11f * dpPx),
                size = Size(w * 0.30f, 16f * dpPx),
                cornerRadius = CornerRadius(8f * dpPx, 8f * dpPx)
            )
            drawRoundRect(
                color = Color.White.copy(alpha = 0.35f),
                topLeft = Offset(w * 0.38f, catPawsY - 8.5f * dpPx),
                size = Size(w * 0.24f, 7.5f * dpPx),
                cornerRadius = CornerRadius(4f * dpPx, 4f * dpPx)
            )
        }

        PetAction.TOILET_BREAK -> {
            // Back tray & granular sandy litter bed aligned with the cat's sitting position on the floor!
            val boxW = maxOf(w * 0.34f, 152f * dpPx)
            val boxH = 24f * dpPx
            val boxLeft = (w - boxW) / 2f
            val boxTop = catPawsY - 17f * dpPx
            drawRoundRect(
                color = Color(0xFFBCAAA4),
                topLeft = Offset(boxLeft, boxTop),
                size = Size(boxW, boxH),
                cornerRadius = CornerRadius(7f * dpPx, 7f * dpPx)
            )
            drawRoundRect(
                color = Color(0xFFEFEBE9),
                topLeft = Offset(boxLeft + 3.5f * dpPx, boxTop + 3.5f * dpPx),
                size = Size(boxW - 7f * dpPx, boxH - 8f * dpPx),
                cornerRadius = CornerRadius(5f * dpPx, 5f * dpPx)
            )
        }

        PetAction.SHOWER_BREAK -> {
            // Back basin of the porcelain bathtub behind the cat + warm shower steam clouds & background water curtain
            withTransform({
                translate(left = -w * (1f - cameraPanFraction), top = 0f)
            }) {
                val tubW = maxOf(w * 0.44f, 180f * dpPx)
                val tubH = 46f * dpPx
                val tubLeft = (w - tubW) / 2f
                val tubTop = catPawsY - 36f * dpPx
                // Soft rising warm shower steam puffs behind the cat
                for (s in -1..1) {
                    val steamX = w * 0.50f + s * 26f * dpPx + sin(p * PI.toFloat() * 4f + s) * 4f * dpPx
                    val steamY = tubTop - 22f * dpPx - ((p * 95f * dpPx + (s + 1) * 18f * dpPx) % (48f * dpPx))
                    drawCircle(
                        color = Color.White.copy(alpha = 0.32f),
                        radius = 12f * dpPx,
                        center = Offset(steamX, steamY)
                    )
                }
                // Background continuous translucent water spray cone from showerhead to the cat & tub!
                if (p < 0.85f) {
                    val headX = w * 0.50f
                    val sprayCone = Path().apply {
                        moveTo(headX - 18f * dpPx, 18f * dpPx)
                        lineTo(headX + 18f * dpPx, 18f * dpPx)
                        lineTo(headX + 32f * dpPx, tubTop + 10f * dpPx)
                        lineTo(headX - 32f * dpPx, tubTop + 10f * dpPx)
                        close()
                    }
                    drawPath(sprayCone, color = Color(0xFFB3E5FC).copy(alpha = 0.24f))
                }
                drawRoundRect(
                    color = Color(0xFFE1F5FE),
                    topLeft = Offset(tubLeft, tubTop),
                    size = Size(tubW, tubH),
                    cornerRadius = CornerRadius(18f * dpPx, 18f * dpPx)
                )
            }
        }

        PetAction.CARDBOARD_BOX -> {
            // Back wall & open top flaps of the Cardboard Box Train behind the cat!
            val trainCenterX = w * (0.50f + boxTrainXFraction)
            val boxW = 118f * dpPx
            val boxH = 56f * dpPx
            val boxLeft = trainCenterX - boxW / 2f
            val boxTop = catPawsY - 46f * dpPx
            drawRoundRect(
                color = Color(0xFFB8864B),
                topLeft = Offset(boxLeft, boxTop - 6f * dpPx),
                size = Size(boxW, boxH),
                cornerRadius = CornerRadius(6f * dpPx, 6f * dpPx)
            )
        }

        PetAction.KNOCK_WATER_CUP -> {
            // If prop 2 (Right Side Table) is chosen, draw a cozy wooden side table ledge for the cup & cat!
            if (waterCupPropIndex == 2) {
                val ledgeX = w * 0.72f
                val ledgeY = h * 0.61f
                drawRoundRect(
                    color = Color(0xFF8D6E63),
                    topLeft = Offset(ledgeX - 34f * dpPx, ledgeY),
                    size = Size(68f * dpPx, 9f * dpPx),
                    cornerRadius = CornerRadius(4f * dpPx, 4f * dpPx)
                )
                drawLine(Color(0xFF5D4037), Offset(ledgeX - 24f * dpPx, ledgeY + 9f * dpPx), Offset(ledgeX - 24f * dpPx, floorTop + 10f * dpPx), strokeWidth = 3.5f * dpPx)
                drawLine(Color(0xFF5D4037), Offset(ledgeX + 24f * dpPx, ledgeY + 9f * dpPx), Offset(ledgeX + 24f * dpPx, floorTop + 10f * dpPx), strokeWidth = 3.5f * dpPx)
            }
        }

        else -> Unit
    }
}

internal fun DrawScope.drawActivePropForegroundLayer(
    action: PetAction?,
    progress: Float,
    w: Float,
    h: Float,
    floorTop: Float,
    propColor: Color,
    cameraPanFraction: Float,
    boxTrainXFraction: Float,
    boxTrainDirection: Float,
    waterCupPropIndex: Int,
    selectedRoom: HouseRoom
) {
    val p = progress
    val catPawsY = h * 0.86f
    val dpPx = 1.dp.toPx()

    when (action) {
        PetAction.FEED_MILK -> {
            // Aligned Milk Bowl on the floor directly beneath the cat's dipping mouth + pouring milk bottle!
            val bowlX = w * 0.50f
            val bowlY = catPawsY + 2f * dpPx
            val milkLevel = (1f - p * 0.65f).coerceIn(0.25f, 1f)
            // Ceramic Milk Bowl body
            drawRoundRect(
                color = propColor,
                topLeft = Offset(bowlX - 32f * dpPx, bowlY - 8f * dpPx),
                size = Size(64f * dpPx, 18f * dpPx),
                cornerRadius = CornerRadius(8f * dpPx, 8f * dpPx)
            )
            // Bowl top opening & creamy milk surface
            drawOval(
                color = Color(0xFFECEFF1),
                topLeft = Offset(bowlX - 29f * dpPx, bowlY - 12f * dpPx),
                size = Size(58f * dpPx, 11f * dpPx)
            )
            drawOval(
                color = Color(0xFFFFFDE7),
                topLeft = Offset(bowlX - 25f * dpPx * milkLevel, bowlY - 10.5f * dpPx),
                size = Size(50f * dpPx * milkLevel, 8.5f * dpPx * milkLevel)
            )
            // Tilted Milk Bottle pouring warm milk into the aligned bowl during the first half
            if (p < 0.65f) {
                val bottleX = bowlX + 38f * dpPx
                val bottleY = bowlY - 42f * dpPx + sin(p * PI.toFloat() * 4f) * 2.5f * dpPx
                drawLine(
                    color = Color(0xFFFFFDE7),
                    start = Offset(bottleX - 6f * dpPx, bottleY + 14f * dpPx),
                    end = Offset(bowlX + 7f * dpPx, bowlY - 7f * dpPx),
                    strokeWidth = 3.5f * dpPx,
                    cap = StrokeCap.Round
                )
                withTransform({
                    rotate(degrees = -42f, pivot = Offset(bottleX, bottleY + 13f * dpPx))
                }) {
                    drawRoundRect(Color.White, Offset(bottleX - 10f * dpPx, bottleY), Size(20f * dpPx, 34f * dpPx), CornerRadius(5.5f * dpPx, 5.5f * dpPx))
                    drawRoundRect(Color(0xFF90CAF9), Offset(bottleX - 10f * dpPx, bottleY), Size(20f * dpPx, 34f * dpPx), CornerRadius(5.5f * dpPx, 5.5f * dpPx), style = Stroke(width = 2f * dpPx))
                    drawCircle(Color(0xFFF48FB1), radius = 4.5f * dpPx, center = Offset(bottleX, bottleY - 3.5f * dpPx))
                }
            }
        }

        PetAction.FEED_FISH -> {
            // Aligned Fish Bowl / Dish on the floor directly beneath the cat's dipping mouth!
            val bowlX = w * 0.50f
            val bowlY = catPawsY + 2f * dpPx
            val fishScale = (1f - p * 0.68f).coerceAtLeast(0.24f)
            // Ceramic Fish Dish
            drawRoundRect(
                color = propColor,
                topLeft = Offset(bowlX - 34f * dpPx, bowlY - 8f * dpPx),
                size = Size(68f * dpPx, 18f * dpPx),
                cornerRadius = CornerRadius(8f * dpPx, 8f * dpPx)
            )
            drawOval(
                color = Color(0xFFFFF8E1),
                topLeft = Offset(bowlX - 31f * dpPx, bowlY - 12f * dpPx),
                size = Size(62f * dpPx, 11f * dpPx)
            )
            // Fresh Fish sitting right inside the bowl as the cat chomps it!
            val fishY = bowlY - 8f * dpPx
            drawOval(
                color = Color(0xFF29B6F6),
                topLeft = Offset(bowlX - 21f * dpPx * fishScale, fishY - 8f * dpPx * fishScale),
                size = Size(40f * dpPx * fishScale, 16f * dpPx * fishScale)
            )
            val tailPath = Path().apply {
                moveTo(bowlX + 17f * dpPx * fishScale, fishY)
                lineTo(bowlX + 28f * dpPx * fishScale, fishY - 8f * dpPx * fishScale)
                lineTo(bowlX + 28f * dpPx * fishScale, fishY + 8f * dpPx * fishScale)
                close()
            }
            drawPath(tailPath, color = Color(0xFF0288D1))
            drawCircle(Color.White, radius = 1.8f * dpPx * fishScale, center = Offset(bowlX - 11f * dpPx * fishScale, fishY - 1.5f * dpPx * fishScale))
        }

        PetAction.TOILET_BREAK -> {
            // Aligned front rim of the Toilet Litter Box & scoop in front of the cat's lower paws!
            val boxW = maxOf(w * 0.34f, 152f * dpPx)
            val boxLeft = (w - boxW) / 2f
            val rimTop = catPawsY - 6f * dpPx
            drawRoundRect(
                color = Color(0xFFD7CCC8),
                topLeft = Offset(boxLeft, rimTop),
                size = Size(boxW, 14f * dpPx),
                cornerRadius = CornerRadius(7f * dpPx, 7f * dpPx)
            )
            drawRoundRect(
                color = propColor,
                topLeft = Offset(boxLeft - 3.5f * dpPx, rimTop - 2f * dpPx),
                size = Size(boxW + 7f * dpPx, 8f * dpPx),
                cornerRadius = CornerRadius(4f * dpPx, 4f * dpPx)
            )
            // Little litter scoop resting beside the toilet box
            drawRoundRect(
                color = propColor,
                topLeft = Offset(boxLeft + boxW + 8f * dpPx, rimTop + 2f * dpPx),
                size = Size(14f * dpPx, 9f * dpPx),
                cornerRadius = CornerRadius(3f * dpPx, 3f * dpPx)
            )
            drawLine(
                color = propColor,
                start = Offset(boxLeft + boxW + 15f * dpPx, rimTop + 2f * dpPx),
                end = Offset(boxLeft + boxW + 19f * dpPx, rimTop - 9f * dpPx),
                strokeWidth = 3f * dpPx,
                cap = StrokeCap.Round
            )
        }

        PetAction.SHOWER_BREAK -> {
            // Porcelain Clawfoot Bathtub front body & rim around the cat + Overhead Showerhead & Realistic Water Reaching Cat!
            withTransform({
                translate(left = -w * (1f - cameraPanFraction), top = 0f)
            }) {
                val tubW = maxOf(w * 0.44f, 180f * dpPx)
                val tubH = 38f * dpPx
                val tubLeft = (w - tubW) / 2f
                val tubTop = catPawsY - 20f * dpPx
                // Bathtub porcelain front basin
                drawRoundRect(
                    color = Color.White,
                    topLeft = Offset(tubLeft, tubTop),
                    size = Size(tubW, tubH),
                    cornerRadius = CornerRadius(15f * dpPx, 15f * dpPx)
                )
                drawRoundRect(
                    color = Color(0xFFB3E5FC),
                    topLeft = Offset(tubLeft, tubTop),
                    size = Size(tubW, tubH),
                    cornerRadius = CornerRadius(15f * dpPx, 15f * dpPx),
                    style = Stroke(width = 2f * dpPx)
                )
                // Rolled Bathtub Rim
                drawRoundRect(
                    color = Color(0xFFF5F5F5),
                    topLeft = Offset(tubLeft - 5f * dpPx, tubTop - 4.5f * dpPx),
                    size = Size(tubW + 10f * dpPx, 10f * dpPx),
                    cornerRadius = CornerRadius(5f * dpPx, 5f * dpPx)
                )
                // Golden Claw Feet under the bathtub
                drawOval(Color(0xFFFFB300), Offset(tubLeft + 9f * dpPx, tubTop + tubH - 2f * dpPx), Size(12f * dpPx, 7f * dpPx))
                drawOval(Color(0xFFFFB300), Offset(tubLeft + tubW - 21f * dpPx, tubTop + tubH - 2f * dpPx), Size(12f * dpPx, 7f * dpPx))

                // Chrome Shower Pipe & Showerhead mounted above the bathtub
                val headX = w * 0.50f
                val nozzleBottomY = 20f * dpPx
                drawLine(Color(0xFF90A4AE), Offset(tubLeft + 6f * dpPx, tubTop - 4.5f * dpPx), Offset(tubLeft + 6f * dpPx, 10f * dpPx), strokeWidth = 4f * dpPx, cap = StrokeCap.Round)
                drawLine(Color(0xFF90A4AE), Offset(tubLeft + 6f * dpPx, 10f * dpPx), Offset(headX, 10f * dpPx), strokeWidth = 4f * dpPx, cap = StrokeCap.Round)
                drawRoundRect(
                    color = Color(0xFF90A4AE),
                    topLeft = Offset(headX - 24f * dpPx, 8f * dpPx),
                    size = Size(48f * dpPx, 12f * dpPx),
                    cornerRadius = CornerRadius(6f * dpPx, 6f * dpPx)
                )
                // Nozzle plate holes
                for (n in -4..4) {
                    drawCircle(Color(0xFF546E7A), radius = 1.2f * dpPx, center = Offset(headX + n * 4.5f * dpPx, nozzleBottomY - 1f * dpPx))
                }

                // Realistic multi-layered warm shower streams & droplets reaching ALL THE WAY down to the cat & bathtub!
                val targetWaterBottomY = tubTop + 6f * dpPx
                val totalFallHeight = (targetWaterBottomY - nozzleBottomY).coerceAtLeast(60f * dpPx)
                if (p < 0.85f) {
                    for (i in -4..4) {
                        val topX = headX + i * 4.5f * dpPx
                        val bottomX = headX + i * 7.5f * dpPx
                        // Continuous fine water ray from showerhead all the way to the cat in the tub
                        drawLine(
                            color = Color(0xFF81D4FA).copy(alpha = 0.42f),
                            start = Offset(topX, nozzleBottomY),
                            end = Offset(bottomX, targetWaterBottomY),
                            strokeWidth = 1.5f * dpPx,
                            cap = StrokeCap.Round
                        )
                        // 4 staggered cascading water stream segments along the full vertical path so it reaches the cat!
                        for (seg in 0..3) {
                            val phase = ((p * 4.5f + seg * 0.25f + (i + 4) * 0.07f) % 1f)
                            val segStartFrac = phase * 0.82f
                            val segEndFrac = (segStartFrac + 0.18f).coerceAtMost(1f)
                            val sx = topX + (bottomX - topX) * segStartFrac
                            val sy = nozzleBottomY + totalFallHeight * segStartFrac
                            val ex = topX + (bottomX - topX) * segEndFrac
                            val ey = nozzleBottomY + totalFallHeight * segEndFrac
                            drawLine(
                                color = if (seg % 2 == 0) Color(0xFF29B6F6).copy(alpha = 0.82f) else Color(0xFFE1F5FE).copy(alpha = 0.90f),
                                start = Offset(sx, sy),
                                end = Offset(ex, ey),
                                strokeWidth = 2f * dpPx,
                                cap = StrokeCap.Round
                            )
                        }
                        // Splash droplets bouncing right off the cat's head/fur and tub water surface!
                        val splashPhase = ((p * 7f + i * 0.19f) % 1f)
                        val splashX = bottomX + sin(splashPhase * PI.toFloat() * 2f + i) * 5f * dpPx
                        val splashY = targetWaterBottomY - 12f * dpPx - sin(splashPhase * PI.toFloat()) * 10f * dpPx
                        drawCircle(
                            color = Color(0xFFB3E5FC).copy(alpha = 0.85f),
                            radius = 1.8f * dpPx,
                            center = Offset(splashX, splashY)
                        )
                    }
                }

                // Fluffy soap foam along the top of the bathtub + floating iridescent bubbles
                for (f in 0..7) {
                    val fx = tubLeft + 9f * dpPx + f * ((tubW - 18f * dpPx) / 7f)
                    drawCircle(Color.White, radius = (8f + (f % 2) * 2.5f) * dpPx, center = Offset(fx, tubTop - 5f * dpPx))
                }
                for (b in 0..8) {
                    val angle = (b * 40f + p * 360f) * (PI.toFloat() / 180f)
                    val radius = (28f + (b % 3) * 13f) * dpPx
                    val bx = w * 0.50f + cos(angle) * radius
                    val by = (catPawsY - 34f * dpPx) + sin(angle) * (radius * 0.55f)
                    drawCircle(Color.White.copy(alpha = 0.85f), radius = (6.5f + (b % 3) * 2.5f) * dpPx, center = Offset(bx, by))
                    drawCircle(Color(0xFF81D4FA), radius = (6.5f + (b % 3) * 2.5f) * dpPx, center = Offset(bx, by), style = Stroke(width = 1.2f * dpPx))
                }
            }
        }

        PetAction.CARDBOARD_BOX -> {
            // Cardboard Box Train on wheels + Rope starting at the box hitch knot and ending in the user's hand!
            val trainCenterX = w * (0.50f + boxTrainXFraction)
            val boxW = 118f * dpPx
            val boxH = 48f * dpPx
            val boxLeft = trainCenterX - boxW / 2f
            val boxTop = catPawsY - 36f * dpPx
            val dir = if (boxTrainDirection >= 0f) 1f else -1f

            // Cardboard Box Train Car front panel
            drawRoundRect(
                color = Color(0xFFD7A86E),
                topLeft = Offset(boxLeft, boxTop),
                size = Size(boxW, boxH),
                cornerRadius = CornerRadius(7f * dpPx, 7f * dpPx)
            )
            // Top folded cardboard rim & decorative train stripe
            drawRoundRect(
                color = Color(0xFFB8864B),
                topLeft = Offset(boxLeft - 2.5f * dpPx, boxTop),
                size = Size(boxW + 5f * dpPx, 10f * dpPx),
                cornerRadius = CornerRadius(5f * dpPx, 5f * dpPx)
            )
            drawRect(
                color = propColor,
                topLeft = Offset(boxLeft + 4f * dpPx, boxTop + 18f * dpPx),
                size = Size(boxW - 8f * dpPx, 9f * dpPx)
            )
            // Little cardboard train smokestack on the front end of the box train
            val stackX = if (dir > 0f) boxLeft + boxW - 18f * dpPx else boxLeft + 7f * dpPx
            drawRoundRect(
                color = Color(0xFF8D6E63),
                topLeft = Offset(stackX, boxTop - 13f * dpPx),
                size = Size(10f * dpPx, 14f * dpPx),
                cornerRadius = CornerRadius(2.5f * dpPx, 2.5f * dpPx)
            )
            // Cardboard/Wooden Train Wheels with rotating spokes
            val wheelRadius = 11f * dpPx
            val wheelY = boxTop + boxH - 1.5f * dpPx
            val wheelXs = listOf(boxLeft + 22f * dpPx, boxLeft + boxW - 22f * dpPx)
            val wheelAngle = boxTrainXFraction * 18f + p * 6f
            wheelXs.forEach { wx ->
                drawCircle(Color(0xFF4E342E), radius = wheelRadius, center = Offset(wx, wheelY))
                drawCircle(Color(0xFFFFD54F), radius = wheelRadius - 2.5f * dpPx, center = Offset(wx, wheelY), style = Stroke(width = 2f * dpPx))
                drawLine(
                    color = Color(0xFFFFD54F),
                    start = Offset(wx - cos(wheelAngle) * 6.5f * dpPx, wheelY - sin(wheelAngle) * 6.5f * dpPx),
                    end = Offset(wx + cos(wheelAngle) * 6.5f * dpPx, wheelY + sin(wheelAngle) * 6.5f * dpPx),
                    strokeWidth = 2f * dpPx
                )
                drawCircle(Color(0xFFD7A86E), radius = 3f * dpPx, center = Offset(wx, wheelY))
            }

            // ROPE: Starting with rope knot on the front of the Cardboard Box Train and ending at the rope loop in your Hand!
            val ropeStartX = if (dir > 0f) boxLeft + boxW else boxLeft
            val ropeStartY = boxTop + boxH * 0.52f
            val handX = (ropeStartX + dir * (w * 0.22f)).coerceIn(22f * dpPx, w - 22f * dpPx)
            val handY = boxTop + 5f * dpPx + sin(p * PI.toFloat() * 4f) * 3f * dpPx

            // Starting Rope Hitch Eyelet & Knot on the Cardboard Box
            drawCircle(Color(0xFF78909C), radius = 4f * dpPx, center = Offset(ropeStartX, ropeStartY), style = Stroke(width = 2f * dpPx))
            drawCircle(Color(0xFFC89D66), radius = 3.8f * dpPx, center = Offset(ropeStartX + dir * 2.5f * dpPx, ropeStartY))

            // Braided Rope Path from Box Hitch to User's Hand
            val ropePath = Path().apply {
                moveTo(ropeStartX + dir * 2.5f * dpPx, ropeStartY)
                quadraticTo(
                    (ropeStartX + handX) / 2f,
                    maxOf(ropeStartY, handY) + 11f * dpPx,
                    handX - dir * 6f * dpPx,
                    handY
                )
            }
            drawPath(
                path = ropePath,
                color = Color(0xFF8D6E63),
                style = Stroke(width = 4.5f * dpPx, cap = StrokeCap.Round)
            )
            drawPath(
                path = ropePath,
                color = Color(0xFFD7B377),
                style = Stroke(width = 2.6f * dpPx, cap = StrokeCap.Round)
            )

            // Ending Rope Handle Loop & Knot held by the User's Hand
            val ropeEndX = handX - dir * 6f * dpPx
            drawCircle(
                color = Color(0xFFD7B377),
                radius = 5.5f * dpPx,
                center = Offset(ropeEndX, handY),
                style = Stroke(width = 2.6f * dpPx)
            )
            drawCircle(Color(0xFF8D6E63), radius = 3f * dpPx, center = Offset(ropeEndX, handY))

            // User's Pulling Hand gripping the end of the rope
            drawRoundRect(
                color = Color(0xFFFFCCBC),
                topLeft = Offset(handX - 10f * dpPx, handY - 9f * dpPx),
                size = Size(20f * dpPx, 17f * dpPx),
                cornerRadius = CornerRadius(7f * dpPx, 7f * dpPx)
            )
            drawRoundRect(
                color = Color(0xFFD78A76),
                topLeft = Offset(handX - 10f * dpPx, handY - 9f * dpPx),
                size = Size(20f * dpPx, 17f * dpPx),
                cornerRadius = CornerRadius(7f * dpPx, 7f * dpPx),
                style = Stroke(width = 1.5f * dpPx)
            )
            // Curled fingers gripping the rope handle
            for (f in -1..1) {
                drawRoundRect(
                    color = Color(0xFFFFAB91),
                    topLeft = Offset(handX - 3.5f * dpPx + f * 4f * dpPx, handY - 3.5f * dpPx),
                    size = Size(3.5f * dpPx, 8f * dpPx),
                    cornerRadius = CornerRadius(2f * dpPx, 2f * dpPx)
                )
            }
        }

        PetAction.KNOCK_WATER_CUP -> {
            // A Cup of Water spawns on the random prop; the cat swats it down, it spills, and the water dries fast!
            val catioLayout = if (selectedRoom == HouseRoom.OUTDOOR_CATIO) {
                computeCatioLayoutDp(w / dpPx, h / dpPx)
            } else {
                null
            }
            val surfaceX = when (waterCupPropIndex) {
                0 -> if (catioLayout != null) {
                    (catioLayout.leftCenterXDp + catioLayout.towerShelfWidthDp * 0.35f) * dpPx
                } else {
                    w * 0.25f
                }
                1 -> w * 0.59f
                else -> (w * 0.72f + 18f * dpPx).coerceAtMost(w - 28f * dpPx)
            }
            val surfaceY = when (waterCupPropIndex) {
                0 -> if (catioLayout != null) {
                    catioLayout.midShelfYDp * dpPx
                } else {
                    h * 0.52f
                }
                1 -> h * 0.59f
                else -> h * 0.61f
            }
            val floorLandingX = (surfaceX + 22f * dpPx).coerceAtMost(w - 26f * dpPx)
            val floorLandingY = catPawsY + 3f * dpPx

            val cupCenterX: Float
            val cupCenterY: Float
            val cupRotationDeg: Float
            val waterInsideCup: Float

            when {
                p < 0.28f -> {
                    // Phase 1: Cup sits upright on the prop full of water
                    cupCenterX = surfaceX
                    cupCenterY = surfaceY - 11f * dpPx
                    cupRotationDeg = 0f
                    waterInsideCup = 1f
                }
                p < 0.44f -> {
                    // Phase 2: Cat swats the cup with its paw; cup tips over the edge of the prop!
                    val tipT = (p - 0.28f) / 0.16f
                    cupCenterX = surfaceX + tipT * 11f * dpPx
                    cupCenterY = surfaceY - 8.5f * dpPx + tipT * 6f * dpPx
                    cupRotationDeg = tipT * 92f
                    waterInsideCup = (1f - tipT * 0.6f).coerceAtLeast(0.2f)
                }
                p < 0.62f -> {
                    // Phase 3: Cup tumbles down to the floor and spills its water!
                    val fallT = (p - 0.44f) / 0.18f
                    cupCenterX = surfaceX + 11f * dpPx + fallT * (floorLandingX - (surfaceX + 11f * dpPx))
                    cupCenterY = (surfaceY - 2.5f * dpPx) + (fallT * fallT) * (floorLandingY - (surfaceY - 2.5f * dpPx))
                    cupRotationDeg = 92f + fallT * 18f
                    waterInsideCup = 0f
                }
                else -> {
                    // Phase 4: Cup lies on its side on the floor while the spilled water puddle dries fast!
                    cupCenterX = floorLandingX
                    cupCenterY = floorLandingY
                    cupRotationDeg = 96f
                    waterInsideCup = 0f
                }
            }

            // Draw the Spilled Water Puddle on the floor (spills at p = 0.44 and DRIES FAST from p = 0.62 to 1.0!)
            if (p >= 0.40f) {
                val puddleScale = when {
                    p < 0.62f -> ((p - 0.40f) / 0.22f).coerceIn(0f, 1f)
                    else -> (1f - ((p - 0.62f) / 0.36f)).coerceIn(0f, 1f)
                }
                if (puddleScale > 0.02f) {
                    val puddleW = 68f * dpPx * puddleScale
                    val puddleH = 16f * dpPx * puddleScale
                    drawOval(
                        color = Color(0xFF29B6F6).copy(alpha = (0.72f * puddleScale).coerceIn(0f, 0.75f)),
                        topLeft = Offset(floorLandingX - puddleW * 0.35f, floorLandingY - puddleH * 0.4f),
                        size = Size(puddleW, puddleH)
                    )
                    drawOval(
                        color = Color(0xFFB3E5FC).copy(alpha = (0.65f * puddleScale).coerceIn(0f, 0.65f)),
                        topLeft = Offset(floorLandingX - puddleW * 0.15f, floorLandingY - puddleH * 0.2f),
                        size = Size(puddleW * 0.55f, puddleH * 0.45f)
                    )
                }
                // Fast-drying evaporation wisps rising as the puddle dries!
                if (p >= 0.62f && puddleScale > 0.05f) {
                    val evapProgress = (p - 0.62f) / 0.38f
                    for (wisp in -1..1) {
                        val wx = floorLandingX + 10f * dpPx + wisp * 11f * dpPx
                        val wy = floorLandingY - 7f * dpPx - evapProgress * 18f * dpPx
                        drawLine(
                            color = Color(0xFF81D4FA).copy(alpha = (1f - evapProgress).coerceIn(0f, 0.8f)),
                            start = Offset(wx, wy + 7f * dpPx),
                            end = Offset(wx + sin(p * 20f + wisp) * 3f * dpPx, wy),
                            strokeWidth = 1.6f * dpPx,
                            cap = StrokeCap.Round
                        )
                    }
                }
            }

            // Falling water stream while cup is tipping/falling (p in 0.34..0.62)
            if (p in 0.34f..0.62f) {
                drawLine(
                    color = Color(0xFF4FC3F7).copy(alpha = 0.78f),
                    start = Offset(cupCenterX + 6f * dpPx, cupCenterY),
                    end = Offset(floorLandingX + 6f * dpPx, floorLandingY),
                    strokeWidth = 3.5f * dpPx,
                    cap = StrokeCap.Round
                )
            }

            // Draw the Glass Cup of Water
            withTransform({
                rotate(degrees = cupRotationDeg, pivot = Offset(cupCenterX, cupCenterY))
            }) {
                // Glass cup body
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.78f),
                    topLeft = Offset(cupCenterX - 8.5f * dpPx, cupCenterY - 11f * dpPx),
                    size = Size(17f * dpPx, 22f * dpPx),
                    cornerRadius = CornerRadius(3f * dpPx, 3f * dpPx)
                )
                // Blue water inside the cup before it finishes spilling
                if (waterInsideCup > 0.05f) {
                    val waterH = 16f * dpPx * waterInsideCup
                    drawRoundRect(
                        color = Color(0xFF29B6F6).copy(alpha = 0.85f),
                        topLeft = Offset(cupCenterX - 6.5f * dpPx, cupCenterY + 9f * dpPx - waterH),
                        size = Size(13f * dpPx, waterH),
                        cornerRadius = CornerRadius(2.5f * dpPx, 2.5f * dpPx)
                    )
                }
                // Glass cup rim & outline
                drawRoundRect(
                    color = Color(0xFF81D4FA),
                    topLeft = Offset(cupCenterX - 8.5f * dpPx, cupCenterY - 11f * dpPx),
                    size = Size(17f * dpPx, 22f * dpPx),
                    cornerRadius = CornerRadius(3f * dpPx, 3f * dpPx),
                    style = Stroke(width = 1.8f * dpPx)
                )
            }
        }

        PetAction.CHASE_LASER -> {
            val laserX = w * 0.5f + sin(p * PI.toFloat() * 4f) * (w * 0.28f)
            val laserY = catPawsY - 5f * dpPx + cos(p * PI.toFloat() * 6f) * 10f * dpPx
            drawCircle(
                color = Color(0xFFFF1744).copy(alpha = 0.35f),
                radius = 11f * dpPx,
                center = Offset(laserX, laserY)
            )
            drawCircle(
                color = Color(0xFFFF1744),
                radius = 4.8f * dpPx,
                center = Offset(laserX, laserY)
            )
        }

        PetAction.FEATHER_WAND -> {
            val leap = abs(sin(p * PI.toFloat() * 2f))
            val isBiting = leap > 0.40f
            val tugY = if (isBiting) 9f * dpPx * abs(sin(p * PI.toFloat() * 8f)) else 0f
            val featherX = w * 0.5f + sin(p * PI.toFloat() * 4f) * 26f * dpPx
            val featherY = h * 0.32f + cos(p * PI.toFloat() * 4f) * 10f * dpPx + tugY

            // Wand handle and flexible string pulling down when cat bites!
            drawLine(
                color = Color(0xFF8D6E63),
                start = Offset(w * 0.75f, 0f),
                end = Offset(featherX, featherY),
                strokeWidth = if (isBiting) 2.6f * dpPx else 1.8f * dpPx
            )
            // Fluffy feather being played with and bitten
            drawOval(
                color = propColor,
                topLeft = Offset(featherX - 8f * dpPx, featherY),
                size = Size(16f * dpPx, 28f * dpPx)
            )
            // Secondary colored fluff tips
            drawOval(
                color = Color.White.copy(alpha = 0.85f),
                topLeft = Offset(featherX - 4.5f * dpPx, featherY + 8f * dpPx),
                size = Size(9f * dpPx, 15f * dpPx)
            )
            if (isBiting) {
                // Playful chomp sparkles around the cat's mouth and feather tip!
                for (s in -1..1) {
                    drawCircle(
                        color = Color(0xFFFFD54F),
                        radius = 2.4f * dpPx,
                        center = Offset(featherX + s * 8f * dpPx, featherY + 25f * dpPx)
                    )
                }
            }
        }

        PetAction.CHASE_SHADOW -> {
            // Animated dark shadow on the floor that the cat hilariously chases in circles!
            val spinPhase = when {
                p < 0.22f -> (p / 0.22f) * 0.20f
                p < 0.82f -> 0.20f + ((p - 0.22f) / 0.60f) * 0.80f
                else -> 1f
            }
            val shadowAngle = spinPhase * PI.toFloat() * 6f + 0.45f
            val shadowDist = if (p in 0.22f..0.82f) (w * 0.24f) else (w * 0.12f)
            val shadowX = w * 0.5f + sin(shadowAngle) * shadowDist
            val shadowY = catPawsY - 2f * dpPx + cos(shadowAngle) * 9f * dpPx

            // Shadow ellipse on rug
            drawOval(
                color = Color(0xFF263238).copy(alpha = 0.45f),
                topLeft = Offset(shadowX - 20f * dpPx, shadowY - 8f * dpPx),
                size = Size(40f * dpPx, 16f * dpPx)
            )
            // Cute shadow ears poking up
            val earPath = Path().apply {
                moveTo(shadowX - 10.5f * dpPx, shadowY - 6f * dpPx)
                lineTo(shadowX - 15f * dpPx, shadowY - 14f * dpPx)
                lineTo(shadowX - 6f * dpPx, shadowY - 7f * dpPx)
                close()
                moveTo(shadowX + 6f * dpPx, shadowY - 7f * dpPx)
                lineTo(shadowX + 15f * dpPx, shadowY - 14f * dpPx)
                lineTo(shadowX + 10.5f * dpPx, shadowY - 6f * dpPx)
                close()
            }
            drawPath(earPath, color = Color(0xFF263238).copy(alpha = 0.45f))

            // Swiping paw dust ripples when cat pounces on shadow
            if (p in 0.22f..0.82f) {
                val pawSwipePhase = (p * 10f) % 1f
                drawCircle(
                    color = Color.White.copy(alpha = 0.55f * (1f - pawSwipePhase)),
                    radius = 7f * dpPx + pawSwipePhase * 13f * dpPx,
                    center = Offset(shadowX, shadowY),
                    style = Stroke(width = 1.6f * dpPx)
                )
            }
        }

        PetAction.ULTRA_ZOOMIES -> {
            // Crazy Ultra Zoomies speed streaks, dust clouds, and ricochet impact rings across the whole stage!
            val zoomCenterX = w * 0.5f + sin(p * PI.toFloat() * 9f) * (w * 0.36f)
            val zoomCenterY = catPawsY - abs(sin(p * PI.toFloat() * 7f)) * (h * 0.58f)
            for (i in 0..7) {
                val trailPhase = (p * 12f + i * 0.14f) % 1f
                val sx = w * (0.12f + ((i * 0.19f + trailPhase * 0.5f) % 0.76f))
                val sy = h * (0.18f + ((i * 0.23f + trailPhase * 0.4f) % 0.68f))
                drawLine(
                    color = Color(0xFFFFD54F).copy(alpha = 0.75f),
                    start = Offset(sx - 22f * dpPx, sy),
                    end = Offset(sx + 22f * dpPx, sy - 7f * dpPx),
                    strokeWidth = 2.6f * dpPx,
                    cap = StrokeCap.Round
                )
            }
            for (d in -1..1) {
                drawCircle(
                    color = Color.White.copy(alpha = 0.65f),
                    radius = (13f + abs(d) * 5f) * dpPx,
                    center = Offset(zoomCenterX + d * 21f * dpPx, zoomCenterY + 14f * dpPx),
                    style = Stroke(width = 2f * dpPx)
                )
            }
        }

        PetAction.WAIT_AND_POUNCE -> {
            // Animated clockwork mouse target that scurries until Luna pounces & catches it at p = 0.72!
            val catchXDp = maxOf((w / dpPx) * 0.20f, 42f)
            val baseTargetX = w * 0.5f + catchXDp * dpPx
            val isCaught = p >= 0.72f
            val scurryX = if (isCaught) 0f else sin(p * PI.toFloat() * 10f) * 10f * dpPx
            val scurryY = if (isCaught) 0f else abs(sin(p * PI.toFloat() * 8f)) * 4f * dpPx
            val targetX = baseTargetX + scurryX
            val targetY = catPawsY - 4f * dpPx - scurryY

            val targetAlpha = when {
                p < 0.08f -> (p / 0.08f).coerceIn(0f, 1f)
                p > 0.88f -> ((1f - p) / 0.12f).coerceIn(0f, 1f)
                else -> 1f
            }
            if (targetAlpha > 0.02f) {
                // Curled clockwork mouse tail
                drawLine(
                    color = Color(0xFFEF9A9A).copy(alpha = targetAlpha),
                    start = Offset(targetX + 10f * dpPx, targetY),
                    end = Offset(targetX + 20f * dpPx, targetY - 5f * dpPx + sin(p * 24f) * 3f * dpPx),
                    strokeWidth = 2.2f * dpPx,
                    cap = StrokeCap.Round
                )
                // Mouse body & cute ears
                drawOval(
                    color = Color(0xFFB0BEC5).copy(alpha = targetAlpha),
                    topLeft = Offset(targetX - 12f * dpPx, targetY - 7f * dpPx),
                    size = Size(24f * dpPx, 14f * dpPx)
                )
                drawCircle(Color(0xFF90A4AE).copy(alpha = targetAlpha), radius = 4f * dpPx, center = Offset(targetX - 8f * dpPx, targetY - 8f * dpPx))
                drawCircle(Color(0xFFE91E63).copy(alpha = targetAlpha), radius = 2f * dpPx, center = Offset(targetX - 11f * dpPx, targetY - 1f * dpPx))
            }

            // Catch impact ring & golden sparkles on pounce landing (p in 0.72..0.90)
            if (p in 0.72f..0.90f) {
                val ringT = ((p - 0.72f) / 0.18f).coerceIn(0f, 1f)
                drawCircle(
                    color = Color(0xFFFFD54F).copy(alpha = 0.85f * (1f - ringT)),
                    radius = (12f + ringT * 28f) * dpPx,
                    center = Offset(baseTargetX, catPawsY - 2f * dpPx),
                    style = Stroke(width = 2.5f * dpPx)
                )
                for (s in -2..2) {
                    val sx = baseTargetX + s * 11f * dpPx * (0.4f + ringT)
                    val sy = catPawsY - 12f * dpPx - ringT * 22f * dpPx + abs(s) * 4f * dpPx
                    drawCircle(
                        color = Color(0xFFFFCA28).copy(alpha = (1f - ringT).coerceIn(0f, 1f)),
                        radius = 3f * dpPx,
                        center = Offset(sx, sy)
                    )
                }
            }
        }

        PetAction.GO_HIDE_BURST -> {
            // NO spawned cover objects or opacity hiding — the persistent room object itself conceals Furrballs!
            // Draw only light playful kinetic sparkles & dust puffs from the real hiding object as she springs out!
            if (p in 0.74f..0.88f) {
                val spot = computeRoomHidingSpotDp(selectedRoom, w / dpPx, h / dpPx)
                val originX = (if (spot.enterFromRight) spot.entryXDp else spot.hideCenterXDp) * dpPx
                val originY = (if (spot.enterFromRight) spot.concealedCatCenterYDp else spot.objectTopDp) * dpPx
                val burstT = ((p - 0.74f) / 0.14f).coerceIn(0f, 1f)
                val fade = (1f - burstT).coerceIn(0f, 1f)
                for (ray in 0..7) {
                    val angle = (ray * 45f) * (PI.toFloat() / 180f)
                    val rStart = (12f + burstT * 20f) * dpPx
                    val rEnd = rStart + 18f * dpPx
                    drawLine(
                        color = if (ray % 2 == 0) Color(0xFFFFD54F).copy(alpha = fade) else Color(0xFF81D4FA).copy(alpha = fade),
                        start = Offset(originX + cos(angle) * rStart, originY + sin(angle) * rStart),
                        end = Offset(originX + cos(angle) * rEnd, originY + sin(angle) * rEnd),
                        strokeWidth = 2.6f * dpPx,
                        cap = StrokeCap.Round
                    )
                }
            }
        }

        else -> Unit
    }
}

@Composable
internal fun CatCustomizationDialog(
    catName: String,
    primaryColor: Color,
    secondaryColor: Color,
    eyeColor: Color,
    rightEyeColor: Color,
    equippedAccessory: CatAccessory = CatAccessory.NONE,
    propColor: Color,
    bedColor: Color = CatCustomizationCatalog.DEFAULT_BED_COLOR,
    selectedRoom: HouseRoom,
    pawCoins: Int,
    unlockedIds: Set<String>,
    initialTab: Int = 0,
    appLanguage: AppLanguage = AppLanguage.DEFAULT,
    onSelectLanguage: (AppLanguage) -> Unit = {},
    onUnlockItem: (String, Int) -> Boolean,
    onSelectCatProfile: (CatProfile) -> Unit,
    onSelectPropColor: (Color) -> Unit,
    onSelectBedColor: (Color) -> Unit = {},
    onSelectRoom: (HouseRoom) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalStrings.current
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab) }
    var unlockHint by remember { mutableStateOf<String?>(null) }
    val tabs = listOf(
        stripUiEmojis(strings["studio.tab.cats"]),
        stripUiEmojis(strings["studio.tab.rooms"]),
        stripUiEmojis(strings["studio.tab.props"]),
        stripUiEmojis(strings["studio.tab.language"])
    )
    val previewClock = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        previewClock.animateTo(
            targetValue = 60f,
            animationSpec = infiniteRepeatable(
                animation = tween(60_000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            )
        )
    }
    val previewPose = remember(previewClock.value) {
        val t = previewClock.value
        val blink = (t % 3.6f) in 3.40f..3.54f
        CatArticulationPose(
            spineArch = sin(t * 2.2f) * 0.12f,
            headTiltDeg = sin(t * 1.1f) * 6f,
            earTwitchDeg = sin(t * 3.1f) * 3f,
            tailPhase = t * 2.6f,
            tailExcitement = 0.85f,
            tailPose = CatTailPose.CURIOUS_QUESTION,
            eyeState = if (blink) CatEyeState.HAPPY_CLOSED else CatEyeState.NORMAL,
            blushIntensity = 0.55f
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .fillMaxHeight(0.88f)
                .clip(RoundedCornerShape(28.dp))
                .border(1.5.dp, ShellBorder, RoundedCornerShape(28.dp)),
            shape = RoundedCornerShape(28.dp),
            color = CatSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = AppIcons.Studio,
                            contentDescription = null,
                            tint = CatOrangeDark,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = stripUiEmojis(strings["studio.title"]),
                            fontSize = 19.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = CatBrownText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = WarmAmberSoft
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = AppIcons.Coins,
                                    contentDescription = null,
                                    tint = GhibliGold,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = strings.formatNumber(pawCoins),
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp,
                                    color = CatBrownText
                                )
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = GhibliWashi,
                            modifier = Modifier
                                .size(38.dp)
                                .border(1.dp, ShellBorder, CircleShape)
                                .clip(CircleShape)
                                .semantics { contentDescription = strings["common.close"] }
                                .clickable(role = Role.Button) {
                                    CatSoundEngine.playMenuNavigate()
                                    onDismiss()
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = AppIcons.Close,
                                    contentDescription = null,
                                    tint = CatBrownText,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Live Preview of the Articulated Cat with Cat-Type-Specific Pattern, Coat & Equipped Accessory (uncropped & centered)
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = selectedRoom.wallColor,
                    modifier = Modifier
                        .size(104.dp)
                        .border(2.dp, propColor, RoundedCornerShape(20.dp))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        RealisticCatView(
                            primaryColor = primaryColor,
                            secondaryColor = secondaryColor,
                            eyeColor = eyeColor,
                            rightEyeColor = rightEyeColor,
                            accessory = equippedAccessory,
                            pose = previewPose,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Tab Selector
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    tabs.forEachIndexed { index, title ->
                        ModernFilterChip(
                            text = title,
                            selected = selectedTab == index,
                            onClick = {
                                CatSoundEngine.playPageTurn()
                                selectedTab = index
                                unlockHint = null
                            }
                        )
                    }
                }

                unlockHint?.let { hint ->
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFFFECB3),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = hint,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = CatBrownText,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    when (selectedTab) {
                        0, 1, 2 -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState()),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                when (selectedTab) {
                    0 -> {
                        Text(
                            text = strings["studio.pick_cat_hint"],
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = MutedSlateText,
                            modifier = Modifier
                                .align(Alignment.Start)
                                .padding(bottom = 6.dp)
                        )
                        // Pick Between Cats
                        CatCustomizationCatalog.catProfiles.forEach { profile ->
                            val catUnlockKey = "cat_${profile.id}"
                            val isUnlocked = profile.costCoins == 0 ||
                                unlockedIds.contains(catUnlockKey) ||
                                unlockedIds.contains(profile.id)
                            val isSelected = profile.name == catName
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .border(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) StrongBorder else ShellBorder,
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    .clickable {
                                        if (isUnlocked) {
                                            unlockHint = null
                                            CatSoundEngine.playButtonTap()
                                            onSelectCatProfile(profile)
                                        } else if (onUnlockItem(catUnlockKey, profile.costCoins)) {
                                            unlockHint = null
                                            CatSoundEngine.playCollectableUnlockChime()
                                            onSelectCatProfile(profile)
                                        } else {
                                            unlockHint = strings.format(
                                                "studio.need_more_coins_item",
                                                "count" to strings.formatNumber(profile.costCoins - pawCoins),
                                                "item" to profile.name
                                            )
                                        }
                                    },
                                shape = RoundedCornerShape(16.dp),
                                color = GhibliWashi
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(52.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(CatSurface)
                                            .padding(4.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        RealisticCatView(
                                            primaryColor = profile.defaultPrimary,
                                            secondaryColor = profile.defaultSecondary,
                                            eyeColor = profile.eyeColor,
                                            rightEyeColor = profile.rightEyeColor,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = profile.name,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = CatBrownText
                                        )
                                        Text(
                                            text = strings.catSubtitle(profile),
                                            fontSize = 12.sp,
                                            color = MutedSlateText
                                        )
                                    }
                                    if (isSelected || isUnlocked) {
                                        Text(
                                            text = stripUiEmojis(
                                                if (isSelected) strings["common.active"] else strings["common.select"]
                                            ),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = CatOrangeDark
                                        )
                                    } else {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Icon(
                                                imageVector = AppIcons.Lock,
                                                contentDescription = null,
                                                tint = CatOrangeDark,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = strings.formatNumber(profile.costCoins),
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                color = CatOrangeDark
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    1 -> {
                        // Pick Between House Rooms
                        HouseRoom.entries.forEach { room ->
                            val isUnlocked = room.costCoins == 0 || unlockedIds.contains(room.id)
                            val isSelected = selectedRoom == room
                            val roomTitle = strings.roomTitle(room)
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .border(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) StrongBorder else ShellBorder,
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    .clickable {
                                        if (isUnlocked) {
                                            unlockHint = null
                                            CatSoundEngine.playButtonTap()
                                            onSelectRoom(room)
                                        } else if (onUnlockItem(room.id, room.costCoins)) {
                                            unlockHint = null
                                            CatSoundEngine.playCollectableUnlockChime()
                                            onSelectRoom(room)
                                        } else {
                                            unlockHint = strings.format(
                                                "studio.need_more_coins_item",
                                                "count" to strings.formatNumber(room.costCoins - pawCoins),
                                                "item" to roomTitle
                                            )
                                        }
                                    },
                                shape = RoundedCornerShape(16.dp),
                                color = GhibliWashi
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = CatSurface,
                                        modifier = Modifier.size(40.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = AppIcons.iconForRoom(room),
                                                contentDescription = null,
                                                tint = CatOrangeDark,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = stripUiEmojis(roomTitle),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = CatBrownText
                                        )
                                        Text(
                                            text = stripUiEmojis(strings.roomSubtitle(room)),
                                            fontSize = 12.sp,
                                            color = MutedSlateText
                                        )
                                    }
                                    if (isSelected || isUnlocked) {
                                        Text(
                                            text = stripUiEmojis(
                                                if (isSelected) strings["common.active"] else strings["common.enter"]
                                            ),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = CatOrangeDark
                                        )
                                    } else {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Icon(
                                                imageVector = AppIcons.Lock,
                                                contentDescription = null,
                                                tint = CatOrangeDark,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = strings.formatNumber(room.costCoins),
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                color = CatOrangeDark
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    2 -> {
                        // Prop Color Selector (Woolen Ball, Cat Tree, Cushion, Feather)
                        Text(
                            text = strings["studio.prop_color_header"],
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = CatBrownText,
                            modifier = Modifier.align(Alignment.Start)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        ColorSwatchRow(
                            swatches = CatCustomizationCatalog.propColors,
                            selectedColor = propColor,
                            unlockedIds = unlockedIds,
                            onSelect = { swatch ->
                                if (swatch.costCoins == 0 || unlockedIds.contains(swatch.id)) {
                                    unlockHint = null
                                    CatSoundEngine.playButtonTap()
                                    onSelectPropColor(swatch.color)
                                } else if (onUnlockItem(swatch.id, swatch.costCoins)) {
                                    unlockHint = null
                                    CatSoundEngine.playCollectableUnlockChime()
                                    onSelectPropColor(swatch.color)
                                } else {
                                    unlockHint = strings.format(
                                        "studio.need_more_coins_item",
                                        "count" to strings.formatNumber(swatch.costCoins - pawCoins),
                                        "item" to strings.swatchName(swatch)
                                    )
                                }
                            }
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = strings["studio.bed_color_header"],
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = CatBrownText,
                            modifier = Modifier.align(Alignment.Start)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        ColorSwatchRow(
                            swatches = CatCustomizationCatalog.bedColors,
                            selectedColor = bedColor,
                            unlockedIds = unlockedIds,
                            onSelect = { swatch ->
                                unlockHint = null
                                CatSoundEngine.playButtonTap()
                                onSelectBedColor(swatch.color)
                            }
                        )
                    }

                                }
                            }
                        }

                        3 -> {
                            Column(modifier = Modifier.fillMaxSize()) {
                                Text(
                                    text = strings["onboarding.settings_subtitle"],
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp,
                                    color = MutedSlateText,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )
                                LanguagePickerGrid(
                                    selectedLanguage = appLanguage,
                                    onSelectLanguage = onSelectLanguage,
                                    maxGridHeight = 420.dp,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                ModernPrimaryButton(
                    text = strings["studio.done_button"],
                    onClick = {
                        CatSoundEngine.playMenuNavigate()
                        onDismiss()
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun ColorSwatchRow(
    swatches: List<ColorSwatch>,
    selectedColor: Color,
    unlockedIds: Set<String>,
    onSelect: (ColorSwatch) -> Unit
) {
    val strings = LocalStrings.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        swatches.forEach { swatch ->
            val isUnlocked = swatch.costCoins == 0 || unlockedIds.contains(swatch.id)
            val isSelected = swatch.color == selectedColor
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.clickable { onSelect(swatch) }
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(swatch.color)
                        .border(
                            width = if (isSelected) 3.dp else 1.5.dp,
                            color = if (isSelected) StrongBorder else ShellBorder,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isSelected) {
                        val luma = swatch.color.red * 0.299f + swatch.color.green * 0.587f + swatch.color.blue * 0.114f
                        val checkColor = if (luma > 0.72f) CatBrownText else GhibliWashi
                        Icon(
                            imageVector = AppIcons.Check,
                            contentDescription = null,
                            tint = checkColor,
                            modifier = Modifier.size(20.dp)
                        )
                    } else if (!isUnlocked) {
                        Icon(
                            imageVector = AppIcons.Lock,
                            contentDescription = null,
                            tint = GhibliWashi,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = if (isUnlocked) stripUiEmojis(strings.swatchShortName(swatch)) else strings.formatNumber(swatch.costCoins),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CatBrownText
                )
            }
        }
    }
}

private class PoseBlendHolder(
    var lastKey: Any? = null,
    var lastPose: CatArticulationPose = CatArticulationPose(),
    var fromPose: CatArticulationPose? = null
)

@Composable
private fun RoundTopMenuButton(
    icon: ImageVector,
    label: String,
    backgroundColor: Color,
    borderColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isActive: Boolean = false
) {
    ModernTopNavButton(
        icon = icon,
        label = stripUiEmojis(label),
        containerColor = backgroundColor,
        accentBorderColor = borderColor,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        isActive = isActive
    )
}

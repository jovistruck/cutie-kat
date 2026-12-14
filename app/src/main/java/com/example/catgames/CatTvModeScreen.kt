package com.example.catgames

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.catgames.i18n.AppLanguage
import com.example.catgames.i18n.LocalStrings
import com.example.catgames.ui.components.AppIcons
import com.example.catgames.ui.components.ModernCareDockButton
import com.example.catgames.ui.components.ModernFilterChip
import com.example.catgames.ui.components.ModernSecondaryButton
import com.example.catgames.ui.components.ModernTopPillButton
import com.example.catgames.ui.components.stripUiEmojis
import com.example.catgames.ui.theme.CatBrownText
import com.example.catgames.ui.theme.CatCream
import com.example.catgames.ui.theme.CatOrange
import com.example.catgames.ui.theme.CatOrangeDark
import com.example.catgames.ui.theme.CatSurface
import com.example.catgames.ui.theme.GhibliGold
import com.example.catgames.ui.theme.GhibliWashi
import com.example.catgames.ui.theme.LocalSeasonalPalette
import com.example.catgames.ui.theme.LocalSeasonalTheme
import com.example.catgames.ui.theme.MutedSlateText
import com.example.catgames.ui.theme.ShellBorder
import com.example.catgames.ui.theme.WarmAmberSoft
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

enum class CatTvChannel(
    val channelNum: Int,
    val emoji: String,
    val title: String,
    val screenBg: Color
) {
    BIRD_GARDEN(1, "🐦", "CH 1 • Bird & Tree Window", Color(0xFF81D4FA)),
    AQUARIUM_REEF(2, "🐠", "CH 2 • Coral Reef Aquarium", Color(0xFF0288D1)),
    MOUSE_CHASE(3, "🐭", "CH 3 • Mouse Kitchen Floor", Color(0xFFFFF3E0)),
    BUTTERFLY_MEADOW(4, "🦋", "CH 4 • Butterfly Meadow", Color(0xFFB3E5FC))
}

enum class CatTvAntic(
    val emoji: String,
    val title: String,
    val durationMs: Int
) {
    SLAP_SCREEN("🐾", "Slap TV", 4200),
    MEOWY_CHATTER("😸", "Meowy Chatter", 3800),
    COUCH_POPCORN("🍿", "Munch Popcorn", 4200),
    PEEK_BEHIND_TV("👀", "Peek Behind TV", 4400),
    TOP_OF_TV("📺", "Perch on TV", 4600),
    STEP_ON_REMOTE("📱", "Step on Remote", 3800),
    KNOCK_TV_DOWN("💥", "Knock TV Down", 6400),
    ZOOMIES("⚡", "Zoomies", 3600),
    ULTRA_ZOOMIES("🌪️", "Ultra Zoomies", 4800)
}

/**
 * Holds randomized procedural parameters for the current TV broadcast so every time
 * the user and cat watch a channel, branches, connected leaves, fish, mice, flowers,
 * or funny cats are placed differently across X, Y, and Z-depth while keeping perspective!
 */
private data class LeafAttachment(
    val tAlongBranch: Float,
    val sideSign: Float,
    val twigLength: Float,
    val leafWidth: Float,
    val leafHeight: Float,
    val leafShade: Color
)

private data class BranchSpec(
    val fromLeft: Boolean,
    val startYFrac: Float,
    val lengthFrac: Float,
    val slopeYFrac: Float,
    val depthScale: Float,
    val leaves: List<LeafAttachment>
)

private data class FishSpec(
    val color: Color,
    val stripeColor: Color,
    val yFrac: Float,
    val depthScale: Float,
    val speedMult: Float,
    val phaseOffset: Float,
    val swimRight: Boolean
)

private data class SeaweedSpec(
    val xFrac: Float,
    val heightFrac: Float,
    val depthScale: Float,
    val color: Color
)

private data class CheeseSpec(
    val xFrac: Float,
    val yFrac: Float,
    val depthScale: Float
)

private data class FlowerSpec(
    val xFrac: Float,
    val stemHeightFrac: Float,
    val leanFrac: Float,
    val depthScale: Float,
    val petalColor: Color
)

private data class RandomizedChannelScene(
    val seed: Int,
    // CH 1: Bird & Tree Window
    val branches: List<BranchSpec>,
    val birdBodyColor: Color,
    val birdWingColor: Color,
    val cloudXFracs: List<Float>,
    // CH 2: Coral Reef Aquarium
    val seaweeds: List<SeaweedSpec>,
    val fishes: List<FishSpec>,
    // CH 3: Mouse Kitchen Floor
    val mouseHoleXFracs: List<Float>,
    val cheeses: List<CheeseSpec>,
    val mouseCoatColor: Color,
    // CH 4: Butterfly Meadow
    val flowers: List<FlowerSpec>,
    val butterfly1Color: Color,
    val butterfly2Color: Color
)

private fun createRandomizedChannelScene(seed: Int): RandomizedChannelScene {
    val rng = Random(seed)

    // 1. Randomized Branches with logically connected leaves along each branch in X, Y, and Z-depth
    val leafPalette = listOf(
        Color(0xFF2E7D32),
        Color(0xFF388E3C),
        Color(0xFF43A047),
        Color(0xFF66BB6A)
    )
    val branches = List(3) { idx ->
        val fromLeft = if (idx == 0) true else if (idx == 1) false else rng.nextBoolean()
        val startYFrac = (0.24f + idx * 0.22f + rng.nextFloat() * 0.12f).coerceIn(0.20f, 0.80f)
        val lengthFrac = 0.44f + rng.nextFloat() * 0.30f
        val slopeYFrac = (rng.nextFloat() - 0.5f) * 0.24f
        val depthScale = 0.78f + rng.nextFloat() * 0.42f // Z-axis perspective scale
        val leafCount = 5 + rng.nextInt(3)
        val leaves = List(leafCount) { lIdx ->
            val t = (0.18f + (lIdx.toFloat() / leafCount) * 0.76f + (rng.nextFloat() - 0.5f) * 0.06f)
                .coerceIn(0.15f, 0.96f)
            LeafAttachment(
                tAlongBranch = t,
                sideSign = if (lIdx % 2 == 0) -1f else 1f,
                twigLength = (7f + rng.nextFloat() * 5f) * depthScale,
                leafWidth = (15f + rng.nextFloat() * 7f) * depthScale,
                leafHeight = (9f + rng.nextFloat() * 4f) * depthScale,
                leafShade = leafPalette[rng.nextInt(leafPalette.size)]
            )
        }
        BranchSpec(
            fromLeft = fromLeft,
            startYFrac = startYFrac,
            lengthFrac = lengthFrac,
            slopeYFrac = slopeYFrac,
            depthScale = depthScale,
            leaves = leaves
        )
    }

    val birdColors = listOf(
        Color(0xFFEF5350) to Color(0xFFC62828), // Red Cardinal
        Color(0xFF29B6F6) to Color(0xFF0277BD), // Blue Jay
        Color(0xFFFFCA28) to Color(0xFFF57F17), // Goldfinch
        Color(0xFF66BB6A) to Color(0xFF2E7D32)  // Green Parakeet
    )
    val chosenBird = birdColors[rng.nextInt(birdColors.size)]
    val cloudXFracs = List(2) { 0.18f + it * 0.45f + rng.nextFloat() * 0.18f }

    // 2. Randomized Aquarium Seaweeds & Tropical Fish
    val seaweeds = List(5) { idx ->
        SeaweedSpec(
            xFrac = (0.12f + idx * 0.19f + (rng.nextFloat() - 0.5f) * 0.08f).coerceIn(0.08f, 0.92f),
            heightFrac = 0.25f + rng.nextFloat() * 0.30f,
            depthScale = 0.75f + rng.nextFloat() * 0.45f,
            color = if (rng.nextBoolean()) Color(0xFF26A69A) else Color(0xFF66BB6A)
        )
    }
    val fishColors = listOf(
        Color(0xFFFF9800) to Color.White,
        Color(0xFFFFEB3B) to Color(0xFF0288D1),
        Color(0xFFFF4081) to Color(0xFFFFF59D),
        Color(0xFF00E676) to Color(0xFF004D40)
    )
    val fishes = List(3) { idx ->
        val pair = fishColors[(idx + rng.nextInt(fishColors.size)) % fishColors.size]
        FishSpec(
            color = pair.first,
            stripeColor = pair.second,
            yFrac = 0.25f + idx * 0.22f + (rng.nextFloat() - 0.5f) * 0.10f,
            depthScale = 0.75f + rng.nextFloat() * 0.45f,
            speedMult = 1f + rng.nextFloat() * 0.8f,
            phaseOffset = rng.nextFloat(),
            swimRight = rng.nextBoolean()
        )
    }

    // 3. Randomized Mouse Kitchen Floor
    val mouseHoleXFracs = listOf(
        0.18f + rng.nextFloat() * 0.20f,
        0.62f + rng.nextFloat() * 0.22f
    )
    val cheeses = List(2) { idx ->
        CheeseSpec(
            xFrac = 0.24f + idx * 0.42f + (rng.nextFloat() - 0.5f) * 0.14f,
            yFrac = 0.68f + rng.nextFloat() * 0.18f,
            depthScale = 0.82f + rng.nextFloat() * 0.35f
        )
    }
    val mouseCoats = listOf(Color(0xFF9E9E9E), Color(0xFFD7CCC8), Color(0xFF8D6E63))

    // 4. Randomized Butterfly Meadow
    val petalPalette = listOf(Color(0xFFFF80AB), Color(0xFFFFD54F), Color(0xFFB388FF), Color(0xFFFF8A65))
    val flowers = List(5) { idx ->
        FlowerSpec(
            xFrac = (0.14f + idx * 0.18f + (rng.nextFloat() - 0.5f) * 0.07f).coerceIn(0.10f, 0.90f),
            stemHeightFrac = 0.26f + rng.nextFloat() * 0.26f,
            leanFrac = (rng.nextFloat() - 0.5f) * 0.10f,
            depthScale = 0.80f + rng.nextFloat() * 0.40f,
            petalColor = petalPalette[rng.nextInt(petalPalette.size)]
        )
    }

    return RandomizedChannelScene(
        seed = seed,
        branches = branches,
        birdBodyColor = chosenBird.first,
        birdWingColor = chosenBird.second,
        cloudXFracs = cloudXFracs,
        seaweeds = seaweeds,
        fishes = fishes,
        mouseHoleXFracs = mouseHoleXFracs,
        cheeses = cheeses,
        mouseCoatColor = mouseCoats[rng.nextInt(mouseCoats.size)],
        flowers = flowers,
        butterfly1Color = petalPalette[rng.nextInt(petalPalette.size)],
        butterfly2Color = petalPalette[rng.nextInt(petalPalette.size)]
    )
}

@Composable
fun CatTvModeScreen(
    catName: String,
    catNickname: String = "",
    primaryColor: Color,
    secondaryColor: Color,
    eyeColor: Color,
    rightEyeColor: Color = eyeColor,
    equippedAccessory: CatAccessory = CatAccessory.NONE,
    propColor: Color,
    bedColor: Color = CatCustomizationCatalog.DEFAULT_BED_COLOR,
    selectedRoom: HouseRoom = HouseRoom.LIVING_ROOM,
    dailyFavoriteRoom: HouseRoom = HouseRoom.LIVING_ROOM,
    sessionMood: CatMood = CatMood.HAPPY,
    affectionXp: Int = 0,
    discoveredSecrets: Set<String> = emptySet(),
    discoveredSecretRecords: Map<String, SecretDiscoveryRecord> = emptyMap(),
    visitedRooms: Set<String> = emptySet(),
    secretTrackerState: SecretTrackerState = SecretTrackerState(),
    collectedStickers: Set<String> = emptySet(),
    toyUsageCounts: Map<String, Int> = emptyMap(),
    pawCoins: Int,
    unlockedIds: Set<String> = emptySet(),
    isSoundEnabled: Boolean,
    onToggleSound: () -> Unit,
    onEarnCoins: (Int) -> Unit,
    onAddAffection: (Int) -> Unit = {},
    onRecordDiscovery: (SecretDefinition) -> Boolean = { false },
    onUpdateSecretTrackerState: (SecretTrackerState) -> Unit = {},
    onCollectSticker: (CollectibleSticker) -> Boolean = { false },
    onRecordToyPlay: (PetAction) -> Unit = {},
    onUpdateNickname: (String) -> Unit = {},
    onSelectAccessory: (CatAccessory) -> Unit = {},
    onUnlockItem: (String, Int) -> Boolean = { _, _ -> false },
    onSelectCatProfile: (CatProfile) -> Unit = {},
    onSelectPropColor: (Color) -> Unit = {},
    onSelectBedColor: (Color) -> Unit = {},
    onSelectRoom: (HouseRoom) -> Unit = {},
    appLanguage: AppLanguage = AppLanguage.DEFAULT,
    onSelectLanguage: (AppLanguage) -> Unit = {},
    onNavigateHome: () -> Unit,
    onNavigatePetMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val latestStrings by rememberUpdatedState(strings)
    val activeSeason = LocalSeasonalTheme.current
    val seasonalPalette = LocalSeasonalPalette.current
    val haptic = LocalHapticFeedback.current
    val displayName = catNickname.ifBlank { catName }
    var currentChannel by rememberSaveable { mutableStateOf(CatTvChannel.BIRD_GARDEN) }
    var channelSeed by rememberSaveable { mutableIntStateOf(Random.nextInt()) }
    var currentAntic by remember { mutableStateOf<CatTvAntic?>(null) }
    var anticTriggerId by remember { mutableIntStateOf(0) }
    var recentAntics by remember { mutableStateOf<List<CatTvAntic>>(emptyList()) }
    var isLampOn by rememberSaveable { mutableStateOf(true) }
    var isTvPowerOn by rememberSaveable { mutableStateOf(true) }
    var isTvKnockedDown by remember { mutableStateOf(false) }
    var popcornLevel by rememberSaveable { mutableIntStateOf(5) }
    val anticProgress = remember { Animatable(0f) }

    // Existing Studio & Journal dialogs + full Care actions inside Cat TV Mode
    var showStudioDialog by rememberSaveable { mutableStateOf(false) }
    var showJournalDialog by rememberSaveable { mutableStateOf(false) }
    var journalInitialTab by rememberSaveable { mutableIntStateOf(0) }
    var activeCareAction by remember { mutableStateOf<PetAction?>(null) }
    var careTriggerId by remember { mutableIntStateOf(0) }
    val careProgress = remember { Animatable(0f) }
    var busyNotice by remember { mutableStateOf<String?>(null) }
    var tvDiscoveryQueue by remember { mutableStateOf<List<SecretDefinition>>(emptyList()) }
    var localTrackerState by remember { mutableStateOf(secretTrackerState) }
    var localDiscoveredIds by remember { mutableStateOf(discoveredSecrets) }
    LaunchedEffect(secretTrackerState) {
        localTrackerState = secretTrackerState
    }
    LaunchedEffect(discoveredSecrets) {
        localDiscoveredIds = localDiscoveredIds + discoveredSecrets
    }

    // Strict single-action lock ensuring the cat only performs ONE activity at a time in Cat TV Mode!
    val tvActionLock = remember { CatActionLock() }
    var activeCareToken by remember { mutableStateOf<Long?>(null) }
    var activeAnticToken by remember { mutableStateOf<Long?>(null) }

    val isBusyLocked = activeCareAction != null || currentAntic != null
    val isNavLocked = activeCareAction?.isLockedActivity == true
    val favoriteToy = remember(toyUsageCounts) { CutieKatProgression.favoriteToyFromCounts(toyUsageCounts) }

    // Smooth pose cross-fading between Cat TV antics, Care actions & idle watching
    val tvBlendHolder = remember { TvPoseBlendHolder() }
    val tvBlendAnim = remember { Animatable(1f) }
    val tvBlendKey = Triple(currentAntic, anticTriggerId, Pair(activeCareAction, careTriggerId))
    var activeTvBlendKey by remember { mutableStateOf<Any>(tvBlendKey) }
    LaunchedEffect(tvBlendKey) {
        if (activeTvBlendKey != tvBlendKey) {
            tvBlendAnim.snapTo(0f)
            activeTvBlendKey = tvBlendKey
            tvBlendAnim.animateTo(1f, animationSpec = tween(durationMillis = 190, easing = LinearEasing))
        }
    }

    val latestOnEarnCoins by rememberUpdatedState(onEarnCoins)
    val latestOnAddAffection by rememberUpdatedState(onAddAffection)
    val latestOnRecordDiscovery by rememberUpdatedState(onRecordDiscovery)
    val latestOnUpdateSecretTrackerState by rememberUpdatedState(onUpdateSecretTrackerState)
    val latestOnCollectSticker by rememberUpdatedState(onCollectSticker)
    val latestOnRecordToyPlay by rememberUpdatedState(onRecordToyPlay)
    val latestActiveCareAction by rememberUpdatedState(activeCareAction)
    val latestCurrentAntic by rememberUpdatedState(currentAntic)
    val latestSelectedRoom by rememberUpdatedState(selectedRoom)
    val latestEquippedAccessory by rememberUpdatedState(equippedAccessory)
    val latestAffectionXp by rememberUpdatedState(affectionXp)
    val latestVisitedRooms by rememberUpdatedState(visitedRooms)
    val latestCollectedStickersCount by rememberUpdatedState(collectedStickers.size)
    val latestFavoriteToy by rememberUpdatedState(favoriteToy)
    val latestIsLampOn by rememberUpdatedState(isLampOn)

    fun showBusyFeedback(active: PetAction? = null) {
        if (active != null || latestActiveCareAction != null) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    fun dispatchCareSecretEvent(event: SecretEvent) {
        val roomNow = latestSelectedRoom
        val ctx = SecretContext(
            room = roomNow,
            weather = WorldWeather.SUNNY_BREEZE,
            isLampOn = latestIsLampOn,
            isWindowNight = false,
            equippedAccessory = latestEquippedAccessory,
            isDailyFavoriteRoom = roomNow == dailyFavoriteRoom,
            petStreak = 0,
            livingRoomTailPetCount = 0,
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
            val isNew = latestOnRecordDiscovery(secret)
            if (isNew) {
                secret.bonusSticker?.let { latestOnCollectSticker(it) }
                localDiscoveredIds = localDiscoveredIds + secret.id
                CatSoundEngine.playSecretDiscoveryFanfare(secret.rarity)
                if (tvDiscoveryQueue.none { it.id == secret.id }) {
                    tvDiscoveryQueue = tvDiscoveryQueue + secret
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        dispatchCareSecretEvent(SecretEvent.CatTvVisited)
    }

    // Every time the user & cat watch a channel, generate a randomized scene with the same perspective & theme!
    val randomizedScene = remember(currentChannel, channelSeed) {
        createRandomizedChannelScene(channelSeed)
    }

    val infiniteTransition = rememberInfiniteTransition(label = "tvLoop")
    val tvPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "tvPhase"
    )

    // Cycles whether the cat turns its head to look directly at the TV screen when idle
    val lookClock by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "lookClock"
    )

    fun switchChannel(next: CatTvChannel? = null) {
        CatSoundEngine.playSoftPop()
        val channels = CatTvChannel.entries
        currentChannel = next ?: channels[(currentChannel.ordinal + 1) % channels.size]
        channelSeed = Random.nextInt() // Randomizes the video layout every time a channel is watched!
        isTvKnockedDown = false
    }

    fun pickFreshTvAntic(): CatTvAntic {
        val candidates = CatTvAntic.entries.filter { it !in recentAntics.takeLast(2) }
            .ifEmpty { CatTvAntic.entries }
        return candidates.random()
    }

    fun triggerAntic(antic: CatTvAntic, isAutonomous: Boolean = false) {
        // Strict Single Active Action Rule: never overlap, restart, or interrupt any active care/TV action!
        if (tvActionLock.isBusy || latestActiveCareAction != null || latestCurrentAntic != null) {
            if (!isAutonomous) showBusyFeedback()
            return
        }
        val token = tvActionLock.tryStart(
            actionId = "TV_${antic.name}",
            busyLabel = antic.title,
            isAutonomous = isAutonomous
        ) ?: return
        activeAnticToken = token

        if (antic != CatTvAntic.KNOCK_TV_DOWN && isTvKnockedDown) {
            isTvKnockedDown = false
        }
        recentAntics = (recentAntics + antic).takeLast(4)
        currentAntic = antic
        anticTriggerId++
        when (antic) {
            CatTvAntic.SLAP_SCREEN -> CatSoundEngine.playForAction(PetAction.SCRATCH_WALL)
            CatTvAntic.MEOWY_CHATTER -> CatSoundEngine.playForAction(PetAction.MEOW)
            CatTvAntic.COUCH_POPCORN -> {
                if (popcornLevel > 1) popcornLevel-- else popcornLevel = 5
                CatSoundEngine.playForAction(PetAction.FEED_FISH)
            }
            CatTvAntic.PEEK_BEHIND_TV -> CatSoundEngine.playNaturalCatVocal(CatVocalMood.CURIOUS, force = true)
            CatTvAntic.TOP_OF_TV -> CatSoundEngine.playForAction(PetAction.CLIMB_WALL)
            CatTvAntic.STEP_ON_REMOTE -> {
                switchChannel()
                CatSoundEngine.playForAction(PetAction.JUMPING_AROUND)
            }
            CatTvAntic.KNOCK_TV_DOWN -> {
                CatSoundEngine.playTvCrash()
            }
            CatTvAntic.ZOOMIES -> CatSoundEngine.playForAction(PetAction.JUMPING_AROUND)
            CatTvAntic.ULTRA_ZOOMIES -> CatSoundEngine.playForAction(PetAction.ULTRA_ZOOMIES)
        }
        latestOnEarnCoins(5)
    }

    fun triggerCareAction(careAction: PetAction) {
        if (!careAction.isCareAction) return
        if (tvActionLock.isBusy || latestActiveCareAction != null || latestCurrentAntic != null) {
            showBusyFeedback()
            return
        }
        val token = tvActionLock.tryStart(
            actionId = careAction.name,
            busyLabel = careAction.busyLabel,
            isAutonomous = false
        ) ?: return
        activeCareToken = token

        isTvKnockedDown = false
        busyNotice = null

        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        val favBonus = if (latestSelectedRoom == dailyFavoriteRoom) 4 else 0
        latestOnAddAffection(8 + favBonus)
        latestOnRecordToyPlay(careAction)
        if (careAction.isLockedActivity) {
            latestOnEarnCoins(5)
        }
        dispatchCareSecretEvent(SecretEvent.ActionTriggered(careAction))

        activeCareAction = careAction
        careTriggerId++
        CatSoundEngine.playForAction(careAction)
    }

    fun handleDirectCatTap() {
        if (tvActionLock.isBusy || latestActiveCareAction != null || latestCurrentAntic != null) {
            showBusyFeedback()
            return
        }
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        triggerAntic(pickFreshTvAntic(), isAutonomous = false)
    }

    LaunchedEffect(busyNotice) {
        if (busyNotice != null) {
            delay(1800L)
            busyNotice = null
        }
    }

    LaunchedEffect(careTriggerId) {
        val care = activeCareAction ?: return@LaunchedEffect
        val token = activeCareToken
        careProgress.snapTo(0f)
        careProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = care.durationMs, easing = LinearEasing)
        )
        // Complete all progression & secret updates BEFORE releasing the single-action lock!
        dispatchCareSecretEvent(SecretEvent.ActionCompleted(care))
        busyNotice = null
        if (token != null) tvActionLock.complete(token) else tvActionLock.reset()
        activeCareToken = null
        if (activeCareAction == care) {
            activeCareAction = null
        }
    }

    LaunchedEffect(anticTriggerId) {
        val antic = currentAntic ?: return@LaunchedEffect
        val token = activeAnticToken
        anticProgress.snapTo(0f)
        anticProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = antic.durationMs, easing = LinearEasing)
        )
        if (antic == CatTvAntic.KNOCK_TV_DOWN) {
            isTvKnockedDown = false
        }
        busyNotice = null
        if (token != null) tvActionLock.complete(token) else tvActionLock.reset()
        activeAnticToken = null
        if (currentAntic == antic) {
            currentAntic = null
        }
    }

    // Autonomous funny TV antics every few seconds when idle so the cat naturally reacts to the TV without overlapping or repeating!
    LaunchedEffect(currentAntic, activeCareAction, isTvPowerOn, showStudioDialog, showJournalDialog) {
        if (!tvActionLock.isBusy && currentAntic == null && activeCareAction == null && isTvPowerOn && !showStudioDialog && !showJournalDialog) {
            delay(Random.nextLong(5200L, 6800L))
            if (!tvActionLock.isBusy && latestCurrentAntic == null && latestActiveCareAction == null && isTvPowerOn && !showStudioDialog && !showJournalDialog) {
                triggerAntic(pickFreshTvAntic(), isAutonomous = true)
            }
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(seasonalPalette.background)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        val isLandscapeSplit = maxWidth > maxHeight && maxWidth >= 600.dp

        val topNavRow: @Composable () -> Unit = {
        // 1. TOP NAVIGATION & STATUS BAR (Material Symbols Rounded icons, zero emojis!)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ModernTopPillButton(
                    text = stripUiEmojis(strings["tv.nav.home"]),
                    onClick = {
                        CatSoundEngine.playMenuNavigate()
                        onNavigateHome()
                    },
                    containerColor = GhibliWashi,
                    borderColor = ShellBorder,
                    leadingIcon = AppIcons.Home
                )

                ModernTopPillButton(
                    text = stripUiEmojis(strings["tv.nav.pet_mode"]),
                    onClick = {
                        CatSoundEngine.playMenuNavigate()
                        onNavigatePetMode()
                    },
                    containerColor = GhibliWashi,
                    borderColor = ShellBorder,
                    leadingIcon = AppIcons.Pets
                )

                ModernTopPillButton(
                    text = stripUiEmojis(strings["pet.nav.journal"]),
                    enabled = !isNavLocked,
                    onClick = {
                        if (isNavLocked) {
                            showBusyFeedback()
                        } else {
                            CatSoundEngine.playJournalOpen()
                            journalInitialTab = 0
                            showJournalDialog = true
                        }
                    },
                    containerColor = GhibliWashi,
                    borderColor = ShellBorder,
                    leadingIcon = AppIcons.Journal
                )

                // Existing Studio accessible directly from Cat TV Mode!
                ModernTopPillButton(
                    text = stripUiEmojis(strings["tv.nav.studio"]),
                    enabled = !isNavLocked,
                    onClick = {
                        if (isNavLocked) {
                            showBusyFeedback()
                        } else {
                            CatSoundEngine.playMenuNavigate()
                            showStudioDialog = true
                        }
                    },
                    containerColor = GhibliWashi,
                    borderColor = ShellBorder,
                    leadingIcon = AppIcons.Studio
                )

                ModernTopPillButton(
                    text = stripUiEmojis(if (isSoundEnabled) strings["tv.nav.sound"] else strings["tv.nav.muted"]),
                    onClick = onToggleSound,
                    containerColor = if (isSoundEnabled) GhibliWashi else CatSurface,
                    borderColor = ShellBorder,
                    leadingIcon = if (isSoundEnabled) AppIcons.VolumeUp else AppIcons.VolumeOff
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = GhibliWashi,
                modifier = Modifier.border(1.dp, ShellBorder, RoundedCornerShape(16.dp))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = AppIcons.Coins,
                        contentDescription = null,
                        tint = GhibliGold,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = strings.formatNumber(pawCoins),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        color = CatBrownText
                    )
                }
            }
        }
        }

        val channelBar: @Composable () -> Unit = {
        // 2. LOGICAL CHANNEL SELECTOR BAR (Material Symbols Rounded + instant scene randomization)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CatTvChannel.entries.forEach { channel ->
                val selected = currentChannel == channel && isTvPowerOn
                ModernFilterChip(
                    text = stripUiEmojis(strings.tvChannelTitle(channel)),
                    selected = selected,
                    leadingIcon = AppIcons.iconForTvChannel(channel),
                    onClick = {
                        isTvPowerOn = true
                        switchChannel(channel)
                    }
                )
            }

            // Button to re-randomize the current channel's scene anytime
            ModernSecondaryButton(
                text = stripUiEmojis(strings["tv.new_episode"]),
                onClick = {
                    CatSoundEngine.playSoftPop()
                    channelSeed = Random.nextInt()
                },
                containerColor = GhibliWashi,
                borderColor = ShellBorder,
                height = 34.dp,
                fontSize = 12.sp,
                shape = RoundedCornerShape(14.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            )
        }
        }

        val tvStage: @Composable (Modifier) -> Unit = { stageModifier ->
        // 3. INTERACTIVE LIVING ROOM TV STAGE (Direct cat taps control the cat; tapping elsewhere only toggles TV/lamp hardware!)
        BoxWithConstraints(
            modifier = stageModifier
                .clip(RoundedCornerShape(28.dp))
                .border(1.5.dp, ShellBorder, RoundedCornerShape(28.dp))
                .pointerInput(Unit) {
                    detectTapGestures { tap ->
                        val nx = tap.x / size.width.coerceAtLeast(1).toFloat()
                        val ny = tap.y / size.height.coerceAtLeast(1).toFloat()
                        when {
                            // 1. Tap Floor Lamp on Left -> Toggle Lamp ON/OFF (never blocked by cat antics)
                            nx in 0.04f..0.20f && ny in 0.20f..0.70f -> {
                                isLampOn = !isLampOn
                                CatSoundEngine.playSwitchClick()
                            }
                            // 2. Tap TV Power Button -> Toggle TV Power
                            nx in 0.68f..0.79f && ny in 0.48f..0.56f -> {
                                isTvPowerOn = !isTvPowerOn
                                CatSoundEngine.playSwitchClick()
                            }
                            // 3. Tap TV Screen ONLY when TV is powered off -> Power TV back on
                            nx in 0.23f..0.77f && ny in 0.16f..0.52f && !isTvPowerOn -> {
                                isTvPowerOn = true
                                CatSoundEngine.playSwitchClick()
                            }
                            // Tapping anywhere else on the stage must NOT move, redirect, or trigger cat interactions!
                            else -> Unit
                        }
                    }
                }
        ) {
            val stageW = maxWidth.value
            val stageH = maxHeight.value
            val p = anticProgress.value
            val careP = careProgress.value
            val careNow = activeCareAction
            val baseFloorY = (stageH * 0.36f - 64f).coerceAtLeast(24f)

            // Camera scrolls 100% to the LEFT when taking a Shower in the Bathroom (identical to Pet Mode!)
            val cameraPanFraction = if (careNow == PetAction.SHOWER_BREAK) {
                when {
                    careP < 0.14f -> (careP / 0.14f).coerceIn(0f, 1f)
                    careP < 0.86f -> 1f
                    else -> ((1f - careP) / 0.14f).coerceIn(0f, 1f)
                }
            } else {
                0f
            }

            // Calculate TV tilt/fall angle when the cat knocks the TV down!
            val tvKnockFallProgress = if (careNow == null && currentAntic == CatTvAntic.KNOCK_TV_DOWN) {
                when {
                    p < 0.28f -> sin((p / 0.28f) * PI.toFloat() * 4f) * 0.12f // Shove wobble
                    p < 0.44f -> ((p - 0.28f) / 0.16f).coerceIn(0f, 1f)       // Tips & crashes down flat!
                    p < 0.76f -> 1f                                            // Lying flat, cracking & glitching!
                    p < 0.96f -> {
                        // The TV comes up by itself! Smooth self-righting with spring bounce
                        val riseT = (p - 0.76f) / 0.20f
                        val back = 1f - riseT
                        (back - sin(riseT * PI.toFloat()) * 0.14f).coerceIn(0f, 1f)
                    }
                    else -> 0f                                                 // Fully upright & recovered by itself!
                }
            } else {
                0f
            }

            // Compute EXACT Aligned Cat Position & Articulation Pose relative to stageW & stageH!
            val rawCatPose: CatArticulationPose = when (currentAntic) {
                CatTvAntic.SLAP_SCREEN -> {
                    // Aligned directly on the media stand in front of the TV screen (y = 0.36h..0.52h), batting at the screen!
                    val targetX = sin(tvPhase * PI.toFloat() * 2f) * (stageW * 0.14f)
                    val pawCycle = sin(p * PI.toFloat() * 14f)
                    CatArticulationPose(
                        offsetXDp = targetX,
                        offsetYDp = -stageH * 0.11f - abs(sin(p * PI.toFloat() * 6f)) * 12f,
                        bodyStretch = 0.22f,
                        spineArch = 0.25f,
                        headTiltDeg = pawCycle * 10f,
                        frontLeftPawLift = ((pawCycle + 1f) * 0.5f).coerceIn(0.25f, 1f),
                        frontRightPawLift = ((1f - pawCycle) * 0.5f).coerceIn(0.25f, 1f),
                        frontLeftLegDeg = -40f * pawCycle,
                        frontRightLegDeg = 40f * pawCycle,
                        tailPhase = p * PI.toFloat() * 14f,
                        tailExcitement = 1.6f,
                        eyeState = CatEyeState.WIDE_PLAYFUL,
                        showClaws = true,
                        lookingAtScreen = p in 0.20f..0.80f
                    )
                }

                CatTvAntic.MEOWY_CHATTER -> {
                    // Crouched on the rug chattering "meowy chatter" with rapid jaw & ear twitches, alternating looking at TV and you!
                    val chatter = abs(sin(p * PI.toFloat() * 22f))
                    CatArticulationPose(
                        offsetXDp = sin(p * PI.toFloat() * 24f) * 3f,
                        offsetYDp = baseFloorY + 6f,
                        spineArch = -0.32f,
                        bodyStretch = 0.14f,
                        headDipY = 6f,
                        earTwitchDeg = sin(p * PI.toFloat() * 20f) * 10f,
                        mouthOpen = chatter * 0.90f,
                        tailPhase = p * PI.toFloat() * 16f,
                        tailExcitement = 1.8f,
                        eyeState = CatEyeState.WIDE_PLAYFUL,
                        lookingAtScreen = (p % 0.5f) > 0.28f
                    )
                }

                CatTvAntic.COUCH_POPCORN -> {
                    // Aligned directly beside the Popcorn Bowl at x = 0.24 * w (-0.26 * stageW from center), dipping head into the popcorn!
                    val munch = abs(sin(p * PI.toFloat() * 12f))
                    CatArticulationPose(
                        offsetXDp = -stageW * 0.22f,
                        offsetYDp = baseFloorY + 4f,
                        headDipY = 22f + 8f * munch,
                        headReachX = -14f,
                        frontLeftPawLift = 0.50f * munch,
                        mouthOpen = munch * 0.85f,
                        tailPhase = p * PI.toFloat() * 8f,
                        eyeState = CatEyeState.HAPPY_CLOSED
                    )
                }

                CatTvAntic.PEEK_BEHIND_TV -> {
                    // Aligned directly behind the right edge of the TV (tvRight = +0.27 * stageW), leaning its head & paw out from BEHIND the TV!
                    val peekExtend = sin(p * PI.toFloat()).coerceIn(0f, 1f)
                    CatArticulationPose(
                        offsetXDp = stageW * (0.20f + 0.09f * peekExtend),
                        offsetYDp = -stageH * 0.14f,
                        bodyRotationDeg = 26f * peekExtend,
                        headReachX = 18f * peekExtend,
                        headTiltDeg = 18f * peekExtend,
                        earTwitchDeg = sin(p * PI.toFloat() * 10f) * 9f,
                        frontRightPawLift = 0.65f * peekExtend,
                        frontRightLegDeg = 35f * peekExtend,
                        tailPhase = p * PI.toFloat() * 10f,
                        eyeState = CatEyeState.WIDE_PLAYFUL
                    )
                }

                CatTvAntic.TOP_OF_TV -> {
                    // Aligned directly on top of the flat-screen TV bezel (tvTop = 0.16h -> -0.34 * stageH), dangling paw down at the screen!
                    val climbArc = when {
                        p < 0.20f -> p / 0.20f
                        p < 0.82f -> 1f
                        else -> (1f - p) / 0.18f
                    }
                    val swatDown = abs(sin(p * PI.toFloat() * 10f))
                    CatArticulationPose(
                        offsetXDp = sin(p * PI.toFloat() * 2f) * (stageW * 0.08f) * climbArc,
                        offsetYDp = baseFloorY - (baseFloorY + stageH * 0.29f) * climbArc,
                        headDipY = 20f * climbArc,
                        headTiltDeg = sin(p * PI.toFloat() * 6f) * 12f,
                        frontRightPawLift = 0.80f * swatDown,
                        frontRightLegDeg = 32f * swatDown,
                        tailPhase = p * PI.toFloat() * 10f,
                        tailExcitement = 1.4f,
                        eyeState = CatEyeState.WIDE_PLAYFUL
                    )
                }

                CatTvAntic.STEP_ON_REMOTE -> {
                    // Aligned directly ON TOP of the TV Remote Control at x = 0.76 * w (+0.26 * stageW from center), stomping the remote buttons!
                    val stomp = abs(sin(p * PI.toFloat() * 8f))
                    CatArticulationPose(
                        offsetXDp = stageW * 0.26f,
                        offsetYDp = baseFloorY + 6f - stomp * 18f,
                        spineArch = 0.40f * stomp,
                        headDipY = 14f,
                        frontLeftPawLift = stomp * 0.75f,
                        frontRightPawLift = (1f - stomp) * 0.75f,
                        earTwitchDeg = 12f * stomp,
                        tailPhase = p * PI.toFloat() * 14f,
                        tailExcitement = 1.7f,
                        eyeState = CatEyeState.WIDE_PLAYFUL
                    )
                }

                CatTvAntic.KNOCK_TV_DOWN -> {
                    // Phase 1 (p < 0.28): Cat leaps onto stand and shoves TV hard with both paws
                    // Phase 2 (p in 0.28..0.76): Cat jumps back to rug startled, watching TV crack and glitch
                    // Phase 3 (p in 0.76..0.96): Cat watches TV come up by itself in amazement!
                    // Phase 4 (p >= 0.96): Cat does a happy little hop on rug as TV recovers upright!
                    when {
                        p < 0.28f -> {
                            val shove = sin((p / 0.28f) * PI.toFloat())
                            CatArticulationPose(
                                offsetXDp = -stageW * 0.06f,
                                offsetYDp = -stageH * 0.12f * shove,
                                bodyRotationDeg = 16f * shove,
                                bodyStretch = 0.26f * shove,
                                frontLeftPawLift = 0.90f,
                                frontRightPawLift = 0.90f,
                                frontLeftLegDeg = 45f,
                                frontRightLegDeg = 45f,
                                tailPhase = p * 20f,
                                tailExcitement = 2.0f,
                                eyeState = CatEyeState.WIDE_PLAYFUL,
                                showClaws = true
                            )
                        }
                        p < 0.76f -> {
                            val startledHop = if (p < 0.46f) sin(((p - 0.28f) / 0.18f) * PI.toFloat()) * 36f else 0f
                            CatArticulationPose(
                                offsetXDp = -stageW * 0.18f,
                                offsetYDp = baseFloorY - startledHop,
                                spineArch = 0.55f,
                                headTiltDeg = 16f,
                                earTwitchDeg = 14f,
                                tailPhase = p * 22f,
                                tailExcitement = 2.0f,
                                eyeState = CatEyeState.WIDE_PLAYFUL,
                                lookingAtScreen = true
                            )
                        }
                        p < 0.96f -> {
                            // Watching TV stand back up by itself!
                            CatArticulationPose(
                                offsetXDp = -stageW * 0.16f,
                                offsetYDp = baseFloorY,
                                spineArch = 0.25f,
                                headTiltDeg = sin(p * PI.toFloat() * 8f) * 12f,
                                headDipY = -8f,
                                tailPhase = p * 16f,
                                tailExcitement = 1.5f,
                                eyeState = CatEyeState.WIDE_PLAYFUL,
                                lookingAtScreen = true
                            )
                        }
                        else -> {
                            // Happy hop as TV recovers upright
                            val hop = sin(((p - 0.96f) / 0.04f) * PI.toFloat()) * 12f
                            CatArticulationPose(
                                offsetXDp = -stageW * 0.16f,
                                offsetYDp = baseFloorY - hop,
                                spineArch = 0.3f,
                                headTiltDeg = 0f,
                                frontLeftPawLift = 0.4f,
                                frontRightPawLift = 0.4f,
                                tailPhase = p * 12f,
                                tailExcitement = 1.3f,
                                eyeState = CatEyeState.HAPPY_CLOSED
                            )
                        }
                    }
                }

                CatTvAntic.ZOOMIES -> {
                    // Fast playful zoomie leaps across the TV lounge
                    val jumpArc = abs(sin(p * PI.toFloat() * 3f))
                    val jumpDir = cos(p * PI.toFloat() * 3f)
                    CatArticulationPose(
                        offsetXDp = sin(p * PI.toFloat() * 2f) * (stageW * 0.28f),
                        offsetYDp = baseFloorY - jumpArc * (stageH * 0.28f),
                        bodyRotationDeg = jumpDir * 18f,
                        spineArch = if (jumpArc > 0.4f) -0.35f else 0.4f,
                        bodyStretch = 0.28f * jumpArc,
                        frontLeftLegDeg = -45f * jumpArc,
                        frontRightLegDeg = -30f * jumpArc,
                        backLeftLegDeg = 45f * jumpArc,
                        backRightLegDeg = 35f * jumpArc,
                        tailPhase = p * 18f,
                        tailExcitement = 1.8f,
                        eyeState = CatEyeState.WIDE_PLAYFUL
                    )
                }

                CatTvAntic.ULTRA_ZOOMIES -> {
                    // ULTRA ZOOMIES: Cat goes so completely crazy ricocheting off walls & ceiling that it can't even see where it's going!
                    val zoomX = sin(p * PI.toFloat() * 9f) * (stageW * 0.38f)
                    val zoomY = baseFloorY - abs(sin(p * PI.toFloat() * 7f)) * (stageH * 0.62f)
                    val spinDeg = p * 1440f + sin(p * PI.toFloat() * 16f) * 35f
                    val flail = sin(p * PI.toFloat() * 28f)
                    CatArticulationPose(
                        offsetXDp = zoomX,
                        offsetYDp = zoomY,
                        bodyRotationDeg = spinDeg,
                        spineArch = flail * 0.55f,
                        bodyStretch = 0.34f,
                        headTiltDeg = -flail * 28f,
                        earTwitchDeg = flail * 24f,
                        frontLeftPawLift = 0.95f,
                        frontRightPawLift = 0.95f,
                        frontLeftLegDeg = -55f + flail * 45f,
                        frontRightLegDeg = 55f - flail * 45f,
                        backLeftLegDeg = 60f * flail,
                        backRightLegDeg = -60f * flail,
                        tailPhase = p * 42f,
                        tailExcitement = 2.4f,
                        eyeState = CatEyeState.BLIND_CRAZY_ZOOMIES,
                        mouthOpen = 1f,
                        showClaws = true
                    )
                }

                null -> {
                    // Idle TV watcher pose on the rug: alternates between turning its head to look at the TV and looking back at you!
                    val track = sin(tvPhase * PI.toFloat() * 2f)
                    val isWatchingTv = lookClock in 0.25f..0.78f && isTvPowerOn
                    CatArticulationPose(
                        offsetXDp = track * 10f,
                        offsetYDp = baseFloorY + 4f,
                        headTiltDeg = track * 9f,
                        headReachX = track * 6f,
                        earTwitchDeg = cos(tvPhase * PI.toFloat() * 4f) * 4f,
                        tailPhase = tvPhase * PI.toFloat() * 4f,
                        tailPose = if (isWatchingTv) CatTailPose.SWISHING else CatTailPose.CURIOUS_QUESTION,
                        eyeState = CatEyeState.WIDE_PLAYFUL,
                        lookingAtScreen = isWatchingTv
                    )
                }
            }
            val safeMaxX = (stageW * 0.5f - 58f).coerceAtLeast(24f)
            val safeMinY = -(stageH * 0.5f - 58f)
            val safeMaxY = (stageH * 0.5f - 66f).coerceAtLeast(baseFloorY + 18f)
            val boundedTvPose = if (careNow != null) {
                computeRealisticCatPose(
                    action = careNow,
                    progress = careP,
                    idleTimeSec = lookClock * 7f,
                    stageWidthDp = stageW,
                    stageHeightDp = stageH,
                    selectedRoom = selectedRoom
                )
            } else {
                rawCatPose.copy(
                    offsetXDp = rawCatPose.offsetXDp.coerceIn(-safeMaxX, safeMaxX),
                    offsetYDp = rawCatPose.offsetYDp.coerceIn(safeMinY, safeMaxY),
                    tailPose = when (currentAntic) {
                        CatTvAntic.SLAP_SCREEN, CatTvAntic.MEOWY_CHATTER -> CatTailPose.SWISHING
                        CatTvAntic.PEEK_BEHIND_TV, CatTvAntic.TOP_OF_TV -> CatTailPose.CURIOUS_QUESTION
                        CatTvAntic.ZOOMIES, CatTvAntic.ULTRA_ZOOMIES -> CatTailPose.EXCITED_PUFF
                        CatTvAntic.COUCH_POPCORN -> CatTailPose.STRAIGHT_UP
                        CatTvAntic.KNOCK_TV_DOWN -> CatTailPose.PLAYFUL_WHIP
                        CatTvAntic.STEP_ON_REMOTE -> CatTailPose.CURLED
                        null -> rawCatPose.tailPose
                    }
                )
            }
            if (tvBlendHolder.lastKey != null && tvBlendHolder.lastKey != tvBlendKey) {
                tvBlendHolder.fromPose = tvBlendHolder.lastPose
                tvBlendHolder.lastKey = tvBlendKey
            } else if (tvBlendHolder.lastKey == null) {
                tvBlendHolder.lastKey = tvBlendKey
            }
            val effectiveTvBlend = if (activeTvBlendKey != tvBlendKey) 0f else tvBlendAnim.value
            val catPose = tvBlendHolder.fromPose?.let { from ->
                if (effectiveTvBlend < 0.999f) lerpCatPose(from, boundedTvPose, effectiveTvBlend) else boundedTvPose
            } ?: boundedTvPose
            tvBlendHolder.lastPose = catPose

            // LAYER 1: TV Lounge Wall, Floor, Rug & Lamp + Bathroom Camera Pan + Care Background Props
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val floorTop = h * 0.70f
                val cameraScrollRightPx = w * cameraPanFraction

                if (cameraPanFraction < 1f) {
                    withTransform({
                        translate(left = cameraScrollRightPx, top = 0f)
                    }) {
                        drawTvLoungeRoomBase(
                            w = w,
                            h = h,
                            floorTop = floorTop,
                            isLampOn = isLampOn,
                            propColor = propColor
                        )
                        drawSeasonalRoomDecorations(
                            season = activeSeason,
                            room = null,
                            w = w,
                            h = h,
                            floorTop = floorTop,
                            idleTimeSec = lookClock * 7f,
                            isWindowNight = !isLampOn
                        )
                        // Dim room behind the cat when lamp is turned off so cat coat/face colors stay consistent
                        if (!isLampOn) {
                            drawRect(
                                color = Color(0xFF101426).copy(alpha = 0.24f),
                                topLeft = Offset.Zero,
                                size = Size(w, h)
                            )
                        }
                    }
                }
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
                if (careNow != null) {
                    drawActivePropBackgroundLayer(
                        action = careNow,
                        progress = careP,
                        w = w,
                        h = h,
                        floorTop = floorTop,
                        propColor = propColor,
                        cameraPanFraction = cameraPanFraction,
                        boxTrainXFraction = 0f,
                        waterCupPropIndex = 1
                    )
                }
            }

            // LAYER 2A: If the cat is PEEKING BEHIND THE TV (and not in a Care action), draw the cat BEFORE the TV & Stand!
            if (careNow == null && currentAntic == CatTvAntic.PEEK_BEHIND_TV) {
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
                        .clickable {
                            handleDirectCatTap()
                        }
                )
            }

            // LAYER 3: Media Console Stand & Widescreen Flat-Panel TV (pans smoothly right during Shower Bathroom pan)
            if (cameraPanFraction < 1f) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val floorTop = h * 0.70f
                    withTransform({
                        translate(left = w * cameraPanFraction, top = 0f)
                    }) {
                        drawTvAndStand(
                            w = w,
                            h = h,
                            floorTop = floorTop,
                            isTvPowerOn = isTvPowerOn,
                            tvKnockFallProgress = tvKnockFallProgress,
                            currentAntic = if (careNow == null) currentAntic else null,
                            anticProgress = p,
                            channel = currentChannel,
                            scene = randomizedScene,
                            tvPhase = tvPhase
                        )
                    }
                }
            }

            // LAYER 2B: For all other actions (including Care actions!), draw the Cat in front of the TV & Stand!
            if (careNow != null || currentAntic != CatTvAntic.PEEK_BEHIND_TV) {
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
                        .clickable {
                            handleDirectCatTap()
                        }
                )
            }

            // LAYER 4: Foreground Props (TV lounge props + Care action foreground props: Milk Bowl, Fish, Litter Box, Bathtub, Zzz!)
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val floorTop = h * 0.70f
                if (cameraPanFraction < 1f) {
                    withTransform({
                        translate(left = w * cameraPanFraction, top = 0f)
                    }) {
                        drawTvForegroundProps(
                            w = w,
                            h = h,
                            floorTop = floorTop,
                            popcornLevel = popcornLevel,
                            currentAntic = if (careNow == null) currentAntic else null,
                            anticProgress = p,
                            tvPhase = tvPhase,
                            isLampOn = isLampOn
                        )
                    }
                }
                if (careNow != null) {
                    drawActivePropForegroundLayer(
                        action = careNow,
                        progress = careP,
                        w = w,
                        h = h,
                        floorTop = floorTop,
                        propColor = propColor,
                        selectedRoom = selectedRoom,
                        cameraPanFraction = cameraPanFraction,
                        boxTrainXFraction = 0f,
                        boxTrainDirection = 1f,
                        waterCupPropIndex = 1
                    )
                    drawSpecialReactionAndAffectionEffects(
                        action = careNow,
                        progress = careP,
                        w = w,
                        h = h,
                        catOffsetXDp = catPose.offsetXDp,
                        catOffsetYDp = catPose.offsetYDp,
                        showDreamBubble = false,
                        heartBurstProgress = 1f,
                        heartBurstCount = 0,
                        idleTimeSec = lookClock * 7f
                    )
                }
            }

            // Display Care Action Status Pill ONLY for the 5 core Care actions (Cat Nap, Fish, Milk, Toilet, Shower)
            if (careNow != null) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = GhibliWashi.copy(alpha = 0.94f),
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 10.dp, start = 14.dp, end = 14.dp)
                        .border(1.dp, ShellBorder, RoundedCornerShape(18.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = AppIcons.iconForCareAction(careNow),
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
                                        "activity" to strings.actionBusyLabel(careNow)
                                    )
                                ),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = CatBrownText
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { careP.coerceIn(0f, 1f) },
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

        // 4. CORE CARE & PLAY DOCK IN CAT TV MODE (All disabled cleanly while any action/antic is in progress)
        val playLabelTv = remember(strings) {
            val localized = strings["pet.nav.play"]
            stripUiEmojis(localized).takeIf { it.isNotBlank() && !localized.startsWith("pet.") } ?: "Play"
        }
        val tvCareDock: @Composable (Boolean) -> Unit = { isVerticalGrid ->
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
                                            isSelected = activeCareAction == maybeAction,
                                            enabled = !isBusyLocked,
                                            onClick = { triggerCareAction(maybeAction) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    } else {
                                        ModernCareDockButton(
                                            icon = AppIcons.PlayAction,
                                            title = playLabelTv,
                                            isSelected = currentAntic != null,
                                            enabled = !isBusyLocked,
                                            onClick = { triggerAntic(pickFreshTvAntic(), isAutonomous = false) },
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
                            val isSelected = activeCareAction == careAction
                            val enabled = !isBusyLocked
                            ModernCareDockButton(
                                icon = AppIcons.iconForCareAction(careAction),
                                title = stripUiEmojis(strings.actionTitle(careAction)),
                                isSelected = isSelected,
                                enabled = enabled,
                                onClick = { triggerCareAction(careAction) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        ModernCareDockButton(
                            icon = AppIcons.PlayAction,
                            title = playLabelTv,
                            isSelected = currentAntic != null,
                            enabled = !isBusyLocked,
                            onClick = { triggerAntic(pickFreshTvAntic(), isAutonomous = false) },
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
                    topNavRow()
                    Spacer(modifier = Modifier.height(6.dp))
                    channelBar()
                    Spacer(modifier = Modifier.height(6.dp))
                    tvStage(
                        Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    )
                }
                Column(
                    modifier = Modifier
                        .width(216.dp)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stripUiEmojis(strings.format("tv.footer_hint", "name" to displayName)),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MutedSlateText,
                        maxLines = 3
                    )
                    tvCareDock(true)
                }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                topNavRow()
                Spacer(modifier = Modifier.height(8.dp))
                channelBar()
                Spacer(modifier = Modifier.height(8.dp))
                tvStage(
                    Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stripUiEmojis(strings.format("tv.footer_hint", "name" to displayName)),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MutedSlateText,
                    maxLines = 2
                )
                Spacer(modifier = Modifier.height(4.dp))
                tvCareDock(false)
            }
        }

        SecretDiscoveryBanner(
            secret = tvDiscoveryQueue.firstOrNull(),
            queuedRemainingCount = (tvDiscoveryQueue.size - 1).coerceAtLeast(0),
            onOpenJournal = {
                tvDiscoveryQueue = tvDiscoveryQueue.drop(1)
                journalInitialTab = 2
                showJournalDialog = true
            },
            onDismiss = { tvDiscoveryQueue = tvDiscoveryQueue.drop(1) },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 8.dp)
        )
    }

    // Reuses the EXACT existing Studio dialog (no duplicate Studio screens or menus!)
    if (showStudioDialog) {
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
            onUnlockItem = onUnlockItem,
            onSelectCatProfile = onSelectCatProfile,
            onSelectPropColor = onSelectPropColor,
            onSelectBedColor = onSelectBedColor,
            onSelectRoom = onSelectRoom,
            appLanguage = appLanguage,
            onSelectLanguage = onSelectLanguage,
            onDismiss = { showStudioDialog = false }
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
            sessionMood = sessionMood,
            affectionXp = affectionXp,
            pawCoins = pawCoins,
            unlockedIds = unlockedIds,
            discoveredSecrets = discoveredSecrets,
            discoveredSecretRecords = discoveredSecretRecords,
            collectedStickers = collectedStickers,
            toyUsageCounts = toyUsageCounts,
            initialTab = journalInitialTab,
            onUpdateNickname = onUpdateNickname,
            onUnlockItem = onUnlockItem,
            onSelectAccessory = onSelectAccessory,
            onTriggerSpecialReaction = { action ->
                if (action.isCareAction) {
                    triggerCareAction(action)
                } else {
                    triggerAntic(pickFreshTvAntic(), isAutonomous = false)
                }
            },
            onDismiss = { showJournalDialog = false }
        )
    }
}

private class TvPoseBlendHolder(
    var lastKey: Any? = null,
    var lastPose: CatArticulationPose = CatArticulationPose(),
    var fromPose: CatArticulationPose? = null
)

private fun DrawScope.drawTvLoungeRoomBase(
    w: Float,
    h: Float,
    floorTop: Float,
    isLampOn: Boolean,
    propColor: Color
) {
    // 1. Cozy Home Theater Wall & Wooden Acoustic Slat Panels behind the TV
    drawRect(
        color = Color(0xFFF5E6D3),
        topLeft = Offset.Zero,
        size = Size(w, floorTop)
    )
    val slatLeft = w * 0.18f
    val slatRight = w * 0.82f
    var sx = slatLeft
    while (sx <= slatRight) {
        drawLine(
            color = Color(0xFFD7B377).copy(alpha = 0.45f),
            start = Offset(sx, 0f),
            end = Offset(sx, floorTop),
            strokeWidth = 6f
        )
        sx += 18f
    }

    // 2. Interactive Standing Floor Lamp on Left (Tap to switch ON/OFF)
    val lampX = w * 0.11f
    val lampBaseY = floorTop - 4f
    val lampTopY = h * 0.22f
    if (isLampOn) {
        val cone = Path().apply {
            moveTo(lampX - 18f, lampTopY + 26f)
            lineTo(lampX + 18f, lampTopY + 26f)
            lineTo(lampX + 56f, floorTop)
            lineTo(lampX - 56f, floorTop)
            close()
        }
        drawPath(cone, color = Color(0xFFFFF59D).copy(alpha = 0.34f))
        drawCircle(Color(0xFFFFF59D).copy(alpha = 0.42f), radius = 32f, center = Offset(lampX, lampTopY + 18f))
    }
    drawLine(Color(0xFFB8860B), Offset(lampX, lampTopY + 20f), Offset(lampX, lampBaseY), strokeWidth = 6f)
    drawOval(Color(0xFFB8860B), Offset(lampX - 22f, lampBaseY - 6f), Size(44f, 12f))
    val shade = Path().apply {
        moveTo(lampX - 18f, lampTopY)
        lineTo(lampX + 18f, lampTopY)
        lineTo(lampX + 28f, lampTopY + 28f)
        lineTo(lampX - 28f, lampTopY + 28f)
        close()
    }
    drawPath(shade, color = if (isLampOn) Color(0xFFFFF8E1) else Color(0xFFB0BEC5))
    drawPath(shade, color = Color(0xFFE65100), style = Stroke(width = 3f))

    // 3. Hardwood Floor & Plush Viewing Rug
    drawRect(Color(0xFFD7A86E), Offset(0f, floorTop), Size(w, h - floorTop))
    val floorH = h - floorTop
    for (r in 1..4) {
        val py = floorTop + floorH * (r / 4.5f)
        drawLine(Color(0xFFB8864B), Offset(0f, py), Offset(w, py), strokeWidth = 3f)
    }
    val rugW = w * 0.68f
    val rugH = floorH * 0.68f
    val rugLeft = (w - rugW) / 2f
    val rugTop = floorTop + floorH * 0.16f
    drawOval(propColor.copy(alpha = 0.85f), Offset(rugLeft, rugTop), Size(rugW, rugH))
    drawOval(
        Color.White.copy(alpha = 0.38f),
        Offset(rugLeft + rugW * 0.08f, rugTop + rugH * 0.14f),
        Size(rugW * 0.84f, rugH * 0.72f),
        style = Stroke(width = 4f)
    )
}

private fun DrawScope.drawTvAndStand(
    w: Float,
    h: Float,
    floorTop: Float,
    isTvPowerOn: Boolean,
    tvKnockFallProgress: Float,
    currentAntic: CatTvAntic?,
    anticProgress: Float,
    channel: CatTvChannel,
    scene: RandomizedChannelScene,
    tvPhase: Float
) {
    // 1. Wooden Media Console / Entertainment Stand
    val standW = w * 0.56f
    val standH = h * 0.16f
    val standLeft = (w - standW) / 2f
    val standTop = floorTop - standH
    drawRoundRect(Color(0xFF6D4C41), Offset(standLeft, standTop), Size(standW, standH), CornerRadius(10f, 10f))
    drawRoundRect(Color(0xFF4E342E), Offset(standLeft + 10f, standTop + 10f), Size(standW * 0.44f, standH - 20f), CornerRadius(6f, 6f))
    drawRoundRect(Color(0xFF4E342E), Offset(standLeft + standW * 0.52f, standTop + 10f), Size(standW * 0.44f, standH - 20f), CornerRadius(6f, 6f))
    drawLine(Color(0xFF3E2723), Offset(standLeft + 18f, floorTop - 4f), Offset(standLeft + 12f, floorTop + 8f), strokeWidth = 7f, cap = StrokeCap.Round)
    drawLine(Color(0xFF3E2723), Offset(standLeft + standW - 18f, floorTop - 4f), Offset(standLeft + standW - 12f, floorTop + 8f), strokeWidth = 7f, cap = StrokeCap.Round)

    // 2. Large Widescreen Flat-Panel TV on Stand (Supports tipping & crashing down when KNOCK_TV_DOWN is triggered!)
    val tvW = w * 0.54f
    val tvH = h * 0.36f
    val tvLeft = (w - tvW) / 2f
    val tvTop = standTop - tvH - 12f

    // Pivot at the bottom pedestal of the TV so when knocked down it tips & crashes onto the media console!
    val pivotX = w * 0.50f
    val pivotY = standTop - 2f
    val tiltDeg = tvKnockFallProgress * 78f
    val squashY = 1f - tvKnockFallProgress * 0.55f

    val isGlitching = currentAntic == CatTvAntic.KNOCK_TV_DOWN && anticProgress in 0.36f..0.85f
    val showCracks = currentAntic == CatTvAntic.KNOCK_TV_DOWN && anticProgress > 0.38f

    withTransform({
        translate(left = tvKnockFallProgress * 22f, top = tvKnockFallProgress * 18f)
        rotate(degrees = tiltDeg, pivot = Offset(pivotX, pivotY))
        scale(scaleX = 1f, scaleY = squashY, pivot = Offset(pivotX, pivotY))
    }) {
        // TV pedestal neck & base
        drawRect(Color(0xFF37474F), Offset(w * 0.46f, standTop - 14f), Size(w * 0.08f, 16f))
        drawRoundRect(Color(0xFF263238), Offset(w * 0.40f, standTop - 6f), Size(w * 0.20f, 10f), CornerRadius(5f, 5f))

        // Ambient TV Backlight Glow when TV is ON
        if (isTvPowerOn && tvKnockFallProgress < 0.8f) {
            drawRoundRect(
                color = channel.screenBg.copy(alpha = 0.28f),
                topLeft = Offset(tvLeft - 16f, tvTop - 16f),
                size = Size(tvW + 32f, tvH + 32f),
                cornerRadius = CornerRadius(24f, 24f)
            )
        }

        // Outer Sleek TV Bezel
        drawRoundRect(
            color = Color(0xFF212121),
            topLeft = Offset(tvLeft, tvTop),
            size = Size(tvW, tvH),
            cornerRadius = CornerRadius(16f, 16f)
        )

        val scrLeft = tvLeft + 10f
        val scrTop = tvTop + 10f
        val scrW = tvW - 20f
        val scrH = tvH - 24f

        if (!isTvPowerOn) {
            drawRoundRect(
                color = Color(0xFF121212),
                topLeft = Offset(scrLeft, scrTop),
                size = Size(scrW, scrH),
                cornerRadius = CornerRadius(10f, 10f)
            )
            if (showCracks) {
                clipRect(left = scrLeft, top = scrTop, right = scrLeft + scrW, bottom = scrTop + scrH) {
                    drawTvShatteredCracksAndGlitch(
                        scrLeft = scrLeft,
                        scrTop = scrTop,
                        scrW = scrW,
                        scrH = scrH,
                        anticProgress = anticProgress,
                        tvPhase = tvPhase,
                        isGlitching = false
                    )
                }
            }
        } else {
            drawRoundRect(
                color = channel.screenBg,
                topLeft = Offset(scrLeft, scrTop),
                size = Size(scrW, scrH),
                cornerRadius = CornerRadius(10f, 10f)
            )

            // Clip inside the TV screen bounds so randomized channels, glitch and cracks stay inside the screen
            clipRect(left = scrLeft, top = scrTop, right = scrLeft + scrW, bottom = scrTop + scrH) {
                val glitchJitterX = if (isGlitching) sin(tvPhase * 90f) * 7f else 0f
                val glitchJitterY = if (isGlitching) cos(tvPhase * 60f) * 3f else 0f
                withTransform({
                    translate(left = glitchJitterX, top = glitchJitterY)
                }) {
                    when (channel) {
                        CatTvChannel.BIRD_GARDEN -> drawRandomizedBirdChannel(scrLeft, scrTop, scrW, scrH, scene, tvPhase)
                        CatTvChannel.AQUARIUM_REEF -> drawRandomizedAquariumChannel(scrLeft, scrTop, scrW, scrH, scene, tvPhase)
                        CatTvChannel.MOUSE_CHASE -> drawRandomizedMouseChannel(scrLeft, scrTop, scrW, scrH, scene, tvPhase)
                        CatTvChannel.BUTTERFLY_MEADOW -> drawRandomizedButterflyChannel(scrLeft, scrTop, scrW, scrH, scene, tvPhase)
                    }
                }

                // If the TV was knocked down, draw way more cracks across random places & glitch scanlines!
                if (showCracks || isGlitching) {
                    drawTvShatteredCracksAndGlitch(
                        scrLeft = scrLeft,
                        scrTop = scrTop,
                        scrW = scrW,
                        scrH = scrH,
                        anticProgress = anticProgress,
                        tvPhase = tvPhase,
                        isGlitching = isGlitching
                    )
                }
            }
        }

        // Power indicator LED on bottom-right of TV bezel (flashes amber when glitching)
        val ledColor = when {
            isGlitching -> if ((tvPhase * 20f % 1f) > 0.5f) Color(0xFFFF9100) else Color(0xFFFF1744)
            isTvPowerOn -> Color(0xFF00E676)
            else -> Color(0xFFFF1744)
        }
        drawCircle(
            color = ledColor,
            radius = 4.5f,
            center = Offset(tvLeft + tvW - 18f, tvTop + tvH - 7f)
        )
    }

    // Impact stars & dust puff when the TV crashes onto the stand!
    if (tvKnockFallProgress > 0.45f && anticProgress < 0.88f) {
        for (i in -2..2) {
            val sx = pivotX + i * 34f
            val sy = standTop - 10f - abs(sin(tvPhase * PI.toFloat() * 12f + i)) * 18f
            drawCircle(Color(0xFFFFEE58), radius = 7f, center = Offset(sx, sy))
        }
    }
}

/**
 * Draws realistic shattered glass fracture webs across multiple random locations on the TV screen
 * along with horizontal scanline tearing, RGB chromatic shift, and static noise blocks when knocked down!
 */
private fun DrawScope.drawTvShatteredCracksAndGlitch(
    scrLeft: Float,
    scrTop: Float,
    scrW: Float,
    scrH: Float,
    anticProgress: Float,
    tvPhase: Float,
    isGlitching: Boolean
) {
    // 1. TV SCREEN GLITCH EFFECT (horizontal scanline tearing, RGB chromatic shift & static noise)
    if (isGlitching) {
        // Horizontal tearing glitch bars
        for (g in 0..14) {
            val gy = scrTop + ((tvPhase * 28f + g * 0.071f) % 1f) * scrH
            val gh = 3f + (g % 4) * 3.5f
            val gxShift = sin(tvPhase * 60f + g * 2.3f) * 26f
            val glitchColor = when (g % 5) {
                0 -> Color(0xFF00E5FF).copy(alpha = 0.75f) // Neon Cyan
                1 -> Color(0xFFFF1744).copy(alpha = 0.75f) // Electric Red
                2 -> Color(0xFF76FF03).copy(alpha = 0.70f) // Neon Green
                3 -> Color(0xFFFFEA00).copy(alpha = 0.70f) // Bright Yellow
                else -> Color.White.copy(alpha = 0.85f)    // Static White
            }
            drawRect(
                color = glitchColor,
                topLeft = Offset(scrLeft + gxShift, gy),
                size = Size(scrW, gh)
            )
        }

        // Static noise pixel blocks
        val noiseRand = Random((anticProgress * 80f).toInt())
        for (n in 0..28) {
            val nx = scrLeft + noiseRand.nextFloat() * scrW
            val ny = scrTop + noiseRand.nextFloat() * scrH
            val nw = 5f + noiseRand.nextFloat() * 16f
            val nh = 3f + noiseRand.nextFloat() * 7f
            drawRect(
                color = if (noiseRand.nextBoolean()) Color.White.copy(alpha = 0.70f) else Color(0xFF18FFFF).copy(alpha = 0.60f),
                topLeft = Offset(nx, ny),
                size = Size(nw, nh)
            )
        }

        // Color channel offset bands
        drawRect(
            color = Color(0xFF00E5FF).copy(alpha = 0.18f),
            topLeft = Offset(scrLeft + 8f, scrTop),
            size = Size(scrW, scrH)
        )
        drawRect(
            color = Color(0xFFFF0055).copy(alpha = 0.18f),
            topLeft = Offset(scrLeft - 8f, scrTop),
            size = Size(scrW, scrH)
        )
    }

    // 2. WAY MORE SHATTERED GLASS CRACKS IN RANDOM PLACES
    // Fade out smoothly as the TV finishes coming up by itself (anticProgress in 0.88..0.98)
    val crackAlpha = when {
        anticProgress < 0.38f -> 0f
        anticProgress < 0.46f -> ((anticProgress - 0.38f) / 0.08f) // Rapid shatter expansion
        anticProgress < 0.88f -> 1f                                 // Fully visible while fallen & glitching
        anticProgress < 0.98f -> (1f - (anticProgress - 0.88f) / 0.10f) // Clears up as TV settles upright!
        else -> 0f
    }.coerceIn(0f, 1f)

    if (crackAlpha > 0f) {
        val glassWhite = Color.White.copy(alpha = 0.90f * crackAlpha)
        val glassCyan = Color(0xFF80DEEA).copy(alpha = 0.75f * crackAlpha)
        val glassShadow = Color(0xFF263238).copy(alpha = 0.40f * crackAlpha)

        // Multiple impact epicenters spawned across random places of the TV screen
        val epicenters = listOf(
            Offset(scrLeft + scrW * 0.82f, scrTop + scrH * 0.76f) to 75f, // Primary impact point (console strike)
            Offset(scrLeft + scrW * 0.48f, scrTop + scrH * 0.46f) to 65f, // Center screen fracture
            Offset(scrLeft + scrW * 0.22f, scrTop + scrH * 0.28f) to 55f, // Upper-left spiderweb
            Offset(scrLeft + scrW * 0.14f, scrTop + scrH * 0.68f) to 50f, // Mid-left edge crack
            Offset(scrLeft + scrW * 0.72f, scrTop + scrH * 0.20f) to 58f, // Top-right impact
            Offset(scrLeft + scrW * 0.36f, scrTop + scrH * 0.82f) to 48f  // Bottom-left shockwave
        )

        epicenters.forEachIndexed { epiIdx, (center, maxR) ->
            // Impact puncture chip at epicenter
            drawCircle(glassWhite, radius = 4f, center = center)
            drawCircle(glassCyan, radius = 7f, center = center, style = Stroke(width = 1.5f))

            // 7 radiating zigzag crack rays per epicenter
            val numRays = 7
            val angleOffset = (epiIdx * 0.42f)
            val rayEndPoints = mutableListOf<Offset>()

            for (r in 0 until numRays) {
                val baseAngle = angleOffset + r * (2f * PI.toFloat() / numRays)
                // Zigzag segments from center outward
                val seg1Dist = maxR * 0.40f
                val seg1Angle = baseAngle + sin(r * 3.7f) * 0.25f
                val p1 = Offset(center.x + cos(seg1Angle) * seg1Dist, center.y + sin(seg1Angle) * seg1Dist)

                val seg2Dist = maxR * 0.75f
                val seg2Angle = baseAngle - cos(r * 2.5f) * 0.20f
                val p2 = Offset(center.x + cos(seg2Angle) * seg2Dist, center.y + sin(seg2Angle) * seg2Dist)

                val seg3Dist = maxR * 1.10f
                val seg3Angle = baseAngle + sin(r * 1.8f) * 0.30f
                val p3 = Offset(center.x + cos(seg3Angle) * seg3Dist, center.y + sin(seg3Angle) * seg3Dist)

                // Draw shadowed line + bright glass line for 3D glass fracture look
                drawLine(glassShadow, center + Offset(1f, 1f), p1 + Offset(1f, 1f), strokeWidth = 2.2f)
                drawLine(glassWhite, center, p1, strokeWidth = 2.0f)

                drawLine(glassShadow, p1 + Offset(1f, 1f), p2 + Offset(1f, 1f), strokeWidth = 1.8f)
                drawLine(glassWhite, p1, p2, strokeWidth = 1.6f)

                drawLine(glassShadow, p2 + Offset(1f, 1f), p3 + Offset(1f, 1f), strokeWidth = 1.5f)
                drawLine(glassCyan, p2, p3, strokeWidth = 1.4f)

                // Sub-branch micro-crack
                val subAngle = p2 + Offset(cos(seg2Angle + 0.6f) * 16f, sin(seg2Angle + 0.6f) * 16f)
                drawLine(glassWhite, p2, subAngle, strokeWidth = 1.2f)

                rayEndPoints.add(p2)
            }

            // Concentric spiderweb cross-rings connecting adjacent crack rays
            for (i in 0 until rayEndPoints.size) {
                val nextI = (i + 1) % rayEndPoints.size
                drawLine(glassCyan, rayEndPoints[i], rayEndPoints[nextI], strokeWidth = 1.2f)
            }
        }

        // Long jagged fault lines slicing across the entire TV screen
        drawLine(glassWhite, Offset(scrLeft + 8f, scrTop + 14f), Offset(scrLeft + scrW * 0.48f, scrTop + scrH * 0.46f), strokeWidth = 2.2f)
        drawLine(glassWhite, Offset(scrLeft + scrW * 0.48f, scrTop + scrH * 0.46f), Offset(scrLeft + scrW * 0.82f, scrTop + scrH * 0.76f), strokeWidth = 2.4f)
        drawLine(glassCyan, Offset(scrLeft + scrW * 0.82f, scrTop + scrH * 0.76f), Offset(scrLeft + scrW - 6f, scrTop + scrH - 12f), strokeWidth = 2.0f)
        drawLine(glassCyan, Offset(scrLeft + scrW * 0.72f, scrTop + scrH * 0.20f), Offset(scrLeft + scrW * 0.48f, scrTop + scrH * 0.46f), strokeWidth = 1.8f)
        drawLine(glassWhite, Offset(scrLeft + scrW * 0.14f, scrTop + scrH * 0.68f), Offset(scrLeft + scrW * 0.36f, scrTop + scrH * 0.82f), strokeWidth = 1.8f)
    }
}

/**
 * CH 1: Randomized Bird & Tree Window
 * Branches are randomized in X, Y, slope, and Z-depth scale, and every leaf is mathematically
 * anchored to its parent branch point via a connecting twig so leaves are ALWAYS connected to branches!
 */
private fun DrawScope.drawRandomizedBirdChannel(
    scrLeft: Float,
    scrTop: Float,
    scrW: Float,
    scrH: Float,
    scene: RandomizedChannelScene,
    tvPhase: Float
) {
    // Soft randomized clouds drifting in the blue sky
    scene.cloudXFracs.forEachIndexed { idx, cFrac ->
        val cx = scrLeft + ((cFrac + tvPhase * (0.12f + idx * 0.05f)) % 1.1f - 0.05f) * scrW
        val cy = scrTop + scrH * (0.16f + idx * 0.14f)
        drawOval(Color.White.copy(alpha = 0.82f), Offset(cx - 28f, cy - 10f), Size(56f, 20f))
        drawOval(Color.White.copy(alpha = 0.82f), Offset(cx - 14f, cy - 16f), Size(34f, 18f))
    }

    // Draw each randomized branch and its physically connected twigs & leaves
    scene.branches.forEach { branch ->
        val startX = if (branch.fromLeft) scrLeft - 4f else scrLeft + scrW + 4f
        val endX = if (branch.fromLeft) {
            scrLeft + scrW * branch.lengthFrac
        } else {
            scrLeft + scrW * (1f - branch.lengthFrac)
        }
        val startY = scrTop + scrH * branch.startYFrac
        val endY = (startY + scrH * branch.slopeYFrac).coerceIn(scrTop + 18f, scrTop + scrH - 18f)
        val branchStroke = 8f * branch.depthScale

        // Main woody branch
        drawLine(
            color = Color(0xFF5D4037),
            start = Offset(startX, startY),
            end = Offset(endX, endY),
            strokeWidth = branchStroke,
            cap = StrokeCap.Round
        )

        // Connected leaves along the exact branch vector
        branch.leaves.forEach { leaf ->
            val branchPtX = startX + (endX - startX) * leaf.tAlongBranch
            val branchPtY = startY + (endY - startY) * leaf.tAlongBranch
            val twigEndX = branchPtX + (if (branch.fromLeft) 1f else -1f) * leaf.twigLength * 0.7f
            val twigEndY = branchPtY + leaf.sideSign * leaf.twigLength

            // Connecting woody twig from the exact point on the branch to the base of the leaf
            drawLine(
                color = Color(0xFF4E342E),
                start = Offset(branchPtX, branchPtY),
                end = Offset(twigEndX, twigEndY),
                strokeWidth = (2.4f * branch.depthScale).coerceAtLeast(1.6f),
                cap = StrokeCap.Round
            )

            // Leaf blade anchored directly at twigEnd
            drawOval(
                color = leaf.leafShade,
                topLeft = Offset(twigEndX - leaf.leafWidth * 0.5f, twigEndY - leaf.leafHeight * 0.5f),
                size = Size(leaf.leafWidth, leaf.leafHeight)
            )
            // Center leaf vein connected back to twigEnd
            drawLine(
                color = Color(0xFFA5D6A7).copy(alpha = 0.65f),
                start = Offset(twigEndX, twigEndY),
                end = Offset(
                    twigEndX + (if (branch.fromLeft) 1f else -1f) * leaf.leafWidth * 0.3f,
                    twigEndY
                ),
                strokeWidth = 1.5f
            )
        }
    }

    // Bird flying & hopping between the randomized branches!
    val firstB = scene.branches.first()
    val secondB = scene.branches.last()
    val b1X = if (firstB.fromLeft) scrLeft + scrW * (firstB.lengthFrac * 0.65f) else scrLeft + scrW * (1f - firstB.lengthFrac * 0.65f)
    val b1Y = scrTop + scrH * (firstB.startYFrac + firstB.slopeYFrac * 0.65f) - 10f
    val b2X = if (secondB.fromLeft) scrLeft + scrW * (secondB.lengthFrac * 0.65f) else scrLeft + scrW * (1f - secondB.lengthFrac * 0.65f)
    val b2Y = scrTop + scrH * (secondB.startYFrac + secondB.slopeYFrac * 0.65f) - 10f

    val flightT = 0.5f + 0.5f * sin(tvPhase * PI.toFloat() * 2f)
    val arcHop = abs(cos(tvPhase * PI.toFloat() * 2f)) * 24f
    val birdX = b1X + (b2X - b1X) * flightT
    val birdY = b1Y + (b2Y - b1Y) * flightT - arcHop
    val facingRight = cos(tvPhase * PI.toFloat() * 2f) * (b2X - b1X) >= 0f
    val dir = if (facingRight) 1f else -1f
    val wingFlap = sin(tvPhase * PI.toFloat() * 18f) * 11f

    // Bird tail, plump body, flapping wing, beak & eye
    drawLine(
        color = scene.birdWingColor,
        start = Offset(birdX - dir * 12f, birdY + 2f),
        end = Offset(birdX - dir * 24f, birdY - 4f),
        strokeWidth = 5f,
        cap = StrokeCap.Round
    )
    drawOval(scene.birdBodyColor, Offset(birdX - 15f, birdY - 10f), Size(30f, 20f))
    drawLine(
        color = scene.birdWingColor,
        start = Offset(birdX, birdY),
        end = Offset(birdX - dir * 6f, birdY - 12f + wingFlap),
        strokeWidth = 5.5f,
        cap = StrokeCap.Round
    )
    drawOval(Color(0xFFFFCA28), Offset(birdX + dir * 13f - 4f, birdY - 4f), Size(9f, 6f))
    drawCircle(Color.White, radius = 3f, center = Offset(birdX + dir * 7f, birdY - 3f))
    drawCircle(Color.Black, radius = 1.6f, center = Offset(birdX + dir * 8f, birdY - 3f))
}

/**
 * CH 2: Randomized Coral Reef Aquarium
 */
private fun DrawScope.drawRandomizedAquariumChannel(
    scrLeft: Float,
    scrTop: Float,
    scrW: Float,
    scrH: Float,
    scene: RandomizedChannelScene,
    tvPhase: Float
) {
    // Sandy seabed floor
    val sandTop = scrTop + scrH * 0.80f
    drawOval(Color(0xFFFFE082), Offset(scrLeft - 20f, sandTop), Size(scrW + 40f, scrH * 0.28f))

    // Swaying seaweeds anchored to the seabed with connected side fronds
    scene.seaweeds.forEachIndexed { idx, weed ->
        val baseX = scrLeft + scrW * weed.xFrac
        val baseY = sandTop + 8f
        val topY = baseY - scrH * weed.heightFrac
        val sway = sin(tvPhase * PI.toFloat() * 4f + idx) * 10f * weed.depthScale
        val midX = baseX + sway * 0.5f
        val topX = baseX + sway

        val stalkPath = Path().apply {
            moveTo(baseX, baseY)
            quadraticTo(midX, (baseY + topY) * 0.5f, topX, topY)
        }
        drawPath(
            path = stalkPath,
            color = weed.color,
            style = Stroke(width = 6f * weed.depthScale, cap = StrokeCap.Round)
        )
        // Connected side leaves along the seaweed stalk
        for (l in 1..3) {
            val t = l / 4f
            val lx = baseX + (topX - baseX) * t
            val ly = baseY + (topY - baseY) * t
            val side = if (l % 2 == 0) 1f else -1f
            drawLine(
                color = weed.color,
                start = Offset(lx, ly),
                end = Offset(lx + side * 10f * weed.depthScale, ly - 5f * weed.depthScale),
                strokeWidth = 4f * weed.depthScale,
                cap = StrokeCap.Round
            )
        }
    }

    // Randomized tropical fishes swimming at different depths
    scene.fishes.forEachIndexed { idx, fish ->
        val rawFrac = (tvPhase * fish.speedMult + fish.phaseOffset) % 1f
        val xFrac = if (fish.swimRight) rawFrac else (1f - rawFrac)
        val dir = if (fish.swimRight) 1f else -1f
        val fx = scrLeft + scrW * (0.08f + xFrac * 0.84f)
        val fy = scrTop + scrH * fish.yFrac + sin(tvPhase * PI.toFloat() * 6f + idx) * 6f
        val rx = 16f * fish.depthScale
        val ry = 10f * fish.depthScale

        val tail = Path().apply {
            moveTo(fx - dir * rx * 0.8f, fy)
            lineTo(fx - dir * (rx * 1.5f), fy - ry * 0.9f)
            lineTo(fx - dir * (rx * 1.5f), fy + ry * 0.9f)
            close()
        }
        drawPath(tail, color = fish.color)
        drawOval(fish.color, Offset(fx - rx, fy - ry), Size(rx * 2f, ry * 2f))
        drawLine(fish.stripeColor, Offset(fx, fy - ry * 0.85f), Offset(fx, fy + ry * 0.85f), strokeWidth = 3.5f * fish.depthScale)
        drawCircle(Color.White, radius = 2.8f * fish.depthScale, center = Offset(fx + dir * rx * 0.5f, fy - ry * 0.25f))
        drawCircle(Color.Black, radius = 1.4f * fish.depthScale, center = Offset(fx + dir * rx * 0.55f, fy - ry * 0.25f))
    }

    // Rising bubbles
    for (b in 0..4) {
        val bx = scrLeft + scrW * (0.15f + b * 0.18f)
        val by = scrTop + scrH * (1f - ((tvPhase * 2f + b * 0.21f) % 1f))
        drawCircle(Color.White.copy(alpha = 0.65f), radius = 4f, center = Offset(bx, by), style = Stroke(width = 1.6f))
    }
}

/**
 * CH 3: Randomized Mouse Kitchen Floor
 */
private fun DrawScope.drawRandomizedMouseChannel(
    scrLeft: Float,
    scrTop: Float,
    scrW: Float,
    scrH: Float,
    scene: RandomizedChannelScene,
    tvPhase: Float
) {
    val wallBottom = scrTop + scrH * 0.54f
    // Kitchen baseboard & floor tiles
    drawRect(Color(0xFFD7CCC8), Offset(scrLeft, wallBottom - 10f), Size(scrW, 10f))
    drawRect(Color(0xFFFFECB3), Offset(scrLeft, wallBottom), Size(scrW, scrH * 0.46f))

    // Randomized arched mouse-holes in the baseboard
    scene.mouseHoleXFracs.forEach { hFrac ->
        val hx = scrLeft + scrW * hFrac
        drawRoundRect(
            color = Color(0xFF212121),
            topLeft = Offset(hx - 14f, wallBottom - 26f),
            size = Size(28f, 28f),
            cornerRadius = CornerRadius(14f, 14f)
        )
    }

    // Randomized Swiss cheese wedges on the kitchen floor
    scene.cheeses.forEach { cheese ->
        val cx = scrLeft + scrW * cheese.xFrac
        val cy = scrTop + scrH * cheese.yFrac
        val cw = 28f * cheese.depthScale
        val ch = 18f * cheese.depthScale
        drawRoundRect(Color(0xFFFFCA28), Offset(cx - cw * 0.5f, cy - ch * 0.5f), Size(cw, ch), CornerRadius(4f, 4f))
        drawCircle(Color(0xFFF57F17), radius = 3f * cheese.depthScale, center = Offset(cx - 4f, cy))
        drawCircle(Color(0xFFF57F17), radius = 2.2f * cheese.depthScale, center = Offset(cx + 5f, cy + 3f))
    }

    // Speedy Mouse scurrying between the randomized mouse holes and cheese wedges!
    val mouseX = scrLeft + scrW * (0.16f + 0.68f * (0.5f + 0.5f * sin(tvPhase * PI.toFloat() * 4f)))
    val mouseY = scrTop + scrH * (0.70f + 0.10f * cos(tvPhase * PI.toFloat() * 6f))
    val dir = if (cos(tvPhase * PI.toFloat() * 4f) >= 0f) 1f else -1f
    drawLine(Color(0xFFF48FB1), Offset(mouseX - dir * 14f, mouseY + 2f), Offset(mouseX - dir * 28f, mouseY - 4f), strokeWidth = 3f, cap = StrokeCap.Round)
    drawOval(scene.mouseCoatColor, Offset(mouseX - 15f, mouseY - 9f), Size(30f, 18f))
    drawCircle(Color(0xFFF48FB1), radius = 6.5f, center = Offset(mouseX + dir * 7f, mouseY - 9f))
    drawCircle(Color.Black, radius = 2f, center = Offset(mouseX + dir * 11f, mouseY - 2f))
}

/**
 * CH 4: Randomized Butterfly Meadow (Flowers with connected leaves & petals + fluttering butterflies)
 */
private fun DrawScope.drawRandomizedButterflyChannel(
    scrLeft: Float,
    scrTop: Float,
    scrW: Float,
    scrH: Float,
    scene: RandomizedChannelScene,
    tvPhase: Float
) {
    val meadowTop = scrTop + scrH * 0.72f
    drawOval(Color(0xFF81C784), Offset(scrLeft - 20f, meadowTop), Size(scrW + 40f, scrH * 0.36f))

    // Randomized wildflowers with leaves logically connected to stems and petals connected to stem tips
    scene.flowers.forEachIndexed { idx, flower ->
        val baseX = scrLeft + scrW * flower.xFrac
        val baseY = meadowTop + 10f
        val sway = sin(tvPhase * PI.toFloat() * 2f + idx) * 6f
        val tipX = baseX + scrW * flower.leanFrac + sway
        val tipY = baseY - scrH * flower.stemHeightFrac

        // Stem
        drawLine(
            color = Color(0xFF388E3C),
            start = Offset(baseX, baseY),
            end = Offset(tipX, tipY),
            strokeWidth = 4f * flower.depthScale,
            cap = StrokeCap.Round
        )
        // Stem leaf connected directly at mid-stem (t = 0.5)
        val midX = (baseX + tipX) * 0.5f
        val midY = (baseY + tipY) * 0.5f
        drawOval(
            color = Color(0xFF4CAF50),
            topLeft = Offset(midX, midY - 4f * flower.depthScale),
            size = Size(14f * flower.depthScale, 8f * flower.depthScale)
        )
        // Flower petals anchored at exact stem tip (tipX, tipY)
        val pRadius = 6f * flower.depthScale
        for (p in 0..4) {
            val ang = p * (2f * PI.toFloat() / 5f)
            drawCircle(
                color = flower.petalColor,
                radius = pRadius,
                center = Offset(tipX + cos(ang) * pRadius, tipY + sin(ang) * pRadius)
            )
        }
        drawCircle(Color(0xFFFFF59D), radius = pRadius * 0.7f, center = Offset(tipX, tipY))
    }

    // Two fluttering butterflies visiting the flowers
    val bfColors = listOf(scene.butterfly1Color, scene.butterfly2Color)
    bfColors.forEachIndexed { idx, bfColor ->
        val bx = scrLeft + scrW * (0.20f + 0.60f * (0.5f + 0.5f * sin(tvPhase * PI.toFloat() * 2f + idx * 2f)))
        val by = scrTop + scrH * (0.30f + 0.22f * cos(tvPhase * PI.toFloat() * 4f + idx))
        val wingW = 10f + abs(sin(tvPhase * PI.toFloat() * 20f + idx)) * 8f
        drawOval(bfColor, Offset(bx - wingW, by - 9f), Size(wingW, 18f))
        drawOval(bfColor, Offset(bx, by - 9f), Size(wingW, 18f))
        drawLine(Color(0xFF212121), Offset(bx, by - 10f), Offset(bx, by + 10f), strokeWidth = 2.5f, cap = StrokeCap.Round)
    }
}

private fun DrawScope.drawTvForegroundProps(
    w: Float,
    h: Float,
    floorTop: Float,
    popcornLevel: Int,
    currentAntic: CatTvAntic?,
    anticProgress: Float,
    tvPhase: Float,
    isLampOn: Boolean
) {
    val floorY = h * 0.86f

    // 1. Catnip Popcorn Bowl on the left side of the rug (x = 0.24 * w, aligned with COUCH_POPCORN!)
    val bowlX = w * 0.24f
    val bowlY = floorY + 2f
    for (k in 0 until popcornLevel) {
        val kx = bowlX - 18f + k * 9f
        val ky = bowlY - 18f - (k % 2) * 5f
        drawCircle(Color(0xFFFFF59D), radius = 8f, center = Offset(kx, ky))
        drawCircle(Color(0xFF81C784), radius = 3f, center = Offset(kx + 2f, ky - 2f))
    }
    drawRoundRect(
        color = Color(0xFFEF5350),
        topLeft = Offset(bowlX - 28f, bowlY - 14f),
        size = Size(56f, 28f),
        cornerRadius = CornerRadius(12f, 12f)
    )
    for (s in -1..1) {
        drawLine(
            color = Color.White,
            start = Offset(bowlX + s * 12f, bowlY - 12f),
            end = Offset(bowlX + s * 12f, bowlY + 12f),
            strokeWidth = 4f
        )
    }

    // 2. TV Remote Control on the right side of the rug (x = 0.76 * w, aligned with STEP_ON_REMOTE!)
    val remX = w * 0.76f
    val remY = floorY + 4f
    drawRoundRect(
        color = Color(0xFF37474F),
        topLeft = Offset(remX - 26f, remY - 11f),
        size = Size(52f, 24f),
        cornerRadius = CornerRadius(8f, 8f)
    )
    drawCircle(Color(0xFFFF1744), radius = 3.5f, center = Offset(remX - 15f, remY))
    drawCircle(Color(0xFF29B6F6), radius = 3f, center = Offset(remX - 3f, remY - 3.5f))
    drawCircle(Color(0xFF66BB6A), radius = 3f, center = Offset(remX - 3f, remY + 3.5f))
    drawCircle(Color(0xFFFFCA28), radius = 3f, center = Offset(remX + 9f, remY))

    // 3. Paw-Slap Impact Ripples on the TV Screen when the cat is slapping the TV!
    if (currentAntic == CatTvAntic.SLAP_SCREEN) {
        val slapX = w * 0.50f + sin(tvPhase * PI.toFloat() * 2f) * (w * 0.14f)
        val slapY = h * 0.36f
        val rippleRadius = 12f + (anticProgress * 4f % 1f) * 24f
        drawCircle(
            color = Color.White.copy(alpha = 0.78f),
            radius = rippleRadius,
            center = Offset(slapX, slapY),
            style = Stroke(width = 3f)
        )
    }

    // 4. Crazy Ultra Zoomies speed streaks & whirlwind rings in Cat TV Lounge!
    if (currentAntic == CatTvAntic.ULTRA_ZOOMIES) {
        val zoomCenterX = w * 0.5f + sin(anticProgress * PI.toFloat() * 9f) * (w * 0.36f)
        val zoomCenterY = floorY - abs(sin(anticProgress * PI.toFloat() * 7f)) * (h * 0.58f)
        for (i in 0..7) {
            val trailPhase = (anticProgress * 12f + i * 0.14f) % 1f
            val sx = w * (0.12f + ((i * 0.19f + trailPhase * 0.5f) % 0.76f))
            val sy = h * (0.18f + ((i * 0.23f + trailPhase * 0.4f) % 0.68f))
            drawLine(
                color = Color(0xFFFFD54F).copy(alpha = 0.78f),
                start = Offset(sx - 38f, sy),
                end = Offset(sx + 38f, sy - 12f),
                strokeWidth = 4.5f,
                cap = StrokeCap.Round
            )
        }
        for (d in -1..1) {
            drawCircle(
                color = Color.White.copy(alpha = 0.65f),
                radius = 22f + abs(d) * 8f,
                center = Offset(zoomCenterX + d * 36f, zoomCenterY + 24f),
                style = Stroke(width = 3.5f)
            )
        }
    }
}

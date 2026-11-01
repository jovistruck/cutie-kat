package com.example.catgames

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.catgames.ui.theme.CatBrownText
import com.example.catgames.ui.theme.CatCream
import com.example.catgames.ui.theme.CatOrange
import com.example.catgames.ui.theme.CatOrangeDark
import com.example.catgames.ui.theme.CatSurface
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random
import kotlinx.coroutines.delay

@Composable
fun PetModeScreen(
    catName: String,
    primaryColor: Color,
    secondaryColor: Color,
    eyeColor: Color,
    propColor: Color,
    selectedRoom: HouseRoom,
    pawCoins: Int,
    unlockedIds: Set<String>,
    isSoundEnabled: Boolean,
    onToggleSound: () -> Unit,
    onEarnCoins: (Int) -> Unit,
    onUnlockItem: (String, Int) -> Boolean,
    onSelectCatProfile: (CatProfile) -> Unit,
    onSelectPrimaryColor: (Color) -> Unit,
    onSelectSecondaryColor: (Color) -> Unit,
    onSelectPropColor: (Color) -> Unit,
    onSelectRoom: (HouseRoom) -> Unit,
    onNavigateCatTv: () -> Unit = {},
    onNavigateHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current

    var currentAction by remember { mutableStateOf<PetAction?>(null) }
    var actionTriggerId by remember { mutableIntStateOf(0) }
    val progress = remember { Animatable(0f) }
    var showCustomizeDialog by remember { mutableStateOf(false) }

    // Interactive Room Props state (Lamp On/Off, Window Day/Night, Interactive Decor)
    var isLampOn by remember { mutableStateOf(true) }
    var isWindowNight by remember { mutableStateOf(false) }
    var isDecorActive by remember { mutableStateOf(false) }

    // Interactive Cardboard Box Train rope-pull state & random prop index for Water Cup mischief
    var boxTrainXFraction by remember { mutableFloatStateOf(0f) }
    var boxTrainDirection by remember { mutableFloatStateOf(1f) }
    var isDraggingTrain by remember { mutableStateOf(false) }
    var waterCupPropIndex by remember { mutableIntStateOf(1) }

    // Pet stats for rewarding UX feedback
    var fullness by remember { mutableFloatStateOf(0.78f) }
    var hygiene by remember { mutableFloatStateOf(0.82f) }
    var comfort by remember { mutableFloatStateOf(0.78f) }
    var happiness by remember { mutableFloatStateOf(0.88f) }

    fun triggerAction(action: PetAction) {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        if (action == PetAction.KNOCK_WATER_CUP) {
            waterCupPropIndex = Random.nextInt(3)
        }
        currentAction = action
        actionTriggerId++
        CatSoundEngine.playForAction(action)
        onEarnCoins(5)

        when (action) {
            PetAction.FEED_MILK -> {
                fullness = (fullness + 0.22f).coerceAtMost(1f)
                happiness = (happiness + 0.10f).coerceAtMost(1f)
                comfort = (comfort - 0.07f).coerceAtLeast(0.15f)
            }
            PetAction.FEED_FISH -> {
                fullness = (fullness + 0.30f).coerceAtMost(1f)
                happiness = (happiness + 0.14f).coerceAtMost(1f)
                comfort = (comfort - 0.09f).coerceAtLeast(0.15f)
            }
            PetAction.TOILET_BREAK -> {
                comfort = 1f
                happiness = (happiness + 0.10f).coerceAtMost(1f)
            }
            PetAction.SHOWER_BREAK -> {
                hygiene = 1f
                happiness = (happiness + 0.12f).coerceAtMost(1f)
            }
            else -> {
                happiness = (happiness + 0.09f).coerceAtMost(1f)
                fullness = (fullness - 0.02f).coerceAtLeast(0.20f)
                hygiene = (hygiene - 0.02f).coerceAtLeast(0.20f)
            }
        }
    }

    fun triggerRandomTapBehavior() {
        val candidates = PetAction.tapBehaviors.filter { it != currentAction }
        val next = candidates[Random.nextInt(candidates.size)]
        triggerAction(next)
    }

    LaunchedEffect(actionTriggerId) {
        val action = currentAction ?: return@LaunchedEffect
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
        currentAction = null
    }

    // Autonomous cat mischief: when idle, the cat randomly performs funny antics
    // (riding box train, knocking water cup, chasing shadow, climbing tree, biting feather, etc.)
    LaunchedEffect(currentAction, showCustomizeDialog) {
        if (currentAction == null && !showCustomizeDialog) {
            delay(Random.nextLong(7_500L, 12_500L))
            if (currentAction == null && !showCustomizeDialog) {
                val candidate = PetAction.tapBehaviors.random()
                triggerAction(candidate)
            }
        }
    }

    // Continuous clock for realistic idle breathing, blinking, ear twitches, and tail swishing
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

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CatCream)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        // 1. TOP ROUND SUB-MENU BAR: Home + Care Actions (Milk, Fish, Toilet, Shower) + Style + Sound
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            RoundTopMenuButton(
                iconText = "🏠",
                label = stringResource(R.string.home_button),
                backgroundColor = CatSurface,
                borderColor = CatOrangeDark,
                onClick = onNavigateHome
            )

            Spacer(modifier = Modifier.width(8.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RoundTopMenuButton(
                    iconText = "🍼",
                    label = "Milk",
                    backgroundColor = if (currentAction == PetAction.FEED_MILK) CatOrange else CatSurface,
                    borderColor = CatOrangeDark,
                    onClick = { triggerAction(PetAction.FEED_MILK) }
                )
                RoundTopMenuButton(
                    iconText = "🐟",
                    label = "Fish",
                    backgroundColor = if (currentAction == PetAction.FEED_FISH) CatOrange else CatSurface,
                    borderColor = CatOrangeDark,
                    onClick = { triggerAction(PetAction.FEED_FISH) }
                )
                RoundTopMenuButton(
                    iconText = "🚽",
                    label = "Toilet",
                    backgroundColor = if (currentAction == PetAction.TOILET_BREAK) CatOrange else CatSurface,
                    borderColor = CatOrangeDark,
                    onClick = { triggerAction(PetAction.TOILET_BREAK) }
                )
                RoundTopMenuButton(
                    iconText = "🚿",
                    label = "Shower",
                    backgroundColor = if (currentAction == PetAction.SHOWER_BREAK) CatOrange else CatSurface,
                    borderColor = CatOrangeDark,
                    onClick = { triggerAction(PetAction.SHOWER_BREAK) }
                )
                RoundTopMenuButton(
                    iconText = "📺",
                    label = "Cat TV",
                    backgroundColor = Color(0xFFB3E5FC),
                    borderColor = CatOrangeDark,
                    onClick = onNavigateCatTv
                )
                RoundTopMenuButton(
                    iconText = "🎨",
                    label = "Settings",
                    backgroundColor = Color(0xFFFFE082),
                    borderColor = CatOrangeDark,
                    onClick = { showCustomizeDialog = true }
                )
                RoundTopMenuButton(
                    iconText = if (isSoundEnabled) "🔊" else "🔇",
                    label = if (isSoundEnabled) "Sound" else "Muted",
                    backgroundColor = if (isSoundEnabled) CatSurface else Color(0xFFCFD8DC),
                    borderColor = CatOrangeDark,
                    onClick = onToggleSound
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // 2. STATUS & PAW COINS STRIP
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = CatSurface.copy(alpha = 0.85f)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFFFF8E1),
                    modifier = Modifier.clickable { showCustomizeDialog = true }
                ) {
                    Text(
                        text = "🐾 $pawCoins",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        color = CatBrownText,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                MiniStatBar("🍗 Full", fullness, Modifier.weight(1f))
                MiniStatBar("🚽 Relief", comfort, Modifier.weight(1f))
                MiniStatBar("🫧 Clean", hygiene, Modifier.weight(1f))
                MiniStatBar("💛 Happy", happiness, Modifier.weight(1f))
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // 3. INTERACTIVE HOUSE ROOM STAGE (Tap Lamp to toggle light, Window for Day/Night, Cat Tree, Wool Ball, or Drag Box Train!)
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(26.dp))
                .background(selectedRoom.wallColor)
                .border(2.dp, selectedRoom.trimColor, RoundedCornerShape(26.dp))
                .pointerInput(selectedRoom) {
                    detectTapGestures { tapOffset ->
                        val nx = tapOffset.x / size.width.coerceAtLeast(1).toFloat()
                        val ny = tapOffset.y / size.height.coerceAtLeast(1).toFloat()

                        // 1. Clicking on the Lamp / Chandelier toggles the room light on/off (strictly bounded to each room's lamp!)
                        val hitLamp = when (selectedRoom) {
                            // Living Room: Tall Standing Floor Lamp on the right (x = 0.88w, y = 0.36h..0.70h)
                            HouseRoom.LIVING_ROOM -> nx in 0.82f..0.94f && ny in 0.34f..0.70f
                            // Sunny Bedroom: Bedside Table Lamp on the Nightstand (x = 0.485w, y = 0.44h..0.56h)
                            HouseRoom.SUNNY_BEDROOM -> nx in 0.43f..0.54f && ny in 0.42f..0.57f
                            // Garden Sunroom: Wrought-Iron Garden Lantern Lamp on the left-center (x = 0.35w, y = 0.35h..0.70h)
                            HouseRoom.GARDEN_SUNROOM -> nx in 0.30f..0.40f && ny in 0.34f..0.70f
                            // Royal Castle: Hanging Crystal Chandelier at top center (x = 0.52w, y = 0.02h..0.20h)
                            HouseRoom.ROYAL_CASTLE -> nx in 0.42f..0.62f && ny in 0.01f..0.20f
                        }
                        // 2. Clicking on the Window toggles Sunny Day <-> Starry Night!
                        val hitWindow = when (selectedRoom) {
                            HouseRoom.LIVING_ROOM -> nx in 0.60f..0.90f && ny in 0.06f..0.32f
                            HouseRoom.SUNNY_BEDROOM -> nx in 0.34f..0.56f && ny in 0.06f..0.34f
                            HouseRoom.GARDEN_SUNROOM -> nx in 0.42f..0.82f && ny in 0.04f..0.32f
                            HouseRoom.ROYAL_CASTLE -> nx in 0.66f..0.84f && ny in 0.07f..0.34f
                        }
                        // 3. Clicking on the Cat Tree (left side) triggers climbing or scratching!
                        val hitCatTree = nx in 0.05f..0.28f && ny in 0.22f..0.86f
                        // 4. Clicking on the Woolen Yarn Ball on the floor triggers Wool Ball play!
                        val hitWoolBall = nx in 0.72f..0.90f && ny in 0.74f..0.95f
                        // 5. Clicking on background furniture/bookshelf/plant toggles interactive decor!
                        val hitDecor = nx in 0.42f..0.80f && ny in 0.44f..0.70f

                        when {
                            hitLamp -> {
                                isLampOn = !isLampOn
                                CatSoundEngine.playSwitchClick()
                                onEarnCoins(2)
                            }
                            hitWindow -> {
                                isWindowNight = !isWindowNight
                                CatSoundEngine.playSwitchClick()
                                onEarnCoins(2)
                            }
                            hitWoolBall -> triggerAction(PetAction.CATCH_BALL)
                            hitCatTree -> {
                                val treeAction = if (ny < 0.50f) PetAction.CLIMB_WALL else PetAction.SCRATCH_WALL
                                triggerAction(treeAction)
                            }
                            hitDecor -> {
                                isDecorActive = !isDecorActive
                                CatSoundEngine.playSwitchClick()
                                onEarnCoins(2)
                            }
                        }
                    }
                }
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onDragStart = {
                            isDraggingTrain = true
                            if (currentAction != PetAction.CARDBOARD_BOX) {
                                triggerAction(PetAction.CARDBOARD_BOX)
                            }
                        },
                        onDragEnd = { isDraggingTrain = false },
                        onDragCancel = { isDraggingTrain = false },
                        onHorizontalDrag = { change, dragAmount ->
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

            val catPose = remember(
                currentAction,
                p,
                idleClock.value,
                stageWidthDp,
                stageHeightDp,
                boxTrainXFraction,
                boxTrainDirection,
                waterCupPropIndex
            ) {
                computeRealisticCatPose(
                    action = currentAction,
                    progress = p,
                    idleTimeSec = idleClock.value,
                    stageWidthDp = stageWidthDp.value,
                    stageHeightDp = stageHeightDp.value,
                    boxTrainXFraction = boxTrainXFraction,
                    boxTrainDirection = boxTrainDirection,
                    waterCupPropIndex = waterCupPropIndex
                )
            }

            // House Interior Background + Full Bathroom Transition + Cat Tree + Woolen Yarn Ball + Background Action Props
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val floorTop = h * 0.70f
                val cameraScrollRightPx = w * cameraPanFraction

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
                            isDecorActive = isDecorActive
                        )

                        val pomSwing = if (currentAction == PetAction.CLIMB_WALL || currentAction == PetAction.SCRATCH_WALL) {
                            sin(p * PI.toFloat() * 10f) * 24f
                        } else {
                            sin(idleClock.value * 2f) * 5f
                        }
                        drawMultiTierCatTree(
                            w = w,
                            h = h,
                            floorTop = floorTop,
                            propColor = propColor,
                            pomSwing = pomSwing,
                            showScratchMarks = currentAction == PetAction.SCRATCH_WALL,
                            scratchProgress = p
                        )

                        val woolBallX: Float
                        val woolBallY: Float
                        val woolBallRotation: Float
                        if (currentAction == PetAction.CATCH_BALL) {
                            val pounceDone = p >= 0.32f
                            woolBallX = if (!pounceDone) {
                                w * (0.85f - (p / 0.32f) * 0.21f)
                            } else {
                                w * 0.64f + sin((p - 0.32f) * PI.toFloat() * 10f) * 18f
                            }
                            woolBallY = if (!pounceDone) {
                                val t = p / 0.32f
                                h * 0.85f - abs(sin(t * PI.toFloat() * 2f)) * 45f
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
                            radius = 29f,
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

            // THE ARTICULATED REALISTIC CAT (30% smaller at 150.dp and standing firmly on the floor)
            val interactionSource = remember { MutableInteractionSource() }
            RealisticCatView(
                primaryColor = primaryColor,
                secondaryColor = secondaryColor,
                eyeColor = eyeColor,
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
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        role = Role.Button,
                        onClick = { triggerRandomTapBehavior() }
                    )
            )

            // E. FOREGROUND LAYER OF ALIGNED PROPS (Milk Bowl, Fish Bowl, Toilet Rim, Bathtub Rim & Realistic Shower Water,
            // Cardboard Box Train + Rope + Hand, and Knocked Water Cup & Fast-Drying Puddle!)
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawActivePropForegroundLayer(
                    action = currentAction,
                    progress = p,
                    w = size.width,
                    h = size.height,
                    floorTop = size.height * 0.70f,
                    propColor = propColor,
                    cameraPanFraction = cameraPanFraction,
                    boxTrainXFraction = boxTrainXFraction,
                    boxTrainDirection = boxTrainDirection,
                    waterCupPropIndex = waterCupPropIndex
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 5. KID-FRIENDLY TOY & TRICK PLAY BAR
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val playButtons = listOf(
                PetAction.CARDBOARD_BOX,
                PetAction.KNOCK_WATER_CUP,
                PetAction.CATCH_BALL,
                PetAction.CLIMB_WALL,
                PetAction.SCRATCH_WALL,
                PetAction.BELLY_RUB,
                PetAction.KNEADING,
                PetAction.CHASE_LASER,
                PetAction.FEATHER_WAND,
                PetAction.CHASE_SHADOW,
                PetAction.ROLL,
                PetAction.JUMPING_AROUND,
                PetAction.ULTRA_ZOOMIES,
                PetAction.PURR,
                PetAction.MEOW,
                PetAction.RUB_WHISKERS,
                PetAction.SLEEP_NAP
            )
            playButtons.forEach { action ->
                val isSelected = currentAction == action
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .border(
                            width = 1.5.dp,
                            color = if (isSelected) CatOrangeDark else Color(0xFFFFCC99),
                            shape = RoundedCornerShape(18.dp)
                        )
                        .clickable { triggerAction(action) },
                    shape = RoundedCornerShape(18.dp),
                    color = if (isSelected) CatOrange else CatSurface
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = action.title,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else CatBrownText
                        )
                    }
                }
            }
        }
    }

    if (showCustomizeDialog) {
        CatCustomizationDialog(
            primaryColor = primaryColor,
            secondaryColor = secondaryColor,
            eyeColor = eyeColor,
            propColor = propColor,
            selectedRoom = selectedRoom,
            pawCoins = pawCoins,
            unlockedIds = unlockedIds,
            onUnlockItem = onUnlockItem,
            onSelectCatProfile = onSelectCatProfile,
            onSelectPrimaryColor = onSelectPrimaryColor,
            onSelectSecondaryColor = onSelectSecondaryColor,
            onSelectPropColor = onSelectPropColor,
            onSelectRoom = onSelectRoom,
            onDismiss = { showCustomizeDialog = false }
        )
    }
}

private fun DrawScope.drawHouseRoomInterior(
    room: HouseRoom,
    w: Float,
    h: Float,
    floorTop: Float,
    isLampOn: Boolean,
    isWindowNight: Boolean,
    isDecorActive: Boolean
) {
    when (room) {
        HouseRoom.LIVING_ROOM -> drawLivingRoomEnvironment(room, w, h, floorTop, isLampOn, isWindowNight, isDecorActive)
        HouseRoom.SUNNY_BEDROOM -> drawSunnyBedroomEnvironment(room, w, h, floorTop, isLampOn, isWindowNight, isDecorActive)
        HouseRoom.GARDEN_SUNROOM -> drawGardenSunroomEnvironment(room, w, h, floorTop, isLampOn, isWindowNight, isDecorActive)
        HouseRoom.ROYAL_CASTLE -> drawRoyalPalaceEnvironment(room, w, h, floorTop, isLampOn, isWindowNight, isDecorActive)
    }
    // Subtle room dimming when the lamp is switched off
    if (!isLampOn) {
        drawRect(
            color = Color(0xFF1A1D2E).copy(alpha = 0.22f),
            topLeft = Offset.Zero,
            size = Size(w, h)
        )
    }
}

/**
 * Draws the FULL 100% Bathroom Scene (both wall and tiled floor) when the camera scrolls left for SHOWER_BREAK,
 * preventing any house room floor overlap.
 */
private fun DrawScope.drawFullBathroomScene(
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
    isDecorActive: Boolean
) {
    // 1. Wallpaper stripes + lower wooden wainscoting panel texture
    val wainscotTop = floorTop * 0.68f
    val stripeStep = w / 12f
    for (i in 0..12) {
        drawLine(
            color = room.trimColor.copy(alpha = 0.25f),
            start = Offset(i * stripeStep, 0f),
            end = Offset(i * stripeStep, wainscotTop),
            strokeWidth = 5f
        )
    }
    drawRect(
        color = Color(0xFFF7E4CC),
        topLeft = Offset(0f, wainscotTop),
        size = Size(w, floorTop - wainscotTop)
    )
    drawLine(
        color = room.trimColor,
        start = Offset(0f, wainscotTop),
        end = Offset(w, wainscotTop),
        strokeWidth = 5f
    )
    val panelW = w / 5f
    for (i in 0..4) {
        drawRoundRect(
            color = room.trimColor,
            topLeft = Offset(i * panelW + 12f, wainscotTop + 12f),
            size = Size(panelW - 24f, (floorTop - wainscotTop) - 28f),
            cornerRadius = CornerRadius(4f, 4f),
            style = Stroke(width = 2.5f)
        )
    }

    // 2. Curtained Living Room Window (upper right) - Tap to toggle Sunny Day / Starry Night!
    val winLeft = w * 0.60f
    val winTop = h * 0.06f
    val winW = w * 0.30f
    val winH = h * 0.26f
    drawRoundRect(
        color = if (isWindowNight) Color(0xFF1A237E) else Color(0xFF81D4FA),
        topLeft = Offset(winLeft, winTop),
        size = Size(winW, winH),
        cornerRadius = CornerRadius(14f, 14f)
    )
    drawCircle(
        color = if (isWindowNight) Color(0xFFFFF9C4) else Color(0xFFFFF59D),
        radius = 18f,
        center = Offset(winLeft + winW * 0.72f, winTop + winH * 0.28f)
    )
    if (isWindowNight) {
        // Crescent Moon cutout + twinkling stars
        drawCircle(
            color = Color(0xFF1A237E),
            radius = 14f,
            center = Offset(winLeft + winW * 0.66f, winTop + winH * 0.24f)
        )
        drawCircle(Color.White, radius = 2.5f, center = Offset(winLeft + winW * 0.25f, winTop + winH * 0.22f))
        drawCircle(Color.White, radius = 3f, center = Offset(winLeft + winW * 0.38f, winTop + winH * 0.38f))
        drawCircle(Color.White, radius = 2.5f, center = Offset(winLeft + winW * 0.20f, winTop + winH * 0.55f))
    }
    drawOval(
        color = if (isWindowNight) Color(0xFF2E7D32) else Color(0xFF81C784),
        topLeft = Offset(winLeft, winTop + winH * 0.70f),
        size = Size(winW, winH * 0.35f)
    )
    drawRoundRect(
        color = Color.White,
        topLeft = Offset(winLeft, winTop),
        size = Size(winW, winH),
        cornerRadius = CornerRadius(14f, 14f),
        style = Stroke(width = 7f)
    )
    drawLine(Color.White, Offset(winLeft + winW / 2f, winTop), Offset(winLeft + winW / 2f, winTop + winH), strokeWidth = 5f)
    drawLine(Color.White, Offset(winLeft, winTop + winH / 2f), Offset(winLeft + winW, winTop + winH / 2f), strokeWidth = 5f)
    // Curtain rod & side drapes
    drawLine(Color(0xFF6D4C41), Offset(winLeft - 14f, winTop - 4f), Offset(winLeft + winW + 14f, winTop - 4f), strokeWidth = 6f, cap = StrokeCap.Round)
    drawRoundRect(Color(0xFFE57373).copy(alpha = 0.85f), Offset(winLeft - 10f, winTop), Size(22f, winH + 10f), CornerRadius(8f, 8f))
    drawRoundRect(Color(0xFFE57373).copy(alpha = 0.85f), Offset(winLeft + winW - 12f, winTop), Size(22f, winH + 10f), CornerRadius(8f, 8f))

    // 3. Wooden Bookshelf (center-left background) with colorful books (Tap to pop out a secret book!)
    val shelfLeft = w * 0.31f
    val shelfW = w * 0.14f
    val shelfH = h * 0.25f
    val shelfTop = floorTop - shelfH
    drawRoundRect(Color(0xFF8D6E63), Offset(shelfLeft, shelfTop), Size(shelfW, shelfH), CornerRadius(6f, 6f))
    drawRect(Color(0xFF5D4037), Offset(shelfLeft + 6f, shelfTop + 8f), Size(shelfW - 12f, shelfH * 0.42f))
    drawRect(Color(0xFF5D4037), Offset(shelfLeft + 6f, shelfTop + shelfH * 0.54f), Size(shelfW - 12f, shelfH * 0.40f))
    val bookColors = listOf(Color(0xFFEF5350), Color(0xFF42A5F5), Color(0xFFFFCA28), Color(0xFF66BB6A))
    bookColors.forEachIndexed { idx, bColor ->
        val popY = if (isDecorActive && idx == 1) -6f else 0f
        drawRect(bColor, Offset(shelfLeft + 10f + idx * 11f, shelfTop + 14f + popY), Size(9f, shelfH * 0.35f))
        drawRect(bookColors[(idx + 1) % 4], Offset(shelfLeft + 10f + idx * 11f, shelfTop + shelfH * 0.58f), Size(9f, shelfH * 0.35f))
    }
    if (isDecorActive) {
        // Little golden cat trophy pops up on top of the bookshelf when tapped!
        drawCircle(Color(0xFFFFD54F), radius = 9f, center = Offset(shelfLeft + shelfW * 0.5f, shelfTop - 9f))
    }

    // 4. Tall Standing Floor Lamp (right background) - Tap to switch Lamp ON / OFF!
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

    // 5. Plush Living Room Sofa (center-right background) with cushions, armrests & throw pillows
    val sofaLeft = w * 0.47f
    val sofaW = w * 0.37f
    val sofaH = h * 0.22f
    val sofaTop = floorTop - sofaH
    // Sofa legs
    drawLine(Color(0xFF4E342E), Offset(sofaLeft + 14f, floorTop - 12f), Offset(sofaLeft + 14f, floorTop + 4f), strokeWidth = 7f, cap = StrokeCap.Round)
    drawLine(Color(0xFF4E342E), Offset(sofaLeft + sofaW - 14f, floorTop - 12f), Offset(sofaLeft + sofaW - 14f, floorTop + 4f), strokeWidth = 7f, cap = StrokeCap.Round)
    // Backrest
    drawRoundRect(Color(0xFFD87A56), Offset(sofaLeft + 8f, sofaTop), Size(sofaW - 16f, sofaH * 0.68f), CornerRadius(18f, 18f))
    // Seat cushions with stitched seam texture
    drawRoundRect(Color(0xFFE68A65), Offset(sofaLeft + 10f, sofaTop + sofaH * 0.48f), Size((sofaW - 22f) / 2f, sofaH * 0.44f), CornerRadius(12f, 12f))
    drawRoundRect(Color(0xFFE68A65), Offset(sofaLeft + sofaW / 2f + 1f, sofaTop + sofaH * 0.48f), Size((sofaW - 22f) / 2f, sofaH * 0.44f), CornerRadius(12f, 12f))
    // Rolled armrests
    drawRoundRect(Color(0xFFC86946), Offset(sofaLeft - 4f, sofaTop + sofaH * 0.28f), Size(22f, sofaH * 0.64f), CornerRadius(12f, 12f))
    drawRoundRect(Color(0xFFC86946), Offset(sofaLeft + sofaW - 18f, sofaTop + sofaH * 0.28f), Size(22f, sofaH * 0.64f), CornerRadius(12f, 12f))
    // Throw pillows
    drawRoundRect(Color(0xFFFFD54F), Offset(sofaLeft + 20f, sofaTop + sofaH * 0.22f), Size(28f, 28f), CornerRadius(8f, 8f))
    drawRoundRect(Color(0xFF4DB6AC), Offset(sofaLeft + sofaW - 48f, sofaTop + sofaH * 0.22f), Size(28f, 28f), CornerRadius(8f, 8f))

    // 6. Oak Hardwood Plank Floor with staggered joints & braided oval rug with fringe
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
    isDecorActive: Boolean
) {
    // 1. Pastel polka-dot / diamond bedroom wallpaper texture
    val cols = 10
    val rows = 5
    for (r in 0..rows) {
        for (c in 0..cols) {
            val dx = (c + (r % 2) * 0.5f) * (w / cols)
            val dy = r * (floorTop / (rows + 0.5f)) + 18f
            drawCircle(room.trimColor.copy(alpha = 0.45f), radius = 4f, center = Offset(dx, dy))
        }
    }

    // 2. Arched Bedroom Window (center-left) - Tap to toggle Sunny Day / Starry Night!
    val winLeft = w * 0.34f
    val winTop = h * 0.06f
    val winW = w * 0.22f
    val winH = h * 0.28f
    drawRoundRect(
        color = if (isWindowNight) Color(0xFF1A237E) else Color(0xFF90CAF9),
        topLeft = Offset(winLeft, winTop),
        size = Size(winW, winH),
        cornerRadius = CornerRadius(winW / 2f, winW / 2f)
    )
    drawCircle(
        color = if (isWindowNight) Color(0xFFFFF9C4) else Color(0xFFFFF59D),
        radius = 16f,
        center = Offset(winLeft + winW * 0.68f, winTop + winH * 0.32f)
    )
    if (isWindowNight) {
        drawCircle(Color(0xFF1A237E), radius = 12f, center = Offset(winLeft + winW * 0.62f, winTop + winH * 0.28f))
        drawCircle(Color.White, radius = 2.5f, center = Offset(winLeft + winW * 0.28f, winTop + winH * 0.24f))
        drawCircle(Color.White, radius = 2.5f, center = Offset(winLeft + winW * 0.38f, winTop + winH * 0.45f))
    } else {
        drawOval(Color.White.copy(alpha = 0.9f), Offset(winLeft + winW * 0.15f, winTop + winH * 0.52f), Size(winW * 0.55f, winH * 0.22f))
    }
    drawRoundRect(Color.White, Offset(winLeft, winTop), Size(winW, winH), CornerRadius(winW / 2f, winW / 2f), style = Stroke(width = 6f))
    drawLine(Color.White, Offset(winLeft + winW / 2f, winTop), Offset(winLeft + winW / 2f, winTop + winH), strokeWidth = 4f)
    drawLine(Color.White, Offset(winLeft, winTop + winH * 0.55f), Offset(winLeft + winW, winTop + winH * 0.55f), strokeWidth = 4f)
    // Soft pink sheer drapes
    drawRoundRect(Color(0xFFF8BBD0).copy(alpha = 0.78f), Offset(winLeft - 8f, winTop + 12f), Size(18f, winH - 6f), CornerRadius(9f, 9f))
    drawRoundRect(Color(0xFFF8BBD0).copy(alpha = 0.78f), Offset(winLeft + winW - 10f, winTop + 12f), Size(18f, winH - 6f), CornerRadius(9f, 9f))

    // 3. Wooden Nightstand & Glowing Bedside Table Lamp (Tap lamp to switch ON / OFF!)
    val standLeft = w * 0.43f
    val standW = w * 0.11f
    val standH = h * 0.15f
    val standTop = floorTop - standH
    drawRoundRect(Color(0xFFA1887F), Offset(standLeft, standTop), Size(standW, standH), CornerRadius(6f, 6f))
    drawRoundRect(Color(0xFF8D6E63), Offset(standLeft + 5f, standTop + 8f), Size(standW - 10f, standH * 0.42f), CornerRadius(4f, 4f))
    drawCircle(Color(0xFFFFD54F), radius = 3.5f, center = Offset(standLeft + standW / 2f, standTop + standH * 0.29f))
    // Bedside Lamp on Nightstand
    val lampCenterX = standLeft + standW / 2f
    if (isLampOn) {
        drawCircle(Color(0xFFFFF59D).copy(alpha = 0.45f), radius = 34f, center = Offset(lampCenterX, standTop - 20f))
    }
    drawRoundRect(Color(0xFFFFCCBC), Offset(lampCenterX - 8f, standTop - 14f), Size(16f, 14f), CornerRadius(5f, 5f))
    val bShade = Path().apply {
        moveTo(lampCenterX - 12f, standTop - 34f)
        lineTo(lampCenterX + 12f, standTop - 34f)
        lineTo(lampCenterX + 18f, standTop - 14f)
        lineTo(lampCenterX - 18f, standTop - 14f)
        close()
    }
    drawPath(bShade, color = if (isLampOn) Color(0xFFFFF9C4) else Color(0xFFB0BEC5))
    drawPath(bShade, color = Color(0xFFF48FB1), style = Stroke(width = 2.5f))

    // 4. Cozy Bedroom Bed with Carved Wooden Headboard, Pillows & Patchwork Quilt
    val bedLeft = w * 0.56f
    val bedW = w * 0.39f
    val bedH = h * 0.25f
    val bedTop = floorTop - bedH
    // Carved wooden headboard (right side) & footboard (left side)
    drawRoundRect(Color(0xFF8D6E63), Offset(bedLeft + bedW - 18f, bedTop - 16f), Size(18f, bedH + 16f), CornerRadius(8f, 8f))
    drawRoundRect(Color(0xFF8D6E63), Offset(bedLeft, bedTop + bedH * 0.32f), Size(14f, bedH * 0.68f), CornerRadius(6f, 6f))
    // White mattress sheet
    drawRoundRect(Color.White, Offset(bedLeft + 8f, bedTop + bedH * 0.34f), Size(bedW - 20f, bedH * 0.52f), CornerRadius(10f, 10f))
    // Plump bedroom pillows against headboard (fluffed up higher if decor tapped!)
    val pillowPop = if (isDecorActive) -8f else 0f
    drawRoundRect(Color(0xFFFFFBF5), Offset(bedLeft + bedW - 58f, bedTop + bedH * 0.16f + pillowPop), Size(42f, bedH * 0.24f), CornerRadius(12f, 12f))
    drawRoundRect(Color(0xFFF8BBD0), Offset(bedLeft + bedW - 62f, bedTop + bedH * 0.16f + pillowPop), Size(42f, bedH * 0.24f), CornerRadius(12f, 12f), style = Stroke(width = 2.5f))
    // Stitched quilted comforter blanket with patchwork diamond lines
    val quiltLeft = bedLeft + 10f
    val quiltTop = bedTop + bedH * 0.38f
    val quiltW = bedW * 0.72f
    val quiltH = bedH * 0.52f
    drawRoundRect(Color(0xFFF48FB1), Offset(quiltLeft, quiltTop), Size(quiltW, quiltH), CornerRadius(12f, 12f))
    for (q in 1..3) {
        val qx = quiltLeft + quiltW * (q / 4f)
        drawLine(Color.White.copy(alpha = 0.55f), Offset(qx, quiltTop + 4f), Offset(qx, quiltTop + quiltH - 4f), strokeWidth = 2.5f)
    }
    drawLine(Color.White.copy(alpha = 0.55f), Offset(quiltLeft + 6f, quiltTop + quiltH / 2f), Offset(quiltLeft + quiltW - 6f, quiltTop + quiltH / 2f), strokeWidth = 2.5f)
    // Wooden bed frame base
    drawRect(Color(0xFF6D4C41), Offset(bedLeft + 6f, floorTop - 14f), Size(bedW - 14f, 10f))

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
    isDecorActive: Boolean
) {
    // 1. Panoramic Glass Conservatory Windows (upper wall) + Exposed Brick lower wall texture
    val brickTop = floorTop * 0.62f
    val glassLeft = w * 0.30f
    val glassW = w * 0.64f
    val glassH = brickTop - h * 0.04f
    drawRoundRect(
        color = if (isWindowNight) Color(0xFF1A237E) else Color(0xFFB3E5FC),
        topLeft = Offset(glassLeft, h * 0.04f),
        size = Size(glassW, glassH),
        cornerRadius = CornerRadius(14f, 14f)
    )
    // Outdoor garden bushes & sun/moon visible through glass conservatory
    drawCircle(
        color = if (isWindowNight) Color(0xFFFFF9C4) else Color(0xFFFFF59D),
        radius = 20f,
        center = Offset(glassLeft + glassW * 0.80f, h * 0.13f)
    )
    if (isWindowNight) {
        drawCircle(Color(0xFF1A237E), radius = 15f, center = Offset(glassLeft + glassW * 0.76f, h * 0.11f))
        drawCircle(Color.White, radius = 2.5f, center = Offset(glassLeft + glassW * 0.25f, h * 0.12f))
        drawCircle(Color.White, radius = 3f, center = Offset(glassLeft + glassW * 0.52f, h * 0.10f))
    }
    drawOval(Color(0xFF81C784), Offset(glassLeft + 10f, brickTop - 42f), Size(glassW * 0.48f, 48f))
    drawOval(Color(0xFF66BB6A), Offset(glassLeft + glassW * 0.38f, brickTop - 50f), Size(glassW * 0.58f, 56f))
    // Conservatory mullion bars
    drawRoundRect(Color.White, Offset(glassLeft, h * 0.04f), Size(glassW, glassH), CornerRadius(14f, 14f), style = Stroke(width = 6f))
    for (p in 1..3) {
        val gx = glassLeft + glassW * (p / 4f)
        drawLine(Color.White, Offset(gx, h * 0.04f), Offset(gx, brickTop), strokeWidth = 5f)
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

    // 2. Hanging Macramé Potted Plants from Sunroom Ceiling with Trailing Ivy Vines
    val hangerXs = listOf(w * 0.44f, w * 0.72f)
    hangerXs.forEach { hx ->
        drawLine(Color(0xFF8D6E63), Offset(hx, 0f), Offset(hx - 14f, h * 0.13f), strokeWidth = 2.5f)
        drawLine(Color(0xFF8D6E63), Offset(hx, 0f), Offset(hx + 14f, h * 0.13f), strokeWidth = 2.5f)
        drawRoundRect(Color(0xFFD87A56), Offset(hx - 18f, h * 0.12f), Size(36f, 26f), CornerRadius(8f, 8f))
        for (v in -1..1) {
            val vx = hx + v * 10f
            drawLine(Color(0xFF388E3C), Offset(vx, h * 0.16f), Offset(vx + v * 5f, h * 0.27f), strokeWidth = 3.5f, cap = StrokeCap.Round)
            drawOval(Color(0xFF4CAF50), Offset(vx - 6f, h * 0.20f), Size(12f, 8f))
            drawOval(Color(0xFF66BB6A), Offset(vx - 5f + v * 4f, h * 0.25f), Size(12f, 8f))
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

    // 3. Wicker / Rattan Sunroom Bench with Botanical Seat Cushion
    val benchLeft = w * 0.42f
    val benchW = w * 0.34f
    val benchH = h * 0.19f
    val benchTop = floorTop - benchH
    drawRoundRect(Color(0xFFC89D66), Offset(benchLeft, benchTop), Size(benchW, benchH * 0.65f), CornerRadius(12f, 12f), style = Stroke(width = 6f))
    for (slat in 1..5) {
        val sx = benchLeft + benchW * (slat / 6f)
        drawLine(Color(0xFFC89D66), Offset(sx, benchTop), Offset(sx, benchTop + benchH * 0.65f), strokeWidth = 3.5f)
    }
    drawRoundRect(Color(0xFF81C784), Offset(benchLeft - 4f, benchTop + benchH * 0.52f), Size(benchW + 8f, benchH * 0.24f), CornerRadius(10f, 10f))
    drawLine(Color(0xFFA67B48), Offset(benchLeft + 10f, benchTop + benchH * 0.72f), Offset(benchLeft + 10f, floorTop + 2f), strokeWidth = 6f, cap = StrokeCap.Round)
    drawLine(Color(0xFFA67B48), Offset(benchLeft + benchW - 10f, benchTop + benchH * 0.72f), Offset(benchLeft + benchW - 10f, floorTop + 2f), strokeWidth = 6f, cap = StrokeCap.Round)

    // 4. Potted Monstera / Tropical Plant on the right floor (Blooms a tropical flower when tapped!)
    val potCenterX = w * 0.87f
    val potTopY = floorTop - 44f
    // Leafy fronds
    drawOval(Color(0xFF2E7D32), Offset(potCenterX - 36f, potTopY - 42f), Size(34f, 48f))
    drawOval(Color(0xFF388E3C), Offset(potCenterX + 2f, potTopY - 46f), Size(34f, 50f))
    drawOval(Color(0xFF4CAF50), Offset(potCenterX - 18f, potTopY - 56f), Size(36f, 54f))
    if (isDecorActive) {
        drawCircle(Color(0xFFFF80AB), radius = 12f, center = Offset(potCenterX, potTopY - 54f))
        drawCircle(Color(0xFFFFF59D), radius = 5f, center = Offset(potCenterX, potTopY - 54f))
    }
    // Terracotta pot
    drawRoundRect(Color(0xFFD87A56), Offset(potCenterX - 22f, potTopY), Size(44f, 44f), CornerRadius(8f, 8f))
    drawRoundRect(Color(0xFFC86946), Offset(potCenterX - 26f, potTopY - 4f), Size(52f, 12f), CornerRadius(5f, 5f))

    // 5. Square Terracotta Patio Tile Floor with Mortar Grout Grid + Woven Bamboo Jute Mat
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
    isDecorActive: Boolean
) {
    // 1. Regal Damask Diamond Wallpaper Texture + Golden Crown Molding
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
            drawPath(diamond, color = room.trimColor.copy(alpha = 0.28f), style = Stroke(width = 2f))
        }
    }

    // 2. Fluted Marble Palace Columns on Left-Center & Right with Golden Capitals
    val pillarXs = listOf(w * 0.33f, w * 0.89f)
    pillarXs.forEach { px ->
        drawRect(Color(0xFFF5F5F5), Offset(px - 14f, 0f), Size(28f, floorTop))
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

    // 4. Gothic Arched Palace Window with Golden Tracery (Tap to toggle Day / Night!)
    val winLeft = w * 0.66f
    val winTop = h * 0.07f
    val winW = w * 0.18f
    val winH = h * 0.27f
    drawRoundRect(
        color = if (isWindowNight) Color(0xFF1A237E) else Color(0xFF5E35B1),
        topLeft = Offset(winLeft, winTop),
        size = Size(winW, winH),
        cornerRadius = CornerRadius(winW / 2f, winW / 2f)
    )
    drawCircle(Color(0xFFFFF59D), radius = 14f, center = Offset(winLeft + winW * 0.65f, winTop + winH * 0.30f))
    if (isWindowNight) {
        drawCircle(Color(0xFF1A237E), radius = 10f, center = Offset(winLeft + winW * 0.59f, winTop + winH * 0.26f))
        drawCircle(Color.White, radius = 2.5f, center = Offset(winLeft + winW * 0.28f, winTop + winH * 0.25f))
    }
    drawRoundRect(Color(0xFFFFD54F), Offset(winLeft, winTop), Size(winW, winH), CornerRadius(winW / 2f, winW / 2f), style = Stroke(width = 6f))
    drawLine(Color(0xFFFFD54F), Offset(winLeft + winW / 2f, winTop), Offset(winLeft + winW / 2f, winTop + winH), strokeWidth = 4f)
    drawLine(Color(0xFFFFD54F), Offset(winLeft, winTop + winH * 0.55f), Offset(winLeft + winW, winTop + winH * 0.55f), strokeWidth = 4f)

    // 5. Royal Velvet Throne / Chaise Lounge with Golden Frame, Diamond Tufting & Crown Crest
    val throneLeft = w * 0.41f
    val throneW = w * 0.34f
    val throneH = h * 0.24f
    val throneTop = floorTop - throneH
    // Golden carved backrest frame
    drawRoundRect(Color(0xFFFFB300), Offset(throneLeft, throneTop), Size(throneW, throneH * 0.85f), CornerRadius(24f, 24f))
    drawRoundRect(Color(0xFF8E24AA), Offset(throneLeft + 6f, throneTop + 6f), Size(throneW - 12f, throneH * 0.75f), CornerRadius(20f, 20f))
    // Golden tufting buttons on velvet backrest
    for (b in 1..3) {
        val bx = throneLeft + throneW * (b / 4f)
        drawCircle(Color(0xFFFFD54F), radius = 3.5f, center = Offset(bx, throneTop + throneH * 0.32f))
        drawCircle(Color(0xFFFFD54F), radius = 3.5f, center = Offset(bx, throneTop + throneH * 0.52f))
    }
    // Royal Crown Emblem atop the throne (glows with ruby & emerald jewels when tapped!)
    val crownX = throneLeft + throneW / 2f
    val crownPath = Path().apply {
        moveTo(crownX - 16f, throneTop + 2f)
        lineTo(crownX - 20f, throneTop - 14f)
        lineTo(crownX - 8f, throneTop - 6f)
        lineTo(crownX, throneTop - 18f)
        lineTo(crownX + 8f, throneTop - 6f)
        lineTo(crownX + 20f, throneTop - 14f)
        lineTo(crownX + 16f, throneTop + 2f)
        close()
    }
    drawPath(crownPath, color = Color(0xFFFFD54F))
    if (isDecorActive) {
        drawCircle(Color(0xFFFF1744), radius = 4.5f, center = Offset(crownX, throneTop - 18f))
        drawCircle(Color(0xFF00E676), radius = 3.5f, center = Offset(crownX - 18f, throneTop - 14f))
        drawCircle(Color(0xFF00E676), radius = 3.5f, center = Offset(crownX + 18f, throneTop - 14f))
    }
    // Plush velvet seat cushion & golden legs
    drawRoundRect(Color(0xFFAB47BC), Offset(throneLeft - 4f, throneTop + throneH * 0.58f), Size(throneW + 8f, throneH * 0.30f), CornerRadius(12f, 12f))
    drawLine(Color(0xFFFFB300), Offset(throneLeft + 8f, floorTop - 14f), Offset(throneLeft + 8f, floorTop + 4f), strokeWidth = 6f, cap = StrokeCap.Round)
    drawLine(Color(0xFFFFB300), Offset(throneLeft + throneW - 8f, floorTop - 14f), Offset(throneLeft + throneW - 8f, floorTop + 4f), strokeWidth = 6f, cap = StrokeCap.Round)

    // 6. Checkered Marble Palace Floor + Royal Velvet Carpet Runner with Golden Corner Tassels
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
    val postLeft = treeCenterX - 18f
    val postWidth = 36f
    drawRoundRect(
        color = sisalColor,
        topLeft = Offset(postLeft, topPlatformY),
        size = Size(postWidth, baseBottomY - topPlatformY),
        cornerRadius = CornerRadius(8f, 8f)
    )
    // Horizontal/diagonal sisal rope texture lines
    var ry = topPlatformY + 12f
    while (ry < baseBottomY - 12f) {
        drawLine(
            color = sisalRopeLine,
            start = Offset(postLeft + 2f, ry),
            end = Offset(postLeft + postWidth - 2f, ry + 5f),
            strokeWidth = 3f
        )
        ry += 11f
    }

    // 2. Plush Base Platform
    drawRoundRect(
        color = propColor,
        topLeft = Offset(treeCenterX - 68f, baseBottomY - 22f),
        size = Size(136f, 26f),
        cornerRadius = CornerRadius(12f, 12f)
    )

    // 3. Mid-Tier Stepping Perch
    drawRoundRect(
        color = propColor,
        topLeft = Offset(treeCenterX - 52f, midPlatformY),
        size = Size(112f, 22f),
        cornerRadius = CornerRadius(11f, 11f)
    )

    // 4. Top Lookout Cozy Bed Perch with raised rim
    drawRoundRect(
        color = propColor,
        topLeft = Offset(treeCenterX - 62f, topPlatformY - 16f),
        size = Size(124f, 30f),
        cornerRadius = CornerRadius(14f, 14f)
    )
    drawRoundRect(
        color = Color.White.copy(alpha = 0.45f),
        topLeft = Offset(treeCenterX - 52f, topPlatformY - 10f),
        size = Size(104f, 14f),
        cornerRadius = CornerRadius(8f, 8f)
    )

    // 5. Dangling Yarn Pom-Pom Toy hanging from top platform
    val stringStart = Offset(treeCenterX + 52f, topPlatformY + 12f)
    val pomCenter = Offset(treeCenterX + 56f + pomSwing, topPlatformY + 72f)
    drawLine(
        color = Color(0xFF5D4037),
        start = stringStart,
        end = pomCenter,
        strokeWidth = 3f
    )
    drawCircle(
        color = propColor,
        radius = 15f,
        center = pomCenter
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.5f),
        radius = 9f,
        center = pomCenter,
        style = Stroke(width = 2.5f)
    )

    // Scratch effects aligned right where the cat's claws meet the sisal post!
    if (showScratchMarks) {
        val sparkY = midPlatformY + 26f + sin(scratchProgress * PI.toFloat() * 14f) * 16f
        for (i in 0..2) {
            drawLine(
                color = Color(0xFFFFF59D),
                start = Offset(treeCenterX + 18f, sparkY + i * 10f),
                end = Offset(treeCenterX + 36f, sparkY + i * 10f - 8f),
                strokeWidth = 4f,
                cap = StrokeCap.Round
            )
        }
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

private fun DrawScope.drawActivePropBackgroundLayer(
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

    when (action) {
        PetAction.KNEADING -> {
            // Plush kneading cushion aligned right under the cat's front paws on the floor!
            drawRoundRect(
                color = propColor.copy(alpha = 0.90f),
                topLeft = Offset(w * 0.35f, catPawsY - 26f),
                size = Size(w * 0.30f, 38f),
                cornerRadius = CornerRadius(19f, 19f)
            )
            drawRoundRect(
                color = Color.White.copy(alpha = 0.35f),
                topLeft = Offset(w * 0.38f, catPawsY - 20f),
                size = Size(w * 0.24f, 18f),
                cornerRadius = CornerRadius(9f, 9f)
            )
        }

        PetAction.TOILET_BREAK -> {
            // Back tray & granular sandy litter bed aligned with the cat's sitting position on the floor!
            val boxW = w * 0.34f
            val boxH = 56f
            val boxLeft = (w - boxW) / 2f
            val boxTop = catPawsY - 40f
            drawRoundRect(
                color = Color(0xFFBCAAA4),
                topLeft = Offset(boxLeft, boxTop),
                size = Size(boxW, boxH),
                cornerRadius = CornerRadius(16f, 16f)
            )
            drawRoundRect(
                color = Color(0xFFEFEBE9),
                topLeft = Offset(boxLeft + 8f, boxTop + 8f),
                size = Size(boxW - 16f, boxH - 18f),
                cornerRadius = CornerRadius(12f, 12f)
            )
        }

        PetAction.SHOWER_BREAK -> {
            // Back basin of the porcelain bathtub behind the cat + warm shower steam clouds & background water curtain
            val tubW = w * 0.44f
            val tubH = 84f
            val tubLeft = (w - tubW) / 2f
            val tubTop = catPawsY - 64f
            // Soft rising warm shower steam puffs behind the cat
            for (s in -1..1) {
                val steamX = w * 0.50f + s * 46f + sin(p * PI.toFloat() * 4f + s) * 8f
                val steamY = tubTop - 40f - ((p * 180f + (s + 1) * 35f) % 90f)
                drawCircle(
                    color = Color.White.copy(alpha = 0.32f),
                    radius = 24f,
                    center = Offset(steamX, steamY)
                )
            }
            // Background continuous translucent water spray cone from showerhead (y = 36f) all the way to the cat & tub!
            if (p < 0.85f) {
                val headX = w * 0.50f
                val sprayCone = Path().apply {
                    moveTo(headX - 34f, 36f)
                    lineTo(headX + 34f, 36f)
                    lineTo(headX + 58f, tubTop + 18f)
                    lineTo(headX - 58f, tubTop + 18f)
                    close()
                }
                drawPath(sprayCone, color = Color(0xFFB3E5FC).copy(alpha = 0.24f))
            }
            drawRoundRect(
                color = Color(0xFFE1F5FE),
                topLeft = Offset(tubLeft, tubTop),
                size = Size(tubW, tubH),
                cornerRadius = CornerRadius(32f, 32f)
            )
        }

        PetAction.CARDBOARD_BOX -> {
            // Back wall & open top flaps of the Cardboard Box Train behind the cat!
            val trainCenterX = w * (0.50f + boxTrainXFraction)
            val boxW = 165f
            val boxH = 86f
            val boxLeft = trainCenterX - boxW / 2f
            val boxTop = catPawsY - 68f
            drawRoundRect(
                color = Color(0xFFB8864B),
                topLeft = Offset(boxLeft, boxTop - 10f),
                size = Size(boxW, boxH),
                cornerRadius = CornerRadius(10f, 10f)
            )
        }

        PetAction.KNOCK_WATER_CUP -> {
            // If prop 2 (Right Side Table) is chosen, draw a cozy wooden side table ledge for the cup & cat!
            if (waterCupPropIndex == 2) {
                val ledgeX = w * 0.72f
                val ledgeY = h * 0.61f
                drawRoundRect(
                    color = Color(0xFF8D6E63),
                    topLeft = Offset(ledgeX - 48f, ledgeY),
                    size = Size(96f, 14f),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                drawLine(Color(0xFF5D4037), Offset(ledgeX - 34f, ledgeY + 14f), Offset(ledgeX - 34f, floorTop + 18f), strokeWidth = 6f)
                drawLine(Color(0xFF5D4037), Offset(ledgeX + 34f, ledgeY + 14f), Offset(ledgeX + 34f, floorTop + 18f), strokeWidth = 6f)
            }
        }

        else -> Unit
    }
}

private fun DrawScope.drawActivePropForegroundLayer(
    action: PetAction?,
    progress: Float,
    w: Float,
    h: Float,
    floorTop: Float,
    propColor: Color,
    cameraPanFraction: Float,
    boxTrainXFraction: Float,
    boxTrainDirection: Float,
    waterCupPropIndex: Int
) {
    val p = progress
    val catPawsY = h * 0.86f

    when (action) {
        PetAction.FEED_MILK -> {
            // Aligned Milk Bowl on the floor directly beneath the cat's dipping mouth + pouring milk bottle!
            val bowlX = w * 0.50f
            val bowlY = catPawsY + 4f
            val milkLevel = (1f - p * 0.65f).coerceIn(0.25f, 1f)
            // Ceramic Milk Bowl body
            drawRoundRect(
                color = propColor,
                topLeft = Offset(bowlX - 56f, bowlY - 14f),
                size = Size(112f, 32f),
                cornerRadius = CornerRadius(14f, 14f)
            )
            // Bowl top opening & creamy milk surface
            drawOval(
                color = Color(0xFFECEFF1),
                topLeft = Offset(bowlX - 52f, bowlY - 22f),
                size = Size(104f, 20f)
            )
            drawOval(
                color = Color(0xFFFFFDE7),
                topLeft = Offset(bowlX - 46f * milkLevel, bowlY - 19f),
                size = Size(92f * milkLevel, 15f * milkLevel)
            )
            // Tilted Milk Bottle pouring warm milk into the aligned bowl during the first half
            if (p < 0.65f) {
                val bottleX = bowlX + 68f
                val bottleY = bowlY - 76f + sin(p * PI.toFloat() * 4f) * 4f
                drawLine(
                    color = Color(0xFFFFFDE7),
                    start = Offset(bottleX - 10f, bottleY + 26f),
                    end = Offset(bowlX + 12f, bowlY - 12f),
                    strokeWidth = 6f,
                    cap = StrokeCap.Round
                )
                withTransform({
                    rotate(degrees = -42f, pivot = Offset(bottleX, bottleY + 24f))
                }) {
                    drawRoundRect(Color.White, Offset(bottleX - 18f, bottleY), Size(36f, 62f), CornerRadius(10f, 10f))
                    drawRoundRect(Color(0xFF90CAF9), Offset(bottleX - 18f, bottleY), Size(36f, 62f), CornerRadius(10f, 10f), style = Stroke(width = 3.5f))
                    drawCircle(Color(0xFFF48FB1), radius = 8f, center = Offset(bottleX, bottleY - 6f))
                }
            }
        }

        PetAction.FEED_FISH -> {
            // Aligned Fish Bowl / Dish on the floor directly beneath the cat's dipping mouth!
            val bowlX = w * 0.50f
            val bowlY = catPawsY + 4f
            val fishScale = (1f - p * 0.68f).coerceAtLeast(0.24f)
            // Ceramic Fish Dish
            drawRoundRect(
                color = propColor,
                topLeft = Offset(bowlX - 60f, bowlY - 14f),
                size = Size(120f, 32f),
                cornerRadius = CornerRadius(14f, 14f)
            )
            drawOval(
                color = Color(0xFFFFF8E1),
                topLeft = Offset(bowlX - 56f, bowlY - 22f),
                size = Size(112f, 20f)
            )
            // Fresh Fish sitting right inside the bowl as the cat chomps it!
            val fishY = bowlY - 14f
            drawOval(
                color = Color(0xFF29B6F6),
                topLeft = Offset(bowlX - 38f * fishScale, fishY - 15f * fishScale),
                size = Size(72f * fishScale, 30f * fishScale)
            )
            val tailPath = Path().apply {
                moveTo(bowlX + 30f * fishScale, fishY)
                lineTo(bowlX + 50f * fishScale, fishY - 15f * fishScale)
                lineTo(bowlX + 50f * fishScale, fishY + 15f * fishScale)
                close()
            }
            drawPath(tailPath, color = Color(0xFF0288D1))
            drawCircle(Color.White, radius = 3f * fishScale, center = Offset(bowlX - 20f * fishScale, fishY - 3f * fishScale))
        }

        PetAction.TOILET_BREAK -> {
            // Aligned front rim of the Toilet Litter Box & scoop in front of the cat's lower paws!
            val boxW = w * 0.34f
            val boxLeft = (w - boxW) / 2f
            val rimTop = catPawsY - 14f
            drawRoundRect(
                color = Color(0xFFD7CCC8),
                topLeft = Offset(boxLeft, rimTop),
                size = Size(boxW, 30f),
                cornerRadius = CornerRadius(14f, 14f)
            )
            drawRoundRect(
                color = propColor,
                topLeft = Offset(boxLeft - 6f, rimTop - 4f),
                size = Size(boxW + 12f, 16f),
                cornerRadius = CornerRadius(8f, 8f)
            )
            // Little litter scoop resting beside the toilet box
            drawRoundRect(
                color = propColor,
                topLeft = Offset(boxLeft + boxW + 14f, rimTop + 4f),
                size = Size(24f, 16f),
                cornerRadius = CornerRadius(5f, 5f)
            )
            drawLine(
                color = propColor,
                start = Offset(boxLeft + boxW + 26f, rimTop + 4f),
                end = Offset(boxLeft + boxW + 34f, rimTop - 16f),
                strokeWidth = 5f,
                cap = StrokeCap.Round
            )
        }

        PetAction.SHOWER_BREAK -> {
            // Porcelain Clawfoot Bathtub front body & rim around the cat + Overhead Showerhead & Realistic Water Reaching Cat!
            val tubW = w * 0.44f
            val tubH = 68f
            val tubLeft = (w - tubW) / 2f
            val tubTop = catPawsY - 36f
            // Bathtub porcelain front basin
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(tubLeft, tubTop),
                size = Size(tubW, tubH),
                cornerRadius = CornerRadius(28f, 28f)
            )
            drawRoundRect(
                color = Color(0xFFB3E5FC),
                topLeft = Offset(tubLeft, tubTop),
                size = Size(tubW, tubH),
                cornerRadius = CornerRadius(28f, 28f),
                style = Stroke(width = 3.5f)
            )
            // Rolled Bathtub Rim
            drawRoundRect(
                color = Color(0xFFF5F5F5),
                topLeft = Offset(tubLeft - 10f, tubTop - 8f),
                size = Size(tubW + 20f, 18f),
                cornerRadius = CornerRadius(9f, 9f)
            )
            // Golden Claw Feet under the bathtub
            drawOval(Color(0xFFFFB300), Offset(tubLeft + 16f, tubTop + tubH - 4f), Size(22f, 12f))
            drawOval(Color(0xFFFFB300), Offset(tubLeft + tubW - 38f, tubTop + tubH - 4f), Size(22f, 12f))

            // Chrome Shower Pipe & Showerhead mounted above the bathtub
            val headX = w * 0.50f
            val nozzleBottomY = 36f
            drawLine(Color(0xFF90A4AE), Offset(tubLeft + 10f, tubTop - 8f), Offset(tubLeft + 10f, 18f), strokeWidth = 7f, cap = StrokeCap.Round)
            drawLine(Color(0xFF90A4AE), Offset(tubLeft + 10f, 18f), Offset(headX, 18f), strokeWidth = 7f, cap = StrokeCap.Round)
            drawRoundRect(
                color = Color(0xFF90A4AE),
                topLeft = Offset(headX - 44f, 14f),
                size = Size(88f, 22f),
                cornerRadius = CornerRadius(11f, 11f)
            )
            // Nozzle plate holes
            for (n in -4..4) {
                drawCircle(Color(0xFF546E7A), radius = 2f, center = Offset(headX + n * 8f, nozzleBottomY - 2f))
            }

            // Realistic multi-layered warm shower streams & droplets reaching ALL THE WAY down to the cat & bathtub!
            val targetWaterBottomY = tubTop + 12f // Reaches right onto the cat inside the bathtub
            val totalFallHeight = (targetWaterBottomY - nozzleBottomY).coerceAtLeast(120f)
            if (p < 0.85f) {
                for (i in -4..4) {
                    val topX = headX + i * 8f
                    val bottomX = headX + i * 13.5f
                    // Continuous fine water ray from showerhead all the way to the cat in the tub
                    drawLine(
                        color = Color(0xFF81D4FA).copy(alpha = 0.42f),
                        start = Offset(topX, nozzleBottomY),
                        end = Offset(bottomX, targetWaterBottomY),
                        strokeWidth = 2.5f,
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
                            strokeWidth = 3.6f,
                            cap = StrokeCap.Round
                        )
                    }
                    // Splash droplets bouncing right off the cat's head/fur and tub water surface!
                    val splashPhase = ((p * 7f + i * 0.19f) % 1f)
                    val splashX = bottomX + sin(splashPhase * PI.toFloat() * 2f + i) * 9f
                    val splashY = targetWaterBottomY - 22f - sin(splashPhase * PI.toFloat()) * 18f
                    drawCircle(
                        color = Color(0xFFB3E5FC).copy(alpha = 0.85f),
                        radius = 3.2f,
                        center = Offset(splashX, splashY)
                    )
                }
            }

            // Fluffy soap foam along the top of the bathtub + floating iridescent bubbles
            for (f in 0..7) {
                val fx = tubLeft + 16f + f * ((tubW - 32f) / 7f)
                drawCircle(Color.White, radius = 15f + (f % 2) * 4f, center = Offset(fx, tubTop - 10f))
            }
            for (b in 0..8) {
                val angle = (b * 40f + p * 360f) * (PI.toFloat() / 180f)
                val radius = 48f + (b % 3) * 22f
                val bx = w * 0.50f + cos(angle) * radius
                val by = (catPawsY - 58f) + sin(angle) * (radius * 0.55f)
                drawCircle(Color.White.copy(alpha = 0.85f), radius = 12f + (b % 3) * 5f, center = Offset(bx, by))
                drawCircle(Color(0xFF81D4FA), radius = 12f + (b % 3) * 5f, center = Offset(bx, by), style = Stroke(width = 2f))
            }
        }

        PetAction.CARDBOARD_BOX -> {
            // Cardboard Box Train on wheels + Rope starting at the box hitch knot and ending in the user's hand!
            val trainCenterX = w * (0.50f + boxTrainXFraction)
            val boxW = 165f
            val boxH = 74f
            val boxLeft = trainCenterX - boxW / 2f
            val boxTop = catPawsY - 52f
            val dir = if (boxTrainDirection >= 0f) 1f else -1f

            // Cardboard Box Train Car front panel
            drawRoundRect(
                color = Color(0xFFD7A86E),
                topLeft = Offset(boxLeft, boxTop),
                size = Size(boxW, boxH),
                cornerRadius = CornerRadius(12f, 12f)
            )
            // Top folded cardboard rim & decorative train stripe
            drawRoundRect(
                color = Color(0xFFB8864B),
                topLeft = Offset(boxLeft - 4f, boxTop),
                size = Size(boxW + 8f, 16f),
                cornerRadius = CornerRadius(8f, 8f)
            )
            drawRect(
                color = propColor,
                topLeft = Offset(boxLeft + 6f, boxTop + 28f),
                size = Size(boxW - 12f, 14f)
            )
            // Little cardboard train smokestack on the front end of the box train
            val stackX = if (dir > 0f) boxLeft + boxW - 26f else boxLeft + 10f
            drawRoundRect(
                color = Color(0xFF8D6E63),
                topLeft = Offset(stackX, boxTop - 22f),
                size = Size(16f, 24f),
                cornerRadius = CornerRadius(4f, 4f)
            )
            // Cardboard/Wooden Train Wheels with rotating spokes
            val wheelRadius = 18f
            val wheelY = boxTop + boxH - 2f
            val wheelXs = listOf(boxLeft + 34f, boxLeft + boxW - 34f)
            val wheelAngle = boxTrainXFraction * 18f + p * 6f
            wheelXs.forEach { wx ->
                drawCircle(Color(0xFF4E342E), radius = wheelRadius, center = Offset(wx, wheelY))
                drawCircle(Color(0xFFFFD54F), radius = wheelRadius - 4f, center = Offset(wx, wheelY), style = Stroke(width = 3f))
                drawLine(
                    color = Color(0xFFFFD54F),
                    start = Offset(wx - cos(wheelAngle) * 11f, wheelY - sin(wheelAngle) * 11f),
                    end = Offset(wx + cos(wheelAngle) * 11f, wheelY + sin(wheelAngle) * 11f),
                    strokeWidth = 3f
                )
                drawCircle(Color(0xFFD7A86E), radius = 5f, center = Offset(wx, wheelY))
            }

            // ROPE: Starting with rope knot on the front of the Cardboard Box Train and ending at the rope loop in your Hand!
            val ropeStartX = if (dir > 0f) boxLeft + boxW else boxLeft
            val ropeStartY = boxTop + boxH * 0.52f
            val handX = (ropeStartX + dir * (w * 0.22f)).coerceIn(36f, w - 36f)
            val handY = boxTop + 8f + sin(p * PI.toFloat() * 4f) * 5f

            // Starting Rope Hitch Eyelet & Knot on the Cardboard Box
            drawCircle(Color(0xFF78909C), radius = 7f, center = Offset(ropeStartX, ropeStartY), style = Stroke(width = 3.5f))
            drawCircle(Color(0xFFC89D66), radius = 6.5f, center = Offset(ropeStartX + dir * 4f, ropeStartY))

            // Braided Rope Path from Box Hitch to User's Hand
            val ropePath = Path().apply {
                moveTo(ropeStartX + dir * 4f, ropeStartY)
                quadraticTo(
                    (ropeStartX + handX) / 2f,
                    maxOf(ropeStartY, handY) + 18f,
                    handX - dir * 10f,
                    handY
                )
            }
            drawPath(
                path = ropePath,
                color = Color(0xFF8D6E63),
                style = Stroke(width = 8f, cap = StrokeCap.Round)
            )
            drawPath(
                path = ropePath,
                color = Color(0xFFD7B377),
                style = Stroke(width = 4.5f, cap = StrokeCap.Round)
            )

            // Ending Rope Handle Loop & Knot held by the User's Hand
            val ropeEndX = handX - dir * 10f
            drawCircle(
                color = Color(0xFFD7B377),
                radius = 10f,
                center = Offset(ropeEndX, handY),
                style = Stroke(width = 4.5f)
            )
            drawCircle(Color(0xFF8D6E63), radius = 5.5f, center = Offset(ropeEndX, handY))

            // User's Pulling Hand gripping the end of the rope
            drawRoundRect(
                color = Color(0xFFFFCCBC),
                topLeft = Offset(handX - 18f, handY - 16f),
                size = Size(36f, 30f),
                cornerRadius = CornerRadius(12f, 12f)
            )
            drawRoundRect(
                color = Color(0xFFD78A76),
                topLeft = Offset(handX - 18f, handY - 16f),
                size = Size(36f, 30f),
                cornerRadius = CornerRadius(12f, 12f),
                style = Stroke(width = 2.5f)
            )
            // Curled fingers gripping the rope handle
            for (f in -1..1) {
                drawRoundRect(
                    color = Color(0xFFFFAB91),
                    topLeft = Offset(handX - 6f + f * 7f, handY - 6f),
                    size = Size(6f, 14f),
                    cornerRadius = CornerRadius(3f, 3f)
                )
            }
        }

        PetAction.KNOCK_WATER_CUP -> {
            // A Cup of Water spawns on the random prop; the cat swats it down, it spills, and the water dries fast!
            val surfaceX = when (waterCupPropIndex) {
                0 -> w * 0.25f // Left Cat Tree Mid-Perch edge
                1 -> w * 0.59f // Center Furniture edge
                else -> w * 0.77f // Right Side Table edge
            }
            val surfaceY = when (waterCupPropIndex) {
                0 -> h * 0.52f
                1 -> h * 0.59f
                else -> h * 0.61f
            }
            val floorLandingX = (surfaceX + 36f).coerceAtMost(w - 42f)
            val floorLandingY = catPawsY + 6f

            val cupCenterX: Float
            val cupCenterY: Float
            val cupRotationDeg: Float
            val waterInsideCup: Float

            when {
                p < 0.28f -> {
                    // Phase 1: Cup sits upright on the prop full of water
                    cupCenterX = surfaceX
                    cupCenterY = surfaceY - 18f
                    cupRotationDeg = 0f
                    waterInsideCup = 1f
                }
                p < 0.44f -> {
                    // Phase 2: Cat swats the cup with its paw; cup tips over the edge of the prop!
                    val tipT = (p - 0.28f) / 0.16f
                    cupCenterX = surfaceX + tipT * 18f
                    cupCenterY = surfaceY - 14f + tipT * 10f
                    cupRotationDeg = tipT * 92f
                    waterInsideCup = (1f - tipT * 0.6f).coerceAtLeast(0.2f)
                }
                p < 0.62f -> {
                    // Phase 3: Cup tumbles down to the floor and spills its water!
                    val fallT = (p - 0.44f) / 0.18f
                    cupCenterX = surfaceX + 18f + fallT * (floorLandingX - (surfaceX + 18f))
                    cupCenterY = (surfaceY - 4f) + (fallT * fallT) * (floorLandingY - (surfaceY - 4f))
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
                    val puddleW = 115f * puddleScale
                    val puddleH = 28f * puddleScale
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
                        val wx = floorLandingX + 18f + wisp * 20f
                        val wy = floorLandingY - 12f - evapProgress * 32f
                        drawLine(
                            color = Color(0xFF81D4FA).copy(alpha = (1f - evapProgress).coerceIn(0f, 0.8f)),
                            start = Offset(wx, wy + 12f),
                            end = Offset(wx + sin(p * 20f + wisp) * 5f, wy),
                            strokeWidth = 2.5f,
                            cap = StrokeCap.Round
                        )
                    }
                }
            }

            // Falling water stream while cup is tipping/falling (p in 0.34..0.62)
            if (p in 0.34f..0.62f) {
                drawLine(
                    color = Color(0xFF4FC3F7).copy(alpha = 0.78f),
                    start = Offset(cupCenterX + 10f, cupCenterY),
                    end = Offset(floorLandingX + 10f, floorLandingY),
                    strokeWidth = 6f,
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
                    topLeft = Offset(cupCenterX - 14f, cupCenterY - 18f),
                    size = Size(28f, 36f),
                    cornerRadius = CornerRadius(5f, 5f)
                )
                // Blue water inside the cup before it finishes spilling
                if (waterInsideCup > 0.05f) {
                    val waterH = 26f * waterInsideCup
                    drawRoundRect(
                        color = Color(0xFF29B6F6).copy(alpha = 0.85f),
                        topLeft = Offset(cupCenterX - 11f, cupCenterY + 15f - waterH),
                        size = Size(22f, waterH),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                }
                // Glass cup rim & outline
                drawRoundRect(
                    color = Color(0xFF81D4FA),
                    topLeft = Offset(cupCenterX - 14f, cupCenterY - 18f),
                    size = Size(28f, 36f),
                    cornerRadius = CornerRadius(5f, 5f),
                    style = Stroke(width = 3f)
                )
            }
        }

        PetAction.CHASE_LASER -> {
            val laserX = w * 0.5f + sin(p * PI.toFloat() * 4f) * (w * 0.28f)
            val laserY = catPawsY - 8f + cos(p * PI.toFloat() * 6f) * 18f
            drawCircle(
                color = Color(0xFFFF1744).copy(alpha = 0.35f),
                radius = 18f,
                center = Offset(laserX, laserY)
            )
            drawCircle(
                color = Color(0xFFFF1744),
                radius = 8f,
                center = Offset(laserX, laserY)
            )
        }

        PetAction.FEATHER_WAND -> {
            val leap = abs(sin(p * PI.toFloat() * 2f))
            val isBiting = leap > 0.40f
            val tugY = if (isBiting) 16f * abs(sin(p * PI.toFloat() * 8f)) else 0f
            val featherX = w * 0.5f + sin(p * PI.toFloat() * 4f) * 45f
            val featherY = h * 0.32f + cos(p * PI.toFloat() * 4f) * 18f + tugY

            // Wand handle and flexible string pulling down when cat bites!
            drawLine(
                color = Color(0xFF8D6E63),
                start = Offset(w * 0.75f, 0f),
                end = Offset(featherX, featherY),
                strokeWidth = if (isBiting) 4.5f else 3f
            )
            // Fluffy feather being played with and bitten
            drawOval(
                color = propColor,
                topLeft = Offset(featherX - 14f, featherY),
                size = Size(28f, 48f)
            )
            // Secondary colored fluff tips
            drawOval(
                color = Color.White.copy(alpha = 0.85f),
                topLeft = Offset(featherX - 8f, featherY + 14f),
                size = Size(16f, 26f)
            )
            if (isBiting) {
                // Playful chomp sparkles around the cat's mouth and feather tip!
                for (s in -1..1) {
                    drawCircle(
                        color = Color(0xFFFFD54F),
                        radius = 4f,
                        center = Offset(featherX + s * 14f, featherY + 44f)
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
            val shadowY = catPawsY - 4f + cos(shadowAngle) * 16f

            // Shadow ellipse on rug
            drawOval(
                color = Color(0xFF263238).copy(alpha = 0.45f),
                topLeft = Offset(shadowX - 34f, shadowY - 14f),
                size = Size(68f, 28f)
            )
            // Cute shadow ears poking up
            val earPath = Path().apply {
                moveTo(shadowX - 18f, shadowY - 10f)
                lineTo(shadowX - 26f, shadowY - 24f)
                lineTo(shadowX - 10f, shadowY - 12f)
                close()
                moveTo(shadowX + 10f, shadowY - 12f)
                lineTo(shadowX + 26f, shadowY - 24f)
                lineTo(shadowX + 18f, shadowY - 10f)
                close()
            }
            drawPath(earPath, color = Color(0xFF263238).copy(alpha = 0.45f))

            // Swiping paw dust ripples when cat pounces on shadow
            if (p in 0.22f..0.82f) {
                val pawSwipePhase = (p * 10f) % 1f
                drawCircle(
                    color = Color.White.copy(alpha = 0.55f * (1f - pawSwipePhase)),
                    radius = 12f + pawSwipePhase * 22f,
                    center = Offset(shadowX, shadowY),
                    style = Stroke(width = 2.5f)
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

        else -> Unit
    }
}

@Composable
private fun CatCustomizationDialog(
    primaryColor: Color,
    secondaryColor: Color,
    eyeColor: Color,
    propColor: Color,
    selectedRoom: HouseRoom,
    pawCoins: Int,
    unlockedIds: Set<String>,
    onUnlockItem: (String, Int) -> Boolean,
    onSelectCatProfile: (CatProfile) -> Unit,
    onSelectPrimaryColor: (Color) -> Unit,
    onSelectSecondaryColor: (Color) -> Unit,
    onSelectPropColor: (Color) -> Unit,
    onSelectRoom: (HouseRoom) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("🐱 Cats", "🏡 Rooms", "🧶 Props")

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp)),
            shape = RoundedCornerShape(28.dp),
            color = CatCream
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Settings & Studio",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = CatBrownText
                    )
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFFFF8E1)
                    ) {
                        Text(
                            text = "🐾 $pawCoins",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                            color = CatBrownText,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Live Preview of the Articulated Cat with Cat-Type-Specific Pattern & Coat (uncropped & centered)
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = selectedRoom.wallColor,
                    modifier = Modifier
                        .size(116.dp)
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
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    tabs.forEachIndexed { index, title ->
                        val active = selectedTab == index
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { selectedTab = index },
                            shape = RoundedCornerShape(16.dp),
                            color = if (active) CatOrange else CatSurface
                        ) {
                            Text(
                                text = title,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (active) Color.White else CatBrownText,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                when (selectedTab) {
                    0 -> {
                        Text(
                            text = "Pick Cat Type (Pattern color is chosen automatically per cat type)",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = CatBrownText.copy(alpha = 0.8f),
                            modifier = Modifier
                                .align(Alignment.Start)
                                .padding(bottom = 6.dp)
                        )
                        // Pick Between Cats
                        CatCustomizationCatalog.catProfiles.forEach { profile ->
                            val isUnlocked = profile.costCoins == 0 || unlockedIds.contains(profile.id)
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable {
                                        if (isUnlocked) {
                                            onSelectCatProfile(profile)
                                        } else if (onUnlockItem(profile.id, profile.costCoins)) {
                                            CatSoundEngine.playUnlockChime()
                                            onSelectCatProfile(profile)
                                        }
                                    },
                                shape = RoundedCornerShape(16.dp),
                                color = CatSurface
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
                                            .background(Color.White.copy(alpha = 0.65f))
                                            .padding(4.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        RealisticCatView(
                                            primaryColor = profile.defaultPrimary,
                                            secondaryColor = profile.defaultSecondary,
                                            eyeColor = profile.eyeColor,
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
                                            text = profile.subtitle,
                                            fontSize = 12.sp,
                                            color = CatBrownText.copy(alpha = 0.75f)
                                        )
                                    }
                                    Text(
                                        text = if (isUnlocked) "Select" else "🔓 🐾${profile.costCoins}",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = CatOrangeDark
                                    )
                                }
                            }
                        }
                    }

                    1 -> {
                        // Pick Between House Rooms
                        HouseRoom.entries.forEach { room ->
                            val isUnlocked = room.costCoins == 0 || unlockedIds.contains(room.id)
                            val isSelected = selectedRoom == room
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .border(
                                        width = if (isSelected) 2.dp else 0.dp,
                                        color = if (isSelected) CatOrange else Color.Transparent,
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    .clickable {
                                        if (isUnlocked) {
                                            onSelectRoom(room)
                                        } else if (onUnlockItem(room.id, room.costCoins)) {
                                            CatSoundEngine.playUnlockChime()
                                            onSelectRoom(room)
                                        }
                                    },
                                shape = RoundedCornerShape(16.dp),
                                color = CatSurface
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = room.emoji, fontSize = 26.sp)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = room.title,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = CatBrownText
                                        )
                                        Text(
                                            text = room.subtitle,
                                            fontSize = 12.sp,
                                            color = CatBrownText.copy(alpha = 0.75f)
                                        )
                                    }
                                    Text(
                                        text = when {
                                            isSelected -> "✓ Active"
                                            isUnlocked -> "Enter"
                                            else -> "🔓 🐾${room.costCoins}"
                                        },
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = CatOrangeDark
                                    )
                                }
                            }
                        }
                    }

                    2 -> {
                        // Prop Color Selector (Woolen Ball, Cat Tree, Cushion, Feather)
                        Text(
                            text = "Woolen Ball & Cat Tree Color",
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
                                    onSelectPropColor(swatch.color)
                                } else if (onUnlockItem(swatch.id, swatch.costCoins)) {
                                    CatSoundEngine.playUnlockChime()
                                    onSelectPropColor(swatch.color)
                                }
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = CatOrange),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Done Playing in Studio!",
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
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
                            width = if (isSelected) 3.5.dp else 1.5.dp,
                            color = if (isSelected) CatBrownText else Color.Gray.copy(alpha = 0.4f),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isSelected) {
                        Text(text = "✓", color = Color.White, fontWeight = FontWeight.ExtraBold)
                    } else if (!isUnlocked) {
                        Text(text = "🔒", fontSize = 14.sp)
                    }
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = if (isUnlocked) swatch.name.substringBefore(" ") else "🐾${swatch.costCoins}",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CatBrownText
                )
            }
        }
    }
}

@Composable
private fun RoundTopMenuButton(
    iconText: String,
    label: String,
    backgroundColor: Color,
    borderColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .border(2.dp, borderColor, CircleShape)
                .clickable(role = Role.Button, onClick = onClick),
            shape = CircleShape,
            color = backgroundColor,
            shadowElevation = 3.dp
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = iconText,
                    fontSize = 20.sp
                )
            }
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = CatBrownText
        )
    }
}

@Composable
private fun MiniStatBar(
    label: String,
    value: Float,
    modifier: Modifier = Modifier
) {
    val clamped = value.coerceIn(0f, 1f)
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            color = CatBrownText
        )
        Spacer(modifier = Modifier.height(3.dp))
        // Single continuous rounded bar (replaces Material 3's split 2-segment LinearProgressIndicator)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color.White)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(clamped)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(4.dp))
                    .background(CatOrange)
            )
        }
    }
}

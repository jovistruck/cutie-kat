package com.example.catgames

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

enum class CatEyeState {
    NORMAL,
    HAPPY_CLOSED,
    WIDE_PLAYFUL,
    SLEEPY,
    BLIND_CRAZY_ZOOMIES
}

/**
 * 10 expressive feline tail poses selected dynamically by activity, mood & curiosity.
 * All geometries are strictly clamped inside the 200x200 virtual canvas (12f..188f) to prevent clipping.
 */
enum class CatTailPose {
    RELAXED,           // Calm low S-curve gently swaying
    STRAIGHT_UP,       // Proud upright flagpole greeting tail
    CURIOUS_QUESTION,  // Tall upright tail with a cute curved "?" tip
    CURLED,            // Graceful looping spiral curl beside flank
    SWISHING,          // Lively playful side-to-side sweeping arc
    WRAPPED,           // Polite tail wrapped snugly around paws & flank
    SLEEPING,          // Soft tucked crescent resting against curled body
    EXCITED_PUFF,      // Fluffy puffed-up quivering happy tail
    LOW_STALK,         // Low horizontal hunting tail with tense tip twitch
    PLAYFUL_WHIP       // Energetic bouncy whipping arc for zoomies & tail chase
}

/**
 * Distinct sitting and resting silhouettes for richer body language.
 */
enum class CatSitStyle {
    STANDARD_SIT,      // Alert classic kitty sit
    CAT_LOAF,          // Cozy tucked-paws "bread loaf" silhouette
    SIDE_LEAN,         // Relaxed hip lean with gently resting paw
    TALL_WATCH         // Poised tall attentive watch posture
}

/**
 * 8 distinct feline movement patterns so Furrballs never moves the exact same way twice.
 */
enum class CatMovementPattern(val label: String) {
    SLOW_WANDER("Slow Wandering"),
    QUICK_BURST("Quick Burst"),
    STOP_AND_LOOK("Stop & Look Around"),
    CIRCLE_OBJECT("Circle Object"),
    PACE_BACK_AND_FORTH("Pace Back & Forth"),
    STRETCH_BEFORE_MOVING("Stretch Before Moving"),
    SUDDEN_DIRECTION_CHANGE("Sudden Direction Change"),
    SIT_BRIEFLY_THEN_CONTINUE("Sit Briefly & Continue")
}

/**
 * Full anatomical articulation state for our flexible, realistic procedural cat.
 */
data class CatArticulationPose(
    val offsetXDp: Float = 0f,
    val offsetYDp: Float = 0f,
    val bodyRotationDeg: Float = 0f,
    val scaleX: Float = 1f,
    val scaleY: Float = 1f,
    val spineArch: Float = 0f,          // -1f (crouch) to +1f (arched back)
    val bodyStretch: Float = 0f,        // -0.25f (curled) to +0.35f (leaping stretch)
    val headTiltDeg: Float = 0f,        // Independent head tilt
    val headDipY: Float = 0f,           // Positive dips head down (biting wool ball / eating)
    val headReachX: Float = 0f,         // Reaches head forward/sideways
    val earTwitchDeg: Float = 0f,
    val leftEarTiltDeg: Float = 0f,     // Independent curious/expressive left ear tilt
    val rightEarTiltDeg: Float = 0f,    // Independent curious/expressive right ear tilt
    val frontLeftLegDeg: Float = 0f,
    val frontRightLegDeg: Float = 0f,
    val backLeftLegDeg: Float = 0f,
    val backRightLegDeg: Float = 0f,
    val frontLeftPawLift: Float = 0f,   // 0f..1f lifts paw toward face/ball
    val frontRightPawLift: Float = 0f,  // 0f..1f lifts right paw to roll wool ball / knead
    val tailPhase: Float = 0f,
    val tailExcitement: Float = 1f,
    val tailTuck: Float = 0f,           // 0f (upright expressive tail) to 1f (curled close to body when hiding)
    val tailTipCurl: Float = 0f,        // -1f..+1f happy question-mark curl at tail tip
    val tailPose: CatTailPose = CatTailPose.RELAXED,
    val tailPuff: Float = 0f,           // 0f..1f fluffy extra tail thickness when excited
    val sitStyle: CatSitStyle = CatSitStyle.STANDARD_SIT,
    val eyeState: CatEyeState = CatEyeState.NORMAL,
    val pupilOffsetX: Float = 0f,       // -4.5f..+4.5f eye tracking horizontal
    val pupilOffsetY: Float = 0f,       // -3.5f..+3.5f eye tracking vertical
    val crossEyed: Boolean = false,     // Adorable convergent pupils (e.g. blossom landed on nose!)
    val slowBlinkAmount: Float = 0f,    // 0f..1f affectionate "I love you" slow-blink eyelid droop
    val blushIntensity: Float = 0.48f,  // Warm Ghibli rosy cheek blush
    val mouthOpen: Float = 0f,          // 0f..1f opens mouth (meow, bite wool ball, eat, yawn)
    val isYawning: Boolean = false,     // Cute soft sleepy kitty yawn
    val showClaws: Boolean = false,
    val lookingAtScreen: Boolean = false,
    val squashX: Float = 1f,            // Responsive anticipation/follow-through squash-and-stretch width (around paws)
    val squashY: Float = 1f,            // Responsive anticipation/follow-through squash-and-stretch height (around paws)
    val pawWiggle: Float = 0f           // Expressive secondary toe/paw wiggle during play & biscuits
)

/**
 * Smoothly blends two [CatArticulationPose] frames using cubic smooth-step easing so transitions
 * between idle, actions, behaviour chains, and tap interruptions never pop or snap.
 */
fun lerpCatPose(
    from: CatArticulationPose,
    to: CatArticulationPose,
    fraction: Float
): CatArticulationPose {
    val raw = fraction.coerceIn(0f, 1f)
    if (raw >= 0.999f) return to
    if (raw <= 0.001f) return from
    val t = raw * raw * (3f - 2f * raw)
    fun lf(a: Float, b: Float): Float = a + (b - a) * t
    // Normalize rotation difference modulo 360 so ending a 360-deg roll blends smoothly to 0 deg!
    val fromRotMod = ((from.bodyRotationDeg % 360f) + 540f) % 360f - 180f
    val toRotMod = ((to.bodyRotationDeg % 360f) + 540f) % 360f - 180f
    val blendedRot = if (abs(to.bodyRotationDeg - from.bodyRotationDeg) > 200f) {
        lf(fromRotMod, toRotMod)
    } else {
        lf(from.bodyRotationDeg, to.bodyRotationDeg)
    }
    return CatArticulationPose(
        offsetXDp = lf(from.offsetXDp, to.offsetXDp),
        offsetYDp = lf(from.offsetYDp, to.offsetYDp),
        bodyRotationDeg = blendedRot,
        scaleX = lf(from.scaleX, to.scaleX),
        scaleY = lf(from.scaleY, to.scaleY),
        spineArch = lf(from.spineArch, to.spineArch),
        bodyStretch = lf(from.bodyStretch, to.bodyStretch),
        headTiltDeg = lf(from.headTiltDeg, to.headTiltDeg),
        headDipY = lf(from.headDipY, to.headDipY),
        headReachX = lf(from.headReachX, to.headReachX),
        earTwitchDeg = lf(from.earTwitchDeg, to.earTwitchDeg),
        leftEarTiltDeg = lf(from.leftEarTiltDeg, to.leftEarTiltDeg),
        rightEarTiltDeg = lf(from.rightEarTiltDeg, to.rightEarTiltDeg),
        frontLeftLegDeg = lf(from.frontLeftLegDeg, to.frontLeftLegDeg),
        frontRightLegDeg = lf(from.frontRightLegDeg, to.frontRightLegDeg),
        backLeftLegDeg = lf(from.backLeftLegDeg, to.backLeftLegDeg),
        backRightLegDeg = lf(from.backRightLegDeg, to.backRightLegDeg),
        frontLeftPawLift = lf(from.frontLeftPawLift, to.frontLeftPawLift),
        frontRightPawLift = lf(from.frontRightPawLift, to.frontRightPawLift),
        tailPhase = lf(from.tailPhase, to.tailPhase),
        tailExcitement = lf(from.tailExcitement, to.tailExcitement),
        tailTuck = lf(from.tailTuck, to.tailTuck),
        tailTipCurl = lf(from.tailTipCurl, to.tailTipCurl),
        tailPose = if (t < 0.5f) from.tailPose else to.tailPose,
        tailPuff = lf(from.tailPuff, to.tailPuff),
        sitStyle = if (t < 0.5f) from.sitStyle else to.sitStyle,
        eyeState = if (t < 0.45f) from.eyeState else to.eyeState,
        pupilOffsetX = lf(from.pupilOffsetX, to.pupilOffsetX),
        pupilOffsetY = lf(from.pupilOffsetY, to.pupilOffsetY),
        crossEyed = if (t < 0.5f) from.crossEyed else to.crossEyed,
        slowBlinkAmount = lf(from.slowBlinkAmount, to.slowBlinkAmount),
        blushIntensity = lf(from.blushIntensity, to.blushIntensity),
        mouthOpen = lf(from.mouthOpen, to.mouthOpen),
        isYawning = if (t < 0.5f) from.isYawning else to.isYawning,
        showClaws = if (t < 0.5f) from.showClaws else to.showClaws,
        lookingAtScreen = if (t < 0.5f) from.lookingAtScreen else to.lookingAtScreen,
        squashX = lf(from.squashX, to.squashX),
        squashY = lf(from.squashY, to.squashY),
        pawWiggle = lf(from.pawWiggle, to.pawWiggle)
    )
}

/**
 * Computed cubic Bézier control points for the cat's tail inside the 200x200 virtual space.
 * Guaranteed strictly bounded within 12f..188f so the tail NEVER clips off the canvas edge!
 */
internal data class TailCurvePoints(
    val base: Offset,
    val c1: Offset,
    val c2: Offset,
    val tip: Offset,
    val strokeWidth: Float
)

internal fun computeTailCurvePoints(
    pose: CatArticulationPose,
    archY: Float,
    stretchX: Float
): TailCurvePoints {
    val base = Offset(
        x = (136f + stretchX * 0.42f).coerceIn(124f, 148f),
        y = (142f + archY * 0.30f).coerceIn(124f, 158f)
    )
    val exc = pose.tailExcitement.coerceIn(0.2f, 1.8f)
    val wag1 = sin(pose.tailPhase) * 14f * exc
    val wag2 = cos(pose.tailPhase * 1.25f) * 16f * exc
    val tuck = pose.tailTuck.coerceIn(0f, 1f)

    // Raw open-tail control points per distinct TailPose
    val (rawC1, rawC2, rawTip, widthBonus) = when (pose.tailPose) {
        CatTailPose.RELAXED -> listOf(
            Offset(162f + wag1 * 0.55f, 148f),
            Offset(176f - wag1 * 0.40f, 122f + wag2 * 0.25f),
            Offset(170f + wag2 * 0.45f, 96f + wag1 * 0.25f),
            0f
        )
        CatTailPose.STRAIGHT_UP -> listOf(
            Offset(154f + wag1 * 0.25f, 124f),
            Offset(158f + wag2 * 0.20f, 84f),
            Offset(156f + wag1 * 0.22f, 44f),
            0.5f
        )
        CatTailPose.CURIOUS_QUESTION -> listOf(
            Offset(156f + wag1 * 0.30f, 122f),
            Offset(168f + wag1 * 0.25f, 70f),
            Offset(146f + wag2 * 0.25f, 52f),
            0.5f
        )
        CatTailPose.CURLED -> listOf(
            Offset(174f + wag1 * 0.30f, 144f),
            Offset(180f, 96f + wag2 * 0.25f),
            Offset(152f + wag1 * 0.20f, 92f + wag2 * 0.20f),
            0.5f
        )
        CatTailPose.SWISHING -> listOf(
            Offset(166f + wag1 * 0.70f, 146f + wag2 * 0.20f),
            Offset(180f - wag1 * 0.50f, 118f - wag2 * 0.35f),
            Offset(176f + wag2 * 0.65f, 92f + wag1 * 0.45f),
            0f
        )
        CatTailPose.WRAPPED -> listOf(
            Offset(160f, 158f),
            Offset(152f, 174f),
            Offset(124f + wag1 * 0.15f, 172f),
            0f
        )
        CatTailPose.SLEEPING -> listOf(
            Offset(158f, 154f),
            Offset(164f, 168f),
            Offset(142f + wag1 * 0.10f, 166f),
            0f
        )
        CatTailPose.EXCITED_PUFF -> {
            val quiver = sin(pose.tailPhase * 2.4f) * 6f
            listOf(
                Offset(158f + quiver, 120f),
                Offset(166f - quiver, 78f),
                Offset(160f + quiver * 1.2f, 42f),
                4.5f
            )
        }
        CatTailPose.LOW_STALK -> {
            val tipFlick = sin(pose.tailPhase * 2.0f) * 9f
            listOf(
                Offset(162f, 148f),
                Offset(176f, 150f + tipFlick * 0.3f),
                Offset(182f, 142f + tipFlick),
                -0.5f
            )
        }
        CatTailPose.PLAYFUL_WHIP -> listOf(
            Offset(168f + wag1 * 0.65f, 132f + wag2 * 0.35f),
            Offset(178f - wag2 * 0.55f, 88f + wag1 * 0.45f),
            Offset(156f + wag1 * 0.65f, 58f + wag2 * 0.45f),
            1.5f
        )
    }.let {
        Tuple4(it[0] as Offset, it[1] as Offset, it[2] as Offset, it[3] as Float)
    }

    // Apply optional tailTipCurl hook & hiding tailTuck smoothly
    val hookedTip = Offset(
        x = rawTip.x - pose.tailTipCurl * 10f,
        y = rawTip.y - abs(pose.tailTipCurl) * 6f
    )
    val tuckedC1 = Offset(148f, 154f)
    val tuckedC2 = Offset(146f, 154f)
    val tuckedTip = Offset(142f, 152f)

    fun blendAndClamp(a: Offset, b: Offset): Offset {
        val bx = a.x + (b.x - a.x) * tuck
        val by = a.y + (b.y - a.y) * tuck
        return Offset(bx.coerceIn(16f, 184f), by.coerceIn(16f, 184f))
    }

    return TailCurvePoints(
        base = base,
        c1 = blendAndClamp(rawC1, tuckedC1),
        c2 = blendAndClamp(rawC2, tuckedC2),
        tip = blendAndClamp(hookedTip, tuckedTip),
        strokeWidth = (15.5f + widthBonus + pose.tailPuff.coerceIn(0f, 1f) * 4.5f).coerceIn(13f, 22f)
    )
}

private data class Tuple4<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)

/**
 * Density-independent layout coordinates (in Dp) for the Outdoor Catio trees, climbing shelves,
 * and spacious overhead navigation pipe sized around the cat's full 150.dp dimensions.
 */
data class CatioLayoutDp(
    val leftCenterXDp: Float,
    val rightCenterXDp: Float,
    val towerShelfWidthDp: Float,
    val catFloorPawsYDp: Float,
    val lowShelfYDp: Float,
    val midShelfYDp: Float,
    val topShelfYDp: Float,
    val tubeLeftXDp: Float,
    val tubeRightXDp: Float,
    val tubeTopYDp: Float,
    val tubeFloorYDp: Float,
    val tubeBottomYDp: Float,
    val tubeInnerClearHeightDp: Float,
    val tubeOuterHeightDp: Float,
    val tubeSlatsHeightDp: Float
)

const val CAT_STAGE_BOX_SIZE_DP = 150f

fun computeCatioLayoutDp(stageWidthDp: Float, stageHeightDp: Float): CatioLayoutDp {
    val safeW = stageWidthDp.coerceAtLeast(240f)
    val safeH = stageHeightDp.coerceAtLeast(320f)
    val baseFloorOffsetDp = (safeH * 0.36f - 64f).coerceAtLeast(24f)
    val catFloorPawsYDp = safeH * 0.50f + baseFloorOffsetDp + 66.75f

    val leftCenterXDp = safeW * 0.18f
    val rightCenterXDp = safeW * 0.82f
    val towerShelfWidthDp = (safeW * 0.22f).coerceIn(76f, 152f)

    // Cat visual height at 1.0x scale inside 150.dp box is ~125.25.dp; give 148.dp inner clearance + 12.dp wood slats.
    val tubeInnerClearHeightDp = 148f
    val tubeSlatsHeightDp = 12f
    val tubeOuterHeightDp = tubeInnerClearHeightDp + tubeSlatsHeightDp

    val minFloor = (tubeOuterHeightDp + 16f).coerceAtMost(safeH * 0.52f)
    val maxFloor = maxOf(minFloor, safeH * 0.52f)
    val tubeFloorYDp = (safeH * 0.34f).coerceIn(minFloor, maxFloor)
    val tubeTopYDp = tubeFloorYDp - tubeInnerClearHeightDp
    val tubeBottomYDp = tubeFloorYDp + tubeSlatsHeightDp

    val tubeLeftXDp = leftCenterXDp + towerShelfWidthDp * 0.36f
    val tubeRightXDp = rightCenterXDp - towerShelfWidthDp * 0.36f

    val topShelfYDp = tubeFloorYDp
    val verticalSpan = (catFloorPawsYDp - topShelfYDp).coerceAtLeast(90f)
    val midShelfYDp = topShelfYDp + verticalSpan * 0.34f
    val lowShelfYDp = topShelfYDp + verticalSpan * 0.68f

    return CatioLayoutDp(
        leftCenterXDp = leftCenterXDp,
        rightCenterXDp = rightCenterXDp,
        towerShelfWidthDp = towerShelfWidthDp,
        catFloorPawsYDp = catFloorPawsYDp,
        lowShelfYDp = lowShelfYDp,
        midShelfYDp = midShelfYDp,
        topShelfYDp = topShelfYDp,
        tubeLeftXDp = tubeLeftXDp,
        tubeRightXDp = tubeRightXDp,
        tubeTopYDp = tubeTopYDp,
        tubeFloorYDp = tubeFloorYDp,
        tubeBottomYDp = tubeBottomYDp,
        tubeInnerClearHeightDp = tubeInnerClearHeightDp,
        tubeOuterHeightDp = tubeOuterHeightDp,
        tubeSlatsHeightDp = tubeSlatsHeightDp
    )
}

/**
 * Exact persistent hiding-object layout (in Dp) shared between the room renderer and Furrballs'
 * [PetAction.GO_HIDE_BURST] choreography so the cat visibly enters, conceals behind/inside, shakes,
 * peeks from, and bursts out of objects that ALREADY exist in the room (zero spawned covers or fading).
 */
data class RoomHidingSpotDp(
    val spotId: String,
    val spotTitle: String,
    val objectLeftDp: Float,
    val objectTopDp: Float,
    val objectWidthDp: Float,
    val objectHeightDp: Float,
    val objectBottomDp: Float,
    val hideCenterXDp: Float,
    val entryXDp: Float,
    val concealedCatCenterYDp: Float,
    val peekCatCenterYDp: Float,
    val burstApexYDp: Float,
    val enterFromRight: Boolean
)

/**
 * Returns ALL persistent physical hiding objects that already exist in [room], so Furrballs can
 * choose different hiding places and Hide-and-Seek offers genuine multi-spot discovery in every room.
 */
fun computeRoomHidingSpotsDp(
    room: HouseRoom,
    stageWidthDp: Float,
    stageHeightDp: Float
): List<RoomHidingSpotDp> {
    val safeW = stageWidthDp.coerceAtLeast(240f)
    val safeH = stageHeightDp.coerceAtLeast(320f)
    val floorTopDp = safeH * 0.70f

    return when (room) {
        HouseRoom.LIVING_ROOM -> {
            // Spot 0: Plush Designer Sofa
            val sofaW = (safeW * 0.35f).coerceIn(132f, 178f).coerceAtMost(safeW * 0.42f)
            val sofaH = (safeH * 0.24f).coerceIn(98f, 126f)
            val sofaLeft = (safeW * 0.46f).coerceAtMost(safeW - sofaW - 36f)
            val sofaBottom = floorTopDp + 8f
            val sofaTop = sofaBottom - sofaH
            val sofa = RoomHidingSpotDp(
                spotId = "living_sofa",
                spotTitle = "Plush Sofa",
                objectLeftDp = sofaLeft,
                objectTopDp = sofaTop,
                objectWidthDp = sofaW,
                objectHeightDp = sofaH,
                objectBottomDp = sofaBottom,
                hideCenterXDp = (sofaLeft + sofaW * 0.50f).coerceIn(62f, safeW - 60f),
                entryXDp = (sofaLeft - 16f).coerceAtLeast(62f),
                concealedCatCenterYDp = sofaBottom - 56f,
                peekCatCenterYDp = sofaTop + 22f,
                burstApexYDp = (sofaTop - 18f).coerceAtLeast(62f),
                enterFromRight = false
            )

            // Spot 1: Walnut Bookshelf & Shoji Cupboard (center-left)
            val cupW = (safeW * 0.18f).coerceIn(88f, 118f)
            val cupH = (safeH * 0.24f).coerceIn(96f, 122f)
            val cupLeft = (safeW * 0.27f).coerceAtMost(sofaLeft - cupW - 8f).coerceAtLeast(safeW * 0.22f)
            val cupBottom = floorTopDp + 8f
            val cupTop = cupBottom - cupH
            val cupboard = RoomHidingSpotDp(
                spotId = "living_cupboard",
                spotTitle = "Shoji Cupboard",
                objectLeftDp = cupLeft,
                objectTopDp = cupTop,
                objectWidthDp = cupW,
                objectHeightDp = cupH,
                objectBottomDp = cupBottom,
                hideCenterXDp = (cupLeft + cupW * 0.50f).coerceIn(62f, safeW - 60f),
                entryXDp = (cupLeft + cupW + 12f).coerceAtMost(safeW - 60f),
                concealedCatCenterYDp = cupBottom - 56f,
                peekCatCenterYDp = cupTop + 22f,
                burstApexYDp = (cupTop - 14f).coerceAtLeast(62f),
                enterFromRight = true
            )
            listOf(sofa, cupboard)
        }

        HouseRoom.SUNNY_BEDROOM -> {
            // Spot 0: Cozy Bed & Soft Chambray-Blue Linen Patchwork Quilt
            val bedW = (safeW * 0.37f).coerceIn(136f, 184f).coerceAtMost(safeW * 0.43f)
            val bedH = (safeH * 0.24f).coerceIn(98f, 126f)
            val bedLeft = (safeW * 0.56f).coerceAtMost(safeW - bedW - 10f)
            val bedBottom = floorTopDp + 8f
            val bedTop = bedBottom - bedH
            val quilt = RoomHidingSpotDp(
                spotId = "bedroom_quilt",
                spotTitle = "Patchwork Quilt",
                objectLeftDp = bedLeft,
                objectTopDp = bedTop,
                objectWidthDp = bedW,
                objectHeightDp = bedH,
                objectBottomDp = bedBottom,
                hideCenterXDp = (bedLeft + bedW * 0.44f).coerceIn(62f, safeW - 60f),
                entryXDp = (bedLeft - 14f).coerceAtLeast(62f),
                concealedCatCenterYDp = bedBottom - 54f,
                peekCatCenterYDp = bedTop + 26f,
                burstApexYDp = (bedTop - 16f).coerceAtLeast(62f),
                enterFromRight = false
            )

            // Spot 1: Hinoki Bedside Wardrobe / Nightstand Cabinet
            val wardW = (safeW * 0.16f).coerceIn(82f, 106f)
            val wardH = (safeH * 0.23f).coerceIn(94f, 118f)
            val wardLeft = (bedLeft - wardW - 10f).coerceAtLeast(safeW * 0.27f)
            val wardBottom = floorTopDp + 8f
            val wardTop = wardBottom - wardH
            val wardrobe = RoomHidingSpotDp(
                spotId = "bedroom_wardrobe",
                spotTitle = "Hinoki Cabinet",
                objectLeftDp = wardLeft,
                objectTopDp = wardTop,
                objectWidthDp = wardW,
                objectHeightDp = wardH,
                objectBottomDp = wardBottom,
                hideCenterXDp = (wardLeft + wardW * 0.50f).coerceIn(62f, safeW - 60f),
                entryXDp = (wardLeft - 14f).coerceAtLeast(62f),
                concealedCatCenterYDp = wardBottom - 55f,
                peekCatCenterYDp = wardTop + 22f,
                burstApexYDp = (wardTop - 14f).coerceAtLeast(62f),
                enterFromRight = false
            )
            listOf(quilt, wardrobe)
        }

        HouseRoom.GARDEN_SUNROOM -> {
            // Spot 0: Balanced Potted Monstera Plant (compact & airy so conservatory never looks cramped)
            val potW = (safeW * 0.22f).coerceIn(88f, 118f)
            val potH = (safeH * 0.23f).coerceIn(94f, 118f)
            val potLeft = (safeW * 0.84f - potW * 0.5f).coerceIn(safeW * 0.65f, safeW - potW - 10f)
            val potBottom = floorTopDp + 8f
            val potTop = potBottom - potH
            val monstera = RoomHidingSpotDp(
                spotId = "sunroom_monstera",
                spotTitle = "Monstera Plant",
                objectLeftDp = potLeft,
                objectTopDp = potTop,
                objectWidthDp = potW,
                objectHeightDp = potH,
                objectBottomDp = potBottom,
                hideCenterXDp = (potLeft + potW * 0.50f).coerceIn(62f, safeW - 60f),
                entryXDp = (potLeft - 16f).coerceAtLeast(62f),
                concealedCatCenterYDp = potBottom - 54f,
                peekCatCenterYDp = potTop + 24f,
                burstApexYDp = (potTop - 14f).coerceAtLeast(62f),
                enterFromRight = false
            )

            // Spot 1: Wicker Conservatory Bench (botanical linen cushion skirt)
            val benchW = (safeW * 0.27f).coerceIn(104f, 134f).coerceAtMost((potLeft - safeW * 0.28f).coerceAtLeast(102f))
            val benchH = (safeH * 0.22f).coerceIn(94f, 116f)
            val benchLeft = (safeW * 0.37f).coerceAtMost(potLeft - benchW - 10f).coerceAtLeast(safeW * 0.27f)
            val benchBottom = floorTopDp + 8f
            val benchTop = benchBottom - benchH
            val bench = RoomHidingSpotDp(
                spotId = "sunroom_bench",
                spotTitle = "Wicker Bench",
                objectLeftDp = benchLeft,
                objectTopDp = benchTop,
                objectWidthDp = benchW,
                objectHeightDp = benchH,
                objectBottomDp = benchBottom,
                hideCenterXDp = (benchLeft + benchW * 0.50f).coerceIn(62f, safeW - 60f),
                entryXDp = (benchLeft - 14f).coerceAtLeast(62f),
                concealedCatCenterYDp = benchBottom - 54f,
                peekCatCenterYDp = benchTop + 22f,
                burstApexYDp = (benchTop - 14f).coerceAtLeast(62f),
                enterFromRight = false
            )
            listOf(monstera, bench)
        }

        HouseRoom.ROYAL_CASTLE -> {
            // Spot 0: Royal Velvet Throne
            val throneW = (safeW * 0.32f).coerceIn(128f, 172f).coerceAtMost(safeW * 0.40f)
            val throneH = (safeH * 0.25f).coerceIn(100f, 128f)
            val throneLeft = (safeW * 0.41f).coerceAtMost(safeW - throneW - 40f)
            val throneBottom = floorTopDp + 8f
            val throneTop = throneBottom - throneH
            val throne = RoomHidingSpotDp(
                spotId = "palace_throne",
                spotTitle = "Royal Throne",
                objectLeftDp = throneLeft,
                objectTopDp = throneTop,
                objectWidthDp = throneW,
                objectHeightDp = throneH,
                objectBottomDp = throneBottom,
                hideCenterXDp = (throneLeft + throneW * 0.50f).coerceIn(62f, safeW - 60f),
                entryXDp = (throneLeft - 16f).coerceAtLeast(62f),
                concealedCatCenterYDp = throneBottom - 56f,
                peekCatCenterYDp = throneTop + 22f,
                burstApexYDp = (throneTop - 16f).coerceAtLeast(62f),
                enterFromRight = false
            )

            // Spot 1: Left Marble Pillar & Velvet Drape
            val drapeW = (safeW * 0.13f).coerceIn(78f, 102f)
            val drapeH = (safeH * 0.26f).coerceIn(100f, 128f)
            val leftDrapeLeft = (safeW * 0.33f - drapeW * 0.5f).coerceAtLeast(safeW * 0.22f)
            val drapeBottom = floorTopDp + 8f
            val drapeTop = drapeBottom - drapeH
            val leftDrape = RoomHidingSpotDp(
                spotId = "palace_left_drape",
                spotTitle = "Left Velvet Drape",
                objectLeftDp = leftDrapeLeft,
                objectTopDp = drapeTop,
                objectWidthDp = drapeW,
                objectHeightDp = drapeH,
                objectBottomDp = drapeBottom,
                hideCenterXDp = (leftDrapeLeft + drapeW * 0.50f).coerceIn(62f, safeW - 60f),
                entryXDp = (leftDrapeLeft + drapeW + 12f).coerceAtMost(safeW - 60f),
                concealedCatCenterYDp = drapeBottom - 56f,
                peekCatCenterYDp = drapeTop + 22f,
                burstApexYDp = (drapeTop - 14f).coerceAtLeast(62f),
                enterFromRight = true
            )

            // Spot 2: Right Marble Pillar & Velvet Drape
            val rightDrapeLeft = (safeW * 0.89f - drapeW * 0.5f).coerceAtMost(safeW - drapeW - 4f)
            val rightDrape = RoomHidingSpotDp(
                spotId = "palace_right_drape",
                spotTitle = "Right Velvet Drape",
                objectLeftDp = rightDrapeLeft,
                objectTopDp = drapeTop,
                objectWidthDp = drapeW,
                objectHeightDp = drapeH,
                objectBottomDp = drapeBottom,
                hideCenterXDp = (rightDrapeLeft + drapeW * 0.50f).coerceIn(62f, safeW - 60f),
                entryXDp = (rightDrapeLeft - 14f).coerceAtLeast(62f),
                concealedCatCenterYDp = drapeBottom - 56f,
                peekCatCenterYDp = drapeTop + 22f,
                burstApexYDp = (drapeTop - 14f).coerceAtLeast(62f),
                enterFromRight = false
            )
            listOf(throne, leftDrape, rightDrape)
        }

        HouseRoom.OUTDOOR_CATIO -> {
            // Spot 0: Cedar Outdoor Cat Shelter with Roof Cat-Grass Planter
            val catio = computeCatioLayoutDp(safeW, safeH)
            val shelterW = (safeW * 0.33f).coerceIn(124f, 168f)
            val shelterBottom = floorTopDp + 46f
            val maxAvailH = (shelterBottom - catio.tubeBottomYDp - 8f).coerceAtLeast(94f)
            val shelterH = minOf(108f, maxAvailH)
            val shelterLeft = safeW * 0.50f - shelterW * 0.50f
            val shelterTop = shelterBottom - shelterH
            val shelter = RoomHidingSpotDp(
                spotId = "catio_shelter",
                spotTitle = "Cedar Cat Shelter",
                objectLeftDp = shelterLeft,
                objectTopDp = shelterTop,
                objectWidthDp = shelterW,
                objectHeightDp = shelterH,
                objectBottomDp = shelterBottom,
                hideCenterXDp = (shelterLeft + shelterW * 0.36f).coerceIn(62f, safeW - 60f),
                entryXDp = (shelterLeft + shelterW * 0.78f).coerceIn(62f, safeW - 60f),
                concealedCatCenterYDp = shelterBottom - 53f,
                peekCatCenterYDp = shelterTop + 24f,
                burstApexYDp = (shelterTop - 10f).coerceAtLeast(62f),
                enterFromRight = true
            )

            // Spot 1: Right Garden Cedar Planter Box (nestled beside the right winter tree base)
            val planterW = (safeW * 0.21f).coerceIn(90f, 122f)
            val planterH = minOf(96f, maxAvailH)
            val planterLeft = (safeW * 0.82f - planterW * 0.5f).coerceIn(shelterLeft + shelterW + 6f, safeW - planterW - 6f)
            val planterBottom = floorTopDp + 46f
            val planterTop = planterBottom - planterH
            val planter = RoomHidingSpotDp(
                spotId = "catio_planter",
                spotTitle = "Garden Shrub Planter",
                objectLeftDp = planterLeft,
                objectTopDp = planterTop,
                objectWidthDp = planterW,
                objectHeightDp = planterH,
                objectBottomDp = planterBottom,
                hideCenterXDp = (planterLeft + planterW * 0.50f).coerceIn(62f, safeW - 60f),
                entryXDp = (planterLeft - 14f).coerceAtLeast(62f),
                concealedCatCenterYDp = planterBottom - 53f,
                peekCatCenterYDp = planterTop + 24f,
                burstApexYDp = (planterTop - 10f).coerceAtLeast(62f),
                enterFromRight = false
            )
            listOf(shelter, planter)
        }
    }
}

/**
 * Exact physical touch hitbox (in Dp) matching each room's drawn Lamp / Chandelier / Solar Lantern,
 * ensuring the Bedroom Washi bedside lamp and every other room light remain reliably toggleable
 * across all phone/tablet sizes and orientations.
 */
data class LampHitBoxDp(
    val leftDp: Float,
    val topDp: Float,
    val rightDp: Float,
    val bottomDp: Float
) {
    fun contains(dpX: Float, dpY: Float): Boolean =
        dpX in leftDp..rightDp && dpY in topDp..bottomDp
}

fun computeRoomLampHitBoxDp(
    room: HouseRoom,
    stageWidthDp: Float,
    stageHeightDp: Float
): LampHitBoxDp {
    val safeW = stageWidthDp.coerceAtLeast(240f)
    val safeH = stageHeightDp.coerceAtLeast(320f)
    val floorTopDp = safeH * 0.70f
    return when (room) {
        HouseRoom.LIVING_ROOM -> {
            val lampX = safeW * 0.88f
            val lampTop = floorTopDp - safeH * 0.34f
            LampHitBoxDp(
                leftDp = (lampX - 30f).coerceAtLeast(0f),
                topDp = (lampTop - 18f).coerceAtLeast(0f),
                rightDp = (lampX + 30f).coerceAtMost(safeW),
                bottomDp = (floorTopDp + 8f).coerceAtMost(safeH)
            )
        }
        HouseRoom.SUNNY_BEDROOM -> {
            val spots = computeRoomHidingSpotsDp(HouseRoom.SUNNY_BEDROOM, safeW, safeH)
            val wardrobe = spots.firstOrNull { it.spotId == "bedroom_wardrobe" } ?: spots.first()
            val lampCX = wardrobe.objectLeftDp + wardrobe.objectWidthDp * 0.5f
            val lampTop = wardrobe.objectTopDp - 26f
            LampHitBoxDp(
                leftDp = (lampCX - 28f).coerceAtLeast(0f),
                topDp = (lampTop - 14f).coerceAtLeast(0f),
                rightDp = (lampCX + 28f).coerceAtMost(safeW),
                bottomDp = (wardrobe.objectTopDp + 16f).coerceAtMost(safeH)
            )
        }
        HouseRoom.GARDEN_SUNROOM -> {
            val lampX = safeW * 0.35f
            val lampTop = floorTopDp - safeH * 0.33f
            LampHitBoxDp(
                leftDp = (lampX - 28f).coerceAtLeast(0f),
                topDp = (lampTop - 18f).coerceAtLeast(0f),
                rightDp = (lampX + 28f).coerceAtMost(safeW),
                bottomDp = (floorTopDp + 4f).coerceAtMost(safeH)
            )
        }
        HouseRoom.ROYAL_CASTLE -> {
            val chanX = safeW * 0.52f
            LampHitBoxDp(
                leftDp = (chanX - 46f).coerceAtLeast(0f),
                topDp = 0f,
                rightDp = (chanX + 46f).coerceAtMost(safeW),
                bottomDp = (safeH * 0.22f).coerceAtLeast(52f)
            )
        }
        HouseRoom.OUTDOOR_CATIO -> {
            val catio = computeCatioLayoutDp(safeW, safeH)
            val lanternX = safeW * 0.50f
            val bottom = minOf(catio.tubeTopYDp, safeH * 0.19f).coerceAtLeast(44f)
            LampHitBoxDp(
                leftDp = (lanternX - 30f).coerceAtLeast(0f),
                topDp = 0f,
                rightDp = (lanternX + 30f).coerceAtMost(safeW),
                bottomDp = bottom
            )
        }
    }
}

/**
 * Floor-anchored contact shadow geometry in virtual 200x200 space.
 * Rotation is strictly 0f so belly rolls never spin the floor shadow.
 */
data class CatShadowGeometry(
    val left: Float,
    val top: Float,
    val width: Float,
    val height: Float,
    val alpha: Float,
    val rotationDeg: Float = 0f
)

fun computeCatShadowGeometry(pose: CatArticulationPose): CatShadowGeometry {
    val liftHeightDp = (-pose.offsetYDp).coerceIn(0f, 120f)
    val liftFactor = (1f - liftHeightDp / 190f).coerceIn(0.48f, 1f)
    val stretchW = (pose.bodyStretch * 22f).coerceIn(-8f, 16f)
    val squashW = (pose.squashX - 1f) * 26f
    val loafWidthBonus = if (pose.sitStyle == CatSitStyle.CAT_LOAF) 18f else 0f
    val width = ((92f + stretchW + squashW + loafWidthBonus) * liftFactor).coerceIn(50f, 140f)
    val height = (14f * liftFactor).coerceIn(7f, 16f)
    val left = 100f - width * 0.5f
    val top = 171f - height * 0.1f
    val alpha = (0.14f * liftFactor).coerceIn(0.05f, 0.16f)
    return CatShadowGeometry(
        left = left,
        top = top,
        width = width,
        height = height,
        alpha = alpha,
        rotationDeg = 0f
    )
}

fun computeRoomHidingSpotDp(
    room: HouseRoom,
    stageWidthDp: Float,
    stageHeightDp: Float,
    spotIndex: Int = 0
): RoomHidingSpotDp {
    val spots = computeRoomHidingSpotsDp(room, stageWidthDp, stageHeightDp)
    val safeIndex = ((spotIndex % spots.size) + spots.size) % spots.size
    return spots[safeIndex]
}

/**
 * Pure, physical Hide-and-Seek pose computer:
 * - ENTERING (`phaseProgress` 0..1): looks around, runs to exact hiding spot, slips inside/behind.
 * - HIDING_WAIT_FOR_PLAYER: stays physically concealed inside/behind that spot with occasional cute peeks!
 * - FOUND_BURST (`phaseProgress` 0..1): shakes, paws/ears appear first, springs out joyfully, celebrates!
 */
fun computeHideAndSeekCatPose(
    phase: HideAndSeekPhase,
    phaseProgress: Float,
    idleTimeSec: Float,
    room: HouseRoom,
    spotIndex: Int,
    stageWidthDp: Float,
    stageHeightDp: Float
): CatArticulationPose {
    val mappedProgress = when (phase) {
        HideAndSeekPhase.INACTIVE -> return computeRealisticCatPose(
            action = null,
            progress = 0f,
            idleTimeSec = idleTimeSec,
            stageWidthDp = stageWidthDp,
            stageHeightDp = stageHeightDp,
            selectedRoom = room
        )
        HideAndSeekPhase.ENTERING -> (phaseProgress.coerceIn(0f, 1f)) * 0.44f
        HideAndSeekPhase.HIDING_WAIT_FOR_PLAYER -> {
            // Loops gently inside the concealed + occasional mischievous peek window (0.44..0.64)
            val cycle = (idleTimeSec % 4.5f) / 4.5f
            0.44f + cycle * 0.20f
        }
        HideAndSeekPhase.FOUND_BURST -> 0.64f + (phaseProgress.coerceIn(0f, 1f)) * 0.36f
    }
    return computeRealisticCatPose(
        action = PetAction.GO_HIDE_BURST,
        progress = mappedProgress,
        idleTimeSec = idleTimeSec,
        stageWidthDp = stageWidthDp,
        stageHeightDp = stageHeightDp,
        selectedRoom = room,
        hideVariantIndex = spotIndex,
        hideSpotIndex = spotIndex
    )
}

/**
 * True while Furrballs is physically behind/inside the room's persistent hiding object during
 * [PetAction.GO_HIDE_BURST] or active Hide-and-Seek.
 */
fun isCatBehindRoomHidingObject(action: PetAction?, progress: Float): Boolean {
    return action == PetAction.GO_HIDE_BURST && progress in 0.34f..0.77f
}

fun isCatBehindHideAndSeekSpot(phase: HideAndSeekPhase, phaseProgress: Float): Boolean {
    return when (phase) {
        HideAndSeekPhase.INACTIVE -> false
        HideAndSeekPhase.ENTERING -> phaseProgress >= 0.77f // matches mappedProgress 0.34 / 0.44
        HideAndSeekPhase.HIDING_WAIT_FOR_PLAYER -> true
        HideAndSeekPhase.FOUND_BURST -> phaseProgress <= 0.36f // matches mappedProgress 0.77
    }
}

/**
 * Physical shake displacement (in Dp) applied to the room's persistent hiding object during
 * burst anticipation right before Furrballs springs out.
 */
fun computeHidingObjectShakeDp(action: PetAction?, progress: Float): Float {
    if (action != PetAction.GO_HIDE_BURST) return 0f
    if (progress !in 0.63f..0.77f) return 0f
    val t = ((progress - 0.63f) / 0.14f).coerceIn(0f, 1f)
    val envelope = sin(t * PI.toFloat())
    return sin(t * PI.toFloat() * 9f) * 3.4f * envelope
}

/**
 * 0f..1f physical disturbance factor for soft room furnishings (quilt lump, Monstera frond rustle,
 * sofa cushion shift) while Furrballs is tucked inside/behind them.
 */
fun computeHidingObjectDisturbance(action: PetAction?, progress: Float): Float {
    if (action != PetAction.GO_HIDE_BURST) return 0f
    return when {
        progress < 0.34f -> 0f
        progress < 0.42f -> smoothStep01((progress - 0.34f) / 0.08f)
        progress < 0.75f -> 1f
        progress < 0.84f -> 1f - smoothStep01((progress - 0.75f) / 0.09f)
        else -> 0f
    }
}

private fun smoothStep01(x: Float): Float {
    val t = x.coerceIn(0f, 1f)
    return t * t * (3f - 2f * t)
}

private fun easeCatCubic(t: Float): Float {
    val c = t.coerceIn(0f, 1f)
    return if (c < 0.5f) 4f * c * c * c else 1f - (-2f * c + 2f).let { it * it * it } / 2f
}

private fun easeCatOutBack(t: Float): Float {
    val c = t.coerceIn(0f, 1f)
    val c1 = 1.70158f
    val c3 = c1 + 1f
    val x = c - 1f
    return 1f + c3 * x * x * x + c1 * x * x
}

/**
 * Computes cozy, bounded horizontal loafing spots tailored to each room so the cat settles
 * naturally into sunlit rugs, beds, mats, carpets, and outdoor cedar decking across all screen sizes.
 */
fun computeLoafSpotOffsetXDp(
    room: HouseRoom,
    stageWidthDp: Float,
    variantIndex: Int = 0
): Float {
    val safeSpan = (stageWidthDp * 0.24f).coerceIn(18f, 96f)
    val slot = ((variantIndex % 3) + 3) % 3
    val factor = when (room) {
        HouseRoom.LIVING_ROOM -> when (slot) { 0 -> -0.35f; 1 -> 0.12f; else -> 0.45f }
        HouseRoom.SUNNY_BEDROOM -> when (slot) { 0 -> -0.45f; 1 -> 0.05f; else -> 0.35f }
        HouseRoom.GARDEN_SUNROOM -> when (slot) { 0 -> -0.40f; 1 -> 0.0f; else -> 0.38f }
        HouseRoom.ROYAL_CASTLE -> when (slot) { 0 -> -0.30f; 1 -> 0.0f; else -> 0.36f }
        HouseRoom.OUTDOOR_CATIO -> when (slot) { 0 -> -0.42f; 1 -> 0.0f; else -> 0.42f }
    }
    return safeSpan * factor
}

/**
 * Computes realistic, fluid cat anatomy movements for every [PetAction] and idle breathing/blinking.
 */
fun computeRealisticCatPose(
    action: PetAction?,
    progress: Float,
    idleTimeSec: Float,
    stageWidthDp: Float,
    stageHeightDp: Float,
    boxTrainXFraction: Float = 0f,
    boxTrainDirection: Float = 1f,
    waterCupPropIndex: Int = 1,
    selectedRoom: HouseRoom = HouseRoom.LIVING_ROOM,
    hideVariantIndex: Int = 0,
    hideSpotIndex: Int = 0,
    gazeTargetX: Float = 0f,
    gazeTargetY: Float = 0f,
    preferredTailPose: CatTailPose? = null,
    preferredSitStyle: CatSitStyle = CatSitStyle.STANDARD_SIT,
    movementPattern: CatMovementPattern = CatMovementPattern.SLOW_WANDER
): CatArticulationPose {
    // Positions the 150.dp cat so its paws rest firmly on the floor rug (at ~86% of stage height)
    val baseFloorY = (stageHeightDp * 0.36f - 64f).coerceAtLeast(24f)

    if (action == null) {
        val breath = sin(idleTimeSec * 2.2f)
        val cycleSec = ((idleTimeSec % 36f) + 36f) % 36f
        val blinkCycle = (idleTimeSec % 3.8f)
        val fastBlink = blinkCycle in 3.58f..3.72f

        // Smooth eye-tracking toward player taps / visitors blended with gentle curious glances
        val baseGazeX = (gazeTargetX * 4.2f + sin(idleTimeSec * 0.65f) * 1.4f).coerceIn(-4.5f, 4.5f)
        val baseGazeY = (gazeTargetY * 3.0f + cos(idleTimeSec * 0.45f) * 0.8f).coerceIn(-3.5f, 3.5f)
        // Rotate naturally through expressive tail positions & sitting styles during calm idle phases!
        val idleTailPool = listOf(
            CatTailPose.RELAXED,
            CatTailPose.CURLED,
            CatTailPose.CURIOUS_QUESTION,
            CatTailPose.WRAPPED,
            CatTailPose.STRAIGHT_UP,
            CatTailPose.SWISHING
        )
        val dynamicIdleTail = preferredTailPose ?: idleTailPool[((idleTimeSec / 6f).toInt().coerceAtLeast(0)) % idleTailPool.size]
        val sitExtraY = when (preferredSitStyle) {
            CatSitStyle.CAT_LOAF -> 9f
            CatSitStyle.SIDE_LEAN -> 5f
            CatSitStyle.TALL_WATCH -> -5f
            CatSitStyle.STANDARD_SIT -> 0f
        }
        val sitRot = if (preferredSitStyle == CatSitStyle.SIDE_LEAN) 5f else 0f

        // 8 Adorable Living Idle Micro-Behaviours rotating seamlessly across 36s!
        val baseIdlePose = when {
            // 1. Tender "I love you" Slow Blink (1.2..3.6s)
            cycleSec in 1.2f..3.6f -> {
                val t = ((cycleSec - 1.2f) / 2.4f).coerceIn(0f, 1f)
                val env = sin(t * PI.toFloat())
                CatArticulationPose(
                    offsetXDp = 0f,
                    offsetYDp = baseFloorY + sitExtraY - breath * 2.4f,
                    bodyRotationDeg = sitRot,
                    spineArch = breath * 0.12f + 0.08f * env,
                    headTiltDeg = 6f * env,
                    tailPhase = idleTimeSec * 2.2f,
                    tailExcitement = 0.65f,
                    tailTipCurl = 0.65f * env,
                    tailPose = CatTailPose.CURLED,
                    sitStyle = preferredSitStyle,
                    eyeState = if (env > 0.78f) CatEyeState.HAPPY_CLOSED else CatEyeState.NORMAL,
                    pupilOffsetX = baseGazeX * (1f - env),
                    pupilOffsetY = baseGazeY * (1f - env),
                    slowBlinkAmount = env,
                    blushIntensity = 0.50f + 0.24f * env
                )
            }
            // 2. Curious Head Tilt & Asymmetric Ear Cock looking straight at the player (5.2..8.4s)
            cycleSec in 5.2f..8.4f -> {
                val t = ((cycleSec - 5.2f) / 3.2f).coerceIn(0f, 1f)
                val env = sin(t * PI.toFloat())
                CatArticulationPose(
                    offsetXDp = 0f,
                    offsetYDp = baseFloorY - breath * 2.2f - 2f * env,
                    spineArch = breath * 0.10f,
                    headTiltDeg = 14f * env,
                    leftEarTiltDeg = -10f * env,
                    rightEarTiltDeg = 14f * env,
                    tailPhase = idleTimeSec * 2.8f,
                    tailExcitement = 0.9f,
                    tailTipCurl = 0.85f * env,
                    tailPose = CatTailPose.CURIOUS_QUESTION,
                    sitStyle = CatSitStyle.TALL_WATCH,
                    eyeState = if (fastBlink) CatEyeState.HAPPY_CLOSED else CatEyeState.WIDE_PLAYFUL,
                    pupilOffsetX = baseGazeX * 0.4f,
                    pupilOffsetY = -0.8f * env,
                    blushIntensity = 0.56f
                )
            }
            // 3. Playful Tail Flick & Curious Glance (10.2..13.2s)
            cycleSec in 10.2f..13.2f -> {
                val t = ((cycleSec - 10.2f) / 3.0f).coerceIn(0f, 1f)
                val env = sin(t * PI.toFloat())
                val glance = sin(t * PI.toFloat() * 2f)
                CatArticulationPose(
                    offsetXDp = 0f,
                    offsetYDp = baseFloorY - breath * 2.4f,
                    spineArch = breath * 0.12f,
                    headTiltDeg = glance * 9f,
                    earTwitchDeg = sin(t * PI.toFloat() * 6f) * 8f * env,
                    tailPhase = idleTimeSec * 5.2f,
                    tailExcitement = 1.25f,
                    tailTipCurl = 0.9f * env,
                    tailPose = CatTailPose.SWISHING,
                    eyeState = if (fastBlink) CatEyeState.HAPPY_CLOSED else CatEyeState.NORMAL,
                    pupilOffsetX = (glance * 3.8f).coerceIn(-4.5f, 4.5f),
                    pupilOffsetY = -1.2f * env,
                    blushIntensity = 0.50f
                )
            }
            // 4. Adorable Sleepy Kitty Yawn (14.4..17.4s)
            cycleSec in 14.4f..17.4f -> {
                val t = ((cycleSec - 14.4f) / 3.0f).coerceIn(0f, 1f)
                val yawnEnv = sin(t * PI.toFloat())
                CatArticulationPose(
                    offsetXDp = 0f,
                    offsetYDp = baseFloorY - breath * 2.0f - 3f * yawnEnv,
                    spineArch = 0.24f * yawnEnv,
                    bodyStretch = 0.08f * yawnEnv,
                    headTiltDeg = -7f * yawnEnv,
                    headDipY = -6f * yawnEnv,
                    leftEarTiltDeg = -14f * yawnEnv,
                    rightEarTiltDeg = 14f * yawnEnv,
                    tailPhase = idleTimeSec * 2.0f,
                    tailExcitement = 0.55f,
                    tailPose = CatTailPose.WRAPPED,
                    eyeState = if (yawnEnv > 0.35f) CatEyeState.HAPPY_CLOSED else CatEyeState.SLEEPY,
                    mouthOpen = yawnEnv * 0.92f,
                    isYawning = yawnEnv > 0.22f,
                    blushIntensity = 0.62f
                )
            }
            // 5. Tiny Front-Paw Stretch (19.0..22.2s)
            cycleSec in 19.0f..22.2f -> {
                val t = ((cycleSec - 19.0f) / 3.2f).coerceIn(0f, 1f)
                val stEnv = sin(t * PI.toFloat())
                CatArticulationPose(
                    offsetXDp = 0f,
                    offsetYDp = baseFloorY + 5f * stEnv,
                    spineArch = -0.42f * stEnv,
                    bodyStretch = 0.22f * stEnv,
                    headDipY = 9f * stEnv,
                    headReachX = -5f * stEnv,
                    frontLeftLegDeg = -22f * stEnv,
                    frontRightLegDeg = 22f * stEnv,
                    tailPhase = idleTimeSec * 3.0f,
                    tailExcitement = 0.85f,
                    tailTipCurl = 1.0f * stEnv,
                    tailPose = CatTailPose.STRAIGHT_UP,
                    eyeState = if (stEnv > 0.4f) CatEyeState.HAPPY_CLOSED else CatEyeState.NORMAL,
                    blushIntensity = 0.56f
                )
            }
            // 6. Adorable Paw Adjustment / Mini Biscuits (23.6..26.6s)
            cycleSec in 23.6f..26.6f -> {
                val t = ((cycleSec - 23.6f) / 3.0f).coerceIn(0f, 1f)
                val alt = sin(t * PI.toFloat() * 4f)
                val env = sin(t * PI.toFloat())
                CatArticulationPose(
                    offsetXDp = 0f,
                    offsetYDp = baseFloorY - breath * 2.0f,
                    spineArch = 0.16f * env,
                    headTiltDeg = alt * 5f,
                    frontLeftPawLift = if (alt > 0f) alt * 0.34f else 0f,
                    frontRightPawLift = if (alt < 0f) -alt * 0.34f else 0f,
                    tailPhase = idleTimeSec * 2.6f,
                    tailExcitement = 0.78f,
                    tailTipCurl = 0.55f * env,
                    tailPose = CatTailPose.CURLED,
                    eyeState = if (fastBlink) CatEyeState.HAPPY_CLOSED else CatEyeState.NORMAL,
                    pupilOffsetX = baseGazeX,
                    pupilOffsetY = baseGazeY,
                    blushIntensity = 0.55f
                )
            }
            // 7. Cozy Cat-Loaf & Quiet Happy Purr Ripple (29.5..33.0s)
            cycleSec in 29.5f..33.0f -> {
                val t = ((cycleSec - 29.5f) / 3.5f).coerceIn(0f, 1f)
                val env = sin(t * PI.toFloat())
                val purrMicro = sin(idleTimeSec * 34f) * 1.1f * env
                CatArticulationPose(
                    offsetXDp = purrMicro,
                    offsetYDp = baseFloorY + 7f * env - breath * 2.2f,
                    spineArch = 0.24f * env,
                    headTiltDeg = -6f * env,
                    tailPhase = idleTimeSec * 3.1f,
                    tailExcitement = 0.75f,
                    tailTipCurl = 0.7f * env,
                    tailPose = CatTailPose.WRAPPED,
                    sitStyle = CatSitStyle.CAT_LOAF,
                    eyeState = if (env > 0.55f) CatEyeState.HAPPY_CLOSED else CatEyeState.NORMAL,
                    slowBlinkAmount = env * 0.65f,
                    pupilOffsetX = baseGazeX * 0.5f,
                    pupilOffsetY = baseGazeY * 0.5f,
                    blushIntensity = 0.66f
                )
            }
            // 8. Calm Breathing with Rotating Tail Positions, Sitting Style & Eye-Tracking
            else -> CatArticulationPose(
                offsetXDp = 0f,
                offsetYDp = baseFloorY + sitExtraY - breath * 2.5f,
                bodyRotationDeg = sitRot,
                spineArch = breath * 0.12f,
                headTiltDeg = sin(idleTimeSec * 1.1f) * 4.5f,
                earTwitchDeg = if ((idleTimeSec % 2.7f) < 0.18f) sin(idleTimeSec * 40f) * 10f else 0f,
                leftEarTiltDeg = sin(idleTimeSec * 0.8f) * 3f,
                rightEarTiltDeg = -sin(idleTimeSec * 0.9f) * 3f,
                tailPhase = idleTimeSec * 2.5f,
                tailExcitement = 0.72f,
                tailTipCurl = 0.35f * sin(idleTimeSec * 0.9f),
                tailPose = dynamicIdleTail,
                sitStyle = preferredSitStyle,
                eyeState = if (fastBlink) CatEyeState.HAPPY_CLOSED else CatEyeState.NORMAL,
                pupilOffsetX = baseGazeX,
                pupilOffsetY = baseGazeY,
                blushIntensity = 0.50f
            )
        }
        return baseIdlePose.copy(
            squashX = 1f + breath * 0.025f,
            squashY = 1f - breath * 0.022f,
            pawWiggle = sin(idleTimeSec * 3.1f) * 0.12f
        )
    }

    val p = progress
    val w2 = sin(p * PI.toFloat() * 2f)
    val w4 = sin(p * PI.toFloat() * 4f)
    val w8 = sin(p * PI.toFloat() * 8f)
    val w12 = sin(p * PI.toFloat() * 12f)

    val rawPose = when (action) {
        PetAction.ROLL -> {
            // Charming 3-beat roll: anticipation crouch -> smooth eased 360° barrel roll -> bouncy settle
            when {
                p < 0.14f -> {
                    val prep = easeCatCubic(p / 0.14f)
                    CatArticulationPose(
                        offsetXDp = -6f * prep,
                        offsetYDp = baseFloorY + 6f * prep,
                        bodyRotationDeg = -14f * prep,
                        spineArch = -0.35f * prep,
                        bodyStretch = -0.14f * prep,
                        headTiltDeg = -14f * prep,
                        leftEarTiltDeg = -6f * prep,
                        rightEarTiltDeg = 4f * prep,
                        frontLeftPawLift = 0.35f * prep,
                        frontRightPawLift = 0.25f * prep,
                        tailPhase = p * 12f,
                        tailExcitement = 1.3f,
                        eyeState = CatEyeState.WIDE_PLAYFUL,
                        squashX = 1f + 0.12f * prep,
                        squashY = 1f - 0.10f * prep,
                        pawWiggle = sin(p * 42f) * 0.4f
                    )
                }
                p < 0.84f -> {
                    val rollT = ((p - 0.14f) / 0.70f).coerceIn(0f, 1f)
                    val easedRoll = easeCatCubic(rollT)
                    val rollWave = sin(rollT * PI.toFloat())
                    CatArticulationPose(
                        offsetXDp = sin(rollT * PI.toFloat() * 2f) * 38f,
                        offsetYDp = baseFloorY + 6f * (1f - rollWave) + abs(sin(rollT * PI.toFloat() * 2f)) * 6f,
                        bodyRotationDeg = easedRoll * 360f,
                        spineArch = -0.48f * rollWave,
                        bodyStretch = -0.14f,
                        headTiltDeg = sin(rollT * PI.toFloat() * 4f) * 18f,
                        leftEarTiltDeg = sin(rollT * PI.toFloat() * 4f) * 8f,
                        rightEarTiltDeg = -sin(rollT * PI.toFloat() * 4f) * 8f,
                        frontLeftLegDeg = sin(rollT * PI.toFloat() * 4f) * 38f,
                        frontRightLegDeg = -sin(rollT * PI.toFloat() * 4f) * 38f,
                        backLeftLegDeg = -sin(rollT * PI.toFloat() * 4f) * 32f,
                        backRightLegDeg = sin(rollT * PI.toFloat() * 4f) * 32f,
                        frontLeftPawLift = 0.58f,
                        frontRightPawLift = 0.58f,
                        tailPhase = p * 16f,
                        tailExcitement = 1.7f,
                        eyeState = CatEyeState.HAPPY_CLOSED,
                        squashX = 1f + 0.06f * (1f - rollWave),
                        squashY = 1f - 0.05f * (1f - rollWave),
                        pawWiggle = sin(p * 36f) * 0.7f
                    )
                }
                else -> {
                    val settleT = ((p - 0.84f) / 0.16f).coerceIn(0f, 1f)
                    val bounce = sin(settleT * PI.toFloat())
                    val wobble = (1f - settleT) * sin(settleT * PI.toFloat() * 3f)
                    CatArticulationPose(
                        offsetXDp = wobble * 6f,
                        offsetYDp = baseFloorY + 5f * bounce,
                        bodyRotationDeg = 360f + wobble * 10f,
                        spineArch = 0.18f * bounce,
                        headTiltDeg = wobble * 12f,
                        earTwitchDeg = bounce * 8f,
                        frontLeftPawLift = 0.30f * (1f - settleT),
                        frontRightPawLift = 0.25f * (1f - settleT),
                        tailPhase = p * 16f,
                        tailExcitement = 1.4f,
                        tailTipCurl = 0.7f * (1f - settleT * 0.5f),
                        eyeState = CatEyeState.HAPPY_CLOSED,
                        squashX = 1f + 0.11f * bounce,
                        squashY = 1f - 0.09f * bounce
                    )
                }
            }
        }

        PetAction.PURR -> {
            // Arched back, cozy purr ripple, affectionate head tilt & contented ear twitch
            val vib = sin(p * PI.toFloat() * 32f) * 2.0f
            val swell = sin(p * PI.toFloat() * 3f)
            CatArticulationPose(
                offsetXDp = vib,
                offsetYDp = baseFloorY + 2f,
                spineArch = 0.55f + 0.22f * sin(p * PI.toFloat() * 2f),
                headTiltDeg = w4 * 10f,
                headDipY = 6f,
                earTwitchDeg = w8 * 6f,
                leftEarTiltDeg = swell * 4f,
                rightEarTiltDeg = -swell * 4f,
                tailPhase = p * 8f,
                tailExcitement = 1.15f,
                tailTipCurl = 0.55f,
                eyeState = CatEyeState.HAPPY_CLOSED,
                blushIntensity = 0.74f,
                squashX = 1f + 0.04f * swell,
                squashY = 1f - 0.03f * swell
            )
        }

        PetAction.MEOW -> {
            // Perks up with gentle anticipation dip, stretches neck, tilts ear & opens mouth in two sweet meows
            val meowPulse = abs(sin(p * PI.toFloat() * 2f))
            CatArticulationPose(
                offsetXDp = 0f,
                offsetYDp = baseFloorY - meowPulse * 14f,
                spineArch = 0.25f * meowPulse,
                bodyStretch = 0.12f * meowPulse,
                headTiltDeg = sin(p * PI.toFloat() * 4f) * 11f,
                headDipY = -10f * meowPulse,
                earTwitchDeg = 8f * meowPulse,
                leftEarTiltDeg = 6f * meowPulse,
                rightEarTiltDeg = -4f * meowPulse,
                tailPhase = p * 10f,
                tailExcitement = 1.35f,
                eyeState = CatEyeState.WIDE_PLAYFUL,
                mouthOpen = meowPulse.coerceIn(0f, 1f),
                squashX = 1f - 0.05f * meowPulse,
                squashY = 1f + 0.07f * meowPulse
            )
        }

        PetAction.BELLY_RUB -> {
            // Flips onto back on the floor, wiggling spine and playfully paddling air biscuits
            val rollEase = sin(p * PI.toFloat())
            CatArticulationPose(
                offsetXDp = w4 * 18f,
                offsetYDp = baseFloorY + 14f,
                bodyRotationDeg = 180f + w4 * 18f,
                spineArch = -0.35f * w4,
                headTiltDeg = -w4 * 22f,
                leftEarTiltDeg = w8 * 5f,
                rightEarTiltDeg = -w8 * 5f,
                frontLeftLegDeg = w8 * 44f,
                frontRightLegDeg = -w8 * 44f,
                backLeftLegDeg = -w8 * 38f,
                backRightLegDeg = w8 * 38f,
                frontLeftPawLift = 0.68f,
                frontRightPawLift = 0.68f,
                tailPhase = p * 15f,
                tailExcitement = 1.6f,
                eyeState = CatEyeState.HAPPY_CLOSED,
                mouthOpen = 0.28f,
                blushIntensity = 0.72f,
                squashX = 1f + 0.05f * rollEase,
                squashY = 1f - 0.04f * rollEase,
                pawWiggle = sin(p * 34f) * 0.85f
            )
        }

        PetAction.RUB_WHISKERS -> {
            // Lifts front paws alternatingly up to cheeks/whiskers and tilts head tenderly into the paw
            val leftTurn = p < 0.5f
            val stroke = abs(sin(p * PI.toFloat() * 6f))
            CatArticulationPose(
                offsetXDp = 0f,
                offsetYDp = baseFloorY,
                spineArch = 0.22f,
                headTiltDeg = if (leftTurn) -17f * stroke else 17f * stroke,
                headDipY = 8f * stroke,
                frontLeftPawLift = if (leftTurn) 0.88f * stroke else 0.1f,
                frontRightPawLift = if (!leftTurn) 0.88f * stroke else 0.1f,
                frontLeftLegDeg = if (leftTurn) -35f * stroke else 0f,
                frontRightLegDeg = if (!leftTurn) 35f * stroke else 0f,
                tailPhase = p * 7f,
                eyeState = CatEyeState.HAPPY_CLOSED,
                blushIntensity = 0.68f,
                squashX = 1f + 0.04f * stroke,
                squashY = 1f - 0.03f * stroke,
                pawWiggle = sin(p * 30f) * 0.4f
            )
        }

        PetAction.KNEADING -> {
            // Alternating front paws pressing softly ("making biscuits") with gentle squash & arched spine
            val leftPress = (0.5f + 0.5f * sin(p * PI.toFloat() * 8f))
            val rightPress = (0.5f + 0.5f * sin(p * PI.toFloat() * 8f + PI.toFloat()))
            val squish = abs(sin(p * PI.toFloat() * 8f))
            CatArticulationPose(
                offsetXDp = w8 * 4f,
                offsetYDp = baseFloorY + 4f + 3f * squish,
                spineArch = 0.45f + 0.16f * w8,
                headDipY = 10f + w4 * 4f,
                headTiltDeg = w4 * 8f,
                frontLeftPawLift = (1f - leftPress) * 0.58f,
                frontRightPawLift = (1f - rightPress) * 0.58f,
                frontLeftLegDeg = (leftPress - 0.5f) * 30f,
                frontRightLegDeg = (rightPress - 0.5f) * 30f,
                tailPhase = p * 9f,
                eyeState = CatEyeState.HAPPY_CLOSED,
                blushIntensity = 0.72f,
                squashX = 1f + 0.06f * squish,
                squashY = 1f - 0.05f * squish,
                pawWiggle = cos(p * PI.toFloat() * 8f) * 0.6f
            )
        }

        PetAction.JUMPING_AROUND -> {
            // Bouncy leaping arcs with crouch anticipation & airborne stretch!
            val jumpArc = abs(sin(p * PI.toFloat() * 3f))
            val jumpDir = cos(p * PI.toFloat() * 3f)
            val jumpX = sin(p * PI.toFloat() * 2f) * (stageWidthDp * 0.24f)
            val jumpY = baseFloorY - jumpArc * (stageHeightDp * 0.28f)
            val isAirborne = jumpArc > 0.28f
            CatArticulationPose(
                offsetXDp = jumpX,
                offsetYDp = jumpY,
                bodyRotationDeg = jumpDir * 19f,
                spineArch = if (jumpArc > 0.4f) -0.35f else 0.4f,
                bodyStretch = if (jumpArc > 0.3f) 0.28f * jumpArc else -0.15f,
                headTiltDeg = jumpDir * 8f,
                earTwitchDeg = jumpArc * 10f,
                frontLeftLegDeg = -46f * jumpArc,
                frontRightLegDeg = -32f * jumpArc,
                backLeftLegDeg = 46f * jumpArc,
                backRightLegDeg = 36f * jumpArc,
                tailPhase = p * 20f,
                tailExcitement = 1.85f,
                eyeState = CatEyeState.WIDE_PLAYFUL,
                squashX = if (isAirborne) 1f - 0.08f * jumpArc else 1.11f,
                squashY = if (isAirborne) 1f + 0.10f * jumpArc else 0.89f
            )
        }

        PetAction.ULTRA_ZOOMIES -> {
            // ULTRA ZOOMIES: Cat goes so completely crazy ricocheting off walls & ceiling that it can't even see where it's going!
            val zoomX = sin(p * PI.toFloat() * 9f) * (stageWidthDp * 0.38f)
            val zoomY = baseFloorY - abs(sin(p * PI.toFloat() * 7f)) * (stageHeightDp * 0.62f)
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

        PetAction.CATCH_BALL -> {
            // Pounces on the woolen yarn ball, then rolls its paw over the ball while dipping head to bite it!
            val pounceDone = p >= 0.32f
            val catX = if (!pounceDone) {
                (p / 0.32f) * (stageWidthDp * 0.08f)
            } else {
                stageWidthDp * 0.08f + sin((p - 0.32f) * PI.toFloat() * 4f) * 6f
            }
            val pounceHop = if (!pounceDone) sin((p / 0.32f) * PI.toFloat()) * 42f else 0f
            val pawRollCycle = if (pounceDone) (0.5f + 0.5f * sin((p - 0.32f) * PI.toFloat() * 10f)) else 0f
            val biteCycle = if (pounceDone) abs(sin((p - 0.32f) * PI.toFloat() * 6f)) else 0f

            CatArticulationPose(
                offsetXDp = catX,
                offsetYDp = baseFloorY - pounceHop + (if (pounceDone) 8f else 0f),
                bodyRotationDeg = if (!pounceDone) 10f else -4f,
                spineArch = if (!pounceDone) -0.3f else 0.35f + biteCycle * 0.15f,
                bodyStretch = if (!pounceDone) 0.2f else 0f,
                // Dips head down and reaches toward the woolen ball to bite/tug it!
                headDipY = if (pounceDone) 22f + biteCycle * 10f else 0f,
                headReachX = if (pounceDone) 16f else 0f,
                headTiltDeg = if (pounceDone) sin(p * PI.toFloat() * 10f) * 14f else 0f,
                // Right front paw reaches out and rolls back and forth over the woolen ball!
                frontRightPawLift = if (pounceDone) 0.45f + pawRollCycle * 0.45f else 0.3f,
                frontRightLegDeg = if (pounceDone) -38f - pawRollCycle * 28f else -30f,
                frontLeftLegDeg = if (pounceDone) 12f else -25f,
                tailPhase = p * 16f,
                tailExcitement = 1.7f,
                eyeState = CatEyeState.WIDE_PLAYFUL,
                mouthOpen = if (pounceDone) (0.35f + biteCycle * 0.65f) else 0.2f
            )
        }

        PetAction.SCRATCH_WALL -> {
            // Moves right up to the Cat Tree sisal post and reaches high enough to scratch the sisal post!
            val targetX = -stageWidthDp * 0.25f
            val targetRiseY = stageHeightDp * 0.22f
            val reach = when {
                p < 0.2f -> p / 0.2f
                p > 0.85f -> (1f - p) / 0.15f
                else -> 1f
            }
            val scratchStroke = sin(p * PI.toFloat() * 14f)
            CatArticulationPose(
                offsetXDp = targetX * reach,
                offsetYDp = baseFloorY - targetRiseY * reach,
                bodyRotationDeg = -16f * reach,
                spineArch = 0.28f * reach,
                bodyStretch = 0.24f * reach,
                headTiltDeg = -14f * reach,
                headDipY = -14f * reach,
                frontLeftPawLift = (0.75f + 0.25f * scratchStroke) * reach,
                frontRightPawLift = (0.75f - 0.25f * scratchStroke) * reach,
                frontLeftLegDeg = (42f + scratchStroke * 28f) * reach,
                frontRightLegDeg = (42f - scratchStroke * 28f) * reach,
                tailPhase = p * 12f,
                tailExcitement = 1.4f,
                eyeState = CatEyeState.WIDE_PLAYFUL,
                showClaws = reach > 0.45f
            )
        }

        PetAction.CLIMB_WALL -> {
            // Climbs straight up the Cat Tree (at x = 0.20 * w) so paws stand on topPlatformY (0.30 * h) and bats the pom-pom!
            val treeX = -stageWidthDp * 0.30f
            val climbProgress = when {
                p < 0.40f -> p / 0.40f
                p < 0.80f -> 1f
                else -> (1f - p) / 0.20f
            }
            val onTop = p in 0.40f..0.80f
            val maxClimbY = stageHeightDp * 0.56f
            val scurry = sin(p * PI.toFloat() * 18f)

            CatArticulationPose(
                offsetXDp = treeX * climbProgress.coerceAtLeast(if (p < 0.92f) 0.90f else 0f),
                offsetYDp = baseFloorY - maxClimbY * climbProgress,
                bodyRotationDeg = when {
                    p < 0.40f -> 18f + scurry * 5f
                    onTop -> 0f
                    else -> -16f
                },
                spineArch = if (onTop) 0.2f else -0.2f,
                bodyStretch = if (onTop) 0f else 0.18f,
                headTiltDeg = if (onTop) sin(p * PI.toFloat() * 8f) * 14f else 0f,
                frontLeftLegDeg = if (onTop) 0f else scurry * 40f,
                frontRightLegDeg = if (onTop) (-45f * abs(w8)) else -scurry * 40f,
                frontRightPawLift = if (onTop) 0.78f * abs(w8) else 0.3f,
                backLeftLegDeg = if (onTop) 0f else -scurry * 38f,
                backRightLegDeg = if (onTop) 0f else scurry * 38f,
                tailPhase = p * 16f,
                tailExcitement = 1.6f,
                eyeState = CatEyeState.WIDE_PLAYFUL
            )
        }

        PetAction.CHASE_LASER -> {
            // Darts left and right in low hunter crouch chasing the red laser dot!
            val dartX = sin(p * PI.toFloat() * 4f) * (stageWidthDp * 0.26f)
            val dartY = baseFloorY + cos(p * PI.toFloat() * 6f) * 16f
            CatArticulationPose(
                offsetXDp = dartX,
                offsetYDp = dartY,
                spineArch = -0.35f,
                bodyStretch = 0.18f,
                headDipY = 14f,
                headReachX = cos(p * PI.toFloat() * 4f) * 18f,
                frontLeftLegDeg = w12 * 42f,
                frontRightLegDeg = -w12 * 42f,
                backLeftLegDeg = -w12 * 42f,
                backRightLegDeg = w12 * 42f,
                tailPhase = p * 22f,
                tailExcitement = 1.9f,
                eyeState = CatEyeState.WIDE_PLAYFUL
            )
        }

        PetAction.FEATHER_WAND -> {
            // Acrobatic leaps upward swatting, catching, and actively biting down on the dangling feather!
            val leap = abs(sin(p * PI.toFloat() * 2f))
            val bitePhase = if (leap > 0.40f) abs(sin(p * PI.toFloat() * 8f)) else 0f
            CatArticulationPose(
                offsetXDp = sin(p * PI.toFloat() * 2f) * 28f,
                offsetYDp = baseFloorY - leap * (stageHeightDp * 0.25f),
                bodyRotationDeg = sin(p * PI.toFloat() * 4f) * 14f,
                spineArch = if (leap > 0.40f) 0.25f else -0.2f * leap,
                bodyStretch = 0.25f * leap,
                headDipY = if (leap > 0.40f) -18f - bitePhase * 8f else -14f * leap,
                headReachX = sin(p * PI.toFloat() * 4f) * 12f,
                headTiltDeg = if (leap > 0.40f) sin(p * PI.toFloat() * 10f) * 16f else 0f,
                frontLeftPawLift = 0.85f * leap,
                frontRightPawLift = 0.85f * leap,
                frontLeftLegDeg = -45f * leap,
                frontRightLegDeg = 45f * leap,
                tailPhase = p * 16f,
                tailExcitement = 1.8f,
                eyeState = if (leap > 0.50f) CatEyeState.HAPPY_CLOSED else CatEyeState.WIDE_PLAYFUL,
                mouthOpen = if (leap > 0.35f) (0.45f + bitePhase * 0.55f) else 0.1f
            )
        }

        PetAction.CHASE_SHADOW -> {
            // Hilarious shadow chase: cat stalks its own dark shadow on the floor, jumps, and whirls around in high-speed circles chasing after it!
            val spinPhase = when {
                p < 0.22f -> 0f
                p < 0.82f -> ((p - 0.22f) / 0.60f)
                else -> 1f
            }
            val stalk = if (p < 0.22f) (p / 0.22f) else 0f
            val whirlX = if (spinPhase > 0f && p < 0.82f) sin(spinPhase * PI.toFloat() * 6f) * (stageWidthDp * 0.22f) else stalk * (stageWidthDp * 0.08f)
            val whirlY = if (spinPhase > 0f && p < 0.82f) cos(spinPhase * PI.toFloat() * 6f) * 14f else 0f
            val pawBounce = abs(sin(p * PI.toFloat() * 12f))
            CatArticulationPose(
                offsetXDp = whirlX,
                offsetYDp = baseFloorY + whirlY,
                bodyRotationDeg = if (spinPhase > 0f) spinPhase * 1080f else stalk * 8f,
                spineArch = if (spinPhase > 0f) 0.35f else -0.30f * stalk,
                bodyStretch = if (spinPhase > 0f) 0.15f else 0.20f * stalk,
                headDipY = if (spinPhase > 0f) 22f else 18f * stalk,
                headTiltDeg = if (spinPhase > 0f) sin(p * PI.toFloat() * 14f) * 18f else 0f,
                frontLeftPawLift = if (spinPhase > 0f) 0.75f * pawBounce else 0.3f,
                frontRightPawLift = if (spinPhase > 0f) 0.75f * (1f - pawBounce) else 0.3f,
                frontLeftLegDeg = -35f * pawBounce,
                frontRightLegDeg = 35f * (1f - pawBounce),
                tailPhase = p * 26f,
                tailExcitement = 2.0f,
                eyeState = CatEyeState.WIDE_PLAYFUL,
                mouthOpen = if (spinPhase > 0f) pawBounce * 0.6f else 0f,
                showClaws = spinPhase > 0f
            )
        }

        PetAction.CARDBOARD_BOX -> {
            // Rides inside the Cardboard Box Train as the user pulls it left or right by the rope!
            val trainX = boxTrainXFraction * stageWidthDp
            val rumble = sin(p * PI.toFloat() * 16f) * 1.8f
            CatArticulationPose(
                offsetXDp = trainX,
                offsetYDp = baseFloorY + 6f + rumble,
                scaleX = 0.92f,
                scaleY = 0.84f,
                spineArch = 0.25f,
                headDipY = 8f,
                headReachX = boxTrainDirection * 10f,
                headTiltDeg = boxTrainDirection * 8f + sin(p * PI.toFloat() * 6f) * 5f,
                frontLeftPawLift = 0.35f,
                frontRightPawLift = 0.35f,
                earTwitchDeg = w8 * 8f,
                tailPhase = p * 12f,
                tailExcitement = 1.2f,
                eyeState = CatEyeState.WIDE_PLAYFUL
            )
        }

        PetAction.KNOCK_WATER_CUP -> {
            // Jumps onto a random prop where a cup of water spawns, swats it down with its paw, watches it dry fast!
            val propOffsetX = when (waterCupPropIndex) {
                0 -> -stageWidthDp * 0.29f // Left Cat Tree Mid-Perch
                1 -> stageWidthDp * 0.04f  // Center Furniture (Sofa / Bed / Bench / Throne)
                else -> stageWidthDp * 0.22f // Right Table / Ledge
            }
            val propRiseY = when (waterCupPropIndex) {
                0 -> stageHeightDp * 0.34f
                1 -> stageHeightDp * 0.27f
                else -> stageHeightDp * 0.25f
            }
            val onPropFactor = when {
                p < 0.22f -> p / 0.22f
                p < 0.78f -> 1f
                else -> (1f - p) / 0.22f
            }
            val jumpHop = when {
                p < 0.22f -> sin((p / 0.22f) * PI.toFloat()) * 28f
                p > 0.78f -> sin(((p - 0.78f) / 0.22f) * PI.toFloat()) * 24f
                else -> 0f
            }
            val swatWindow = if (p in 0.26f..0.46f) sin(((p - 0.26f) / 0.20f) * PI.toFloat()) else 0f
            val watchingFall = p in 0.44f..0.78f

            CatArticulationPose(
                offsetXDp = propOffsetX * onPropFactor,
                offsetYDp = baseFloorY - propRiseY * onPropFactor - jumpHop,
                spineArch = if (watchingFall) 0.3f else -0.15f * swatWindow,
                headDipY = if (watchingFall) 20f else 4f,
                headReachX = if (swatWindow > 0f || watchingFall) 12f else 0f,
                headTiltDeg = if (watchingFall) 14f else -8f * swatWindow,
                frontRightPawLift = swatWindow * 0.90f,
                frontRightLegDeg = -55f * swatWindow,
                tailPhase = p * 15f,
                tailExcitement = 1.6f,
                eyeState = CatEyeState.WIDE_PLAYFUL,
                showClaws = swatWindow > 0.4f
            )
        }

        PetAction.SLEEP_NAP -> {
            // Curls up into a cozy croissant ball with slow breathing and sleepy eyes
            val napBreath = sin(p * PI.toFloat() * 4f)
            CatArticulationPose(
                offsetXDp = 0f,
                offsetYDp = baseFloorY + 18f,
                spineArch = 0.65f + napBreath * 0.08f,
                bodyStretch = -0.22f,
                headDipY = 22f,
                headTiltDeg = 18f,
                frontLeftPawLift = 0.4f,
                frontRightPawLift = 0.4f,
                tailPhase = p * 3f,
                tailExcitement = 0.3f,
                eyeState = CatEyeState.SLEEPY
            )
        }

        PetAction.FEED_MILK, PetAction.FEED_FISH -> {
            // Crouches on the floor and dips head directly into the aligned Milk Bowl / Fish Bowl!
            val chew = abs(sin(p * PI.toFloat() * 8f))
            CatArticulationPose(
                offsetXDp = 0f,
                offsetYDp = baseFloorY + 10f,
                spineArch = 0.30f,
                headDipY = 26f + chew * 8f,
                headReachX = 0f,
                headTiltDeg = sin(p * PI.toFloat() * 6f) * 6f,
                tailPhase = p * 12f,
                tailExcitement = 1.3f,
                eyeState = CatEyeState.HAPPY_CLOSED,
                mouthOpen = chew * 0.85f
            )
        }

        PetAction.TOILET_BREAK -> {
            // Sits directly inside the aligned floor Toilet Litter Box, then hops out in relief!
            val reliefHop = if (p > 0.75f) abs(sin((p - 0.75f) * PI.toFloat() * 4f)) * 28f else 0f
            CatArticulationPose(
                offsetXDp = 0f,
                offsetYDp = baseFloorY + (if (p < 0.75f) -4f else -reliefHop),
                spineArch = if (p < 0.75f) 0.55f else 0f,
                tailPhase = p * 10f,
                eyeState = if (p < 0.75f) CatEyeState.NORMAL else CatEyeState.HAPPY_CLOSED
            )
        }

        PetAction.SHOWER_BREAK -> {
            // Sits inside the Bathtub on the left while the camera scrolls left, then shakes dry!
            val isShakingDry = p > 0.74f
            val shake = if (isShakingDry) sin(p * PI.toFloat() * 28f) else 0f
            CatArticulationPose(
                offsetXDp = shake * 8f,
                offsetYDp = baseFloorY - 4f,
                bodyRotationDeg = shake * 12f,
                headTiltDeg = if (isShakingDry) -shake * 22f else w4 * 6f,
                earTwitchDeg = if (isShakingDry) shake * 18f else 0f,
                tailPhase = p * 14f,
                eyeState = CatEyeState.HAPPY_CLOSED
            )
        }

        PetAction.CATIO_TUBE -> {
            // 1. Climbs up the Stacked Wooden Shelves of the Left Winter Tree (p = 0.00..0.28)
            // 2. Walks naturally at 100% scale through the resized Overhead Catio Pipe (p = 0.28..0.68)
            // 3. Perches on top of the Right Winter Tree Tower & bats the hanging toy (p = 0.68..0.82)
            // 4. Hops down the Stacked Wooden Shelves of the Right Tower back to the floor (p = 0.82..1.00)
            val catio = computeCatioLayoutDp(stageWidthDp, stageHeightDp)
            val leftTowerX = catio.leftCenterXDp - stageWidthDp * 0.5f
            val rightTowerX = catio.rightCenterXDp - stageWidthDp * 0.5f
            val topShelfRiseY = catio.catFloorPawsYDp - catio.topShelfYDp
            val stepScurry = sin(p * PI.toFloat() * 20f)

            val catX: Float
            val riseY: Float
            val rotDeg: Float
            val archVal: Float

            when {
                p < 0.28f -> {
                    val t = (p / 0.28f).coerceIn(0f, 1f)
                    val shelfHop = abs(sin(t * PI.toFloat() * 3f)) * 10f
                    catX = leftTowerX * (t / 0.28f).coerceAtMost(1f)
                    riseY = topShelfRiseY * t + shelfHop
                    rotDeg = 12f + stepScurry * 4f
                    archVal = -0.18f
                }
                p < 0.68f -> {
                    val tubeT = ((p - 0.28f) / 0.40f).coerceIn(0f, 1f)
                    catX = leftTowerX + (rightTowerX - leftTowerX) * tubeT
                    // Gentle walking stride bob inside the big tube while keeping full 1.0x size
                    val strideBob = abs(sin(tubeT * PI.toFloat() * 6f)) * 4f
                    riseY = topShelfRiseY + strideBob
                    rotDeg = 0f
                    archVal = -0.14f
                }
                p < 0.82f -> {
                    catX = rightTowerX
                    riseY = topShelfRiseY
                    rotDeg = 0f
                    archVal = 0.22f
                }
                else -> {
                    val downT = ((p - 0.82f) / 0.18f).coerceIn(0f, 1f)
                    val shelfHop = abs(sin(downT * PI.toFloat() * 3f)) * 9f
                    catX = rightTowerX * (1f - downT)
                    riseY = topShelfRiseY * (1f - downT) + shelfHop
                    rotDeg = -12f
                    archVal = -0.12f
                }
            }

            val onRightTop = p in 0.68f..0.82f
            val inTube = p in 0.28f..0.68f

            CatArticulationPose(
                offsetXDp = catX,
                offsetYDp = baseFloorY - riseY,
                scaleX = 1f,
                scaleY = 1f,
                bodyRotationDeg = rotDeg,
                spineArch = archVal,
                bodyStretch = if (inTube) 0.16f else 0.08f,
                headReachX = if (inTube) 10f else 0f,
                headDipY = if (inTube) 4f else 0f,
                headTiltDeg = if (onRightTop) sin(p * PI.toFloat() * 10f) * 14f else 0f,
                frontLeftLegDeg = if (onRightTop) (-42f * abs(w8)) else stepScurry * 34f,
                frontRightLegDeg = if (onRightTop) 0f else -stepScurry * 34f,
                frontLeftPawLift = if (onRightTop) 0.78f * abs(w8) else 0.30f,
                backLeftLegDeg = if (onRightTop) 0f else -stepScurry * 32f,
                backRightLegDeg = if (onRightTop) 0f else stepScurry * 32f,
                tailPhase = p * 20f,
                tailExcitement = 1.8f,
                eyeState = CatEyeState.WIDE_PLAYFUL
            )
        }

        PetAction.WAIT_AND_POUNCE -> {
            // 1. Enter stealth crouch on left-center (0.00..0.18)
            // 2. Watch & track target with subtle pre-pounce butt wiggle (0.18..0.52)
            // 3. Parabolic pounce leap onto the target (0.52..0.72)
            // 4. Cushioned catch landing (0.72..0.86)
            // 5. Smooth recovery trot back to center idle (0.86..1.00)
            val crouchX = -(stageWidthDp * 0.18f).coerceAtLeast(36f)
            val catchX = (stageWidthDp * 0.20f).coerceAtLeast(42f)
            val maxArc = minOf(stageHeightDp * 0.28f, 92f)
            val targetScurryX = catchX + sin(p * PI.toFloat() * 10f) * 10f

            when {
                p < 0.18f -> {
                    val enterT = smoothStep01(p / 0.18f)
                    val step = sin(enterT * PI.toFloat() * 4f)
                    CatArticulationPose(
                        offsetXDp = crouchX * enterT,
                        offsetYDp = baseFloorY + 6f * enterT,
                        spineArch = -0.34f * enterT,
                        bodyStretch = -0.18f * enterT,
                        headDipY = 18f * enterT,
                        headReachX = 6f * enterT,
                        frontLeftLegDeg = step * 18f * (1f - enterT),
                        frontRightLegDeg = -step * 18f * (1f - enterT),
                        tailPhase = p * 12f,
                        tailExcitement = 1.2f,
                        eyeState = CatEyeState.WIDE_PLAYFUL
                    )
                }
                p < 0.52f -> {
                    val trackT = (p - 0.18f) / 0.34f
                    val wiggle = sin(trackT * PI.toFloat() * 10f)
                    val trackTilt = ((targetScurryX - crouchX) / stageWidthDp.coerceAtLeast(180f)) * 18f
                    CatArticulationPose(
                        offsetXDp = crouchX + wiggle * 2.5f,
                        offsetYDp = baseFloorY + 8f,
                        spineArch = -0.38f + wiggle * 0.06f,
                        bodyStretch = -0.20f,
                        headDipY = 20f,
                        headReachX = 9f,
                        headTiltDeg = -trackTilt + sin(trackT * PI.toFloat() * 4f) * 4f,
                        earTwitchDeg = sin(trackT * PI.toFloat() * 14f) * 6f,
                        frontLeftPawLift = if (trackT > 0.6f) 0.16f else 0f,
                        tailPhase = p * 24f,
                        tailExcitement = 1.7f,
                        eyeState = CatEyeState.WIDE_PLAYFUL,
                        squashX = 1.10f + wiggle * 0.03f,
                        squashY = 0.90f - wiggle * 0.02f
                    )
                }
                p < 0.72f -> {
                    val leapT = ((p - 0.52f) / 0.20f).coerceIn(0f, 1f)
                    val smoothLeap = smoothStep01(leapT)
                    val arcY = sin(leapT * PI.toFloat()) * maxArc
                    val tiltDeg = cos(leapT * PI.toFloat()) * -16f
                    CatArticulationPose(
                        offsetXDp = crouchX + (catchX - crouchX) * smoothLeap,
                        offsetYDp = baseFloorY - arcY,
                        bodyRotationDeg = tiltDeg,
                        spineArch = -0.22f,
                        bodyStretch = 0.34f,
                        headDipY = 6f,
                        headReachX = 12f,
                        frontLeftPawLift = 0.45f,
                        frontRightPawLift = 0.45f,
                        frontLeftLegDeg = -52f,
                        frontRightLegDeg = -44f,
                        backLeftLegDeg = 46f,
                        backRightLegDeg = 40f,
                        tailPhase = p * 26f,
                        tailExcitement = 2.0f,
                        eyeState = CatEyeState.WIDE_PLAYFUL,
                        showClaws = true,
                        squashX = 0.91f,
                        squashY = 1.11f
                    )
                }
                p < 0.86f -> {
                    val landT = ((p - 0.72f) / 0.14f).coerceIn(0f, 1f)
                    val squash = sin(landT * PI.toFloat())
                    CatArticulationPose(
                        offsetXDp = catchX,
                        offsetYDp = baseFloorY + 6f * squash,
                        spineArch = 0.28f * squash,
                        bodyStretch = -0.10f * squash,
                        squashX = 1f + 0.14f * squash,
                        squashY = 1f - 0.12f * squash,
                        headDipY = 12f * squash,
                        frontLeftPawLift = 0.25f * squash,
                        tailPhase = p * 14f,
                        tailExcitement = 1.4f,
                        eyeState = CatEyeState.HAPPY_CLOSED,
                        mouthOpen = 0.35f
                    )
                }
                else -> {
                    val recT = smoothStep01((p - 0.86f) / 0.14f)
                    val trotFade = 1f - recT
                    val hop = abs(sin(recT * PI.toFloat() * 3f)) * 5f * trotFade
                    val gait = sin(recT * PI.toFloat() * 6f) * 24f * trotFade
                    CatArticulationPose(
                        offsetXDp = catchX * trotFade,
                        offsetYDp = baseFloorY - hop,
                        spineArch = 0.10f * trotFade,
                        frontLeftLegDeg = gait,
                        frontRightLegDeg = -gait,
                        backLeftLegDeg = -gait * 0.85f,
                        backRightLegDeg = gait * 0.85f,
                        tailPhase = p * 10f,
                        tailExcitement = 1.0f,
                        eyeState = CatEyeState.HAPPY_CLOSED
                    )
                }
            }
        }

        PetAction.GO_HIDE_BURST -> {
            // Expressive 7-phase Hide & Burst interacting ONLY with persistent room objects:
            // 1. Curious look around & decision (0.00..0.16)
            // 2. Expressive travel (trot / sneak / pounce-hop) to object edge or shelter doorway (0.16..0.34)
            // 3. Visibly enter behind/inside the persistent room object until fully concealed (0.34..0.44)
            // 4. Concealed & mischievous peek out (0.44..0.64)
            // 5. Burst anticipation (object shakes + ears, tail, and paws emerge first!) (0.64..0.74)
            // 6. Energetic, playful burst out into the open room (0.74..0.87)
            // 7. Proud celebration, stretch / playful bounce & smooth return to idle (0.87..1.00)
            val spot = computeRoomHidingSpotDp(selectedRoom, stageWidthDp, stageHeightDp, hideSpotIndex)
            val entryOffsetX = spot.entryXDp - stageWidthDp * 0.5f
            val hideOffsetX = spot.hideCenterXDp - stageWidthDp * 0.5f
            val entryOffsetY = (spot.concealedCatCenterYDp + 14f) - stageHeightDp * 0.5f
            val concealedOffsetY = spot.concealedCatCenterYDp - stageHeightDp * 0.5f
            val peekOffsetY = spot.peekCatCenterYDp - stageHeightDp * 0.5f
            val burstApexOffsetY = spot.burstApexYDp - stageHeightDp * 0.5f
            val travelDir = if (entryOffsetX >= 0f) 1f else -1f
            val variant = ((hideVariantIndex % 3) + 3) % 3

            val preBurstX = if (spot.enterFromRight) {
                hideOffsetX + (entryOffsetX - hideOffsetX) * 0.55f
            } else {
                hideOffsetX
            }
            val preBurstY = concealedOffsetY + (peekOffsetY - concealedOffsetY) * 0.85f

            when {
                p < 0.16f -> {
                    // Phase 1: Look left, look right, spot the persistent hiding place & show interest!
                    val t = (p / 0.16f).coerceIn(0f, 1f)
                    val headTilt: Float
                    val headReach: Float
                    val crouchArch: Float
                    when {
                        t < 0.35f -> {
                            val lt = sin((t / 0.35f) * PI.toFloat())
                            headTilt = -15f * lt
                            headReach = -6f * lt
                            crouchArch = 0.05f * lt
                        }
                        t < 0.70f -> {
                            val rt = sin(((t - 0.35f) / 0.35f) * PI.toFloat())
                            headTilt = 15f * rt
                            headReach = 6f * rt
                            crouchArch = 0.05f * rt
                        }
                        else -> {
                            val lockT = smoothStep01((t - 0.70f) / 0.30f)
                            headTilt = travelDir * 11f * lockT
                            headReach = travelDir * 9f * lockT
                            crouchArch = -0.20f * lockT
                        }
                    }
                    CatArticulationPose(
                        offsetXDp = 0f,
                        offsetYDp = baseFloorY,
                        spineArch = crouchArch,
                        headTiltDeg = headTilt,
                        headReachX = headReach,
                        earTwitchDeg = sin(t * PI.toFloat() * 8f) * 11f,
                        tailPhase = p * 16f,
                        tailExcitement = 1.25f,
                        eyeState = CatEyeState.WIDE_PLAYFUL
                    )
                }

                p < 0.34f -> {
                    // Phase 2: Physical continuous travel to the object's side edge or shelter doorway
                    val t = smoothStep01((p - 0.16f) / 0.18f)
                    val gait = sin(t * PI.toFloat() * 8f)
                    val approachHop = when (variant) {
                        1 -> abs(gait) * 2.5f                     // Mischievous low sneak
                        2 -> abs(sin(t * PI.toFloat() * 2f)) * 16f // Eager playful pounce-hops
                        else -> abs(gait) * 6.5f                  // Confident bouncy trot
                    }
                    val crouchArch = if (variant == 1) -0.32f else -0.10f
                    val stretch = if (variant == 2) 0.18f * abs(sin(t * PI.toFloat() * 2f)) else 0.06f
                    val strideAmp = if (variant == 1) 20f else 30f
                    CatArticulationPose(
                        offsetXDp = entryOffsetX * t,
                        offsetYDp = baseFloorY + (entryOffsetY - baseFloorY) * t - approachHop,
                        bodyRotationDeg = travelDir * (if (variant == 2) 8f else 4f) * (1f - t * 0.4f),
                        spineArch = crouchArch,
                        bodyStretch = stretch,
                        headDipY = if (variant == 1) 12f else 4f,
                        headReachX = travelDir * 7f,
                        frontLeftLegDeg = gait * strideAmp,
                        frontRightLegDeg = -gait * strideAmp,
                        backLeftLegDeg = -gait * (strideAmp * 0.85f),
                        backRightLegDeg = gait * (strideAmp * 0.85f),
                        tailPhase = p * 22f,
                        tailExcitement = 1.45f,
                        eyeState = CatEyeState.WIDE_PLAYFUL
                    )
                }

                p < 0.44f -> {
                    // Phase 3: Slip around edge / through doorway completely behind the persistent object
                    val t = smoothStep01((p - 0.34f) / 0.10f)
                    val step = sin(t * PI.toFloat() * 4f) * (1f - t)
                    CatArticulationPose(
                        offsetXDp = entryOffsetX + (hideOffsetX - entryOffsetX) * t,
                        offsetYDp = entryOffsetY + (concealedOffsetY - entryOffsetY) * t,
                        spineArch = 0.50f * t,
                        bodyStretch = -0.22f * t,
                        headDipY = 28f * t,
                        frontLeftLegDeg = step * 20f,
                        frontRightLegDeg = -step * 20f,
                        tailPhase = p * 12f,
                        tailExcitement = 0.7f * (1f - t),
                        tailTuck = t,
                        eyeState = CatEyeState.WIDE_PLAYFUL
                    )
                }

                p < 0.64f -> {
                    // Phase 4: Completely hidden behind object, occasionally peeking mischievously out!
                    val peekAmount = if (p in 0.48f..0.59f) {
                        sin(((p - 0.48f) / 0.11f) * PI.toFloat())
                    } else {
                        0f
                    }
                    val peekX = if (spot.enterFromRight) {
                        hideOffsetX + (entryOffsetX - hideOffsetX) * 0.48f * peekAmount
                    } else {
                        hideOffsetX
                    }
                    val peekY = concealedOffsetY + (peekOffsetY - concealedOffsetY) * (if (spot.enterFromRight) 0.55f else 1f) * peekAmount
                    CatArticulationPose(
                        offsetXDp = peekX,
                        offsetYDp = peekY,
                        spineArch = 0.50f - 0.28f * peekAmount,
                        bodyStretch = -0.22f + 0.14f * peekAmount,
                        headDipY = 28f - 24f * peekAmount,
                        headTiltDeg = sin(((p - 0.48f) / 0.11f).coerceIn(0f, 1f) * PI.toFloat() * 2f) * 11f * peekAmount,
                        earTwitchDeg = sin(p * PI.toFloat() * 22f) * 12f * peekAmount,
                        tailPhase = p * 10f,
                        tailExcitement = 0.5f,
                        tailTuck = 1f,
                        eyeState = CatEyeState.WIDE_PLAYFUL
                    )
                }

                p < 0.74f -> {
                    // Phase 5: Burst anticipation (object shakes!) — ears, tail & paws appear first!
                    val t = ((p - 0.64f) / 0.10f).coerceIn(0f, 1f)
                    val emergeT = smoothStep01(((t - 0.32f) / 0.68f).coerceIn(0f, 1f))
                    val rattle = sin(t * PI.toFloat() * 10f) * 2.5f * (1f - emergeT * 0.4f)
                    val curX = if (spot.enterFromRight) {
                        hideOffsetX + (entryOffsetX - hideOffsetX) * 0.55f * emergeT
                    } else {
                        hideOffsetX
                    }
                    CatArticulationPose(
                        offsetXDp = curX + rattle,
                        offsetYDp = concealedOffsetY + (peekOffsetY - concealedOffsetY) * 0.85f * emergeT,
                        spineArch = 0.50f - 0.68f * emergeT,
                        bodyStretch = -0.22f + 0.30f * emergeT,
                        headDipY = 28f - 22f * emergeT,
                        earTwitchDeg = sin(t * PI.toFloat() * 12f) * 10f,
                        frontLeftPawLift = 0.76f * emergeT,
                        frontRightPawLift = 0.76f * emergeT,
                        frontLeftLegDeg = -34f * emergeT,
                        frontRightLegDeg = 34f * emergeT,
                        tailPhase = p * 28f,
                        tailExcitement = 1.8f,
                        tailTuck = 1f - 0.85f * emergeT,
                        eyeState = CatEyeState.WIDE_PLAYFUL,
                        showClaws = false
                    )
                }

                p < 0.87f -> {
                    // Phase 6: Energetic, playful burst out from the exact hiding spot onto the rug!
                    val t = ((p - 0.74f) / 0.13f).coerceIn(0f, 1f)
                    val smoothT = smoothStep01(t)
                    val oneMinus = 1f - t
                    val ctrlY = burstApexOffsetY * 2f - 0.5f * (preBurstY + baseFloorY)
                    val arcY = (oneMinus * oneMinus * preBurstY) +
                        (2f * oneMinus * t * ctrlY) +
                        (t * t * baseFloorY)
                    val airEnv = sin(t * PI.toFloat())
                    CatArticulationPose(
                        offsetXDp = preBurstX * (1f - smoothT),
                        offsetYDp = arcY,
                        bodyRotationDeg = -travelDir * cos(t * PI.toFloat()) * 13f * airEnv,
                        spineArch = -0.24f * airEnv,
                        bodyStretch = 0.32f * airEnv,
                        frontLeftPawLift = 0.88f * airEnv,
                        frontRightPawLift = 0.85f * airEnv,
                        frontLeftLegDeg = -44f * airEnv,
                        frontRightLegDeg = 40f * airEnv,
                        backLeftLegDeg = 40f * airEnv,
                        backRightLegDeg = -36f * airEnv,
                        tailPhase = p * 34f,
                        tailExcitement = 2.2f,
                        tailTuck = 0f,
                        eyeState = CatEyeState.WIDE_PLAYFUL,
                        mouthOpen = 0.72f * airEnv,
                        showClaws = false // Playful pink-bean burst, never aggressive!
                    )
                }

                else -> {
                    // Phase 7: Confident celebration, proud stretch or playful bounce, then smooth settle to idle!
                    val t = ((p - 0.87f) / 0.13f).coerceIn(0f, 1f)
                    val fadeOut = 1f - smoothStep01(((t - 0.75f) / 0.25f).coerceIn(0f, 1f))
                    val env = sin(t * PI.toFloat())
                    when (variant) {
                        1 -> {
                            // Joyful double victory hop with pink beans
                            val hop = abs(sin(t * PI.toFloat() * 2f))
                            CatArticulationPose(
                                offsetXDp = 0f,
                                offsetYDp = baseFloorY - hop * 15f * fadeOut,
                                spineArch = 0.18f * env,
                                headTiltDeg = sin(t * PI.toFloat() * 4f) * 10f * fadeOut,
                                frontLeftPawLift = 0.48f * hop * fadeOut,
                                frontRightPawLift = 0.42f * hop * fadeOut,
                                tailPhase = p * 20f,
                                tailExcitement = 1.6f,
                                eyeState = CatEyeState.HAPPY_CLOSED,
                                mouthOpen = 0.25f * env
                            )
                        }
                        2 -> {
                            // Cheeky little victory dash loop & proud return to center
                            val scurryX = sin(t * PI.toFloat() * 2f) * 32f * fadeOut
                            val gait = sin(t * PI.toFloat() * 10f) * 26f * fadeOut
                            CatArticulationPose(
                                offsetXDp = scurryX,
                                offsetYDp = baseFloorY - abs(sin(t * PI.toFloat() * 4f)) * 5f * fadeOut,
                                headTiltDeg = 8f * env,
                                frontLeftLegDeg = gait,
                                frontRightLegDeg = -gait,
                                backLeftLegDeg = -gait * 0.8f,
                                backRightLegDeg = gait * 0.8f,
                                tailPhase = p * 22f,
                                tailExcitement = 1.7f,
                                eyeState = CatEyeState.HAPPY_CLOSED,
                                mouthOpen = 0.22f * env
                            )
                        }
                        else -> {
                            // Proud chest-up cat stretch & beaming smile
                            CatArticulationPose(
                                offsetXDp = 0f,
                                offsetYDp = baseFloorY + 3f * env,
                                spineArch = 0.44f * env,
                                bodyStretch = 0.14f * env,
                                headTiltDeg = 12f * env,
                                earTwitchDeg = sin(t * PI.toFloat() * 6f) * 8f * fadeOut,
                                tailPhase = p * 16f,
                                tailExcitement = 1.6f,
                                eyeState = CatEyeState.HAPPY_CLOSED,
                                mouthOpen = 0.20f * env
                            )
                        }
                    }
                }
            }
        }

        PetAction.MOONWALK -> {
            // Smooth, cheeky backward moonwalk glide across the rug (Secret: 10 tail pets in Living Room!)
            val glideSpan = (stageWidthDp * 0.24f).coerceAtLeast(48f)
            val glideX = when {
                p < 0.45f -> -glideSpan * smoothStep01(p / 0.45f)
                p < 0.85f -> -glideSpan + (glideSpan * 2f) * smoothStep01((p - 0.45f) / 0.40f)
                else -> glideSpan * (1f - smoothStep01((p - 0.85f) / 0.15f))
            }
            val slideStep = sin(p * PI.toFloat() * 14f)
            val groove = sin(p * PI.toFloat() * 7f)
            CatArticulationPose(
                offsetXDp = glideX,
                offsetYDp = baseFloorY - abs(slideStep) * 3f,
                bodyRotationDeg = groove * 5f,
                spineArch = 0.18f,
                headTiltDeg = -groove * 11f,
                frontLeftLegDeg = slideStep * 36f,
                frontRightLegDeg = -slideStep * 36f,
                backLeftLegDeg = -slideStep * 32f,
                backRightLegDeg = slideStep * 32f,
                frontLeftPawLift = if (slideStep > 0.2f) 0.28f else 0f,
                frontRightPawLift = if (slideStep < -0.2f) 0.28f else 0f,
                tailPhase = p * 22f,
                tailExcitement = 1.8f,
                eyeState = CatEyeState.HAPPY_CLOSED,
                mouthOpen = 0.25f
            )
        }

        PetAction.RAINBOW_ZOOMIES -> {
            // Radiant Ghibli rainbow-ribbon joyful zoomies across the room (playful, full 1:1 scale!)
            val spanX = (stageWidthDp * 0.34f).coerceAtLeast(60f)
            val arcH = minOf(stageHeightDp * 0.38f, 124f)
            val fadeEnd = 1f - smoothStep01(((p - 0.86f) / 0.14f).coerceIn(0f, 1f))
            val rx = sin(p * PI.toFloat() * 5f) * spanX * fadeEnd
            val ry = baseFloorY - abs(sin(p * PI.toFloat() * 4f)) * arcH * fadeEnd
            val tilt = cos(p * PI.toFloat() * 5f) * 16f * fadeEnd
            val stride = sin(p * PI.toFloat() * 18f) * fadeEnd
            CatArticulationPose(
                offsetXDp = rx,
                offsetYDp = ry,
                bodyRotationDeg = tilt,
                spineArch = -0.22f * fadeEnd,
                bodyStretch = 0.28f * fadeEnd,
                headTiltDeg = -tilt * 0.4f,
                frontLeftPawLift = 0.72f * fadeEnd,
                frontRightPawLift = 0.72f * fadeEnd,
                frontLeftLegDeg = -42f * fadeEnd + stride * 20f,
                frontRightLegDeg = 38f * fadeEnd - stride * 20f,
                backLeftLegDeg = 40f * fadeEnd,
                backRightLegDeg = -36f * fadeEnd,
                tailPhase = p * 34f,
                tailExcitement = 2.3f,
                eyeState = CatEyeState.WIDE_PLAYFUL,
                mouthOpen = 0.65f * fadeEnd,
                showClaws = false
            )
        }

        PetAction.ROYAL_STRETCH -> {
            // Regal slow sunlit stretch: deep front-paw bow -> proud arch -> beaming chin lift
            val env = sin(p * PI.toFloat())
            val isBow = p < 0.48f
            val bowT = if (isBow) sin((p / 0.48f) * PI.toFloat()) else 0f
            val archT = if (!isBow) sin(((p - 0.48f) / 0.52f) * PI.toFloat()) else 0f
            CatArticulationPose(
                offsetXDp = 0f,
                offsetYDp = baseFloorY + 6f * bowT - 4f * archT,
                spineArch = -0.55f * bowT + 0.68f * archT,
                bodyStretch = 0.34f * bowT - 0.12f * archT,
                headDipY = 22f * bowT - 6f * archT,
                headTiltDeg = 10f * archT,
                frontLeftLegDeg = -46f * bowT,
                frontRightLegDeg = -38f * bowT,
                tailPhase = p * 10f,
                tailExcitement = 1.4f,
                eyeState = CatEyeState.HAPPY_CLOSED,
                mouthOpen = 0.35f * env
            )
        }

        PetAction.GALAXY_PURR -> {
            // Dreamy floating stardust purr moment with gentle levitation bob & blissful smile
            val env = sin(p * PI.toFloat())
            val floatY = sin(p * PI.toFloat() * 4f) * 8f * env
            CatArticulationPose(
                offsetXDp = sin(p * PI.toFloat() * 2f) * 14f * env,
                offsetYDp = baseFloorY - 22f * env + floatY,
                bodyRotationDeg = sin(p * PI.toFloat() * 3f) * 6f * env,
                spineArch = 0.25f * env,
                headTiltDeg = sin(p * PI.toFloat() * 4f) * 12f * env,
                frontLeftPawLift = 0.35f * env,
                frontRightPawLift = 0.35f * env,
                tailPhase = p * 12f,
                tailExcitement = 1.5f,
                eyeState = CatEyeState.HAPPY_CLOSED
            )
        }

        PetAction.LAP_NAP -> {
            // "Aww" Moment: cozily trots forward, circles snugly, curls into a warm lap nap with gentle purr!
            val curl = when {
                p < 0.18f -> smoothStep01(p / 0.18f)
                p < 0.84f -> 1f
                else -> 1f - smoothStep01((p - 0.84f) / 0.16f)
            }
            val breath = sin(p * PI.toFloat() * 6f)
            CatArticulationPose(
                offsetXDp = sin(p * PI.toFloat() * 2f) * 6f * (1f - curl),
                offsetYDp = baseFloorY + 14f * curl - breath * 2f * curl,
                spineArch = 0.62f * curl + breath * 0.06f,
                bodyStretch = -0.22f * curl,
                headDipY = 20f * curl,
                headTiltDeg = 14f * curl,
                frontLeftPawLift = 0.38f * curl,
                frontRightPawLift = 0.38f * curl,
                tailPhase = p * 5f,
                tailExcitement = 0.4f,
                tailTuck = 0.85f * curl,
                eyeState = if (p in 0.25f..0.78f) CatEyeState.SLEEPY else CatEyeState.HAPPY_CLOSED
            )
        }

        PetAction.WATCH_RAIN -> {
            // Secret Raindrop Chaser: looks up at raindrops & playfully bats at falling water droplets!
            val env = sin(p * PI.toFloat())
            val swipe = sin(p * PI.toFloat() * 8f)
            CatArticulationPose(
                offsetXDp = sin(p * PI.toFloat() * 2f) * 32f * env,
                offsetYDp = baseFloorY - abs(swipe) * 14f * env,
                spineArch = -0.18f * env,
                headDipY = -8f * env,
                headTiltDeg = swipe * 16f,
                earTwitchDeg = sin(p * PI.toFloat() * 14f) * 10f,
                frontLeftPawLift = if (swipe > 0f) 0.88f * abs(swipe) else 0.2f * env,
                frontRightPawLift = if (swipe <= 0f) 0.88f * abs(swipe) else 0.2f * env,
                frontLeftLegDeg = if (swipe > 0f) -54f * abs(swipe) else 0f,
                frontRightLegDeg = if (swipe <= 0f) 54f * abs(swipe) else 0f,
                tailPhase = p * 18f,
                tailExcitement = 1.6f,
                eyeState = CatEyeState.WIDE_PLAYFUL
            )
        }

        PetAction.GROOM_PAW -> {
            // Adorably lifts front paw to cheek & washes behind ears, finishing with a happy head shake!
            val env = sin(p * PI.toFloat())
            val lick = abs(sin(p * PI.toFloat() * 7f))
            val useRightPaw = p in 0.48f..0.84f
            val finishShake = if (p > 0.86f) sin((p - 0.86f) / 0.14f * PI.toFloat() * 6f) else 0f
            CatArticulationPose(
                offsetXDp = 0f,
                offsetYDp = baseFloorY + 6f * env,
                spineArch = 0.32f * env,
                bodyStretch = -0.10f * env,
                headTiltDeg = when {
                    p > 0.86f -> finishShake * 18f
                    useRightPaw -> -14f * env + lick * 6f
                    else -> 14f * env - lick * 6f
                },
                headDipY = 12f * env + lick * 4f,
                leftEarTiltDeg = if (!useRightPaw && p <= 0.86f) -16f * env else finishShake * 12f,
                rightEarTiltDeg = if (useRightPaw && p <= 0.86f) 16f * env else -finishShake * 12f,
                frontLeftPawLift = if (!useRightPaw && p <= 0.86f) (0.72f + lick * 0.22f) * env else 0f,
                frontRightPawLift = if (useRightPaw && p <= 0.86f) (0.72f + lick * 0.22f) * env else 0f,
                frontLeftLegDeg = if (!useRightPaw && p <= 0.86f) -36f * env else 0f,
                frontRightLegDeg = if (useRightPaw && p <= 0.86f) 36f * env else 0f,
                tailPhase = p * 7f,
                tailExcitement = 0.65f,
                tailTipCurl = 0.6f * env,
                eyeState = CatEyeState.HAPPY_CLOSED,
                blushIntensity = 0.64f,
                mouthOpen = if (p <= 0.84f) lick * 0.22f else 0f
            )
        }

        PetAction.CURIOUS_LOOK -> {
            // Tilts head adorably left then right with asymmetric perked ears and sparkling tracking eyes!
            val env = sin(p * PI.toFloat())
            val sweep = sin(p * PI.toFloat() * 2f)
            CatArticulationPose(
                offsetXDp = sweep * 8f * env,
                offsetYDp = baseFloorY - 4f * env,
                spineArch = 0.14f * env,
                headTiltDeg = sweep * 19f,
                headReachX = sweep * 6f,
                leftEarTiltDeg = if (sweep < 0f) -14f * abs(sweep) else 8f * abs(sweep),
                rightEarTiltDeg = if (sweep > 0f) 14f * abs(sweep) else -8f * abs(sweep),
                earTwitchDeg = sin(p * PI.toFloat() * 10f) * 6f,
                frontLeftPawLift = if (p in 0.35f..0.72f) 0.28f * env else 0f,
                tailPhase = p * 11f,
                tailExcitement = 1.25f,
                tailTipCurl = 1.0f * env,
                eyeState = CatEyeState.WIDE_PLAYFUL,
                pupilOffsetX = (sweep * 4.2f).coerceIn(-4.5f, 4.5f),
                pupilOffsetY = -1.6f * env,
                blushIntensity = 0.56f
            )
        }

        PetAction.WINDOW_GAZE -> {
            // Trots gently toward the room's sunlit/starry window side, gazes outside with twitching ears, then trots back!
            val windowX = when (selectedRoom) {
                HouseRoom.SUNNY_BEDROOM -> -stageWidthDp * 0.06f
                HouseRoom.OUTDOOR_CATIO -> stageWidthDp * 0.16f
                else -> stageWidthDp * 0.18f
            }
            when {
                p < 0.22f -> {
                    val t = smoothStep01(p / 0.22f)
                    val gait = sin(t * PI.toFloat() * 6f)
                    CatArticulationPose(
                        offsetXDp = windowX * t,
                        offsetYDp = baseFloorY - abs(gait) * 5f,
                        frontLeftLegDeg = gait * 24f,
                        frontRightLegDeg = -gait * 24f,
                        backLeftLegDeg = -gait * 20f,
                        backRightLegDeg = gait * 20f,
                        tailPhase = p * 12f,
                        tailExcitement = 1.1f,
                        tailTipCurl = 0.6f,
                        eyeState = CatEyeState.WIDE_PLAYFUL,
                        pupilOffsetX = if (windowX >= 0f) 3.5f else -3.5f,
                        pupilOffsetY = -2.2f
                    )
                }
                p < 0.78f -> {
                    val t = ((p - 0.22f) / 0.56f).coerceIn(0f, 1f)
                    val track = sin(t * PI.toFloat() * 3f)
                    CatArticulationPose(
                        offsetXDp = windowX,
                        offsetYDp = baseFloorY - 4f,
                        spineArch = 0.18f,
                        headDipY = -9f,
                        headTiltDeg = track * 12f,
                        leftEarTiltDeg = -8f + track * 6f,
                        rightEarTiltDeg = 8f + track * 6f,
                        earTwitchDeg = sin(t * PI.toFloat() * 12f) * 7f,
                        tailPhase = p * 10f,
                        tailExcitement = 0.95f,
                        tailTipCurl = 0.85f,
                        eyeState = CatEyeState.WIDE_PLAYFUL,
                        pupilOffsetX = (track * 3.8f).coerceIn(-4.5f, 4.5f),
                        pupilOffsetY = -3.0f,
                        blushIntensity = 0.52f
                    )
                }
                else -> {
                    val t = smoothStep01((p - 0.78f) / 0.22f)
                    val gait = sin(t * PI.toFloat() * 6f)
                    CatArticulationPose(
                        offsetXDp = windowX * (1f - t),
                        offsetYDp = baseFloorY - abs(gait) * 5f,
                        frontLeftLegDeg = gait * 24f,
                        frontRightLegDeg = -gait * 24f,
                        backLeftLegDeg = -gait * 20f,
                        backRightLegDeg = gait * 20f,
                        tailPhase = p * 12f,
                        tailExcitement = 0.9f,
                        eyeState = CatEyeState.NORMAL
                    )
                }
            }
        }

        PetAction.INVESTIGATE_FURNITURE -> {
            // Trots curiously over to a persistent room furnishing, sniffs with dipped nose & gentle paw pat, then returns!
            val spots = computeRoomHidingSpotsDp(selectedRoom, stageWidthDp, stageHeightDp)
            val chosen = spots[hideSpotIndex % spots.size]
            val targetX = (chosen.entryXDp - stageWidthDp * 0.5f).coerceIn(-stageWidthDp * 0.28f, stageWidthDp * 0.28f)
            when {
                p < 0.26f -> {
                    val t = smoothStep01(p / 0.26f)
                    val gait = sin(t * PI.toFloat() * 6f)
                    CatArticulationPose(
                        offsetXDp = targetX * t,
                        offsetYDp = baseFloorY - abs(gait) * 5f,
                        headDipY = 6f * t,
                        frontLeftLegDeg = gait * 26f,
                        frontRightLegDeg = -gait * 26f,
                        backLeftLegDeg = -gait * 22f,
                        backRightLegDeg = gait * 22f,
                        tailPhase = p * 14f,
                        tailExcitement = 1.2f,
                        tailTipCurl = 0.8f,
                        eyeState = CatEyeState.WIDE_PLAYFUL,
                        pupilOffsetX = if (targetX >= 0f) 3.5f else -3.5f
                    )
                }
                p < 0.72f -> {
                    val t = ((p - 0.26f) / 0.46f).coerceIn(0f, 1f)
                    val sniff = abs(sin(t * PI.toFloat() * 5f))
                    val pat = if (t in 0.45f..0.78f) sin(((t - 0.45f) / 0.33f) * PI.toFloat()) else 0f
                    CatArticulationPose(
                        offsetXDp = targetX,
                        offsetYDp = baseFloorY + 4f,
                        spineArch = -0.15f,
                        headDipY = 16f + sniff * 6f,
                        headReachX = if (targetX >= 0f) 9f else -9f,
                        headTiltDeg = sin(t * PI.toFloat() * 4f) * 10f,
                        frontLeftPawLift = if (targetX < 0f) pat * 0.65f else 0f,
                        frontRightPawLift = if (targetX >= 0f) pat * 0.65f else 0f,
                        tailPhase = p * 14f,
                        tailExcitement = 1.35f,
                        tailTipCurl = 1.0f,
                        eyeState = CatEyeState.WIDE_PLAYFUL,
                        pupilOffsetX = if (targetX >= 0f) 3.2f else -3.2f,
                        pupilOffsetY = 2.0f
                    )
                }
                else -> {
                    val t = smoothStep01((p - 0.72f) / 0.28f)
                    val gait = sin(t * PI.toFloat() * 6f)
                    CatArticulationPose(
                        offsetXDp = targetX * (1f - t),
                        offsetYDp = baseFloorY - abs(gait) * 5f,
                        frontLeftLegDeg = gait * 24f,
                        frontRightLegDeg = -gait * 24f,
                        backLeftLegDeg = -gait * 20f,
                        backRightLegDeg = gait * 20f,
                        tailPhase = p * 12f,
                        tailExcitement = 1.0f,
                        eyeState = CatEyeState.HAPPY_CLOSED
                    )
                }
            }
        }

        PetAction.CHASE_BUTTERFLY -> {
            // Tracks a fluttering sunlit butterfly with sparkling eyes, bouncy tip-toe hops, and playful paw bats!
            val env = sin(p * PI.toFloat())
            val chaseX = sin(p * PI.toFloat() * 2.5f) * (stageWidthDp * 0.22f).coerceAtMost(72f) * env
            val hop = abs(sin(p * PI.toFloat() * 5f))
            val bat = sin(p * PI.toFloat() * 8f)
            CatArticulationPose(
                offsetXDp = chaseX,
                offsetYDp = baseFloorY - hop * 28f * env,
                bodyRotationDeg = bat * 7f * env,
                spineArch = -0.18f * hop * env,
                bodyStretch = 0.14f * hop * env,
                headDipY = -10f * env,
                headTiltDeg = bat * 14f,
                leftEarTiltDeg = -10f * env,
                rightEarTiltDeg = 10f * env,
                frontLeftPawLift = if (bat > 0f) 0.92f * abs(bat) * env else 0.25f * env,
                frontRightPawLift = if (bat <= 0f) 0.92f * abs(bat) * env else 0.25f * env,
                frontLeftLegDeg = if (bat > 0f) -56f * abs(bat) * env else 14f * hop,
                frontRightLegDeg = if (bat <= 0f) 56f * abs(bat) * env else -14f * hop,
                tailPhase = p * 22f,
                tailExcitement = 1.8f,
                tailTipCurl = 0.8f,
                eyeState = CatEyeState.WIDE_PLAYFUL,
                pupilOffsetX = (cos(p * PI.toFloat() * 2.5f) * 4f).coerceIn(-4.5f, 4.5f),
                pupilOffsetY = -3.2f * env,
                blushIntensity = 0.62f
            )
        }

        PetAction.LEAD_PLAYER -> {
            // Trots ahead playfully, glances back at the player with an inviting head tilt, chirp-meow & paw wave!
            val leadX = (stageWidthDp * 0.20f).coerceIn(44f, 76f) * (if (hideVariantIndex % 2 == 0) 1f else -1f)
            when {
                p < 0.30f -> {
                    val t = smoothStep01(p / 0.30f)
                    val gait = sin(t * PI.toFloat() * 6f)
                    CatArticulationPose(
                        offsetXDp = leadX * t,
                        offsetYDp = baseFloorY - abs(gait) * 7f,
                        frontLeftLegDeg = gait * 28f,
                        frontRightLegDeg = -gait * 28f,
                        backLeftLegDeg = -gait * 24f,
                        backRightLegDeg = gait * 24f,
                        tailPhase = p * 18f,
                        tailExcitement = 1.6f,
                        tailTipCurl = 1.0f,
                        eyeState = CatEyeState.WIDE_PLAYFUL
                    )
                }
                p < 0.74f -> {
                    val t = ((p - 0.30f) / 0.44f).coerceIn(0f, 1f)
                    val chirp = abs(sin(t * PI.toFloat() * 3f))
                    CatArticulationPose(
                        offsetXDp = leadX,
                        offsetYDp = baseFloorY - chirp * 6f,
                        spineArch = 0.22f * chirp,
                        headTiltDeg = (if (leadX > 0f) -16f else 16f),
                        leftEarTiltDeg = -8f,
                        rightEarTiltDeg = 8f,
                        frontLeftPawLift = if (leadX > 0f) 0.58f * chirp else 0f,
                        frontRightPawLift = if (leadX <= 0f) 0.58f * chirp else 0f,
                        tailPhase = p * 20f,
                        tailExcitement = 1.75f,
                        tailTipCurl = 1.0f,
                        eyeState = CatEyeState.WIDE_PLAYFUL,
                        pupilOffsetX = if (leadX > 0f) -3.4f else 3.4f,
                        mouthOpen = chirp * 0.55f,
                        blushIntensity = 0.65f
                    )
                }
                else -> {
                    val t = smoothStep01((p - 0.74f) / 0.26f)
                    val gait = sin(t * PI.toFloat() * 6f)
                    CatArticulationPose(
                        offsetXDp = leadX * (1f - t),
                        offsetYDp = baseFloorY - abs(gait) * 6f,
                        frontLeftLegDeg = gait * 26f,
                        frontRightLegDeg = -gait * 26f,
                        backLeftLegDeg = -gait * 22f,
                        backRightLegDeg = gait * 22f,
                        tailPhase = p * 16f,
                        tailExcitement = 1.3f,
                        tailTipCurl = 0.75f,
                        eyeState = CatEyeState.HAPPY_CLOSED,
                        blushIntensity = 0.60f
                    )
                }
            }
        }

        PetAction.WANDER_EXPLORE -> {
            // 8 distinct natural movement patterns so Furrballs never moves identically!
            val spanX = (stageWidthDp * 0.25f).coerceIn(48f, 88f)
            val dirSign = if (hideVariantIndex % 2 == 0) 1f else -1f
            when (movementPattern) {
                CatMovementPattern.SLOW_WANDER -> {
                    val x = sin(p * PI.toFloat() * 2f) * spanX * 0.85f * dirSign
                    val gait = sin(p * PI.toFloat() * 10f)
                    CatArticulationPose(
                        offsetXDp = x,
                        offsetYDp = baseFloorY - abs(gait) * 4.5f,
                        headTiltDeg = cos(p * PI.toFloat() * 2f) * 8f,
                        frontLeftLegDeg = gait * 20f,
                        frontRightLegDeg = -gait * 20f,
                        backLeftLegDeg = -gait * 17f,
                        backRightLegDeg = gait * 17f,
                        tailPhase = p * 9f,
                        tailExcitement = 0.9f,
                        tailPose = CatTailPose.RELAXED,
                        pupilOffsetX = (cos(p * PI.toFloat() * 2f) * 3.5f * dirSign).coerceIn(-4.5f, 4.5f),
                        eyeState = CatEyeState.NORMAL
                    )
                }
                CatMovementPattern.QUICK_BURST -> {
                    val burstT = when {
                        p < 0.20f -> 0f
                        p < 0.52f -> smoothStep01((p - 0.20f) / 0.32f)
                        p < 0.72f -> 1f
                        else -> 1f - smoothStep01((p - 0.72f) / 0.28f)
                    }
                    val moving = p in 0.20f..0.52f || p > 0.72f
                    val sprint = if (moving) sin(p * PI.toFloat() * 24f) else 0f
                    CatArticulationPose(
                        offsetXDp = burstT * spanX * dirSign,
                        offsetYDp = baseFloorY - (if (moving) abs(sprint) * 12f else 0f),
                        spineArch = if (p < 0.20f) -0.45f else if (moving) 0.20f else 0.10f,
                        bodyStretch = if (moving) 0.22f else 0f,
                        frontLeftLegDeg = sprint * 36f,
                        frontRightLegDeg = -sprint * 36f,
                        backLeftLegDeg = -sprint * 32f,
                        backRightLegDeg = sprint * 32f,
                        tailPhase = p * 22f,
                        tailExcitement = 1.6f,
                        tailPose = CatTailPose.EXCITED_PUFF,
                        tailPuff = if (moving) 0.7f else 0.2f,
                        eyeState = CatEyeState.WIDE_PLAYFUL
                    )
                }
                CatMovementPattern.STOP_AND_LOOK -> {
                    when {
                        p < 0.28f -> {
                            val t = smoothStep01(p / 0.28f)
                            val gait = sin(t * PI.toFloat() * 6f)
                            CatArticulationPose(
                                offsetXDp = t * spanX * 0.75f * dirSign,
                                offsetYDp = baseFloorY - abs(gait) * 5f,
                                frontLeftLegDeg = gait * 22f,
                                frontRightLegDeg = -gait * 22f,
                                tailPhase = p * 12f,
                                tailPose = CatTailPose.CURIOUS_QUESTION
                            )
                        }
                        p < 0.68f -> {
                            val t = ((p - 0.28f) / 0.40f).coerceIn(0f, 1f)
                            val look = sin(t * PI.toFloat() * 2f)
                            CatArticulationPose(
                                offsetXDp = spanX * 0.75f * dirSign,
                                offsetYDp = baseFloorY - 2f,
                                headTiltDeg = look * 16f,
                                leftEarTiltDeg = -10f,
                                rightEarTiltDeg = 12f,
                                tailPhase = p * 10f,
                                tailPose = CatTailPose.CURIOUS_QUESTION,
                                sitStyle = CatSitStyle.TALL_WATCH,
                                pupilOffsetX = (look * 4.2f).coerceIn(-4.5f, 4.5f),
                                eyeState = CatEyeState.WIDE_PLAYFUL
                            )
                        }
                        else -> {
                            val t = smoothStep01((p - 0.68f) / 0.32f)
                            val gait = sin(t * PI.toFloat() * 6f)
                            CatArticulationPose(
                                offsetXDp = (1f - t) * spanX * 0.75f * dirSign,
                                offsetYDp = baseFloorY - abs(gait) * 5f,
                                frontLeftLegDeg = gait * 22f,
                                frontRightLegDeg = -gait * 22f,
                                tailPhase = p * 12f,
                                tailPose = CatTailPose.STRAIGHT_UP
                            )
                        }
                    }
                }
                CatMovementPattern.CIRCLE_OBJECT -> {
                    val ang = p * 2f * PI.toFloat()
                    val cx = sin(ang) * spanX * 0.85f * dirSign
                    val cy = baseFloorY + (1f - cos(ang)) * 10f - abs(sin(p * PI.toFloat() * 14f)) * 4.5f
                    val gait = sin(p * PI.toFloat() * 14f)
                    CatArticulationPose(
                        offsetXDp = cx,
                        offsetYDp = cy,
                        bodyRotationDeg = cos(ang) * 5f * dirSign,
                        headTiltDeg = cos(ang) * 10f,
                        frontLeftLegDeg = gait * 24f,
                        frontRightLegDeg = -gait * 24f,
                        backLeftLegDeg = -gait * 20f,
                        backRightLegDeg = gait * 20f,
                        tailPhase = p * 16f,
                        tailExcitement = 1.3f,
                        tailPose = CatTailPose.SWISHING,
                        eyeState = CatEyeState.WIDE_PLAYFUL
                    )
                }
                CatMovementPattern.PACE_BACK_AND_FORTH -> {
                    val x = sin(p * PI.toFloat() * 3f) * spanX * 0.88f * dirSign
                    val gait = sin(p * PI.toFloat() * 18f)
                    CatArticulationPose(
                        offsetXDp = x,
                        offsetYDp = baseFloorY - abs(gait) * 6f,
                        headTiltDeg = cos(p * PI.toFloat() * 3f) * 9f,
                        earTwitchDeg = sin(p * PI.toFloat() * 12f) * 7f,
                        frontLeftLegDeg = gait * 26f,
                        frontRightLegDeg = -gait * 26f,
                        backLeftLegDeg = -gait * 22f,
                        backRightLegDeg = gait * 22f,
                        tailPhase = p * 18f,
                        tailExcitement = 1.4f,
                        tailPose = CatTailPose.SWISHING,
                        eyeState = CatEyeState.NORMAL
                    )
                }
                CatMovementPattern.STRETCH_BEFORE_MOVING -> {
                    if (p < 0.38f) {
                        val t = sin((p / 0.38f) * PI.toFloat())
                        CatArticulationPose(
                            offsetXDp = 0f,
                            offsetYDp = baseFloorY + 6f * t,
                            spineArch = -0.58f * t,
                            bodyStretch = 0.28f * t,
                            headDipY = 12f * t,
                            frontLeftLegDeg = -28f * t,
                            frontRightLegDeg = 28f * t,
                            tailPhase = p * 8f,
                            tailPose = CatTailPose.STRAIGHT_UP,
                            eyeState = CatEyeState.HAPPY_CLOSED
                        )
                    } else {
                        val t = ((p - 0.38f) / 0.62f).coerceIn(0f, 1f)
                        val x = sin(t * PI.toFloat()) * spanX * 0.80f * dirSign
                        val gait = sin(t * PI.toFloat() * 10f)
                        CatArticulationPose(
                            offsetXDp = x,
                            offsetYDp = baseFloorY - abs(gait) * 5.5f,
                            frontLeftLegDeg = gait * 24f,
                            frontRightLegDeg = -gait * 24f,
                            backLeftLegDeg = -gait * 20f,
                            backRightLegDeg = gait * 20f,
                            tailPhase = p * 14f,
                            tailPose = CatTailPose.STRAIGHT_UP,
                            eyeState = CatEyeState.NORMAL
                        )
                    }
                }
                CatMovementPattern.SUDDEN_DIRECTION_CHANGE -> {
                    val x = when {
                        p < 0.36f -> smoothStep01(p / 0.36f) * spanX * 0.72f * dirSign
                        p < 0.48f -> spanX * 0.72f * dirSign // sudden surprised halt!
                        p < 0.82f -> (1f - smoothStep01((p - 0.48f) / 0.34f) * 2f) * spanX * 0.72f * dirSign
                        else -> (smoothStep01((p - 0.82f) / 0.18f) - 1f) * spanX * 0.72f * dirSign
                    }
                    val halting = p in 0.36f..0.48f
                    val gait = if (halting) 0f else sin(p * PI.toFloat() * 20f)
                    CatArticulationPose(
                        offsetXDp = x,
                        offsetYDp = baseFloorY - (if (halting) 12f else abs(gait) * 7f),
                        bodyRotationDeg = if (halting) -10f * dirSign else 0f,
                        headTiltDeg = if (halting) 18f * dirSign else 0f,
                        frontLeftLegDeg = gait * 30f,
                        frontRightLegDeg = -gait * 30f,
                        backLeftLegDeg = -gait * 26f,
                        backRightLegDeg = gait * 26f,
                        tailPhase = p * 22f,
                        tailExcitement = 1.6f,
                        tailPose = CatTailPose.PLAYFUL_WHIP,
                        tailPuff = if (halting) 0.6f else 0.15f,
                        eyeState = CatEyeState.WIDE_PLAYFUL
                    )
                }
                CatMovementPattern.SIT_BRIEFLY_THEN_CONTINUE -> {
                    when {
                        p < 0.28f -> {
                            val t = smoothStep01(p / 0.28f)
                            val gait = sin(t * PI.toFloat() * 6f)
                            CatArticulationPose(
                                offsetXDp = t * spanX * 0.65f * dirSign,
                                offsetYDp = baseFloorY - abs(gait) * 5f,
                                frontLeftLegDeg = gait * 20f,
                                frontRightLegDeg = -gait * 20f,
                                tailPhase = p * 10f,
                                tailPose = CatTailPose.RELAXED
                            )
                        }
                        p < 0.68f -> {
                            val t = ((p - 0.28f) / 0.40f).coerceIn(0f, 1f)
                            val blink = sin(t * PI.toFloat())
                            CatArticulationPose(
                                offsetXDp = spanX * 0.65f * dirSign,
                                offsetYDp = baseFloorY + 7f,
                                spineArch = 0.22f,
                                tailPhase = p * 4f,
                                tailExcitement = 0.45f,
                                tailPose = CatTailPose.WRAPPED,
                                sitStyle = CatSitStyle.CAT_LOAF,
                                slowBlinkAmount = blink * 0.85f,
                                blushIntensity = 0.62f,
                                eyeState = if (blink > 0.8f) CatEyeState.HAPPY_CLOSED else CatEyeState.NORMAL
                            )
                        }
                        else -> {
                            val t = smoothStep01((p - 0.68f) / 0.32f)
                            val gait = sin(t * PI.toFloat() * 6f)
                            CatArticulationPose(
                                offsetXDp = (1f - t) * spanX * 0.65f * dirSign,
                                offsetYDp = baseFloorY - abs(gait) * 5f,
                                frontLeftLegDeg = gait * 20f,
                                frontRightLegDeg = -gait * 20f,
                                tailPhase = p * 12f,
                                tailPose = CatTailPose.STRAIGHT_UP
                            )
                        }
                    }
                }
            }
        }

        PetAction.LOOK_BEHIND -> {
            // Twists head curiously over shoulder to check behind its tail with twitching ears!
            val env = sin(p * PI.toFloat())
            CatArticulationPose(
                offsetXDp = -4f * env,
                offsetYDp = baseFloorY - 2f * env,
                spineArch = 0.16f * env,
                headTiltDeg = -22f * env,
                headReachX = 14f * env,
                leftEarTiltDeg = -14f * env,
                rightEarTiltDeg = 10f * env,
                earTwitchDeg = sin(p * PI.toFloat() * 10f) * 7f,
                tailPhase = p * 14f,
                tailExcitement = 1.25f,
                tailPose = CatTailPose.CURIOUS_QUESTION,
                eyeState = CatEyeState.WIDE_PLAYFUL,
                pupilOffsetX = 4.4f * env,
                pupilOffsetY = 1.2f * env
            )
        }

        PetAction.PAW_AIR -> {
            // Sits back slightly and adorably bats at invisible floating dust motes in mid-air!
            val env = sin(p * PI.toFloat())
            val wave = sin(p * PI.toFloat() * 8f)
            CatArticulationPose(
                offsetXDp = sin(p * PI.toFloat() * 2f) * 8f * env,
                offsetYDp = baseFloorY - abs(wave) * 10f * env,
                spineArch = 0.25f * env,
                headDipY = -10f * env,
                headTiltDeg = wave * 12f,
                frontLeftPawLift = if (wave > 0f) 0.94f * abs(wave) * env else 0.30f * env,
                frontRightPawLift = if (wave <= 0f) 0.94f * abs(wave) * env else 0.30f * env,
                frontLeftLegDeg = if (wave > 0f) -56f * abs(wave) * env else -12f * env,
                frontRightLegDeg = if (wave <= 0f) 56f * abs(wave) * env else 12f * env,
                tailPhase = p * 15f,
                tailExcitement = 1.35f,
                tailPose = CatTailPose.SWISHING,
                eyeState = CatEyeState.WIDE_PLAYFUL,
                pupilOffsetX = wave * 3.2f,
                pupilOffsetY = -3.4f * env,
                blushIntensity = 0.62f
            )
        }

        PetAction.STARE_AT_NOTHING -> {
            // Classic cat "greebles" moment: freezes intensely staring at an empty corner, then casually slow-blinks!
            val staring = p < 0.78f
            val blinkT = if (!staring) sin(((p - 0.78f) / 0.22f) * PI.toFloat()) else 0f
            CatArticulationPose(
                offsetXDp = 0f,
                offsetYDp = baseFloorY - 4f,
                spineArch = if (staring) 0.14f else 0.05f,
                headTiltDeg = if (staring) -13f else 0f,
                headDipY = if (staring) -8f else 0f,
                leftEarTiltDeg = if (staring) -12f else 0f,
                rightEarTiltDeg = if (staring) 12f else 0f,
                tailPhase = if (staring) 0.2f else p * 6f,
                tailExcitement = if (staring) 0.25f else 0.8f,
                tailPose = if (staring) CatTailPose.STRAIGHT_UP else CatTailPose.RELAXED,
                sitStyle = CatSitStyle.TALL_WATCH,
                eyeState = if (staring) CatEyeState.WIDE_PLAYFUL else if (blinkT > 0.6f) CatEyeState.HAPPY_CLOSED else CatEyeState.NORMAL,
                pupilOffsetX = if (staring) -4.2f else 0f,
                pupilOffsetY = if (staring) -3.4f else 0f,
                slowBlinkAmount = blinkT
            )
        }

        PetAction.SIT_AND_WATCH -> {
            // Settles into an alert or leaning sitting style (distinct from dedicated Kitty Loaf!) and watches the room
            val env = sin(p * PI.toFloat())
            val sweep = sin(p * PI.toFloat() * 2f)
            val chosenSit = when (hideVariantIndex % 3) {
                0 -> CatSitStyle.STANDARD_SIT
                1 -> CatSitStyle.SIDE_LEAN
                else -> CatSitStyle.TALL_WATCH
            }
            CatArticulationPose(
                offsetXDp = 0f,
                offsetYDp = baseFloorY + when (chosenSit) {
                    CatSitStyle.SIDE_LEAN -> 5f * env
                    CatSitStyle.TALL_WATCH -> -4f * env
                    else -> 0f
                },
                bodyRotationDeg = if (chosenSit == CatSitStyle.SIDE_LEAN) 6f * env else 0f,
                spineArch = 0.20f * env,
                headTiltDeg = sweep * 9f,
                earTwitchDeg = sin(p * PI.toFloat() * 8f) * 6f * env,
                tailPhase = p * 7f,
                tailExcitement = 0.65f,
                tailPose = CatTailPose.CURLED,
                sitStyle = chosenSit,
                eyeState = if (p in 0.44f..0.56f) CatEyeState.HAPPY_CLOSED else CatEyeState.NORMAL,
                slowBlinkAmount = if (p in 0.40f..0.60f) sin(((p - 0.40f) / 0.20f) * PI.toFloat()) else 0f,
                pupilOffsetX = sweep * 3.8f,
                blushIntensity = 0.58f
            )
        }

        PetAction.CAT_LOAF -> {
            // Dedicated cozy Kitty Loaf activity: settles into a rounder, tucked-paws loaf silhouette
            // with gentle breathing, affectionate slow blinks, subtle ear twitches, and soft tail curls.
            val settle = when {
                p < 0.10f -> smoothStep01(p / 0.10f)
                p > 0.94f -> smoothStep01((1f - p) / 0.06f)
                else -> 1f
            }
            val breath = sin(p * PI.toFloat() * 4f + idleTimeSec * 1.4f)
            val blink1 = if (p in 0.22f..0.38f) sin(((p - 0.22f) / 0.16f) * PI.toFloat()) else 0f
            val blink2 = if (p in 0.66f..0.82f) sin(((p - 0.66f) / 0.16f) * PI.toFloat()) else 0f
            val blinkEnv = maxOf(blink1, blink2)
            val earPulse1 = if (p in 0.42f..0.52f) sin(((p - 0.42f) / 0.10f) * PI.toFloat() * 2f) * 7f else 0f
            val earPulse2 = if (p in 0.84f..0.92f) sin(((p - 0.84f) / 0.08f) * PI.toFloat() * 2f) * 6f else 0f
            val loafX = computeLoafSpotOffsetXDp(selectedRoom, stageWidthDp, hideVariantIndex) * settle
            val glance = sin(p * PI.toFloat() * 2f)
            CatArticulationPose(
                offsetXDp = loafX,
                offsetYDp = baseFloorY + 10f * settle - breath * 1.6f * settle,
                bodyRotationDeg = 0f,
                scaleX = 1f,
                scaleY = 1f,
                spineArch = (0.20f + 0.05f * breath) * settle,
                bodyStretch = -0.06f * settle,
                headTiltDeg = glance * 6.5f * settle,
                headDipY = (5f + 2f * breath) * settle,
                earTwitchDeg = (earPulse1 + earPulse2) * settle,
                leftEarTiltDeg = sin(p * PI.toFloat() * 3f) * 4f * settle,
                rightEarTiltDeg = -cos(p * PI.toFloat() * 2.5f) * 4f * settle,
                frontLeftLegDeg = 0f,
                frontRightLegDeg = 0f,
                backLeftLegDeg = 0f,
                backRightLegDeg = 0f,
                frontLeftPawLift = 0f,
                frontRightPawLift = 0f,
                tailPhase = p * 5.2f + idleTimeSec * 1.2f,
                tailExcitement = 0.42f,
                tailTipCurl = 0.45f * sin(p * PI.toFloat() * 2f),
                tailPose = CatTailPose.WRAPPED,
                sitStyle = CatSitStyle.CAT_LOAF,
                eyeState = if (blinkEnv > 0.72f) CatEyeState.HAPPY_CLOSED else CatEyeState.NORMAL,
                pupilOffsetX = (glance * 2.8f).coerceIn(-4.2f, 4.2f),
                pupilOffsetY = (-0.6f + breath * 0.5f).coerceIn(-3.0f, 3.0f),
                slowBlinkAmount = blinkEnv,
                blushIntensity = 0.58f + 0.14f * maxOf(blinkEnv, 0.5f + 0.5f * breath),
                mouthOpen = 0f,
                isYawning = false,
                squashX = 1f + 0.05f * settle + 0.025f * breath * settle,
                squashY = 1f - 0.06f * settle - 0.025f * breath * settle
            )
        }

        PetAction.PLAY_BOW -> {
            // Common Rare (10%): Drops front chest low with rump high, tail wagging furiously inviting play!
            val env = sin(p * PI.toFloat())
            val wiggle = sin(p * PI.toFloat() * 12f) * 4f * env
            CatArticulationPose(
                offsetXDp = wiggle,
                offsetYDp = baseFloorY + 12f * env,
                bodyRotationDeg = -10f * env,
                spineArch = -0.68f * env,
                bodyStretch = 0.26f * env,
                headDipY = 18f * env,
                headTiltDeg = 12f * env,
                frontLeftLegDeg = -34f * env,
                frontRightLegDeg = 34f * env,
                tailPhase = p * 22f,
                tailExcitement = 1.65f,
                tailPose = CatTailPose.EXCITED_PUFF,
                tailPuff = 0.45f * env,
                eyeState = CatEyeState.WIDE_PLAYFUL,
                blushIntensity = 0.64f,
                mouthOpen = 0.28f * env
            )
        }

        PetAction.SUDDEN_STRETCH -> {
            // Common Rare (10%): Big full-body yoga arch up, then long luxurious front-paw stretch!
            if (p < 0.48f) {
                val t = sin((p / 0.48f) * PI.toFloat())
                CatArticulationPose(
                    offsetXDp = 0f,
                    offsetYDp = baseFloorY - 8f * t,
                    spineArch = 0.92f * t,
                    bodyStretch = -0.10f * t,
                    headDipY = 10f * t,
                    tailPhase = p * 8f,
                    tailPose = CatTailPose.STRAIGHT_UP,
                    eyeState = CatEyeState.HAPPY_CLOSED,
                    blushIntensity = 0.62f
                )
            } else {
                val t = sin(((p - 0.48f) / 0.52f) * PI.toFloat())
                CatArticulationPose(
                    offsetXDp = 0f,
                    offsetYDp = baseFloorY + 10f * t,
                    spineArch = -0.58f * t,
                    bodyStretch = 0.34f * t,
                    headDipY = 14f * t,
                    frontLeftLegDeg = -32f * t,
                    frontRightLegDeg = 32f * t,
                    tailPhase = p * 10f,
                    tailPose = CatTailPose.CURIOUS_QUESTION,
                    eyeState = CatEyeState.HAPPY_CLOSED,
                    blushIntensity = 0.64f
                )
            }
        }

        PetAction.BIG_YAWN -> {
            // Common Rare (10%): Huge adorable wide kitty yawn with stretched front paws & happy scrunched eyes!
            val env = sin(p * PI.toFloat())
            CatArticulationPose(
                offsetXDp = 0f,
                offsetYDp = baseFloorY - 4f * env,
                spineArch = 0.32f * env,
                bodyStretch = 0.14f * env,
                headDipY = -9f * env,
                headTiltDeg = -9f * env,
                leftEarTiltDeg = -18f * env,
                rightEarTiltDeg = 18f * env,
                frontLeftPawLift = 0.22f * env,
                frontRightPawLift = 0.22f * env,
                tailPhase = p * 6f,
                tailExcitement = 0.55f,
                tailPose = CatTailPose.CURLED,
                eyeState = if (env > 0.28f) CatEyeState.HAPPY_CLOSED else CatEyeState.SLEEPY,
                mouthOpen = env * 1.0f,
                isYawning = env > 0.18f,
                blushIntensity = 0.70f
            )
        }

        PetAction.TAIL_CHASE -> {
            // Uncommon Rare (5%): Spins energetically in tight playful circles snapping at its own whipping tail!
            val env = sin(p * PI.toFloat())
            val orbit = p * PI.toFloat() * 6f
            CatArticulationPose(
                offsetXDp = sin(orbit) * 28f * env,
                offsetYDp = baseFloorY - abs(sin(p * PI.toFloat() * 10f)) * 14f * env,
                bodyRotationDeg = p * 720f,
                spineArch = 0.25f * env,
                headTiltDeg = -18f * env,
                headReachX = 12f * env,
                frontLeftLegDeg = sin(orbit) * 34f,
                frontRightLegDeg = -sin(orbit) * 34f,
                backLeftLegDeg = -sin(orbit) * 30f,
                backRightLegDeg = sin(orbit) * 30f,
                tailPhase = p * 28f,
                tailExcitement = 1.75f,
                tailPose = CatTailPose.PLAYFUL_WHIP,
                tailPuff = 0.55f * env,
                eyeState = CatEyeState.WIDE_PLAYFUL,
                mouthOpen = 0.42f * env
            )
        }

        PetAction.SIDE_FLOP -> {
            // Uncommon Rare (5%): Dramatic comedic plop sideways onto the rug with outstretched paws & blissful purr!
            val flop = when {
                p < 0.20f -> smoothStep01(p / 0.20f)
                p < 0.80f -> 1f
                else -> 1f - smoothStep01((p - 0.80f) / 0.20f)
            }
            val breath = sin(p * PI.toFloat() * 6f)
            CatArticulationPose(
                offsetXDp = 14f * flop,
                offsetYDp = baseFloorY + 18f * flop - breath * 1.5f * flop,
                bodyRotationDeg = 76f * flop,
                spineArch = -0.22f * flop,
                bodyStretch = 0.16f * flop,
                headTiltDeg = -12f * flop,
                frontLeftPawLift = 0.45f * flop,
                frontRightPawLift = 0.60f * flop,
                tailPhase = p * 6f,
                tailExcitement = 0.5f,
                tailPose = CatTailPose.RELAXED,
                eyeState = CatEyeState.HAPPY_CLOSED,
                blushIntensity = 0.68f
            )
        }

        PetAction.EXCITED_HOP -> {
            // Uncommon Rare (5%): Joyful springy bunny-hops across the rug with fluffy puffed tail!
            val env = sin(p * PI.toFloat())
            val hop = abs(sin(p * PI.toFloat() * 5f))
            CatArticulationPose(
                offsetXDp = sin(p * PI.toFloat() * 2.5f) * 36f * env,
                offsetYDp = baseFloorY - hop * 38f * env,
                bodyRotationDeg = sin(p * PI.toFloat() * 5f) * 10f * env,
                spineArch = -0.22f * hop,
                bodyStretch = 0.18f * hop,
                frontLeftLegDeg = -38f * hop,
                frontRightLegDeg = 38f * hop,
                backLeftLegDeg = 32f * hop,
                backRightLegDeg = -32f * hop,
                tailPhase = p * 22f,
                tailExcitement = 1.7f,
                tailPose = CatTailPose.EXCITED_PUFF,
                tailPuff = 0.75f * env,
                eyeState = CatEyeState.WIDE_PLAYFUL,
                blushIntensity = 0.65f,
                mouthOpen = 0.35f * hop
            )
        }

        PetAction.CIRCLE_SPIN -> {
            // Epic Rare (1%): Radiant twirling pirouette with lifted paws and joyful sparkles!
            val env = sin(p * PI.toFloat())
            CatArticulationPose(
                offsetXDp = sin(p * PI.toFloat() * 2f) * 18f * env,
                offsetYDp = baseFloorY - 24f * env - abs(sin(p * PI.toFloat() * 6f)) * 10f * env,
                bodyRotationDeg = p * 1080f,
                spineArch = 0.25f * env,
                frontLeftPawLift = 0.78f * env,
                frontRightPawLift = 0.78f * env,
                tailPhase = p * 26f,
                tailExcitement = 1.7f,
                tailPose = CatTailPose.PLAYFUL_WHIP,
                tailPuff = 0.6f * env,
                eyeState = CatEyeState.HAPPY_CLOSED,
                blushIntensity = 0.72f,
                mouthOpen = 0.40f * env
            )
        }

        PetAction.FUNNY_SLEEP_POSE -> {
            // Epic Rare (1%): Upside-down belly-up snooze with all four paws wiggling gently in the air!
            val flip = when {
                p < 0.18f -> smoothStep01(p / 0.18f)
                p < 0.82f -> 1f
                else -> 1f - smoothStep01((p - 0.82f) / 0.18f)
            }
            val dreamTwitch = sin(p * PI.toFloat() * 10f) * flip
            CatArticulationPose(
                offsetXDp = 0f,
                offsetYDp = baseFloorY + 14f * flip,
                bodyRotationDeg = 180f * flip,
                spineArch = -0.30f * flip,
                headTiltDeg = dreamTwitch * 6f,
                frontLeftPawLift = 0.55f * flip,
                frontRightPawLift = 0.55f * flip,
                frontLeftLegDeg = dreamTwitch * 14f,
                frontRightLegDeg = -dreamTwitch * 14f,
                backLeftLegDeg = -dreamTwitch * 12f,
                backRightLegDeg = dreamTwitch * 12f,
                tailPhase = p * 5f,
                tailExcitement = 0.4f,
                tailPose = CatTailPose.SLEEPING,
                eyeState = CatEyeState.SLEEPY,
                blushIntensity = 0.66f,
                mouthOpen = 0.20f * flip
            )
        }

        PetAction.LEGENDARY_FLOAT_PURR -> {
            // Legendary Rare (0.1%): Magical Ghibli Spirit Breeze gently levitates Furrballs above golden stardust!
            val env = sin(p * PI.toFloat())
            val hover = sin(p * PI.toFloat() * 4f) * 6f
            CatArticulationPose(
                offsetXDp = sin(p * PI.toFloat() * 2f) * 12f * env,
                offsetYDp = baseFloorY - 46f * env + hover * env,
                bodyRotationDeg = sin(p * PI.toFloat() * 2f) * 8f * env,
                spineArch = 0.30f * env,
                headTiltDeg = sin(p * PI.toFloat() * 3f) * 10f * env,
                frontLeftPawLift = 0.45f * env,
                frontRightPawLift = 0.45f * env,
                tailPhase = p * 12f,
                tailExcitement = 1.2f,
                tailPose = CatTailPose.CURLED,
                tailPuff = 0.65f * env,
                eyeState = CatEyeState.HAPPY_CLOSED,
                blushIntensity = 0.75f
            )
        }

        PetAction.LEGENDARY_VICTORY_DANCE -> {
            // Legendary Rare (0.1%): Triumphant two-paw kitty celebration dance!
            val env = sin(p * PI.toFloat())
            val groove = sin(p * PI.toFloat() * 8f)
            CatArticulationPose(
                offsetXDp = groove * 16f * env,
                offsetYDp = baseFloorY - abs(groove) * 24f * env,
                bodyRotationDeg = groove * 14f * env,
                spineArch = 0.35f * env,
                headTiltDeg = -groove * 16f * env,
                frontLeftPawLift = (0.75f + groove * 0.25f) * env,
                frontRightPawLift = (0.75f - groove * 0.25f) * env,
                frontLeftLegDeg = -48f * env,
                frontRightLegDeg = 48f * env,
                tailPhase = p * 24f,
                tailExcitement = 1.75f,
                tailPose = CatTailPose.EXCITED_PUFF,
                tailPuff = 0.8f * env,
                eyeState = CatEyeState.HAPPY_CLOSED,
                blushIntensity = 0.76f,
                mouthOpen = 0.55f * abs(groove)
            )
        }

        PetAction.LEGENDARY_ZEN_BLOSSOM -> {
            // Legendary Rare (0.1%): Ultra-cute meditative loaf as a sakura blossom lands right on Furrballs' nose!
            val env = sin(p * PI.toFloat())
            val cross = p in 0.28f..0.82f
            CatArticulationPose(
                offsetXDp = 0f,
                offsetYDp = baseFloorY + 9f * env,
                spineArch = 0.26f * env,
                headTiltDeg = if (cross) sin(p * PI.toFloat() * 4f) * 6f else 0f,
                leftEarTiltDeg = if (cross) -10f else 0f,
                rightEarTiltDeg = if (cross) 10f else 0f,
                tailPhase = p * 4f,
                tailExcitement = 0.45f,
                tailPose = CatTailPose.WRAPPED,
                sitStyle = CatSitStyle.CAT_LOAF,
                eyeState = if (cross) CatEyeState.WIDE_PLAYFUL else CatEyeState.HAPPY_CLOSED,
                crossEyed = cross,
                blushIntensity = 0.74f
            )
        }

        PetAction.BRING_GIFT -> {
            // "Aww" Moment: trots proudly from the side carrying a sakura flower/keepsake & drops it lovingly!
            val startX = (stageWidthDp * 0.28f).coerceAtLeast(52f)
            when {
                p < 0.45f -> {
                    val t = smoothStep01(p / 0.45f)
                    val gait = sin(t * PI.toFloat() * 8f)
                    CatArticulationPose(
                        offsetXDp = startX * (1f - t),
                        offsetYDp = baseFloorY - abs(gait) * 6f,
                        spineArch = 0.12f,
                        headTiltDeg = -6f,
                        frontLeftLegDeg = gait * 28f,
                        frontRightLegDeg = -gait * 28f,
                        backLeftLegDeg = -gait * 24f,
                        backRightLegDeg = gait * 24f,
                        tailPhase = p * 18f,
                        tailExcitement = 1.7f,
                        eyeState = CatEyeState.HAPPY_CLOSED,
                        mouthOpen = 0.22f
                    )
                }
                p < 0.68f -> {
                    val dip = sin(((p - 0.45f) / 0.23f) * PI.toFloat())
                    CatArticulationPose(
                        offsetXDp = 0f,
                        offsetYDp = baseFloorY + 6f * dip,
                        spineArch = 0.25f * dip,
                        headDipY = 24f * dip,
                        tailPhase = p * 16f,
                        tailExcitement = 1.8f,
                        eyeState = CatEyeState.HAPPY_CLOSED,
                        mouthOpen = 0.40f * dip
                    )
                }
                else -> {
                    val celeb = sin(((p - 0.68f) / 0.32f) * PI.toFloat())
                    CatArticulationPose(
                        offsetXDp = 0f,
                        offsetYDp = baseFloorY - abs(sin((p - 0.68f) * PI.toFloat() * 6f)) * 10f * celeb,
                        spineArch = 0.30f * celeb,
                        headTiltDeg = 12f * celeb,
                        frontLeftPawLift = 0.50f * celeb,
                        tailPhase = p * 22f,
                        tailExcitement = 2.0f,
                        eyeState = CatEyeState.HAPPY_CLOSED,
                        mouthOpen = 0.30f * celeb
                    )
                }
            }
        }
    }

    val safeMaxX = (stageWidthDp * 0.5f - 58f).coerceAtLeast(24f)
    val safeMinY = -(stageHeightDp * 0.5f - 58f)
    val safeMaxY = (stageHeightDp * 0.5f - 66f).coerceAtLeast(baseFloorY + 18f)
    val autoTailPose = if (rawPose.tailPose != CatTailPose.RELAXED) {
        rawPose.tailPose
    } else {
        when (action) {
            PetAction.SLEEP_NAP, PetAction.LAP_NAP -> CatTailPose.SLEEPING
            PetAction.WAIT_AND_POUNCE, PetAction.CHASE_SHADOW, PetAction.CHASE_LASER -> CatTailPose.LOW_STALK
            PetAction.JUMPING_AROUND, PetAction.ULTRA_ZOOMIES, PetAction.RAINBOW_ZOOMIES -> CatTailPose.PLAYFUL_WHIP
            PetAction.ROYAL_STRETCH, PetAction.MEOW, PetAction.BRING_GIFT -> CatTailPose.STRAIGHT_UP
            PetAction.CURIOUS_LOOK, PetAction.WINDOW_GAZE, PetAction.INVESTIGATE_FURNITURE, PetAction.LEAD_PLAYER -> CatTailPose.CURIOUS_QUESTION
            PetAction.PURR, PetAction.KNEADING, PetAction.GROOM_PAW -> CatTailPose.CURLED
            PetAction.CATCH_BALL, PetAction.FEATHER_WAND, PetAction.CHASE_BUTTERFLY, PetAction.WATCH_RAIN -> CatTailPose.SWISHING
            else -> preferredTailPose ?: CatTailPose.RELAXED
        }
    }
    return rawPose.copy(
        offsetXDp = rawPose.offsetXDp.coerceIn(-safeMaxX, safeMaxX),
        offsetYDp = rawPose.offsetYDp.coerceIn(safeMinY, safeMaxY),
        tailPose = autoTailPose
    )
}

/**
 * Reusable Composable that renders our customizable, articulated cat at any size.
 */
@Composable
fun RealisticCatView(
    primaryColor: Color,
    secondaryColor: Color,
    eyeColor: Color = Color(0xFF2E5A27),
    rightEyeColor: Color = eyeColor,
    headColor: Color? = null,
    accessory: CatAccessory = CatAccessory.NONE,
    pose: CatArticulationPose = CatArticulationPose(),
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        drawArticulatedCat(
            primaryColor = primaryColor,
            secondaryColor = secondaryColor,
            eyeColor = eyeColor,
            rightEyeColor = rightEyeColor,
            headColor = headColor,
            accessory = accessory,
            pose = pose
        )
    }
}

/**
 * Resolved color palette for a cat's soft white muzzle and whisker transitions,
 * ensuring natural fur blending on every coat from pure white (Lucy) to dark charcoal (Oreo).
 */
data class CatMuzzleStyle(
    val outerBlendColor: Color,
    val coreWhiteColor: Color,
    val padHighlightColor: Color,
    val chinShadeColor: Color,
    val whiskerDimpleColor: Color,
    val whiskerRootColor: Color,
    val whiskerTipColor: Color
)

fun computeCatMuzzleStyle(headColor: Color, isPureWhite: Boolean): CatMuzzleStyle {
    val lum = 0.2126f * headColor.red + 0.7152f * headColor.green + 0.0722f * headColor.blue
    return when {
        isPureWhite -> CatMuzzleStyle(
            outerBlendColor = Color(0xFFF3F6FA),
            coreWhiteColor = Color.White,
            padHighlightColor = Color.White,
            chinShadeColor = Color(0xFFD2DBE6),
            whiskerDimpleColor = Color(0xFF98A4B3).copy(alpha = 0.34f),
            whiskerRootColor = Color(0xFF2D221B),
            whiskerTipColor = Color(0xFF2D221B)
        )
        lum < 0.28f -> CatMuzzleStyle(
            outerBlendColor = lerp(Color(0xFFEEEAE2), headColor, 0.34f),
            coreWhiteColor = lerp(Color(0xFFFAF7F1), headColor, 0.06f),
            padHighlightColor = Color(0xFFFFFDF9).copy(alpha = 0.58f),
            chinShadeColor = lerp(headColor, Color(0xFF1A1614), 0.25f).copy(alpha = 0.26f),
            whiskerDimpleColor = Color(0xFF4A3D36).copy(alpha = 0.28f),
            whiskerRootColor = Color(0xFF2D221B),
            whiskerTipColor = Color(0xFFD6D0C7)
        )
        else -> CatMuzzleStyle(
            outerBlendColor = lerp(Color(0xFFFFF7EC), headColor, 0.26f),
            coreWhiteColor = Color(0xFFFFFDF8),
            padHighlightColor = Color.White.copy(alpha = 0.65f),
            chinShadeColor = lerp(headColor, Color(0xFF5A3E28), 0.22f).copy(alpha = 0.16f),
            whiskerDimpleColor = Color(0xFF5A3E28).copy(alpha = 0.24f),
            whiskerRootColor = Color(0xFF2D221B),
            whiskerTipColor = Color(0xFF2D221B)
        )
    }
}

/**
 * Proportional soft-oval muzzle geometry that subtly adapts to any head bounds and loaf posture
 * while keeping whiskers anchored cleanly inside the twin whisker pads.
 */
data class CatMuzzleGeometry(
    val haloLeft: Float,
    val haloTop: Float,
    val haloWidth: Float,
    val haloHeight: Float,
    val ovalLeft: Float,
    val ovalTop: Float,
    val ovalWidth: Float,
    val ovalHeight: Float,
    val leftPadCenter: Offset,
    val rightPadCenter: Offset,
    val padWidth: Float,
    val padHeight: Float,
    val chinShadeLeft: Float,
    val chinShadeTop: Float,
    val chinShadeWidth: Float,
    val chinShadeHeight: Float,
    val leftWhiskerOrigins: List<Offset>,
    val rightWhiskerOrigins: List<Offset>
)

fun computeCatMuzzleGeometry(
    headLeft: Float = 38f,
    headTop: Float = 42f,
    headWidth: Float = 124f,
    headHeight: Float = 94f,
    isLoafing: Boolean = false
): CatMuzzleGeometry {
    val cx = headLeft + headWidth * 0.5f
    val loafBoost = if (isLoafing) 1.04f else 1.0f
    val ovalWidth = headWidth * 0.54f * loafBoost
    val ovalHeight = headHeight * 0.355f
    val cy = headTop + headHeight * 0.76f
    val ovalLeft = cx - ovalWidth * 0.5f
    val ovalTop = cy - ovalHeight * 0.5f
    val haloWidth = ovalWidth * 1.15f
    val haloHeight = ovalHeight * 1.14f
    val haloLeft = cx - haloWidth * 0.5f
    val haloTop = cy - haloHeight * 0.5f
    val padWidth = ovalWidth * 0.42f
    val padHeight = ovalHeight * 0.66f
    val leftPadCenter = Offset(cx - ovalWidth * 0.18f, cy - ovalHeight * 0.04f)
    val rightPadCenter = Offset(cx + ovalWidth * 0.18f, cy - ovalHeight * 0.04f)
    val chinShadeWidth = ovalWidth * 0.84f
    val chinShadeHeight = ovalHeight * 0.26f
    val chinShadeLeft = cx - chinShadeWidth * 0.5f
    val chinShadeTop = ovalTop + ovalHeight * 0.78f
    val leftWhiskerOrigins = listOf(
        Offset(cx - ovalWidth * 0.34f, cy - ovalHeight * 0.12f),
        Offset(cx - ovalWidth * 0.36f, cy + ovalHeight * 0.06f)
    )
    val rightWhiskerOrigins = listOf(
        Offset(cx + ovalWidth * 0.34f, cy - ovalHeight * 0.12f),
        Offset(cx + ovalWidth * 0.36f, cy + ovalHeight * 0.06f)
    )
    return CatMuzzleGeometry(
        haloLeft = haloLeft,
        haloTop = haloTop,
        haloWidth = haloWidth,
        haloHeight = haloHeight,
        ovalLeft = ovalLeft,
        ovalTop = ovalTop,
        ovalWidth = ovalWidth,
        ovalHeight = ovalHeight,
        leftPadCenter = leftPadCenter,
        rightPadCenter = rightPadCenter,
        padWidth = padWidth,
        padHeight = padHeight,
        chinShadeLeft = chinShadeLeft,
        chinShadeTop = chinShadeTop,
        chinShadeWidth = chinShadeWidth,
        chinShadeHeight = chinShadeHeight,
        leftWhiskerOrigins = leftWhiskerOrigins,
        rightWhiskerOrigins = rightWhiskerOrigins
    )
}

internal fun DrawScope.drawSoftWhiteCatMuzzle(
    style: CatMuzzleStyle,
    geo: CatMuzzleGeometry,
    isPureWhite: Boolean
) {
    val cx = geo.ovalLeft + geo.ovalWidth * 0.5f
    val cy = geo.ovalTop + geo.ovalHeight * 0.5f
    // 1. Soft fur-blended outer halo so the muzzle integrates naturally without hard sticker edges
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(style.outerBlendColor, style.outerBlendColor.copy(alpha = 0f)),
            center = Offset(cx, cy),
            radius = geo.haloWidth * 0.54f
        ),
        topLeft = Offset(geo.haloLeft, geo.haloTop),
        size = Size(geo.haloWidth, geo.haloHeight)
    )
    // 2. Gentle under-chin shadow for subtle 3D plush volume
    drawOval(
        color = style.chinShadeColor,
        topLeft = Offset(geo.chinShadeLeft, geo.chinShadeTop),
        size = Size(geo.chinShadeWidth, geo.chinShadeHeight)
    )
    // 3. Soft white oval muzzle cushion
    val midTone = lerp(style.coreWhiteColor, style.outerBlendColor, 0.55f)
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(style.coreWhiteColor, style.coreWhiteColor, midTone),
            center = Offset(cx, cy - geo.ovalHeight * 0.08f),
            radius = geo.ovalWidth * 0.56f
        ),
        topLeft = Offset(geo.ovalLeft, geo.ovalTop),
        size = Size(geo.ovalWidth, geo.ovalHeight)
    )
    if (isPureWhite) {
        drawArc(
            color = style.chinShadeColor.copy(alpha = 0.58f),
            startAngle = 15f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(geo.ovalLeft, geo.ovalTop),
            size = Size(geo.ovalWidth, geo.ovalHeight),
            style = Stroke(width = 1.1f, cap = StrokeCap.Round)
        )
    }
    // 4. Twin plush whisker-pad puff highlights
    drawOval(
        color = style.padHighlightColor,
        topLeft = Offset(
            geo.leftPadCenter.x - geo.padWidth * 0.5f,
            geo.leftPadCenter.y - geo.padHeight * 0.5f
        ),
        size = Size(geo.padWidth, geo.padHeight)
    )
    drawOval(
        color = style.padHighlightColor,
        topLeft = Offset(
            geo.rightPadCenter.x - geo.padWidth * 0.5f,
            geo.rightPadCenter.y - geo.padHeight * 0.5f
        ),
        size = Size(geo.padWidth, geo.padHeight)
    )
    // 5. Delicate whisker-root dimples anchoring whiskers directly into the muzzle pads
    val dimpleRadius = (geo.ovalWidth * 0.017f).coerceIn(0.8f, 1.3f)
    geo.leftWhiskerOrigins.forEach { origin ->
        drawCircle(style.whiskerDimpleColor, radius = dimpleRadius, center = origin)
    }
    geo.rightWhiskerOrigins.forEach { origin ->
        drawCircle(style.whiskerDimpleColor, radius = dimpleRadius, center = origin)
    }
}

/**
 * Draws the articulated, flexible cat inside a [DrawScope] normalized to a 200x200 virtual coordinate space.
 */
fun DrawScope.drawArticulatedCat(
    primaryColor: Color,
    secondaryColor: Color,
    eyeColor: Color,
    rightEyeColor: Color = eyeColor,
    headColor: Color? = null,
    accessory: CatAccessory = CatAccessory.NONE,
    pose: CatArticulationPose
) {
    val boxSize = minOf(size.width, size.height)
    val scale = boxSize / 200f
    val isPureWhite = primaryColor.red > 0.96f && primaryColor.green > 0.96f && primaryColor.blue > 0.96f
    val darkerPrimary = if (isPureWhite) Color(0xFFE7ECF2) else darkenColor(primaryColor, 0.80f)
    val coatHighlight = if (isPureWhite) Color.White else lerp(primaryColor, Color.White, 0.24f)
    val coatShade = if (isPureWhite) Color(0xFFEDF1F5) else darkenColor(primaryColor, 0.88f)
    val resolvedHeadColor = CatCustomizationCatalog.resolveHeadColorForCatType(primaryColor, headColor)
    val headIsPureWhite = resolvedHeadColor.red > 0.96f && resolvedHeadColor.green > 0.96f && resolvedHeadColor.blue > 0.96f
    val headHighlight = if (headIsPureWhite) Color.White else lerp(resolvedHeadColor, Color.White, 0.22f)
    val headEdgeShade = if (headIsPureWhite) Color(0xFFEDF1F5) else darkenColor(resolvedHeadColor, 0.90f)
    val pinkAccent = Color(0xFFFF8DA1)
    val outlineDark = Color(0xFF2D221B)

    // 0. Floor-anchored contact shadow rendered OUTSIDE bodyRotationDeg & squash transforms
    // so Belly Roll / flips NEVER rotate the shadow off the floor.
    val shadow = computeCatShadowGeometry(pose)
    withTransform({
        translate(
            left = (size.width - boxSize) / 2f,
            top = (size.height - boxSize) / 2f
        )
        scale(
            scaleX = scale,
            scaleY = scale,
            pivot = Offset.Zero
        )
        scale(
            scaleX = pose.scaleX,
            scaleY = pose.scaleY,
            pivot = Offset(100f, 174f)
        )
    }) {
        drawOval(
            color = Color(0xFF2B211B).copy(alpha = shadow.alpha),
            topLeft = Offset(shadow.left, shadow.top),
            size = Size(shadow.width, shadow.height)
        )
    }

    withTransform({
        translate(
            left = (size.width - boxSize) / 2f,
            top = (size.height - boxSize) / 2f
        )
        // First map the 200x200 virtual space to the Canvas box from Offset.Zero
        scale(
            scaleX = scale,
            scaleY = scale,
            pivot = Offset.Zero
        )
        // Then apply pose scale, floor-anchored squash-and-stretch, and rotation around virtual center (100, 108)
        scale(
            scaleX = pose.scaleX,
            scaleY = pose.scaleY,
            pivot = Offset(100f, 108f)
        )
        scale(
            scaleX = pose.squashX,
            scaleY = pose.squashY,
            pivot = Offset(100f, 172f)
        )
        rotate(
            degrees = pose.bodyRotationDeg,
            pivot = Offset(100f, 108f)
        )
    }) {
        val archY = -pose.spineArch * 18f
        val stretchX = pose.bodyStretch * 22f
        val isLoafing = pose.sitStyle == CatSitStyle.CAT_LOAF &&
            pose.frontLeftPawLift < 0.1f &&
            pose.frontRightPawLift < 0.1f

        // 1. MULTI-POSE EXPRESSIVE FLEXIBLE TAIL (10 distinct tail positions, strictly clamped inside 16..184 — ZERO clipping!)
        val tailCurve = computeTailCurvePoints(pose = pose, archY = archY, stretchX = stretchX)
        val tailPath = Path().apply {
            moveTo(tailCurve.base.x, tailCurve.base.y)
            cubicTo(
                tailCurve.c1.x, tailCurve.c1.y,
                tailCurve.c2.x, tailCurve.c2.y,
                tailCurve.tip.x, tailCurve.tip.y
            )
        }
        drawPath(
            path = tailPath,
            color = primaryColor,
            style = Stroke(width = tailCurve.strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        // Secondary color tail tip
        drawCircle(
            color = secondaryColor,
            radius = (tailCurve.strokeWidth * 0.54f).coerceIn(7.5f, 11.5f),
            center = tailCurve.tip
        )

        // 2. BACK LEGS (Tucked into soft rounded haunches during Kitty Loaf, otherwise articulated behind torso)
        if (isLoafing) {
            drawOval(
                color = darkerPrimary,
                topLeft = Offset(44f, 134f + archY * 0.15f),
                size = Size(28f, 34f)
            )
            drawOval(
                color = darkerPrimary,
                topLeft = Offset(128f, 134f + archY * 0.15f),
                size = Size(28f, 34f)
            )
        } else {
            drawArticulatedLeg(
                hip = Offset(72f - stretchX * 0.4f, 148f),
                swingDeg = pose.backLeftLegDeg,
                lift = 0f,
                legLength = 32f,
                primaryColor = darkerPrimary,
                pawColor = secondaryColor,
                showClaws = false
            )
            drawArticulatedLeg(
                hip = Offset(128f + stretchX * 0.4f, 148f),
                swingDeg = pose.backRightLegDeg,
                lift = 0f,
                legLength = 32f,
                primaryColor = darkerPrimary,
                pawColor = secondaryColor,
                showClaws = false
            )
        }

        // 3. FLEXIBLE TORSO & SPINE (Plumper, rounder compact bread-loaf when loafing; curved flexible spine otherwise)
        val bodyLeft = if (isLoafing) 44f - stretchX * 0.4f else 58f - stretchX
        val bodyRight = if (isLoafing) 156f + stretchX * 0.4f else 142f + stretchX
        val bodyTop = if (isLoafing) 104f + archY * 0.6f else 104f + archY
        val bodyBottom = if (isLoafing) 171f - archY * 0.10f else 164f - archY * 0.25f

        val torsoPath = if (isLoafing) {
            Path().apply {
                moveTo(bodyLeft + 14f, bodyTop + 14f)
                cubicTo(72f, bodyTop - 10f + archY * 0.4f, 128f, bodyTop - 10f + archY * 0.4f, bodyRight - 14f, bodyTop + 14f)
                cubicTo(bodyRight + 10f, bodyTop + 34f, bodyRight + 6f, bodyBottom, bodyRight - 18f, bodyBottom)
                cubicTo(122f, bodyBottom + 5f, 78f, bodyBottom + 5f, bodyLeft + 18f, bodyBottom)
                cubicTo(bodyLeft - 6f, bodyBottom, bodyLeft - 10f, bodyTop + 34f, bodyLeft + 14f, bodyTop + 14f)
                close()
            }
        } else {
            Path().apply {
                moveTo(bodyLeft + 10f, bodyTop + 12f)
                // Flexible spine curve
                cubicTo(
                    80f, bodyTop - 14f + archY * 0.6f,
                    120f, bodyTop - 14f + archY * 0.6f,
                    bodyRight - 10f, bodyTop + 12f
                )
                // Right flank
                cubicTo(
                    bodyRight + 8f, bodyTop + 34f,
                    bodyRight + 4f, bodyBottom,
                    bodyRight - 16f, bodyBottom
                )
                // Soft belly curve
                cubicTo(
                    115f, bodyBottom + 6f + archY * 0.3f,
                    85f, bodyBottom + 6f + archY * 0.3f,
                    bodyLeft + 16f, bodyBottom
                )
                // Left flank
                cubicTo(
                    bodyLeft - 4f, bodyBottom,
                    bodyLeft - 8f, bodyTop + 34f,
                    bodyLeft + 10f, bodyTop + 12f
                )
                close()
            }
        }
        drawPath(
            path = torsoPath,
            brush = Brush.radialGradient(
                colors = listOf(coatHighlight, primaryColor, coatShade),
                center = Offset(94f, (bodyTop + bodyBottom) * 0.45f),
                radius = if (isLoafing) 82f else 74f
            )
        )
        if (isPureWhite) {
            drawPath(
                path = torsoPath,
                color = Color(0xFFD5DCE4),
                style = Stroke(width = 1.6f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }

        // Secondary Color Fluffy Belly / Chest Patch with soft gradient depth
        val bellyHighlight = lerp(secondaryColor, Color.White, 0.25f)
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(bellyHighlight, secondaryColor),
                center = Offset(100f, bodyTop + 32f),
                radius = if (isLoafing) 48f else 44f
            ),
            topLeft = Offset(if (isLoafing) 66f else 74f - stretchX * 0.2f, bodyTop + (if (isLoafing) 16f else 14f)),
            size = Size(if (isLoafing) 68f else 52f + stretchX * 0.4f, (bodyBottom - bodyTop) * (if (isLoafing) 0.74f else 0.78f))
        )

        // Tabby Back Stripes in Cat-Type-Specific Pattern Color (skipped for pure white coats)
        val stripeColor = CatCustomizationCatalog.resolvePatternColorForCatType(primaryColor)
        if (stripeColor != primaryColor) {
            val stripeOuterOffset = if (isLoafing) 12f else 0f
            drawLine(
                color = stripeColor,
                start = Offset(66f - stripeOuterOffset, bodyTop + 22f),
                end = Offset(78f - stripeOuterOffset * 0.6f, bodyTop + 26f),
                strokeWidth = 5f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = stripeColor,
                start = Offset(134f + stripeOuterOffset, bodyTop + 22f),
                end = Offset(122f + stripeOuterOffset * 0.6f, bodyTop + 26f),
                strokeWidth = 5f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = stripeColor,
                start = Offset(68f - stripeOuterOffset, bodyTop + 34f),
                end = Offset(79f - stripeOuterOffset * 0.6f, bodyTop + 37f),
                strokeWidth = 4.5f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = stripeColor,
                start = Offset(132f + stripeOuterOffset, bodyTop + 34f),
                end = Offset(121f + stripeOuterOffset * 0.6f, bodyTop + 37f),
                strokeWidth = 4.5f,
                cap = StrokeCap.Round
            )
        }

        // 4. FRONT LEGS & ARTICULATED PAWS (Tucks neatly underneath chest fluff into adorable kitty-loaf buns when loafing!)
        if (isLoafing) {
            drawOval(
                color = darkerPrimary.copy(alpha = 0.25f),
                topLeft = Offset(64f, 155f + archY * 0.12f),
                size = Size(72f, 16f)
            )
            drawOval(
                color = secondaryColor,
                topLeft = Offset(68f, 158f + archY * 0.12f),
                size = Size(26f, 13f)
            )
            drawOval(
                color = secondaryColor,
                topLeft = Offset(106f, 158f + archY * 0.12f),
                size = Size(26f, 13f)
            )
        } else {
            drawArticulatedLeg(
                hip = Offset(78f - stretchX * 0.25f, 142f + archY * 0.2f),
                swingDeg = pose.frontLeftLegDeg + pose.pawWiggle * 5f,
                lift = pose.frontLeftPawLift,
                legLength = 36f,
                primaryColor = primaryColor,
                pawColor = secondaryColor,
                showClaws = pose.showClaws,
                pinkBeans = pose.frontLeftPawLift > 0.35f
            )
            drawArticulatedLeg(
                hip = Offset(122f + stretchX * 0.25f, 142f + archY * 0.2f),
                swingDeg = pose.frontRightLegDeg - pose.pawWiggle * 5f,
                lift = pose.frontRightPawLift,
                legLength = 36f,
                primaryColor = primaryColor,
                pawColor = secondaryColor,
                showClaws = pose.showClaws,
                pinkBeans = pose.frontRightPawLift > 0.35f
            )
        }

        // 5. CUTE COLLAR / GHIBLI SCARF & GOLDEN JINGLE BELL + ARTICULATED HEAD, EARS, EYES, BLUSH, WHISKERS & ACCESSORIES
        if (accessory == CatAccessory.STARLIGHT_SCARF) {
            // Woven indigo Ghibli Starlight Scarf wrapped snugly around neck with fluttering tail
            drawRoundRect(
                color = Color(0xFF283593),
                topLeft = Offset(66f, 120f + archY * 0.35f),
                size = Size(68f, 15f),
                cornerRadius = CornerRadius(7f, 7f)
            )
            val scarfTail = Path().apply {
                moveTo(116f, 130f + archY * 0.35f)
                quadraticTo(132f, 144f + archY * 0.35f, 128f, 160f + archY * 0.35f)
                lineTo(114f, 156f + archY * 0.35f)
                close()
            }
            drawPath(scarfTail, color = Color(0xFF3949AB))
            // Tiny golden stars woven into the scarf
            drawCircle(Color(0xFFFFE082), radius = 2.4f, center = Offset(82f, 127f + archY * 0.35f))
            drawCircle(Color(0xFFFFE082), radius = 2.4f, center = Offset(102f, 127f + archY * 0.35f))
            drawCircle(Color(0xFFFFE082), radius = 2.2f, center = Offset(120f, 145f + archY * 0.35f))
        } else {
            drawRoundRect(
                color = Color(0xFFD84343),
                topLeft = Offset(72f, 122f + archY * 0.35f),
                size = Size(56f, 10f),
                cornerRadius = CornerRadius(5f, 5f)
            )
            drawCircle(
                color = Color(0xFFFFD54F),
                radius = 6.5f,
                center = Offset(100f, 132f + archY * 0.35f)
            )
            drawCircle(
                color = Color(0xFFB8860B),
                radius = 2f,
                center = Offset(100f, 134f + archY * 0.35f)
            )
        }

        withTransform({
            translate(left = pose.headReachX, top = pose.headDipY + archY * 0.35f)
            rotate(degrees = pose.headTiltDeg, pivot = Offset(100f, 86f))
        }) {
            // Left Ear (with independent ear tilt, twitch & inner ear fluff)
            withTransform({
                rotate(degrees = pose.earTwitchDeg + pose.leftEarTiltDeg, pivot = Offset(58f, 62f))
            }) {
                val leftEar = Path().apply {
                    moveTo(42f, 76f)
                    lineTo(34f, 22f)
                    lineTo(84f, 48f)
                    close()
                }
                drawPath(leftEar, color = primaryColor)
                val leftInner = Path().apply {
                    moveTo(49f, 68f)
                    lineTo(42f, 33f)
                    lineTo(75f, 51f)
                    close()
                }
                drawPath(leftInner, color = pinkAccent)
                drawOval(secondaryColor, topLeft = Offset(48f, 54f), size = Size(16f, 10f))
            }

            // Right Ear (with independent ear tilt, twitch & inner ear fluff)
            withTransform({
                rotate(degrees = -pose.earTwitchDeg + pose.rightEarTiltDeg, pivot = Offset(142f, 62f))
            }) {
                val rightEar = Path().apply {
                    moveTo(158f, 76f)
                    lineTo(166f, 22f)
                    lineTo(116f, 48f)
                    close()
                }
                drawPath(rightEar, color = primaryColor)
                val rightInner = Path().apply {
                    moveTo(151f, 68f)
                    lineTo(158f, 33f)
                    lineTo(125f, 51f)
                    close()
                }
                drawPath(rightInner, color = pinkAccent)
                drawOval(secondaryColor, topLeft = Offset(136f, 54f), size = Size(16f, 10f))
            }

            // Fluffy Cheek Fur Tufts on both sides of the head
            val leftTuft = Path().apply {
                moveTo(44f, 82f)
                lineTo(27f, 90f)
                lineTo(39f, 96f)
                lineTo(29f, 105f)
                lineTo(48f, 113f)
                close()
            }
            drawPath(leftTuft, color = headEdgeShade)
            val rightTuft = Path().apply {
                moveTo(156f, 82f)
                lineTo(173f, 90f)
                lineTo(161f, 96f)
                lineTo(171f, 105f)
                lineTo(152f, 113f)
                close()
            }
            drawPath(rightTuft, color = headEdgeShade)

            // Soft Plush Crown Tuft between the ears
            val crownTuft = Path().apply {
                moveTo(86f, 46f)
                quadraticTo(92f, 34f, 98f, 44f)
                quadraticTo(102f, 32f, 108f, 44f)
                quadraticTo(114f, 37f, 116f, 47f)
                close()
            }
            drawPath(crownTuft, color = headHighlight)

            // Plump Rounded Cat Head with plush 3D coat shading matching the body coat
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(headHighlight, resolvedHeadColor, headEdgeShade),
                    center = Offset(94f, 76f),
                    radius = 74f
                ),
                topLeft = Offset(38f, 42f),
                size = Size(124f, 94f)
            )
            if (headIsPureWhite) {
                drawOval(
                    color = Color(0xFFD5DCE4),
                    topLeft = Offset(38f, 42f),
                    size = Size(124f, 94f),
                    style = Stroke(width = 1.6f)
                )
            }

            if (pose.lookingAtScreen) {
                // Cat's head is turned toward the TV screen in the background!
                // Re-draw outer ear backs over the head and back-of-head tabby stripes so it clearly faces the TV!
                val leftEarBack = Path().apply {
                    moveTo(42f, 76f)
                    lineTo(34f, 22f)
                    lineTo(84f, 48f)
                    close()
                }
                drawPath(leftEarBack, color = darkerPrimary)
                val rightEarBack = Path().apply {
                    moveTo(158f, 76f)
                    lineTo(166f, 22f)
                    lineTo(116f, 48f)
                    close()
                }
                drawPath(rightEarBack, color = darkerPrimary)
                // Back-of-head pattern stripes facing the TV (skipped for pure white coats)
                if (stripeColor != primaryColor) {
                    drawLine(stripeColor, Offset(100f, 52f), Offset(100f, 92f), strokeWidth = 6f, cap = StrokeCap.Round)
                    drawLine(stripeColor, Offset(74f, 68f), Offset(126f, 68f), strokeWidth = 5f, cap = StrokeCap.Round)
                    drawLine(stripeColor, Offset(70f, 84f), Offset(130f, 84f), strokeWidth = 5f, cap = StrokeCap.Round)
                    drawLine(stripeColor, Offset(78f, 100f), Offset(122f, 100f), strokeWidth = 4.5f, cap = StrokeCap.Round)
                }
            } else {
                // Softly blended plush white muzzle integrated seamlessly into every coat color
                val muzzleStyle = computeCatMuzzleStyle(resolvedHeadColor, headIsPureWhite)
                val muzzleGeo = computeCatMuzzleGeometry(isLoafing = isLoafing)
                drawSoftWhiteCatMuzzle(muzzleStyle, muzzleGeo, headIsPureWhite)

                // Soft Hand-Painted Ghibli Cheek Blushes framing the white muzzle
                val blushAlpha = maxOf(
                    pose.blushIntensity,
                    if (pose.eyeState == CatEyeState.HAPPY_CLOSED || pose.mouthOpen > 0.2f) 0.62f else 0.44f
                ).coerceIn(0.30f, 0.78f)
                drawOval(
                    color = Color(0xFFF28B9C).copy(alpha = blushAlpha),
                    topLeft = Offset(44f, 96f),
                    size = Size(22f, 12.5f)
                )
                drawOval(
                    color = Color(0xFFF28B9C).copy(alpha = blushAlpha),
                    topLeft = Offset(134f, 96f),
                    size = Size(22f, 12.5f)
                )

                // Forehead Tabby Stripes (skipped for pure white coats)
                if (stripeColor != primaryColor) {
                    drawLine(stripeColor, Offset(100f, 47f), Offset(100f, 64f), strokeWidth = 5f, cap = StrokeCap.Round)
                    drawLine(stripeColor, Offset(86f, 50f), Offset(91f, 64f), strokeWidth = 4.5f, cap = StrokeCap.Round)
                    drawLine(stripeColor, Offset(114f, 50f), Offset(109f, 64f), strokeWidth = 4.5f, cap = StrokeCap.Round)
                }

                // Ultra-Cute Big Sparkling Eyes with live Eye Tracking & Affectionate Slow-Blink!
                when (pose.eyeState) {
                    CatEyeState.HAPPY_CLOSED, CatEyeState.SLEEPY -> {
                        val leftHappy = Path().apply {
                            moveTo(60f, 88f)
                            quadraticTo(73f, 74f, 86f, 88f)
                        }
                        val rightHappy = Path().apply {
                            moveTo(114f, 88f)
                            quadraticTo(127f, 74f, 140f, 88f)
                        }
                        drawPath(leftHappy, outlineDark, style = Stroke(width = 4.8f, cap = StrokeCap.Round))
                        drawPath(rightHappy, outlineDark, style = Stroke(width = 4.8f, cap = StrokeCap.Round))
                    }

                    CatEyeState.BLIND_CRAZY_ZOOMIES -> {
                        // Ultra Zoomies: Giant wild fur bangs & paws/dizzy spirals completely covering the eyes so it can't see where it's going!
                        drawOval(Color.White, topLeft = Offset(55f, 68f), size = Size(34f, 34f))
                        drawOval(Color.White, topLeft = Offset(111f, 68f), size = Size(34f, 34f))
                        drawCircle(outlineDark, radius = 12f, center = Offset(72f, 85f), style = Stroke(width = 3.5f))
                        drawCircle(outlineDark, radius = 6f, center = Offset(72f, 85f), style = Stroke(width = 3f))
                        drawCircle(outlineDark, radius = 12f, center = Offset(128f, 85f), style = Stroke(width = 3.5f))
                        drawCircle(outlineDark, radius = 6f, center = Offset(128f, 85f), style = Stroke(width = 3f))
                        val blindBangs = Path().apply {
                            moveTo(42f, 62f)
                            lineTo(62f, 98f)
                            lineTo(80f, 72f)
                            lineTo(100f, 102f)
                            lineTo(120f, 72f)
                            lineTo(138f, 98f)
                            lineTo(158f, 62f)
                            close()
                        }
                        drawPath(blindBangs, color = darkerPrimary)
                    }

                    CatEyeState.NORMAL, CatEyeState.WIDE_PLAYFUL -> {
                        val pupilRadius = if (pose.eyeState == CatEyeState.WIDE_PLAYFUL) 11f else 9.5f
                        val leftPx = if (pose.crossEyed) 4.2f else pose.pupilOffsetX.coerceIn(-4.5f, 4.5f)
                        val rightPx = if (pose.crossEyed) -4.2f else pose.pupilOffsetX.coerceIn(-4.5f, 4.5f)
                        val py = if (pose.crossEyed) 2.8f else pose.pupilOffsetY.coerceIn(-3.5f, 3.5f)
                        val lid = pose.slowBlinkAmount.coerceIn(0f, 1f)

                        // Left Eye Iris + Soft Radial Depth + Live-Tracking Pupil + Starlight Catchlights
                        val leftIrisDeep = darkenColor(eyeColor, 0.72f)
                        val leftIrisGlow = lerp(eyeColor, Color.White, 0.28f)
                        drawOval(
                            brush = Brush.radialGradient(
                                colors = listOf(leftIrisGlow, eyeColor, leftIrisDeep),
                                center = Offset(73f, 88f),
                                radius = 16f
                            ),
                            topLeft = Offset(59f, 71f),
                            size = Size(28f, 30f)
                        )
                        drawOval(
                            outlineDark.copy(alpha = 0.28f),
                            topLeft = Offset(59f, 71f),
                            size = Size(28f, 30f),
                            style = Stroke(width = 1.6f)
                        )
                        drawCircle(outlineDark, radius = pupilRadius, center = Offset(73f + leftPx, 86f + py))
                        drawCircle(Color.White, radius = 4.8f, center = Offset(68.5f + leftPx * 0.55f, 80.5f + py * 0.55f))
                        drawCircle(Color.White, radius = 2.3f, center = Offset(77.5f + leftPx * 0.4f, 91f + py * 0.4f))

                        // Right Eye Iris + Soft Radial Depth + Live-Tracking Pupil + Starlight Catchlights
                        val rightIrisDeep = darkenColor(rightEyeColor, 0.72f)
                        val rightIrisGlow = lerp(rightEyeColor, Color.White, 0.28f)
                        drawOval(
                            brush = Brush.radialGradient(
                                colors = listOf(rightIrisGlow, rightEyeColor, rightIrisDeep),
                                center = Offset(127f, 88f),
                                radius = 16f
                            ),
                            topLeft = Offset(113f, 71f),
                            size = Size(28f, 30f)
                        )
                        drawOval(
                            outlineDark.copy(alpha = 0.28f),
                            topLeft = Offset(113f, 71f),
                            size = Size(28f, 30f),
                            style = Stroke(width = 1.6f)
                        )
                        drawCircle(outlineDark, radius = pupilRadius, center = Offset(127f + rightPx, 86f + py))
                        drawCircle(Color.White, radius = 4.8f, center = Offset(122.5f + rightPx * 0.55f, 80.5f + py * 0.55f))
                        drawCircle(Color.White, radius = 2.3f, center = Offset(131.5f + rightPx * 0.4f, 91f + py * 0.4f))

                        // Soft drooping upper eyelids during an affectionate "I love you" slow blink!
                        if (lid > 0.05f) {
                            val lidHeight = 20f * lid
                            drawRect(resolvedHeadColor, topLeft = Offset(57f, 69f), size = Size(32f, lidHeight))
                            drawRect(resolvedHeadColor, topLeft = Offset(111f, 69f), size = Size(32f, lidHeight))
                            val lashY = 69f + lidHeight
                            drawLine(outlineDark, Offset(60f, lashY), Offset(86f, lashY), strokeWidth = 3.2f, cap = StrokeCap.Round)
                            drawLine(outlineDark, Offset(114f, lashY), Offset(140f, lashY), strokeWidth = 3.2f, cap = StrokeCap.Round)
                        }
                    }
                }

                // Cute Rounded Pink Nose with tiny shine dot
                val nosePath = Path().apply {
                    moveTo(93f, 99f)
                    lineTo(107f, 99f)
                    lineTo(100f, 107f)
                    close()
                }
                drawPath(nosePath, color = pinkAccent)
                drawCircle(Color.White.copy(alpha = 0.65f), radius = 1.8f, center = Offset(98f, 101f))

                // Open Mouth / Cute Curled Yawn Tongue
                if (pose.mouthOpen > 0.08f) {
                    val openHeight = (pose.mouthOpen * if (pose.isYawning) 22f else 18f).coerceIn(4f, 22f)
                    val openWidth = if (pose.isYawning) 22f else 18f
                    val openLeft = 100f - openWidth * 0.5f
                    drawRoundRect(
                        color = Color(0xFF7B1FA2),
                        topLeft = Offset(openLeft, 108f),
                        size = Size(openWidth, openHeight),
                        cornerRadius = CornerRadius(10f, 10f)
                    )
                    drawOval(
                        color = pinkAccent,
                        topLeft = Offset(openLeft + 2.5f, 110f + openHeight * 0.20f),
                        size = Size(openWidth - 5f, openHeight * 0.76f)
                    )
                }

                // W-Shaped Cat Smile
                val mouthPath = Path().apply {
                    moveTo(86f, 111f)
                    quadraticTo(93f, 118f, 100f, 107f)
                    quadraticTo(107f, 118f, 114f, 111f)
                }
                drawPath(mouthPath, color = outlineDark, style = Stroke(width = 3.2f, cap = StrokeCap.Round))

                // Twitching Whiskers originating naturally from the white muzzle pads
                val whiskerTwitch = pose.earTwitchDeg * 0.4f
                val leftTopOrigin = muzzleGeo.leftWhiskerOrigins[0]
                val leftBotOrigin = muzzleGeo.leftWhiskerOrigins[1]
                val rightTopOrigin = muzzleGeo.rightWhiskerOrigins[0]
                val rightBotOrigin = muzzleGeo.rightWhiskerOrigins[1]
                val leftTopTip = Offset(28f, 95f + whiskerTwitch)
                val leftBotTip = Offset(26f, 108f - whiskerTwitch)
                val rightTopTip = Offset(172f, 95f - whiskerTwitch)
                val rightBotTip = Offset(174f, 108f + whiskerTwitch)
                listOf(
                    leftTopOrigin to leftTopTip,
                    leftBotOrigin to leftBotTip,
                    rightTopOrigin to rightTopTip,
                    rightBotOrigin to rightBotTip
                ).forEach { (origin, tip) ->
                    drawLine(
                        brush = Brush.linearGradient(
                            colors = listOf(muzzleStyle.whiskerRootColor, muzzleStyle.whiskerTipColor),
                            start = origin,
                            end = tip
                        ),
                        start = origin,
                        end = tip,
                        strokeWidth = 2.5f,
                        cap = StrokeCap.Round
                    )
                }
            }

            // Equippable Head Accessories (rendered in head transform so they tilt & bounce naturally!)
            when (accessory) {
                CatAccessory.KING_CROWN -> {
                    val crown = Path().apply {
                        moveTo(76f, 47f)
                        lineTo(72f, 22f)
                        lineTo(88f, 34f)
                        lineTo(100f, 14f)
                        lineTo(112f, 34f)
                        lineTo(128f, 22f)
                        lineTo(124f, 47f)
                        close()
                    }
                    drawPath(crown, color = Color(0xFFFFCA28))
                    drawPath(crown, color = Color(0xFFC77800), style = Stroke(width = 2.4f, join = StrokeJoin.Round))
                    drawCircle(Color(0xFFE53935), radius = 4f, center = Offset(100f, 35f))
                    drawCircle(Color(0xFF26A69A), radius = 3f, center = Offset(84f, 39f))
                    drawCircle(Color(0xFF26A69A), radius = 3f, center = Offset(116f, 39f))
                }
                CatAccessory.PIRATE_HAT -> {
                    val hat = Path().apply {
                        moveTo(60f, 52f)
                        quadraticTo(100f, 14f, 140f, 52f)
                        quadraticTo(100f, 46f, 60f, 52f)
                        close()
                    }
                    drawPath(hat, color = Color(0xFF263238))
                    drawPath(hat, color = Color(0xFFFFCA28), style = Stroke(width = 2.8f, join = StrokeJoin.Round))
                    // Cute golden paw crest on hat
                    drawCircle(Color(0xFFFFE082), radius = 5f, center = Offset(100f, 37f))
                    drawCircle(Color(0xFFFFE082), radius = 2.3f, center = Offset(94f, 31f))
                    drawCircle(Color(0xFFFFE082), radius = 2.3f, center = Offset(100f, 29f))
                    drawCircle(Color(0xFFFFE082), radius = 2.3f, center = Offset(106f, 31f))
                }
                CatAccessory.SAKURA_RIBBON -> {
                    // Hand-tied soft cherry-blossom bow nestled beside left ear
                    val leftLoop = Path().apply {
                        moveTo(64f, 48f)
                        cubicTo(46f, 36f, 42f, 56f, 62f, 54f)
                        close()
                    }
                    val rightLoop = Path().apply {
                        moveTo(68f, 48f)
                        cubicTo(86f, 36f, 88f, 56f, 68f, 54f)
                        close()
                    }
                    drawPath(leftLoop, color = Color(0xFFF48FB1))
                    drawPath(rightLoop, color = Color(0xFFF48FB1))
                    drawCircle(Color(0xFFFCE4EC), radius = 5f, center = Offset(66f, 50f))
                    drawCircle(Color(0xFFFFD54F), radius = 2.2f, center = Offset(66f, 50f))
                }
                CatAccessory.NONE, CatAccessory.STARLIGHT_SCARF -> Unit
            }
        }
    }
}

private fun DrawScope.drawArticulatedLeg(
    hip: Offset,
    swingDeg: Float,
    lift: Float,
    legLength: Float,
    primaryColor: Color,
    pawColor: Color,
    showClaws: Boolean,
    pinkBeans: Boolean = false
) {
    val effectiveLen = legLength * (1f - lift * 0.45f)
    val rad = (swingDeg + 90f) * (PI.toFloat() / 180f)
    val pawCenter = Offset(
        x = hip.x + cos(rad) * effectiveLen,
        y = hip.y + sin(rad) * effectiveLen - lift * 22f
    )

    // Upper & lower leg limb
    drawLine(
        color = primaryColor,
        start = hip,
        end = pawCenter,
        strokeWidth = 18f,
        cap = StrokeCap.Round
    )

    // Soft Secondary-Colored Paw Sock
    drawOval(
        color = pawColor,
        topLeft = Offset(pawCenter.x - 13f, pawCenter.y - 9f),
        size = Size(26f, 18f)
    )

    // Adorable Pink Toe Beans when paw is lifted (kneading, belly rub, batting wool ball)
    if (pinkBeans) {
        val beanColor = Color(0xFFFF8DA1)
        drawCircle(beanColor, radius = 3.5f, center = Offset(pawCenter.x, pawCenter.y + 1f))
        drawCircle(beanColor, radius = 2.2f, center = Offset(pawCenter.x - 5f, pawCenter.y - 3f))
        drawCircle(beanColor, radius = 2.2f, center = Offset(pawCenter.x, pawCenter.y - 4.5f))
        drawCircle(beanColor, radius = 2.2f, center = Offset(pawCenter.x + 5f, pawCenter.y - 3f))
    }

    // Retractable Claws when scratching the Cat Tree or Wall
    if (showClaws) {
        for (i in -1..1) {
            val cx = pawCenter.x + i * 6f
            drawLine(
                color = Color.White,
                start = Offset(cx, pawCenter.y - 6f),
                end = Offset(cx, pawCenter.y - 15f),
                strokeWidth = 2.8f,
                cap = StrokeCap.Round
            )
        }
    }
}

private fun darkenColor(color: Color, factor: Float): Color {
    return Color(
        red = (color.red * factor).coerceIn(0f, 1f),
        green = (color.green * factor).coerceIn(0f, 1f),
        blue = (color.blue * factor).coerceIn(0f, 1f),
        alpha = color.alpha
    )
}

private fun lightenColor(color: Color, amount: Float): Color {
    return Color(
        red = (color.red + amount).coerceIn(0f, 1f),
        green = (color.green + amount).coerceIn(0f, 1f),
        blue = (color.blue + amount).coerceIn(0f, 1f),
        alpha = color.alpha
    )
}

/**
 * Renders the classic Double Mode sitting cat design (from `ic_orange_cat.xml`),
 * dynamically colored with the user's selected [primaryColor] and [secondaryColor].
 */
@Composable
fun ClassicDoublerCatIcon(
    primaryColor: Color,
    secondaryColor: Color,
    eyeColor: Color = Color(0xFF2D221B),
    rightEyeColor: Color = eyeColor,
    headColor: Color? = null,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val boxSize = minOf(size.width, size.height)
        val scale = boxSize / 200f
        val isPureWhite = primaryColor.red > 0.96f && primaryColor.green > 0.96f && primaryColor.blue > 0.96f
        val resolvedHeadColor = CatCustomizationCatalog.resolveHeadColorForCatType(primaryColor, headColor)
        val headShade = if (isPureWhite || resolvedHeadColor != primaryColor) {
            resolvedHeadColor
        } else {
            lightenColor(primaryColor, 0.06f)
        }
        val stripeColor = CatCustomizationCatalog.resolvePatternColorForCatType(primaryColor)
        val earInner = Color(0xFFFFADAD)
        val eyeDark = Color(0xFF2D221B)
        val nosePink = Color(0xFFFF758F)

        withTransform({
            translate(
                left = (size.width - boxSize) / 2f,
                top = (size.height - boxSize) / 2f
            )
            scale(scaleX = scale, scaleY = scale, pivot = Offset.Zero)
        }) {
            // Tail: M145,155 C175,150 185,120 172,102 C164,90 154,102 160,115
            val tailPath = Path().apply {
                moveTo(145f, 155f)
                cubicTo(175f, 150f, 185f, 120f, 172f, 102f)
                cubicTo(164f, 90f, 154f, 102f, 160f, 115f)
            }
            drawPath(
                path = tailPath,
                color = primaryColor,
                style = Stroke(width = 14f, cap = StrokeCap.Round)
            )

            // Body: M62,115 C52,135 55,172 72,175 L128,175 C145,172 148,135 138,115 Z
            val bodyPath = Path().apply {
                moveTo(62f, 115f)
                cubicTo(52f, 135f, 55f, 172f, 72f, 175f)
                lineTo(128f, 175f)
                cubicTo(145f, 172f, 148f, 135f, 138f, 115f)
                close()
            }
            drawPath(
                bodyPath,
                brush = Brush.radialGradient(
                    colors = listOf(
                        if (isPureWhite) Color.White else lerp(primaryColor, Color.White, 0.20f),
                        primaryColor,
                        if (isPureWhite) Color(0xFFEDF1F5) else darkenColor(primaryColor, 0.88f)
                    ),
                    center = Offset(96f, 138f),
                    radius = 52f
                )
            )

            // Belly patch: M78,125 C72,140 74,168 85,172 L115,172 C126,168 128,140 122,125 Z
            val bellyPath = Path().apply {
                moveTo(78f, 125f)
                cubicTo(72f, 140f, 74f, 168f, 85f, 172f)
                lineTo(115f, 172f)
                cubicTo(126f, 168f, 128f, 140f, 122f, 125f)
                close()
            }
            drawPath(bellyPath, color = secondaryColor)

            // Left Ear Outer & Inner
            val leftEar = Path().apply {
                moveTo(45f, 78f)
                lineTo(36f, 26f)
                lineTo(82f, 52f)
                close()
            }
            drawPath(leftEar, color = primaryColor)
            val leftEarInner = Path().apply {
                moveTo(50f, 70f)
                lineTo(44f, 36f)
                lineTo(74f, 54f)
                close()
            }
            drawPath(leftEarInner, color = earInner)

            // Right Ear Outer & Inner
            val rightEar = Path().apply {
                moveTo(155f, 78f)
                lineTo(164f, 26f)
                lineTo(118f, 52f)
                close()
            }
            drawPath(rightEar, color = primaryColor)
            val rightEarInner = Path().apply {
                moveTo(150f, 70f)
                lineTo(156f, 36f)
                lineTo(126f, 54f)
                close()
            }
            drawPath(rightEarInner, color = earInner)

            // Head: M100,45 C62,45 40,68 40,95 C40,122 65,138 100,138 C135,138 160,122 160,95 C160,68 138,45 100,45 Z
            val headPath = Path().apply {
                moveTo(100f, 45f)
                cubicTo(62f, 45f, 40f, 68f, 40f, 95f)
                cubicTo(40f, 122f, 65f, 138f, 100f, 138f)
                cubicTo(135f, 138f, 160f, 122f, 160f, 95f)
                cubicTo(160f, 68f, 138f, 45f, 100f, 45f)
                close()
            }
            drawPath(
                headPath,
                brush = Brush.radialGradient(
                    colors = listOf(
                        if (isPureWhite) Color.White else lerp(headShade, Color.White, 0.18f),
                        headShade,
                        if (isPureWhite) Color(0xFFEDF1F5) else darkenColor(headShade, 0.90f)
                    ),
                    center = Offset(96f, 82f),
                    radius = 66f
                )
            )
            if (isPureWhite) {
                drawPath(headPath, color = Color(0xFFD5DCE4), style = Stroke(width = 1.6f))
            }

            // Tabby Forehead & Cheek Stripes (skipped for pure white coats)
            if (stripeColor != primaryColor) {
                drawLine(stripeColor, Offset(100f, 48f), Offset(100f, 66f), strokeWidth = 5f, cap = StrokeCap.Round)
                drawLine(stripeColor, Offset(87f, 51f), Offset(91f, 66f), strokeWidth = 5f, cap = StrokeCap.Round)
                drawLine(stripeColor, Offset(113f, 51f), Offset(109f, 66f), strokeWidth = 5f, cap = StrokeCap.Round)

                drawLine(stripeColor, Offset(45f, 92f), Offset(58f, 94f), strokeWidth = 4.5f, cap = StrokeCap.Round)
                drawLine(stripeColor, Offset(46f, 102f), Offset(60f, 102f), strokeWidth = 4.5f, cap = StrokeCap.Round)
                drawLine(stripeColor, Offset(155f, 92f), Offset(142f, 94f), strokeWidth = 4.5f, cap = StrokeCap.Round)
                drawLine(stripeColor, Offset(154f, 102f), Offset(140f, 102f), strokeWidth = 4.5f, cap = StrokeCap.Round)
            }

            // Soft White Muzzle integrated cleanly into the classic Doubler face
            val muzzleStyle = computeCatMuzzleStyle(headShade, isPureWhite)
            val muzzleGeo = computeCatMuzzleGeometry(
                headLeft = 40f,
                headTop = 45f,
                headWidth = 120f,
                headHeight = 93f
            )
            drawSoftWhiteCatMuzzle(muzzleStyle, muzzleGeo, isPureWhite)

            // Left Eye & Right Eye
            drawOval(eyeColor, topLeft = Offset(64f, 77f), size = Size(20f, 22f))
            drawCircle(Color.White, radius = 3.5f, center = Offset(71f, 84f))
            drawOval(rightEyeColor, topLeft = Offset(116f, 77f), size = Size(20f, 22f))
            drawCircle(Color.White, radius = 3.5f, center = Offset(123f, 84f))

            // Cute Pink Nose
            val nosePath = Path().apply {
                moveTo(93f, 100f)
                lineTo(107f, 100f)
                lineTo(100f, 108f)
                close()
            }
            drawPath(nosePath, color = nosePink)

            // Mouth
            val mouthLeft = Path().apply {
                moveTo(100f, 107f)
                cubicTo(100f, 114f, 91f, 117f, 86f, 112f)
            }
            val mouthRight = Path().apply {
                moveTo(100f, 107f)
                cubicTo(100f, 114f, 109f, 117f, 114f, 112f)
            }
            drawPath(mouthLeft, color = eyeDark, style = Stroke(width = 3.5f, cap = StrokeCap.Round))
            drawPath(mouthRight, color = eyeDark, style = Stroke(width = 3.5f, cap = StrokeCap.Round))

            // Whiskers originating from the white muzzle pads
            listOf(
                muzzleGeo.leftWhiskerOrigins[0] to Offset(32f, 96f),
                muzzleGeo.leftWhiskerOrigins[1] to Offset(30f, 108f),
                muzzleGeo.rightWhiskerOrigins[0] to Offset(168f, 96f),
                muzzleGeo.rightWhiskerOrigins[1] to Offset(170f, 108f)
            ).forEach { (origin, tip) ->
                drawLine(
                    brush = Brush.linearGradient(
                        colors = listOf(muzzleStyle.whiskerRootColor, muzzleStyle.whiskerTipColor),
                        start = origin,
                        end = tip
                    ),
                    start = origin,
                    end = tip,
                    strokeWidth = 2.6f,
                    cap = StrokeCap.Round
                )
            }

            // Front Paws (colored with secondaryColor)
            drawOval(secondaryColor, topLeft = Offset(64f, 166f), size = Size(24f, 16f))
            drawOval(secondaryColor, topLeft = Offset(112f, 166f), size = Size(24f, 16f))
        }
    }
}

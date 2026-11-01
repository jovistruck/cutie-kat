package com.example.catgames

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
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
    val frontLeftLegDeg: Float = 0f,
    val frontRightLegDeg: Float = 0f,
    val backLeftLegDeg: Float = 0f,
    val backRightLegDeg: Float = 0f,
    val frontLeftPawLift: Float = 0f,   // 0f..1f lifts paw toward face/ball
    val frontRightPawLift: Float = 0f,  // 0f..1f lifts right paw to roll wool ball / knead
    val tailPhase: Float = 0f,
    val tailExcitement: Float = 1f,
    val eyeState: CatEyeState = CatEyeState.NORMAL,
    val mouthOpen: Float = 0f,          // 0f..1f opens mouth (meow, bite wool ball, eat)
    val showClaws: Boolean = false,
    val lookingAtScreen: Boolean = false
)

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
    waterCupPropIndex: Int = 1
): CatArticulationPose {
    // Positions the 150.dp cat so its paws rest firmly on the floor rug (at ~86% of stage height)
    val baseFloorY = (stageHeightDp * 0.36f - 64f).coerceAtLeast(24f)

    if (action == null) {
        val breath = sin(idleTimeSec * 2.2f)
        // Natural periodic blink every ~3.8 seconds
        val blinkCycle = (idleTimeSec % 3.8f)
        val isBlinking = blinkCycle in 3.55f..3.72f
        return CatArticulationPose(
            offsetXDp = 0f,
            offsetYDp = baseFloorY - breath * 2.5f,
            spineArch = breath * 0.12f,
            headTiltDeg = sin(idleTimeSec * 1.1f) * 4f,
            earTwitchDeg = if ((idleTimeSec % 2.7f) < 0.18f) sin(idleTimeSec * 40f) * 10f else 0f,
            tailPhase = idleTimeSec * 2.5f,
            tailExcitement = 0.7f,
            eyeState = if (isBlinking) CatEyeState.HAPPY_CLOSED else CatEyeState.NORMAL
        )
    }

    val p = progress
    val w2 = sin(p * PI.toFloat() * 2f)
    val w4 = sin(p * PI.toFloat() * 4f)
    val w8 = sin(p * PI.toFloat() * 8f)
    val w12 = sin(p * PI.toFloat() * 12f)

    return when (action) {
        PetAction.ROLL -> {
            // Flexible spine curls as the cat rolls 360 degrees across the rug
            CatArticulationPose(
                offsetXDp = w2 * 38f,
                offsetYDp = baseFloorY + abs(sin(p * PI.toFloat() * 2f)) * 10f,
                bodyRotationDeg = p * 360f,
                spineArch = -0.45f * sin(p * PI.toFloat()),
                bodyStretch = -0.12f,
                headTiltDeg = w4 * 18f,
                frontLeftLegDeg = w4 * 35f,
                frontRightLegDeg = -w4 * 35f,
                backLeftLegDeg = -w4 * 30f,
                backRightLegDeg = w4 * 30f,
                frontLeftPawLift = 0.5f,
                frontRightPawLift = 0.5f,
                tailPhase = p * 14f,
                tailExcitement = 1.6f,
                eyeState = CatEyeState.HAPPY_CLOSED
            )
        }

        PetAction.PURR -> {
            // Arched back, rhythmic purr vibration, happy closed eyes, slow swishing tail
            val vib = sin(p * PI.toFloat() * 32f) * 2.2f
            CatArticulationPose(
                offsetXDp = vib,
                offsetYDp = baseFloorY,
                spineArch = 0.55f + 0.2f * sin(p * PI.toFloat() * 2f),
                headTiltDeg = w4 * 8f,
                headDipY = 6f,
                earTwitchDeg = w8 * 6f,
                tailPhase = p * 8f,
                tailExcitement = 1.1f,
                eyeState = CatEyeState.HAPPY_CLOSED
            )
        }

        PetAction.MEOW -> {
            // Perks up, stretches neck, opens mouth wide in two expressive meows
            val meowPulse = abs(sin(p * PI.toFloat() * 2f))
            CatArticulationPose(
                offsetXDp = 0f,
                offsetYDp = baseFloorY - meowPulse * 14f,
                spineArch = 0.25f * meowPulse,
                bodyStretch = 0.1f * meowPulse,
                headTiltDeg = sin(p * PI.toFloat() * 4f) * 10f,
                headDipY = -10f * meowPulse,
                earTwitchDeg = 8f * meowPulse,
                tailPhase = p * 10f,
                tailExcitement = 1.3f,
                eyeState = CatEyeState.WIDE_PLAYFUL,
                mouthOpen = meowPulse.coerceIn(0f, 1f)
            )
        }

        PetAction.BELLY_RUB -> {
            // Flips onto back on the floor, wiggling spine and pedaling all 4 paws in the air
            CatArticulationPose(
                offsetXDp = w4 * 18f,
                offsetYDp = baseFloorY + 16f,
                bodyRotationDeg = 180f + w4 * 16f,
                spineArch = -0.35f * w4,
                headTiltDeg = -w4 * 20f,
                frontLeftLegDeg = w8 * 42f,
                frontRightLegDeg = -w8 * 42f,
                backLeftLegDeg = -w8 * 38f,
                backRightLegDeg = w8 * 38f,
                frontLeftPawLift = 0.65f,
                frontRightPawLift = 0.65f,
                tailPhase = p * 14f,
                tailExcitement = 1.5f,
                eyeState = CatEyeState.HAPPY_CLOSED,
                mouthOpen = 0.3f
            )
        }

        PetAction.RUB_WHISKERS -> {
            // Lifts front paws alternatingly up to cheeks/whiskers and tilts head into the paw
            val leftTurn = p < 0.5f
            val stroke = abs(sin(p * PI.toFloat() * 6f))
            CatArticulationPose(
                offsetXDp = 0f,
                offsetYDp = baseFloorY,
                spineArch = 0.2f,
                headTiltDeg = if (leftTurn) -16f * stroke else 16f * stroke,
                headDipY = 8f * stroke,
                frontLeftPawLift = if (leftTurn) 0.85f * stroke else 0.1f,
                frontRightPawLift = if (!leftTurn) 0.85f * stroke else 0.1f,
                frontLeftLegDeg = if (leftTurn) -35f * stroke else 0f,
                frontRightLegDeg = if (!leftTurn) 35f * stroke else 0f,
                tailPhase = p * 7f,
                eyeState = CatEyeState.HAPPY_CLOSED
            )
        }

        PetAction.KNEADING -> {
            // Alternating front paws pressing down and lifting up ("making biscuits") with arched spine
            val leftPress = (0.5f + 0.5f * sin(p * PI.toFloat() * 8f))
            val rightPress = (0.5f + 0.5f * sin(p * PI.toFloat() * 8f + PI.toFloat()))
            CatArticulationPose(
                offsetXDp = w8 * 4f,
                offsetYDp = baseFloorY + 4f,
                spineArch = 0.45f + 0.15f * w8,
                headDipY = 10f + w4 * 4f,
                headTiltDeg = w4 * 7f,
                frontLeftPawLift = (1f - leftPress) * 0.55f,
                frontRightPawLift = (1f - rightPress) * 0.55f,
                frontLeftLegDeg = (leftPress - 0.5f) * 28f,
                frontRightLegDeg = (rightPress - 0.5f) * 28f,
                tailPhase = p * 9f,
                eyeState = CatEyeState.HAPPY_CLOSED
            )
        }

        PetAction.JUMPING_AROUND -> {
            // Dynamic leaping arcs across the room: crouch -> stretch in mid-air -> land!
            val jumpArc = abs(sin(p * PI.toFloat() * 3f))
            val jumpDir = cos(p * PI.toFloat() * 3f)
            val jumpX = sin(p * PI.toFloat() * 2f) * (stageWidthDp * 0.24f)
            val jumpY = baseFloorY - jumpArc * (stageHeightDp * 0.28f)
            CatArticulationPose(
                offsetXDp = jumpX,
                offsetYDp = jumpY,
                bodyRotationDeg = jumpDir * 18f,
                spineArch = if (jumpArc > 0.4f) -0.35f else 0.4f,
                bodyStretch = if (jumpArc > 0.3f) 0.28f * jumpArc else -0.15f,
                frontLeftLegDeg = -45f * jumpArc,
                frontRightLegDeg = -30f * jumpArc,
                backLeftLegDeg = 45f * jumpArc,
                backRightLegDeg = 35f * jumpArc,
                tailPhase = p * 18f,
                tailExcitement = 1.8f,
                eyeState = CatEyeState.WIDE_PLAYFUL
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
    }
}

/**
 * Reusable Composable that renders our customizable, articulated cat at any size.
 */
@Composable
fun RealisticCatView(
    primaryColor: Color,
    secondaryColor: Color,
    eyeColor: Color = Color(0xFF2E5A27),
    pose: CatArticulationPose = CatArticulationPose(),
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        drawArticulatedCat(
            primaryColor = primaryColor,
            secondaryColor = secondaryColor,
            eyeColor = eyeColor,
            pose = pose
        )
    }
}

/**
 * Draws the articulated, flexible cat inside a [DrawScope] normalized to a 200x200 virtual coordinate space.
 */
fun DrawScope.drawArticulatedCat(
    primaryColor: Color,
    secondaryColor: Color,
    eyeColor: Color,
    pose: CatArticulationPose
) {
    val boxSize = minOf(size.width, size.height)
    val scale = boxSize / 200f
    val darkerPrimary = darkenColor(primaryColor, 0.80f)
    val pinkAccent = Color(0xFFFF8DA1)
    val outlineDark = Color(0xFF2D221B)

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
        // Then apply pose scale and rotation around the virtual center (100, 108)
        scale(
            scaleX = pose.scaleX,
            scaleY = pose.scaleY,
            pivot = Offset(100f, 108f)
        )
        rotate(
            degrees = pose.bodyRotationDeg,
            pivot = Offset(100f, 108f)
        )
    }) {
        val archY = -pose.spineArch * 18f
        val stretchX = pose.bodyStretch * 22f

        // 1. MULTI-SEGMENT FLEXIBLE SINE-WAVE TAIL
        val tailBase = Offset(138f + stretchX * 0.5f, 142f + archY * 0.3f)
        val wag1 = sin(pose.tailPhase) * 20f * pose.tailExcitement
        val wag2 = cos(pose.tailPhase * 1.3f) * 26f * pose.tailExcitement
        val tailTip = Offset(176f + wag2 * 0.6f, 88f + wag1 * 0.4f)

        val tailPath = Path().apply {
            moveTo(tailBase.x, tailBase.y)
            cubicTo(
                168f + wag1, 146f,
                186f - wag1 * 0.7f, 114f,
                tailTip.x, tailTip.y
            )
        }
        drawPath(
            path = tailPath,
            color = primaryColor,
            style = Stroke(width = 16f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        // Secondary color tail tip
        drawCircle(
            color = secondaryColor,
            radius = 8.5f,
            center = tailTip
        )

        // 2. BACK LEGS (Articulated behind torso)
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

        // 3. FLEXIBLE TORSO & SPINE (Curved Bézier body that arches and stretches)
        val bodyLeft = 58f - stretchX
        val bodyRight = 142f + stretchX
        val bodyTop = 104f + archY
        val bodyBottom = 164f - archY * 0.25f

        val torsoPath = Path().apply {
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
        drawPath(path = torsoPath, color = primaryColor)

        // Secondary Color Fluffy Belly / Chest Patch
        drawOval(
            color = secondaryColor,
            topLeft = Offset(74f - stretchX * 0.2f, bodyTop + 14f),
            size = Size(52f + stretchX * 0.4f, (bodyBottom - bodyTop) * 0.78f)
        )

        // Tabby Back Stripes in Cat-Type-Specific Pattern Color (non-customizable, chosen by cat type)
        val stripeColor = CatCustomizationCatalog.resolvePatternColorForCatType(primaryColor)
        drawLine(
            color = stripeColor,
            start = Offset(66f, bodyTop + 22f),
            end = Offset(78f, bodyTop + 26f),
            strokeWidth = 5f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = stripeColor,
            start = Offset(134f, bodyTop + 22f),
            end = Offset(122f, bodyTop + 26f),
            strokeWidth = 5f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = stripeColor,
            start = Offset(68f, bodyTop + 34f),
            end = Offset(79f, bodyTop + 37f),
            strokeWidth = 4.5f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = stripeColor,
            start = Offset(132f, bodyTop + 34f),
            end = Offset(121f, bodyTop + 37f),
            strokeWidth = 4.5f,
            cap = StrokeCap.Round
        )

        // 4. FRONT LEGS & ARTICULATED PAWS (Can reach up, knead, roll wool ball, or show claws)
        drawArticulatedLeg(
            hip = Offset(78f - stretchX * 0.25f, 142f + archY * 0.2f),
            swingDeg = pose.frontLeftLegDeg,
            lift = pose.frontLeftPawLift,
            legLength = 36f,
            primaryColor = primaryColor,
            pawColor = secondaryColor,
            showClaws = pose.showClaws,
            pinkBeans = pose.frontLeftPawLift > 0.35f
        )
        drawArticulatedLeg(
            hip = Offset(122f + stretchX * 0.25f, 142f + archY * 0.2f),
            swingDeg = pose.frontRightLegDeg,
            lift = pose.frontRightPawLift,
            legLength = 36f,
            primaryColor = primaryColor,
            pawColor = secondaryColor,
            showClaws = pose.showClaws,
            pinkBeans = pose.frontRightPawLift > 0.35f
        )

        // 5. CUTE COLLAR & GOLDEN JINGLE BELL + ARTICULATED HEAD, EARS, EYES, BLUSH, WHISKERS & MOUTH
        drawRoundRect(
            color = Color(0xFFFF5252),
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

        withTransform({
            translate(left = pose.headReachX, top = pose.headDipY + archY * 0.35f)
            rotate(degrees = pose.headTiltDeg, pivot = Offset(100f, 86f))
        }) {
            // Left Ear (with independent ear twitch & inner ear fluff)
            withTransform({
                rotate(degrees = pose.earTwitchDeg, pivot = Offset(58f, 62f))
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

            // Right Ear (with independent ear twitch & inner ear fluff)
            withTransform({
                rotate(degrees = -pose.earTwitchDeg, pivot = Offset(142f, 62f))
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
                lineTo(29f, 90f)
                lineTo(40f, 96f)
                lineTo(31f, 104f)
                lineTo(48f, 112f)
                close()
            }
            drawPath(leftTuft, color = primaryColor)
            val rightTuft = Path().apply {
                moveTo(156f, 82f)
                lineTo(171f, 90f)
                lineTo(160f, 96f)
                lineTo(169f, 104f)
                lineTo(152f, 112f)
                close()
            }
            drawPath(rightTuft, color = primaryColor)

            // Plump Rounded Cat Head
            drawOval(
                color = primaryColor,
                topLeft = Offset(38f, 42f),
                size = Size(124f, 94f)
            )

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
                // Back-of-head pattern stripes facing the TV
                drawLine(stripeColor, Offset(100f, 52f), Offset(100f, 92f), strokeWidth = 6f, cap = StrokeCap.Round)
                drawLine(stripeColor, Offset(74f, 68f), Offset(126f, 68f), strokeWidth = 5f, cap = StrokeCap.Round)
                drawLine(stripeColor, Offset(70f, 84f), Offset(130f, 84f), strokeWidth = 5f, cap = StrokeCap.Round)
                drawLine(stripeColor, Offset(78f, 100f), Offset(122f, 100f), strokeWidth = 4.5f, cap = StrokeCap.Round)
            } else {
                // Secondary Color Fluffy Muzzle & Chin Patch
                drawOval(
                    color = secondaryColor,
                    topLeft = Offset(68f, 91f),
                    size = Size(64f, 39f)
                )

                // Rosy Pink Kawaii Cheek Blushes
                drawOval(
                    color = Color(0xFFFF8DA1).copy(alpha = 0.48f),
                    topLeft = Offset(48f, 95f),
                    size = Size(22f, 13f)
                )
                drawOval(
                    color = Color(0xFFFF8DA1).copy(alpha = 0.48f),
                    topLeft = Offset(130f, 95f),
                    size = Size(22f, 13f)
                )

                // Forehead Tabby Stripes
                drawLine(stripeColor, Offset(100f, 47f), Offset(100f, 64f), strokeWidth = 5f, cap = StrokeCap.Round)
                drawLine(stripeColor, Offset(86f, 50f), Offset(91f, 64f), strokeWidth = 4.5f, cap = StrokeCap.Round)
                drawLine(stripeColor, Offset(114f, 50f), Offset(109f, 64f), strokeWidth = 4.5f, cap = StrokeCap.Round)

                // Ultra-Cute Big Sparkling Eyes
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
                        // Dizzy spiral X/swirls + giant shaggy fur bangs flopped right over both eyes!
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
                        // Left Eye Iris + Big Pupil + Dual Starlight Catchlights
                        drawOval(eyeColor, topLeft = Offset(59f, 71f), size = Size(28f, 30f))
                        drawCircle(outlineDark, radius = pupilRadius, center = Offset(73f, 86f))
                        drawCircle(Color.White, radius = 4.8f, center = Offset(68.5f, 80.5f))
                        drawCircle(Color.White, radius = 2.3f, center = Offset(77.5f, 91f))

                        // Right Eye Iris + Big Pupil + Dual Starlight Catchlights
                        drawOval(eyeColor, topLeft = Offset(113f, 71f), size = Size(28f, 30f))
                        drawCircle(outlineDark, radius = pupilRadius, center = Offset(127f, 86f))
                        drawCircle(Color.White, radius = 4.8f, center = Offset(122.5f, 80.5f))
                        drawCircle(Color.White, radius = 2.3f, center = Offset(131.5f, 91f))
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

                // Open Mouth / Tongue (when meowing, biting wool ball, drinking milk, eating fish, or crazy ultra zoomies!)
                if (pose.mouthOpen > 0.08f) {
                    val openHeight = (pose.mouthOpen * 18f).coerceIn(4f, 20f)
                    drawRoundRect(
                        color = Color(0xFF7B1FA2),
                        topLeft = Offset(91f, 108f),
                        size = Size(18f, openHeight),
                        cornerRadius = CornerRadius(9f, 9f)
                    )
                    drawOval(
                        color = pinkAccent,
                        topLeft = Offset(93f, 110f + openHeight * 0.22f),
                        size = Size(14f, openHeight * 0.75f)
                    )
                }

                // W-Shaped Cat Smile
                val mouthPath = Path().apply {
                    moveTo(86f, 111f)
                    quadraticTo(93f, 118f, 100f, 107f)
                    quadraticTo(107f, 118f, 114f, 111f)
                }
                drawPath(mouthPath, color = outlineDark, style = Stroke(width = 3.2f, cap = StrokeCap.Round))

                // Twitching Whiskers
                val whiskerTwitch = pose.earTwitchDeg * 0.4f
                drawLine(outlineDark, Offset(28f, 95f + whiskerTwitch), Offset(64f, 100f), strokeWidth = 2.6f, cap = StrokeCap.Round)
                drawLine(outlineDark, Offset(26f, 108f - whiskerTwitch), Offset(64f, 106f), strokeWidth = 2.6f, cap = StrokeCap.Round)
                drawLine(outlineDark, Offset(172f, 95f - whiskerTwitch), Offset(136f, 100f), strokeWidth = 2.6f, cap = StrokeCap.Round)
                drawLine(outlineDark, Offset(174f, 108f + whiskerTwitch), Offset(136f, 106f), strokeWidth = 2.6f, cap = StrokeCap.Round)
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
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val boxSize = minOf(size.width, size.height)
        val scale = boxSize / 200f
        val headShade = lightenColor(primaryColor, 0.06f)
        val stripeColor = darkenColor(primaryColor, 0.78f)
        val earInner = Color(0xFFFFADAD)
        val eyeDark = Color(0xFF2D221B)
        val nosePink = Color(0xFFFF758F)
        val whiskerBrown = Color(0xFF5A3E28)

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
            drawPath(bodyPath, color = primaryColor)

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
            drawPath(headPath, color = headShade)

            // Tabby Forehead Stripes
            drawLine(stripeColor, Offset(100f, 48f), Offset(100f, 66f), strokeWidth = 5f, cap = StrokeCap.Round)
            drawLine(stripeColor, Offset(87f, 51f), Offset(91f, 66f), strokeWidth = 5f, cap = StrokeCap.Round)
            drawLine(stripeColor, Offset(113f, 51f), Offset(109f, 66f), strokeWidth = 5f, cap = StrokeCap.Round)

            // Cheek Stripes
            drawLine(stripeColor, Offset(45f, 92f), Offset(58f, 94f), strokeWidth = 4.5f, cap = StrokeCap.Round)
            drawLine(stripeColor, Offset(46f, 102f), Offset(60f, 102f), strokeWidth = 4.5f, cap = StrokeCap.Round)
            drawLine(stripeColor, Offset(155f, 92f), Offset(142f, 94f), strokeWidth = 4.5f, cap = StrokeCap.Round)
            drawLine(stripeColor, Offset(154f, 102f), Offset(140f, 102f), strokeWidth = 4.5f, cap = StrokeCap.Round)

            // Left Eye & Right Eye
            drawOval(eyeDark, topLeft = Offset(64f, 77f), size = Size(20f, 22f))
            drawCircle(Color.White, radius = 3.5f, center = Offset(71f, 84f))
            drawOval(eyeDark, topLeft = Offset(116f, 77f), size = Size(20f, 22f))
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

            // Whiskers
            drawLine(whiskerBrown, Offset(32f, 96f), Offset(64f, 100f), strokeWidth = 2.8f, cap = StrokeCap.Round)
            drawLine(whiskerBrown, Offset(30f, 108f), Offset(64f, 106f), strokeWidth = 2.8f, cap = StrokeCap.Round)
            drawLine(whiskerBrown, Offset(168f, 96f), Offset(136f, 100f), strokeWidth = 2.8f, cap = StrokeCap.Round)
            drawLine(whiskerBrown, Offset(170f, 108f), Offset(136f, 106f), strokeWidth = 2.8f, cap = StrokeCap.Round)

            // Front Paws (colored with secondaryColor)
            drawOval(secondaryColor, topLeft = Offset(64f, 166f), size = Size(24f, 16f))
            drawOval(secondaryColor, topLeft = Offset(112f, 166f), size = Size(24f, 16f))
        }
    }
}

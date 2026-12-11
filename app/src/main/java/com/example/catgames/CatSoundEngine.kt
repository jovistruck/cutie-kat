package com.example.catgames

import android.content.Context
import android.media.MediaPlayer
import android.os.Handler
import android.os.Looper

/**
 * Plays real recorded cat sounds (meows, purring) and real-life prop recordings
 * (drinking milk, eating fish, running shower water, scratching, wool ball play, litter box)
 * from `res/raw/`. Respects [isSoundEnabled] globally.
 */
object CatSoundEngine {
    @Volatile
    var isSoundEnabled: Boolean = true
        private set

    private var appContext: Context? = null
    private val mainHandler = Handler(Looper.getMainLooper())
    private val activePlayers = mutableSetOf<MediaPlayer>()
    private val actionPlayers = mutableSetOf<MediaPlayer>()
    private val ACTION_TOKEN = Any()

    @Volatile
    private var actionGeneration: Long = 0L

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    fun setSoundEnabled(enabled: Boolean) {
        isSoundEnabled = enabled
        if (!enabled) {
            stopAll()
        }
    }

    fun stopAll() {
        actionGeneration++
        mainHandler.post {
            mainHandler.removeCallbacksAndMessages(null)
            releasePlayerSet(actionPlayers)
            releasePlayerSet(activePlayers)
        }
    }

    private fun beginActionSoundGeneration(): Long {
        val gen = ++actionGeneration
        mainHandler.post {
            mainHandler.removeCallbacksAndMessages(ACTION_TOKEN)
            releasePlayerSet(actionPlayers)
        }
        return gen
    }

    private fun releasePlayerSet(players: MutableSet<MediaPlayer>) {
        val snapshot = players.toList()
        players.clear()
        snapshot.forEach { player ->
            activePlayers.remove(player)
            actionPlayers.remove(player)
            runCatching {
                if (player.isPlaying) player.stop()
            }
            runCatching {
                player.release()
            }
        }
    }

    private fun postActionDelayed(delayMs: Long, expectedGen: Long, block: () -> Unit) {
        mainHandler.postAtTime(
            {
                if (isSoundEnabled && actionGeneration == expectedGen) {
                    block()
                }
            },
            ACTION_TOKEN,
            android.os.SystemClock.uptimeMillis() + delayMs
        )
    }

    fun playForAction(action: PetAction) {
        if (!isSoundEnabled) return
        val gen = beginActionSoundGeneration()
        when (action) {
            PetAction.MEOW -> {
                playRawResource(R.raw.real_cat_meow, maxDurationMs = 1600L, isActionSound = true, expectedGen = gen)
                postActionDelayed(1100L, gen) {
                    playRawResource(R.raw.real_cat_chirp, maxDurationMs = 1400L, isActionSound = true, expectedGen = gen)
                }
            }
            PetAction.PURR,
            PetAction.BELLY_RUB,
            PetAction.KNEADING,
            PetAction.RUB_WHISKERS,
            PetAction.SLEEP_NAP -> playPurr(durationMs = 3400L, isActionSound = true, expectedGen = gen)
            PetAction.ROLL,
            PetAction.JUMPING_AROUND,
            PetAction.FEATHER_WAND,
            PetAction.CHASE_LASER,
            PetAction.CHASE_SHADOW,
            PetAction.CATIO_TUBE -> playChirpAndPlay(expectedGen = gen)
            PetAction.ULTRA_ZOOMIES -> playUltraZoomies(expectedGen = gen)
            PetAction.CATCH_BALL -> playWoolBallBiteAndRoll(expectedGen = gen)
            PetAction.CARDBOARD_BOX -> playCardboardBoxTrain(expectedGen = gen)
            PetAction.SCRATCH_WALL,
            PetAction.CLIMB_WALL -> playScratch(expectedGen = gen)
            PetAction.FEED_MILK -> playDrinkMilk(expectedGen = gen)
            PetAction.FEED_FISH -> playEatFish(expectedGen = gen)
            PetAction.TOILET_BREAK -> playToiletBreak(expectedGen = gen)
            PetAction.SHOWER_BREAK -> playShowerBubbles(expectedGen = gen)
            PetAction.KNOCK_WATER_CUP -> {
                playRawResource(R.raw.real_cat_chirp, maxDurationMs = 1200L, isActionSound = true, expectedGen = gen)
                postActionDelayed(1450L, gen) {
                    playRawResource(R.raw.real_water_splash, maxDurationMs = 1900L, isActionSound = true, expectedGen = gen)
                }
            }
            PetAction.WAIT_AND_POUNCE -> {
                playPurr(durationMs = 2000L, isActionSound = true, expectedGen = gen)
                postActionDelayed(2280L, gen) {
                    playRawResource(R.raw.real_cat_chirp, maxDurationMs = 1300L, isActionSound = true, expectedGen = gen)
                }
            }
            PetAction.GO_HIDE_BURST -> {
                playRawResource(R.raw.real_cat_chirp, maxDurationMs = 900L, isActionSound = true, expectedGen = gen)
                postActionDelayed(2100L, gen) {
                    playRawResource(R.raw.real_cardboard_box, maxDurationMs = 1200L, isActionSound = true, expectedGen = gen)
                }
                postActionDelayed(4550L, gen) {
                    playRawResource(R.raw.real_cat_meow, maxDurationMs = 1400L, isActionSound = true, expectedGen = gen)
                }
            }
            PetAction.MOONWALK -> {
                playRawResource(R.raw.real_cat_chirp, maxDurationMs = 1200L, isActionSound = true, expectedGen = gen)
                postActionDelayed(1500L, gen) {
                    playRawResource(R.raw.real_cat_meow, maxDurationMs = 1300L, isActionSound = true, expectedGen = gen)
                }
            }
            PetAction.RAINBOW_ZOOMIES -> playUltraZoomies(expectedGen = gen)
            PetAction.ROYAL_STRETCH,
            PetAction.GALAXY_PURR,
            PetAction.LAP_NAP -> playPurr(durationMs = 3800L, isActionSound = true, expectedGen = gen)
            PetAction.WATCH_RAIN -> {
                playRawResource(R.raw.real_cat_chirp, maxDurationMs = 1200L, isActionSound = true, expectedGen = gen)
                postActionDelayed(1300L, gen) {
                    playRawResource(R.raw.real_water_splash, maxDurationMs = 1200L, isActionSound = true, expectedGen = gen)
                }
            }
            PetAction.BRING_GIFT -> {
                playRawResource(R.raw.real_cat_chirp, maxDurationMs = 1200L, isActionSound = true, expectedGen = gen)
                postActionDelayed(1800L, gen) {
                    playUnlockChime()
                }
            }
            PetAction.GROOM_PAW -> playPurr(durationMs = 2800L, isActionSound = true, expectedGen = gen)
            PetAction.CURIOUS_LOOK,
            PetAction.INVESTIGATE_FURNITURE -> {
                playRawResource(R.raw.real_cat_chirp, maxDurationMs = 1100L, isActionSound = true, expectedGen = gen)
            }
            PetAction.WINDOW_GAZE -> {
                playPurr(durationMs = 2400L, isActionSound = true, expectedGen = gen)
                postActionDelayed(1900L, gen) {
                    playRawResource(R.raw.real_cat_chirp, maxDurationMs = 1000L, isActionSound = true, expectedGen = gen)
                }
            }
            PetAction.CHASE_BUTTERFLY -> playChirpAndPlay(expectedGen = gen)
            PetAction.LEAD_PLAYER -> {
                playRawResource(R.raw.real_cat_chirp, maxDurationMs = 1100L, isActionSound = true, expectedGen = gen)
                postActionDelayed(1250L, gen) {
                    playRawResource(R.raw.real_cat_meow, maxDurationMs = 1200L, isActionSound = true, expectedGen = gen)
                }
            }
            PetAction.WANDER_EXPLORE,
            PetAction.LOOK_BEHIND,
            PetAction.PAW_AIR,
            PetAction.STARE_AT_NOTHING -> {
                playRawResource(R.raw.real_cat_chirp, maxDurationMs = 950L, isActionSound = true, expectedGen = gen)
            }
            PetAction.SIT_AND_WATCH,
            PetAction.SUDDEN_STRETCH,
            PetAction.BIG_YAWN,
            PetAction.SIDE_FLOP,
            PetAction.FUNNY_SLEEP_POSE,
            PetAction.LEGENDARY_ZEN_BLOSSOM -> {
                playPurr(durationMs = 3000L, isActionSound = true, expectedGen = gen)
            }
            PetAction.PLAY_BOW,
            PetAction.TAIL_CHASE,
            PetAction.EXCITED_HOP,
            PetAction.CIRCLE_SPIN -> playChirpAndPlay(expectedGen = gen)
            PetAction.LEGENDARY_FLOAT_PURR -> {
                playPurr(durationMs = 3800L, isActionSound = true, expectedGen = gen)
                postActionDelayed(900L, gen) {
                    playRawResource(R.raw.real_cat_chirp, maxDurationMs = 1200L, isActionSound = true, expectedGen = gen)
                }
            }
            PetAction.LEGENDARY_VICTORY_DANCE -> {
                playRawResource(R.raw.real_cat_chirp, maxDurationMs = 1100L, isActionSound = true, expectedGen = gen)
                postActionDelayed(1100L, gen) {
                    playRawResource(R.raw.real_cat_meow, maxDurationMs = 1200L, isActionSound = true, expectedGen = gen)
                }
                postActionDelayed(2300L, gen) {
                    playRawResource(R.raw.real_cat_chirp, maxDurationMs = 1100L, isActionSound = true, expectedGen = gen)
                }
            }
        }
    }

    fun playMeow() {
        playRawResource(R.raw.real_cat_meow, maxDurationMs = 1600L)
    }

    fun playChirp() {
        playRawResource(R.raw.real_cat_chirp, maxDurationMs = 1600L)
    }

    fun playPurr(durationMs: Long = 3200L, isActionSound: Boolean = false, expectedGen: Long? = null) {
        // Layer the warm audible close-mic purr WAV with the natural purr recording so it is clearly heard on all speakers
        playRawResource(R.raw.real_purr_audible, maxDurationMs = durationMs, loop = true, isActionSound = isActionSound, expectedGen = expectedGen)
        playRawResource(R.raw.real_cat_purr, maxDurationMs = durationMs, loop = true, isActionSound = isActionSound, expectedGen = expectedGen)
    }

    fun playCardboardBoxTrain(expectedGen: Long? = null) {
        playRawResource(R.raw.real_cardboard_box, maxDurationMs = 3600L, loop = true, isActionSound = true, expectedGen = expectedGen)
        playRawResource(R.raw.real_cat_chirp, maxDurationMs = 1400L, isActionSound = true, expectedGen = expectedGen)
    }

    fun playSwitchClick() {
        playRawResource(R.raw.real_switch_click, maxDurationMs = 350L)
    }

    fun playDrinkMilk(expectedGen: Long? = null) {
        playRawResource(R.raw.real_milk_drink, maxDurationMs = 3400L, loop = true, isActionSound = true, expectedGen = expectedGen)
    }

    fun playEatFish(expectedGen: Long? = null) {
        playRawResource(R.raw.real_fish_eat, maxDurationMs = 3400L, loop = true, isActionSound = true, expectedGen = expectedGen)
    }

    fun playShowerBubbles(expectedGen: Long? = null) {
        playRawResource(R.raw.real_shower_water, maxDurationMs = 5200L, loop = true, isActionSound = true, expectedGen = expectedGen)
    }

    fun playScratch(expectedGen: Long? = null) {
        playRawResource(R.raw.real_scratch, maxDurationMs = 3400L, loop = true, isActionSound = true, expectedGen = expectedGen)
        playRawResource(R.raw.real_cat_chirp, maxDurationMs = 1400L, isActionSound = true, expectedGen = expectedGen)
    }

    fun playToiletBreak(expectedGen: Long? = null) {
        val gen = expectedGen ?: ++actionGeneration
        playRawResource(R.raw.real_toilet, maxDurationMs = 3200L, loop = true, isActionSound = true, expectedGen = gen)
        postActionDelayed(2200L, gen) {
            playRawResource(R.raw.real_cat_meow, maxDurationMs = 1400L, isActionSound = true, expectedGen = gen)
        }
    }

    fun playWoolBallBiteAndRoll(expectedGen: Long? = null) {
        val gen = expectedGen ?: ++actionGeneration
        playRawResource(R.raw.real_ball_play, maxDurationMs = 3400L, loop = true, isActionSound = true, expectedGen = gen)
        postActionDelayed(400L, gen) {
            playPurr(durationMs = 2200L, isActionSound = true, expectedGen = gen)
        }
    }

    fun playChirpAndPlay(expectedGen: Long? = null) {
        playRawResource(R.raw.real_cat_chirp, maxDurationMs = 1500L, isActionSound = true, expectedGen = expectedGen)
        playRawResource(R.raw.real_ball_play, maxDurationMs = 3200L, loop = true, isActionSound = true, expectedGen = expectedGen)
    }

    fun playUltraZoomies(expectedGen: Long? = null) {
        if (!isSoundEnabled) return
        val gen = expectedGen ?: ++actionGeneration
        playRawResource(R.raw.real_cat_chirp, maxDurationMs = 1400L, isActionSound = true, expectedGen = gen)
        playRawResource(R.raw.real_cardboard_box, maxDurationMs = 4600L, loop = true, isActionSound = true, expectedGen = gen)
        playRawResource(R.raw.real_ball_play, maxDurationMs = 4600L, loop = true, isActionSound = true, expectedGen = gen)
        postActionDelayed(1200L, gen) {
            playRawResource(R.raw.real_cat_meow, maxDurationMs = 1200L, isActionSound = true, expectedGen = gen)
        }
        postActionDelayed(2500L, gen) {
            playRawResource(R.raw.real_cat_chirp, maxDurationMs = 1200L, isActionSound = true, expectedGen = gen)
        }
        postActionDelayed(3700L, gen) {
            playRawResource(R.raw.real_cat_meow, maxDurationMs = 1200L, isActionSound = true, expectedGen = gen)
        }
    }

    fun playTvCrash() {
        if (!isSoundEnabled) return
        val gen = beginActionSoundGeneration()
        playRawResource(R.raw.real_scratch, maxDurationMs = 1500L, isActionSound = true, expectedGen = gen)
        postActionDelayed(1750L, gen) { // Timing precisely matches TV crashing onto the media stand!
            playRawResource(R.raw.real_loud_scary_bang, maxDurationMs = 2400L, isActionSound = true, expectedGen = gen)
        }
    }

    fun playLoudScaryBang() {
        if (!isSoundEnabled) return
        playRawResource(R.raw.real_loud_scary_bang, maxDurationMs = 2400L)
    }

    fun playPop(tapCount: Int) {
        val resId = if (tapCount % 2 == 0) R.raw.real_cat_meow else R.raw.real_cat_chirp
        playRawResource(resId, maxDurationMs = 900L)
    }

    fun playHalfPop() {
        playRawResource(R.raw.real_purr_audible, maxDurationMs = 900L)
    }

    fun playUnlockChime() {
        playRawResource(R.raw.real_cat_meow, maxDurationMs = 1200L)
    }

    /**
     * Plays a joyful, rarity-scaled audio fanfare whenever a new secret is discovered.
     */
    fun playSecretDiscoveryFanfare(rarity: SecretRarity) {
        if (!isSoundEnabled) return
        when (rarity) {
            SecretRarity.COMMON, SecretRarity.UNCOMMON -> {
                playRawResource(R.raw.real_cat_chirp, maxDurationMs = 1100L)
            }
            SecretRarity.RARE, SecretRarity.EPIC -> {
                playRawResource(R.raw.real_cat_chirp, maxDurationMs = 1200L)
                mainHandler.postDelayed({
                    if (isSoundEnabled) playRawResource(R.raw.real_cat_meow, maxDurationMs = 1200L)
                }, 420L)
            }
            SecretRarity.LEGENDARY, SecretRarity.MYTHICAL -> {
                playRawResource(R.raw.real_cat_chirp, maxDurationMs = 1300L)
                playPurr(durationMs = 2600L)
                mainHandler.postDelayed({
                    if (isSoundEnabled) playRawResource(R.raw.real_cat_meow, maxDurationMs = 1400L)
                }, 450L)
                if (rarity == SecretRarity.MYTHICAL) {
                    mainHandler.postDelayed({
                        if (isSoundEnabled) playRawResource(R.raw.real_cat_chirp, maxDurationMs = 1300L)
                    }, 1050L)
                }
            }
        }
    }

    private fun playRawResource(
        resId: Int,
        maxDurationMs: Long,
        loop: Boolean = false,
        isActionSound: Boolean = false,
        expectedGen: Long? = null
    ) {
        if (!isSoundEnabled) return
        val ctx = appContext ?: return
        mainHandler.post {
            if (!isSoundEnabled) return@post
            if (expectedGen != null && actionGeneration != expectedGen) return@post
            runCatching {
                val player = MediaPlayer.create(ctx, resId) ?: return@runCatching
                player.isLooping = loop
                activePlayers.add(player)
                if (isActionSound) {
                    actionPlayers.add(player)
                }
                val cleanup: (MediaPlayer) -> Unit = { mp ->
                    activePlayers.remove(mp)
                    actionPlayers.remove(mp)
                    runCatching { mp.release() }
                }
                player.setOnCompletionListener { mp ->
                    cleanup(mp)
                }
                player.setOnErrorListener { mp, _, _ ->
                    cleanup(mp)
                    true
                }
                player.start()
                val stopTask = Runnable {
                    if (activePlayers.remove(player)) {
                        actionPlayers.remove(player)
                        runCatching {
                            if (player.isPlaying) player.stop()
                        }
                        runCatching {
                            player.release()
                        }
                    }
                }
                if (isActionSound) {
                    mainHandler.postAtTime(
                        stopTask,
                        ACTION_TOKEN,
                        android.os.SystemClock.uptimeMillis() + maxDurationMs
                    )
                } else {
                    mainHandler.postDelayed(stopTask, maxDurationMs)
                }
            }
        }
    }
}

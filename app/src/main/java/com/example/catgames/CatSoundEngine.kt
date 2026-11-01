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
        mainHandler.post {
            val iterator = activePlayers.iterator()
            while (iterator.hasNext()) {
                val player = iterator.next()
                runCatching {
                    if (player.isPlaying) player.stop()
                    player.release()
                }
                iterator.remove()
            }
        }
    }

    fun playForAction(action: PetAction) {
        if (!isSoundEnabled) return
        when (action) {
            PetAction.MEOW -> {
                playMeow()
                mainHandler.postDelayed({ if (isSoundEnabled) playChirp() }, 1200L)
            }
            PetAction.PURR,
            PetAction.BELLY_RUB,
            PetAction.KNEADING,
            PetAction.RUB_WHISKERS,
            PetAction.SLEEP_NAP -> playPurr(durationMs = 3400L)
            PetAction.ROLL,
            PetAction.JUMPING_AROUND,
            PetAction.FEATHER_WAND,
            PetAction.CHASE_LASER,
            PetAction.CHASE_SHADOW -> playChirpAndPlay()
            PetAction.ULTRA_ZOOMIES -> playUltraZoomies()
            PetAction.CATCH_BALL -> playWoolBallBiteAndRoll()
            PetAction.CARDBOARD_BOX -> playCardboardBoxTrain()
            PetAction.SCRATCH_WALL,
            PetAction.CLIMB_WALL -> playScratch()
            PetAction.FEED_MILK -> playDrinkMilk()
            PetAction.FEED_FISH -> playEatFish()
            PetAction.TOILET_BREAK -> playToiletBreak()
            PetAction.SHOWER_BREAK -> playShowerBubbles()
            PetAction.KNOCK_WATER_CUP -> {
                playChirp()
                mainHandler.postDelayed({
                    if (isSoundEnabled) {
                        playRawResource(R.raw.real_water_splash, maxDurationMs = 1900L)
                    }
                }, 850L)
            }
        }
    }

    fun playMeow() {
        playRawResource(R.raw.real_cat_meow, maxDurationMs = 1600L)
    }

    fun playChirp() {
        playRawResource(R.raw.real_cat_chirp, maxDurationMs = 1600L)
    }

    fun playPurr(durationMs: Long = 3200L) {
        // Layer the warm audible close-mic purr WAV with the natural purr recording so it is clearly heard on all speakers
        playRawResource(R.raw.real_purr_audible, maxDurationMs = durationMs, loop = true)
        playRawResource(R.raw.real_cat_purr, maxDurationMs = durationMs, loop = true)
    }

    fun playCardboardBoxTrain() {
        playRawResource(R.raw.real_cardboard_box, maxDurationMs = 3600L, loop = true)
        playRawResource(R.raw.real_cat_chirp, maxDurationMs = 1400L)
    }

    fun playSwitchClick() {
        playRawResource(R.raw.real_switch_click, maxDurationMs = 350L)
    }

    fun playDrinkMilk() {
        playRawResource(R.raw.real_milk_drink, maxDurationMs = 3400L, loop = true)
    }

    fun playEatFish() {
        playRawResource(R.raw.real_fish_eat, maxDurationMs = 3400L, loop = true)
    }

    fun playShowerBubbles() {
        playRawResource(R.raw.real_shower_water, maxDurationMs = 5200L, loop = true)
    }

    fun playScratch() {
        playRawResource(R.raw.real_scratch, maxDurationMs = 3400L, loop = true)
        playRawResource(R.raw.real_cat_chirp, maxDurationMs = 1400L)
    }

    fun playToiletBreak() {
        playRawResource(R.raw.real_toilet, maxDurationMs = 3200L, loop = true)
        mainHandler.postDelayed({
            if (isSoundEnabled) playMeow()
        }, 2200L)
    }

    fun playWoolBallBiteAndRoll() {
        playRawResource(R.raw.real_ball_play, maxDurationMs = 3400L, loop = true)
        mainHandler.postDelayed({
            if (isSoundEnabled) {
                playPurr(durationMs = 2200L)
            }
        }, 400L)
    }

    fun playChirpAndPlay() {
        playRawResource(R.raw.real_cat_chirp, maxDurationMs = 1500L)
        playRawResource(R.raw.real_ball_play, maxDurationMs = 3200L, loop = true)
    }

    fun playUltraZoomies() {
        if (!isSoundEnabled) return
        playRawResource(R.raw.real_cat_chirp, maxDurationMs = 1400L)
        playRawResource(R.raw.real_cardboard_box, maxDurationMs = 4600L, loop = true)
        playRawResource(R.raw.real_ball_play, maxDurationMs = 4600L, loop = true)
        mainHandler.postDelayed({ if (isSoundEnabled) playMeow() }, 1200L)
        mainHandler.postDelayed({ if (isSoundEnabled) playChirp() }, 2500L)
        mainHandler.postDelayed({ if (isSoundEnabled) playMeow() }, 3700L)
    }

    fun playTvCrash() {
        if (!isSoundEnabled) return
        playRawResource(R.raw.real_scratch, maxDurationMs = 1500L)
        mainHandler.postDelayed({
            if (isSoundEnabled) {
                playLoudScaryBang()
            }
        }, 1750L) // Timing precisely matches TV crashing onto the media stand!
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

    private fun playRawResource(resId: Int, maxDurationMs: Long, loop: Boolean = false) {
        if (!isSoundEnabled) return
        val ctx = appContext ?: return
        mainHandler.post {
            if (!isSoundEnabled) return@post
            runCatching {
                val player = MediaPlayer.create(ctx, resId) ?: return@runCatching
                player.isLooping = loop
                activePlayers.add(player)
                player.setOnCompletionListener { mp ->
                    activePlayers.remove(mp)
                    runCatching { mp.release() }
                }
                player.start()
                mainHandler.postDelayed({
                    if (activePlayers.remove(player)) {
                        runCatching {
                            if (player.isPlaying) player.stop()
                            player.release()
                        }
                    }
                }, maxDurationMs)
            }
        }
    }
}

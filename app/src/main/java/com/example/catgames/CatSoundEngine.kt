package com.example.catgames

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicInteger
import kotlin.random.Random

/**
 * Cosy, non-fatiguing hybrid audio engine combining:
 * - Warm acoustic-modeled PCM UI, notebook, chime, sleep & nature sounds via AudioTrack
 * - Gentle, envelope-shaped real cat vocalisations & foley via MediaPlayer with organic pitch/volume variety
 * - Continuous generative non-looping room/weather ambience via [CozyAmbienceEngine]
 */
object CatSoundEngine {
    @Volatile
    var isSoundEnabled: Boolean = true
        private set

    private var appContext: Context? = null
    private val mainHandler = Handler(Looper.getMainLooper())
    private val synthExecutor = Executors.newSingleThreadExecutor { r ->
        Thread(r, "CozyAudioSynthThread").apply { isDaemon = true }
    }

    private val activePlayers = mutableSetOf<MediaPlayer>()
    private val actionPlayers = mutableSetOf<MediaPlayer>()
    private val activeStaticTracks = mutableSetOf<AudioTrack>()
    private val ACTION_TOKEN = Any()

    private val presetCache = ConcurrentHashMap<CozySoundPreset, ShortArray>()
    private val vocalScheduler = VocalVarietyScheduler(minCooldownMs = 650L)
    private val rewardChimeIndex = AtomicInteger(0)

    @Volatile
    private var actionGeneration: Long = 0L

    private const val MAX_CONCURRENT_STATIC_TRACKS = 6

    fun init(context: Context) {
        appContext = context.applicationContext
        // Warm cache common UI presets asynchronously so first tap has zero latency
        synthExecutor.execute {
            listOf(
                CozySoundPreset.BUTTON_TAP,
                CozySoundPreset.SOFT_POP,
                CozySoundPreset.SWITCH_TOGGLE,
                CozySoundPreset.MENU_WHOOSH,
                CozySoundPreset.PAGE_TURN,
                CozySoundPreset.REWARD_CHIME_A
            ).forEach { preset ->
                presetCache.getOrPut(preset) { CozyAudioSynthesizer.synthesize(preset) }
            }
        }
    }

    fun setSoundEnabled(enabled: Boolean) {
        isSoundEnabled = enabled
        CozyAmbienceEngine.setEnabled(enabled)
        CozyPurrEngine.setEnabled(enabled)
        if (!enabled) {
            stopAll()
        }
    }

    fun updateAmbience(
        room: HouseRoom?,
        weather: WorldWeather,
        isNight: Boolean,
        isSleeping: Boolean,
        season: SeasonalTheme = SeasonalTheme.SPRING
    ) {
        if (!isSoundEnabled) return
        CozyAmbienceEngine.updateScene(
            AmbienceScene(
                room = room,
                weather = weather,
                isNight = isNight,
                isSleeping = isSleeping,
                season = season
            )
        )
    }

    fun playSeasonTransitionChime(season: SeasonalTheme) {
        if (!isSoundEnabled) return
        val preset = when (season) {
            SeasonalTheme.CHRISTMAS, SeasonalTheme.SAKURA_FLOWER -> CozySoundPreset.SECRET_RARE
            SeasonalTheme.SNOWY_WINTER, SeasonalTheme.SPRING -> CozySoundPreset.CATIO_BREEZE_CHIME
            SeasonalTheme.SPOOKY_HALLOWEEN -> CozySoundPreset.SOFT_POP
            SeasonalTheme.ROMANTIC_AUTUMN, SeasonalTheme.HOT_SUMMER -> CozySoundPreset.REWARD_CHIME_A
        }
        playSynthesizedPreset(preset, gain = 0.42f, pitchJitter = 0.015f)
    }

    fun pauseAmbience() {
        CozyAmbienceEngine.pause()
        CozyPurrEngine.stopSmoothly()
    }

    fun resumeAmbience() {
        if (isSoundEnabled) {
            CozyAmbienceEngine.resume()
        }
    }

    fun stopAll() {
        actionGeneration++
        CozyAmbienceEngine.pause()
        CozyPurrEngine.stopSmoothly()
        mainHandler.post {
            mainHandler.removeCallbacksAndMessages(null)
            releasePlayerSet(actionPlayers)
            releasePlayerSet(activePlayers)
            releaseStaticTracks()
        }
    }

    private fun beginActionSoundGeneration(): Long {
        val gen = ++actionGeneration
        CozyPurrEngine.stopActionPurr()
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

    private fun releaseStaticTracks() {
        synchronized(activeStaticTracks) {
            val snapshot = activeStaticTracks.toList()
            activeStaticTracks.clear()
            snapshot.forEach { track ->
                runCatching { track.stop() }
                runCatching { track.release() }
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
            SystemClock.uptimeMillis() + delayMs
        )
    }

    // =========================================================================
    // Cosy UI, Menu, Journal, Reward & Nature Audio API
    // =========================================================================

    fun playButtonTap() {
        playSynthesizedPreset(CozySoundPreset.BUTTON_TAP, gain = 0.42f, pitchJitter = 0.04f)
    }

    fun playSoftPop() {
        playSynthesizedPreset(CozySoundPreset.SOFT_POP, gain = 0.40f, pitchJitter = 0.045f)
    }

    fun playSwitchClick() {
        playSynthesizedPreset(CozySoundPreset.SWITCH_TOGGLE, gain = 0.42f, pitchJitter = 0.035f)
    }

    fun playMenuNavigate() {
        playSynthesizedPreset(CozySoundPreset.MENU_WHOOSH, gain = 0.38f, pitchJitter = 0.04f)
    }

    fun playJournalOpen() {
        playSynthesizedPreset(CozySoundPreset.JOURNAL_OPEN, gain = 0.40f, pitchJitter = 0.03f)
    }

    fun playJournalClose() {
        playSynthesizedPreset(CozySoundPreset.JOURNAL_CLOSE, gain = 0.40f, pitchJitter = 0.03f)
    }

    fun playPageTurn() {
        playSynthesizedPreset(CozySoundPreset.PAGE_TURN, gain = 0.40f, pitchJitter = 0.04f)
    }

    fun playRewardCollect() {
        if (!isSoundEnabled) return
        val presets = arrayOf(
            CozySoundPreset.REWARD_CHIME_A,
            CozySoundPreset.REWARD_CHIME_B,
            CozySoundPreset.REWARD_CHIME_C
        )
        val preset = presets[rewardChimeIndex.getAndIncrement().mod(presets.size)]
        CozyAmbienceEngine.duckTemporarily(950L)
        playSynthesizedPreset(preset, gain = 0.48f, pitchJitter = 0.025f)
    }

    fun playCollectableUnlockChime() {
        if (!isSoundEnabled) return
        CozyAmbienceEngine.duckTemporarily(1400L)
        playSynthesizedPreset(CozySoundPreset.COLLECTABLE_UNLOCK, gain = 0.68f, pitchJitter = 0.018f)
    }

    fun playMilestoneChime() {
        if (!isSoundEnabled) return
        CozyAmbienceEngine.duckTemporarily(1800L)
        playSynthesizedPreset(CozySoundPreset.MILESTONE_BLOOM, gain = 0.72f, pitchJitter = 0.015f)
    }

    fun playUnlockChime() {
        playCollectableUnlockChime()
    }

    fun playSleepAmbienceCue() {
        if (!isSoundEnabled) return
        CozyAmbienceEngine.duckTemporarily(1400L)
        playSynthesizedPreset(CozySoundPreset.BLANKET_RUSTLE, gain = 0.38f, pitchJitter = 0.03f)
        mainHandler.postDelayed({
            if (isSoundEnabled) {
                playSynthesizedPreset(CozySoundPreset.SLEEP_BREATH_SIGH, gain = 0.38f, pitchJitter = 0.02f)
                playPurr(durationMs = 2400L, targetVolume = 0.10f)
            }
        }, 180L)
    }

    fun playCatioBreezeCue() {
        if (!isSoundEnabled) return
        playSynthesizedPreset(CozySoundPreset.CATIO_BREEZE_CHIME, gain = 0.42f, pitchJitter = 0.03f)
    }

    fun playPettingFeedback(isSleeping: Boolean = false, petStreak: Int = 1) {
        if (!isSoundEnabled) return
        playSynthesizedPreset(CozySoundPreset.PET_BRUSH, gain = 0.36f, pitchJitter = 0.04f)
        playPurr(
            durationMs = if (isSleeping) 1600L else 1900L,
            targetVolume = if (isSleeping) 0.09f else 0.11f
        )
        if (isSleeping) {
            playNaturalCatVocal(CatVocalMood.SLEEPY, force = false)
        } else if (petStreak % 3 == 1) {
            playNaturalCatVocal(CatVocalMood.AFFECTIONATE, force = false)
        }
    }

    fun playNaturalCatVocal(mood: CatVocalMood = CatVocalMood.CONTENT, force: Boolean = false) {
        if (!isSoundEnabled) return
        val selection = vocalScheduler.selectNext(
            mood = mood,
            nowMs = SystemClock.uptimeMillis(),
            force = force
        ) ?: return
        playVocalSelection(selection, isActionSound = false, expectedGen = null)
    }

    /**
     * Plays a magical, layered, non-startling chime scaled to secret rarity,
     * paired with a warm quiet cat purr/trill accent.
     */
    fun playSecretDiscoveryFanfare(rarity: SecretRarity) {
        if (!isSoundEnabled) return
        CozyAmbienceEngine.duckTemporarily(2200L)
        when (rarity) {
            SecretRarity.COMMON, SecretRarity.UNCOMMON -> {
                playSynthesizedPreset(CozySoundPreset.SECRET_COMMON, gain = 0.68f, pitchJitter = 0.02f)
                mainHandler.postDelayed({
                    if (isSoundEnabled) playNaturalCatVocal(CatVocalMood.HAPPY, force = true)
                }, 420L)
            }
            SecretRarity.RARE, SecretRarity.EPIC -> {
                playSynthesizedPreset(CozySoundPreset.SECRET_RARE, gain = 0.72f, pitchJitter = 0.018f)
                mainHandler.postDelayed({
                    if (isSoundEnabled) playNaturalCatVocal(CatVocalMood.AFFECTIONATE, force = true)
                }, 520L)
            }
            SecretRarity.LEGENDARY -> {
                playSynthesizedPreset(CozySoundPreset.SECRET_LEGENDARY, gain = 0.76f, pitchJitter = 0.012f)
                playPurr(durationMs = 2200L, targetVolume = 0.11f)
                mainHandler.postDelayed({
                    if (isSoundEnabled) playNaturalCatVocal(CatVocalMood.AFFECTIONATE, force = true)
                }, 760L)
            }
            SecretRarity.MYTHICAL -> {
                playSynthesizedPreset(CozySoundPreset.SECRET_MYTHICAL, gain = 0.80f, pitchJitter = 0.01f)
                playPurr(durationMs = 2600L, targetVolume = 0.12f)
                mainHandler.postDelayed({
                    if (isSoundEnabled) playNaturalCatVocal(CatVocalMood.HAPPY, force = true)
                }, 880L)
            }
        }
    }

    // =========================================================================
    // Pet Action Sound Choreography
    // =========================================================================

    fun playForAction(action: PetAction) {
        if (!isSoundEnabled) return
        val gen = beginActionSoundGeneration()
        when (action) {
            PetAction.MEOW -> {
                playActionVocal(CatVocalMood.GREETING, expectedGen = gen)
            }
            PetAction.PURR,
            PetAction.BELLY_RUB,
            PetAction.KNEADING,
            PetAction.RUB_WHISKERS -> {
                playSynthesizedPreset(CozySoundPreset.PET_BRUSH, gain = 0.36f, pitchJitter = 0.04f)
                playPurr(durationMs = 3000L, isActionSound = true, expectedGen = gen, targetVolume = 0.11f)
            }
            PetAction.SLEEP_NAP,
            PetAction.LAP_NAP,
            PetAction.FUNNY_SLEEP_POSE -> {
                playSynthesizedPreset(CozySoundPreset.BLANKET_RUSTLE, gain = 0.38f, pitchJitter = 0.03f)
                postActionDelayed(240L, gen) {
                    playSynthesizedPreset(CozySoundPreset.SLEEP_BREATH_SIGH, gain = 0.38f, pitchJitter = 0.02f)
                    playPurr(durationMs = 3200L, isActionSound = true, expectedGen = gen, targetVolume = 0.09f)
                }
            }
            PetAction.CAT_LOAF -> {
                playSynthesizedPreset(CozySoundPreset.BLANKET_RUSTLE, gain = 0.30f, pitchJitter = 0.03f)
                playPurr(durationMs = 3600L, isActionSound = true, expectedGen = gen, targetVolume = 0.09f)
            }
            PetAction.ROLL,
            PetAction.SIDE_FLOP,
            PetAction.SUDDEN_STRETCH,
            PetAction.ROYAL_STRETCH -> {
                playSynthesizedPreset(CozySoundPreset.BLANKET_RUSTLE, gain = 0.34f, pitchJitter = 0.04f)
                playPurr(durationMs = 2400L, isActionSound = true, expectedGen = gen, targetVolume = 0.10f)
                postActionDelayed(420L, gen) {
                    playActionVocal(CatVocalMood.CONTENT, expectedGen = gen)
                }
            }
            PetAction.BIG_YAWN -> {
                playSynthesizedPreset(CozySoundPreset.SLEEP_BREATH_SIGH, gain = 0.36f, pitchJitter = 0.03f)
                postActionDelayed(300L, gen) {
                    playActionVocal(CatVocalMood.SLEEPY, expectedGen = gen)
                }
            }
            PetAction.JUMPING_AROUND,
            PetAction.PLAY_BOW,
            PetAction.TAIL_CHASE,
            PetAction.EXCITED_HOP,
            PetAction.CIRCLE_SPIN -> playChirpAndPlay(expectedGen = gen)
            PetAction.FEATHER_WAND,
            PetAction.CHASE_LASER,
            PetAction.CHASE_SHADOW,
            PetAction.CHASE_BUTTERFLY -> {
                playSynthesizedPreset(CozySoundPreset.MENU_WHOOSH, gain = 0.34f, pitchJitter = 0.05f)
                playActionVocal(CatVocalMood.PLAYFUL, expectedGen = gen)
            }
            PetAction.CATIO_TUBE -> {
                playSynthesizedPreset(CozySoundPreset.CATIO_BREEZE_CHIME, gain = 0.42f, pitchJitter = 0.03f)
                postActionDelayed(320L, gen) {
                    playActionVocal(CatVocalMood.HAPPY, expectedGen = gen)
                }
            }
            PetAction.ULTRA_ZOOMIES,
            PetAction.RAINBOW_ZOOMIES -> playUltraZoomies(expectedGen = gen)
            PetAction.CATCH_BALL -> playWoolBallBiteAndRoll(expectedGen = gen)
            PetAction.CARDBOARD_BOX -> playCardboardBoxTrain(expectedGen = gen)
            PetAction.SCRATCH_WALL,
            PetAction.CLIMB_WALL -> playScratch(expectedGen = gen)
            PetAction.FEED_MILK -> playDrinkMilk(expectedGen = gen)
            PetAction.FEED_FISH -> playEatFish(expectedGen = gen)
            PetAction.TOILET_BREAK -> playToiletBreak(expectedGen = gen)
            PetAction.SHOWER_BREAK -> playShowerBubbles(expectedGen = gen)
            PetAction.KNOCK_WATER_CUP -> {
                playActionVocal(CatVocalMood.CURIOUS, expectedGen = gen)
                postActionDelayed(1450L, gen) {
                    playSynthesizedPreset(CozySoundPreset.WATER_DROPLET, gain = 0.38f, pitchJitter = 0.04f)
                    playRawResource(
                        R.raw.real_water_splash,
                        maxDurationMs = 1500L,
                        isActionSound = true,
                        expectedGen = gen,
                        targetVolume = 0.11f,
                        pitch = 1.0f
                    )
                }
            }
            PetAction.WAIT_AND_POUNCE -> {
                playPurr(durationMs = 1800L, isActionSound = true, expectedGen = gen, targetVolume = 0.09f)
                postActionDelayed(2280L, gen) {
                    playActionVocal(CatVocalMood.PLAYFUL, expectedGen = gen)
                }
            }
            PetAction.GO_HIDE_BURST -> {
                playActionVocal(CatVocalMood.CURIOUS, expectedGen = gen)
                postActionDelayed(2100L, gen) {
                    playRawResource(
                        R.raw.real_cardboard_box,
                        maxDurationMs = 1100L,
                        isActionSound = true,
                        expectedGen = gen,
                        targetVolume = 0.10f
                    )
                }
                postActionDelayed(4550L, gen) {
                    playActionVocal(CatVocalMood.HAPPY, expectedGen = gen)
                }
            }
            PetAction.MOONWALK -> {
                playActionVocal(CatVocalMood.HAPPY, expectedGen = gen)
                postActionDelayed(1500L, gen) {
                    playSynthesizedPreset(CozySoundPreset.REWARD_CHIME_B, gain = 0.42f, pitchJitter = 0.03f)
                }
            }
            PetAction.GALAXY_PURR,
            PetAction.LEGENDARY_FLOAT_PURR -> {
                playSynthesizedPreset(CozySoundPreset.REWARD_CHIME_A, gain = 0.44f, pitchJitter = 0.02f)
                playPurr(durationMs = 3400L, isActionSound = true, expectedGen = gen, targetVolume = 0.11f)
            }
            PetAction.WATCH_RAIN -> {
                playSynthesizedPreset(CozySoundPreset.WATER_DROPLET, gain = 0.38f, pitchJitter = 0.05f)
                postActionDelayed(650L, gen) {
                    playActionVocal(CatVocalMood.CURIOUS, expectedGen = gen)
                }
                postActionDelayed(1500L, gen) {
                    playSynthesizedPreset(CozySoundPreset.WATER_DROPLET, gain = 0.36f, pitchJitter = 0.06f)
                }
            }
            PetAction.BRING_GIFT -> {
                playActionVocal(CatVocalMood.AFFECTIONATE, expectedGen = gen)
                postActionDelayed(1800L, gen) {
                    playRewardCollect()
                }
            }
            PetAction.GROOM_PAW -> {
                playSynthesizedPreset(CozySoundPreset.PET_BRUSH, gain = 0.34f, pitchJitter = 0.04f)
                playPurr(durationMs = 2600L, isActionSound = true, expectedGen = gen, targetVolume = 0.10f)
            }
            PetAction.CURIOUS_LOOK,
            PetAction.INVESTIGATE_FURNITURE,
            PetAction.WANDER_EXPLORE,
            PetAction.LOOK_BEHIND,
            PetAction.PAW_AIR,
            PetAction.STARE_AT_NOTHING,
            PetAction.SIT_AND_WATCH -> {
                playActionVocal(CatVocalMood.CURIOUS, expectedGen = gen)
            }
            PetAction.WINDOW_GAZE -> {
                playPurr(durationMs = 2200L, isActionSound = true, expectedGen = gen, targetVolume = 0.10f)
                postActionDelayed(1900L, gen) {
                    playActionVocal(CatVocalMood.CONTENT, expectedGen = gen)
                }
            }
            PetAction.LEAD_PLAYER -> {
                playActionVocal(CatVocalMood.GREETING, expectedGen = gen)
                postActionDelayed(1350L, gen) {
                    playActionVocal(CatVocalMood.HAPPY, expectedGen = gen)
                }
            }
            PetAction.LEGENDARY_ZEN_BLOSSOM -> {
                playSynthesizedPreset(CozySoundPreset.CATIO_BREEZE_CHIME, gain = 0.42f, pitchJitter = 0.02f)
                playPurr(durationMs = 2800L, isActionSound = true, expectedGen = gen, targetVolume = 0.10f)
            }
            PetAction.LEGENDARY_VICTORY_DANCE -> {
                playRewardCollect()
                postActionDelayed(900L, gen) {
                    playActionVocal(CatVocalMood.HAPPY, expectedGen = gen)
                }
            }
        }
    }

    fun playMeow() {
        playNaturalCatVocal(CatVocalMood.GREETING, force = true)
    }

    fun playChirp() {
        playNaturalCatVocal(CatVocalMood.CURIOUS, force = true)
    }

    fun playPurr(
        durationMs: Long = 2800L,
        isActionSound: Boolean = false,
        expectedGen: Long? = null,
        targetVolume: Float = 0.12f
    ) {
        if (!isSoundEnabled) return
        if (expectedGen != null && actionGeneration != expectedGen) return
        val warmthBias = Random.nextFloat() * 0.24f - 0.12f
        CozyPurrEngine.startPurr(
            durationMs = durationMs,
            targetVolume = targetVolume,
            isActionSound = isActionSound,
            warmthBias = warmthBias
        )
    }

    fun playCardboardBoxTrain(expectedGen: Long? = null) {
        playRawResource(
            R.raw.real_cardboard_box,
            maxDurationMs = 3400L,
            loop = true,
            isActionSound = true,
            expectedGen = expectedGen,
            targetVolume = 0.10f,
            fadeInMs = 100L,
            fadeOutMs = 240L
        )
        playActionVocal(CatVocalMood.PLAYFUL, expectedGen = expectedGen)
    }

    fun playDrinkMilk(expectedGen: Long? = null) {
        val gen = expectedGen ?: actionGeneration
        CozyAmbienceEngine.duckTemporarily(3200L)
        playSynthesizedPreset(CozySoundPreset.DISH_CLINK, gain = 0.38f, pitchJitter = 0.04f)
        postActionDelayed(140L, gen) {
            playRawResource(
                R.raw.real_milk_drink,
                maxDurationMs = 3100L,
                loop = true,
                isActionSound = true,
                expectedGen = gen,
                targetVolume = 0.13f,
                fadeInMs = 120L,
                fadeOutMs = 260L
            )
        }
        postActionDelayed(2300L, gen) {
            playPurr(durationMs = 1300L, isActionSound = true, expectedGen = gen, targetVolume = 0.10f)
        }
    }

    fun playEatFish(expectedGen: Long? = null) {
        val gen = expectedGen ?: actionGeneration
        CozyAmbienceEngine.duckTemporarily(3200L)
        playSynthesizedPreset(CozySoundPreset.DISH_CLINK, gain = 0.38f, pitchJitter = 0.04f)
        postActionDelayed(140L, gen) {
            playRawResource(
                R.raw.real_fish_eat,
                maxDurationMs = 3100L,
                loop = true,
                isActionSound = true,
                expectedGen = gen,
                targetVolume = 0.13f,
                fadeInMs = 120L,
                fadeOutMs = 260L
            )
        }
        postActionDelayed(2300L, gen) {
            playActionVocal(CatVocalMood.CONTENT, expectedGen = gen)
        }
    }

    fun playShowerBubbles(expectedGen: Long? = null) {
        val gen = expectedGen ?: actionGeneration
        playRawResource(
            R.raw.real_shower_water,
            maxDurationMs = 4900L,
            loop = true,
            isActionSound = true,
            expectedGen = gen,
            targetVolume = 0.10f,
            fadeInMs = 220L,
            fadeOutMs = 350L
        )
        postActionDelayed(850L, gen) {
            playSynthesizedPreset(CozySoundPreset.SOFT_BUBBLE_POP, gain = 0.38f, pitchJitter = 0.08f)
        }
        postActionDelayed(2100L, gen) {
            playSynthesizedPreset(CozySoundPreset.SOFT_BUBBLE_POP, gain = 0.36f, pitchJitter = 0.08f)
        }
        postActionDelayed(3450L, gen) {
            playSynthesizedPreset(CozySoundPreset.SOFT_BUBBLE_POP, gain = 0.38f, pitchJitter = 0.08f)
        }
    }

    fun playScratch(expectedGen: Long? = null) {
        playRawResource(
            R.raw.real_scratch,
            maxDurationMs = 2900L,
            loop = true,
            isActionSound = true,
            expectedGen = expectedGen,
            targetVolume = 0.10f,
            fadeInMs = 100L,
            fadeOutMs = 240L
        )
        playActionVocal(CatVocalMood.PLAYFUL, expectedGen = expectedGen)
    }

    fun playToiletBreak(expectedGen: Long? = null) {
        val gen = expectedGen ?: ++actionGeneration
        playRawResource(
            R.raw.real_toilet,
            maxDurationMs = 3000L,
            loop = true,
            isActionSound = true,
            expectedGen = gen,
            targetVolume = 0.09f,
            fadeInMs = 160L,
            fadeOutMs = 280L
        )
        postActionDelayed(2200L, gen) {
            playActionVocal(CatVocalMood.CONTENT, expectedGen = gen)
        }
    }

    fun playWoolBallBiteAndRoll(expectedGen: Long? = null) {
        val gen = expectedGen ?: ++actionGeneration
        playRawResource(
            R.raw.real_ball_play,
            maxDurationMs = 3100L,
            loop = true,
            isActionSound = true,
            expectedGen = gen,
            targetVolume = 0.11f,
            fadeInMs = 90L,
            fadeOutMs = 240L
        )
        postActionDelayed(500L, gen) {
            playPurr(durationMs = 2000L, isActionSound = true, expectedGen = gen, targetVolume = 0.10f)
        }
    }

    fun playChirpAndPlay(expectedGen: Long? = null) {
        playActionVocal(CatVocalMood.PLAYFUL, expectedGen = expectedGen)
        playRawResource(
            R.raw.real_ball_play,
            maxDurationMs = 2800L,
            loop = true,
            isActionSound = true,
            expectedGen = expectedGen,
            targetVolume = 0.10f,
            fadeInMs = 90L,
            fadeOutMs = 220L
        )
    }

    fun playUltraZoomies(expectedGen: Long? = null) {
        if (!isSoundEnabled) return
        val gen = expectedGen ?: ++actionGeneration
        playSynthesizedPreset(CozySoundPreset.MENU_WHOOSH, gain = 0.36f, pitchJitter = 0.05f)
        playRawResource(
            R.raw.real_ball_play,
            maxDurationMs = 3900L,
            loop = true,
            isActionSound = true,
            expectedGen = gen,
            targetVolume = 0.11f,
            fadeInMs = 120L,
            fadeOutMs = 280L
        )
        postActionDelayed(1100L, gen) {
            playActionVocal(CatVocalMood.PLAYFUL, expectedGen = gen)
        }
        postActionDelayed(2700L, gen) {
            playActionVocal(CatVocalMood.HAPPY, expectedGen = gen)
        }
    }

    fun playTvCrash() {
        if (!isSoundEnabled) return
        val gen = beginActionSoundGeneration()
        playRawResource(
            R.raw.real_scratch,
            maxDurationMs = 1300L,
            isActionSound = true,
            expectedGen = gen,
            targetVolume = 0.09f
        )
        postActionDelayed(1750L, gen) {
            playSoftTumble(expectedGen = gen)
        }
    }

    fun playLoudScaryBang() {
        if (!isSoundEnabled) return
        playSoftTumble(expectedGen = null)
    }

    private fun playSoftTumble(expectedGen: Long?) {
        playSynthesizedPreset(CozySoundPreset.SOFT_THUMP, gain = 0.46f, pitchJitter = 0.04f)
        playRawResource(
            R.raw.real_cardboard_box,
            maxDurationMs = 650L,
            isActionSound = expectedGen != null,
            expectedGen = expectedGen,
            targetVolume = 0.09f,
            fadeInMs = 30L,
            fadeOutMs = 180L
        )
        mainHandler.postDelayed({
            if (isSoundEnabled && (expectedGen == null || actionGeneration == expectedGen)) {
                playNaturalCatVocal(CatVocalMood.CURIOUS, force = true)
            }
        }, 280L)
    }

    fun playPop(tapCount: Int) {
        playSoftPop()
        if (tapCount % 4 == 0) {
            playNaturalCatVocal(CatVocalMood.HAPPY, force = false)
        }
    }

    fun playHalfPop() {
        playPettingFeedback(isSleeping = false)
    }

    // =========================================================================
    // Internal Playback Helpers (AudioTrack Static + Enveloped MediaPlayer)
    // =========================================================================

    private fun playActionVocal(mood: CatVocalMood, expectedGen: Long?) {
        val selection = vocalScheduler.selectNext(
            mood = mood,
            nowMs = SystemClock.uptimeMillis(),
            force = true
        ) ?: return
        playVocalSelection(selection, isActionSound = true, expectedGen = expectedGen)
    }

    private fun playVocalSelection(
        selection: CatVocalSelection,
        isActionSound: Boolean,
        expectedGen: Long?
    ) {
        when (selection.variant) {
            CatVocalVariant.SOFT_MEOW -> playRawResource(
                resId = R.raw.real_cat_meow,
                maxDurationMs = selection.maxDurationMs,
                isActionSound = isActionSound,
                expectedGen = expectedGen,
                targetVolume = selection.volume,
                pitch = selection.pitch,
                speed = selection.speed,
                fadeInMs = 55L,
                fadeOutMs = 190L
            )
            CatVocalVariant.GENTLE_CHIRP,
            CatVocalVariant.HAPPY_TRILL,
            CatVocalVariant.PLAYFUL_CHATTER -> playRawResource(
                resId = R.raw.real_cat_chirp,
                maxDurationMs = selection.maxDurationMs,
                isActionSound = isActionSound,
                expectedGen = expectedGen,
                targetVolume = selection.volume,
                pitch = selection.pitch,
                speed = selection.speed,
                fadeInMs = 45L,
                fadeOutMs = 160L
            )
            CatVocalVariant.CONTENT_PURR_SIGH,
            CatVocalVariant.SLEEPY_MURMUR -> {
                if (expectedGen != null && actionGeneration != expectedGen) return
                CozyPurrEngine.startPurr(
                    durationMs = selection.maxDurationMs,
                    targetVolume = selection.volume,
                    isActionSound = isActionSound,
                    warmthBias = if (selection.variant == CatVocalVariant.SLEEPY_MURMUR) -0.22f else 0.08f
                )
            }
        }
    }

    private fun playSynthesizedPreset(
        preset: CozySoundPreset,
        gain: Float = 0.75f,
        pitchJitter: Float = 0.03f
    ) {
        if (!isSoundEnabled) return
        synthExecutor.execute {
            if (!isSoundEnabled) return@execute
            runCatching {
                val samples = presetCache.getOrPut(preset) {
                    CozyAudioSynthesizer.synthesize(preset)
                }
                if (samples.isEmpty()) return@execute
                val pitchRatio = 1f + (Random.nextFloat() * 2f - 1f) * pitchJitter
                val volumeJitter = 0.92f + Random.nextFloat() * 0.12f
                val finalVol = (gain * volumeJitter).coerceIn(0.05f, 0.90f)

                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(COZY_SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .setBufferSizeInBytes(samples.size * 2)
                    .build()

                if (track.state != AudioTrack.STATE_INITIALIZED) {
                    runCatching { track.release() }
                    return@execute
                }

                track.write(samples, 0, samples.size)
                runCatching {
                    track.playbackRate = (COZY_SAMPLE_RATE * pitchRatio).toInt()
                }
                track.setVolume(finalVol)

                synchronized(activeStaticTracks) {
                    while (activeStaticTracks.size >= MAX_CONCURRENT_STATIC_TRACKS) {
                        val oldest = activeStaticTracks.firstOrNull() ?: break
                        activeStaticTracks.remove(oldest)
                        runCatching { oldest.stop() }
                        runCatching { oldest.release() }
                    }
                    activeStaticTracks.add(track)
                }

                val releaseTrack: () -> Unit = {
                    val removed = synchronized(activeStaticTracks) { activeStaticTracks.remove(track) }
                    if (removed) {
                        runCatching { track.stop() }
                        runCatching { track.release() }
                    }
                }

                track.setNotificationMarkerPosition(samples.size)
                track.setPlaybackPositionUpdateListener(
                    object : AudioTrack.OnPlaybackPositionUpdateListener {
                        override fun onMarkerReached(t: AudioTrack?) {
                            releaseTrack()
                        }

                        override fun onPeriodicNotification(t: AudioTrack?) = Unit
                    },
                    mainHandler
                )
                track.play()

                val durationMs = ((samples.size.toDouble() / (COZY_SAMPLE_RATE * pitchRatio)) * 1000.0).toLong() + 180L
                mainHandler.postDelayed({ releaseTrack() }, durationMs)
            }
        }
    }

    private fun playRawResource(
        resId: Int,
        maxDurationMs: Long,
        loop: Boolean = false,
        isActionSound: Boolean = false,
        expectedGen: Long? = null,
        targetVolume: Float = 0.28f,
        pitch: Float = 1.0f,
        speed: Float = 1.0f,
        fadeInMs: Long = 60L,
        fadeOutMs: Long = 200L
    ) {
        if (!isSoundEnabled) return
        val ctx = appContext ?: return
        mainHandler.post {
            if (!isSoundEnabled) return@post
            if (expectedGen != null && actionGeneration != expectedGen) return@post
            runCatching {
                val player = MediaPlayer.create(ctx, resId) ?: return@runCatching
                player.isLooping = loop
                val safeVol = targetVolume.coerceIn(0.04f, 0.24f)
                player.setVolume(0.01f, 0.01f)
                runCatching {
                    player.playbackParams = PlaybackParams()
                        .setPitch(pitch.coerceIn(0.80f, 1.25f))
                        .setSpeed(speed.coerceIn(0.80f, 1.25f))
                }

                activePlayers.add(player)
                if (isActionSound) {
                    actionPlayers.add(player)
                }

                val cleanup: (MediaPlayer) -> Unit = { mp ->
                    activePlayers.remove(mp)
                    actionPlayers.remove(mp)
                    runCatching { mp.release() }
                }
                player.setOnCompletionListener { mp -> cleanup(mp) }
                player.setOnErrorListener { mp, _, _ ->
                    cleanup(mp)
                    true
                }

                player.start()

                fun schedule(delay: Long, task: Runnable) {
                    if (isActionSound) {
                        mainHandler.postAtTime(task, ACTION_TOKEN, SystemClock.uptimeMillis() + delay)
                    } else {
                        mainHandler.postDelayed(task, delay)
                    }
                }

                // Smooth attack fade-in
                val inSteps = 4
                val inStepDelay = (fadeInMs / inSteps).coerceAtLeast(10L)
                for (step in 1..inSteps) {
                    schedule(step * inStepDelay, Runnable {
                        if (player in activePlayers) {
                            val v = safeVol * (step.toFloat() / inSteps)
                            runCatching { player.setVolume(v, v) }
                        }
                    })
                }

                // Smooth release fade-out before stopping
                val actualFadeOut = fadeOutMs.coerceAtMost((maxDurationMs / 2).coerceAtLeast(40L))
                val fadeOutStart = (maxDurationMs - actualFadeOut).coerceAtLeast(inSteps * inStepDelay + 20L)
                val outSteps = 5
                val outStepDelay = (actualFadeOut / outSteps).coerceAtLeast(15L)
                for (step in 1..outSteps) {
                    schedule(fadeOutStart + step * outStepDelay, Runnable {
                        if (player in activePlayers) {
                            val remain = 1f - (step.toFloat() / outSteps)
                            val v = (safeVol * remain).coerceAtLeast(0f)
                            runCatching { player.setVolume(v, v) }
                        }
                    })
                }

                schedule(maxDurationMs, Runnable {
                    if (activePlayers.remove(player)) {
                        actionPlayers.remove(player)
                        runCatching {
                            if (player.isPlaying) player.stop()
                        }
                        runCatching { player.release() }
                    }
                })
            }
        }
    }
}

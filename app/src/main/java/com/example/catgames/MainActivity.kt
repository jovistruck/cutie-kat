package com.example.catgames

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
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

private const val PREFS_NAME = "cutie_kat_prefs"
private const val KEY_CAT_NAME = "cat_name"
private const val KEY_PRIMARY_COLOR = "primary_color_argb"
private const val KEY_SECONDARY_COLOR = "secondary_color_argb"
private const val KEY_EYE_COLOR = "eye_color_argb"
private const val KEY_PROP_COLOR = "prop_color_argb"
private const val KEY_SELECTED_ROOM = "selected_room"
private const val KEY_PAW_COINS = "paw_coins"
private const val KEY_UNLOCKED_IDS = "unlocked_ids"
private const val KEY_SOUND_ENABLED = "sound_enabled"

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
    var propColor by remember {
        mutableStateOf(
            Color(prefs.getInt(KEY_PROP_COLOR, Color(0xFFE91E63).toArgb()))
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

    LaunchedEffect(isSoundEnabled) {
        CatSoundEngine.setSoundEnabled(isSoundEnabled)
    }

    val updatePawCoins: (Int) -> Unit = { newCoins ->
        val clamped = newCoins.coerceAtLeast(0)
        pawCoins = clamped
        prefs.edit().putInt(KEY_PAW_COINS, clamped).apply()
    }

    val toggleSound = {
        val next = !isSoundEnabled
        isSoundEnabled = next
        prefs.edit().putBoolean(KEY_SOUND_ENABLED, next).apply()
        CatSoundEngine.setSoundEnabled(next)
        if (next) {
            CatSoundEngine.playMeow()
        }
    }

    val unlockItem: (String, Int) -> Boolean = { id, cost ->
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

    val selectCatProfile: (CatProfile) -> Unit = { profile ->
        catName = profile.name
        primaryColor = profile.defaultPrimary
        secondaryColor = profile.defaultSecondary
        eyeColor = profile.eyeColor
        prefs.edit()
            .putString(KEY_CAT_NAME, profile.name)
            .putInt(KEY_PRIMARY_COLOR, profile.defaultPrimary.toArgb())
            .putInt(KEY_SECONDARY_COLOR, profile.defaultSecondary.toArgb())
            .putInt(KEY_EYE_COLOR, profile.eyeColor.toArgb())
            .apply()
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
                primaryColor = primaryColor,
                secondaryColor = secondaryColor,
                eyeColor = eyeColor,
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
                primaryColor = primaryColor,
                secondaryColor = secondaryColor,
                eyeColor = eyeColor,
                propColor = propColor,
                selectedRoom = selectedRoom,
                pawCoins = pawCoins,
                unlockedIds = unlockedIds,
                isSoundEnabled = isSoundEnabled,
                onToggleSound = toggleSound,
                onEarnCoins = { earned -> updatePawCoins(pawCoins + earned) },
                onUnlockItem = unlockItem,
                onSelectCatProfile = selectCatProfile,
                onSelectPrimaryColor = { color ->
                    primaryColor = color
                    prefs.edit().putInt(KEY_PRIMARY_COLOR, color.toArgb()).apply()
                },
                onSelectSecondaryColor = { color ->
                    secondaryColor = color
                    prefs.edit().putInt(KEY_SECONDARY_COLOR, color.toArgb()).apply()
                },
                onSelectPropColor = { color ->
                    propColor = color
                    prefs.edit().putInt(KEY_PROP_COLOR, color.toArgb()).apply()
                },
                onSelectRoom = { room ->
                    selectedRoom = room
                    prefs.edit().putString(KEY_SELECTED_ROOM, room.name).apply()
                },
                onNavigateCatTv = { currentMode = AppMode.TV },
                onNavigateHome = { currentMode = AppMode.HOME }
            )

            AppMode.TV -> CatTvModeScreen(
                catName = catName,
                primaryColor = primaryColor,
                secondaryColor = secondaryColor,
                eyeColor = eyeColor,
                propColor = propColor,
                pawCoins = pawCoins,
                isSoundEnabled = isSoundEnabled,
                onToggleSound = toggleSound,
                onEarnCoins = { earned -> updatePawCoins(pawCoins + earned) },
                onNavigateHome = { currentMode = AppMode.HOME },
                onNavigatePetMode = { currentMode = AppMode.PET }
            )
        }
    }
}

@Composable
fun HomeScreen(
    catName: String,
    primaryColor: Color,
    secondaryColor: Color,
    eyeColor: Color,
    pawCoins: Int,
    unlockedIds: Set<String>,
    isSoundEnabled: Boolean,
    onToggleSound: () -> Unit,
    onUnlockItem: (String, Int) -> Boolean,
    onSelectCatProfile: (CatProfile) -> Unit,
    onSelectMode: (AppMode) -> Unit,
    modifier: Modifier = Modifier
) {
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

        // Interactive Cat Preview on Home Screen
        Box(
            modifier = Modifier
                .size(144.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(CatSurface.copy(alpha = 0.65f))
                .border(2.dp, CatOrange.copy(alpha = 0.45f), RoundedCornerShape(28.dp))
                .clickable { CatSoundEngine.playMeow() }
                .padding(10.dp),
            contentAlignment = Alignment.Center
        ) {
            RealisticCatView(
                primaryColor = primaryColor,
                secondaryColor = secondaryColor,
                eyeColor = eyeColor,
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

        Text(
            text = "Tap $catName to hear a meow, pick a cat type, and choose your mode below!",
            fontSize = 13.sp,
            color = CatBrownText.copy(alpha = 0.78f),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Primary Mode Cards with Emojis: Pet Mode + Cat TV Lounge
        ModeSelectionCard(
            emojiIcon = "🏡🧶",
            title = "🏡 " + stringResource(id = R.string.pet_mode_title),
            subtitle = "Play with the cardboard box train, climb the cat tree, do ultra zoomies, take bubble showers & explore rooms!",
            accentColor = CatOrange,
            onClick = { onSelectMode(AppMode.PET) }
        )

        Spacer(modifier = Modifier.height(12.dp))

        ModeSelectionCard(
            emojiIcon = "📺🍿",
            title = "📺 Cat TV Lounge",
            subtitle = "Watch $catName slap at randomized TV shows, step on the remote, peek behind the TV, or knock the TV down!",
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
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CatCustomizationCatalog.catProfiles.forEach { profile ->
                        val isUnlocked = profile.costCoins == 0 || unlockedIds.contains("cat_${profile.id}")
                        val selected = profile.name == catName
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .border(
                                    width = if (selected) 2.5.dp else 1.dp,
                                    color = if (selected) CatOrangeDark else Color.Gray.copy(alpha = 0.35f),
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .clickable {
                                    if (isUnlocked || onUnlockItem("cat_${profile.id}", profile.costCoins)) {
                                        onSelectCatProfile(profile)
                                        CatSoundEngine.playPurr()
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

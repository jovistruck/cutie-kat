package com.example.catgames

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.catgames.i18n.LocalStrings
import com.example.catgames.ui.components.AppIcons
import com.example.catgames.ui.components.ModernFilterChip
import com.example.catgames.ui.components.ModernPrimaryButton
import com.example.catgames.ui.components.ModernSecondaryButton
import com.example.catgames.ui.components.stripUiEmojis
import com.example.catgames.ui.theme.CatBrownText
import com.example.catgames.ui.theme.CatCream
import com.example.catgames.ui.theme.CatOrange
import com.example.catgames.ui.theme.CatOrangeDark
import com.example.catgames.ui.theme.CatSurface
import com.example.catgames.ui.theme.GhibliGold
import com.example.catgames.ui.theme.GhibliMatcha
import com.example.catgames.ui.theme.GhibliMatchaSoft
import com.example.catgames.ui.theme.GhibliSakura
import com.example.catgames.ui.theme.GhibliSakuraSoft
import com.example.catgames.ui.theme.GhibliWashi
import com.example.catgames.ui.theme.MutedSlateText
import com.example.catgames.ui.theme.MutedText
import com.example.catgames.ui.theme.ShellBorder
import com.example.catgames.ui.theme.StrongBorder
import com.example.catgames.ui.theme.WarmAmberSoft
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Smoothly animated prismatic rainbow hue (0..360 deg) for Mythical secret badges, borders & reveals.
 */
@Composable
fun rememberPrismaticHue(): Float {
    val transition = rememberInfiniteTransition(label = "prismaticRainbow")
    val hue by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "prismaticHue"
    )
    return hue
}

fun prismaticBrush(hueOffset: Float, saturation: Float = 0.78f, value: Float = 0.94f): Brush {
    val stops = listOf(0f, 60f, 120f, 190f, 260f, 320f, 360f).map { delta ->
        Color.hsv((hueOffset + delta) % 360f, saturation, value)
    }
    return Brush.linearGradient(colors = stops)
}

/**
 * Crisp silhouetted cat-mystery emblem used uniformly for ALL undiscovered secrets.
 * Never varies by rarity, category, room, or reward.
 */
@Composable
fun UndiscoveredSilhouetteIcon(modifier: Modifier = Modifier, size: Dp = 42.dp) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(CatSurface)
            .border(1.5.dp, StrongBorder, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
            val w = this.size.width
            val h = this.size.height
            val silColor = MutedSlateText

            // Silhouetted cat ears
            val leftEar = Path().apply {
                moveTo(w * 0.22f, h * 0.44f)
                lineTo(w * 0.24f, h * 0.14f)
                lineTo(w * 0.44f, h * 0.34f)
                close()
            }
            val rightEar = Path().apply {
                moveTo(w * 0.78f, h * 0.44f)
                lineTo(w * 0.76f, h * 0.14f)
                lineTo(w * 0.56f, h * 0.34f)
                close()
            }
            drawPath(leftEar, color = silColor)
            drawPath(rightEar, color = silColor)
            // Silhouetted cat head
            drawCircle(
                color = silColor,
                radius = w * 0.32f,
                center = Offset(w * 0.50f, h * 0.58f)
            )
        }
        Text(
            text = "?",
            fontSize = 15.sp,
            fontWeight = FontWeight.ExtraBold,
            color = CatCream,
            modifier = Modifier.padding(top = 5.dp)
        )
    }
}

/**
 * Rarity tier pill badge — uses animated rainbow prismatic brush for Mythical secrets.
 */
@Composable
fun SecretRarityBadge(
    rarity: SecretRarity,
    prismaticHue: Float,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val shape = RoundedCornerShape(10.dp)
    val bgModifier = if (rarity.isPrismatic) {
        modifier
            .clip(shape)
            .background(prismaticBrush(prismaticHue, saturation = 0.76f, value = 0.90f))
    } else {
        modifier
            .clip(shape)
            .background(rarity.badgeColor)
    }
    Box(
        modifier = bgModifier.padding(
            horizontal = if (compact) 7.dp else 9.dp,
            vertical = if (compact) 2.dp else 3.dp
        ),
        contentAlignment = Alignment.Center
    ) {
        val strings = LocalStrings.current
        val rarityText = strings.rarityLabel(rarity)
        Text(
            text = if (rarity.isPrismatic) "✦ $rarityText" else rarityText,
            fontSize = if (compact) 9.sp else 10.sp,
            fontWeight = FontWeight.ExtraBold,
            color = GhibliWashi,
            maxLines = 1
        )
    }
}

/**
 * Studio Ghibli Washi-styled Bond, Wardrobe, Secrets Collection Log & Keepsake Album Journal Dialog.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CutieKatJournalDialog(
    catName: String,
    catNickname: String,
    primaryColor: Color,
    secondaryColor: Color,
    eyeColor: Color,
    rightEyeColor: Color,
    equippedAccessory: CatAccessory,
    selectedRoom: HouseRoom,
    dailyFavoriteRoom: HouseRoom,
    sessionMood: CatMood,
    affectionXp: Int,
    pawCoins: Int,
    unlockedIds: Set<String>,
    discoveredSecrets: Set<String>,
    discoveredSecretRecords: Map<String, SecretDiscoveryRecord> = emptyMap(),
    collectedStickers: Set<String>,
    toyUsageCounts: Map<String, Int>,
    initialTab: Int = 0,
    onUpdateNickname: (String) -> Unit,
    onUnlockItem: (String, Int) -> Boolean,
    onSelectAccessory: (CatAccessory) -> Unit,
    onTriggerSpecialReaction: (PetAction) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab) }
    var nicknameDraft by remember(catNickname) { mutableStateOf(catNickname) }
    var feedbackHint by remember { mutableStateOf<String?>(null) }

    // Secrets tab filter state (strictly spoiler-safe!)
    var statusFilter by remember { mutableStateOf(SecretStatusFilter.ALL) }
    var rarityFilter by remember { mutableStateOf<SecretRarity?>(null) }
    var categoryFilter by remember { mutableStateOf<SecretCategory?>(null) }

    val strings = LocalStrings.current
    val prismaticHue = rememberPrismaticHue()
    val displayName = catNickname.ifBlank { catName }
    val bondLevel = CutieKatProgression.bondLevelFromXp(affectionXp)
    val bondProgress = CutieKatProgression.bondProgressInLevel(affectionXp)
    val bondTitle = strings.bondTitle(bondLevel)
    val xpInLevel = CutieKatProgression.xpIntoCurrentLevel(affectionXp)
    val xpForNext = CutieKatProgression.xpNeededForNextLevel(affectionXp)
    val favoriteToy = remember(toyUsageCounts) {
        CutieKatProgression.favoriteToyFromCounts(toyUsageCounts)
    }

    val secretsCatalogVersion = SecretCatalog.catalogVersion
    val secretSummary = remember(discoveredSecrets, secretsCatalogVersion) {
        SecretCatalog.progressSummary(discoveredSecrets)
    }
    val recentSecrets = remember(discoveredSecrets, discoveredSecretRecords, secretsCatalogVersion) {
        SecretCatalog.recentlyDiscovered(discoveredSecrets, discoveredSecretRecords, limit = 5)
    }
    val filteredSecrets = remember(
        discoveredSecrets,
        discoveredSecretRecords,
        statusFilter,
        rarityFilter,
        categoryFilter,
        secretsCatalogVersion
    ) {
        SecretCatalog.filterForJournal(
            discoveredIds = discoveredSecrets,
            records = discoveredSecretRecords,
            statusFilter = statusFilter,
            rarityFilter = rarityFilter,
            categoryFilter = categoryFilter
        )
    }

    val tabs = listOf(
        strings["journal.tab.bond"],
        strings["journal.tab.wardrobe"],
        strings["journal.tab.secrets"],
        strings["journal.tab.album"]
    )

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
                // Header Row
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
                            imageVector = AppIcons.Journal,
                            contentDescription = null,
                            tint = CatOrangeDark,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = stripUiEmojis(strings.format("journal.header", "name" to displayName)),
                            fontSize = 18.sp,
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
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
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
                                    fontSize = 13.sp,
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
                                    CatSoundEngine.playJournalClose()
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

                Spacer(modifier = Modifier.height(10.dp))

                // Tab Strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    tabs.forEachIndexed { idx, label ->
                        ModernFilterChip(
                            text = stripUiEmojis(label),
                            selected = selectedTab == idx,
                            onClick = {
                                if (selectedTab != idx) {
                                    CatSoundEngine.playPageTurn()
                                }
                                selectedTab = idx
                                feedbackHint = null
                            }
                        )
                    }
                }

                feedbackHint?.let { msg ->
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFFFECB3),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = msg,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = CatBrownText,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Main Tab Content (occupies remaining flexible height!)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    when (selectedTab) {
                        0 -> {
                            // BOND, MOOD, FAVORITE TOY & NICKNAME TAB
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState()),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = selectedRoom.wallColor,
                                    modifier = Modifier
                                        .size(110.dp)
                                        .border(2.dp, GhibliGold, RoundedCornerShape(20.dp))
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(6.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        RealisticCatView(
                                            primaryColor = primaryColor,
                                            secondaryColor = secondaryColor,
                                            eyeColor = eyeColor,
                                            rightEyeColor = rightEyeColor,
                                            accessory = equippedAccessory,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = strings.format(
                                        "journal.bond_level_title",
                                        "level" to strings.formatNumber(bondLevel),
                                        "title" to bondTitle
                                    ),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = CatBrownText
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                LinearProgressIndicator(
                                    progress = { bondProgress },
                                    color = GhibliSakura,
                                    trackColor = GhibliSakuraSoft,
                                    modifier = Modifier
                                        .fillMaxWidth(0.85f)
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                )
                                Text(
                                    text = if (bondLevel >= CutieKatProgression.MAX_BOND_LEVEL) {
                                        strings.format(
                                            "journal.max_level_reached",
                                            "xp" to strings.formatNumber(affectionXp)
                                        )
                                    } else {
                                        strings.format(
                                            "journal.xp_to_next_level",
                                            "current" to strings.formatNumber(xpInLevel),
                                            "needed" to strings.formatNumber(xpForNext),
                                            "next" to strings.formatNumber(bondLevel + 1)
                                        )
                                    },
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = CatOrangeDark,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                                Text(
                                    text = strings.format(
                                        "journal.affection_secrets_line",
                                        "xp" to strings.formatNumber(affectionXp),
                                        "found" to strings.formatNumber(secretSummary.foundCount),
                                        "total" to strings.formatNumber(secretSummary.totalCount)
                                    ),
                                    fontSize = 11.sp,
                                    color = MutedSlateText,
                                    modifier = Modifier.padding(top = 2.dp)
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = GhibliWashi,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, ShellBorder, RoundedCornerShape(16.dp))
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = AppIcons.iconForMood(sessionMood),
                                                contentDescription = null,
                                                tint = CatOrangeDark,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = stripUiEmojis(
                                                    strings.format(
                                                        "journal.todays_mood",
                                                        "emoji" to "",
                                                        "title" to strings.moodTitle(sessionMood)
                                                    )
                                                ),
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                color = CatBrownText
                                            )
                                        }
                                        Text(
                                            text = stripUiEmojis(strings.moodHint(sessionMood)),
                                            fontSize = 12.sp,
                                            color = MutedSlateText
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Icon(
                                                imageVector = AppIcons.iconForRoom(dailyFavoriteRoom),
                                                contentDescription = null,
                                                tint = GhibliMatcha,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = stripUiEmojis(
                                                    strings.format(
                                                        "journal.daily_favorite_room",
                                                        "emoji" to "",
                                                        "room" to strings.roomTitle(dailyFavoriteRoom)
                                                    )
                                                ),
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 12.sp,
                                                color = GhibliMatcha
                                            )
                                        }
                                        Text(
                                            text = stripUiEmojis(
                                                if (favoriteToy != null) {
                                                    strings.format(
                                                        "journal.remembered_favorite_toy",
                                                        "emoji" to "",
                                                        "toy" to strings.actionTitle(favoriteToy)
                                                    )
                                                } else {
                                                    strings.format("journal.learn_favorite_toy", "name" to displayName)
                                                }
                                            ),
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.sp,
                                            color = CatBrownText.copy(alpha = 0.85f)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = nicknameDraft,
                                        onValueChange = { nicknameDraft = it.take(18) },
                                        label = {
                                            Text(
                                                strings.format("journal.nickname_label", "name" to catName),
                                                fontSize = 12.sp
                                            )
                                        },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    ModernPrimaryButton(
                                        text = strings["common.save"],
                                        onClick = {
                                            onUpdateNickname(nicknameDraft)
                                            feedbackHint = if (nicknameDraft.isBlank()) {
                                                strings.format("journal.nickname_reset", "name" to catName)
                                            } else {
                                                strings.format(
                                                    "journal.nickname_saved",
                                                    "name" to catName,
                                                    "nickname" to nicknameDraft.trim()
                                                )
                                            }
                                            CatSoundEngine.playButtonTap()
                                            CatSoundEngine.playNaturalCatVocal(CatVocalMood.AFFECTIONATE, force = true)
                                        },
                                        height = 46.dp,
                                        fontSize = 13.sp
                                    )
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .border(1.dp, ShellBorder, RoundedCornerShape(16.dp))
                                        .clickable {
                                            CatSoundEngine.playSleepAmbienceCue()
                                            onTriggerSpecialReaction(PetAction.LAP_NAP)
                                            onDismiss()
                                        },
                                    shape = RoundedCornerShape(16.dp),
                                    color = GhibliWashi
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = strings.format("journal.lap_nap_title", "name" to displayName),
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                color = CatBrownText
                                            )
                                            Text(
                                                text = strings["journal.lap_nap_subtitle"],
                                                fontSize = 11.sp,
                                                color = MutedSlateText
                                            )
                                        }
                                        Text(
                                            text = "▶",
                                            fontWeight = FontWeight.ExtraBold,
                                            color = CatOrangeDark
                                        )
                                    }
                                }
                            }
                        }

                        1 -> {
                            // COSTUMES & ACCESSORIES WARDROBE TAB
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                            ) {
                                Text(
                                    text = strings.format("journal.wardrobe_subtitle", "name" to displayName),
                                    fontSize = 12.sp,
                                    color = MutedSlateText,
                                    modifier = Modifier.padding(bottom = 6.dp)
                                )
                                CatAccessory.entries.forEach { acc ->
                                    val unlockedByDiscovery = acc.requiredDiscoveryId != null &&
                                        discoveredSecrets.contains(acc.requiredDiscoveryId)
                                    val isUnlocked = acc.costCoins == 0 ||
                                        unlockedIds.contains(acc.id) ||
                                        unlockedByDiscovery
                                    val isEquipped = equippedAccessory == acc

                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .border(
                                                width = if (isEquipped) 2.dp else 1.dp,
                                                color = if (isEquipped) StrongBorder else ShellBorder,
                                                shape = RoundedCornerShape(16.dp)
                                            )
                                            .clickable {
                                                if (isUnlocked) {
                                                    feedbackHint = null
                                                    onSelectAccessory(acc)
                                                    CatSoundEngine.playSoftPop()
                                                } else if (onUnlockItem(acc.id, acc.costCoins)) {
                                                    feedbackHint = strings.format(
                                                        "journal.wardrobe_unlocked",
                                                        "item" to strings.accessoryTitle(acc)
                                                    )
                                                    CatSoundEngine.playCollectableUnlockChime()
                                                    onSelectAccessory(acc)
                                                } else {
                                                    feedbackHint = strings.format(
                                                        "studio.need_more_coins_item",
                                                        "count" to strings.formatNumber(acc.costCoins - pawCoins),
                                                        "item" to strings.accessoryTitle(acc)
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
                                                modifier = Modifier.size(38.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        imageVector = AppIcons.iconForAccessory(acc),
                                                        contentDescription = null,
                                                        tint = CatOrangeDark,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                            }
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = stripUiEmojis(strings.accessoryTitle(acc)),
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 14.sp,
                                                    color = CatBrownText
                                                )
                                                Text(
                                                    text = stripUiEmojis(strings.accessorySubtitle(acc)),
                                                    fontSize = 11.sp,
                                                    color = MutedSlateText
                                                )
                                            }
                                            if (isEquipped || isUnlocked) {
                                                Text(
                                                    text = stripUiEmojis(
                                                        if (isEquipped) strings["journal.wardrobe_worn"] else strings["journal.wardrobe_wear"]
                                                    ),
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 12.sp,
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
                                                        modifier = Modifier.size(13.dp)
                                                    )
                                                    Text(
                                                        text = strings.formatNumber(acc.costCoins),
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 12.sp,
                                                        color = CatOrangeDark
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        2 -> {
                            // SECRETS COLLECTION LOG TAB (LazyColumn for silky 60fps scalability!)
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                contentPadding = PaddingValues(bottom = 8.dp)
                            ) {
                                // 1. Spoiler-Free Overall Progress Card
                                item(key = "progress_summary") {
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .border(1.dp, ShellBorder, RoundedCornerShape(18.dp)),
                                        shape = RoundedCornerShape(18.dp),
                                        color = GhibliWashi
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = strings.format(
                                                        "journal.secrets_found_count",
                                                        "found" to strings.formatNumber(secretSummary.foundCount),
                                                        "total" to strings.formatNumber(secretSummary.totalCount)
                                                    ),
                                                    fontSize = 14.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = CatBrownText
                                                )
                                                Surface(
                                                    shape = RoundedCornerShape(10.dp),
                                                    color = GhibliMatchaSoft
                                                ) {
                                                    Text(
                                                        text = strings.formatPercent(secretSummary.completionPercent),
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = GhibliMatcha,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                    )
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(6.dp))

                                            LinearProgressIndicator(
                                                progress = {
                                                    if (secretSummary.totalCount > 0) {
                                                        secretSummary.foundCount.toFloat() / secretSummary.totalCount.toFloat()
                                                    } else 0f
                                                },
                                                color = CatOrange,
                                                trackColor = CatSurface,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(8.dp)
                                                    .clip(RoundedCornerShape(4.dp))
                                            )

                                            Spacer(modifier = Modifier.height(6.dp))

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = strings.format(
                                                        "journal.remaining_count",
                                                        "count" to strings.formatNumber(secretSummary.remainingCount)
                                                    ),
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MutedSlateText
                                                )
                                                Text(
                                                    text = strings["journal.explore_hint"],
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    color = MutedText
                                                )
                                            }
                                        }
                                    }
                                }

                                // 2. Recently Discovered Secrets Strip
                                if (recentSecrets.isNotEmpty()) {
                                    item(key = "recently_discovered") {
                                        Column(modifier = Modifier.fillMaxWidth()) {
                                            Text(
                                                text = strings["journal.recently_discovered"],
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = CatBrownText,
                                                modifier = Modifier.padding(bottom = 5.dp)
                                            )
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .horizontalScroll(rememberScrollState()),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                recentSecrets.forEach { (secret, rec) ->
                                                    val cardShape = RoundedCornerShape(14.dp)
                                                    val borderMod = if (secret.rarity.isPrismatic) {
                                                        Modifier.border(
                                                            width = 1.5.dp,
                                                            brush = prismaticBrush(prismaticHue),
                                                            shape = cardShape
                                                        )
                                                    } else {
                                                        Modifier.border(
                                                            width = 1.5.dp,
                                                            color = secret.rarity.badgeColor.copy(alpha = 0.55f),
                                                            shape = cardShape
                                                        )
                                                    }
                                                    Surface(
                                                        modifier = Modifier
                                                            .width(148.dp)
                                                            .then(borderMod),
                                                        shape = cardShape,
                                                        color = secret.rarity.softSurfaceColor
                                                    ) {
                                                        Column(modifier = Modifier.padding(8.dp)) {
                                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                                Icon(
                                                                    imageVector = AppIcons.iconForSecretCategory(secret.categories.firstOrNull() ?: SecretCategory.EASTER_EGG),
                                                                    contentDescription = null,
                                                                    tint = secret.rarity.badgeColor,
                                                                    modifier = Modifier.size(16.dp)
                                                                )
                                                                Spacer(modifier = Modifier.width(5.dp))
                                                                SecretRarityBadge(
                                                                    rarity = secret.rarity,
                                                                    prismaticHue = prismaticHue,
                                                                    compact = true
                                                                )
                                                            }
                                                            Spacer(modifier = Modifier.height(4.dp))
                                                            Text(
                                                                text = strings.secretTitle(secret),
                                                                fontSize = 11.sp,
                                                                fontWeight = FontWeight.ExtraBold,
                                                                color = CatBrownText,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                            Text(
                                                                text = rec?.let {
                                                                    strings.formatDateTime(it.discoveredAtMillis)
                                                                } ?: strings["journal.discovered_fallback"],
                                                                fontSize = 9.sp,
                                                                color = MutedSlateText,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                // 3. Spoiler-Safe Filters (Status, Discovered Rarity, Discovered Category)
                                item(key = "secret_filters") {
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        // Status Filter Row
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .horizontalScroll(rememberScrollState()),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            SecretStatusFilter.entries.forEach { sf ->
                                                val selected = statusFilter == sf
                                                val count = when (sf) {
                                                    SecretStatusFilter.ALL -> secretSummary.totalCount
                                                    SecretStatusFilter.DISCOVERED -> secretSummary.foundCount
                                                    SecretStatusFilter.UNDISCOVERED -> secretSummary.remainingCount
                                                }
                                                ModernFilterChip(
                                                    text = "${strings.statusFilterLabel(sf)} (${strings.formatNumber(count)})",
                                                    selected = selected,
                                                    onClick = {
                                                        CatSoundEngine.playSoftPop()
                                                        statusFilter = sf
                                                        if (sf == SecretStatusFilter.UNDISCOVERED) {
                                                            rarityFilter = null
                                                            categoryFilter = null
                                                        }
                                                    },
                                                    fontSize = 11.sp,
                                                    horizontalPadding = 10.dp,
                                                    verticalPadding = 5.dp
                                                )
                                            }
                                        }

                                        // Discovered Rarity Tier Filter (shows discovered count ONLY — never hidden totals!)
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .horizontalScroll(rememberScrollState()),
                                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            val allRaritiesSelected = rarityFilter == null
                                            Surface(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .border(
                                                        width = 1.dp,
                                                        color = if (allRaritiesSelected) StrongBorder else ShellBorder,
                                                        shape = RoundedCornerShape(10.dp)
                                                    )
                                                    .clickable {
                                                        CatSoundEngine.playSoftPop()
                                                        rarityFilter = null
                                                    },
                                                shape = RoundedCornerShape(10.dp),
                                                color = if (allRaritiesSelected) CatBrownText else GhibliWashi
                                            ) {
                                                Text(
                                                    text = strings["journal.all_tiers"],
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (allRaritiesSelected) GhibliWashi else CatBrownText,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }
                                            SecretRarity.entries.forEach { tier ->
                                                val foundInTier = secretSummary.discoveredByRarity[tier] ?: 0
                                                val selected = rarityFilter == tier
                                                val pillShape = RoundedCornerShape(10.dp)
                                                val bgMod = when {
                                                    selected && tier.isPrismatic -> Modifier
                                                        .clip(pillShape)
                                                        .background(prismaticBrush(prismaticHue, saturation = 0.78f, value = 0.90f))
                                                    selected -> Modifier
                                                        .clip(pillShape)
                                                        .background(tier.badgeColor)
                                                    tier.isPrismatic -> Modifier
                                                        .clip(pillShape)
                                                        .background(tier.softSurfaceColor)
                                                        .border(1.2.dp, prismaticBrush(prismaticHue), pillShape)
                                                    else -> Modifier
                                                        .clip(pillShape)
                                                        .background(tier.softSurfaceColor)
                                                        .border(1.dp, tier.badgeColor.copy(alpha = 0.50f), pillShape)
                                                }
                                                Box(
                                                    modifier = bgMod
                                                        .clickable {
                                                            CatSoundEngine.playSoftPop()
                                                            rarityFilter = if (selected) null else tier
                                                            if (statusFilter == SecretStatusFilter.UNDISCOVERED) {
                                                                statusFilter = SecretStatusFilter.DISCOVERED
                                                            }
                                                        }
                                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                                ) {
                                                    Text(
                                                        text = strings.format(
                                                            "journal.tier_count",
                                                            "tier" to strings.rarityLabel(tier),
                                                            "count" to strings.formatNumber(foundInTier)
                                                        ),
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = if (selected) GhibliWashi else CatBrownText
                                                    )
                                                }
                                            }
                                        }

                                        // Discovered Category Filter Row (categories visible only for discovered secrets!)
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .horizontalScroll(rememberScrollState()),
                                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            val allCatsSelected = categoryFilter == null
                                            ModernFilterChip(
                                                text = strings["journal.all_categories"],
                                                selected = allCatsSelected,
                                                selectedContainerColor = CatBrownText,
                                                unselectedContainerColor = GhibliWashi,
                                                fontSize = 10.sp,
                                                horizontalPadding = 9.dp,
                                                verticalPadding = 5.dp,
                                                onClick = {
                                                    CatSoundEngine.playSoftPop()
                                                    categoryFilter = null
                                                }
                                            )
                                            SecretCategory.entries.forEach { cat ->
                                                val foundInCat = secretSummary.discoveredByCategory[cat] ?: 0
                                                val selected = categoryFilter == cat
                                                ModernFilterChip(
                                                    text = stripUiEmojis(
                                                        strings.format(
                                                            "journal.category_count",
                                                            "emoji" to "",
                                                            "category" to strings.categoryShortLabel(cat),
                                                            "count" to strings.formatNumber(foundInCat)
                                                        )
                                                    ),
                                                    selected = selected,
                                                    unselectedContainerColor = GhibliWashi,
                                                    fontSize = 10.sp,
                                                    horizontalPadding = 9.dp,
                                                    verticalPadding = 5.dp,
                                                    leadingIcon = AppIcons.iconForSecretCategory(cat),
                                                    onClick = {
                                                        CatSoundEngine.playSoftPop()
                                                        categoryFilter = if (selected) null else cat
                                                        if (statusFilter == SecretStatusFilter.UNDISCOVERED) {
                                                            statusFilter = SecretStatusFilter.DISCOVERED
                                                        }
                                                    }
                                                )
                                            }
                                        }

                                        if (filteredSecrets.hiddenDueToSpoilerSafeFilter) {
                                            Text(
                                                text = strings["journal.spoiler_safe_notice"],
                                                fontSize = 10.sp,
                                                color = MutedSlateText,
                                                modifier = Modifier.padding(horizontal = 2.dp)
                                            )
                                        }
                                    }
                                }

                                // 4. Discovered Secret Cards (All 7 required details!)
                                items(
                                    items = filteredSecrets.discoveredSecrets,
                                    key = { "discovered_${it.id}" }
                                ) { secret ->
                                    val rec = discoveredSecretRecords[secret.id]
                                    DiscoveredSecretCard(
                                        secret = secret,
                                        record = rec,
                                        prismaticHue = prismaticHue
                                    )
                                }

                                // Empty state when a rarity/category filter matches 0 discovered secrets
                                if (filteredSecrets.discoveredSecrets.isEmpty() &&
                                    filteredSecrets.undiscoveredPlaceholderCount == 0
                                ) {
                                    item(key = "empty_filter") {
                                        Surface(
                                            shape = RoundedCornerShape(16.dp),
                                            color = GhibliWashi,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .border(1.dp, ShellBorder, RoundedCornerShape(16.dp))
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(16.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Icon(
                                                    imageVector = AppIcons.Search,
                                                    contentDescription = null,
                                                    tint = CatOrangeDark,
                                                    modifier = Modifier.size(24.dp)
                                                )
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(
                                                    text = strings["journal.empty_filter_title"],
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 12.sp,
                                                    color = CatBrownText,
                                                    textAlign = TextAlign.Center
                                                )
                                                Text(
                                                    text = strings["journal.empty_filter_subtitle"],
                                                    fontSize = 11.sp,
                                                    color = MutedSlateText,
                                                    textAlign = TextAlign.Center
                                                )
                                            }
                                        }
                                    }
                                }

                                // 5. Undiscovered Secret Cards (100% uniform, strictly zero-leak!)
                                items(
                                    count = filteredSecrets.undiscoveredPlaceholderCount,
                                    key = { idx -> "undiscovered_slot_$idx" }
                                ) {
                                    UndiscoveredSecretCard()
                                }
                            }
                        }

                        3 -> {
                            // STICKERS & KEEPSAKES ALBUM + SPECIAL ANIMATIONS TAB
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                            ) {
                                Text(
                                    text = strings.format(
                                        "journal.collected_keepsakes",
                                        "found" to strings.formatNumber(collectedStickers.size),
                                        "total" to strings.formatNumber(CollectibleSticker.entries.size)
                                    ),
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp,
                                    color = CatBrownText,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )
                                val rows = CollectibleSticker.entries.chunked(3)
                                rows.forEach { rowStickers ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        rowStickers.forEach { sticker ->
                                            val owned = collectedStickers.contains(sticker.id)
                                            Surface(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .border(
                                                        width = 1.dp,
                                                        color = if (owned) StrongBorder else ShellBorder,
                                                        shape = RoundedCornerShape(16.dp)
                                                    ),
                                                shape = RoundedCornerShape(16.dp),
                                                color = if (owned) sticker.tint.copy(alpha = 0.65f) else GhibliWashi
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(8.dp),
                                                    horizontalAlignment = Alignment.CenterHorizontally
                                                ) {
                                                    Icon(
                                                        imageVector = if (owned) AppIcons.iconForSticker(sticker) else AppIcons.Lock,
                                                        contentDescription = null,
                                                        tint = if (owned) CatOrangeDark else MutedText,
                                                        modifier = Modifier.size(22.dp)
                                                    )
                                                    Spacer(modifier = Modifier.height(3.dp))
                                                    Text(
                                                        text = stripUiEmojis(
                                                            if (owned) {
                                                                strings.stickerTitle(sticker)
                                                            } else {
                                                                strings["journal.unknown_sticker"]
                                                            }
                                                        ),
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = CatBrownText,
                                                        textAlign = TextAlign.Center,
                                                        maxLines = 1
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))
                                Text(
                                    text = strings["journal.special_animations_title"],
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp,
                                    color = CatBrownText,
                                    modifier = Modifier.padding(bottom = 6.dp)
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    PetAction.specialReactions.forEach { action ->
                                        Surface(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(14.dp))
                                                .border(1.dp, ShellBorder, RoundedCornerShape(14.dp))
                                                .clickable {
                                                    onTriggerSpecialReaction(action)
                                                    onDismiss()
                                                },
                                            shape = RoundedCornerShape(14.dp),
                                            color = GhibliWashi
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                                            ) {
                                                Icon(
                                                    imageVector = AppIcons.Sparkles,
                                                    contentDescription = null,
                                                    tint = CatOrangeDark,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Text(
                                                    text = stripUiEmojis(strings.actionTitle(action)),
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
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

                Spacer(modifier = Modifier.height(12.dp))

                ModernPrimaryButton(
                    text = strings["common.back_to_room"],
                    onClick = {
                        CatSoundEngine.playJournalClose()
                        onDismiss()
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DiscoveredSecretCard(
    secret: SecretDefinition,
    record: SecretDiscoveryRecord?,
    prismaticHue: Float
) {
    val strings = LocalStrings.current
    val cardShape = RoundedCornerShape(16.dp)
    val borderMod = if (secret.rarity.isPrismatic) {
        Modifier.border(
            width = 2.dp,
            brush = prismaticBrush(prismaticHue, saturation = 0.78f, value = 0.94f),
            shape = cardShape
        )
    } else {
        Modifier.border(
            width = 1.5.dp,
            color = secret.rarity.badgeColor.copy(alpha = 0.55f),
            shape = cardShape
        )
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .then(borderMod),
        shape = cardShape,
        color = secret.rarity.softSurfaceColor
    ) {
        Column(modifier = Modifier.padding(11.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Secret Icon Emblem
                val iconCircleMod = if (secret.rarity.isPrismatic) {
                    Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(GhibliWashi.copy(alpha = 0.90f))
                        .border(2.dp, prismaticBrush(prismaticHue), CircleShape)
                } else {
                    Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(GhibliWashi.copy(alpha = 0.85f))
                        .border(1.5.dp, secret.rarity.badgeColor.copy(alpha = 0.65f), CircleShape)
                }
                Box(modifier = iconCircleMod, contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = AppIcons.iconForSecretCategory(secret.categories.firstOrNull() ?: SecretCategory.EASTER_EGG),
                        contentDescription = null,
                        tint = secret.rarity.badgeColor,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.secretTitle(secret),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                            color = CatBrownText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        SecretRarityBadge(
                            rarity = secret.rarity,
                            prismaticHue = prismaticHue,
                            compact = true
                        )
                    }

                    Spacer(modifier = Modifier.height(3.dp))

                    // Completion status + Discovery date & time
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = stripUiEmojis(strings["journal.completed_badge"]),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = GhibliMatcha
                        )
                        Text(
                            text = "•",
                            fontSize = 10.sp,
                            color = MutedText
                        )
                        Text(
                            text = record?.let { strings.formatDateTime(it.discoveredAtMillis) }
                                ?: strings["journal.discovered_fallback"],
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = MutedSlateText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(7.dp))

            // Description
            Text(
                text = strings.secretDescription(secret),
                fontSize = 12.sp,
                lineHeight = 16.sp,
                color = CatBrownText.copy(alpha = 0.90f)
            )

            Spacer(modifier = Modifier.height(7.dp))

            // Categories (ONLY visible after discovery!) & Chain badge
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                secret.categories.forEach { category ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = GhibliWashi.copy(alpha = 0.84f)
                    ) {
                        Text(
                            text = stripUiEmojis(strings.categoryShortLabel(category)),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = CatBrownText.copy(alpha = 0.85f),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                if (secret.isChainSecret) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = WarmAmberSoft
                    ) {
                        Text(
                            text = stripUiEmojis(strings["journal.chain_secret_badge"]),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = CatOrangeDark,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Rewards Earned Strip
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = GhibliWashi.copy(alpha = 0.84f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = strings["journal.rewards_earned"],
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MutedSlateText
                    )
                    val localizedBonus = strings.secretBonusReward(secret)
                    val rewardSummary = buildString {
                        append(
                            strings.format(
                                "journal.reward_summary_base",
                                "affection" to strings.formatNumber(secret.rewardAffection),
                                "coins" to strings.formatNumber(secret.rewardCoins)
                            )
                        )
                        localizedBonus?.let { append("  •  $it") }
                    }
                    Text(
                        text = stripUiEmojis(rewardSummary),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = CatBrownText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Strictly spoiler-free card for EVERY undiscovered secret.
 * Uniform across all rarity tiers & categories — shows ONLY "?", silhouetted icon, and "Undiscovered Secret".
 */
@Composable
private fun UndiscoveredSecretCard() {
    val strings = LocalStrings.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, ShellBorder, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        color = CatCream
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 11.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            UndiscoveredSilhouetteIcon(size = 42.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = strings["journal.undiscovered_secret"],
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = MutedSlateText
                )
                Text(
                    text = strings["journal.question_mark"],
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = MutedText
                )
            }
            Text(
                text = strings["journal.question_mark"],
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MutedText
            )
        }
    }
}

/**
 * Passive, non-blocking floating banner shown when a new secret is discovered.
 * Auto-dismisses gently after 4.5 seconds without interrupting gameplay; tapping it opens Journal tab 2.
 */
@Composable
fun SecretDiscoveryBanner(
    secret: SecretDefinition?,
    queuedRemainingCount: Int = 0,
    onOpenJournal: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (secret == null) return
    val strings = LocalStrings.current

    LaunchedEffect(secret.id) {
        delay(4500L)
        onDismiss()
    }

    Surface(
        modifier = modifier
            .fillMaxWidth(0.92f)
            .clip(RoundedCornerShape(18.dp))
            .border(1.5.dp, secret.rarity.badgeColor.copy(alpha = 0.75f), RoundedCornerShape(18.dp))
            .clickable { onOpenJournal() },
        shape = RoundedCornerShape(18.dp),
        color = GhibliWashi.copy(alpha = 0.96f),
        shadowElevation = 6.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = secret.rarity.softSurfaceColor,
                modifier = Modifier
                    .size(36.dp)
                    .border(1.5.dp, secret.rarity.badgeColor, CircleShape)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = AppIcons.Sparkles,
                        contentDescription = null,
                        tint = secret.rarity.badgeColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stripUiEmojis(
                        strings.rarityLabel(secret.rarity) +
                            if (queuedRemainingCount > 0) " (+${strings.formatNumber(queuedRemainingCount)})" else ""
                    ),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = secret.rarity.badgeColor,
                    maxLines = 1
                )
                Text(
                    text = stripUiEmojis(strings.secretTitle(secret)),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = CatBrownText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = AppIcons.ChevronRight,
                contentDescription = null,
                tint = MutedSlateText,
                modifier = Modifier.size(18.dp)
            )
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    imageVector = AppIcons.Close,
                    contentDescription = null,
                    tint = MutedSlateText,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

/**
 * Dramatic, rarity-scaled Discovery Presentation Overlay retained for preview/manual inspection.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SecretDiscoveryRevealOverlay(
    secret: SecretDefinition?,
    discoveryTimeLabel: String?,
    queuedRemainingCount: Int = 0,
    onViewInJournal: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (secret == null) return

    val strings = LocalStrings.current
    val prismaticHue = rememberPrismaticHue()
    val entranceScale = remember(secret.id) { Animatable(0.72f) }
    val entranceAlpha = remember(secret.id) { Animatable(0f) }

    val inf = rememberInfiniteTransition(label = "discoveryEffects")
    val spinDeg by inf.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = when (secret.rarity) {
                    SecretRarity.MYTHICAL -> 6500
                    SecretRarity.LEGENDARY -> 8500
                    SecretRarity.EPIC -> 11000
                    else -> 14000
                },
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "raySpin"
    )
    val pulse by inf.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "haloPulse"
    )

    LaunchedEffect(secret.id) {
        entranceAlpha.animateTo(1f, animationSpec = tween(240))
    }
    LaunchedEffect(secret.id) {
        entranceScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        )
    }

    val tierRayCount = when (secret.rarity) {
        SecretRarity.COMMON -> 0
        SecretRarity.UNCOMMON -> 6
        SecretRarity.RARE -> 8
        SecretRarity.EPIC -> 12
        SecretRarity.LEGENDARY -> 16
        SecretRarity.MYTHICAL -> 20
    }
    val tierParticleCount = when (secret.rarity) {
        SecretRarity.COMMON -> 6
        SecretRarity.UNCOMMON -> 9
        SecretRarity.RARE -> 12
        SecretRarity.EPIC -> 16
        SecretRarity.LEGENDARY -> 22
        SecretRarity.MYTHICAL -> 28
    }
    val headerLabel = strings.rarityRevealHeader(secret.rarity)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF1A1412).copy(alpha = 0.66f * entranceAlpha.value))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            ),
        contentAlignment = Alignment.Center
    ) {
        // Tier-scaled radial sunburst / prismatic light rays + floating sparkle particles behind card!
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .alpha(entranceAlpha.value)
        ) {
            val cx = size.width * 0.5f
            val cy = size.height * 0.48f
            val maxR = minOf(size.width, size.height) * 0.52f * pulse

            // Soft aura glow
            val auraColor = if (secret.rarity.isPrismatic) {
                Color.hsv(prismaticHue, 0.72f, 0.98f)
            } else {
                secret.rarity.badgeColor
            }
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(auraColor.copy(alpha = 0.40f), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = maxR
                ),
                radius = maxR,
                center = Offset(cx, cy)
            )

            // Rotating light rays (scales up with rarity!)
            if (tierRayCount > 0) {
                val rayAlpha = when (secret.rarity) {
                    SecretRarity.MYTHICAL -> 0.42f
                    SecretRarity.LEGENDARY -> 0.36f
                    SecretRarity.EPIC -> 0.28f
                    SecretRarity.RARE -> 0.22f
                    else -> 0.16f
                }
                for (i in 0 until tierRayCount) {
                    val deg = spinDeg + i * (360f / tierRayCount)
                    val rad = deg * (PI.toFloat() / 180f)
                    val rColor = if (secret.rarity.isPrismatic) {
                        Color.hsv((prismaticHue + i * (360f / tierRayCount)) % 360f, 0.78f, 1f)
                    } else {
                        secret.rarity.badgeColor
                    }
                    drawLine(
                        color = rColor.copy(alpha = rayAlpha),
                        start = Offset(cx, cy),
                        end = Offset(cx + cos(rad) * maxR * 1.15f, cy + sin(rad) * maxR * 1.15f),
                        strokeWidth = if (secret.rarity >= SecretRarity.LEGENDARY) 7.dp.toPx() else 4.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
                // Counter-rotating secondary prismatic beams for Mythical!
                if (secret.rarity == SecretRarity.MYTHICAL) {
                    for (i in 0 until 10) {
                        val deg = -spinDeg * 1.3f + i * 36f
                        val rad = deg * (PI.toFloat() / 180f)
                        val rColor = Color.hsv((prismaticHue + 180f + i * 36f) % 360f, 0.65f, 1f)
                        drawLine(
                            color = rColor.copy(alpha = 0.28f),
                            start = Offset(cx, cy),
                            end = Offset(cx + cos(rad) * maxR * 0.95f, cy + sin(rad) * maxR * 0.95f),
                            strokeWidth = 3.5.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                }
            }

            // Sparkle & stardust particle burst around card
            for (p in 0 until tierParticleCount) {
                val ang = (spinDeg * 0.65f + p * (360f / tierParticleCount)) * (PI.toFloat() / 180f)
                val dist = maxR * (0.48f + (p % 4) * 0.15f)
                val px = cx + cos(ang) * dist
                val py = cy + sin(ang) * dist * 0.85f
                val pColor = when {
                    secret.rarity.isPrismatic -> Color.hsv((prismaticHue + p * 25f) % 360f, 0.72f, 1f)
                    secret.rarity == SecretRarity.LEGENDARY -> if (p % 2 == 0) Color(0xFFFFE082) else Color(0xFFFFB300)
                    else -> secret.rarity.badgeColor.copy(alpha = 0.90f)
                }
                val radius = (2.2f + (p % 3) * 1.3f).dp.toPx()
                drawCircle(color = pColor, radius = radius, center = Offset(px, py))
            }

            // Expanding celebratory ring for Epic / Legendary / Mythical
            if (secret.rarity >= SecretRarity.EPIC) {
                drawCircle(
                    color = auraColor.copy(alpha = 0.45f),
                    radius = maxR * 0.72f,
                    center = Offset(cx, cy),
                    style = Stroke(width = 2.5.dp.toPx())
                )
            }
        }

        // Main Discovery Reveal Card
        val cardShape = RoundedCornerShape(28.dp)
        val borderModifier = if (secret.rarity.isPrismatic) {
            Modifier.border(
                width = 3.dp,
                brush = prismaticBrush(prismaticHue, saturation = 0.82f, value = 0.96f),
                shape = cardShape
            )
        } else {
            Modifier.border(
                width = if (secret.rarity >= SecretRarity.LEGENDARY) 3.dp else 2.dp,
                color = secret.rarity.badgeColor,
                shape = cardShape
            )
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth(0.88f)
                .scale(entranceScale.value)
                .alpha(entranceAlpha.value)
                .then(borderModifier)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {} // absorb clicks inside card
                ),
            shape = cardShape,
            color = GhibliWashi,
            shadowElevation = 12.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header banner
                Text(
                    text = headerLabel,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (secret.rarity.isPrismatic) {
                        Color.hsv(prismaticHue, 0.78f, 0.76f)
                    } else {
                        secret.rarity.badgeColor
                    },
                    letterSpacing = 0.8.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Glowing Icon Emblem
                val emblemMod = if (secret.rarity.isPrismatic) {
                    Modifier
                        .size(76.dp)
                        .scale(pulse)
                        .clip(CircleShape)
                        .background(secret.rarity.softSurfaceColor)
                        .border(3.dp, prismaticBrush(prismaticHue), CircleShape)
                } else {
                    Modifier
                        .size(76.dp)
                        .scale(if (secret.rarity >= SecretRarity.RARE) pulse else 1f)
                        .clip(CircleShape)
                        .background(secret.rarity.softSurfaceColor)
                        .border(2.5.dp, secret.rarity.badgeColor, CircleShape)
                }
                Box(modifier = emblemMod, contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = AppIcons.iconForSecretCategory(secret.categories.firstOrNull() ?: SecretCategory.EASTER_EGG),
                        contentDescription = null,
                        tint = secret.rarity.badgeColor,
                        modifier = Modifier.size(38.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Rarity Badge
                SecretRarityBadge(
                    rarity = secret.rarity,
                    prismaticHue = prismaticHue
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Revealed Secret Name
                Text(
                    text = strings.secretTitle(secret),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = CatBrownText,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Revealed Secret Description
                Text(
                    text = strings.secretDescription(secret),
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = MutedSlateText,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Categories (revealed now that secret is discovered!)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    secret.categories.forEach { cat ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = secret.rarity.softSurfaceColor
                        ) {
                            Text(
                                text = stripUiEmojis(strings.categoryShortLabel(cat)),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = CatBrownText,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    }
                    if (secret.isChainSecret) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = WarmAmberSoft
                        ) {
                            Text(
                                text = strings["journal.chain_secret_badge"],
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = CatOrangeDark,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Rewards Awarded Banner
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = WarmAmberSoft,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, ShellBorder, RoundedCornerShape(14.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = strings["reveal.rewards_awarded"],
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MutedSlateText
                        )
                        Text(
                            text = strings.format(
                                "reveal.rewards_line",
                                "affection" to strings.formatNumber(secret.rewardAffection),
                                "coins" to strings.formatNumber(secret.rewardCoins)
                            ),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = CatBrownText
                        )
                        strings.secretBonusReward(secret)?.let { bonus ->
                            Text(
                                text = strings.format("reveal.bonus_line", "bonus" to bonus),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = CatOrangeDark,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Permanent Journal Save Confirmation
                Text(
                    text = strings.format(
                        "reveal.saved_permanently",
                        "time" to (discoveryTimeLabel ?: strings["reveal.just_now"])
                    ),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = GhibliMatcha,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ModernSecondaryButton(
                        text = strings["reveal.secrets_button"],
                        onClick = onViewInJournal,
                        height = 44.dp,
                        fontSize = 12.5.sp,
                        modifier = Modifier.weight(1f)
                    )
                    val revealAccent = if (secret.rarity.isPrismatic) {
                        Color.hsv(prismaticHue, 0.72f, 0.86f)
                    } else {
                        secret.rarity.badgeColor
                    }
                    ModernPrimaryButton(
                        text = if (queuedRemainingCount > 0) {
                            strings.format("common.next_count", "count" to strings.formatNumber(queuedRemainingCount))
                        } else {
                            strings["common.awesome"]
                        },
                        onClick = onDismiss,
                        accentStart = revealAccent,
                        accentEnd = revealAccent.copy(alpha = 0.88f),
                        height = 44.dp,
                        fontSize = 12.5.sp,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

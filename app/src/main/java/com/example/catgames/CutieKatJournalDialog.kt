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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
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
            .background(Color(0xFFE5DDD0))
            .border(1.5.dp, Color(0xFFBDB3A3), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
            val w = this.size.width
            val h = this.size.height
            val silColor = Color(0xFF6B6258)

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
            color = Color(0xFFF6F1E7),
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
        Text(
            text = if (rarity.isPrismatic) "✦ ${rarity.label}" else rarity.label,
            fontSize = if (compact) 9.sp else 10.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White,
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

    val prismaticHue = rememberPrismaticHue()
    val displayName = catNickname.ifBlank { catName }
    val bondLevel = CutieKatProgression.bondLevelFromXp(affectionXp)
    val bondProgress = CutieKatProgression.bondProgressInLevel(affectionXp)
    val bondTitle = CutieKatProgression.bondTitleForLevel(bondLevel)
    val favoriteToy = remember(toyUsageCounts) {
        CutieKatProgression.favoriteToyFromCounts(toyUsageCounts)
    }

    val secretSummary = remember(discoveredSecrets) {
        SecretCatalog.progressSummary(discoveredSecrets)
    }
    val recentSecrets = remember(discoveredSecrets, discoveredSecretRecords) {
        SecretCatalog.recentlyDiscovered(discoveredSecrets, discoveredSecretRecords, limit = 5)
    }
    val filteredSecrets = remember(
        discoveredSecrets,
        discoveredSecretRecords,
        statusFilter,
        rarityFilter,
        categoryFilter
    ) {
        SecretCatalog.filterForJournal(
            discoveredIds = discoveredSecrets,
            records = discoveredSecretRecords,
            statusFilter = statusFilter,
            rarityFilter = rarityFilter,
            categoryFilter = categoryFilter
        )
    }

    val tabs = listOf("❤️ Bond", "👒 Wardrobe", "✨ Secrets", "🏷️ Album")

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .fillMaxHeight(0.88f)
                .clip(RoundedCornerShape(28.dp))
                .border(2.dp, GhibliGold.copy(alpha = 0.55f), RoundedCornerShape(28.dp)),
            shape = RoundedCornerShape(28.dp),
            color = GhibliWashi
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
                    Text(
                        text = "📖 $displayName's Journal",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = CatBrownText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFFFF8E1)
                    ) {
                        Text(
                            text = "🐾 $pawCoins",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            color = CatBrownText,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Tab Strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    tabs.forEachIndexed { idx, label ->
                        val active = selectedTab == idx
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .clickable {
                                    selectedTab = idx
                                    feedbackHint = null
                                },
                            shape = RoundedCornerShape(16.dp),
                            color = if (active) CatOrange else CatSurface
                        ) {
                            Text(
                                text = label,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (active) Color.White else CatBrownText,
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)
                            )
                        }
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
                                    text = "❤️ Bond Level $bondLevel • $bondTitle",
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
                                    text = "Total Affection: $affectionXp XP  •  Secrets: ${secretSummary.foundCount}/${secretSummary.totalCount}",
                                    fontSize = 11.sp,
                                    color = CatBrownText.copy(alpha = 0.72f),
                                    modifier = Modifier.padding(top = 3.dp)
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = GhibliMatchaSoft,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = "${sessionMood.emoji} Today's Mood: ${sessionMood.title}",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = CatBrownText
                                        )
                                        Text(
                                            text = sessionMood.hint,
                                            fontSize = 12.sp,
                                            color = CatBrownText.copy(alpha = 0.80f)
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = "✨ Daily Favorite Room: ${dailyFavoriteRoom.emoji} ${dailyFavoriteRoom.title}",
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.sp,
                                            color = GhibliMatcha
                                        )
                                        Text(
                                            text = if (favoriteToy != null) {
                                                "💛 Remembered Favorite Toy: ${favoriteToy.emoji} ${favoriteToy.title}"
                                            } else {
                                                "🧶 Play with toys so $displayName learns a favorite!"
                                            },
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
                                        label = { Text("Nickname for $catName", fontSize = 12.sp) },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Button(
                                        onClick = {
                                            onUpdateNickname(nicknameDraft)
                                            feedbackHint = if (nicknameDraft.isBlank()) {
                                                "Reset name back to $catName!"
                                            } else {
                                                "💕 $catName learned the nickname \"${nicknameDraft.trim()}\"!"
                                            }
                                            CatSoundEngine.playChirp()
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = CatOrange)
                                    ) {
                                        Text("Save", color = Color.White, fontWeight = FontWeight.Bold)
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable {
                                            onTriggerSpecialReaction(PetAction.LAP_NAP)
                                            onDismiss()
                                        },
                                    shape = RoundedCornerShape(16.dp),
                                    color = GhibliSakuraSoft
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "❤️ Invite $displayName for a Lap Nap",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                color = CatBrownText
                                            )
                                            Text(
                                                text = "A cozy Ghibli cuddle moment with soft purring",
                                                fontSize = 11.sp,
                                                color = CatBrownText.copy(alpha = 0.75f)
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
                                    text = "Collect & equip chic Japanese accessories on $displayName",
                                    fontSize = 12.sp,
                                    color = CatBrownText.copy(alpha = 0.8f),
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
                                                width = if (isEquipped) 2.dp else 0.dp,
                                                color = if (isEquipped) CatOrange else Color.Transparent,
                                                shape = RoundedCornerShape(16.dp)
                                            )
                                            .clickable {
                                                if (isUnlocked) {
                                                    feedbackHint = null
                                                    onSelectAccessory(acc)
                                                    CatSoundEngine.playSwitchClick()
                                                } else if (onUnlockItem(acc.id, acc.costCoins)) {
                                                    feedbackHint = "✨ Unlocked ${acc.title}!"
                                                    CatSoundEngine.playUnlockChime()
                                                    onSelectAccessory(acc)
                                                } else {
                                                    feedbackHint = "Need 🐾${acc.costCoins - pawCoins} more Paw Coins for ${acc.title}!"
                                                }
                                            },
                                        shape = RoundedCornerShape(16.dp),
                                        color = CatSurface
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(text = acc.emoji, fontSize = 24.sp)
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = acc.title,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 14.sp,
                                                    color = CatBrownText
                                                )
                                                Text(
                                                    text = acc.subtitle,
                                                    fontSize = 11.sp,
                                                    color = CatBrownText.copy(alpha = 0.75f)
                                                )
                                            }
                                            Text(
                                                text = when {
                                                    isEquipped -> "✓ Worn"
                                                    isUnlocked -> "Wear"
                                                    else -> "🔓 🐾${acc.costCoins}"
                                                },
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = CatOrangeDark
                                            )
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
                                            .border(1.5.dp, GhibliGold.copy(alpha = 0.45f), RoundedCornerShape(18.dp)),
                                        shape = RoundedCornerShape(18.dp),
                                        color = CatSurface
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "✨ Secrets Found: ${secretSummary.foundCount} / ${secretSummary.totalCount}",
                                                    fontSize = 14.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = CatBrownText
                                                )
                                                Surface(
                                                    shape = RoundedCornerShape(10.dp),
                                                    color = GhibliMatchaSoft
                                                ) {
                                                    Text(
                                                        text = "${secretSummary.completionPercent}%",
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
                                                trackColor = Color(0xFFEBE2D3),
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
                                                    text = "🔒 Remaining: ${secretSummary.remainingCount}",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = CatBrownText.copy(alpha = 0.78f)
                                                )
                                                Text(
                                                    text = "Explore & experiment to uncover!",
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    color = CatBrownText.copy(alpha = 0.65f)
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
                                                text = "🕒 Recently Discovered",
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
                                                                Text(text = secret.emoji, fontSize = 16.sp)
                                                                Spacer(modifier = Modifier.width(5.dp))
                                                                SecretRarityBadge(
                                                                    rarity = secret.rarity,
                                                                    prismaticHue = prismaticHue,
                                                                    compact = true
                                                                )
                                                            }
                                                            Spacer(modifier = Modifier.height(4.dp))
                                                            Text(
                                                                text = secret.title,
                                                                fontSize = 11.sp,
                                                                fontWeight = FontWeight.ExtraBold,
                                                                color = CatBrownText,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                            Text(
                                                                text = rec?.formattedDateTime ?: "Discovered",
                                                                fontSize = 9.sp,
                                                                color = CatBrownText.copy(alpha = 0.68f),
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
                                                Surface(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(12.dp))
                                                        .clickable {
                                                            statusFilter = sf
                                                            if (sf == SecretStatusFilter.UNDISCOVERED) {
                                                                rarityFilter = null
                                                                categoryFilter = null
                                                            }
                                                        },
                                                    shape = RoundedCornerShape(12.dp),
                                                    color = if (selected) CatOrange else CatSurface
                                                ) {
                                                    Text(
                                                        text = "${sf.label} ($count)",
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (selected) Color.White else CatBrownText,
                                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                                    )
                                                }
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
                                                    .clickable { rarityFilter = null },
                                                shape = RoundedCornerShape(10.dp),
                                                color = if (allRaritiesSelected) CatBrownText else CatCream
                                            ) {
                                                Text(
                                                    text = "All Tiers",
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (allRaritiesSelected) Color.White else CatBrownText,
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
                                                            rarityFilter = if (selected) null else tier
                                                            if (statusFilter == SecretStatusFilter.UNDISCOVERED) {
                                                                statusFilter = SecretStatusFilter.DISCOVERED
                                                            }
                                                        }
                                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                                ) {
                                                    Text(
                                                        text = "${tier.label} ($foundInTier)",
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = if (selected) Color.White else CatBrownText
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
                                            Surface(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .clickable { categoryFilter = null },
                                                shape = RoundedCornerShape(10.dp),
                                                color = if (allCatsSelected) CatBrownText else CatCream
                                            ) {
                                                Text(
                                                    text = "All Categories",
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (allCatsSelected) Color.White else CatBrownText,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }
                                            SecretCategory.entries.forEach { cat ->
                                                val foundInCat = secretSummary.discoveredByCategory[cat] ?: 0
                                                val selected = categoryFilter == cat
                                                Surface(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(10.dp))
                                                        .clickable {
                                                            categoryFilter = if (selected) null else cat
                                                            if (statusFilter == SecretStatusFilter.UNDISCOVERED) {
                                                                statusFilter = SecretStatusFilter.DISCOVERED
                                                            }
                                                        },
                                                    shape = RoundedCornerShape(10.dp),
                                                    color = if (selected) CatOrange else CatCream
                                                ) {
                                                    Text(
                                                        text = "${cat.emoji} ${cat.shortLabel} ($foundInCat)",
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (selected) Color.White else CatBrownText,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                    )
                                                }
                                            }
                                        }

                                        if (filteredSecrets.hiddenDueToSpoilerSafeFilter) {
                                            Text(
                                                text = "🔒 Filtering discovered secrets only — locked secrets never reveal their rarity or category.",
                                                fontSize = 10.sp,
                                                color = CatBrownText.copy(alpha = 0.70f),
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
                                            color = CatCream,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(16.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Text(text = "🔍", fontSize = 24.sp)
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(
                                                    text = "No discovered secrets match this filter yet!",
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 12.sp,
                                                    color = CatBrownText,
                                                    textAlign = TextAlign.Center
                                                )
                                                Text(
                                                    text = "Keep exploring rooms, weather, outfits, and playful combos to uncover more.",
                                                    fontSize = 11.sp,
                                                    color = CatBrownText.copy(alpha = 0.72f),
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
                                    text = "Collected Keepsakes: ${collectedStickers.size} / ${CollectibleSticker.entries.size}",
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
                                                modifier = Modifier.weight(1f),
                                                shape = RoundedCornerShape(16.dp),
                                                color = if (owned) sticker.tint.copy(alpha = 0.65f) else CatCream
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(8.dp),
                                                    horizontalAlignment = Alignment.CenterHorizontally
                                                ) {
                                                    Text(
                                                        text = if (owned) sticker.emoji else "🔒",
                                                        fontSize = 22.sp
                                                    )
                                                    Spacer(modifier = Modifier.height(3.dp))
                                                    Text(
                                                        text = if (owned) sticker.title else "???",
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
                                    text = "🌟 Special Animations Showcase",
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
                                                .clickable {
                                                    onTriggerSpecialReaction(action)
                                                    onDismiss()
                                                },
                                            shape = RoundedCornerShape(14.dp),
                                            color = GhibliSakuraSoft
                                        ) {
                                            Text(
                                                text = "${action.emoji} ${action.title}",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = CatBrownText,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = CatOrange),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Back to Room",
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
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
                        .background(Color.White.copy(alpha = 0.90f))
                        .border(2.dp, prismaticBrush(prismaticHue), CircleShape)
                } else {
                    Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.85f))
                        .border(1.5.dp, secret.rarity.badgeColor.copy(alpha = 0.65f), CircleShape)
                }
                Box(modifier = iconCircleMod, contentAlignment = Alignment.Center) {
                    Text(text = secret.emoji, fontSize = 22.sp)
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = secret.title,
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
                            text = "✓ Completed",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = GhibliMatcha
                        )
                        Text(
                            text = "•",
                            fontSize = 10.sp,
                            color = CatBrownText.copy(alpha = 0.45f)
                        )
                        Text(
                            text = "🗓️ ${record?.formattedDateTime ?: "Discovered"}",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = CatBrownText.copy(alpha = 0.72f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(7.dp))

            // Description
            Text(
                text = secret.description,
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
                        color = Color.White.copy(alpha = 0.78f)
                    ) {
                        Text(
                            text = "${category.emoji} ${category.shortLabel}",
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
                        color = Color(0xFFFFF3E0)
                    ) {
                        Text(
                            text = "⛓️ Chain Secret",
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
                color = Color.White.copy(alpha = 0.75f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Rewards Earned:",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = CatBrownText.copy(alpha = 0.70f)
                    )
                    val rewardSummary = buildString {
                        append("+${secret.rewardAffection}❤️  +${secret.rewardCoins}🐾")
                        secret.bonusRewardLabel?.let { append("  •  $it") }
                    }
                    Text(
                        text = rewardSummary,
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
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFFD6CEC0), RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFFF3EEE4)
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
                    text = "Undiscovered Secret",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = Color(0xFF6B6258)
                )
                Text(
                    text = "?",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = Color(0xFF8C8275)
                )
            }
            Text(
                text = "?",
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF9C9284)
            )
        }
    }
}

/**
 * Dramatic, rarity-scaled Discovery Presentation Overlay rendered immediately when a secret is discovered!
 * Plays increasingly impressive animations from Common (silver shimmer) up to Legendary (golden sunburst)
 * and Mythical (animated rainbow prismatic rays & starlight cascade).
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
    val headerLabel = when (secret.rarity) {
        SecretRarity.COMMON -> "✨ SECRET DISCOVERED ✨"
        SecretRarity.UNCOMMON -> "🌿 UNCOMMON SECRET 🌿"
        SecretRarity.RARE -> "💎 RARE SECRET DISCOVERED 💎"
        SecretRarity.EPIC -> "🌟 EPIC SECRET DISCOVERED 🌟"
        SecretRarity.LEGENDARY -> "★ LEGENDARY DISCOVERY ★"
        SecretRarity.MYTHICAL -> "✦ MYTHICAL DISCOVERY ✦"
    }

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
                    Text(text = secret.emoji, fontSize = 38.sp)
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
                    text = secret.title,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = CatBrownText,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Revealed Secret Description
                Text(
                    text = secret.description,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = CatBrownText.copy(alpha = 0.86f),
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
                                text = "${cat.emoji} ${cat.shortLabel}",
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
                            color = Color(0xFFFFF3E0)
                        ) {
                            Text(
                                text = "⛓️ Chain Secret",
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
                    color = Color(0xFFFFF8E1),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, GhibliGold.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Rewards Awarded",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = CatBrownText.copy(alpha = 0.70f)
                        )
                        Text(
                            text = "+${secret.rewardAffection}❤️ Affection   •   +${secret.rewardCoins}🐾 Paw Coins",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = CatBrownText
                        )
                        secret.bonusRewardLabel?.let { bonus ->
                            Text(
                                text = "🎁 Bonus: $bonus",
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
                    text = "📖 Saved permanently to Journal • ${discoveryTimeLabel ?: "Just now"}",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = GhibliMatcha,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onViewInJournal,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "📖 Secrets",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = CatBrownText
                        )
                    }
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (secret.rarity.isPrismatic) {
                                Color.hsv(prismaticHue, 0.72f, 0.86f)
                            } else {
                                secret.rarity.badgeColor
                            }
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = if (queuedRemainingCount > 0) "Next ($queuedRemainingCount) ▶" else "Awesome!",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

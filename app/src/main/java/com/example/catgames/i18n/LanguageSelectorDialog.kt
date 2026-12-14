package com.example.catgames.i18n

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.catgames.CatSoundEngine
import com.example.catgames.ui.components.AppIcons
import com.example.catgames.ui.components.ModernPrimaryButton
import com.example.catgames.ui.components.stripUiEmojis
import com.example.catgames.ui.theme.CatBrownText
import com.example.catgames.ui.theme.CatOrange
import com.example.catgames.ui.theme.CatOrangeDark
import com.example.catgames.ui.theme.CatSurface
import com.example.catgames.ui.theme.GhibliGold
import com.example.catgames.ui.theme.GhibliMatcha
import com.example.catgames.ui.theme.GhibliMatchaSoft
import com.example.catgames.ui.theme.GhibliWashi
import com.example.catgames.ui.theme.MutedSlateText
import com.example.catgames.ui.theme.ShellBorder
import com.example.catgames.ui.theme.SoftIndigoSurface
import com.example.catgames.ui.theme.StrongBorder
import com.example.catgames.ui.theme.WarmAmberSoft

/**
 * Reusable 2-column grid of all 18 supported languages with native script labels,
 * flags, English reference names, RTL indicator for Arabic, and live selection highlight.
 * Used both inside the first-launch picker and inside Settings & Studio -> Language tab.
 */
@Composable
fun LanguagePickerGrid(
    selectedLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    modifier: Modifier = Modifier,
    maxGridHeight: Dp = 360.dp
) {
    val strings = LocalStrings.current
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 200.dp, max = maxGridHeight),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(vertical = 2.dp)
    ) {
        items(AppLanguage.entries, key = { it.code }) { language ->
            val isSelected = language == selectedLanguage
            val cardColor by animateColorAsState(
                targetValue = if (isSelected) WarmAmberSoft else GhibliWashi,
                animationSpec = tween(140),
                label = "langCardBg"
            )
            val shape = RoundedCornerShape(16.dp)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .border(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) StrongBorder else ShellBorder,
                        shape = shape
                    )
                    .semantics {
                        contentDescription = "${language.nativeName} (${language.englishName})"
                        selected = isSelected
                    }
                    .clickable(role = Role.Button) {
                        CatSoundEngine.playSoftPop()
                        onSelectLanguage(language)
                    },
                shape = shape,
                color = cardColor,
                shadowElevation = if (isSelected) 3.dp else 1.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isSelected) CatOrange.copy(alpha = 0.16f) else SoftIndigoSurface
                    ) {
                        Text(
                            text = language.code.uppercase(),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isSelected) CatOrangeDark else CatBrownText,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = language.nativeName,
                            fontSize = 12.5.sp,
                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Bold,
                            color = CatBrownText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = language.englishName,
                                fontSize = 10.sp,
                                color = MutedSlateText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (language.isRtl) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = GhibliMatchaSoft
                                ) {
                                    Text(
                                        text = strings["onboarding.rtl_badge"],
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = GhibliMatcha,
                                        maxLines = 1,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                    )
                                }
                            }
                        }
                    }
                    if (isSelected) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(CatOrange),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = AppIcons.Check,
                                contentDescription = null,
                                tint = GhibliWashi,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * First-launch onboarding & Home Screen language chooser dialog.
 * English is pre-selected by default; tapping any language switches the entire UI immediately
 * so the player sees live translated text before confirming.
 */
@Composable
fun LanguageSelectionDialog(
    selectedLanguage: AppLanguage,
    isFirstLaunch: Boolean,
    onSelectLanguage: (AppLanguage) -> Unit,
    onConfirm: () -> Unit
) {
    val strings = LocalStrings.current
    val dialogShape = RoundedCornerShape(28.dp)

    Dialog(
        onDismissRequest = { if (!isFirstLaunch) onConfirm() },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = !isFirstLaunch,
            dismissOnClickOutside = !isFirstLaunch
        )
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .clip(dialogShape)
                .border(1.5.dp, ShellBorder, dialogShape),
            shape = dialogShape,
            color = CatSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(SoftIndigoSurface)
                        .border(1.5.dp, ShellBorder, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = AppIcons.Language,
                        contentDescription = null,
                        tint = CatOrangeDark,
                        modifier = Modifier.size(26.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = stripUiEmojis(
                        if (isFirstLaunch) {
                            strings["onboarding.welcome_title"]
                        } else {
                            strings["onboarding.settings_title"]
                        }
                    ),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = CatBrownText,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(5.dp))

                Text(
                    text = if (isFirstLaunch) {
                        strings["onboarding.welcome_subtitle"]
                    } else {
                        strings["onboarding.settings_subtitle"]
                    },
                    fontSize = 12.5.sp,
                    lineHeight = 17.sp,
                    color = MutedSlateText,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(12.dp))

                LanguagePickerGrid(
                    selectedLanguage = selectedLanguage,
                    onSelectLanguage = onSelectLanguage,
                    maxGridHeight = 380.dp
                )

                Spacer(modifier = Modifier.height(14.dp))

                ModernPrimaryButton(
                    text = stripUiEmojis(
                        if (isFirstLaunch) {
                            strings["common.continue"]
                        } else {
                            strings["common.close"]
                        }
                    ),
                    onClick = {
                        CatSoundEngine.playButtonTap()
                        onConfirm()
                    },
                    accentStart = CatOrange,
                    accentEnd = CatOrangeDark,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

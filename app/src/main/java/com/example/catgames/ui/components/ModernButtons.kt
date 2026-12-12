package com.example.catgames.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.catgames.ui.theme.CatBrownText
import com.example.catgames.ui.theme.CatCream
import com.example.catgames.ui.theme.CatOrange
import com.example.catgames.ui.theme.CatOrangeDark
import com.example.catgames.ui.theme.CatSurface
import com.example.catgames.ui.theme.GhibliGold
import com.example.catgames.ui.theme.GhibliWashi
import com.example.catgames.ui.theme.ShellBorder

private fun Color.blendWith(other: Color, ratio: Float): Color {
    val t = ratio.coerceIn(0f, 1f)
    return Color(
        red = red * (1f - t) + other.red * t,
        green = green * (1f - t) + other.green * t,
        blue = blue * (1f - t) + other.blue * t,
        alpha = alpha * (1f - t) + other.alpha * t
    )
}

/**
 * Modern primary CTA button with subtle warm gradient, spring press scale,
 * hover/focus/pressed/disabled states, Material 3 ripple, and clean accessibility.
 */
@Composable
fun ModernPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    accentStart: Color = CatOrange,
    accentEnd: Color = CatOrangeDark,
    contentColor: Color = Color.White,
    height: Dp = 46.dp,
    fontSize: TextUnit = 14.sp,
    shape: Shape = RoundedCornerShape(16.dp),
    contentPadding: PaddingValues = PaddingValues(horizontal = 18.dp, vertical = 10.dp)
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isHovered by interactionSource.collectIsHoveredAsState()
    val isFocused by interactionSource.collectIsFocusedAsState()

    val scale by animateFloatAsState(
        targetValue = when {
            !enabled -> 1f
            isPressed -> 0.96f
            isHovered -> 1.015f
            else -> 1f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "primaryBtnScale"
    )
    val elevation by animateDpAsState(
        targetValue = when {
            !enabled -> 0.dp
            isPressed -> 1.dp
            isHovered -> 6.dp
            else -> 4.dp
        },
        animationSpec = tween(140),
        label = "primaryBtnElevation"
    )
    val topColor by animateColorAsState(
        targetValue = when {
            !enabled -> Color(0xFFD5CBBF)
            isPressed -> accentStart.blendWith(Color.Black, 0.12f)
            isHovered -> accentStart.blendWith(Color.White, 0.10f)
            else -> accentStart
        },
        animationSpec = tween(130),
        label = "primaryTopColor"
    )
    val bottomColor by animateColorAsState(
        targetValue = when {
            !enabled -> Color(0xFFC5B9AC)
            isPressed -> accentEnd.blendWith(Color.Black, 0.12f)
            isHovered -> accentEnd.blendWith(Color.White, 0.06f)
            else -> accentEnd
        },
        animationSpec = tween(130),
        label = "primaryBottomColor"
    )
    val borderColor = when {
        isFocused -> CatBrownText
        enabled -> Color.White.copy(alpha = 0.28f)
        else -> Color.Transparent
    }

    Surface(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .defaultMinSize(minHeight = height)
            .clip(shape)
            .border(
                width = if (isFocused) 2.5.dp else 1.dp,
                color = borderColor,
                shape = shape
            )
            .semantics { contentDescription = text }
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = Color.White),
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            ),
        shape = shape,
        color = Color.Transparent,
        shadowElevation = elevation
    ) {
        Box(
            modifier = Modifier
                .background(Brush.verticalGradient(listOf(topColor, bottomColor)))
                .padding(contentPadding),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                fontSize = fontSize,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.2.sp,
                color = if (enabled) contentColor else CatBrownText.copy(alpha = 0.45f),
                textAlign = TextAlign.Center,
                maxLines = 2,
                lineHeight = (fontSize.value + 4f).sp,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Modern secondary/tonal button for complementary actions (e.g. Cancel, View in Journal, New Episode).
 */
@Composable
fun ModernSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = GhibliWashi,
    contentColor: Color = CatBrownText,
    borderColor: Color = ShellBorder,
    height: Dp = 44.dp,
    fontSize: TextUnit = 13.sp,
    shape: Shape = RoundedCornerShape(16.dp),
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 9.dp)
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isHovered by interactionSource.collectIsHoveredAsState()
    val isFocused by interactionSource.collectIsFocusedAsState()

    val scale by animateFloatAsState(
        targetValue = when {
            !enabled -> 1f
            isPressed -> 0.96f
            isHovered -> 1.015f
            else -> 1f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "secondaryBtnScale"
    )
    val bgColor by animateColorAsState(
        targetValue = when {
            !enabled -> containerColor.copy(alpha = 0.50f)
            isPressed -> containerColor.blendWith(CatOrange, 0.14f)
            isHovered -> containerColor.blendWith(Color.White, 0.25f)
            else -> containerColor
        },
        animationSpec = tween(130),
        label = "secondaryBg"
    )
    val elevation by animateDpAsState(
        targetValue = when {
            !enabled -> 0.dp
            isPressed -> 0.dp
            isHovered -> 3.dp
            else -> 1.5.dp
        },
        animationSpec = tween(130),
        label = "secondaryElev"
    )

    Surface(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .alpha(if (enabled) 1f else 0.48f)
            .defaultMinSize(minHeight = height)
            .clip(shape)
            .border(
                width = if (isFocused) 2.2.dp else 1.25.dp,
                color = if (isFocused) CatOrangeDark else borderColor,
                shape = shape
            )
            .semantics { contentDescription = text }
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = CatOrange),
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            ),
        shape = shape,
        color = bgColor,
        shadowElevation = elevation
    ) {
        Box(
            modifier = Modifier.padding(contentPadding),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                fontSize = fontSize,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.15.sp,
                color = contentColor,
                textAlign = TextAlign.Center,
                maxLines = 2,
                lineHeight = (fontSize.value + 4f).sp,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Modern squircle-pill top navigation icon button with label underneath (replaces legacy thick-bordered circles).
 */
@Composable
fun ModernTopNavButton(
    icon: ImageVector,
    label: String,
    containerColor: Color,
    accentBorderColor: Color = ShellBorder,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isActive: Boolean = false,
    iconTint: Color = CatBrownText
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isHovered by interactionSource.collectIsHoveredAsState()
    val isFocused by interactionSource.collectIsFocusedAsState()

    val scale by animateFloatAsState(
        targetValue = when {
            !enabled -> 1f
            isPressed -> 0.92f
            isHovered -> 1.04f
            else -> 1f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "topNavScale"
    )
    val bgColor by animateColorAsState(
        targetValue = when {
            !enabled -> containerColor.copy(alpha = 0.6f)
            isPressed -> containerColor.blendWith(CatOrange, 0.16f)
            isHovered -> containerColor.blendWith(Color.White, 0.22f)
            else -> containerColor
        },
        animationSpec = tween(130),
        label = "topNavBg"
    )
    val elevation by animateDpAsState(
        targetValue = when {
            !enabled -> 0.dp
            isPressed -> 1.dp
            isHovered -> 5.dp
            isActive -> 4.dp
            else -> 2.5.dp
        },
        animationSpec = tween(130),
        label = "topNavElev"
    )
    val shape = RoundedCornerShape(16.dp)

    Column(
        modifier = modifier
            .widthIn(min = 50.dp, max = 76.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .alpha(if (enabled) 1f else 0.45f),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            modifier = Modifier
                .size(44.dp)
                .clip(shape)
                .border(
                    width = when {
                        isFocused -> 2.2.dp
                        isActive -> 1.8.dp
                        else -> 1.1.dp
                    },
                    color = when {
                        isFocused -> CatOrangeDark
                        isActive -> CatOrange
                        else -> accentBorderColor
                    },
                    shape = shape
                )
                .semantics {
                    contentDescription = label
                    if (isActive) selected = true
                }
                .clickable(
                    interactionSource = interactionSource,
                    indication = ripple(color = CatOrange),
                    enabled = enabled,
                    role = Role.Button,
                    onClick = onClick
                ),
            shape = shape,
            color = bgColor,
            shadowElevation = elevation
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(21.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.1.sp,
            color = CatBrownText.copy(alpha = 0.90f),
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Modern horizontal pill button for top toolbars (Home Sound toggle, Cat TV top nav bar).
 */
@Composable
fun ModernTopPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = GhibliWashi,
    contentColor: Color = CatBrownText,
    borderColor: Color = ShellBorder,
    leadingIcon: ImageVector? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isHovered by interactionSource.collectIsHoveredAsState()
    val isFocused by interactionSource.collectIsFocusedAsState()

    val scale by animateFloatAsState(
        targetValue = when {
            !enabled -> 1f
            isPressed -> 0.95f
            isHovered -> 1.025f
            else -> 1f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "topPillScale"
    )
    val bgColor by animateColorAsState(
        targetValue = when {
            !enabled -> containerColor.copy(alpha = 0.6f)
            isPressed -> containerColor.blendWith(CatOrange, 0.14f)
            isHovered -> containerColor.blendWith(Color.White, 0.25f)
            else -> containerColor
        },
        animationSpec = tween(130),
        label = "topPillBg"
    )
    val elevation by animateDpAsState(
        targetValue = when {
            !enabled -> 0.dp
            isPressed -> 0.5.dp
            isHovered -> 4.dp
            else -> 2.dp
        },
        animationSpec = tween(130),
        label = "topPillElev"
    )
    val shape = RoundedCornerShape(16.dp)

    Surface(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .alpha(if (enabled) 1f else 0.45f)
            .defaultMinSize(minHeight = 38.dp)
            .clip(shape)
            .border(
                width = if (isFocused) 2.2.dp else 1.2.dp,
                color = if (isFocused) CatOrangeDark else borderColor,
                shape = shape
            )
            .semantics { contentDescription = text }
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = CatOrange),
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            ),
        shape = shape,
        color = bgColor,
        shadowElevation = elevation
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
            }
            Text(
                text = text,
                fontWeight = FontWeight.Bold,
                fontSize = 12.5.sp,
                letterSpacing = 0.15.sp,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Modern animated pill chip for tabs, channel selectors, and Journal filters.
 */
@Composable
fun ModernFilterChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    selectedContainerColor: Color = CatOrange,
    unselectedContainerColor: Color = GhibliWashi,
    selectedContentColor: Color = Color.White,
    unselectedContentColor: Color = CatBrownText,
    unselectedBorderColor: Color = CatBrownText.copy(alpha = 0.14f),
    fontSize: TextUnit = 12.sp,
    horizontalPadding: Dp = 13.dp,
    verticalPadding: Dp = 7.dp,
    leadingIcon: ImageVector? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isHovered by interactionSource.collectIsHoveredAsState()
    val isFocused by interactionSource.collectIsFocusedAsState()

    val scale by animateFloatAsState(
        targetValue = when {
            !enabled -> 1f
            isPressed -> 0.94f
            isHovered -> 1.02f
            else -> 1f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "chipScale"
    )
    val baseBg = if (selected) selectedContainerColor else unselectedContainerColor
    val bgColor by animateColorAsState(
        targetValue = when {
            !enabled -> baseBg.copy(alpha = 0.5f)
            isPressed -> baseBg.blendWith(if (selected) Color.Black else CatOrange, 0.12f)
            isHovered -> baseBg.blendWith(Color.White, 0.14f)
            else -> baseBg
        },
        animationSpec = tween(150),
        label = "chipBg"
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) selectedContentColor else unselectedContentColor,
        animationSpec = tween(150),
        label = "chipText"
    )
    val elevation by animateDpAsState(
        targetValue = when {
            !enabled -> 0.dp
            selected && !isPressed -> 3.dp
            isHovered -> 2.dp
            else -> 0.dp
        },
        animationSpec = tween(140),
        label = "chipElev"
    )
    val shape = RoundedCornerShape(14.dp)

    Surface(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .alpha(if (enabled) 1f else 0.45f)
            .clip(shape)
            .border(
                width = when {
                    isFocused -> 2.dp
                    selected -> 1.dp
                    else -> 1.dp
                },
                color = when {
                    isFocused -> CatBrownText
                    selected -> Color.White.copy(alpha = 0.25f)
                    else -> unselectedBorderColor
                },
                shape = shape
            )
            .semantics {
                contentDescription = text
                this.selected = selected
            }
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = if (selected) Color.White else CatOrange),
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            ),
        shape = shape,
        color = bgColor,
        shadowElevation = elevation
    ) {
        Row(
            modifier = Modifier.padding(horizontal = horizontalPadding, vertical = verticalPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = textColor,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
            }
            Text(
                text = text,
                fontSize = fontSize,
                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                letterSpacing = 0.1.sp,
                color = textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Modern Care Dock button shared identically by Pet Mode and Cat TV Mode.
 */
@Composable
fun ModernCareDockButton(
    icon: ImageVector,
    title: String,
    isSelected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isHovered by interactionSource.collectIsHoveredAsState()
    val isFocused by interactionSource.collectIsFocusedAsState()

    val scale by animateFloatAsState(
        targetValue = when {
            !enabled -> 1f
            isPressed -> 0.93f
            isHovered -> 1.03f
            else -> 1f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "careScale"
    )
    val bgColor by animateColorAsState(
        targetValue = when {
            isSelected -> CatOrange
            !enabled -> CatCream.copy(alpha = 0.72f)
            isPressed -> CatCream.blendWith(CatOrange, 0.14f)
            isHovered -> GhibliWashi
            else -> CatCream
        },
        animationSpec = tween(150),
        label = "careBg"
    )
    val elevation by animateDpAsState(
        targetValue = when {
            isSelected -> 4.dp
            !enabled -> 0.dp
            isPressed -> 0.dp
            isHovered -> 3.dp
            else -> 1.5.dp
        },
        animationSpec = tween(140),
        label = "careElev"
    )
    val shape = RoundedCornerShape(16.dp)

    Surface(
        modifier = modifier
            .defaultMinSize(minHeight = 60.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .alpha(if (enabled || isSelected) 1f else 0.45f)
            .clip(shape)
            .border(
                width = when {
                    isFocused -> 2.dp
                    isSelected -> 1.5.dp
                    else -> 1.dp
                },
                color = when {
                    isFocused -> CatBrownText
                    isSelected -> CatOrangeDark
                    else -> ShellBorder
                },
                shape = shape
            )
            .semantics {
                contentDescription = title
                selected = isSelected
            }
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = if (isSelected) Color.White else CatOrange),
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            ),
        shape = shape,
        color = bgColor,
        shadowElevation = elevation
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isSelected) Color.White else CatBrownText,
                modifier = Modifier.size(21.dp)
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = title,
                fontSize = 9.5.sp,
                lineHeight = 11.sp,
                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Bold,
                letterSpacing = 0.1.sp,
                color = if (isSelected) Color.White else CatBrownText,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Modern elevated feature-card button for Home Screen mode selection.
 */
@Composable
fun ModernModeCardButton(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isHovered by interactionSource.collectIsHoveredAsState()
    val isFocused by interactionSource.collectIsFocusedAsState()

    val scale by animateFloatAsState(
        targetValue = when {
            isPressed -> 0.975f
            isHovered -> 1.015f
            else -> 1f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "modeCardScale"
    )
    val bgColor by animateColorAsState(
        targetValue = when {
            isPressed -> GhibliWashi.blendWith(accentColor, 0.08f)
            isHovered -> Color.White
            else -> GhibliWashi
        },
        animationSpec = tween(140),
        label = "modeCardBg"
    )
    val elevation by animateDpAsState(
        targetValue = when {
            isPressed -> 1.5.dp
            isHovered -> 7.dp
            else -> 4.dp
        },
        animationSpec = tween(140),
        label = "modeCardElev"
    )
    val shape = RoundedCornerShape(24.dp)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .border(
                width = if (isFocused) 2.5.dp else 1.2.dp,
                color = if (isFocused) accentColor else ShellBorder,
                shape = shape
            )
            .semantics { contentDescription = title }
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = accentColor),
                role = Role.Button,
                onClick = onClick
            ),
        shape = shape,
        color = bgColor,
        shadowElevation = elevation
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                accentColor.copy(alpha = 0.18f),
                                accentColor.copy(alpha = 0.08f)
                            )
                        )
                    )
                    .border(1.dp, accentColor.copy(alpha = 0.24f), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = CatBrownText,
                    letterSpacing = 0.1.sp
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = subtitle,
                    fontSize = 12.5.sp,
                    lineHeight = 17.sp,
                    color = CatBrownText.copy(alpha = 0.74f)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isRtl) AppIcons.ChevronLeft else AppIcons.ChevronRight,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

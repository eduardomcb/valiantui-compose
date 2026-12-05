package io.github.eduardomcb.valiantui.components.button

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.eduardomcb.valiantui.interaction.pointerCursor
import io.github.eduardomcb.valiantui.interaction.pressScale
import io.github.eduardomcb.valiantui.theme.ValiantRadius
import io.github.eduardomcb.valiantui.theme.ValiantTheme

/** Visual variants for [ToggleButton]. */
enum class ToggleButtonVariant {
    Default,
    Ghost
}

/**
 * Toggle button dimensions from HeroUI v3.
 *
 * The button remains pill-shaped at every size. Icon-only buttons use the
 * corresponding height as their width.
 */
enum class ToggleButtonSize(
    val height: Dp,
    val horizontalPadding: Dp,
    val gap: Dp
) {
    Sm(height = 36.dp, horizontalPadding = 12.dp, gap = 8.dp),
    Md(height = 40.dp, horizontalPadding = 16.dp, gap = 8.dp),
    Lg(height = 44.dp, horizontalPadding = 20.dp, gap = 12.dp)
}

private data class ToggleButtonStyle(
    val background: Color,
    val content: Color
)

@Composable
private fun rememberToggleButtonStyle(
    variant: ToggleButtonVariant,
    isSelected: Boolean,
    isHovered: Boolean,
    isPressed: Boolean
): ToggleButtonStyle {
    val colors = ValiantTheme.colors
    val defaultBackground = colors.default.color
    val defaultHover = colors.default.color.copy(alpha = 0.82f)
    val selectedBackground = colors.accent.color.copy(alpha = 0.16f)
    val selectedHover = colors.accent.color.copy(alpha = 0.24f)

    return when {
        isSelected -> ToggleButtonStyle(
            background = if (isHovered || isPressed) selectedHover else selectedBackground,
            content = colors.accent.color
        )
        variant == ToggleButtonVariant.Ghost -> ToggleButtonStyle(
            background = if (isHovered || isPressed) defaultBackground else Color.Transparent,
            content = colors.foreground
        )
        else -> ToggleButtonStyle(
            background = if (isHovered || isPressed) defaultHover else defaultBackground,
            content = colors.foreground
        )
    }
}

/**
 * An interactive selected/unselected control styled after HeroUI v3.
 *
 * Pass [isSelected] for controlled state, or leave it null and use
 * [defaultSelected] for local state. [onChange] is invoked for both modes.
 */
@Composable
fun ToggleButton(
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier,
    variant: ToggleButtonVariant = ToggleButtonVariant.Default,
    size: ToggleButtonSize = ToggleButtonSize.Md,
    isIconOnly: Boolean = false,
    fullWidth: Boolean = false,
    isSelected: Boolean? = null,
    defaultSelected: Boolean = false,
    isDisabled: Boolean = false,
    onChange: ((Boolean) -> Unit)? = null,
    onPress: (() -> Unit)? = null,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    customShape: Shape? = null,
    suppressPressScale: Boolean = false,
    content: @Composable RowScope.() -> Unit
) {
    var localSelected by remember { mutableStateOf(defaultSelected) }
    val selectedState = isSelected ?: localSelected
    val isHovered by interactionSource.collectIsHoveredAsState()
    val isPressed by interactionSource.collectIsPressedAsState()
    val style = rememberToggleButtonStyle(
        variant = variant,
        isSelected = selectedState,
        isHovered = isHovered,
        isPressed = isPressed
    )
    val animatedBackground by animateColorAsState(
        targetValue = style.background,
        animationSpec = tween(150),
        label = "toggleButtonBackground"
    )
    val animatedContent by animateColorAsState(
        targetValue = style.content,
        animationSpec = tween(150),
        label = "toggleButtonContent"
    )
    val isClickable = !isDisabled
    val shape = customShape ?: ValiantRadius.Full.toShape()
    val textStyle = when (size) {
        ToggleButtonSize.Sm -> ValiantTheme.typography.small.copy(fontWeight = FontWeight.Medium)
        ToggleButtonSize.Md -> ValiantTheme.typography.small.copy(fontWeight = FontWeight.Medium)
        ToggleButtonSize.Lg -> ValiantTheme.typography.medium.copy(fontWeight = FontWeight.Medium)
    }
    val buttonModifier = modifier
        .semantics {
            role = Role.Button
            selected = selectedState
        }
        .then(
            if (suppressPressScale) Modifier else Modifier.pressScale(
                interactionSource = interactionSource,
                enabled = isClickable
            )
        )
        .pointerCursor(enabled = isClickable)
        .then(if (fullWidth) Modifier.fillMaxWidth() else Modifier)
        .then(
            if (isIconOnly) {
                Modifier.size(size.height)
            } else {
                Modifier
                    .height(size.height)
                    .defaultMinSize(minWidth = 0.dp)
            }
        )
        .clip(shape)
        .drawBehind { drawRect(animatedBackground) }
        .clickable(
            interactionSource = interactionSource,
            indication = null,
            enabled = isClickable,
            onClick = {
                val nextSelected = !selectedState
                if (isSelected == null) localSelected = nextSelected
                onChange?.invoke(nextSelected)
                onPress?.invoke()
                onClick()
            }
        )
        .alpha(if (isDisabled) 0.5f else 1f)

    val horizontalPadding = if (isIconOnly) 0.dp else size.horizontalPadding
    Box(
        modifier = buttonModifier.padding(horizontal = horizontalPadding),
        contentAlignment = Alignment.Center
    ) {
        CompositionLocalProvider(
            LocalContentColor provides animatedContent,
            LocalTextStyle provides textStyle
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(
                    if (isIconOnly) 0.dp else size.gap,
                    Alignment.CenterHorizontally
                ),
                verticalAlignment = Alignment.CenterVertically,
                content = content
            )
        }
    }
}

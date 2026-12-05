package io.github.eduardomcb.valiantui.components.button

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.LocalContentColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import io.github.eduardomcb.valiantui.theme.ValiantRadius

/**
 * Default "X" icon used by [CloseButton] when no custom content is provided.
 *
 * The icon is drawn with two rounded strokes, matching the HeroUI v3
 * `CloseIcon` (size-4, i.e. 16dp).
 */
@Composable
fun CloseIcon(
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified
) {
    val iconColor = if (color == Color.Unspecified) LocalContentColor.current else color
    Canvas(modifier = modifier.size(16.dp)) {
        drawLine(
            color = iconColor,
            start = Offset(4f, 4f),
            end = Offset(12f, 12f),
            strokeWidth = 1.5f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = iconColor,
            start = Offset(12f, 4f),
            end = Offset(4f, 12f),
            strokeWidth = 1.5f,
            cap = StrokeCap.Round
        )
    }
}

/**
 * Visual variants for [CloseButton], mirroring the HeroUI v3 close button variants.
 */
enum class CloseButtonVariant {
    Default,
    Ghost,
    Flat,
    Light
}

private fun CloseButtonVariant.toButtonVariant(): ButtonVariant = when (this) {
    CloseButtonVariant.Default -> ButtonVariant.Tertiary
    CloseButtonVariant.Ghost -> ButtonVariant.Ghost
    CloseButtonVariant.Flat -> ButtonVariant.Outline
    CloseButtonVariant.Light -> ButtonVariant.Secondary
}

/**
 * CloseButton component for closing dialogs, modals, or dismissing content.
 *
 * Matches the HeroUI v3 close button specification: a square (h-6 w-6),
 * rounded-xl, with the default background and an "X" icon (size-4).
 *
 * @param onClick Handler called when the button is pressed.
 * @param modifier Modifier applied to the button.
 * @param variant Visual variant of the button ([CloseButtonVariant.Default] uses the HeroUI default background, [CloseButtonVariant.Ghost] is transparent with hover feedback, [CloseButtonVariant.Flat] is flat with a border, and [CloseButtonVariant.Light] uses the default background with an accent-colored icon).
 * @param size Internal button sizing used for typography; the close button remains a fixed 24dp square.
 * @param radius Border radius of the button.
 * @param isDisabled Whether the button is disabled.
 * @param interactionSource The interaction source for press/hover handling.
 * @param content Custom content to display. If null, displays [CloseIcon].
 */
@Composable
fun CloseButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: CloseButtonVariant = CloseButtonVariant.Default,
    size: ButtonSize = ButtonSize.Md,
    radius: ValiantRadius = ValiantRadius.Md,
    isDisabled: Boolean = false,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    content: (@Composable RowScope.() -> Unit)? = null
) {
    Button(
        onClick = onClick,
        variant = variant.toButtonVariant(),
        size = size,
        radius = radius,
        isDisabled = isDisabled,
        isIconOnly = true,
        modifier = modifier.size(24.dp),
        interactionSource = interactionSource,
        content = {
            if (content != null) {
                content()
            } else {
                CloseIcon()
            }
        }
    )
}

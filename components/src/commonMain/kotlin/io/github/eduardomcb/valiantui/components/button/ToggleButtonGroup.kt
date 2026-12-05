package io.github.eduardomcb.valiantui.components.button

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import io.github.eduardomcb.valiantui.theme.ValiantRadius
import io.github.eduardomcb.valiantui.theme.ValiantTheme

/** Selection behavior for [ToggleButtonGroup]. */
enum class ToggleButtonGroupSelectionMode {
    Single,
    Multiple
}

/** Layout direction for [ToggleButtonGroup]. */
enum class ToggleButtonGroupOrientation {
    Horizontal,
    Vertical
}

private data class ToggleButtonGroupContext(
    val isDetached: Boolean,
    val isFirst: Boolean,
    val onSeparatorUsed: () -> Unit
)

private val LocalToggleButtonGroupContext = compositionLocalOf<ToggleButtonGroupContext?> { null }

internal data class ToggleButtonChild(
    val render: @Composable (Modifier, Shape, ToggleButtonGroupOrientation, Boolean) -> Unit
)

/**
 * Scope used to declare buttons in a [ToggleButtonGroup].
 * Each button must have a unique [id] within its group.
 */
class ToggleButtonGroupScope internal constructor(
    private val selectedKeys: Set<String>,
    private val isDisabled: Boolean,
    private val groupSize: ToggleButtonSize,
    private val groupFullWidth: Boolean,
    private val onToggle: (String) -> Unit,
    private val children: MutableList<ToggleButtonChild>
) {
    /**
     * Adds a ToggleButton to the group. The button receives the group's size,
     * disabled state, selection state, and attached/detached shape.
     */
    @Composable
    fun ToggleButton(
        id: String,
        modifier: Modifier = Modifier,
        variant: ToggleButtonVariant = ToggleButtonVariant.Default,
        size: ToggleButtonSize = groupSize,
        isIconOnly: Boolean = false,
        fullWidth: Boolean = groupFullWidth,
        isSelected: Boolean? = null,
        defaultSelected: Boolean = false,
        isDisabled: Boolean = this.isDisabled,
        onChange: ((Boolean) -> Unit)? = null,
        onPress: (() -> Unit)? = null,
        onClick: () -> Unit = {},
        content: @Composable RowScope.() -> Unit
    ) {
        val groupSelected = selectedKeys.contains(id)
        val childIndex = children.size
        var hasSeparator by remember { mutableStateOf(false) }
        val dividerColor = ValiantTheme.colors.foreground.copy(alpha = 0.15f)

        children += ToggleButtonChild { renderModifier, shape, childOrientation, childDetached ->
            val separatorModifier = if (hasSeparator && !childDetached) {
                Modifier.groupSeparator(childOrientation, dividerColor)
            } else {
                Modifier
            }

            CompositionLocalProvider(
                LocalToggleButtonGroupContext provides ToggleButtonGroupContext(
                    isDetached = childDetached,
                    isFirst = childIndex == 0,
                    onSeparatorUsed = { hasSeparator = true }
                )
            ) {
                ToggleButton(
                    onClick = {
                        onToggle(id)
                        onClick()
                    },
                    modifier = modifier.then(renderModifier).then(separatorModifier),
                    variant = variant,
                    size = size,
                    isIconOnly = isIconOnly,
                    fullWidth = groupFullWidth || fullWidth,
                    isSelected = isSelected ?: groupSelected,
                    defaultSelected = defaultSelected,
                    isDisabled = isDisabled,
                    onChange = onChange,
                    onPress = onPress,
                    customShape = shape,
                    suppressPressScale = true,
                    content = content
                )
            }
        }
    }
}

/**
 * Separator used inside a ToggleButton, matching `ToggleButtonGroup.Separator`
 * from HeroUI v3. Place it in every button after the first one. It is hidden
 * automatically when the group is detached and ignored in the first button.
 *
 * The divider is drawn by the owning ToggleButton at its leading edge. This
 * keeps it out of the content Row, so it never consumes padding or changes a
 * vertical button's width.
 */
object ToggleButtonGroup {
    @Composable
    fun Separator(modifier: Modifier = Modifier) {
        val context = LocalToggleButtonGroupContext.current
        if (context == null || context.isFirst || context.isDetached) return

        SideEffect(context.onSeparatorUsed)
        // Kept as a compound child to mirror HeroUI's API. The owner paints
        // the divider, so this composable has no layout footprint.
        Box(modifier = modifier)
    }
}

private fun Modifier.groupSeparator(
    orientation: ToggleButtonGroupOrientation,
    color: Color
): Modifier = drawWithContent {
    drawContent()

    val thickness = 1.dp.toPx()
    when (orientation) {
        ToggleButtonGroupOrientation.Horizontal -> drawRect(
            color = color,
            topLeft = Offset(0f, size.height * 0.25f),
            size = Size(thickness, size.height * 0.5f)
        )
        ToggleButtonGroupOrientation.Vertical -> drawRect(
            color = color,
            topLeft = Offset(size.width * 0.25f, 0f),
            size = Size(size.width * 0.5f, thickness)
        )
    }
}

private fun attachedShape(
    orientation: ToggleButtonGroupOrientation,
    index: Int,
    count: Int
): Shape {
    if (count == 1) return ValiantRadius.Full.toShape()

    return when (orientation) {
        ToggleButtonGroupOrientation.Horizontal -> when (index) {
            0 -> ValiantRadius.Full.toShape(topEnd = false, bottomEnd = false)
            count - 1 -> ValiantRadius.Full.toShape(topStart = false, bottomStart = false)
            else -> ValiantRadius.Full.toShape(
                topStart = false,
                topEnd = false,
                bottomEnd = false,
                bottomStart = false
            )
        }
        ToggleButtonGroupOrientation.Vertical -> when (index) {
            0 -> ValiantRadius.Full.toShape(bottomEnd = false, bottomStart = false)
            count - 1 -> ValiantRadius.Full.toShape(topStart = false, topEnd = false)
            else -> ValiantRadius.Full.toShape(
                topStart = false,
                topEnd = false,
                bottomEnd = false,
                bottomStart = false
            )
        }
    }
}

/**
 * Groups ToggleButtons into one connected control, matching HeroUI v3.
 *
 * Attached groups have one continuous pill shape, square inner edges, zero
 * spacing, and optional separators supplied as children of ToggleButtons.
 * Detached groups restore a pill shape to every button and use a small gap.
 */
@Composable
fun ToggleButtonGroup(
    modifier: Modifier = Modifier,
    selectionMode: ToggleButtonGroupSelectionMode = ToggleButtonGroupSelectionMode.Single,
    selectedKeys: Set<String>? = null,
    defaultSelectedKeys: Set<String> = emptySet(),
    onSelectionChange: ((Set<String>) -> Unit)? = null,
    disallowEmptySelection: Boolean = false,
    orientation: ToggleButtonGroupOrientation = ToggleButtonGroupOrientation.Horizontal,
    size: ToggleButtonSize = ToggleButtonSize.Md,
    isDetached: Boolean = false,
    fullWidth: Boolean = false,
    isDisabled: Boolean = false,
    content: @Composable ToggleButtonGroupScope.() -> Unit
) {
    var internalSelectedKeys by remember { mutableStateOf(defaultSelectedKeys) }
    val currentSelectedKeys = selectedKeys ?: internalSelectedKeys
    val children = mutableListOf<ToggleButtonChild>()

    fun toggle(id: String) {
        val next = when (selectionMode) {
            ToggleButtonGroupSelectionMode.Single -> {
                if (currentSelectedKeys.contains(id)) {
                    if (disallowEmptySelection) currentSelectedKeys else emptySet()
                } else {
                    setOf(id)
                }
            }
            ToggleButtonGroupSelectionMode.Multiple -> {
                if (currentSelectedKeys.contains(id)) {
                    if (disallowEmptySelection && currentSelectedKeys.size == 1) {
                        currentSelectedKeys
                    } else {
                        currentSelectedKeys - id
                    }
                } else {
                    currentSelectedKeys + id
                }
            }
        }

        if (next != currentSelectedKeys) {
            if (selectedKeys == null) internalSelectedKeys = next
            onSelectionChange?.invoke(next)
        }
    }

    val scope = ToggleButtonGroupScope(
        selectedKeys = currentSelectedKeys,
        isDisabled = isDisabled,
        groupSize = size,
        groupFullWidth = fullWidth,
        onToggle = ::toggle,
        children = children
    )
    scope.content()

    val groupModifier = modifier.then(if (fullWidth) Modifier.fillMaxWidth() else Modifier)
    val count = children.size

    when (orientation) {
        ToggleButtonGroupOrientation.Horizontal -> {
            Row(
                modifier = groupModifier,
                horizontalArrangement = Arrangement.spacedBy(if (isDetached) 4.dp else 0.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                children.forEachIndexed { index, child ->
                    val childShape = if (isDetached) {
                        ValiantRadius.Full.toShape()
                    } else {
                        attachedShape(orientation, index, count)
                    }
                    val childModifier = if (fullWidth) Modifier.weight(1f) else Modifier
                    child.render(childModifier, childShape, orientation, isDetached)
                }
            }
        }
        ToggleButtonGroupOrientation.Vertical -> {
            Column(
                modifier = groupModifier,
                verticalArrangement = Arrangement.spacedBy(if (isDetached) 4.dp else 0.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                children.forEachIndexed { index, child ->
                    val childShape = if (isDetached) {
                        ValiantRadius.Full.toShape()
                    } else {
                        attachedShape(orientation, index, count)
                    }
                    child.render(Modifier, childShape, orientation, isDetached)
                }
            }
        }
    }
}

package io.github.eduardomcb.valiantui.catalog.preview.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import io.github.eduardomcb.valiantui.catalog.icons.GearIcon
import io.github.eduardomcb.valiantui.catalog.preview.ComponentEntry
import io.github.eduardomcb.valiantui.catalog.preview.ComponentExample
import io.github.eduardomcb.valiantui.components.button.ToggleButton
import io.github.eduardomcb.valiantui.components.button.ToggleButtonSize
import io.github.eduardomcb.valiantui.components.button.ToggleButtonVariant

val ToggleButtonEntry = ComponentEntry(
    id = "toggle-button",
    name = "ToggleButton",
    examples = listOf(
        ComponentExample(
            id = "variants",
            title = "Variants"
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ToggleButton(onClick = {}) { Text("Default") }
                ToggleButton(
                    onClick = {},
                    variant = ToggleButtonVariant.Ghost
                ) { Text("Ghost") }
            }
        },
        ComponentExample(
            id = "selected",
            title = "Selected State"
        ) {
            var isSelected by remember { mutableStateOf(false) }
            ToggleButton(
                onClick = {},
                isSelected = isSelected,
                onChange = { isSelected = it }
            ) {
                Text(if (isSelected) "Selected" else "Select me")
            }
        },
        ComponentExample(
            id = "sizes",
            title = "Sizes"
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ToggleButton(onClick = {}, size = ToggleButtonSize.Sm) { Text("Small") }
                ToggleButton(onClick = {}, size = ToggleButtonSize.Md) { Text("Medium") }
                ToggleButton(onClick = {}, size = ToggleButtonSize.Lg) { Text("Large") }
            }
        },
        ComponentExample(
            id = "icon-only",
            title = "Icon Only"
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ToggleButton(onClick = {}, isIconOnly = true) { GearIcon() }
                ToggleButton(
                    onClick = {},
                    variant = ToggleButtonVariant.Ghost,
                    isIconOnly = true
                ) { GearIcon() }
            }
        },
        ComponentExample(
            id = "disabled",
            title = "Disabled"
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ToggleButton(onClick = {}, isDisabled = true) { Text("Disabled") }
                ToggleButton(
                    onClick = {},
                    isSelected = true,
                    isDisabled = true
                ) { Text("Selected") }
            }
        },
        ComponentExample(
            id = "full-width",
            title = "Full Width"
        ) {
            Column {
                ToggleButton(onClick = {}, fullWidth = true) { Text("Full width toggle") }
            }
        }
    )
)

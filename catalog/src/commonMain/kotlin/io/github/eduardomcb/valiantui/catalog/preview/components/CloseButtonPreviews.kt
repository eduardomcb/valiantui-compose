package io.github.eduardomcb.valiantui.catalog.preview.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import io.github.eduardomcb.valiantui.catalog.icons.GearIcon
import io.github.eduardomcb.valiantui.catalog.preview.ComponentEntry
import io.github.eduardomcb.valiantui.catalog.preview.ComponentExample
import io.github.eduardomcb.valiantui.components.button.CloseButton
import io.github.eduardomcb.valiantui.components.button.CloseButtonVariant

val CloseButtonEntry = ComponentEntry(
    id = "close-button",
    name = "CloseButton",
    examples = listOf(
        ComponentExample(
            id = "default",
            title = "Default"
        ) {
            CloseButton(onClick = { println("Close pressed") })
        },
        ComponentExample(
            id = "variants",
            title = "Variants"
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CloseButton(onClick = {}, variant = CloseButtonVariant.Default)
                CloseButton(onClick = {}, variant = CloseButtonVariant.Ghost)
                CloseButton(onClick = {}, variant = CloseButtonVariant.Flat)
                CloseButton(onClick = {}, variant = CloseButtonVariant.Light)
            }
        },
        ComponentExample(
            id = "custom-icon",
            title = "With Custom Icon"
        ) {
            CloseButton(onClick = {}) {
                GearIcon()
            }
        },
        ComponentExample(
            id = "disabled",
            title = "Disabled"
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("The close button can be disabled while a close operation is pending.")
                CloseButton(onClick = {}, isDisabled = true)
            }
        }
    )
)

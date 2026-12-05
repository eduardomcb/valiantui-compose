package io.github.eduardomcb.valiantui.catalog.preview.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import io.github.eduardomcb.valiantui.catalog.preview.ComponentEntry
import io.github.eduardomcb.valiantui.catalog.preview.ComponentExample
import io.github.eduardomcb.valiantui.components.button.ToggleButtonGroup
import io.github.eduardomcb.valiantui.components.button.ToggleButtonGroupOrientation
import io.github.eduardomcb.valiantui.components.button.ToggleButtonGroupSelectionMode
import io.github.eduardomcb.valiantui.components.button.ToggleButtonSize

val ToggleButtonGroupEntry = ComponentEntry(
    id = "toggle-button-group",
    name = "ToggleButtonGroup",
    examples = listOf(
        ComponentExample(
            id = "single",
            title = "Single Selection"
        ) {
            ToggleButtonGroup(
                defaultSelectedKeys = setOf("day"),
                disallowEmptySelection = true
            ) {
                ToggleButton(id = "day") { Text("Day") }
                ToggleButton(id = "week") {
                    ToggleButtonGroup.Separator()
                    Text("Week")
                }
                ToggleButton(id = "month") {
                    ToggleButtonGroup.Separator()
                    Text("Month")
                }
            }
        },
        ComponentExample(
            id = "multiple",
            title = "Multiple Selection"
        ) {
            ToggleButtonGroup(
                selectionMode = ToggleButtonGroupSelectionMode.Multiple,
                defaultSelectedKeys = setOf("bold")
            ) {
                ToggleButton(id = "bold") { Text("Bold") }
                ToggleButton(id = "italic") {
                    ToggleButtonGroup.Separator()
                    Text("Italic")
                }
                ToggleButton(id = "underline") {
                    ToggleButtonGroup.Separator()
                    Text("Underline")
                }
            }
        },
        ComponentExample(
            id = "orientation",
            title = "Orientation"
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                ToggleButtonGroup(
                    orientation = ToggleButtonGroupOrientation.Vertical,
                    defaultSelectedKeys = setOf("one")
                ) {
                    ToggleButton(id = "one") { Text("One") }
                    ToggleButton(id = "two") {
                        ToggleButtonGroup.Separator()
                        Text("Two")
                    }
                    ToggleButton(id = "three") {
                        ToggleButtonGroup.Separator()
                        Text("Three")
                    }
                }
                ToggleButtonGroup(
                    isDetached = true,
                    size = ToggleButtonSize.Sm
                ) {
                    ToggleButton(id = "left") { Text("Left") }
                    ToggleButton(id = "right") { Text("Right") }
                }
            }
        },
        ComponentExample(
            id = "controlled",
            title = "Controlled"
        ) {
            var selectedKeys by remember { mutableStateOf(setOf("first")) }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ToggleButtonGroup(
                    selectedKeys = selectedKeys,
                    onSelectionChange = { selectedKeys = it }
                ) {
                    ToggleButton(id = "first") { Text("First") }
                    ToggleButton(id = "second") {
                        ToggleButtonGroup.Separator()
                        Text("Second")
                    }
                }
                Text("Selected: ${selectedKeys.firstOrNull() ?: "none"}")
            }
        }
    )
)

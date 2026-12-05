package io.github.eduardomcb.valiantui.components.button

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import io.github.eduardomcb.valiantui.theme.ValiantTheme
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class ToggleButtonGroupTest {

    @Test
    fun toggleButtonGroup_singleSelectionReplacesCurrentSelection() = runComposeUiTest {
        var selectedKeys by mutableStateOf(setOf("day"))

        setContent {
            ValiantTheme {
                ToggleButtonGroup(
                    selectedKeys = selectedKeys,
                    disallowEmptySelection = true,
                    onSelectionChange = { selectedKeys = it }
                ) {
                    ToggleButton(id = "day") { Text("Day") }
                    ToggleButton(id = "week") {
                        ToggleButtonGroup.Separator()
                        Text("Week")
                    }
                }
            }
        }

        onNodeWithText("Week").performClick()

        assertEquals(setOf("week"), selectedKeys)
    }

    @Test
    fun toggleButtonGroup_multipleSelectionTogglesEachButtonIndependently() = runComposeUiTest {
        var selectedKeys by mutableStateOf(setOf("bold"))

        setContent {
            ValiantTheme {
                ToggleButtonGroup(
                    selectedKeys = selectedKeys,
                    selectionMode = ToggleButtonGroupSelectionMode.Multiple,
                    onSelectionChange = { selectedKeys = it }
                ) {
                    ToggleButton(id = "bold") { Text("Bold") }
                    ToggleButton(id = "italic") {
                        ToggleButtonGroup.Separator()
                        Text("Italic")
                    }
                }
            }
        }

        onNodeWithText("Italic").performClick()
        assertEquals(setOf("bold", "italic"), selectedKeys)

        onNodeWithText("Bold").performClick()
        assertEquals(setOf("italic"), selectedKeys)
    }

    @Test
    fun toggleButtonGroup_groupDisabledDisablesChildren() = runComposeUiTest {
        setContent {
            ValiantTheme {
                ToggleButtonGroup(isDisabled = true) {
                    ToggleButton(id = "disabled") { Text("Disabled toggle") }
                }
            }
        }

        onNodeWithText("Disabled toggle").assertIsNotEnabled()
    }

    @Test
    fun toggleButtonGroup_fullWidthStretchesTheGroupAndItsButtons() = runComposeUiTest {
        val containerWidth = 320.dp

        setContent {
            ValiantTheme {
                Box(modifier = Modifier.width(containerWidth)) {
                    ToggleButtonGroup(
                        modifier = Modifier.testTag("full_width_group"),
                        fullWidth = true
                    ) {
                        ToggleButton(
                            id = "left",
                            modifier = Modifier.testTag("left_toggle")
                        ) { Text("Left") }
                        ToggleButton(
                            id = "right",
                            modifier = Modifier.testTag("right_toggle")
                        ) { Text("Right") }
                    }
                }
            }
        }

        onNodeWithTag("full_width_group").assertWidthIsEqualTo(containerWidth)
        onNodeWithTag("left_toggle").assertWidthIsEqualTo(containerWidth / 2)
        onNodeWithTag("right_toggle").assertWidthIsEqualTo(containerWidth / 2)
    }

    @Test
    fun toggleButtonGroup_verticalSeparatorDoesNotExpandButtonWidth() = runComposeUiTest {
        setContent {
            ValiantTheme {
                ToggleButtonGroup(
                    orientation = ToggleButtonGroupOrientation.Vertical
                ) {
                    ToggleButton(
                        id = "one",
                        modifier = Modifier.width(100.dp).testTag("first_toggle")
                    ) { Text("One") }
                    ToggleButton(
                        id = "two",
                        modifier = Modifier.width(100.dp).testTag("second_toggle")
                    ) {
                        ToggleButtonGroup.Separator()
                        Text("Two")
                    }
                }
            }
        }

        // The separator is painted instead of measured, so it preserves the
        // explicit width supplied to the ToggleButton.
        onNodeWithTag("first_toggle")
            .assertWidthIsEqualTo(100.dp)
            .assertHeightIsEqualTo(ToggleButtonSize.Md.height)
        onNodeWithTag("second_toggle")
            .assertWidthIsEqualTo(100.dp)
            .assertHeightIsEqualTo(ToggleButtonSize.Md.height)
    }
}

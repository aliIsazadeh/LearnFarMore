package com.esum.learnfarmore.ui.session.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.esum.learnfarmore.data.SessionDisplayMode
import com.esum.learnfarmore.ui.i18n.LocalStrings

private val sessionModes = listOf(
    SessionDisplayMode.FOCUS,
    SessionDisplayMode.CARDS,
    SessionDisplayMode.CHAT,
)

@Composable
fun SessionModeDropdown(
    currentMode: SessionDisplayMode,
    onModeSelected: (SessionDisplayMode) -> Unit,
    modifier: Modifier = Modifier,
    allowWrittenQuestions: Boolean = false,
    onAllowWrittenQuestionsChange: ((Boolean) -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    val strings = LocalStrings.current
    val haptics = LocalHapticFeedback.current
    var expanded by remember { mutableStateOf(false) }
    val currentLabel = strings.sessionModeLabel(currentMode)

    Box(modifier = modifier) {
        Surface(
            onClick = { expanded = true },
            shape = RoundedCornerShape(50),
            color = colors.surfaceContainerLow,
            border = BorderStroke(1.dp, colors.outlineVariant),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = currentLabel,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onSurface,
                    maxLines = 1,
                    softWrap = false,
                )
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = strings.sessionSwitchViewModeDesc,
                    tint = colors.onSurfaceVariant,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            sessionModes.forEach { mode ->
                val label = strings.sessionModeLabel(mode)
                val selected = currentMode == mode
                DropdownMenuItem(
                    text = {
                        Text(
                            text = label,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (selected) colors.primary else colors.onSurface,
                        )
                    },
                    trailingIcon = if (selected) {
                        {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = colors.primary,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    } else {
                        null
                    },
                    onClick = {
                        expanded = false
                        if (!selected) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onModeSelected(mode)
                        }
                    },
                )
            }
            if (onAllowWrittenQuestionsChange != null) {
                HorizontalDivider()
                DropdownMenuItem(
                    text = {
                        Text(
                            text = "Written questions",
                            fontWeight = if (allowWrittenQuestions) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (allowWrittenQuestions) colors.primary else colors.onSurface,
                        )
                    },
                    trailingIcon = if (allowWrittenQuestions) {
                        {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Enabled",
                                tint = colors.primary,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    } else {
                        null
                    },
                    onClick = {
                        expanded = false
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onAllowWrittenQuestionsChange(!allowWrittenQuestions)
                    },
                )
            }
        }
    }
}

@Composable
fun SessionModeSwitch(
    currentMode: SessionDisplayMode,
    onModeSelected: (SessionDisplayMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val strings = LocalStrings.current
    val haptics = LocalHapticFeedback.current
    SingleChoiceSegmentedButtonRow(
        modifier = modifier.widthIn(min = 216.dp, max = 300.dp),
    ) {
        sessionModes.forEachIndexed { index, mode ->
            val label = strings.sessionModeLabel(mode)
            val selected = currentMode == mode
            SegmentedButton(
                selected = selected,
                onClick = {
                    if (!selected) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    onModeSelected(mode)
                },
                shape = SegmentedButtonDefaults.itemShape(
                    index = index,
                    count = sessionModes.size,
                ),
                colors = SegmentedButtonDefaults.colors(
                    activeContainerColor = colors.primaryContainer,
                    activeContentColor = colors.onPrimaryContainer,
                    inactiveContainerColor = colors.surfaceContainerLow,
                    inactiveContentColor = colors.onSurfaceVariant,
                    activeBorderColor = colors.primary,
                    inactiveBorderColor = colors.outlineVariant,
                ),
                icon = {},
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

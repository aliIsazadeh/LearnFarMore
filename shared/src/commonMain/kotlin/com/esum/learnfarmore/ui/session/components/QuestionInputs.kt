package com.esum.learnfarmore.ui.session.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.esum.learnfarmore.agent.TeacherTools
import com.esum.learnfarmore.ui.i18n.LocalStrings

@Composable
internal fun MultiSelectChoicesColumn(
    choices: List<String>,
    selectedOptions: Set<String>,
    dontKnowSelected: Boolean,
    onToggleOption: (String) -> Unit,
    onDontKnowSelect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val regularChoices = choices.filter { it != TeacherTools.DONT_KNOW }
    val hasDontKnow = TeacherTools.DONT_KNOW in choices

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        regularChoices.forEach { option ->
            val checked = !dontKnowSelected && option in selectedOptions
            Surface(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onToggleOption(option)
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = if (checked) colors.primaryContainer else colors.surfaceContainerLow,
                border = BorderStroke(
                    width = if (checked) 1.5.dp else 1.dp,
                    color = if (checked) colors.primary else colors.outlineVariant,
                ),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Checkbox(
                        checked = checked,
                        onCheckedChange = null,
                    )
                    Text(
                        text = option,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (checked) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (checked) colors.onPrimaryContainer else colors.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
        if (hasDontKnow) {
            Surface(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onDontKnowSelect()
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = if (dontKnowSelected) colors.secondaryContainer else colors.surface,
                border = if (dontKnowSelected) BorderStroke(1.5.dp, colors.secondary) else null,
            ) {
                Text(
                    text = TeacherTools.DONT_KNOW,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (dontKnowSelected) FontWeight.SemiBold else FontWeight.Medium,
                    color = if (dontKnowSelected) colors.onSecondaryContainer else colors.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun MultiPickExtras(
    questionId: String,
    allOptions: List<String>,
    selectedOptions: Set<String>,
    otherText: String,
    letTutorPick: Boolean,
    onToggleSelectAll: () -> Unit,
    onOtherTextChange: (String) -> Unit,
    onLetTutorPick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    val allSelected = allOptions.isNotEmpty() && allOptions.all { it in selectedOptions }
    var showOtherField by remember(questionId) { mutableStateOf(otherText.isNotBlank()) }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            FilterChip(
                selected = allSelected,
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onToggleSelectAll()
                },
                label = { Text("Select all") },
            )
            FilterChip(
                selected = letTutorPick,
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onLetTutorPick()
                },
                label = { Text("Not sure — you pick for me") },
            )
            if (!showOtherField) {
                FilterChip(
                    selected = false,
                    onClick = { showOtherField = true },
                    label = { Text("+ Something else…") },
                )
            }
        }
        if (showOtherField) {
            OutlinedTextField(
                value = otherText,
                onValueChange = onOtherTextChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Something else") },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
            )
        }
    }
}

@Composable
internal fun WrittenQuestionInput(
    answer: String,
    isDontKnow: Boolean,
    onAnswerChange: (String) -> Unit,
    onDontKnowSelect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = if (isDontKnow) "" else answer,
            onValueChange = onAnswerChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Your answer") },
            minLines = 2,
            maxLines = 5,
            shape = MaterialTheme.shapes.medium,
        )
        OutlinedButton(
            onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onDontKnowSelect()
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(
                width = if (isDontKnow) 1.5.dp else 1.dp,
                color = if (isDontKnow) colors.secondary else colors.outlineVariant,
            ),
        ) {
            if (isDontKnow) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(TeacherTools.DONT_KNOW)
        }
    }
}

@Composable
internal fun QuestionChoicesColumn(
    choices: List<String>,
    selectedAnswer: String,
    onOptionSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val strings = LocalStrings.current
    val haptics = LocalHapticFeedback.current
    val regularChoices = choices.filter { it != TeacherTools.DONT_KNOW }
    val hasDontKnow = TeacherTools.DONT_KNOW in choices

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        regularChoices.forEachIndexed { index, option ->
            val selected = selectedAnswer == option
            Surface(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onOptionSelect(option)
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = if (selected) colors.primaryContainer else colors.surfaceContainerLow,
                border = BorderStroke(
                    width = if (selected) 1.5.dp else 1.dp,
                    color = if (selected) colors.primary else colors.outlineVariant,
                ),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selected) colors.primary else colors.surfaceContainerHigh),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = optionLetter(index),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = if (selected) colors.onPrimary else colors.onSurfaceVariant,
                        )
                    }
                    Text(
                        text = option,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (selected) colors.onPrimaryContainer else colors.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
        if (hasDontKnow) {
            val selected = selectedAnswer == TeacherTools.DONT_KNOW
            Surface(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onOptionSelect(TeacherTools.DONT_KNOW)
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = if (selected) colors.secondaryContainer else colors.surface,
                border = if (selected) BorderStroke(1.5.dp, colors.secondary) else null,
            ) {
                Text(
                    text = strings.dontKnowOption,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    color = if (selected) colors.onSecondaryContainer else colors.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                )
            }
        }
    }
}

internal fun optionLetter(index: Int): String =
    if (index in 0..25) ('A' + index).toString() else "${index + 1}"

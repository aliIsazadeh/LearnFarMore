package com.esum.learnfarmore.ui.session

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.esum.learnfarmore.data.SessionDisplayMode
import com.esum.learnfarmore.domain.PlanStep
import com.esum.learnfarmore.domain.StepStatus
import com.esum.learnfarmore.ui.accessibility.focusCardCounterDescription
import com.esum.learnfarmore.ui.i18n.LocalStrings
import com.esum.learnfarmore.ui.lesson.CompactDeckPager
import com.esum.learnfarmore.ui.lesson.FocusDeckState
import com.esum.learnfarmore.ui.session.components.SessionModeDropdown
import kotlin.math.roundToInt

@Composable
internal fun SessionCollapsibleHeader(
    goal: String,
    hasSession: Boolean,
    plan: List<PlanStep>,
    displayMode: SessionDisplayMode,
    collapsed: Boolean,
    showRoadmapAction: Boolean,
    focusDeck: FocusDeckState? = null,
    onPreviousCard: () -> Unit = {},
    onNextCard: () -> Unit = {},
    onBack: () -> Unit,
    onOpenTrail: () -> Unit,
    onBackToRoadmap: () -> Unit,
    onModeSelected: (SessionDisplayMode) -> Unit,
    onExpandHeader: () -> Unit,
    allowWrittenQuestions: Boolean = false,
    onAllowWrittenQuestionsChange: ((Boolean) -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    val strings = LocalStrings.current
    val fraction = planProgressFraction(plan)
    val percentage = (fraction * 100f).roundToInt()
    val showDeckPager = hasSession && focusDeck != null && focusDeck.totalCards > 0

    Surface(
        color = colors.surface.copy(alpha = 0.96f),
        shadowElevation = if (collapsed) 2.dp else 1.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding(),
        ) {
            AnimatedVisibility(
                visible = !collapsed || !hasSession,
                enter = expandVertically(tween(180)) + fadeIn(tween(150)),
                exit = shrinkVertically(tween(180)) + fadeOut(tween(120)),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = strings.back,
                            tint = colors.onSurface,
                        )
                    }
                    Text(
                        text = goal,
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 4.dp),
                    )
                    if (hasSession) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            SessionModeDropdown(
                                currentMode = displayMode,
                                onModeSelected = onModeSelected,
                                allowWrittenQuestions = allowWrittenQuestions,
                                onAllowWrittenQuestionsChange = onAllowWrittenQuestionsChange,
                            )
                            if (showRoadmapAction) {
                                TextButton(
                                    onClick = onBackToRoadmap,
                                    contentPadding = PaddingValues(horizontal = 6.dp),
                                ) {
                                    Text(
                                        text = strings.sessionRoadmap,
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1,
                                        softWrap = false,
                                    )
                                }
                            }
                            TextButton(
                                onClick = onOpenTrail,
                                contentPadding = PaddingValues(horizontal = 6.dp),
                            ) {
                                Text(
                                    text = strings.sessionTrail,
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1,
                                    softWrap = false,
                                )
                            }
                        }
                    } else {
                        Box(modifier = Modifier.size(48.dp))
                    }
                }
            }

            if (hasSession && plan.isNotEmpty()) {
                if (collapsed) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onExpandHeader)
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        LinearProgressIndicator(
                            progress = { fraction },
                            modifier = Modifier
                                .weight(1f)
                                .height(5.dp)
                                .clip(RoundedCornerShape(50)),
                            color = colors.primary,
                            trackColor = colors.secondaryContainer,
                        )
                        Text(
                            text = strings.percentFormatted(percentage),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.primary,
                        )
                        if (showDeckPager) {
                            CompactDeckPager(
                                counterLabel = focusDeck.counterLabel,
                                counterDescription = focusCardCounterDescription(focusDeck.currentIndex, focusDeck.totalCards, strings),
                                canGoPrevious = focusDeck.canGoPrevious,
                                canGoNext = focusDeck.canGoNext,
                                onPrevious = onPreviousCard,
                                onNext = onNextCard,
                            )
                        }
                    }
                } else {
                    PlanProgressHeader(
                        plan = plan,
                        fraction = fraction,
                        percentage = percentage,
                        focusDeck = if (showDeckPager) focusDeck else null,
                        onPreviousCard = onPreviousCard,
                        onNextCard = onNextCard,
                    )
                }
            } else if (hasSession && (collapsed || showDeckPager)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .let { base -> if (collapsed) base.clickable(onClick = onExpandHeader) else base }
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (collapsed) {
                        Text(
                            text = strings.percentFormatted(percentage),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.primary,
                        )
                    } else {
                        Box(modifier = Modifier.weight(1f))
                    }
                    if (showDeckPager) {
                        CompactDeckPager(
                            counterLabel = focusDeck.counterLabel,
                            counterDescription = focusCardCounterDescription(focusDeck.currentIndex, focusDeck.totalCards, strings),
                            canGoPrevious = focusDeck.canGoPrevious,
                            canGoNext = focusDeck.canGoNext,
                            onPrevious = onPreviousCard,
                            onNext = onNextCard,
                        )
                    }
                }
            }

            HorizontalDivider(color = colors.outlineVariant)
        }
    }
}

@Composable
private fun PlanProgressHeader(
    plan: List<PlanStep>,
    fraction: Float,
    percentage: Int,
    focusDeck: FocusDeckState? = null,
    onPreviousCard: () -> Unit = {},
    onNextCard: () -> Unit = {},
) {
    val colors = MaterialTheme.colorScheme
    val strings = LocalStrings.current
    val activeIndex = plan.indexOfFirst { it.status == StepStatus.ACTIVE }
    val doneCount = plan.count { it.status == StepStatus.DONE }
    val stepLabel = when {
        activeIndex >= 0 -> strings.sessionStepOfTotalWithTitle(activeIndex + 1, plan.size, plan[activeIndex].title)
        doneCount == plan.size -> strings.sessionCompletedSteps(plan.size, plan.size)
        else -> strings.sessionStepOfTotal(doneCount.coerceAtLeast(1), plan.size)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stepLabel,
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp),
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = strings.percentFormatted(percentage),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.primary,
                )
                if (focusDeck != null) {
                    CompactDeckPager(
                        counterLabel = focusDeck.counterLabel,
                        counterDescription = focusCardCounterDescription(focusDeck.currentIndex, focusDeck.totalCards, strings),
                        canGoPrevious = focusDeck.canGoPrevious,
                        canGoNext = focusDeck.canGoNext,
                        onPrevious = onPreviousCard,
                        onNext = onNextCard,
                    )
                }
            }
        }
        LinearProgressIndicator(
            progress = { fraction },
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(RoundedCornerShape(50)),
            color = colors.primary,
            trackColor = colors.secondaryContainer,
        )
    }
}

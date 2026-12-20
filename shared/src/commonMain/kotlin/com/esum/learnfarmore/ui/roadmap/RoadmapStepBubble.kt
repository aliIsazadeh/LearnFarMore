package com.esum.learnfarmore.ui.roadmap

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.esum.learnfarmore.agent.RoadmapNode
import com.esum.learnfarmore.agent.RoadmapNodeState
import com.esum.learnfarmore.ui.accessibility.roadmapNodeContentDescription
import com.esum.learnfarmore.ui.accessibility.roadmapNodeStateDescription
import com.esum.learnfarmore.ui.i18n.LocalStrings

@Composable
internal fun RoadmapStepBubble(
    node: RoadmapNode,
    stepNumber: Int?,
    totalSteps: Int,
    contentLayoutDirection: LayoutDirection,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val strings = LocalStrings.current
    val nodeSize = if (node.state == RoadmapNodeState.CURRENT) 62.dp else 54.dp
    val isInteractive = !node.isProbe && !node.isGoal
    val displayTitle = when {
        node.isProbe -> strings.roadmapFindStartingPoint
        node.isGoal && node.title.equals("Goal", ignoreCase = true) -> strings.roadmapGoalTitle
        else -> node.title
    }
    val nodeContentDesc = roadmapNodeContentDescription(node, stepNumber, totalSteps, strings)
    val nodeStateDesc = roadmapNodeStateDescription(node, strings)

    val pulse = if (node.state == RoadmapNodeState.CURRENT) {
        val transition = rememberInfiniteTransition(label = "CurrentNodePulse")
        val anim by transition.animateFloat(
            initialValue = 1.0f,
            targetValue = 1.18f,
            animationSpec = infiniteRepeatable(tween(1300), RepeatMode.Reverse),
            label = "HaloScale",
        )
        anim
    } else {
        1.0f
    }

    Box(modifier = modifier) {
        CompositionLocalProvider(LocalLayoutDirection provides contentLayoutDirection) {
            Column(
                modifier = Modifier.width(ROADMAP_CELL_WIDTH_DP.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier.size(68.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    if (node.state == RoadmapNodeState.CURRENT) {
                        Box(
                            modifier = Modifier
                                .size(66.dp * pulse)
                                .clip(CircleShape)
                                .background(colors.primary.copy(alpha = 0.16f)),
                        )
                    }

                    // Mastery ring around completed nodes
                    if (node.state == RoadmapNodeState.DONE && !node.isProbe && !node.isGoal) {
                        val mastery = node.mastery ?: 1f
                        val ringColor = if (mastery >= 0.7f) colors.tertiary else colors.primary
                        Canvas(modifier = Modifier.size(62.dp)) {
                            drawArc(
                                color = colors.outlineVariant.copy(alpha = 0.45f),
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
                            )
                            drawArc(
                                color = ringColor,
                                startAngle = -90f,
                                sweepAngle = (mastery.coerceIn(0f, 1f) * 360f),
                                useCenter = false,
                                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
                            )
                        }
                    }

                    val circleColor: Color
                    val iconTint: Color
                    val border: BorderStroke?
                    when (node.state) {
                        RoadmapNodeState.DONE -> {
                            val strong = (node.mastery ?: 1f) >= 0.7f
                            circleColor = if (node.isProbe || node.isGoal) colors.surfaceVariant else if (strong) colors.tertiaryContainer else colors.primaryContainer
                            iconTint = if (node.isProbe || node.isGoal) colors.onSurfaceVariant else if (strong) colors.tertiary else colors.primary
                            border = if (node.isProbe || node.isGoal) BorderStroke(1.dp, colors.outlineVariant) else null
                        }
                        RoadmapNodeState.CURRENT -> {
                            circleColor = colors.primary
                            iconTint = colors.onPrimary
                            border = null
                        }
                        RoadmapNodeState.OPEN -> {
                            circleColor = colors.surface
                            iconTint = colors.primary
                            border = BorderStroke(1.5.dp, colors.primary)
                        }
                        RoadmapNodeState.LOCKED -> {
                            circleColor = colors.surface
                            iconTint = colors.outline
                            border = BorderStroke(1.dp, colors.outlineVariant)
                        }
                    }

                    val bubbleModifier = Modifier
                        .size(nodeSize)
                        .clip(CircleShape)
                        .let { base ->
                            if (isInteractive) {
                                base.clickable(role = Role.Button, onClick = onClick)
                            } else {
                                base
                            }
                        }
                        .semantics(mergeDescendants = true) {
                            contentDescription = nodeContentDesc
                            stateDescription = nodeStateDesc
                        }

                    Surface(
                        modifier = bubbleModifier,
                        shape = CircleShape,
                        color = circleColor,
                        border = border,
                        shadowElevation = if (node.state == RoadmapNodeState.CURRENT) 3.dp else 0.dp,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            when {
                                node.isGoal -> Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = iconTint,
                                    modifier = Modifier.size(22.dp),
                                )
                                node.state == RoadmapNodeState.DONE -> Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = iconTint,
                                    modifier = Modifier.size(22.dp),
                                )
                                node.state == RoadmapNodeState.LOCKED -> Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = iconTint,
                                    modifier = Modifier.size(18.dp),
                                )
                                else -> Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(iconTint),
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = colors.background.copy(alpha = 0.96f),
                    ) {
                        Text(
                            text = displayTitle,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (node.state == RoadmapNodeState.CURRENT) FontWeight.SemiBold else FontWeight.Medium,
                            color = if (node.state == RoadmapNodeState.LOCKED) colors.onSurfaceVariant else colors.onBackground,
                            textAlign = TextAlign.Center,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                .clearAndSetSemantics {},
                        )
                    }
                }
            }
        }
    }
}

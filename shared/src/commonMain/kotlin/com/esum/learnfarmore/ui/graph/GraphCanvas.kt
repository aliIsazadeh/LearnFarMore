package com.esum.learnfarmore.ui.graph

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.esum.learnfarmore.domain.KnowledgeGraph
import com.esum.learnfarmore.domain.StepStatus
import com.esum.learnfarmore.ui.accessibility.graphCanvasDescription
import com.esum.learnfarmore.ui.i18n.LocalStrings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

private const val ARROW_ANGLE = 0.45f

@Composable
internal fun GraphCanvas(
    graph: KnowledgeGraph,
    plan: List<PlanNode>,
    selectedId: String?,
    shakyIds: Set<String>,
    zoom: Float,
    pan: Offset,
    onTransform: (centroid: Offset, size: Size, zoomChange: Float, panChange: Offset) -> Unit,
    onCanvasSizeChange: (Size) -> Unit,
    onSelect: (String?) -> Unit,
    onOpenSession: (String) -> Unit,
    modifier: Modifier,
) {
    val positions by produceState(emptyMap<String, Offset>(), graph, plan) {
        value = withContext(Dispatchers.Default) { layoutGraph(graph, plan) }
    }
    val selectedNeighborIds = remember(graph, selectedId) {
        if (selectedId == null) {
            emptySet()
        } else {
            val selectedNode = graph.byId(selectedId)
            buildSet {
                selectedNode?.premiseIds?.let(::addAll)
                graph.conclusionsOf(selectedId).forEach { add(it.id) }
            }
        }
    }
    val currentZoom by rememberUpdatedState(zoom)
    val currentPan by rememberUpdatedState(pan)
    val currentOnTransform by rememberUpdatedState(onTransform)
    val currentOnSelect by rememberUpdatedState(onSelect)
    val currentOnOpenSession by rememberUpdatedState(onOpenSession)
    val textMeasurer = rememberTextMeasurer()
    val colors = MaterialTheme.colorScheme
    val strings = LocalStrings.current
    val labelStyle = MaterialTheme.typography.labelSmall.copy(color = colors.onSurface)
    val density = LocalDensity.current
    val nodeRadius = with(density) { 9.dp.toPx() }
    val nodeStrokeWidth = with(density) { 1.5.dp.toPx() }
    val planCornerRadius = with(density) { 4.dp.toPx() }
    val labelWidth = with(density) { 124.dp.roundToPx() }
    val pillPadX = with(density) { 5.dp.toPx() }
    val pillPadY = with(density) { 2.dp.toPx() }
    val labelGap = with(density) { 5.dp.toPx() }
    val labelPadding = with(density) { 4.dp.toPx() }
    val obstacleMargin = with(density) { 2.dp.toPx() }
    val pillCorner = with(density) { 6.dp.toPx() }
    val selectedPillStroke = with(density) { 1.dp.toPx() }
    val normalPillStroke = with(density) { 0.5.dp.toPx() }

    val canvasDescription = remember(graph.propositions.size, plan.size, strings) {
        graphCanvasDescription(graph.propositions.size, plan.size, strings)
    }

    Canvas(
        modifier = modifier
            .clipToBounds()
            .semantics { contentDescription = canvasDescription }
            .onSizeChanged { onCanvasSizeChange(Size(it.width.toFloat(), it.height.toFloat())) }
            .pointerInput(Unit) {
                detectTransformGestures { centroid, panChange, zoomChange, _ ->
                    currentOnTransform(
                        centroid,
                        Size(size.width.toFloat(), size.height.toFloat()),
                        zoomChange,
                        panChange,
                    )
                }
            }
            .pointerInput(positions, graph) {
                detectTapGestures { tap ->
                    val transform = ViewTransform(
                        size = Size(size.width.toFloat(), size.height.toFloat()),
                        zoom = currentZoom,
                        pan = currentPan,
                    )
                    val hit = positions.entries.minByOrNull { (transform.toScreen(it.value) - tap).getDistance() }
                    val close = hit != null && (transform.toScreen(hit.value) - tap).getDistance() <= nodeRadius * 3
                    val key = hit?.key?.takeIf { close }
                    val planSession = key?.let(::planSessionId)
                    if (planSession != null) currentOnOpenSession(planSession)
                    else currentOnSelect(key?.takeIf { graph.byId(it) != null })
                }
            },
    ) {
        val transform = ViewTransform(size, zoom, pan)

        // Pass 1: Edges (normal first, highlighted on top, then plan edges)
        graph.propositions.forEach { node ->
            val to = positions[node.id] ?: return@forEach
            node.premiseIds.forEach { premiseId ->
                val highlighted = selectedId == node.id || selectedId == premiseId
                if (highlighted) return@forEach
                val from = positions[premiseId] ?: return@forEach
                drawArrow(
                    from = transform.toScreen(from),
                    to = transform.toScreen(to),
                    color = colors.outline,
                    inset = nodeRadius,
                )
            }
        }
        graph.propositions.forEach { node ->
            val to = positions[node.id] ?: return@forEach
            node.premiseIds.forEach { premiseId ->
                val highlighted = selectedId == node.id || selectedId == premiseId
                if (!highlighted) return@forEach
                val from = positions[premiseId] ?: return@forEach
                drawArrow(
                    from = transform.toScreen(from),
                    to = transform.toScreen(to),
                    color = colors.primary,
                    inset = nodeRadius,
                )
            }
        }
        plan.forEach { step ->
            val to = positions[step.id] ?: return@forEach
            step.dependsOn.forEach { dependencyId ->
                val from = positions[dependencyId] ?: return@forEach
                drawArrow(
                    from = transform.toScreen(from),
                    to = transform.toScreen(to),
                    color = colors.outline,
                    inset = nodeRadius,
                )
            }
        }

        // Pass 2: Nodes (non-selected propositions, selected proposition on top, then plan steps)
        graph.propositions.forEach { node ->
            if (node.id == selectedId) return@forEach
            val position = positions[node.id] ?: return@forEach
            val center = transform.toScreen(position)
            val fill = if (node.id in shakyIds) colors.error else colors.secondary
            drawCircle(color = fill, radius = nodeRadius, center = center)
            drawCircle(
                color = colors.onSecondaryContainer.copy(alpha = 0.4f),
                radius = nodeRadius,
                center = center,
                style = Stroke(width = nodeStrokeWidth),
            )
        }
        selectedId?.let(graph::byId)?.let { node ->
            val position = positions[node.id]
            if (position != null) {
                val center = transform.toScreen(position)
                val radius = nodeRadius * 1.4f
                drawCircle(
                    color = colors.primary.copy(alpha = 0.2f),
                    radius = radius * 1.65f,
                    center = center,
                )
                drawCircle(color = colors.primary, radius = radius, center = center)
                drawCircle(
                    color = colors.onPrimaryContainer.copy(alpha = 0.45f),
                    radius = radius,
                    center = center,
                    style = Stroke(width = nodeStrokeWidth),
                )
            }
        }
        plan.forEach { step ->
            val position = positions[step.id] ?: return@forEach
            val center = transform.toScreen(position)
            val side = if (step.status == StepStatus.ACTIVE) nodeRadius * 2.8f else nodeRadius * 2f
            drawRoundRect(
                color = planColor(step.status, colors),
                topLeft = center - Offset(side / 2, side / 2),
                size = Size(side, side),
                cornerRadius = CornerRadius(planCornerRadius, planCornerRadius),
            )
        }

        // Pass 3: Label measurement & collision-free placement
        val obstacles = ArrayList<NodeObstacle>(graph.propositions.size + plan.size)
        val layouts = HashMap<String, TextLayoutResult>(graph.propositions.size + plan.size)
        val candidates = ArrayList<LabelCandidate>(graph.propositions.size + plan.size)

        graph.propositions.forEach { node ->
            val position = positions[node.id] ?: return@forEach
            val center = transform.toScreen(position)
            val selected = node.id == selectedId
            val radius = if (selected) nodeRadius * 1.4f else nodeRadius
            obstacles += NodeObstacle(
                id = node.id,
                rect = LabelRect(
                    left = center.x - radius - obstacleMargin,
                    top = center.y - radius - obstacleMargin,
                    right = center.x + radius + obstacleMargin,
                    bottom = center.y + radius + obstacleMargin,
                ),
            )
            val layout = textMeasurer.measure(
                text = node.statement,
                style = labelStyle,
                overflow = TextOverflow.Ellipsis,
                maxLines = if (selected) 2 else 1,
                constraints = Constraints(maxWidth = labelWidth),
            )
            layouts[node.id] = layout
            val priority = when {
                selected -> 100
                node.id in selectedNeighborIds -> 50
                node.id in shakyIds -> 40
                else -> 20
            }
            candidates += LabelCandidate(
                id = node.id,
                anchorX = center.x,
                anchorY = center.y,
                nodeRadius = radius,
                width = layout.size.width + pillPadX * 2f,
                height = layout.size.height + pillPadY * 2f,
                priority = priority,
                forceVisible = selected,
            )
        }

        plan.forEach { step ->
            val position = positions[step.id] ?: return@forEach
            val center = transform.toScreen(position)
            val halfSide = if (step.status == StepStatus.ACTIVE) nodeRadius * 1.4f else nodeRadius
            obstacles += NodeObstacle(
                id = step.id,
                rect = LabelRect(
                    left = center.x - halfSide - obstacleMargin,
                    top = center.y - halfSide - obstacleMargin,
                    right = center.x + halfSide + obstacleMargin,
                    bottom = center.y + halfSide + obstacleMargin,
                ),
            )
            val layout = textMeasurer.measure(
                text = step.title,
                style = labelStyle,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1,
                constraints = Constraints(maxWidth = labelWidth),
            )
            layouts[step.id] = layout
            candidates += LabelCandidate(
                id = step.id,
                anchorX = center.x,
                anchorY = center.y,
                nodeRadius = halfSide,
                width = layout.size.width + pillPadX * 2f,
                height = layout.size.height + pillPadY * 2f,
                priority = if (step.status == StepStatus.ACTIVE) 60 else 30,
                forceVisible = false,
            )
        }

        val placedLabels = placeNonOverlappingLabels(
            candidates = candidates,
            obstacles = obstacles,
            labelGap = labelGap,
            labelPadding = labelPadding,
        )

        // Pass 4: Draw non-overlapping pill labels on top
        placedLabels.forEach { item ->
            val layout = layouts[item.id] ?: return@forEach
            val rect = item.rect
            val isSelected = item.id == selectedId
            val pillTopLeft = Offset(rect.left, rect.top)
            val pillSize = Size(rect.right - rect.left, rect.bottom - rect.top)
            val corner = CornerRadius(pillCorner, pillCorner)
            drawRoundRect(
                color = colors.surfaceContainerLowest.copy(alpha = 0.92f),
                topLeft = pillTopLeft,
                size = pillSize,
                cornerRadius = corner,
            )
            drawRoundRect(
                color = if (isSelected) colors.primary else colors.outlineVariant.copy(alpha = 0.7f),
                topLeft = pillTopLeft,
                size = pillSize,
                cornerRadius = corner,
                style = Stroke(width = if (isSelected) selectedPillStroke else normalPillStroke),
            )
            drawText(layout, topLeft = Offset(rect.left + pillPadX, rect.top + pillPadY))
        }
    }
}

private fun planColor(status: StepStatus, colors: ColorScheme) = when (status) {
    StepStatus.DONE -> colors.tertiary
    StepStatus.ACTIVE -> colors.primary
    StepStatus.PENDING -> colors.outline
}

private class ViewTransform(size: Size, zoom: Float, pan: Offset) {
    private val scale = min(size.width, size.height) / 2f * GRAPH_FIT_SCALE * zoom
    private val origin = Offset(size.width / 2f, size.height / 2f) + pan

    fun toScreen(position: Offset): Offset = origin + position * scale
}

private fun DrawScope.drawArrow(from: Offset, to: Offset, color: Color, inset: Float) {
    val angle = atan2(to.y - from.y, to.x - from.x)
    val tip = Offset(to.x - cos(angle) * inset, to.y - sin(angle) * inset)
    val stroke = 1.5.dp.toPx()
    val head = 7.dp.toPx()
    drawLine(color, from, tip, strokeWidth = stroke)
    drawLine(color, tip, Offset(tip.x - cos(angle - ARROW_ANGLE) * head, tip.y - sin(angle - ARROW_ANGLE) * head), strokeWidth = stroke)
    drawLine(color, tip, Offset(tip.x - cos(angle + ARROW_ANGLE) * head, tip.y - sin(angle + ARROW_ANGLE) * head), strokeWidth = stroke)
}

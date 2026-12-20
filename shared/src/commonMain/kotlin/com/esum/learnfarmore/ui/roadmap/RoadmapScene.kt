package com.esum.learnfarmore.ui.roadmap

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.esum.learnfarmore.agent.LessonStage
import com.esum.learnfarmore.agent.RoadmapNodeState
import com.esum.learnfarmore.agent.currentStep
import com.esum.learnfarmore.agent.latestClosedRun
import com.esum.learnfarmore.agent.lessonStage
import com.esum.learnfarmore.agent.openStepRun
import com.esum.learnfarmore.agent.roadmapNodes
import com.esum.learnfarmore.agent.stepMastery
import com.esum.learnfarmore.domain.PlanStep
import com.esum.learnfarmore.domain.Session
import com.esum.learnfarmore.domain.StepStatus
import com.esum.learnfarmore.ui.accessibility.roadmapProgressDescription
import com.esum.learnfarmore.ui.i18n.LocalStrings
import com.esum.learnfarmore.ui.i18n.displayAnswerOption
import com.esum.learnfarmore.ui.session.TranscriptItem
import com.esum.learnfarmore.ui.session.transcript
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlin.math.abs
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoadmapScene(
    session: Session,
    json: Json,
    canPractice: Boolean,
    onBack: () -> Unit,
    onOpenClassicChat: () -> Unit,
    onOpenTrail: () -> Unit,
    onContinueStep: (PlanStep) -> Unit,
    onRetryStep: (PlanStep) -> Unit,
    onPracticeShaky: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val strings = LocalStrings.current
    val stage = remember(session) { session.lessonStage() }
    val openRun = remember(session) { session.openStepRun() }
    val currentStep = remember(session) { session.currentStep() }
    val masteryByStep = remember(session) {
        session.plan.associate { it.id to session.stepMastery(it.id, json) }
    }
    val nodes = remember(session, masteryByStep) { roadmapNodes(session, masteryByStep) }
    val doneCount = remember(session.plan) { session.plan.count { it.status == StepStatus.DONE } }
    val totalCount = session.plan.size
    val fraction = if (totalCount == 0) 0f else doneCount.toFloat() / totalCount.toFloat()

    val dag = remember(session.plan) { roadmapDagLayout(session.plan) }
    val nodeById = remember(nodes) { nodes.associateBy { it.id } }
    val stepNumberById = remember(session.plan) {
        session.plan.mapIndexed { index, step -> step.id to (index + 1) }.toMap()
    }
    val density = LocalDensity.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var selectedStep by remember { mutableStateOf<PlanStep?>(null) }
    var reviewExpanded by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = colors.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Surface(color = colors.surface) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    TopAppBar(
                        title = {
                            Text(
                                text = session.goal,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.semantics { heading() },
                            )
                        },
                        navigationIcon = {
                            IconButton(onClick = onBack) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back)
                            }
                        },
                        actions = {
                            TextButton(
                                onClick = onOpenClassicChat,
                                contentPadding = PaddingValues(horizontal = 8.dp),
                            ) {
                                Text(
                                    text = strings.roadmapChat,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            TextButton(
                                onClick = onOpenTrail,
                                contentPadding = PaddingValues(horizontal = 8.dp),
                            ) {
                                Text(
                                    text = strings.sessionTrail,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = colors.surface,
                            titleContentColor = colors.onSurface,
                            navigationIconContentColor = colors.onSurface,
                        ),
                    )
                    if (totalCount > 0) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp)
                                .clearAndSetSemantics {
                                    contentDescription = roadmapProgressDescription(doneCount, totalCount, strings)
                                },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            LinearProgressIndicator(
                                progress = { fraction },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = colors.primary,
                                trackColor = colors.surfaceVariant,
                                gapSize = 0.dp,
                                drawStopIndicator = {},
                            )
                            Text(
                                text = strings.roadmapDoneOfTotal(doneCount, totalCount),
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.onSurfaceVariant,
                            )
                        }
                    }
                    HorizontalDivider(color = colors.outlineVariant)
                }
            }
        },
        bottomBar = {
            Surface(
                color = colors.surface,
                shadowElevation = 2.dp,
            ) {
                Column(modifier = Modifier.fillMaxWidth().navigationBarsPadding()) {
                    HorizontalDivider(color = colors.outlineVariant)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                    ) {
                        when {
                            stage is LessonStage.Complete -> {
                                if (canPractice) {
                                    Button(
                                        onClick = onPracticeShaky,
                                        modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp),
                                        shape = RoundedCornerShape(50),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = colors.primary,
                                            contentColor = colors.onPrimary,
                                        ),
                                    ) {
                                        Text(strings.roadmapPracticeShakyIdeas, style = MaterialTheme.typography.labelLarge)
                                    }
                                } else {
                                    Button(
                                        onClick = onBack,
                                        modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp),
                                        shape = RoundedCornerShape(50),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = colors.tertiary,
                                            contentColor = colors.onTertiary,
                                        ),
                                    ) {
                                        Text(strings.done, style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                            }
                            currentStep != null -> {
                                val label = if (openRun?.stepId == currentStep.id) strings.roadmapResume else strings.continueLabel
                                Button(
                                    onClick = { onContinueStep(currentStep) },
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp),
                                    shape = RoundedCornerShape(50),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = colors.primary,
                                        contentColor = colors.onPrimary,
                                    ),
                                ) {
                                    Text(label, style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }
            }
        },
    ) { padding ->
        val cellW = ROADMAP_CELL_WIDTH_DP.dp
        val cellH = ROADMAP_CELL_HEIGHT_DP.dp
        val padX = ROADMAP_PAD_X_DP.dp
        val padTop = ROADMAP_PAD_TOP_DP.dp
        val padBottom = ROADMAP_PAD_BOTTOM_DP.dp
        val totalW = cellW * dag.columns + padX * 2
        val totalH = cellH * dag.levels + padTop + padBottom
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            val viewportW = constraints.maxWidth.toFloat()
            val viewportH = constraints.maxHeight.toFloat()
            val totalWPx = with(density) { totalW.toPx() }
            val totalHPx = with(density) { totalH.toPx() }
            val cellWPx = with(density) { cellW.toPx() }
            val cellHPx = with(density) { cellH.toPx() }
            val padXPx = with(density) { padX.toPx() }
            val padTopPx = with(density) { padTop.toPx() }

            var transform by remember(session.id) { mutableStateOf(ViewportTransform(1f, 0f, 0f)) }
            var initialized by remember(session.id, dag.columns, dag.levels) { mutableStateOf(false) }

            fun focusCurrentTransform(): ViewportTransform {
                val target = nodes.getOrNull(roadmapScrollTargetIndex(nodes))
                val placement = target?.let { dag.placements[it.id] }
                val focusX = if (placement != null) padXPx + (placement.column + 0.5f) * cellWPx else totalWPx / 2f
                val focusY = if (placement != null) padTopPx + (placement.level + 0.5f) * cellHPx else totalHPx / 2f
                return roadmapFocusTransform(1f, focusX, focusY, viewportW, viewportH, totalWPx, totalHPx)
            }

            LaunchedEffect(session.id, dag.columns, dag.levels, viewportW, viewportH) {
                if (viewportW > 0f && viewportH > 0f) {
                    if (!initialized) {
                        transform = focusCurrentTransform()
                        initialized = true
                    } else {
                        transform = clampRoadmapPan(transform, viewportW, viewportH, totalWPx, totalHPx)
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clipToBounds()
                    .pointerInput(viewportW, viewportH, totalWPx, totalHPx) {
                        detectTransformGestures { centroid, panChange, zoomChange, _ ->
                            transform = applyRoadmapTransform(
                                current = transform,
                                centroidX = centroid.x,
                                centroidY = centroid.y,
                                panDeltaX = panChange.x,
                                panDeltaY = panChange.y,
                                zoomChange = zoomChange,
                                viewportWidth = viewportW,
                                viewportHeight = viewportH,
                                contentWidth = totalWPx,
                                contentHeight = totalHPx,
                            )
                        }
                    },
            ) {
                val outerLayoutDirection = LocalLayoutDirection.current
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Box(
                        modifier = Modifier
                            .align(AbsoluteAlignment.TopLeft)
                            .wrapContentSize(align = Alignment.TopStart, unbounded = true)
                            .graphicsLayer {
                                transformOrigin = TransformOrigin(0f, 0f)
                                translationX = transform.panX
                                translationY = transform.panY
                                scaleX = transform.zoom
                                scaleY = transform.zoom
                            }
                            .size(width = totalW, height = totalH),
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val edgeStartPx = EDGE_START_DP.dp.toPx()
                            val edgeEndPx = EDGE_END_DP.dp.toPx()
                            dag.edges.forEach { (fromId, toId) ->
                                val from = dag.placements[fromId] ?: return@forEach
                                val to = dag.placements[toId] ?: return@forEach
                                val startX = padXPx + (from.column + 0.5f) * cellWPx
                                val startY = padTopPx + from.level * cellHPx + edgeStartPx
                                val endX = padXPx + (to.column + 0.5f) * cellWPx
                                val endY = padTopPx + to.level * cellHPx + edgeEndPx
                                val detour = roadmapEdgeDetourColumns(dag, fromId, toId)
                                val path = Path().apply {
                                    moveTo(startX, startY)
                                    if (detour == 0f) {
                                        val midY = (startY + endY) / 2f
                                        cubicTo(startX, midY, endX, midY, endX, endY)
                                    } else {
                                        val ctrlX = (startX + endX) / 2f + detour * cellWPx
                                        val dy = endY - startY
                                        cubicTo(ctrlX, startY + dy * 0.3f, ctrlX, startY + dy * 0.7f, endX, endY)
                                    }
                                }
                                val completed = nodeById[fromId]?.state == RoadmapNodeState.DONE &&
                                    nodeById[toId]?.state != RoadmapNodeState.LOCKED
                                drawPath(
                                    path = path,
                                    color = if (completed) colors.primary.copy(alpha = 0.55f) else colors.outlineVariant,
                                    style = Stroke(
                                        width = 3.dp.toPx(),
                                        cap = StrokeCap.Round,
                                        pathEffect = if (completed) null else PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f),
                                    ),
                                )
                            }
                        }

                        nodes.forEach { node ->
                            val placement = dag.placements[node.id] ?: return@forEach
                            RoadmapStepBubble(
                                node = node,
                                stepNumber = stepNumberById[node.id],
                                totalSteps = totalCount,
                                contentLayoutDirection = outerLayoutDirection,
                                modifier = Modifier.offset(x = padX + cellW * placement.column, y = padTop + cellH * placement.level),
                                onClick = {
                                    when {
                                        node.isProbe || node.isGoal -> Unit
                                        node.state == RoadmapNodeState.LOCKED -> {
                                            scope.launch {
                                                snackbarHostState.currentSnackbarData?.dismiss()
                                                snackbarHostState.showSnackbar(strings.roadmapFinishEarlierFirst)
                                            }
                                        }
                                        else -> {
                                            reviewExpanded = false
                                            selectedStep = session.plan.firstOrNull { it.id == node.id }
                                        }
                                    }
                                },
                            )
                        }
                    }
                }

                val fitZoom = roadmapFitZoom(viewportW, viewportH, totalWPx, totalHPx)
                val isFitted = abs(transform.zoom - fitZoom) < 0.03f && fitZoom < 0.99f
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp),
                    shape = RoundedCornerShape(50),
                    color = colors.surfaceContainerLowest.copy(alpha = 0.94f),
                    border = BorderStroke(1.dp, colors.outlineVariant),
                    shadowElevation = 2.dp,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TextButton(
                            onClick = {
                                transform = applyRoadmapTransform(
                                    current = transform,
                                    centroidX = viewportW / 2f,
                                    centroidY = viewportH / 2f,
                                    panDeltaX = 0f,
                                    panDeltaY = 0f,
                                    zoomChange = 0.75f,
                                    viewportWidth = viewportW,
                                    viewportHeight = viewportH,
                                    contentWidth = totalWPx,
                                    contentHeight = totalHPx,
                                )
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        ) {
                            Text(
                                text = "−",
                                style = MaterialTheme.typography.titleSmall,
                                modifier = Modifier.clearAndSetSemantics { contentDescription = strings.roadmapZoomOutDesc },
                            )
                        }
                        TextButton(
                            onClick = {
                                transform = if (isFitted) {
                                    focusCurrentTransform()
                                } else {
                                    roadmapFitTransform(viewportW, viewportH, totalWPx, totalHPx)
                                }
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        ) {
                            Text(
                                text = if (isFitted) strings.roadmapOneToOne else strings.roadmapFit,
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.clearAndSetSemantics {
                                    contentDescription = if (isFitted) {
                                        strings.roadmapResetZoomDesc
                                    } else {
                                        strings.roadmapFitToScreenDesc
                                    }
                                },
                            )
                        }
                        TextButton(
                            onClick = {
                                transform = applyRoadmapTransform(
                                    current = transform,
                                    centroidX = viewportW / 2f,
                                    centroidY = viewportH / 2f,
                                    panDeltaX = 0f,
                                    panDeltaY = 0f,
                                    zoomChange = 1.33f,
                                    viewportWidth = viewportW,
                                    viewportHeight = viewportH,
                                    contentWidth = totalWPx,
                                    contentHeight = totalHPx,
                                )
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        ) {
                            Text(
                                text = "+",
                                style = MaterialTheme.typography.titleSmall,
                                modifier = Modifier.clearAndSetSemantics { contentDescription = strings.roadmapZoomInDesc },
                            )
                        }
                    }
                }
            }
        }
    }

    selectedStep?.let { step ->
        val latestRun = remember(session, step.id) { session.latestClosedRun(step.id) }
        val mastery = masteryByStep[step.id]
        val isResume = openRun?.stepId == step.id
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

        ModalBottomSheet(
            onDismissRequest = { selectedStep = null },
            sheetState = sheetState,
            containerColor = colors.surface,
            contentColor = colors.onSurface,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(
                    text = step.title,
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.semantics { heading() },
                )
                if (step.status == StepStatus.DONE && latestRun != null) {
                    val masteryText = mastery?.let { strings.roadmapMasteryPercent((it * 100f).roundToInt()) }
                        ?: strings.roadmapNodeStateLabel(RoadmapNodeState.DONE)
                    val attemptsText = if (latestRun.attempt > 1) " · ${strings.debriefAttempt(latestRun.attempt)}" else ""
                    Text(
                        text = "$masteryText$attemptsText",
                        style = MaterialTheme.typography.labelLarge,
                        color = if ((mastery ?: 1f) >= 0.7f) colors.tertiary else colors.primary,
                    )
                    latestRun.debrief?.summary?.takeIf { it.isNotBlank() }?.let { summary ->
                        Text(
                            text = summary,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceVariant,
                        )
                    }
                    if (reviewExpanded) {
                        val sliceItems = remember(session, latestRun) { session.transcript(json, latestRun) }
                        Surface(
                            modifier = Modifier.fillMaxWidth().heightIn(max = 260.dp),
                            shape = RoundedCornerShape(16.dp),
                            color = colors.background,
                            border = BorderStroke(1.dp, colors.outlineVariant),
                        ) {
                            LazyColumn(
                                contentPadding = PaddingValues(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                itemsIndexed(sliceItems, key = { _, item -> item.key }) { _, item ->
                                    when (item) {
                                        is TranscriptItem.Teacher -> Text(
                                            text = item.text,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.onBackground,
                                        )
                                        is TranscriptItem.Learner -> Text(
                                            text = strings.roadmapYouPrefix(item.text),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.primary,
                                        )
                                        is TranscriptItem.Asked -> Text(
                                            text = buildString {
                                                append(strings.roadmapQuestionPrefix(item.question.prompt))
                                                item.answer?.let {
                                                    append("\n")
                                                    append(strings.roadmapAnswerPrefix(displayAnswerOption(it.answer, strings)))
                                                }
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.onSurfaceVariant,
                                        )
                                        is TranscriptItem.Recorded -> Unit
                                    }
                                }
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        OutlinedButton(
                            onClick = { reviewExpanded = !reviewExpanded },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                            shape = RoundedCornerShape(50),
                        ) {
                            Text(if (reviewExpanded) strings.roadmapHideReview else strings.roadmapReview)
                        }
                        Button(
                            onClick = {
                                selectedStep = null
                                onRetryStep(step)
                            },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                            shape = RoundedCornerShape(50),
                        ) {
                            Text(strings.debriefRetryStep)
                        }
                    }
                } else {
                    if (isResume) {
                        Text(
                            text = strings.roadmapInProgressAttempt(openRun.attempt),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                        )
                    }
                    Button(
                        onClick = {
                            selectedStep = null
                            onContinueStep(step)
                        },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp),
                        shape = RoundedCornerShape(50),
                    ) {
                        Text(if (isResume) strings.roadmapResume else strings.continueLabel)
                    }
                }
            }
        }
    }
}

/** Edges leave a bubble below its circle (behind its opaque label pill) and enter the next level above its circle. */
private const val EDGE_START_DP = 66f
private const val EDGE_END_DP = 6f

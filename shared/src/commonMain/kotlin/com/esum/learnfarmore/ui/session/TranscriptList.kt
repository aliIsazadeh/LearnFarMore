package com.esum.learnfarmore.ui.session

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import com.esum.learnfarmore.agent.Question
import com.esum.learnfarmore.agent.QuestionKind
import com.esum.learnfarmore.ui.components.RichText
import com.esum.learnfarmore.ui.i18n.LocalStrings
import com.esum.learnfarmore.ui.session.components.AnsweredQuestionCard
import com.esum.learnfarmore.ui.session.components.GraphAddedBanner
import com.esum.learnfarmore.ui.session.components.StreamingTeacherBlock

@Composable
internal fun TranscriptList(
    items: List<TranscriptItem>,
    expandedAnsweredIds: Set<String>,
    onToggleAnsweredExpanded: (String) -> Unit,
    running: Boolean = false,
    streamingText: String = "",
    nestedScrollConnection: NestedScrollConnection? = null,
    modifier: Modifier = Modifier,
) {
    val visibleItems = remember(items) {
        var seenPending = false
        items.filter { item ->
            if (item is TranscriptItem.Asked && item.answer == null) {
                if (seenPending) false else true.also { seenPending = true }
            } else {
                true
            }
        }
    }
    val listState = rememberLazyListState()
    val hasStreaming = running && streamingText.isNotBlank()
    val totalCount = visibleItems.size + if (hasStreaming) 1 else 0
    val isNearBottom by remember {
        derivedStateOf {
            val info = listState.layoutInfo
            val lastVisible = info.visibleItemsInfo.lastOrNull()?.index ?: 0
            info.totalItemsCount == 0 || lastVisible >= info.totalItemsCount - 2
        }
    }
    LaunchedEffect(visibleItems.size, hasStreaming) {
        if (totalCount > 0 && isNearBottom) listState.animateScrollToItem(totalCount - 1)
    }
    LaunchedEffect(streamingText.length) {
        if (hasStreaming && totalCount > 0 && isNearBottom) {
            listState.scrollToItem(totalCount - 1, Int.MAX_VALUE)
        }
    }
    LazyColumn(
        modifier = modifier
            .fillMaxWidth()
            .let { if (nestedScrollConnection != null) it.nestedScroll(nestedScrollConnection) else it },
        state = listState,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(visibleItems, key = { it.key }) { item ->
            when (item) {
                is TranscriptItem.Learner -> LearnerBubble(item.text)
                is TranscriptItem.Teacher -> RichText(
                    text = item.text,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                is TranscriptItem.Asked -> {
                    val answer = item.answer
                    if (answer != null) {
                        val checkingWritten = running &&
                            item.question.kind == QuestionKind.WRITTEN &&
                            item.writtenGrade == null
                        AnsweredQuestionCard(
                            question = item.question,
                            answer = answer,
                            expanded = item.key in expandedAnsweredIds,
                            onToggleExpand = { onToggleAnsweredExpanded(item.key) },
                            writtenGrade = item.writtenGrade,
                            isCheckingAnswer = checkingWritten,
                        )
                    } else {
                        PendingChatQuestionCard(item.question)
                    }
                }
                is TranscriptItem.Recorded -> GraphAddedBanner(item.statement)
            }
        }
        if (hasStreaming) {
            item(key = "streaming-teacher") {
                StreamingTeacherBlock(streamingText)
            }
        }
    }
}

@Composable
private fun LearnerBubble(text: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.widthIn(max = 310.dp),
        ) {
            Text(
                text = text,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                style = MaterialTheme.typography.bodyLarge,
            )
        }
    }
}

@Composable
private fun PendingChatQuestionCard(question: Question) {
    val colors = MaterialTheme.colorScheme
    val strings = LocalStrings.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colors.surfaceContainerLowest,
        border = BorderStroke(1.dp, colors.outlineVariant),
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = purposeLabel(question.purpose, strings).uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = colors.primary,
            )
            RichText(
                text = question.prompt,
                style = MaterialTheme.typography.titleSmall,
                color = colors.onSurface,
            )
        }
    }
}

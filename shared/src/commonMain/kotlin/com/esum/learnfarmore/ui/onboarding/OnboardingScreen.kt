package com.esum.learnfarmore.ui.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.esum.learnfarmore.ui.i18n.AppStrings
import com.esum.learnfarmore.ui.i18n.LocalStrings
import com.esum.learnfarmore.ui.i18n.StringsEn

internal data class OnboardingPage(val title: String, val body: String)

internal fun onboardingPages(strings: AppStrings = StringsEn): List<OnboardingPage> = listOf(
    OnboardingPage(strings.onboardingPage1Title, strings.onboardingPage1Body),
    OnboardingPage(strings.onboardingPage2Title, strings.onboardingPage2Body),
    OnboardingPage(strings.onboardingPage3Title, strings.onboardingPage3Body),
)

internal val onboardingPages: List<OnboardingPage> get() = onboardingPages(StringsEn)

/** First run only: a key is needed, none is stored, and the learner has no sessions yet. */
fun shouldShowOnboarding(requiresApiKey: Boolean, hasStoredKey: Boolean, sessionCount: Int): Boolean =
    requiresApiKey && !hasStoredKey && sessionCount == 0

/** [onFinish] receives true when the learner wants to go straight to Settings to add a key. */
@Composable
fun OnboardingScreen(onFinish: (openSettings: Boolean) -> Unit) {
    val strings = LocalStrings.current
    val onboardingPages = onboardingPages(strings)
    var index by rememberSaveable { mutableIntStateOf(0) }
    val page = onboardingPages[index]
    val last = index == onboardingPages.lastIndex
    Column(
        modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = { onFinish(false) }) { Text(strings.onboardingSkip) }
        }
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(page.title, style = MaterialTheme.typography.headlineMedium)
            Text(page.body, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                onboardingPages.indices.forEach { i ->
                    Box(
                        Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (i == index) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                    )
                }
            }
            Spacer(Modifier.height(20.dp))
            Button(
                onClick = { if (last) onFinish(true) else index++ },
                modifier = Modifier.fillMaxWidth(),
            ) { Text(if (last) strings.onboardingAddApiKey else strings.onboardingNext) }
            if (index > 0) TextButton(onClick = { index-- }) { Text(strings.onboardingBack) }
        }
    }
}

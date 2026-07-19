package com.treemonitoring.ui.onboarding

import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

data class OnboardingPage(val title: String, val description: String, val emoji: String)

private val onboardingPages = listOf(
    OnboardingPage("Monitor Forest Health", "Track and monitor the health of trees in your area using AI-powered detection.", "\uD83C\uDF33"),
    OnboardingPage("AI-Powered Detection", "Snap a photo and our AI will analyze health and detect diseases.", "\uD83E\uDD16"),
    OnboardingPage("Community Driven", "Collaborate with foresters and conservationists to protect urban forests.", "\uD83E\uDD1D")
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(onGetStarted: () -> Unit, viewModel: OnboardingViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { onboardingPages.size })
    val scope = CoroutineScope(Dispatchers.Main)

    Column(modifier = Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(modifier = Modifier.height(48.dp))
        HorizontalPager(state = pagerState, modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) { page ->
            val p = onboardingPages[page]
            Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = p.emoji, style = MaterialTheme.typography.displayLarge)
                Spacer(modifier = Modifier.height(32.dp))
                Text(text = p.title, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onBackground)
                Spacer(modifier = Modifier.height(16.dp))
                Text(text = p.description, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            repeat(onboardingPages.size) { index ->
                Box(modifier = Modifier.padding(4.dp).size(if (pagerState.currentPage == index) 10.dp else 8.dp).clip(CircleShape).background(if (pagerState.currentPage == index) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline))
            }
        }
        Spacer(modifier = Modifier.height(32.dp))
        Button(onClick = { if (pagerState.currentPage < onboardingPages.size - 1) scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) } else onGetStarted() }, modifier = Modifier.fillMaxWidth()) { Text(if (pagerState.currentPage < onboardingPages.size - 1) "Next" else "Get Started") }
        if (pagerState.currentPage < onboardingPages.size - 1) TextButton(onClick = onGetStarted) { Text("Skip") }
    }
}

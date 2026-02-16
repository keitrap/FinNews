package com.finnews.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.finnews.app.model.NewsArticle
import com.finnews.app.model.Sentiment
import com.finnews.app.ui.theme.FinNewsTheme
import com.finnews.app.viewmodel.NewsViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FinNewsTheme {
                FinNewsApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinNewsApp(newsViewModel: NewsViewModel = viewModel()) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("FinNews AI") }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            MarketPulseCard()

            Spacer(modifier = Modifier.height(8.dp))
            TopicSection(newsViewModel = newsViewModel)

            Spacer(modifier = Modifier.height(10.dp))
            SmartBriefToggle(
                enabled = newsViewModel.isSmartBriefEnabled,
                onToggle = newsViewModel::toggleSmartBrief
            )

            Spacer(modifier = Modifier.height(10.dp))
            StoryFeed(
                stories = newsViewModel.stories,
                showAiTakeaway = newsViewModel.isSmartBriefEnabled,
                onBookmark = newsViewModel::toggleBookmark
            )
        }
    }
}

@Composable
private fun MarketPulseCard() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text("Market Pulse", fontWeight = FontWeight.Bold)
            Text("S&P 500 +0.7% · Nasdaq +1.1% · VIX -4.6%", style = MaterialTheme.typography.bodyMedium)
            Text(
                "AI Forecast: Momentum remains positive, but expect volatility near earnings.",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun TopicSection(newsViewModel: NewsViewModel) {
    Text("Personalized Topics", fontWeight = FontWeight.SemiBold)
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        newsViewModel.topics.forEach { topic ->
            val isSelected = newsViewModel.selectedTopic == topic
            AssistChip(
                onClick = { newsViewModel.onTopicSelected(topic) },
                label = { Text(topic) },
                colors = AssistChipDefaults.assistChipColors(
                    containerColor = if (isSelected) {
                        MaterialTheme.colorScheme.secondaryContainer
                    } else {
                        MaterialTheme.colorScheme.surface
                    }
                )
            )
        }
    }
}

@Composable
private fun SmartBriefToggle(enabled: Boolean, onToggle: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text("Smart Briefs", fontWeight = FontWeight.SemiBold)
            Text("One-line AI insights for faster decisions", style = MaterialTheme.typography.bodySmall)
        }
        Switch(checked = enabled, onCheckedChange = { onToggle() })
    }
}

@Composable
private fun StoryFeed(
    stories: List<NewsArticle>,
    showAiTakeaway: Boolean,
    onBookmark: (NewsArticle) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(stories, key = { it.id }) { article ->
            StoryCard(article = article, showAiTakeaway = showAiTakeaway, onBookmark = onBookmark)
        }
    }
}

@Composable
private fun StoryCard(
    article: NewsArticle,
    showAiTakeaway: Boolean,
    onBookmark: (NewsArticle) -> Unit
) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(article.source, style = MaterialTheme.typography.labelMedium)
                Text("${article.publishedMinutesAgo}m ago", style = MaterialTheme.typography.labelSmall)
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(article.title, fontWeight = FontWeight.Bold)
            Text(article.summary, style = MaterialTheme.typography.bodySmall)

            if (showAiTakeaway) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "AI Insight: ${article.aiTakeaway}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            SentimentBadge(article.sentiment)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(if (article.isBookmarked) "Saved" else "Save")
                IconButton(onClick = { onBookmark(article) }) {
                    Text(if (article.isBookmarked) "★" else "☆")
                }
            }
        }
    }
}

@Composable
private fun SentimentBadge(sentiment: Sentiment) {
    val (label, color) = when (sentiment) {
        Sentiment.POSITIVE -> "Bullish" to Color(0xFF1B8A3A)
        Sentiment.NEUTRAL -> "Neutral" to Color(0xFF7A6F00)
        Sentiment.NEGATIVE -> "Bearish" to Color(0xFFAD2C2C)
    }
    Text(
        text = label,
        modifier = Modifier
            .background(color.copy(alpha = 0.15f), shape = MaterialTheme.shapes.small)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        color = color,
        style = MaterialTheme.typography.labelSmall
    )
}

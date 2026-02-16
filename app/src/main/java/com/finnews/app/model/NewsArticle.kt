package com.finnews.app.model

data class NewsArticle(
    val id: String,
    val title: String,
    val source: String,
    val summary: String,
    val aiTakeaway: String,
    val sentiment: Sentiment,
    val sectors: List<String>,
    val publishedMinutesAgo: Int,
    val isBookmarked: Boolean = false
)

enum class Sentiment {
    POSITIVE,
    NEUTRAL,
    NEGATIVE
}

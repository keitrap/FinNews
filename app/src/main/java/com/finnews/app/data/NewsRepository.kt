package com.finnews.app.data

import com.finnews.app.model.NewsArticle
import com.finnews.app.model.Sentiment

class NewsRepository {
    fun getTopStories(): List<NewsArticle> = listOf(
        NewsArticle(
            id = "1",
            title = "Federal Reserve Signals Rate Pause Amid Cooling Inflation",
            source = "MarketWire",
            summary = "Policy makers hinted at a near-term hold while watching labor and services inflation.",
            aiTakeaway = "Lower volatility likely for banks, but growth stocks may regain momentum.",
            sentiment = Sentiment.POSITIVE,
            sectors = listOf("Macro", "Banking", "Tech"),
            publishedMinutesAgo = 18
        ),
        NewsArticle(
            id = "2",
            title = "Oil Slides 3% as Supply Outlook Improves",
            source = "Global Energy Desk",
            summary = "New shipping routes and production guidance pushed crude prices lower.",
            aiTakeaway = "Airlines and logistics could benefit if fuel weakness persists.",
            sentiment = Sentiment.NEUTRAL,
            sectors = listOf("Energy", "Transport"),
            publishedMinutesAgo = 42
        ),
        NewsArticle(
            id = "3",
            title = "Chipmakers Rally on Strong AI Server Demand",
            source = "TechMarkets",
            summary = "Major suppliers reported accelerating order books for next-generation accelerators.",
            aiTakeaway = "Semis remain leadership group, but valuation risk is rising.",
            sentiment = Sentiment.POSITIVE,
            sectors = listOf("Semiconductors", "AI"),
            publishedMinutesAgo = 55
        )
    )

    fun trendingTopics(): List<String> = listOf(
        "Fed",
        "AI",
        "Gold",
        "EV",
        "Crypto",
        "Earnings"
    )
}

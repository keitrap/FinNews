package com.finnews.app.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.finnews.app.data.NewsRepository
import com.finnews.app.model.NewsArticle

class NewsViewModel(
    private val repository: NewsRepository = NewsRepository()
) : ViewModel() {

    var selectedTopic by mutableStateOf("All")
        private set

    var isSmartBriefEnabled by mutableStateOf(true)
        private set

    var stories by mutableStateOf(repository.getTopStories())
        private set

    val topics = listOf("All") + repository.trendingTopics()

    fun onTopicSelected(topic: String) {
        selectedTopic = topic
        stories = if (topic == "All") {
            repository.getTopStories()
        } else {
            repository.getTopStories().filter { topic in it.sectors || topic in it.title }
        }
    }

    fun toggleBookmark(article: NewsArticle) {
        stories = stories.map {
            if (it.id == article.id) it.copy(isBookmarked = !it.isBookmarked) else it
        }
    }

    fun toggleSmartBrief() {
        isSmartBriefEnabled = !isSmartBriefEnabled
    }
}

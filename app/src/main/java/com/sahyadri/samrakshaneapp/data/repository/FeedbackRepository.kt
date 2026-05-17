package com.sahyadri.samrakshaneapp.data.repository

import com.sahyadri.samrakshaneapp.data.local.FeedbackDao
import com.sahyadri.samrakshaneapp.data.local.FeedbackEntity
import kotlinx.coroutines.flow.Flow

class FeedbackRepository(
    private val feedbackDao: FeedbackDao
) {
    val feedback: Flow<List<FeedbackEntity>> = feedbackDao.observeFeedback()

    suspend fun submit(userId: String, userName: String, content: String, rating: Int) {
        feedbackDao.insert(
            FeedbackEntity(
                userId = userId,
                userName = userName,
                content = content.trim(),
                rating = rating.coerceIn(1, 5)
            )
        )
    }
}

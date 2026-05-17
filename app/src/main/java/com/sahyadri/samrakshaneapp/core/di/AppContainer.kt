package com.sahyadri.samrakshaneapp.core.di

import android.content.Context
import com.sahyadri.samrakshaneapp.data.local.AppDatabase
import com.sahyadri.samrakshaneapp.data.repository.AuthRepository
import com.sahyadri.samrakshaneapp.data.repository.FeedbackRepository
import com.sahyadri.samrakshaneapp.data.repository.ReportRepository
import com.sahyadri.samrakshaneapp.data.repository.UserRepository
import com.sahyadri.samrakshaneapp.domain.EcoBotChat
import com.sahyadri.samrakshaneapp.domain.FormatPromptUseCase
import com.sahyadri.samrakshaneapp.domain.SyncOfflineReportsUseCase
import com.sahyadri.samrakshaneapp.services.FirebaseProvider
import com.sahyadri.samrakshaneapp.services.LocationTracker

class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    private val database = AppDatabase.getInstance(appContext)

    val authRepository = AuthRepository(database.userDao(), FirebaseProvider.auth)
    val userRepository = UserRepository(database.userDao())
    val reportRepository = ReportRepository(
        context = appContext,
        reportDao = database.reportDao(),
        firestore = FirebaseProvider.firestore,
        storage = FirebaseProvider.storage
    )
    val feedbackRepository = FeedbackRepository(database.feedbackDao())
    val locationTracker = LocationTracker(appContext)
    val syncOfflineReportsUseCase = SyncOfflineReportsUseCase(reportRepository)
    val ecoBotChat = EcoBotChat(FormatPromptUseCase())
}

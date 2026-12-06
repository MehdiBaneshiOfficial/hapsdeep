package com.lifecore.app

import com.lifecore.app.data.settings.SettingsRepository

class AppContainer(application: LifeCoreApplication) {
    val timeProvider = application.timeProvider
    val activityRepository = application.activityRepository
    val goalRepository = application.goalRepository
    val calculateDashboardSummary = application.calculateDashboardSummary
    val settingsRepository = SettingsRepository(application)
}
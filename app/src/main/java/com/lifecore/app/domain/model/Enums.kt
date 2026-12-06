package com.lifecore.app.domain.model

/** Categories are persisted by stable enum name, while labels live in Persian resources. */
enum class ActivityCategory {
    WORK,
    STUDY,
    PROGRAMMING,
    EXERCISE,
    SLEEP,
    REST,
    ENTERTAINMENT,
    PERSONAL,
    OTHER,
}

enum class ActivityPriority {
    LOW,
    MEDIUM,
    HIGH,
}

enum class ActivityStatus {
    PENDING,
    COMPLETED,
    SKIPPED,
}

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
}
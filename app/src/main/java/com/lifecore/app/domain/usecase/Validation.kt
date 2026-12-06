package com.lifecore.app.domain.usecase

import com.lifecore.app.domain.model.ActivityDraft
import com.lifecore.app.domain.model.GoalDraft

enum class ValidationError {
    TITLE_REQUIRED,
    INVALID_TIME_RANGE,
    INVALID_TARGET,
    INVALID_PROGRESS,
}

object ActivityValidator {
    fun validate(draft: ActivityDraft): ValidationError? {
        if (draft.title.isBlank()) return ValidationError.TITLE_REQUIRED
        if (draft.startMinute !in 0 until 1440) return ValidationError.INVALID_TIME_RANGE
        if (draft.endMinute !in 1..1440) return ValidationError.INVALID_TIME_RANGE
        if (draft.endMinute <= draft.startMinute) return ValidationError.INVALID_TIME_RANGE
        return null
    }
}

object GoalValidator {
    fun validate(draft: GoalDraft): ValidationError? {
        if (draft.title.isBlank()) return ValidationError.TITLE_REQUIRED
        val target = draft.targetQuantity
        if (target != null && target <= 0) return ValidationError.INVALID_TARGET
        if (draft.currentProgress < 0) return ValidationError.INVALID_PROGRESS
        if (target != null && draft.currentProgress > target) return ValidationError.INVALID_PROGRESS
        return null
    }
}
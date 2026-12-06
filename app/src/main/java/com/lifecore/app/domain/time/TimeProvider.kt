package com.lifecore.app.domain.time

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

interface TimeProvider {
    fun now(): LocalDateTime
    fun zoneId(): ZoneId
    fun today(): LocalDate = now().toLocalDate()
}

class SystemTimeProvider(
    private val zoneId: ZoneId = ZoneId.systemDefault(),
) : TimeProvider {
    override fun now(): LocalDateTime = LocalDateTime.now(zoneId)
    override fun zoneId(): ZoneId = zoneId
}
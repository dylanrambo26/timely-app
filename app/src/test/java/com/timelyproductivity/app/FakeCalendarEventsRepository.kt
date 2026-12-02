package com.timelyproductivity.app

import com.timelyproductivity.app.data.calendar.CalendarEvent
import com.timelyproductivity.app.data.calendar.CalendarEventsRepository
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

class FakeCalendarEventsRepository : CalendarEventsRepository {
    val events = mutableMapOf<Int, CalendarEvent>()

    override suspend fun insertCalendarEvent(event: CalendarEvent): Int {
        TODO("Not yet implemented")
    }

    override suspend fun updateCalendarEvent(event: CalendarEvent) {
        TODO("Not yet implemented")
    }

    override suspend fun deleteCalendarEvent(event: CalendarEvent) {
        TODO("Not yet implemented")
    }

    override suspend fun getEventByDate(date: LocalDate): CalendarEvent? {
        return events.values.firstOrNull { it.date == date }
    }

    override fun getEventByDateFlow(date: LocalDate): Flow<CalendarEvent?> {
        TODO("Not yet implemented")
    }

    override suspend fun getEventById(eventId: Int): CalendarEvent? {
        return events[eventId]
    }

    private var nextEventId = 1

    override suspend fun getOrCreateEventIdForDate(
        date: LocalDate
    ): Int {
        val existingEvent = events.values.firstOrNull {
            it.date == date
        }

        if (existingEvent != null) {
            return existingEvent.eventId
        }

        val newEvent = CalendarEvent(
            eventId = nextEventId++,
            date = date
        )

        events[newEvent.eventId] = newEvent
        return newEvent.eventId
    }
}
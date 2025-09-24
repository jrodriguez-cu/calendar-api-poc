package com.abaltatech.calendar_poc.data.calendar

data class CalendarInfo(
    val id: Long,
    val name: String,
    val accountName: String?,
    val accountType: String?,
    val ownerAccount: String?,
    val color: Int?,
    val isVisible: Boolean,
    val isSyncEnabled: Boolean
)

data class EventInfo(
    val id: Long,
    val calendarId: Long,
    val title: String?,
    val description: String?,
    val location: String?,
    val startMillis: Long?,
    val endMillis: Long?,
    val allDay: Boolean,
    val status: Int?,
    val transparency: Int?,
    val rrule: String?,
    val rdate: String?,
    val exdate: String?,
    val color: Int?,
    val url: String?
)

data class ReminderInfo(
    val eventId: Long,
    val minutes: Int,
    val method: Int
)

data class AttendeeInfo(
    val eventId: Long,
    val name: String?,
    val email: String?,
    val status: Int?
)



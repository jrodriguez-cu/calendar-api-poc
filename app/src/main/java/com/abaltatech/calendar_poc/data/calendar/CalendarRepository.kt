package com.abaltatech.calendar_poc.data.calendar

import android.content.ContentResolver
import android.content.Context
import android.database.Cursor
import android.net.Uri
import android.provider.CalendarContract
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

interface CalendarRepository {
    fun getCalendars(): List<CalendarInfo>
    fun getEvents(
        calendarId: Long? = null,
        startMillis: Long? = null,
        endMillis: Long? = null
    ): List<EventInfo>
    fun getReminders(eventId: Long): List<ReminderInfo>
    fun getAttendees(eventId: Long): List<AttendeeInfo>
}

class CalendarRepositoryImpl @Inject constructor(
    @ApplicationContext private val appContext: Context
) : CalendarRepository {

    private val resolver: ContentResolver get() = appContext.contentResolver

    override fun getCalendars(): List<CalendarInfo> {
        val uri: Uri = CalendarContract.Calendars.CONTENT_URI
        val projection = arrayOf(
            CalendarContract.Calendars._ID,
            CalendarContract.Calendars.CALENDAR_DISPLAY_NAME,
            CalendarContract.Calendars.ACCOUNT_NAME,
            CalendarContract.Calendars.ACCOUNT_TYPE,
            CalendarContract.Calendars.OWNER_ACCOUNT,
            CalendarContract.Calendars.CALENDAR_COLOR,
            CalendarContract.Calendars.VISIBLE,
            CalendarContract.Calendars.SYNC_EVENTS
        )
        val result = mutableListOf<CalendarInfo>()
        
        // Query ALL calendars including hidden ones and subcalendars (OOO, PTO, etc)
        val selection = null // No filter to get ALL calendars
        resolver.query(uri, projection, selection, null, CalendarContract.Calendars.CALENDAR_DISPLAY_NAME + " ASC")?.use { cursor ->
            Log.d("CalendarRepo", "Found ${cursor.count} calendars")
            while (cursor.moveToNext()) {
                val calendar = CalendarInfo(
                    id = cursor.getLong(0),
                    name = cursor.getStringOrNull(1) ?: "",
                    accountName = cursor.getStringOrNull(2),
                    accountType = cursor.getStringOrNull(3),
                    ownerAccount = cursor.getStringOrNull(4),
                    color = cursor.getIntOrNull(5),
                    isVisible = cursor.getInt(6) == 1,
                    isSyncEnabled = cursor.getInt(7) == 1
                )
                android.util.Log.d("CalendarRepo", "Calendar: ${calendar.name} (ID: ${calendar.id}, Visible: ${calendar.isVisible})")
                result.add(calendar)
            }
        }
        Log.d("CalendarRepo", "Returning ${result.size} calendars")
        return result
    }

    override fun getEvents(calendarId: Long?, startMillis: Long?, endMillis: Long?): List<EventInfo> {
        // Use Instances to get ALL recurring events expanded
        val start = startMillis ?: (System.currentTimeMillis() - 365L * 24 * 60 * 60 * 1000) // 1 year ago
        val end = endMillis ?: (System.currentTimeMillis() + 365L * 24 * 60 * 60 * 1000) // 1 year ahead
        
        val uri = CalendarContract.Instances.CONTENT_URI.buildUpon()
            .appendPath(start.toString())
            .appendPath(end.toString())
            .build()
            
        val projection = arrayOf(
            CalendarContract.Instances.EVENT_ID,
            CalendarContract.Instances.CALENDAR_ID,
            CalendarContract.Instances.TITLE,
            CalendarContract.Instances.DESCRIPTION,
            CalendarContract.Instances.EVENT_LOCATION,
            CalendarContract.Instances.BEGIN,
            CalendarContract.Instances.END,
            CalendarContract.Instances.ALL_DAY,
            CalendarContract.Instances.STATUS,
            CalendarContract.Instances.AVAILABILITY,
            CalendarContract.Events.RRULE,
            CalendarContract.Events.RDATE,
            CalendarContract.Events.EXDATE,
            CalendarContract.Instances.EVENT_COLOR
        )
        
        val selection = if (calendarId != null) "${CalendarContract.Instances.CALENDAR_ID} = ?" else null
        val selectionArgs = if (calendarId != null) arrayOf(calendarId.toString()) else null
        
        val result = mutableListOf<EventInfo>()
        Log.d("CalendarRepo", "Querying instances from ${java.util.Date(start)} to ${java.util.Date(end)}, calendarId: $calendarId")
        
        resolver.query(uri, projection, selection, selectionArgs, CalendarContract.Instances.BEGIN + " ASC")?.use { cursor ->
             Log.d("CalendarRepo", "Found ${cursor.count} event instances")
            while (cursor.moveToNext()) {
                val event = EventInfo(
                    id = cursor.getLong(0),
                    calendarId = cursor.getLong(1),
                    title = cursor.getStringOrNull(2),
                    description = cursor.getStringOrNull(3),
                    location = cursor.getStringOrNull(4),
                    startMillis = cursor.getLongOrNull(5),
                    endMillis = cursor.getLongOrNull(6),
                    allDay = (cursor.getIntOrNull(7) ?: 0) == 1,
                    status = cursor.getIntOrNull(8),
                    transparency = cursor.getIntOrNull(9),
                    rrule = cursor.getStringOrNull(10),
                    rdate = cursor.getStringOrNull(11),
                    exdate = cursor.getStringOrNull(12),
                    color = cursor.getIntOrNull(13),
                    url = null
                )
               Log.d("CalendarRepo", "Instance: ${event.title}, Start: ${event.startMillis?.let { java.util.Date(it) }}, CalID: ${event.calendarId}")
                result.add(event)
            }
        }
        Log.d("CalendarRepo", "Returning ${result.size} event instances")
        return result
    }

    override fun getReminders(eventId: Long): List<ReminderInfo> {
        val uri: Uri = CalendarContract.Reminders.CONTENT_URI
        val projection = arrayOf(
            CalendarContract.Reminders.EVENT_ID,
            CalendarContract.Reminders.MINUTES,
            CalendarContract.Reminders.METHOD
        )
        val result = mutableListOf<ReminderInfo>()
        resolver.query(
            uri,
            projection,
            "${CalendarContract.Reminders.EVENT_ID} = ?",
            arrayOf(eventId.toString()),
            null
        )?.use { cursor ->
            while (cursor.moveToNext()) {
                result.add(
                    ReminderInfo(
                        eventId = cursor.getLong(0),
                        minutes = cursor.getInt(1),
                        method = cursor.getInt(2)
                    )
                )
            }
        }
        return result
    }

    override fun getAttendees(eventId: Long): List<AttendeeInfo> {
        val uri: Uri = CalendarContract.Attendees.CONTENT_URI
        val projection = arrayOf(
            CalendarContract.Attendees.EVENT_ID,
            CalendarContract.Attendees.ATTENDEE_NAME,
            CalendarContract.Attendees.ATTENDEE_EMAIL,
            CalendarContract.Attendees.ATTENDEE_STATUS
        )
        val result = mutableListOf<AttendeeInfo>()
        resolver.query(
            uri,
            projection,
            "${CalendarContract.Attendees.EVENT_ID} = ?",
            arrayOf(eventId.toString()),
            null
        )?.use { cursor ->
            while (cursor.moveToNext()) {
                result.add(
                    AttendeeInfo(
                        eventId = cursor.getLong(0),
                        name = cursor.getStringOrNull(1),
                        email = cursor.getStringOrNull(2),
                        status = cursor.getIntOrNull(3)
                    )
                )
            }
        }
        return result
    }
}

private fun Cursor.getIntOrNull(index: Int): Int? = if (isNull(index)) null else getInt(index)
private fun Cursor.getLongOrNull(index: Int): Long? = if (isNull(index)) null else getLong(index)
private fun Cursor.getStringOrNull(index: Int): String? = if (isNull(index)) null else getString(index)



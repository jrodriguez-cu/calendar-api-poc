package com.abaltatech.calendar_poc.sync

import android.app.job.JobParameters
import android.app.job.JobService
import android.net.Uri
import android.provider.CalendarContract
import android.util.Log
import com.abaltatech.calendar_poc.data.calendar.CalendarRepository
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlin.concurrent.thread

@AndroidEntryPoint
class CalendarSyncJobService : JobService() {

    @Inject lateinit var repository: CalendarRepository

    override fun onStartJob(params: JobParameters?): Boolean {
        thread {
            try {
                // Simple sync action: trigger a read to refresh caches/UI layers as POC
                repository.getCalendars()
                repository.getEvents()
            } catch (e: Exception) {
                Log.e("CalendarSyncJobService", "Sync error", e)
            } finally {
                jobFinished(params, false)
            }
        }
        return true
    }

    override fun onStopJob(params: JobParameters?): Boolean = true

    companion object {
        val CALENDARS_URI: Uri = CalendarContract.Calendars.CONTENT_URI
        val EVENTS_URI: Uri = CalendarContract.Events.CONTENT_URI
        val REMINDERS_URI: Uri = CalendarContract.Reminders.CONTENT_URI
        val ATTENDEES_URI: Uri = CalendarContract.Attendees.CONTENT_URI
    }
}



package com.abaltatech.calendar_poc.sync

import android.app.job.JobInfo
import android.app.job.JobScheduler
import android.content.ComponentName
import android.content.Context
import android.os.PersistableBundle
import android.provider.CalendarContract

object CalendarJobScheduler {
    private const val JOB_ID = 1001

    fun schedule(context: Context) {
        val component = ComponentName(context, CalendarSyncJobService::class.java)
        val builder = JobInfo.Builder(JOB_ID, component)
            .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
            .addTriggerContentUri(JobInfo.TriggerContentUri(CalendarContract.Calendars.CONTENT_URI, 0))
            .addTriggerContentUri(JobInfo.TriggerContentUri(CalendarContract.Events.CONTENT_URI, 0))
            .addTriggerContentUri(JobInfo.TriggerContentUri(CalendarContract.Reminders.CONTENT_URI, 0))
            .addTriggerContentUri(JobInfo.TriggerContentUri(CalendarContract.Attendees.CONTENT_URI, 0))

        val extras = PersistableBundle()
        builder.setExtras(extras)

        val scheduler = context.getSystemService(Context.JOB_SCHEDULER_SERVICE) as JobScheduler
        scheduler.schedule(builder.build())
    }
}



package com.abaltatech.calendar_poc.data.calendar

import android.database.ContentObserver
import android.net.Uri
import android.os.Handler
import android.os.Looper

class CalendarContentObserver(
    private val onCalendarChanged: () -> Unit
) : ContentObserver(Handler(Looper.getMainLooper())) {

    override fun onChange(selfChange: Boolean, uri: Uri?) {
        super.onChange(selfChange, uri)
        onCalendarChanged()
    }
}
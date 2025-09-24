package com.abaltatech.calendar_poc.presentation

import android.content.Context
import android.provider.CalendarContract
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abaltatech.calendar_poc.data.calendar.AttendeeInfo
import com.abaltatech.calendar_poc.data.calendar.CalendarContentObserver
import com.abaltatech.calendar_poc.data.calendar.CalendarInfo
import com.abaltatech.calendar_poc.data.calendar.CalendarRepository
import com.abaltatech.calendar_poc.data.calendar.EventInfo
import com.abaltatech.calendar_poc.data.calendar.ReminderInfo
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class CalendarUiState(
    val calendars: List<CalendarInfo> = emptyList(),
    val selectedCalendarId: Long? = null,
    val events: List<EventInfo> = emptyList(),
    val remindersByEvent: Map<Long, List<ReminderInfo>> = emptyMap(),
    val attendeesByEvent: Map<Long, List<AttendeeInfo>> = emptyMap(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class CalendarViewModel @Inject constructor(
    private val repository: CalendarRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(CalendarUiState())
    val uiState: StateFlow<CalendarUiState> = _uiState
    
    private val contentObserver = CalendarContentObserver {
        refreshData()
    }
    
    private var isObserverRegistered = false
    
    fun registerContentObserver() {
        if (!isObserverRegistered) {
            context.contentResolver.registerContentObserver(
                CalendarContract.Calendars.CONTENT_URI,
                true,
                contentObserver
            )
            context.contentResolver.registerContentObserver(
                CalendarContract.Events.CONTENT_URI,
                true,
                contentObserver
            )
            isObserverRegistered = true
        }
    }
    
    private fun refreshData() {
        loadCalendars()
        if (_uiState.value.selectedCalendarId == null) {
            loadAllEvents()
        } else {
            loadEvents()
        }
    }
    
    override fun onCleared() {
        super.onCleared()
        if (isObserverRegistered) {
            context.contentResolver.unregisterContentObserver(contentObserver)
        }
    }

    fun loadCalendars() {
        registerContentObserver() // Register ONLY after permission is granted
        android.util.Log.d("CalendarViewModel", "Starting to load calendars")
        _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
        viewModelScope.launch(Dispatchers.IO) {
            runCatching { repository.getCalendars() }
                .onSuccess { calendars ->
                    android.util.Log.d("CalendarViewModel", "Successfully loaded ${calendars.size} calendars")
                    _uiState.value = _uiState.value.copy(
                        calendars = calendars,
                        isLoading = false
                    )
                }
                .onFailure { e ->
                    android.util.Log.e("CalendarViewModel", "Failed to load calendars: ${e.message}", e)
                    _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = e.message)
                }
        }
    }

    fun selectCalendar(calendarId: Long?) {
        _uiState.value = _uiState.value.copy(selectedCalendarId = calendarId)
        if (calendarId == null) {
            loadAllEvents()
        } else {
            loadEvents()
        }
    }

    fun loadEvents(calendarId: Long? = null, startMillis: Long? = null, endMillis: Long? = null) {
        _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
        viewModelScope.launch(Dispatchers.IO) {
            runCatching { repository.getEvents(calendarId, startMillis, endMillis) }
                .onSuccess { events ->
                    val reminders = events.associate { it.id to repository.getReminders(it.id) }
                    val attendees = events.associate { it.id to repository.getAttendees(it.id) }
                    _uiState.value = _uiState.value.copy(
                        events = events,
                        remindersByEvent = reminders,
                        attendeesByEvent = attendees,
                        isLoading = false
                    )
                }
                .onFailure { e ->
                    _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = e.message)
                }
        }
    }

    fun loadAllEvents() {
        _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null, selectedCalendarId = null)
        viewModelScope.launch(Dispatchers.IO) {
            runCatching { repository.getEvents(null, null, null) }
                .onSuccess { events ->
                    val reminders = events.associate { it.id to repository.getReminders(it.id) }
                    val attendees = events.associate { it.id to repository.getAttendees(it.id) }
                    _uiState.value = _uiState.value.copy(
                        events = events,
                        remindersByEvent = reminders,
                        attendeesByEvent = attendees,
                        isLoading = false
                    )
                }
                .onFailure { e ->
                    _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = e.message)
                }
        }
    }
    
    fun loadRecentEvents() {
        _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null, selectedCalendarId = null)
        viewModelScope.launch(Dispatchers.IO) {
            runCatching { repository.getEvents(null, System.currentTimeMillis(), null) }
                .onSuccess { events ->
                    val reminders = events.associate { it.id to repository.getReminders(it.id) }
                    val attendees = events.associate { it.id to repository.getAttendees(it.id) }
                    _uiState.value = _uiState.value.copy(
                        events = events,
                        remindersByEvent = reminders,
                        attendeesByEvent = attendees,
                        isLoading = false
                    )
                }
                .onFailure { e ->
                    _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = e.message)
                }
        }
    }
}



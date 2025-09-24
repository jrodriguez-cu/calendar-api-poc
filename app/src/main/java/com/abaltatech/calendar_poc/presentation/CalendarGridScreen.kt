package com.abaltatech.calendar_poc.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilterChip
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp 
import androidx.hilt.navigation.compose.hiltViewModel
import com.abaltatech.calendar_poc.data.calendar.EventInfo
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import android.Manifest
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun CalendarGridScreen(viewModel: CalendarViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    var currentMonth by remember { mutableStateOf(Calendar.getInstance()) }
    var selectedDate by remember { mutableStateOf<Calendar?>(null) }
    var selectedCalendarId by remember { mutableStateOf<Long?>(null) }
    val readCalendarPermission = rememberPermissionState(Manifest.permission.READ_CALENDAR)
    
    LaunchedEffect(Unit) {
        if (readCalendarPermission.status.isGranted) {
            viewModel.loadCalendars()
        } else {
            readCalendarPermission.launchPermissionRequest()
        }
    }
    
    LaunchedEffect(readCalendarPermission.status.isGranted) {
        if (readCalendarPermission.status.isGranted) {
            viewModel.loadCalendars()
        }
    }
    
    LaunchedEffect(currentMonth, selectedCalendarId, readCalendarPermission.status.isGranted) {
        if (readCalendarPermission.status.isGranted) {
            val startOfMonth = Calendar.getInstance().apply {
                time = currentMonth.time
                set(Calendar.DAY_OF_MONTH, 1)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val endOfMonth = Calendar.getInstance().apply {
                time = currentMonth.time
                set(Calendar.DAY_OF_MONTH, getActualMaximum(Calendar.DAY_OF_MONTH))
                set(Calendar.HOUR_OF_DAY, 23)
                set(Calendar.MINUTE, 59)
                set(Calendar.SECOND, 59)
                set(Calendar.MILLISECOND, 999)
            }
            android.util.Log.d("CalendarGrid", "Loading events for calendar $selectedCalendarId from ${startOfMonth.time} to ${endOfMonth.time}")
            viewModel.loadEvents(selectedCalendarId, startOfMonth.timeInMillis, endOfMonth.timeInMillis)
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        // Calendar selector
        CalendarSelector(
            calendars = uiState.calendars,
            selectedCalendarId = selectedCalendarId,
            onCalendarSelected = { selectedCalendarId = it }
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        // Month navigation
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = {
                currentMonth = Calendar.getInstance().apply {
                    time = currentMonth.time
                    add(Calendar.MONTH, -1)
                }
            }) {
                Icon(Icons.Default.KeyboardArrowLeft, contentDescription = "Previous Month")
            }
            
            Text(
                text = SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(currentMonth.time),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            
            IconButton(onClick = {
                currentMonth = Calendar.getInstance().apply {
                    time = currentMonth.time
                    add(Calendar.MONTH, 1)
                }
            }) {
                Icon(Icons.Default.KeyboardArrowRight, contentDescription = "Next Month")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Calendar grid
        CalendarGrid(
            currentMonth = currentMonth,
            events = uiState.events,
            selectedDate = selectedDate,
            onDateSelected = { selectedDate = it }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Selected date events
        selectedDate?.let { date ->
            android.util.Log.d("CalendarGrid", "Selected date: ${date.time}")
            android.util.Log.d("CalendarGrid", "Total events: ${uiState.events.size}")
            
            val dayEvents = uiState.events.filter { event ->
                event.startMillis?.let { startMillis ->
                    val eventStartDate = Calendar.getInstance().apply { timeInMillis = startMillis }
                    val eventEndDate = Calendar.getInstance().apply { 
                        timeInMillis = event.endMillis ?: startMillis 
                    }
                    
                    // Check if event overlaps with selected date (handles all-day events)
                    val selectedDayStart = Calendar.getInstance().apply {
                        time = date.time
                        set(Calendar.HOUR_OF_DAY, 0)
                        set(Calendar.MINUTE, 0)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                    }
                    val selectedDayEnd = Calendar.getInstance().apply {
                        time = date.time
                        set(Calendar.HOUR_OF_DAY, 23)
                        set(Calendar.MINUTE, 59)
                        set(Calendar.SECOND, 59)
                        set(Calendar.MILLISECOND, 999)
                    }
                    
                    val overlaps = eventStartDate.timeInMillis <= selectedDayEnd.timeInMillis &&
                                  eventEndDate.timeInMillis >= selectedDayStart.timeInMillis
                    
                    android.util.Log.d("CalendarGrid", "Event: ${event.title}, Start: ${Date(startMillis)}, End: ${Date(event.endMillis ?: startMillis)}, AllDay: ${event.allDay}, Overlaps: $overlaps")
                    overlaps
                } ?: false
            }
            
            android.util.Log.d("CalendarGrid", "Day events found: ${dayEvents.size}")
            
            Text(
                text = "Events for ${SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(date.time)}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            LazyColumn(modifier = Modifier.fillMaxWidth()) {
                items(dayEvents) { event ->
                    EventCard(
                        event = event,
                        reminders = uiState.remindersByEvent[event.id] ?: emptyList(),
                        attendees = uiState.attendeesByEvent[event.id] ?: emptyList()
                    )
                }
            }
        }
    }
}

@Composable
fun CalendarGrid(
    currentMonth: Calendar,
    events: List<EventInfo>,
    selectedDate: Calendar?,
    onDateSelected: (Calendar) -> Unit
) {
    val daysOfWeek = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
    
    // Get first day of month and calculate grid
    val firstDayOfMonth = Calendar.getInstance().apply {
        time = currentMonth.time
        set(Calendar.DAY_OF_MONTH, 1)
    }
    val startDayOfWeek = firstDayOfMonth.get(Calendar.DAY_OF_WEEK) - 1
    val daysInMonth = currentMonth.getActualMaximum(Calendar.DAY_OF_MONTH)
    
    Column {
        // Days of week header
        Row(modifier = Modifier.fillMaxWidth()) {
            daysOfWeek.forEach { day ->
                Box(
                    modifier = Modifier.weight(1f).padding(4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = day,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }
        }
        
        // Calendar days
        val totalCells = 42 // 6 weeks * 7 days
        val days = (0 until totalCells).chunked(7)
        
        days.forEach { week ->
            Row(modifier = Modifier.fillMaxWidth()) {
                week.forEach { dayIndex ->
                    val dayNumber = dayIndex - startDayOfWeek + 1
                    val isValidDay = dayNumber in 1..daysInMonth
                    
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .padding(2.dp)
                            .then(
                                if (isValidDay) {
                                    val dayCalendar = Calendar.getInstance().apply {
                                        time = currentMonth.time
                                        set(Calendar.DAY_OF_MONTH, dayNumber)
                                    }
                                    val isSelected = selectedDate?.let {
                                        it.get(Calendar.YEAR) == dayCalendar.get(Calendar.YEAR) &&
                                        it.get(Calendar.DAY_OF_YEAR) == dayCalendar.get(Calendar.DAY_OF_YEAR)
                                    } ?: false
                                    
                                    Modifier
                                        .clickable { onDateSelected(dayCalendar) }
                                        .background(
                                            if (isSelected) MaterialTheme.colorScheme.primary
                                            else Color.Transparent,
                                            CircleShape
                                        )
                                        .border(
                                            1.dp,
                                            MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                                            CircleShape
                                        )
                                } else Modifier
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isValidDay) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = dayNumber.toString(),
                                    color = if (selectedDate?.let {
                                        val dayCalendar = Calendar.getInstance().apply {
                                            time = currentMonth.time
                                            set(Calendar.DAY_OF_MONTH, dayNumber)
                                        }
                                        it.get(Calendar.YEAR) == dayCalendar.get(Calendar.YEAR) &&
                                        it.get(Calendar.DAY_OF_YEAR) == dayCalendar.get(Calendar.DAY_OF_YEAR)
                                    } == true) MaterialTheme.colorScheme.onPrimary
                                    else MaterialTheme.colorScheme.onSurface,
                                    fontSize = 14.sp
                                )
                                
                                // Event indicator dot
                                val dayCalendar = Calendar.getInstance().apply {
                                    time = currentMonth.time
                                    set(Calendar.DAY_OF_MONTH, dayNumber)
                                }
                                val hasEvents = events.any { event ->
                                    event.startMillis?.let { startMillis ->
                                        val eventDate = Calendar.getInstance().apply { timeInMillis = startMillis }
                                        eventDate.get(Calendar.YEAR) == dayCalendar.get(Calendar.YEAR) &&
                                        eventDate.get(Calendar.MONTH) == dayCalendar.get(Calendar.MONTH) &&
                                        eventDate.get(Calendar.DAY_OF_MONTH) == dayCalendar.get(Calendar.DAY_OF_MONTH)
                                    } ?: false
                                }
                                
                                if (hasEvents) {
                                    Box(
                                        modifier = Modifier
                                            .size(4.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.secondary)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
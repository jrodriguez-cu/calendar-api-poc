package com.abaltatech.calendar_poc.presentation

import android.Manifest
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun CalendarPOCScreen(viewModel: CalendarViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    val readCalendarPermission = rememberPermissionState(Manifest.permission.READ_CALENDAR)

    LaunchedEffect(Unit) {
        if (readCalendarPermission.status.isGranted) {
            viewModel.loadCalendars()
            viewModel.loadAllEvents()
        } else {
            readCalendarPermission.launchPermissionRequest()
        }
    }

    LaunchedEffect(readCalendarPermission.status.isGranted) {
        if (readCalendarPermission.status.isGranted) {
            viewModel.loadCalendars()
            viewModel.loadAllEvents()
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        if (uiState.isLoading) {
            CircularProgressIndicator()
        }
        uiState.errorMessage?.let { Text(text = it, color = MaterialTheme.colorScheme.error) }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Button(onClick = { viewModel.loadCalendars() }) { Text("Calendars") }
            Button(onClick = { viewModel.loadAllEvents() }) { Text("All Events") }
        }
        
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Button(onClick = { viewModel.loadRecentEvents() }) { Text("Recent") }
            Button(onClick = { 
                viewModel.loadCalendars()
                viewModel.loadAllEvents()
            }) { Text("Refresh") }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text("Calendars (${uiState.calendars.size})", style = MaterialTheme.typography.titleMedium)
        LazyColumn(modifier = Modifier.fillMaxWidth().height(180.dp)) {
            items(uiState.calendars) { cal ->
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(text = "${cal.name} (ID: ${cal.id})")
                        Text(text = "Account: ${cal.accountName ?: "-"} (${cal.accountType ?: "-"})")
                        Text(text = "Owner: ${cal.ownerAccount ?: "-"}")
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Text(text = "Visible: ${cal.isVisible}")
                            Spacer(modifier = Modifier.weight(1f))
                            val color = cal.color?.let { Color(it) } ?: Color.Gray
                            Spacer(modifier = Modifier.height(12.dp).background(color).fillMaxWidth(0.2f))
                        }
                        Text(text = "Sync: ${cal.isSyncEnabled}")
                        Row {
                            Button(onClick = { viewModel.selectCalendar(cal.id) }) { Text("Filter") }
                        }
                    }
                }
            }
        }

        Divider(modifier = Modifier.padding(vertical = 8.dp))

        Text("Events", style = MaterialTheme.typography.titleMedium)
        LazyColumn(modifier = Modifier.fillMaxWidth().weight(1f)) {
            items(uiState.events) { ev ->
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(text = ev.title ?: "(No title)")
                        val startDate = ev.startMillis?.let { formatDate(it) } ?: "N/A"
                        val endDate = ev.endMillis?.let { formatDate(it) } ?: "N/A"
                        Text(text = "Start: $startDate")
                        Text(text = "End: $endDate")
                        Text(text = "Location: ${ev.location ?: "-"}")
                        Text(text = "Status: ${ev.status ?: -1}  Transparency: ${ev.transparency ?: -1}")
                        Text(text = "RRULE: ${ev.rrule ?: "-"}")
                        Text(text = "RDATE: ${ev.rdate ?: "-"}")
                        Text(text = "EXDATE: ${ev.exdate ?: "-"}")
                        val reminders = uiState.remindersByEvent[ev.id].orEmpty()
                        val attendees = uiState.attendeesByEvent[ev.id].orEmpty()
                        if (reminders.isNotEmpty()) {
                            Text("Reminders:")
                            reminders.forEach { r ->
                                Text("- ${r.minutes} min (method ${r.method})")
                            }
                        }
                        if (attendees.isNotEmpty()) {
                            Text("Attendees:")
                            attendees.forEach { a ->
                                Text("- ${a.name ?: a.email ?: "(no data)"} [${a.status ?: -1}]")
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatDate(millis: Long): String {
    val formatter = SimpleDateFormat("MMM dd, yyyy 'at' HH:mm", Locale.getDefault())
    return formatter.format(Date(millis))
}



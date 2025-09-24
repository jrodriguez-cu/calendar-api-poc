package com.abaltatech.calendar_poc.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abaltatech.calendar_poc.data.calendar.AttendeeInfo
import com.abaltatech.calendar_poc.data.calendar.EventInfo
import com.abaltatech.calendar_poc.data.calendar.ReminderInfo
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun EventCard(
    event: EventInfo,
    reminders: List<ReminderInfo>,
    attendees: List<AttendeeInfo>
) {
    var expanded by remember { mutableStateOf(false) }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
            .clickable { expanded = !expanded }
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = event.title ?: "(No title)",
                        fontWeight = FontWeight.Medium
                    )
                    event.startMillis?.let { startMillis ->
                        val timeFormat = if (event.allDay) "All day" else SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(startMillis))
                        Text(
                            text = timeFormat,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Icon(
                    imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = if (expanded) "Collapse" else "Expand"
                )
            }
            
            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.padding(top = 8.dp)) {
                    Divider(modifier = Modifier.padding(vertical = 8.dp))
                    
                    // Event details
                    event.description?.let { description ->
                        Text(
                            text = "Description:",
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp
                        )
                        Text(
                            text = description,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }
                    
                    event.location?.let { location ->
                        Text(
                            text = "Location:",
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp
                        )
                        Text(
                            text = location,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }
                    
                    // Attendees
                    if (attendees.isNotEmpty()) {
                        Text(
                            text = "Attendees (${attendees.size}):",
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp
                        )
                        attendees.forEach { attendee ->
                            val displayName = attendee.name ?: attendee.email ?: "Unknown"
                            val status = when (attendee.status) {
                                0 -> "None"
                                1 -> "Accepted"
                                2 -> "Declined"
                                3 -> "Invited"
                                4 -> "Tentative"
                                else -> "Unknown"
                            }
                            Text(
                                text = "• $displayName ($status)",
                                fontSize = 12.sp,
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    
                    // Reminders
                    if (reminders.isNotEmpty()) {
                        Text(
                            text = "Reminders:",
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp
                        )
                        reminders.forEach { reminder ->
                            val method = when (reminder.method) {
                                1 -> "Alert"
                                2 -> "Email"
                                3 -> "SMS"
                                else -> "Unknown"
                            }
                            Text(
                                text = "• ${reminder.minutes} min before ($method)",
                                fontSize = 12.sp,
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
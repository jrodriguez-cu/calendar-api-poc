package com.abaltatech.calendar_poc.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.abaltatech.calendar_poc.data.calendar.CalendarInfo

@Composable
fun CalendarSelector(
    calendars: List<CalendarInfo>,
    selectedCalendarId: Long?,
    onCalendarSelected: (Long?) -> Unit
) {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            FilterChip(
                onClick = { onCalendarSelected(null) },
                label = { Text("All Calendars") },
                selected = selectedCalendarId == null
            )
        }
        items(calendars) { calendar ->
            FilterChip(
                onClick = { onCalendarSelected(calendar.id) },
                label = { Text(calendar.name) },
                selected = selectedCalendarId == calendar.id,
                leadingIcon = {
                    calendar.color?.let { color ->
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .background(Color(color), CircleShape)
                        )
                    }
                }
            )
        }
    }
}
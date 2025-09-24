package com.abaltatech.calendar_poc.presentation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.statusBarsPadding

@Composable
fun CalendarNavHost() {
    Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
        CalendarGridScreen()
    }
}



# Calendar POC - Android Calendar Integration App

A comprehensive Android calendar application that integrates with the device's native calendar system to display, manage, and interact with calendar events across multiple calendar accounts.

## 🎯 Main Goal

This app serves as a **Proof of Concept (POC)** for accessing and displaying calendar data from all calendar accounts on an Android device, including Google Calendar, Exchange, Outlook, and other calendar providers. It provides a native calendar grid interface with advanced filtering and event management capabilities.

## ✨ Key Features

### 🗂️ Multi-Calendar Support
- **All calendar accounts** - Google, Exchange, Outlook, etc.
- **Calendar filtering** - horizontal chip selector to filter by specific calendar
- **"All Calendars" option** - view events from all calendars simultaneously
- **Calendar colors** - visual identification with calendar-specific colors

### 📋 Event Management
- **Recurring events** - properly displays all instances of recurring meetings
- **All-day events** - correctly handles full-day events and appointments
- **Event details** - expandable cards with comprehensive information
- **Real-time sync** - automatic updates when calendar data changes

### 🔄 Auto-Sync Features
- **ContentObserver integration** - automatically refreshes when calendar data changes
- **Background sync** - JobScheduler for periodic calendar synchronization
- **Permission handling** - runtime permission requests for calendar access

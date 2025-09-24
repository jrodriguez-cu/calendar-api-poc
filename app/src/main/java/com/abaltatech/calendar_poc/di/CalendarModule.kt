package com.abaltatech.calendar_poc.di

import com.abaltatech.calendar_poc.data.calendar.CalendarRepository
import com.abaltatech.calendar_poc.data.calendar.CalendarRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class CalendarModule {

    @Binds
    @Singleton
    abstract fun bindCalendarRepository(impl: CalendarRepositoryImpl): CalendarRepository
}



package com.example.telemetrylab.di

import android.content.Context
import com.example.telemetrylab.data.repository.TelemetryRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule{
    @Provides
    @Singleton
    fun provideTelemetryRepository(@ApplicationContext context: Context): TelemetryRepository{
        return TelemetryRepository(context)
    }
}
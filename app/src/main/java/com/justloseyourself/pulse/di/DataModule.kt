package com.justloseyourself.pulse.di

import com.justloseyourself.pulse.data.local.LocalTelemetryDataSource
import com.justloseyourself.pulse.data.repository.TelemetryDataSource
import com.justloseyourself.pulse.data.repository.TelemetryRepositoryImpl
import com.justloseyourself.pulse.domain.repository.TelemetryRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {

    @Binds
    @Singleton
    abstract fun bindTelemetryDataSource(
        impl: LocalTelemetryDataSource,
    ): TelemetryDataSource

    @Binds
    @Singleton
    abstract fun bindTelemetryRepository(
        impl: TelemetryRepositoryImpl,
    ): TelemetryRepository
}

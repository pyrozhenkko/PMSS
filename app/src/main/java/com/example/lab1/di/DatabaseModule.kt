package com.example.lab1.di

import android.content.Context
import androidx.room.Room
import com.example.lab1.data.local.db.AppDatabase
import com.example.lab1.data.local.db.Migrations
import com.example.lab1.data.local.db.dao.ScenarioRuleDao
import com.example.lab1.data.local.db.dao.SensorRecordDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** A singleton: several instances of the same database would compete for the file and miss each other's changes. */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, AppDatabase.NAME)
            .addMigrations(*Migrations.ALL)
            .build()

    @Provides
    fun provideSensorRecordDao(database: AppDatabase): SensorRecordDao = database.sensorRecordDao()

    @Provides
    fun provideScenarioRuleDao(database: AppDatabase): ScenarioRuleDao = database.scenarioRuleDao()
}

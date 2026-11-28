package com.safeconnect.app

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

@Database(
    entities = [EmergencyContact::class, SafetyAlertLog::class],
    version = 1
)
@ConstructedBy(AppDatabaseConstructor::class)
abstract class SafetyDatabase : RoomDatabase() {
    abstract fun safetyDao(): SafetyDao
}

@Suppress("NO_ACTUAL_FOR_EXPECT")
expect object AppDatabaseConstructor : RoomDatabaseConstructor<SafetyDatabase> {
    override fun initialize(): SafetyDatabase
}

fun buildSafetyDatabase(builder: RoomDatabase.Builder<SafetyDatabase>): SafetyDatabase {
    return builder
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()
}
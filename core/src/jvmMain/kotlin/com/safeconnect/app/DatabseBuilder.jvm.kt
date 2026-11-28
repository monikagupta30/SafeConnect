package com.safeconnect.app

import androidx.room.Room

actual fun createSafetyDatabase(): SafetyDatabase {
    val builder = Room.inMemoryDatabaseBuilder<SafetyDatabase>()
    return buildSafetyDatabase(builder)
}
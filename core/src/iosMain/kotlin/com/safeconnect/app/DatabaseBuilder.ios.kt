package com.safeconnect.app

import androidx.room.Room
import platform.Foundation.NSHomeDirectory

actual fun createSafetyDatabase(): SafetyDatabase {
    val dbFilePath = NSHomeDirectory() + "/safeconnect.db"
    val builder = Room.databaseBuilder<SafetyDatabase>(
        name = dbFilePath
    )
    return buildSafetyDatabase(builder)
}
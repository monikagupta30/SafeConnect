package com.safeconnect.app

import android.content.Context
import androidx.room.Room

object AndroidContextHolder {
    lateinit var appContext: Context
}

actual fun createSafetyDatabase(): SafetyDatabase {
    val dbFile = AndroidContextHolder.appContext.getDatabasePath("safeconnect.db")
    val builder = Room.databaseBuilder<SafetyDatabase>(
        context = AndroidContextHolder.appContext,
        name = dbFile.absolutePath
    )
    return buildSafetyDatabase(builder)
}
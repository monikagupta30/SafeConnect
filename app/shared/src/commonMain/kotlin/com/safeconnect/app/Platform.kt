package com.safeconnect.app

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
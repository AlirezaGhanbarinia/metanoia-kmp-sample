package com.metanoia.app

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform

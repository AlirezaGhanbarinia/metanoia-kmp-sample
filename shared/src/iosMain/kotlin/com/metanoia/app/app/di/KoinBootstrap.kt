package com.metanoia.app.app.di

import org.koin.core.context.startKoin

fun initializeKoin() {
    startKoin {
        modules(appModules)
    }
}

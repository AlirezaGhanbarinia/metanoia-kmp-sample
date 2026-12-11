package com.metanoia.app

import android.app.Application
import com.metanoia.app.app.di.appModules
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class MetanoiaApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@MetanoiaApplication)
            modules(appModules)
        }
    }
}

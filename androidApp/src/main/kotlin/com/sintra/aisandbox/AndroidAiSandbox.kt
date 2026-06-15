package com.sintra.aisandbox

import android.app.Application
import com.sintra.aisandbox.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.GlobalContext.startKoin

class AndroidAiSandbox: Application() {

    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidLogger()
            androidContext(this@AndroidAiSandbox)
            modules(appModule)
        }
    }

}
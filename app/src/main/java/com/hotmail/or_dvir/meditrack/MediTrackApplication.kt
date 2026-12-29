package com.hotmail.or_dvir.meditrack

import android.app.Application
import com.hotmail.or_dvir.meditrack.auth.di.authModule
import com.hotmail.or_dvir.meditrack.core.di.coreModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class MediTrackApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@MediTrackApplication)
            modules(
                coreModule,
                authModule,
            )
        }
    }
}

package com.novalecto

import android.app.Application
import com.novalecto.di.initKoin
import org.koin.android.ext.koin.androidContext

class NovaLectoApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin {
            androidContext(this@NovaLectoApplication)
        }
    }
}

package com.example.ucp2pam_0185

import android.app.Application
import com.example.ucp2pam_0185.di.AppContainer
import com.example.ucp2pam_0185.di.DefaultAppContainer

class TernakKuApplication : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }
}

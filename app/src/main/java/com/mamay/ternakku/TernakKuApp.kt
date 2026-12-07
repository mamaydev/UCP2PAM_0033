package com.mamay.ternakku

import android.app.Application
import com.mamay.ternakku.repositori.ContainerApp
import com.mamay.ternakku.repositori.DefaultContainerApp

class TernakKuApp : Application() {
    lateinit var container: ContainerApp
        private set

    override fun onCreate() {
        super.onCreate()
        container = DefaultContainerApp(this)
    }
}

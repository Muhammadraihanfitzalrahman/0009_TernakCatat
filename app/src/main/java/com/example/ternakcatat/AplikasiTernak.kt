package com.example.ternakcatat

import android.app.Application
import com.example.ternakcatat.backend.ContainerApp
import com.example.ternakcatat.backend.ContainerDataApp

class AplikasiTernak : Application() {
    lateinit var container: ContainerApp

    override fun onCreate() {
        super.onCreate()
        container = ContainerDataApp(this)
    }
}

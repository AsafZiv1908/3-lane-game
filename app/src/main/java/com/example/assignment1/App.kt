package com.example.assignment1

import android.app.Application
import com.example.assignment1.utilities.SignalManager

class App : Application() {

    override fun onCreate() {
        super.onCreate()
        SignalManager.init(this)
    }
}

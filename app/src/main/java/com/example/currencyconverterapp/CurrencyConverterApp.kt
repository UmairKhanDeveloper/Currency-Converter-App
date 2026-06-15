package com.example.currencyconverterapp

import android.app.Application
import com.example.currencyconverterapp.data.repository.FxRepository

class CurrencyConverterApp : Application() {

    lateinit var repository: FxRepository
        private set

    override fun onCreate() {
        super.onCreate()
        repository = FxRepository(this)
    }
}

package com.example.currencyconverterapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.currencyconverterapp.CurrencyConverterApp
import com.example.currencyconverterapp.data.model.ConversionRecord
import com.example.currencyconverterapp.data.model.CurrencyInfo
import com.example.currencyconverterapp.data.repository.FxRepository
import com.example.currencyconverterapp.data.repository.FxState
import com.example.currencyconverterapp.data.repository.RateItem
import com.example.currencyconverterapp.data.repository.SavedCurrencyItem
import com.example.currencyconverterapp.data.local.ThemePreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class FxViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: FxRepository =
        (application as CurrencyConverterApp).repository

    private val themePreferences = ThemePreferences(application)

    val state: StateFlow<FxState> = repository.state

    private val _isDarkMode = MutableStateFlow(themePreferences.isDarkMode())
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    private val _persistedLoaded = MutableStateFlow(false)
    val persistedLoaded: StateFlow<Boolean> = _persistedLoaded.asStateFlow()

    init {
        viewModelScope.launch {
            repository.initializeDefaultsIfNeeded()
            repository.loadPersistedData()
            _persistedLoaded.value = true
            repository.refreshRates()
        }
    }

    fun refreshRates() {
        viewModelScope.launch { repository.refreshRates() }
    }

    fun getCurrency(code: String): CurrencyInfo = repository.getCurrency(code)

    fun getAvailableCurrencies(): List<CurrencyInfo> = repository.getAvailableCurrencies()

    fun convert(amount: Double, fromCode: String, toCode: String): Double =
        repository.convert(amount, fromCode, toCode)

    fun getExchangeRate(fromCode: String, toCode: String): Double =
        repository.getExchangeRate(fromCode, toCode)

    fun getChangePercent(currencyCode: String): Double =
        repository.getChangePercent(currencyCode)

    fun getRateItems(): List<RateItem> = repository.getRateItems()

    fun getSavedItems(): List<SavedCurrencyItem> = repository.getSavedItems()

    fun isSaved(code: String): Boolean = repository.isSaved(code)

    fun saveConversion(
        fromCode: String,
        toCode: String,
        fromAmount: Double,
        toAmount: Double,
        exchangeRate: Double
    ) {
        viewModelScope.launch {
            repository.addConversion(fromCode, toCode, fromAmount, toAmount, exchangeRate)
        }
    }

    fun clearHistory() {
        viewModelScope.launch { repository.clearHistory() }
    }

    fun toggleSavedCurrency(code: String) {
        viewModelScope.launch { repository.toggleSavedCurrency(code) }
    }

    fun removeSavedCurrency(code: String) {
        viewModelScope.launch { repository.removeSavedCurrency(code) }
    }

    fun getHistory(): List<ConversionRecord> = repository.state.value.history

    fun toggleDarkMode() {
        val next = !_isDarkMode.value
        _isDarkMode.value = next
        themePreferences.setDarkMode(next)
    }
}

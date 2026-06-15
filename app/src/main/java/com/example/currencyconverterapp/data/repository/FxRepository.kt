package com.example.currencyconverterapp.data.repository

import android.content.Context
import com.example.currencyconverterapp.data.api.ExchangeRateApi
import com.example.currencyconverterapp.data.catalog.CurrencyCatalog
import com.example.currencyconverterapp.data.local.FxLocalStore
import com.example.currencyconverterapp.data.model.ConversionRecord
import com.example.currencyconverterapp.data.model.CurrencyInfo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.UUID
import java.util.concurrent.TimeUnit

data class RateItem(
    val countryCode: String,
    val currencyCode: String,
    val currencyName: String,
    val rateDisplay: String,
    val changePercent: Double
)

data class SavedCurrencyItem(
    val id: String,
    val countryCode: String,
    val currencyCode: String,
    val regionName: String,
    val rateDisplay: String,
    val changePercent: Double
)

data class FxState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val error: String? = null,
    val usdRates: Map<String, Double> = emptyMap(),
    val previousUsdRates: Map<String, Double> = emptyMap(),
    val savedCurrencyCodes: List<String> = CurrencyCatalog.defaultSavedCodes,
    val history: List<ConversionRecord> = emptyList(),
    val lastUpdatedMillis: Long = 0L
)

class FxRepository(context: Context) {

    private val localStore = FxLocalStore(context.applicationContext)

    private val api: ExchangeRateApi = Retrofit.Builder()
        .baseUrl("https://open.er-api.com/")
        .client(
            OkHttpClient.Builder()
                .connectTimeout(20, TimeUnit.SECONDS)
                .readTimeout(20, TimeUnit.SECONDS)
                .apply {
                    addInterceptor(
                        HttpLoggingInterceptor().apply {
                            level = HttpLoggingInterceptor.Level.BASIC
                        }
                    )
                }
                .build()
        )
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(ExchangeRateApi::class.java)

    private val _state = MutableStateFlow(FxState())
    val state: StateFlow<FxState> = _state.asStateFlow()

    val persistedData: Flow<Triple<List<String>, List<ConversionRecord>, Map<String, Double>>> =
        combine(
            localStore.savedCurrencyCodes,
            localStore.history,
            localStore.previousRates
        ) { saved, history, previous ->
            Triple(saved, history, previous)
        }

    suspend fun initializeDefaultsIfNeeded() {
        val saved = localStore.savedCurrencyCodes.first()
        if (saved.isEmpty()) {
            localStore.setSavedCurrencyCodes(CurrencyCatalog.defaultSavedCodes)
        }
    }

    suspend fun loadPersistedData() {
        val (saved, history, previous) = persistedData.first()
        _state.update {
            it.copy(
                savedCurrencyCodes = saved.ifEmpty { CurrencyCatalog.defaultSavedCodes },
                history = history,
                previousUsdRates = previous
            )
        }
    }

    suspend fun refreshRates() {
        if (_state.value.isRefreshing) return
        _state.update { it.copy(isRefreshing = true, error = null) }
        try {
            val response = api.getLatestRates("USD")
            if (response.result != "success") {
                throw IllegalStateException("Failed to fetch exchange rates")
            }
            val currentRates = response.rates
            val oldRates = _state.value.usdRates

            if (oldRates.isNotEmpty()) {
                localStore.setPreviousRates(oldRates)
            }

            _state.update {
                it.copy(
                    isLoading = false,
                    isRefreshing = false,
                    usdRates = currentRates,
                    previousUsdRates = oldRates.ifEmpty { it.previousUsdRates },
                    lastUpdatedMillis = System.currentTimeMillis(),
                    error = null
                )
            }
        } catch (e: Exception) {
            _state.update {
                it.copy(
                    isLoading = false,
                    isRefreshing = false,
                    error = e.message ?: "Network error"
                )
            }
        }
    }

    fun getCurrency(code: String): CurrencyInfo = CurrencyCatalog.getOrDefault(code)

    fun getAvailableCurrencies(): List<CurrencyInfo> {
        val codes = _state.value.usdRates.keys
        return if (codes.isEmpty()) {
            CurrencyCatalog.all()
        } else {
            CurrencyCatalog.available(codes)
        }
    }

    fun convert(amount: Double, fromCode: String, toCode: String): Double {
        if (fromCode == toCode) return amount
        val rates = _state.value.usdRates
        if (rates.isEmpty()) return amount

        val fromRate = if (fromCode == "USD") 1.0 else rates[fromCode] ?: return amount
        val toRate = if (toCode == "USD") 1.0 else rates[toCode] ?: return amount
        return amount * (toRate / fromRate)
    }

    fun getExchangeRate(fromCode: String, toCode: String): Double {
        if (fromCode == toCode) return 1.0
        val rates = _state.value.usdRates
        if (rates.isEmpty()) return 1.0

        val fromRate = if (fromCode == "USD") 1.0 else rates[fromCode] ?: 1.0
        val toRate = if (toCode == "USD") 1.0 else rates[toCode] ?: 1.0
        return toRate / fromRate
    }

    fun getChangePercent(currencyCode: String): Double {
        if (currencyCode == "USD") return 0.0
        val current = _state.value.usdRates[currencyCode] ?: return 0.0
        val previous = _state.value.previousUsdRates[currencyCode] ?: return 0.0
        if (previous == 0.0) return 0.0
        return ((current - previous) / previous) * 100.0
    }

    fun getRateItems(): List<RateItem> {
        val rates = _state.value.usdRates
        return CurrencyCatalog.all()
            .filter { it.code == "USD" || rates.containsKey(it.code) }
            .map { currency ->
                val rate = if (currency.code == "USD") 1.0 else rates[currency.code] ?: 0.0
                RateItem(
                    countryCode = currency.countryCode,
                    currencyCode = currency.code,
                    currencyName = currency.name,
                    rateDisplay = formatRate(rate),
                    changePercent = getChangePercent(currency.code)
                )
            }
            .sortedBy { it.currencyCode }
    }

    fun getSavedItems(): List<SavedCurrencyItem> {
        val rates = _state.value.usdRates
        return _state.value.savedCurrencyCodes.mapNotNull { code ->
            val currency = CurrencyCatalog.get(code) ?: return@mapNotNull null
            val rate = if (code == "USD") 1.0 else rates[code] ?: 0.0
            SavedCurrencyItem(
                id = code.lowercase(),
                countryCode = currency.countryCode,
                currencyCode = currency.code,
                regionName = currency.regionName.ifBlank { currency.name },
                rateDisplay = formatSavedRate(currency, rate),
                changePercent = getChangePercent(code)
            )
        }
    }

    suspend fun addConversion(
        fromCode: String,
        toCode: String,
        fromAmount: Double,
        toAmount: Double,
        exchangeRate: Double
    ) {
        val record = ConversionRecord(
            id = UUID.randomUUID().toString(),
            fromCurrencyCode = fromCode,
            toCurrencyCode = toCode,
            fromAmount = fromAmount,
            toAmount = toAmount,
            exchangeRate = exchangeRate,
            timestampMillis = System.currentTimeMillis()
        )
        val updated = listOf(record) + _state.value.history
        localStore.setHistory(updated)
        _state.update { it.copy(history = updated) }
    }

    suspend fun clearHistory() {
        localStore.setHistory(emptyList())
        _state.update { it.copy(history = emptyList()) }
    }

    suspend fun toggleSavedCurrency(code: String) {
        val current = _state.value.savedCurrencyCodes.toMutableList()
        if (current.contains(code)) {
            if (current.size > 1) current.remove(code)
        } else {
            current.add(code)
        }
        localStore.setSavedCurrencyCodes(current)
        _state.update { it.copy(savedCurrencyCodes = current) }
    }

    suspend fun removeSavedCurrency(code: String) {
        val current = _state.value.savedCurrencyCodes.toMutableList()
        if (current.size <= 1) return
        current.remove(code)
        localStore.setSavedCurrencyCodes(current)
        _state.update { it.copy(savedCurrencyCodes = current) }
    }

    fun isSaved(code: String): Boolean = _state.value.savedCurrencyCodes.contains(code)

    private fun formatRate(value: Double): String {
        return when {
            value == 0.0 -> "—"
            value >= 100 -> String.format("%.2f", value)
            value >= 1 -> String.format("%.4f", value)
            else -> String.format("%.5f", value)
        }
    }

    private fun formatSavedRate(currency: CurrencyInfo, rate: Double): String {
        if (rate == 0.0) return "—"
        val formatted = when {
            rate >= 100 -> String.format("%.1f", rate)
            rate >= 1 -> String.format("%.5f", rate)
            else -> String.format("%.5f", rate)
        }
        return "${currency.symbol}$formatted"
    }
}

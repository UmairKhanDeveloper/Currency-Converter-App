package com.example.currencyconverterapp.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.currencyconverterapp.data.model.ConversionRecord
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.fxDataStore: DataStore<Preferences> by preferencesDataStore(name = "fx_preferences")

class FxLocalStore(context: Context) {

    private val dataStore = context.fxDataStore
    private val gson = Gson()

    private val savedCurrenciesKey = stringPreferencesKey("saved_currencies")
    private val historyKey = stringPreferencesKey("conversion_history")
    private val previousRatesKey = stringPreferencesKey("previous_rates")

    val savedCurrencyCodes: Flow<List<String>> = dataStore.data.map { prefs ->
        prefs[savedCurrenciesKey]?.split(",")?.filter { it.isNotBlank() }.orEmpty()
    }

    val history: Flow<List<ConversionRecord>> = dataStore.data.map { prefs ->
        val json = prefs[historyKey] ?: return@map emptyList()
        val type = object : TypeToken<List<ConversionRecord>>() {}.type
        gson.fromJson<List<ConversionRecord>>(json, type) ?: emptyList()
    }

    val previousRates: Flow<Map<String, Double>> = dataStore.data.map { prefs ->
        val json = prefs[previousRatesKey] ?: return@map emptyMap()
        val type = object : TypeToken<Map<String, Double>>() {}.type
        gson.fromJson<Map<String, Double>>(json, type) ?: emptyMap()
    }

    suspend fun setSavedCurrencyCodes(codes: List<String>) {
        dataStore.edit { prefs ->
            prefs[savedCurrenciesKey] = codes.joinToString(",")
        }
    }

    suspend fun setHistory(records: List<ConversionRecord>) {
        dataStore.edit { prefs ->
            prefs[historyKey] = gson.toJson(records)
        }
    }

    suspend fun setPreviousRates(rates: Map<String, Double>) {
        dataStore.edit { prefs ->
            prefs[previousRatesKey] = gson.toJson(rates)
        }
    }
}

package com.example.currencyconverterapp.data.model

data class CurrencyInfo(
    val code: String,
    val name: String,
    val countryCode: String,
    val symbol: String,
    val regionName: String = ""
) {
    val subtitle: String
        get() = if (regionName.isNotBlank()) "$name · $regionName" else name
}

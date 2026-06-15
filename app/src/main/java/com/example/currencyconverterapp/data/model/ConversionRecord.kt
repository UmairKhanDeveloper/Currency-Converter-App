package com.example.currencyconverterapp.data.model

data class ConversionRecord(
    val id: String,
    val fromCurrencyCode: String,
    val toCurrencyCode: String,
    val fromAmount: Double,
    val toAmount: Double,
    val exchangeRate: Double,
    val timestampMillis: Long
)

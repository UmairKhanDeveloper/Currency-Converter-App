package com.example.currencyconverterapp.data.api

import com.google.gson.annotations.SerializedName

data class ExchangeRateResponse(
    @SerializedName("result") val result: String,
    @SerializedName("base_code") val baseCode: String,
    @SerializedName("rates") val rates: Map<String, Double>,
    @SerializedName("time_last_update_unix") val timeLastUpdateUnix: Long?
)

package com.example.currencyconverterapp.data.catalog

import com.example.currencyconverterapp.data.model.CurrencyInfo

object CurrencyCatalog {

    private val currencies = listOf(
        CurrencyInfo("USD", "US Dollar", "US", "$", "United States"),
        CurrencyInfo("EUR", "Euro", "EU", "€", "European Union"),
        CurrencyInfo("GBP", "British Pound", "GB", "£", "United Kingdom"),
        CurrencyInfo("PKR", "Pakistani Rupee", "PK", "Rs", "Pakistan"),
        CurrencyInfo("INR", "Indian Rupee", "IN", "₹", "India"),
        CurrencyInfo("AED", "UAE Dirham", "AE", "د.إ", "United Arab Emirates"),
        CurrencyInfo("SAR", "Saudi Riyal", "SA", "﷼", "Saudi Arabia"),
        CurrencyInfo("JPY", "Japanese Yen", "JP", "¥", "Japan"),
        CurrencyInfo("CNY", "Chinese Yuan", "CN", "¥", "China"),
        CurrencyInfo("CAD", "Canadian Dollar", "CA", "C$", "Canada"),
        CurrencyInfo("AUD", "Australian Dollar", "AU", "A$", "Australia"),
        CurrencyInfo("CHF", "Swiss Franc", "CH", "CHF", "Switzerland"),
        CurrencyInfo("SGD", "Singapore Dollar", "SG", "S$", "Singapore"),
        CurrencyInfo("HKD", "Hong Kong Dollar", "HK", "HK$", "Hong Kong"),
        CurrencyInfo("KRW", "South Korean Won", "KR", "₩", "South Korea"),
        CurrencyInfo("BRL", "Brazilian Real", "BR", "R$", "Brazil"),
        CurrencyInfo("MXN", "Mexican Peso", "MX", "MX$", "Mexico"),
        CurrencyInfo("ZAR", "South African Rand", "ZA", "R", "South Africa"),
        CurrencyInfo("TRY", "Turkish Lira", "TR", "₺", "Turkey"),
        CurrencyInfo("THB", "Thai Baht", "TH", "฿", "Thailand"),
        CurrencyInfo("IDR", "Indonesian Rupiah", "ID", "Rp", "Indonesia"),
        CurrencyInfo("MYR", "Malaysian Ringgit", "MY", "RM", "Malaysia"),
        CurrencyInfo("PHP", "Philippine Peso", "PH", "₱", "Philippines"),
        CurrencyInfo("NZD", "New Zealand Dollar", "NZ", "NZ$", "New Zealand"),
        CurrencyInfo("SEK", "Swedish Krona", "SE", "kr", "Sweden"),
        CurrencyInfo("NOK", "Norwegian Krone", "NO", "kr", "Norway"),
        CurrencyInfo("DKK", "Danish Krone", "DK", "kr", "Denmark"),
        CurrencyInfo("PLN", "Polish Zloty", "PL", "zł", "Poland"),
        CurrencyInfo("HUF", "Hungarian Forint", "HU", "Ft", "Hungary"),
        CurrencyInfo("CZK", "Czech Koruna", "CZ", "Kč", "Czech Republic"),
        CurrencyInfo("ILS", "Israeli Shekel", "IL", "₪", "Israel"),
        CurrencyInfo("EGP", "Egyptian Pound", "EG", "E£", "Egypt"),
        CurrencyInfo("NGN", "Nigerian Naira", "NG", "₦", "Nigeria"),
        CurrencyInfo("RUB", "Russian Ruble", "RU", "₽", "Russia"),
        CurrencyInfo("ARS", "Argentine Peso", "AR", "AR$", "Argentina"),
        CurrencyInfo("CLP", "Chilean Peso", "CL", "CLP$", "Chile"),
        CurrencyInfo("COP", "Colombian Peso", "CO", "COL$", "Colombia"),
        CurrencyInfo("VND", "Vietnamese Dong", "VN", "₫", "Vietnam"),
        CurrencyInfo("BDT", "Bangladeshi Taka", "BD", "৳", "Bangladesh"),
        CurrencyInfo("QAR", "Qatari Riyal", "QA", "QR", "Qatar"),
        CurrencyInfo("KWD", "Kuwaiti Dinar", "KW", "KD", "Kuwait"),
        CurrencyInfo("BHD", "Bahraini Dinar", "BH", "BD", "Bahrain"),
        CurrencyInfo("OMR", "Omani Rial", "OM", "OMR", "Oman")
    )

    private val byCode = currencies.associateBy { it.code }

    val defaultSavedCodes = listOf("USD", "EUR", "PKR", "AED")

    fun get(code: String): CurrencyInfo? = byCode[code]

    fun getOrDefault(code: String): CurrencyInfo =
        byCode[code] ?: CurrencyInfo(
            code = code,
            name = code,
            countryCode = code.take(2).uppercase(),
            symbol = code,
            regionName = code
        )

    fun all(): List<CurrencyInfo> = currencies

    fun available(availableCodes: Set<String>): List<CurrencyInfo> =
        currencies.filter { it.code in availableCodes || it.code == "USD" }
}

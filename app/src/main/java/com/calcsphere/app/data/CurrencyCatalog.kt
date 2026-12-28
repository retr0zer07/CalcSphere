package com.calcsphere.app.data

import java.util.Currency
import java.util.Locale

object CurrencyCatalog {
    private val spanish = Locale("es")

    // Códigos que Java o las versiones antiguas de Android no saben nombrar.
    private val fallbackNames = mapOf(
        "BYN" to "Rublo bielorruso",
        "CMD" to "Dólar del COMESA",
        "CNH" to "Yuan chino (extracontinental)",
        "GGP" to "Libra de Guernsey",
        "IMP" to "Libra de la Isla de Man",
        "JEP" to "Libra de Jersey",
        "MRU" to "Uguiya mauritana",
        "SLE" to "Leone sierraleonés",
        "STN" to "Dobra de Santo Tomé y Príncipe",
        "VES" to "Bolívar venezolano",
        "XCG" to "Florín caribeño",
        "ZWG" to "Oro de Zimbabue"
    )

    val codes: List<String> = """
        AED AFN ALL AMD ANG AOA ARS AUD AWG AZN BAM BBD BDT BHD BIF BMD BND BOB BRL BSD
        BTN BWP BYN BZD CAD CDF CHF CLP CMD CNH CNY COP CRC CUP CVE CZK DJF DKK DOP DZD
        EGP ERN ETB EUR FJD FKP GBP GEL GGP GHS GIP GMD GNF GTQ GYD HKD HNL HTG HUF IDR
        ILS IMP INR IQD IRR ISK JEP JMD JOD JPY KES KGS KHR KMF KPW KRW KWD KYD KZT LAK
        LBP LKR LRD LSL LYD MAD MDL MGA MKD MMK MNT MOP MRU MUR MVR MWK MXN MYR MZN NAD
        NGN NIO NOK NPR NZD OMR PAB PEN PGK PHP PKR PLN PYG QAR RON RSD RUB RWF SAR SBD
        SCR SDG SEK SGD SHP SLE SOS SRD SSP STN SVC SYP SZL THB TJS TMT TND TOP TRY TTD
        TWD TZS UAH UGX USD UYU UZS VES VND VUV WST XAF XCD XCG XDR XOF XPF YER ZAR ZMW
        ZWG
    """.trim().split(Regex("\\s+"))

    private val labels: Map<String, String> by lazy {
        codes.associateWith { code -> "$code · ${name(code)}" }
    }

    fun label(code: String): String = labels[code] ?: code

    private fun name(code: String): String {
        val platformName = runCatching { Currency.getInstance(code).getDisplayName(spanish) }.getOrNull()
        return platformName
            ?.takeUnless { it.equals(code, ignoreCase = true) }
            ?.replaceFirstChar { it.titlecase(spanish) }
            ?: fallbackNames[code]
            ?: code
    }
}

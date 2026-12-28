package io.github.vollab0.currencyconverter

import java.util.Locale
import java.util.Currency as JavaCurrency

/** Une monnaie proposée dans l'application. */
data class Currency(val code: String, val flagRes: Int) {

    /** Nom français fourni par Android, par exemple « Dollar des États-Unis ». */
    val displayName: String by lazy {
        val name = runCatching { JavaCurrency.getInstance(code).getDisplayName(Locale.FRANCE) }
            .getOrDefault(code)
        name.replaceFirstChar { it.titlecase(Locale.FRANCE) }
    }

    /** Nombre de décimales usuel : 2 pour l'euro, 0 pour le dong ou le yen. */
    val decimals: Int
        get() = Currencies.decimalsOf(code)
}

/** Catalogue des monnaies : les plus courantes d'abord, puis par ordre alphabétique. */
object Currencies {

    val defaults = listOf("EUR", "USD", "VND")

    val all: List<Currency> = listOf(
        Currency("EUR", R.drawable.flag_eur),
        Currency("USD", R.drawable.flag_usd),
        Currency("VND", R.drawable.flag_vnd),
        Currency("GBP", R.drawable.flag_gbp),
        Currency("CHF", R.drawable.flag_chf),
        Currency("JPY", R.drawable.flag_jpy),
        Currency("CNY", R.drawable.flag_cny),
        Currency("CAD", R.drawable.flag_cad),
        Currency("AUD", R.drawable.flag_aud),
        Currency("THB", R.drawable.flag_thb),
        Currency("AED", R.drawable.flag_aed),
        Currency("AFN", R.drawable.flag_afn),
        Currency("ALL", R.drawable.flag_all),
        Currency("AMD", R.drawable.flag_amd),
        Currency("AOA", R.drawable.flag_aoa),
        Currency("ARS", R.drawable.flag_ars),
        Currency("AWG", R.drawable.flag_awg),
        Currency("AZN", R.drawable.flag_azn),
        Currency("BAM", R.drawable.flag_bam),
        Currency("BBD", R.drawable.flag_bbd),
        Currency("BDT", R.drawable.flag_bdt),
        Currency("BHD", R.drawable.flag_bhd),
        Currency("BIF", R.drawable.flag_bif),
        Currency("BMD", R.drawable.flag_bmd),
        Currency("BND", R.drawable.flag_bnd),
        Currency("BOB", R.drawable.flag_bob),
        Currency("BRL", R.drawable.flag_brl),
        Currency("BSD", R.drawable.flag_bsd),
        Currency("BTN", R.drawable.flag_btn),
        Currency("BWP", R.drawable.flag_bwp),
        Currency("BYN", R.drawable.flag_byn),
        Currency("BZD", R.drawable.flag_bzd),
        Currency("CDF", R.drawable.flag_cdf),
        Currency("CLP", R.drawable.flag_clp),
        Currency("COP", R.drawable.flag_cop),
        Currency("CRC", R.drawable.flag_crc),
        Currency("CUP", R.drawable.flag_cup),
        Currency("CVE", R.drawable.flag_cve),
        Currency("CZK", R.drawable.flag_czk),
        Currency("DJF", R.drawable.flag_djf),
        Currency("DKK", R.drawable.flag_dkk),
        Currency("DOP", R.drawable.flag_dop),
        Currency("DZD", R.drawable.flag_dzd),
        Currency("EGP", R.drawable.flag_egp),
        Currency("ERN", R.drawable.flag_ern),
        Currency("ETB", R.drawable.flag_etb),
        Currency("FJD", R.drawable.flag_fjd),
        Currency("FKP", R.drawable.flag_fkp),
        Currency("GEL", R.drawable.flag_gel),
        Currency("GHS", R.drawable.flag_ghs),
        Currency("GIP", R.drawable.flag_gip),
        Currency("GMD", R.drawable.flag_gmd),
        Currency("GNF", R.drawable.flag_gnf),
        Currency("GTQ", R.drawable.flag_gtq),
        Currency("GYD", R.drawable.flag_gyd),
        Currency("HKD", R.drawable.flag_hkd),
        Currency("HNL", R.drawable.flag_hnl),
        Currency("HTG", R.drawable.flag_htg),
        Currency("HUF", R.drawable.flag_huf),
        Currency("IDR", R.drawable.flag_idr),
        Currency("ILS", R.drawable.flag_ils),
        Currency("INR", R.drawable.flag_inr),
        Currency("IQD", R.drawable.flag_iqd),
        Currency("IRR", R.drawable.flag_irr),
        Currency("ISK", R.drawable.flag_isk),
        Currency("JMD", R.drawable.flag_jmd),
        Currency("JOD", R.drawable.flag_jod),
        Currency("KES", R.drawable.flag_kes),
        Currency("KGS", R.drawable.flag_kgs),
        Currency("KHR", R.drawable.flag_khr),
        Currency("KMF", R.drawable.flag_kmf),
        Currency("KRW", R.drawable.flag_krw),
        Currency("KWD", R.drawable.flag_kwd),
        Currency("KYD", R.drawable.flag_kyd),
        Currency("KZT", R.drawable.flag_kzt),
        Currency("LAK", R.drawable.flag_lak),
        Currency("LBP", R.drawable.flag_lbp),
        Currency("LKR", R.drawable.flag_lkr),
        Currency("LRD", R.drawable.flag_lrd),
        Currency("LSL", R.drawable.flag_lsl),
        Currency("LYD", R.drawable.flag_lyd),
        Currency("MAD", R.drawable.flag_mad),
        Currency("MDL", R.drawable.flag_mdl),
        Currency("MGA", R.drawable.flag_mga),
        Currency("MKD", R.drawable.flag_mkd),
        Currency("MMK", R.drawable.flag_mmk),
        Currency("MNT", R.drawable.flag_mnt),
        Currency("MOP", R.drawable.flag_mop),
        Currency("MRU", R.drawable.flag_mru),
        Currency("MUR", R.drawable.flag_mur),
        Currency("MVR", R.drawable.flag_mvr),
        Currency("MWK", R.drawable.flag_mwk),
        Currency("MXN", R.drawable.flag_mxn),
        Currency("MYR", R.drawable.flag_myr),
        Currency("MZN", R.drawable.flag_mzn),
        Currency("NAD", R.drawable.flag_nad),
        Currency("NGN", R.drawable.flag_ngn),
        Currency("NIO", R.drawable.flag_nio),
        Currency("NOK", R.drawable.flag_nok),
        Currency("NPR", R.drawable.flag_npr),
        Currency("NZD", R.drawable.flag_nzd),
        Currency("OMR", R.drawable.flag_omr),
        Currency("PAB", R.drawable.flag_pab),
        Currency("PEN", R.drawable.flag_pen),
        Currency("PGK", R.drawable.flag_pgk),
        Currency("PHP", R.drawable.flag_php),
        Currency("PKR", R.drawable.flag_pkr),
        Currency("PLN", R.drawable.flag_pln),
        Currency("PYG", R.drawable.flag_pyg),
        Currency("QAR", R.drawable.flag_qar),
        Currency("RON", R.drawable.flag_ron),
        Currency("RSD", R.drawable.flag_rsd),
        Currency("RUB", R.drawable.flag_rub),
        Currency("RWF", R.drawable.flag_rwf),
        Currency("SAR", R.drawable.flag_sar),
        Currency("SBD", R.drawable.flag_sbd),
        Currency("SCR", R.drawable.flag_scr),
        Currency("SDG", R.drawable.flag_sdg),
        Currency("SEK", R.drawable.flag_sek),
        Currency("SGD", R.drawable.flag_sgd),
        Currency("SHP", R.drawable.flag_shp),
        Currency("SOS", R.drawable.flag_sos),
        Currency("SRD", R.drawable.flag_srd),
        Currency("SSP", R.drawable.flag_ssp),
        Currency("SYP", R.drawable.flag_syp),
        Currency("SZL", R.drawable.flag_szl),
        Currency("TJS", R.drawable.flag_tjs),
        Currency("TMT", R.drawable.flag_tmt),
        Currency("TND", R.drawable.flag_tnd),
        Currency("TOP", R.drawable.flag_top),
        Currency("TRY", R.drawable.flag_try),
        Currency("TTD", R.drawable.flag_ttd),
        Currency("TWD", R.drawable.flag_twd),
        Currency("TZS", R.drawable.flag_tzs),
        Currency("UAH", R.drawable.flag_uah),
        Currency("UGX", R.drawable.flag_ugx),
        Currency("UYU", R.drawable.flag_uyu),
        Currency("UZS", R.drawable.flag_uzs),
        Currency("VES", R.drawable.flag_ves),
        Currency("VUV", R.drawable.flag_vuv),
        Currency("WST", R.drawable.flag_wst),
        Currency("XAF", R.drawable.flag_xaf),
        Currency("XCD", R.drawable.flag_xcd),
        Currency("XOF", R.drawable.flag_xof),
        Currency("XPF", R.drawable.flag_xpf),
        Currency("YER", R.drawable.flag_yer),
        Currency("ZAR", R.drawable.flag_zar),
        Currency("ZMW", R.drawable.flag_zmw),
    )

    private val byCode = all.associateBy { it.code }

    fun find(code: String): Currency? = byCode[code]

    fun decimalsOf(code: String): Int = when (code) {
        // La norme ISO prévoit 2 décimales pour le dong sur certains systèmes, l'usage est 0.
        "VND" -> 0
        else -> runCatching { JavaCurrency.getInstance(code).defaultFractionDigits }
            .getOrDefault(2)
            .coerceAtLeast(0)
    }
}

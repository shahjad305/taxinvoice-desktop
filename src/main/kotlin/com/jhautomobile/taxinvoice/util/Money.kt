package com.jhautomobile.taxinvoice.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToLong

/** Money / tax helpers (identical rules to the Android app). */
object Money {

    /**
     * Given the final total (incl. tax), work backwards to the taxable unit price
     * by removing CGST + SGST.  e.g. 2139 with 9% + 9% -> 2139 / 1.18 = 1812.71
     */
    fun unitPriceFromTotal(total: Double, cgstPercent: Double, sgstPercent: Double): Double {
        val divisor = 1.0 + (cgstPercent + sgstPercent) / 100.0
        if (divisor <= 0.0) return total
        return round2(total / divisor)
    }

    fun round2(value: Double): Double = (value * 100.0).roundToLong() / 100.0

    fun format(value: Double): String = String.format(Locale.US, "%.2f", value)

    fun formatTrim(value: Double): String {
        val r = round2(value)
        return if (r == r.toLong().toDouble()) r.toLong().toString()
        else String.format(Locale.US, "%.2f", r)
    }
}

object Dates {
    private val fmt = SimpleDateFormat("dd/MM/yyyy", Locale.US)
    fun format(millis: Long): String = fmt.format(Date(millis))
}

package com.example.codcalc

import android.content.Context

data class SavedQuote(
    val distanceKm: Double,
    val subtotal: Double,
    val vehicle: String,
    val deliveryFee: Double,
    val grandTotal: Double,
    val zone: String,
    val freeDelivery: Boolean,
    val timestamp: Long
)

object QuoteStorage {
    private const val PREFS = "codcalc_prefs"

    // SharedPreferences has no Double type, so doubles are stored as text
    fun save(context: Context, q: SavedQuote) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString("distance", q.distanceKm.toString())
            .putString("subtotal", q.subtotal.toString())
            .putString("vehicle", q.vehicle)
            .putString("fee", q.deliveryFee.toString())
            .putString("total", q.grandTotal.toString())
            .putString("zone", q.zone)
            .putBoolean("free", q.freeDelivery)
            .putLong("time", q.timestamp)
            .apply()
    }

    // Returns null if nothing has been saved yet
    fun load(context: Context): SavedQuote? {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (!p.contains("total")) return null
        return SavedQuote(
            distanceKm = p.getString("distance", "0")?.toDoubleOrNull() ?: 0.0,
            subtotal = p.getString("subtotal", "0")?.toDoubleOrNull() ?: 0.0,
            vehicle = p.getString("vehicle", "") ?: "",
            deliveryFee = p.getString("fee", "0")?.toDoubleOrNull() ?: 0.0,
            grandTotal = p.getString("total", "0")?.toDoubleOrNull() ?: 0.0,
            zone = p.getString("zone", "") ?: "",
            freeDelivery = p.getBoolean("free", false),
            timestamp = p.getLong("time", 0L)
        )
    }

    fun clear(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().clear().apply()
    }
}
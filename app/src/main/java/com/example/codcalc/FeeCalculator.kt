package com.example.codcalc

enum class Vehicle { MOTORCYCLE, CAR }

data class QuoteResult(
    val deliveryFee: Double,
    val grandTotal: Double,
    val zone: String,
    val freeDelivery: Boolean,
    val recommendation: String
)

object FeeCalculator {
    const val MIN_KM = 0.1
    const val MAX_KM = 30.0
    const val FREE_MIN_SUBTOTAL = 50.0
    const val FREE_MAX_KM = 10.0

    // Returns an error message, or null if inputs are valid
    fun validate(distanceKm: Double?, subtotal: Double?): String? {
        if (distanceKm == null || distanceKm < MIN_KM || distanceKm > MAX_KM)
            return "Distance must be between 0.1 km and 30.0 km"
        if (subtotal == null || subtotal <= 0.0)
            return "Order subtotal must be greater than RM0.00"
        return null
    }

    fun calculate(
        distanceKm: Double,
        subtotal: Double,
        vehicle: Vehicle,
        peakHour: Boolean,
        heavyRain: Boolean
    ): QuoteResult {
        val base = if (vehicle == Vehicle.MOTORCYCLE) 3.00 else 5.00
        val perKm = if (vehicle == Vehicle.MOTORCYCLE) 0.80 else 1.20

        var fee = base + (maxOf(0.0, distanceKm - 3.0) * perKm)
        if (peakHour) fee += 2.00
        if (heavyRain) fee += 2.00

        val free = subtotal >= FREE_MIN_SUBTOTAL && distanceKm <= FREE_MAX_KM
        if (free) fee = 0.0
        fee = round2(fee)

        val zone = when {
            distanceKm <= 5.0 -> "Nearby Zone"
            distanceKm <= 15.0 -> "Standard Zone"
            else -> "Extended Zone"
        }

        val note = when {
            free -> "Free delivery unlocked"
            distanceKm > FREE_MAX_KM -> "Free delivery only applies within 10 km"
            else -> "Customer needs RM%.2f more to qualify for free delivery within 10 km"
                .format(FREE_MIN_SUBTOTAL - subtotal)
        }

        return QuoteResult(fee, round2(subtotal + fee), zone, free, note)
    }

    private fun round2(x: Double) = Math.round(x * 100.0) / 100.0
}
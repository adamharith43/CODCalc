package com.example.codcalc

import org.junit.Assert
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class FeeCalculatorTest {
    @Test
    fun tc1_normal() {
        val r = FeeCalculator.calculate(6.0, 24.0, Vehicle.MOTORCYCLE, false, false)
        Assert.assertEquals(5.40, r.deliveryFee, 0.001)
        Assert.assertEquals(29.40, r.grandTotal, 0.001)
        Assert.assertEquals("Standard Zone", r.zone)
    }
    @Test
    fun tc2_carRain() {
        val r = FeeCalculator.calculate(2.5, 35.0, Vehicle.CAR, false, true)
        Assert.assertEquals(7.00, r.deliveryFee, 0.001)
        Assert.assertEquals(42.00, r.grandTotal, 0.001)
        Assert.assertEquals("Nearby Zone", r.zone)
    }
    @Test
    fun tc3_freeBoundary() {
        val r = FeeCalculator.calculate(10.0, 50.0, Vehicle.CAR, true, false)
        Assert.assertEquals(0.0, r.deliveryFee, 0.001)
        Assert.assertEquals(50.0, r.grandTotal, 0.001)
        Assert.assertEquals("Standard Zone", r.zone)
    }
    @Test
    fun tc4_invalidDistance() {
        Assert.assertEquals(
            "Distance must be between 0.1 km and 30.0 km",
            FeeCalculator.validate(35.0, 20.0)
        )
    }
    @Test fun carPeakAndRain_12km() {
        // 5.00 + 9 x 1.20 + 2 + 2 = 19.80
        val r = FeeCalculator.calculate(12.0, 20.0, Vehicle.CAR, true, true)
        assertEquals(19.80, r.deliveryFee, 0.001)
        assertEquals(39.80, r.grandTotal, 0.001)
        assertEquals("Standard Zone", r.zone)
    }
    @Test fun justBelowFreeThreshold() {
        // 3.00 + 7 x 0.80 = 8.60, subtotal RM49.99 is not enough
        val r = FeeCalculator.calculate(10.0, 49.99, Vehicle.MOTORCYCLE, false, false)
        assertFalse(r.freeDelivery)
        assertEquals(8.60, r.deliveryFee, 0.001)
    }
    @Test fun justOverFreeDistance() {
        // 10.1 km is beyond the free-delivery limit
        val r = FeeCalculator.calculate(10.1, 60.0, Vehicle.MOTORCYCLE, false, false)
        assertFalse(r.freeDelivery)
        assertEquals(8.68, r.deliveryFee, 0.001)
    }
    @Test fun extendedZone() {
        val r = FeeCalculator.calculate(15.1, 20.0, Vehicle.CAR, false, false)
        assertEquals("Extended Zone", r.zone)
    }
    @Test fun validDistanceBoundaries() {
        assertNull(FeeCalculator.validate(0.1, 10.0))
        assertNull(FeeCalculator.validate(30.0, 10.0))
        assertNotNull(FeeCalculator.validate(0.0, 10.0))
    }
    @Test fun invalidSubtotal() {
        assertNotNull(FeeCalculator.validate(5.0, 0.0))
        assertNotNull(FeeCalculator.validate(5.0, null))
    }
}
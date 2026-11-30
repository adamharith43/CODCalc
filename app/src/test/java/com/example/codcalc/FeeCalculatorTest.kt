package com.example.codcalc

import org.junit.Assert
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
}
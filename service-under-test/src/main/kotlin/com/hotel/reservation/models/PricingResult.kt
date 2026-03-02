package com.hotel.reservation.models

data class PricingResult(
    val basePrice: Double,
    val seasonalAdjustment: Double,
    val lengthOfStayDiscount: Double,
    val discountCodeReduction: Double,
    val totalPrice: Double,
    val appliedDiscounts: List<String>
)

package com.hotel.reservation.models

import java.time.LocalDate

data class DiscountCode(
    val code: String,
    val discountPercent: Double,
    val isCorporate: Boolean = false,
    val validFrom: LocalDate,
    val validUntil: LocalDate,
    val minNights: Int = 1,
    val maxUses: Int = Int.MAX_VALUE,
    var currentUses: Int = 0
)

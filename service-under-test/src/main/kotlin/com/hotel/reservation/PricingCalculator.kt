package com.hotel.reservation

import com.hotel.reservation.models.*
import java.time.LocalDate
import java.time.temporal.ChronoUnit

class PricingCalculator(
    private val discountCodes: Map<String, DiscountCode> = emptyMap()
) {

    companion object {
        const val MAX_COMBINED_DISCOUNT_PERCENT = 0.35 // 35% cap on total discounts
        const val LONG_STAY_THRESHOLD = 7              // nights
        const val LONG_STAY_DISCOUNT = 0.10            // 10%
        const val EXTENDED_STAY_THRESHOLD = 14          // nights
        const val EXTENDED_STAY_DISCOUNT = 0.15         // 15%
    }

    fun calculate(
        roomType: RoomType,
        checkIn: LocalDate,
        checkOut: LocalDate,
        discountCode: String? = null
    ): PricingResult {
        val nights = ChronoUnit.DAYS.between(checkIn, checkOut).toInt()
        val appliedDiscounts = mutableListOf<String>()

        // Calculate base price and seasonal adjustments per night
        var totalBase = 0.0
        var totalSeasonal = 0.0
        var currentDate = checkIn

        while (currentDate.isBefore(checkOut)) {
            val season = determineSeason(currentDate)
            val nightRate = roomType.baseRate * season.rateMultiplier
            totalBase += roomType.baseRate
            totalSeasonal += nightRate - roomType.baseRate
            currentDate = currentDate.plusDays(1)
        }

        val subtotal = totalBase + totalSeasonal

        // Length-of-stay discount (only the higher tier applies)
        var lengthDiscount = 0.0
        if (nights >= EXTENDED_STAY_THRESHOLD) {
            lengthDiscount = subtotal * EXTENDED_STAY_DISCOUNT
            appliedDiscounts.add("Extended stay discount (${(EXTENDED_STAY_DISCOUNT * 100).toInt()}%)")
        } else if (nights >= LONG_STAY_THRESHOLD) {
            lengthDiscount = subtotal * LONG_STAY_DISCOUNT
            appliedDiscounts.add("Long stay discount (${(LONG_STAY_DISCOUNT * 100).toInt()}%)")
        }

        // Discount code application
        var codeDiscount = 0.0
        if (discountCode != null) {
            val code = discountCodes[discountCode]
            if (code != null && isDiscountCodeValid(code, checkIn, roomType)) {
                codeDiscount = subtotal * (code.discountPercent / 100.0)
                appliedDiscounts.add("Discount code '$discountCode' (${code.discountPercent}%)")
                code.currentUses++
            }
        }

        // Stacking rules: total discount percentage is capped
        val totalDiscountAmount = lengthDiscount + codeDiscount
        val totalDiscountPercent = if (subtotal > 0) totalDiscountAmount / subtotal else 0.0

        val finalDiscount = if (totalDiscountPercent > MAX_COMBINED_DISCOUNT_PERCENT) {
            appliedDiscounts.add("Discount capped at ${(MAX_COMBINED_DISCOUNT_PERCENT * 100).toInt()}%")
            subtotal * MAX_COMBINED_DISCOUNT_PERCENT
        } else {
            totalDiscountAmount
        }

        val totalPrice = subtotal - finalDiscount

        return PricingResult(
            basePrice = totalBase,
            seasonalAdjustment = totalSeasonal,
            lengthOfStayDiscount = lengthDiscount,
            discountCodeReduction = codeDiscount,
            totalPrice = maxOf(totalPrice, 0.0),
            appliedDiscounts = appliedDiscounts
        )
    }

    internal fun determineSeason(date: LocalDate): Season {
        val month = date.monthValue
        val day = date.dayOfMonth

        return when {
            // Peak: Dec 20 – Jan 5 (holiday season)
            (month == 12 && day >= 20) || (month == 1 && day <= 5) -> Season.PEAK
            // High: Jun – Aug (summer)
            month in 6..8 -> Season.HIGH
            // Low: Nov, Feb, Mar, rest of Dec, rest of Jan
            month == 11 || month == 2 || month == 3 ||
                (month == 12 && day < 20) || (month == 1 && day > 5) -> Season.LOW
            // Regular: Apr, May, Sep, Oct
            else -> Season.REGULAR
        }
    }

    private fun isDiscountCodeValid(
        code: DiscountCode,
        checkIn: LocalDate,
        roomType: RoomType
    ): Boolean {
        if (code.currentUses >= code.maxUses) return false
        if (checkIn.isBefore(code.validFrom) || checkIn.isAfter(code.validUntil)) return false
        if (code.isCorporate && !roomType.isCorporateEligible()) return false
        return true
    }
}

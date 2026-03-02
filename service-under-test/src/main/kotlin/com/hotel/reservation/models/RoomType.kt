package com.hotel.reservation.models

enum class RoomType(val baseRate: Double, val maxOccupancy: Int) {
    STANDARD(100.0, 2),
    DELUXE(175.0, 3),
    SUITE(300.0, 4),
    PENTHOUSE(500.0, 6);

    /**
     * Corporate discount codes can only be applied to eligible room types.
     * Standard rooms are excluded from corporate rate programs.
     */
    fun isCorporateEligible(): Boolean = this != STANDARD
}

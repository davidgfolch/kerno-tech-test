package com.hotel.reservation.models

enum class Season(val rateMultiplier: Double) {
    LOW(0.8),
    REGULAR(1.0),
    HIGH(1.3),
    PEAK(1.6)
}

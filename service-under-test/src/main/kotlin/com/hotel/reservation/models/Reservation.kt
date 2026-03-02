package com.hotel.reservation.models

import java.time.Instant
import java.time.LocalDate

data class Reservation(
    val id: String,
    val roomId: String,
    val roomType: RoomType,
    val guestName: String,
    val guestEmail: String,
    val checkIn: LocalDate,
    val checkOut: LocalDate,
    val occupancy: Int,
    val status: BookingStatus = BookingStatus.PENDING,
    val totalPrice: Double? = null,
    val discountCode: String? = null,
    val createdAt: Instant = Instant.now()
)

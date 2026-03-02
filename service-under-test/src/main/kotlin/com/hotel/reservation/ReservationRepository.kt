package com.hotel.reservation

import com.hotel.reservation.models.BookingStatus
import com.hotel.reservation.models.Reservation

interface ReservationRepository {
    fun save(reservation: Reservation): Reservation
    fun findById(id: String): Reservation?
    fun findByRoomId(roomId: String): List<Reservation>
    fun findByGuestEmail(email: String): List<Reservation>
    fun findActiveByRoomId(roomId: String): List<Reservation>
    fun delete(id: String): Boolean
}

class InMemoryReservationRepository : ReservationRepository {
    private val reservations = mutableMapOf<String, Reservation>()

    override fun save(reservation: Reservation): Reservation {
        reservations[reservation.id] = reservation
        return reservation
    }

    override fun findById(id: String): Reservation? = reservations[id]

    override fun findByRoomId(roomId: String): List<Reservation> =
        reservations.values.filter { it.roomId == roomId }

    override fun findByGuestEmail(email: String): List<Reservation> =
        reservations.values.filter { it.guestEmail == email }

    override fun findActiveByRoomId(roomId: String): List<Reservation> =
        reservations.values.filter {
            it.roomId == roomId && it.status in listOf(
                BookingStatus.PENDING,
                BookingStatus.CONFIRMED,
                BookingStatus.CHECKED_IN
            )
        }

    override fun delete(id: String): Boolean = reservations.remove(id) != null
}

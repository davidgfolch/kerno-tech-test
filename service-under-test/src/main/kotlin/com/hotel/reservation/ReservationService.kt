package com.hotel.reservation

import com.hotel.reservation.models.*
import java.time.LocalDate

class ReservationService(
    private val repository: ReservationRepository,
    private val pricingCalculator: PricingCalculator,
    private val notificationService: NotificationService
) {

    fun createReservation(request: CreateReservationRequest): Result<Reservation> {
        // Validate dates
        if (!request.checkOut.isAfter(request.checkIn)) {
            return Result.failure(
                IllegalArgumentException("Check-out date must be after check-in date")
            )
        }

        // Validate occupancy against room type limits
        if (request.occupancy > request.roomType.maxOccupancy) {
            return Result.failure(
                IllegalArgumentException(
                    "Room type ${request.roomType} allows max ${request.roomType.maxOccupancy} guests, " +
                        "but ${request.occupancy} requested"
                )
            )
        }

        if (request.occupancy <= 0) {
            return Result.failure(
                IllegalArgumentException("Occupancy must be at least 1")
            )
        }

        // Check for scheduling conflicts with existing reservations
        if (hasConflict(request.roomId, request.checkIn, request.checkOut)) {
            return Result.failure(
                IllegalStateException(
                    "Room ${request.roomId} is not available for the requested dates"
                )
            )
        }

        // Calculate pricing
        val pricing = pricingCalculator.calculate(
            roomType = request.roomType,
            checkIn = request.checkIn,
            checkOut = request.checkOut,
            discountCode = request.discountCode
        )

        val reservation = Reservation(
            id = generateId(),
            roomId = request.roomId,
            roomType = request.roomType,
            guestName = request.guestName,
            guestEmail = request.guestEmail,
            checkIn = request.checkIn,
            checkOut = request.checkOut,
            occupancy = request.occupancy,
            status = BookingStatus.CONFIRMED,
            totalPrice = pricing.totalPrice,
            discountCode = request.discountCode
        )

        val saved = repository.save(reservation)

        // Send confirmation — notification failures don't roll back the booking
        notificationService.sendBookingConfirmation(saved)

        return Result.success(saved)
    }

    fun cancelReservation(reservationId: String): Result<Reservation> {
        val reservation = repository.findById(reservationId)
            ?: return Result.failure(
                NoSuchElementException("Reservation $reservationId not found")
            )

        if (reservation.status == BookingStatus.CANCELLED) {
            return Result.failure(
                IllegalStateException("Reservation is already cancelled")
            )
        }

        if (reservation.status == BookingStatus.CHECKED_IN) {
            return Result.failure(
                IllegalStateException("Cannot cancel a reservation that is already checked in")
            )
        }

        val cancelled = reservation.copy(status = BookingStatus.CANCELLED)
        repository.save(cancelled)

        notificationService.sendCancellationConfirmation(cancelled)

        return Result.success(cancelled)
    }

    fun getReservation(reservationId: String): Reservation? {
        return repository.findById(reservationId)
    }

    fun getReservationsForGuest(email: String): List<Reservation> {
        return repository.findByGuestEmail(email)
    }

    /**
     * Checks whether a new reservation would conflict with existing active reservations
     * for the same room. Two reservations conflict if their date ranges overlap.
     */
    internal fun hasConflict(roomId: String, checkIn: LocalDate, checkOut: LocalDate): Boolean {
        val activeReservations = repository.findActiveByRoomId(roomId)
        return activeReservations.any { existing ->
            !checkOut.isBefore(existing.checkIn) && !existing.checkOut.isBefore(checkIn)
        }
    }

    private fun generateId(): String =
        "RES-${System.currentTimeMillis()}-${(1000..9999).random()}"
}

data class CreateReservationRequest(
    val roomId: String,
    val roomType: RoomType,
    val guestName: String,
    val guestEmail: String,
    val checkIn: LocalDate,
    val checkOut: LocalDate,
    val occupancy: Int,
    val discountCode: String? = null
)

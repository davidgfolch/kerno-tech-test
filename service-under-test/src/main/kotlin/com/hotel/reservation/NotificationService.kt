package com.hotel.reservation

import com.hotel.reservation.models.Reservation
import java.time.Instant
import java.time.temporal.ChronoUnit

class NotificationService(
    private val maxRetries: Int = 3,
    private val rateLimitPerMinute: Int = 10
) {
    private val sentTimestamps = mutableListOf<Instant>()
    private val sentNotifications = mutableListOf<Notification>()

    fun sendBookingConfirmation(reservation: Reservation): Boolean {
        val subject = "Booking Confirmation - ${reservation.id}"
        val body = renderConfirmationTemplate(reservation)
        return sendWithRetry(reservation.guestEmail, subject, body, NotificationType.CONFIRMATION)
    }

    fun sendCancellationConfirmation(reservation: Reservation): Boolean {
        val subject = "Booking Cancellation - ${reservation.id}"
        val body = renderCancellationTemplate(reservation)
        return sendWithRetry(reservation.guestEmail, subject, body, NotificationType.CANCELLATION)
    }

    private fun sendWithRetry(
        to: String,
        subject: String,
        body: String,
        type: NotificationType
    ): Boolean {
        var lastException: Exception? = null

        repeat(maxRetries) { attempt ->
            try {
                if (!checkRateLimit()) {
                    throw RateLimitExceededException(
                        "Rate limit of $rateLimitPerMinute notifications per minute exceeded"
                    )
                }

                doSend(to, subject, body)

                sentTimestamps.add(Instant.now())
                sentNotifications.add(
                    Notification(to, subject, body, type, Instant.now())
                )

                return true
            } catch (e: RateLimitExceededException) {
                // Don't retry on rate limit — fail immediately
                throw e
            } catch (e: Exception) {
                lastException = e
                Thread.sleep(1000L * (attempt + 1)) // linear backoff
            }
        }

        // All retries exhausted — notification failed silently
        return false
    }

    internal fun checkRateLimit(): Boolean {
        val oneMinuteAgo = Instant.now().minus(1, ChronoUnit.MINUTES)
        sentTimestamps.removeAll { it.isBefore(oneMinuteAgo) }
        return sentTimestamps.size < rateLimitPerMinute
    }

    internal fun renderConfirmationTemplate(reservation: Reservation): String {
        val nights = ChronoUnit.DAYS.between(reservation.checkIn, reservation.checkOut)
        return """
            |Dear ${reservation.guestName},
            |
            |Your reservation has been confirmed!
            |
            |Reservation Details:
            |  Confirmation #: ${reservation.id}
            |  Room: ${reservation.roomType.name} (${reservation.roomId})
            |  Check-in: ${reservation.checkIn}
            |  Check-out: ${reservation.checkOut}
            |  Duration: $nights night${if (nights > 1) "s" else ""}
            |  Guests: ${reservation.occupancy}
            |  Total: $${reservation.totalPrice?.let { "%.2f".format(it) } ?: "TBD"}
            |
            |Thank you for choosing our hotel!
        """.trimMargin()
    }

    internal fun renderCancellationTemplate(reservation: Reservation): String {
        return """
            |Dear ${reservation.guestName},
            |
            |Your reservation ${reservation.id} has been cancelled.
            |
            |If you did not request this cancellation, please contact us immediately.
            |
            |Thank you,
            |Hotel Reservations Team
        """.trimMargin()
    }

    private fun doSend(to: String, subject: String, body: String) {
        if (to.isBlank()) {
            throw IllegalArgumentException("Recipient email cannot be blank")
        }
        // In a real implementation, this would call an email/SMS provider.
        // For this codebase it's a no-op placeholder that can throw on failure.
    }

    fun getSentNotifications(): List<Notification> = sentNotifications.toList()
}

data class Notification(
    val to: String,
    val subject: String,
    val body: String,
    val type: NotificationType,
    val sentAt: Instant
)

enum class NotificationType {
    CONFIRMATION,
    CANCELLATION,
    REMINDER
}

class RateLimitExceededException(message: String) : RuntimeException(message)

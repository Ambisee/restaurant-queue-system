package com.github.ambisee.restaurant_queue_system.exception

sealed class ServiceException(message: String) : RuntimeException(message) {

    class NoTableFoundException(id: Long?) :
        ServiceException("No table found with id: $id")

    class TableUnavailableException(id: Long?) :
        ServiceException("Table with id: $id is unavailable")

    class NoReservationFoundException(id: Long?) :
        ServiceException("No reservation found with id: $id")

    class ReservationInactiveException(id: Long?) :
        ServiceException("Reservation with id: $id is not in the expected status or is inactive")

    class InsufficientSeatsException(requiredSeatCount: Int, tableSeatCount: Int) :
        ServiceException("Table should have at least $requiredSeatCount seats, but it only has $tableSeatCount.")

    class ReservationNotCalledException(id: Long?) :
        ServiceException("Reservation with id: $id has not been called yet")

    class MismatchReservationTableException(reservationId: Long?, tableId: Long?) :
        ServiceException("Reservation with id: $reservationId is not assigned to table with id: $tableId when called")

    class InvalidReservationTableStateException(reservationId: Long?, tableId: Long?) :
        ServiceException("Invalid state for reservation with id: $reservationId and table with id: $tableId")

    class InvalidReservationCancellationException(reservationId: Long?) :
        ServiceException("Reservation with id: $reservationId cannot be cancelled")
}
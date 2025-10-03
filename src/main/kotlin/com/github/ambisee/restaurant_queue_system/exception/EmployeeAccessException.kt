package com.github.ambisee.restaurant_queue_system.exception

sealed class EmployeeAccessException(message: String) : RuntimeException(message) {

    class NoTableFoundException(id: Long?) :
        EmployeeAccessException("No table found with id: $id")

    class TableUnavailableException(id: Long?) :
        EmployeeAccessException("Table with id: $id is unavailable")

    class NoReservationFoundException(id: Long?) :
        EmployeeAccessException("No reservation found with id: $id")

    class ReservationInactiveException(id: Long?) :
        EmployeeAccessException("Reservation with id: $id is not in the expected status or is inactive")

    class ReservationNotCalledException(id: Long?) :
        EmployeeAccessException("Reservation with id: $id has not been called yet")

    class MismatchReservationTableException(reservationId: Long?, tableId: Long?) :
        EmployeeAccessException("Reservation with id: $reservationId is not assigned to table with id: $tableId when called")

    class InvalidReservationTableStateException(reservationId: Long?, tableId: Long?) :
        EmployeeAccessException("Invalid state for reservation with id: $reservationId and table with id: $tableId")
}
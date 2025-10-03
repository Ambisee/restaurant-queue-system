package com.github.ambisee.restaurant_queue_system.entity

sealed class EmployeeAccessInputData {

    class ReservationAndTable(
        val reservationId: Long?,
        val tableId: Long?
    ) : EmployeeAccessInputData()

}
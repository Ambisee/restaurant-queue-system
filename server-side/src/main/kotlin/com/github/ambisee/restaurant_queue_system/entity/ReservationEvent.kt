package com.github.ambisee.restaurant_queue_system.entity

sealed class ReservationEvent(val name: String) {

    data class Created(
        val reservation: Reservation,
        val position: Int,
    ) : ReservationEvent("Created") {
        override fun toData() = mapOf(
            "reservation" to reservation,
            "position" to position
        )
    }

    data class PositionChange(val reservation: Reservation, val position: Int) : ReservationEvent("PositionChange") {
        override fun toData() = mapOf("reservation" to reservation, "position" to position)
    }

    class FrontOfQueue(val reservation: Reservation) : ReservationEvent("FrontOfQueue") {
        override fun toData() = mapOf("reservation" to reservation)
    }

    data class Called(val reservation: Reservation) : ReservationEvent("Called") {
        override fun toData() = mapOf("reservation" to reservation)
    }

    class Cancelled(val reservation: Reservation) : ReservationEvent("Cancelled") {
        override fun toData() = mapOf("reservation" to reservation)
    }

    open fun toData(): Map<String, Any?> = mapOf()

}

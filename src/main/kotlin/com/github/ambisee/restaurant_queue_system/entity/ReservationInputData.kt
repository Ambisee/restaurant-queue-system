package com.github.ambisee.restaurant_queue_system.entity

sealed class ReservationInputData {

    data class Create(
        val name: String?,
        val numberOfPeople: Int?
    ) : ReservationInputData()

    data class Read(
        val id: Long?
    ) : ReservationInputData()

}
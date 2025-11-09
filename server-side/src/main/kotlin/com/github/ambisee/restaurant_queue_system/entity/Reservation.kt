package com.github.ambisee.restaurant_queue_system.entity

import org.springframework.data.annotation.Id
import java.sql.Timestamp

data class Reservation(

    @Id
    val id: Long? = null,

    val createdAt: Timestamp,

    val name: String,

    val numberOfPeople: Int,

    val status: ReservationStatus = ReservationStatus()

)

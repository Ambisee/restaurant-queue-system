package com.github.ambisee.restaurant_queue_system.entity

import org.springframework.data.annotation.Id

data class Table(

    @Id
    val id: Long? = null,

    val tableNumber: Int,

    val numberOfSeats: Int,

    val status: Status = Status.Free

) {

    enum class Status {
        Free, Reserved, AwaitCalled, Occupied, NotReady
    }

}
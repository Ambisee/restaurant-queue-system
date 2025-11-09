package com.github.ambisee.restaurant_queue_system.entity

import org.springframework.data.jdbc.core.mapping.AggregateReference

data class ReservationStatus(

    val type: Type = Type.InQueue,

    val table: AggregateReference<Table, Long>? = null,

) {

    enum class Type {
        InQueue,
        FrontOfQueue,
        Calling,
        Unanswered,
        Seated,
        Done,
        Cancelled
    }

}
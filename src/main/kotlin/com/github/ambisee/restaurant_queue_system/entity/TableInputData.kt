package com.github.ambisee.restaurant_queue_system.entity

sealed class TableInputData {

    class Create(
        val tableNumber: Int? = null,
        val numberOfSeats: Int? = null
    ) : TableInputData()

    class Search(

        val tableNumber: Int? = null,

        val numberOfSeats: Int? = null,

        val numberOfSeatsOperator: Operator = Operator.Equal,

        val status: String? = null

    ) : TableInputData() {
        fun toMap() = mapOf(
            "tableNumber" to tableNumber,
            "numberOfSeats" to numberOfSeats,
            "numberOfSeatsOperator" to numberOfSeatsOperator.name,
            "status" to status,
        )

        enum class Operator {
            Equal, LessThan, GreaterThan
        }
    }

    class UpdateStatus(

        val tableId: Long? = null,

        val status: String? = null

    ) : TableInputData()
}
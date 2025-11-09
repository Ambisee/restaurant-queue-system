package com.github.ambisee.restaurant_queue_system.service

import com.github.ambisee.restaurant_queue_system.entity.Reservation
import com.github.ambisee.restaurant_queue_system.entity.Table
import com.github.ambisee.restaurant_queue_system.util.RestaurantQueueSystemApplicationLogger
import org.springframework.stereotype.Service

@Service
class TableArrangementService(
    private val logger: RestaurantQueueSystemApplicationLogger
) {

    fun calculateArrangement(
        tables: List<Table>,
        queue: List<Reservation>,
        strategy: ArrangeStrategy = ArrangeStrategy.FirstComeFirstServe
    ): Map<Reservation, Table> {
        logger.info(
            this::class.java,
            "calculateArrangement",
            "reservations in queue: ${queue.size}, free tables: ${tables.size} strategy: $strategy"
        )

        return when (strategy) {
            ArrangeStrategy.FirstComeFirstServe -> firstComeFirstServe(tables, queue)
        }
    }

    private fun firstComeFirstServe(
        tables: List<Table>,
        queue: List<Reservation>
    ): Map<Reservation, Table> {
        if (tables.isEmpty() || queue.isEmpty()) {
            return emptyMap()
        }

        val seatsToTableMap = tables
            .groupBy { it.numberOfSeats }
            .mapValues { it.value.reversed().toMutableList() }
        val availableNumberOfSeats = seatsToTableMap.keys.toMutableList()

        val result = mutableMapOf<Reservation, Table>()
        for (i in 0 until queue.size) {
            val reservation = queue[i]
            val numberOfSeat = availableNumberOfSeats.run {
                val index = bisectLeft(reservation.numberOfPeople)
                if (index !in 0..this.lastIndex) return@run -1
                this[index]
            }

            if (numberOfSeat == -1) {
                continue
            }

            seatsToTableMap[numberOfSeat]
                ?.removeLast()
                ?.let { result[reservation] = it }

            if (seatsToTableMap[numberOfSeat]?.isEmpty() == true) {
                availableNumberOfSeats.remove(numberOfSeat)
            }
        }

        return result.toMap()
    }

    /**
     * Returns an index `x` to a sorted set which fulfills the following
     * condition in the sorted set `S`, given the value `V`
     *
     * - for `i < x`, `S[i] < V`
     * - for `x <= i`, `V <= S[i]`
     * - If `x == -1`, unable to determine
     */
    private fun MutableList<Int>.bisectLeft(value: Int): Int {
        if (value > this.last()) {
            return this.size
        }

        var left = 0
        var right = this.lastIndex

        var answer: Int = -1

        var mid: Int
        while (left <= right) {
            mid = left + (right - left) / 2
            if (value <= this[mid]) {
                answer = mid
                right = mid - 1
            } else {
                left = mid + 1
            }
        }

        return answer
    }

    enum class ArrangeStrategy {
        FirstComeFirstServe
    }

}
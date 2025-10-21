package com.github.ambisee.restaurant_queue_system.service

import com.github.ambisee.restaurant_queue_system.entity.Reservation
import com.github.ambisee.restaurant_queue_system.entity.Table
import com.github.ambisee.restaurant_queue_system.util.RestaurantQueueSystemApplicationLogger
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.mockito.junit.jupiter.MockitoExtension
import org.springframework.test.context.event.annotation.BeforeTestClass
import java.sql.Timestamp
import kotlin.test.assertEquals

@ExtendWith(MockitoExtension::class)
class TableArrangementServiceTest {

    @Mock
    private lateinit var logger: RestaurantQueueSystemApplicationLogger

    @InjectMocks
    private lateinit var service: TableArrangementService

    @BeforeTestClass
    fun setup() {
        MockitoAnnotations.openMocks(this)
    }

    @Test
    fun `it should output the correct recommendations with the first-come-first-serve strategy`() {
        // region given
        val tables = listOf(
            Table(tableNumber = 1, numberOfSeats = 2),
            Table(tableNumber = 2, numberOfSeats = 2),
            Table(tableNumber = 3, numberOfSeats = 2),
            Table(tableNumber = 4, numberOfSeats = 4),
        )

        val queue = listOf(
            Reservation(createdAt = Timestamp(0L), name = "Adam", numberOfPeople = 2),
            Reservation(createdAt = Timestamp(1L), name = "Bob", numberOfPeople = 4),
            Reservation(createdAt = Timestamp(2L), name = "Carl", numberOfPeople = 4),
            Reservation(createdAt = Timestamp(3L), name = "Denzel", numberOfPeople = 2)
        )
        // endregion

        // region when
        val actual = service.calculateArrangement(tables, queue)
        // endregion

        // region then
        val expected = mapOf(
            queue[0] to tables[0],
            queue[1] to tables[3],
            queue[3] to tables[1]
        )

        assertEquals(expected, actual)
        // endregion
    }

}
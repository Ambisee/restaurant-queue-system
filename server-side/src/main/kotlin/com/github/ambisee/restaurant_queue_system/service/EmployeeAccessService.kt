package com.github.ambisee.restaurant_queue_system.service

import com.github.ambisee.restaurant_queue_system.entity.*
import com.github.ambisee.restaurant_queue_system.exception.ServiceException
import com.github.ambisee.restaurant_queue_system.repository.EventEmitterRepository
import com.github.ambisee.restaurant_queue_system.repository.ReservationRepository
import com.github.ambisee.restaurant_queue_system.repository.TableRepository
import com.github.ambisee.restaurant_queue_system.util.*
import org.springframework.data.jdbc.core.mapping.AggregateReference
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter

@Service
class EmployeeAccessService(
    private val logger: RestaurantQueueSystemApplicationLogger,
    private val tableArrangementService: TableArrangementService,
    private val eventEmitterRepository: EventEmitterRepository,
    private val reservationRepository: ReservationRepository,
    private val tableRepository: TableRepository,
    private val employeeAccessInputValidator: EmployeeAccessInputValidator,
    private val reservationInputValidator: ReservationInputValidator,
    private val tableInputValidator: TableInputValidator,
) {

    fun getTables(inputData: TableInputData.Search): List<Table> {
        logger.info(
            this::class.java,
            "getTables",
            "search params: $inputData"
        )
        tableInputValidator.validateObject(inputData)

        return tableRepository.search(inputData)
    }

    fun getQueueReservations(): List<Reservation> {
        logger.info(
            this::class.java,
            "getQueueReservations",
            ""
        )

        return reservationRepository.getQueue()
    }

    fun recommendTableArrangements(): Map<String, Any> {
        logger.info(
            this::class.java,
            "calculatePossibleTableArrangement",
            ""
        )

        var reservations: List<Reservation> = emptyList()
        var tables: List<Table> = emptyList()
        var retrievalTimestamp: Long = 0L

        DatabaseUtil.runInTransaction {
            retrievalTimestamp = System.currentTimeMillis()
            reservations = reservationRepository.getQueue()
            tables = tableRepository.findByStatus(Table.Status.Free)
        }

        val recommendations = tableArrangementService.calculateArrangement(
            tables = tables,
            queue = reservations
        )

        return mapOf(
            "timestamp" to retrievalTimestamp,
            "recommendations" to recommendations.map { (reservation, table) ->
                mapOf(
                    "reservation" to reservation,
                    "table" to table
                )
            }
        )
    }

    fun callReservation(inputData: EmployeeAccessInputData.ReservationAndTable): Reservation {
        logger.info(
            this::class.java,
            "callReservation",
            "reservation id: ${inputData.reservationId}, table id: ${inputData.tableId}"
        )
        employeeAccessInputValidator.validateObject(inputData)

        requireNotNull(inputData.reservationId)
        requireNotNull(inputData.tableId)

        val reservation = reservationRepository.findByIdOrNull(inputData.reservationId)
        if (reservation?.id == null) {
            throw ServiceException.NoReservationFoundException(inputData.reservationId)
        } else if (!isReservationInQueue(reservation)) {
            throw ServiceException.ReservationInactiveException(inputData.reservationId)
        }

        val table = tableRepository.findByIdOrNull(inputData.tableId)
        if (table == null) {
            throw ServiceException.NoTableFoundException(inputData.tableId)
        } else if (!isTableFree(table)) {
            throw ServiceException.TableUnavailableException(inputData.tableId)
        } else if (table.numberOfSeats < reservation.numberOfPeople) {
            throw ServiceException.InsufficientSeatsException(
                requiredSeatCount = reservation.numberOfPeople,
                tableSeatCount = table.numberOfSeats
            )
        }

        val newTable = table.copy(status = Table.Status.AwaitCalled)
        val newReservation = reservation.copy(
            status = reservation.status.copy(
                table = AggregateReference.to(inputData.tableId),
                type = ReservationStatus.Type.Calling
            )
        )

        DatabaseUtil.runInTransaction {
            tableRepository.save(newTable)
            reservationRepository.save(newReservation)
        }

        emitReservationChangeEvent(newReservation, ReservationEvent.Called(newReservation))

        val queue = reservationRepository.getQueue()
        if (queue.isEmpty()) {
            return newReservation
        }

        queue.first()
            .let {
                val positionChangeEvent = ReservationEvent.PositionChange(it, 0)
                emitReservationChangeEvent(it, positionChangeEvent)

                val nextInQueueReservation = reservationRepository.save<Reservation>(
                    it.copy(
                        status = it.status.copy(type = ReservationStatus.Type.FrontOfQueue)
                    )
                )

                val frontOfQueueEvent = ReservationEvent.FrontOfQueue(reservation = nextInQueueReservation)
                emitReservationChangeEvent(it, frontOfQueueEvent)
            }

        for (idx in 1 until queue.size) {
            val queueReservation = queue[idx]
            val event = ReservationEvent.PositionChange(queueReservation, idx)
            emitReservationChangeEvent(queueReservation, event)
        }

        return newReservation
    }

    fun assignReservationToTable(
        inputData: EmployeeAccessInputData.ReservationAndTable
    ): Reservation {
        logger.info(
            this::class.java,
            "assignReservationToTable",
            "assign reservation id: ${inputData.reservationId} to tableId: ${inputData.tableId}"
        )
        employeeAccessInputValidator.validateObject(inputData)

        requireNotNull(inputData.reservationId)
        requireNotNull(inputData.tableId)

        val reservation = reservationRepository.findByIdOrNull(inputData.reservationId)
        if (reservation?.id == null) {
            throw ServiceException.NoReservationFoundException(inputData.reservationId)
        } else if (reservation.status.type != ReservationStatus.Type.Calling) {
            throw ServiceException.ReservationNotCalledException(inputData.reservationId)
        }

        val table = tableRepository.findByIdOrNull(inputData.tableId)
        if (table?.id == null) {
            throw ServiceException.NoTableFoundException(inputData.tableId)
        } else if (reservation.status.table?.id != table.id) {
            throw ServiceException.MismatchReservationTableException(
                inputData.reservationId,
                inputData.tableId,
            )
        }

        val newTable = table.copy(status = Table.Status.Occupied)
        val newReservation = reservation.let {
            it.copy(
                status = it.status.copy(type = ReservationStatus.Type.Seated)
            )
        }

        DatabaseUtil.run {
            tableRepository.update(newTable)
            reservationRepository.save(newReservation)
        }

        return newReservation
    }

    fun completeReservation(
        inputData: ReservationInputData.Read,
        isTableReady: Boolean = DEFAULT_IS_TABLE_READY
    ): Reservation {
        logger.info(
            this::class.java,
            "completeReservation",
            "inputData: ${inputData.id}, isTableReady: $isTableReady"
        )
        reservationInputValidator.validateObject(inputData)

        requireNotNull(inputData.id)

        val reservation = reservationRepository.findByIdOrNull(inputData.id)
        if (reservation?.id == null) {
            throw ServiceException.NoReservationFoundException(inputData.id)
        }

        val table = reservation.status.table?.id?.let { tableRepository.findByIdOrNull(it) }
        if (table?.id == null) {
            throw ServiceException.NoTableFoundException(reservation.status.table?.id)
        }

        val isTableStateInvalid = (reservation.status.table.id != table.id) ||
                (reservation.status.type != ReservationStatus.Type.Seated) ||
                (table.status != Table.Status.Occupied)
        if (isTableStateInvalid) {
            throw ServiceException.InvalidReservationTableStateException(reservation.id, table.id)
        }

        val newReservation =
            reservation.let { it.copy(status = it.status.copy(type = ReservationStatus.Type.Done, table = null)) }
        val newTable = table.copy(
            status = when (isTableReady) {
                true -> Table.Status.Free
                false -> Table.Status.NotReady
            }
        )

        DatabaseUtil.runInTransaction {
            reservationRepository.save(newReservation)
            tableRepository.update(newTable)
        }

        return newReservation
    }

    fun updateTableStatus(inputData: TableInputData.UpdateStatus): Table {
        logger.info(this::class.java, "updateTableStatus", "update table: $inputData")
        tableInputValidator.validateObject(inputData)

        requireNotNull(inputData.tableId)
        requireNotNull(inputData.status)

        val table = tableRepository.findByIdOrNull(inputData.tableId)
        if (table?.id == null) {
            throw ServiceException.NoTableFoundException(inputData.tableId)
        }

        val newTable = table.copy(status = Table.Status.valueOf(inputData.status))
        return tableRepository.save<Table>(newTable)
    }

    private fun emitReservationChangeEvent(
        reservation: Reservation,
        event: ReservationEvent
    ): Boolean {
        if (reservation.id == null) return false

        val emitter = eventEmitterRepository.getEventEmitter(reservation.id)
        if (emitter == null) return false

        eventEmitterRepository.emitEvent(
            emitter,
            SseEmitter.event()
                .name(event.name)
                .data(event.toData())
        )

        return true
    }

    private fun isTableFree(table: Table): Boolean {
        return table.status == Table.Status.Free
    }

    private fun isReservationInQueue(reservation: Reservation): Boolean {
        return reservation.status.type in listOf(
            ReservationStatus.Type.InQueue,
            ReservationStatus.Type.FrontOfQueue
        )
    }

    companion object {
        const val DEFAULT_IS_TABLE_READY: Boolean = false
    }

}
package com.github.ambisee.restaurant_queue_system.service

import com.github.ambisee.restaurant_queue_system.entity.*
import com.github.ambisee.restaurant_queue_system.exception.ServiceException
import com.github.ambisee.restaurant_queue_system.repository.EventEmitterRepository
import com.github.ambisee.restaurant_queue_system.repository.ReservationRepository
import com.github.ambisee.restaurant_queue_system.repository.TableRepository
import com.github.ambisee.restaurant_queue_system.util.DatabaseUtil
import com.github.ambisee.restaurant_queue_system.util.ReservationInputValidator
import com.github.ambisee.restaurant_queue_system.util.RestaurantQueueSystemApplicationLogger
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter
import java.sql.Timestamp

@Service
class ClientAccessService(
    private val logger: RestaurantQueueSystemApplicationLogger,
    private val commonAccessService: CommonAccessService,
    private val reservationInputValidator: ReservationInputValidator,
    private val reservationRepository: ReservationRepository,
    private val tableRepository: TableRepository,
    private val eventEmitterRepository: EventEmitterRepository
) {

    fun createReservation(
        inputData: ReservationInputData.Create,
        timestamp: Long,
    ): Reservation {
        logger.info(this::class.java, "createReservation", "create reservation request received.")
        reservationInputValidator.validateObject(inputData)

        requireNotNull(inputData.name)
        requireNotNull(inputData.numberOfPeople)

        val status = reservationRepository.getQueue()
            .let {
                if (it.isEmpty()) {
                    ReservationStatus.Type.FrontOfQueue
                } else {
                    ReservationStatus.Type.InQueue
                }
            }

        val reservation = reservationRepository
            .save(
                Reservation(
                    createdAt = Timestamp(timestamp),
                    name = inputData.name,
                    numberOfPeople = inputData.numberOfPeople,
                    status = ReservationStatus(type = status)
                )
            )

        logger.info(
            this::class.java,
            "createReservation",
            "created reservation: name=${reservation.name}, numberOfPeople=${reservation.numberOfPeople}"
        )

        return reservation
    }

    fun getReservation(inputData: ReservationInputData.Read): Reservation {
        logger.info(this::class.java, "getReservation", "getReservation with id: ${inputData.id}")
        reservationInputValidator.validateObject(inputData)

        requireNotNull(inputData.id)
        val reservation = reservationRepository.findById(inputData.id)

        if (reservation.isEmpty) {
            throw ServiceException.NoReservationFoundException(inputData.id)
        }

        return reservation.get()
    }

    fun getReservationEventEmitter(inputData: ReservationInputData.Read): SseEmitter {
        logger.info(this::class.java, "getReservationEventEmitter", "id: ${inputData.id}")
        reservationInputValidator.validateObject(inputData)

        requireNotNull(inputData.id)

        val reservation = reservationRepository.findByIdOrNull(inputData.id)
        if (reservation?.id == null) {
            throw ServiceException.NoReservationFoundException(inputData.id)
        }

        val emitter = eventEmitterRepository.createEventEmitter(reservation.id)
        val position = reservationRepository.getPositionInQueue(reservation)

        val event = ReservationEvent.Created(
            reservation = reservation,
            position = position
        )

        eventEmitterRepository.emitEvent(
            emitter,
            SseEmitter.event()
                .name(event.name)
                .data(event.toData())
        )

        val isNextInQueue = (position == 0) &&
                (reservation.status.type == ReservationStatus.Type.FrontOfQueue)

        if (isNextInQueue) {
            val frontOfQueueEvent = ReservationEvent.FrontOfQueue(reservation = reservation)
            eventEmitterRepository.emitEvent(
                emitter,
                SseEmitter.event()
                    .name(frontOfQueueEvent.name)
                    .data(frontOfQueueEvent.toData())
            )
        }

        return emitter
    }

    fun cancelReservation(inputData: ReservationInputData.Read): Reservation {
        logger.info(
            this::class.java,
            "cancelReservation",
            "reservation id: ${inputData.id}"
        )
        reservationInputValidator.validateObject(inputData)

        requireNotNull(inputData.id)

        val reservation = reservationRepository.findByIdOrNull(inputData.id)
        if (reservation?.id == null) {
            throw ServiceException.NoReservationFoundException(id = inputData.id)
        }

        val oldReservationStatus = reservation.status.type
        val isReservationCancellable = oldReservationStatus in listOf(
            ReservationStatus.Type.InQueue,
            ReservationStatus.Type.FrontOfQueue,
            ReservationStatus.Type.Calling
        )

        if (!isReservationCancellable) {
            throw ServiceException.InvalidReservationCancellationException(inputData.id)
        }

        val cancelledReservation = DatabaseUtil.runInTransaction {
            val reservedTable = reservation.status.table?.id?.let {
                tableRepository.findByIdOrNull(it)
            }

            reservedTable
                ?.copy(status = Table.Status.Free)
                ?.let { newTable -> tableRepository.update(newTable) }

            reservation
                .run {
                    copy(status = ReservationStatus(type = ReservationStatus.Type.Cancelled))
                }
                .let { newReservation ->
                    reservationRepository.save<Reservation>(newReservation)
                }
        }

        val event = ReservationEvent.Cancelled(reservation = reservation)
        val emitter = eventEmitterRepository.getEventEmitter(reservation.id)

        if (emitter != null) {
            eventEmitterRepository.emitEvent(
                emitter = emitter,
                event = SseEmitter.event()
                    .name(event.name)
                    .data(event.toData())
            )
        }

        val isOldReservationStillInQueue = oldReservationStatus in listOf(
            ReservationStatus.Type.InQueue,
            ReservationStatus.Type.FrontOfQueue
        )

        if (isOldReservationStillInQueue) {
            commonAccessService.moveQueueUp()
        }

        return cancelledReservation
    }
}
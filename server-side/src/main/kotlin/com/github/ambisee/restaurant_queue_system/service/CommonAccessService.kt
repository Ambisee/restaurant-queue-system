package com.github.ambisee.restaurant_queue_system.service

import com.github.ambisee.restaurant_queue_system.entity.Reservation
import com.github.ambisee.restaurant_queue_system.entity.ReservationEvent
import com.github.ambisee.restaurant_queue_system.entity.ReservationStatus
import com.github.ambisee.restaurant_queue_system.repository.EventEmitterRepository
import com.github.ambisee.restaurant_queue_system.repository.ReservationRepository
import com.github.ambisee.restaurant_queue_system.repository.TableRepository
import com.github.ambisee.restaurant_queue_system.util.RestaurantQueueSystemApplicationLogger
import org.springframework.stereotype.Service
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter

@Service
class CommonAccessService(
    private val logger: RestaurantQueueSystemApplicationLogger,
    private val eventEmitterRepository: EventEmitterRepository,
    private val reservationRepository: ReservationRepository,
    private val tableRepository: TableRepository
) {

    fun moveQueueUp() {
        val queue = reservationRepository.getQueue()
        if (queue.isEmpty()) {
            return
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
    }

    fun emitReservationChangeEvent(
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

}
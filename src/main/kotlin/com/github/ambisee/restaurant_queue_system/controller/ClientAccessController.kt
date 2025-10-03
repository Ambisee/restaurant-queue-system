package com.github.ambisee.restaurant_queue_system.controller

import com.github.ambisee.restaurant_queue_system.entity.Reservation
import com.github.ambisee.restaurant_queue_system.entity.ReservationInputData
import com.github.ambisee.restaurant_queue_system.service.ClientAccessService
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter

@RestController
@RequestMapping("/reservation")
class ClientAccessController(
    private val clientAccessService: ClientAccessService,
) {

    @PostMapping("")
    fun createReservation(
        @ModelAttribute @RequestPart reservationInputData: ReservationInputData.Create
    ): ResponseEntity<*> {
        val timestamp = System.currentTimeMillis()
        val reservation = clientAccessService.createReservation(
            inputData = reservationInputData,
            timestamp = timestamp
        )

        return ResponseEntity.ok()
            .headers { headers ->
                headers["Set-Cookie"] = generateReservationCookie(reservation = reservation)
            }
            .body(reservation)
    }

    @GetMapping("")
    fun getReservation(
        @ModelAttribute @RequestPart inputData: ReservationInputData.Read
    ): ResponseEntity<*> {
        val reservation = clientAccessService.getReservation(inputData = inputData)
        if (reservation == null) {
            return ResponseEntity
                .notFound()
                .build<Reservation>()
        }

        return ResponseEntity.ok()
            .headers { headers ->
                headers["Set-Cookie"] = generateReservationCookie(reservation = reservation)
            }
            .body(reservation)
    }

    @GetMapping("/stream")
    fun getReservationEventStream(
        @CookieValue("reservation-id") reservationId: Long
    ): ResponseEntity<*> {
        val inputData = ReservationInputData.Read(id = reservationId)
        val eventEmitter = clientAccessService.getReservationEventEmitter(inputData = inputData)
        if (eventEmitter == null) {
            return ResponseEntity
                .notFound()
                .build<SseEmitter>()
        }

        return ResponseEntity.ok()
            .headers { headers ->
                headers.contentType = MediaType.parseMediaType(MediaType.TEXT_EVENT_STREAM_VALUE)
            }
            .body(eventEmitter)
    }

    private fun generateReservationCookie(reservation: Reservation): String {
        return StringBuilder()
            .append("reservation-id=${reservation.id};")
            .append("HttpOnly;")
            .append("SameSite=Lax;")
            .toString()
    }

}
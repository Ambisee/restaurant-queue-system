package com.github.ambisee.restaurant_queue_system.controller

import com.github.ambisee.restaurant_queue_system.entity.Reservation
import com.github.ambisee.restaurant_queue_system.entity.ReservationInputData
import com.github.ambisee.restaurant_queue_system.service.ClientAccessService
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/public")
class ClientAccessController(
    private val clientAccessService: ClientAccessService,
) {

    @PostMapping("/reservation")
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

    @GetMapping("/reservation")
    fun getReservation(
        @ModelAttribute @RequestPart inputData: ReservationInputData.Read
    ): ResponseEntity<*> {
        val reservation = clientAccessService.getReservation(inputData = inputData)

        return ResponseEntity.ok()
            .headers { headers ->
                headers["Set-Cookie"] = generateReservationCookie(reservation = reservation)
            }
            .body(reservation)
    }

    @GetMapping("/reservation/stream")
    fun getReservationEventStream(
        @CookieValue("reservation-id") reservationId: Long
    ): ResponseEntity<*> {
        val inputData = ReservationInputData.Read(id = reservationId)
        val eventEmitter = clientAccessService.getReservationEventEmitter(inputData = inputData)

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
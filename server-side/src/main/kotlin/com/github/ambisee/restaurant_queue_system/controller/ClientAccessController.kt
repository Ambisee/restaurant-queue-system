package com.github.ambisee.restaurant_queue_system.controller

import com.github.ambisee.restaurant_queue_system.entity.Reservation
import com.github.ambisee.restaurant_queue_system.entity.ReservationInputData
import com.github.ambisee.restaurant_queue_system.service.ClientAccessService
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.http.ResponseCookie
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.time.Duration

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
            .headers { h ->
                val cookies = generateReservationCookie(reservation)
                for (cookie in cookies) {
                    h.add(HttpHeaders.SET_COOKIE, cookie.toString())
                }
            }
            .body(reservation)
    }

    @GetMapping("/reservation")
    fun getReservation(
        @RequestParam(required = false) paramId: Long?,
        @CookieValue("reservation-id") cookieId: Long?,
    ): ResponseEntity<*> {
        val reservation = if (paramId != null) {
            clientAccessService.getReservation(inputData = ReservationInputData.Read(id = paramId))
        } else {
            ReservationInputData.Read(id = cookieId).let {
                clientAccessService.getReservation(inputData = it)
            }
        }

        return ResponseEntity.ok()
            .apply {
                if (cookieId == null) {
                    headers { h ->
                        val cookies = generateReservationCookie(reservation)
                        for (cookie in cookies) {
                            h.add(HttpHeaders.SET_COOKIE, cookie.toString())
                        }
                    }
                }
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

    private fun generateReservationCookie(reservation: Reservation): List<ResponseCookie> {
        val reservationInfoCookie = ResponseCookie.from("reservation-id")
            .value(reservation.id.toString())
            .httpOnly(true)
            .sameSite("Lax")
            .maxAge(Duration.ofDays(1L))
            .path("/")
            .build()

        val reservationIdExistCookie = ResponseCookie.from("reservation-exists")
            .value("true")
            .sameSite("Lax")
            .maxAge(Duration.ofDays(1L))
            .path("/")
            .build()

        return listOf(reservationInfoCookie, reservationIdExistCookie)
    }

}
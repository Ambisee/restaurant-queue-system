package com.github.ambisee.restaurant_queue_system.controller

import com.github.ambisee.restaurant_queue_system.entity.EmployeeAccessInputData
import com.github.ambisee.restaurant_queue_system.entity.TableInputData
import com.github.ambisee.restaurant_queue_system.exception.EmployeeAccessException
import com.github.ambisee.restaurant_queue_system.service.EmployeeAccessService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.text.SimpleDateFormat

@RestController
@RequestMapping
class EmployeeAccessController(
    private val employeeAccessService: EmployeeAccessService
) {

    @GetMapping("/tables")
    fun getTables(
        @ModelAttribute @RequestPart inputData: TableInputData.Search
    ): ResponseEntity<*> {
        return ResponseEntity.ok()
            .body(employeeAccessService.getTables(inputData))
    }

    @GetMapping("/reservation/queue")
    fun getQueueReservations(): ResponseEntity<*> {
        return ResponseEntity.ok()
            .body(employeeAccessService.getQueueReservations())
    }

    @GetMapping("/reservation/call/recommendation")
    fun getArrangementRecommendation(): ResponseEntity<*> {
        return ResponseEntity.ok()
            .body(employeeAccessService.recommendTableArrangements())
    }

    @PatchMapping("/table/status")
    fun updateTableStatus(
        @ModelAttribute @RequestPart inputData: TableInputData.UpdateStatus
    ): ResponseEntity<*> {
        return ResponseEntity.ok()
            .body(employeeAccessService.updateTableStatus(inputData))
    }

    @PostMapping("/reservation/call")
    fun callReservation(
        @ModelAttribute @RequestPart inputData: EmployeeAccessInputData.ReservationAndTable,
    ): ResponseEntity<*> {
        val reservation = employeeAccessService.callReservation(inputData)
        return ResponseEntity.ok().body(reservation)
    }

    @PostMapping("/reservation/assignment")
    fun assignReservationToTable(
        @ModelAttribute @RequestPart inputData: EmployeeAccessInputData.ReservationAndTable
    ): ResponseEntity<*> {
        val reservation = employeeAccessService.assignReservationToTable(inputData)
        return ResponseEntity.ok().body(reservation)
    }

    @ExceptionHandler(EmployeeAccessException::class)
    fun handleEmployeeAccessException(e: EmployeeAccessException): ResponseEntity<*> {
        return ResponseEntity.badRequest()
            .body(
                mapOf(
                    "timestamp" to SimpleDateFormat().format(System.currentTimeMillis()),
                    "message" to e.message
                )
            )
    }
}
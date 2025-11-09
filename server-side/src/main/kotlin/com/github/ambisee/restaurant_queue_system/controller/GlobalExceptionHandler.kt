package com.github.ambisee.restaurant_queue_system.controller

import com.github.ambisee.restaurant_queue_system.exception.ServiceException
import com.github.ambisee.restaurant_queue_system.exception.ValidationException
import com.github.ambisee.restaurant_queue_system.util.RestaurantQueueSystemApplicationLogger
import org.springframework.context.MessageSource
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler
import java.text.SimpleDateFormat
import java.util.*

@ControllerAdvice
class GlobalExceptionHandler(
    private val messageSource: MessageSource,
    private val logger: RestaurantQueueSystemApplicationLogger,
) {

    @ExceptionHandler(ValidationException::class)
    private fun handleValidationException(e: ValidationException): ResponseEntity<*> {
        val responseBody = mapOf(
            "timestamp" to Date(System.currentTimeMillis()),
            "message" to e.message,
            "errors" to e.errors.fieldErrors.associate {
                it.field to mapOf(
                    "rejectedValue" to it.rejectedValue,
                    "messages" to messageSource.getMessage(it, Locale.getDefault())
                )
            }
        )

        return ResponseEntity.badRequest()
            .body(responseBody)
    }

    @ExceptionHandler(ServiceException::class)
    private fun handleServiceException(e: ServiceException): ResponseEntity<*> {
        val responseBody = mapOf(
            "timestamp" to Date(System.currentTimeMillis()),
            "message" to e.message,
        )

        return ResponseEntity.badRequest()
            .body(responseBody)
    }

}
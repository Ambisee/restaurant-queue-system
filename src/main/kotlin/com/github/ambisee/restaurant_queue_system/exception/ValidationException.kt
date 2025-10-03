package com.github.ambisee.restaurant_queue_system.exception

import org.springframework.validation.Errors

class ValidationException(
    message: String,
    val errors: Errors
) : Exception(message)
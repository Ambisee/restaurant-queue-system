package com.github.ambisee.restaurant_queue_system.util

import com.github.ambisee.restaurant_queue_system.entity.EmployeeAccessInputData
import com.github.ambisee.restaurant_queue_system.exception.ValidationException
import org.springframework.stereotype.Component
import org.springframework.validation.Errors
import org.springframework.validation.ValidationUtils
import org.springframework.validation.Validator

@Component
class EmployeeAccessInputValidator(
    private val logger: RestaurantQueueSystemApplicationLogger
) : Validator {

    override fun supports(clazz: Class<*>): Boolean {
        return clazz == EmployeeAccessInputData::class.java
    }

    override fun validate(target: Any, errors: Errors) {
        when (target) {
            is EmployeeAccessInputData.ReservationAndTable -> validateCallReservationData(target, errors)
            else -> throw Exception("Unknown input data type.")
        }

        if (!errors.hasErrors()) return

        logger.warn(
            this::class.java,
            "validate",
            "validation failed for input: $target"
        )

        throw ValidationException(
            message = "Employee access input data validation failed",
            errors = errors,
        )
    }

    private fun validateCallReservationData(target: EmployeeAccessInputData.ReservationAndTable, errors: Errors) {
        ValidationUtils.rejectIfEmptyOrWhitespace(errors, "reservationId", "field.required")
        if (!errors.hasFieldErrors("reservationId")) {
            requireNotNull(target.reservationId)
            if (target.reservationId < 1) {
                errors.rejectValue("reservationId", "must.be.positive")
            }
        }

        ValidationUtils.rejectIfEmptyOrWhitespace(errors, "tableId", "field.required")
        if (!errors.hasFieldErrors("tableId")) {
            requireNotNull(target.tableId)
            if (target.tableId < 1) {
                errors.rejectValue("tableId", "must.be.positive")
            }
        }
    }

}
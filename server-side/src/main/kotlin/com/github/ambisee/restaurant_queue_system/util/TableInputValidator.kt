package com.github.ambisee.restaurant_queue_system.util

import com.github.ambisee.restaurant_queue_system.entity.Table
import com.github.ambisee.restaurant_queue_system.entity.TableInputData
import com.github.ambisee.restaurant_queue_system.exception.ValidationException
import org.springframework.stereotype.Component
import org.springframework.validation.Errors
import org.springframework.validation.ValidationUtils
import org.springframework.validation.Validator

@Component
class TableInputValidator(
    private val logger: RestaurantQueueSystemApplicationLogger
) : Validator {

    override fun supports(clazz: Class<*>): Boolean {
        return clazz == TableInputData::class.java
    }

    override fun validate(target: Any, errors: Errors) {
        when (target) {
            is TableInputData.Create -> validateCreateData(target, errors)
            is TableInputData.Search -> validateSearchData(target, errors)
            is TableInputData.UpdateStatus -> validateUpdateStatusData(target, errors)
            else -> {
                errors.reject("unrecognized.input")
            }
        }

        if (!errors.hasErrors()) return

        logger.warn(
            this::class.java,
            "validate",
            "validation failed for input: $target"
        )

        val message = errors.globalErrors.getOrNull(0)?.code ?: throw ValidationException(
            message = "Table input data validation failed",
            errors = errors
        )
    }

    private fun validateCreateData(inputData: TableInputData.Create, errors: Errors) {
        ValidationUtils.rejectIfEmptyOrWhitespace(errors, "tableNumber", "field.required")
        if (!errors.hasFieldErrors("tableNumber")) {
            requireNotNull(inputData.tableNumber)
            if (inputData.tableNumber <= 0) {
                errors.rejectValue("tableNumber", "must.be.positive")
            }
        }

        ValidationUtils.rejectIfEmptyOrWhitespace(errors, "numberOfSeats", "field.required")
        if (!errors.hasFieldErrors("numberOfSeats")) {
            requireNotNull(inputData.numberOfSeats)
            if (inputData.numberOfSeats <= 0) {
                errors.rejectValue("numberOfSeats", "must.be.positive")
            }
        }

    }

    private fun validateSearchData(inputData: TableInputData.Search, errors: Errors) {
        inputData.tableNumber?.let {
            if (it <= 0) {
                errors.rejectValue("tableNumber", "must.be.positive")
            }
        }

        inputData.numberOfSeats?.let {
            if (it <= 0) {
                errors.rejectValue("numberOfSeats", "must.be.positive")
            }
        }

        inputData.status?.let {
            try {
                Table.Status.valueOf(it)
            } catch (e: IllegalArgumentException) {
                errors.rejectValue("status", "status.invalid")
            }
        }
    }

    private fun validateUpdateStatusData(inputData: TableInputData.UpdateStatus, errors: Errors) {
        ValidationUtils.rejectIfEmptyOrWhitespace(errors, "tableId", "field.required")
        if (!errors.hasFieldErrors("tableId")) {
            requireNotNull(inputData.tableId)
            if (inputData.tableId <= 0) {
                errors.rejectValue("tableId", "must.be.positive")
            }

        }

        ValidationUtils.rejectIfEmptyOrWhitespace(errors, "status", "field.required")
        if (!errors.hasFieldErrors("status")) {
            requireNotNull(inputData.status)
            try {
                Table.Status.valueOf(inputData.status)
            } catch (e: IllegalArgumentException) {
                errors.reject("status", "status.invalid")
            }
        }

    }

}
package com.github.ambisee.restaurant_queue_system.util

import com.github.ambisee.restaurant_queue_system.entity.ReservationInputData
import com.github.ambisee.restaurant_queue_system.exception.ValidationException
import com.github.ambisee.restaurant_queue_system.repository.ReservationRepository
import org.springframework.stereotype.Component
import org.springframework.validation.Errors
import org.springframework.validation.ValidationUtils
import org.springframework.validation.Validator

@Component
class ReservationInputValidator(
    private val logger: RestaurantQueueSystemApplicationLogger,
    private val reservationRepository: ReservationRepository
) : Validator {

    override fun supports(clazz: Class<*>): Boolean {
        return clazz == ReservationInputData::class.java
    }

    override fun validate(target: Any, errors: Errors) {
        when (target) {
            is ReservationInputData.Create -> validateCreateData(target, errors)
            is ReservationInputData.Read -> validateReadData(target, errors)
            else -> throw Exception("Unknown input data type.")
        }

        if (!errors.hasErrors()) return

        logger.warn(
            this::class.java,
            "validate",
            "validation failed for input: $target"
        )

        throw ValidationException(
            message = "Reservation input data validation failed",
            errors = errors,
        )
    }

    private fun validateReadData(target: ReservationInputData.Read, errors: Errors) {
        ValidationUtils.rejectIfEmptyOrWhitespace(errors, "id", "field.required")
        if (errors.hasErrors()) return

        requireNotNull(target.id)

        if (target.id < 1) {
            errors.rejectValue("id", "must.be.positive")
        } else if (!reservationRepository.existsById(target.id)) {
            errors.rejectValue("id", "reservation.does.not.exist")
        }
    }

    private fun validateCreateData(target: ReservationInputData.Create, errors: Errors) {
        ValidationUtils.rejectIfEmptyOrWhitespace(errors, "name", "field.required")
        ValidationUtils.rejectIfEmptyOrWhitespace(errors, "numberOfPeople", "field.required")
        if (errors.hasErrors()) return

        requireNotNull(target.numberOfPeople)

        if (target.numberOfPeople < 1) {
            errors.rejectValue("numberOfPeople", "must.be.positive")
        }
    }

}
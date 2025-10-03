package com.github.ambisee.restaurant_queue_system.util

import org.slf4j.Logger
import org.springframework.stereotype.Component

@Component
class RestaurantQueueSystemApplicationLogger(
    private val logger: Logger
) {
    fun info(className: Class<*>, funName: String, message: String) {
        val logMessage = "${className.simpleName}.$funName - $message"
        logger.info(logMessage)
    }

    fun warn(className: Class<*>, funName: String, message: String) {
        val logMessage = "${className.simpleName}.$funName - $message"
        logger.warn(logMessage)
    }

    fun debug(className: Class<*>, funName: String, message: String) {
        val logMessage = "${className.simpleName}.$funName - $message"
        logger.debug(logMessage)
    }

    fun error(className: Class<*>, funName: String, message: String) {
        val logMessage = "${className.simpleName}.$funName - $message"
        logger.error(logMessage)
    }
}
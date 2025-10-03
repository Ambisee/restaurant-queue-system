package com.github.ambisee.restaurant_queue_system.util

import org.springframework.transaction.annotation.Transactional

object DatabaseUtil {

    @Transactional
    fun <R> runInTransaction(block: () -> R) = block()

}

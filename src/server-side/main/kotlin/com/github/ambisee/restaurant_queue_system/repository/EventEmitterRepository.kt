package com.github.ambisee.restaurant_queue_system.repository

import org.springframework.web.servlet.mvc.method.annotation.SseEmitter

interface EventEmitterRepository {

    fun createEventEmitter(id: Long): SseEmitter

    fun getEventEmitter(id: Long): SseEmitter?

    fun removeEventEmitter(id: Long): Boolean

    fun emitEvent(emitter: SseEmitter, event: SseEmitter.SseEventBuilder)

}
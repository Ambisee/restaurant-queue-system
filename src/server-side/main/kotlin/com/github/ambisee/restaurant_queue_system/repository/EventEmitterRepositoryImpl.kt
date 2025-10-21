package com.github.ambisee.restaurant_queue_system.repository

import com.github.ambisee.restaurant_queue_system.util.RestaurantQueueSystemApplicationLogger
import org.springframework.stereotype.Repository
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter
import java.io.IOException
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors

@Repository
class EventEmitterRepositoryImpl(
    private val logger: RestaurantQueueSystemApplicationLogger
) : EventEmitterRepository {

    private val emitters = ConcurrentHashMap<Long, SseEmitter>(INITIAL_CONNECTIONS_MAP_CAPACITY)
    private val executors = Executors.newCachedThreadPool()

    override fun createEventEmitter(id: Long): SseEmitter {
        return SseEmitter(CONNECTION_TIMEOUT_MILLIS)
            .apply {
                emitters[id]?.completeWithError(Exception("CREATE"))
                emitters[id] = this

                logger.debug(
                    this::class.java,
                    "createEventEmitter",
                    "emitter count: ${emitters.size}"
                )

                onError {
                    it.printStackTrace()
                    logger.error(SseEmitter::class.java, "onError", "error occured for id: $id - ${it.message}")
                    emitters.remove(id)
                }
                onTimeout {
                    logger.debug(SseEmitter::class.java, "onTimeout", "removing connection for id: $id")
                    emitters.remove(id)
                }
                onCompletion {
                    logger.debug(SseEmitter::class.java, "onCompletion", "connection disconnected for id: $id")
                    emitters.remove(id)
                }
            }
    }

    override fun getEventEmitter(id: Long): SseEmitter? {
        return emitters[id]
    }

    override fun removeEventEmitter(id: Long): Boolean {
        val emitter = emitters.remove(id)
        if (emitter == null) {
            return false
        }

        executors.submit { emitter.completeWithError(Exception("REMOVE")) }
        return true
    }

    override fun emitEvent(emitter: SseEmitter, event: SseEmitter.SseEventBuilder) {
        executors.submit {
            try {
                emitter.send(event)
                logger.debug(
                    this::class.java,
                    "emitEvent",
                    "emitter: $emitter, event: $event"
                )
            } catch (e: IOException) {
                emitter.completeWithError(e)
                logger.error(
                    this::class.java,
                    "emitEvent",
                    "error: ${e.message}"
                )
            }
        }
    }

    companion object {
        // 1 hour
        private const val CONNECTION_TIMEOUT_MILLIS = (60 * 60 * 1000).toLong()
        private const val INITIAL_CONNECTIONS_MAP_CAPACITY = 50
    }
}
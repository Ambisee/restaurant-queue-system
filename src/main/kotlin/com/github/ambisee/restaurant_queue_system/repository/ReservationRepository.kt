package com.github.ambisee.restaurant_queue_system.repository

import com.github.ambisee.restaurant_queue_system.entity.Reservation
import org.springframework.data.jdbc.repository.query.Query
import org.springframework.data.repository.CrudRepository
import org.springframework.stereotype.Repository

@Repository
interface ReservationRepository : CrudRepository<Reservation, Long> {

    @Query(
        """
        SELECT 
            *
        FROM 
            "RESERVATION"
        JOIN
            "RESERVATION_STATUS" "status"
        ON 
            "status"."RESERVATION" = "RESERVATION"."ID"
        WHERE
            "status"."TYPE" IN ('InQueue', 'FrontOfQueue')
        ORDER BY
            "RESERVATION"."CREATED_AT" ASC
    """, rowMapperClass = ReservationRowMapper::class
    )
    fun getQueue(): List<Reservation>

    @Query(
        """
        SELECT COUNT(*) FROM "RESERVATION"
        JOIN
            "RESERVATION_STATUS"
        ON
            "RESERVATION_STATUS"."RESERVATION" = "RESERVATION"."ID"
        WHERE ( 
            "CREATED_AT" < :#{#reservation.createdAt} OR
            ("CREATED_AT" = :#{#reservation.createdAt} AND "ID" < :#{#reservation.id}) AND
            "RESERVATION_STATUS"."TYPE" IN ('InQueue', 'FrontOfQueue')
        )
    """
    )
    fun getPositionInQueue(reservation: Reservation): Int

}

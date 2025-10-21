package com.github.ambisee.restaurant_queue_system.repository

import com.github.ambisee.restaurant_queue_system.entity.Reservation
import com.github.ambisee.restaurant_queue_system.entity.ReservationStatus
import org.springframework.data.jdbc.core.mapping.AggregateReference
import org.springframework.jdbc.core.RowMapper
import java.sql.ResultSet

class ReservationRowMapper : RowMapper<Reservation> {

    override fun mapRow(rs: ResultSet, rowNum: Int): Reservation? =
        Reservation(
            id = rs.getLong("id"),
            createdAt = rs.getTimestamp("created_at"),
            name = rs.getString("name"),
            numberOfPeople = rs.getInt("number_of_people"),
            status = ReservationStatus(
                type = ReservationStatus.Type.valueOf(rs.getString("type")),
                table = rs.getLong("table")
                    .takeIf { it > 0 }
                    ?.let { AggregateReference.to(it) }
            )
        )

}
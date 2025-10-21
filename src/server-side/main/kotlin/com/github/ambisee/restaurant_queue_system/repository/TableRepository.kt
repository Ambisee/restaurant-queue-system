package com.github.ambisee.restaurant_queue_system.repository

import com.github.ambisee.restaurant_queue_system.entity.Table
import org.springframework.data.repository.CrudRepository
import org.springframework.stereotype.Repository

@Repository
interface TableRepository : CrudRepository<Table, Long>, ExtendedTableRepository {

    fun findByStatus(status: Table.Status): List<Table>

}
package com.github.ambisee.restaurant_queue_system.repository

import com.github.ambisee.restaurant_queue_system.entity.Table
import com.github.ambisee.restaurant_queue_system.entity.TableInputData

interface ExtendedTableRepository {

    fun update(table: Table): Boolean

    fun search(parameters: TableInputData.Search): List<Table>

}
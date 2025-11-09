package com.github.ambisee.restaurant_queue_system.repository

import com.github.ambisee.restaurant_queue_system.entity.Table
import com.github.ambisee.restaurant_queue_system.entity.TableInputData
import org.springframework.data.jdbc.core.JdbcAggregateOperations
import org.springframework.data.jdbc.core.findAll
import org.springframework.data.relational.core.conversion.DbActionExecutionException
import org.springframework.data.relational.core.query.Criteria
import org.springframework.data.relational.core.query.Query

class ExtendedTableRepositoryImpl(
    private val jdbcAggregateOperations: JdbcAggregateOperations
) : ExtendedTableRepository {

    override fun update(table: Table): Boolean =
        try {
            jdbcAggregateOperations.update<Table>(table)
            true
        } catch (e: DbActionExecutionException) {
            false
        }

    override fun search(parameters: TableInputData.Search): List<Table> {
        val searchQuery = buildSearchQuery(parameters)
        return try {
            jdbcAggregateOperations.findAll<Table>(searchQuery)
        } catch (e: DbActionExecutionException) {
            emptyList()
        }
    }

    private fun buildSearchQuery(parameters: TableInputData.Search): Query = with(parameters) {
        val criteriaList = mutableListOf<Criteria>()
        if (numberOfSeats != null) {
            Criteria.where("number_of_seats")
                .run {
                    when (numberOfSeatsOperator) {
                        TableInputData.Search.Operator.Equal -> `is`(numberOfSeats)
                        TableInputData.Search.Operator.GreaterThan -> greaterThan(numberOfSeats)
                        TableInputData.Search.Operator.LessThan -> lessThan(numberOfSeats)
                    }
                }
                .apply { criteriaList.add(this) }
        }

        if (tableNumber != null) {
            Criteria.where("table_number")
                .run { `is`(tableNumber) }
                .apply { criteriaList.add(this) }
        }

        if (status != null) {
            Criteria.where("status")
                .run { `is`(status) }
                .apply { criteriaList.add(this) }
        }

        return@with Query.query(Criteria.from(criteriaList))
    }
}
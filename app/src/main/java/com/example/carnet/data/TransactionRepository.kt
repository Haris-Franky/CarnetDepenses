package com.example.carnet.data

import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TransactionRepository @Inject constructor(
    private val dao: TransactionDao
) {
    fun observeLatest(): Flow<List<TransactionEntity>> = dao.observeLatest()

    fun observeTotal(type: TransactionType): Flow<Long> = dao.observeTotal(type)

    suspend fun add(transaction: TransactionEntity) = dao.insert(transaction)
}
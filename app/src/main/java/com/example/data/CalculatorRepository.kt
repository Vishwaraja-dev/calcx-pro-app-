package com.example.data

import kotlinx.coroutines.flow.Flow

class CalculatorRepository(private val dao: CalculationHistoryDao) {
    val allHistory: Flow<List<CalculationHistory>> = dao.getAllHistory()
    val favorites: Flow<List<CalculationHistory>> = dao.getFavorites()

    fun getHistoryByMode(mode: String): Flow<List<CalculationHistory>> = dao.getHistoryByMode(mode)

    fun searchHistory(query: String): Flow<List<CalculationHistory>> = dao.searchHistory("%$query%")

    suspend fun insert(history: CalculationHistory): Long = dao.insert(history)

    suspend fun update(history: CalculationHistory) = dao.update(history)

    suspend fun delete(history: CalculationHistory) = dao.delete(history)

    suspend fun clearAll() = dao.clearAll()
}

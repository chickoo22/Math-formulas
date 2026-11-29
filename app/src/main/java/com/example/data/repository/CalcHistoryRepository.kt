package com.example.data.repository

import com.example.data.local.CalcHistoryDao
import com.example.data.local.CalcHistoryEntity
import kotlinx.coroutines.flow.Flow

class CalcHistoryRepository(private val calcHistoryDao: CalcHistoryDao) {

    val history: Flow<List<CalcHistoryEntity>> = calcHistoryDao.getRecentHistory()

    suspend fun addEntry(expression: String, result: String) =
        calcHistoryDao.insertHistory(CalcHistoryEntity(expression = expression, result = result))

    suspend fun clearAll() = calcHistoryDao.clearAll()
}

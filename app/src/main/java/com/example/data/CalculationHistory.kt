package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "calculation_history")
data class CalculationHistory(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val expression: String,
    val result: String,
    val mode: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isFavorite: Boolean = false,
    val notes: String = ""
)

@Dao
interface CalculationHistoryDao {
    @Query("SELECT * FROM calculation_history ORDER BY timestamp DESC")
    fun getAllHistory(): Flow<List<CalculationHistory>>

    @Query("SELECT * FROM calculation_history WHERE mode = :mode ORDER BY timestamp DESC")
    fun getHistoryByMode(mode: String): Flow<List<CalculationHistory>>

    @Query("SELECT * FROM calculation_history WHERE isFavorite = 1 ORDER BY timestamp DESC")
    fun getFavorites(): Flow<List<CalculationHistory>>

    @Query("SELECT * FROM calculation_history WHERE expression LIKE :query OR result LIKE :query OR notes LIKE :query ORDER BY timestamp DESC")
    fun searchHistory(query: String): Flow<List<CalculationHistory>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(history: CalculationHistory): Long

    @Update
    suspend fun update(history: CalculationHistory)

    @Delete
    suspend fun delete(history: CalculationHistory)

    @Query("DELETE FROM calculation_history")
    suspend fun clearAll()
}

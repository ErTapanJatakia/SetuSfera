package com.setusfera.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ExtractionRunDao {
    @Insert
    suspend fun insert(run: ExtractionRunEntity): Long

    @Query("SELECT * FROM extraction_runs ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<ExtractionRunEntity>>

    @Query("DELETE FROM extraction_runs WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM extraction_runs")
    suspend fun deleteAll()
}

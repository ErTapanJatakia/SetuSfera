package com.setusfera.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SelectorProfileDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(profile: SelectorProfileEntity): Long

    @Query("SELECT * FROM selector_profiles ORDER BY name COLLATE NOCASE")
    fun observeAll(): Flow<List<SelectorProfileEntity>>

    @Query("DELETE FROM selector_profiles WHERE id = :id")
    suspend fun deleteById(id: Long)
}

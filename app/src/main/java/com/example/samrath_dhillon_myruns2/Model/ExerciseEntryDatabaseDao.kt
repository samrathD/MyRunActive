package com.example.samrath_dhillon_myruns2.Model

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ExerciseEntryDatabaseDao {
    @Insert
    suspend fun insert(exerciseEntry: ExerciseEntry)

    @Query("SELECT * FROM exerciseEntry")
    fun getAllEntries(): Flow<List<ExerciseEntry>>

    @Query("DELETE FROM exerciseEntry WHERE id = :key")
    suspend fun deleteById(key: Long)

    @Query("DELETE FROM exerciseEntry")
    suspend fun deleteAll()
}
package com.example.app.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SportDao {

    @Query("SELECT * FROM sports ORDER BY name COLLATE NOCASE")
    fun observeAll(): Flow<List<SportEntity>>

    @Query(
        """
        SELECT s.*, (SELECT COUNT(*) FROM workouts w WHERE w.sportId = s.id) AS workoutCount
        FROM sports s
        ORDER BY s.name COLLATE NOCASE
        """
    )
    fun observeAllWithCount(): Flow<List<SportWithCount>>

    @Query("SELECT * FROM sports ORDER BY name COLLATE NOCASE")
    suspend fun getAll(): List<SportEntity>

    @Query("SELECT * FROM sports WHERE id = :id")
    suspend fun getById(id: Long): SportEntity?

    @Insert
    suspend fun insert(sport: SportEntity): Long

    @Update
    suspend fun update(sport: SportEntity)

    @Delete
    suspend fun delete(sport: SportEntity)
}

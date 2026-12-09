package com.example.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutDao {

    /**
     * Seznam tréninků s filtrem.
     * @param query hledaný text v názvu sportu nebo v poznámce ('' = bez filtru)
     * @param sportId jen tréninky daného sportu (null = všechny sporty)
     */
    @Transaction
    @Query(
        """
        SELECT w.* FROM workouts w
        INNER JOIN sports s ON s.id = w.sportId
        WHERE (:sportId IS NULL OR w.sportId = :sportId)
          AND w.date BETWEEN :fromDay AND :toDay
          AND (:query = '' OR s.name LIKE '%' || :query || '%' OR w.note LIKE '%' || :query || '%')
        ORDER BY w.date DESC, w.id DESC
        """
    )
    fun observeFiltered(
        query: String,
        sportId: Long?,
        fromDay: Long,
        toDay: Long
    ): Flow<List<WorkoutWithSport>>

    @Transaction
    @Query("SELECT * FROM workouts WHERE id = :id")
    fun observeById(id: Long): Flow<WorkoutWithSport?>

    @Query("SELECT * FROM workouts WHERE id = :id")
    suspend fun getById(id: Long): WorkoutEntity?

    @Insert
    suspend fun insert(workout: WorkoutEntity): Long

    @Update
    suspend fun update(workout: WorkoutEntity)

    @Query("DELETE FROM workouts WHERE id = :id")
    suspend fun deleteById(id: Long)
}

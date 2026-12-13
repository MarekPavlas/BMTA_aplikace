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

    @Insert
    suspend fun insertAll(workouts: List<WorkoutEntity>)

    @Update
    suspend fun update(workout: WorkoutEntity)

    @Query("DELETE FROM workouts WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM workouts")
    suspend fun deleteAll()

    // ---------- Statistiky ----------

    @Query(
        """
        SELECT COUNT(*) AS workoutCount,
               COALESCE(SUM(durationMinutes), 0) AS totalMinutes,
               COALESCE(SUM(distanceKm), 0.0) AS totalDistanceKm,
               COALESCE(SUM(calories), 0) AS totalCalories
        FROM workouts
        WHERE date BETWEEN :fromDay AND :toDay
        """
    )
    fun observeSummary(fromDay: Long, toDay: Long): Flow<PeriodSummary>

    @Query(
        """
        SELECT s.id AS sportId, s.name AS name, s.emoji AS emoji,
               COUNT(w.id) AS workoutCount,
               COALESCE(SUM(w.durationMinutes), 0) AS totalMinutes,
               COALESCE(SUM(w.distanceKm), 0.0) AS totalDistanceKm
        FROM workouts w
        INNER JOIN sports s ON s.id = w.sportId
        WHERE w.date BETWEEN :fromDay AND :toDay
        GROUP BY s.id, s.name, s.emoji
        ORDER BY totalMinutes DESC
        """
    )
    fun observeSportSummaries(fromDay: Long, toDay: Long): Flow<List<SportSummary>>

    @Transaction
    @Query("SELECT * FROM workouts ORDER BY durationMinutes DESC, date DESC LIMIT 1")
    fun observeLongest(): Flow<WorkoutWithSport?>

    @Transaction
    @Query("SELECT * FROM workouts WHERE distanceKm > 0 ORDER BY distanceKm DESC, date DESC LIMIT 1")
    fun observeFarthest(): Flow<WorkoutWithSport?>

    @Transaction
    @Query("SELECT * FROM workouts WHERE calories > 0 ORDER BY calories DESC, date DESC LIMIT 1")
    fun observeMostCalories(): Flow<WorkoutWithSport?>
}

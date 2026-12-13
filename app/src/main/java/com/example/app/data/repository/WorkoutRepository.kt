package com.example.app.data.repository

import com.example.app.data.DayRange
import com.example.app.data.local.PeriodSummary
import com.example.app.data.local.SportDao
import com.example.app.data.local.SportSummary
import com.example.app.data.local.WorkoutDao
import com.example.app.data.local.WorkoutEntity
import com.example.app.data.local.WorkoutWithSport
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

class WorkoutRepository(
    private val workoutDao: WorkoutDao,
    private val sportDao: SportDao
) {

    fun observeWorkouts(query: String, sportId: Long?, range: DayRange): Flow<List<WorkoutWithSport>> =
        workoutDao.observeFiltered(query, sportId, range.from, range.to)

    fun observeWorkout(id: Long): Flow<WorkoutWithSport?> = workoutDao.observeById(id)

    suspend fun getWorkout(id: Long): WorkoutEntity? = workoutDao.getById(id)

    suspend fun insert(workout: WorkoutEntity): Long = workoutDao.insert(workout)

    suspend fun update(workout: WorkoutEntity) = workoutDao.update(workout)

    suspend fun deleteById(id: Long) = workoutDao.deleteById(id)

    suspend fun deleteAll() = workoutDao.deleteAll()

    fun observeSummary(range: DayRange): Flow<PeriodSummary> =
        workoutDao.observeSummary(range.from, range.to)

    fun observeSportSummaries(range: DayRange): Flow<List<SportSummary>> =
        workoutDao.observeSportSummaries(range.from, range.to)

    fun observeLongest(): Flow<WorkoutWithSport?> = workoutDao.observeLongest()

    fun observeFarthest(): Flow<WorkoutWithSport?> = workoutDao.observeFarthest()

    fun observeMostCalories(): Flow<WorkoutWithSport?> = workoutDao.observeMostCalories()

    /**
     * Vloží ukázkové tréninky za poslední tři týdny (hodí se na prezentaci).
     * @return počet vložených tréninků
     */
    suspend fun insertDemoData(today: LocalDate): Int {
        val sports = sportDao.getAll()
        if (sports.isEmpty()) return 0

        fun sportId(name: String): Long =
            (sports.firstOrNull { it.name == name } ?: sports.first()).id

        fun day(daysAgo: Long): Long = today.minusDays(daysAgo).toEpochDay()

        val demo = listOf(
            WorkoutEntity(sportId = sportId("Běh"), date = day(0), durationMinutes = 32, distanceKm = 5.4, calories = 380, note = "Lehký běh kolem řeky"),
            WorkoutEntity(sportId = sportId("Posilovna"), date = day(1), durationMinutes = 70, distanceKm = null, calories = 420, note = "Nohy + core"),
            WorkoutEntity(sportId = sportId("Kolo"), date = day(2), durationMinutes = 95, distanceKm = 31.5, calories = 760, note = "Okruh přes Kunětickou horu"),
            WorkoutEntity(sportId = sportId("Plavání"), date = day(4), durationMinutes = 45, distanceKm = 1.6, calories = 410, note = "Bazén, kraul"),
            WorkoutEntity(sportId = sportId("Běh"), date = day(5), durationMinutes = 55, distanceKm = 10.2, calories = 690, note = "Tempový běh"),
            WorkoutEntity(sportId = sportId("Jóga"), date = day(6), durationMinutes = 30, distanceKm = null, calories = 120, note = "Protažení po běhu"),
            WorkoutEntity(sportId = sportId("Posilovna"), date = day(8), durationMinutes = 65, distanceKm = null, calories = 390, note = "Horní polovina těla"),
            WorkoutEntity(sportId = sportId("Běh"), date = day(10), durationMinutes = 28, distanceKm = 4.8, calories = 330, note = ""),
            WorkoutEntity(sportId = sportId("Chůze"), date = day(11), durationMinutes = 80, distanceKm = 7.3, calories = 310, note = "Procházka se psem"),
            WorkoutEntity(sportId = sportId("Kolo"), date = day(13), durationMinutes = 120, distanceKm = 42.0, calories = 980, note = "Výlet na kole"),
            WorkoutEntity(sportId = sportId("Posilovna"), date = day(15), durationMinutes = 60, distanceKm = null, calories = 370, note = "Full body"),
            WorkoutEntity(sportId = sportId("Běh"), date = day(18), durationMinutes = 75, distanceKm = 14.1, calories = 950, note = "Dlouhý běh")
        )
        workoutDao.insertAll(demo)
        return demo.size
    }
}

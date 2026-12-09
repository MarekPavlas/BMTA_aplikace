package com.example.app.data.repository

import com.example.app.data.DayRange
import com.example.app.data.local.WorkoutDao
import com.example.app.data.local.WorkoutEntity
import com.example.app.data.local.WorkoutWithSport
import kotlinx.coroutines.flow.Flow

class WorkoutRepository(private val workoutDao: WorkoutDao) {

    fun observeWorkouts(query: String, sportId: Long?, range: DayRange): Flow<List<WorkoutWithSport>> =
        workoutDao.observeFiltered(query, sportId, range.from, range.to)

    fun observeWorkout(id: Long): Flow<WorkoutWithSport?> = workoutDao.observeById(id)

    suspend fun getWorkout(id: Long): WorkoutEntity? = workoutDao.getById(id)

    suspend fun insert(workout: WorkoutEntity): Long = workoutDao.insert(workout)

    suspend fun update(workout: WorkoutEntity) = workoutDao.update(workout)

    suspend fun deleteById(id: Long) = workoutDao.deleteById(id)
}

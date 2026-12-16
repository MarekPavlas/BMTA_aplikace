package com.example.app.data.repository

import com.example.app.data.local.SportDao
import com.example.app.data.local.SportEntity
import com.example.app.data.local.SportWithCount
import kotlinx.coroutines.flow.Flow

class SportRepository(private val sportDao: SportDao) {

    fun observeSports(): Flow<List<SportEntity>> = sportDao.observeAll()

    fun observeSportsWithCount(): Flow<List<SportWithCount>> = sportDao.observeAllWithCount()

    suspend fun getSports(): List<SportEntity> = sportDao.getAll()

    suspend fun getSport(id: Long): SportEntity? = sportDao.getById(id)

    suspend fun insert(sport: SportEntity): Long = sportDao.insert(sport)

    suspend fun update(sport: SportEntity) = sportDao.update(sport)

    suspend fun delete(sport: SportEntity) = sportDao.delete(sport)
}

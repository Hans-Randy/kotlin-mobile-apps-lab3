package com.example.dvdstore.data

import com.example.dvdstore.models.DVD
import kotlinx.coroutines.flow.Flow

class DVDRepository(private val dvdDao: DVDDao) {
    
    val allDVDs: Flow<List<DVD>> = dvdDao.getAllDVDs()
    
    suspend fun getDVDById(id: Int): DVD? {
        return dvdDao.getDVDById(id)
    }
    
    fun searchDVDs(query: String): Flow<List<DVD>> {
        return dvdDao.searchDVDs(query)
    }
    
    suspend fun insert(dvd: DVD): Long {
        return dvdDao.insertDVD(dvd)
    }
    
    suspend fun update(dvd: DVD) {
        dvdDao.updateDVD(dvd)
    }
    
    suspend fun delete(dvd: DVD) {
        dvdDao.deleteDVD(dvd)
    }
    
    suspend fun getDVDCount(): Int {
        return dvdDao.getDVDCount()
    }
}

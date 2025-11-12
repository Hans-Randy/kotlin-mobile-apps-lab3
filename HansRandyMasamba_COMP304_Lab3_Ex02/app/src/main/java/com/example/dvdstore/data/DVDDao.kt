package com.example.dvdstore.data

import androidx.room.*
import com.example.dvdstore.models.DVD
import kotlinx.coroutines.flow.Flow

@Dao
interface DVDDao {
    @Query("SELECT * FROM dvds ORDER BY title ASC")
    fun getAllDVDs(): Flow<List<DVD>>
    
    @Query("SELECT * FROM dvds WHERE id = :dvdId")
    suspend fun getDVDById(dvdId: Int): DVD?
    
    @Query("SELECT * FROM dvds WHERE title LIKE '%' || :searchQuery || '%' OR director LIKE '%' || :searchQuery || '%'")
    fun searchDVDs(searchQuery: String): Flow<List<DVD>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDVD(dvd: DVD): Long
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllDVDs(dvds: List<DVD>)
    
    @Update
    suspend fun updateDVD(dvd: DVD)
    
    @Delete
    suspend fun deleteDVD(dvd: DVD)
    
    @Query("DELETE FROM dvds")
    suspend fun deleteAllDVDs()
    
    @Query("SELECT COUNT(*) FROM dvds")
    suspend fun getDVDCount(): Int
}

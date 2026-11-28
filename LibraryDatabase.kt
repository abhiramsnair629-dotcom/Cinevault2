package com.cinevault.app

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface MovieDao {
    @Query("SELECT * FROM library ORDER BY title COLLATE NOCASE")
    fun observeAll(): Flow<List<Movie>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(movie: Movie)

    @Query("UPDATE library SET watched = :watched WHERE id = :id")
    suspend fun setWatched(id: Int, watched: Boolean)

    @Query("DELETE FROM library WHERE id = :id")
    suspend fun delete(id: Int)
}

@Database(entities = [Movie::class], version = 1, exportSchema = false)
abstract class LibraryDatabase : RoomDatabase() {
    abstract fun movieDao(): MovieDao
}

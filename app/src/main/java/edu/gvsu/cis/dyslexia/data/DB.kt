package edu.gvsu.cis.dyslexia.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase


@Entity(tableName = "history")
data class History(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val word: String,
    val score: Int,
    val points: Int,
    val moves: Int,
    val time: Long
)
@Dao
interface HistoryDao {

    @Insert
    suspend fun insert(history: History)

    @Query("SELECT * FROM history")
    suspend fun getAll(): List<History>

    @Query("DELETE FROM history")
    suspend fun clearAll()
}

@Database(entities = [History::class], version = 1)
abstract class MyDatabase : RoomDatabase() {
    abstract fun historyDao(): HistoryDao
}


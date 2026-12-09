package com.example.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [SportEntity::class, WorkoutEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun sportDao(): SportDao
    abstract fun workoutDao(): WorkoutDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context,
                    AppDatabase::class.java,
                    "workout_tracker.db"
                )
                    .addCallback(PrepopulateCallback)
                    .build()
                    .also { instance = it }
            }
    }
}

/** Výchozí sporty, které se vloží při prvním vytvoření databáze. */
private val defaultSports = listOf(
    Triple("Běh", "🏃", true),
    Triple("Kolo", "🚴", true),
    Triple("Posilovna", "🏋️", false),
    Triple("Plavání", "🏊", true),
    Triple("Chůze", "🚶", true),
    Triple("Jóga", "🧘", false)
)

private object PrepopulateCallback : RoomDatabase.Callback() {
    override fun onCreate(db: SupportSQLiteDatabase) {
        super.onCreate(db)
        defaultSports.forEach { (name, emoji, tracksDistance) ->
            db.execSQL(
                "INSERT INTO sports (name, emoji, tracksDistance) VALUES (?, ?, ?)",
                arrayOf(name, emoji, if (tracksDistance) 1 else 0)
            )
        }
    }
}

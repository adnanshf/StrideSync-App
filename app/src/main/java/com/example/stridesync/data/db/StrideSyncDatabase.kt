package com.example.stridesync.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.stridesync.data.dao.EventDao
import com.example.stridesync.data.dao.ParticipantDao
import com.example.stridesync.data.dao.RaceKitDao
import com.example.stridesync.data.dao.UserDao
import com.example.stridesync.data.model.Event
import com.example.stridesync.data.model.Participant
import com.example.stridesync.data.model.RaceKit

@Database(
    entities = [Event::class, Participant::class, RaceKit::class],
    version = 4,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class StrideSyncDatabase : RoomDatabase() {
    abstract fun eventDao(): EventDao
    abstract fun participantDao(): ParticipantDao
    abstract fun raceKitDao(): RaceKitDao
    abstract fun userDao(): UserDao

    companion object {
        @Volatile private var INSTANCE: StrideSyncDatabase? = null

        fun getInstance(context: Context): StrideSyncDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    StrideSyncDatabase::class.java,
                    "stridesync_db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
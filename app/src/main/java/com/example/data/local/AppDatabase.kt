package com.example.data.local

import android.content.Context
import androidx.room.*
import com.example.data.local.dao.DailyAttemptDao
import com.example.data.local.dao.DailyResultDao
import com.example.data.local.dao.QuestionDao
import com.example.data.local.dao.UserDao
import com.example.data.local.entities.DailyAttemptEntity
import com.example.data.local.entities.DailyResultEntity
import com.example.data.local.entities.QuestionEntity
import com.example.data.local.entities.UserEntity
import com.example.data.model.Difficulty
import com.example.data.model.Sector

class Converters {
    @TypeConverter
    fun fromSector(value: Sector?): String? = value?.name

    @TypeConverter
    fun toSector(value: String?): Sector? = value?.let { Sector.valueOf(it) }

    @TypeConverter
    fun fromDifficulty(value: Difficulty?): String? = value?.name

    @TypeConverter
    fun toDifficulty(value: String?): Difficulty? = value?.let { Difficulty.valueOf(it) }
}

@Database(
    entities = [
        UserEntity::class,
        QuestionEntity::class,
        DailyAttemptEntity::class,
        DailyResultEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun questionDao(): QuestionDao
    abstract fun dailyAttemptDao(): DailyAttemptDao
    abstract fun dailyResultDao(): DailyResultDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "skill_nova_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

package com.rihlat.huroof.core.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ChildProfileEntity::class,
        StageProgressEntity::class,
        LetterMasteryEntity::class,
        RewardLedgerEntity::class,
        DailyUsageEntity::class,
        SkillScoreEntity::class,
        UnlockedItemEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class RihlatDatabase : RoomDatabase() {
    abstract fun childProfileDao(): ChildProfileDao
    abstract fun progressDao(): ProgressDao
    abstract fun usageDao(): UsageDao

    companion object {
        @Volatile
        private var INSTANCE: RihlatDatabase? = null

        fun getInstance(context: Context): RihlatDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    RihlatDatabase::class.java,
                    "rihlat_al_huroof.db"
                ).fallbackToDestructiveMigration().build().also { INSTANCE = it }
            }
        }
    }
}

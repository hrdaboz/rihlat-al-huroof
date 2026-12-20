package com.rihlat.huroof.core.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "child_profiles")
data class ChildProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val mascotId: String = "arnoob",
    val mascotColorHex: Long = 0xFF38BDF8L,
    val ageGroupCode: String = "5-6",
    val starsTotal: Int = 0,
    val gemsTotal: Int = 0,
    val audioSpeedCode: String = "slow",
    val sfxEnabled: Boolean = true,
    val autoReadEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val softTimerEnabled: Boolean = false,
    val dailyLimitMinutes: Int = 25,
    val unlockAllStages: Boolean = false,
    val streakDays: Int = 1,
    val lastPlayedDate: String = "",
    val isActive: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "stage_progress",
    primaryKeys = ["childId", "stageNumber"],
    foreignKeys = [
        ForeignKey(
            entity = ChildProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["childId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("childId")]
)
data class StageProgressEntity(
    val childId: Long,
    val stageNumber: Int,
    val bestStars: Int = 0,
    val playCount: Int = 0,
    val completedAtMillis: Long = 0
)

@Entity(
    tableName = "letter_mastery",
    primaryKeys = ["childId", "letterId"],
    foreignKeys = [
        ForeignKey(
            entity = ChildProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["childId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("childId")]
)
data class LetterMasteryEntity(
    val childId: Long,
    val letterId: String,
    val bestStars: Int = 0,
    val attempts: Int = 0,
    val mistakes: Int = 0,
    val needsReview: Boolean = false,
    val lastPracticedMillis: Long = 0
)

@Entity(
    tableName = "reward_ledger",
    foreignKeys = [
        ForeignKey(
            entity = ChildProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["childId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("childId")]
)
data class RewardLedgerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val childId: Long,
    val sourceKey: String,
    val starsDelta: Int,
    val gemsDelta: Int,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "daily_usage",
    primaryKeys = ["childId", "dateKey"],
    foreignKeys = [
        ForeignKey(
            entity = ChildProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["childId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("childId")]
)
data class DailyUsageEntity(
    val childId: Long,
    val dateKey: String,
    val secondsPlayed: Int = 0,
    val bonusMinutesGranted: Int = 0
)

@Entity(
    tableName = "skill_scores",
    primaryKeys = ["childId", "skillCode"],
    foreignKeys = [
        ForeignKey(
            entity = ChildProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["childId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("childId")]
)
data class SkillScoreEntity(
    val childId: Long,
    val skillCode: String,
    val successCount: Int = 0,
    val attemptCount: Int = 0
)

@Entity(
    tableName = "unlocked_items",
    primaryKeys = ["childId", "itemId"],
    foreignKeys = [
        ForeignKey(
            entity = ChildProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["childId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("childId")]
)
data class UnlockedItemEntity(
    val childId: Long,
    val itemId: String,
    val unlockedAtMillis: Long = System.currentTimeMillis()
)

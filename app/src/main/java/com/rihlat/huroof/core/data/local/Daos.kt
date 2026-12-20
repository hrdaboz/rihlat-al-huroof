package com.rihlat.huroof.core.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ChildProfileDao {
    @Query("SELECT * FROM child_profiles ORDER BY id ASC")
    fun observeAll(): Flow<List<ChildProfileEntity>>

    @Query("SELECT * FROM child_profiles ORDER BY id ASC")
    suspend fun getAllOnce(): List<ChildProfileEntity>

    @Query("SELECT * FROM child_profiles WHERE isActive = 1 LIMIT 1")
    fun observeActive(): Flow<ChildProfileEntity?>

    @Query("SELECT * FROM child_profiles WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): ChildProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(profile: ChildProfileEntity): Long

    @Update
    suspend fun update(profile: ChildProfileEntity)

    @Query("UPDATE child_profiles SET isActive = 0")
    suspend fun clearActive()

    @Query("UPDATE child_profiles SET isActive = 1 WHERE id = :id")
    suspend fun markActive(id: Long)

    @Query("DELETE FROM child_profiles WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("UPDATE child_profiles SET starsTotal = starsTotal + :starsDelta, gemsTotal = gemsTotal + :gemsDelta WHERE id = :childId")
    suspend fun addRewards(childId: Long, starsDelta: Int, gemsDelta: Int)

    @Query("UPDATE child_profiles SET gemsTotal = gemsTotal - :cost WHERE id = :childId AND gemsTotal >= :cost")
    suspend fun spendGemsIfEnough(childId: Long, cost: Int): Int
}

@Dao
interface ProgressDao {
    @Query("SELECT * FROM stage_progress WHERE childId = :childId ORDER BY stageNumber ASC")
    fun observeStages(childId: Long): Flow<List<StageProgressEntity>>

    @Query("SELECT * FROM stage_progress WHERE childId = :childId AND stageNumber = :stageNumber LIMIT 1")
    suspend fun getStage(childId: Long, stageNumber: Int): StageProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStage(progress: StageProgressEntity)

    @Query("SELECT * FROM letter_mastery WHERE childId = :childId")
    fun observeLetters(childId: Long): Flow<List<LetterMasteryEntity>>

    @Query("SELECT * FROM letter_mastery WHERE childId = :childId AND letterId = :letterId LIMIT 1")
    suspend fun getLetter(childId: Long, letterId: String): LetterMasteryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLetter(mastery: LetterMasteryEntity)

    @Query("SELECT * FROM skill_scores WHERE childId = :childId")
    fun observeSkillScores(childId: Long): Flow<List<SkillScoreEntity>>

    @Query("SELECT * FROM skill_scores WHERE childId = :childId AND skillCode = :skillCode LIMIT 1")
    suspend fun getSkillScore(childId: Long, skillCode: String): SkillScoreEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSkillScore(score: SkillScoreEntity)

    @Query("SELECT * FROM unlocked_items WHERE childId = :childId")
    fun observeUnlockedItems(childId: Long): Flow<List<UnlockedItemEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertUnlockedItem(item: UnlockedItemEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertLedger(entry: RewardLedgerEntity)

    @Query("DELETE FROM stage_progress WHERE childId = :childId")
    suspend fun resetStages(childId: Long)

    @Query("DELETE FROM letter_mastery WHERE childId = :childId")
    suspend fun resetLetters(childId: Long)

    @Query("DELETE FROM skill_scores WHERE childId = :childId")
    suspend fun resetSkillScores(childId: Long)

    @Query("DELETE FROM unlocked_items WHERE childId = :childId")
    suspend fun resetUnlockedItems(childId: Long)

    @Query("UPDATE child_profiles SET starsTotal = 0, gemsTotal = 0 WHERE id = :childId")
    suspend fun resetTotals(childId: Long)
}

@Dao
interface UsageDao {
    @Query("SELECT * FROM daily_usage WHERE childId = :childId AND dateKey = :dateKey LIMIT 1")
    fun observeDailyUsage(childId: Long, dateKey: String): Flow<DailyUsageEntity?>

    @Query("SELECT * FROM daily_usage WHERE childId = :childId AND dateKey = :dateKey LIMIT 1")
    suspend fun getDailyUsage(childId: Long, dateKey: String): DailyUsageEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUsage(usage: DailyUsageEntity)

    @Query("SELECT COALESCE(SUM(secondsPlayed), 0) FROM daily_usage WHERE childId = :childId")
    suspend fun getTotalSecondsAllTime(childId: Long): Int
}

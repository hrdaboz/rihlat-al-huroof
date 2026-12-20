package com.rihlat.huroof.core.data.local

import androidx.room.withTransaction
import com.rihlat.huroof.core.engines.StarsRewardEngine
import com.rihlat.huroof.core.engines.StreakCalculator
import com.rihlat.huroof.core.engines.TimerSafeguardEngine
import com.rihlat.huroof.core.model.AgeGroup
import com.rihlat.huroof.core.model.AudioSpeed
import com.rihlat.huroof.core.model.RewardOutcome
import kotlinx.coroutines.flow.Flow

/**
 * Single source of truth for multi-child offline data, atomic rewards, and screen-time logs.
 */
class AppRepository(private val db: RihlatDatabase) {

    private val profileDao = db.childProfileDao()
    private val progressDao = db.progressDao()
    private val usageDao = db.usageDao()

    fun observeProfiles(): Flow<List<ChildProfileEntity>> = profileDao.observeAll()
    fun observeActiveProfile(): Flow<ChildProfileEntity?> = profileDao.observeActive()
    fun observeStageProgress(childId: Long): Flow<List<StageProgressEntity>> = progressDao.observeStages(childId)
    fun observeLetterMastery(childId: Long): Flow<List<LetterMasteryEntity>> = progressDao.observeLetters(childId)
    fun observeSkillScores(childId: Long): Flow<List<SkillScoreEntity>> = progressDao.observeSkillScores(childId)
    fun observeUnlockedItems(childId: Long): Flow<List<UnlockedItemEntity>> = progressDao.observeUnlockedItems(childId)
    fun observeTodayUsage(childId: Long): Flow<DailyUsageEntity?> =
        usageDao.observeDailyUsage(childId, TimerSafeguardEngine.todayKey())

    suspend fun ensureDefaultProfileIfEmpty() {
        val existing = profileDao.getAllOnce()
        if (existing.isEmpty()) {
            profileDao.insert(
                ChildProfileEntity(
                    name = "بطل الحروف",
                    mascotColorHex = 0xFF38BDF8L,
                    ageGroupCode = AgeGroup.EXPLORER.code,
                    isActive = true,
                    lastPlayedDate = TimerSafeguardEngine.todayKey()
                )
            )
        } else if (existing.none { it.isActive }) {
            profileDao.markActive(existing.first().id)
        }
    }

    suspend fun createProfile(
        name: String,
        ageGroup: AgeGroup,
        colorHex: Long
    ): Long {
        val trimmed = name.trim().ifEmpty { "مستكشف صغير" }
        return db.withTransaction {
            profileDao.clearActive()
            profileDao.insert(
                ChildProfileEntity(
                    name = trimmed,
                    mascotColorHex = colorHex,
                    ageGroupCode = ageGroup.code,
                    softTimerEnabled = ageGroup.defaultSoftTimer,
                    dailyLimitMinutes = ageGroup.defaultDailyMinutes,
                    isActive = true,
                    lastPlayedDate = TimerSafeguardEngine.todayKey()
                )
            )
        }
    }

    suspend fun switchActiveProfile(childId: Long) {
        db.withTransaction {
            profileDao.clearActive()
            profileDao.markActive(childId)
        }
    }

    suspend fun deleteProfile(childId: Long) {
        db.withTransaction {
            val all = profileDao.getAllOnce()
            if (all.size <= 1) return@withTransaction // Always keep at least one child profile
            profileDao.deleteById(childId)
            val remaining = profileDao.getAllOnce()
            if (remaining.isNotEmpty() && remaining.none { it.isActive }) {
                profileDao.markActive(remaining.first().id)
            }
        }
    }

    suspend fun updateAudioSettings(
        childId: Long,
        sfxEnabled: Boolean? = null,
        autoReadEnabled: Boolean? = null,
        hapticsEnabled: Boolean? = null,
        speed: AudioSpeed? = null,
        softTimerEnabled: Boolean? = null
    ) {
        val profile = profileDao.getById(childId) ?: return
        profileDao.update(
            profile.copy(
                sfxEnabled = sfxEnabled ?: profile.sfxEnabled,
                autoReadEnabled = autoReadEnabled ?: profile.autoReadEnabled,
                hapticsEnabled = hapticsEnabled ?: profile.hapticsEnabled,
                audioSpeedCode = speed?.code ?: profile.audioSpeedCode,
                softTimerEnabled = softTimerEnabled ?: profile.softTimerEnabled
            )
        )
    }

    suspend fun updateParentalControls(
        childId: Long,
        dailyLimitMinutes: Int,
        unlockAllStages: Boolean,
        ageGroup: AgeGroup
    ) {
        val profile = profileDao.getById(childId) ?: return
        profileDao.update(
            profile.copy(
                dailyLimitMinutes = dailyLimitMinutes,
                unlockAllStages = unlockAllStages,
                ageGroupCode = ageGroup.code
            )
        )
    }

    suspend fun recordLetterPractice(
        childId: Long,
        letterId: String,
        starsEarned: Int,
        mistakesMade: Int = 0
    ) {
        db.withTransaction {
            val existing = progressDao.getLetter(childId, letterId)
            val newBest = maxOf(existing?.bestStars ?: 0, starsEarned.coerceIn(1, 3))
            val totalMistakes = (existing?.mistakes ?: 0) + mistakesMade
            val needsReview = (mistakesMade >= 2) || (newBest < 2)
            progressDao.upsertLetter(
                LetterMasteryEntity(
                    childId = childId,
                    letterId = letterId,
                    bestStars = newBest,
                    attempts = (existing?.attempts ?: 0) + 1,
                    mistakes = totalMistakes,
                    needsReview = needsReview,
                    lastPracticedMillis = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun recordLetterMistakesMap(
        childId: Long,
        starsEarned: Int,
        mistakesByLetter: Map<String, Int>
    ) {
        if (mistakesByLetter.isEmpty()) return
        db.withTransaction {
            mistakesByLetter.forEach { (letterId, mistakesCount) ->
                val existing = progressDao.getLetter(childId, letterId)
                val letterStars = if (mistakesCount == 0) starsEarned.coerceIn(2, 3) else maxOf(1, starsEarned - 1)
                val newBest = maxOf(existing?.bestStars ?: 0, letterStars)
                val needsReview = (mistakesCount >= 1) || (newBest < 2)
                progressDao.upsertLetter(
                    LetterMasteryEntity(
                        childId = childId,
                        letterId = letterId,
                        bestStars = newBest,
                        attempts = (existing?.attempts ?: 0) + 1,
                        mistakes = (existing?.mistakes ?: 0) + mistakesCount,
                        needsReview = needsReview,
                        lastPracticedMillis = System.currentTimeMillis()
                    )
                )
            }
        }
    }

    suspend fun completeStage(
        childId: Long,
        stageNumber: Int,
        starsEarned: Int
    ): RewardOutcome = db.withTransaction {
        val profile = profileDao.getById(childId)
            ?: return@withTransaction RewardOutcome(starsEarned, 0, 0, 0, true, null)
        val existing = progressDao.getStage(childId, stageNumber)
        val prevBest = existing?.bestStars ?: 0
        val outcome = StarsRewardEngine.computeOutcome(
            stageNumber = stageNumber,
            starsEarned = starsEarned,
            previousBestStars = prevBest,
            totalStarsBefore = profile.starsTotal
        )

        progressDao.upsertStage(
            StageProgressEntity(
                childId = childId,
                stageNumber = stageNumber,
                bestStars = maxOf(prevBest, outcome.starsEarned),
                playCount = (existing?.playCount ?: 0) + 1,
                completedAtMillis = System.currentTimeMillis()
            )
        )

        val today = TimerSafeguardEngine.todayKey()
        val nextStreak = StreakCalculator.nextStreak(
            lastPlayedDateKey = profile.lastPlayedDate,
            todayDateKey = today,
            currentStreak = profile.streakDays
        )
        profileDao.update(
            profile.copy(
                starsTotal = profile.starsTotal + outcome.starsDelta,
                gemsTotal = profile.gemsTotal + outcome.gemsAwarded,
                streakDays = nextStreak,
                lastPlayedDate = today
            )
        )

        if (outcome.starsDelta > 0 || outcome.gemsAwarded > 0) {
            progressDao.insertLedger(
                RewardLedgerEntity(
                    childId = childId,
                    sourceKey = "stage_$stageNumber",
                    starsDelta = outcome.starsDelta,
                    gemsDelta = outcome.gemsAwarded
                )
            )
        }
        outcome
    }

    suspend fun addPlaySeconds(childId: Long, deltaSeconds: Int) {
        if (deltaSeconds <= 0) return
        val key = TimerSafeguardEngine.todayKey()
        val existing = usageDao.getDailyUsage(childId, key)
        usageDao.upsertUsage(
            DailyUsageEntity(
                childId = childId,
                dateKey = key,
                secondsPlayed = (existing?.secondsPlayed ?: 0) + deltaSeconds,
                bonusMinutesGranted = existing?.bonusMinutesGranted ?: 0
            )
        )
    }

    suspend fun grantBonusMinutes(childId: Long, minutes: Int = 10) {
        val key = TimerSafeguardEngine.todayKey()
        val existing = usageDao.getDailyUsage(childId, key)
        usageDao.upsertUsage(
            DailyUsageEntity(
                childId = childId,
                dateKey = key,
                secondsPlayed = existing?.secondsPlayed ?: 0,
                bonusMinutesGranted = (existing?.bonusMinutesGranted ?: 0) + minutes
            )
        )
    }

    suspend fun updateMascot(childId: Long, mascotId: String) {
        val profile = profileDao.getById(childId) ?: return
        profileDao.update(profile.copy(mascotId = mascotId))
    }

    suspend fun recordSkillAttempt(childId: Long, skillCode: String, successes: Int, attempts: Int) {
        if (attempts <= 0) return
        db.withTransaction {
            val current = progressDao.getSkillScore(childId, skillCode)
            progressDao.upsertSkillScore(
                SkillScoreEntity(
                    childId = childId,
                    skillCode = skillCode,
                    successCount = (current?.successCount ?: 0) + successes.coerceAtLeast(0),
                    attemptCount = (current?.attemptCount ?: 0) + attempts
                )
            )
        }
    }

    suspend fun purchaseSticker(childId: Long, itemId: String, costGems: Int): Boolean =
        db.withTransaction {
            val rows = profileDao.spendGemsIfEnough(childId, costGems.coerceAtLeast(0))
            if (rows > 0) {
                progressDao.insertUnlockedItem(UnlockedItemEntity(childId = childId, itemId = itemId))
                progressDao.insertLedger(
                    RewardLedgerEntity(
                        childId = childId,
                        sourceKey = "shop_$itemId",
                        starsDelta = 0,
                        gemsDelta = -costGems.coerceAtLeast(0)
                    )
                )
                true
            } else {
                false
            }
        }

    suspend fun resetChildProgress(childId: Long) {
        db.withTransaction {
            progressDao.resetStages(childId)
            progressDao.resetLetters(childId)
            progressDao.resetSkillScores(childId)
            progressDao.resetUnlockedItems(childId)
            progressDao.resetTotals(childId)
        }
    }
}

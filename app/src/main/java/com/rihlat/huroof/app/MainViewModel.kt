package com.rihlat.huroof.app

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.rihlat.huroof.core.data.local.AppRepository
import com.rihlat.huroof.core.data.local.ChildProfileEntity
import com.rihlat.huroof.core.data.local.DailyUsageEntity
import com.rihlat.huroof.core.data.local.LetterMasteryEntity
import com.rihlat.huroof.core.data.local.RihlatDatabase
import com.rihlat.huroof.core.data.local.SkillScoreEntity
import com.rihlat.huroof.core.data.local.StageProgressEntity
import com.rihlat.huroof.core.engines.AudioEngine
import com.rihlat.huroof.core.engines.ParentalGateEngine
import com.rihlat.huroof.core.engines.ScreenTimeStatus
import com.rihlat.huroof.core.engines.TimerSafeguardEngine
import com.rihlat.huroof.core.model.AgeGroup
import com.rihlat.huroof.core.model.AudioSpeed
import com.rihlat.huroof.core.model.CurriculumData
import com.rihlat.huroof.core.model.RewardOutcome
import com.rihlat.huroof.core.model.ShopStickerItem
import com.rihlat.huroof.core.model.SkillDomain
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val db = RihlatDatabase.getInstance(application)
    val repository = AppRepository(db)
    val audioEngine = AudioEngine(application)
    val parentalGateEngine = ParentalGateEngine()

    val profiles: StateFlow<List<ChildProfileEntity>> =
        repository.observeProfiles()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val activeProfile: StateFlow<ChildProfileEntity?> =
        repository.observeActiveProfile()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val stageProgressMap: StateFlow<Map<Int, StageProgressEntity>> =
        activeProfile.flatMapLatest { profile ->
            if (profile == null) flowOf(emptyList())
            else repository.observeStageProgress(profile.id)
        }.map { list -> list.associateBy { it.stageNumber } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    val letterMasteryMap: StateFlow<Map<String, LetterMasteryEntity>> =
        activeProfile.flatMapLatest { profile ->
            if (profile == null) flowOf(emptyList())
            else repository.observeLetterMastery(profile.id)
        }.map { list -> list.associateBy { it.letterId } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    val skillScoresMap: StateFlow<Map<String, SkillScoreEntity>> =
        activeProfile.flatMapLatest { profile ->
            if (profile == null) flowOf(emptyList())
            else repository.observeSkillScores(profile.id)
        }.map { list -> list.associateBy { it.skillCode } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    val unlockedItemIds: StateFlow<Set<String>> =
        activeProfile.flatMapLatest { profile ->
            if (profile == null) flowOf(emptyList())
            else repository.observeUnlockedItems(profile.id)
        }.map { list -> list.map { it.itemId }.toSet() }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    private val todayUsage: StateFlow<DailyUsageEntity?> =
        activeProfile.flatMapLatest { profile ->
            if (profile == null) flowOf(null)
            else repository.observeTodayUsage(profile.id)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    // Tagged with childId so switching children never leaks previous child's seconds!
    private val _sessionBuffer = MutableStateFlow(0L to 0)
    private var lastUserTouchMillis = System.currentTimeMillis()
    private var isAppInForeground = true
    private var isParentAreaOpen = false

    private val _selectedStageNumber = MutableStateFlow(1)
    val selectedStageNumber: StateFlow<Int> = _selectedStageNumber.asStateFlow()

    private val _selectedLetterId = MutableStateFlow("alif")
    val selectedLetterId: StateFlow<String> = _selectedLetterId.asStateFlow()

    private val _lastOutcome = MutableStateFlow<RewardOutcome?>(null)
    val lastOutcome: StateFlow<RewardOutcome?> = _lastOutcome.asStateFlow()

    // Reactive race-free ScreenTimeStatus combining matching childId only
    val screenTimeStatus: StateFlow<ScreenTimeStatus> = combine(
        activeProfile,
        todayUsage,
        _sessionBuffer
    ) { profile, usage, buffer ->
        if (profile == null) {
            ScreenTimeStatus(0, 0, Int.MAX_VALUE, false, false)
        } else {
            val dbSeconds = if (usage?.childId == profile.id) usage.secondsPlayed else 0
            val bonusMins = if (usage?.childId == profile.id) usage.bonusMinutesGranted else 0
            val bufferedSeconds = if (buffer.first == profile.id) buffer.second else 0
            TimerSafeguardEngine.evaluate(
                secondsPlayedToday = dbSeconds + bufferedSeconds,
                dailyLimitMinutes = profile.dailyLimitMinutes,
                bonusMinutesGranted = bonusMins
            )
        }
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        ScreenTimeStatus(0, 0, Int.MAX_VALUE, false, false)
    )

    init {
        viewModelScope.launch {
            repository.ensureDefaultProfileIfEmpty()
        }
        viewModelScope.launch {
            activeProfile.collect { profile ->
                if (profile != null) {
                    audioEngine.updateSettings(
                        speed = AudioSpeed.fromCode(profile.audioSpeedCode),
                        sfxEnabled = profile.sfxEnabled,
                        autoReadEnabled = profile.autoReadEnabled,
                        hapticsEnabled = profile.hapticsEnabled
                    )
                }
            }
        }
        // Accurate active play-time tracker (pauses on background, idle > 60s, or Parent Dashboard)
        viewModelScope.launch {
            while (isActive) {
                delay(1_000L)
                val profile = activeProfile.value ?: continue
                val isIdle = (System.currentTimeMillis() - lastUserTouchMillis) > TimerSafeguardEngine.IDLE_TIMEOUT_MS
                if (isAppInForeground && !isIdle && !isParentAreaOpen) {
                    val (bufChildId, bufSeconds) = _sessionBuffer.value
                    val nextSeconds = if (bufChildId == profile.id) bufSeconds + 1 else 1
                    _sessionBuffer.value = profile.id to nextSeconds
                    if (nextSeconds >= 10) {
                        _sessionBuffer.value = profile.id to 0
                        repository.addPlaySeconds(profile.id, nextSeconds)
                    }
                }
            }
        }
    }

    fun registerUserInteraction() {
        lastUserTouchMillis = System.currentTimeMillis()
    }

    fun setForeground(foreground: Boolean) {
        isAppInForeground = foreground
        if (!foreground) {
            audioEngine.onPause()
            flushPendingPlayTime()
        } else {
            lastUserTouchMillis = System.currentTimeMillis()
        }
    }

    fun setParentAreaOpen(open: Boolean) {
        isParentAreaOpen = open
        if (!open) lastUserTouchMillis = System.currentTimeMillis()
    }

    private fun flushPendingPlayTime() {
        val (childId, buffered) = _sessionBuffer.value
        if (childId > 0L && buffered > 0) {
            _sessionBuffer.value = childId to 0
            viewModelScope.launch {
                repository.addPlaySeconds(childId, buffered)
            }
        }
    }

    fun selectStage(stageNumber: Int) {
        _selectedStageNumber.value = stageNumber
        val stage = CurriculumData.stages.firstOrNull { it.number == stageNumber }
        if (stage != null && stage.letterIds.isNotEmpty()) {
            _selectedLetterId.value = stage.letterIds.first()
        }
    }

    fun selectLetter(letterId: String) {
        _selectedLetterId.value = letterId
    }

    fun createProfile(name: String, ageGroup: AgeGroup, colorHex: Long) {
        viewModelScope.launch {
            flushPendingPlayTime()
            repository.createProfile(name, ageGroup, colorHex)
        }
    }

    fun switchProfile(childId: Long) {
        viewModelScope.launch {
            flushPendingPlayTime()
            repository.switchActiveProfile(childId)
            audioEngine.playTapSfx()
        }
    }

    fun deleteProfile(childId: Long) {
        viewModelScope.launch {
            repository.deleteProfile(childId)
        }
    }

    fun updateAudioSettings(
        sfxEnabled: Boolean? = null,
        autoReadEnabled: Boolean? = null,
        hapticsEnabled: Boolean? = null,
        speed: AudioSpeed? = null,
        softTimerEnabled: Boolean? = null
    ) {
        val profile = activeProfile.value ?: return
        viewModelScope.launch {
            repository.updateAudioSettings(
                childId = profile.id,
                sfxEnabled = sfxEnabled,
                autoReadEnabled = autoReadEnabled,
                hapticsEnabled = hapticsEnabled,
                speed = speed,
                softTimerEnabled = softTimerEnabled
            )
        }
    }

    fun updateMascot(mascotId: String) {
        val profile = activeProfile.value ?: return
        viewModelScope.launch {
            repository.updateMascot(profile.id, mascotId)
            audioEngine.playTapSfx()
        }
    }

    fun purchaseSticker(item: ShopStickerItem, onResult: (Boolean) -> Unit) {
        val profile = activeProfile.value ?: return
        viewModelScope.launch {
            val ok = repository.purchaseSticker(profile.id, item.id, item.costGems)
            if (ok) {
                audioEngine.playStarChime(3)
                audioEngine.speak("مَبْرُوك! حَصَلْتَ عَلَى ${item.titleAr}")
            } else {
                audioEngine.playGentleRetry()
            }
            onResult(ok)
        }
    }

    fun updateParentalControls(
        childId: Long,
        dailyLimitMinutes: Int,
        unlockAllStages: Boolean,
        ageGroup: AgeGroup
    ) {
        viewModelScope.launch {
            repository.updateParentalControls(childId, dailyLimitMinutes, unlockAllStages, ageGroup)
        }
    }

    fun grantBonusMinutes(minutes: Int = 10) {
        val profile = activeProfile.value ?: return
        viewModelScope.launch {
            repository.grantBonusMinutes(profile.id, minutes)
        }
    }

    fun resetProgress(childId: Long) {
        viewModelScope.launch {
            repository.resetChildProgress(childId)
        }
    }

    fun completeLetterAndStage(
        letterId: String,
        starsEarned: Int,
        mistakesMade: Int = 0,
        mistakesByLetter: Map<String, Int>? = null,
        skillDomain: SkillDomain = SkillDomain.TRACING,
        skillSuccesses: Int = starsEarned,
        skillAttempts: Int = 3,
        onDone: () -> Unit
    ) {
        val profile = activeProfile.value ?: return
        val stageNumber = _selectedStageNumber.value
        viewModelScope.launch {
            if (!mistakesByLetter.isNullOrEmpty()) {
                repository.recordLetterMistakesMap(profile.id, starsEarned, mistakesByLetter)
            } else {
                repository.recordLetterPractice(profile.id, letterId, starsEarned, mistakesMade)
            }
            repository.recordSkillAttempt(profile.id, skillDomain.code, skillSuccesses, skillAttempts)
            val outcome = repository.completeStage(profile.id, stageNumber, starsEarned)
            _lastOutcome.value = outcome
            val letter = CurriculumData.letterById(letterId)
            audioEngine.playVictoryPraise(letter.nameAr)
            onDone()
        }
    }

    override fun onCleared() {
        flushPendingPlayTime()
        audioEngine.release()
        super.onCleared()
    }
}

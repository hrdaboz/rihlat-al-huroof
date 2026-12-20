package com.rihlat.huroof.app

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.rihlat.huroof.R
import com.rihlat.huroof.core.ui.components.WorldScaffold
import com.rihlat.huroof.core.model.AgeGroup
import com.rihlat.huroof.core.model.CurriculumData
import com.rihlat.huroof.core.model.RewardOutcome
import com.rihlat.huroof.core.model.SkillDomain
import com.rihlat.huroof.features.games.BubblePopGameScreen
import com.rihlat.huroof.features.games.DotsLabGameScreen
import com.rihlat.huroof.features.games.HarakatLabGameScreen
import com.rihlat.huroof.features.games.ListenChooseGameScreen
import com.rihlat.huroof.features.games.MemoryMatchGameScreen
import com.rihlat.huroof.features.games.SoundBoxGameScreen
import com.rihlat.huroof.features.games.TracingGameScreen
import com.rihlat.huroof.features.hub.StageGamesHubScreen
import com.rihlat.huroof.features.journey.JourneyMapScreen
import com.rihlat.huroof.features.letters.LetterPickerScreen
import com.rihlat.huroof.features.parent.ParentDashboardScreen
import com.rihlat.huroof.features.parent.ParentalGateDialog
import com.rihlat.huroof.features.profiles.ProfilePickerScreen
import com.rihlat.huroof.features.rewards.RewardsHubScreen
import com.rihlat.huroof.features.settings.SettingsAudioScreen
import com.rihlat.huroof.features.timer.RestScreen
import com.rihlat.huroof.features.victory.StageVictoryScreen
import com.rihlat.huroof.features.welcome.WelcomeMascotScreen

object Routes {
    const val WELCOME_MASCOT = "welcome_mascot"
    const val JOURNEY = "journey"
    const val STAGE_HUB = "stage_hub"
    const val LETTERS = "letters"
    const val TRACING = "tracing"
    const val DOTS_LAB = "dots_lab"
    const val SOUND_BOX = "sound_box"
    const val LISTEN_CHOOSE = "listen_choose"
    const val BUBBLE_POP = "bubble_pop"
    const val MEMORY_MATCH = "memory_match"
    const val HARAKAT_LAB = "harakat_lab"
    const val REWARDS = "rewards"
    const val VICTORY = "victory"
    const val SETTINGS = "settings"
    const val PROFILES = "profiles"
    const val PARENT = "parent"
    const val REST = "rest"
}

@Composable
fun RihlatNavHost(viewModel: MainViewModel) {
    val navController = rememberNavController()
    val profiles by viewModel.profiles.collectAsState()
    val activeProfile by viewModel.activeProfile.collectAsState()
    val stageProgress by viewModel.stageProgressMap.collectAsState()
    val masteryMap by viewModel.letterMasteryMap.collectAsState()
    val skillScores by viewModel.skillScoresMap.collectAsState()
    val unlockedItems by viewModel.unlockedItemIds.collectAsState()
    val screenTime by viewModel.screenTimeStatus.collectAsState()
    val selectedStageNumber by viewModel.selectedStageNumber.collectAsState()
    val selectedLetterId by viewModel.selectedLetterId.collectAsState()
    val lastOutcome by viewModel.lastOutcome.collectAsState()

    var pendingParentAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    val profile = activeProfile
    if (profile == null) {
        WorldScaffold(bgResId = R.drawable.bg_ref_welcome_meadow) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ui_logo_alif_cube),
                    contentDescription = "رحلة الحروف",
                    modifier = Modifier.size(110.dp)
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    text = "رحلة الحروف",
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 28.sp
                )
                Spacer(Modifier.height(16.dp))
                CircularProgressIndicator(color = Color.White)
            }
        }
        return
    }
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    LaunchedEffect(screenTime.isLimitReached, currentRoute) {
        if (screenTime.isLimitReached) {
            if (currentRoute == Routes.JOURNEY || currentRoute == Routes.LETTERS || currentRoute == Routes.REWARDS || currentRoute == Routes.STAGE_HUB) {
                navController.navigate(Routes.REST) {
                    launchSingleTop = true
                }
            }
        }
    }

    NavHost(navController = navController, startDestination = Routes.WELCOME_MASCOT) {
        composable(Routes.WELCOME_MASCOT) {
            WelcomeMascotScreen(
                initialMascotId = profile.mascotId,
                onSpeak = { viewModel.audioEngine.speak(it) },
                onConfirmMascot = { chosenId ->
                    viewModel.updateMascot(chosenId)
                    navController.navigate(Routes.JOURNEY) {
                        popUpTo(Routes.WELCOME_MASCOT) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.JOURNEY) {
            LaunchedEffect(Unit) { viewModel.setParentAreaOpen(false) }
            JourneyMapScreen(
                profile = profile,
                stageProgress = stageProgress,
                masteryMap = masteryMap,
                screenTime = screenTime,
                onStageSelected = { stage ->
                    viewModel.audioEngine.playTapSfx()
                    viewModel.selectStage(stage.number)
                    navController.navigate(Routes.STAGE_HUB)
                },
                onOpenLetterPicker = {
                    viewModel.audioEngine.playTapSfx()
                    navController.navigate(Routes.LETTERS)
                },
                onOpenSettings = {
                    viewModel.audioEngine.playTapSfx()
                    navController.navigate(Routes.SETTINGS)
                },
                onOpenProfiles = {
                    viewModel.audioEngine.playTapSfx()
                    navController.navigate(Routes.PROFILES)
                },
                onOpenRewards = {
                    viewModel.audioEngine.playTapSfx()
                    navController.navigate(Routes.REWARDS)
                },
                onStartReview = { letterId ->
                    viewModel.audioEngine.playTapSfx()
                    viewModel.selectLetter(letterId)
                    val hostStage = CurriculumData.stages.firstOrNull { letterId in it.letterIds }
                    if (hostStage != null) viewModel.selectStage(hostStage.number)
                    navController.navigate(Routes.TRACING)
                }
            )
        }

        composable(Routes.STAGE_HUB) {
            val stage = CurriculumData.stages.firstOrNull { it.number == selectedStageNumber }
                ?: CurriculumData.stages.first()
            StageGamesHubScreen(
                stage = stage,
                stageBestStars = stageProgress[stage.number]?.bestStars ?: 0,
                onBack = {
                    viewModel.audioEngine.playTapSfx()
                    navController.popBackStack()
                },
                onLaunchTracing = {
                    viewModel.audioEngine.playTapSfx()
                    navController.navigate(Routes.TRACING)
                },
                onLaunchDotsLab = {
                    viewModel.audioEngine.playTapSfx()
                    navController.navigate(Routes.DOTS_LAB)
                },
                onLaunchSoundBox = {
                    viewModel.audioEngine.playTapSfx()
                    navController.navigate(Routes.SOUND_BOX)
                },
                onLaunchListenChoose = {
                    viewModel.audioEngine.playTapSfx()
                    navController.navigate(Routes.LISTEN_CHOOSE)
                },
                onLaunchBubblePop = {
                    viewModel.audioEngine.playTapSfx()
                    navController.navigate(Routes.BUBBLE_POP)
                },
                onLaunchMemoryMatch = {
                    viewModel.audioEngine.playTapSfx()
                    navController.navigate(Routes.MEMORY_MATCH)
                },
                onLaunchHarakatLab = {
                    viewModel.audioEngine.playTapSfx()
                    navController.navigate(Routes.HARAKAT_LAB)
                }
            )
        }

        composable(Routes.LETTERS) {
            LetterPickerScreen(
                initialLetterId = selectedLetterId,
                masteryMap = masteryMap,
                mascotId = profile.mascotId,
                onBack = {
                    viewModel.audioEngine.playTapSfx()
                    navController.popBackStack()
                },
                onSpeakLetter = { letter ->
                    viewModel.audioEngine.playTapSfx()
                    viewModel.audioEngine.speak(letter.vocalizedSpeech)
                },
                onStartLetter = { letter ->
                    viewModel.audioEngine.playTapSfx()
                    viewModel.selectLetter(letter.id)
                    val hostStage = CurriculumData.stages.firstOrNull { letter.id in it.letterIds }
                    if (hostStage != null) viewModel.selectStage(hostStage.number)
                    navController.navigate(Routes.STAGE_HUB)
                }
            )
        }

        composable(Routes.TRACING) {
            val stage = CurriculumData.stages.firstOrNull { it.number == selectedStageNumber }
                ?: CurriculumData.stages.first()
            val stageLetters = stage.letterIds.map { CurriculumData.letterById(it) }
            TracingGameScreen(
                stageLetters = stageLetters,
                initialLetterId = selectedLetterId,
                ageGroup = AgeGroup.fromCode(profile.ageGroupCode),
                softTimerEnabled = profile.softTimerEnabled,
                onClose = {
                    viewModel.audioEngine.stopSpeech()
                    navController.popBackStack()
                },
                onAutoSpeak = { viewModel.audioEngine.speakIfAuto(it) },
                onSpeak = { viewModel.audioEngine.speak(it) },
                onStarChime = { viewModel.audioEngine.playStarChime(it) },
                onComplete = { letter, stars ->
                    viewModel.completeLetterAndStage(
                        letterId = letter.id,
                        starsEarned = stars,
                        skillDomain = SkillDomain.TRACING,
                        skillSuccesses = stars,
                        skillAttempts = 3
                    ) {
                        navController.navigate(Routes.VICTORY) {
                            popUpTo(Routes.TRACING) { inclusive = true }
                        }
                    }
                }
            )
        }

        composable(Routes.DOTS_LAB) {
            val stage = CurriculumData.stages.firstOrNull { it.number == selectedStageNumber }
                ?: CurriculumData.stages.first()
            DotsLabGameScreen(
                preferredLetterIds = stage.letterIds,
                onBack = {
                    viewModel.audioEngine.stopSpeech()
                    navController.popBackStack()
                },
                onAutoSpeak = { viewModel.audioEngine.speakIfAuto(it) },
                onSpeak = { viewModel.audioEngine.speak(it) },
                onStarChime = { viewModel.audioEngine.playStarChime(it) },
                onGentleRetry = { viewModel.audioEngine.playGentleRetry() },
                onComplete = { letterId, stars, mistakes, successes, attempts ->
                    viewModel.completeLetterAndStage(
                        letterId = letterId,
                        starsEarned = stars,
                        mistakesMade = mistakes,
                        skillDomain = SkillDomain.DOTS,
                        skillSuccesses = successes,
                        skillAttempts = attempts
                    ) {
                        navController.navigate(Routes.VICTORY) {
                            popUpTo(Routes.DOTS_LAB) { inclusive = true }
                        }
                    }
                }
            )
        }

        composable(Routes.SOUND_BOX) {
            val stage = CurriculumData.stages.firstOrNull { it.number == selectedStageNumber }
                ?: CurriculumData.stages.first()
            val stageLetters = stage.letterIds.map { CurriculumData.letterById(it) }
            SoundBoxGameScreen(
                stageLetters = stageLetters,
                onBack = {
                    viewModel.audioEngine.stopSpeech()
                    navController.popBackStack()
                },
                onAutoSpeak = { viewModel.audioEngine.speakIfAuto(it) },
                onSpeak = { viewModel.audioEngine.speak(it) },
                onStarChime = { viewModel.audioEngine.playStarChime(it) },
                onGentleRetry = { viewModel.audioEngine.playGentleRetry() },
                onComplete = { letterId, stars, mistakesByLetter, successes, attempts ->
                    viewModel.completeLetterAndStage(
                        letterId = letterId,
                        starsEarned = stars,
                        mistakesMade = mistakesByLetter.values.sum(),
                        mistakesByLetter = mistakesByLetter,
                        skillDomain = SkillDomain.AUDITORY,
                        skillSuccesses = successes,
                        skillAttempts = attempts
                    ) {
                        navController.navigate(Routes.VICTORY) {
                            popUpTo(Routes.SOUND_BOX) { inclusive = true }
                        }
                    }
                }
            )
        }

        composable(Routes.LISTEN_CHOOSE) {
            ListenChooseGameScreen(
                mascotId = profile.mascotId,
                onBack = {
                    viewModel.audioEngine.stopSpeech()
                    navController.popBackStack()
                },
                onAutoSpeak = { viewModel.audioEngine.speakIfAuto(it) },
                onSpeak = { viewModel.audioEngine.speak(it) },
                onStarChime = { viewModel.audioEngine.playStarChime(it) },
                onGentleRetry = { viewModel.audioEngine.playGentleRetry() },
                onRoundComplete = { target, stars, mistakesByLetter ->
                    val totalMistakes = mistakesByLetter.values.sum()
                    viewModel.completeLetterAndStage(
                        letterId = target.id,
                        starsEarned = stars,
                        mistakesMade = totalMistakes,
                        mistakesByLetter = mistakesByLetter,
                        skillDomain = SkillDomain.AUDITORY,
                        skillSuccesses = 4,
                        skillAttempts = 4 + totalMistakes
                    ) {
                        navController.navigate(Routes.VICTORY) {
                            popUpTo(Routes.LISTEN_CHOOSE) { inclusive = true }
                        }
                    }
                }
            )
        }

        composable(Routes.BUBBLE_POP) {
            val stage = CurriculumData.stages.firstOrNull { it.number == selectedStageNumber }
                ?: CurriculumData.stages.first()
            val stageLetters = stage.letterIds.map { CurriculumData.letterById(it) }
            BubblePopGameScreen(
                stageLetters = stageLetters,
                onBack = {
                    viewModel.audioEngine.stopSpeech()
                    navController.popBackStack()
                },
                onAutoSpeak = { viewModel.audioEngine.speakIfAuto(it) },
                onSpeak = { viewModel.audioEngine.speak(it) },
                onStarChime = { viewModel.audioEngine.playStarChime(it) },
                onGentleRetry = { viewModel.audioEngine.playGentleRetry() },
                onComplete = { letterId, stars, mistakes, successes, attempts ->
                    viewModel.completeLetterAndStage(
                        letterId = letterId,
                        starsEarned = stars,
                        mistakesMade = mistakes,
                        skillDomain = SkillDomain.VISUAL,
                        skillSuccesses = successes,
                        skillAttempts = attempts
                    ) {
                        navController.navigate(Routes.VICTORY) {
                            popUpTo(Routes.BUBBLE_POP) { inclusive = true }
                        }
                    }
                }
            )
        }

        composable(Routes.MEMORY_MATCH) {
            val stage = CurriculumData.stages.firstOrNull { it.number == selectedStageNumber }
                ?: CurriculumData.stages.first()
            val stageLetters = stage.letterIds.map { CurriculumData.letterById(it) }
            MemoryMatchGameScreen(
                stageLetters = stageLetters,
                onBack = {
                    viewModel.audioEngine.stopSpeech()
                    navController.popBackStack()
                },
                onAutoSpeak = { viewModel.audioEngine.speakIfAuto(it) },
                onSpeak = { viewModel.audioEngine.speak(it) },
                onStarChime = { viewModel.audioEngine.playStarChime(it) },
                onGentleRetry = { viewModel.audioEngine.playGentleRetry() },
                onComplete = { letterId, stars, mistakesByLetter, successes, attempts ->
                    viewModel.completeLetterAndStage(
                        letterId = letterId,
                        starsEarned = stars,
                        mistakesMade = mistakesByLetter.values.sum(),
                        mistakesByLetter = mistakesByLetter,
                        skillDomain = SkillDomain.VISUAL,
                        skillSuccesses = successes,
                        skillAttempts = attempts
                    ) {
                        navController.navigate(Routes.VICTORY) {
                            popUpTo(Routes.MEMORY_MATCH) { inclusive = true }
                        }
                    }
                }
            )
        }

        composable(Routes.HARAKAT_LAB) {
            val stage = CurriculumData.stages.firstOrNull { it.number == selectedStageNumber }
                ?: CurriculumData.stages.first()
            val stageLetters = stage.letterIds.map { CurriculumData.letterById(it) }
            HarakatLabGameScreen(
                stageLetters = stageLetters,
                onBack = {
                    viewModel.audioEngine.stopSpeech()
                    navController.popBackStack()
                },
                onAutoSpeak = { viewModel.audioEngine.speakIfAuto(it) },
                onSpeak = { viewModel.audioEngine.speak(it) },
                onStarChime = { viewModel.audioEngine.playStarChime(it) },
                onGentleRetry = { viewModel.audioEngine.playGentleRetry() },
                onComplete = { letterId, stars, mistakesByLetter, successes, attempts ->
                    viewModel.completeLetterAndStage(
                        letterId = letterId,
                        starsEarned = stars,
                        mistakesMade = mistakesByLetter.values.sum(),
                        mistakesByLetter = mistakesByLetter,
                        skillDomain = SkillDomain.AUDITORY,
                        skillSuccesses = successes,
                        skillAttempts = attempts
                    ) {
                        navController.navigate(Routes.VICTORY) {
                            popUpTo(Routes.HARAKAT_LAB) { inclusive = true }
                        }
                    }
                }
            )
        }

        composable(Routes.REWARDS) {
            RewardsHubScreen(
                profile = profile,
                skillScores = skillScores,
                unlockedItemIds = unlockedItems,
                onBack = {
                    viewModel.audioEngine.playTapSfx()
                    navController.popBackStack()
                },
                onBuySticker = { item -> viewModel.purchaseSticker(item) {} }
            )
        }

        composable(Routes.VICTORY) {
            val stage = CurriculumData.stages.firstOrNull { it.number == selectedStageNumber }
                ?: CurriculumData.stages.first()
            val outcome = lastOutcome ?: RewardOutcome(3, 0, 3, 4, true, null)
            StageVictoryScreen(
                stage = stage,
                outcome = outcome,
                totalStarsNow = profile.starsTotal,
                mascotId = profile.mascotId,
                onReplay = {
                    viewModel.audioEngine.playTapSfx()
                    navController.navigate(Routes.STAGE_HUB) {
                        popUpTo(Routes.VICTORY) { inclusive = true }
                    }
                },
                onNextStage = {
                    viewModel.audioEngine.playTapSfx()
                    if (stage.number < 10) {
                        viewModel.selectStage(stage.number + 1)
                        navController.navigate(Routes.STAGE_HUB) {
                            popUpTo(Routes.VICTORY) { inclusive = true }
                        }
                    } else {
                        navController.popBackStack(Routes.JOURNEY, inclusive = false)
                    }
                },
                onBackToMap = {
                    viewModel.audioEngine.playTapSfx()
                    navController.popBackStack(Routes.JOURNEY, inclusive = false)
                },
                onStarPopSound = { viewModel.audioEngine.playStarChime(it) }
            )
        }

        composable(Routes.SETTINGS) {
            SettingsAudioScreen(
                profile = profile,
                onBack = {
                    viewModel.audioEngine.playTapSfx()
                    navController.popBackStack()
                },
                onChangeProfile = {
                    viewModel.audioEngine.playTapSfx()
                    navController.navigate(Routes.PROFILES)
                },
                onSelectMascot = { viewModel.updateMascot(it) },
                onOpenWelcomeMascot = {
                    viewModel.audioEngine.playTapSfx()
                    navController.navigate(Routes.WELCOME_MASCOT)
                },
                onToggleSfx = { viewModel.updateAudioSettings(sfxEnabled = it) },
                onToggleAutoRead = { viewModel.updateAudioSettings(autoReadEnabled = it) },
                onToggleHaptics = { viewModel.updateAudioSettings(hapticsEnabled = it) },
                onSpeedChanged = { viewModel.updateAudioSettings(speed = it) },
                onToggleSoftTimer = { viewModel.updateAudioSettings(softTimerEnabled = it) },
                onOpenParentDashboard = {
                    pendingParentAction = {
                        viewModel.setParentAreaOpen(true)
                        navController.navigate(Routes.PARENT)
                    }
                }
            )
        }

        composable(Routes.PROFILES) {
            ProfilePickerScreen(
                profiles = profiles,
                onBack = { navController.popBackStack() },
                onSelectProfile = { selected ->
                    viewModel.switchProfile(selected.id)
                    navController.popBackStack(Routes.JOURNEY, inclusive = false)
                },
                onCreateProfile = { name, age, color ->
                    viewModel.createProfile(name, age, color)
                },
                onOpenParentDashboard = {
                    pendingParentAction = {
                        viewModel.setParentAreaOpen(true)
                        navController.navigate(Routes.PARENT)
                    }
                }
            )
        }

        composable(Routes.PARENT) {
            ParentDashboardScreen(
                profiles = profiles,
                activeProfile = profile,
                masteryMap = masteryMap,
                screenTime = screenTime,
                onBack = {
                    viewModel.setParentAreaOpen(false)
                    navController.popBackStack()
                },
                onSelectProfile = { viewModel.switchProfile(it) },
                onSaveControls = { id, limit, unlockAll, age ->
                    viewModel.updateParentalControls(id, limit, unlockAll, age)
                    viewModel.audioEngine.playStarChime(2)
                },
                onGrantBonusMinutes = { mins ->
                    viewModel.grantBonusMinutes(mins)
                    viewModel.audioEngine.playStarChime(1)
                },
                onResetProgress = { viewModel.resetProgress(it) },
                onDeleteProfile = { viewModel.deleteProfile(it) }
            )
        }

        composable(Routes.REST) {
            RestScreen(
                childName = profile.name,
                onRequestMoreTime = {
                    pendingParentAction = {
                        viewModel.grantBonusMinutes(10)
                        navController.popBackStack(Routes.JOURNEY, inclusive = false)
                    }
                },
                onSwitchChild = {
                    navController.navigate(Routes.PROFILES)
                }
            )
        }
    }

    val gateAction = pendingParentAction
    if (gateAction != null) {
        ParentalGateDialog(
            engine = viewModel.parentalGateEngine,
            onSuccess = {
                pendingParentAction = null
                gateAction()
            },
            onDismiss = { pendingParentAction = null }
        )
    }
}

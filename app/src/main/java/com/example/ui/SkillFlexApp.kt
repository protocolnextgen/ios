package com.example.ui

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.SmartDisplay
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarOutline
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.model.MeResponse
import com.example.i18n.AppLanguage
import com.example.i18n.SkillFlexStrings
import com.example.notifications.NotificationHelper
import com.example.security.SafeUrl
import com.example.ui.components.BrandLaunchSplashScreen
import com.example.ui.components.EmeraldPrimaryButton
import com.example.ui.components.GlassCard
import com.example.ui.components.MintBackground
import com.example.ui.components.SkillFlexTopBar
import com.example.ui.components.StudyBuddyOverlay
import com.example.ui.screens.auth.AuthScreen
import com.example.ui.screens.buddy.AiSupportPopup
import com.example.ui.screens.buddy.FunTimeScreen
import com.example.ui.screens.feedback.FeedbackScreen
import com.example.ui.screens.home.HomeScreen
import com.example.ui.screens.lessons.LessonDetailScreen
import com.example.ui.screens.lessons.LessonsScreen
import com.example.ui.screens.live.LiveClassDetailScreen
import com.example.ui.screens.live.LiveScreen
import com.example.ui.screens.mentor.BrowseMentorsScreen
import com.example.ui.screens.mentor.MentorScreen
import com.example.ui.screens.plan.PlanScreen
import com.example.ui.screens.record.RecordScreen
import com.example.ui.theme.BrandViolet
import com.example.ui.theme.EmeraldCtaEnd
import com.example.ui.theme.EmeraldCtaStart
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ForestDeep
import com.example.ui.theme.ForestInk
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassSurfaceStrong
import com.example.ui.theme.SlateMuted

private object SkillFlexRoutes {
    const val HOME = "home"
    const val LESSONS = "lessons"
    const val LIVE = "live"
    const val FEEDBACK = "feedback"
    const val PLAN = "plan"
    const val LESSON_DETAIL = "lesson/{lessonId}"
    const val RECORD = "record/{assignmentId}"
    const val LIVE_DETAIL = "live/{classId}"
    const val MENTOR = "mentor"
    const val BROWSE_MENTORS = "mentor/browse"
    const val FUN_TIME = "fun-time"

    fun lessonDetail(lessonId: String) = "lesson/${Uri.encode(lessonId)}"
    fun record(assignmentId: String) = "record/${Uri.encode(assignmentId)}"
    fun liveDetail(classId: String) = "live/${Uri.encode(classId)}"
}

private data class BottomTab(
    val route: String,
    val labelKey: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector,
    val tag: String,
)

private val StudentTabs = listOf(
    BottomTab(SkillFlexRoutes.HOME, "nav.home", Icons.Filled.Home, Icons.Filled.Home, "nav_home"),
    BottomTab(SkillFlexRoutes.LESSONS, "nav.lessons", Icons.Filled.SmartDisplay, Icons.Filled.SmartDisplay, "nav_lessons"),
    BottomTab(SkillFlexRoutes.LIVE, "nav.live", Icons.Filled.Sensors, Icons.Filled.Sensors, "nav_live"),
    BottomTab(SkillFlexRoutes.FEEDBACK, "nav.feedback", Icons.Filled.StarOutline, Icons.Filled.Star, "nav_feedback"),
    BottomTab(SkillFlexRoutes.PLAN, "nav.plan", Icons.Filled.EmojiEvents, Icons.Filled.EmojiEvents, "nav_plan"),
)

private enum class RootStage {
    SPLASH,
    AUTH,
    NON_STUDENT,
    STUDENT,
}

@Composable
fun SkillFlexApp(appViewModel: AppViewModel) {
    val authState by appViewModel.authState.collectAsStateWithLifecycle()
    val language by appViewModel.language.collectAsStateWithLifecycle()
    val authBusy by appViewModel.authBusy.collectAsStateWithLifecycle()
    val owlPosition by appViewModel.owlPosition.collectAsStateWithLifecycle()
    var showLaunchSplash by rememberSaveable { mutableStateOf(true) }

    val stage = when (val auth = authState) {
        AuthUiState.Restoring -> RootStage.SPLASH
        is AuthUiState.SignedOut -> if (showLaunchSplash) RootStage.SPLASH else RootStage.AUTH
        is AuthUiState.SignedIn -> when {
            showLaunchSplash -> RootStage.SPLASH
            auth.me.role != "student" -> RootStage.NON_STUDENT
            else -> RootStage.STUDENT
        }
    }

    AnimatedContent(
        targetState = stage,
        transitionSpec = {
            fadeIn(animationSpec = tween(durationMillis = 380)) togetherWith
                fadeOut(animationSpec = tween(durationMillis = 280))
        },
        label = "skillflex_root_stage",
    ) { currentStage ->
        when (currentStage) {
            RootStage.SPLASH -> {
                BrandLaunchSplashScreen(
                    authState = authState,
                    language = language,
                    onGetStarted = { showLaunchSplash = false },
                    onAutoContinueSignedIn = { showLaunchSplash = false },
                )
            }

            RootStage.AUTH -> {
                val signedOutError = (authState as? AuthUiState.SignedOut)?.errorMessage
                AuthScreen(
                    language = language,
                    busy = authBusy,
                    errorMessage = signedOutError,
                    owlPosition = owlPosition,
                    onMoveOwl = appViewModel::updateOwlPosition,
                    onSelectLanguage = appViewModel::setLanguage,
                    onSignIn = appViewModel::signIn,
                    onRegisterStudent = appViewModel::registerStudent,
                )
            }

            RootStage.NON_STUDENT -> {
                val signedIn = authState as? AuthUiState.SignedIn
                if (signedIn != null) {
                    NonStudentDashboardNotice(
                        me = signedIn.me,
                        language = language,
                        onSelectLanguage = appViewModel::setLanguage,
                        onSignOut = appViewModel::signOut,
                    )
                }
            }

            RootStage.STUDENT -> {
                val signedIn = authState as? AuthUiState.SignedIn
                if (signedIn != null) {
                    StudentMainShell(
                        me = signedIn.me,
                        appViewModel = appViewModel,
                        language = language,
                        owlPosition = owlPosition,
                    )
                }
            }
        }
    }
}

@Composable
private fun StudentMainShell(
    me: MeResponse,
    appViewModel: AppViewModel,
    language: AppLanguage,
    owlPosition: Pair<Float, Float>,
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val homeState by appViewModel.homeState.collectAsStateWithLifecycle()
    val lessonsState by appViewModel.lessonsState.collectAsStateWithLifecycle()
    val lessonDetailState by appViewModel.lessonDetailState.collectAsStateWithLifecycle()
    val liveState by appViewModel.liveState.collectAsStateWithLifecycle()
    val liveDetailState by appViewModel.liveDetailState.collectAsStateWithLifecycle()
    val mentorPoolState by appViewModel.mentorPoolState.collectAsStateWithLifecycle()
    val feedbackState by appViewModel.feedbackState.collectAsStateWithLifecycle()
    val planState by appViewModel.planState.collectAsStateWithLifecycle()
    val supportState by appViewModel.supportState.collectAsStateWithLifecycle()
    val battleState by appViewModel.battleState.collectAsStateWithLifecycle()
    val pendingSubmissions by appViewModel.pendingSubmissions.collectAsStateWithLifecycle()
    val isOnline by appViewModel.isOnline.collectAsStateWithLifecycle()
    val activityTrackerState by appViewModel.activityTrackerState.collectAsStateWithLifecycle()

    val showBottomBar = currentRoute in StudentTabs.map { it.route }
    var showAiSupportPopup by rememberSaveable { mutableStateOf(false) }
    var showExitConfirmDialog by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current
    var askedNotificationPermission by rememberSaveable { mutableStateOf(false) }

    BackHandler(
        enabled = currentRoute == SkillFlexRoutes.HOME && !showAiSupportPopup && !showExitConfirmDialog,
    ) {
        showExitConfirmDialog = true
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { /* Permission result handled gracefully by NotificationManagerCompat */ }

    LaunchedEffect(Unit) {
        if (!askedNotificationPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            askedNotificationPermission = true
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    LaunchedEffect(navController) {
        NotificationHelper.deepLinkTabEvents.collect { tab ->
            if (tab == NotificationHelper.TAB_FEEDBACK) {
                appViewModel.loadFeedback()
                navigateToTab(SkillFlexRoutes.FEEDBACK)
            }
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                appViewModel.onAppForegrounded()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    MintBackground {
        Box(modifier = Modifier.fillMaxSize()) {
            Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                Box(modifier = Modifier.statusBarsPadding()) {
                    SkillFlexTopBar(
                        language = language,
                        onSelectLanguage = appViewModel::setLanguage,
                        onOpenMentor = { navController.navigate(SkillFlexRoutes.MENTOR) },
                        onSignOut = appViewModel::signOut,
                        userName = me.name,
                    )
                }
            },
            bottomBar = {
                if (showBottomBar) {
                    val navTabs = StudentTabs.map { tab ->
                        com.example.ui.components.LiquidNavTab(
                            route = tab.route,
                            label = SkillFlexStrings.t(tab.labelKey, language),
                            icon = tab.icon,
                            selectedIcon = tab.selectedIcon,
                            testTag = tab.tag,
                        )
                    }
                    val selectedIdx = StudentTabs.indexOfFirst { it.route == currentRoute }.coerceAtLeast(0)
                    com.example.ui.components.LiquidFlowBottomNavBar(
                        tabs = navTabs,
                        selectedIndex = selectedIdx,
                        onSelectTab = { tab -> navigateToTab(tab.route) },
                    )
                }
            },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .let { mod -> if (!showBottomBar) mod.navigationBarsPadding() else mod },
            ) {
                NavHost(
                    navController = navController,
                    startDestination = SkillFlexRoutes.HOME,
                ) {
                    composable(SkillFlexRoutes.HOME) {
                        HomeScreen(
                            me = me,
                            state = homeState,
                            language = language,
                            pendingSubmissions = pendingSubmissions,
                            isOnline = isOnline,
                            onRetry = appViewModel::loadHome,
                            onRetryPending = appViewModel::retryPendingSubmission,
                            onRetryAllPending = appViewModel::retryAllPendingSubmissions,
                            onDeletePending = appViewModel::deletePendingSubmission,
                            onOpenRecord = { assignmentId ->
                                if (assignmentId.isNotBlank()) {
                                    navController.navigate(SkillFlexRoutes.record(assignmentId))
                                }
                            },
                            onOpenLesson = { lessonId ->
                                if (lessonId.isNotBlank()) {
                                    navController.navigate(SkillFlexRoutes.lessonDetail(lessonId))
                                }
                            },
                            onOpenFeedback = { navigateToTab(SkillFlexRoutes.FEEDBACK) },
                            onOpenLessonsTab = { navigateToTab(SkillFlexRoutes.LESSONS) },
                            onOpenPlanTab = { navigateToTab(SkillFlexRoutes.PLAN) },
                            onOpenMentorInfo = { navController.navigate(SkillFlexRoutes.MENTOR) },
                            onSwitchMentor = { navController.navigate(SkillFlexRoutes.BROWSE_MENTORS) },
                        )
                    }
                    composable(SkillFlexRoutes.LESSONS) {
                        LessonsScreen(
                            state = lessonsState,
                            language = language,
                            onRetry = appViewModel::loadLessons,
                            onOpenLesson = { lessonId ->
                                if (lessonId.isNotBlank()) {
                                    navController.navigate(SkillFlexRoutes.lessonDetail(lessonId))
                                }
                            },
                        )
                    }
                    composable(SkillFlexRoutes.LIVE) {
                        LiveScreen(
                            state = liveState,
                            language = language,
                            onLoad = appViewModel::loadLiveClasses,
                            onOpenClass = { classId ->
                                if (classId.isNotBlank()) {
                                    navController.navigate(SkillFlexRoutes.liveDetail(classId))
                                }
                            },
                        )
                    }
                    composable(
                        route = SkillFlexRoutes.LIVE_DETAIL,
                        arguments = listOf(navArgument("classId") { type = NavType.StringType }),
                    ) { entry ->
                        val classId = entry.arguments?.getString("classId").orEmpty()
                        LiveClassDetailScreen(
                            classId = classId,
                            state = liveDetailState,
                            activityState = activityTrackerState,
                            language = language,
                            onLoad = appViewModel::loadLiveClassDetail,
                            onBack = { navController.popBackStack() },
                            onRegister = appViewModel::registerForLiveClass,
                            onUnregister = appViewModel::unregisterForLiveClass,
                            onJoin = appViewModel::joinLiveClass,
                            onLeaveInAppRoom = appViewModel::leaveInAppLiveRoom,
                            onAddLiveNote = appViewModel::addLiveRoomNote,
                            onMarkUnderstood = appViewModel::markLiveLectureUnderstood,
                            onReportProgress = appViewModel::reportRecordingProgress,
                            onActivityForegroundChanged = appViewModel::setActivityScreenForeground,
                            onPlaybackProgressed = appViewModel::recordActivityPlayerProgress,
                        )
                    }
                    composable(
                        route = SkillFlexRoutes.LESSON_DETAIL,
                        arguments = listOf(navArgument("lessonId") { type = NavType.StringType }),
                    ) { entry ->
                        val lessonId = entry.arguments?.getString("lessonId").orEmpty()
                        LessonDetailScreen(
                            lessonId = lessonId,
                            state = lessonDetailState,
                            activityState = activityTrackerState,
                            language = language,
                            onLoad = appViewModel::loadLessonDetail,
                            onSelectLanguage = appViewModel::setLanguage,
                            onBack = { navController.popBackStack() },
                            onOpenRecord = { assignmentId ->
                                if (assignmentId.isNotBlank()) {
                                    navController.navigate(SkillFlexRoutes.record(assignmentId))
                                }
                            },
                            onOpenFeedback = { navigateToTab(SkillFlexRoutes.FEEDBACK) },
                            onStartActivityTracking = appViewModel::startLessonActivityTracking,
                            onActivityForegroundChanged = appViewModel::setActivityScreenForeground,
                            onPlaybackProgressed = appViewModel::recordActivityPlayerProgress,
                            onLearningInteraction = appViewModel::recordActivityLearningInteraction,
                            onFinishActivitySession = appViewModel::finishCurrentActivitySession,
                            onStopActivityTracking = appViewModel::stopActivityTracking,
                        )
                    }
                    composable(
                        route = SkillFlexRoutes.RECORD,
                        arguments = listOf(navArgument("assignmentId") { type = NavType.StringType }),
                    ) { entry ->
                        val assignmentId = entry.arguments?.getString("assignmentId").orEmpty()
                        RecordScreen(
                            assignmentId = assignmentId,
                            repository = appViewModel.repository,
                            queueManager = appViewModel.queueManager,
                            language = language,
                            onBack = { navController.popBackStack() },
                            onOpenLesson = { lessonId ->
                                if (lessonId.isNotBlank()) {
                                    navController.navigate(SkillFlexRoutes.lessonDetail(lessonId))
                                }
                            },
                            onSubmissionConfirmed = {
                                appViewModel.loadHome()
                                appViewModel.loadFeedback()
                            },
                            onGoHome = {
                                navController.popBackStack(SkillFlexRoutes.HOME, inclusive = false)
                            },
                            onGoFeedback = {
                                navController.popBackStack(SkillFlexRoutes.HOME, inclusive = false)
                                navigateToTab(SkillFlexRoutes.FEEDBACK)
                            },
                        )
                    }
                    composable(SkillFlexRoutes.FEEDBACK) {
                        FeedbackScreen(
                            state = feedbackState,
                            language = language,
                            onRetry = appViewModel::loadFeedback,
                            onOpenLesson = { lessonId ->
                                if (lessonId.isNotBlank()) {
                                    navController.navigate(SkillFlexRoutes.lessonDetail(lessonId))
                                }
                            },
                            onOpenRecord = { assignmentId ->
                                if (assignmentId.isNotBlank()) {
                                    navController.navigate(SkillFlexRoutes.record(assignmentId))
                                }
                            },
                            onGoHome = { navigateToTab(SkillFlexRoutes.HOME) },
                        )
                    }
                    composable(SkillFlexRoutes.PLAN) {
                        PlanScreen(
                            state = planState,
                            language = language,
                            onRetry = appViewModel::loadPlan,
                            onToggleItem = appViewModel::togglePlanItem,
                            onGoHome = { navigateToTab(SkillFlexRoutes.HOME) },
                        )
                    }
                    composable(SkillFlexRoutes.MENTOR) {
                        MentorScreen(
                            mentor = homeState.mentor,
                            switchHistory = mentorPoolState.switchHistory,
                            language = language,
                            onLoadHistory = appViewModel::loadMentorHistory,
                            onBack = { navController.popBackStack() },
                            onBrowseMentors = {
                                navController.navigate(SkillFlexRoutes.BROWSE_MENTORS)
                            },
                        )
                    }
                    composable(SkillFlexRoutes.BROWSE_MENTORS) {
                        BrowseMentorsScreen(
                            currentMentorId = homeState.mentor?.id,
                            state = mentorPoolState,
                            language = language,
                            onLoadMentors = appViewModel::loadMentors,
                            onSwitchMentor = appViewModel::switchMentor,
                            onClearSwitchError = appViewModel::clearMentorSwitchError,
                            onBack = { navController.popBackStack() },
                            onSwitchedSuccessfully = {
                                navController.popBackStack(SkillFlexRoutes.HOME, inclusive = false)
                            },
                        )
                    }
                    composable(SkillFlexRoutes.FUN_TIME) {
                        FunTimeScreen(
                            state = battleState,
                            language = language,
                            onLoadSummary = appViewModel::loadBattleSummary,
                            onRecordAttempt = appViewModel::recordBattleAttempt,
                            onBack = { navController.popBackStack() },
                        )
                    }
                }

                if (showBottomBar) {
                    StudyBuddyOverlay(
                        currentRoute = currentRoute,
                        isSignedIn = true,
                        language = language,
                        owlPosition = owlPosition,
                        onMoveOwl = appViewModel::updateOwlPosition,
                        onOpenFunTime = { navController.navigate(SkillFlexRoutes.FUN_TIME) },
                        onOpenAiSupport = { showAiSupportPopup = true },
                    )
                }
            }
        }

            AiSupportPopup(
                visible = showAiSupportPopup,
                state = supportState,
                language = language,
                onLoadHistory = appViewModel::loadSupportHistory,
                onSendMessage = appViewModel::sendSupportMessage,
                onDismiss = { showAiSupportPopup = false },
            )

            if (showExitConfirmDialog) {
                AlertDialog(
                    onDismissRequest = { showExitConfirmDialog = false },
                    shape = RoundedCornerShape(24.dp),
                    containerColor = GlassSurfaceStrong,
                    icon = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = null,
                            tint = BrandViolet,
                            modifier = Modifier.size(28.dp),
                        )
                    },
                    title = {
                        Text(
                            text = SkillFlexStrings.t("exit_dialog.title", language),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = ForestInk,
                        )
                    },
                    text = {
                        Text(
                            text = SkillFlexStrings.t("exit_dialog.body", language),
                            style = MaterialTheme.typography.bodyMedium,
                            color = SlateMuted,
                        )
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                showExitConfirmDialog = false
                                context.findActivity()?.finish()
                            },
                            shape = RoundedCornerShape(999.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BrandViolet,
                                contentColor = Color.White,
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("exit_dialog_confirm_button"),
                        ) {
                            Text(
                                text = SkillFlexStrings.t("exit_dialog.confirm", language),
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = { showExitConfirmDialog = false },
                            shape = RoundedCornerShape(999.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("exit_dialog_stay_button"),
                        ) {
                            Text(
                                text = SkillFlexStrings.t("exit_dialog.stay", language),
                                color = ForestDeep,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    },
                    modifier = Modifier.testTag("exit_confirm_dialog"),
                )
            }
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Composable
private fun NonStudentDashboardNotice(
    me: MeResponse,
    language: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSignOut: () -> Unit,
) {
    val context = LocalContext.current
    MintBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            SkillFlexTopBar(
                language = language,
                onSelectLanguage = onSelectLanguage,
                onSignOut = onSignOut,
                userName = me.name,
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                contentAlignment = Alignment.Center,
            ) {
                GlassCard(modifier = Modifier.widthIn(max = 500.dp)) {
                    Icon(
                        imageVector = Icons.Filled.VerifiedUser,
                        contentDescription = null,
                        tint = ForestDeep,
                        modifier = Modifier.size(34.dp),
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = SkillFlexStrings.t("role.mentor_notice_title", language),
                        style = MaterialTheme.typography.headlineSmall,
                        color = ForestInk,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = SkillFlexStrings.format(
                            "role.mentor_notice_body",
                            language,
                            "name" to me.name,
                            "role" to me.role,
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = SlateMuted,
                    )
                    Spacer(Modifier.height(18.dp))
                    EmeraldPrimaryButton(
                        text = SkillFlexStrings.t("role.open_web", language),
                        icon = Icons.Filled.OpenInBrowser,
                        onClick = {
                            SafeUrl.openSafeExternalUrl(context, "https://www.skillflex.in")
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("open_web_dashboard_button"),
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = onSignOut,
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("mentor_signout_button"),
                    ) {
                        Text(
                            text = SkillFlexStrings.t("common.sign_out", language),
                            color = ForestDeep,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }
    }
}

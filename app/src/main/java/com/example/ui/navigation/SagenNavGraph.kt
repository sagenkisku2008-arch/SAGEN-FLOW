package com.example.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.R
import com.example.domain.GenerationMode
import com.example.domain.JobStatus
import com.example.domain.VideoCreation
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ImageToVideoScreen
import com.example.ui.screens.MyCreationsScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.StyleSelectionScreen
import com.example.ui.screens.TextToVideoScreen
import com.example.ui.screens.VideoGenerationScreen
import com.example.ui.screens.VideoPreviewScreen
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.DeepVioletContainer
import com.example.ui.theme.MidnightSlate
import com.example.ui.theme.MutedPeriwinkle
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureIceWhite
import com.example.ui.viewmodel.SagenStudioViewModel

object SagenRoutes {
    const val SPLASH = "splash"
    const val HOME = "home"
    const val TEXT_TO_VIDEO = "text_to_video"
    const val IMAGE_TO_VIDEO = "image_to_video"
    const val STYLE_SELECTION = "style_selection"
    const val VIDEO_GENERATION = "video_generation/{jobId}"
    const val VIDEO_PREVIEW = "video_preview/{jobId}"
    const val MY_CREATIONS = "my_creations"
    const val PROFILE = "profile"
    const val SETTINGS = "settings"

    fun generationRoute(jobId: String): String = "video_generation/$jobId"
    fun previewRoute(jobId: String): String = "video_preview/$jobId"
}

private data class TopLevelDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

private val PrimaryDestinations = listOf(
    TopLevelDestination(
        route = SagenRoutes.HOME,
        labelRes = R.string.nav_home,
        selectedIcon = Icons.Rounded.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_item_home",
    ),
    TopLevelDestination(
        route = SagenRoutes.TEXT_TO_VIDEO,
        labelRes = R.string.nav_text_to_video,
        selectedIcon = Icons.Rounded.TextFields,
        unselectedIcon = Icons.Outlined.TextFields,
        testTag = "nav_item_text",
    ),
    TopLevelDestination(
        route = SagenRoutes.IMAGE_TO_VIDEO,
        labelRes = R.string.nav_image_to_video,
        selectedIcon = Icons.Rounded.Image,
        unselectedIcon = Icons.Outlined.Image,
        testTag = "nav_item_image",
    ),
    TopLevelDestination(
        route = SagenRoutes.MY_CREATIONS,
        labelRes = R.string.nav_creations,
        selectedIcon = Icons.Rounded.VideoLibrary,
        unselectedIcon = Icons.Outlined.VideoLibrary,
        testTag = "nav_item_creations",
    ),
    TopLevelDestination(
        route = SagenRoutes.PROFILE,
        labelRes = R.string.nav_profile,
        selectedIcon = Icons.Rounded.Person,
        unselectedIcon = Icons.Outlined.Person,
        testTag = "nav_item_profile",
    ),
)

@Composable
fun SagenAppRoot(
    viewModel: SagenStudioViewModel,
    startDestination: String = SagenRoutes.SPLASH,
) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.snackbarMessages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showPrimaryChrome = currentRoute in PrimaryDestinations.map { it.route }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
    ) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = ObsidianBlack,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = MidnightSlate,
                        contentColor = PureIceWhite,
                        actionColor = NeonBlue,
                    )
                }
            },
            bottomBar = {
                if (showPrimaryChrome && !useNavigationRail) {
                    SagenBottomNavBar(
                        navController = navController,
                        currentBackStackEntry = navBackStackEntry,
                    )
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (showPrimaryChrome && useNavigationRail) {
                    SagenNavigationRail(
                        navController = navController,
                        currentBackStackEntry = navBackStackEntry,
                    )
                }
                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    SagenNavHost(
                        navController = navController,
                        viewModel = viewModel,
                        startDestination = startDestination,
                    )
                }
            }
        }
    }
}

@Composable
private fun SagenBottomNavBar(
    navController: NavHostController,
    currentBackStackEntry: androidx.navigation.NavBackStackEntry?,
) {
    val currentDestination = currentBackStackEntry?.destination
    NavigationBar(
        containerColor = DeepNavy,
        tonalElevation = 8.dp,
    ) {
        PrimaryDestinations.forEach { dest ->
            val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
            val label = stringResource(id = dest.labelRes)
            NavigationBarItem(
                selected = selected,
                onClick = { navigateToTab(navController, dest.route) },
                icon = {
                    Icon(
                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                        contentDescription = label,
                    )
                },
                label = {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = NeonPurple,
                    selectedTextColor = PureIceWhite,
                    indicatorColor = DeepVioletContainer,
                    unselectedIconColor = MutedPeriwinkle,
                    unselectedTextColor = MutedPeriwinkle,
                ),
                modifier = Modifier.testTag(dest.testTag),
            )
        }
    }
}

@Composable
private fun SagenNavigationRail(
    navController: NavHostController,
    currentBackStackEntry: androidx.navigation.NavBackStackEntry?,
) {
    val currentDestination = currentBackStackEntry?.destination
    NavigationRail(
        containerColor = DeepNavy,
    ) {
        PrimaryDestinations.forEach { dest ->
            val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
            val label = stringResource(id = dest.labelRes)
            NavigationRailItem(
                selected = selected,
                onClick = { navigateToTab(navController, dest.route) },
                icon = {
                    Icon(
                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                        contentDescription = label,
                    )
                },
                label = {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                    )
                },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = NeonPurple,
                    selectedTextColor = PureIceWhite,
                    indicatorColor = DeepVioletContainer,
                    unselectedIconColor = MutedPeriwinkle,
                    unselectedTextColor = MutedPeriwinkle,
                ),
                modifier = Modifier.testTag(dest.testTag),
            )
        }
    }
}

private fun navigateToTab(navController: NavHostController, route: String) {
    navController.navigate(route) {
        popUpTo(navController.graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
private fun SagenNavHost(
    navController: NavHostController,
    viewModel: SagenStudioViewModel,
    startDestination: String,
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val backendHealth by viewModel.backendHealth.collectAsStateWithLifecycle()
    val promptSuggestions by viewModel.promptSuggestions.collectAsStateWithLifecycle()
    val draft by viewModel.draft.collectAsStateWithLifecycle()
    val allHistory by viewModel.allHistory.collectAsStateWithLifecycle()
    val savedCreations by viewModel.savedCreations.collectAsStateWithLifecycle()
    val mediaTransfer by viewModel.mediaTransfer.collectAsStateWithLifecycle()
    val cacheSizeBytes by viewModel.cacheSizeBytes.collectAsStateWithLifecycle()
    val isSyncing by viewModel.isSyncing.collectAsStateWithLifecycle()

    fun openCreationDestination(creation: VideoCreation) {
        if (creation.status == JobStatus.COMPLETED) {
            navController.navigate(SagenRoutes.previewRoute(creation.jobId))
        } else {
            navController.navigate(SagenRoutes.generationRoute(creation.jobId))
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
    ) {
        composable(SagenRoutes.SPLASH) {
            SplashScreen(
                onFinished = {
                    navController.navigate(SagenRoutes.HOME) {
                        popUpTo(SagenRoutes.SPLASH) { inclusive = true }
                    }
                },
            )
        }

        composable(SagenRoutes.HOME) {
            HomeScreen(
                backendHealth = backendHealth,
                promptSuggestions = promptSuggestions,
                recentCreations = allHistory,
                onNavigateTextToVideo = { navigateToTab(navController, SagenRoutes.TEXT_TO_VIDEO) },
                onNavigateImageToVideo = { navigateToTab(navController, SagenRoutes.IMAGE_TO_VIDEO) },
                onNavigateStyleSelection = { navController.navigate(SagenRoutes.STYLE_SELECTION) },
                onSelectStyleAndCreate = { style ->
                    viewModel.selectStyle(style)
                    navigateToTab(navController, SagenRoutes.TEXT_TO_VIDEO)
                },
                onSelectPromptSuggestion = { suggestion ->
                    viewModel.applyPromptSuggestion(suggestion)
                    navigateToTab(navController, SagenRoutes.TEXT_TO_VIDEO)
                },
                onOpenCreation = ::openCreationDestination,
                onNavigateMyCreations = { navigateToTab(navController, SagenRoutes.MY_CREATIONS) },
                onNavigateSettings = { navController.navigate(SagenRoutes.SETTINGS) },
            )
        }

        composable(SagenRoutes.TEXT_TO_VIDEO) {
            TextToVideoScreen(
                draft = draft,
                backendHealth = backendHealth,
                promptSuggestions = promptSuggestions,
                onPromptChange = viewModel::updateTextPrompt,
                onNegativePromptChange = viewModel::updateNegativePrompt,
                onSelectStyle = viewModel::selectStyle,
                onSelectDuration = viewModel::selectDuration,
                onSelectResolution = viewModel::selectResolution,
                onApplySuggestion = viewModel::applyPromptSuggestion,
                onInspireMe = { viewModel.inspirePrompt(GenerationMode.TEXT_TO_VIDEO) },
                onBrowseAllStyles = { navController.navigate(SagenRoutes.STYLE_SELECTION) },
                onOpenSettings = { navController.navigate(SagenRoutes.SETTINGS) },
                onGenerate = {
                    viewModel.startTextToVideoGeneration { jobId ->
                        navController.navigate(SagenRoutes.generationRoute(jobId))
                    }
                },
            )
        }

        composable(SagenRoutes.IMAGE_TO_VIDEO) {
            ImageToVideoScreen(
                draft = draft,
                backendHealth = backendHealth,
                promptSuggestions = promptSuggestions,
                onImageSelected = viewModel::selectSourceImage,
                onMotionPromptChange = viewModel::updateImagePrompt,
                onSelectStyle = viewModel::selectStyle,
                onSelectDuration = viewModel::selectDuration,
                onSelectResolution = viewModel::selectResolution,
                onApplySuggestion = viewModel::applyPromptSuggestion,
                onInspireMe = { viewModel.inspirePrompt(GenerationMode.IMAGE_TO_VIDEO) },
                onBrowseAllStyles = { navController.navigate(SagenRoutes.STYLE_SELECTION) },
                onOpenSettings = { navController.navigate(SagenRoutes.SETTINGS) },
                onGenerate = {
                    viewModel.startImageToVideoGeneration { jobId ->
                        navController.navigate(SagenRoutes.generationRoute(jobId))
                    }
                },
            )
        }

        composable(SagenRoutes.STYLE_SELECTION) {
            StyleSelectionScreen(
                selectedStyle = draft.selectedStyle,
                onSelectStyle = viewModel::selectStyle,
                onApplyToTextToVideo = {
                    navController.popBackStack()
                    navigateToTab(navController, SagenRoutes.TEXT_TO_VIDEO)
                },
                onApplyToImageToVideo = {
                    navController.popBackStack()
                    navigateToTab(navController, SagenRoutes.IMAGE_TO_VIDEO)
                },
                onBack = { navController.popBackStack() },
            )
        }

        composable(
            route = SagenRoutes.VIDEO_GENERATION,
            arguments = listOf(navArgument("jobId") { type = NavType.StringType }),
        ) { backStackEntry ->
            val jobId = backStackEntry.arguments?.getString("jobId").orEmpty()
            val creation by viewModel.observeCreation(jobId)
                .collectAsStateWithLifecycle(initialValue = null)

            VideoGenerationScreen(
                jobId = jobId,
                creation = creation,
                onStartPolling = viewModel::startPollingJob,
                onStopPolling = viewModel::stopPolling,
                onOpenPreview = { completedId ->
                    navController.navigate(SagenRoutes.previewRoute(completedId)) {
                        popUpTo(SagenRoutes.generationRoute(jobId)) { inclusive = true }
                    }
                },
                onRetry = { failedCreation ->
                    viewModel.retryCreation(failedCreation) { newId ->
                        navController.navigate(SagenRoutes.generationRoute(newId)) {
                            popUpTo(SagenRoutes.generationRoute(jobId)) { inclusive = true }
                        }
                    }
                },
                onConfigureBackend = { navController.navigate(SagenRoutes.SETTINGS) },
                onBack = { navController.popBackStack() },
            )
        }

        composable(
            route = SagenRoutes.VIDEO_PREVIEW,
            arguments = listOf(navArgument("jobId") { type = NavType.StringType }),
        ) { backStackEntry ->
            val jobId = backStackEntry.arguments?.getString("jobId").orEmpty()
            val creation by viewModel.observeCreation(jobId)
                .collectAsStateWithLifecycle(initialValue = null)

            VideoPreviewScreen(
                creation = creation,
                backendBaseUrl = settings.backendBaseUrl,
                loopPlayback = settings.loopVideoPreview,
                mediaTransfer = mediaTransfer,
                onDownload = viewModel::downloadVideo,
                onShare = viewModel::prepareShareIntent,
                onToggleFavorite = viewModel::toggleFavorite,
                onToggleSaved = viewModel::toggleSavedToCreations,
                onDelete = viewModel::deleteCreation,
                onBack = { navController.popBackStack() },
            )
        }

        composable(SagenRoutes.MY_CREATIONS) {
            MyCreationsScreen(
                savedCreations = savedCreations,
                allHistory = allHistory,
                backendBaseUrl = settings.backendBaseUrl,
                isSyncing = isSyncing,
                onSyncBackend = viewModel::syncHistoryFromBackend,
                onOpenCreation = ::openCreationDestination,
                onCreateNew = { navigateToTab(navController, SagenRoutes.TEXT_TO_VIDEO) },
            )
        }

        composable(SagenRoutes.PROFILE) {
            ProfileScreen(
                profile = profile,
                allHistory = allHistory,
                savedCreations = savedCreations,
                backendHealth = backendHealth,
                onUpdateProfile = viewModel::updateProfile,
                onOpenSettings = { navController.navigate(SagenRoutes.SETTINGS) },
                onOpenMyCreations = { navigateToTab(navController, SagenRoutes.MY_CREATIONS) },
            )
        }

        composable(SagenRoutes.SETTINGS) {
            SettingsScreen(
                settings = settings,
                backendHealth = backendHealth,
                cacheSizeBytes = cacheSizeBytes,
                onSaveBackendUrl = viewModel::updateBackendUrl,
                onTestConnection = viewModel::refreshBackendStatus,
                onDefaultStyleChange = viewModel::updateDefaultStyle,
                onDefaultDurationChange = viewModel::updateDefaultDuration,
                onDefaultResolutionChange = viewModel::updateDefaultResolution,
                onAutoSaveChange = viewModel::updateAutoSave,
                onLoopPreviewChange = viewModel::updateLoopPreview,
                onClearVideoCache = viewModel::clearVideoCache,
                onClearAllHistory = viewModel::clearAllHistory,
                onBack = { navController.popBackStack() },
            )
        }
    }
}

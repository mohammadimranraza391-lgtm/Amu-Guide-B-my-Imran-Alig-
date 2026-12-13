package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.components.BrandTopBar
import com.example.ui.navigation.InfoTab
import com.example.ui.navigation.PrepareTab
import com.example.ui.navigation.Routes
import com.example.ui.screens.CourseDetailScreen
import com.example.ui.screens.CoursesScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.InfoScreen
import com.example.ui.screens.MockTestEngineScreen
import com.example.ui.screens.MockTestHubScreen
import com.example.ui.screens.MockTestResultScreen
import com.example.ui.screens.PrepareScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.UpdatesScreen
import com.example.ui.theme.AmuGuideTheme
import com.example.util.AppStrings
import com.example.viewmodel.ContentUiState
import com.example.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: MainViewModel = viewModel()
            val contentState by viewModel.contentState.collectAsStateWithLifecycle()
            val progress by viewModel.userProgress.collectAsStateWithLifecycle()
            val lastTestResult by viewModel.lastTestResult.collectAsStateWithLifecycle()

            val systemDark = isSystemInDarkTheme()
            val isDarkTheme = progress.darkThemeOverride ?: systemDark

            AmuGuideTheme(darkTheme = isDarkTheme) {
                when (val state = contentState) {
                    ContentUiState.Loading -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }

                    is ContentUiState.Error -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(text = state.message)
                        }
                    }

                    is ContentUiState.Ready -> {
                        AmuGuideAppShell(
                            viewModel = viewModel,
                            bundle = state.bundle,
                            progress = progress,
                            lastTestResult = lastTestResult,
                            isDarkTheme = isDarkTheme,
                        )
                    }
                }
            }
        }
    }
}

private data class TopLevelNavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String,
)

@Composable
private fun AmuGuideAppShell(
    viewModel: MainViewModel,
    bundle: com.example.data.AppContentBundle,
    progress: com.example.data.UserProgressState,
    lastTestResult: com.example.model.MockTestResultDetail?,
    isDarkTheme: Boolean,
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val lang = progress.language

    var coursesLevelFilter by remember { mutableStateOf<String?>(null) }
    var prepareTab by remember { mutableStateOf(PrepareTab.NOTES) }

    val topLevelItems = listOf(
        TopLevelNavItem(Routes.HOME, AppStrings.navHome.get(lang), Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
        TopLevelNavItem(Routes.COURSES, AppStrings.navCourses.get(lang), Icons.Filled.School, Icons.Outlined.School, "nav_courses"),
        TopLevelNavItem(Routes.PREPARE, AppStrings.navPrepare.get(lang), Icons.AutoMirrored.Filled.MenuBook, Icons.AutoMirrored.Outlined.MenuBook, "nav_prepare"),
        TopLevelNavItem(Routes.MOCK_TESTS, AppStrings.navTests.get(lang), Icons.Filled.Quiz, Icons.Outlined.Quiz, "nav_tests"),
    )

    val topLevelRoutes = remember { setOf(Routes.HOME, Routes.COURSES, Routes.PREPARE, Routes.MOCK_TESTS) }
    val showTopLevelChrome = currentRoute in topLevelRoutes

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                if (showTopLevelChrome) {
                    BrandTopBar(
                        language = lang,
                        isDarkTheme = isDarkTheme,
                        onToggleLanguage = { viewModel.toggleLanguage() },
                        onToggleTheme = { viewModel.toggleDarkTheme(isDarkTheme) },
                        onOpenSearch = { navController.navigate(Routes.SEARCH) },
                        onOpenDashboard = { navController.navigate(Routes.DASHBOARD) },
                    )
                }
            },
            bottomBar = {
                if (showTopLevelChrome && !useNavRail) {
                    NavigationBar {
                        topLevelItems.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    if (item.route == Routes.COURSES) coursesLevelFilter = null
                                    navigateTopLevel(item.route)
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label,
                                    )
                                },
                                label = { Text(item.label, maxLines = 1) },
                                modifier = Modifier.testTag(item.tag),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (showTopLevelChrome && useNavRail) {
                    NavigationRail {
                        topLevelItems.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    if (item.route == Routes.COURSES) coursesLevelFilter = null
                                    navigateTopLevel(item.route)
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label,
                                    )
                                },
                                label = { Text(item.label, maxLines = 1) },
                                modifier = Modifier.testTag(item.tag),
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = Routes.HOME,
                    modifier = Modifier.weight(1f),
                ) {
                    composable(Routes.HOME) {
                        HomeScreen(
                            bundle = bundle,
                            progress = progress,
                            onOpenSearch = { navController.navigate(Routes.SEARCH) },
                            onOpenCourses = { levelFilter ->
                                coursesLevelFilter = levelFilter
                                navigateTopLevel(Routes.COURSES)
                            },
                            onOpenCourseDetail = { id -> navController.navigate(Routes.courseDetail(id)) },
                            onOpenPrepare = { tab ->
                                prepareTab = tab
                                navigateTopLevel(Routes.PREPARE)
                            },
                            onOpenMockTests = { navigateTopLevel(Routes.MOCK_TESTS) },
                            onStartMockTest = { id -> navController.navigate(Routes.mockEngine(id)) },
                            onOpenUpdates = { navController.navigate(Routes.UPDATES) },
                            onOpenInfo = { tab -> navController.navigate(Routes.info(tab.index)) },
                            onToggleCourseBookmark = { viewModel.toggleCourseBookmark(it) },
                            onMarkDailyCompleted = { viewModel.markDailyQuestionCompleted(it) },
                        )
                    }

                    composable(Routes.COURSES) {
                        CoursesScreen(
                            bundle = bundle,
                            progress = progress,
                            initialLevelFilter = coursesLevelFilter,
                            onOpenCourseDetail = { id -> navController.navigate(Routes.courseDetail(id)) },
                            onToggleBookmark = { viewModel.toggleCourseBookmark(it) },
                        )
                    }

                    composable(Routes.PREPARE) {
                        PrepareScreen(
                            bundle = bundle,
                            progress = progress,
                            selectedTab = prepareTab,
                            onSelectTab = { prepareTab = it },
                            onToggleNoteBookmark = { viewModel.toggleNoteBookmark(it) },
                            onStartMockTest = { id -> navController.navigate(Routes.mockEngine(id)) },
                            onMarkDailyCompleted = { viewModel.markDailyQuestionCompleted(it) },
                        )
                    }

                    composable(Routes.MOCK_TESTS) {
                        MockTestHubScreen(
                            bundle = bundle,
                            progress = progress,
                            onStartMockTest = { id -> navController.navigate(Routes.mockEngine(id)) },
                        )
                    }

                    composable(
                        route = Routes.COURSE_DETAIL,
                        arguments = listOf(navArgument("courseId") { type = NavType.StringType }),
                    ) { entry ->
                        val courseId = entry.arguments?.getString("courseId")
                        val course = bundle.courses.find { it.id == courseId }
                        CourseDetailScreen(
                            course = course,
                            bundle = bundle,
                            progress = progress,
                            onBack = { navController.popBackStack() },
                            onToggleBookmark = { viewModel.toggleCourseBookmark(it) },
                            onStartMockTest = { id -> navController.navigate(Routes.mockEngine(id)) },
                            onOpenPrepareNotes = {
                                prepareTab = PrepareTab.NOTES
                                navigateTopLevel(Routes.PREPARE)
                            },
                        )
                    }

                    composable(
                        route = Routes.MOCK_ENGINE,
                        arguments = listOf(navArgument("testId") { type = NavType.StringType }),
                    ) { entry ->
                        val testId = entry.arguments?.getString("testId")
                        val test = bundle.mockTests.find { it.id == testId }
                        MockTestEngineScreen(
                            test = test,
                            language = lang,
                            onExit = { navController.popBackStack() },
                            onSubmitCompleted = { submittedTest, answers, marked, spent ->
                                viewModel.submitMockTest(submittedTest, answers, marked, spent)
                                navController.navigate(Routes.MOCK_RESULT) {
                                    popUpTo(Routes.mockEngine(submittedTest.id)) { inclusive = true }
                                }
                            },
                        )
                    }

                    composable(Routes.MOCK_RESULT) {
                        MockTestResultScreen(
                            result = lastTestResult,
                            language = lang,
                            onBackToHub = { navController.popBackStack() },
                            onRestartTest = { testId ->
                                navController.navigate(Routes.mockEngine(testId)) {
                                    popUpTo(Routes.MOCK_RESULT) { inclusive = true }
                                }
                            },
                        )
                    }

                    composable(Routes.SEARCH) {
                        SearchScreen(
                            language = lang,
                            onSearch = { viewModel.searchAll(it) },
                            onBack = { navController.popBackStack() },
                            onOpenCourseDetail = { id -> navController.navigate(Routes.courseDetail(id)) },
                            onOpenPrepareNotes = {
                                prepareTab = PrepareTab.NOTES
                                navigateTopLevel(Routes.PREPARE)
                            },
                            onOpenPreparePapers = {
                                prepareTab = PrepareTab.PAPERS
                                navigateTopLevel(Routes.PREPARE)
                            },
                            onOpenPrepareDaily = {
                                prepareTab = PrepareTab.DAILY
                                navigateTopLevel(Routes.PREPARE)
                            },
                            onStartMockTest = { id -> navController.navigate(Routes.mockEngine(id)) },
                            onOpenUpdates = { navController.navigate(Routes.UPDATES) },
                        )
                    }

                    composable(Routes.UPDATES) {
                        UpdatesScreen(
                            bundle = bundle,
                            progress = progress,
                            onBack = { navController.popBackStack() },
                            onToggleBookmark = { viewModel.toggleUpdateBookmark(it) },
                        )
                    }

                    composable(Routes.DASHBOARD) {
                        DashboardScreen(
                            bundle = bundle,
                            progress = progress,
                            onBack = { navController.popBackStack() },
                            onSaveDemoProfile = { name, target -> viewModel.saveDemoProfile(name, target) },
                            onClearProgress = { viewModel.clearLocalDemoProgress() },
                            onOpenCourseDetail = { id -> navController.navigate(Routes.courseDetail(id)) },
                            onStartMockTest = { id -> navController.navigate(Routes.mockEngine(id)) },
                        )
                    }

                    composable(
                        route = Routes.INFO,
                        arguments = listOf(navArgument("tabIndex") { type = NavType.IntType }),
                    ) { entry ->
                        val tabIdx = entry.arguments?.getInt("tabIndex") ?: 0
                        val tab = InfoTab.entries.getOrElse(tabIdx) { InfoTab.ABOUT }
                        InfoScreen(
                            initialTab = tab,
                            language = lang,
                            onBack = { navController.popBackStack() },
                        )
                    }
                }
            }
        }
    }
}

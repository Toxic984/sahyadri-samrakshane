package com.sahyadri.samrakshaneapp.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.AddLocationAlt
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.sahyadri.samrakshaneapp.core.di.AppContainer
import com.sahyadri.samrakshaneapp.core.i18n.LocalAppStrings
import com.sahyadri.samrakshaneapp.core.i18n.stringsFor
import com.sahyadri.samrakshaneapp.core.theme.SahyadriTheme
import com.sahyadri.samrakshaneapp.data.local.UserEntity
import com.sahyadri.samrakshaneapp.data.repository.UserRepository
import com.sahyadri.samrakshaneapp.ui.auth.AuthScreen
import com.sahyadri.samrakshaneapp.ui.auth.AuthViewModel
import com.sahyadri.samrakshaneapp.ui.camera.CameraScreen
import com.sahyadri.samrakshaneapp.ui.camera.CameraViewModel
import com.sahyadri.samrakshaneapp.ui.education.EducationScreen
import com.sahyadri.samrakshaneapp.ui.education.EducationViewModel
import com.sahyadri.samrakshaneapp.ui.home.HomeScreen
import com.sahyadri.samrakshaneapp.ui.home.HomeViewModel
import com.sahyadri.samrakshaneapp.ui.profile.ProfileScreen
import com.sahyadri.samrakshaneapp.ui.profile.ProfileViewModel
import com.sahyadri.samrakshaneapp.ui.report.ReportScreen
import com.sahyadri.samrakshaneapp.ui.report.ReportViewModel
import com.sahyadri.samrakshaneapp.ui.sync.SyncScreen
import com.sahyadri.samrakshaneapp.ui.sync.SyncViewModel
import com.sahyadri.samrakshaneapp.ui.tracking.TrackingScreen
import com.sahyadri.samrakshaneapp.ui.tracking.TrackingViewModel

private object Routes {
    const val HOME = "home"
    const val REPORT = "report"
    const val EDUCATION = "education"
    const val SYNC = "sync"
    const val PROFILE = "profile"
    const val CAMERA = "camera"
    const val TRACKING = "tracking/{id}"
    fun tracking(id: String) = "tracking/$id"
}

private data class BottomItem(
    val route: String,
    val icon: ImageVector,
    val label: @Composable () -> String
)

@Composable
fun SahyadriApp(container: AppContainer) {
    val user by container.userRepository.activeUser.collectAsStateWithLifecycle(initialValue = null)
    val currentUser = user ?: UserRepository.defaultUser
    val strings = stringsFor(currentUser.language)
    var loginComplete by rememberSaveable(user?.phoneNumber) { mutableStateOf(user != null) }
    var darkMode by rememberSaveable { mutableStateOf<Boolean?>(null) }
    val isDarkMode = darkMode ?: isSystemInDarkTheme()

    CompositionLocalProvider(LocalAppStrings provides strings) {
        SahyadriTheme(darkTheme = isDarkMode) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Surface(
                        modifier = Modifier
                            .widthIn(max = 448.dp)
                            .fillMaxHeight(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        if (loginComplete) {
                            MainNavigation(
                                container = container,
                                user = currentUser,
                                darkMode = isDarkMode,
                                onDarkModeChange = { darkMode = it },
                                onLogout = { loginComplete = false }
                            )
                        } else {
                            val viewModel: AuthViewModel = viewModel(
                                factory = SimpleViewModelFactory {
                                    AuthViewModel(container.authRepository)
                                }
                            )
                            AuthScreen(
                                viewModel = viewModel,
                                onAuthenticated = { loginComplete = true }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MainNavigation(
    container: AppContainer,
    user: UserEntity,
    darkMode: Boolean,
    onDarkModeChange: (Boolean) -> Unit,
    onLogout: () -> Unit
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val strings = LocalAppStrings.current
    val bottomItems = listOf(
        BottomItem(Routes.HOME, Icons.Outlined.Home) { strings.home },
        BottomItem(Routes.REPORT, Icons.Outlined.AddLocationAlt) { strings.report },
        BottomItem(Routes.EDUCATION, Icons.Outlined.MenuBook) { strings.learn },
        BottomItem(Routes.SYNC, Icons.Outlined.Sync) { strings.sync },
        BottomItem(Routes.PROFILE, Icons.Outlined.AccountCircle) { strings.profile }
    )

    Scaffold(
        bottomBar = {
            if (currentRoute != Routes.CAMERA) {
                BottomNavigationBar(navController, bottomItems, currentRoute)
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.padding(padding),
            enterTransition = { fadeIn() + slideInHorizontally { it / 5 } },
            exitTransition = { fadeOut() + slideOutHorizontally { -it / 5 } },
            popEnterTransition = { fadeIn() + slideInHorizontally { -it / 5 } },
            popExitTransition = { fadeOut() + slideOutHorizontally { it / 5 } }
        ) {
            composable(Routes.HOME) {
                val vm: HomeViewModel = viewModel(
                    factory = SimpleViewModelFactory { HomeViewModel(container.reportRepository) }
                )
                HomeScreen(
                    viewModel = vm,
                    onOpenReport = { navController.navigate(Routes.REPORT) },
                    onOpenTracking = { navController.navigate(Routes.tracking(it)) }
                )
            }
            composable(Routes.REPORT) { entry ->
                val vm: ReportViewModel = viewModel(
                    factory = SimpleViewModelFactory {
                        ReportViewModel(container.reportRepository, container.locationTracker)
                    }
                )
                val capturedPhotoUri by entry.savedStateHandle
                    .getStateFlow("photoUri", "")
                    .collectAsStateWithLifecycle()
                ReportScreen(
                    viewModel = vm,
                    user = user,
                    capturedPhotoUri = capturedPhotoUri,
                    onOpenCamera = { navController.navigate(Routes.CAMERA) }
                )
            }
            composable(Routes.CAMERA) {
                val vm: CameraViewModel = viewModel(
                    factory = SimpleViewModelFactory { CameraViewModel() }
                )
                CameraScreen(
                    viewModel = vm,
                    onClose = { navController.popBackStack() },
                    onCaptured = { uri ->
                        navController.previousBackStackEntry
                            ?.savedStateHandle
                            ?.set("photoUri", uri)
                        navController.popBackStack()
                    }
                )
            }
            composable(Routes.EDUCATION) {
                val vm: EducationViewModel = viewModel(
                    factory = SimpleViewModelFactory { EducationViewModel(container.ecoBotChat) }
                )
                EducationScreen(vm, user.language)
            }
            composable(Routes.SYNC) {
                val vm: SyncViewModel = viewModel(
                    factory = SimpleViewModelFactory {
                        SyncViewModel(container.reportRepository, container.syncOfflineReportsUseCase)
                    }
                )
                SyncScreen(vm)
            }
            composable(Routes.PROFILE) {
                val vm: ProfileViewModel = viewModel(
                    factory = SimpleViewModelFactory {
                        ProfileViewModel(
                            container.userRepository,
                            container.feedbackRepository,
                            container.authRepository
                        )
                    }
                )
                ProfileScreen(
                    viewModel = vm,
                    darkMode = darkMode,
                    onDarkModeChange = onDarkModeChange,
                    onLogout = onLogout
                )
            }
            composable(
                route = Routes.TRACKING,
                arguments = listOf(navArgument("id") { type = NavType.StringType })
            ) { entry ->
                val reportId = entry.arguments?.getString("id").orEmpty()
                val vm: TrackingViewModel = viewModel(
                    key = "tracking-$reportId",
                    factory = SimpleViewModelFactory {
                        TrackingViewModel(reportId, container.reportRepository)
                    }
                )
                TrackingScreen(
                    viewModel = vm,
                    role = user.role,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}

@Composable
private fun BottomNavigationBar(
    navController: NavHostController,
    items: List<BottomItem>,
    currentRoute: String?
) {
    NavigationBar(
        modifier = Modifier.height(80.dp),
        tonalElevation = 8.dp
    ) {
        items.forEach { item ->
            val selected = currentRoute == item.route
            NavigationBarItem(
                selected = selected,
                onClick = {
                    navController.navigate(item.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = { Icon(item.icon, contentDescription = item.label()) },
                label = { Text(item.label(), maxLines = 1) }
            )
        }
    }
}

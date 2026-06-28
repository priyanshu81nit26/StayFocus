package app.learngate.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import app.learngate.data.AccountType
import app.learngate.data.LearnGateRepository
import app.learngate.data.PrefsManager
import app.learngate.data.ProfileRole
import app.learngate.ui.screens.auth.AuthScreen
import app.learngate.ui.screens.auth.AuthViewModel
import app.learngate.ui.screens.child.ChildProfileEditScreen
import app.learngate.ui.screens.child.LeaderboardScreen
import app.learngate.ui.screens.child.RewardsShopScreen
import app.learngate.ui.screens.dashboard.DashboardScreen
import app.learngate.ui.screens.parent.ChildManageListScreen
import app.learngate.ui.screens.parent.ChildManageScreen
import app.learngate.ui.screens.parent.ParentHubScreen
import app.learngate.ui.screens.profile.FamilySetupScreen
import app.learngate.ui.screens.profile.IndividualSetupScreen
import app.learngate.ui.screens.profile.ProfileGateScreen
import app.learngate.ui.screens.profile.ProfileSelectScreen
import app.learngate.ui.screens.settings.SettingsScreen

object Routes {
    const val AUTH = "auth"
    const val FAMILY_SETUP = "family_setup"
    const val INDIVIDUAL_SETUP = "individual_setup"
    const val INDIVIDUAL_ENTRY = "individual_entry"
    const val PROFILE_SELECT = "profile_select"
    const val PROFILE_GATE = "profile_gate/{profileId}"
    const val PARENT_HUB = "parent_hub"
    const val CHILD_MANAGE_LIST = "child_manage_list"
    const val CHILD_MANAGE = "child_manage/{profileId}"
    const val DASHBOARD = "dashboard"
    const val PROFILE_EDIT = "profile_edit"
    const val SETTINGS = "settings"
    const val LEADERBOARD = "leaderboard"
    const val REWARDS_SHOP = "rewards_shop"

    fun profileGate(profileId: String) = "profile_gate/$profileId"
    fun childManage(profileId: String) = "child_manage/$profileId"
}

data class LockoutNotice(
    val appPackage: String,
    val minutes: Int
)

@Composable
fun LearnGateNavHost(
    prefs: PrefsManager,
    repo: LearnGateRepository,
    lockoutNotice: LockoutNotice? = null,
    onLockoutNoticeDismissed: () -> Unit = {}
) {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = hiltViewModel()
    val isLoggedIn by authViewModel.isLoggedIn.collectAsState()
    val isSetupDone by authViewModel.isSetupDone.collectAsState()
    val accountType by prefs.accountType.collectAsState(initial = AccountType.FAMILY)
    val authEmail by prefs.authEmail.collectAsState(initial = "")
    val dashboardLockoutNoticeApp by prefs.dashboardLockoutNoticeApp.collectAsState(initial = "")

    val defaultParentName = authEmail.substringBefore("@").ifBlank { "Father" }

    val startDest = when {
        !isLoggedIn -> Routes.AUTH
        !isSetupDone && accountType == AccountType.INDIVIDUAL -> Routes.INDIVIDUAL_SETUP
        !isSetupDone -> Routes.FAMILY_SETUP
        accountType == AccountType.INDIVIDUAL -> Routes.INDIVIDUAL_ENTRY
        else -> Routes.PROFILE_SELECT
    }

    fun nextRouteAfterAuth(): String = when {
        !isSetupDone && accountType == AccountType.INDIVIDUAL -> Routes.INDIVIDUAL_SETUP
        !isSetupDone -> Routes.FAMILY_SETUP
        accountType == AccountType.INDIVIDUAL -> Routes.INDIVIDUAL_ENTRY
        else -> Routes.PROFILE_SELECT
    }

    LaunchedEffect(isLoggedIn) {
        if (isLoggedIn) authViewModel.reconcileCurrentSession()
    }

    LaunchedEffect(isLoggedIn, isSetupDone, accountType) {
        if (!isLoggedIn) return@LaunchedEffect
        navController.navigate(nextRouteAfterAuth()) {
            popUpTo(0)
            launchSingleTop = true
        }
    }

    LaunchedEffect(lockoutNotice, isLoggedIn, isSetupDone) {
        if (lockoutNotice != null && isLoggedIn && isSetupDone) {
            navController.navigate(Routes.DASHBOARD) {
                popUpTo(0)
                launchSingleTop = true
            }
        }
    }

    LaunchedEffect(dashboardLockoutNoticeApp, isLoggedIn, isSetupDone) {
        if (dashboardLockoutNoticeApp.isNotBlank() && isLoggedIn && isSetupDone) {
            navController.navigate(Routes.DASHBOARD) {
                popUpTo(0)
                launchSingleTop = true
            }
        }
    }

    NavHost(navController = navController, startDestination = startDest) {
        composable(Routes.AUTH) {
            AuthScreen(
                onLoginSuccess = {
                    navController.navigate(nextRouteAfterAuth()) {
                        popUpTo(0)
                    }
                }
            )
        }

        composable(Routes.INDIVIDUAL_SETUP) {
            IndividualSetupScreen(
                prefs = prefs,
                defaultName = defaultParentName,
                onComplete = {
                    navController.navigate(Routes.DASHBOARD) { popUpTo(0) }
                },
                onBack = {
                    navController.navigate(Routes.AUTH) { popUpTo(0) }
                }
            )
        }

        composable(Routes.FAMILY_SETUP) {
            FamilySetupScreen(
                prefs = prefs,
                defaultParentName = defaultParentName,
                onComplete = {
                    navController.navigate(Routes.PROFILE_SELECT) { popUpTo(0) }
                },
                onBack = {
                    navController.navigate(Routes.AUTH) { popUpTo(0) }
                }
            )
        }

        composable(Routes.PROFILE_SELECT) {
            ProfileSelectScreen(
                prefs = prefs,
                onSelectProfile = { profileId ->
                    navController.navigate(Routes.profileGate(profileId))
                }
            )
        }

        composable(Routes.INDIVIDUAL_ENTRY) {
            val profiles by prefs.profiles.collectAsState(initial = emptyList())
            val selfProfile = profiles.firstOrNull { it.role == ProfileRole.PARENT } ?: profiles.firstOrNull()
            if (selfProfile == null) {
                IndividualSetupScreen(
                    prefs = prefs,
                    defaultName = defaultParentName,
                    onComplete = {
                        navController.navigate(Routes.DASHBOARD) { popUpTo(0) }
                    },
                    onBack = {
                        navController.navigate(Routes.AUTH) { popUpTo(0) }
                    }
                )
            } else {
                ProfileGateScreen(
                    prefs = prefs,
                    profileId = selfProfile.id,
                    onUnlocked = {
                        navController.navigate(Routes.DASHBOARD) {
                            popUpTo(0)
                        }
                    },
                    onBack = {
                        navController.navigate(Routes.AUTH) { popUpTo(0) }
                    }
                )
            }
        }

        composable(
            Routes.PROFILE_GATE,
            arguments = listOf(navArgument("profileId") { type = NavType.StringType })
        ) { backStackEntry ->
            val profileId = backStackEntry.arguments?.getString("profileId").orEmpty()
            ProfileGateScreen(
                prefs = prefs,
                profileId = profileId,
                onUnlocked = { role ->
                    if (role == ProfileRole.PARENT) {
                        navController.navigate(Routes.PARENT_HUB) {
                            popUpTo(Routes.PROFILE_SELECT)
                        }
                    } else {
                        navController.navigate(Routes.DASHBOARD) {
                            popUpTo(Routes.PROFILE_SELECT)
                        }
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.PARENT_HUB) {
            ParentHubScreen(
                prefs = prefs,
                onMyDashboard = { navController.navigate(Routes.DASHBOARD) },
                onManageChildren = { navController.navigate(Routes.CHILD_MANAGE_LIST) },
                onBack = {
                    navController.navigate(Routes.PROFILE_SELECT) { popUpTo(0) }
                }
            )
        }

        composable(Routes.CHILD_MANAGE_LIST) {
            ChildManageListScreen(
                prefs = prefs,
                onSelectChild = { profileId ->
                    navController.navigate(Routes.childManage(profileId))
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            Routes.CHILD_MANAGE,
            arguments = listOf(navArgument("profileId") { type = NavType.StringType })
        ) { backStackEntry ->
            val profileId = backStackEntry.arguments?.getString("profileId").orEmpty()
            ChildManageScreen(
                prefs = prefs,
                childId = profileId,
                onCustomize = { navController.navigate(Routes.SETTINGS) },
                onAnalytics = { navController.navigate(Routes.DASHBOARD) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.DASHBOARD) {
            DashboardScreen(
                lockoutNotice = lockoutNotice,
                onLockoutNoticeDismissed = onLockoutNoticeDismissed,
                onNavigateToSettings = { navController.navigate(Routes.SETTINGS) },
                onNavigateToLeaderboard = { navController.navigate(Routes.LEADERBOARD) },
                onNavigateToRewardsShop = { navController.navigate(Routes.REWARDS_SHOP) },
                onNavigateToParentDashboard = {
                    navController.navigate(
                        if (accountType == AccountType.INDIVIDUAL) Routes.INDIVIDUAL_ENTRY else Routes.PROFILE_SELECT
                    ) { popUpTo(0) }
                },
                showProfileSwitch = accountType != AccountType.INDIVIDUAL,
                onNavigateToProfileEdit = { navController.navigate(Routes.PROFILE_EDIT) }
            )
        }

        composable(Routes.PROFILE_EDIT) {
            ChildProfileEditScreen(
                prefs = prefs,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.SETTINGS) {
            SettingsScreen(
                onBack = { navController.popBackStack() },
                onLogout = {
                    navController.navigate(Routes.AUTH) { popUpTo(0) }
                }
            )
        }

        composable(Routes.LEADERBOARD) {
            LeaderboardScreen(
                prefs = prefs,
                repo = repo,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.REWARDS_SHOP) {
            RewardsShopScreen(
                prefs = prefs,
                onBack = { navController.popBackStack() }
            )
        }
    }
}

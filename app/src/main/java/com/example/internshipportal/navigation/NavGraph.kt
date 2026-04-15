package com.example.internshipportal.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.internshipportal.ui.screens.*
import com.example.internshipportal.ui.screens.admin.*

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Signup : Screen("signup")
    object Home : Screen("home")
    object JobDetail : Screen("job_detail/{jobId}") {
        fun createRoute(jobId: String) = "job_detail/$jobId"
    }
    object NotificationDetail : Screen("notif_detail/{notifId}") {
        fun createRoute(notifId: Int) = "notif_detail/$notifId"
    }
    object MyJobs : Screen("my_jobs")
    object Messages : Screen("messages")
    object Profile : Screen("profile")
    
    // Admin Screens
    object AdminDashboard : Screen("admin_dashboard")
    object AdminJobManagement : Screen("admin_job_management")
    object AdminUserManagement : Screen("admin_user_management")
    object AdminApplicationManagement : Screen("admin_application_management")
}

@Composable
fun InternHubNavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Login.route,
        enterTransition = {
            slideInHorizontally(initialOffsetX = { it }, animationSpec = tween(400)) + fadeIn(animationSpec = tween(400))
        },
        exitTransition = {
            slideOutHorizontally(targetOffsetX = { -it }, animationSpec = tween(400)) + fadeOut(animationSpec = tween(400))
        },
        popEnterTransition = {
            slideInHorizontally(initialOffsetX = { -it }, animationSpec = tween(400)) + fadeIn(animationSpec = tween(400))
        },
        popExitTransition = {
            slideOutHorizontally(targetOffsetX = { it }, animationSpec = tween(400)) + fadeOut(animationSpec = tween(400))
        }
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                onNavigateToSignup = { navController.navigate(Screen.Signup.route) },
                onLoginSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onAdminLoginSuccess = {
                    navController.navigate(Screen.AdminDashboard.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.Signup.route) {
            SignupScreen(
                onNavigateToLogin = { navController.navigate(Screen.Login.route) },
                onSignupSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.Home.route) {
            HomeScreen(
                onNavigateToJobDetail = { jobId ->
                    navController.navigate(Screen.JobDetail.createRoute(jobId))
                },
                onNavigateToNotificationDetail = { notifId ->
                    navController.navigate(Screen.NotificationDetail.createRoute(notifId))
                }
            )
        }
        composable(Screen.JobDetail.route) { backStackEntry ->
            val jobId = backStackEntry.arguments?.getString("jobId") ?: ""
            JobDetailScreen(
                jobId = jobId,
                onBack = { navController.popBackStack() },
                onApplySuccess = {
                    navController.navigate(Screen.MyJobs.route)
                }
            )
        }
        composable(Screen.NotificationDetail.route) { backStackEntry ->
            val notifIdStr = backStackEntry.arguments?.getString("notifId") ?: "0"
            val notifId = notifIdStr.toIntOrNull() ?: 0
            NotificationDetailScreen(
                notifId = notifId,
                onBack = { navController.popBackStack() }
            )
        }
        composable(Screen.MyJobs.route) {
            MyJobsScreen(
                onNavigateToJobDetail = { jobId ->
                    navController.navigate(Screen.JobDetail.createRoute(jobId))
                }
            )
        }
        composable(Screen.Messages.route) {
            MessagesScreen()
        }
        composable(Screen.Profile.route) {
            ProfileScreen(
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        // Admin Routes
        composable(Screen.AdminDashboard.route) {
            AdminDashboardScreen(
                onNavigateToJobs = { navController.navigate(Screen.AdminJobManagement.route) },
                onNavigateToUsers = { navController.navigate(Screen.AdminUserManagement.route) },
                onNavigateToApplications = { navController.navigate(Screen.AdminApplicationManagement.route) },
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.AdminJobManagement.route) {
            AdminJobManagementScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.AdminUserManagement.route) {
            AdminUserManagementScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.AdminApplicationManagement.route) {
            AdminApplicationManagementScreen(onBack = { navController.popBackStack() })
        }
    }
}

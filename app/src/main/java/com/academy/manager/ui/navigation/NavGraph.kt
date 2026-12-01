package com.academy.manager.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.NavType
import com.academy.manager.ui.screens.admission.AddAdmissionScreen
import com.academy.manager.ui.screens.attendance.AttendanceScreen
import com.academy.manager.ui.screens.dashboard.DashboardScreen
import com.academy.manager.ui.screens.duefollowup.DueFollowUpScreen
import com.academy.manager.ui.screens.login.LoginScreen
import com.academy.manager.ui.screens.payment.RecordPaymentScreen
import com.academy.manager.ui.screens.receipt.ReceiptScreen
import com.academy.manager.ui.screens.reports.ReportsScreen
import com.academy.manager.ui.screens.settings.SettingsScreen
import com.academy.manager.ui.screens.splash.SplashScreen
import com.academy.manager.ui.screens.studentdetail.StudentDetailScreen
import com.academy.manager.ui.screens.students.StudentsListScreen

@Composable
fun AcademyNavGraph(navController: NavHostController = rememberNavController()) {
    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH,
        enterTransition = NavTransitions.enter,
        exitTransition = NavTransitions.exit,
        popEnterTransition = NavTransitions.popEnter,
        popExitTransition = NavTransitions.popExit
    ) {
        composable(Routes.SPLASH) {
            SplashScreen(
                onFinishedLoggedIn = {
                    navController.navigate(Routes.DASHBOARD) { popUpTo(Routes.SPLASH) { inclusive = true } }
                },
                onFinishedLoggedOut = {
                    navController.navigate(Routes.LOGIN) { popUpTo(Routes.SPLASH) { inclusive = true } }
                }
            )
        }
        composable(Routes.LOGIN) {
            LoginScreen(onLoggedIn = {
                navController.navigate(Routes.DASHBOARD) { popUpTo(Routes.LOGIN) { inclusive = true } }
            })
        }
        composable(Routes.DASHBOARD) {
            DashboardScreen(navController = navController)
        }
        composable(Routes.STUDENTS_LIST) {
            StudentsListScreen(navController = navController)
        }
        composable(
            Routes.STUDENT_DETAIL,
            arguments = listOf(navArgument("studentId") { type = NavType.LongType })
        ) { backStackEntry ->
            val studentId = backStackEntry.arguments?.getLong("studentId") ?: 0L
            StudentDetailScreen(studentId = studentId, navController = navController)
        }
        composable(Routes.ADD_ADMISSION) {
            AddAdmissionScreen(navController = navController)
        }
        composable(
            Routes.RECORD_PAYMENT,
            arguments = listOf(navArgument("studentId") { type = NavType.LongType })
        ) { backStackEntry ->
            val studentId = backStackEntry.arguments?.getLong("studentId") ?: 0L
            RecordPaymentScreen(studentId = studentId, navController = navController)
        }
        composable(
            Routes.RECEIPT,
            arguments = listOf(navArgument("paymentId") { type = NavType.LongType })
        ) { backStackEntry ->
            val paymentId = backStackEntry.arguments?.getLong("paymentId") ?: 0L
            ReceiptScreen(paymentId = paymentId, navController = navController)
        }
        composable(Routes.ATTENDANCE) {
            AttendanceScreen(navController = navController)
        }
        composable(Routes.DUE_FOLLOW_UP) {
            DueFollowUpScreen(navController = navController)
        }
        composable(Routes.REPORTS) {
            ReportsScreen(navController = navController)
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(navController = navController)
        }
    }
}

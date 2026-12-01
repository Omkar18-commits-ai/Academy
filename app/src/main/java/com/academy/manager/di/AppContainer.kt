package com.academy.manager.di

import android.content.Context
import com.academy.manager.data.db.AppDatabase
import com.academy.manager.data.repository.AttendanceRepository
import com.academy.manager.data.repository.LedgerRepository
import com.academy.manager.data.repository.PromiseRepository
import com.academy.manager.data.repository.ReportsRepository
import com.academy.manager.data.repository.StudentRepository
import com.academy.manager.data.seed.DemoDataSeeder
import com.academy.manager.session.SessionManager
import kotlinx.coroutines.CoroutineScope

/** A hand-rolled service locator used in place of a DI framework (Hilt/Dagger), to keep the
 *  dependency graph simple, explicit and compile-risk-free for a small local-only app. Built
 *  once in [com.academy.manager.AcademyApplication] and handed to composables via
 *  [com.academy.manager.ui.LocalAppContainer]. */
class AppContainer(context: Context, applicationScope: CoroutineScope) {
    val database: AppDatabase = AppDatabase.getInstance(context, applicationScope)

    val sessionManager = SessionManager(context)

    val studentRepository = StudentRepository(database)
    val ledgerRepository = LedgerRepository(database)
    val attendanceRepository = AttendanceRepository(database)
    val promiseRepository = PromiseRepository(database)
    val reportsRepository = ReportsRepository(database, ledgerRepository)
    val demoDataSeeder = DemoDataSeeder(database)

    val appContext: Context = context.applicationContext
}

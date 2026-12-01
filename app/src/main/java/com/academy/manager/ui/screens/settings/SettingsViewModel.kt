package com.academy.manager.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.academy.manager.data.entity.AuditAction
import com.academy.manager.data.entity.AuditLog
import com.academy.manager.di.AppContainer
import com.academy.manager.session.Session
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers

class SettingsViewModel(private val container: AppContainer) : ViewModel() {

    private val _resetting = MutableStateFlow(false)
    val resetting: StateFlow<Boolean> = _resetting.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    fun clearMessage() { _message.value = null }

    fun resetDemoData(session: Session?) {
        viewModelScope.launch {
            _resetting.value = true
            container.demoDataSeeder.resetAndReseed()
            if (session != null) {
                container.database.auditLogDao().insert(
                    AuditLog(
                        studentId = null,
                        action = AuditAction.DEMO_DATA_RESET,
                        description = "Demo data wiped and re-seeded",
                        performedByUserId = session.userId,
                        performedByRole = session.role,
                        timestampEpochMillis = System.currentTimeMillis()
                    )
                )
            }
            _resetting.value = false
            _message.value = "Demo data has been reset."
        }
    }

    fun backupDatabase(outputWriter: (ByteArray) -> Unit) {
        viewModelScope.launch {
            // Flush the write-ahead log into the main .db file first, so the copy we hand off
            // reflects every committed change, not just whatever made it past the last
            // automatic checkpoint.
            _message.value = try {
                withContext(Dispatchers.IO) {
                    // PRAGMA wal_checkpoint returns a row, so it must go through query(), not execSQL().
                    container.database.openHelper.writableDatabase
                        .query("PRAGMA wal_checkpoint(FULL)").use { it.moveToFirst() }
                    val dbFile = container.appContext.getDatabasePath(com.academy.manager.data.db.AppDatabase.DATABASE_NAME)
                    if (dbFile.exists()) {
                        outputWriter(dbFile.readBytes())
                        "Backup saved."
                    } else {
                        "Database file not found yet — try again after the app has loaded data."
                    }
                }
            } catch (e: Exception) {
                "Backup failed: ${e.message}"
            }
        }
    }
}

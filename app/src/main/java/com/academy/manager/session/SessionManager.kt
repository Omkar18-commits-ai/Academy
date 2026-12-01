package com.academy.manager.session

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.academy.manager.data.entity.UserRole
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore by preferencesDataStore(name = "session")

data class Session(val userId: Long, val displayName: String, val role: UserRole)

/** Persists "who is currently logged in" across process death using DataStore — there is no
 *  real authentication, just a remembered choice of demo user. */
class SessionManager(private val context: Context) {

    private object Keys {
        val USER_ID = longPreferencesKey("user_id")
        val DISPLAY_NAME = stringPreferencesKey("display_name")
        val ROLE = stringPreferencesKey("role")
    }

    val session: Flow<Session?> = context.sessionDataStore.data.map { prefs ->
        val id = prefs[Keys.USER_ID]
        val name = prefs[Keys.DISPLAY_NAME]
        val roleName = prefs[Keys.ROLE]
        if (id != null && name != null && roleName != null) {
            Session(id, name, UserRole.valueOf(roleName))
        } else null
    }

    suspend fun logIn(userId: Long, displayName: String, role: UserRole) {
        context.sessionDataStore.edit { prefs ->
            prefs[Keys.USER_ID] = userId
            prefs[Keys.DISPLAY_NAME] = displayName
            prefs[Keys.ROLE] = role.name
        }
    }

    suspend fun logOut() {
        context.sessionDataStore.edit { it.clear() }
    }
}

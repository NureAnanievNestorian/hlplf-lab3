package com.nestorian87.hlplf_lab3.data

import android.content.Context
import com.nestorian87.hlplf_lab3.data.model.Session
import androidx.core.content.edit

class SessionStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getSession(): Session? {
        val token = prefs.getString(KEY_TOKEN, null) ?: return null
        val username = prefs.getString(KEY_USERNAME, null) ?: return null
        val role = prefs.getString(KEY_ROLE, null) ?: return null
        return Session(token = token, username = username, role = role)
    }

    fun save(session: Session) {
        prefs.edit {
            putString(KEY_TOKEN, session.token)
                .putString(KEY_USERNAME, session.username)
                .putString(KEY_ROLE, session.role)
        }
    }

    fun clear() {
        prefs.edit {
            remove(KEY_TOKEN)
                .remove(KEY_USERNAME)
                .remove(KEY_ROLE)
        }
    }

    private companion object {
        const val PREFS_NAME = "blog_session"
        const val KEY_TOKEN = "token"
        const val KEY_USERNAME = "username"
        const val KEY_ROLE = "role"
    }
}

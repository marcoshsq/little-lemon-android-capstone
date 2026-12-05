package com.littlelemon.menu.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class UserProfile(val firstName: String, val lastName: String, val email: String)

class UserPreferences(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences(
        "little_lemon_user", Context.MODE_PRIVATE
    )

    fun readProfile(): UserProfile? {
        if (!preferences.getBoolean(REGISTERED, false)) return null
        val firstName = preferences.getString(FIRST_NAME, "").orEmpty()
        val lastName = preferences.getString(LAST_NAME, "").orEmpty()
        val email = preferences.getString(EMAIL, "").orEmpty()
        return if (firstName.isNotBlank() && lastName.isNotBlank() && email.isNotBlank())
            UserProfile(firstName, lastName, email) else null
    }

    suspend fun register(profile: UserProfile): Boolean = withContext(Dispatchers.IO) {
        preferences.edit()
            .putString(FIRST_NAME, profile.firstName.trim())
            .putString(LAST_NAME, profile.lastName.trim())
            .putString(EMAIL, profile.email.trim())
            .putBoolean(REGISTERED, true)
            .commit()
    }

    suspend fun logOut(): Boolean = withContext(Dispatchers.IO) {
        // Clear only the private profile preferences, retaining the menu database.
        preferences.edit().clear().commit()
    }

    companion object {
        private const val REGISTERED = "registered"
        private const val FIRST_NAME = "first_name"
        private const val LAST_NAME = "last_name"
        private const val EMAIL = "email"
    }
}

package com.ali.invertermonitor

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

/** Login details kept encrypted on the phone only. The plain password is never stored. */
class Session(context: Context) {
    private val prefs: SharedPreferences = EncryptedSharedPreferences.create(
        context,
        "session",
        MasterKey.Builder(context).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build(),
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
    )

    var username: String
        get() = prefs.getString("username", "") ?: ""
        set(v) = prefs.edit().putString("username", v).apply()
    var passwordMd5: String
        get() = prefs.getString("passwordMd5", "") ?: ""
        set(v) = prefs.edit().putString("passwordMd5", v).apply()
    var token: String
        get() = prefs.getString("token", "") ?: ""
        set(v) = prefs.edit().putString("token", v).apply()
    var vrtKey: String
        get() = prefs.getString("vrtKey", "") ?: ""
        set(v) = prefs.edit().putString("vrtKey", v).apply()
    var deviceSn: String
        get() = prefs.getString("deviceSn", "") ?: ""
        set(v) = prefs.edit().putString("deviceSn", v).apply()

    val isLoggedIn: Boolean get() = token.isNotEmpty() && passwordMd5.isNotEmpty()

    fun clear() = prefs.edit().clear().apply()
}

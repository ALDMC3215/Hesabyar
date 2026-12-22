package com.example.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class UserPreferences(
  val monthlyBudgetToman: Long = SeedData.DEFAULT_MONTHLY_BUDGET_TOMAN,
  val autoRialToToman: Boolean = true,
  val driveConnected: Boolean = false,
  val lastDriveFileName: String = "",
  val lastDriveUploadMillis: Long = 0L
)

class SettingsRepository(context: Context) {
  private val prefs: SharedPreferences = context.applicationContext
    .getSharedPreferences("hesabyar_prefs", Context.MODE_PRIVATE)

  private val _preferences = MutableStateFlow(readCurrent())
  val preferences: StateFlow<UserPreferences> = _preferences.asStateFlow()

  private fun readCurrent(): UserPreferences = UserPreferences(
    monthlyBudgetToman = prefs.getLong(KEY_BUDGET, SeedData.DEFAULT_MONTHLY_BUDGET_TOMAN).coerceAtLeast(100_000L),
    autoRialToToman = prefs.getBoolean(KEY_AUTO_RIAL, true),
    driveConnected = prefs.getBoolean(KEY_DRIVE_CONNECTED, false),
    lastDriveFileName = prefs.getString(KEY_DRIVE_LAST_FILE, "").orEmpty(),
    lastDriveUploadMillis = prefs.getLong(KEY_DRIVE_LAST_TIME, 0L)
  )

  fun setMonthlyBudget(amountToman: Long) {
    val safe = amountToman.coerceAtLeast(100_000L)
    prefs.edit().putLong(KEY_BUDGET, safe).apply()
    _preferences.value = _preferences.value.copy(monthlyBudgetToman = safe)
  }

  fun setAutoRialToToman(enabled: Boolean) {
    prefs.edit().putBoolean(KEY_AUTO_RIAL, enabled).apply()
    _preferences.value = _preferences.value.copy(autoRialToToman = enabled)
  }

  fun setDriveConnected(connected: Boolean) {
    prefs.edit().putBoolean(KEY_DRIVE_CONNECTED, connected).apply()
    _preferences.value = _preferences.value.copy(
      driveConnected = connected,
      lastDriveFileName = if (connected) _preferences.value.lastDriveFileName else "",
      lastDriveUploadMillis = if (connected) _preferences.value.lastDriveUploadMillis else 0L
    )
    if (!connected) {
      prefs.edit().remove(KEY_DRIVE_LAST_FILE).remove(KEY_DRIVE_LAST_TIME).apply()
    }
  }

  fun recordDriveUpload(fileName: String, uploadedAtMillis: Long) {
    prefs.edit()
      .putBoolean(KEY_DRIVE_CONNECTED, true)
      .putString(KEY_DRIVE_LAST_FILE, fileName)
      .putLong(KEY_DRIVE_LAST_TIME, uploadedAtMillis)
      .apply()
    _preferences.value = _preferences.value.copy(
      driveConnected = true,
      lastDriveFileName = fileName,
      lastDriveUploadMillis = uploadedAtMillis
    )
  }

  fun hasSeeded(): Boolean = prefs.getBoolean(KEY_HAS_SEEDED, false)

  fun markSeeded() {
    prefs.edit().putBoolean(KEY_HAS_SEEDED, true).apply()
  }

  companion object {
    private const val KEY_BUDGET = "monthly_budget_toman"
    private const val KEY_AUTO_RIAL = "auto_rial_to_toman"
    private const val KEY_DRIVE_CONNECTED = "drive_connected"
    private const val KEY_DRIVE_LAST_FILE = "drive_last_file_name"
    private const val KEY_DRIVE_LAST_TIME = "drive_last_upload_millis"
    private const val KEY_HAS_SEEDED = "has_seeded_demo_fa_v3"
  }
}

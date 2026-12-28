package com.example.percept.repository

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import com.example.percept.model.AuthUser
import com.example.percept.model.DisplayThemeMode
import com.example.percept.model.ExperimentDifficulty
import com.example.percept.model.ExperimentResult
import com.example.percept.model.ModuleType
import com.example.percept.model.TrialBreakdownItem
import com.example.percept.model.UserProfile
import com.example.percept.model.UserSettings
import org.json.JSONArray
import org.json.JSONObject

data class StoredAuthAccount(
    val user: AuthUser,
    val passwordHash: String
)

class LocalStorageStore(context: Context? = null) {

    private val prefs: SharedPreferences? = context?.applicationContext?.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    fun saveProfile(profile: UserProfile) {
        val p = prefs ?: return
        val obj = JSONObject().apply {
            put("uid", profile.uid)
            put("fullName", profile.fullName)
            put("email", profile.email)
            put("cohort", profile.cohort)
            put("researchTag", profile.researchTag)
            put("isVerified", profile.isVerified)
        }
        p.edit { putString(KEY_PROFILE, obj.toString()) }
    }

    fun loadProfile(): UserProfile? {
        val raw = prefs?.getString(KEY_PROFILE, null) ?: return null
        return runCatching {
            val obj = JSONObject(raw)
            UserProfile(
                uid = obj.optString("uid", ""),
                fullName = obj.optString("fullName", "Alex Chen"),
                email = obj.optString("email", "alex.chen@student.university.edu"),
                cohort = obj.optString("cohort", "Undergraduate Computing • Class of 2026"),
                researchTag = obj.optString("researchTag", "Cognitive Neuroscience Lab"),
                isVerified = obj.optBoolean("isVerified", true)
            )
        }.getOrNull()
    }

    fun saveSettings(settings: UserSettings) {
        val p = prefs ?: return
        val obj = JSONObject().apply {
            put("soundAndHapticFeedback", settings.soundAndHapticFeedback)
            put("sessionReminders", settings.sessionReminders)
            put("displayMode", settings.displayMode.name)
            put("autoSyncTelemetry", settings.autoSyncTelemetry)
        }
        p.edit { putString(KEY_SETTINGS, obj.toString()) }
    }

    fun loadSettings(): UserSettings? {
        val raw = prefs?.getString(KEY_SETTINGS, null) ?: return null
        return runCatching {
            val obj = JSONObject(raw)
            val modeName = obj.optString("displayMode", DisplayThemeMode.OLED_DARK.name)
            val mode = DisplayThemeMode.entries.firstOrNull { it.name == modeName }
                ?: DisplayThemeMode.OLED_DARK
            UserSettings(
                soundAndHapticFeedback = obj.optBoolean("soundAndHapticFeedback", true),
                sessionReminders = obj.optBoolean("sessionReminders", true),
                displayMode = mode,
                autoSyncTelemetry = obj.optBoolean("autoSyncTelemetry", true)
            )
        }.getOrNull()
    }

    fun saveResults(results: List<ExperimentResult>): Boolean {
        val p = prefs ?: return true
        return runCatching {
            val array = JSONArray()
            results.forEach { result ->
                val trialsArray = JSONArray()
                result.trialBreakdown.forEach { item ->
                    trialsArray.put(
                        JSONObject().apply {
                            put("label", item.label)
                            put("valueLabel", item.valueLabel)
                            put("fraction", item.fraction.toDouble())
                            put("isBest", item.isBest)
                            put("isValid", item.isValid)
                        }
                    )
                }
                array.put(
                    JSONObject().apply {
                        put("id", result.id)
                        put("moduleType", result.moduleType.name)
                        put("difficulty", result.difficulty.name)
                        put("timestampMillis", result.timestampMillis)
                        put("score", result.score)
                        put("accuracyPercent", result.accuracyPercent)
                        put("durationSeconds", result.durationSeconds)
                        result.avgLatencyMs?.let { put("avgLatencyMs", it) }
                        result.fastestLatencyMs?.let { put("fastestLatencyMs", it) }
                        result.correctItems?.let { put("correctItems", it) }
                        result.totalItems?.let { put("totalItems", it) }
                        put("summaryMetricLabel", result.summaryMetricLabel)
                        put("efficacyBadge", result.efficacyBadge)
                        put("feedbackMessage", result.feedbackMessage)
                        put("scoreExplanation", result.scoreExplanation)
                        put("trialBreakdown", trialsArray)
                    }
                )
            }
            p.edit().putString(KEY_RESULTS, array.toString()).commit()
        }.getOrDefault(false)
    }

    fun loadResults(): List<ExperimentResult> {
        val raw = prefs?.getString(KEY_RESULTS, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val module = ModuleType.valueOf(obj.getString("moduleType"))
                    val difficulty = ExperimentDifficulty.entries.firstOrNull {
                        it.name == obj.optString("difficulty", ExperimentDifficulty.STANDARD.name)
                    } ?: ExperimentDifficulty.STANDARD

                    val trialsJson = obj.optJSONArray("trialBreakdown") ?: JSONArray()
                    val trials = buildList {
                        for (j in 0 until trialsJson.length()) {
                            val t = trialsJson.getJSONObject(j)
                            add(
                                TrialBreakdownItem(
                                    label = t.getString("label"),
                                    valueLabel = t.getString("valueLabel"),
                                    fraction = t.getDouble("fraction").toFloat(),
                                    isBest = t.optBoolean("isBest", false),
                                    isValid = t.optBoolean("isValid", true)
                                )
                            )
                        }
                    }

                    add(
                        ExperimentResult(
                            id = obj.getString("id"),
                            moduleType = module,
                            difficulty = difficulty,
                            timestampMillis = obj.getLong("timestampMillis"),
                            score = obj.getInt("score"),
                            accuracyPercent = obj.getDouble("accuracyPercent"),
                            durationSeconds = obj.getDouble("durationSeconds"),
                            avgLatencyMs = if (obj.has("avgLatencyMs")) obj.getInt("avgLatencyMs") else null,
                            fastestLatencyMs = if (obj.has("fastestLatencyMs")) obj.getInt("fastestLatencyMs") else null,
                            correctItems = if (obj.has("correctItems")) obj.getInt("correctItems") else null,
                            totalItems = if (obj.has("totalItems")) obj.getInt("totalItems") else null,
                            summaryMetricLabel = obj.getString("summaryMetricLabel"),
                            efficacyBadge = obj.getString("efficacyBadge"),
                            feedbackMessage = obj.getString("feedbackMessage"),
                            scoreExplanation = obj.getString("scoreExplanation"),
                            trialBreakdown = trials
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun saveCurrentSessionUser(user: AuthUser?) {
        val p = prefs ?: return
        if (user == null) {
            p.edit { remove(KEY_SESSION_USER) }
        } else {
            val obj = JSONObject().apply {
                put("uid", user.uid)
                put("fullName", user.fullName)
                put("email", user.email)
                put("cohort", user.cohort)
            }
            p.edit { putString(KEY_SESSION_USER, obj.toString()) }
        }
    }

    fun loadCurrentSessionUser(): AuthUser? {
        val raw = prefs?.getString(KEY_SESSION_USER, null) ?: return null
        return runCatching {
            val obj = JSONObject(raw)
            AuthUser(
                uid = obj.getString("uid"),
                fullName = obj.getString("fullName"),
                email = obj.getString("email"),
                cohort = obj.getString("cohort")
            )
        }.getOrNull()
    }

    fun saveAccounts(accounts: Map<String, StoredAuthAccount>) {
        val p = prefs ?: return
        val array = JSONArray()
        accounts.forEach { (emailKey, stored) ->
            array.put(
                JSONObject().apply {
                    put("emailKey", emailKey)
                    put("uid", stored.user.uid)
                    put("fullName", stored.user.fullName)
                    put("email", stored.user.email)
                    put("cohort", stored.user.cohort)
                    put("passwordHash", stored.passwordHash)
                }
            )
        }
        p.edit { putString(KEY_ACCOUNTS, array.toString()) }
    }

    fun loadAccounts(): Map<String, StoredAuthAccount> {
        val raw = prefs?.getString(KEY_ACCOUNTS, null) ?: return emptyMap()
        return runCatching {
            val array = JSONArray(raw)
            buildMap {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val emailKey = obj.getString("emailKey")
                    put(
                        emailKey,
                        StoredAuthAccount(
                            user = AuthUser(
                                uid = obj.getString("uid"),
                                fullName = obj.getString("fullName"),
                                email = obj.getString("email"),
                                cohort = obj.getString("cohort")
                            ),
                            passwordHash = obj.getString("passwordHash")
                        )
                    )
                }
            }
        }.getOrDefault(emptyMap())
    }

    companion object {
        private const val PREFS_NAME = "percept_local_store"
        private const val KEY_PROFILE = "user_profile"
        private const val KEY_SETTINGS = "user_settings"
        private const val KEY_RESULTS = "experiment_results"
        private const val KEY_SESSION_USER = "session_user"
        private const val KEY_ACCOUNTS = "auth_accounts"
    }
}

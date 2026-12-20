package com.example

import android.annotation.SuppressLint
import android.content.Context
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

sealed interface FirebaseInitState {
    data class Ready(
        val app: FirebaseApp,
        val projectId: String?,
        val hasWebClientId: Boolean
    ) : FirebaseInitState

    data class Unavailable(
        val reason: String,
        val packageName: String,
        val missingResources: List<String>,
        val technicalDetails: String? = null
    ) : FirebaseInitState
}

object FirebaseBootstrap {
    private const val TAG = "ZikuFirebaseStartup"

    private val requiredCoreResourceKeys = listOf(
        "google_app_id",
        "google_api_key",
        "project_id"
    )

    private val diagnosticResourceKeys = listOf(
        "google_app_id",
        "google_api_key",
        "project_id",
        "default_web_client_id",
        "firestore_database_id"
    )

    @SuppressLint("DiscouragedApi")
    fun readStringResource(context: Context, key: String): String? {
        return runCatching {
            val resId = context.resources.getIdentifier(key, "string", context.packageName)
            if (resId == 0) null
            else context.getString(resId).trim().takeIf { it.isNotEmpty() }
        }.getOrNull()
    }

    fun findMissingResources(
        context: Context,
        keys: List<String> = diagnosticResourceKeys
    ): List<String> = keys.filter { readStringResource(context, it) == null }

    fun validateStartupResources(
        availableResources: Map<String, String?>
    ): List<String> = requiredCoreResourceKeys.filter { key ->
        availableResources[key]?.trim().isNullOrEmpty()
    }

    fun isFirebaseReady(context: Context? = null): Boolean {
        return runCatching {
            val hasDefaultApp = if (context != null) {
                FirebaseApp.getApps(context.applicationContext ?: context)
                    .any { it.name == FirebaseApp.DEFAULT_APP_NAME }
            } else {
                true
            }
            if (!hasDefaultApp) return false
            val defaultApp = FirebaseApp.getInstance()
            defaultApp.options.applicationId.isNotBlank() &&
                defaultApp.options.apiKey.isNotBlank()
        }.getOrDefault(false)
    }

    fun initializeSafely(context: Context): FirebaseInitState {
        val appContext = context.applicationContext ?: context
        val packageName = appContext.packageName
        val missingCore = findMissingResources(appContext, requiredCoreResourceKeys)
        val missingAll = findMissingResources(appContext, diagnosticResourceKeys)

        return try {
            var defaultApp = FirebaseApp.getApps(appContext)
                .firstOrNull { it.name == FirebaseApp.DEFAULT_APP_NAME }

            if (defaultApp == null) {
                val options = runCatching { FirebaseOptions.fromResource(appContext) }.getOrNull()
                if (options == null || missingCore.isNotEmpty()) {
                    val reason =
                        "Firebase configuration (google-services.json) is missing or incomplete for package $packageName."
                    val details = buildString {
                        append("FirebaseOptions.fromResource() returned null.")
                        if (missingCore.isNotEmpty()) {
                            append(" Missing core resources: ${missingCore.joinToString(", ")}.")
                        }
                    }
                    Log.e(TAG, "$reason $details")
                    return FirebaseInitState.Unavailable(
                        reason = reason,
                        packageName = packageName,
                        missingResources = missingAll.ifEmpty { requiredCoreResourceKeys },
                        technicalDetails = details
                    )
                }

                defaultApp = FirebaseApp.initializeApp(appContext)
                    ?: FirebaseApp.getApps(appContext)
                        .firstOrNull { it.name == FirebaseApp.DEFAULT_APP_NAME }
            }

            if (defaultApp == null) {
                val reason = "FirebaseApp.initializeApp(context) did not produce a default FirebaseApp."
                Log.e(TAG, "$reason Package=$packageName, missingResources=${missingAll.joinToString()}")
                return FirebaseInitState.Unavailable(
                    reason = reason,
                    packageName = packageName,
                    missingResources = missingAll,
                    technicalDetails = "Default FirebaseApp instance remained uninitialized."
                )
            }

            val options = defaultApp.options
            if (options.applicationId.isBlank() || options.apiKey.isBlank()) {
                val reason = "Firebase configuration contains blank applicationId or apiKey."
                Log.e(TAG, "$reason Package=$packageName")
                return FirebaseInitState.Unavailable(
                    reason = reason,
                    packageName = packageName,
                    missingResources = missingAll,
                    technicalDetails = "Invalid FirebaseOptions on initialized FirebaseApp."
                )
            }

            // Confirm FirebaseApp.getInstance() and FirebaseAuth resolve cleanly only AFTER FirebaseApp succeeded.
            val confirmedDefault = FirebaseApp.getInstance()
            FirebaseAuth.getInstance(confirmedDefault)
            Firebase.auth

            val hasWebClientId = readStringResource(appContext, "default_web_client_id") != null
            if (!hasWebClientId) {
                Log.w(
                    TAG,
                    "FirebaseApp initialized for project=${options.projectId}, but default_web_client_id is missing; Google Sign-In will prompt for OAuth config."
                )
            } else {
                Log.i(
                    TAG,
                    "Firebase initialized safely for package=$packageName, projectId=${options.projectId}"
                )
            }

            FirebaseInitState.Ready(
                app = confirmedDefault,
                projectId = options.projectId,
                hasWebClientId = hasWebClientId
            )
        } catch (t: Throwable) {
            val reason = "Unable to initialize Firebase safely at startup."
            Log.e(TAG, "$reason Package=$packageName, missingResources=${missingAll.joinToString()}", t)
            FirebaseInitState.Unavailable(
                reason = reason,
                packageName = packageName,
                missingResources = missingAll,
                technicalDetails = t.localizedMessage ?: t::class.java.simpleName
            )
        }
    }
}

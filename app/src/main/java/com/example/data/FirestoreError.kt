package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import org.json.JSONArray
import org.json.JSONObject

enum class OperationType(val value: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write"),
}

fun handleFirestoreError(
    exception: Throwable,
    operationType: OperationType,
    path: String?
): String {
    val causes = generateSequence(exception) { it.cause }
    val rootError = causes.firstOrNull { it is FirebaseFirestoreException }
        ?: causes.firstOrNull { it !is CancellationException }
        ?: exception

    val currentUser = try {
        Firebase.auth.currentUser
    } catch (_: Exception) {
        null
    }

    val safeErrorMessage = com.example.security.SafeDataSanitizer.redactSensitiveText(
        rootError.message ?: rootError.javaClass.simpleName
    ).take(200)

    val authInfoJson = JSONObject().apply {
        put("signedIn", currentUser != null)
        put("emailVerified", currentUser?.isEmailVerified ?: false)
        put("providerCount", currentUser?.providerData?.size ?: 0)
        put("email", com.example.security.SafeDataSanitizer.maskEmail(currentUser?.email))
    }

    val errorInfoJson = JSONObject().apply {
        put("error", safeErrorMessage)
        put("operationType", operationType.value)
        put("path", path?.take(120))
        put("authInfo", authInfoJson)
    }

    val jsonString = errorInfoJson.toString()
    if (com.example.BuildConfig.DEBUG) {
        Log.e("FirestoreError", "Firestore Error: $jsonString")
    }
    return jsonString
}

fun friendlyFirestoreMessage(error: Throwable, fallback: String): String {
    val firestoreError = generateSequence(error) { it.cause }
        .filterIsInstance<FirebaseFirestoreException>()
        .firstOrNull()
    val raw = firestoreError?.message ?: error.message
    return when {
        firestoreError?.code == FirebaseFirestoreException.Code.PERMISSION_DENIED ->
            "Action not permitted. Please check your session and try again."
        firestoreError?.code == FirebaseFirestoreException.Code.UNAVAILABLE ->
            "Network unavailable. Changes will sync when reconnected."
        raw?.contains("Quota exceeded", ignoreCase = true) == true ->
            "Daily database quota reached. Please try again tomorrow."
        else -> raw?.takeIf { it.isNotBlank() } ?: fallback
    }
}

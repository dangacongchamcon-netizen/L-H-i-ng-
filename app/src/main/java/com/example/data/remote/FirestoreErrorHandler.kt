package com.example.data.remote

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import org.json.JSONArray
import org.json.JSONObject

enum class OperationType {
    CREATE,
    UPDATE,
    DELETE,
    LIST,
    GET,
    WRITE
}

object FirestoreErrorHandler {
    fun handleFirestoreError(
        error: Exception,
        operationType: OperationType,
        path: String?
    ) {
        val currentUser = runCatching { Firebase.auth.currentUser }.getOrNull()
        val providers = JSONArray().apply {
            currentUser?.providerData?.forEach { profile ->
                put(
                    JSONObject().apply {
                        put("providerId", profile.providerId)
                        put("displayName", profile.displayName ?: JSONObject.NULL)
                        put("email", profile.email ?: JSONObject.NULL)
                        put("photoUrl", profile.photoUrl?.toString() ?: JSONObject.NULL)
                    }
                )
            }
        }

        val authInfo = JSONObject().apply {
            put("userId", currentUser?.uid ?: JSONObject.NULL)
            put("email", currentUser?.email ?: JSONObject.NULL)
            put("emailVerified", currentUser?.isEmailVerified ?: false)
            put("isAnonymous", currentUser?.isAnonymous ?: false)
            put("tenantId", currentUser?.tenantId ?: JSONObject.NULL)
            put("providerInfo", providers)
        }

        val payload = JSONObject().apply {
            put("error", error.message ?: error::class.java.simpleName)
            put("operationType", operationType.name.lowercase())
            put("path", path ?: JSONObject.NULL)
            put("authInfo", authInfo)
        }

        Log.e("FirestoreError", "Firestore Error: $payload", error)
    }
}

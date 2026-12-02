package com.example.data.remote

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.util.UUID
import kotlin.math.max

class PersonalTemplateRepository(private val db: FirebaseFirestore) {

    fun observeUserProfile(userId: String): Flow<UserProfileDoc?> =
        db.collection("users")
            .document(userId)
            .snapshots()
            .map { snapshot ->
                if (!snapshot.exists()) null
                else snapshot.toObject(
                    UserProfileDoc::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .catch { err ->
                if (err is Exception) {
                    FirestoreErrorHandler.handleFirestoreError(
                        err,
                        OperationType.GET,
                        "users/$userId"
                    )
                }
                emit(null)
            }

    suspend fun ensureUserProfile(
        uid: String,
        displayName: String,
        email: String,
        photoUrl: String?,
        studioBrandName: String
    ): Result<Unit> {
        val path = "users/$uid"
        return try {
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val doc = UserProfileDoc(
                    uid = uid,
                    displayName = displayName,
                    email = email,
                    photoUrl = photoUrl,
                    studioBrandName = studioBrandName
                )
                docRef.set(doc.toCreateMap()).await()
            } else {
                val updates = buildMap<String, Any> {
                    put("displayName", displayName.take(80).ifBlank { "Studio User" })
                    put("email", email.take(120))
                    if (!photoUrl.isNullOrBlank()) {
                        put("photoUrl", photoUrl.take(500))
                    }
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                docRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateStudioBrandInCloud(uid: String, brandName: String): Result<Unit> {
        val path = "users/$uid"
        return try {
            db.collection("users").document(uid).update(
                mapOf(
                    "studioBrandName" to brandName.trim().take(60).ifBlank { "Locket beta" },
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observePersonalTemplates(userId: String): Flow<List<PersonalTemplateDoc>> =
        db.collection("users")
            .document(userId)
            .collection("personal_templates")
            .orderBy("updatedAt", Query.Direction.DESCENDING)
            .snapshots()
            .map { querySnapshot ->
                querySnapshot.documents.mapNotNull { doc ->
                    doc.toObject(
                        PersonalTemplateDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
            }
            .catch { err ->
                if (err is Exception) {
                    FirestoreErrorHandler.handleFirestoreError(
                        err,
                        OperationType.LIST,
                        "users/$userId/personal_templates"
                    )
                }
                emit(emptyList())
            }

    suspend fun uploadPersonalTemplate(
        userId: String,
        template: PersonalTemplateDoc
    ): Result<String> {
        val docId = template.id.takeIf { it.isNotBlank() && !it.contains('/') && !it.contains('.') }
            ?: "tpl_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        val path = "users/$userId/personal_templates/$docId"
        return try {
            val cleanTemplate = template.copy(id = docId, userId = userId)
            val docRef = db.collection("users")
                .document(userId)
                .collection("personal_templates")
                .document(docId)
            docRef.set(cleanTemplate.toCreateMap()).await()
            Result.success(docId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updatePersonalTemplate(
        userId: String,
        template: PersonalTemplateDoc
    ): Result<Unit> {
        if (template.id.isBlank()) {
            return Result.failure(IllegalArgumentException("Template ID cannot be empty"))
        }
        val path = "users/$userId/personal_templates/${template.id}"
        return try {
            db.collection("users")
                .document(userId)
                .collection("personal_templates")
                .document(template.id)
                .update(template.toUpdateMap())
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deletePersonalTemplate(userId: String, templateId: String): Result<Unit> {
        val path = "users/$userId/personal_templates/$templateId"
        return try {
            db.collection("users")
                .document(userId)
                .collection("personal_templates")
                .document(templateId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    companion object {
        suspend fun encodeUriToSafeBase64(context: Context, uri: Uri): String? =
            withContext(Dispatchers.IO) {
                try {
                    val rawBytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                        ?: return@withContext null
                    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, bounds)
                    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@withContext null
                    if (rawBytes.size <= 175_000) {
                        return@withContext Base64.encodeToString(rawBytes, Base64.NO_WRAP)
                    }

                    val maxDim = 640
                    var sample = 1
                    while (max(bounds.outWidth, bounds.outHeight) / sample > maxDim * 2) {
                        sample *= 2
                    }
                    val opts = BitmapFactory.Options().apply { inSampleSize = sample }
                    val decoded = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, opts)
                        ?: return@withContext null

                    val longEdge = max(decoded.width, decoded.height).coerceAtLeast(1)
                    val scale = if (longEdge > maxDim) maxDim.toFloat() / longEdge else 1f
                    val scaled = if (scale < 1f) {
                        Bitmap.createScaledBitmap(
                            decoded,
                            (decoded.width * scale).toInt().coerceAtLeast(1),
                            (decoded.height * scale).toInt().coerceAtLeast(1),
                            true
                        ).also { if (it !== decoded) decoded.recycle() }
                    } else {
                        decoded
                    }

                    val preserveAlpha = com.example.engine.FrameCanvasRenderer.hasRealTransparency(scaled)
                    var quality = 84
                    var compressedBytes: ByteArray
                    if (preserveAlpha) {
                        var currentBmp = scaled
                        var edge = max(currentBmp.width, currentBmp.height)
                        while (true) {
                            val out = ByteArrayOutputStream()
                            val fmt = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
                                Bitmap.CompressFormat.WEBP_LOSSY
                            } else {
                                @Suppress("DEPRECATION")
                                Bitmap.CompressFormat.WEBP
                            }
                            currentBmp.compress(fmt, quality, out)
                            compressedBytes = out.toByteArray()
                            if (compressedBytes.size <= 165_000) break
                            if (quality > 48) {
                                quality -= 14
                            } else if (edge > 140) {
                                edge = (edge * 0.75f).toInt().coerceAtLeast(128)
                                val nextW = (currentBmp.width * 0.75f).toInt().coerceAtLeast(1)
                                val nextH = (currentBmp.height * 0.75f).toInt().coerceAtLeast(1)
                                val resized = Bitmap.createScaledBitmap(currentBmp, nextW, nextH, true)
                                if (currentBmp !== resized) currentBmp.recycle()
                                currentBmp = resized
                            } else {
                                break
                            }
                        }
                        if (currentBmp !== scaled) currentBmp.recycle() else scaled.recycle()
                    } else {
                        do {
                            val out = ByteArrayOutputStream()
                            scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
                            compressedBytes = out.toByteArray()
                            quality -= 12
                        } while (compressedBytes.size > 160_000 && quality >= 28)
                        scaled.recycle()
                    }
                    if (compressedBytes.size > 175_000) return@withContext null
                    Base64.encodeToString(compressedBytes, Base64.NO_WRAP)
                } catch (_: Exception) {
                    null
                }
            }
    }
}

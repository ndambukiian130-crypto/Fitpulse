package com.example.data.remote

import android.content.Context
import androidx.annotation.Keep
import com.example.data.model.FitnessLevel
import com.example.data.model.WeightUnit
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

@Keep
@IgnoreExtraProperties
data class FirestoreUserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val currentWeightKg: Double = 74.0,
    val goalWeightKg: Double = 66.0,
    val weightUnit: String = WeightUnit.KG.name,
    val fitnessLevel: String = FitnessLevel.BEGINNER.name,
    val safetyAccepted: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun parsedWeightUnit(): WeightUnit =
        enumValues<WeightUnit>().firstOrNull { it.name == weightUnit } ?: WeightUnit.KG

    fun parsedFitnessLevel(): FitnessLevel =
        enumValues<FitnessLevel>().firstOrNull { it.name == fitnessLevel } ?: FitnessLevel.BEGINNER
}

class UserProfileRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    constructor(context: Context) : this(
        run {
            val dbId = try {
                val resId = context.applicationContext.resources.getIdentifier(
                    "firestore_database_id",
                    "string",
                    context.applicationContext.packageName,
                )
                if (resId != 0) context.applicationContext.getString(resId) else null
            } catch (_: Exception) {
                null
            }
            if (!dbId.isNullOrBlank()) {
                FirebaseFirestore.getInstance(dbId)
            } else {
                FirebaseFirestore.getInstance()
            }
        }
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in before accessing Firestore.")

    fun observeProfile(userId: String): Flow<FirestoreUserProfile?> = flow {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank() || uid != userId) {
            emit(null)
            return@flow
        }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObject(
                        FirestoreUserProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveProfile(
        displayName: String,
        email: String?,
        currentWeightKg: Float,
        goalWeightKg: Float,
        weightUnit: WeightUnit,
        fitnessLevel: FitnessLevel,
        safetyAccepted: Boolean,
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path

            val safeName = displayName.trim().ifBlank { "Athlete" }.take(80)
            val safeCurrentKg = currentWeightKg.toDouble().coerceIn(25.0, 300.0)
            val safeGoalKg = goalWeightKg.toDouble().coerceIn(25.0, 300.0)
            val safeEmail = email?.trim()?.take(254)?.takeIf { it.isNotEmpty() }

            val existing = docRef.get().await()
            if (existing.exists()) {
                val updates = mutableMapOf<String, Any>(
                    "displayName" to safeName,
                    "currentWeightKg" to safeCurrentKg,
                    "goalWeightKg" to safeGoalKg,
                    "weightUnit" to weightUnit.name,
                    "fitnessLevel" to fitnessLevel.name,
                    "safetyAccepted" to safetyAccepted,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                if (safeEmail != null) {
                    updates["email"] = safeEmail
                }
                docRef.update(updates).await()
            } else {
                val payload = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "displayName" to safeName,
                    "currentWeightKg" to safeCurrentKg,
                    "goalWeightKg" to safeGoalKg,
                    "weightUnit" to weightUnit.name,
                    "fitnessLevel" to fitnessLevel.name,
                    "safetyAccepted" to safetyAccepted,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                if (safeEmail != null) {
                    payload["email"] = safeEmail
                }
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }
}

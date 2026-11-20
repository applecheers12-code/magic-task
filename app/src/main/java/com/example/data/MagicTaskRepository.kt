package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class MagicTaskRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
        }
        return uid
    }

    private fun userDoc(uid: String) = db.collection("users").document(uid)
    private fun tasksCollection(uid: String) = userDoc(uid).collection("tasks")
    private fun completionsCollection(uid: String) = userDoc(uid).collection("completions")

    fun observeProfile(uid: String): Flow<UserProfile?> = flow {
        if (uid.isBlank() || auth.currentUser?.uid != uid) {
            emit(null)
            return@flow
        }
        val path = "users/$uid"
        emitAll(
            userDoc(uid)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else {
                        null
                    }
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

    fun observeTasks(uid: String): Flow<List<MagicTaskItem>> = flow {
        if (uid.isBlank() || auth.currentUser?.uid != uid) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$uid/tasks"
        emitAll(
            tasksCollection(uid)
                .orderBy("sortOrder", Query.Direction.ASCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.documents.mapNotNull { doc ->
                        doc.toObject(MagicTaskItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeCompletions(uid: String): Flow<List<TaskCompletion>> = flow {
        if (uid.isBlank() || auth.currentUser?.uid != uid) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$uid/completions"
        emitAll(
            completionsCollection(uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.documents.mapNotNull { doc ->
                        doc.toObject(TaskCompletion::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureDefaultTasksSeeded(): Result<Unit> {
        var currentPath = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            val profileRef = userDoc(uid)
            currentPath = profileRef.path
            val profileSnap = profileRef.get().await()
            val alreadySeeded = profileSnap.exists() && (profileSnap.getBoolean("seededDefaults") == true)
            if (alreadySeeded) {
                return Result.success(Unit)
            }

            val batch = db.batch()
            if (!profileSnap.exists()) {
                val profilePayload = mapOf(
                    "userId" to uid,
                    "seededDefaults" to true,
                    "soundEnabled" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                batch.set(profileRef, profilePayload)
            } else {
                batch.update(
                    profileRef,
                    mapOf(
                        "seededDefaults" to true,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
            }

            DefaultPresetTasks.presets.forEach { preset ->
                val taskRef = tasksCollection(uid).document(preset.docId)
                val taskPayload = mapOf(
                    "userId" to uid,
                    "title" to preset.title,
                    "badgeName" to preset.badgeName,
                    "careType" to preset.careType.name,
                    "iconKey" to preset.iconKey.key,
                    "stardustReward" to preset.stardustReward,
                    "activeDays" to preset.activeDays,
                    "sortOrder" to preset.sortOrder,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                batch.set(taskRef, taskPayload)
            }

            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, currentPath)
            Result.failure(e)
        }
    }

    suspend fun setSoundEnabled(enabled: Boolean): Result<Unit> {
        var docPath = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            val profileRef = userDoc(uid)
            docPath = profileRef.path
            val snap = profileRef.get().await()
            if (snap.exists()) {
                profileRef.update(
                    mapOf(
                        "soundEnabled" to enabled,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            } else {
                profileRef.set(
                    mapOf(
                        "userId" to uid,
                        "seededDefaults" to false,
                        "soundEnabled" to enabled,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addTask(
        title: String,
        badgeName: String,
        careType: CareType,
        iconKey: TaskIconKey,
        stardustReward: Int,
        activeDays: List<Int>,
        sortOrder: Int,
    ): Result<Unit> {
        var docPath = "users/unauthenticated/tasks"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(60)
            require(cleanTitle.isNotEmpty()) { "Please enter a task name." }
            val cleanBadge = badgeName.trim().ifEmpty { "$cleanTitle Star" }.take(40)
            val cleanDays = activeDays.filter { it in 1..7 }.distinct().sorted()
            require(cleanDays.isNotEmpty()) { "Select at least one day of the week." }
            val safeReward = stardustReward.coerceIn(5, 100)
            val safeOrder = sortOrder.coerceIn(0, 500)

            val docRef = tasksCollection(uid).document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "title" to cleanTitle,
                "badgeName" to cleanBadge,
                "careType" to careType.name,
                "iconKey" to iconKey.key,
                "stardustReward" to safeReward,
                "activeDays" to cleanDays,
                "sortOrder" to safeOrder,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateTask(
        taskId: String,
        title: String,
        badgeName: String,
        careType: CareType,
        iconKey: TaskIconKey,
        stardustReward: Int,
        activeDays: List<Int>,
    ): Result<Unit> {
        var docPath = "users/unauthenticated/tasks/$taskId"
        return try {
            val uid = requireUserId()
            require(taskId.isNotBlank()) { "Task ID is required." }
            val cleanTitle = title.trim().take(60)
            require(cleanTitle.isNotEmpty()) { "Please enter a task name." }
            val cleanBadge = badgeName.trim().ifEmpty { "$cleanTitle Star" }.take(40)
            val cleanDays = activeDays.filter { it in 1..7 }.distinct().sorted()
            require(cleanDays.isNotEmpty()) { "Select at least one day of the week." }
            val safeReward = stardustReward.coerceIn(5, 100)

            val docRef = tasksCollection(uid).document(taskId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "title" to cleanTitle,
                    "badgeName" to cleanBadge,
                    "careType" to careType.name,
                    "iconKey" to iconKey.key,
                    "stardustReward" to safeReward,
                    "activeDays" to cleanDays,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteTask(taskId: String): Result<Unit> {
        var docPath = "users/unauthenticated/tasks/$taskId"
        return try {
            val uid = requireUserId()
            require(taskId.isNotBlank()) { "Task ID is required." }
            val docRef = tasksCollection(uid).document(taskId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleCompletion(
        task: MagicTaskItem,
        dateKey: String,
        currentlyCompleted: Boolean,
    ): Result<Boolean> {
        val completionId = "${dateKey}_${task.id}"
        var docPath = "users/unauthenticated/completions/$completionId"
        return try {
            val uid = requireUserId()
            require(task.id.isNotBlank()) { "Task ID is required." }
            require(dateKey.matches(Regex("^[0-9]{4}-[0-9]{2}-[0-9]{2}$"))) { "Invalid date key." }
            val docRef = completionsCollection(uid).document(completionId)
            docPath = docRef.path
            if (currentlyCompleted) {
                docRef.delete().await()
                Result.success(false)
            } else {
                val payload = mapOf(
                    "userId" to uid,
                    "taskId" to task.id,
                    "dateKey" to dateKey,
                    "taskTitle" to task.title.trim().take(60).ifEmpty { "Magic Task" },
                    "badgeName" to task.badgeName.trim().take(40).ifEmpty { "Magic Star" },
                    "careType" to task.careTypeEnum().name,
                    "iconKey" to task.iconKeyEnum().key,
                    "stardustEarned" to task.stardustReward.coerceIn(5, 100),
                    "completedAt" to FieldValue.serverTimestamp(),
                )
                docRef.set(payload).await()
                Result.success(true)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(
                e,
                if (currentlyCompleted) OperationType.DELETE else OperationType.CREATE,
                docPath,
            )
            Result.failure(e)
        }
    }
}

package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class AdminRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireAdmin() {
        val user = auth.currentUser
        val email = user?.email?.trim()
        check(
            user != null &&
                user.isEmailVerified &&
                email.equals(TarapurConstants.ADMIN_EMAIL, ignoreCase = true)
        ) {
            "Access Denied — Yeh panel sirf Admin ke liye hai."
        }
    }

    fun observeAllTasks(): Flow<List<HelpTask>> = flow {
        requireAdmin()
        emitAll(
            db.collection("tasks")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        HelpTask::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    logAdminError(error, OperationType.LIST, "tasks")
                    throw error
                }
        )
    }

    fun observeAllApplications(): Flow<List<HelperApplication>> = flow {
        requireAdmin()
        emitAll(
            db.collection("helper_applications")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        HelperApplication::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    logAdminError(error, OperationType.LIST, "helper_applications")
                    throw error
                }
        )
    }

    fun observeAllComplaints(): Flow<List<CivicComplaint>> = flow {
        requireAdmin()
        emitAll(
            db.collection("complaints")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CivicComplaint::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    logAdminError(error, OperationType.LIST, "complaints")
                    throw error
                }
        )
    }

    fun observeAllUsers(): Flow<List<UserProfile>> = flow {
        requireAdmin()
        emitAll(
            db.collection("users")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        UserProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    logAdminError(error, OperationType.LIST, "users")
                    throw error
                }
        )
    }

    suspend fun approveTask(taskId: String): Result<Unit> {
        val path = "tasks/$taskId"
        return try {
            requireAdmin()
            db.collection("tasks").document(taskId).update(
                mapOf(
                    "status" to TarapurConstants.TASK_STATUS_APPROVED,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteTask(taskId: String): Result<Unit> {
        val path = "tasks/$taskId"
        return try {
            requireAdmin()
            db.collection("tasks").document(taskId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteApplication(applicationId: String): Result<Unit> {
        val path = "helper_applications/$applicationId"
        return try {
            requireAdmin()
            db.collection("helper_applications").document(applicationId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteComplaint(complaintId: String): Result<Unit> {
        val path = "complaints/$complaintId"
        return try {
            requireAdmin()
            db.collection("complaints").document(complaintId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun setUserVerifiedHelper(userId: String, verify: Boolean): Result<Unit> {
        val path = "users/$userId"
        return try {
            requireAdmin()
            val docRef = db.collection("users").document(userId)
            val snap = docRef.get().await()
            val currentDigi = snap.getString("digiLockerStatus") ?: TarapurConstants.VERIFY_NOT_STARTED
            val currentEsign = snap.getString("aadhaarEsignStatus") ?: TarapurConstants.VERIFY_NOT_STARTED
            val hasDigiRef = !snap.getString("kycDigiLockerRef").isNullOrBlank()
            val hasEsignRef = !snap.getString("kycAadhaarEsignRef").isNullOrBlank()

            val newStatus = if (verify) "VERIFIED" else "UNVERIFIED"
            val newDigiStatus = if (verify) {
                if (currentDigi != TarapurConstants.VERIFY_NOT_STARTED || hasDigiRef) {
                    TarapurConstants.VERIFY_VERIFIED
                } else {
                    currentDigi
                }
            } else {
                if (currentDigi == TarapurConstants.VERIFY_VERIFIED) {
                    if (hasDigiRef) TarapurConstants.VERIFY_SUBMITTED else TarapurConstants.VERIFY_NOT_STARTED
                } else {
                    currentDigi
                }
            }
            val newEsignStatus = if (verify) {
                if (currentEsign != TarapurConstants.VERIFY_NOT_STARTED || hasEsignRef) {
                    TarapurConstants.VERIFY_VERIFIED
                } else {
                    currentEsign
                }
            } else {
                if (currentEsign == TarapurConstants.VERIFY_VERIFIED) {
                    if (hasEsignRef) TarapurConstants.VERIFY_SUBMITTED else TarapurConstants.VERIFY_NOT_STARTED
                } else {
                    currentEsign
                }
            }

            docRef.update(
                mapOf(
                    "kycStatus" to newStatus,
                    "digiLockerStatus" to newDigiStatus,
                    "aadhaarEsignStatus" to newEsignStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun setUserBlocked(userId: String, blocked: Boolean): Result<Unit> {
        val path = "users/$userId"
        return try {
            requireAdmin()
            db.collection("users").document(userId).update(
                mapOf(
                    "blocked" to blocked,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observeSupportUpiSettings(): Flow<SupportUpiSettings> = flow {
        requireAdmin()
        emitAll(
            db.collection("app_settings").document("support_upi")
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            SupportUpiSettings::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        ) ?: SupportUpiSettings()
                    } else {
                        SupportUpiSettings()
                    }
                }
                .catch { error ->
                    logAdminError(error, OperationType.GET, "app_settings/support_upi")
                    emit(SupportUpiSettings())
                }
        )
    }

    suspend fun saveSupportUpiSettings(settings: SupportUpiSettings): Result<Unit> {
        val path = "app_settings/support_upi"
        return try {
            requireAdmin()
            val cleanDeepLinkUpi = settings.deepLinkUpiId.trim()
            val cleanCopyUpi = settings.copyUpiId.trim()
            val cleanName = settings.receiverName.trim()
            val upiRegex = Regex("^[a-zA-Z0-9._-]+@[a-zA-Z0-9.-]+$")
            require(upiRegex.matches(cleanDeepLinkUpi)) {
                "Kripya sahi Pay UPI ID darj karein (example@bank)."
            }
            require(upiRegex.matches(cleanCopyUpi)) {
                "Kripya sahi Copy UPI ID darj karein (example@upi)."
            }
            require(cleanName.length in 2..100) {
                "Receiver Name kam se kam 2 akshar ka hona chahiye."
            }
            require(settings.customQrBase64.length <= 350_000) {
                "Custom QR image bahut badi hai. Kripya chhoti image chunein."
            }
            val payload = mapOf(
                "enabled" to settings.enabled,
                "deepLinkUpiId" to cleanDeepLinkUpi,
                "copyUpiId" to cleanCopyUpi,
                "receiverName" to cleanName,
                "customQrBase64" to settings.customQrBase64,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("app_settings").document("support_upi").set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- LIVE BIHAR & TARAPUR NOTICE ALERTS (Admin-only CRUD & Pin) ---

    fun observeAllBiharNotices(): Flow<List<BiharNoticeAlert>> = flow {
        requireAdmin()
        emitAll(
            db.collection("bihar_notices")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        BiharNoticeAlert::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedWith(
                        compareByDescending<BiharNoticeAlert> { it.pinned }
                            .thenByDescending { it.active }
                            .thenByDescending { it.urgent }
                            .thenByDescending { it.updatedAt?.seconds ?: it.createdAt?.seconds ?: 0L }
                    )
                }
                .catch { error ->
                    logAdminError(error, OperationType.LIST, "bihar_notices")
                    throw error
                }
        )
    }

    suspend fun saveBiharNotice(
        noticeId: String?,
        title: String,
        summary: String,
        category: String,
        deadlineText: String,
        officialUrl: String,
        urgent: Boolean,
        pinned: Boolean,
        active: Boolean
    ): Result<Unit> {
        val cleanTitle = title.trim()
        val cleanSummary = summary.trim()
        val cleanCategory = category.trim()
        val cleanDeadline = deadlineText.trim()
        val cleanUrl = officialUrl.trim()

        return try {
            requireAdmin()
            require(cleanTitle.length in 3..140) {
                "Notice Title 3 se 140 akshar ke beech hona chahiye."
            }
            require(cleanSummary.length in 5..600) {
                "Notice Details 5 se 600 akshar ke beech honi chahiye."
            }
            require(cleanCategory in BiharNoticeCategory.ALL_CATEGORIES) {
                "Kripya sahi category chunein."
            }
            require(cleanDeadline.length <= 80) {
                "Deadline text 80 akshar se kam rakhein."
            }
            require(cleanUrl.length <= 300) {
                "Portal URL 300 akshar se kam hona chahiye."
            }
            require(cleanUrl.isEmpty() || BiharNoticeCategory.OFFICIAL_URL_REGEX.matches(cleanUrl)) {
                "Sirf official HTTPS (.gov.in / .ac.in / .nic.in) portal link hi allowed hai."
            }

            if (noticeId.isNullOrBlank()) {
                val docRef = db.collection("bihar_notices").document()
                val payload = mapOf(
                    "title" to cleanTitle,
                    "summary" to cleanSummary,
                    "category" to cleanCategory,
                    "deadlineText" to cleanDeadline,
                    "officialUrl" to cleanUrl,
                    "urgent" to urgent,
                    "pinned" to pinned,
                    "active" to active,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else {
                val updates = mapOf(
                    "title" to cleanTitle,
                    "summary" to cleanSummary,
                    "category" to cleanCategory,
                    "deadlineText" to cleanDeadline,
                    "officialUrl" to cleanUrl,
                    "urgent" to urgent,
                    "pinned" to pinned,
                    "active" to active,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                db.collection("bihar_notices").document(noticeId).update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val op = if (noticeId.isNullOrBlank()) OperationType.CREATE else OperationType.UPDATE
            val path = if (noticeId.isNullOrBlank()) "bihar_notices" else "bihar_notices/$noticeId"
            handleFirestoreError(e, op, path)
            Result.failure(e)
        }
    }

    suspend fun toggleBiharNoticePinned(noticeId: String, pinned: Boolean): Result<Unit> {
        val path = "bihar_notices/$noticeId"
        return try {
            requireAdmin()
            db.collection("bihar_notices").document(noticeId).update(
                mapOf(
                    "pinned" to pinned,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleBiharNoticeActive(noticeId: String, active: Boolean): Result<Unit> {
        val path = "bihar_notices/$noticeId"
        return try {
            requireAdmin()
            db.collection("bihar_notices").document(noticeId).update(
                mapOf(
                    "active" to active,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteBiharNotice(noticeId: String): Result<Unit> {
        val path = "bihar_notices/$noticeId"
        return try {
            requireAdmin()
            db.collection("bihar_notices").document(noticeId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    private fun logAdminError(error: Throwable, op: OperationType, path: String) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) return
        val ex = firestoreError ?: (error as? Exception)
        if (ex != null) {
            handleFirestoreError(ex, op, path)
        }
    }
}

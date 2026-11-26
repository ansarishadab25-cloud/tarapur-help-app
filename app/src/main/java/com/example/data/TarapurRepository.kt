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
import com.google.firebase.firestore.Source
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class TarapurRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("Kripya aage badhne ke liye Login ya Naya Account banayein.")
    }

    private fun sanitizeDigits(raw: String): String {
        val digits = raw.filter { it.isDigit() }
        return when {
            digits.length == 10 -> "91$digits"
            digits.length in 11..15 -> digits
            else -> digits
        }
    }

    // --- USER PROFILE & KYC ---

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Refusing cross-user profile observation." }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UserProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else {
                        null
                    }
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.GET, path, uid)
                    throw error
                }
        )
    }

    suspend fun ensureUserProfileExists(
        userId: String,
        displayName: String,
        email: String,
        preferredArea: String = TarapurConstants.AREAS.first(),
        whatsappNumber: String = "",
        forceUpdateBasics: Boolean = false
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            val safeName = displayName.trim().ifBlank { "Tarapur Resident" }.take(80)
            val safeEmail = email.trim().take(120)
            val safeArea = if (preferredArea in TarapurConstants.AREAS) {
                preferredArea
            } else {
                TarapurConstants.AREAS.first()
            }
            val safePhone = if (whatsappNumber.isBlank()) "" else sanitizeDigits(whatsappNumber).take(15)

            if (!snap.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "email" to safeEmail,
                    "preferredArea" to safeArea,
                    "whatsappNumber" to safePhone,
                    "kycStatus" to "UNVERIFIED",
                    "blocked" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else if (forceUpdateBasics) {
                docRef.update(
                    mapOf(
                        "displayName" to safeName,
                        "preferredArea" to safeArea,
                        "whatsappNumber" to safePhone,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updatePreferredArea(userId: String, area: String): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Refusing cross-user write." }
            require(area in TarapurConstants.AREAS) { "Invalid Tarapur area." }
            db.collection("users").document(uid).update(
                mapOf(
                    "preferredArea" to area,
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

    suspend fun recordVerificationFlowProgress(
        userId: String,
        digiLockerStatus: String? = null,
        aadhaarEsignStatus: String? = null,
        digiLockerRef: String? = null,
        aadhaarEsignRef: String? = null,
        verificationMethod: String? = null
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Refusing cross-user verification step write." }
            val ownerAllowed = setOf(
                TarapurConstants.VERIFY_NOT_STARTED,
                TarapurConstants.VERIFY_INITIATED,
                TarapurConstants.VERIFY_SUBMITTED
            )
            val docRef = db.collection("users").document(uid)
            val existing = docRef.get().await()
            if (!existing.exists()) {
                return Result.failure(IllegalStateException("Profile not initialized yet."))
            }
            val currentDigi = existing.getString("digiLockerStatus") ?: TarapurConstants.VERIFY_NOT_STARTED
            val currentEsign = existing.getString("aadhaarEsignStatus") ?: TarapurConstants.VERIFY_NOT_STARTED

            val updates = mutableMapOf<String, Any>(
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (digiLockerStatus != null && currentDigi != TarapurConstants.VERIFY_VERIFIED && digiLockerStatus in ownerAllowed) {
                updates["digiLockerStatus"] = digiLockerStatus
            }
            if (aadhaarEsignStatus != null && currentEsign != TarapurConstants.VERIFY_VERIFIED && aadhaarEsignStatus in ownerAllowed) {
                updates["aadhaarEsignStatus"] = aadhaarEsignStatus
            }
            if (digiLockerRef != null) {
                updates["kycDigiLockerRef"] = digiLockerRef.trim().take(100)
            }
            if (aadhaarEsignRef != null) {
                updates["kycAadhaarEsignRef"] = aadhaarEsignRef.trim().take(100)
            }
            if (verificationMethod != null && verificationMethod in TarapurConstants.KYC_VERIFICATION_METHODS) {
                updates["kycVerificationMethod"] = verificationMethod
            }
            docRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun submitKycVerification(
        userId: String,
        fullName: String,
        area: String,
        whatsappNumber: String,
        aadhaarLast4: String,
        panNumber: String,
        voterIdNumber: String,
        verificationMethod: String,
        digiLockerRef: String,
        aadhaarEsignRef: String,
        fullAddress: String,
        primarySkill: String,
        panDocUploaded: Boolean,
        aadhaarDocUploaded: Boolean,
        voterIdDocUploaded: Boolean,
        digiLockerStatus: String,
        aadhaarEsignStatus: String
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Refusing cross-user KYC submission." }
            val cleanName = fullName.trim()
            val cleanPhone = sanitizeDigits(whatsappNumber)
            val cleanAadhaar4 = aadhaarLast4.filter { it.isDigit() }.take(4)
            val cleanPan = panNumber.trim().uppercase().replace(" ", "")
            val cleanVoter = voterIdNumber.trim().uppercase().replace(" ", "")
            val cleanDigiLockerRef = digiLockerRef.trim().take(100)
            val cleanEsignRef = aadhaarEsignRef.trim().take(100)
            val cleanAddress = fullAddress.trim().take(200)
            val cleanSkill = primarySkill.trim().take(100)
            val cleanMethod = if (verificationMethod in TarapurConstants.KYC_VERIFICATION_METHODS) {
                verificationMethod
            } else {
                "Manual ID"
            }

            require(cleanName.length in 2..80) { "Kripya apna pura naam (2-80 akshar) darj karein." }
            require(area in TarapurConstants.AREAS) { "Kripya sahi Tarapur Ward / Area chunein." }
            require(cleanPhone.length in 10..15) { "Kripya sahi 10-digit WhatsApp / Mobile number darj karein." }

            if (cleanAadhaar4.isNotEmpty()) {
                require(cleanAadhaar4.matches(Regex("^[0-9]{4}$"))) {
                    "Aadhaar ke sirf aakhiri 4 ank (digits) darj karein."
                }
            }
            if (cleanPan.isNotEmpty()) {
                require(cleanPan.matches(Regex("^[A-Z]{5}[0-9]{4}[A-Z]$"))) {
                    "Sahi 10-akshar ka PAN number darj karein (jaise ABCDE1234F)."
                }
            }
            if (cleanVoter.isNotEmpty()) {
                require(cleanVoter.matches(Regex("^[A-Z0-9/-]{6,20}$"))) {
                    "Sahi Voter ID (EPIC) number darj karein (6-20 akshar/ank)."
                }
            }
            require(cleanAadhaar4.isNotEmpty() || cleanPan.isNotEmpty() || cleanVoter.isNotEmpty()) {
                "Kam se kam ek ID (Aadhaar last 4, PAN Card ya Voter ID) darj karein."
            }

            // Backward-compatible primary ID summary fields
            val primaryIdType: String
            val primaryIdLast4: String
            when {
                cleanAadhaar4.length == 4 -> {
                    primaryIdType = "Aadhaar Card"
                    primaryIdLast4 = cleanAadhaar4
                }
                cleanPan.length == 10 -> {
                    primaryIdType = "PAN Card"
                    primaryIdLast4 = cleanPan.takeLast(4)
                }
                else -> {
                    primaryIdType = "Voter ID"
                    primaryIdLast4 = cleanVoter.filter { it.isLetterOrDigit() }.takeLast(4).padStart(4, '0')
                }
            }

            val anyDocUploaded = panDocUploaded || aadhaarDocUploaded || voterIdDocUploaded
            val ownerAllowed = setOf(
                TarapurConstants.VERIFY_NOT_STARTED,
                TarapurConstants.VERIFY_INITIATED,
                TarapurConstants.VERIFY_SUBMITTED
            )

            val docRef = db.collection("users").document(uid)
            val existing = docRef.get().await()
            val existingDigi = existing.getString("digiLockerStatus") ?: TarapurConstants.VERIFY_NOT_STARTED
            val existingEsign = existing.getString("aadhaarEsignStatus") ?: TarapurConstants.VERIFY_NOT_STARTED

            val resolvedDigiStatus = when {
                existing.exists() && existingDigi == TarapurConstants.VERIFY_VERIFIED -> TarapurConstants.VERIFY_VERIFIED
                cleanDigiLockerRef.isNotBlank() -> TarapurConstants.VERIFY_SUBMITTED
                digiLockerStatus in ownerAllowed -> digiLockerStatus
                else -> TarapurConstants.VERIFY_NOT_STARTED
            }
            val resolvedEsignStatus = when {
                existing.exists() && existingEsign == TarapurConstants.VERIFY_VERIFIED -> TarapurConstants.VERIFY_VERIFIED
                cleanEsignRef.isNotBlank() -> TarapurConstants.VERIFY_SUBMITTED
                aadhaarEsignStatus in ownerAllowed -> aadhaarEsignStatus
                else -> TarapurConstants.VERIFY_NOT_STARTED
            }

            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "displayName" to cleanName,
                        "preferredArea" to area,
                        "whatsappNumber" to cleanPhone,
                        "kycStatus" to "SUBMITTED",
                        "kycFullName" to cleanName,
                        "kycIdType" to primaryIdType,
                        "kycIdLast4" to primaryIdLast4,
                        "kycAadhaarLast4" to cleanAadhaar4,
                        "kycPanNumber" to cleanPan,
                        "kycVoterIdNumber" to cleanVoter,
                        "kycVerificationMethod" to cleanMethod,
                        "kycDigiLockerRef" to cleanDigiLockerRef,
                        "kycAadhaarEsignRef" to cleanEsignRef,
                        "kycFullAddress" to cleanAddress,
                        "kycPrimarySkill" to cleanSkill,
                        "kycArea" to area,
                        "kycDocAttached" to anyDocUploaded,
                        "panDocUploaded" to panDocUploaded,
                        "aadhaarDocUploaded" to aadhaarDocUploaded,
                        "voterIdDocUploaded" to voterIdDocUploaded,
                        "digiLockerStatus" to resolvedDigiStatus,
                        "aadhaarEsignStatus" to resolvedEsignStatus,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to cleanName,
                        "email" to (auth.currentUser?.email ?: "").take(120),
                        "preferredArea" to area,
                        "whatsappNumber" to cleanPhone,
                        "kycStatus" to "SUBMITTED",
                        "kycFullName" to cleanName,
                        "kycIdType" to primaryIdType,
                        "kycIdLast4" to primaryIdLast4,
                        "kycAadhaarLast4" to cleanAadhaar4,
                        "kycPanNumber" to cleanPan,
                        "kycVoterIdNumber" to cleanVoter,
                        "kycVerificationMethod" to cleanMethod,
                        "kycDigiLockerRef" to cleanDigiLockerRef,
                        "kycAadhaarEsignRef" to cleanEsignRef,
                        "kycFullAddress" to cleanAddress,
                        "kycPrimarySkill" to cleanSkill,
                        "kycArea" to area,
                        "kycDocAttached" to anyDocUploaded,
                        "panDocUploaded" to panDocUploaded,
                        "aadhaarDocUploaded" to aadhaarDocUploaded,
                        "voterIdDocUploaded" to voterIdDocUploaded,
                        "digiLockerStatus" to if (resolvedDigiStatus == TarapurConstants.VERIFY_VERIFIED) {
                            TarapurConstants.VERIFY_SUBMITTED
                        } else {
                            resolvedDigiStatus
                        },
                        "aadhaarEsignStatus" to if (resolvedEsignStatus == TarapurConstants.VERIFY_VERIFIED) {
                            TarapurConstants.VERIFY_SUBMITTED
                        } else {
                            resolvedEsignStatus
                        },
                        "blocked" to false,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- COMMUNITY HELP TASKS (Guest-Readable Approved Feed + Pending Approval Creation) ---

    fun observeApprovedTasks(): Flow<List<HelpTask>> = flow {
        val path = "tasks"
        emitAll(
            db.collection("tasks")
                .whereEqualTo("status", TarapurConstants.TASK_STATUS_APPROVED)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        HelpTask::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    logPublicStreamError(error, OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeMyPostedTasks(userId: String): Flow<List<HelpTask>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Refusing cross-user posted task query." }
        val path = "tasks"
        emitAll(
            db.collection("tasks")
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        HelpTask::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun createTask(
        posterName: String,
        title: String,
        description: String,
        category: String,
        budgetInr: Int,
        whatsappNumber: String,
        endDate: String,
        area: String,
        bloodGroup: String = "",
        hospitalName: String = ""
    ): Result<Unit> {
        var docPath = "tasks"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim()
            val cleanDesc = description.trim()
            val cleanPhone = sanitizeDigits(whatsappNumber)
            val cleanEndDate = endDate.trim()
            val safePoster = posterName.trim().ifBlank { "Tarapur Resident" }.take(80)
            val isBloodHelp = category == TarapurConstants.CATEGORY_URGENT_BLOOD
            val finalBudget = if (isBloodHelp) 0 else budgetInr
            val cleanBloodGroup = if (isBloodHelp) bloodGroup.trim() else ""
            val cleanHospital = if (isBloodHelp) hospitalName.trim().take(120) else ""

            require(cleanTitle.length in 3..100) { "Task title must be between 3 and 100 characters." }
            require(cleanDesc.length in 5..500) { "Description must be between 5 and 500 characters." }
            require(category in TarapurConstants.CATEGORIES) { "Select a valid category." }
            if (isBloodHelp) {
                require(cleanBloodGroup in TarapurConstants.BLOOD_GROUPS) { "Please select the required Blood Group." }
                require(cleanHospital.length >= 2) { "Please enter the Hospital name." }
            } else {
                require(finalBudget in 50..100000) { "Budget must be between ₹50 and ₹1,00,000." }
            }
            require(cleanPhone.length in 10..15) { "Enter a valid 10-digit WhatsApp number." }
            require(cleanEndDate.length in 4..30) { "Please select an end date." }
            require(area in TarapurConstants.AREAS) { "Please select a Tarapur area." }

            val docRef = db.collection("tasks").document()
            docPath = docRef.path
            val payload = mutableMapOf<String, Any>(
                "userId" to uid,
                "posterName" to safePoster,
                "title" to cleanTitle,
                "description" to cleanDesc,
                "category" to category,
                "budgetInr" to finalBudget.toLong(),
                "whatsappNumber" to cleanPhone,
                "endDate" to cleanEndDate,
                "area" to area,
                "status" to TarapurConstants.TASK_STATUS_PENDING,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isBloodHelp) {
                payload["bloodGroup"] = cleanBloodGroup
                payload["hospitalName"] = cleanHospital
            }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun markTaskCompleted(taskId: String): Result<Unit> {
        val docPath = "tasks/$taskId"
        return try {
            requireUserId()
            require(taskId.isNotBlank()) { "Task ID is required." }
            db.collection("tasks").document(taskId).update(
                mapOf(
                    "status" to TarapurConstants.TASK_STATUS_COMPLETED,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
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
        val docPath = "tasks/$taskId"
        return try {
            requireUserId()
            require(taskId.isNotBlank()) { "Task ID is required." }
            db.collection("tasks").document(taskId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // --- HELPER APPLICATIONS (Top-level /helper_applications for Owner + Admin Dashboard) ---

    fun observeMyApplications(userId: String): Flow<List<HelperApplication>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Refusing cross-user applications query." }
        val path = "helper_applications"
        emitAll(
            db.collection("helper_applications")
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        HelperApplication::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeApplicationsForMyTasks(userId: String): Flow<List<HelperApplication>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Refusing cross-user incoming applications query." }
        val path = "helper_applications"
        emitAll(
            db.collection("helper_applications")
                .whereEqualTo("posterUserId", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        HelperApplication::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun applyAsHelper(
        task: HelpTask,
        helperName: String,
        helperProfile: UserProfile?,
        offeredChargeInr: Int,
        helperMessage: String,
        helperPhone: String
    ): Result<Unit> {
        var docPath = "helper_applications"
        return try {
            val uid = requireUserId()
            val cleanName = helperProfile?.kycFullName?.takeIf { it.isNotBlank() }
                ?: helperName.trim().ifBlank { "Tarapur Helper" }.take(80)
            val cleanMsg = helperMessage.trim()
            val cleanPhone = sanitizeDigits(helperPhone)
            val posterPhone = sanitizeDigits(task.whatsappNumber).ifBlank { "919800001122" }
            val safeCharge = if (task.category == TarapurConstants.CATEGORY_URGENT_BLOOD) {
                0L
            } else {
                offeredChargeInr.toLong().coerceIn(50L, 100000L)
            }
            val safeKycStatus = helperProfile?.kycStatus?.takeIf {
                it in listOf("UNVERIFIED", "SUBMITTED", "VERIFIED")
            } ?: "UNVERIFIED"
            val safeHelperArea = (helperProfile?.kycArea?.takeIf { it.isNotBlank() }
                ?: helperProfile?.preferredArea.orEmpty()).take(160)
            val safeKycSummary = TarapurConstants.buildMaskedKycSummary(helperProfile)
            val safeMethod = helperProfile?.kycVerificationMethod?.takeIf {
                it in TarapurConstants.KYC_VERIFICATION_METHODS
            } ?: ""
            val safeDigiStatus = helperProfile?.digiLockerStatus?.takeIf {
                it in TarapurConstants.VERIFICATION_STEP_STATUSES
            } ?: TarapurConstants.VERIFY_NOT_STARTED
            val safeEsignStatus = helperProfile?.aadhaarEsignStatus?.takeIf {
                it in TarapurConstants.VERIFICATION_STEP_STATUSES
            } ?: TarapurConstants.VERIFY_NOT_STARTED
            val safeSkill = helperProfile?.kycPrimarySkill.orEmpty().trim().take(100)

            require(cleanMsg.length in 3..400) { "Please write a short note (3-400 characters)." }
            require(cleanPhone.length in 10..15) { "Enter a valid 10-digit WhatsApp/mobile number." }

            val docRef = db.collection("helper_applications").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "helperName" to cleanName.take(80),
                "taskId" to task.id.ifBlank { "task_${System.currentTimeMillis()}" }.take(128),
                "taskTitle" to task.title.take(120),
                "taskCategory" to task.category,
                "taskArea" to task.area,
                "budgetInr" to safeCharge,
                "posterUserId" to task.userId.take(128),
                "posterName" to task.posterName.ifBlank { "Tarapur Resident" }.take(80),
                "posterWhatsapp" to posterPhone,
                "helperMessage" to cleanMsg,
                "helperPhone" to cleanPhone,
                "helperKycStatus" to safeKycStatus,
                "helperArea" to safeHelperArea,
                "helperKycSummary" to safeKycSummary,
                "helperVerificationMethod" to safeMethod,
                "helperDigiLockerStatus" to safeDigiStatus,
                "helperAadhaarEsignStatus" to safeEsignStatus,
                "helperSkill" to safeSkill,
                "status" to "APPLIED",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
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

    suspend fun markApplicationCompleted(applicationId: String): Result<Unit> {
        val docPath = "helper_applications/$applicationId"
        return try {
            requireUserId()
            require(applicationId.isNotBlank()) { "Application ID required." }
            db.collection("helper_applications").document(applicationId).update(
                mapOf(
                    "status" to "COMPLETED",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun withdrawApplication(applicationId: String): Result<Unit> {
        val docPath = "helper_applications/$applicationId"
        return try {
            requireUserId()
            require(applicationId.isNotBlank()) { "Application ID required." }
            db.collection("helper_applications").document(applicationId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // --- CIVIC COMPLAINTS (Top-level /complaints for Owner + Admin Dashboard) ---

    fun observeMyComplaints(userId: String): Flow<List<CivicComplaint>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Refusing cross-user complaints query." }
        val path = "complaints"
        emitAll(
            db.collection("complaints")
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CivicComplaint::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun createComplaint(
        title: String,
        department: String,
        area: String,
        details: String,
        citizenName: String = "",
        citizenMobile: String = "",
        officerEmail: String? = null,
        portalUrl: String? = null,
        status: String = "SUBMITTED"
    ): Result<Unit> {
        var docPath = "complaints"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(140)
            val cleanDept = department.trim().take(100)
            val cleanArea = area.trim().take(160)
            val cleanDetails = details.trim().take(2500)
            val cleanCitizenName = citizenName.trim().take(80).ifBlank { null }
            val cleanCitizenMobile = citizenMobile.filter { it.isDigit() }.take(15).ifBlank { null }
            val cleanEmail = officerEmail?.trim()?.takeIf { it.isNotBlank() }?.take(120)
            val cleanPortal = portalUrl?.trim()?.takeIf { it.isNotBlank() }?.take(300)
            val safeStatus = if (status in listOf("DRAFT", "SUBMITTED")) status else "SUBMITTED"

            require(cleanTitle.length >= 3) { "Subject must be at least 3 characters." }
            require(cleanDept.length >= 2) { "Select a department or office." }
            require(cleanArea.length >= 2) { "Enter your Ward or Village name." }
            require(cleanDetails.length >= 5) { "Describe the issue (at least 5 characters)." }

            val docRef = db.collection("complaints").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "citizenName" to cleanCitizenName,
                "citizenMobile" to cleanCitizenMobile,
                "title" to cleanTitle,
                "department" to cleanDept,
                "area" to cleanArea,
                "details" to cleanDetails,
                "officerEmail" to cleanEmail,
                "portalUrl" to cleanPortal,
                "status" to safeStatus,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null } as Map<String, Any>
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteComplaint(complaintId: String): Result<Unit> {
        val docPath = "complaints/$complaintId"
        return try {
            requireUserId()
            require(complaintId.isNotBlank()) { "Complaint ID required." }
            db.collection("complaints").document(complaintId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // --- PUBLIC SUPPORT UPI SETTINGS (Guest + Signed-In Real-time Read) ---

    fun observeSupportUpiSettings(): Flow<SupportUpiSettings> = flow {
        val path = "app_settings/support_upi"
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
                    logPublicStreamError(error, OperationType.GET, path)
                    emit(SupportUpiSettings())
                }
        )
    }

    // --- PUBLIC LIVE BIHAR & TARAPUR OFFICIAL NOTICES (Guest + Signed-In Real-time Read) ---

    fun observeActiveBiharNotices(): Flow<List<BiharNoticeAlert>> = flow {
        val path = "bihar_notices"
        emitAll(
            db.collection("bihar_notices")
                .whereEqualTo("active", true)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        BiharNoticeAlert::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedWith(
                        compareByDescending<BiharNoticeAlert> { it.pinned }
                            .thenByDescending { it.urgent }
                            .thenByDescending { it.updatedAt?.seconds ?: it.createdAt?.seconds ?: 0L }
                    )
                }
                .catch { error ->
                    logPublicStreamError(error, OperationType.LIST, path)
                    emit(emptyList())
                }
        )
    }

    suspend fun refreshApprovedTasksFromServer(): Result<List<HelpTask>> {
        val path = "tasks"
        return try {
            val snapshot = try {
                db.collection("tasks")
                    .whereEqualTo("status", TarapurConstants.TASK_STATUS_APPROVED)
                    .get(Source.SERVER)
                    .await()
            } catch (_: Exception) {
                db.collection("tasks")
                    .whereEqualTo("status", TarapurConstants.TASK_STATUS_APPROVED)
                    .get()
                    .await()
            }
            val list = snapshot.toObjects(
                HelpTask::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            ).sortedByDescending { it.createdAt?.seconds ?: 0L }
            Result.success(list)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            logPublicStreamError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    suspend fun refreshActiveBiharNoticesFromServer(): Result<List<BiharNoticeAlert>> {
        val path = "bihar_notices"
        return try {
            val snapshot = try {
                db.collection("bihar_notices")
                    .whereEqualTo("active", true)
                    .get(Source.SERVER)
                    .await()
            } catch (_: Exception) {
                db.collection("bihar_notices")
                    .whereEqualTo("active", true)
                    .get()
                    .await()
            }
            val list = snapshot.toObjects(
                BiharNoticeAlert::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            ).sortedWith(
                compareByDescending<BiharNoticeAlert> { it.pinned }
                    .thenByDescending { it.urgent }
                    .thenByDescending { it.updatedAt?.seconds ?: it.createdAt?.seconds ?: 0L }
            )
            Result.success(list)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            logPublicStreamError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    private fun logStreamErrorIfActive(
        error: Throwable,
        operationType: OperationType,
        path: String,
        expectedUid: String
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) return
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == expectedUid) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
    }

    private fun logPublicStreamError(
        error: Throwable,
        operationType: OperationType,
        path: String
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) return
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
    }
}

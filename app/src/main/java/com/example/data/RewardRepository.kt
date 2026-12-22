package com.example.data

import com.example.model.AppConfig
import com.example.model.OfferTask
import com.example.model.PaymentMethod
import com.example.model.RewardConfig
import com.example.model.RewardStatus
import com.example.model.RewardTransaction
import com.example.model.TaskClaimLog
import com.example.model.TransactionType
import com.example.model.UserProfile
import com.example.model.WithdrawalRequest
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToLong
import kotlin.random.Random

class RewardRepository(
    private val db: FirebaseFirestore
) {
    private val auth get() = Firebase.auth

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google to continue.")
    }

    private fun todayDateKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun generateReferralCode(uid: String): String {
        val clean = uid.filter { it.isLetterOrDigit() }.uppercase(Locale.US)
        val suffix = if (clean.length >= 6) clean.take(6) else (clean + "TR2026").take(6)
        return "TR$suffix"
    }

    private fun generateReferenceCode(): String {
        val num = Random.nextInt(100000, 999999)
        return "TRW$num"
    }

    fun observeAppConfig(): Flow<AppConfig> = flow {
        val path = "appConfig/global"
        emitAll(
            db.collection("appConfig").document("global")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObject(
                        AppConfig::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ) ?: AppConfig()
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    emit(AppConfig())
                }
        )
    }

    fun observeProfile(userId: String): Flow<UserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObject(
                        UserProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeTransactions(userId: String): Flow<List<RewardTransaction>> = flow {
        val path = "users/$userId/transactions"
        emitAll(
            db.collection("users").document(userId).collection("transactions")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(60)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        RewardTransaction::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeWithdrawals(userId: String): Flow<List<WithdrawalRequest>> = flow {
        val path = "withdrawals"
        emitAll(
            db.collection("withdrawals")
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        WithdrawalRequest::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeTaskLogs(userId: String): Flow<List<TaskClaimLog>> = flow {
        val path = "users/$userId/taskLogs"
        emitAll(
            db.collection("users").document(userId).collection("taskLogs")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(60)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        TaskClaimLog::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    // Admin Streams (only attached inside AdminPanelScreen for verified admin)
    fun observeAllWithdrawals(): Flow<List<WithdrawalRequest>> = flow {
        val path = "withdrawals"
        emitAll(
            db.collection("withdrawals")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        WithdrawalRequest::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeAllUsers(): Flow<List<UserProfile>> = flow {
        val path = "users"
        emitAll(
            db.collection("users")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        UserProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.coinBalance }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureUserProfile(
        userId: String,
        displayName: String,
        email: String?
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Authenticated user mismatch." }
            val userRef = db.collection("users").document(uid)
            val existing = userRef.get().await()
            if (!existing.exists()) {
                val safeName = displayName.trim().ifBlank { "সদস্য" }.take(80)
                val profileMap = buildMap<String, Any> {
                    put("userId", uid)
                    put("displayName", safeName)
                    if (!email.isNullOrBlank()) {
                        put("email", email.trim().take(120))
                    }
                    put("coinBalance", RewardConfig.WELCOME_BONUS_COINS)
                    put("totalEarnedCoins", RewardConfig.WELCOME_BONUS_COINS)
                    put("totalWithdrawnCoins", 0L)
                    put("streakDays", 0L)
                    put("completedTasksCount", 0L)
                    put("referralCode", generateReferralCode(uid))
                    put("referredCount", 0L)
                    put("withdrawBlocked", false)
                    put("accountBlocked", false)
                    put("createdAt", FieldValue.serverTimestamp())
                    put("updatedAt", FieldValue.serverTimestamp())
                }

                val txRef = userRef.collection("transactions").document()
                val welcomeTx = mapOf(
                    "userId" to uid,
                    "title" to "ওয়েলকাম বোনাস",
                    "subtitle" to "TakaReward-এ স্বাগতম!",
                    "type" to TransactionType.BONUS.name,
                    "coins" to RewardConfig.WELCOME_BONUS_COINS,
                    "status" to RewardStatus.COMPLETED.name,
                    "createdAt" to FieldValue.serverTimestamp()
                )

                val batch = db.batch()
                batch.set(userRef, profileMap)
                batch.set(txRef, welcomeTx)
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun claimDailyCheckIn(userId: String): Result<Long> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Authenticated user mismatch." }
            val today = todayDateKey()
            val userRef = db.collection("users").document(uid)
            val txRef = userRef.collection("transactions").document()

            val rewardCoins = db.runTransaction { transaction ->
                val snapshot = transaction.get(userRef)
                if (snapshot.getBoolean("accountBlocked") == true) {
                    throw IllegalStateException("আপনার অ্যাকাউন্টটি অ্যাডমিন কর্তৃক সাময়িক ব্লক করা হয়েছে")
                }
                val lastDate = snapshot.getString("lastCheckInDate") ?: ""
                if (lastDate == today) {
                    throw IllegalStateException("আজকের দৈনিক চেক-ইন ইতিমধ্যে সংগ্রহ করা হয়েছে")
                }
                val currentBalance = snapshot.getLong("coinBalance") ?: 0L
                val totalEarned = snapshot.getLong("totalEarnedCoins") ?: 0L
                val currentStreak = snapshot.getLong("streakDays") ?: 0L
                val nextStreak = currentStreak + 1L
                val rewardIndex = ((nextStreak - 1L) % RewardConfig.dailyStreakRewards.size).toInt()
                val coinsToAward = RewardConfig.dailyStreakRewards[rewardIndex]

                transaction.update(
                    userRef,
                    mapOf(
                        "coinBalance" to (currentBalance + coinsToAward),
                        "totalEarnedCoins" to (totalEarned + coinsToAward),
                        "streakDays" to nextStreak,
                        "lastCheckInDate" to today,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                transaction.set(
                    txRef,
                    mapOf(
                        "userId" to uid,
                        "title" to "দৈনিক চেক-ইন বোনাস (দিন $nextStreak)",
                        "subtitle" to "প্রতিদিনের স্ট্রিক রিওয়ার্ড",
                        "type" to TransactionType.CHECK_IN.name,
                        "coins" to coinsToAward,
                        "status" to RewardStatus.COMPLETED.name,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                coinsToAward
            }.await()

            Result.success(rewardCoins)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun claimOfferTask(
        userId: String,
        task: OfferTask,
        awardedCoins: Long
    ): Result<Long> {
        val path = "users/$userId/taskLogs"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Authenticated user mismatch." }
            val safeCoins = awardedCoins.coerceIn(1L, 500L)
            val today = todayDateKey()
            val userRef = db.collection("users").document(uid)
            val txRef = userRef.collection("transactions").document()
            val logRef = userRef.collection("taskLogs").document()

            val coins = db.runTransaction { transaction ->
                val snapshot = transaction.get(userRef)
                if (snapshot.getBoolean("accountBlocked") == true) {
                    throw IllegalStateException("আপনার অ্যাকাউন্টটি ব্লক করা হয়েছে")
                }
                val currentBalance = snapshot.getLong("coinBalance") ?: 0L
                val totalEarned = snapshot.getLong("totalEarnedCoins") ?: 0L
                val completedCount = snapshot.getLong("completedTasksCount") ?: 0L

                transaction.update(
                    userRef,
                    mapOf(
                        "coinBalance" to (currentBalance + safeCoins),
                        "totalEarnedCoins" to (totalEarned + safeCoins),
                        "completedTasksCount" to (completedCount + 1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                transaction.set(
                    txRef,
                    mapOf(
                        "userId" to uid,
                        "title" to task.title.take(120),
                        "subtitle" to "বাধ্যতামূলক বিজ্ঞাপন কাউন্টডাউন সম্পন্ন",
                        "type" to TransactionType.EARN.name,
                        "coins" to safeCoins,
                        "status" to RewardStatus.COMPLETED.name,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                transaction.set(
                    logRef,
                    mapOf(
                        "userId" to uid,
                        "taskKey" to task.key,
                        "taskTitle" to task.title.take(100),
                        "dateKey" to today,
                        "coinsAwarded" to safeCoins,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                safeCoins
            }.await()

            Result.success(coins)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun submitWithdrawal(
        userId: String,
        userName: String,
        userEmail: String,
        method: PaymentMethod,
        accountInfo: String,
        accountName: String,
        coinsRequested: Long,
        appConfig: AppConfig
    ): Result<String> {
        val path = "withdrawals"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Authenticated user mismatch." }
            if (!appConfig.globalWithdrawEnabled) {
                throw IllegalStateException("অ্যাডমিন সাময়িকভাবে পেমেন্ট উইথড্রো বন্ধ রেখেছেন")
            }
            if (!appConfig.isMethodEnabled(method)) {
                throw IllegalStateException("${method.labelBn} বর্তমানে বন্ধ রয়েছে")
            }
            val trimmedAccount = accountInfo.trim()
            val trimmedName = accountName.trim()
            val effectiveMin = maxOf(method.minCoins, appConfig.minWithdrawCoins)
            require(trimmedAccount.length in 5..100) { "সঠিক অ্যাকাউন্ট নম্বর বা ইমেইল লিখুন" }
            require(coinsRequested >= effectiveMin) {
                "${method.labelBn}-এর জন্য ন্যূনতম $effectiveMin কয়েন প্রয়োজন"
            }
            require(coinsRequested <= RewardConfig.MAX_SINGLE_WITHDRAW_COINS) {
                "একবারে সর্বোচ্চ ${RewardConfig.MAX_SINGLE_WITHDRAW_COINS} কয়েন উইথড্রো করা যাবে"
            }

            val bdtRaw = RewardConfig.coinsToBdt(coinsRequested, appConfig.coinsPerBdt)
            val amountBdt = ((bdtRaw * 100.0).roundToLong() / 100.0).coerceAtLeast(0.01)
            val usdRaw = RewardConfig.coinsToUsd(coinsRequested, appConfig.coinsPerBdt)
            val amountUsd = ((usdRaw * 100.0).roundToLong() / 100.0).coerceAtLeast(0.01)
            val refCode = generateReferenceCode()

            val userRef = db.collection("users").document(uid)
            val withdrawalRef = db.collection("withdrawals").document()
            val txRef = userRef.collection("transactions").document()

            db.runTransaction { transaction ->
                val snapshot = transaction.get(userRef)
                if (snapshot.getBoolean("accountBlocked") == true) {
                    throw IllegalStateException("আপনার অ্যাকাউন্টটি ব্লক করা হয়েছে")
                }
                if (snapshot.getBoolean("withdrawBlocked") == true) {
                    throw IllegalStateException("আপনার অ্যাকাউন্ট থেকে পেমেন্ট উইথড্রো ব্লক করা হয়েছে")
                }
                val currentBalance = snapshot.getLong("coinBalance") ?: 0L
                val totalWithdrawn = snapshot.getLong("totalWithdrawnCoins") ?: 0L
                if (currentBalance < coinsRequested) {
                    throw IllegalStateException("পর্যাপ্ত কয়েন ব্যালেন্স নেই")
                }

                transaction.update(
                    userRef,
                    mapOf(
                        "coinBalance" to (currentBalance - coinsRequested),
                        "totalWithdrawnCoins" to (totalWithdrawn + coinsRequested),
                        "savedMethod" to method.key,
                        "savedAccount" to trimmedAccount,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                val wdPayload = buildMap<String, Any> {
                    put("userId", uid)
                    if (userName.isNotBlank()) put("userName", userName.trim().take(80))
                    if (userEmail.isNotBlank()) put("userEmail", userEmail.trim().take(120))
                    put("method", method.key)
                    put("accountInfo", trimmedAccount)
                    if (trimmedName.isNotBlank()) put("accountName", trimmedName.take(80))
                    put("coinsRequested", coinsRequested)
                    put("amountBdt", amountBdt)
                    put("amountUsd", amountUsd)
                    put("status", RewardStatus.PENDING.name)
                    put("referenceCode", refCode)
                    put("createdAt", FieldValue.serverTimestamp())
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                transaction.set(withdrawalRef, wdPayload)

                transaction.set(
                    txRef,
                    mapOf(
                        "userId" to uid,
                        "title" to "${method.labelBn} উইথড্রো",
                        "subtitle" to "$trimmedAccount • Ref: $refCode",
                        "type" to TransactionType.WITHDRAW.name,
                        "coins" to coinsRequested,
                        "status" to RewardStatus.PENDING.name,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()

            Result.success(refCode)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProfileDefaults(
        userId: String,
        displayName: String,
        method: PaymentMethod,
        accountInfo: String
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Authenticated user mismatch." }
            val safeName = displayName.trim().ifBlank { "সদস্য" }.take(80)
            val safeAccount = accountInfo.trim().take(100)
            val updateMap = buildMap<String, Any> {
                put("displayName", safeName)
                put("savedMethod", method.key)
                if (safeAccount.isNotBlank()) put("savedAccount", safeAccount)
                put("updatedAt", FieldValue.serverTimestamp())
            }
            db.collection("users").document(uid).update(updateMap).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // ---------- ADMIN ACTIONS ----------

    suspend fun saveAppConfig(config: AppConfig): Result<Unit> {
        val path = "appConfig/global"
        return try {
            requireUserId()
            val payload = mapOf(
                "adsEnabled" to config.adsEnabled,
                "adsterraEnabled" to config.adsterraEnabled,
                "adsterraBannerCode" to config.adsterraBannerCode.take(10000),
                "adsterraDirectLink" to config.adsterraDirectLink.trim().ifBlank { RewardConfig.DIRECT_OFFER_URL }.take(500),
                "mandatoryAdSeconds" to config.mandatoryAdSeconds.coerceIn(5L, 180L),
                "bonusTaskCoins" to config.bonusTaskCoins.coerceIn(5L, 500L),
                "globalWithdrawEnabled" to config.globalWithdrawEnabled,
                "enabledPaymentMethods" to config.enabledPaymentMethods.take(10),
                "coinsPerBdt" to config.coinsPerBdt.coerceIn(1L, 10000L),
                "minWithdrawCoins" to config.minWithdrawCoins.coerceIn(100L, 500000L),
                "noticeBanner" to config.noticeBanner.trim().take(400),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("appConfig").document("global").set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun adminUpdateWithdrawalStatus(
        request: WithdrawalRequest,
        newStatus: RewardStatus,
        adminNote: String
    ): Result<Unit> {
        val path = "withdrawals/${request.docId}"
        return try {
            requireUserId()
            require(request.docId.isNotBlank()) { "Invalid withdrawal ID" }
            val wdRef = db.collection("withdrawals").document(request.docId)
            val userRef = db.collection("users").document(request.userId)
            val txRef = userRef.collection("transactions").document()
            val safeNote = adminNote.trim().take(200)

            db.runTransaction { transaction ->
                val wdSnap = transaction.get(wdRef)
                val currentStatus = wdSnap.getString("status") ?: RewardStatus.PENDING.name
                if (currentStatus == RewardStatus.COMPLETED.name || currentStatus == RewardStatus.REJECTED.name) {
                    throw IllegalStateException("এই রিকোয়েস্টটি ইতিমধ্যে চূড়ান্ত হয়েছে")
                }

                val wdUpdate = buildMap<String, Any> {
                    put("status", newStatus.name)
                    if (safeNote.isNotBlank()) put("adminNote", safeNote)
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                transaction.update(wdRef, wdUpdate)

                if (newStatus == RewardStatus.REJECTED) {
                    val userSnap = transaction.get(userRef)
                    val curBalance = userSnap.getLong("coinBalance") ?: 0L
                    transaction.update(
                        userRef,
                        mapOf(
                            "coinBalance" to (curBalance + request.coinsRequested),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    transaction.set(
                        txRef,
                        mapOf(
                            "userId" to request.userId,
                            "title" to "উইথড্রো বাতিল ও রিফান্ড",
                            "subtitle" to "Ref: ${request.referenceCode}${if (safeNote.isNotBlank()) " • $safeNote" else ""}",
                            "type" to TransactionType.REFUND.name,
                            "coins" to request.coinsRequested,
                            "status" to RewardStatus.COMPLETED.name,
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )
                } else if (newStatus == RewardStatus.COMPLETED) {
                    transaction.set(
                        txRef,
                        mapOf(
                            "userId" to request.userId,
                            "title" to "পেমেন্ট সম্পন্ন (${PaymentMethod.fromKey(request.method).labelBn})",
                            "subtitle" to "Ref: ${request.referenceCode}${if (safeNote.isNotBlank()) " • $safeNote" else ""}",
                            "type" to TransactionType.BONUS.name,
                            "coins" to 1L,
                            "status" to RewardStatus.COMPLETED.name,
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }.await()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminAdjustUserCoins(
        targetUser: UserProfile,
        deltaCoins: Long,
        reason: String
    ): Result<Unit> {
        val path = "users/${targetUser.userId}"
        return try {
            requireUserId()
            require(deltaCoins != 0L) { "কয়েন পরিবর্তন ০ হতে পারবে না" }
            val userRef = db.collection("users").document(targetUser.userId)
            val txRef = userRef.collection("transactions").document()
            val safeReason = reason.trim().ifBlank {
                if (deltaCoins > 0) "অ্যাডমিন বোনাস" else "অ্যাডমিন কর্তন"
            }.take(120)

            db.runTransaction { transaction ->
                val snap = transaction.get(userRef)
                val curBalance = snap.getLong("coinBalance") ?: 0L
                val curEarned = snap.getLong("totalEarnedCoins") ?: 0L
                val newBalance = (curBalance + deltaCoins).coerceAtLeast(0L)
                val newEarned = if (deltaCoins > 0) curEarned + deltaCoins else curEarned

                transaction.update(
                    userRef,
                    mapOf(
                        "coinBalance" to newBalance,
                        "totalEarnedCoins" to newEarned,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                transaction.set(
                    txRef,
                    mapOf(
                        "userId" to targetUser.userId,
                        "title" to safeReason,
                        "subtitle" to if (deltaCoins > 0) "অ্যাডমিন যোগ করেছেন" else "অ্যাডমিন সমন্বয় করেছেন",
                        "type" to TransactionType.ADMIN_ADJUST.name,
                        "coins" to abs(deltaCoins).coerceIn(1L, 1000000L),
                        "status" to RewardStatus.COMPLETED.name,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminSetUserBlocks(
        targetUserId: String,
        withdrawBlocked: Boolean,
        accountBlocked: Boolean
    ): Result<Unit> {
        val path = "users/$targetUserId"
        return try {
            requireUserId()
            db.collection("users").document(targetUserId).update(
                mapOf(
                    "withdrawBlocked" to withdrawBlocked,
                    "accountBlocked" to accountBlocked,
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
}

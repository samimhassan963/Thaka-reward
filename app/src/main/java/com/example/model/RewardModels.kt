package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

object RewardConfig {
    const val ADMIN_EMAIL = "samimhassan963@gmail.com"
    const val DIRECT_OFFER_URL = "https://auctionr.org/4/913b24dae2a23a592f271231c8a3e47f"
    const val DEFAULT_COINS_PER_BDT = 100L
    const val BDT_PER_USD = 120.0
    const val WELCOME_BONUS_COINS = 100L
    const val MIN_WITHDRAW_COINS = 1000L
    const val MAX_SINGLE_WITHDRAW_COINS = 500000L
    const val PROCESSING_WINDOW_HOURS = "২৪ - ৪৮ ঘণ্টা"
    const val REFERRAL_BONUS_COINS = 150L

    fun coinsToBdt(coins: Long, coinsPerBdt: Long = DEFAULT_COINS_PER_BDT): Double =
        coins.toDouble() / coinsPerBdt.coerceAtLeast(1L).toDouble()

    fun coinsToUsd(coins: Long, coinsPerBdt: Long = DEFAULT_COINS_PER_BDT): Double =
        coinsToBdt(coins, coinsPerBdt) / BDT_PER_USD

    val dailyStreakRewards: List<Long> = listOf(15L, 20L, 30L, 40L, 50L, 70L, 100L)

    val presetWithdrawCoins: List<Long> = listOf(1000L, 2000L, 5000L, 10000L, 20000L)

    val offerTasks: List<OfferTask> = listOf(
        OfferTask(
            key = "direct_flash_1",
            title = "ডাইরেক্ট লিংক ভিজিট বোনাস",
            subtitle = "বিজ্ঞাপন পেজটি পূর্ণ কাউন্টডাউন শেষ হওয়া পর্যন্ত দেখুন",
            category = TaskCategory.DIRECT,
            coins = 60L,
            waitSeconds = 15,
            dailyLimit = 3,
            isFeatured = true
        ),
        OfferTask(
            key = "direct_boost_2",
            title = "স্পন্সর এক্সপ্লোর এড",
            subtitle = "নির্ধারিত সময় Adsterra / ডাইরেক্ট অফার দেখে কয়েন নিন",
            category = TaskCategory.DIRECT,
            coins = 80L,
            waitSeconds = 18,
            dailyLimit = 2,
            isFeatured = false
        ),
        OfferTask(
            key = "daily_portal_3",
            title = "দৈনিক বিশেষ অফার এড",
            subtitle = "প্রতিদিনের নতুন প্রোমোশন দেখে সাথে সাথে বোনাস পান",
            category = TaskCategory.DAILY,
            coins = 50L,
            waitSeconds = 12,
            dailyLimit = 3,
            isFeatured = false
        ),
        OfferTask(
            key = "daily_reward_4",
            title = "কুইক রিওয়ার্ড ভিউ",
            subtitle = "দ্রুত বিজ্ঞাপন দেখে আপনার ওয়ালেটে কয়েন যোগ করুন",
            category = TaskCategory.DAILY,
            coins = 40L,
            waitSeconds = 10,
            dailyLimit = 4,
            isFeatured = false
        ),
        OfferTask(
            key = "special_vip_5",
            title = "ভিআইপি সুপার ডাইরেক্ট অফার",
            subtitle = "সর্বোচ্চ বোনাসের জন্য সম্পূর্ণ টাইমার অপেক্ষা করুন",
            category = TaskCategory.SPECIAL,
            coins = 120L,
            waitSeconds = 20,
            dailyLimit = 2,
            isFeatured = true
        ),
        OfferTask(
            key = "special_evening_6",
            title = "ইভেনিং মেগা বোনাস এড",
            subtitle = "বিশেষ সময়ের ডাইরেক্ট অফার থেকে অতিরিক্ত কয়েন নিন",
            category = TaskCategory.SPECIAL,
            coins = 95L,
            waitSeconds = 15,
            dailyLimit = 2,
            isFeatured = false
        )
    )
}

enum class TaskCategory(val labelBn: String) {
    ALL("সব অফার"),
    DIRECT("ডাইরেক্ট"),
    DAILY("দৈনিক"),
    SPECIAL("স্পেশাল")
}

enum class TransactionType(val labelBn: String) {
    EARN("টাস্ক আয়"),
    BONUS("বোনাস"),
    CHECK_IN("দৈনিক চেক-ইন"),
    REFERRAL("রেফারেল"),
    WITHDRAW("উইথড্রো"),
    ADMIN_ADJUST("অ্যাডমিন অ্যাডজাস্ট"),
    REFUND("রিফান্ড");

    companion object {
        fun fromRaw(raw: String): TransactionType =
            entries.firstOrNull { it.name == raw } ?: EARN
    }
}

enum class RewardStatus(val labelBn: String) {
    COMPLETED("সম্পন্ন"),
    PENDING("অপেক্ষমাণ"),
    PROCESSING("প্রসেসিং"),
    REJECTED("বাতিল");

    companion object {
        fun fromRaw(raw: String): RewardStatus =
            entries.firstOrNull { it.name == raw } ?: PENDING
    }
}

enum class PaymentMethod(
    val key: String,
    val labelBn: String,
    val accountLabelBn: String,
    val accountHint: String,
    val minCoins: Long,
    val processingTimeBn: String,
    val feeNoteBn: String
) {
    BKASH(
        key = "bKash",
        labelBn = "বিকাশ (bKash)",
        accountLabelBn = "বিকাশ পার্সোনাল নম্বর",
        accountHint = "017XXXXXXXX",
        minCoins = 2000L,
        processingTimeBn = "২৪ ঘণ্টা",
        feeNoteBn = "কোনো চার্জ নেই"
    ),
    NAGAD(
        key = "Nagad",
        labelBn = "নগদ (Nagad)",
        accountLabelBn = "নগদ পার্সোনাল নম্বর",
        accountHint = "018XXXXXXXX",
        minCoins = 2000L,
        processingTimeBn = "২৪ ঘণ্টা",
        feeNoteBn = "কোনো চার্জ নেই"
    ),
    ROCKET(
        key = "Rocket",
        labelBn = "রকেট (Rocket)",
        accountLabelBn = "রকেট অ্যাকাউন্ট নম্বর",
        accountHint = "019XXXXXXXX",
        minCoins = 5000L,
        processingTimeBn = "২৪-৪৮ ঘণ্টা",
        feeNoteBn = "ন্যূনতম ৳৫০"
    ),
    MOBILE_RECHARGE(
        key = "MobileRecharge",
        labelBn = "মোবাইল রিচার্জ",
        accountLabelBn = "মোবাইল নম্বর",
        accountHint = "01XXXXXXXXX",
        minCoins = 1000L,
        processingTimeBn = "৬-১২ ঘণ্টা",
        feeNoteBn = "সব অপারেটর"
    ),
    BINANCE(
        key = "Binance",
        labelBn = "Binance USDT",
        accountLabelBn = "Binance Pay ID / ইমেইল",
        accountHint = "Pay ID অথবা ইমেইল",
        minCoins = 10000L,
        processingTimeBn = "২৪-৪৮ ঘণ্টা",
        feeNoteBn = "TRC20 / Pay ID"
    ),
    PAYPAL(
        key = "PayPal",
        labelBn = "PayPal",
        accountLabelBn = "PayPal ইমেইল ঠিকানা",
        accountHint = "you@email.com",
        minCoins = 15000L,
        processingTimeBn = "৪৮ ঘণ্টা",
        feeNoteBn = "আন্তর্জাতিক পেমেন্ট"
    );

    companion object {
        fun fromKey(raw: String): PaymentMethod =
            entries.firstOrNull { it.key.equals(raw, ignoreCase = true) } ?: BKASH
    }
}

data class OfferTask(
    val key: String,
    val title: String,
    val subtitle: String,
    val category: TaskCategory,
    val coins: Long,
    val waitSeconds: Int,
    val dailyLimit: Int,
    val isFeatured: Boolean
)

@Keep
@IgnoreExtraProperties
data class AppConfig(
    @DocumentId val docId: String = "global",
    val adsEnabled: Boolean = true,
    val adsterraEnabled: Boolean = true,
    val adsterraBannerCode: String = "",
    val adsterraDirectLink: String = RewardConfig.DIRECT_OFFER_URL,
    val mandatoryAdSeconds: Long = 15L,
    val bonusTaskCoins: Long = 60L,
    val globalWithdrawEnabled: Boolean = true,
    val enabledPaymentMethods: List<String> = PaymentMethod.entries.map { it.key },
    val coinsPerBdt: Long = RewardConfig.DEFAULT_COINS_PER_BDT,
    val minWithdrawCoins: Long = RewardConfig.MIN_WITHDRAW_COINS,
    val noticeBanner: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun isMethodEnabled(method: PaymentMethod): Boolean =
        enabledPaymentMethods.any { it.equals(method.key, ignoreCase = true) }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val docId: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val coinBalance: Long = 0L,
    val totalEarnedCoins: Long = 0L,
    val totalWithdrawnCoins: Long = 0L,
    val streakDays: Long = 0L,
    val completedTasksCount: Long = 0L,
    val referralCode: String = "",
    val referredCount: Long = 0L,
    val lastCheckInDate: String = "",
    val savedMethod: String = "",
    val savedAccount: String = "",
    val withdrawBlocked: Boolean = false,
    val accountBlocked: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class RewardTransaction(
    @DocumentId val docId: String = "",
    val userId: String = "",
    val title: String = "",
    val subtitle: String = "",
    val type: String = TransactionType.EARN.name,
    val coins: Long = 0L,
    val status: String = RewardStatus.COMPLETED.name,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WithdrawalRequest(
    @DocumentId val docId: String = "",
    val userId: String = "",
    val userName: String = "",
    val userEmail: String = "",
    val method: String = PaymentMethod.BKASH.key,
    val accountInfo: String = "",
    val accountName: String = "",
    val coinsRequested: Long = 0L,
    val amountBdt: Double = 0.0,
    val amountUsd: Double = 0.0,
    val status: String = RewardStatus.PENDING.name,
    val adminNote: String = "",
    val referenceCode: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TaskClaimLog(
    @DocumentId val docId: String = "",
    val userId: String = "",
    val taskKey: String = "",
    val taskTitle: String = "",
    val dateKey: String = "",
    val coinsAwarded: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

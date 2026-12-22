package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CurrencyBitcoin
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PauseCircle
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.OfferTask
import com.example.model.PaymentMethod
import com.example.model.RewardConfig
import com.example.model.RewardStatus
import com.example.model.RewardTransaction
import com.example.model.TransactionType
import com.example.ui.theme.BinanceAccent
import com.example.ui.theme.BkashAccent
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.NagadAccent
import com.example.ui.theme.PayPalAccent
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.RechargeAccent
import com.example.ui.theme.RocketAccent
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusErrorContainer
import com.example.ui.theme.StatusPending
import com.example.ui.theme.StatusPendingContainer
import com.example.ui.theme.StatusProcessing
import com.example.ui.theme.StatusProcessingContainer
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusSuccessContainer
import com.google.firebase.Timestamp
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale

fun openDirectOfferLink(context: Context, url: String = RewardConfig.DIRECT_OFFER_URL): Boolean {
    return try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        true
    } catch (_: Exception) {
        copyToClipboard(context, "TakaReward Direct Link", url, "ব্রাউজার খোলা যায়নি, লিংকটি কপি হয়েছে")
        false
    }
}

fun copyToClipboard(
    context: Context,
    label: String,
    text: String,
    toastMessage: String = "কপি হয়েছে"
) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
    Toast.makeText(context, toastMessage, Toast.LENGTH_SHORT).show()
}

fun shareReferralCode(context: Context, code: String, directLink: String = RewardConfig.DIRECT_OFFER_URL) {
    val message = buildString {
        append("TakaReward-এ যোগ দিয়ে বিজ্ঞাপন ও ডাইরেক্ট অফার থেকে কয়েন আয় করুন!\n")
        append("রেফারেল কোড: $code\n")
        append("সরাসরি অফার লিংক: $directLink")
    }
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, message)
    }
    try {
        context.startActivity(Intent.createChooser(intent, "রেফারেল শেয়ার করুন"))
    } catch (_: Exception) {
        copyToClipboard(context, "Referral", message, "শেয়ার টেক্সট কপি হয়েছে")
    }
}

fun formatNumber(value: Long): String =
    NumberFormat.getIntegerInstance(Locale.US).format(value)

fun formatBdt(amount: Double): String =
    String.format(Locale.US, "৳%.2f", amount)

fun formatUsd(amount: Double): String =
    String.format(Locale.US, "$%.2f", amount)

fun formatTimestamp(timestamp: Timestamp?): String {
    val date = timestamp?.toDate() ?: return "এইমাত্র"
    return SimpleDateFormat("dd MMM, hh:mm a", Locale.US).format(date)
}

fun paymentAccent(method: PaymentMethod): Color = when (method) {
    PaymentMethod.BKASH -> BkashAccent
    PaymentMethod.NAGAD -> NagadAccent
    PaymentMethod.ROCKET -> RocketAccent
    PaymentMethod.MOBILE_RECHARGE -> RechargeAccent
    PaymentMethod.BINANCE -> BinanceAccent
    PaymentMethod.PAYPAL -> PayPalAccent
}

fun paymentIcon(method: PaymentMethod): ImageVector = when (method) {
    PaymentMethod.BKASH,
    PaymentMethod.NAGAD,
    PaymentMethod.ROCKET -> Icons.Rounded.AccountBalanceWallet
    PaymentMethod.MOBILE_RECHARGE -> Icons.Rounded.Smartphone
    PaymentMethod.BINANCE -> Icons.Rounded.CurrencyBitcoin
    PaymentMethod.PAYPAL -> Icons.Rounded.Payments
}

@Composable
fun StatusBadge(status: RewardStatus) {
    val (bg, fg) = when (status) {
        RewardStatus.COMPLETED -> StatusSuccessContainer to StatusSuccess
        RewardStatus.PENDING -> StatusPendingContainer to StatusPending
        RewardStatus.PROCESSING -> StatusProcessingContainer to StatusProcessing
        RewardStatus.REJECTED -> StatusErrorContainer to StatusError
    }
    Surface(
        shape = RoundedCornerShape(50),
        color = bg
    ) {
        Text(
            text = status.labelBn,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun OfferTaskCard(
    task: OfferTask,
    awardCoins: Long,
    requiredSeconds: Int,
    claimedTodayCount: Int,
    adsEnabled: Boolean,
    isBlocked: Boolean,
    onStartAdWatch: (OfferTask) -> Unit,
    modifier: Modifier = Modifier
) {
    val isLimitReached = claimedTodayCount >= task.dailyLimit
    val canStart = adsEnabled && !isBlocked && !isLimitReached

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        shadowElevation = if (task.isFeatured && canStart) 3.dp else 1.dp,
        border = BorderStroke(
            width = 1.dp,
            color = when {
                task.isFeatured && canStart -> GoldBright.copy(alpha = 0.75f)
                else -> MaterialTheme.colorScheme.outlineVariant
            }
        ),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.Top,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (task.isFeatured) GoldContainer else MaterialTheme.colorScheme.primaryContainer
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (task.isFeatured) Icons.Rounded.Star else Icons.Rounded.Bolt,
                        contentDescription = null,
                        tint = if (task.isFeatured) GoldDeep else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = task.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (task.isFeatured) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = GoldContainer
                            ) {
                                Text(
                                    text = "টপ",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GoldDeep,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = task.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "+$awardCoins",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "কয়েন",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = GoldContainer
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Timer,
                            contentDescription = null,
                            modifier = Modifier.size(13.dp),
                            tint = GoldDeep
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "বাধ্যতামূলক $requiredSeconds সেকেন্ড",
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldDeep,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                Text(
                    text = "আজ: $claimedTodayCount/${task.dailyLimit}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            when {
                isBlocked -> {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = StatusErrorContainer,
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Rounded.PauseCircle, null, tint = StatusError, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("অ্যাকাউন্ট ব্লক করা হয়েছে", style = MaterialTheme.typography.labelLarge, color = StatusError)
                        }
                    }
                }
                !adsEnabled -> {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Rounded.PauseCircle, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("বিজ্ঞাপন সাময়িকভাবে বন্ধ", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                isLimitReached -> {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = StatusSuccessContainer,
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Rounded.CheckCircle, null, tint = StatusSuccess, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("আজকের লিমিট সম্পন্ন", style = MaterialTheme.typography.labelLarge, color = StatusSuccess)
                        }
                    }
                }
                else -> {
                    Button(
                        onClick = { onStartAdWatch(task) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldPrimary,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("start_ad_${task.key}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayCircle,
                            contentDescription = null,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "বিজ্ঞাপন দেখুন ও আয় করুন (+$awardCoins)",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TransactionRowCard(
    tx: RewardTransaction,
    modifier: Modifier = Modifier
) {
    val type = TransactionType.fromRaw(tx.type)
    val status = RewardStatus.fromRaw(tx.status)
    val isDebit = type == TransactionType.WITHDRAW

    val (icon, tint, iconBg) = when (type) {
        TransactionType.EARN -> Triple(Icons.Rounded.Bolt, EmeraldPrimary, MaterialTheme.colorScheme.primaryContainer)
        TransactionType.BONUS -> Triple(Icons.Rounded.CardGiftcard, GoldDeep, GoldContainer)
        TransactionType.CHECK_IN -> Triple(Icons.Rounded.CheckCircle, StatusSuccess, StatusSuccessContainer)
        TransactionType.REFERRAL -> Triple(Icons.Rounded.GroupAdd, StatusProcessing, StatusProcessingContainer)
        TransactionType.WITHDRAW -> Triple(Icons.Rounded.PhoneAndroid, StatusError, StatusErrorContainer)
        TransactionType.ADMIN_ADJUST -> Triple(Icons.Rounded.AdminPanelSettings, GoldDeep, GoldContainer)
        TransactionType.REFUND -> Triple(Icons.Rounded.Replay, StatusSuccess, StatusSuccessContainer)
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = type.labelBn,
                    tint = tint,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tx.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (tx.subtitle.isNotBlank()) {
                        "${tx.subtitle} • ${formatTimestamp(tx.createdAt)}"
                    } else {
                        "${type.labelBn} • ${formatTimestamp(tx.createdAt)}"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${if (isDebit) "-" else "+"}${formatNumber(tx.coins)}",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = if (isDebit) StatusError else StatusSuccess
                )
                Spacer(modifier = Modifier.height(3.dp))
                StatusBadge(status = status)
            }
        }
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = EmeraldDeep,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Policy
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AppConfig
import com.example.model.PaymentMethod
import com.example.model.RewardConfig
import com.example.model.RewardStatus
import com.example.model.UserProfile
import com.example.model.WithdrawalRequest
import com.example.ui.components.AdsterraBannerView
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StatusBadge
import com.example.ui.components.copyToClipboard
import com.example.ui.components.formatBdt
import com.example.ui.components.formatNumber
import com.example.ui.components.formatTimestamp
import com.example.ui.components.formatUsd
import com.example.ui.components.paymentAccent
import com.example.ui.components.paymentIcon
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusErrorContainer

@Composable
fun WalletScreen(
    profile: UserProfile?,
    appConfig: AppConfig,
    withdrawals: List<WithdrawalRequest>,
    isBusy: Boolean,
    onSubmitWithdrawal: (
        method: PaymentMethod,
        accountInfo: String,
        accountName: String,
        coins: Long,
        onSuccess: (String) -> Unit
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val balance = profile?.coinBalance ?: 0L
    val totalWithdrawn = profile?.totalWithdrawnCoins ?: 0L
    val isWithdrawBlockedByUser = profile?.withdrawBlocked == true || profile?.accountBlocked == true
    val isGlobalEnabled = appConfig.globalWithdrawEnabled
    val coinsPerBdt = appConfig.coinsPerBdt.coerceAtLeast(1L)

    var selectedMethod by remember { mutableStateOf(PaymentMethod.BKASH) }
    var accountInput by remember { mutableStateOf("") }
    var accountNameInput by remember { mutableStateOf("") }
    var coinsInput by remember { mutableStateOf(appConfig.minWithdrawCoins.toString()) }
    var validationError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(profile?.savedMethod, profile?.savedAccount) {
        if (!profile?.savedMethod.isNullOrBlank() && accountInput.isBlank()) {
            selectedMethod = PaymentMethod.fromKey(profile.savedMethod)
        }
        if (!profile?.savedAccount.isNullOrBlank() && accountInput.isBlank()) {
            accountInput = profile.savedAccount
        }
        if (!profile?.displayName.isNullOrBlank() && accountNameInput.isBlank()) {
            accountNameInput = profile.displayName
        }
    }

    val effectiveMinCoins = maxOf(selectedMethod.minCoins, appConfig.minWithdrawCoins)
    val isMethodEnabled = appConfig.isMethodEnabled(selectedMethod)
    val parsedCoins = coinsInput.trim().toLongOrNull() ?: 0L
    val bdtValue = RewardConfig.coinsToBdt(parsedCoins, coinsPerBdt)
    val usdValue = RewardConfig.coinsToUsd(parsedCoins, coinsPerBdt)
    val activeDirectLink = appConfig.adsterraDirectLink.ifBlank { RewardConfig.DIRECT_OFFER_URL }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = "ওয়ালেট ও পেমেন্ট উইথড্রো",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "$coinsPerBdt কয়েন = ৳১.০০ • নিরাপদ ও দ্রুত উইথড্রো রিকোয়েস্ট",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (isWithdrawBlockedByUser || !isGlobalEnabled) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = StatusErrorContainer,
                        border = BorderStroke(1.dp, StatusError.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Block, null, tint = StatusError)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = when {
                                    profile?.accountBlocked == true -> "আপনার অ্যাকাউন্টটি অ্যাডমিন ব্লক করেছেন।"
                                    profile?.withdrawBlocked == true -> "আপনার অ্যাকাউন্টের পেমেন্ট উইথড্রো সাময়িক ব্লক করা হয়েছে।"
                                    else -> "অ্যাডমিন সাময়িকভাবে পেমেন্ট উইথড্রো সেবা বন্ধ রেখেছেন।"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = StatusError,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // Balance Overview Card
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = EmeraldDeep,
                    shadowElevation = 6.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(listOf(EmeraldDeep, EmeraldPrimary))
                            )
                            .padding(20.dp)
                    ) {
                        Column {
                            Text(
                                text = "উইথড্রোযোগ্য ব্যালেন্স",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = formatNumber(balance),
                                    style = MaterialTheme.typography.displayMedium,
                                    color = Color.White
                                )
                                Text(
                                    text = "কয়েন",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = GoldBright,
                                    modifier = Modifier.padding(bottom = 4.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${formatBdt(RewardConfig.coinsToBdt(balance, coinsPerBdt))}  •  ${formatUsd(RewardConfig.coinsToUsd(balance, coinsPerBdt))}",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = PlusJakartaSansFontFamily
                                ),
                                color = GoldBright
                            )

                            Spacer(modifier = Modifier.height(14.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = "মোট উইথড্রো",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.72f)
                                    )
                                    Text(
                                        text = "${formatNumber(totalWithdrawn)} কয়েন",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = PlusJakartaSansFontFamily
                                        ),
                                        color = Color.White
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "প্রসেসিং সময়",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.72f)
                                    )
                                    Text(
                                        text = selectedMethod.processingTimeBn,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = GoldBright
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (appConfig.adsEnabled && appConfig.adsterraEnabled) {
                item {
                    AdsterraBannerView(
                        bannerCode = appConfig.adsterraBannerCode,
                        directLink = activeDirectLink
                    )
                }
            }

            // Payment Method Selection Grid
            item {
                Text(
                    text = "পেমেন্ট মাধ্যম নির্বাচন করুন",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    PaymentMethod.entries.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            pair.forEach { method ->
                                val isSelected = selectedMethod == method
                                val enabled = appConfig.isMethodEnabled(method)
                                val accent = if (enabled) paymentAccent(method) else Color.Gray
                                Surface(
                                    onClick = {
                                        selectedMethod = method
                                        validationError = null
                                    },
                                    shape = RoundedCornerShape(16.dp),
                                    color = when {
                                        !enabled -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                        isSelected -> MaterialTheme.colorScheme.primaryContainer
                                        else -> MaterialTheme.colorScheme.surface
                                    },
                                    border = BorderStroke(
                                        width = if (isSelected && enabled) 2.dp else 1.dp,
                                        color = if (isSelected && enabled) accent else MaterialTheme.colorScheme.outlineVariant
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("payment_method_${method.key}")
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .clip(CircleShape)
                                                    .background(accent.copy(alpha = 0.14f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = paymentIcon(method),
                                                    contentDescription = method.labelBn,
                                                    tint = accent,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                            if (!enabled) {
                                                Surface(shape = RoundedCornerShape(50), color = StatusErrorContainer) {
                                                    Text(
                                                        "বন্ধ",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = StatusError,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                            } else if (isSelected) {
                                                Icon(
                                                    imageVector = Icons.Rounded.CheckCircle,
                                                    contentDescription = "নির্বাচিত",
                                                    tint = accent,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = method.labelBn,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "ন্যূনতম ${formatBdt(RewardConfig.coinsToBdt(maxOf(method.minCoins, appConfig.minWithdrawCoins), coinsPerBdt))}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Withdrawal Form Card
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "উইথড্রো ফর্ম",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (isMethodEnabled) GoldContainer else StatusErrorContainer
                            ) {
                                Text(
                                    text = if (isMethodEnabled) selectedMethod.feeNoteBn else "সাময়িক বন্ধ",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isMethodEnabled) GoldDeep else StatusError,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        OutlinedTextField(
                            value = accountInput,
                            onValueChange = {
                                accountInput = it
                                validationError = null
                            },
                            label = { Text(selectedMethod.accountLabelBn) },
                            placeholder = { Text(selectedMethod.accountHint) },
                            leadingIcon = {
                                Icon(
                                    imageVector = paymentIcon(selectedMethod),
                                    contentDescription = null,
                                    tint = paymentAccent(selectedMethod)
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("withdraw_account_input")
                        )

                        OutlinedTextField(
                            value = accountNameInput,
                            onValueChange = {
                                accountNameInput = it
                                validationError = null
                            },
                            label = { Text("অ্যাকাউন্ট হোল্ডারের নাম (ঐচ্ছিক)") },
                            leadingIcon = { Icon(Icons.Rounded.Person, null) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = coinsInput,
                            onValueChange = { input ->
                                if (input.all { it.isDigit() } && input.length <= 7) {
                                    coinsInput = input
                                    validationError = null
                                }
                            },
                            label = { Text("কয়েনের পরিমাণ (ন্যূনতম $effectiveMinCoins)") },
                            leadingIcon = { Icon(Icons.Rounded.AccountBalanceWallet, null) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("withdraw_coins_input")
                        )

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(RewardConfig.presetWithdrawCoins) { preset ->
                                FilterChip(
                                    selected = parsedCoins == preset,
                                    onClick = {
                                        coinsInput = preset.toString()
                                        validationError = null
                                    },
                                    label = {
                                        Text(
                                            text = "${formatBdt(RewardConfig.coinsToBdt(preset, coinsPerBdt))} (${formatNumber(preset)})",
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = EmeraldPrimary,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "আপনি পাবেন (আনুমানিক)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${formatBdt(bdtValue)}  (${formatUsd(usdValue)})",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = EmeraldPrimary
                                )
                            }
                        }

                        if (!validationError.isNullOrBlank()) {
                            Text(
                                text = validationError.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = StatusError
                            )
                        }

                        Button(
                            onClick = {
                                val trimmedAccount = accountInput.trim()
                                when {
                                    isWithdrawBlockedByUser ->
                                        validationError = "আপনার অ্যাকাউন্ট থেকে পেমেন্ট ব্লক করা হয়েছে"
                                    !isGlobalEnabled ->
                                        validationError = "পেমেন্ট উইথড্রো সাময়িকভাবে বন্ধ আছে"
                                    !isMethodEnabled ->
                                        validationError = "${selectedMethod.labelBn} বর্তমানে বন্ধ রয়েছে"
                                    trimmedAccount.length < 5 ->
                                        validationError = "সঠিক ${selectedMethod.accountLabelBn} লিখুন"
                                    parsedCoins < effectiveMinCoins ->
                                        validationError = "${selectedMethod.labelBn}-এর জন্য ন্যূনতম $effectiveMinCoins কয়েন প্রয়োজন"
                                    parsedCoins > balance ->
                                        validationError = "আপনার ওয়ালেটে পর্যাপ্ত কয়েন নেই (বর্তমান: $balance)"
                                    else -> {
                                        validationError = null
                                        onSubmitWithdrawal(
                                            selectedMethod,
                                            trimmedAccount,
                                            accountNameInput.trim(),
                                            parsedCoins
                                        ) {
                                            coinsInput = effectiveMinCoins.toString()
                                        }
                                    }
                                }
                            },
                            enabled = !isBusy && !isWithdrawBlockedByUser && isGlobalEnabled && isMethodEnabled,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldPrimary,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("withdraw_submit_button")
                        ) {
                            if (isBusy) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(Icons.Rounded.Send, null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("উইথড্রো রিকোয়েস্ট পাঠান", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }

            // Payment Policy
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Policy, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("পেমেন্ট ও উইথড্রো বিষয়বস্তু", style = MaterialTheme.typography.titleMedium)
                        }
                        PolicyRow(Icons.Rounded.Schedule, "সাধারণত ${RewardConfig.PROCESSING_WINDOW_HOURS}-এর মধ্যে রিকোয়েস্ট যাচাই ও প্রসেস করা হয়।")
                        PolicyRow(Icons.Rounded.VerifiedUser, "বাতিলকৃত রিকোয়েস্টের কয়েন স্বয়ংক্রিয়ভাবে আপনার ওয়ালেটে রিফান্ড হবে।")
                        PolicyRow(Icons.Rounded.AccountBalanceWallet, "কনভার্সন রেট: $coinsPerBdt কয়েন = ৳১.০০ (১২০ টাকা ≈ $১.০০)।")
                    }
                }
            }

            // Withdrawal History
            item {
                Text("উইথড্রো ইতিহাস", style = MaterialTheme.typography.titleLarge)
            }

            if (withdrawals.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.History,
                        title = "এখনো কোনো উইথড্রো রিকোয়েস্ট নেই",
                        subtitle = "কয়েন সংগ্রহ করে উপরের ফর্ম থেকে প্রথম রিকোয়েস্ট পাঠান"
                    )
                }
            } else {
                items(withdrawals, key = { it.docId.ifBlank { it.referenceCode } }) { wd ->
                    WithdrawalHistoryCard(
                        request = wd,
                        onCopyRef = {
                            copyToClipboard(context, "Reference Code", wd.referenceCode, "রেফারেন্স কোড কপি হয়েছে")
                        }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun PolicyRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String
) {
    Row(verticalAlignment = Alignment.Top) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 2.dp).size(16.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun WithdrawalHistoryCard(
    request: WithdrawalRequest,
    onCopyRef: () -> Unit
) {
    val method = PaymentMethod.fromKey(request.method)
    val accent = paymentAccent(method)
    val status = RewardStatus.fromRaw(request.status)

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier.size(42.dp).clip(CircleShape).background(accent.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(paymentIcon(method), method.labelBn, tint = accent, modifier = Modifier.size(20.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(method.labelBn, style = MaterialTheme.typography.titleSmall)
                    Text(
                        request.accountInfo,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        formatBdt(request.amountBdt),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    StatusBadge(status = status)
                }
            }
            if (request.adminNote.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "অ্যাডমিন নোট: ${request.adminNote}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "${formatNumber(request.coinsRequested)} কয়েন • ${formatTimestamp(request.createdAt)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        request.referenceCode,
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = PlusJakartaSansFontFamily),
                        color = MaterialTheme.colorScheme.primary
                    )
                    IconButton(onClick = onCopyRef) {
                        Icon(Icons.Rounded.ContentCopy, "রেফারেন্স কপি", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

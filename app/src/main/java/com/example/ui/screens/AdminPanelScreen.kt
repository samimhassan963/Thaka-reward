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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.AppConfig
import com.example.model.PaymentMethod
import com.example.model.RewardStatus
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.model.WithdrawalRequest
import com.example.ui.components.AdsterraBannerView
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StatusBadge
import com.example.ui.components.copyToClipboard
import com.example.ui.components.formatBdt
import com.example.ui.components.formatNumber
import com.example.ui.components.formatTimestamp
import com.example.ui.components.paymentAccent
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusErrorContainer
import com.example.ui.theme.StatusProcessing
import com.example.ui.theme.StatusSuccess
import com.example.viewmodel.AdminViewModel

@Composable
fun AdminPanelScreen(
    adminViewModel: AdminViewModel,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val config by adminViewModel.appConfig.collectAsStateWithLifecycle()
    val withdrawalsState by adminViewModel.allWithdrawals.collectAsStateWithLifecycle()
    val usersState by adminViewModel.allUsers.collectAsStateWithLifecycle()
    val isBusy by adminViewModel.isBusy.collectAsStateWithLifecycle()

    val withdrawals = (withdrawalsState as? UiState.Success)?.data.orEmpty()
    val users = (usersState as? UiState.Success)?.data.orEmpty()
    val pendingCount = remember(withdrawals) {
        withdrawals.count { it.status == RewardStatus.PENDING.name }
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("কন্ট্রোল ও Adsterra", "পেমেন্ট ($pendingCount)", "ইউজার (${users.size})")

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 780.dp)
        ) {
            // Luxury Admin Header
            Surface(
                color = EmeraldDeep,
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(listOf(EmeraldDeep, EmeraldPrimary))
                        )
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(GoldBright.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AdminPanelSettings,
                                contentDescription = "অ্যাডমিন প্যানেল",
                                tint = GoldBright,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "অ্যাডমিন কন্ট্রোল প্যানেল",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White
                            )
                            Text(
                                text = "পেমেন্ট, এড, Adsterra ব্যানার ও কয়েন নিয়ন্ত্রণ",
                                style = MaterialTheme.typography.labelSmall,
                                color = GoldBright
                            )
                        }
                        IconButton(onClick = onClose) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "বন্ধ করুন",
                                tint = Color.White
                            )
                        }
                    }
                }
            }

            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                tabs.forEachIndexed { idx, label ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        modifier = Modifier.testTag("admin_tab_$idx")
                    )
                }
            }

            when (selectedTab) {
                0 -> AdminControlsTab(
                    config = config,
                    usersCount = users.size,
                    pendingWithdrawals = pendingCount,
                    totalBalanceCoins = users.sumOf { it.coinBalance },
                    isBusy = isBusy,
                    onSaveConfig = adminViewModel::saveConfig
                )
                1 -> AdminWithdrawalsTab(
                    withdrawals = withdrawals,
                    isBusy = isBusy,
                    onUpdateStatus = adminViewModel::updateWithdrawalStatus
                )
                2 -> AdminUsersTab(
                    users = users,
                    isBusy = isBusy,
                    onAdjustCoins = adminViewModel::adjustUserCoins,
                    onToggleBlocks = adminViewModel::toggleUserBlocks
                )
            }
        }
    }
}

@Composable
private fun AdminControlsTab(
    config: AppConfig,
    usersCount: Int,
    pendingWithdrawals: Int,
    totalBalanceCoins: Long,
    isBusy: Boolean,
    onSaveConfig: (AppConfig) -> Unit
) {
    var adsEnabled by remember { mutableStateOf(config.adsEnabled) }
    var adsterraEnabled by remember { mutableStateOf(config.adsterraEnabled) }
    var globalWithdrawEnabled by remember { mutableStateOf(config.globalWithdrawEnabled) }
    var mandatorySeconds by remember { mutableStateOf(config.mandatoryAdSeconds.toFloat()) }
    var bonusCoinsInput by remember { mutableStateOf(config.bonusTaskCoins.toString()) }
    var coinsPerBdtInput by remember { mutableStateOf(config.coinsPerBdt.toString()) }
    var minWithdrawInput by remember { mutableStateOf(config.minWithdrawCoins.toString()) }
    var directLinkInput by remember { mutableStateOf(config.adsterraDirectLink) }
    var adsterraCodeInput by remember { mutableStateOf(config.adsterraBannerCode) }
    var noticeBannerInput by remember { mutableStateOf(config.noticeBanner) }
    var enabledMethods by remember { mutableStateOf(config.enabledPaymentMethods.toSet()) }

    LaunchedEffect(config) {
        adsEnabled = config.adsEnabled
        adsterraEnabled = config.adsterraEnabled
        globalWithdrawEnabled = config.globalWithdrawEnabled
        mandatorySeconds = config.mandatoryAdSeconds.toFloat().coerceIn(5f, 180f)
        bonusCoinsInput = config.bonusTaskCoins.toString()
        coinsPerBdtInput = config.coinsPerBdt.toString()
        minWithdrawInput = config.minWithdrawCoins.toString()
        directLinkInput = config.adsterraDirectLink
        adsterraCodeInput = config.adsterraBannerCode
        noticeBannerInput = config.noticeBanner
        enabledMethods = config.enabledPaymentMethods.toSet()
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // KPI Summary Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AdminKpiCard(
                    title = "মোট ইউজার",
                    value = "$usersCount",
                    modifier = Modifier.weight(1f)
                )
                AdminKpiCard(
                    title = "পেন্ডিং পেমেন্ট",
                    value = "$pendingWithdrawals",
                    highlight = pendingWithdrawals > 0,
                    modifier = Modifier.weight(1f)
                )
                AdminKpiCard(
                    title = "মোট কয়েন",
                    value = formatNumber(totalBalanceCoins),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Master Switches Card
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Tune, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("মাস্টার কন্ট্রোল", style = MaterialTheme.typography.titleMedium)
                    }

                    AdminSwitchRow(
                        title = "সব বিজ্ঞাপন ও অফার চালু",
                        subtitle = "বন্ধ করলে কেউ এড দেখতে বা টাস্ক কয়েন নিতে পারবে না",
                        checked = adsEnabled,
                        onCheckedChange = { adsEnabled = it }
                    )
                    AdminSwitchRow(
                        title = "Adsterra ব্যানার এড চালু",
                        subtitle = "হোম, টাস্ক, ওয়ালেট ও এড ভিউয়ারে ব্যানার দেখাবে",
                        checked = adsterraEnabled,
                        onCheckedChange = { adsterraEnabled = it }
                    )
                    AdminSwitchRow(
                        title = "গ্লোবাল পেমেন্ট উইথড্রো চালু",
                        subtitle = "বন্ধ করলে সব ইউজারের উইথড্রো সাময়িকভাবে ব্লক হবে",
                        checked = globalWithdrawEnabled,
                        onCheckedChange = { globalWithdrawEnabled = it }
                    )
                }
            }
        }

        // Countdown & Reward Coin Settings
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Settings, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("কাউন্টডাউন ও কয়েন রেট", style = MaterialTheme.typography.titleMedium)
                    }

                    Text(
                        text = "বাধ্যতামূলক বিজ্ঞাপন দেখার সময়: ${mandatorySeconds.toInt()} সেকেন্ড",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Slider(
                        value = mandatorySeconds,
                        onValueChange = { mandatorySeconds = it },
                        valueRange = 5f..120f,
                        colors = SliderDefaults.colors(
                            thumbColor = GoldDeep,
                            activeTrackColor = EmeraldPrimary
                        )
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = bonusCoinsInput,
                            onValueChange = { if (it.all { ch -> ch.isDigit() }) bonusCoinsInput = it },
                            label = { Text("টাস্ক কয়েন") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = coinsPerBdtInput,
                            onValueChange = { if (it.all { ch -> ch.isDigit() }) coinsPerBdtInput = it },
                            label = { Text("কয়েন = ৳১") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    OutlinedTextField(
                        value = minWithdrawInput,
                        onValueChange = { if (it.all { ch -> ch.isDigit() }) minWithdrawInput = it },
                        label = { Text("ন্যূনতম উইথড্রো কয়েন") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = noticeBannerInput,
                        onValueChange = { noticeBannerInput = it },
                        label = { Text("হোম স্ক্রিন নোটিশ / ঘোষণা") },
                        placeholder = { Text("যেমন: আজকে সব পেমেন্ট ২৪ ঘণ্টায় সম্পন্ন হচ্ছে!") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 2
                    )
                }
            }
        }

        // Adsterra Network Banner & Direct Link Card
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, GoldBright.copy(alpha = 0.7f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Campaign, contentDescription = null, tint = GoldDeep)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Adsterra Network এড সেটিংস", style = MaterialTheme.typography.titleMedium)
                    }

                    OutlinedTextField(
                        value = directLinkInput,
                        onValueChange = { directLinkInput = it },
                        label = { Text("Direct Link URL (Adsterra / Offer)") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = adsterraCodeInput,
                        onValueChange = { adsterraCodeInput = it },
                        label = { Text("Adsterra Banner Script / HTML কোড") },
                        placeholder = {
                            Text("এখানে আপনার Adsterra <script>...</script> ব্যানার কোড পেস্ট করুন")
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp),
                        maxLines = 6
                    )

                    Text(
                        text = "লাইভ ব্যানার প্রিভিউ:",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    AdsterraBannerView(
                        bannerCode = adsterraCodeInput,
                        directLink = directLinkInput
                    )
                }
            }
        }

        // Payment Methods Toggles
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
                        Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("পেমেন্ট অপশন চালু / বন্ধ করুন", style = MaterialTheme.typography.titleMedium)
                    }

                    PaymentMethod.entries.forEach { method ->
                        val active = enabledMethods.contains(method.key)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(paymentAccent(method))
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = method.labelBn,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }
                            Switch(
                                checked = active,
                                onCheckedChange = { checked ->
                                    enabledMethods = if (checked) {
                                        enabledMethods + method.key
                                    } else {
                                        enabledMethods - method.key
                                    }
                                },
                                colors = SwitchDefaults.colors(checkedTrackColor = EmeraldPrimary)
                            )
                        }
                    }
                }
            }
        }

        // Save Config CTA
        item {
            Button(
                onClick = {
                    val updated = AppConfig(
                        adsEnabled = adsEnabled,
                        adsterraEnabled = adsterraEnabled,
                        adsterraBannerCode = adsterraCodeInput.trim(),
                        adsterraDirectLink = directLinkInput.trim(),
                        mandatoryAdSeconds = mandatorySeconds.toLong().coerceIn(5L, 180L),
                        bonusTaskCoins = (bonusCoinsInput.toLongOrNull() ?: 60L).coerceIn(5L, 500L),
                        globalWithdrawEnabled = globalWithdrawEnabled,
                        enabledPaymentMethods = enabledMethods.toList(),
                        coinsPerBdt = (coinsPerBdtInput.toLongOrNull() ?: 100L).coerceIn(1L, 10000L),
                        minWithdrawCoins = (minWithdrawInput.toLongOrNull() ?: 1000L).coerceIn(100L, 500000L),
                        noticeBanner = noticeBannerInput.trim()
                    )
                    onSaveConfig(updated)
                },
                enabled = !isBusy,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GoldBright,
                    contentColor = EmeraldDeep
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("admin_save_config_button")
            ) {
                Icon(Icons.Rounded.Save, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "সব সেটিংস সংরক্ষণ করুন",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun AdminWithdrawalsTab(
    withdrawals: List<WithdrawalRequest>,
    isBusy: Boolean,
    onUpdateStatus: (WithdrawalRequest, RewardStatus, String) -> Unit
) {
    val context = LocalContext.current
    var filterStatus by remember { mutableStateOf<RewardStatus?>(RewardStatus.PENDING) }
    var actionTarget by remember { mutableStateOf<Pair<WithdrawalRequest, RewardStatus>?>(null) }
    var noteInput by remember { mutableStateOf("") }

    val filtered = remember(withdrawals, filterStatus) {
        if (filterStatus == null) withdrawals
        else withdrawals.filter { it.status == filterStatus?.name }
    }

    actionTarget?.let { (request, targetStatus) ->
        AlertDialog(
            onDismissRequest = { actionTarget = null },
            title = {
                Text(
                    when (targetStatus) {
                        RewardStatus.COMPLETED -> "পেমেন্ট অনুমোদন করবেন?"
                        RewardStatus.PROCESSING -> "প্রসেসিং চিহ্নিত করবেন?"
                        else -> "বাতিল ও কয়েন রিফান্ড করবেন?"
                    }
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${request.accountInfo} • ${formatBdt(request.amountBdt)} (${formatNumber(request.coinsRequested)} কয়েন)")
                    OutlinedTextField(
                        value = noteInput,
                        onValueChange = { noteInput = it },
                        label = { Text("অ্যাডমিন নোট / TrxID (ঐচ্ছিক)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateStatus(request, targetStatus, noteInput)
                        noteInput = ""
                        actionTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (targetStatus == RewardStatus.REJECTED) StatusError else StatusSuccess
                    )
                ) {
                    Text("নিশ্চিত করুন")
                }
            },
            dismissButton = {
                TextButton(onClick = { actionTarget = null }) { Text("বন্ধ করুন") }
            }
        )
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = filterStatus == null,
                        onClick = { filterStatus = null },
                        label = { Text("সব (${withdrawals.size})") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldPrimary,
                            selectedLabelColor = Color.White
                        )
                    )
                }
                items(RewardStatus.entries) { status ->
                    val count = withdrawals.count { it.status == status.name }
                    FilterChip(
                        selected = filterStatus == status,
                        onClick = { filterStatus = status },
                        label = { Text("${status.labelBn} ($count)") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldPrimary,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.AccountBalanceWallet,
                    title = "এই তালিকায় কোনো উইথড্রো রিকোয়েস্ট নেই",
                    subtitle = "ইউজাররা রিকোয়েস্ট পাঠালে এখানে সরাসরি দেখা যাবে"
                )
            }
        } else {
            items(filtered, key = { it.docId.ifBlank { it.referenceCode } }) { request ->
                val method = PaymentMethod.fromKey(request.method)
                val status = RewardStatus.fromRaw(request.status)
                val isActionable = status == RewardStatus.PENDING || status == RewardStatus.PROCESSING

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${method.labelBn} • ${formatBdt(request.amountBdt)}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = paymentAccent(method)
                                )
                                Text(
                                    text = "${request.userName.ifBlank { "ইউজার" }} • ${formatNumber(request.coinsRequested)} কয়েন",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            StatusBadge(status = status)
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = request.accountInfo,
                                style = MaterialTheme.typography.titleSmall.copy(fontFamily = PlusJakartaSansFontFamily),
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = {
                                    copyToClipboard(context, "Account", request.accountInfo, "নম্বর কপি হয়েছে")
                                }
                            ) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = "কপি", modifier = Modifier.size(18.dp))
                            }
                        }

                        Text(
                            text = "Ref: ${request.referenceCode} • ${formatTimestamp(request.createdAt)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (request.adminNote.isNotBlank()) {
                            Text(
                                text = "নোট: ${request.adminNote}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        if (isActionable) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { actionTarget = request to RewardStatus.COMPLETED },
                                    enabled = !isBusy,
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = StatusSuccess),
                                    modifier = Modifier.weight(1f).height(44.dp)
                                ) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("পেমেন্ট দিন", style = MaterialTheme.typography.labelSmall)
                                }
                                OutlinedButton(
                                    onClick = { actionTarget = request to RewardStatus.PROCESSING },
                                    enabled = !isBusy,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.height(44.dp)
                                ) {
                                    Icon(Icons.Rounded.HourglassTop, contentDescription = null, tint = StatusProcessing, modifier = Modifier.size(16.dp))
                                }
                                OutlinedButton(
                                    onClick = { actionTarget = request to RewardStatus.REJECTED },
                                    enabled = !isBusy,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, StatusError.copy(alpha = 0.6f)),
                                    modifier = Modifier.height(44.dp)
                                ) {
                                    Icon(Icons.Rounded.Block, contentDescription = "বাতিল", tint = StatusError, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminUsersTab(
    users: List<UserProfile>,
    isBusy: Boolean,
    onAdjustCoins: (UserProfile, Long, String) -> Unit,
    onToggleBlocks: (UserProfile, Boolean, Boolean) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var coinDialogUser by remember { mutableStateOf<UserProfile?>(null) }
    var coinDeltaInput by remember { mutableStateOf("100") }
    var coinReasonInput by remember { mutableStateOf("") }
    var isAddMode by remember { mutableStateOf(true) }

    val filteredUsers = remember(users, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) users
        else users.filter {
            it.displayName.lowercase().contains(q) ||
                it.email.lowercase().contains(q) ||
                it.userId.lowercase().contains(q)
        }
    }

    coinDialogUser?.let { target ->
        AlertDialog(
            onDismissRequest = { coinDialogUser = null },
            title = { Text("${target.displayName} - কয়েন সমন্বয়") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("বর্তমান ব্যালেন্স: ${formatNumber(target.coinBalance)} কয়েন")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = isAddMode,
                            onClick = { isAddMode = true },
                            label = { Text("যোগ (+)") },
                            leadingIcon = { Icon(Icons.Rounded.Add, null, modifier = Modifier.size(16.dp)) }
                        )
                        FilterChip(
                            selected = !isAddMode,
                            onClick = { isAddMode = false },
                            label = { Text("কর্তন (-)") },
                            leadingIcon = { Icon(Icons.Rounded.Remove, null, modifier = Modifier.size(16.dp)) }
                        )
                    }
                    OutlinedTextField(
                        value = coinDeltaInput,
                        onValueChange = { if (it.all { ch -> ch.isDigit() }) coinDeltaInput = it },
                        label = { Text("কয়েনের পরিমাণ") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = coinReasonInput,
                        onValueChange = { coinReasonInput = it },
                        label = { Text("কারণ / নোট (ঐচ্ছিক)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val mag = coinDeltaInput.toLongOrNull() ?: 0L
                        if (mag > 0L) {
                            onAdjustCoins(target, if (isAddMode) mag else -mag, coinReasonInput)
                        }
                        coinDialogUser = null
                        coinReasonInput = ""
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                ) {
                    Text("আপডেট করুন")
                }
            },
            dismissButton = {
                TextButton(onClick = { coinDialogUser = null }) { Text("বাতিল") }
            }
        )
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("নাম, ইমেইল বা UID দিয়ে খুঁজুন") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (filteredUsers.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.Group,
                    title = "কোনো ইউজার পাওয়া যায়নি",
                    subtitle = "নতুন ইউজার সাইন ইন করলে এখানে তালিকা দেখা যাবে"
                )
            }
        } else {
            items(filteredUsers, key = { it.userId.ifBlank { it.docId } }) { user ->
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        1.dp,
                        if (user.accountBlocked || user.withdrawBlocked) StatusError.copy(alpha = 0.5f)
                        else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = user.displayName,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = user.email.ifBlank { user.userId },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = GoldContainer
                            ) {
                                Text(
                                    text = "${formatNumber(user.coinBalance)} কয়েন",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = PlusJakartaSansFontFamily
                                    ),
                                    color = GoldDeep,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (user.withdrawBlocked) {
                                Surface(shape = RoundedCornerShape(50), color = StatusErrorContainer) {
                                    Text(
                                        "পেমেন্ট ব্লকড",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = StatusError,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            if (user.accountBlocked) {
                                Surface(shape = RoundedCornerShape(50), color = StatusErrorContainer) {
                                    Text(
                                        "অ্যাকাউন্ট ব্লকড",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = StatusError,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    coinDialogUser = user
                                    isAddMode = true
                                    coinDeltaInput = "100"
                                },
                                enabled = !isBusy,
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                modifier = Modifier.weight(1f).height(42.dp)
                            ) {
                                Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("কয়েন +/-", style = MaterialTheme.typography.labelSmall)
                            }
                            OutlinedButton(
                                onClick = {
                                    onToggleBlocks(user, !user.withdrawBlocked, user.accountBlocked)
                                },
                                enabled = !isBusy,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f).height(42.dp)
                            ) {
                                Text(
                                    text = if (user.withdrawBlocked) "পেমেন্ট চালু" else "পেমেন্ট ব্লক",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (user.withdrawBlocked) StatusSuccess else StatusError
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    onToggleBlocks(user, user.withdrawBlocked, !user.accountBlocked)
                                },
                                enabled = !isBusy,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.height(42.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Block,
                                    contentDescription = "অ্যাকাউন্ট ব্লক",
                                    tint = if (user.accountBlocked) StatusSuccess else StatusError,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedTrackColor = EmeraldPrimary)
        )
    }
}

@Composable
private fun AdminKpiCard(
    title: String,
    value: String,
    highlight: Boolean = false,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (highlight) GoldContainer else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (highlight) GoldBright else MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = if (highlight) GoldDeep else MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

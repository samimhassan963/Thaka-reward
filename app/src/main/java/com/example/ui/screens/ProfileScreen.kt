package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppConfig
import com.example.model.PaymentMethod
import com.example.model.RewardConfig
import com.example.model.RewardTransaction
import com.example.model.UserProfile
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.TransactionRowCard
import com.example.ui.components.copyToClipboard
import com.example.ui.components.openDirectOfferLink
import com.example.ui.components.shareReferralCode
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.StatusError

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    profile: UserProfile?,
    appConfig: AppConfig,
    transactions: List<RewardTransaction>,
    isAdmin: Boolean,
    isBusy: Boolean,
    onOpenAdminPanel: () -> Unit,
    onSaveDefaults: (displayName: String, method: PaymentMethod, account: String) -> Unit,
    onSignOutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var nameInput by remember { mutableStateOf("") }
    var accountInput by remember { mutableStateOf("") }
    var selectedMethod by remember { mutableStateOf(PaymentMethod.BKASH) }
    var dropdownExpanded by remember { mutableStateOf(false) }
    var showSignOutDialog by remember { mutableStateOf(false) }
    var expandedFaqIndex by remember { mutableStateOf<Int?>(0) }

    LaunchedEffect(profile?.displayName, profile?.savedMethod, profile?.savedAccount) {
        if (!profile?.displayName.isNullOrBlank() && nameInput.isBlank()) {
            nameInput = profile.displayName
        }
        if (!profile?.savedMethod.isNullOrBlank()) {
            selectedMethod = PaymentMethod.fromKey(profile.savedMethod)
        }
        if (!profile?.savedAccount.isNullOrBlank() && accountInput.isBlank()) {
            accountInput = profile.savedAccount
        }
    }

    val referralCode = profile?.referralCode?.ifBlank { "TR2026" } ?: "TR2026"
    val activeDirectLink = appConfig.adsterraDirectLink.ifBlank { RewardConfig.DIRECT_OFFER_URL }

    val faqs = remember(appConfig.coinsPerBdt, appConfig.mandatoryAdSeconds) {
        listOf(
            "কত কয়েনে কত টাকা পাওয়া যায়?" to "বর্তমান রেট অনুযায়ী প্রতি ${appConfig.coinsPerBdt} কয়েন = ৳১.০০। উইথড্রো পেজে প্রতিটি মাধ্যমের ন্যূনতম সীমা দেখা যাবে।",
            "বিজ্ঞাপন দেখার নিয়ম কী?" to "প্রতিটি এড টাস্কে বাধ্যতামূলক অন্তত ${appConfig.mandatoryAdSeconds} সেকেন্ড কাউন্টডাউন শেষ করতে হবে। এর আগে বন্ধ করলে কয়েন পাবেন না।",
            "পেমেন্ট পেতে কত সময় লাগে?" to "রিকোয়েস্ট সাবমিট করার পর সাধারণত ২৪-৪৮ ঘণ্টার মধ্যে অ্যাডমিন যাচাই করে পেমেন্ট সম্পন্ন করেন। বাতিল হলে কয়েন রিফান্ড হবে।"
        )
    }

    if (showSignOutDialog) {
        AlertDialog(
            onDismissRequest = { showSignOutDialog = false },
            title = { Text("সাইন আউট করবেন?") },
            text = { Text("আপনার সকল ব্যালেন্স ও ইতিহাস নিরাপদে ক্লাউডে সংরক্ষিত থাকবে।") },
            confirmButton = {
                Button(
                    onClick = {
                        showSignOutDialog = false
                        onSignOutClick()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusError)
                ) {
                    Text("সাইন আউট")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSignOutDialog = false }) { Text("বাতিল") }
            }
        )
    }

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
            // Admin Control Panel Entry Card (visible ONLY for verified owner email)
            if (isAdmin) {
                item {
                    Surface(
                        onClick = onOpenAdminPanel,
                        shape = RoundedCornerShape(22.dp),
                        color = EmeraldDeep,
                        shadowElevation = 6.dp,
                        border = BorderStroke(1.5.dp, GoldBright),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_open_admin_panel")
                    ) {
                        Row(
                            modifier = Modifier
                                .background(
                                    Brush.horizontalGradient(listOf(EmeraldDeep, EmeraldPrimary))
                                )
                                .padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(GoldBright.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AdminPanelSettings,
                                    contentDescription = "অ্যাডমিন প্যানেল",
                                    tint = GoldBright,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "অ্যাডমিন কন্ট্রোল প্যানেল",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "পেমেন্ট, ব্লক, কয়েন, এড ও Adsterra ব্যানার কন্ট্রোল",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GoldBright
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = GoldBright
                            )
                        }
                    }
                }
            }

            // Profile Header Card
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(listOf(EmeraldDeep, EmeraldPrimary))
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = "প্রোফাইল",
                                tint = GoldBright,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = profile?.displayName?.ifBlank { "সদস্য" } ?: "TakaReward সদস্য",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (!profile?.email.isNullOrBlank()) {
                                Text(
                                    text = profile.email,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = GoldContainer
                            ) {
                                Text(
                                    text = "রেফারেল: $referralCode",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = GoldDeep,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Referral Banner Card
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = EmeraldDeep,
                    shadowElevation = 6.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_referral_art_1797911585477),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize()
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            EmeraldDeep.copy(alpha = 0.92f),
                                            EmeraldDeep.copy(alpha = 0.55f)
                                        )
                                    )
                                )
                        )
                        Column(modifier = Modifier.padding(18.dp)) {
                            Text("বন্ধুদের আমন্ত্রণ জানান", style = MaterialTheme.typography.titleLarge, color = Color.White)
                            Text(
                                "প্রতিটি রেফারেলে পান +${RewardConfig.REFERRAL_BONUS_COINS} বোনাস কয়েন",
                                style = MaterialTheme.typography.bodySmall,
                                color = GoldBright
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color.White.copy(alpha = 0.14f),
                                    border = BorderStroke(1.dp, GoldBright.copy(alpha = 0.5f)),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(start = 12.dp, end = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = referralCode,
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontFamily = PlusJakartaSansFontFamily,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = GoldBright
                                        )
                                        IconButton(
                                            onClick = {
                                                copyToClipboard(context, "Referral Code", referralCode, "রেফারেল কোড কপি হয়েছে")
                                            }
                                        ) {
                                            Icon(Icons.Rounded.ContentCopy, "রেফারেল কোড কপি", tint = Color.White, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                                Button(
                                    onClick = { shareReferralCode(context, referralCode, activeDirectLink) },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = GoldBright, contentColor = EmeraldDeep),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Icon(Icons.Rounded.Share, null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("শেয়ার", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // Default Payout Info Editor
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
                        Text("ডিফল্ট পেমেন্ট অ্যাকাউন্ট", style = MaterialTheme.typography.titleMedium)
                        OutlinedTextField(
                            value = nameInput,
                            onValueChange = { nameInput = it },
                            label = { Text("আপনার নাম") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        ExposedDropdownMenuBox(
                            expanded = dropdownExpanded,
                            onExpandedChange = { dropdownExpanded = !dropdownExpanded }
                        ) {
                            OutlinedTextField(
                                value = selectedMethod.labelBn,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("পছন্দের পেমেন্ট মাধ্যম") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded) },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            )
                            ExposedDropdownMenu(
                                expanded = dropdownExpanded,
                                onDismissRequest = { dropdownExpanded = false }
                            ) {
                                PaymentMethod.entries.forEach { method ->
                                    DropdownMenuItem(
                                        text = { Text(method.labelBn) },
                                        onClick = {
                                            selectedMethod = method
                                            dropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                        OutlinedTextField(
                            value = accountInput,
                            onValueChange = { accountInput = it },
                            label = { Text(selectedMethod.accountLabelBn) },
                            placeholder = { Text(selectedMethod.accountHint) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = { onSaveDefaults(nameInput, selectedMethod, accountInput) },
                            enabled = !isBusy,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = Color.White),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Save, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("সংরক্ষণ করুন")
                        }
                    }
                }
            }

            // Direct Link Access Card
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("সরাসরি অফার লিংক", style = MaterialTheme.typography.titleSmall)
                            Text(
                                activeDirectLink,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = { openDirectOfferLink(context, activeDirectLink) },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = Color.White),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.OpenInNew, "ওপেন করুন", modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("খুলুন")
                        }
                    }
                }
            }

            // FAQ Accordion
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.HelpOutline, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("সাধারণ প্রশ্ন ও উত্তর (FAQ)", style = MaterialTheme.typography.titleLarge)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    faqs.forEachIndexed { index, (question, answer) ->
                        val isExpanded = expandedFaqIndex == index
                        Surface(
                            onClick = { expandedFaqIndex = if (isExpanded) null else index },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(question, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                                    Icon(
                                        imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                        contentDescription = if (isExpanded) "বন্ধ করুন" else "দেখুন",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                AnimatedVisibility(visible = isExpanded) {
                                    Text(
                                        answer,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(top = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Complete Transaction Ledger
            item {
                Text("সম্পূর্ণ লেনদেন ইতিহাস", style = MaterialTheme.typography.titleLarge)
            }

            if (transactions.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.ReceiptLong,
                        title = "কোনো লেনদেন পাওয়া যায়নি",
                        subtitle = "টাস্ক ও বোনাস সংগ্রহ করলে এখানে সব হিসাব দেখা যাবে"
                    )
                }
            } else {
                items(transactions, key = { it.docId.ifBlank { "${it.title}_${it.createdAt}" } }) { tx ->
                    TransactionRowCard(tx = tx)
                }
            }

            // Sign Out Button
            item {
                OutlinedButton(
                    onClick = { showSignOutDialog = true },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, StatusError.copy(alpha = 0.55f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusError),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("sign_out_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Logout, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("অ্যাকাউন্ট থেকে সাইন আউট", style = MaterialTheme.typography.labelLarge)
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

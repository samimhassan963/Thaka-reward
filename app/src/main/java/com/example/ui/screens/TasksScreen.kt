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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PauseCircle
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.AppConfig
import com.example.model.OfferTask
import com.example.model.RewardConfig
import com.example.model.TaskCategory
import com.example.model.TaskClaimLog
import com.example.model.UserProfile
import com.example.ui.components.AdsterraBannerView
import com.example.ui.components.OfferTaskCard
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldBright
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusErrorContainer

@Composable
fun TasksScreen(
    profile: UserProfile?,
    appConfig: AppConfig,
    taskLogs: List<TaskClaimLog>,
    todayKey: String,
    onStartAdWatch: (OfferTask) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCategory by remember { mutableStateOf(TaskCategory.ALL) }

    val filteredTasks = remember(selectedCategory) {
        if (selectedCategory == TaskCategory.ALL) {
            RewardConfig.offerTasks
        } else {
            RewardConfig.offerTasks.filter { it.category == selectedCategory }
        }
    }

    val totalTodayCoins = remember(taskLogs, todayKey) {
        taskLogs.filter { it.dateKey == todayKey }.sumOf { it.coinsAwarded }
    }
    val totalTodayTasks = remember(taskLogs, todayKey) {
        taskLogs.count { it.dateKey == todayKey }
    }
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    text = "বিজ্ঞাপন ও ডাইরেক্ট অফার",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "কাউন্টডাউন শেষ হওয়া পর্যন্ত বিজ্ঞাপন দেখলেই কয়েন পাবেন (বাধ্যতামূলক)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (!appConfig.adsEnabled) {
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
                            Icon(Icons.Rounded.PauseCircle, null, tint = StatusError)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "অ্যাডমিন সাময়িকভাবে সব বিজ্ঞাপন ও অফার বন্ধ রেখেছেন।",
                                style = MaterialTheme.typography.bodySmall,
                                color = StatusError,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // Progress & Quick Start Banner
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = EmeraldDeep,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(listOf(EmeraldDeep, EmeraldPrimary))
                            )
                            .padding(18.dp)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = "আজকের টাস্ক অগ্রগতি",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White.copy(alpha = 0.8f)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "$totalTodayTasks সম্পন্ন • +$totalTodayCoins কয়েন",
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontFamily = PlusJakartaSansFontFamily
                                        ),
                                        color = GoldBright
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(GoldBright.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Timer,
                                        contentDescription = null,
                                        tint = GoldBright,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Button(
                                onClick = { onStartAdWatch(RewardConfig.offerTasks.first()) },
                                enabled = appConfig.adsEnabled && profile?.accountBlocked != true,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = GoldBright,
                                    contentColor = EmeraldDeep
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("tasks_quick_ad_button")
                            ) {
                                Icon(Icons.Rounded.PlayCircle, null, modifier = Modifier.size(19.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "এখনই বিজ্ঞাপন দেখুন (${appConfig.mandatoryAdSeconds} সেকেন্ড)",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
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

            // Category Filter Chips
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(TaskCategory.entries) { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = { selectedCategory = category },
                            label = {
                                Text(
                                    text = category.labelBn,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldPrimary,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.testTag("filter_chip_${category.name}")
                        )
                    }
                }
            }

            // Offer Task List
            items(filteredTasks, key = { it.key }) { task ->
                val claimedCount = taskLogs.count {
                    it.dateKey == todayKey && it.taskKey == task.key
                }
                val dynamicCoins = if (task.isFeatured) {
                    maxOf(appConfig.bonusTaskCoins, task.coins)
                } else {
                    task.coins
                }
                OfferTaskCard(
                    task = task,
                    awardCoins = dynamicCoins,
                    requiredSeconds = maxOf(appConfig.mandatoryAdSeconds.toInt(), task.waitSeconds),
                    claimedTodayCount = claimedCount,
                    adsEnabled = appConfig.adsEnabled,
                    isBlocked = profile?.accountBlocked == true,
                    onStartAdWatch = onStartAdWatch
                )
            }

            // Rules Card
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = "বাধ্যতামূলক টাইমার নিয়মাবলি",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "• যেকোনো টাস্কে ক্লিক করলে অ্যাপের ভেতরেই কাউন্টডাউনসহ বিজ্ঞাপন খুলবে।\n• স্ক্রিন মিনিমাইজ বা বন্ধ করলে টাইমার থেমে যাবে এবং কোনো কয়েন যোগ হবে না।\n• কাউন্টডাউন ০ সেকেন্ড হলে 'রিওয়ার্ড সংগ্রহ করুন' বাটনটি চালু হবে।",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

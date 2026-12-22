package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.AuthScreen
import com.example.auth.signOut
import com.example.data.RewardRepository
import com.example.model.RewardConfig
import com.example.model.UiState
import com.example.ui.components.MandatoryAdViewerDialog
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.TasksScreen
import com.example.ui.screens.WalletScreen
import com.example.ui.theme.TakaRewardTheme
import com.example.viewmodel.AdminViewModel
import com.example.viewmodel.RewardViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private enum class AppTab(
    val labelBn: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    HOME("হোম", Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    TASKS("টাস্ক", Icons.Rounded.Bolt, Icons.Outlined.Bolt, "nav_tasks"),
    WALLET("ওয়ালেট", Icons.Rounded.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet, "nav_wallet"),
    PROFILE("প্রোফাইল", Icons.Rounded.Person, Icons.Outlined.Person, "nav_profile")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TakaRewardTheme {
                AppContent()
            }
        }
    }
}

@Composable
fun AppContent() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        key(user.uid) {
            RewardAppShell(user = user)
        }
    }
}

@Composable
private fun RewardAppShell(user: FirebaseUser) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val snackbarHostState = remember { SnackbarHostState() }
    var selectedTab by remember { mutableStateOf(AppTab.HOME) }
    var showAdminPanel by remember { mutableStateOf(false) }

    val isAdmin = remember(user.email, user.isEmailVerified) {
        user.isEmailVerified && user.email.equals(RewardConfig.ADMIN_EMAIL, ignoreCase = true)
    }

    val rewardViewModel: RewardViewModel = viewModel(
        key = user.uid,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                RewardViewModel(
                    repository = RewardRepository(db),
                    currentUserId = user.uid,
                    initialDisplayName = user.displayName ?: "সদস্য",
                    initialEmail = user.email
                )
            }
        }
    )

    val appConfig by rewardViewModel.appConfig.collectAsStateWithLifecycle()
    val profileState by rewardViewModel.profileState.collectAsStateWithLifecycle()
    val transactionsState by rewardViewModel.transactionsState.collectAsStateWithLifecycle()
    val withdrawalsState by rewardViewModel.withdrawalsState.collectAsStateWithLifecycle()
    val taskLogsState by rewardViewModel.taskLogsState.collectAsStateWithLifecycle()
    val activeAdTask by rewardViewModel.activeAdTask.collectAsStateWithLifecycle()
    val isBusy by rewardViewModel.isBusy.collectAsStateWithLifecycle()

    LaunchedEffect(rewardViewModel) {
        rewardViewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    val profile = (profileState as? UiState.Success)?.data
    val transactions = (transactionsState as? UiState.Success)?.data.orEmpty()
    val withdrawals = (withdrawalsState as? UiState.Success)?.data.orEmpty()
    val taskLogs = (taskLogsState as? UiState.Success)?.data.orEmpty()

    // Full-screen Mandatory Countdown Ad Viewer
    activeAdTask?.let { task ->
        val awardCoins = if (task.isFeatured) {
            maxOf(appConfig.bonusTaskCoins, task.coins)
        } else {
            task.coins
        }
        MandatoryAdViewerDialog(
            task = task,
            appConfig = appConfig,
            awardCoins = awardCoins,
            isBusy = isBusy,
            onDismissIncomplete = { rewardViewModel.dismissMandatoryAdTask(showWarning = true) },
            onClaimCompleted = { rewardViewModel.claimMandatoryAdReward(task, awardCoins) }
        )
    }

    if (showAdminPanel && isAdmin) {
        BackHandler { showAdminPanel = false }
        val adminViewModel: AdminViewModel = viewModel(
            key = "admin_${user.uid}",
            factory = viewModelFactory {
                initializer {
                    val app = checkNotNull(this[APPLICATION_KEY]) {
                        "APPLICATION_KEY missing from CreationExtras"
                    }
                    val databaseId = app.getString(R.string.firestore_database_id)
                    val db = FirebaseFirestore.getInstance(databaseId)
                    AdminViewModel(RewardRepository(db))
                }
            }
        )
        LaunchedEffect(adminViewModel) {
            adminViewModel.messages.collect { message ->
                snackbarHostState.showSnackbar(message)
            }
        }
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing
        ) { innerPadding ->
            AdminPanelScreen(
                adminViewModel = adminViewModel,
                onClose = { showAdminPanel = false },
                modifier = Modifier.padding(innerPadding)
            )
        }
        return
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 3.dp
                    ) {
                        AppTab.entries.forEach { tab ->
                            val isSelected = selectedTab == tab
                            NavigationBarItem(
                                selected = isSelected,
                                onClick = { selectedTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.labelBn
                                    )
                                },
                                label = { Text(tab.labelBn) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                ),
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing)
                    ) {
                        AppTab.entries.forEach { tab ->
                            val isSelected = selectedTab == tab
                            NavigationRailItem(
                                selected = isSelected,
                                onClick = { selectedTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.labelBn
                                    )
                                },
                                label = { Text(tab.labelBn) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                ),
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                if (profileState is UiState.Loading && profile == null) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                } else {
                    when (selectedTab) {
                        AppTab.HOME -> HomeScreen(
                            profile = profile,
                            appConfig = appConfig,
                            transactions = transactions,
                            taskLogs = taskLogs,
                            todayKey = rewardViewModel.todayKey,
                            isAdmin = isAdmin,
                            isBusy = isBusy,
                            onCheckIn = rewardViewModel::claimDailyCheckIn,
                            onStartAdWatch = rewardViewModel::openMandatoryAdTask,
                            onOpenAdminPanel = { showAdminPanel = true },
                            onNavigateToTasks = { selectedTab = AppTab.TASKS },
                            onNavigateToWallet = { selectedTab = AppTab.WALLET },
                            onNavigateToProfile = { selectedTab = AppTab.PROFILE }
                        )

                        AppTab.TASKS -> TasksScreen(
                            profile = profile,
                            appConfig = appConfig,
                            taskLogs = taskLogs,
                            todayKey = rewardViewModel.todayKey,
                            onStartAdWatch = rewardViewModel::openMandatoryAdTask
                        )

                        AppTab.WALLET -> WalletScreen(
                            profile = profile,
                            appConfig = appConfig,
                            withdrawals = withdrawals,
                            isBusy = isBusy,
                            onSubmitWithdrawal = { method, accountInfo, accountName, coins, onSuccess ->
                                rewardViewModel.submitWithdrawal(
                                    method = method,
                                    accountInfo = accountInfo,
                                    accountName = accountName,
                                    coinsRequested = coins,
                                    onSuccess = onSuccess
                                )
                            }
                        )

                        AppTab.PROFILE -> ProfileScreen(
                            profile = profile,
                            appConfig = appConfig,
                            transactions = transactions,
                            isAdmin = isAdmin,
                            isBusy = isBusy,
                            onOpenAdminPanel = { showAdminPanel = true },
                            onSaveDefaults = rewardViewModel::saveProfileDefaults,
                            onSignOutClick = {
                                signOut(
                                    credentialManager = credentialManager,
                                    scope = scope
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}

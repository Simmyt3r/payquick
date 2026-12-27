package com.aistudio.payquick.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aistudio.payquick.R
import com.aistudio.payquick.domain.VtuCategory
import com.aistudio.payquick.ui.components.PayquickLogoMark
import com.aistudio.payquick.ui.components.PayquickWordmark
import com.aistudio.payquick.ui.components.ReceiptBottomSheet
import com.aistudio.payquick.ui.screens.ActivityScreen
import com.aistudio.payquick.ui.screens.AuthScreen
import com.aistudio.payquick.ui.screens.BuyAirtimeScreen
import com.aistudio.payquick.ui.screens.MetersScreen
import com.aistudio.payquick.ui.screens.OverviewScreen
import com.aistudio.payquick.ui.screens.VtuScreen
import com.aistudio.payquick.ui.screens.WalletScreen
import com.aistudio.payquick.ui.screens.WelcomeScreen

private data class NavDestination(
    val section: WorkspaceSection,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String,
)

private val workspaceDestinations = listOf(
    NavDestination(WorkspaceSection.OVERVIEW, R.string.nav_overview, Icons.Rounded.Home, Icons.Outlined.Home, "nav_overview"),
    NavDestination(WorkspaceSection.METERS, R.string.nav_meters, Icons.Rounded.Bolt, Icons.Outlined.Bolt, "nav_meters"),
    NavDestination(WorkspaceSection.VTU, R.string.nav_vtu, Icons.Rounded.Smartphone, Icons.Outlined.Smartphone, "nav_vtu"),
    NavDestination(WorkspaceSection.WALLET, R.string.nav_wallet, Icons.Rounded.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet, "nav_wallet"),
    NavDestination(WorkspaceSection.ACTIVITY, R.string.nav_activity, Icons.Rounded.History, Icons.Outlined.History, "nav_activity"),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PayquickApp(viewModel: PayquickViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showBuyAirtime by remember { mutableStateOf(false) }

    if (!state.initialized) {
        Box(
            modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator()
        }
        return
    }

    if (state.user == null) {
        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
        ) { innerPadding ->
            when (state.unauthDestination) {
                UnauthDestination.WELCOME -> WelcomeScreen(
                    onSignIn = { viewModel.navigateUnauth(UnauthDestination.LOGIN) },
                    onGetStarted = { viewModel.navigateUnauth(UnauthDestination.REGISTER) },
                    contentPadding = innerPadding,
                )
                UnauthDestination.LOGIN -> AuthScreen(
                    isRegister = false,
                    busy = state.busy,
                    error = state.error,
                    onBack = { viewModel.navigateUnauth(UnauthDestination.WELCOME) },
                    onSwitchMode = { wantsRegister ->
                        viewModel.navigateUnauth(if (wantsRegister) UnauthDestination.REGISTER else UnauthDestination.LOGIN)
                    },
                    onLogin = viewModel::login,
                    onRegister = viewModel::register,
                    contentPadding = innerPadding,
                )
                UnauthDestination.REGISTER -> AuthScreen(
                    isRegister = true,
                    busy = state.busy,
                    error = state.error,
                    onBack = { viewModel.navigateUnauth(UnauthDestination.WELCOME) },
                    onSwitchMode = { wantsRegister ->
                        viewModel.navigateUnauth(if (wantsRegister) UnauthDestination.REGISTER else UnauthDestination.LOGIN)
                    },
                    onLogin = viewModel::login,
                    onRegister = viewModel::register,
                    contentPadding = innerPadding,
                )
            }
        }
        return
    }

    if (showBuyAirtime) {
        BuyAirtimeScreen(
            state = state,
            onBack = {
                showBuyAirtime = false
                viewModel.clearMessages()
                viewModel.clearVtuQuote()
            },
            onSelectNetwork = viewModel::selectVtuService,
            onPrepareQuote = { phone, amountInput ->
                viewModel.prepareVtuQuote(
                    beneficiary = phone,
                    contactPhone = phone,
                    amountInput = amountInput,
                    selectedPlan = null,
                )
            },
            onSavePreviewOrder = { quote, password, onDone ->
                viewModel.saveVtuPreviewOrder(quote, password) {
                    onDone()
                    showBuyAirtime = false
                }
            },
            onClearQuote = viewModel::clearVtuQuote,
        )
        state.selectedReceipt?.let { receipt ->
            ReceiptBottomSheet(record = receipt, onDismiss = viewModel::closeReceipt)
        }
        return
    }

    // Back press on secondary tabs returns to Overview first
    if (state.section != WorkspaceSection.OVERVIEW) {
        BackHandler { viewModel.navigateSection(WorkspaceSection.OVERVIEW) }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                TopAppBar(
                    title = { PayquickWordmark(logoSize = 30.dp) },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                    ),
                    actions = {
                        IconButton(
                            onClick = { showLogoutDialog = true },
                            modifier = Modifier.testTag("sign_out_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Logout,
                                contentDescription = stringResource(R.string.action_sign_out),
                            )
                        }
                    },
                )
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        workspaceDestinations.forEach { dest ->
                            val selected = state.section == dest.section
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.navigateSection(dest.section) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = null,
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes), maxLines = 1) },
                                modifier = Modifier.testTag(dest.tag),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(modifier = Modifier.fillMaxSize().padding(top = innerPadding.calculateTopPadding())) {
                if (useRail) {
                    NavigationRail(
                        modifier = Modifier.fillMaxHeight().padding(bottom = innerPadding.calculateBottomPadding()),
                        containerColor = MaterialTheme.colorScheme.surface,
                        header = {
                            Column(
                                modifier = Modifier.padding(top = 12.dp, bottom = 16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                PayquickLogoMark(size = 38.dp)
                            }
                        },
                    ) {
                        workspaceDestinations.forEach { dest ->
                            val selected = state.section == dest.section
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.navigateSection(dest.section) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = null,
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes), maxLines = 1) },
                                modifier = Modifier.testTag("${dest.tag}_rail"),
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }

                val contentBottomPadding = PaddingValues(
                    bottom = if (useRail) innerPadding.calculateBottomPadding() else innerPadding.calculateBottomPadding(),
                )

                Box(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 720.dp),
                    ) {
                        when (state.section) {
                            WorkspaceSection.OVERVIEW -> OverviewScreen(
                                state = state,
                                onToggleBalanceHidden = viewModel::toggleBalanceHidden,
                                onNavigate = viewModel::navigateSection,
                                onOpenVtuCategory = { category ->
                                    viewModel.selectVtuCategory(category)
                                    if (category == com.aistudio.payquick.domain.VtuCategory.AIRTIME) {
                                        showBuyAirtime = true
                                    } else {
                                        viewModel.navigateSection(WorkspaceSection.VTU)
                                    }
                                },
                                onOpenReceipt = viewModel::openReceipt,
                                contentPadding = contentBottomPadding,
                            )
                            WorkspaceSection.METERS -> MetersScreen(
                                state = state,
                                onAddMeter = viewModel::addMeter,
                                onDeleteMeter = viewModel::deleteMeter,
                                onVerifyMeter = viewModel::verifyMeter,
                                onSelectMeterForQuote = viewModel::selectMeterForQuote,
                                onRequestQuote = viewModel::requestElectricityQuote,
                                onSavePreviewOrder = viewModel::saveElectricityPreviewOrder,
                                contentPadding = contentBottomPadding,
                            )
                            WorkspaceSection.VTU -> VtuScreen(
                                state = state,
                                onSelectCategory = viewModel::selectVtuCategory,
                                onSelectService = viewModel::selectVtuService,
                                onPrepareQuote = viewModel::prepareVtuQuote,
                                onSavePreviewOrder = viewModel::saveVtuPreviewOrder,
                                onClearQuote = viewModel::clearVtuQuote,
                                onOpenReceipt = viewModel::openReceipt,
                                contentPadding = contentBottomPadding,
                            )
                            WorkspaceSection.WALLET -> WalletScreen(
                                state = state,
                                onSubmitFundingIntent = viewModel::submitFundingIntent,
                                contentPadding = contentBottomPadding,
                            )
                            WorkspaceSection.ACTIVITY -> ActivityScreen(
                                state = state,
                                onOpenReceipt = viewModel::openReceipt,
                                contentPadding = contentBottomPadding,
                            )
                        }
                    }
                }
            }
        }
    }

    state.selectedReceipt?.let { receipt ->
        ReceiptBottomSheet(record = receipt, onDismiss = viewModel::closeReceipt)
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Sign out?") },
            text = { Text("You can sign back in anytime with your email and password.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        viewModel.logout()
                    },
                    modifier = Modifier.testTag("confirm_sign_out_button"),
                ) {
                    Text(stringResource(R.string.action_sign_out), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Cancel")
                }
            },
        )
    }
}

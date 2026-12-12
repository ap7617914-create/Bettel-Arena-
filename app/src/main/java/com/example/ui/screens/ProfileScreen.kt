package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.UserEntity
import com.example.ui.components.StatMiniBox
import com.example.ui.theme.ArenaBackground
import com.example.ui.theme.ArenaBorder
import com.example.ui.theme.ArenaGreen
import com.example.ui.theme.ArenaLiveRed
import com.example.ui.theme.ArenaOrange
import com.example.ui.theme.ArenaOrangeSoft
import com.example.ui.theme.ArenaSurface
import com.example.ui.theme.ArenaTextPrimary
import com.example.ui.theme.ArenaTextSecondary
import com.example.ui.theme.JetBrainsMonoFamily

@Composable
fun ProfileScreen(
    user: UserEntity?,
    matchAlertsEnabled: Boolean,
    roomSoundEnabled: Boolean,
    onMatchAlertsChanged: (Boolean) -> Unit,
    onRoomSoundChanged: (Boolean) -> Unit,
    onOpenTransactions: () -> Unit,
    onOpenAdminPanel: () -> Unit,
    onLogout: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val clipboard = LocalClipboardManager.current
    var showReferralDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var showSupportDialog by remember { mutableStateOf(false) }
    var showTermsDialog by remember { mutableStateOf(false) }
    var showAdminGateDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ArenaBackground)
    ) {
        Surface(color = ArenaSurface, shadowElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Profile",
                style = MaterialTheme.typography.titleLarge,
                color = ArenaTextPrimary,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // MPL-style Player Header Card
            item(key = "profile_header") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = ArenaSurface),
                    border = BorderStroke(1.dp, ArenaBorder),
                    shape = RoundedCornerShape(14.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_avatar_gamer),
                            contentDescription = "Player Avatar",
                            modifier = Modifier
                                .size(58.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = user?.name ?: "Player",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = ArenaTextPrimary
                                )
                                Surface(
                                    color = ArenaOrangeSoft,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = "LVL ${user?.level ?: 1}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ArenaOrange,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "FF UID: ${user?.ffUid ?: "-"}",
                                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily),
                                    color = ArenaTextSecondary
                                )
                                IconButton(
                                    onClick = {
                                        val uid = user?.ffUid.orEmpty()
                                        if (uid.isNotBlank()) {
                                            clipboard.setText(AnnotatedString(uid))
                                            onShowMessage("Free Fire UID copied: $uid")
                                        }
                                    },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ContentCopy,
                                        contentDescription = "Copy UID",
                                        tint = ArenaOrange,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4 Compact Stat Boxes in one row: Matches, Wins, Kills, Earnings
            item(key = "stats_row") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatMiniBox(
                        label = "Matches",
                        value = "${user?.matchesPlayed ?: 0}",
                        accentColor = ArenaTextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    StatMiniBox(
                        label = "Wins",
                        value = "${user?.wins ?: 0}",
                        accentColor = ArenaOrange,
                        modifier = Modifier.weight(1f)
                    )
                    StatMiniBox(
                        label = "Kills",
                        value = "${user?.kills ?: 0}",
                        accentColor = ArenaLiveRed,
                        modifier = Modifier.weight(1f)
                    )
                    StatMiniBox(
                        label = "Earnings",
                        value = "₹${user?.totalEarnings ?: 0}",
                        accentColor = ArenaGreen,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Menu List
            item(key = "menu_list") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = ArenaSurface),
                    border = BorderStroke(1.dp, ArenaBorder),
                    shape = RoundedCornerShape(14.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column {
                        ProfileMenuItem(
                            icon = Icons.Default.CardGiftcard,
                            title = "My Referral",
                            subtitle = "Code: ${user?.referralCode ?: "BA100"}",
                            onClick = { showReferralDialog = true }
                        )
                        HorizontalDivider(color = ArenaBorder)
                        ProfileMenuItem(
                            icon = Icons.Default.ReceiptLong,
                            title = "My Transactions",
                            subtitle = "Passbook & payout history",
                            onClick = onOpenTransactions
                        )
                        HorizontalDivider(color = ArenaBorder)
                        ProfileMenuItem(
                            icon = Icons.Default.AdminPanelSettings,
                            title = "Admin Panel (Pro)",
                            subtitle = "Create match, add rooms, approve payouts",
                            tint = ArenaOrange,
                            onClick = {
                                if (user?.isAdmin == true) onOpenAdminPanel()
                                else showAdminGateDialog = true
                            },
                            modifier = Modifier.testTag("profile_admin_menu")
                        )
                        HorizontalDivider(color = ArenaBorder)
                        ProfileMenuItem(
                            icon = Icons.Default.Settings,
                            title = "Settings",
                            subtitle = "Alerts & sound preferences",
                            onClick = { showSettingsDialog = true }
                        )
                        HorizontalDivider(color = ArenaBorder)
                        ProfileMenuItem(
                            icon = Icons.Default.HelpOutline,
                            title = "Help & Support",
                            subtitle = "FAQs & room help",
                            onClick = { showSupportDialog = true }
                        )
                        HorizontalDivider(color = ArenaBorder)
                        ProfileMenuItem(
                            icon = Icons.Default.Description,
                            title = "Terms & Fair Play",
                            subtitle = "Tournament rules & anti-hack policy",
                            onClick = { showTermsDialog = true }
                        )
                        HorizontalDivider(color = ArenaBorder)
                        ProfileMenuItem(
                            icon = Icons.AutoMirrored.Filled.Logout,
                            title = "Logout",
                            subtitle = "Sign out from Battle Arena",
                            tint = ArenaLiveRed,
                            onClick = onLogout,
                            modifier = Modifier.testTag("logout_button")
                        )
                    }
                }
            }
        }
    }

    if (showReferralDialog) {
        val code = user?.referralCode ?: "BA100"
        AlertDialog(
            onDismissRequest = { showReferralDialog = false },
            containerColor = ArenaSurface,
            title = { Text("Refer & Play Together", style = MaterialTheme.typography.titleMedium) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Share your referral code with squadmates when they sign up on Battle Arena.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ArenaTextSecondary
                    )
                    Surface(
                        color = ArenaOrangeSoft,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = code,
                                style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFamily),
                                color = ArenaOrange
                            )
                            IconButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString(code))
                                    onShowMessage("Referral code copied: $code")
                                }
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "Copy Code", tint = ArenaOrange)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showReferralDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = ArenaOrange)
                ) {
                    Text("Close")
                }
            }
        )
    }

    if (showSettingsDialog) {
        AlertDialog(
            onDismissRequest = { showSettingsDialog = false },
            containerColor = ArenaSurface,
            title = { Text("Settings", style = MaterialTheme.typography.titleMedium) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Match Start Alerts", style = MaterialTheme.typography.bodyMedium)
                            Text("Notify 10 mins before room opens", style = MaterialTheme.typography.bodySmall, color = ArenaTextSecondary)
                        }
                        Switch(
                            checked = matchAlertsEnabled,
                            onCheckedChange = onMatchAlertsChanged,
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = ArenaGreen)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Room Sound Effects", style = MaterialTheme.typography.bodyMedium)
                            Text("Play subtle confirmation tones", style = MaterialTheme.typography.bodySmall, color = ArenaTextSecondary)
                        }
                        Switch(
                            checked = roomSoundEnabled,
                            onCheckedChange = onRoomSoundChanged,
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = ArenaGreen)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showSettingsDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = ArenaOrange)
                ) {
                    Text("Done")
                }
            }
        )
    }

    if (showSupportDialog) {
        AlertDialog(
            onDismissRequest = { showSupportDialog = false },
            containerColor = ArenaSurface,
            title = { Text("Help & Support", style = MaterialTheme.typography.titleMedium) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("• Room ID & Password unlock 10 mins before match start in My Matches.", style = MaterialTheme.typography.bodySmall)
                    Text("• Add Money UTR requests are verified by Admin and credited to Deposit wallet.", style = MaterialTheme.typography.bodySmall)
                    Text("• Kill & Booyah winnings are auto-credited once Admin submits match results.", style = MaterialTheme.typography.bodySmall)
                    Text("• Support Email: support@battlearena.gg", style = MaterialTheme.typography.bodySmall, color = ArenaOrange)
                }
            },
            confirmButton = {
                Button(
                    onClick = { showSupportDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = ArenaOrange)
                ) { Text("Got It") }
            }
        )
    }

    if (showTermsDialog) {
        AlertDialog(
            onDismissRequest = { showTermsDialog = false },
            containerColor = ArenaSurface,
            title = { Text("Terms & Fair Play", style = MaterialTheme.typography.titleMedium) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("1. Only registered Free Fire UIDs are eligible for kill & winner rewards.", style = MaterialTheme.typography.bodySmall)
                    Text("2. Teaming, emulators (unless specified), or third-party scripts result in disqualification.", style = MaterialTheme.typography.bodySmall)
                    Text("3. Never share Room ID & Password outside your registered slot.", style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                Button(
                    onClick = { showTermsDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = ArenaOrange)
                ) { Text("Agree") }
            }
        )
    }

    if (showAdminGateDialog) {
        var passcode by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAdminGateDialog = false },
            containerColor = ArenaSurface,
            title = { Text("Admin Verification", style = MaterialTheme.typography.titleMedium) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Enter Admin Passcode to open Pro Admin Panel (Default: 1234).",
                        style = MaterialTheme.typography.bodySmall,
                        color = ArenaTextSecondary
                    )
                    OutlinedTextField(
                        value = passcode,
                        onValueChange = { passcode = it.take(8) },
                        label = { Text("Passcode") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (passcode == "1234") {
                            showAdminGateDialog = false
                            onOpenAdminPanel()
                        } else {
                            onShowMessage("Invalid Admin Passcode (Hint: 1234)")
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ArenaOrange)
                ) {
                    Text("Open Admin")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showAdminGateDialog = false }) {
                    Text("Cancel", color = ArenaTextSecondary)
                }
            }
        )
    }
}

@Composable
private fun ProfileMenuItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = ArenaTextPrimary
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = tint,
            modifier = Modifier.size(20.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = tint
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = ArenaTextSecondary
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = ArenaTextSecondary,
            modifier = Modifier.size(18.dp)
        )
    }
}

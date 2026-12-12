package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.JoinedTournamentDetail
import com.example.data.local.MatchStatus
import com.example.ui.components.CompactActionButton
import com.example.ui.components.LivePulseBadge
import com.example.ui.theme.ArenaBackground
import com.example.ui.theme.ArenaBorder
import com.example.ui.theme.ArenaGreen
import com.example.ui.theme.ArenaGreenSoft
import com.example.ui.theme.ArenaOrange
import com.example.ui.theme.ArenaSurface
import com.example.ui.theme.ArenaSurfaceMuted
import com.example.ui.theme.ArenaTextPrimary
import com.example.ui.theme.ArenaTextSecondary
import com.example.ui.theme.JetBrainsMonoFamily

@Composable
fun MyMatchesScreen(
    joinedMatches: List<JoinedTournamentDetail>,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val tabs = listOf("Upcoming", "Live", "Completed")
    var selectedTab by remember { mutableIntStateOf(0) }

    val filtered = remember(joinedMatches, selectedTab) {
        when (selectedTab) {
            0 -> joinedMatches.filter { it.status == MatchStatus.UPCOMING }
            1 -> joinedMatches.filter { it.status == MatchStatus.LIVE }
            else -> joinedMatches.filter { it.status == MatchStatus.COMPLETED }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ArenaBackground)
    ) {
        Surface(color = ArenaSurface, shadowElevation = 1.dp) {
            Column {
                Text(
                    text = "My Matches",
                    style = MaterialTheme.typography.titleLarge,
                    color = ArenaTextPrimary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                )
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = ArenaSurface,
                    contentColor = ArenaOrange,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = ArenaOrange
                        )
                    }
                ) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            modifier = Modifier.testTag("matches_tab_${title.lowercase()}"),
                            text = {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (selectedTab == index) ArenaOrange else ArenaTextSecondary
                                )
                            }
                        )
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.SportsEsports,
                    contentDescription = null,
                    tint = ArenaOrange,
                    modifier = Modifier.size(44.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "No ${tabs[selectedTab]} Matches Yet",
                    style = MaterialTheme.typography.titleMedium,
                    color = ArenaTextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Join a tournament from Home to see Room ID & Password here.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ArenaTextSecondary
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered, key = { it.tournamentId }) { match ->
                    MyMatchCard(
                        match = match,
                        onShowMessage = onShowMessage
                    )
                }
            }
        }
    }
}

@Composable
private fun MyMatchCard(
    match: JoinedTournamentDetail,
    onShowMessage: (String) -> Unit
) {
    val clipboard = LocalClipboardManager.current
    var showPassword by remember { mutableStateOf(false) }

    // Password unlocks 10 minutes before match time or while LIVE
    val now = System.currentTimeMillis()
    val passwordUnlocked = match.status == MatchStatus.LIVE ||
        now >= (match.matchTimestampMillis - 10 * 60_000L)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = ArenaSurface),
        border = BorderStroke(1.dp, ArenaBorder),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = match.matchName,
                        style = MaterialTheme.typography.titleSmall,
                        color = ArenaTextPrimary
                    )
                    Text(
                        text = "${match.mapName}  •  ${match.matchTimeLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = ArenaTextSecondary
                    )
                }
                if (match.status == MatchStatus.LIVE) {
                    LivePulseBadge()
                } else {
                    Surface(
                        color = if (match.status == MatchStatus.COMPLETED) ArenaGreenSoft else ArenaSurfaceMuted,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = match.status,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (match.status == MatchStatus.COMPLETED) ArenaGreen else ArenaTextSecondary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            if (match.status != MatchStatus.COMPLETED) {
                // Room ID + Password Section
                Surface(
                    color = ArenaSurfaceMuted,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, ArenaBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Room ID: ${match.roomId.ifBlank { "Pending" }}",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = JetBrainsMonoFamily,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = ArenaTextPrimary
                            )
                            IconButton(
                                onClick = {
                                    if (match.roomId.isNotBlank()) {
                                        clipboard.setText(AnnotatedString(match.roomId))
                                        onShowMessage("Room ID copied: ${match.roomId}")
                                    } else {
                                        onShowMessage("Room ID will be shared by Admin before match.")
                                    }
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = "Copy Room ID",
                                    tint = ArenaOrange,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val passText = when {
                                match.roomPassword.isBlank() -> "Pending"
                                !passwordUnlocked -> "Unlocks 10m before"
                                showPassword -> match.roomPassword
                                else -> "••••••"
                            }
                            Text(
                                text = "Password: $passText",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = JetBrainsMonoFamily,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = if (passwordUnlocked) ArenaTextPrimary else ArenaTextSecondary
                            )
                            IconButton(
                                onClick = {
                                    if (!passwordUnlocked) {
                                        onShowMessage("Password becomes visible 10 minutes before match start.")
                                    } else {
                                        showPassword = !showPassword
                                    }
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = if (showPassword && passwordUnlocked) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "Toggle Password Visibility",
                                    tint = ArenaGreen,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                CompactActionButton(
                    text = "JOIN ROOM",
                    onClick = {
                        if (match.roomId.isBlank()) {
                            onShowMessage("Room details not published yet.")
                        } else if (!passwordUnlocked) {
                            clipboard.setText(AnnotatedString(match.roomId))
                            onShowMessage("Room ID copied! Password unlocks 10 min before match.")
                        } else {
                            clipboard.setText(AnnotatedString("${match.roomId} / ${match.roomPassword}"))
                            onShowMessage("Room ID & Password copied! Open Free Fire Custom Room.")
                        }
                    },
                    containerColor = ArenaGreen,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                // Completed breakdown: Kills, Kill Earning, Winner Earning on separate lines
                HorizontalDivider(color = ArenaBorder)
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    ResultRow("Kills", "${match.kills}")
                    ResultRow("Kill Earning", "₹${match.killEarning}", valueColor = ArenaGreen)
                    ResultRow(
                        label = "Winner Earning",
                        value = if (match.isWinner) "₹${match.winnerEarning} (Booyah!)" else "₹0",
                        valueColor = if (match.isWinner) ArenaOrange else ArenaTextSecondary
                    )
                    HorizontalDivider(color = ArenaBorder)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.EmojiEvents,
                                contentDescription = null,
                                tint = ArenaOrange,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Total Match Earning",
                                style = MaterialTheme.typography.titleSmall,
                                color = ArenaTextPrimary
                            )
                        }
                        Text(
                            text = if (match.resultUpdated) "₹${match.totalWon}" else "Result Pending",
                            style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily),
                            color = ArenaGreen,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ResultRow(
    label: String,
    value: String,
    valueColor: Color = ArenaTextPrimary
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = ArenaTextSecondary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFamily),
            color = valueColor,
            fontWeight = FontWeight.SemiBold
        )
    }
}

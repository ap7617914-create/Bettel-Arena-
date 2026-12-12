package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.BannerEntity
import com.example.data.local.MatchStatus
import com.example.data.local.TournamentEntity
import com.example.data.local.UserEntity
import com.example.ui.components.CompactActionButton
import com.example.ui.components.CompactSectionHeader
import com.example.ui.components.LivePulseBadge
import com.example.ui.components.WalletPill
import com.example.ui.theme.ArenaBackground
import com.example.ui.theme.ArenaBorder
import com.example.ui.theme.ArenaGreen
import com.example.ui.theme.ArenaGreenSoft
import com.example.ui.theme.ArenaOrange
import com.example.ui.theme.ArenaOrangeSoft
import com.example.ui.theme.ArenaSurface
import com.example.ui.theme.ArenaTextPrimary
import com.example.ui.theme.ArenaTextSecondary
import com.example.ui.theme.JetBrainsMonoFamily

@Composable
fun HomeScreen(
    user: UserEntity?,
    banners: List<BannerEntity>,
    tournaments: List<TournamentEntity>,
    joinedTournamentIds: Set<Long>,
    onWalletClick: () -> Unit,
    onJoinTournament: (TournamentEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var pendingJoinTournament by remember { mutableStateOf<TournamentEntity?>(null) }

    val filtered = remember(tournaments, searchQuery) {
        if (searchQuery.isBlank()) tournaments
        else tournaments.filter {
            it.matchName.contains(searchQuery, ignoreCase = true) ||
                it.mapName.contains(searchQuery, ignoreCase = true)
        }
    }
    val liveMatches = remember(filtered) { filtered.filter { it.status == MatchStatus.LIVE } }
    val upcomingMatches = remember(filtered) { filtered.filter { it.status == MatchStatus.UPCOMING } }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ArenaBackground)
    ) {
        // Winzo-style compact Header + Search Bar + Wallet Balance
        Surface(
            color = ArenaSurface,
            shadowElevation = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_battle_arena_fg),
                            contentDescription = "Battle Arena",
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Text(
                            text = "Battle Arena",
                            style = MaterialTheme.typography.titleLarge,
                            color = ArenaTextPrimary
                        )
                    }
                    WalletPill(
                        balance = user?.totalBalance ?: 0,
                        onClick = onWalletClick
                    )
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = "Search Free Fire match or map...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ArenaTextSecondary
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = ArenaTextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Clear",
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("home_search_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ArenaOrange,
                        unfocusedBorderColor = ArenaBorder,
                        focusedContainerColor = ArenaBackground,
                        unfocusedContainerColor = ArenaBackground
                    )
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Gamezy-style compact Banner Slider
            if (banners.isNotEmpty()) {
                item(key = "banner_slider") {
                    BannerSlider(banners = banners)
                }
            }

            // Section A: Live Tournaments
            item(key = "live_header") {
                CompactSectionHeader(
                    title = "Live Tournaments",
                    trailing = { LivePulseBadge() },
                    modifier = Modifier.padding(top = 2.dp)
                )
            }

            if (liveMatches.isEmpty()) {
                item(key = "live_empty") {
                    EmptyTournamentBanner("No live matches right now. Join upcoming rooms below!")
                }
            } else {
                items(liveMatches, key = { "live_${it.id}" }) { tournament ->
                    CompactTournamentCard(
                        tournament = tournament,
                        isJoined = joinedTournamentIds.contains(tournament.id),
                        onJoinClick = { pendingJoinTournament = tournament }
                    )
                }
            }

            // Section B: Upcoming Tournaments
            item(key = "upcoming_header") {
                CompactSectionHeader(
                    title = "Upcoming Tournaments",
                    icon = Icons.Default.Schedule,
                    trailing = {
                        Text(
                            text = "${upcomingMatches.size} Matches",
                            style = MaterialTheme.typography.bodySmall,
                            color = ArenaTextSecondary
                        )
                    },
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            if (upcomingMatches.isEmpty()) {
                item(key = "upcoming_empty") {
                    EmptyTournamentBanner("No upcoming matches found for \"$searchQuery\".")
                }
            } else {
                items(upcomingMatches, key = { "upcoming_${it.id}" }) { tournament ->
                    CompactTournamentCard(
                        tournament = tournament,
                        isJoined = joinedTournamentIds.contains(tournament.id),
                        onJoinClick = { pendingJoinTournament = tournament }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(6.dp)) }
        }
    }

    pendingJoinTournament?.let { match ->
        val balance = user?.totalBalance ?: 0
        val canAfford = balance >= match.entryFee
        AlertDialog(
            onDismissRequest = { pendingJoinTournament = null },
            containerColor = ArenaSurface,
            title = {
                Text(
                    text = "Confirm Match Entry",
                    style = MaterialTheme.typography.titleMedium,
                    color = ArenaTextPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = match.matchName,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = ArenaTextPrimary
                    )
                    Text(
                        text = "Map: ${match.mapName}  •  ${match.matchTimeLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = ArenaTextSecondary
                    )
                    HorizontalDivider(color = ArenaBorder, modifier = Modifier.padding(vertical = 4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Entry Fee", style = MaterialTheme.typography.bodyMedium, color = ArenaTextSecondary)
                        Text(
                            text = "₹${match.entryFee}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = ArenaOrange
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Your Wallet", style = MaterialTheme.typography.bodyMedium, color = ArenaTextSecondary)
                        Text(
                            text = "₹$balance",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (canAfford) ArenaGreen else Color(0xFFEF4444)
                        )
                    }
                    if (!canAfford) {
                        Text(
                            text = "Low balance! Add ₹${match.entryFee - balance} from Wallet to join.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFEF4444)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        pendingJoinTournament = null
                        if (canAfford) {
                            onJoinTournament(match)
                        } else {
                            onWalletClick()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (canAfford) ArenaOrange else ArenaGreen
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = if (canAfford) "PAY ₹${match.entryFee} & JOIN" else "ADD MONEY",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { pendingJoinTournament = null },
                    border = BorderStroke(1.dp, ArenaBorder),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Cancel", style = MaterialTheme.typography.labelLarge, color = ArenaTextSecondary)
                }
            }
        )
    }
}

@Composable
private fun BannerSlider(banners: List<BannerEntity>) {
    val pagerState = rememberPagerState(pageCount = { banners.size })

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        HorizontalPager(
            state = pagerState,
            pageSpacing = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .height(114.dp)
        ) { page ->
            val banner = banners[page]
            Card(
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_banner_tournament),
                        contentDescription = banner.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        Color(0xD9111827),
                                        Color(0x99111827),
                                        Color(0x33111827)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(
                            color = ArenaOrange,
                            shape = RoundedCornerShape(5.dp)
                        ) {
                            Text(
                                text = banner.badgeText,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                        Column {
                            Text(
                                text = banner.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = banner.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFE2E8F0),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        if (banners.size > 1) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(banners.size) { index ->
                    val selected = pagerState.currentPage == index
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 3.dp)
                            .height(5.dp)
                            .width(if (selected) 16.dp else 5.dp)
                            .clip(CircleShape)
                            .background(if (selected) ArenaOrange else ArenaBorder)
                    )
                }
            }
        }
    }
}

@Composable
private fun CompactTournamentCard(
    tournament: TournamentEntity,
    isJoined: Boolean,
    onJoinClick: () -> Unit
) {
    val isFull = tournament.filledSlots >= tournament.totalSlots
    val progress = (tournament.filledSlots.toFloat() / tournament.totalSlots.coerceAtLeast(1)).coerceIn(0f, 1f)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tournament_card_${tournament.id}"),
        colors = CardDefaults.cardColors(containerColor = ArenaSurface),
        border = BorderStroke(1.dp, ArenaBorder),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Left: Small Bermuda/Map thumbnail
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(9.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_map_bermuda),
                        contentDescription = tournament.mapName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Surface(
                        color = Color(0xCC111827),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                    ) {
                        Text(
                            text = tournament.mapName,
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                        )
                    }
                }

                // Middle: Match Name, Time, Slots Progress
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = tournament.matchName,
                            style = MaterialTheme.typography.titleSmall,
                            color = ArenaTextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (tournament.status == MatchStatus.LIVE) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFEF4444))
                            )
                        }
                    }

                    Text(
                        text = tournament.matchTimeLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = ArenaTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .weight(1f)
                                .height(5.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = if (progress > 0.8f) Color(0xFFEF4444) else ArenaOrange,
                            trackColor = ArenaOrangeSoft
                        )
                        Text(
                            text = "${tournament.filledSlots}/${tournament.totalSlots}",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 11.sp
                            ),
                            color = ArenaTextSecondary
                        )
                    }
                }

                // Right: JOIN button / JOINED state
                when {
                    isJoined -> {
                        Surface(
                            color = ArenaGreenSoft,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, ArenaGreen.copy(alpha = 0.35f))
                        ) {
                            Text(
                                text = "JOINED",
                                style = MaterialTheme.typography.labelMedium,
                                color = ArenaGreen,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                            )
                        }
                    }
                    isFull -> {
                        CompactActionButton(
                            text = "FULL",
                            onClick = {},
                            enabled = false
                        )
                    }
                    else -> {
                        CompactActionButton(
                            text = "JOIN",
                            onClick = onJoinClick,
                            containerColor = ArenaOrange,
                            modifier = Modifier.testTag("join_button_${tournament.id}")
                        )
                    }
                }
            }

            HorizontalDivider(
                color = ArenaBorder,
                modifier = Modifier.padding(vertical = 8.dp)
            )

            // Bottom single compact line: Entry Fee | Per Kill | Winner Prize
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                PrizeBadgeText(label = "Entry", value = "₹${tournament.entryFee}", valueColor = ArenaOrange)
                PrizeBadgeText(label = "Per Kill", value = "₹${tournament.perKill}", valueColor = ArenaGreen)
                PrizeBadgeText(label = "Winner", value = "₹${tournament.winnerPrize}", valueColor = ArenaTextPrimary)
            }
        }
    }
}

@Composable
private fun PrizeBadgeText(label: String, value: String, valueColor: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = "$label:",
            style = MaterialTheme.typography.bodySmall,
            color = ArenaTextSecondary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily),
            color = valueColor,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun EmptyTournamentBanner(message: String) {
    Surface(
        color = ArenaSurface,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, ArenaBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Default.EmojiEvents,
                contentDescription = null,
                tint = ArenaOrange,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = ArenaTextSecondary
            )
        }
    }
}

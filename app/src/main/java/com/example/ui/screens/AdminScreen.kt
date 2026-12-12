package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.AddMoneyRequestEntity
import com.example.data.local.BannerEntity
import com.example.data.local.MatchStatus
import com.example.data.local.RequestStatus
import com.example.data.local.TournamentEntity
import com.example.data.local.UserEntity
import com.example.data.local.WithdrawRequestEntity
import com.example.ui.components.CompactActionButton
import com.example.ui.components.StatMiniBox
import com.example.ui.theme.ArenaAmber
import com.example.ui.theme.ArenaBackground
import com.example.ui.theme.ArenaBlue
import com.example.ui.theme.ArenaBorder
import com.example.ui.theme.ArenaGreen
import com.example.ui.theme.ArenaGreenSoft
import com.example.ui.theme.ArenaLiveRed
import com.example.ui.theme.ArenaOrange
import com.example.ui.theme.ArenaOrangeSoft
import com.example.ui.theme.ArenaSurface
import com.example.ui.theme.ArenaSurfaceMuted
import com.example.ui.theme.ArenaTextPrimary
import com.example.ui.theme.ArenaTextSecondary
import com.example.ui.theme.JetBrainsMonoFamily

@Composable
fun AdminScreen(
    totalUsersCount: Int,
    totalEarnings: Int,
    allUsers: List<UserEntity>,
    tournaments: List<TournamentEntity>,
    addMoneyRequests: List<AddMoneyRequestEntity>,
    withdrawRequests: List<WithdrawRequestEntity>,
    banners: List<BannerEntity>,
    onBack: () -> Unit,
    onCreateTournament: (
        matchName: String,
        mapName: String,
        matchTimeLabel: String,
        minutesFromNow: Int,
        entryFee: Int,
        perKill: Int,
        winnerPrize: Int,
        totalSlots: Int,
        status: String,
        onDone: () -> Unit
    ) -> Unit,
    onUpdateRoom: (tournamentId: Long, roomId: String, password: String, status: String) -> Unit,
    onSubmitResult: (tournamentId: Long, ffUid: String, kills: Int, isWinner: Boolean, onDone: () -> Unit) -> Unit,
    onApproveAddMoney: (Long) -> Unit,
    onRejectAddMoney: (Long) -> Unit,
    onApproveWithdraw: (Long) -> Unit,
    onRejectWithdraw: (Long) -> Unit,
    onAddBanner: (title: String, subtitle: String, badge: String, onDone: () -> Unit) -> Unit,
    onToggleBanner: (BannerEntity) -> Unit,
    onDeleteBanner: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val sections = listOf("Dashboard", "Create", "Rooms", "Results", "Requests", "Banners")
    var selectedSection by remember { mutableIntStateOf(0) }

    val liveCount = remember(tournaments) { tournaments.count { it.status == MatchStatus.LIVE } }
    val pendingCount = remember(addMoneyRequests, withdrawRequests) {
        addMoneyRequests.count { it.status == RequestStatus.PENDING } +
            withdrawRequests.count { it.status == RequestStatus.PENDING }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ArenaBackground)
    ) {
        Surface(color = ArenaSurface, shadowElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_button")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = ArenaTextPrimary
                        )
                    }
                    Text(
                        text = "Pro Admin Console",
                        style = MaterialTheme.typography.titleLarge,
                        color = ArenaTextPrimary
                    )
                }

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(sections.size) { index ->
                        val active = selectedSection == index
                        Surface(
                            color = if (active) ArenaOrange else ArenaSurfaceMuted,
                            border = BorderStroke(1.dp, if (active) ArenaOrange else ArenaBorder),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { selectedSection = index }
                                .testTag("admin_section_${sections[index].lowercase()}")
                        ) {
                            Text(
                                text = sections[index],
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) Color.White else ArenaTextPrimary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }
        }

        when (selectedSection) {
            0 -> AdminDashboardSection(
                totalUsersCount = totalUsersCount,
                totalEarnings = totalEarnings,
                liveCount = liveCount,
                pendingCount = pendingCount,
                users = allUsers
            )
            1 -> AdminCreateTournamentSection(onCreateTournament = onCreateTournament)
            2 -> AdminRoomSection(tournaments = tournaments, onUpdateRoom = onUpdateRoom)
            3 -> AdminResultSection(
                tournaments = tournaments,
                users = allUsers,
                onSubmitResult = onSubmitResult
            )
            4 -> AdminRequestsSection(
                addMoneyRequests = addMoneyRequests,
                withdrawRequests = withdrawRequests,
                onApproveAddMoney = onApproveAddMoney,
                onRejectAddMoney = onRejectAddMoney,
                onApproveWithdraw = onApproveWithdraw,
                onRejectWithdraw = onRejectWithdraw
            )
            else -> AdminBannersSection(
                banners = banners,
                onAddBanner = onAddBanner,
                onToggleBanner = onToggleBanner,
                onDeleteBanner = onDeleteBanner
            )
        }
    }
}

@Composable
private fun AdminDashboardSection(
    totalUsersCount: Int,
    totalEarnings: Int,
    liveCount: Int,
    pendingCount: Int,
    users: List<UserEntity>
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(key = "dash_grid_1") {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatMiniBox(
                    label = "Total Users",
                    value = "$totalUsersCount",
                    accentColor = ArenaBlue,
                    modifier = Modifier.weight(1f)
                )
                StatMiniBox(
                    label = "Total Earnings",
                    value = "₹$totalEarnings",
                    accentColor = ArenaGreen,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item(key = "dash_grid_2") {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatMiniBox(
                    label = "Live Tournaments",
                    value = "$liveCount",
                    accentColor = ArenaLiveRed,
                    modifier = Modifier.weight(1f)
                )
                StatMiniBox(
                    label = "Pending Requests",
                    value = "$pendingCount",
                    accentColor = ArenaOrange,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item(key = "users_title") {
            Text(
                text = "Registered Players",
                style = MaterialTheme.typography.titleMedium,
                color = ArenaTextPrimary,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
        items(users.filter { !it.isAdmin }, key = { it.id }) { player ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = ArenaSurface),
                border = BorderStroke(1.dp, ArenaBorder),
                shape = RoundedCornerShape(10.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(player.name, style = MaterialTheme.typography.titleSmall, color = ArenaTextPrimary)
                        Text(
                            text = "UID: ${player.ffUid} • ${player.phone}",
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily),
                            color = ArenaTextSecondary
                        )
                    }
                    Text(
                        text = "₹${player.totalBalance}",
                        style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily),
                        color = ArenaGreen,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdminCreateTournamentSection(
    onCreateTournament: (
        matchName: String,
        mapName: String,
        matchTimeLabel: String,
        minutesFromNow: Int,
        entryFee: Int,
        perKill: Int,
        winnerPrize: Int,
        totalSlots: Int,
        status: String,
        onDone: () -> Unit
    ) -> Unit
) {
    var matchName by remember { mutableStateOf("") }
    var selectedMap by remember { mutableStateOf("Bermuda") }
    var timeLabel by remember { mutableStateOf("Today 8:30 PM • Solo") }
    var minsFromNow by remember { mutableStateOf("20") }
    var entryFee by remember { mutableStateOf("10") }
    var perKill by remember { mutableStateOf("7") }
    var winnerPrize by remember { mutableStateOf("20") }
    var totalSlots by remember { mutableStateOf("48") }
    var status by remember { mutableStateOf(MatchStatus.UPCOMING) }

    val maps = listOf("Bermuda", "Purgatory", "Kalahari", "Alpine")

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = ArenaSurface),
                border = BorderStroke(1.dp, ArenaBorder),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Create New Tournament", style = MaterialTheme.typography.titleMedium)

                    OutlinedTextField(
                        value = matchName,
                        onValueChange = { matchName = it },
                        label = { Text("Match Name (e.g. Bermuda Pro #105)") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_create_match_name")
                    )

                    Text("Select Map", style = MaterialTheme.typography.bodySmall, color = ArenaTextSecondary)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        maps.forEach { map ->
                            val selected = selectedMap == map
                            Surface(
                                color = if (selected) ArenaOrange else ArenaSurfaceMuted,
                                border = BorderStroke(1.dp, if (selected) ArenaOrange else ArenaBorder),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { selectedMap = map }
                            ) {
                                Text(
                                    text = map,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) Color.White else ArenaTextPrimary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = timeLabel,
                            onValueChange = { timeLabel = it },
                            label = { Text("Time Label") },
                            singleLine = true,
                            modifier = Modifier.weight(1.4f)
                        )
                        OutlinedTextField(
                            value = minsFromNow,
                            onValueChange = { minsFromNow = it.filter { c -> c.isDigit() } },
                            label = { Text("Starts (min)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(0.8f)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = entryFee,
                            onValueChange = { entryFee = it.filter { c -> c.isDigit() } },
                            label = { Text("Entry ₹") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = perKill,
                            onValueChange = { perKill = it.filter { c -> c.isDigit() } },
                            label = { Text("Per Kill ₹") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = winnerPrize,
                            onValueChange = { winnerPrize = it.filter { c -> c.isDigit() } },
                            label = { Text("Winner ₹") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = totalSlots,
                            onValueChange = { totalSlots = it.filter { c -> c.isDigit() } },
                            label = { Text("Total Slots") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(MatchStatus.UPCOMING, MatchStatus.LIVE).forEach { st ->
                            val selected = status == st
                            Surface(
                                color = if (selected) ArenaGreenSoft else ArenaSurfaceMuted,
                                border = BorderStroke(1.dp, if (selected) ArenaGreen else ArenaBorder),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { status = st }
                            ) {
                                Text(
                                    text = st,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) ArenaGreen else ArenaTextSecondary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }

                    Button(
                        onClick = {
                            onCreateTournament(
                                matchName,
                                selectedMap,
                                timeLabel,
                                minsFromNow.toIntOrNull() ?: 20,
                                entryFee.toIntOrNull() ?: 10,
                                perKill.toIntOrNull() ?: 7,
                                winnerPrize.toIntOrNull() ?: 20,
                                totalSlots.toIntOrNull() ?: 48,
                                status
                            ) {
                                matchName = ""
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .testTag("admin_create_tournament_button"),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ArenaOrange)
                    ) {
                        Text("CREATE TOURNAMENT", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminRoomSection(
    tournaments: List<TournamentEntity>,
    onUpdateRoom: (tournamentId: Long, roomId: String, password: String, status: String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(tournaments, key = { it.id }) { match ->
            var roomId by remember(match.id, match.roomId) { mutableStateOf(match.roomId) }
            var password by remember(match.id, match.roomPassword) { mutableStateOf(match.roomPassword) }
            var status by remember(match.id, match.status) { mutableStateOf(match.status) }

            Card(
                colors = CardDefaults.cardColors(containerColor = ArenaSurface),
                border = BorderStroke(1.dp, ArenaBorder),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(match.matchName, style = MaterialTheme.typography.titleSmall, color = ArenaTextPrimary)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = roomId,
                            onValueChange = { roomId = it },
                            label = { Text("Room ID") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text("Password") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(MatchStatus.UPCOMING, MatchStatus.LIVE, MatchStatus.COMPLETED).forEach { st ->
                                val active = status == st
                                Surface(
                                    color = if (active) ArenaOrangeSoft else ArenaSurfaceMuted,
                                    border = BorderStroke(1.dp, if (active) ArenaOrange else ArenaBorder),
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .clickable { status = st }
                                ) {
                                    Text(
                                        text = st,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (active) ArenaOrange else ArenaTextSecondary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                        CompactActionButton(
                            text = "SAVE",
                            onClick = { onUpdateRoom(match.id, roomId, password, status) },
                            containerColor = ArenaGreen
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminResultSection(
    tournaments: List<TournamentEntity>,
    users: List<UserEntity>,
    onSubmitResult: (tournamentId: Long, ffUid: String, kills: Int, isWinner: Boolean, onDone: () -> Unit) -> Unit
) {
    var selectedTournament by remember(tournaments) { mutableStateOf(tournaments.firstOrNull()) }
    var ffUid by remember { mutableStateOf("") }
    var killsText by remember { mutableStateOf("0") }
    var isWinner by remember { mutableStateOf(false) }

    val kills = killsText.toIntOrNull() ?: 0
    val perKill = selectedTournament?.perKill ?: 0
    val winnerPrize = selectedTournament?.winnerPrize ?: 0
    val computedTotal = (kills * perKill) + if (isWinner) winnerPrize else 0

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = ArenaSurface),
                border = BorderStroke(1.dp, ArenaBorder),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Declare Player Result", style = MaterialTheme.typography.titleMedium)

                    Text("Select Match", style = MaterialTheme.typography.bodySmall, color = ArenaTextSecondary)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(tournaments, key = { it.id }) { match ->
                            val selected = selectedTournament?.id == match.id
                            Surface(
                                color = if (selected) ArenaOrange else ArenaSurfaceMuted,
                                border = BorderStroke(1.dp, if (selected) ArenaOrange else ArenaBorder),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { selectedTournament = match }
                            ) {
                                Text(
                                    text = match.matchName,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) Color.White else ArenaTextPrimary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    val players = users.filter { !it.isAdmin }
                    if (players.isNotEmpty()) {
                        Text("Quick Select Player UID", style = MaterialTheme.typography.bodySmall, color = ArenaTextSecondary)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(players, key = { it.id }) { player ->
                                Surface(
                                    color = if (ffUid == player.ffUid) ArenaGreenSoft else ArenaSurfaceMuted,
                                    border = BorderStroke(1.dp, if (ffUid == player.ffUid) ArenaGreen else ArenaBorder),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { ffUid = player.ffUid }
                                ) {
                                    Text(
                                        text = "${player.name} (${player.ffUid})",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ArenaTextPrimary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = ffUid,
                        onValueChange = { ffUid = it.trim() },
                        label = { Text("Player Free Fire UID") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_result_uid_input")
                    )

                    OutlinedTextField(
                        value = killsText,
                        onValueChange = { killsText = it.filter { c -> c.isDigit() }.take(3) },
                        label = { Text("Total Kills") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_result_kills_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Match Winner (Booyah!)", style = MaterialTheme.typography.bodyMedium)
                        Switch(
                            checked = isWinner,
                            onCheckedChange = { isWinner = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = ArenaGreen)
                        )
                    }

                    Surface(
                        color = ArenaGreenSoft,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Auto Prize Formula: ($kills × ₹$perKill) + ${if (isWinner) "₹$winnerPrize" else "₹0"} = ₹$computedTotal",
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily),
                            color = ArenaGreen,
                            modifier = Modifier.padding(10.dp)
                        )
                    }

                    Button(
                        onClick = {
                            val matchId = selectedTournament?.id ?: return@Button
                            onSubmitResult(matchId, ffUid, kills, isWinner) {
                                killsText = "0"
                                isWinner = false
                            }
                        },
                        enabled = selectedTournament != null && ffUid.isNotBlank(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .testTag("admin_submit_result_button"),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ArenaGreen)
                    ) {
                        Text("CREDIT ₹$computedTotal TO WALLET", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminRequestsSection(
    addMoneyRequests: List<AddMoneyRequestEntity>,
    withdrawRequests: List<WithdrawRequestEntity>,
    onApproveAddMoney: (Long) -> Unit,
    onRejectAddMoney: (Long) -> Unit,
    onApproveWithdraw: (Long) -> Unit,
    onRejectWithdraw: (Long) -> Unit
) {
    var showAddMoneyTab by remember { mutableStateOf(true) }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                color = if (showAddMoneyTab) ArenaGreen else ArenaSurface,
                border = BorderStroke(1.dp, if (showAddMoneyTab) ArenaGreen else ArenaBorder),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { showAddMoneyTab = true }
            ) {
                Text(
                    text = "Add Money (${addMoneyRequests.count { it.status == RequestStatus.PENDING }})",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (showAddMoneyTab) Color.White else ArenaTextPrimary,
                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 12.dp)
                )
            }
            Surface(
                color = if (!showAddMoneyTab) ArenaOrange else ArenaSurface,
                border = BorderStroke(1.dp, if (!showAddMoneyTab) ArenaOrange else ArenaBorder),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { showAddMoneyTab = false }
            ) {
                Text(
                    text = "Withdraw (${withdrawRequests.count { it.status == RequestStatus.PENDING }})",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (!showAddMoneyTab) Color.White else ArenaTextPrimary,
                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 12.dp)
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (showAddMoneyTab) {
                if (addMoneyRequests.isEmpty()) {
                    item { EmptyRequestCard("No Add Money requests yet.") }
                } else {
                    items(addMoneyRequests, key = { it.id }) { req ->
                        RequestApprovalCard(
                            title = "${req.userName} (${req.userPhone})",
                            subtitle = "UTR: ${req.utrNumber}",
                            amount = req.amount,
                            status = req.status,
                            onApprove = { onApproveAddMoney(req.id) },
                            onReject = { onRejectAddMoney(req.id) }
                        )
                    }
                }
            } else {
                if (withdrawRequests.isEmpty()) {
                    item { EmptyRequestCard("No Withdraw requests yet.") }
                } else {
                    items(withdrawRequests, key = { it.id }) { req ->
                        RequestApprovalCard(
                            title = "${req.userName} (${req.userPhone})",
                            subtitle = "UPI: ${req.upiId}",
                            amount = req.amount,
                            status = req.status,
                            onApprove = { onApproveWithdraw(req.id) },
                            onReject = { onRejectWithdraw(req.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RequestApprovalCard(
    title: String,
    subtitle: String,
    amount: Int,
    status: String,
    onApprove: () -> Unit,
    onReject: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = ArenaSurface),
        border = BorderStroke(1.dp, ArenaBorder),
        shape = RoundedCornerShape(10.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleSmall, color = ArenaTextPrimary)
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily),
                        color = ArenaTextSecondary
                    )
                }
                Text(
                    text = "₹$amount",
                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFamily),
                    color = ArenaGreen,
                    fontWeight = FontWeight.Bold
                )
            }

            if (status == RequestStatus.PENDING) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onReject,
                        modifier = Modifier.weight(1f),
                        border = BorderStroke(1.dp, ArenaLiveRed),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = null, tint = ArenaLiveRed, modifier = Modifier.size(16.dp))
                        Text(" Reject", color = ArenaLiveRed, style = MaterialTheme.typography.labelMedium)
                    }
                    Button(
                        onClick = onApprove,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = ArenaGreen),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        Text(" Approve", style = MaterialTheme.typography.labelMedium)
                    }
                }
            } else {
                Text(
                    text = "Status: $status",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (status == RequestStatus.APPROVED) ArenaGreen else ArenaLiveRed
                )
            }
        }
    }
}

@Composable
private fun EmptyRequestCard(message: String) {
    Surface(
        color = ArenaSurface,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, ArenaBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = ArenaTextSecondary,
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Composable
private fun AdminBannersSection(
    banners: List<BannerEntity>,
    onAddBanner: (title: String, subtitle: String, badge: String, onDone: () -> Unit) -> Unit,
    onToggleBanner: (BannerEntity) -> Unit,
    onDeleteBanner: (Long) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var subtitle by remember { mutableStateOf("") }
    var badge by remember { mutableStateOf("PROMO") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = ArenaSurface),
                border = BorderStroke(1.dp, ArenaBorder),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Add Home Banner", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Banner Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = subtitle,
                        onValueChange = { subtitle = it },
                        label = { Text("Banner Subtitle") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = badge,
                        onValueChange = { badge = it.uppercase().take(10) },
                        label = { Text("Badge (e.g. HOT, NEW)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            onAddBanner(title, subtitle, badge) {
                                title = ""
                                subtitle = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = ArenaOrange),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.AddCircleOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                        Text(" PUBLISH BANNER", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        items(banners, key = { it.id }) { banner ->
            Card(
                colors = CardDefaults.cardColors(containerColor = ArenaSurface),
                border = BorderStroke(1.dp, ArenaBorder),
                shape = RoundedCornerShape(10.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(banner.title, style = MaterialTheme.typography.titleSmall, color = ArenaTextPrimary)
                        Text(banner.subtitle, style = MaterialTheme.typography.bodySmall, color = ArenaTextSecondary)
                    }
                    Switch(
                        checked = banner.isActive,
                        onCheckedChange = { onToggleBanner(banner) },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = ArenaGreen)
                    )
                    IconButton(onClick = { onDeleteBanner(banner.id) }) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = "Delete Banner", tint = ArenaLiveRed)
                    }
                }
            }
        }
    }
}

package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ReceiptLong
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.TransactionEntity
import com.example.data.local.UserEntity
import com.example.ui.components.CompactSectionHeader
import com.example.ui.theme.ArenaAmber
import com.example.ui.theme.ArenaAmberSoft
import com.example.ui.theme.ArenaBackground
import com.example.ui.theme.ArenaBorder
import com.example.ui.theme.ArenaGreen
import com.example.ui.theme.ArenaGreenSoft
import com.example.ui.theme.ArenaLiveRed
import com.example.ui.theme.ArenaLiveSoft
import com.example.ui.theme.ArenaOrange
import com.example.ui.theme.ArenaSurface
import com.example.ui.theme.ArenaSurfaceMuted
import com.example.ui.theme.ArenaTextPrimary
import com.example.ui.theme.ArenaTextSecondary
import com.example.ui.theme.JetBrainsMonoFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun WalletScreen(
    user: UserEntity?,
    transactions: List<TransactionEntity>,
    onSubmitAddMoney: (amount: Int, utr: String, onDone: () -> Unit) -> Unit,
    onSubmitWithdraw: (amount: Int, upiId: String, onDone: () -> Unit) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddMoneyDialog by remember { mutableStateOf(false) }
    var showWithdrawDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ArenaBackground)
    ) {
        Surface(color = ArenaSurface, shadowElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "My Wallet",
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
            // Paytm-style Balance Card
            item(key = "balance_card") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = ArenaSurface),
                    border = BorderStroke(1.dp, ArenaBorder),
                    shape = RoundedCornerShape(14.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Total Wallet Balance",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ArenaTextSecondary
                                )
                                Text(
                                    text = "₹${user?.totalBalance ?: 0}",
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontFamily = JetBrainsMonoFamily,
                                        fontSize = 20.sp
                                    ),
                                    color = ArenaTextPrimary
                                )
                            }
                            Surface(
                                color = ArenaGreenSoft,
                                shape = CircleShape,
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.AccountBalanceWallet,
                                        contentDescription = null,
                                        tint = ArenaGreen,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = ArenaBorder)

                        // Deposit / Winnings / Bonus breakdown
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            WalletSubBalance(
                                label = "Added",
                                amount = user?.depositBalance ?: 0,
                                color = ArenaTextPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            WalletSubBalance(
                                label = "Winnings",
                                amount = user?.winningsBalance ?: 0,
                                color = ArenaGreen,
                                modifier = Modifier.weight(1f)
                            )
                            WalletSubBalance(
                                label = "Bonus",
                                amount = user?.bonusBalance ?: 0,
                                color = ArenaOrange,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        // Add Money (Green) & Withdraw (White Border)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { showAddMoneyDialog = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .testTag("add_money_button"),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ArenaGreen)
                            ) {
                                Text("Add Money", style = MaterialTheme.typography.labelLarge)
                            }

                            OutlinedButton(
                                onClick = { showWithdrawDialog = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .testTag("withdraw_button"),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, ArenaBorder),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = ArenaSurface,
                                    contentColor = ArenaTextPrimary
                                )
                            ) {
                                Text("Withdraw", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }

            item(key = "tx_header") {
                CompactSectionHeader(
                    title = "Transaction History",
                    icon = Icons.Default.ReceiptLong,
                    trailing = {
                        Text(
                            text = "${transactions.size} Records",
                            style = MaterialTheme.typography.bodySmall,
                            color = ArenaTextSecondary
                        )
                    },
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            if (transactions.isEmpty()) {
                item(key = "tx_empty") {
                    Surface(
                        color = ArenaSurface,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, ArenaBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "No transactions yet",
                                style = MaterialTheme.typography.titleSmall,
                                color = ArenaTextPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Add money or join a match to see Paytm-style passbook entries.",
                                style = MaterialTheme.typography.bodySmall,
                                color = ArenaTextSecondary
                            )
                        }
                    }
                }
            } else {
                items(transactions, key = { it.id }) { tx ->
                    TransactionRowCard(tx)
                }
            }
        }
    }

    if (showAddMoneyDialog) {
        AddMoneyDialog(
            onDismiss = { showAddMoneyDialog = false },
            onShowMessage = onShowMessage,
            onSubmit = { amount, utr ->
                onSubmitAddMoney(amount, utr) {
                    showAddMoneyDialog = false
                }
            }
        )
    }

    if (showWithdrawDialog) {
        WithdrawDialog(
            winningsBalance = user?.winningsBalance ?: 0,
            onDismiss = { showWithdrawDialog = false },
            onSubmit = { amount, upi ->
                onSubmitWithdraw(amount, upi) {
                    showWithdrawDialog = false
                }
            }
        )
    }
}

@Composable
private fun WalletSubBalance(
    label: String,
    amount: Int,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = ArenaTextSecondary
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = "₹$amount",
            style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily),
            color = color,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun TransactionRowCard(tx: TransactionEntity) {
    val dateStr = remember(tx.createdAt) {
        SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(tx.createdAt))
    }
    val statusBg = when (tx.status) {
        "Success" -> ArenaGreenSoft
        "Pending" -> ArenaAmberSoft
        else -> ArenaLiveSoft
    }
    val statusFg = when (tx.status) {
        "Success" -> ArenaGreen
        "Pending" -> ArenaAmber
        else -> ArenaLiveRed
    }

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
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                color = if (tx.isCredit) ArenaGreenSoft else ArenaSurfaceMuted,
                shape = CircleShape,
                modifier = Modifier.size(34.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (tx.isCredit) Icons.Default.ArrowDownward else Icons.Default.ArrowUpward,
                        contentDescription = null,
                        tint = if (tx.isCredit) ArenaGreen else ArenaOrange,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tx.title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = ArenaTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = dateStr,
                        style = MaterialTheme.typography.bodySmall,
                        color = ArenaTextSecondary
                    )
                    Surface(color = statusBg, shape = RoundedCornerShape(4.dp)) {
                        Text(
                            text = tx.status,
                            style = MaterialTheme.typography.labelSmall,
                            color = statusFg,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                        )
                    }
                }
            }

            Text(
                text = "${if (tx.isCredit) "+" else "-"}₹${tx.amount}",
                style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily),
                color = if (tx.isCredit) ArenaGreen else ArenaTextPrimary,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddMoneyDialog(
    onDismiss: () -> Unit,
    onShowMessage: (String) -> Unit,
    onSubmit: (amount: Int, utr: String) -> Unit
) {
    val chips = listOf(10, 50, 100, 200, 500)
    var amountText by remember { mutableStateOf("100") }
    var utrText by remember { mutableStateOf("") }
    val clipboard = LocalClipboardManager.current
    val upiId = "6263704385@upi"

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ArenaSurface,
        title = {
            Text("Add Money via UPI", style = MaterialTheme.typography.titleMedium, color = ArenaTextPrimary)
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Select Amount", style = MaterialTheme.typography.bodySmall, color = ArenaTextSecondary)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    chips.forEach { value ->
                        val selected = amountText == value.toString()
                        Surface(
                            color = if (selected) ArenaGreen else ArenaSurfaceMuted,
                            border = BorderStroke(1.dp, if (selected) ArenaGreen else ArenaBorder),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { amountText = value.toString() }
                        ) {
                            Text(
                                text = "₹$value",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) Color.White else ArenaTextPrimary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { ch -> ch.isDigit() }.take(5) },
                    label = { Text("Amount (₹)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_money_amount_input")
                )

                // QR Code + UPI ID
                Surface(
                    color = ArenaSurfaceMuted,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, ArenaBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_upi_qr),
                            contentDescription = "UPI QR Code for $upiId",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(230.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.Black),
                            contentScale = ContentScale.Fit
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "UPI: $upiId",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily),
                                color = ArenaTextPrimary
                            )
                            IconButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString(upiId))
                                    onShowMessage("UPI ID copied: $upiId")
                                },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = "Copy UPI ID",
                                    tint = ArenaOrange,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = utrText,
                    onValueChange = { utrText = it.trim().take(20) },
                    label = { Text("Enter 12-Digit UTR / Ref No.") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_money_utr_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = amountText.toIntOrNull() ?: 0
                    onSubmit(amt, utrText)
                },
                colors = ButtonDefaults.buttonColors(containerColor = ArenaGreen),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.testTag("submit_add_money_button")
            ) {
                Text("SUBMIT", style = MaterialTheme.typography.labelLarge)
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                border = BorderStroke(1.dp, ArenaBorder),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Cancel", style = MaterialTheme.typography.labelLarge, color = ArenaTextSecondary)
            }
        }
    )
}

@Composable
private fun WithdrawDialog(
    winningsBalance: Int,
    onDismiss: () -> Unit,
    onSubmit: (amount: Int, upiId: String) -> Unit
) {
    var amountText by remember { mutableStateOf("") }
    var upiText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ArenaSurface,
        title = {
            Text("Withdraw Winnings", style = MaterialTheme.typography.titleMedium, color = ArenaTextPrimary)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    color = ArenaGreenSoft,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Available Winnings: ₹$winningsBalance (Min ₹20)",
                        style = MaterialTheme.typography.bodySmall,
                        color = ArenaGreen,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(10.dp)
                    )
                }

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { ch -> ch.isDigit() }.take(5) },
                    label = { Text("Withdraw Amount (₹)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("withdraw_amount_input")
                )

                OutlinedTextField(
                    value = upiText,
                    onValueChange = { upiText = it.trim() },
                    label = { Text("Your UPI ID (e.g. player@okicici)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("withdraw_upi_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = amountText.toIntOrNull() ?: 0
                    onSubmit(amt, upiText)
                },
                colors = ButtonDefaults.buttonColors(containerColor = ArenaOrange),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.testTag("submit_withdraw_button")
            ) {
                Text("WITHDRAW", style = MaterialTheme.typography.labelLarge)
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                border = BorderStroke(1.dp, ArenaBorder),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Cancel", style = MaterialTheme.typography.labelLarge, color = ArenaTextSecondary)
            }
        }
    )
}

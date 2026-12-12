package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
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
import com.example.ui.viewmodel.AuthUiState

@Composable
fun AuthScreen(
    authState: AuthUiState,
    onPhoneChanged: (String) -> Unit,
    onOtpChanged: (String) -> Unit,
    onSignupFieldsChanged: (name: String, ffUid: String, referral: String) -> Unit,
    onSendOtp: () -> Unit,
    onVerifyOtp: () -> Unit,
    onChangePhone: () -> Unit,
    onToggleAdminMode: (Boolean) -> Unit,
    onAdminPasscodeChanged: (String) -> Unit,
    onAdminLogin: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ArenaBackground)
            .imePadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 480.dp)
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Compact Brand Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_battle_arena_fg),
                    contentDescription = "Battle Arena Logo",
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop
                )
                Column {
                    Text(
                        text = "Battle Arena",
                        style = MaterialTheme.typography.titleLarge,
                        color = ArenaTextPrimary
                    )
                    Text(
                        text = "Free Fire Esports Tournaments",
                        style = MaterialTheme.typography.bodySmall,
                        color = ArenaTextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Mode Switcher (Player OTP vs Admin Panel)
            Surface(
                color = ArenaSurface,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, ArenaBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(4.dp)) {
                    val playerSelected = !authState.isAdminMode
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (playerSelected) ArenaOrange else Color.Transparent)
                            .clickable { onToggleAdminMode(false) }
                            .testTag("auth_player_tab"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.SportsEsports,
                                contentDescription = null,
                                tint = if (playerSelected) Color.White else ArenaTextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Player Login",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (playerSelected) Color.White else ArenaTextSecondary
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (!playerSelected) ArenaOrange else Color.Transparent)
                            .clickable { onToggleAdminMode(true) }
                            .testTag("auth_admin_tab"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AdminPanelSettings,
                                contentDescription = null,
                                tint = if (!playerSelected) Color.White else ArenaTextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Admin Login",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (!playerSelected) Color.White else ArenaTextSecondary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = ArenaSurface),
                border = BorderStroke(1.dp, ArenaBorder),
                shape = RoundedCornerShape(14.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (authState.isAdminMode) {
                        Text(
                            text = "Admin Console Access",
                            style = MaterialTheme.typography.titleMedium,
                            color = ArenaTextPrimary
                        )
                        Text(
                            text = "Manage tournaments, room credentials, results, payouts & banners.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ArenaTextSecondary
                        )

                        OutlinedTextField(
                            value = authState.adminPasscode,
                            onValueChange = onAdminPasscodeChanged,
                            label = { Text("Admin Passcode (Default: 1234)") },
                            leadingIcon = {
                                Icon(Icons.Default.Lock, contentDescription = null, tint = ArenaOrange)
                            },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_passcode_input"),
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = ArenaOrange,
                                unfocusedBorderColor = ArenaBorder
                            )
                        )

                        Button(
                            onClick = onAdminLogin,
                            enabled = !authState.isBusy && authState.adminPasscode.isNotEmpty(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .testTag("admin_login_button"),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ArenaOrange)
                        ) {
                            Text("ENTER ADMIN PANEL", style = MaterialTheme.typography.labelLarge)
                        }
                    } else {
                        Text(
                            text = if (!authState.otpSent) "Login or Sign Up with Mobile"
                            else if (authState.isNewUserSignup) "Complete Player Signup"
                            else "Enter Verification OTP",
                            style = MaterialTheme.typography.titleMedium,
                            color = ArenaTextPrimary
                        )

                        OutlinedTextField(
                            value = authState.phone,
                            onValueChange = onPhoneChanged,
                            enabled = !authState.otpSent,
                            label = { Text("10-Digit Mobile Number") },
                            prefix = { Text("+91 ", fontWeight = FontWeight.SemiBold) },
                            leadingIcon = {
                                Icon(Icons.Default.PhoneAndroid, contentDescription = null, tint = ArenaOrange)
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("phone_input"),
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = ArenaOrange,
                                unfocusedBorderColor = ArenaBorder
                            )
                        )

                        if (!authState.otpSent) {
                            Button(
                                onClick = onSendOtp,
                                enabled = authState.phone.length == 10 && !authState.isBusy,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(46.dp)
                                    .testTag("send_otp_button"),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ArenaOrange)
                            ) {
                                Text("GET OTP", style = MaterialTheme.typography.labelLarge)
                            }
                        }

                        AnimatedVisibility(visible = authState.otpSent) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                // Instant OTP hint banner for smooth local verification
                                Surface(
                                    color = ArenaGreenSoft,
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Verification OTP: ${authState.generatedOtp}",
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontFamily = JetBrainsMonoFamily
                                            ),
                                            color = ArenaGreen
                                        )
                                        Text(
                                            text = "Auto-fill",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = ArenaOrange,
                                            modifier = Modifier.clickable {
                                                onOtpChanged(authState.generatedOtp)
                                            }
                                        )
                                    }
                                }

                                OutlinedTextField(
                                    value = authState.enteredOtp,
                                    onValueChange = onOtpChanged,
                                    label = { Text("Enter 6-Digit OTP") },
                                    leadingIcon = {
                                        Icon(Icons.Default.Lock, contentDescription = null, tint = ArenaGreen)
                                    },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("otp_input"),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = ArenaGreen,
                                        unfocusedBorderColor = ArenaBorder
                                    )
                                )

                                if (authState.isNewUserSignup) {
                                    Surface(
                                        color = ArenaOrangeSoft,
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "New player signup • Wallet starts at ₹0",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = ArenaOrange,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }

                                    OutlinedTextField(
                                        value = authState.name,
                                        onValueChange = {
                                            onSignupFieldsChanged(it, authState.ffUid, authState.referralCode)
                                        },
                                        label = { Text("Player Name") },
                                        leadingIcon = {
                                            Icon(Icons.Default.Person, contentDescription = null, tint = ArenaOrange)
                                        },
                                        singleLine = true,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("signup_name_input"),
                                        shape = RoundedCornerShape(10.dp)
                                    )

                                    OutlinedTextField(
                                        value = authState.ffUid,
                                        onValueChange = {
                                            onSignupFieldsChanged(authState.name, it, authState.referralCode)
                                        },
                                        label = { Text("Free Fire UID") },
                                        leadingIcon = {
                                            Icon(Icons.Default.Badge, contentDescription = null, tint = ArenaOrange)
                                        },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("signup_uid_input"),
                                        shape = RoundedCornerShape(10.dp)
                                    )

                                    OutlinedTextField(
                                        value = authState.referralCode,
                                        onValueChange = {
                                            onSignupFieldsChanged(authState.name, authState.ffUid, it)
                                        },
                                        label = { Text("Referral Code (Optional)") },
                                        leadingIcon = {
                                            Icon(Icons.Default.CardGiftcard, contentDescription = null, tint = ArenaTextSecondary)
                                        },
                                        singleLine = true,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("signup_referral_input"),
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = onChangePhone,
                                        modifier = Modifier
                                            .weight(0.4f)
                                            .height(46.dp),
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, ArenaBorder)
                                    ) {
                                        Text("Edit", style = MaterialTheme.typography.labelLarge, color = ArenaTextSecondary)
                                    }

                                    Button(
                                        onClick = onVerifyOtp,
                                        enabled = authState.enteredOtp.length == 6 && !authState.isBusy,
                                        modifier = Modifier
                                            .weight(0.6f)
                                            .height(46.dp)
                                            .testTag("verify_otp_button"),
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = ArenaGreen)
                                    ) {
                                        Text(
                                            text = if (authState.isNewUserSignup) "SIGN UP" else "LOGIN",
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "100% Fair Play • Instant Room Updates • Secure Wallet",
                style = MaterialTheme.typography.bodySmall,
                color = ArenaTextSecondary
            )
        }
    }
}

package com.example.data.repository

import androidx.room.withTransaction
import com.example.data.local.AddMoneyRequestEntity
import com.example.data.local.BannerEntity
import com.example.data.local.BattleArenaDatabase
import com.example.data.local.JoinedTournamentDetail
import com.example.data.local.MatchStatus
import com.example.data.local.RequestStatus
import com.example.data.local.SessionPreferences
import com.example.data.local.TournamentEntity
import com.example.data.local.TournamentPlayerEntity
import com.example.data.local.TransactionEntity
import com.example.data.local.UserEntity
import com.example.data.local.WithdrawRequestEntity
import kotlinx.coroutines.flow.Flow

class BattleArenaRepository(
    private val db: BattleArenaDatabase,
    private val prefs: SessionPreferences
) {
    private val dao = db.dao()

    val loggedInUserId: Flow<Long?> = prefs.loggedInUserId
    val matchAlertsEnabled: Flow<Boolean> = prefs.matchAlertsEnabled
    val roomSoundEnabled: Flow<Boolean> = prefs.roomSoundEnabled

    fun observeUser(userId: Long): Flow<UserEntity?> = dao.observeUserById(userId)
    fun observeAllUsers(): Flow<List<UserEntity>> = dao.observeAllUsers()
    fun observeUserCount(): Flow<Int> = dao.observeUserCount()
    fun observeAllTournaments(): Flow<List<TournamentEntity>> = dao.observeAllTournaments()
    fun observeJoinedTournamentIds(userId: Long): Flow<List<Long>> = dao.observeJoinedTournamentIds(userId)
    fun observeJoinedTournaments(userId: Long): Flow<List<JoinedTournamentDetail>> = dao.observeJoinedTournaments(userId)
    fun observePlayersForTournament(tournamentId: Long): Flow<List<TournamentPlayerEntity>> =
        dao.observePlayersForTournament(tournamentId)
    fun observeTransactions(userId: Long): Flow<List<TransactionEntity>> = dao.observeTransactionsForUser(userId)
    fun observeTotalEntryCollections(): Flow<Int> = dao.observeTotalEntryCollections()
    fun observeAllAddMoneyRequests(): Flow<List<AddMoneyRequestEntity>> = dao.observeAllAddMoneyRequests()
    fun observeAllWithdrawRequests(): Flow<List<WithdrawRequestEntity>> = dao.observeAllWithdrawRequests()
    fun observeActiveBanners(): Flow<List<BannerEntity>> = dao.observeActiveBanners()
    fun observeAllBanners(): Flow<List<BannerEntity>> = dao.observeAllBanners()

    suspend fun findUserByPhone(phone: String): UserEntity? = dao.getUserByPhone(phone.trim())

    suspend fun signInExistingUser(phone: String): Result<UserEntity> {
        val user = dao.getUserByPhone(phone.trim())
            ?: return Result.failure(IllegalStateException("Account not found for this phone number."))
        prefs.setLoggedInUserId(user.id)
        return Result.success(user)
    }

    suspend fun registerUser(
        phone: String,
        name: String,
        ffUid: String,
        referredBy: String
    ): Result<UserEntity> {
        val cleanPhone = phone.trim()
        val cleanName = name.trim()
        val cleanUid = ffUid.trim()
        if (cleanPhone.length < 10) return Result.failure(IllegalArgumentException("Enter a valid 10-digit phone number."))
        if (cleanName.isBlank()) return Result.failure(IllegalArgumentException("Name is required."))
        if (cleanUid.length < 4) return Result.failure(IllegalArgumentException("Enter a valid Free Fire UID."))

        if (dao.getUserByPhone(cleanPhone) != null) {
            return Result.failure(IllegalStateException("Phone number is already registered."))
        }
        val referralCode = "BA${cleanUid.takeLast(4).uppercase()}${(10..99).random()}"
        val newUser = UserEntity(
            phone = cleanPhone,
            name = cleanName,
            ffUid = cleanUid,
            referralCode = referralCode,
            referredBy = referredBy.trim(),
            depositBalance = 0, // New users start strictly with 0 wallet balance
            winningsBalance = 0,
            bonusBalance = 0,
            level = 1,
            isAdmin = false
        )
        val id = dao.insertUser(newUser)
        val saved = newUser.copy(id = id)
        prefs.setLoggedInUserId(id)
        return Result.success(saved)
    }

    suspend fun signInAsAdmin(passcode: String): Result<UserEntity> {
        if (passcode != "1234") {
            return Result.failure(IllegalArgumentException("Invalid Admin Passcode (Hint: 1234)"))
        }
        val admin = dao.getUserByPhone("9999999999")
            ?: run {
                val created = UserEntity(
                    phone = "9999999999",
                    name = "Arena Admin",
                    ffUid = "ADMIN001",
                    referralCode = "ARENAADMIN",
                    level = 99,
                    isAdmin = true
                )
                val id = dao.insertUser(created)
                created.copy(id = id)
            }
        prefs.setLoggedInUserId(admin.id)
        return Result.success(admin)
    }

    suspend fun logout() {
        prefs.setLoggedInUserId(null)
    }

    suspend fun setMatchAlerts(enabled: Boolean) = prefs.setMatchAlerts(enabled)
    suspend fun setRoomSound(enabled: Boolean) = prefs.setRoomSound(enabled)

    suspend fun joinTournament(userId: Long, tournamentId: Long): Result<Unit> {
        return try {
            db.withTransaction {
                val user = dao.getUserById(userId)
                    ?: throw IllegalStateException("User not found.")
                val tournament = dao.getTournamentById(tournamentId)
                    ?: throw IllegalStateException("Tournament not found.")

                if (tournament.status == MatchStatus.COMPLETED) {
                    throw IllegalStateException("This tournament has already ended.")
                }
                if (dao.getPlayerEntry(tournamentId, userId) != null) {
                    throw IllegalStateException("You have already joined this match.")
                }
                if (tournament.filledSlots >= tournament.totalSlots) {
                    throw IllegalStateException("Tournament slots are full.")
                }
                val fee = tournament.entryFee
                if (user.totalBalance < fee) {
                    throw IllegalStateException("Insufficient wallet balance. Please add Rs.${fee - user.totalBalance}.")
                }

                // Deduct fee: Bonus -> Deposit -> Winnings
                var remaining = fee
                val bonusUsed = minOf(user.bonusBalance, remaining)
                remaining -= bonusUsed
                val depositUsed = minOf(user.depositBalance, remaining)
                remaining -= depositUsed
                val winningsUsed = minOf(user.winningsBalance, remaining)
                remaining -= winningsUsed

                if (remaining > 0) {
                    throw IllegalStateException("Insufficient wallet balance.")
                }

                dao.updateUser(
                    user.copy(
                        bonusBalance = user.bonusBalance - bonusUsed,
                        depositBalance = user.depositBalance - depositUsed,
                        winningsBalance = user.winningsBalance - winningsUsed,
                        matchesPlayed = user.matchesPlayed + 1,
                        level = 1 + ((user.matchesPlayed + 1) / 3)
                    )
                )

                dao.updateTournament(
                    tournament.copy(filledSlots = tournament.filledSlots + 1)
                )

                dao.insertTournamentPlayer(
                    TournamentPlayerEntity(
                        tournamentId = tournamentId,
                        userId = userId,
                        playerName = user.name,
                        ffUid = user.ffUid
                    )
                )

                dao.insertTransaction(
                    TransactionEntity(
                        userId = userId,
                        title = "Entry: ${tournament.matchName}",
                        amount = fee,
                        isCredit = false,
                        status = "Success"
                    )
                )
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun submitAddMoneyRequest(userId: Long, amount: Int, utrNumber: String): Result<Unit> {
        val cleanUtr = utrNumber.trim()
        if (amount < 10) return Result.failure(IllegalArgumentException("Minimum add money amount is Rs.10."))
        if (cleanUtr.length < 6) return Result.failure(IllegalArgumentException("Enter a valid 12-digit UTR / Ref ID."))
        val user = dao.getUserById(userId)
            ?: return Result.failure(IllegalStateException("User not found."))

        return try {
            db.withTransaction {
                dao.insertAddMoneyRequest(
                    AddMoneyRequestEntity(
                        userId = userId,
                        userName = user.name,
                        userPhone = user.phone,
                        amount = amount,
                        utrNumber = cleanUtr,
                        status = RequestStatus.PENDING
                    )
                )
                dao.insertTransaction(
                    TransactionEntity(
                        userId = userId,
                        title = "Add Money (UTR: ${cleanUtr.takeLast(4)})",
                        amount = amount,
                        isCredit = true,
                        status = "Pending"
                    )
                )
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun submitWithdrawRequest(userId: Long, amount: Int, upiId: String): Result<Unit> {
        val cleanUpi = upiId.trim()
        if (amount < 20) return Result.failure(IllegalArgumentException("Minimum withdrawal is Rs.20."))
        if (!cleanUpi.contains("@")) return Result.failure(IllegalArgumentException("Enter a valid UPI ID (e.g. name@upi)."))

        return try {
            db.withTransaction {
                val user = dao.getUserById(userId)
                    ?: throw IllegalStateException("User not found.")
                if (user.winningsBalance < amount) {
                    throw IllegalStateException("Only Winnings balance (Rs.${user.winningsBalance}) can be withdrawn.")
                }
                dao.updateUser(
                    user.copy(winningsBalance = user.winningsBalance - amount)
                )
                dao.insertWithdrawRequest(
                    WithdrawRequestEntity(
                        userId = userId,
                        userName = user.name,
                        userPhone = user.phone,
                        amount = amount,
                        upiId = cleanUpi,
                        status = RequestStatus.PENDING
                    )
                )
                dao.insertTransaction(
                    TransactionEntity(
                        userId = userId,
                        title = "Withdraw to $cleanUpi",
                        amount = amount,
                        isCredit = false,
                        status = "Pending"
                    )
                )
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // --- Admin Actions ---
    suspend fun createTournament(
        matchName: String,
        mapName: String,
        matchTimeLabel: String,
        minutesFromNow: Int,
        entryFee: Int,
        perKill: Int,
        winnerPrize: Int,
        totalSlots: Int,
        status: String
    ): Result<Unit> {
        if (matchName.isBlank()) return Result.failure(IllegalArgumentException("Match Name is required."))
        if (totalSlots <= 0) return Result.failure(IllegalArgumentException("Total slots must be > 0."))
        return try {
            val timestamp = System.currentTimeMillis() + minutesFromNow * 60_000L
            dao.insertTournament(
                TournamentEntity(
                    matchName = matchName.trim(),
                    mapName = mapName.ifBlank { "Bermuda" },
                    matchTimeLabel = matchTimeLabel.ifBlank { "In $minutesFromNow mins" },
                    matchTimestampMillis = timestamp,
                    entryFee = entryFee,
                    perKill = perKill,
                    winnerPrize = winnerPrize,
                    totalSlots = totalSlots,
                    filledSlots = 0,
                    status = status
                )
            )
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateTournamentRoomAndStatus(
        tournamentId: Long,
        roomId: String,
        roomPassword: String,
        status: String
    ): Result<Unit> {
        val existing = dao.getTournamentById(tournamentId)
            ?: return Result.failure(IllegalStateException("Tournament not found."))
        dao.updateTournament(
            existing.copy(
                roomId = roomId.trim(),
                roomPassword = roomPassword.trim(),
                status = status
            )
        )
        return Result.success(Unit)
    }

    suspend fun addResultForPlayer(
        tournamentId: Long,
        ffUid: String,
        kills: Int,
        isWinner: Boolean
    ): Result<Int> {
        val cleanUid = ffUid.trim()
        if (cleanUid.isBlank()) return Result.failure(IllegalArgumentException("Player Free Fire UID is required."))
        if (kills < 0) return Result.failure(IllegalArgumentException("Kills cannot be negative."))

        return try {
            var totalPrizeAwarded = 0
            db.withTransaction {
                val tournament = dao.getTournamentById(tournamentId)
                    ?: throw IllegalStateException("Tournament not found.")
                val user = dao.getUserByFfUid(cleanUid)
                    ?: throw IllegalStateException("No registered player found with UID $cleanUid.")

                val killEarning = kills * tournament.perKill
                val winnerEarning = if (isWinner) tournament.winnerPrize else 0
                val totalWon = killEarning + winnerEarning
                totalPrizeAwarded = totalWon

                val existingEntry = dao.getPlayerEntryByFfUid(tournamentId, cleanUid)
                if (existingEntry != null) {
                    if (existingEntry.resultUpdated) {
                        throw IllegalStateException("Result already declared for UID $cleanUid in this match.")
                    }
                    dao.updateTournamentPlayer(
                        existingEntry.copy(
                            kills = kills,
                            isWinner = isWinner,
                            killEarning = killEarning,
                            winnerEarning = winnerEarning,
                            totalWon = totalWon,
                            resultUpdated = true
                        )
                    )
                } else {
                    dao.insertTournamentPlayer(
                        TournamentPlayerEntity(
                            tournamentId = tournamentId,
                            userId = user.id,
                            playerName = user.name,
                            ffUid = user.ffUid,
                            kills = kills,
                            isWinner = isWinner,
                            killEarning = killEarning,
                            winnerEarning = winnerEarning,
                            totalWon = totalWon,
                            resultUpdated = true
                        )
                    )
                }

                dao.updateUser(
                    user.copy(
                        winningsBalance = user.winningsBalance + totalWon,
                        kills = user.kills + kills,
                        wins = user.wins + if (isWinner) 1 else 0,
                        totalEarnings = user.totalEarnings + totalWon
                    )
                )

                if (tournament.status != MatchStatus.COMPLETED) {
                    dao.updateTournament(tournament.copy(status = MatchStatus.COMPLETED))
                }

                if (totalWon > 0) {
                    dao.insertTransaction(
                        TransactionEntity(
                            userId = user.id,
                            title = "Prize: ${tournament.matchName} (${kills}K${if (isWinner) " + Booyah" else ""})",
                            amount = totalWon,
                            isCredit = true,
                            status = "Success"
                        )
                    )
                }
            }
            Result.success(totalPrizeAwarded)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun approveAddMoneyRequest(requestId: Long): Result<Unit> {
        return try {
            db.withTransaction {
                val req = dao.getAddMoneyRequestById(requestId)
                    ?: throw IllegalStateException("Request not found.")
                if (req.status != RequestStatus.PENDING) {
                    throw IllegalStateException("Request already processed.")
                }
                val user = dao.getUserById(req.userId)
                    ?: throw IllegalStateException("User not found.")

                dao.updateAddMoneyRequest(req.copy(status = RequestStatus.APPROVED))
                dao.updateUser(user.copy(depositBalance = user.depositBalance + req.amount))
                dao.insertTransaction(
                    TransactionEntity(
                        userId = user.id,
                        title = "Added to Wallet (Approved)",
                        amount = req.amount,
                        isCredit = true,
                        status = "Success"
                    )
                )
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun rejectAddMoneyRequest(requestId: Long): Result<Unit> {
        return try {
            db.withTransaction {
                val req = dao.getAddMoneyRequestById(requestId)
                    ?: throw IllegalStateException("Request not found.")
                if (req.status != RequestStatus.PENDING) {
                    throw IllegalStateException("Request already processed.")
                }
                dao.updateAddMoneyRequest(req.copy(status = RequestStatus.REJECTED))
                dao.insertTransaction(
                    TransactionEntity(
                        userId = req.userId,
                        title = "Add Money Rejected (UTR: ${req.utrNumber.takeLast(4)})",
                        amount = req.amount,
                        isCredit = false,
                        status = "Rejected"
                    )
                )
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun approveWithdrawRequest(requestId: Long): Result<Unit> {
        return try {
            db.withTransaction {
                val req = dao.getWithdrawRequestById(requestId)
                    ?: throw IllegalStateException("Request not found.")
                if (req.status != RequestStatus.PENDING) {
                    throw IllegalStateException("Request already processed.")
                }
                dao.updateWithdrawRequest(req.copy(status = RequestStatus.APPROVED))
                dao.insertTransaction(
                    TransactionEntity(
                        userId = req.userId,
                        title = "Payout Sent to ${req.upiId}",
                        amount = req.amount,
                        isCredit = false,
                        status = "Success"
                    )
                )
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun rejectWithdrawRequest(requestId: Long): Result<Unit> {
        return try {
            db.withTransaction {
                val req = dao.getWithdrawRequestById(requestId)
                    ?: throw IllegalStateException("Request not found.")
                if (req.status != RequestStatus.PENDING) {
                    throw IllegalStateException("Request already processed.")
                }
                val user = dao.getUserById(req.userId)
                    ?: throw IllegalStateException("User not found.")
                dao.updateWithdrawRequest(req.copy(status = RequestStatus.REJECTED))
                // Refund held winnings balance back to user
                dao.updateUser(user.copy(winningsBalance = user.winningsBalance + req.amount))
                dao.insertTransaction(
                    TransactionEntity(
                        userId = req.userId,
                        title = "Withdraw Refunded (Rejected)",
                        amount = req.amount,
                        isCredit = true,
                        status = "Refunded"
                    )
                )
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun saveBanner(title: String, subtitle: String, badgeText: String, isActive: Boolean): Result<Unit> {
        if (title.isBlank()) return Result.failure(IllegalArgumentException("Banner title required."))
        dao.insertBanner(
            BannerEntity(
                title = title.trim(),
                subtitle = subtitle.trim(),
                badgeText = badgeText.trim().ifBlank { "PROMO" },
                isActive = isActive
            )
        )
        return Result.success(Unit)
    }

    suspend fun toggleBannerActive(banner: BannerEntity) {
        dao.updateBanner(banner.copy(isActive = !banner.isActive))
    }

    suspend fun deleteBanner(bannerId: Long) {
        dao.deleteBanner(bannerId)
    }
}

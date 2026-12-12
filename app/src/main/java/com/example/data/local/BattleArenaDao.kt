package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface BattleArenaDao {

    // --- Users ---
    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    fun observeUserById(userId: Long): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    suspend fun getUserById(userId: Long): UserEntity?

    @Query("SELECT * FROM users WHERE phone = :phone LIMIT 1")
    suspend fun getUserByPhone(phone: String): UserEntity?

    @Query("SELECT * FROM users WHERE ffUid = :ffUid LIMIT 1")
    suspend fun getUserByFfUid(ffUid: String): UserEntity?

    @Query("SELECT * FROM users ORDER BY createdAt DESC")
    fun observeAllUsers(): Flow<List<UserEntity>>

    @Query("SELECT COUNT(*) FROM users")
    fun observeUserCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: UserEntity): Long

    @Update
    suspend fun updateUser(user: UserEntity)

    // --- Tournaments ---
    @Query("SELECT * FROM tournaments ORDER BY CASE status WHEN 'LIVE' THEN 0 WHEN 'UPCOMING' THEN 1 ELSE 2 END, matchTimestampMillis ASC")
    fun observeAllTournaments(): Flow<List<TournamentEntity>>

    @Query("SELECT * FROM tournaments WHERE id = :tournamentId LIMIT 1")
    suspend fun getTournamentById(tournamentId: Long): TournamentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTournament(tournament: TournamentEntity): Long

    @Update
    suspend fun updateTournament(tournament: TournamentEntity)

    @Query("DELETE FROM tournaments WHERE id = :tournamentId")
    suspend fun deleteTournament(tournamentId: Long)

    // --- Tournament Players ---
    @Query("SELECT * FROM tournament_players WHERE tournamentId = :tournamentId ORDER BY joinedAt ASC")
    fun observePlayersForTournament(tournamentId: Long): Flow<List<TournamentPlayerEntity>>

    @Query("SELECT * FROM tournament_players WHERE tournamentId = :tournamentId AND userId = :userId LIMIT 1")
    suspend fun getPlayerEntry(tournamentId: Long, userId: Long): TournamentPlayerEntity?

    @Query("SELECT * FROM tournament_players WHERE tournamentId = :tournamentId AND ffUid = :ffUid LIMIT 1")
    suspend fun getPlayerEntryByFfUid(tournamentId: Long, ffUid: String): TournamentPlayerEntity?

    @Query("SELECT tournamentId FROM tournament_players WHERE userId = :userId")
    fun observeJoinedTournamentIds(userId: Long): Flow<List<Long>>

    @Query(
        """
        SELECT t.id AS tournamentId, t.matchName, t.mapName, t.matchTimeLabel, t.matchTimestampMillis,
               t.entryFee, t.perKill, t.winnerPrize, t.totalSlots, t.filledSlots, t.status,
               t.roomId, t.roomPassword, p.kills, p.isWinner, p.killEarning, p.winnerEarning,
               p.totalWon, p.resultUpdated
        FROM tournament_players p
        INNER JOIN tournaments t ON p.tournamentId = t.id
        WHERE p.userId = :userId
        ORDER BY t.matchTimestampMillis DESC
        """
    )
    fun observeJoinedTournaments(userId: Long): Flow<List<JoinedTournamentDetail>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertTournamentPlayer(player: TournamentPlayerEntity): Long

    @Update
    suspend fun updateTournamentPlayer(player: TournamentPlayerEntity)

    // --- Add Money Requests ---
    @Query("SELECT * FROM add_money_requests ORDER BY createdAt DESC")
    fun observeAllAddMoneyRequests(): Flow<List<AddMoneyRequestEntity>>

    @Query("SELECT * FROM add_money_requests WHERE id = :requestId LIMIT 1")
    suspend fun getAddMoneyRequestById(requestId: Long): AddMoneyRequestEntity?

    @Insert
    suspend fun insertAddMoneyRequest(request: AddMoneyRequestEntity): Long

    @Update
    suspend fun updateAddMoneyRequest(request: AddMoneyRequestEntity)

    // --- Withdraw Requests ---
    @Query("SELECT * FROM withdraw_requests ORDER BY createdAt DESC")
    fun observeAllWithdrawRequests(): Flow<List<WithdrawRequestEntity>>

    @Query("SELECT * FROM withdraw_requests WHERE id = :requestId LIMIT 1")
    suspend fun getWithdrawRequestById(requestId: Long): WithdrawRequestEntity?

    @Insert
    suspend fun insertWithdrawRequest(request: WithdrawRequestEntity): Long

    @Update
    suspend fun updateWithdrawRequest(request: WithdrawRequestEntity)

    // --- Transactions ---
    @Query("SELECT * FROM transactions WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeTransactionsForUser(userId: Long): Flow<List<TransactionEntity>>

    @Query("SELECT COALESCE(SUM(amount), 0) FROM transactions WHERE title LIKE 'Entry:%'")
    fun observeTotalEntryCollections(): Flow<Int>

    @Insert
    suspend fun insertTransaction(transaction: TransactionEntity): Long

    // --- Banners ---
    @Query("SELECT * FROM banners ORDER BY orderIndex ASC, id ASC")
    fun observeAllBanners(): Flow<List<BannerEntity>>

    @Query("SELECT * FROM banners WHERE isActive = 1 ORDER BY orderIndex ASC, id ASC")
    fun observeActiveBanners(): Flow<List<BannerEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBanner(banner: BannerEntity): Long

    @Update
    suspend fun updateBanner(banner: BannerEntity)

    @Query("DELETE FROM banners WHERE id = :bannerId")
    suspend fun deleteBanner(bannerId: Long)
}

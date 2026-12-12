package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

object MatchStatus {
    const val LIVE = "LIVE"
    const val UPCOMING = "UPCOMING"
    const val COMPLETED = "COMPLETED"
}

object RequestStatus {
    const val PENDING = "PENDING"
    const val APPROVED = "APPROVED"
    const val REJECTED = "REJECTED"
}

@Entity(
    tableName = "users",
    indices = [Index(value = ["phone"], unique = true)]
)
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val phone: String,
    val name: String,
    val ffUid: String,
    val referralCode: String,
    val referredBy: String = "",
    val depositBalance: Int = 0,
    val winningsBalance: Int = 0,
    val bonusBalance: Int = 0,
    val matchesPlayed: Int = 0,
    val wins: Int = 0,
    val kills: Int = 0,
    val totalEarnings: Int = 0,
    val level: Int = 1,
    val isAdmin: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
) {
    val totalBalance: Int
        get() = depositBalance + winningsBalance + bonusBalance
}

@Entity(tableName = "tournaments")
data class TournamentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val matchName: String,
    val mapName: String = "Bermuda",
    val matchTimeLabel: String,
    val matchTimestampMillis: Long = System.currentTimeMillis() + 30 * 60 * 1000L,
    val entryFee: Int = 10,
    val perKill: Int = 7,
    val winnerPrize: Int = 20,
    val totalSlots: Int = 48,
    val filledSlots: Int = 0,
    val status: String = MatchStatus.UPCOMING,
    val roomId: String = "",
    val roomPassword: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "tournament_players",
    indices = [Index(value = ["tournamentId", "userId"], unique = true)]
)
data class TournamentPlayerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tournamentId: Long,
    val userId: Long,
    val playerName: String,
    val ffUid: String,
    val kills: Int = 0,
    val isWinner: Boolean = false,
    val killEarning: Int = 0,
    val winnerEarning: Int = 0,
    val totalWon: Int = 0,
    val resultUpdated: Boolean = false,
    val joinedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "add_money_requests")
data class AddMoneyRequestEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val userName: String,
    val userPhone: String,
    val amount: Int,
    val utrNumber: String,
    val status: String = RequestStatus.PENDING,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "withdraw_requests")
data class WithdrawRequestEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val userName: String,
    val userPhone: String,
    val amount: Int,
    val upiId: String,
    val status: String = RequestStatus.PENDING,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val title: String,
    val amount: Int,
    val isCredit: Boolean,
    val status: String = "Success",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "banners")
data class BannerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val subtitle: String,
    val badgeText: String,
    val isActive: Boolean = true,
    val orderIndex: Int = 0
)

data class JoinedTournamentDetail(
    val tournamentId: Long,
    val matchName: String,
    val mapName: String,
    val matchTimeLabel: String,
    val matchTimestampMillis: Long,
    val entryFee: Int,
    val perKill: Int,
    val winnerPrize: Int,
    val totalSlots: Int,
    val filledSlots: Int,
    val status: String,
    val roomId: String,
    val roomPassword: String,
    val kills: Int,
    val isWinner: Boolean,
    val killEarning: Int,
    val winnerEarning: Int,
    val totalWon: Int,
    val resultUpdated: Boolean
)

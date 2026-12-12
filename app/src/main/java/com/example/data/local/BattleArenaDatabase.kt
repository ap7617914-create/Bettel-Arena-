package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        UserEntity::class,
        TournamentEntity::class,
        TournamentPlayerEntity::class,
        AddMoneyRequestEntity::class,
        WithdrawRequestEntity::class,
        TransactionEntity::class,
        BannerEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class BattleArenaDatabase : RoomDatabase() {
    abstract fun dao(): BattleArenaDao

    companion object {
        @Volatile
        private var INSTANCE: BattleArenaDatabase? = null

        fun getInstance(context: Context): BattleArenaDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    BattleArenaDatabase::class.java,
                    "battle_arena_db"
                )
                    .addCallback(SeedCallback())
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class SeedCallback : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            val database = INSTANCE ?: return
            CoroutineScope(Dispatchers.IO).launch {
                val dao = database.dao()
                val now = System.currentTimeMillis()

                // Seed Admin user (0 balance, admin privileges)
                dao.insertUser(
                    UserEntity(
                        phone = "9999999999",
                        name = "Arena Admin",
                        ffUid = "ADMIN001",
                        referralCode = "ARENAADMIN",
                        depositBalance = 0,
                        winningsBalance = 0,
                        bonusBalance = 0,
                        level = 99,
                        isAdmin = true
                    )
                )

                // Seed initial Banners (Admin can edit/toggle/add/delete)
                dao.insertBanner(
                    BannerEntity(
                        title = "Bermuda Pro League",
                        subtitle = "Win up to Rs.500 daily • Per Kill Rs.7",
                        badgeText = "HOT",
                        isActive = true,
                        orderIndex = 0
                    )
                )
                dao.insertBanner(
                    BannerEntity(
                        title = "Instant UPI Withdrawals",
                        subtitle = "Add & Withdraw via UPI in minutes",
                        badgeText = "FAST PAY",
                        isActive = true,
                        orderIndex = 1
                    )
                )
                dao.insertBanner(
                    BannerEntity(
                        title = "Squad Clash Cup",
                        subtitle = "Low Rs.10 Entry • Big Booyah Rewards",
                        badgeText = "NEW",
                        isActive = true,
                        orderIndex = 2
                    )
                )

                // Seed Live & Upcoming Tournaments
                dao.insertTournament(
                    TournamentEntity(
                        matchName = "Bermuda Rush #101",
                        mapName = "Bermuda",
                        matchTimeLabel = "Live Now • Solo",
                        matchTimestampMillis = now - 5 * 60 * 1000L,
                        entryFee = 10,
                        perKill = 7,
                        winnerPrize = 20,
                        totalSlots = 48,
                        filledSlots = 41,
                        status = MatchStatus.LIVE,
                        roomId = "88451209",
                        roomPassword = "FF101"
                    )
                )
                dao.insertTournament(
                    TournamentEntity(
                        matchName = "Purgatory Sniper Showdown",
                        mapName = "Purgatory",
                        matchTimeLabel = "Live Now • Duo",
                        matchTimestampMillis = now - 2 * 60 * 1000L,
                        entryFee = 20,
                        perKill = 15,
                        winnerPrize = 50,
                        totalSlots = 48,
                        filledSlots = 38,
                        status = MatchStatus.LIVE,
                        roomId = "77319042",
                        roomPassword = "SNIPE"
                    )
                )
                dao.insertTournament(
                    TournamentEntity(
                        matchName = "Bermuda Classic Cup #102",
                        mapName = "Bermuda",
                        matchTimeLabel = "In 8 mins • Solo",
                        matchTimestampMillis = now + 8 * 60 * 1000L,
                        entryFee = 10,
                        perKill = 7,
                        winnerPrize = 20,
                        totalSlots = 48,
                        filledSlots = 29,
                        status = MatchStatus.UPCOMING,
                        roomId = "91204588",
                        roomPassword = "BOOM7"
                    )
                )
                dao.insertTournament(
                    TournamentEntity(
                        matchName = "Kalahari Booyah Night #103",
                        mapName = "Kalahari",
                        matchTimeLabel = "Today 9:00 PM • Squad",
                        matchTimestampMillis = now + 45 * 60 * 1000L,
                        entryFee = 25,
                        perKill = 18,
                        winnerPrize = 100,
                        totalSlots = 48,
                        filledSlots = 16,
                        status = MatchStatus.UPCOMING,
                        roomId = "",
                        roomPassword = ""
                    )
                )
                dao.insertTournament(
                    TournamentEntity(
                        matchName = "Alpine Midnight Blitz #104",
                        mapName = "Alpine",
                        matchTimeLabel = "Today 10:30 PM • Solo",
                        matchTimestampMillis = now + 120 * 60 * 1000L,
                        entryFee = 15,
                        perKill = 10,
                        winnerPrize = 40,
                        totalSlots = 48,
                        filledSlots = 9,
                        status = MatchStatus.UPCOMING,
                        roomId = "",
                        roomPassword = ""
                    )
                )
            }
        }
    }
}

package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        TransactionEntity::class,
        AccountEntity::class,
        CategoryEntity::class,
        DebtEntity::class,
        AssetEntity::class,
        InvestmentAssetEntity::class,
        InvestmentTradeEntity::class,
        LabelEntity::class,
        BudgetEntity::class,
        RecurringEntity::class,
        FinancialPlanEntity::class,
        EventEntity::class,
        SavingsGoalEntity::class,
        TimelineScenarioEntity::class,
        AppSettingsEntity::class,
        CustomLogoEntity::class
    ],
    version = 7,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
    abstract fun accountDao(): AccountDao
    abstract fun categoryDao(): CategoryDao
    abstract fun debtDao(): DebtDao
    abstract fun assetDao(): AssetDao
    abstract fun investmentAssetDao(): InvestmentAssetDao
    abstract fun investmentTradeDao(): InvestmentTradeDao
    abstract fun labelDao(): LabelDao
    abstract fun budgetDao(): BudgetDao
    abstract fun recurringDao(): RecurringDao
    abstract fun financialPlanDao(): FinancialPlanDao
    abstract fun eventDao(): EventDao
    abstract fun savingsGoalDao(): SavingsGoalDao
    abstract fun timelineScenarioDao(): TimelineScenarioDao
    abstract fun appSettingsDao(): AppSettingsDao
    abstract fun customLogoDao(): CustomLogoDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE recurring_transactions ADD COLUMN toAccountName TEXT NOT NULL DEFAULT ''")
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `investment_assets` (
                        `id` TEXT NOT NULL,
                        `name` TEXT NOT NULL,
                        `ticker` TEXT NOT NULL,
                        `assetType` TEXT NOT NULL,
                        `platform` TEXT NOT NULL,
                        `customPlatform` TEXT,
                        `quantity` REAL NOT NULL,
                        `averageBuyPrice` REAL NOT NULL,
                        `currentPrice` REAL NOT NULL,
                        `purchaseDate` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        `isDeleted` INTEGER NOT NULL DEFAULT 0,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE investment_assets ADD COLUMN market TEXT NOT NULL DEFAULT 'IDX'")
                db.execSQL("ALTER TABLE investment_assets ADD COLUMN currency TEXT NOT NULL DEFAULT 'IDR'")
                db.execSQL("ALTER TABLE investment_assets ADD COLUMN unitMode TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE investment_assets ADD COLUMN externalProductId TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE investment_assets ADD COLUMN investmentManager TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE investment_assets ADD COLUMN interestRate REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE investment_assets ADD COLUMN maturityDate INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE investment_assets ADD COLUMN dailyChangePercent REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE investment_assets ADD COLUMN lastSyncedPriceAt INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE investment_assets ADD COLUMN isAutoLivePrice INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE investment_assets ADD COLUMN notes TEXT NOT NULL DEFAULT ''")
            }
        }

        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `investment_trades` (
                        `id` TEXT NOT NULL,
                        `assetId` TEXT NOT NULL,
                        `assetName` TEXT NOT NULL,
                        `ticker` TEXT NOT NULL DEFAULT '',
                        `assetType` TEXT NOT NULL DEFAULT 'SAHAM',
                        `tradeType` TEXT NOT NULL DEFAULT 'BUY',
                        `quantity` REAL NOT NULL DEFAULT 0.0,
                        `shareMultiplier` REAL NOT NULL DEFAULT 1.0,
                        `unitLabel` TEXT NOT NULL DEFAULT 'Unit',
                        `pricePerUnit` REAL NOT NULL DEFAULT 0.0,
                        `totalAmount` REAL NOT NULL DEFAULT 0.0,
                        `adminFee` REAL NOT NULL DEFAULT 0.0,
                        `adminFeeAsExpense` INTEGER NOT NULL DEFAULT 0,
                        `entryAvgPrice` REAL NOT NULL DEFAULT 0.0,
                        `realizedPnl` REAL NOT NULL DEFAULT 0.0,
                        `walletName` TEXT NOT NULL DEFAULT '',
                        `linkedTxId` TEXT NOT NULL DEFAULT '',
                        `linkedFeeTxId` TEXT NOT NULL DEFAULT '',
                        `tradeDate` INTEGER NOT NULL DEFAULT 0,
                        `updatedAt` INTEGER NOT NULL DEFAULT 0,
                        `isDeleted` INTEGER NOT NULL DEFAULT 0,
                        `note` TEXT NOT NULL DEFAULT '',
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE investment_assets ADD COLUMN pocketName TEXT NOT NULL DEFAULT ''")
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "money_tracker_room.db"
                )
                    .addMigrations(MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7)
                    .fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }

        internal fun resetInstanceForTests() {
            synchronized(this) {
                INSTANCE?.close()
                INSTANCE = null
            }
        }
    }
}

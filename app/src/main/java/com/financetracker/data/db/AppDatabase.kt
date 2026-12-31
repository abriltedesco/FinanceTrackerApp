package com.financetracker.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        MovementEntity::class,
        CategoryEntity::class,
        InitialBalanceEntity::class,
        SubscriptionEntity::class,
        DueResolutionEntity::class,
        SavingsGoalEntity::class,
    ],
    version = 3,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun movements(): MovementDao

    abstract fun categories(): CategoryDao

    abstract fun initialBalances(): InitialBalanceDao

    abstract fun subscriptions(): SubscriptionDao

    abstract fun dueResolutions(): DueResolutionDao

    abstract fun savingsGoals(): SavingsGoalDao

    companion object {
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `savings_goals` (`month` TEXT NOT NULL, `type` TEXT NOT NULL, " +
                        "`value` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`month`))",
                )
            }
        }

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `subscriptions` (`id` TEXT NOT NULL, `name` TEXT NOT NULL, " +
                        "`amountMinor` INTEGER NOT NULL, `currency` TEXT NOT NULL, `frequency` TEXT NOT NULL, " +
                        "`dueDay` INTEGER NOT NULL, `dueMonth` INTEGER, `categoryId` TEXT NOT NULL, " +
                        "`place` TEXT NOT NULL, `method` TEXT NOT NULL, `startDate` TEXT NOT NULL, " +
                        "`updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))",
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `due_resolutions` (`subscriptionId` TEXT NOT NULL, " +
                        "`period` TEXT NOT NULL, `status` TEXT NOT NULL, `movementId` TEXT, " +
                        "`updatedAt` INTEGER NOT NULL, PRIMARY KEY(`subscriptionId`, `period`))",
                )
            }
        }

        fun open(context: Context): AppDatabase =
            Room.databaseBuilder(context, AppDatabase::class.java, "finance.db")
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                .addCallback(SeedCategories)
                .build()

        fun inMemory(context: Context): AppDatabase =
            Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
                .addCallback(SeedCategories)
                .build()
    }
}

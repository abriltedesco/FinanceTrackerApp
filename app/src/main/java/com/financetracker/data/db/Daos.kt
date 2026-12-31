package com.financetracker.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface MovementDao {
    @Query("SELECT * FROM movements ORDER BY occurredAt DESC, createdAt DESC")
    fun observeAll(): Flow<List<MovementEntity>>

    @Query("SELECT * FROM movements WHERE id = :id")
    suspend fun get(id: String): MovementEntity?

    @Insert
    suspend fun insert(movement: MovementEntity)

    @Update
    suspend fun update(movement: MovementEntity)

    @Query("DELETE FROM movements WHERE id = :id")
    suspend fun delete(id: String)

    @Query("SELECT * FROM movements WHERE categoryId = :categoryId")
    suspend fun byCategory(categoryId: String): List<MovementEntity>

    @Query("SELECT * FROM movements")
    suspend fun getAll(): List<MovementEntity>

    @Insert
    suspend fun insertAll(movements: List<MovementEntity>)

    @Query("DELETE FROM movements")
    suspend fun deleteAll()
}

@Dao
interface CategoryDao {
    @Query("SELECT * FROM categories")
    fun observeAll(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories")
    suspend fun getAll(): List<CategoryEntity>

    @Insert
    suspend fun insert(category: CategoryEntity)

    @Update
    suspend fun update(category: CategoryEntity)

    @Query("DELETE FROM categories WHERE id = :id")
    suspend fun delete(id: String)

    /** La lista sale en orden de `rowid`; se conserva para que deshacer no la reordene. */
    @Query("SELECT rowid FROM categories WHERE id = :id")
    suspend fun rowId(id: String): Long

    @Query("UPDATE categories SET rowid = :rowId WHERE id = :id")
    suspend fun setRowId(id: String, rowId: Long)

    @Insert
    suspend fun insertAll(categories: List<CategoryEntity>)

    @Query("DELETE FROM categories")
    suspend fun deleteAll()
}

@Dao
interface SubscriptionDao {
    @Query("SELECT * FROM subscriptions ORDER BY name COLLATE NOCASE, id")
    fun observeAll(): Flow<List<SubscriptionEntity>>

    @Query("SELECT * FROM subscriptions WHERE id = :id")
    suspend fun get(id: String): SubscriptionEntity?

    @Query("SELECT * FROM subscriptions WHERE categoryId = :categoryId")
    suspend fun byCategory(categoryId: String): List<SubscriptionEntity>

    @Insert
    suspend fun insert(subscription: SubscriptionEntity)

    @Update
    suspend fun update(subscription: SubscriptionEntity)

    @Query("DELETE FROM subscriptions WHERE id = :id")
    suspend fun delete(id: String)

    @Query("SELECT * FROM subscriptions")
    suspend fun getAll(): List<SubscriptionEntity>

    @Insert
    suspend fun insertAll(subscriptions: List<SubscriptionEntity>)

    @Query("DELETE FROM subscriptions")
    suspend fun deleteAll()
}

@Dao
interface DueResolutionDao {
    @Query("SELECT * FROM due_resolutions")
    fun observeAll(): Flow<List<DueResolutionEntity>>

    @Query("SELECT * FROM due_resolutions WHERE subscriptionId = :subscriptionId AND period = :period")
    suspend fun get(subscriptionId: String, period: String): DueResolutionEntity?

    @Query("SELECT * FROM due_resolutions WHERE subscriptionId = :subscriptionId")
    suspend fun of(subscriptionId: String): List<DueResolutionEntity>

    @Insert
    suspend fun insert(resolution: DueResolutionEntity)

    @Query("DELETE FROM due_resolutions WHERE subscriptionId = :subscriptionId AND period = :period")
    suspend fun delete(subscriptionId: String, period: String)

    @Query("DELETE FROM due_resolutions WHERE subscriptionId = :subscriptionId")
    suspend fun deleteOf(subscriptionId: String)

    @Query("SELECT * FROM due_resolutions")
    suspend fun getAll(): List<DueResolutionEntity>

    @Insert
    suspend fun insertAll(resolutions: List<DueResolutionEntity>)

    @Query("DELETE FROM due_resolutions")
    suspend fun deleteAll()
}

@Dao
interface SavingsGoalDao {
    @Query("SELECT * FROM savings_goals ORDER BY month")
    fun observeAll(): Flow<List<SavingsGoalEntity>>

    @Query("SELECT * FROM savings_goals WHERE month = :month")
    suspend fun get(month: String): SavingsGoalEntity?

    @Upsert
    suspend fun save(goal: SavingsGoalEntity)

    @Query("DELETE FROM savings_goals WHERE month = :month")
    suspend fun delete(month: String)

    @Query("SELECT * FROM savings_goals ORDER BY month")
    suspend fun getAll(): List<SavingsGoalEntity>

    @Insert
    suspend fun insertAll(goals: List<SavingsGoalEntity>)

    @Query("DELETE FROM savings_goals")
    suspend fun deleteAll()
}

@Dao
interface InitialBalanceDao {
    @Query("SELECT * FROM initial_balances")
    fun observeAll(): Flow<List<InitialBalanceEntity>>

    @Query("SELECT * FROM initial_balances")
    suspend fun getAll(): List<InitialBalanceEntity>

    @Insert
    suspend fun insertAll(balances: List<InitialBalanceEntity>)

    @Query("DELETE FROM initial_balances")
    suspend fun deleteAll()
}

package com.financetracker.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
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
}

@Dao
interface CategoryDao {
    @Query("SELECT * FROM categories")
    fun observeAll(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories")
    suspend fun getAll(): List<CategoryEntity>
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

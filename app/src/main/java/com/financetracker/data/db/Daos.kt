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

    @Query("SELECT * FROM movements WHERE categoryId = :categoryId")
    suspend fun byCategory(categoryId: String): List<MovementEntity>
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

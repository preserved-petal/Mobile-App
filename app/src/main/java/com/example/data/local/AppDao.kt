package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    // Cart operations
    @Query("SELECT * FROM cart_items ORDER BY createdAt DESC")
    fun getAllCartItems(): Flow<List<CartItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCartItem(item: CartItemEntity): Long

    @Update
    suspend fun updateCartItem(item: CartItemEntity)

    @Query("DELETE FROM cart_items WHERE id = :id")
    suspend fun deleteCartItemById(id: Long)

    @Query("DELETE FROM cart_items")
    suspend fun clearCart()

    // Commission Orders
    @Query("SELECT * FROM commission_orders ORDER BY dateCreated DESC")
    fun getAllCommissions(): Flow<List<CommissionOrderEntity>>

    @Query("SELECT * FROM commission_orders WHERE id = :id LIMIT 1")
    suspend fun getCommissionById(id: Long): CommissionOrderEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCommission(order: CommissionOrderEntity): Long

    @Update
    suspend fun updateCommission(order: CommissionOrderEntity)

    @Query("DELETE FROM commission_orders WHERE id = :id")
    suspend fun deleteCommissionById(id: Long)

    // Favorites
    @Query("SELECT productId FROM favorite_items")
    fun getAllFavoriteIds(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favorite: FavoriteEntity)

    @Query("DELETE FROM favorite_items WHERE productId = :productId")
    suspend fun deleteFavorite(productId: String)
}

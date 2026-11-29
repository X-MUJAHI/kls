package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface KlsDao {
    // Users
    @Query("SELECT * FROM users ORDER BY createdAt ASC")
    fun observeUsers(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE uid = :uid LIMIT 1")
    fun observeUserById(uid: String): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE uid = :uid LIMIT 1")
    suspend fun getUserById(uid: String): UserEntity?

    @Query("SELECT * FROM users WHERE LOWER(email) = LOWER(:email) LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Query("SELECT COUNT(*) FROM users WHERE role = 'admin'")
    suspend fun countAdmins(): Int

    @Query("SELECT COUNT(*) FROM users")
    suspend fun countUsers(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUser(user: UserEntity)

    @Query("UPDATE users SET role = :role WHERE uid = :uid")
    suspend fun updateUserRole(uid: String, role: String)

    // Inventory
    @Query("SELECT * FROM inventory ORDER BY updatedAt DESC")
    fun observeInventory(): Flow<List<InventoryEntity>>

    @Query("SELECT * FROM inventory WHERE id = :id LIMIT 1")
    suspend fun getInventoryById(id: String): InventoryEntity?

    @Query("SELECT COUNT(*) FROM inventory")
    suspend fun countInventory(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertInventory(item: InventoryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertInventoryAll(items: List<InventoryEntity>)

    @Query("DELETE FROM inventory WHERE id = :id")
    suspend fun deleteInventoryById(id: String)

    // Leads
    @Query("SELECT * FROM leads ORDER BY updatedAt DESC")
    fun observeLeads(): Flow<List<LeadEntity>>

    @Query("SELECT * FROM leads WHERE id = :id LIMIT 1")
    suspend fun getLeadById(id: String): LeadEntity?

    @Query("SELECT COUNT(*) FROM leads")
    suspend fun countLeads(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLead(lead: LeadEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLeadsAll(leads: List<LeadEntity>)

    @Query("DELETE FROM leads WHERE id = :id")
    suspend fun deleteLeadById(id: String)

    // Allocations
    @Query("SELECT * FROM allocations ORDER BY updatedAt DESC")
    fun observeAllocations(): Flow<List<AllocationEntity>>

    @Query("SELECT * FROM allocations WHERE id = :id LIMIT 1")
    suspend fun getAllocationById(id: String): AllocationEntity?

    @Query("SELECT COUNT(*) FROM allocations WHERE inventoryItemId = :itemId AND status = 'Reserved'")
    suspend fun countActiveAllocationsForItem(itemId: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAllocation(allocation: AllocationEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAllocationsAll(allocations: List<AllocationEntity>)

    @Query("DELETE FROM allocations WHERE id = :id")
    suspend fun deleteAllocationById(id: String)

    // Custom Fields
    @Query("SELECT * FROM custom_field_definitions ORDER BY createdAt ASC")
    fun observeCustomFields(): Flow<List<CustomFieldEntityRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCustomField(field: CustomFieldEntityRecord)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCustomFieldsAll(fields: List<CustomFieldEntityRecord>)

    @Query("DELETE FROM custom_field_definitions WHERE id = :id")
    suspend fun deleteCustomFieldById(id: String)
}

package com.example.data.local

import androidx.room.withTransaction
import com.example.model.AllocationItem
import com.example.model.AllocationStatus
import com.example.model.AppUser
import com.example.model.CustomFieldDefinition
import com.example.model.InventoryItem
import com.example.model.LeadItem
import com.example.model.LeadStage
import com.example.model.UserRole
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import java.security.MessageDigest
import java.util.UUID

@OptIn(ExperimentalCoroutinesApi::class)
class KlsRepository(
    private val db: KlsDatabase,
    private val sessionPreferences: SessionPreferences
) {
    private val dao = db.klsDao()

    companion object {
        val DESIGNATED_ADMIN_EMAILS = setOf(
            "klspowersolar@klspowersolar.com",
            "ri96414693@gmail.com"
        )
    }

    val currentUserFlow: Flow<AppUser?> = sessionPreferences.activeUidFlow.flatMapLatest { uid ->
        if (uid.isNullOrBlank()) {
            flowOf(null)
        } else {
            dao.observeUserById(uid).map { it?.toDomain() }
        }
    }

    val inventoryFlow: Flow<List<InventoryItem>> = dao.observeInventory().map { list ->
        list.map { it.toDomain() }
    }

    val leadsFlow: Flow<List<LeadItem>> = dao.observeLeads().map { list ->
        list.map { it.toDomain() }
    }

    val allocationsFlow: Flow<List<AllocationItem>> = dao.observeAllocations().map { list ->
        list.map { it.toDomain() }
    }

    val customFieldsFlow: Flow<List<CustomFieldDefinition>> = dao.observeCustomFields().map { list ->
        list.map { it.toDomain() }
    }

    val usersFlow: Flow<List<AppUser>> = dao.observeUsers().map { list ->
        list.map { it.toDomain() }
    }

    suspend fun ensureDefaultAccounts() {
        if (dao.countUsers() == 0) {
            val now = System.currentTimeMillis()
            dao.upsertUser(
                UserEntity(
                    uid = "user_kls_admin",
                    email = "klspowersolar@klspowersolar.com",
                    displayName = "KLS Operations Admin",
                    passwordHash = hashPassword("klsadmin123"),
                    role = UserRole.ADMIN.storageKey,
                    createdAt = now
                )
            )
            dao.upsertUser(
                UserEntity(
                    uid = "user_kls_worker",
                    email = "worker@klspowersolar.com",
                    displayName = "Field Solar Engineer",
                    passwordHash = hashPassword("klsworker123"),
                    role = UserRole.WORKER.storageKey,
                    createdAt = now + 1
                )
            )
        }
    }

    suspend fun quickSignIn(role: UserRole): Result<AppUser> = runCatching {
        ensureDefaultAccounts()
        val email = if (role == UserRole.ADMIN) {
            "klspowersolar@klspowersolar.com"
        } else {
            "worker@klspowersolar.com"
        }
        val entity = dao.getUserByEmail(email)
            ?: error("Default account missing")
        sessionPreferences.setActiveUid(entity.uid)
        entity.toDomain()
    }

    suspend fun signInWithGoogleIdentity(email: String, displayName: String): Result<AppUser> = runCatching {
        ensureDefaultAccounts()
        val normalizedEmail = email.trim().lowercase()
        require(normalizedEmail.contains("@")) { "Enter a valid Google email address" }
        val existing = dao.getUserByEmail(normalizedEmail)
        val userEntity = if (existing != null) {
            existing
        } else {
            val resolvedRole = if (normalizedEmail in DESIGNATED_ADMIN_EMAILS) {
                UserRole.ADMIN
            } else {
                UserRole.WORKER
            }
            UserEntity(
                uid = "uid_${UUID.randomUUID().toString().take(12)}",
                email = normalizedEmail,
                displayName = displayName.trim().ifBlank {
                    normalizedEmail.substringBefore("@").replace('.', ' ')
                        .replaceFirstChar { it.uppercase() }
                },
                passwordHash = "",
                role = resolvedRole.storageKey,
                createdAt = System.currentTimeMillis()
            ).also { dao.upsertUser(it) }
        }
        sessionPreferences.setActiveUid(userEntity.uid)
        userEntity.toDomain()
    }

    suspend fun signInWithEmail(email: String, password: String): Result<AppUser> = runCatching {
        ensureDefaultAccounts()
        val normalizedEmail = email.trim().lowercase()
        require(normalizedEmail.isNotBlank()) { "Email is required" }
        require(password.isNotBlank()) { "Password is required" }
        val existing = dao.getUserByEmail(normalizedEmail)
            ?: error("No account found for $normalizedEmail. Switch to Sign Up to create one.")
        if (existing.passwordHash.isNotEmpty() && existing.passwordHash != hashPassword(password)) {
            error("Incorrect password for $normalizedEmail")
        }
        sessionPreferences.setActiveUid(existing.uid)
        existing.toDomain()
    }

    suspend fun signUpWithEmail(
        displayName: String,
        email: String,
        password: String
    ): Result<AppUser> = runCatching {
        ensureDefaultAccounts()
        val normalizedEmail = email.trim().lowercase()
        require(displayName.trim().length >= 2) { "Full name must be at least 2 characters" }
        require(normalizedEmail.contains("@")) { "Enter a valid email address" }
        require(password.length >= 6) { "Password must be at least 6 characters" }
        if (dao.getUserByEmail(normalizedEmail) != null) {
            error("An account with $normalizedEmail already exists. Please Sign In.")
        }
        val resolvedRole = if (normalizedEmail in DESIGNATED_ADMIN_EMAILS) {
            UserRole.ADMIN
        } else {
            UserRole.WORKER
        }
        val entity = UserEntity(
            uid = "uid_${UUID.randomUUID().toString().take(12)}",
            email = normalizedEmail,
            displayName = displayName.trim(),
            passwordHash = hashPassword(password),
            role = resolvedRole.storageKey,
            createdAt = System.currentTimeMillis()
        )
        dao.upsertUser(entity)
        sessionPreferences.setActiveUid(entity.uid)
        entity.toDomain()
    }

    suspend fun signOut() {
        sessionPreferences.setActiveUid(null)
    }

    suspend fun toggleUserRole(targetUid: String, actor: AppUser): Result<Unit> = runCatching {
        requireAdmin(actor)
        val target = dao.getUserById(targetUid) ?: error("User not found")
        val currentRole = UserRole.fromStorage(target.role)
        val nextRole = if (currentRole == UserRole.ADMIN) UserRole.WORKER else UserRole.ADMIN
        if (currentRole == UserRole.ADMIN && dao.countAdmins() <= 1) {
            error("At least one Admin must remain active.")
        }
        dao.updateUserRole(targetUid, nextRole.storageKey)
    }

    // Inventory Operations
    suspend fun saveInventoryItem(item: InventoryItem, actor: AppUser): Result<Unit> = runCatching {
        requireAdmin(actor)
        require(item.sku.isNotBlank()) { "SKU is required" }
        require(item.name.isNotBlank()) { "Item name is required" }
        require(item.unitPrice >= 0.0) { "Unit price cannot be negative" }
        require(item.onHand >= 0L) { "On-hand stock cannot be negative" }
        require(item.reserved in 0L..item.onHand) { "Reserved stock cannot exceed on-hand stock (${item.onHand})" }
        val now = System.currentTimeMillis()
        val id = item.id.ifBlank { "inv_${UUID.randomUUID().toString().take(10)}" }
        val existing = if (item.id.isNotBlank()) dao.getInventoryById(item.id) else null
        val saved = item.copy(
            id = id,
            updatedBy = actor.email,
            createdAt = existing?.createdAt ?: if (item.createdAt > 0L) item.createdAt else now,
            updatedAt = now
        )
        dao.upsertInventory(saved.toEntity())
    }

    suspend fun adjustInventoryOnHand(itemId: String, delta: Long, actor: AppUser): Result<Unit> = runCatching {
        requireAdmin(actor)
        db.withTransaction {
            val existing = dao.getInventoryById(itemId) ?: error("Inventory item not found")
            val nextOnHand = existing.onHand + delta
            require(nextOnHand >= 0L) { "Stock cannot go below zero" }
            require(nextOnHand >= existing.reserved) {
                "Cannot reduce on-hand below reserved (${existing.reserved})"
            }
            dao.upsertInventory(
                existing.copy(
                    onHand = nextOnHand,
                    updatedBy = actor.email,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun deleteInventoryItem(itemId: String, actor: AppUser): Result<Unit> = runCatching {
        requireAdmin(actor)
        val activeCount = dao.countActiveAllocationsForItem(itemId)
        require(activeCount == 0) {
            "Release or fulfill $activeCount active reservation(s) before deleting this SKU."
        }
        dao.deleteInventoryById(itemId)
    }

    // Lead Operations
    suspend fun saveLead(lead: LeadItem, actor: AppUser): Result<Unit> = runCatching {
        requireAdmin(actor)
        require(lead.customerName.isNotBlank()) { "Customer name is required" }
        require(lead.systemSizeKw >= 0.0) { "System size (kW) cannot be negative" }
        require(lead.estimatedValue >= 0.0) { "Estimated value cannot be negative" }
        val now = System.currentTimeMillis()
        val id = lead.id.ifBlank { "lead_${UUID.randomUUID().toString().take(10)}" }
        val existing = if (lead.id.isNotBlank()) dao.getLeadById(lead.id) else null
        val saved = lead.copy(
            id = id,
            updatedBy = actor.email,
            createdAt = existing?.createdAt ?: if (lead.createdAt > 0L) lead.createdAt else now,
            updatedAt = now
        )
        dao.upsertLead(saved.toEntity())
    }

    suspend fun updateLeadStage(leadId: String, stage: LeadStage, actor: AppUser): Result<Unit> = runCatching {
        requireAdmin(actor)
        val existing = dao.getLeadById(leadId) ?: error("Lead not found")
        dao.upsertLead(
            existing.copy(
                stage = stage.label,
                updatedBy = actor.email,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteLead(leadId: String, actor: AppUser): Result<Unit> = runCatching {
        requireAdmin(actor)
        dao.deleteLeadById(leadId)
    }

    // Transactional Stock Allocations
    suspend fun createAllocation(
        leadId: String,
        inventoryItemId: String,
        quantity: Long,
        customValues: Map<String, String>,
        actor: AppUser
    ): Result<Unit> = runCatching {
        requireAdmin(actor)
        require(quantity > 0L) { "Quantity must be greater than zero" }
        db.withTransaction {
            val lead = dao.getLeadById(leadId) ?: error("Selected lead no longer exists")
            val item = dao.getInventoryById(inventoryItemId) ?: error("Selected SKU no longer exists")
            val available = item.onHand - item.reserved
            require(quantity <= available) {
                "Only $available ${item.unit} available to reserve for ${item.sku}"
            }
            val now = System.currentTimeMillis()
            val updatedItem = item.copy(
                reserved = item.reserved + quantity,
                updatedBy = actor.email,
                updatedAt = now
            )
            val allocation = AllocationEntity(
                id = "alloc_${UUID.randomUUID().toString().take(10)}",
                leadId = lead.id,
                leadName = lead.customerName,
                inventoryItemId = item.id,
                itemName = item.name,
                sku = item.sku,
                quantity = quantity,
                status = AllocationStatus.RESERVED.label,
                customValues = customValues,
                updatedBy = actor.email,
                createdAt = now,
                updatedAt = now
            )
            dao.upsertInventory(updatedItem)
            dao.upsertAllocation(allocation)
        }
    }

    suspend fun fulfillAllocation(allocationId: String, actor: AppUser): Result<Unit> = runCatching {
        requireAdmin(actor)
        db.withTransaction {
            val alloc = dao.getAllocationById(allocationId) ?: error("Allocation not found")
            require(alloc.status == AllocationStatus.RESERVED.label) {
                "Only Reserved allocations can be fulfilled"
            }
            val item = dao.getInventoryById(alloc.inventoryItemId) ?: error("Inventory SKU not found")
            val nextReserved = (item.reserved - alloc.quantity).coerceAtLeast(0L)
            val nextOnHand = (item.onHand - alloc.quantity).coerceAtLeast(0L)
            require(nextReserved <= nextOnHand) { "Stock integrity check failed" }
            val now = System.currentTimeMillis()
            dao.upsertInventory(
                item.copy(
                    onHand = nextOnHand,
                    reserved = nextReserved,
                    updatedBy = actor.email,
                    updatedAt = now
                )
            )
            dao.upsertAllocation(
                alloc.copy(
                    status = AllocationStatus.FULFILLED.label,
                    updatedBy = actor.email,
                    updatedAt = now
                )
            )
        }
    }

    suspend fun releaseAllocation(allocationId: String, actor: AppUser): Result<Unit> = runCatching {
        requireAdmin(actor)
        db.withTransaction {
            val alloc = dao.getAllocationById(allocationId) ?: error("Allocation not found")
            require(alloc.status == AllocationStatus.RESERVED.label) {
                "Only Reserved allocations can be released"
            }
            val item = dao.getInventoryById(alloc.inventoryItemId) ?: error("Inventory SKU not found")
            val nextReserved = (item.reserved - alloc.quantity).coerceAtLeast(0L)
            val now = System.currentTimeMillis()
            dao.upsertInventory(
                item.copy(
                    reserved = nextReserved,
                    updatedBy = actor.email,
                    updatedAt = now
                )
            )
            dao.upsertAllocation(
                alloc.copy(
                    status = AllocationStatus.RELEASED.label,
                    updatedBy = actor.email,
                    updatedAt = now
                )
            )
        }
    }

    // Custom Field Definitions
    suspend fun saveCustomField(field: CustomFieldDefinition, actor: AppUser): Result<Unit> = runCatching {
        requireAdmin(actor)
        require(field.label.isNotBlank()) { "Field label is required" }
        require(field.fieldKey.isNotBlank()) { "Field key is required" }
        val id = field.id.ifBlank { "cf_${UUID.randomUUID().toString().take(10)}" }
        val now = System.currentTimeMillis()
        dao.upsertCustomField(
            field.copy(
                id = id,
                createdAt = if (field.createdAt > 0L) field.createdAt else now,
                createdBy = actor.email
            ).toEntity()
        )
    }

    suspend fun deleteCustomField(fieldId: String, actor: AppUser): Result<Unit> = runCatching {
        requireAdmin(actor)
        dao.deleteCustomFieldById(fieldId)
    }

    // Starter Catalog Seed
    suspend fun seedStarterCatalog(actor: AppUser): Result<Unit> = runCatching {
        requireAdmin(actor)
        db.withTransaction {
            val now = System.currentTimeMillis()
            if (dao.countInventory() == 0 && dao.countLeads() == 0) {
                dao.upsertCustomFieldsAll(StarterCatalog.buildCustomFields(actor.email, now))
                dao.upsertInventoryAll(StarterCatalog.buildInventory(actor.email, now))
                dao.upsertLeadsAll(StarterCatalog.buildLeads(actor.email, now))
                dao.upsertAllocationsAll(StarterCatalog.buildAllocations(actor.email, now))
            } else {
                error("Catalog already contains records")
            }
        }
    }

    private fun requireAdmin(actor: AppUser) {
        if (!actor.isAdmin) {
            throw SecurityException("Admin permission required to perform this action.")
        }
    }

    private fun hashPassword(raw: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(raw.toByteArray())
        return digest.joinToString("") { "%02x".format(it) }
    }
}

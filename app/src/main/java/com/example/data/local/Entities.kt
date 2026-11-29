package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.AllocationItem
import com.example.model.AllocationStatus
import com.example.model.AppUser
import com.example.model.CustomFieldDefinition
import com.example.model.CustomFieldEntity
import com.example.model.CustomFieldType
import com.example.model.InventoryCategory
import com.example.model.InventoryItem
import com.example.model.InventoryUnit
import com.example.model.LeadItem
import com.example.model.LeadSource
import com.example.model.LeadStage
import com.example.model.PropertyType
import com.example.model.UserRole

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val uid: String,
    val email: String,
    val displayName: String,
    val passwordHash: String,
    val role: String,
    val createdAt: Long
)

@Entity(tableName = "inventory")
data class InventoryEntity(
    @PrimaryKey val id: String,
    val sku: String,
    val name: String,
    val category: String,
    val manufacturer: String,
    val wattageOrCapacity: String,
    val unit: String,
    val unitPrice: Double,
    val onHand: Long,
    val reserved: Long,
    val reorderThreshold: Long,
    val warehouseLocation: String,
    val customValues: Map<String, String>,
    val updatedBy: String,
    val createdAt: Long,
    val updatedAt: Long
)

@Entity(tableName = "leads")
data class LeadEntity(
    @PrimaryKey val id: String,
    val customerName: String,
    val propertyType: String,
    val email: String,
    val phone: String,
    val address: String,
    val systemSizeKw: Double,
    val estimatedValue: Double,
    val stage: String,
    val source: String,
    val assignedTo: String,
    val notes: String,
    val customValues: Map<String, String>,
    val updatedBy: String,
    val createdAt: Long,
    val updatedAt: Long
)

@Entity(tableName = "allocations")
data class AllocationEntity(
    @PrimaryKey val id: String,
    val leadId: String,
    val leadName: String,
    val inventoryItemId: String,
    val itemName: String,
    val sku: String,
    val quantity: Long,
    val status: String,
    val customValues: Map<String, String>,
    val updatedBy: String,
    val createdAt: Long,
    val updatedAt: Long
)

@Entity(tableName = "custom_field_definitions")
data class CustomFieldEntityRecord(
    @PrimaryKey val id: String,
    val targetEntity: String,
    val fieldKey: String,
    val label: String,
    val fieldType: String,
    val options: List<String>,
    val required: Boolean,
    val createdAt: Long,
    val createdBy: String
)

fun UserEntity.toDomain(): AppUser = AppUser(
    uid = uid,
    email = email,
    displayName = displayName,
    role = UserRole.fromStorage(role),
    createdAt = createdAt
)

fun InventoryEntity.toDomain(): InventoryItem = InventoryItem(
    id = id,
    sku = sku,
    name = name,
    category = InventoryCategory.fromLabel(category),
    manufacturer = manufacturer,
    wattageOrCapacity = wattageOrCapacity,
    unit = InventoryUnit.fromLabel(unit),
    unitPrice = unitPrice,
    onHand = onHand,
    reserved = reserved,
    reorderThreshold = reorderThreshold,
    warehouseLocation = warehouseLocation,
    customValues = customValues,
    updatedBy = updatedBy,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun InventoryItem.toEntity(): InventoryEntity = InventoryEntity(
    id = id,
    sku = sku,
    name = name,
    category = category.label,
    manufacturer = manufacturer,
    wattageOrCapacity = wattageOrCapacity,
    unit = unit.label,
    unitPrice = unitPrice,
    onHand = onHand,
    reserved = reserved,
    reorderThreshold = reorderThreshold,
    warehouseLocation = warehouseLocation,
    customValues = customValues,
    updatedBy = updatedBy,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun LeadEntity.toDomain(): LeadItem = LeadItem(
    id = id,
    customerName = customerName,
    propertyType = PropertyType.fromLabel(propertyType),
    email = email,
    phone = phone,
    address = address,
    systemSizeKw = systemSizeKw,
    estimatedValue = estimatedValue,
    stage = LeadStage.fromLabel(stage),
    source = LeadSource.fromLabel(source),
    assignedTo = assignedTo,
    notes = notes,
    customValues = customValues,
    updatedBy = updatedBy,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun LeadItem.toEntity(): LeadEntity = LeadEntity(
    id = id,
    customerName = customerName,
    propertyType = propertyType.label,
    email = email,
    phone = phone,
    address = address,
    systemSizeKw = systemSizeKw,
    estimatedValue = estimatedValue,
    stage = stage.label,
    source = source.label,
    assignedTo = assignedTo,
    notes = notes,
    customValues = customValues,
    updatedBy = updatedBy,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun AllocationEntity.toDomain(): AllocationItem = AllocationItem(
    id = id,
    leadId = leadId,
    leadName = leadName,
    inventoryItemId = inventoryItemId,
    itemName = itemName,
    sku = sku,
    quantity = quantity,
    status = AllocationStatus.fromLabel(status),
    customValues = customValues,
    updatedBy = updatedBy,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun AllocationItem.toEntity(): AllocationEntity = AllocationEntity(
    id = id,
    leadId = leadId,
    leadName = leadName,
    inventoryItemId = inventoryItemId,
    itemName = itemName,
    sku = sku,
    quantity = quantity,
    status = status.label,
    customValues = customValues,
    updatedBy = updatedBy,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun CustomFieldEntityRecord.toDomain(): CustomFieldDefinition = CustomFieldDefinition(
    id = id,
    targetEntity = CustomFieldEntity.fromStorage(targetEntity),
    fieldKey = fieldKey,
    label = label,
    fieldType = CustomFieldType.fromStorage(fieldType),
    options = options,
    required = required,
    createdAt = createdAt,
    createdBy = createdBy
)

fun CustomFieldDefinition.toEntity(): CustomFieldEntityRecord = CustomFieldEntityRecord(
    id = id,
    targetEntity = targetEntity.storageKey,
    fieldKey = fieldKey,
    label = label,
    fieldType = fieldType.storageKey,
    options = options,
    required = required,
    createdAt = createdAt,
    createdBy = createdBy
)

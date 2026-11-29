package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.KlsRepository
import com.example.model.AllocationItem
import com.example.model.AllocationStatus
import com.example.model.AppUser
import com.example.model.CustomFieldDefinition
import com.example.model.CustomFieldEntity
import com.example.model.InventoryCategory
import com.example.model.InventoryItem
import com.example.model.KpiMetrics
import com.example.model.LeadItem
import com.example.model.LeadStage
import com.example.model.PropertyType
import com.example.model.StageMetric
import com.example.model.StockStatus
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class OperationsUiState(
    val inventory: List<InventoryItem> = emptyList(),
    val leads: List<LeadItem> = emptyList(),
    val allocations: List<AllocationItem> = emptyList(),
    val customFields: List<CustomFieldDefinition> = emptyList(),
    val users: List<AppUser> = emptyList(),
    val kpis: KpiMetrics = KpiMetrics(),
    val stageBreakdown: List<StageMetric> = emptyList(),
    val lowStockQueue: List<InventoryItem> = emptyList(),
    val recentLeads: List<LeadItem> = emptyList(),
    val isCatalogEmpty: Boolean = true
) {
    fun customFieldsFor(entity: CustomFieldEntity): List<CustomFieldDefinition> =
        customFields.filter { it.targetEntity == entity }
}

class OperationsViewModel(
    private val repository: KlsRepository,
    private val activeUser: AppUser
) : ViewModel() {

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    // Filter state exposed as StateFlows so UI configuration changes preserve filters
    val leadSearchQuery = MutableStateFlow("")
    val selectedLeadStage = MutableStateFlow<LeadStage?>(null)
    val selectedPropertyType = MutableStateFlow<PropertyType?>(null)

    val inventorySearchQuery = MutableStateFlow("")
    val selectedCategory = MutableStateFlow<InventoryCategory?>(null)
    val onlyLowOrOutStock = MutableStateFlow(false)

    val selectedAllocationStatus = MutableStateFlow<AllocationStatus?>(null)

    val uiState: StateFlow<OperationsUiState> = combine(
        repository.inventoryFlow,
        repository.leadsFlow,
        repository.allocationsFlow,
        repository.customFieldsFlow,
        repository.usersFlow
    ) { inventory, leads, allocations, customFields, users ->
        val activeLeads = leads.filter { it.stage.isActivePipeline }
        val wonLeads = leads.filter { it.stage.isWonOrContracted }
        val lowOrOut = inventory.filter {
            it.stockStatus == StockStatus.LOW_STOCK || it.stockStatus == StockStatus.OUT_OF_STOCK
        }.sortedBy { it.available }
        val activeReservations = allocations.count { it.status == AllocationStatus.RESERVED }

        val kpis = KpiMetrics(
            activePipelineValue = activeLeads.sumOf { it.estimatedValue },
            activeLeadCount = activeLeads.size,
            contractedWonValue = wonLeads.sumOf { it.estimatedValue },
            contractedWonCount = wonLeads.size,
            warehouseValuation = inventory.sumOf { it.valuation },
            totalSkus = inventory.size,
            lowOrOutStockCount = lowOrOut.size,
            activeReservationsCount = activeReservations
        )

        val stageMetrics = LeadStage.entries.map { stage ->
            val matching = leads.filter { it.stage == stage }
            StageMetric(
                stage = stage,
                count = matching.size,
                totalValue = matching.sumOf { it.estimatedValue }
            )
        }

        OperationsUiState(
            inventory = inventory,
            leads = leads,
            allocations = allocations,
            customFields = customFields,
            users = users,
            kpis = kpis,
            stageBreakdown = stageMetrics,
            lowStockQueue = lowOrOut.take(6),
            recentLeads = leads.sortedByDescending { it.updatedAt }.take(5),
            isCatalogEmpty = inventory.isEmpty() && leads.isEmpty()
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = OperationsUiState()
    )

    fun seedStarterCatalog() {
        viewModelScope.launch {
            repository.seedStarterCatalog(activeUser)
                .onSuccess { _snackbarEvents.tryEmit("Starter solar catalog loaded") }
                .onFailure { _snackbarEvents.tryEmit(it.localizedMessage ?: "Unable to load starter catalog") }
        }
    }

    fun saveInventoryItem(item: InventoryItem, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            repository.saveInventoryItem(item, activeUser)
                .onSuccess {
                    _snackbarEvents.tryEmit("Saved ${item.sku}")
                    onSuccess()
                }
                .onFailure { _snackbarEvents.tryEmit(it.localizedMessage ?: "Failed to save SKU") }
        }
    }

    fun adjustInventoryStock(itemId: String, delta: Long) {
        viewModelScope.launch {
            repository.adjustInventoryOnHand(itemId, delta, activeUser)
                .onSuccess {
                    val label = if (delta > 0) "+$delta stock added" else "${delta} stock removed"
                    _snackbarEvents.tryEmit(label)
                }
                .onFailure { _snackbarEvents.tryEmit(it.localizedMessage ?: "Stock adjustment blocked") }
        }
    }

    fun deleteInventoryItem(itemId: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteInventoryItem(itemId, activeUser)
                .onSuccess {
                    _snackbarEvents.tryEmit("Inventory SKU deleted")
                    onSuccess()
                }
                .onFailure { _snackbarEvents.tryEmit(it.localizedMessage ?: "Delete failed") }
        }
    }

    fun saveLead(lead: LeadItem, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            repository.saveLead(lead, activeUser)
                .onSuccess {
                    _snackbarEvents.tryEmit("Saved lead: ${lead.customerName}")
                    onSuccess()
                }
                .onFailure { _snackbarEvents.tryEmit(it.localizedMessage ?: "Failed to save lead") }
        }
    }

    fun updateLeadStage(leadId: String, stage: LeadStage) {
        viewModelScope.launch {
            repository.updateLeadStage(leadId, stage, activeUser)
                .onSuccess { _snackbarEvents.tryEmit("Stage updated to ${stage.label}") }
                .onFailure { _snackbarEvents.tryEmit(it.localizedMessage ?: "Failed to update stage") }
        }
    }

    fun deleteLead(leadId: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteLead(leadId, activeUser)
                .onSuccess {
                    _snackbarEvents.tryEmit("Lead deleted")
                    onSuccess()
                }
                .onFailure { _snackbarEvents.tryEmit(it.localizedMessage ?: "Delete failed") }
        }
    }

    fun createAllocation(
        leadId: String,
        inventoryItemId: String,
        quantity: Long,
        customValues: Map<String, String>,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.createAllocation(leadId, inventoryItemId, quantity, customValues, activeUser)
                .onSuccess {
                    _snackbarEvents.tryEmit("Reserved $quantity unit(s) atomically")
                    onSuccess()
                }
                .onFailure { _snackbarEvents.tryEmit(it.localizedMessage ?: "Allocation failed") }
        }
    }

    fun fulfillAllocation(allocationId: String) {
        viewModelScope.launch {
            repository.fulfillAllocation(allocationId, activeUser)
                .onSuccess { _snackbarEvents.tryEmit("Allocation fulfilled & stock deducted") }
                .onFailure { _snackbarEvents.tryEmit(it.localizedMessage ?: "Fulfill failed") }
        }
    }

    fun releaseAllocation(allocationId: String) {
        viewModelScope.launch {
            repository.releaseAllocation(allocationId, activeUser)
                .onSuccess { _snackbarEvents.tryEmit("Stock released back to available") }
                .onFailure { _snackbarEvents.tryEmit(it.localizedMessage ?: "Release failed") }
        }
    }

    fun saveCustomField(field: CustomFieldDefinition, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            repository.saveCustomField(field, activeUser)
                .onSuccess {
                    _snackbarEvents.tryEmit("Custom field '${field.label}' saved")
                    onSuccess()
                }
                .onFailure { _snackbarEvents.tryEmit(it.localizedMessage ?: "Failed to save custom field") }
        }
    }

    fun deleteCustomField(fieldId: String) {
        viewModelScope.launch {
            repository.deleteCustomField(fieldId, activeUser)
                .onSuccess { _snackbarEvents.tryEmit("Custom field removed") }
                .onFailure { _snackbarEvents.tryEmit(it.localizedMessage ?: "Delete failed") }
        }
    }

    fun toggleUserRole(targetUid: String) {
        viewModelScope.launch {
            repository.toggleUserRole(targetUid, activeUser)
                .onSuccess { _snackbarEvents.tryEmit("User role updated") }
                .onFailure { _snackbarEvents.tryEmit(it.localizedMessage ?: "Role update failed") }
        }
    }

    class Factory(
        private val repository: KlsRepository,
        private val activeUser: AppUser
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return OperationsViewModel(repository, activeUser) as T
        }
    }
}

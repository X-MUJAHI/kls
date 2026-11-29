package com.example.data.local

import com.example.model.AllocationStatus
import com.example.model.CustomFieldEntity
import com.example.model.CustomFieldType
import com.example.model.InventoryCategory
import com.example.model.InventoryUnit
import com.example.model.LeadSource
import com.example.model.LeadStage
import com.example.model.PropertyType

object StarterCatalog {
    fun buildCustomFields(adminEmail: String, now: Long): List<CustomFieldEntityRecord> = listOf(
        CustomFieldEntityRecord(
            id = "cf_roof_type",
            targetEntity = CustomFieldEntity.LEADS.storageKey,
            fieldKey = "roof_type",
            label = "Roof Type",
            fieldType = CustomFieldType.DROPDOWN.storageKey,
            options = listOf("RCC Flat Roof", "Tin Shed", "Elevated Pergola", "Ground Mount"),
            required = false,
            createdAt = now,
            createdBy = adminEmail
        ),
        CustomFieldEntityRecord(
            id = "cf_dcr_compliant",
            targetEntity = CustomFieldEntity.INVENTORY.storageKey,
            fieldKey = "dcr_compliant",
            label = "MNRE DCR Compliant",
            fieldType = CustomFieldType.BOOLEAN.storageKey,
            options = emptyList(),
            required = false,
            createdAt = now + 1,
            createdBy = adminEmail
        )
    )

    fun buildInventory(adminEmail: String, now: Long): List<InventoryEntity> = listOf(
        InventoryEntity(
            id = "inv_waaree_540",
            sku = "KLS-PNL-W540",
            name = "Waaree Bi-33 Bifacial Mono PERC",
            category = InventoryCategory.PANELS.label,
            manufacturer = "Waaree Energies",
            wattageOrCapacity = "540 Wp",
            unit = InventoryUnit.PCS.label,
            unitPrice = 14850.0,
            onHand = 120L,
            reserved = 20L,
            reorderThreshold = 30L,
            warehouseLocation = "Bay A1 · Rack 02",
            customValues = mapOf("dcr_compliant" to "true"),
            updatedBy = adminEmail,
            createdAt = now - 86_400_000L * 5,
            updatedAt = now - 3_600_000L
        ),
        InventoryEntity(
            id = "inv_adani_550",
            sku = "KLS-PNL-A550",
            name = "Adani Elan Shine Mono PERC",
            category = InventoryCategory.PANELS.label,
            manufacturer = "Adani Solar",
            wattageOrCapacity = "550 Wp",
            unit = InventoryUnit.PCS.label,
            unitPrice = 15600.0,
            onHand = 42L,
            reserved = 24L,
            reorderThreshold = 25L,
            warehouseLocation = "Bay A2 · Rack 04",
            customValues = mapOf("dcr_compliant" to "true"),
            updatedBy = adminEmail,
            createdAt = now - 86_400_000L * 4,
            updatedAt = now - 7_200_000L
        ),
        InventoryEntity(
            id = "inv_vikram_545",
            sku = "KLS-PNL-V545",
            name = "Vikram Eldora Ultima Half-Cut",
            category = InventoryCategory.PANELS.label,
            manufacturer = "Vikram Solar",
            wattageOrCapacity = "545 Wp",
            unit = InventoryUnit.PCS.label,
            unitPrice = 15100.0,
            onHand = 18L,
            reserved = 18L,
            reorderThreshold = 15L,
            warehouseLocation = "Bay A3 · Rack 01",
            customValues = mapOf("dcr_compliant" to "false"),
            updatedBy = adminEmail,
            createdAt = now - 86_400_000L * 6,
            updatedAt = now - 10_800_000L
        ),
        InventoryEntity(
            id = "inv_growatt_10k",
            sku = "KLS-INV-G10K",
            name = "Growatt MID 10KTL3-X On-Grid",
            category = InventoryCategory.INVERTERS.label,
            manufacturer = "Growatt",
            wattageOrCapacity = "10 kW 3-Ph",
            unit = InventoryUnit.PCS.label,
            unitPrice = 64500.0,
            onHand = 9L,
            reserved = 2L,
            reorderThreshold = 3L,
            warehouseLocation = "Bay B1 · Cage 01",
            customValues = emptyMap(),
            updatedBy = adminEmail,
            createdAt = now - 86_400_000L * 4,
            updatedAt = now - 5_400_000L
        ),
        InventoryEntity(
            id = "inv_sungrow_15k",
            sku = "KLS-INV-SG15",
            name = "Sungrow SG15RT String Inverter",
            category = InventoryCategory.INVERTERS.label,
            manufacturer = "Sungrow",
            wattageOrCapacity = "15 kW 3-Ph",
            unit = InventoryUnit.PCS.label,
            unitPrice = 89000.0,
            onHand = 4L,
            reserved = 2L,
            reorderThreshold = 3L,
            warehouseLocation = "Bay B1 · Cage 02",
            customValues = emptyMap(),
            updatedBy = adminEmail,
            createdAt = now - 86_400_000L * 3,
            updatedAt = now - 9_000_000L
        ),
        InventoryEntity(
            id = "inv_luminous_5k",
            sku = "KLS-BAT-L512",
            name = "Luminous LiFePO4 Smart Wall",
            category = InventoryCategory.BATTERIES.label,
            manufacturer = "Luminous",
            wattageOrCapacity = "5.12 kWh",
            unit = InventoryUnit.KWH.label,
            unitPrice = 112000.0,
            onHand = 8L,
            reserved = 1L,
            reorderThreshold = 2L,
            warehouseLocation = "Bay C2 · Climate Zone",
            customValues = emptyMap(),
            updatedBy = adminEmail,
            createdAt = now - 86_400_000L * 2,
            updatedAt = now - 4_500_000L
        ),
        InventoryEntity(
            id = "inv_exide_150ah",
            sku = "KLS-BAT-EX150",
            name = "Exide Solar Tubular C10",
            category = InventoryCategory.BATTERIES.label,
            manufacturer = "Exide",
            wattageOrCapacity = "150 Ah / 12V",
            unit = InventoryUnit.PCS.label,
            unitPrice = 16800.0,
            onHand = 28L,
            reserved = 4L,
            reorderThreshold = 8L,
            warehouseLocation = "Bay C1 · Pallet 03",
            customValues = emptyMap(),
            updatedBy = adminEmail,
            createdAt = now - 86_400_000L * 5,
            updatedAt = now - 6_200_000L
        ),
        InventoryEntity(
            id = "inv_bos_kit",
            sku = "KLS-BOS-HDG10",
            name = "Hot-Dip GI Elevated Structure & DCDB Kit",
            category = InventoryCategory.MOUNTING_BOS.label,
            manufacturer = "KLS Structural",
            wattageOrCapacity = "10 kW Kit",
            unit = InventoryUnit.KITS.label,
            unitPrice = 34000.0,
            onHand = 14L,
            reserved = 2L,
            reorderThreshold = 4L,
            warehouseLocation = "Bay D1 · Yard",
            customValues = emptyMap(),
            updatedBy = adminEmail,
            createdAt = now - 86_400_000L * 3,
            updatedAt = now - 2_800_000L
        )
    )

    fun buildLeads(adminEmail: String, now: Long): List<LeadEntity> = listOf(
        LeadEntity(
            id = "lead_sharma_textiles",
            customerName = "Sharma Textile Mills Pvt Ltd",
            propertyType = PropertyType.INDUSTRIAL.label,
            email = "ops@sharmatextiles.in",
            phone = "+91 98204 51290",
            address = "Plot 18, MIDC Bhosari, Pune, MH",
            systemSizeKw = 50.0,
            estimatedValue = 2350000.0,
            stage = LeadStage.CONTRACT_SIGNED.label,
            source = LeadSource.PARTNER_CHANNEL.label,
            assignedTo = "Rajesh Kulkarni",
            notes = "Net-metering approval submitted to MSEDCL. Tin shed mounting clamps verified.",
            customValues = mapOf("roof_type" to "Tin Shed"),
            updatedBy = adminEmail,
            createdAt = now - 86_400_000L * 8,
            updatedAt = now - 1_800_000L
        ),
        LeadEntity(
            id = "lead_patel_residency",
            customerName = "Ananya & Vikram Patel",
            propertyType = PropertyType.RESIDENTIAL.label,
            email = "vikram.patel@gmail.com",
            phone = "+91 98981 34720",
            address = "B-14 Satellite Park, Ahmedabad, GJ",
            systemSizeKw = 10.0,
            estimatedValue = 540000.0,
            stage = LeadStage.INSTALLATION_SCHEDULED.label,
            source = LeadSource.REFERRAL.label,
            assignedTo = "Sneha Joshi",
            notes = "PM Surya Ghar DCR panel allocation locked. Crane booked for Thursday morning.",
            customValues = mapOf("roof_type" to "RCC Flat Roof"),
            updatedBy = adminEmail,
            createdAt = now - 86_400_000L * 6,
            updatedAt = now - 3_600_000L
        ),
        LeadEntity(
            id = "lead_apex_cold_storage",
            customerName = "Apex Agro Cold Storage",
            propertyType = PropertyType.COMMERCIAL.label,
            email = "procurement@apexagro.co.in",
            phone = "+91 97650 88214",
            address = "NH-48 Logistics Park, Nashik, MH",
            systemSizeKw = 30.0,
            estimatedValue = 1480000.0,
            stage = LeadStage.PROPOSAL_SENT.label,
            source = LeadSource.INBOUND_WEB.label,
            assignedTo = "Rajesh Kulkarni",
            notes = "Comparing 30 kW Sungrow dual-inverter architecture with battery backup option.",
            customValues = mapOf("roof_type" to "Tin Shed"),
            updatedBy = adminEmail,
            createdAt = now - 86_400_000L * 3,
            updatedAt = now - 5_000_000L
        ),
        LeadEntity(
            id = "lead_greenfield_school",
            customerName = "Greenfield Public Academy",
            propertyType = PropertyType.COMMERCIAL.label,
            email = "trust@greenfieldacademy.edu.in",
            phone = "+91 94220 71903",
            address = "Kothrud Ring Road, Pune, MH",
            systemSizeKw = 20.0,
            estimatedValue = 1020000.0,
            stage = LeadStage.SITE_SURVEY.label,
            source = LeadSource.TRADE_SHOW.label,
            assignedTo = "Amit Deshmukh",
            notes = "Shadow analysis scheduled around parapet wall and overhead water tank.",
            customValues = mapOf("roof_type" to "Elevated Pergola"),
            updatedBy = adminEmail,
            createdAt = now - 86_400_000L * 2,
            updatedAt = now - 9_000_000L
        ),
        LeadEntity(
            id = "lead_mehta_villa",
            customerName = "Dr. Rohan Mehta",
            propertyType = PropertyType.RESIDENTIAL.label,
            email = "dr.rohan.mehta@outlook.com",
            phone = "+91 98112 66401",
            address = "12 Oakwood Enclave, Gurugram, HR",
            systemSizeKw = 6.0,
            estimatedValue = 365000.0,
            stage = LeadStage.COMPLETED.label,
            source = LeadSource.REFERRAL.label,
            assignedTo = "Sneha Joshi",
            notes = "Commissioned and handed over with bi-directional meter live.",
            customValues = mapOf("roof_type" to "RCC Flat Roof"),
            updatedBy = adminEmail,
            createdAt = now - 86_400_000L * 14,
            updatedAt = now - 86_400_000L * 2
        )
    )

    fun buildAllocations(adminEmail: String, now: Long): List<AllocationEntity> = listOf(
        AllocationEntity(
            id = "alloc_patel_panels",
            leadId = "lead_patel_residency",
            leadName = "Ananya & Vikram Patel",
            inventoryItemId = "inv_waaree_540",
            itemName = "Waaree Bi-33 Bifacial Mono PERC",
            sku = "KLS-PNL-W540",
            quantity = 20L,
            status = AllocationStatus.RESERVED.label,
            customValues = emptyMap(),
            updatedBy = adminEmail,
            createdAt = now - 86_400_000L * 2,
            updatedAt = now - 3_600_000L
        ),
        AllocationEntity(
            id = "alloc_patel_inv",
            leadId = "lead_patel_residency",
            leadName = "Ananya & Vikram Patel",
            inventoryItemId = "inv_growatt_10k",
            itemName = "Growatt MID 10KTL3-X On-Grid",
            sku = "KLS-INV-G10K",
            quantity = 1L,
            status = AllocationStatus.RESERVED.label,
            customValues = emptyMap(),
            updatedBy = adminEmail,
            createdAt = now - 86_400_000L * 2,
            updatedAt = now - 3_600_000L
        ),
        AllocationEntity(
            id = "alloc_sharma_panels",
            leadId = "lead_sharma_textiles",
            leadName = "Sharma Textile Mills Pvt Ltd",
            inventoryItemId = "inv_adani_550",
            itemName = "Adani Elan Shine Mono PERC",
            sku = "KLS-PNL-A550",
            quantity = 24L,
            status = AllocationStatus.RESERVED.label,
            customValues = emptyMap(),
            updatedBy = adminEmail,
            createdAt = now - 86_400_000L,
            updatedAt = now - 1_800_000L
        )
    )
}

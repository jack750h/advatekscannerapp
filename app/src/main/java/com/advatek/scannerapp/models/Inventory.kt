package com.advatek.scannerapp.models

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(
    tableName = "Inventory"
)
data class Inventory(
    @ColumnInfo(name = "InventoryLocationID")var inventoryLocationID: String,
    @PrimaryKey
    @ColumnInfo(name = "PalletNumber")var palletNumber: String,
    @ColumnInfo(name = "RecordDateTime")var recordDateTime: String,
    @ColumnInfo(name = "Sent")var sent: Boolean
)

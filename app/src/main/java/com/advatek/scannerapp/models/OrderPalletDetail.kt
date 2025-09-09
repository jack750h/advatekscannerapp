package com.advatek.scannerapp.models

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(
    tableName = "OrderPalletDetail"
)
data class OrderPalletDetail(
    @PrimaryKey(autoGenerate = false)
    @ColumnInfo(name = "OrderPalletDetailID")var orderPalletDetailID: Int,
    @ColumnInfo(name = "OrderID")var orderID: Int,
    @ColumnInfo(name = "PalletNumber")var palletNumber: String,
    @ColumnInfo(name = "InventoryLocationID")var inventoryLocationID: String,
    @ColumnInfo(name = "Scanned")var scanned: Boolean,
    @ColumnInfo(name = "Sent")var sent: Boolean
)

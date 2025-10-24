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

data class OrderPalletWithProduct(
    val productID: Int,
    val productCode: String,
    val productName: String,
    val casesPerPallet: Int?,
    val daysBestBefore: Int?,
    val enabled: Boolean,
    val palletNumber: String,
    val caseQuantity: Int,
    val inventoryLocationID: String,
    val scanned: Boolean,
    val sent: Boolean
)

data class ProductWithPallets(
    val productID: Int,
    val productName: String,
    val pallets: List<OrderPalletWithProduct>,
    val totalCaseQuantity: Int
)


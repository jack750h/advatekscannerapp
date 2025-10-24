package com.advatek.scannerapp.models

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "Product")
data class Product(
    @PrimaryKey(autoGenerate = false)
    @ColumnInfo(name = "ProductID")
    val productID: Int,

    @ColumnInfo(name = "ProductCode")
    val productCode: String,

    @ColumnInfo(name = "ProductName")
    val productName: String,

    @ColumnInfo(name = "CasesPerPallet")
    val casesPerPallet: Int? = null,

    @ColumnInfo(name = "DaysBestBefore")
    val daysBestBefore: Int? = null,

    @ColumnInfo(name = "Enabled")
    val enabled: Boolean
)

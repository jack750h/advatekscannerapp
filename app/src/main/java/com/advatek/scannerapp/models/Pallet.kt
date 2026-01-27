package com.advatek.scannerapp.models

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(
    tableName = "Pallet"
)
data class Pallet(
    @PrimaryKey(autoGenerate = false)
    @ColumnInfo(name = "PalletID") val palletID: Int = 0,
    @ColumnInfo(name = "PalletNumber")var palletNumber: String,
    @ColumnInfo(name = "RecordDateTime")var recordDateTime: String,
    @ColumnInfo(name = "Sent")var sent: Boolean,
    @ColumnInfo(name = "LotNumber") val lotNumber: String,
    @ColumnInfo(name = "CaseQuantity")val caseQuantity: Int,
    @ColumnInfo(name = "ProductID")val productID: Int,
    @ColumnInfo(name = "StatusID")val statusID: Int,
    @ColumnInfo(name = "UserID")val userID: Int,
    @ColumnInfo(name = "OrderID")val orderID: Int,
    @ColumnInfo(name = "Reprint")val reprint: Boolean

)

data class PalletRequest(
    var id: Int,
    var HostPalletNumber: String,
    var Quantity: Int,
    var reprint: Boolean
)
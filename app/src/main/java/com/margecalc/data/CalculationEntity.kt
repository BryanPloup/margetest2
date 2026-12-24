package com.margecalc.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "calculations")
data class CalculationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val purchasePriceHT: Double,
    val purchasePriceTTC: Double,
    val salePriceHT: Double,
    val salePriceTTC: Double,
    val grossMargin: Double,
    val marginRate: Double,
    val markupRate: Double,
    val coefficient: Double,
    val vatRate: Double,
    val label: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

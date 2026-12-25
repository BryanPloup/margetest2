package com.margecalc.utils

import java.util.Locale

data class MarginInput(
    val purchasePriceHT: Double = 0.0,
    val salePriceHT: Double = 0.0,
    val salePriceTTC: Double = 0.0,
    val vatRate: Double = 5.5,
    val coefficient: Double = 0.0
)

data class MarginResult(
    val purchasePriceHT: Double,
    val purchasePriceTTC: Double,
    val salePriceHT: Double,
    val salePriceTTC: Double,
    val grossMargin: Double,
    val marginRate: Double,
    val markupRate: Double,
    val coefficient: Double,
    val vatRate: Double
) {
    fun formatPrice(value: Double): String =
        String.format(Locale.FRANCE, "%.2f €", value)

    fun formatPercent(value: Double): String =
        String.format(Locale.FRANCE, "%.1f %%", value)
}

object MarginCalculator {

    fun calculate(input: MarginInput): MarginResult {
        val paHT = input.purchasePriceHT
        val vatMultiplier = 1.0 + input.vatRate / 100.0
        val pvHT = when {
            input.salePriceHT > 0 -> input.salePriceHT
            input.salePriceTTC > 0 -> input.salePriceTTC / vatMultiplier
            input.coefficient > 0 -> paHT * input.coefficient
            else -> 0.0
        }

        val paTTC = paHT * vatMultiplier
        val pvTTC = pvHT * vatMultiplier

        val grossMargin = pvHT - paHT
        val marginRate = if (paHT > 0) (grossMargin / paHT) * 100.0 else 0.0
        val markupRate = if (pvHT > 0) (grossMargin / pvHT) * 100.0 else 0.0
        val coef = if (paHT > 0) pvHT / paHT else 0.0

        return MarginResult(
            purchasePriceHT = paHT,
            purchasePriceTTC = paTTC,
            salePriceHT = pvHT,
            salePriceTTC = pvTTC,
            grossMargin = grossMargin,
            marginRate = marginRate,
            markupRate = markupRate,
            coefficient = coef,
            vatRate = input.vatRate
        )
    }

    fun salePriceFromCoefficient(purchasePriceHT: Double, coefficient: Double): Double =
        purchasePriceHT * coefficient

    fun salePriceFromMarginRate(purchasePriceHT: Double, marginRate: Double): Double =
        purchasePriceHT * (1.0 + marginRate / 100.0)

    fun salePriceFromMarkupRate(purchasePriceHT: Double, markupRate: Double): Double =
        if (markupRate >= 100.0) 0.0 else purchasePriceHT / (1.0 - markupRate / 100.0)
}

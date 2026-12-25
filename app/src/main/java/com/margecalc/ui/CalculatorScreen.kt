package com.margecalc.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*

import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.margecalc.data.CalculationEntity
import com.margecalc.ui.theme.*
import com.margecalc.utils.MarginCalculator
import com.margecalc.utils.MarginInput
import com.margecalc.utils.MarginResult
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen(
    onSave: (CalculationEntity) -> Unit,
    onNavigateToHistory: () -> Unit
) {
    var purchasePriceStr by remember { mutableStateOf("") }
    var salePriceStr by remember { mutableStateOf("") }
    var salePriceTTCStr by remember { mutableStateOf("") }
    var vatRateStr by remember { mutableStateOf("5.5") }
    var coefficientStr by remember { mutableStateOf("") }
    var labelStr by remember { mutableStateOf("") }
    var inputMode by remember { mutableStateOf(InputMode.SALE_PRICE) }
    var showSaveDialog by remember { mutableStateOf(false) }
    var savedConfirmation by remember { mutableStateOf(false) }

    val purchasePrice = purchasePriceStr.replace(",", ".").toDoubleOrNull() ?: 0.0
    val salePrice = salePriceStr.replace(",", ".").toDoubleOrNull() ?: 0.0
    val salePriceTTC = salePriceTTCStr.replace(",", ".").toDoubleOrNull() ?: 0.0
    val vatRate = vatRateStr.replace(",", ".").toDoubleOrNull() ?: 5.5
    val coefficient = coefficientStr.replace(",", ".").toDoubleOrNull() ?: 0.0

    val result = remember(purchasePrice, salePrice, salePriceTTC, vatRate, coefficient, inputMode) {
        val input = when (inputMode) {
            InputMode.SALE_PRICE -> MarginInput(
                purchasePriceHT = purchasePrice,
                salePriceHT = salePrice,
                vatRate = vatRate
            )
            InputMode.SALE_PRICE_TTC -> MarginInput(
                purchasePriceHT = purchasePrice,
                salePriceTTC = salePriceTTC,
                vatRate = vatRate
            )
            InputMode.COEFFICIENT -> MarginInput(
                purchasePriceHT = purchasePrice,
                coefficient = coefficient,
                vatRate = vatRate
            )
        }
        MarginCalculator.calculate(input)
    }

    if (savedConfirmation) {
        LaunchedEffect(Unit) {
            kotlinx.coroutines.delay(2000)
            savedConfirmation = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("MargeCalc", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = onNavigateToHistory) {
                        Icon(Icons.Default.History, contentDescription = "Historique")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = PrimaryGreen,
                    titleContentColor = SurfaceWhite,
                    actionIconContentColor = SurfaceWhite
                )
            )
        },
        floatingActionButton = {
            if (result.grossMargin != 0.0 || result.salePriceHT > 0) {
                ExtendedFloatingActionButton(
                    onClick = { showSaveDialog = true },
                    containerColor = AccentOrange,
                    contentColor = SurfaceWhite,
                    icon = { Icon(Icons.Default.Save, contentDescription = null) },
                    text = { Text("Sauvegarder") }
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(BackgroundLight)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (savedConfirmation) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SuccessGreen),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "✓ Calcul sauvegardé !",
                        color = SurfaceWhite,
                        modifier = Modifier.padding(16.dp),
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Mode de calcul",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = inputMode == InputMode.SALE_PRICE,
                            onClick = { inputMode = InputMode.SALE_PRICE },
                            label = { Text("PV HT") },
                            modifier = Modifier.weight(1f)
                        )
                        FilterChip(
                            selected = inputMode == InputMode.SALE_PRICE_TTC,
                            onClick = { inputMode = InputMode.SALE_PRICE_TTC },
                            label = { Text("PV TTC") },
                            modifier = Modifier.weight(1f)
                        )
                        FilterChip(
                            selected = inputMode == InputMode.COEFFICIENT,
                            onClick = { inputMode = InputMode.COEFFICIENT },
                            label = { Text("Coef") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        "Entrées",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = TextSecondary
                    )

                    OutlinedTextField(
                        value = purchasePriceStr,
                        onValueChange = { purchasePriceStr = it },
                        label = { Text("Prix d'achat HT (€)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryGreen,
                            focusedLabelColor = PrimaryGreen
                        )
                    )

                    when (inputMode) {
                        InputMode.SALE_PRICE -> {
                            OutlinedTextField(
                                value = salePriceStr,
                                onValueChange = { salePriceStr = it },
                                label = { Text("Prix de vente HT (€)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = PrimaryGreen,
                                    focusedLabelColor = PrimaryGreen
                                )
                            )
                        }
                        InputMode.SALE_PRICE_TTC -> {
                            OutlinedTextField(
                                value = salePriceTTCStr,
                                onValueChange = { salePriceTTCStr = it },
                                label = { Text("Prix de vente TTC (€)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = PrimaryGreen,
                                    focusedLabelColor = PrimaryGreen
                                )
                            )
                        }
                        InputMode.COEFFICIENT -> {
                            OutlinedTextField(
                                value = coefficientStr,
                                onValueChange = { coefficientStr = it },
                                label = { Text("Coefficient multiplicateur (ex: 2.5)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = PrimaryGreen,
                                    focusedLabelColor = PrimaryGreen
                                )
                            )
                        }
                    }

                    OutlinedTextField(
                        value = vatRateStr,
                        onValueChange = { vatRateStr = it },
                        label = { Text("TVA (%)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryGreen,
                            focusedLabelColor = PrimaryGreen
                        )
                    )
                }
            }

            if (purchasePrice > 0 && (salePrice > 0 || salePriceTTC > 0 || coefficient > 0)) {
                ResultsCard(result = result)
            }

            Spacer(modifier = Modifier.height(80.dp))
        }
    }

    if (showSaveDialog) {
        SaveDialog(
            onDismiss = { showSaveDialog = false },
            onConfirm = { label ->
                val entity = CalculationEntity(
                    purchasePriceHT = result.purchasePriceHT,
                    purchasePriceTTC = result.purchasePriceTTC,
                    salePriceHT = result.salePriceHT,
                    salePriceTTC = result.salePriceTTC,
                    grossMargin = result.grossMargin,
                    marginRate = result.marginRate,
                    markupRate = result.markupRate,
                    coefficient = result.coefficient,
                    vatRate = result.vatRate,
                    label = label
                )
                onSave(entity)
                showSaveDialog = false
                savedConfirmation = true
            },
            label = labelStr,
            onLabelChange = { labelStr = it }
        )
    }
}

@Composable
private fun ResultsCard(result: MarginResult) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = PrimaryGreen),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                "Résultats",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = SurfaceWhite
            )

            HorizontalDivider(color = SurfaceWhite.copy(alpha = 0.3f))

            ResultRow("Marge brute", result.formatPrice(result.grossMargin), true)
            ResultRow("Taux de marge", result.formatPercent(result.marginRate))
            ResultRow("Taux de marque", result.formatPercent(result.markupRate))
            ResultRow("Coefficient", String.format(Locale.FRANCE, "%.2f", result.coefficient))

            HorizontalDivider(color = SurfaceWhite.copy(alpha = 0.3f))

            ResultRow("Prix achat HT", result.formatPrice(result.purchasePriceHT))
            ResultRow("Prix achat TTC", result.formatPrice(result.purchasePriceTTC))
            ResultRow("Prix vente HT", result.formatPrice(result.salePriceHT))
            ResultRow("Prix vente TTC", result.formatPrice(result.salePriceTTC), true)
        }
    }
}

@Composable
private fun ResultRow(label: String, value: String, highlight: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = SurfaceWhite.copy(alpha = 0.85f),
            fontSize = if (highlight) 16.sp else 14.sp,
            fontWeight = if (highlight) FontWeight.SemiBold else FontWeight.Normal
        )
        Text(
            text = value,
            color = SurfaceWhite,
            fontSize = if (highlight) 18.sp else 15.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun SaveDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
    label: String,
    onLabelChange: (String) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Sauvegarder le calcul") },
        text = {
            OutlinedTextField(
                value = label,
                onValueChange = onLabelChange,
                label = { Text("Libellé (optionnel)") },
                placeholder = { Text("Ex: Produit A, Client X...") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(label) }) {
                Text("Sauvegarder", color = PrimaryGreen)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Annuler", color = TextSecondary)
            }
        }
    )
}

private enum class InputMode {
    SALE_PRICE, SALE_PRICE_TTC, COEFFICIENT
}

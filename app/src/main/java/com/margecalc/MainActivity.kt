package com.margecalc

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.margecalc.data.AppDatabase
import com.margecalc.data.CalculationEntity
import com.margecalc.ui.CalculatorScreen
import com.margecalc.ui.HistoryScreen
import com.margecalc.ui.theme.MargeCalcTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val database by lazy { AppDatabase.getInstance(this) }
    private val dao by lazy { database.calculationDao() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MargeCalcTheme {
                val navController = rememberNavController()
                val calculations by dao.getAll().collectAsState(initial = emptyList())

                NavHost(
                    navController = navController,
                    startDestination = "calculator"
                ) {
                    composable("calculator") {
                        CalculatorScreen(
                            onSave = { entity ->
                                lifecycleScope.launch {
                                    dao.insert(entity)
                                }
                            },
                            onNavigateToHistory = {
                                navController.navigate("history")
                            }
                        )
                    }
                    composable("history") {
                        HistoryScreen(
                            calculations = calculations,
                            onBack = { navController.popBackStack() },
                            onDelete = { entity ->
                                lifecycleScope.launch {
                                    dao.delete(entity)
                                }
                            },
                            onDeleteAll = {
                                lifecycleScope.launch {
                                    dao.deleteAll()
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

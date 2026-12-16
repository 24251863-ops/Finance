package kz.student.finance

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import kz.student.finance.ui.AddScreen
import kz.student.finance.ui.FinanceViewModel
import kz.student.finance.ui.OperationsScreen
import kz.student.finance.ui.StatsScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                FinanceApp()
            }
        }
    }
}

@Composable
private fun FinanceApp() {
    val nav = rememberNavController()
    val vm: FinanceViewModel = viewModel()          // одна ViewModel на все экраны
    val state by vm.state.collectAsStateWithLifecycle()

    val backStack by nav.currentBackStackEntryAsState()
    val route = backStack?.destination?.route

    fun openTab(target: String) = nav.navigate(target) {
        popUpTo(nav.graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }

    Scaffold(
        bottomBar = {
            if (route != "add") {                   // на экране добавления меню скрыто
                NavigationBar {
                    NavigationBarItem(
                        selected = route == "operations",
                        onClick = { openTab("operations") },
                        icon = { Icon(Icons.Default.AccountBalanceWallet, null) },
                        label = { Text("Операции") }
                    )
                    NavigationBarItem(
                        selected = route == "stats",
                        onClick = { openTab("stats") },
                        icon = { Icon(Icons.Default.BarChart, null) },
                        label = { Text("Статистика") }
                    )
                }
            }
        }
    ) { padding ->
        Box(Modifier.padding(padding)) {
            NavHost(navController = nav, startDestination = "operations") {
                composable("operations") {
                    OperationsScreen(state, vm, onAdd = { nav.navigate("add") })
                }
                composable("stats") { StatsScreen(state, vm) }
                composable("add") { AddScreen(vm, onDone = { nav.popBackStack() }) }
            }
        }
    }
}

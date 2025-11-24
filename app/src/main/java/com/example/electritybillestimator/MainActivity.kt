package com.example.electritybillestimator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.electritybillestimator.ui.theme.ElectrityBillEstimatorTheme

data class Appliance(val name: String, val wattage: Double, val hoursPerDay: Double)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ElectrityBillEstimatorTheme() {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation()
                }
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val appliances = remember { mutableStateListOf<Appliance>() }
    var ratePerKwh by remember { mutableStateOf("0.12") }

    NavHost(navController = navController, startDestination = "main") {
        composable("main") {
            MainScreen(
                appliances = appliances,
                ratePerKwh = ratePerKwh,
                onRateChange = { ratePerKwh = it },
                onNavigateToSummary = {
                    navController.navigate("summary")
                }
            )
        }
        composable("summary") {
            SummaryScreen(
                appliances = appliances.toList(),
                ratePerKwh = ratePerKwh.toDoubleOrNull() ?: 0.0,
                onBack = { navController.popBackStack() }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SummaryScreen(
    appliances: List<Appliance>,
    ratePerKwh: Double,
    onBack: () -> Unit
) {
    val totalDailyKwh = appliances.sumOf { (it.wattage / 1000) * it.hoursPerDay }
    val totalMonthlyKwh = totalDailyKwh * 30
    val estimatedBill = totalMonthlyKwh * ratePerKwh

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Bill Summary") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Estimated Monthly Bill",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = String.format("MK%.2f", estimatedBill),
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(32.dp))
            Column(horizontalAlignment = Alignment.Start) {
                Text(
                    text = "Summary Breakdown",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Total Monthly Consumption: ${String.format("%.2f", totalMonthlyKwh)} kWh",
                    fontSize = 18.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Total Daily Consumption: ${String.format("%.2f", totalDailyKwh)} kWh",
                    fontSize = 18.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Rate: MK${String.format("%.4f", ratePerKwh)}/kWh",
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    appliances: MutableList<Appliance>,
    ratePerKwh: String,
    onRateChange: (String) -> Unit,
    onNavigateToSummary: () -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Electricity Bill Estimator") }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add Appliance")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            OutlinedTextField(
                value = ratePerKwh,
                onValueChange = onRateChange,
                label = { Text("Rate per kWh (MK)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Appliances",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(appliances) { index, appliance ->
                    ApplianceCard(
                        appliance = appliance,
                        onDelete = { appliances.removeAt(index) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    if (appliances.isNotEmpty() && ratePerKwh.toDoubleOrNull() != null) {
                        onNavigateToSummary()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = appliances.isNotEmpty() && ratePerKwh.toDoubleOrNull() != null
            ) {
                Text("Calculate Bill", fontSize = 16.sp)
            }
        }
    }

    if (showDialog) {
        AddApplianceDialog(
            onDismiss = { showDialog = false },
            onAdd = { appliance ->
                appliances.add(appliance)
                showDialog = false
            }
        )
    }

    LaunchedEffect(Unit) {
        if (appliances.isEmpty()) {
            appliances.addAll(
                listOf(
                    Appliance("Refrigerator", 150.0, 24.0),
                    Appliance("Air Conditioner", 1500.0, 8.0),
                    Appliance("TV", 100.0, 5.0),
                    Appliance("Washing Machine", 500.0, 1.0)
                )
            )
        }
    }
}

@Composable
fun ApplianceCard(appliance: Appliance, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = appliance.name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${appliance.wattage}W",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${appliance.hoursPerDay} hrs/day",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Delete",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
fun AddApplianceDialog(onDismiss: () -> Unit, onAdd: (Appliance) -> Unit) {
    var name by remember { mutableStateOf("") }
    var wattage by remember { mutableStateOf("") }
    var hours by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Appliance") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Appliance Name") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = wattage,
                    onValueChange = { wattage = it },
                    label = { Text("Wattage (W)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = hours,
                    onValueChange = { hours = it },
                    label = { Text("Hours per Day") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val w = wattage.toDoubleOrNull()
                    val h = hours.toDoubleOrNull()
                    if (name.isNotEmpty() && w != null && h != null) {
                        onAdd(Appliance(name, w, h))
                    }
                }
            ) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

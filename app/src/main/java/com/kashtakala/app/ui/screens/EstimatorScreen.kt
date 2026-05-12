package com.kashtakala.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import android.net.Uri
import androidx.navigation.NavHostController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EstimatorScreen(navController: NavHostController) {
    var customerName by remember { mutableStateOf("") }
    var length       by remember { mutableStateOf("") }
    var width        by remember { mutableStateOf("") }
    var height       by remember { mutableStateOf("") }
    var selectedWood by remember { mutableStateOf("Teak") }
    var laborRate    by remember { mutableStateOf("500") }
    var numDays      by remember { mutableStateOf("5") }

    val woodTypes = mapOf("Teak" to 450.0, "Plywood" to 120.0, "Sal" to 280.0, "Rosewood" to 600.0, "Pine" to 180.0)

    val isFormValid = customerName.isNotBlank()
        && length.toDoubleOrNull() != null
        && width.toDoubleOrNull() != null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("Material Estimator", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text("Fill in details to generate a price quote", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(24.dp))

        // --- Customer ---
        Text("Customer Details", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = customerName,
            onValueChange = { customerName = it },
            label = { Text("Customer Name *") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Spacer(modifier = Modifier.height(20.dp))

        // --- Dimensions ---
        Text("Furniture Dimensions", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = length,
                onValueChange = { length = it },
                label = { Text("Length (ft)") },
                modifier = Modifier.weight(1f),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true
            )
            OutlinedTextField(
                value = width,
                onValueChange = { width = it },
                label = { Text("Width (ft)") },
                modifier = Modifier.weight(1f),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = height,
            onValueChange = { height = it },
            label = { Text("Height (ft) - optional") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true
        )
        Spacer(modifier = Modifier.height(20.dp))

        // --- Wood Type ---
        Text("Wood Type", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(4.dp))
        woodTypes.entries.forEach { (wood, rate) ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
            ) {
                RadioButton(selected = selectedWood == wood, onClick = { selectedWood = wood })
                Text(wood, modifier = Modifier.weight(1f).padding(start = 4.dp))
                Text("₹${"%.0f".format(rate)}/sq.ft", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            }
        }
        Spacer(modifier = Modifier.height(20.dp))

        // --- Labor ---
        Text("Labor Details", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = laborRate,
                onValueChange = { laborRate = it },
                label = { Text("Rate/Day (₹)") },
                modifier = Modifier.weight(1f),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true
            )
            OutlinedTextField(
                value = numDays,
                onValueChange = { numDays = it },
                label = { Text("No. of Days") },
                modifier = Modifier.weight(1f),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true
            )
        }

        // Live preview
        if (isFormValid) {
            val l = length.toDoubleOrNull() ?: 0.0
            val w = width.toDoubleOrNull() ?: 0.0
            val sqft = l * w
            val materialCost = sqft * (woodTypes[selectedWood] ?: 0.0)
            val totalLabor   = (laborRate.toDoubleOrNull() ?: 0.0) * (numDays.toDoubleOrNull() ?: 0.0)
            val total        = materialCost + totalLabor

            Spacer(modifier = Modifier.height(20.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Quick Estimate", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Area"); Text("${"%.1f".format(sqft)} sq.ft")
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Material"); Text("₹${"%.0f".format(materialCost)}")
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Labor"); Text("₹${"%.0f".format(totalLabor)}")
                    }
                    Divider(modifier = Modifier.padding(vertical = 6.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Total", fontWeight = FontWeight.Bold); Text("₹${"%.0f".format(total)}", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = {
                val l = length.toDoubleOrNull() ?: 0.0
                val w = width.toDoubleOrNull() ?: 0.0
                val sqft = l * w
                val materialCost = sqft * (woodTypes[selectedWood] ?: 0.0)
                val totalLabor   = (laborRate.toDoubleOrNull() ?: 0.0) * (numDays.toDoubleOrNull() ?: 0.0)
                val total        = materialCost + totalLabor
                val dims         = "${length}ft x ${width}ft${if (height.isNotBlank()) " x ${height}ft" else ""}"
                navController.navigate(
                    "quote_result/${Uri.encode(customerName)}/$materialCost/$totalLabor/$total/${Uri.encode(selectedWood)}/${Uri.encode(dims)}"
                )
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = isFormValid
        ) {
            Icon(Icons.Default.Calculate, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Generate Quote")
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

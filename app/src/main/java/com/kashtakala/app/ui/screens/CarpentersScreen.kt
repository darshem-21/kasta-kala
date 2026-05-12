package com.kashtakala.app.ui.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kashtakala.app.data.CarpenterProfile
import com.kashtakala.app.data.KashtaKalaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CarpentersScreen(viewModel: KashtaKalaViewModel = viewModel()) {
    val context = LocalContext.current
    val carpenters by viewModel.carpenters.collectAsStateWithLifecycle()
    var search by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }

    val filtered = remember(carpenters, search) {
        val query = search.trim().lowercase()
        if (query.isBlank()) {
            carpenters
        } else {
            carpenters.filter {
                listOf(it.businessName, it.ownerName, it.city, it.area, it.skills, it.address)
                    .any { value -> value.lowercase().contains(query) }
            }
        }
    }

    if (showAddDialog) {
        AddCarpenterDialog(
            onDismiss = { showAddDialog = false },
            onSave = { profile ->
                viewModel.addCarpenterProfile(profile)
                showAddDialog = false
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Find Carpenters", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddDialog = true },
                icon = { Icon(Icons.Default.PersonAdd, contentDescription = null) },
                text = { Text("Add Yourself") }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                label = { Text("Search city, area, skill") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = { openMapSearch(context, "carpenters near me") },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.LocationOn, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Find Nearby on Map")
            }
            Spacer(modifier = Modifier.height(12.dp))

            if (filtered.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No carpenters found")
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 96.dp)
                ) {
                    items(filtered, key = { it.id }) { carpenter ->
                        CarpenterCard(
                            carpenter = carpenter,
                            onWhatsApp = { openWhatsApp(context, carpenter) },
                            onPayment = { openPayment(context, carpenter) },
                            onMap = { openMapSearch(context, carpenter.address.ifBlank { "${carpenter.area}, ${carpenter.city}" }) },
                            onDelete = { viewModel.deleteCarpenterProfile(carpenter) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CarpenterCard(
    carpenter: CarpenterProfile,
    onWhatsApp: () -> Unit,
    onPayment: () -> Unit,
    onMap: () -> Unit,
    onDelete: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(2.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(carpenter.businessName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(carpenter.ownerName, style = MaterialTheme.typography.bodyMedium)
                    Text("${carpenter.area}, ${carpenter.city}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                }
                if (carpenter.isCurrentUser) {
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(carpenter.skills, style = MaterialTheme.typography.bodyMedium)
            if (carpenter.startingPrice > 0) {
                Text(
                    "Starts at ₹${carpenter.startingPrice}",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color(0xFF2E7D32)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(onClick = onWhatsApp, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.Chat, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Chat")
                }
                OutlinedButton(onClick = onMap, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.LocationOn, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Map")
                }
                OutlinedButton(
                    onClick = onPayment,
                    enabled = carpenter.upiId.isNotBlank(),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Payment, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Pay")
                }
            }
        }
    }
}

@Composable
private fun AddCarpenterDialog(
    onDismiss: () -> Unit,
    onSave: (CarpenterProfile) -> Unit
) {
    var businessName by remember { mutableStateOf("") }
    var ownerName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var whatsapp by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var area by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var skills by remember { mutableStateOf("") }
    var upiId by remember { mutableStateOf("") }
    var startingPrice by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Carpenter Profile") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 520.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(businessName, { businessName = it }, label = { Text("Business name *") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(ownerName, { ownerName = it }, label = { Text("Owner name *") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(phone, { phone = it }, label = { Text("Phone *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(whatsapp, { whatsapp = it }, label = { Text("WhatsApp number") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(city, { city = it }, label = { Text("City *") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(area, { area = it }, label = { Text("Area *") }, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(address, { address = it }, label = { Text("Full address") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(skills, { skills = it }, label = { Text("Skills *") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                OutlinedTextField(upiId, { upiId = it }, label = { Text("UPI ID for payment") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(
                    startingPrice,
                    { startingPrice = it },
                    label = { Text("Starting price") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = businessName.isNotBlank() && ownerName.isNotBlank() && phone.isNotBlank() &&
                    city.isNotBlank() && area.isNotBlank() && skills.isNotBlank(),
                onClick = {
                    onSave(
                        CarpenterProfile(
                            businessName = businessName.trim(),
                            ownerName = ownerName.trim(),
                            phone = phone.trim(),
                            whatsappNumber = whatsapp.trim().ifBlank { phone.trim() },
                            city = city.trim(),
                            area = area.trim(),
                            address = address.trim(),
                            skills = skills.trim(),
                            upiId = upiId.trim(),
                            startingPrice = startingPrice.toIntOrNull() ?: 0
                        )
                    )
                }
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

private fun openWhatsApp(context: android.content.Context, carpenter: CarpenterProfile) {
    val phone = carpenter.whatsappNumber.filter { it.isDigit() }
    val message = Uri.encode("Hi ${carpenter.ownerName}, I found you on Kashta-Kala. I need carpentry work.")
    openUri(context, "https://wa.me/$phone?text=$message")
}

private fun openPayment(context: android.content.Context, carpenter: CarpenterProfile) {
    val upiUri = Uri.Builder()
        .scheme("upi")
        .authority("pay")
        .appendQueryParameter("pa", carpenter.upiId)
        .appendQueryParameter("pn", carpenter.businessName)
        .appendQueryParameter("tn", "Kashta-Kala carpentry payment")
        .appendQueryParameter("cu", "INR")
        .build()
    val intent = Intent(Intent.ACTION_VIEW, upiUri)
    try {
        context.startActivity(Intent.createChooser(intent, "Pay with"))
    } catch (_: ActivityNotFoundException) {
        openUri(context, "https://pay.google.com/")
    }
}

private fun openMapSearch(context: android.content.Context, query: String) {
    openUri(context, "geo:0,0?q=${Uri.encode(query)}")
}

private fun openUri(context: android.content.Context, uri: String) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(uri)))
    } catch (_: ActivityNotFoundException) {
    }
}

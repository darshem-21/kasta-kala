package com.kashtakala.app.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Environment
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.kashtakala.app.data.KashtaKalaViewModel
import com.kashtakala.app.data.PortfolioItem
import com.kashtakala.app.data.Quote
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

// ─── History Screen ───────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(viewModel: KashtaKalaViewModel = viewModel()) {
    val quotes by viewModel.quotes.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("Saved Quotes", fontWeight = FontWeight.Bold) },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.primary,
                titleContentColor = Color.White
            )
        )

        if (quotes.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("No quotes saved yet", style = MaterialTheme.typography.bodyLarge, color = Color.Gray)
                    Text("Use the Estimator tab to create one", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(quotes, key = { it.id }) { quote ->
                    QuoteHistoryCard(quote, onDelete = { viewModel.deleteQuote(quote) })
                }
            }
        }
    }
}

@Composable
fun QuoteHistoryCard(quote: Quote, onDelete: () -> Unit) {
    var showDialog by remember { mutableStateOf(false) }
    val dateStr = remember(quote.timestamp) {
        SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(quote.timestamp))
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Delete Quote?") },
            text = { Text("This will permanently remove the quote for ${quote.customerName}.") },
            confirmButton = {
                TextButton(onClick = { onDelete(); showDialog = false }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) { Text("Cancel") }
            }
        )
    }

    Card(modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(2.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(quote.customerName, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    Text(dateStr, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                }
                IconButton(onClick = { showDialog = true }) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(onClick = {}, label = { Text(quote.woodType, style = MaterialTheme.typography.labelSmall) })
                AssistChip(onClick = {}, label = { Text(quote.dimensions, style = MaterialTheme.typography.labelSmall) })
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("Material: ₹${"%.0f".format(quote.materialCost)}", style = MaterialTheme.typography.bodySmall)
                    Text("Labor: ₹${"%.0f".format(quote.laborCost)}", style = MaterialTheme.typography.bodySmall)
                }
                Text(
                    "₹${"%.0f".format(quote.totalCost)}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

// ─── Portfolio Screen ─────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PortfolioScreen(viewModel: KashtaKalaViewModel = viewModel()) {
    val portfolio by viewModel.portfolio.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var showTitleDialog by remember { mutableStateOf(false) }
    var pendingUri     by remember { mutableStateOf<Uri?>(null) }
    var titleInput     by remember { mutableStateOf("") }

    // Camera URI holder
    var cameraImageUri by remember { mutableStateOf<Uri?>(null) }

    // Gallery picker
    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) { pendingUri = uri; titleInput = ""; showTitleDialog = true }
    }

    // Camera capture
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success && cameraImageUri != null) {
            pendingUri = cameraImageUri
            titleInput = ""
            showTitleDialog = true
        }
    }

    // Permission launcher
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            createPortfolioImageUri(context)?.let { uri ->
                cameraImageUri = uri
                cameraLauncher.launch(uri)
            }
        }
    }

    // Title entry dialog
    if (showTitleDialog) {
        AlertDialog(
            onDismissRequest = { showTitleDialog = false },
            title = { Text("Add Work Title") },
            text = {
                OutlinedTextField(
                    value = titleInput,
                    onValueChange = { titleInput = it },
                    label = { Text("e.g. Teak Wardrobe for Sharma") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    enabled = titleInput.isNotBlank(),
                    onClick = {
                        viewModel.addPortfolioItem(pendingUri.toString(), titleInput.trim())
                        showTitleDialog = false
                    }
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showTitleDialog = false }) { Text("Cancel") }
            }
        )
    }

    var showAddMenu by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Portfolio", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White
                )
            )
        },
        floatingActionButton = {
            Box {
                FloatingActionButton(onClick = { showAddMenu = true }) {
                    Icon(Icons.Default.Add, contentDescription = "Add")
                }
                DropdownMenu(expanded = showAddMenu, onDismissRequest = { showAddMenu = false }) {
                    DropdownMenuItem(text = { Text("📷  Take Photo") }, onClick = {
                        showAddMenu = false
                        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                            createPortfolioImageUri(context)?.let { uri ->
                                cameraImageUri = uri
                                cameraLauncher.launch(uri)
                            }
                        } else {
                            permissionLauncher.launch(Manifest.permission.CAMERA)
                        }
                    })
                    DropdownMenuItem(text = { Text("🖼️  Choose from Gallery") }, onClick = {
                        showAddMenu = false
                        galleryLauncher.launch("image/*")
                    })
                }
            }
        }
    ) { innerPadding ->
        if (portfolio.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(32.dp)) {
                    Text("🪵", style = MaterialTheme.typography.displayMedium)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Your portfolio is empty", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Tap + to add your finished work", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(
                    start = 16.dp,
                    top = 16.dp,
                    end = 16.dp,
                    bottom = innerPadding.calculateBottomPadding() + 80.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(innerPadding)
            ) {
                items(portfolio, key = { it.id }) { item ->
                    PortfolioCard(item, onDelete = { viewModel.deletePortfolioItem(item) })
                }
            }
        }
    }
}

private fun createPortfolioImageUri(context: Context): Uri? {
    val picturesDir = File(
        context.getExternalFilesDir(Environment.DIRECTORY_PICTURES),
        "portfolio"
    )
    if (!picturesDir.exists() && !picturesDir.mkdirs()) {
        return null
    }

    val imageFile = File(picturesDir, "portfolio_${System.currentTimeMillis()}.jpg")
    return FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        imageFile
    )
}

@Composable
fun PortfolioCard(item: PortfolioItem, onDelete: () -> Unit) {
    var showDialog by remember { mutableStateOf(false) }
    val dateStr = remember(item.timestamp) {
        SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(item.timestamp))
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Remove from Portfolio?") },
            confirmButton = {
                TextButton(onClick = { onDelete(); showDialog = false }) { Text("Remove", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { showDialog = false }) { Text("Cancel") } }
        )
    }

    Card(modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(3.dp)) {
        Column {
            AsyncImage(
                model = item.imagePath,
                contentDescription = item.title,
                modifier = Modifier.fillMaxWidth().height(200.dp),
                contentScale = ContentScale.Crop
            )
            Row(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(item.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    Text(dateStr, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                }
                IconButton(onClick = { showDialog = true }) {
                    Icon(Icons.Default.Delete, contentDescription = "Remove", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

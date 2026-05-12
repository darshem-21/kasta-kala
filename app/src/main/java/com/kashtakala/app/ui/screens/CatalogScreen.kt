package com.kashtakala.app.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.kashtakala.app.data.DesignUploadState
import com.kashtakala.app.data.FurnitureDesign
import com.kashtakala.app.data.KashtaKalaViewModel
import com.kashtakala.app.data.PortfolioItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogScreen(
    viewModel: KashtaKalaViewModel = viewModel(),
    navController: NavController
) {
    val allDesigns by viewModel.designs.collectAsStateWithLifecycle()
    val portfolio by viewModel.portfolio.collectAsStateWithLifecycle()
    val uploadState by viewModel.designUploadState.collectAsStateWithLifecycle()

    var selectedCategory by remember { mutableStateOf("All") }
    val categories = listOf("All", "Sofa", "Bed", "Table", "Cabinet", "Chair")

    // Portfolio category filter for the saved portfolio section
    var selectedPortfolioCategory by remember { mutableStateOf("All") }
    val portfolioCategories = listOf("All", "Sofa", "Bed", "Table")

    // Add Design dialog state
    var showAddDesignDialog by remember { mutableStateOf(false) }

    // Handle upload success/error
    LaunchedEffect(uploadState) {
        when (uploadState) {
            is DesignUploadState.Success -> {
                showAddDesignDialog = false
                viewModel.resetDesignUploadState()
            }
            else -> {}
        }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDesignDialog = true },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Design", tint = Color.White)
            }
        }
    ) { scaffoldPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(scaffoldPadding)) {
            TopAppBar(
                title = { Text("Design Catalog", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White
                )
            )

            // ── Design Category Tabs ──────────────────────────────────────────
            ScrollableTabRow(
                selectedTabIndex = categories.indexOf(selectedCategory).coerceAtLeast(0),
                edgePadding = 8.dp,
                divider = {}
            ) {
                categories.forEach { category ->
                    Tab(
                        selected = selectedCategory == category,
                        onClick = { selectedCategory = category },
                        text = { Text(category) }
                    )
                }
            }

            if (allDesigns.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Loading designs from cloud...", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                    }
                }
            } else {
                val filtered = if (selectedCategory == "All") allDesigns
                               else allDesigns.filter { it.category == selectedCategory }

                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // ── Saved Portfolio Section (horizontal carousel at top) ──────
                    if (portfolio.isNotEmpty()) {
                        item(span = { GridItemSpan(2) }) {
                            SavedPortfolioSection(
                                portfolio = portfolio,
                                selectedCategory = selectedPortfolioCategory,
                                categories = portfolioCategories,
                                onCategoryChange = { selectedPortfolioCategory = it },
                                onItemClick = { item ->
                                    navController.navigate("portfolio_detail/${item.id}")
                                }
                            )
                        }
                    }

                    // ── Design Cards Grid ─────────────────────────────────────────
                    items(filtered, key = { it.id }) { design ->
                        DesignCard(
                            design = design,
                            onFavouriteClick = { viewModel.toggleFavourite(design) },
                            onClick = { navController.navigate("design_detail/${design.id}") }
                        )
                    }
                }
            }
        }
    }

    // ── Add Design Dialog ─────────────────────────────────────────────────
    if (showAddDesignDialog) {
        AddDesignDialog(
            uploadState = uploadState,
            onDismiss = {
                showAddDesignDialog = false
                viewModel.resetDesignUploadState()
            },
            onSubmit = { name, category, imageUri, height, breadth, width, style, maker, contact, price ->
                viewModel.addDesign(
                    name = name,
                    category = category,
                    imageUri = imageUri,
                    height = height,
                    breadth = breadth,
                    width = width,
                    designStyle = style,
                    makerName = maker,
                    makerContact = contact,
                    price = price
                )
            }
        )
    }
}

// ── Add Design Full-screen Dialog ────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddDesignDialog(
    uploadState: DesignUploadState,
    onDismiss: () -> Unit,
    onSubmit: (name: String, category: String, imageUri: String, height: String, breadth: String, width: String, style: String, maker: String, contact: String, price: Int) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Sofa") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var height by remember { mutableStateOf("") }
    var breadth by remember { mutableStateOf("") }
    var width by remember { mutableStateOf("") }
    var designStyle by remember { mutableStateOf("") }
    var makerName by remember { mutableStateOf("") }
    var makerContact by remember { mutableStateOf("") }
    var priceText by remember { mutableStateOf("") }
    var expandedCategory by remember { mutableStateOf(false) }

    val categories = listOf("Sofa", "Bed", "Table", "Cabinet", "Chair")
    val isUploading = uploadState is DesignUploadState.Uploading

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) imageUri = uri
    }

    val isFormValid = name.isNotBlank() && imageUri != null && height.isNotBlank() &&
                      breadth.isNotBlank() && width.isNotBlank() && makerName.isNotBlank() &&
                      priceText.toIntOrNull() != null

    AlertDialog(
        onDismissRequest = { if (!isUploading) onDismiss() },
        modifier = Modifier.fillMaxWidth()
    ) {
        Card(
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "Add New Design",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = { if (!isUploading) onDismiss() }) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Image picker
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .clickable { if (!isUploading) galleryLauncher.launch("image/*") },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    if (imageUri != null) {
                        AsyncImage(
                            model = imageUri,
                            contentDescription = "Design photo",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    Icons.Default.AddPhotoAlternate,
                                    contentDescription = null,
                                    modifier = Modifier.size(48.dp),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Tap to add photo", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Design Name
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Design Name *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isUploading
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Category dropdown
                ExposedDropdownMenuBox(
                    expanded = expandedCategory,
                    onExpandedChange = { if (!isUploading) expandedCategory = it }
                ) {
                    OutlinedTextField(
                        value = category,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Category *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedCategory) },
                        modifier = Modifier.fillMaxWidth().menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = expandedCategory,
                        onDismissRequest = { expandedCategory = false }
                    ) {
                        categories.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat) },
                                onClick = {
                                    category = cat
                                    expandedCategory = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Design Style
                OutlinedTextField(
                    value = designStyle,
                    onValueChange = { designStyle = it },
                    label = { Text("Design Style / Description") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    maxLines = 3,
                    enabled = !isUploading
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Dimensions row
                Text("Dimensions *", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = height,
                        onValueChange = { height = it },
                        label = { Text("Height") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("3ft") },
                        enabled = !isUploading
                    )
                    OutlinedTextField(
                        value = breadth,
                        onValueChange = { breadth = it },
                        label = { Text("Breadth") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("5ft") },
                        enabled = !isUploading
                    )
                    OutlinedTextField(
                        value = width,
                        onValueChange = { width = it },
                        label = { Text("Width") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("2ft") },
                        enabled = !isUploading
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Maker info
                Text("Maker Information *", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = makerName,
                    onValueChange = { makerName = it },
                    label = { Text("Maker Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isUploading
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = makerContact,
                    onValueChange = { makerContact = it },
                    label = { Text("Contact Number") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    enabled = !isUploading
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Price
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it },
                    label = { Text("Price (₹) *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    prefix = { Text("₹ ") },
                    enabled = !isUploading
                )

                // Error message
                if (uploadState is DesignUploadState.Error) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            (uploadState as DesignUploadState.Error).message,
                            modifier = Modifier.padding(12.dp),
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Submit button
                Button(
                    onClick = {
                        val price = priceText.toIntOrNull() ?: 0
                        onSubmit(
                            name, category, imageUri.toString(),
                            height, breadth, width,
                            designStyle.ifBlank { "Custom design" },
                            makerName, makerContact, price
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    enabled = isFormValid && !isUploading,
                    shape = RoundedCornerShape(14.dp)
                ) {
                    if (isUploading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Uploading to Cloud...")
                    } else {
                        Icon(Icons.Default.CloudUpload, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Add Design", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// ── Saved Portfolio Horizontal Section ───────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SavedPortfolioSection(
    portfolio: List<PortfolioItem>,
    selectedCategory: String,
    categories: List<String>,
    onCategoryChange: (String) -> Unit,
    onItemClick: (PortfolioItem) -> Unit
) {
    val filteredPortfolio = if (selectedCategory == "All") {
        portfolio
    } else {
        portfolio.filter { item ->
            item.title.contains(selectedCategory, ignoreCase = true)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
    ) {
        // Section header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.PhotoLibrary,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                "Saved Portfolio",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                "${filteredPortfolio.size} items",
                style = MaterialTheme.typography.labelMedium,
                color = Color.Gray
            )
        }

        // Portfolio category filter chips
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(bottom = 10.dp)
        ) {
            items(categories) { category ->
                FilterChip(
                    selected = selectedCategory == category,
                    onClick = { onCategoryChange(category) },
                    label = {
                        Text(
                            category,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (selectedCategory == category) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    leadingIcon = if (selectedCategory == category) {
                        { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    } else null,
                    shape = RoundedCornerShape(20.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            }
        }

        // Portfolio items horizontal scroll
        if (filteredPortfolio.isEmpty()) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "No ${if (selectedCategory == "All") "" else "$selectedCategory "}portfolio items yet",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray
                    )
                }
            }
        } else {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                items(filteredPortfolio, key = { it.id }) { item ->
                    PortfolioMiniCard(
                        item = item,
                        onClick = { onItemClick(item) }
                    )
                }
            }
        }

        // Divider before designs grid
        Divider(
            modifier = Modifier.padding(bottom = 8.dp),
            color = MaterialTheme.colorScheme.outlineVariant
        )
    }
}

// ── Small Portfolio Card for horizontal scroll ──────────────────────────────
@Composable
private fun PortfolioMiniCard(
    item: PortfolioItem,
    onClick: () -> Unit
) {
    Card(
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .width(150.dp)
            .clickable { onClick() }
    ) {
        Column {
            Box(modifier = Modifier.height(110.dp)) {
                AsyncImage(
                    model = item.imagePath,
                    contentDescription = item.title,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp)),
                    contentScale = ContentScale.Crop
                )
            }
            Column(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
            ) {
                Text(
                    item.title,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!item.description.isNullOrBlank()) {
                    Text(
                        item.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

// ── Design Card ─────────────────────────────────────────────────────────────
@Composable
fun DesignCard(
    design: FurnitureDesign,
    onFavouriteClick: () -> Unit,
    onClick: () -> Unit
) {
    Card(
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Column {
            Box {
                AsyncImage(
                    model = design.imageUrl,
                    contentDescription = design.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp),
                    contentScale = ContentScale.Crop
                )
                IconButton(
                    onClick = onFavouriteClick,
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Icon(
                        imageVector = if (design.isFavourite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Favourite",
                        tint = if (design.isFavourite) Color(0xFFE53935) else Color.White
                    )
                }
            }
            Column(modifier = Modifier.padding(10.dp)) {
                Text(design.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1)
                Text(design.category, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(design.suggestedDimensions, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    Text(
                        "₹${design.price}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2E7D32)
                    )
                }
            }
        }
    }
}

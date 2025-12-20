package com.eya.smartshop.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.eya.smartshop.data.local.Product
import com.eya.smartshop.viewmodel.ProductUiState
import com.eya.smartshop.viewmodel.ProductViewModel
import com.google.firebase.auth.FirebaseAuth

/**
 * Écran principal affichant la liste des produits.
 * Utilise Jetpack Compose avec Material 3.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductListScreen(
    viewModel: ProductViewModel,
    onAddProduct: () -> Unit,
    onEditProduct: (Long) -> Unit,
    onNavigateToStats: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val productCount by viewModel.productCount.collectAsState()
    
    // État de la recherche
    var searchQuery by remember { mutableStateOf("") }
    var isSearchVisible by remember { mutableStateOf(false) }

    // Charger les produits depuis l'API si la liste est vide
    LaunchedEffect(Unit) {
        if (productCount == 0) {
            viewModel.loadProductsFromApi()
        }
    }

    Scaffold(
        topBar = {
            if (isSearchVisible) {
                // Barre de recherche simple
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.primary
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        placeholder = { Text("Rechercher un produit...", color = Color.Gray) },
                        leadingIcon = {
                            IconButton(onClick = { 
                                isSearchVisible = false
                                searchQuery = ""
                            }) {
                                Icon(
                                    Icons.Default.ArrowBack, 
                                    contentDescription = "Retour",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(
                                        Icons.Default.Clear, 
                                        contentDescription = "Effacer",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = Color.LightGray
                        )
                    )
                }
            } else {
                // Barre d'app normale
                TopAppBar(
                    title = { 
                        Text(
                            "SmartShop - Inventaire",
                            fontWeight = FontWeight.Bold
                        ) 
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        titleContentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    actions = {
                        // Bouton Recherche
                        IconButton(onClick = { isSearchVisible = true }) {
                            Icon(
                                Icons.Default.Search,
                                contentDescription = "Rechercher",
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                        // Bouton Statistiques
                        IconButton(onClick = onNavigateToStats) {
                            Icon(
                                Icons.Default.BarChart,
                                contentDescription = "Statistiques",
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                        // Bouton Nettoyer et Recharger
                        IconButton(onClick = { viewModel.clearAndReloadDatabase() }) {
                            Icon(
                                Icons.Default.DeleteSweep,
                                contentDescription = "Nettoyer et recharger",
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                        // Bouton Déconnexion
                        IconButton(onClick = { FirebaseAuth.getInstance().signOut() }) {
                            Icon(
                                Icons.Default.Logout,
                                contentDescription = "Déconnexion",
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                )
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddProduct,
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = "Ajouter un produit"
                )
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (val state = uiState) {
                is ProductUiState.Loading -> {
                    // Indicateur de chargement
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                is ProductUiState.Error -> {
                    // Message d'erreur
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Default.Error,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = state.message,
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { viewModel.loadProductsFromApi() }) {
                            Text("Réessayer")
                        }
                    }
                }
                is ProductUiState.Success -> {
                    // Filtrer les produits selon la recherche
                    val filteredProducts = if (searchQuery.isBlank()) {
                        state.products
                    } else {
                        state.products.filter { product ->
                            product.name.contains(searchQuery, ignoreCase = true)
                        }
                    }
                    
                    if (state.products.isEmpty()) {
                        // Liste vide
                        Column(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                Icons.Default.Inventory,
                                contentDescription = null,
                                tint = Color.Gray,
                                modifier = Modifier.size(64.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Aucun produit dans l'inventaire",
                                color = Color.Gray
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Appuyez sur + pour ajouter un produit",
                                color = Color.Gray
                            )
                        }
                    } else if (filteredProducts.isEmpty()) {
                        // Aucun résultat de recherche
                        Column(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                Icons.Default.SearchOff,
                                contentDescription = null,
                                tint = Color.Gray,
                                modifier = Modifier.size(64.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Aucun produit trouvé pour \"$searchQuery\"",
                                color = Color.Gray
                            )
                        }
                    } else {
                        // Liste des produits avec scroll
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Afficher le nombre de résultats si recherche active
                            if (searchQuery.isNotBlank()) {
                                item {
                                    Text(
                                        text = "${filteredProducts.size} résultat(s) pour \"$searchQuery\"",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.Gray,
                                        modifier = Modifier.padding(bottom = 8.dp)
                                    )
                                }
                            }
                            
                            items(
                                items = filteredProducts,
                                key = { it.id }
                            ) { product ->
                                ProductCard(
                                    product = product,
                                    onEdit = { onEditProduct(product.id) },
                                    onDelete = { viewModel.deleteProduct(product) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Carte affichant les détails d'un produit.
 */
@Composable
fun ProductCard(
    product: Product,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var showDeleteDialog by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onEdit() },
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Image du produit
            AsyncImage(
                model = product.imageUrl.ifEmpty { null },
                contentDescription = product.name,
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.LightGray.copy(alpha = 0.3f)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(16.dp))

            // Informations du produit
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Prix
                    Text(
                        text = String.format("%.2f €", product.price),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                    
                    Spacer(modifier = Modifier.width(16.dp))
                    
                    // Quantité avec badge
                    Box(
                        modifier = Modifier
                            .background(
                                color = if (product.quantity > 10) 
                                    Color(0xFF4CAF50).copy(alpha = 0.2f)
                                else 
                                    Color(0xFFFF9800).copy(alpha = 0.2f),
                                shape = RoundedCornerShape(8.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Qté: ${product.quantity}",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (product.quantity > 10) 
                                Color(0xFF4CAF50)
                            else 
                                Color(0xFFFF9800),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(4.dp))
                
                // Valeur totale
                Text(
                    text = "Valeur: ${String.format("%.2f €", product.price * product.quantity)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }

            // Bouton supprimer
            IconButton(
                onClick = { showDeleteDialog = true }
            ) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Supprimer",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }

    // Dialog de confirmation de suppression
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Confirmer la suppression") },
            text = { 
                Text("Voulez-vous vraiment supprimer \"${product.name}\" ?") 
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDelete()
                        showDeleteDialog = false
                    }
                ) {
                    Text("Supprimer", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Annuler")
                }
            }
        )
    }
}

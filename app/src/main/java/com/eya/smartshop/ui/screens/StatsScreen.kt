package com.eya.smartshop.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.eya.smartshop.data.local.Product
import com.eya.smartshop.viewmodel.ProductViewModel

/**
 * Écran des statistiques affichant:
 * - Nombre total de produits
 * - Valeur totale du stock
 * - Graphique en barres des produits par valeur
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(
    viewModel: ProductViewModel,
    onNavigateBack: () -> Unit
) {
    val productCount by viewModel.productCount.collectAsState()
    val totalStockValue by viewModel.totalStockValue.collectAsState()
    val products by viewModel.products.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Statistiques",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "Retour"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Carte: Nombre de produits
            StatCard(
                title = "Nombre de produits",
                value = productCount.toString(),
                icon = Icons.Default.Inventory,
                backgroundColor = Color(0xFF2196F3)
            )

            // Carte: Valeur totale du stock
            StatCard(
                title = "Valeur totale du stock",
                value = String.format("%.2f €", totalStockValue),
                icon = Icons.Default.Euro,
                backgroundColor = Color(0xFF4CAF50)
            )

            // Carte: Valeur moyenne par produit
            val averageValue = if (productCount > 0) totalStockValue / productCount else 0.0
            StatCard(
                title = "Valeur moyenne par produit",
                value = String.format("%.2f €", averageValue),
                icon = Icons.Default.TrendingUp,
                backgroundColor = Color(0xFFFF9800)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Titre du graphique
            Text(
                text = "Top 10 produits par valeur",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            // Graphique en barres
            if (products.isNotEmpty()) {
                BarChart(
                    products = products
                        .sortedByDescending { it.price * it.quantity }
                        .take(10)
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Aucune donnée disponible",
                        color = Color.Gray
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Titre du graphique circulaire
            Text(
                text = "Répartition par catégorie de prix",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            // Graphique circulaire (camembert)
            if (products.isNotEmpty()) {
                PieChart(products = products)
            }
        }
    }
}

/**
 * Carte de statistique avec icône et valeur.
 */
@Composable
fun StatCard(
    title: String,
    value: String,
    icon: ImageVector,
    backgroundColor: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icône avec fond coloré
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(
                        color = backgroundColor.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = backgroundColor,
                    modifier = Modifier.size(32.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

/**
 * Graphique en barres horizontales affichant les produits par valeur.
 */
@Composable
fun BarChart(products: List<Product>) {
    val maxValue = products.maxOfOrNull { it.price * it.quantity } ?: 1.0
    val colors = listOf(
        Color(0xFF2196F3),
        Color(0xFF4CAF50),
        Color(0xFFFF9800),
        Color(0xFFE91E63),
        Color(0xFF9C27B0),
        Color(0xFF00BCD4),
        Color(0xFFFF5722),
        Color(0xFF795548),
        Color(0xFF607D8B),
        Color(0xFF3F51B5)
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            products.forEachIndexed { index, product ->
                val value = product.price * product.quantity
                val ratio = (value / maxValue).toFloat()
                val color = colors[index % colors.size]

                Column {
                    // Nom du produit (tronqué)
                    Text(
                        text = product.name.take(30) + if (product.name.length > 30) "..." else "",
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Barre
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(24.dp)
                        ) {
                            // Fond
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        color = Color.LightGray.copy(alpha = 0.3f),
                                        shape = RoundedCornerShape(4.dp)
                                    )
                            )
                            // Barre de valeur
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(ratio)
                                    .background(
                                        color = color,
                                        shape = RoundedCornerShape(4.dp)
                                    )
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        // Valeur
                        Text(
                            text = String.format("%.0f €", value),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.width(60.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Graphique circulaire (camembert) pour la répartition par catégorie de prix.
 */
@Composable
fun PieChart(products: List<Product>) {
    // Catégoriser les produits par tranche de prix
    val lowPrice = products.count { it.price < 20 }
    val midPrice = products.count { it.price in 20.0..100.0 }
    val highPrice = products.count { it.price > 100 }
    val total = products.size.toFloat()

    val data = listOf(
        PieData("< 20 €", lowPrice, Color(0xFF4CAF50)),
        PieData("20 - 100 €", midPrice, Color(0xFFFF9800)),
        PieData("> 100 €", highPrice, Color(0xFFE91E63))
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Graphique circulaire
            Canvas(
                modifier = Modifier.size(150.dp)
            ) {
                var startAngle = -90f
                data.forEach { pieData ->
                    if (pieData.count > 0 && total > 0) {
                        val sweepAngle = (pieData.count / total) * 360f
                        drawArc(
                            color = pieData.color,
                            startAngle = startAngle,
                            sweepAngle = sweepAngle,
                            useCenter = true,
                            size = Size(size.width, size.height)
                        )
                        startAngle += sweepAngle
                    }
                }
            }

            Spacer(modifier = Modifier.width(24.dp))

            // Légende
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                data.forEach { pieData ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .background(pieData.color, RoundedCornerShape(4.dp))
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = pieData.label,
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                text = "${pieData.count} produits",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = pieData.color
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Données pour un segment du graphique circulaire.
 */
data class PieData(
    val label: String,
    val count: Int,
    val color: Color
)

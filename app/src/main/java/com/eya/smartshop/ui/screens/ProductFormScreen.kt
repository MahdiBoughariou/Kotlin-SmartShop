package com.eya.smartshop.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.eya.smartshop.viewmodel.FormState
import com.eya.smartshop.viewmodel.ProductViewModel

/**
 * Écran de formulaire pour ajouter ou modifier un produit.
 * Implémente la validation des champs selon les règles métier.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductFormScreen(
    viewModel: ProductViewModel,
    productId: Long? = null,
    onNavigateBack: () -> Unit
) {
    val currentProduct by viewModel.currentProduct.collectAsState()
    val formState by viewModel.formState.collectAsState()

    val isEditMode = productId != null && productId > 0

    // États des champs du formulaire
    var name by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("") }
    var imageUrl by remember { mutableStateOf("") }
    var firestoreId by remember { mutableStateOf("") }

    // Charger le produit si en mode édition
    LaunchedEffect(productId) {
        if (isEditMode) {
            viewModel.loadProductForEdit(productId!!)
        } else {
            viewModel.clearCurrentProduct()
        }
    }

    // Remplir les champs avec les données du produit
    LaunchedEffect(currentProduct) {
        currentProduct?.let { product ->
            name = product.name
            price = product.price.toString()
            quantity = product.quantity.toString()
            imageUrl = product.imageUrl
            firestoreId = product.firestoreId
        }
    }

    // Gérer le succès de la sauvegarde
    LaunchedEffect(formState) {
        if (formState is FormState.Success) {
            viewModel.resetFormState()
            onNavigateBack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isEditMode) "Modifier le produit" else "Nouveau produit",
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
            // Aperçu de l'image
            if (imageUrl.isNotBlank()) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    AsyncImage(
                        model = imageUrl,
                        contentDescription = "Aperçu du produit",
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(16.dp)),
                        contentScale = ContentScale.Fit
                    )
                }
            }

            // Champ Nom
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nom du produit *") },
                placeholder = { Text("Ex: Smartphone Samsung") },
                leadingIcon = {
                    Icon(Icons.Default.Label, contentDescription = null)
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
            )

            // Champ Prix
            OutlinedTextField(
                value = price,
                onValueChange = { newValue ->
                    // Accepter uniquement les nombres et le point décimal
                    if (newValue.isEmpty() || newValue.matches(Regex("^\\d*\\.?\\d*$"))) {
                        price = newValue
                    }
                },
                label = { Text("Prix (€) *") },
                placeholder = { Text("Ex: 299.99") },
                leadingIcon = {
                    Icon(Icons.Default.Euro, contentDescription = null)
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Next
                ),
                supportingText = {
                    Text("Le prix doit être supérieur à 0")
                }
            )

            // Champ Quantité
            OutlinedTextField(
                value = quantity,
                onValueChange = { newValue ->
                    // Accepter uniquement les nombres entiers
                    if (newValue.isEmpty() || newValue.matches(Regex("^\\d*$"))) {
                        quantity = newValue
                    }
                },
                label = { Text("Quantité en stock *") },
                placeholder = { Text("Ex: 10") },
                leadingIcon = {
                    Icon(Icons.Default.Inventory2, contentDescription = null)
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Next
                ),
                supportingText = {
                    Text("La quantité doit être supérieure ou égale à 0")
                }
            )

            // Champ URL Image
            OutlinedTextField(
                value = imageUrl,
                onValueChange = { imageUrl = it },
                label = { Text("URL de l'image (optionnel)") },
                placeholder = { Text("https://...") },
                leadingIcon = {
                    Icon(Icons.Default.Image, contentDescription = null)
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Uri,
                    imeAction = ImeAction.Done
                )
            )

            // Message d'erreur
            if (formState is FormState.Error) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Error,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = (formState as FormState.Error).message,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Bouton de sauvegarde
            Button(
                onClick = {
                    if (isEditMode) {
                        viewModel.updateProduct(
                            productId = productId!!,
                            name = name,
                            priceStr = price,
                            quantityStr = quantity,
                            imageUrl = imageUrl,
                            firestoreId = firestoreId
                        )
                    } else {
                        viewModel.addProduct(
                            name = name,
                            priceStr = price,
                            quantityStr = quantity,
                            imageUrl = imageUrl
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                enabled = formState !is FormState.Loading
            ) {
                if (formState is FormState.Loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Icon(
                        if (isEditMode) Icons.Default.Save else Icons.Default.Add,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isEditMode) "Enregistrer les modifications" else "Ajouter le produit",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

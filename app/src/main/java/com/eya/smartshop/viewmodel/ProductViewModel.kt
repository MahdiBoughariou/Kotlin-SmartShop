package com.eya.smartshop.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.eya.smartshop.data.local.AppDatabase
import com.eya.smartshop.data.local.Product
import com.eya.smartshop.data.remote.RetrofitClient
import com.eya.smartshop.data.repository.ProductRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * États possibles de l'UI pour la liste des produits.
 */
sealed class ProductUiState {
    object Loading : ProductUiState()
    data class Success(val products: List<Product>) : ProductUiState()
    data class Error(val message: String) : ProductUiState()
}

/**
 * États pour le formulaire de produit.
 */
sealed class FormState {
    object Idle : FormState()
    object Loading : FormState()
    object Success : FormState()
    data class Error(val message: String) : FormState()
}

/**
 * ViewModel principal pour la gestion des produits.
 * Respecte le pattern MVVM avec séparation des responsabilités.
 */
class ProductViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ProductRepository

    // État de l'UI pour la liste des produits
    private val _uiState = MutableStateFlow<ProductUiState>(ProductUiState.Loading)
    val uiState: StateFlow<ProductUiState> = _uiState.asStateFlow()

    // État du formulaire
    private val _formState = MutableStateFlow<FormState>(FormState.Idle)
    val formState: StateFlow<FormState> = _formState.asStateFlow()

    // Produit en cours d'édition
    private val _currentProduct = MutableStateFlow<Product?>(null)
    val currentProduct: StateFlow<Product?> = _currentProduct.asStateFlow()

    // Statistiques
    val productCount: StateFlow<Int>
    val totalStockValue: StateFlow<Double>

    // Liste des produits pour les graphiques
    private val _products = MutableStateFlow<List<Product>>(emptyList())
    val products: StateFlow<List<Product>> = _products.asStateFlow()

    init {
        // Initialisation du Repository
        val database = AppDatabase.getDatabase(application)
        val productDao = database.productDao()
        val apiService = RetrofitClient.fakeStoreApi
        val firestore = FirebaseFirestore.getInstance()

        repository = ProductRepository(productDao, apiService, firestore)

        // Observation des données depuis Room (SSOT)
        productCount = repository.productCount.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            0
        )

        totalStockValue = repository.totalStockValue.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            0.0
        )

        // Observer les produits
        viewModelScope.launch {
            repository.allProducts.collect { productList ->
                _products.value = productList
                _uiState.value = ProductUiState.Success(productList)
            }
        }

        // Note: Listener Firestore désactivé pour éviter les duplications
        // Les données sont synchronisées vers Firestore mais pas en temps réel depuis Firestore
        // repository.startFirestoreListener()
    }

    /**
     * Charge les produits depuis l'API FakeStore.
     * Appelé uniquement si la base de données est vide.
     */
    fun loadProductsFromApi() {
        viewModelScope.launch {
            _uiState.value = ProductUiState.Loading
            
            val result = repository.fetchAndSaveProductsFromApi()
            
            result.onFailure { error ->
                _uiState.value = ProductUiState.Error(
                    error.message ?: "Erreur lors du chargement des produits"
                )
            }
            // En cas de succès, le Flow mettra à jour automatiquement l'UI
        }
    }

    /**
     * Charge un produit pour l'édition.
     */
    fun loadProductForEdit(productId: Long) {
        viewModelScope.launch {
            val product = repository.getProductById(productId)
            _currentProduct.value = product
        }
    }

    /**
     * Réinitialise le produit courant (pour l'ajout).
     */
    fun clearCurrentProduct() {
        _currentProduct.value = null
    }

    /**
     * Ajoute un nouveau produit avec validation.
     */
    fun addProduct(name: String, priceStr: String, quantityStr: String, imageUrl: String = "") {
        viewModelScope.launch {
            _formState.value = FormState.Loading

            // Validation
            val validationResult = validateProductInput(name, priceStr, quantityStr)
            if (validationResult != null) {
                _formState.value = FormState.Error(validationResult)
                return@launch
            }

            val price = priceStr.toDouble()
            val quantity = quantityStr.toInt()

            try {
                val product = Product(
                    name = name.trim(),
                    price = price,
                    quantity = quantity,
                    imageUrl = imageUrl.trim()
                )
                repository.addProduct(product)
                _formState.value = FormState.Success
            } catch (e: Exception) {
                _formState.value = FormState.Error(e.message ?: "Erreur lors de l'ajout")
            }
        }
    }

    /**
     * Met à jour un produit existant avec validation.
     */
    fun updateProduct(
        productId: Long,
        name: String,
        priceStr: String,
        quantityStr: String,
        imageUrl: String,
        firestoreId: String
    ) {
        viewModelScope.launch {
            _formState.value = FormState.Loading

            // Validation
            val validationResult = validateProductInput(name, priceStr, quantityStr)
            if (validationResult != null) {
                _formState.value = FormState.Error(validationResult)
                return@launch
            }

            val price = priceStr.toDouble()
            val quantity = quantityStr.toInt()

            try {
                val product = Product(
                    id = productId,
                    name = name.trim(),
                    price = price,
                    quantity = quantity,
                    imageUrl = imageUrl.trim(),
                    firestoreId = firestoreId
                )
                repository.updateProduct(product)
                _formState.value = FormState.Success
            } catch (e: Exception) {
                _formState.value = FormState.Error(e.message ?: "Erreur lors de la mise à jour")
            }
        }
    }

    /**
     * Supprime un produit.
     */
    fun deleteProduct(product: Product) {
        viewModelScope.launch {
            try {
                repository.deleteProduct(product)
            } catch (e: Exception) {
                _uiState.value = ProductUiState.Error(
                    e.message ?: "Erreur lors de la suppression"
                )
            }
        }
    }

    /**
     * Valide les entrées du formulaire.
     * @return Message d'erreur ou null si valide
     */
    private fun validateProductInput(name: String, priceStr: String, quantityStr: String): String? {
        if (name.isBlank()) {
            return "Le nom du produit est requis"
        }

        val price = priceStr.toDoubleOrNull()
        if (price == null || price <= 0) {
            return "Le prix doit être supérieur à 0"
        }

        val quantity = quantityStr.toIntOrNull()
        if (quantity == null || quantity < 0) {
            return "La quantité doit être supérieure ou égale à 0"
        }

        return null
    }

    /**
     * Réinitialise l'état du formulaire.
     */
    fun resetFormState() {
        _formState.value = FormState.Idle
    }

    /**
     * Vide la base de données locale et recharge depuis l'API.
     */
    fun clearAndReloadDatabase() {
        viewModelScope.launch {
            _uiState.value = ProductUiState.Loading
            try {
                repository.clearAllProducts()
                repository.fetchAndSaveProductsFromApi()
            } catch (e: Exception) {
                _uiState.value = ProductUiState.Error(
                    e.message ?: "Erreur lors du nettoyage"
                )
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        repository.stopFirestoreListener()
    }
}

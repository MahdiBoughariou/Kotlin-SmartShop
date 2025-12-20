package com.eya.smartshop.data.repository

import android.util.Log
import com.eya.smartshop.data.local.Product
import com.eya.smartshop.data.local.ProductDao
import com.eya.smartshop.data.remote.FakeStoreApiService
import com.eya.smartshop.data.remote.FakeStoreProduct
import com.google.firebase.firestore.DocumentChange
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlin.random.Random

/**
 * Repository gérant la logique de données pour les produits.
 * Implémente le pattern Repository avec:
 * - Room comme Single Source of Truth (SSOT)
 * - API FakeStore pour les données initiales
 * - Firestore pour la synchronisation cloud
 */
class ProductRepository(
    private val productDao: ProductDao,
    private val apiService: FakeStoreApiService,
    private val firestore: FirebaseFirestore
) {
    companion object {
        private const val TAG = "ProductRepository"
        private const val FIRESTORE_COLLECTION = "products"
    }

    private var firestoreListener: ListenerRegistration? = null
    private val repositoryScope = CoroutineScope(Dispatchers.IO)

    // ==================== FLOW DEPUIS ROOM (SSOT) ====================

    /**
     * Flux de tous les produits depuis Room.
     * L'UI observe ce flux pour les mises à jour réactives.
     */
    val allProducts: Flow<List<Product>> = productDao.getAllProducts()

    /**
     * Flux du nombre total de produits.
     */
    val productCount: Flow<Int> = productDao.getProductCount()

    /**
     * Flux de la valeur totale du stock.
     */
    val totalStockValue: Flow<Double> = productDao.getTotalStockValue()

    // ==================== OPERATIONS API FAKESTORE ====================

    /**
     * Récupère les produits depuis l'API FakeStore et les sauvegarde dans Room.
     * Génère une quantité aléatoire (1-50) pour chaque produit.
     * Ne charge que si la base de données est vide.
     * @return Result indiquant le succès ou l'échec
     */
    suspend fun fetchAndSaveProductsFromApi(): Result<Int> = withContext(Dispatchers.IO) {
        try {
            // Vérifier si la base contient déjà des produits
            val existingCount = productDao.getProductCountSync()
            if (existingCount > 0) {
                Log.d(TAG, "Base de données contient déjà $existingCount produits, skip API")
                return@withContext Result.success(0)
            }
            
            Log.d(TAG, "Récupération des produits depuis FakeStoreAPI...")
            val apiProducts = apiService.getProducts()
            
            val localProducts = apiProducts.map { apiProduct ->
                mapApiProductToLocal(apiProduct)
            }
            
            productDao.insertProducts(localProducts)
            Log.d(TAG, "${localProducts.size} produits sauvegardés dans Room")
            
            // Synchroniser vers Firestore en arrière-plan
            repositoryScope.launch {
                localProducts.forEach { product ->
                    syncProductToFirestore(product)
                }
            }
            
            Result.success(localProducts.size)
        } catch (e: Exception) {
            Log.e(TAG, "Erreur lors de la récupération API: ${e.message}", e)
            Result.failure(e)
        }
    }

    /**
     * Mappe un produit de l'API vers le modèle local.
     * Génère une quantité aléatoire entre 1 et 50.
     */
    private fun mapApiProductToLocal(apiProduct: FakeStoreProduct): Product {
        return Product(
            id = 0, // Auto-généré par Room
            name = apiProduct.title,
            price = apiProduct.price,
            quantity = Random.nextInt(1, 51), // Quantité aléatoire 1-50
            imageUrl = apiProduct.image,
            firestoreId = ""
        )
    }

    // ==================== OPERATIONS CRUD ROOM ====================

    /**
     * Supprime tous les produits de la base de données locale.
     */
    suspend fun clearAllProducts() = withContext(Dispatchers.IO) {
        productDao.deleteAllProducts()
        Log.d(TAG, "Base de données locale vidée")
    }

    /**
     * Récupère un produit par son ID.
     */
    suspend fun getProductById(id: Long): Product? = withContext(Dispatchers.IO) {
        productDao.getProductById(id)
    }

    /**
     * Ajoute un nouveau produit dans Room et Firestore.
     * @param product Le produit à ajouter
     * @return L'ID du produit inséré
     */
    suspend fun addProduct(product: Product): Long = withContext(Dispatchers.IO) {
        val insertedId = productDao.insertProduct(product)
        val insertedProduct = product.copy(id = insertedId)
        
        // Synchroniser vers Firestore en arrière-plan (non-bloquant)
        repositoryScope.launch {
            syncProductToFirestore(insertedProduct)
        }
        
        insertedId
    }

    /**
     * Met à jour un produit dans Room et Firestore.
     * @param product Le produit à mettre à jour
     */
    suspend fun updateProduct(product: Product) = withContext(Dispatchers.IO) {
        productDao.updateProduct(product)
        
        // Synchroniser vers Firestore en arrière-plan (non-bloquant)
        repositoryScope.launch {
            syncProductToFirestore(product)
        }
    }

    /**
     * Supprime un produit de Room et Firestore.
     * @param product Le produit à supprimer
     */
    suspend fun deleteProduct(product: Product) = withContext(Dispatchers.IO) {
        productDao.deleteProduct(product)
        
        // Supprimer de Firestore en arrière-plan (non-bloquant)
        if (product.firestoreId.isNotEmpty()) {
            repositoryScope.launch {
                try {
                    firestore.collection(FIRESTORE_COLLECTION)
                        .document(product.firestoreId)
                        .delete()
                        .await()
                    Log.d(TAG, "Produit supprimé de Firestore: ${product.firestoreId}")
                } catch (e: Exception) {
                    Log.e(TAG, "Erreur suppression Firestore: ${e.message}", e)
                }
            }
        }
    }

    // ==================== SYNCHRONISATION FIRESTORE ====================

    /**
     * Synchronise un produit vers Firestore.
     * Crée un nouveau document si firestoreId est vide, sinon met à jour.
     */
    private suspend fun syncProductToFirestore(product: Product) {
        try {
            val productMap = hashMapOf(
                "name" to product.name,
                "price" to product.price,
                "quantity" to product.quantity,
                "imageUrl" to product.imageUrl,
                "localId" to product.id
            )

            if (product.firestoreId.isEmpty()) {
                // Créer un nouveau document
                val docRef = firestore.collection(FIRESTORE_COLLECTION)
                    .add(productMap)
                    .await()
                
                // Mettre à jour le firestoreId dans Room
                val updatedProduct = product.copy(firestoreId = docRef.id)
                productDao.updateProduct(updatedProduct)
                Log.d(TAG, "Produit créé dans Firestore: ${docRef.id}")
            } else {
                // Mettre à jour le document existant
                firestore.collection(FIRESTORE_COLLECTION)
                    .document(product.firestoreId)
                    .set(productMap)
                    .await()
                Log.d(TAG, "Produit mis à jour dans Firestore: ${product.firestoreId}")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Erreur synchronisation Firestore: ${e.message}", e)
        }
    }

    /**
     * Démarre l'écoute en temps réel des changements Firestore.
     * Met à jour Room automatiquement lorsque Firestore change.
     */
    fun startFirestoreListener() {
        firestoreListener?.remove()
        
        firestoreListener = firestore.collection(FIRESTORE_COLLECTION)
            .addSnapshotListener { snapshots, error ->
                if (error != null) {
                    Log.e(TAG, "Erreur listener Firestore: ${error.message}", error)
                    return@addSnapshotListener
                }

                snapshots?.documentChanges?.forEach { change ->
                    val doc = change.document
                    val firestoreId = doc.id
                    
                    when (change.type) {
                        DocumentChange.Type.ADDED -> {
                            // Vérifier si le produit existe déjà (éviter duplication)
                            repositoryScope.launch {
                                try {
                                    val existingProduct = productDao.getProductByFirestoreId(firestoreId)
                                    
                                    // N'ajouter que si le produit n'existe pas déjà
                                    if (existingProduct == null) {
                                        val product = Product(
                                            id = 0,
                                            name = doc.getString("name") ?: "",
                                            price = doc.getDouble("price") ?: 0.0,
                                            quantity = (doc.getLong("quantity") ?: 0).toInt(),
                                            imageUrl = doc.getString("imageUrl") ?: "",
                                            firestoreId = firestoreId
                                        )
                                        productDao.insertProduct(product)
                                        Log.d(TAG, "Nouveau produit depuis Firestore: $firestoreId")
                                    }
                                } catch (e: Exception) {
                                    Log.e(TAG, "Erreur traitement Firestore ADDED: ${e.message}", e)
                                }
                            }
                        }
                        DocumentChange.Type.MODIFIED -> {
                            // Mise à jour depuis Firestore vers Room
                            repositoryScope.launch {
                                try {
                                    val existingProduct = productDao.getProductByFirestoreId(firestoreId)
                                    
                                    if (existingProduct != null) {
                                        val product = Product(
                                            id = existingProduct.id,
                                            name = doc.getString("name") ?: "",
                                            price = doc.getDouble("price") ?: 0.0,
                                            quantity = (doc.getLong("quantity") ?: 0).toInt(),
                                            imageUrl = doc.getString("imageUrl") ?: "",
                                            firestoreId = firestoreId
                                        )
                                        productDao.updateProduct(product)
                                        Log.d(TAG, "Produit mis à jour depuis Firestore: $firestoreId")
                                    }
                                } catch (e: Exception) {
                                    Log.e(TAG, "Erreur traitement Firestore MODIFIED: ${e.message}", e)
                                }
                            }
                        }
                        DocumentChange.Type.REMOVED -> {
                            // Suppression depuis Firestore
                            repositoryScope.launch {
                                try {
                                    val existingProduct = productDao.getProductByFirestoreId(firestoreId)
                                    existingProduct?.let {
                                        productDao.deleteProduct(it)
                                        Log.d(TAG, "Produit supprimé depuis Firestore: $firestoreId")
                                    }
                                } catch (e: Exception) {
                                    Log.e(TAG, "Erreur suppression Firestore: ${e.message}", e)
                                }
                            }
                        }
                    }
                }
            }
        
        Log.d(TAG, "Listener Firestore démarré")
    }

    /**
     * Arrête l'écoute Firestore.
     */
    fun stopFirestoreListener() {
        firestoreListener?.remove()
        firestoreListener = null
        Log.d(TAG, "Listener Firestore arrêté")
    }
}

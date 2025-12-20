package com.eya.smartshop.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

/**
 * DAO (Data Access Object) pour les opérations CRUD sur les produits.
 * Utilise Flow pour l'observation réactive des données.
 */
@Dao
interface ProductDao {

    /**
     * Récupère tous les produits triés par nom.
     * @return Flow de la liste des produits (réactif)
     */
    @Query("SELECT * FROM products ORDER BY name ASC")
    fun getAllProducts(): Flow<List<Product>>

    /**
     * Récupère un produit par son ID.
     * @param id ID du produit
     * @return Le produit ou null si non trouvé
     */
    @Query("SELECT * FROM products WHERE id = :id")
    suspend fun getProductById(id: Long): Product?

    /**
     * Récupère un produit par son ID Firestore.
     * @param firestoreId ID Firestore du produit
     * @return Le produit ou null si non trouvé
     */
    @Query("SELECT * FROM products WHERE firestoreId = :firestoreId")
    suspend fun getProductByFirestoreId(firestoreId: String): Product?

    /**
     * Insère un nouveau produit.
     * @param product Le produit à insérer
     * @return L'ID du produit inséré
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: Product): Long

    /**
     * Insère plusieurs produits.
     * @param products Liste des produits à insérer
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProducts(products: List<Product>)

    /**
     * Met à jour un produit existant.
     * @param product Le produit à mettre à jour
     */
    @Update
    suspend fun updateProduct(product: Product)

    /**
     * Supprime un produit.
     * @param product Le produit à supprimer
     */
    @Delete
    suspend fun deleteProduct(product: Product)

    /**
     * Supprime un produit par son ID.
     * @param id ID du produit à supprimer
     */
    @Query("DELETE FROM products WHERE id = :id")
    suspend fun deleteProductById(id: Long)

    /**
     * Compte le nombre total de produits.
     * @return Flow du nombre de produits
     */
    @Query("SELECT COUNT(*) FROM products")
    fun getProductCount(): Flow<Int>

    /**
     * Compte le nombre total de produits (version synchrone).
     * @return Nombre de produits
     */
    @Query("SELECT COUNT(*) FROM products")
    suspend fun getProductCountSync(): Int

    /**
     * Calcule la valeur totale du stock (somme de prix * quantité).
     * @return Flow de la valeur totale
     */
    @Query("SELECT COALESCE(SUM(price * quantity), 0) FROM products")
    fun getTotalStockValue(): Flow<Double>

    /**
     * Supprime tous les produits.
     */
    @Query("DELETE FROM products")
    suspend fun deleteAllProducts()
}

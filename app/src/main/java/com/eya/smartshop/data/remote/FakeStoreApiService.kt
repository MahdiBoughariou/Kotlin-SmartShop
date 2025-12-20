package com.eya.smartshop.data.remote

import retrofit2.http.GET

/**
 * Réponse de l'API FakeStore pour un produit.
 * Contient uniquement les champs nécessaires.
 */
data class FakeStoreProduct(
    val id: Int,
    val title: String,
    val price: Double,
    val image: String
)

/**
 * Service Retrofit pour l'API FakeStore.
 * URL de base: https://fakestoreapi.com/
 */
interface FakeStoreApiService {

    /**
     * Récupère tous les produits depuis l'API FakeStore.
     * @return Liste des produits de l'API
     */
    @GET("products")
    suspend fun getProducts(): List<FakeStoreProduct>
}

package com.eya.smartshop.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entité Product représentant un produit dans la base de données Room.
 * Sert de Single Source of Truth (SSOT) pour l'UI.
 */
@Entity(tableName = "products")
data class Product(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,           // Nom du produit (mappé depuis API 'title')
    val price: Double,          // Prix du produit (doit être > 0)
    val quantity: Int,          // Quantité en stock (doit être >= 0)
    val imageUrl: String = "",  // URL de l'image (mappé depuis API 'image')
    val firestoreId: String = "" // ID Firestore pour la synchronisation
)

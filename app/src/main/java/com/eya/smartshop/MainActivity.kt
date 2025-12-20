package com.eya.smartshop

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.eya.smartshop.auth.LoginScreen
import com.eya.smartshop.navigation.AppNavGraph
import com.eya.smartshop.ui.theme.SmartShopTheme
import com.google.firebase.auth.FirebaseAuth

/**
 * Activité principale de l'application SmartShop.
 * Gère la navigation entre l'authentification et l'application principale.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SmartShopTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    SmartShopApp()
                }
            }
        }
    }
}

/**
 * Composable principal gérant l'état d'authentification.
 */
@Composable
fun SmartShopApp() {
    val auth = remember { FirebaseAuth.getInstance() }
    // Initialiser directement avec l'état actuel de Firebase
    var isLoggedIn by remember { mutableStateOf(auth.currentUser != null) }

    // Écouter les changements d'état d'authentification
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            isLoggedIn = firebaseAuth.currentUser != null
        }
        auth.addAuthStateListener(listener)
        onDispose {
            auth.removeAuthStateListener(listener)
        }
    }

    if (isLoggedIn) {
        // Utilisateur connecté: afficher l'application principale
        val navController = rememberNavController()
        AppNavGraph(navController = navController)
    } else {
        // Utilisateur non connecté: afficher l'écran de connexion
        LoginScreen()
    }
}
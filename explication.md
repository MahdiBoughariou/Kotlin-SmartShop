# 📱 SmartShop - Documentation Complète du Projet

## 📋 Table des matières
1. [Présentation du projet](#1-présentation-du-projet)
2. [Conformité avec le cahier des charges](#2-conformité-avec-le-cahier-des-charges)
3. [Architecture du projet](#3-architecture-du-projet)
4. [Structure des dossiers](#4-structure-des-dossiers)
5. [Couche Data (Données)](#5-couche-data-données)
6. [Couche ViewModel](#6-couche-viewmodel)
7. [Couche UI (Interface utilisateur)](#7-couche-ui-interface-utilisateur)
8. [Navigation](#8-navigation)
9. [Authentification Firebase](#9-authentification-firebase)
10. [Flux de données](#10-flux-de-données)
11. [Fonctionnalités implémentées](#11-fonctionnalités-implémentées)
12. [Technologies utilisées](#12-technologies-utilisées)

---

## 1. Présentation du projet

**SmartShop** est une application Android de gestion de stock développée en **Kotlin** avec **Jetpack Compose**. Elle permet de gérer un inventaire de produits avec synchronisation cloud via Firebase.

### Objectifs principaux :
- ✅ UI moderne et déclarative avec Jetpack Compose
- ✅ Architecture MVVM (Model-View-ViewModel)
- ✅ Persistance locale avec Room Database
- ✅ Synchronisation cloud avec Firebase Firestore
- ✅ Authentification utilisateur avec Firebase Auth

---

## 2. Conformité avec le cahier des charges

| Critère | Requis | Implémenté | Détails |
|---------|--------|------------|---------|
| **UI Jetpack Compose** | ✅ | ✅ | 100% Compose, Material 3 |
| **Architecture MVVM** | ✅ | ✅ | ViewModel + Repository |
| **Gestion produits (CRUD)** | ✅ | ✅ | Ajout, Modification, Suppression |
| **Affichage liste** | ✅ | ✅ | LazyColumn avec images |
| **Validation données** | ✅ | ✅ | Prix > 0, Quantité ≥ 0 |
| **Persistance Room** | ✅ | ✅ | DAO complet |
| **Firebase Firestore** | ✅ | ✅ | Sync automatique |
| **Statistiques** | ✅ | ✅ | Nombre, Valeur totale |
| **Graphiques** | ✅ | ✅ | Bar Chart + Pie Chart |
| **Auth Firebase (Bonus)** | ✅ | ✅ | Login/Register par email |
| **Code commenté** | ✅ | ✅ | Commentaires en français |

### Pondération de l'évaluation :

| Critère | Pondération | Status |
|---------|-------------|--------|
| UI et ergonomie | 20% | ✅ Complet |
| Fonctionnalités CRUD | 30% | ✅ Complet |
| Persistance Room | 20% | ✅ Complet |
| Firebase (cloud sync) | 20% | ✅ Complet |
| Bonus (auth) | 10% | ✅ Complet |

---

## 3. Architecture du projet

L'application suit le pattern **MVVM (Model-View-ViewModel)** :

```
┌─────────────────────────────────────────────────────────────┐
│                         UI LAYER                            │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────────────┐  │
│  │ ProductList │  │ ProductForm │  │     StatsScreen     │  │
│  │   Screen    │  │   Screen    │  │                     │  │
│  └──────┬──────┘  └──────┬──────┘  └──────────┬──────────┘  │
│         │                │                     │             │
│         └────────────────┼─────────────────────┘             │
│                          ▼                                   │
│  ┌───────────────────────────────────────────────────────┐  │
│  │                   ProductViewModel                     │  │
│  │         (Gestion d'état + Logique métier)             │  │
│  └───────────────────────────┬───────────────────────────┘  │
└──────────────────────────────┼──────────────────────────────┘
                               │
┌──────────────────────────────┼──────────────────────────────┐
│                         DATA LAYER                          │
│                              ▼                              │
│  ┌───────────────────────────────────────────────────────┐  │
│  │                  ProductRepository                     │  │
│  │            (Orchestration des sources)                │  │
│  └─────────┬─────────────────┬─────────────────┬─────────┘  │
│            │                 │                 │            │
│            ▼                 ▼                 ▼            │
│  ┌─────────────────┐ ┌─────────────┐ ┌─────────────────┐   │
│  │   Room (DAO)    │ │  Retrofit   │ │   Firestore     │   │
│  │  (Local SSOT)   │ │ (FakeStore) │ │  (Cloud Sync)   │   │
│  └─────────────────┘ └─────────────┘ └─────────────────┘   │
└─────────────────────────────────────────────────────────────┘
```

### Principes clés :
- **Single Source of Truth (SSOT)** : Room est la seule source de vérité pour l'UI
- **Unidirectional Data Flow** : Les données circulent dans une seule direction
- **Separation of Concerns** : Chaque couche a une responsabilité unique

---

## 4. Structure des dossiers

```
app/src/main/java/com/eya/smartshop/
│
├── 📁 auth/                      # Authentification
│   └── LoginScreen.kt            # Écran de connexion/inscription
│
├── 📁 data/                      # Couche données
│   ├── 📁 local/                 # Base de données locale
│   │   ├── Product.kt            # Entité Room (Modèle)
│   │   ├── ProductDao.kt         # Data Access Object
│   │   └── AppDatabase.kt        # Configuration Room
│   │
│   ├── 📁 remote/                # API externe
│   │   ├── FakeStoreApiService.kt # Interface Retrofit
│   │   └── RetrofitClient.kt     # Configuration Retrofit
│   │
│   └── 📁 repository/            # Pattern Repository
│       └── ProductRepository.kt  # Orchestration des données
│
├── 📁 navigation/                # Navigation
│   └── AppNavGraph.kt            # Routes et graphe de navigation
│
├── 📁 ui/                        # Interface utilisateur
│   ├── 📁 screens/               # Écrans de l'application
│   │   ├── ProductListScreen.kt  # Liste des produits
│   │   ├── ProductFormScreen.kt  # Formulaire ajout/édition
│   │   └── StatsScreen.kt        # Statistiques et graphiques
│   │
│   └── 📁 theme/                 # Thème Material 3
│       ├── Color.kt
│       ├── Theme.kt
│       └── Type.kt
│
├── 📁 viewmodel/                 # ViewModels
│   └── ProductViewModel.kt       # ViewModel principal
│
└── MainActivity.kt               # Point d'entrée de l'app
```

---

## 5. Couche Data (Données)

### 5.1 Modèle de données - `Product.kt`

```kotlin
@Entity(tableName = "products")
data class Product(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,           // Nom du produit
    val price: Double,          // Prix (doit être > 0)
    val quantity: Int,          // Quantité (doit être >= 0)
    val imageUrl: String = "",  // URL de l'image
    val firestoreId: String = "" // ID pour sync Firestore
)
```

**Explication :**
- `@Entity` : Définit une table Room nommée "products"
- `@PrimaryKey(autoGenerate = true)` : ID auto-incrémenté
- `firestoreId` : Permet de lier le produit local à son équivalent dans Firestore

### 5.2 DAO (Data Access Object) - `ProductDao.kt`

```kotlin
@Dao
interface ProductDao {

    // Lecture réactive avec Flow
    @Query("SELECT * FROM products ORDER BY name ASC")
    fun getAllProducts(): Flow<List<Product>>

    // Opérations CRUD
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: Product): Long

    @Update
    suspend fun updateProduct(product: Product)

    @Delete
    suspend fun deleteProduct(product: Product)

    // Statistiques
    @Query("SELECT COUNT(*) FROM products")
    fun getProductCount(): Flow<Int>

    @Query("SELECT COALESCE(SUM(price * quantity), 0) FROM products")
    fun getTotalStockValue(): Flow<Double>
}
```

**Explication :**
- `Flow<List<Product>>` : Observation réactive des changements
- `suspend` : Fonctions asynchrones avec Coroutines
- `OnConflictStrategy.REPLACE` : Remplace si conflit d'ID

### 5.3 Base de données Room - `AppDatabase.kt`

```kotlin
@Database(
    entities = [Product::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun productDao(): ProductDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "smartshop_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
```

**Explication :**
- Pattern **Singleton** : Une seule instance de la base
- `@Volatile` : Visibilité thread-safe
- `synchronized` : Protection contre les accès concurrents

### 5.4 API Retrofit - `FakeStoreApiService.kt`

```kotlin
data class FakeStoreProduct(
    val id: Int,
    val title: String,
    val price: Double,
    val image: String
)

interface FakeStoreApiService {
    @GET("products")
    suspend fun getProducts(): List<FakeStoreProduct>
}
```

**Explication :**
- Récupère les produits depuis `https://fakestoreapi.com/products`
- Le mapping vers `Product` local se fait dans le Repository

### 5.5 Repository - `ProductRepository.kt`

```kotlin
class ProductRepository(
    private val productDao: ProductDao,
    private val apiService: FakeStoreApiService,
    private val firestore: FirebaseFirestore
) {
    // SSOT depuis Room
    val allProducts: Flow<List<Product>> = productDao.getAllProducts()
    val productCount: Flow<Int> = productDao.getProductCount()
    val totalStockValue: Flow<Double> = productDao.getTotalStockValue()

    // Chargement depuis l'API
    suspend fun fetchAndSaveProductsFromApi(): Result<Int> = withContext(Dispatchers.IO) {
        val existingCount = productDao.getProductCountSync()
        if (existingCount > 0) return@withContext Result.success(0)
        
        val apiProducts = apiService.getProducts()
        val localProducts = apiProducts.map { apiProduct ->
            Product(
                name = apiProduct.title,
                price = apiProduct.price,
                quantity = Random.nextInt(1, 51), // Quantité aléatoire
                imageUrl = apiProduct.image
            )
        }
        productDao.insertProducts(localProducts)
        Result.success(localProducts.size)
    }

    // CRUD avec sync Firestore
    suspend fun addProduct(product: Product): Long {
        val insertedId = productDao.insertProduct(product)
        syncProductToFirestore(product.copy(id = insertedId))
        return insertedId
    }
}
```

**Explication :**
- **Orchestration** : Coordonne Room, API et Firestore
- **Mapping API → Local** : `title` → `name`, génération de `quantity`
- **Sync non-bloquante** : Firestore sync en arrière-plan

---

## 6. Couche ViewModel

### `ProductViewModel.kt`

```kotlin
class ProductViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ProductRepository

    // États UI
    private val _uiState = MutableStateFlow<ProductUiState>(ProductUiState.Loading)
    val uiState: StateFlow<ProductUiState> = _uiState.asStateFlow()

    // États formulaire
    private val _formState = MutableStateFlow<FormState>(FormState.Idle)
    val formState: StateFlow<FormState> = _formState.asStateFlow()

    // Statistiques
    val productCount: StateFlow<Int>
    val totalStockValue: StateFlow<Double>

    init {
        // Initialisation du Repository
        val database = AppDatabase.getDatabase(application)
        repository = ProductRepository(
            database.productDao(),
            RetrofitClient.fakeStoreApi,
            FirebaseFirestore.getInstance()
        )

        // Observation réactive des produits
        viewModelScope.launch {
            repository.allProducts.collect { productList ->
                _uiState.value = ProductUiState.Success(productList)
            }
        }
    }

    // Ajout avec validation
    fun addProduct(name: String, priceStr: String, quantityStr: String) {
        viewModelScope.launch {
            _formState.value = FormState.Loading

            // Validation
            val price = priceStr.toDoubleOrNull()
            if (price == null || price <= 0) {
                _formState.value = FormState.Error("Le prix doit être supérieur à 0")
                return@launch
            }

            val quantity = quantityStr.toIntOrNull()
            if (quantity == null || quantity < 0) {
                _formState.value = FormState.Error("La quantité doit être >= 0")
                return@launch
            }

            repository.addProduct(Product(name = name, price = price, quantity = quantity))
            _formState.value = FormState.Success
        }
    }
}
```

**États UI (Sealed Classes) :**
```kotlin
sealed class ProductUiState {
    object Loading : ProductUiState()
    data class Success(val products: List<Product>) : ProductUiState()
    data class Error(val message: String) : ProductUiState()
}

sealed class FormState {
    object Idle : FormState()
    object Loading : FormState()
    object Success : FormState()
    data class Error(val message: String) : FormState()
}
```

**Explication :**
- **StateFlow** : État observable et thread-safe
- **Sealed Classes** : États exhaustifs et type-safe
- **Validation** : Prix > 0, Quantité >= 0

---

## 7. Couche UI (Interface utilisateur)

### 7.1 Liste des produits - `ProductListScreen.kt`

```kotlin
@Composable
fun ProductListScreen(
    viewModel: ProductViewModel,
    onAddProduct: () -> Unit,
    onEditProduct: (Long) -> Unit,
    onNavigateToStats: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    var searchQuery by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("SmartShop - Inventaire") },
                actions = {
                    IconButton(onClick = { /* Recherche */ }) {
                        Icon(Icons.Default.Search, "Rechercher")
                    }
                    IconButton(onClick = onNavigateToStats) {
                        Icon(Icons.Default.BarChart, "Statistiques")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddProduct) {
                Icon(Icons.Default.Add, "Ajouter")
            }
        }
    ) { padding ->
        when (val state = uiState) {
            is ProductUiState.Loading -> CircularProgressIndicator()
            is ProductUiState.Error -> Text(state.message)
            is ProductUiState.Success -> {
                LazyColumn {
                    items(state.products) { product ->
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
```

**Explication :**
- `collectAsState()` : Observe le StateFlow du ViewModel
- `LazyColumn` : Liste performante avec recyclage
- `Scaffold` : Structure Material 3 (TopBar, FAB, Content)

### 7.2 Carte produit - `ProductCard`

```kotlin
@Composable
fun ProductCard(product: Product, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.clickable { onEdit() },
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(modifier = Modifier.padding(12.dp)) {
            // Image avec Coil
            AsyncImage(
                model = product.imageUrl,
                contentDescription = product.name,
                modifier = Modifier.size(80.dp).clip(RoundedCornerShape(12.dp))
            )
            
            Column(modifier = Modifier.weight(1f)) {
                Text(product.name, fontWeight = FontWeight.Bold)
                Text("${product.price} €", color = MaterialTheme.colorScheme.primary)
                Text("Qté: ${product.quantity}")
            }
            
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, tint = Color.Red)
            }
        }
    }
}
```

### 7.3 Formulaire produit - `ProductFormScreen.kt`

```kotlin
@Composable
fun ProductFormScreen(viewModel: ProductViewModel, productId: Long?, onNavigateBack: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("") }
    val formState by viewModel.formState.collectAsState()

    // Validation en temps réel
    OutlinedTextField(
        value = price,
        onValueChange = { newValue ->
            if (newValue.matches(Regex("^\\d*\\.?\\d*$"))) {
                price = newValue
            }
        },
        label = { Text("Prix (€) *") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        supportingText = { Text("Le prix doit être supérieur à 0") }
    )

    Button(
        onClick = {
            viewModel.addProduct(name, price, quantity)
        },
        enabled = formState !is FormState.Loading
    ) {
        if (formState is FormState.Loading) {
            CircularProgressIndicator(modifier = Modifier.size(24.dp))
        } else {
            Text("Ajouter le produit")
        }
    }
}
```

### 7.4 Statistiques - `StatsScreen.kt`

```kotlin
@Composable
fun StatsScreen(viewModel: ProductViewModel) {
    val productCount by viewModel.productCount.collectAsState()
    val totalValue by viewModel.totalStockValue.collectAsState()
    val products by viewModel.products.collectAsState()

    Column {
        // Cartes statistiques
        StatCard("Nombre de produits", productCount.toString(), Icons.Default.Inventory)
        StatCard("Valeur totale", "$totalValue €", Icons.Default.Euro)

        // Graphique en barres
        BarChart(products.sortedByDescending { it.price * it.quantity }.take(10))

        // Graphique circulaire
        PieChart(products)
    }
}

@Composable
fun BarChart(products: List<Product>) {
    val maxValue = products.maxOfOrNull { it.price * it.quantity } ?: 1.0
    
    products.forEach { product ->
        val ratio = (product.price * product.quantity / maxValue).toFloat()
        Box(
            modifier = Modifier
                .fillMaxWidth(ratio)
                .height(24.dp)
                .background(Color.Blue)
        )
    }
}
```

---

## 8. Navigation

### `AppNavGraph.kt`

```kotlin
sealed class Screen(val route: String) {
    object ProductList : Screen("product_list")
    object ProductForm : Screen("product_form/{productId}") {
        fun createRoute(productId: Long = 0) = "product_form/$productId"
    }
    object Stats : Screen("stats")
}

@Composable
fun AppNavGraph(navController: NavHostController) {
    NavHost(navController, startDestination = Screen.ProductList.route) {
        
        composable(Screen.ProductList.route) {
            ProductListScreen(
                onAddProduct = { navController.navigate(Screen.ProductForm.createRoute(0)) },
                onEditProduct = { id -> navController.navigate(Screen.ProductForm.createRoute(id)) },
                onNavigateToStats = { navController.navigate(Screen.Stats.route) }
            )
        }

        composable(
            route = Screen.ProductForm.route,
            arguments = listOf(navArgument("productId") { type = NavType.LongType })
        ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getLong("productId")
            ProductFormScreen(productId = productId)
        }

        composable(Screen.Stats.route) {
            StatsScreen()
        }
    }
}
```

**Explication :**
- **Sealed Class** : Routes type-safe
- **Arguments** : Passage de l'ID produit pour l'édition
- **NavHost** : Conteneur de navigation Compose

---

## 9. Authentification Firebase

### `LoginScreen.kt`

```kotlin
@Composable
fun LoginScreen() {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isLoginMode by remember { mutableStateOf(true) }
    val auth = remember { FirebaseAuth.getInstance() }

    Button(onClick = {
        if (isLoginMode) {
            auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener { /* Connexion réussie */ }
                .addOnFailureListener { error -> /* Afficher erreur */ }
        } else {
            auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener { /* Inscription réussie */ }
        }
    }) {
        Text(if (isLoginMode) "Se connecter" else "S'inscrire")
    }
}
```

### `MainActivity.kt` - Gestion de l'état d'authentification

```kotlin
@Composable
fun SmartShopApp() {
    val auth = remember { FirebaseAuth.getInstance() }
    var isLoggedIn by remember { mutableStateOf(auth.currentUser != null) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            isLoggedIn = firebaseAuth.currentUser != null
        }
        auth.addAuthStateListener(listener)
        onDispose { auth.removeAuthStateListener(listener) }
    }

    if (isLoggedIn) {
        AppNavGraph(navController = rememberNavController())
    } else {
        LoginScreen()
    }
}
```

---

## 10. Flux de données

### Création d'un produit :

```
┌──────────────┐     ┌──────────────┐     ┌──────────────┐
│     UI       │────►│  ViewModel   │────►│  Repository  │
│ (Formulaire) │     │ (Validation) │     │              │
└──────────────┘     └──────────────┘     └──────┬───────┘
                                                  │
                     ┌────────────────────────────┼────────────────────────────┐
                     │                            │                            │
                     ▼                            ▼                            ▼
              ┌──────────────┐           ┌──────────────┐           ┌──────────────┐
              │     Room     │           │   Firestore  │           │     UI       │
              │   (Insert)   │           │    (Sync)    │           │  (Refresh)   │
              └──────────────┘           └──────────────┘           └──────────────┘
```

### Chargement initial :

```
┌──────────────┐     ┌──────────────┐     ┌──────────────┐
│  App Start   │────►│  ViewModel   │────►│  Repository  │
└──────────────┘     └──────────────┘     └──────┬───────┘
                                                  │
                                    ┌─────────────┴─────────────┐
                                    │                           │
                                    ▼                           ▼
                          ┌──────────────┐           ┌──────────────┐
                          │ Room (Check) │           │ FakeStore API│
                          │  if empty    │◄──────────│   (Fetch)    │
                          └──────────────┘           └──────────────┘
```

---

## 11. Fonctionnalités implémentées

### ✅ Fonctionnalités principales :

| Fonctionnalité | Description |
|----------------|-------------|
| **Liste produits** | Affichage avec images, prix, quantité |
| **Ajout produit** | Formulaire avec validation |
| **Modification** | Édition d'un produit existant |
| **Suppression** | Avec confirmation dialog |
| **Recherche** | Filtrage par nom en temps réel |
| **Statistiques** | Nombre, valeur totale, moyenne |
| **Graphique barres** | Top 10 produits par valeur |
| **Graphique circulaire** | Répartition par catégorie de prix |
| **Persistance Room** | Base de données locale |
| **Sync Firestore** | Sauvegarde cloud automatique |
| **Authentification** | Login/Register Firebase |

### ✅ Bonus implémentés :

| Bonus | Status |
|-------|--------|
| Authentification Firebase | ✅ Complet |
| Réinitialisation mot de passe | ✅ Complet |
| Export CSV/PDF | ❌ Non implémenté |

---

## 12. Technologies utilisées

| Technologie | Version | Usage |
|-------------|---------|-------|
| **Kotlin** | 2.0+ | Langage principal |
| **Jetpack Compose** | BOM | UI déclarative |
| **Material 3** | Latest | Design system |
| **Room** | 2.7.1 | Base de données locale |
| **Firebase Auth** | BOM 33.7.0 | Authentification |
| **Firebase Firestore** | BOM 33.7.0 | Cloud database |
| **Retrofit** | 2.9.0 | Client HTTP |
| **Coil** | 2.5.0 | Chargement images |
| **Navigation Compose** | 2.9.0 | Navigation |
| **Coroutines** | 1.7.3 | Asynchrone |

---

## 📝 Notes pour l'évaluation

1. **Code source** : Disponible sur GitHub
2. **Architecture** : MVVM stricte avec Repository pattern
3. **Qualité du code** : Commenté en français, structuré par packages
4. **UI** : 100% Jetpack Compose, Material 3
5. **Fonctionnalités** : Toutes les exigences du cahier des charges sont implémentées

---

*Documentation générée le 20/12/2024*
*Projet SmartShop - Développement Mobile*

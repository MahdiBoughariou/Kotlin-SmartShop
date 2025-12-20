# 📱 SmartShop

<p align="center">
<img width="338" height="767" alt="image" src="https://github.com/user-attachments/assets/092a080b-ad68-447a-ad37-5dd371db3a73" />
<img width="339" height="766" alt="image" src="https://github.com/user-attachments/assets/dc71a19d-6a96-422d-a673-4ab86c7ce762" />
<img width="334" height="766" alt="image" src="https://github.com/user-attachments/assets/bcc96493-a37c-4544-92e0-e940d450db54" />
<img width="343" height="766" alt="image" src="https://github.com/user-attachments/assets/10f5e678-91ef-46b7-984d-11c911bf400b" />
<img width="342" height="767" alt="image" src="https://github.com/user-attachments/assets/56c153d6-3bf0-4f84-bf80-b1c2cc107435" />
<img width="338" height="767" alt="image" src="https://github.com/user-attachments/assets/346ed8e5-4dba-47ab-9d0b-97317bae5400" />
<img width="341" height="769" alt="image" src="https://github.com/user-attachments/assets/3fe6e54f-1b07-4ff7-b44d-39bf99628e22" />
</p>

**SmartShop** est une application Android moderne de gestion de stock/inventaire, développée avec **Kotlin** et **Jetpack Compose**. Elle permet de gérer un catalogue de produits avec synchronisation cloud via Firebase.

---

## ✨ Fonctionnalités

### 🛒 Gestion des Produits
- ➕ **Ajouter** des produits avec nom, prix, quantité et image
- ✏️ **Modifier** les informations d'un produit existant
- 🗑️ **Supprimer** des produits avec confirmation
- 🔍 **Rechercher** des produits par nom en temps réel

### 📊 Statistiques & Graphiques
- 📈 **Nombre total** de produits en stock
- 💰 **Valeur totale** du stock (prix × quantité)
- 📊 **Graphique en barres** : Top 10 des produits par valeur
- 🥧 **Graphique circulaire** : Répartition par catégorie de prix

### 🔐 Authentification
- 📧 Connexion par email/mot de passe
- 📝 Inscription de nouveaux utilisateurs
- 🔄 Réinitialisation du mot de passe

### ☁️ Synchronisation Cloud
- 💾 Persistance locale avec **Room Database**
- ☁️ Synchronisation automatique avec **Firebase Firestore**
- 📱 Données disponibles hors ligne

---

## 🏗️ Architecture

L'application suit le pattern **MVVM (Model-View-ViewModel)** avec une architecture propre :

```
┌─────────────────────────────────────────────────────────────┐
│                         UI LAYER                            │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────────────┐  │
│  │ ProductList │  │ ProductForm │  │     StatsScreen     │  │
│  │   Screen    │  │   Screen    │  │                     │  │
│  └──────┬──────┘  └──────┬──────┘  └──────────┬──────────┘  │
│         └────────────────┼─────────────────────┘             │
│                          ▼                                   │
│  ┌───────────────────────────────────────────────────────┐  │
│  │                   ProductViewModel                     │  │
│  └───────────────────────────┬───────────────────────────┘  │
└──────────────────────────────┼──────────────────────────────┘
                               │
┌──────────────────────────────┼──────────────────────────────┐
│                         DATA LAYER                          │
│                              ▼                              │
│  ┌───────────────────────────────────────────────────────┐  │
│  │                  ProductRepository                     │  │
│  └─────────┬─────────────────┬─────────────────┬─────────┘  │
│            │                 │                 │            │
│            ▼                 ▼                 ▼            │
│  ┌─────────────────┐ ┌─────────────┐ ┌─────────────────┐   │
│  │   Room (DAO)    │ │  Retrofit   │ │   Firestore     │   │
│  │  (Local SSOT)   │ │ (FakeStore) │ │  (Cloud Sync)   │   │
│  └─────────────────┘ └─────────────┘ └─────────────────┘   │
└─────────────────────────────────────────────────────────────┘
```

---

## 📁 Structure du Projet

```
app/src/main/java/com/eya/smartshop/
├── 📁 auth/                      # Authentification Firebase
│   └── LoginScreen.kt            # Écran de connexion/inscription
│
├── 📁 data/                      # Couche données
│   ├── 📁 local/                 # Base de données Room
│   │   ├── Product.kt            # Entité (Modèle)
│   │   ├── ProductDao.kt         # Data Access Object
│   │   └── AppDatabase.kt        # Configuration Room
│   │
│   ├── 📁 remote/                # API externe
│   │   ├── FakeStoreApiService.kt
│   │   └── RetrofitClient.kt
│   │
│   └── 📁 repository/            # Pattern Repository
│       └── ProductRepository.kt
│
├── 📁 navigation/                # Navigation Compose
│   └── AppNavGraph.kt
│
├── 📁 ui/                        # Interface utilisateur
│   ├── 📁 screens/
│   │   ├── ProductListScreen.kt  # Liste des produits
│   │   ├── ProductFormScreen.kt  # Formulaire ajout/édition
│   │   └── StatsScreen.kt        # Statistiques et graphiques
│   │
│   └── 📁 theme/                 # Thème Material 3
│       ├── Color.kt
│       ├── Theme.kt
│       └── Type.kt
│
├── 📁 viewmodel/
│   └── ProductViewModel.kt       # ViewModel principal
│
└── MainActivity.kt               # Point d'entrée
```

---

## 🛠️ Technologies Utilisées

| Technologie | Version | Utilisation |
|-------------|---------|-------------|
| **Kotlin** | 2.0+ | Langage principal |
| **Jetpack Compose** | BOM | UI déclarative |
| **Material 3** | Latest | Design system |
| **Room** | 2.7.1 | Base de données locale |
| **Firebase Auth** | BOM 33.7.0 | Authentification |
| **Firebase Firestore** | BOM 33.7.0 | Cloud database |
| **Retrofit** | 2.9.0 | Client HTTP |
| **Coil** | 2.5.0 | Chargement d'images |
| **Navigation Compose** | 2.9.0 | Navigation |
| **Coroutines** | 1.7.3 | Programmation asynchrone |

---

## 🚀 Installation

### Prérequis

- Android Studio Hedgehog ou plus récent
- JDK 11 ou supérieur
- Un projet Firebase configuré

### Configuration Firebase

1. Créez un projet sur Firebase Console
2. Ajoutez une application Android avec le package `com.eya.smartshop`
3. Téléchargez le fichier `google-services.json`
4. Placez-le dans le dossier `app/`
5. Activez **Authentication** (Email/Password) et **Firestore Database**

### Lancer l'application

```bash
# Cloner le repository
git clone https://github.com/MahdiBoughariou/Kotlin-SmartShop.git

# Ouvrir avec Android Studio
# Build > Run 'app'
```

---

## 📝 Fonctionnalités Détaillées

### Validation des Données
- ✅ Le **prix** doit être supérieur à 0
- ✅ La **quantité** doit être supérieure ou égale à 0
- ✅ Le **nom** du produit est obligatoire

### Chargement Initial
Au premier lancement, l'application charge automatiquement des produits depuis l'API [FakeStore](https://fakestoreapi.com/) pour avoir des données de démonstration.

### Synchronisation
- Les données sont stockées localement dans **Room** (Source de Vérité Unique)
- Chaque modification est synchronisée vers **Firebase Firestore**
- L'application fonctionne hors ligne grâce à Room

---

## 👤 Auteur

**Mahdi Boughariou** - Développement Mobile Android

---

<p align="center">
  <i>Développé avec ❤️ en utilisant Kotlin et Jetpack Compose</i>
</p>

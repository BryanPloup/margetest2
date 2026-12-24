# MargeCalc 📊

Application Android native de calcul rapide de marges commerciales, prix de vente et prix d'achat.

## Fonctionnalités

- **Calcul de marge brute** : Prix de vente HT - Prix d'achat HT
- **Taux de marge** : (Marge brute / Prix d'achat HT) × 100
- **Taux de marque** : (Marge brute / Prix de vente HT) × 100
- **Coefficient multiplicateur** : Prix de vente HT / Prix d'achat HT
- **Gestion de la TVA** : Calcul automatique HT ↔ TTC
- **Deux modes de saisie** :
  - Par prix de vente direct
  - Par coefficient multiplicateur
- **Historique des calculs** : Sauvegarde locale avec Room Database
  - Libellé personnalisable pour chaque calcul
  - Vue détaillée dépliable
  - Suppression individuelle ou globale

## Stack technique

- **Langage** : Kotlin 2.0
- **UI** : Jetpack Compose (Material 3)
- **Base de données** : Room
- **Navigation** : Navigation Compose
- **Build** : Gradle Kotlin DSL + Version Catalog
- **Min SDK** : 26 (Android 8.0)
- **Target SDK** : 34 (Android 14)

## Structure du projet

```
app/src/main/java/com/margecalc/
├── MainActivity.kt              # Point d'entrée, navigation
├── data/
│   ├── AppDatabase.kt           # Base Room
│   ├── CalculationDao.kt        # DAO pour les calculs
│   └── CalculationEntity.kt     # Entité Room
├── ui/
│   ├── CalculatorScreen.kt      # Écran principal de calcul
│   ├── HistoryScreen.kt         # Écran d'historique
│   └── theme/
│       ├── Color.kt             # Palette de couleurs
│       └── Theme.kt             # Thème Material 3
└── utils/
    └── MarginCalculator.kt      # Logique de calcul métier
```

## Formules utilisées

| Indicateur | Formule |
|-----------|---------|
| Marge brute | PV HT − PA HT |
| Taux de marge | (Marge brute / PA HT) × 100 |
| Taux de marque | (Marge brute / PV HT) × 100 |
| Coefficient | PV HT / PA HT |
| Prix TTC | Prix HT × (1 + TVA/100) |
| PV depuis coefficient | PA HT × Coefficient |
| PV depuis taux de marge | PA HT × (1 + Taux/100) |
| PV depuis taux de marque | PA HT / (1 − Taux/100) |

## Compilation

```bash
./gradlew assembleDebug
```

L'APK sera généré dans `app/build/outputs/apk/debug/`.

## Licence

Ce projet est fourni tel quel, à usage personnel et comercial.

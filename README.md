# Devises

Un widget Android pour convertir des monnaies en deux secondes, sans pub ni compte.

<p>
  <img src="docs/widget.png" alt="Le widget : 108,35 EUR convertis en USD et VND" width="360">
</p>
<p>
  <img src="docs/converter.png" alt="Le convertisseur et son pavé numérique" width="240">
  <img src="docs/edit.png" alt="Le choix des monnaies" width="240">
</p>

## Utilisation

- **Toucher une ligne du widget** ouvre le convertisseur, prêt à saisir dans cette monnaie.
- **Taper un montant** met à jour toutes les autres monnaies. Le pavé fait aussi les calculs : `12,5 × 3 + 4`.
- **✓** ferme le panneau et reporte le montant sur le widget. Glisser le panneau vers le bas le ferme aussi.
- **Le crayon** permet d'ajouter, retirer et réordonner les monnaies (environ 150 disponibles).
- **⟳** actualise les taux.

Le widget est redimensionnable et affiche autant de monnaies que sa hauteur le permet.

## Installation

1. Récupérer `Devises.apk` dans les [Releases](../../releases), ou dans les fichiers produits par la dernière exécution de l'onglet [Actions](../../actions).
2. L'ouvrir sur le téléphone et autoriser l'installation depuis cette source.
3. Appui long sur l'écran d'accueil → **Widgets** → **Devises**.

Il faut Android 8.0 ou plus récent.

## Taux de change

Les taux viennent de l'API publique de Coinbase, gratuite et sans clé :
`https://api.coinbase.com/v2/exchange-rates?currency=USD`

Un seul appel fournit toutes les monnaies ; les conversions passent ensuite par le dollar. Les taux sont actualisés :

- à l'ouverture du convertisseur, s'ils ont plus de 5 minutes ;
- environ une fois par heure en arrière-plan (Android peut décaler cette tâche pour économiser la batterie) ;
- à la demande avec ⟳.

Sans connexion, les derniers taux connus restent utilisés. Le point est vert si les taux ont moins de 2 heures, orange sinon ou si la dernière actualisation a échoué.

Ce sont des taux de marché : une banque ou un bureau de change appliquera les siens.

## Développement

Le projet est en Kotlin et n'utilise **aucune bibliothèque externe** : uniquement les API Android. L'APK pèse moins de 1 Mo.

| Fichier | Rôle |
| --- | --- |
| `ConverterWidget.kt` | Le widget de l'écran d'accueil |
| `MainActivity.kt` | Le convertisseur et son pavé numérique |
| `EditCurrenciesActivity.kt` | Le choix et l'ordre des monnaies |
| `Calculator.kt` | La saisie et les calculs |
| `Formats.kt` | L'affichage des montants, taux et heures |
| `RatesApi.kt`, `Rates.kt` | L'appel à Coinbase et les conversions |
| `RefreshJob.kt` | L'actualisation horaire |
| `Store.kt` | Les données enregistrées sur le téléphone |
| `Currencies.kt` | La liste des monnaies |

Avec un JDK 17 ou plus récent et le SDK Android 36 (Android Studio installe les deux) :

```bash
./gradlew testDebugUnitTest   # tests
./gradlew assembleRelease     # app/build/outputs/apk/release/app-release.apk
```

Pour ajouter une monnaie : déposer son drapeau dans `app/src/main/res/drawable-nodpi/` et ajouter une ligne dans `Currencies.kt`.

### Signature

Android n'accepte une mise à jour que si elle est signée avec **la même clé** que la version installée. La clé n'est pas dans ce dépôt, qui est public : elle est à conserver en lieu sûr.

- **Sur un ordinateur** : placer `devises.jks` à la racine avec un fichier `keystore.properties` contenant `storeFile=devises.jks` et `password=…`. Git ignore ces deux fichiers.
- **Sur GitHub** : dans *Settings → Secrets and variables → Actions*, créer `KEYSTORE_BASE64` (le contenu du `.jks` encodé en base64) et `KEYSTORE_PASSWORD`.

Sans clé, l'APK est signé avec une clé de debug : il s'installe, mais ne peut pas mettre à jour une version signée avec la vraie clé.

### Publier une version

Augmenter `versionCode` et `versionName` dans `app/build.gradle.kts`, puis :

```bash
git tag v1.0.1
git push origin v1.0.1
```

GitHub Actions lance les tests, compile l'APK signé et le joint à une nouvelle release.

## Crédits

Drapeaux : [circle-flags](https://github.com/HatScripts/circle-flags), licence MIT ([texte](docs/circle-flags-LICENSE.md)).

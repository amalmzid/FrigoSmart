# FrigoSmart — Votre Frigo Intelligent & Anti-Gaspillage


## 1. C'est quoi FrigoSmart ? 

Avez-vous déjà jeté de la nourriture parce qu'elle était oubliée au fond de votre réfrigérateur ? 

**FrigoSmart** est une application mobile simple et intuitive qui vous aide à **gérer la nourriture de votre maison, économiser de l'argent et ne plus jamais rien gaspiller !**

Elle se rappelle des dates de péremption à votre place, vous suggère des recettes faciles avec ce qu'il vous reste, et prépare même votre liste de courses toute seule !

---

## 2. Les Fonctionnalités Principales

### Mon Frigo & Mon Stock
* **4 zones de rangement** : Réfrigérateur, Congélateur, Placard et Autre.
* **Code couleur très facile à comprendre** :
  * **Rose** : À consommer aujourd'hui ou déjà périmé.
  * **Pêche** : Attention, il reste moins de 3 jours !
  * **Menthe** : Tout va bien, le produit est frais.

### Scan Magique de Code-Barres
* Scannez le code-barres d'un produit avec votre caméra (**CameraX + Google ML Kit**).
* L'application trouve automatiquement le nom et la photo de l'aliment grâce à l'API **Open Food Facts** !

### Idées de Recettes Intelligentes
* Choisissez parmi **3 catégories** : *Salé*, *Sucré* ou *Régime*.
* **Proportions ajustables** : Indiquez pour combien de personnes vous cuisinez (2, 4, 6...), les quantités s'adaptent toutes seules !
* **Bouton "J'ai cuisiné !"** : Retire automatiquement les ingrédients utilisés de votre frigo.
* **Ingrédients manquants** : Envoie directement ce qu'il vous manque dans votre liste de courses.

### Le Chef IA (Intelligence Artificielle)
* Vous ne savez pas quoi cuisiner ? Le **Chef IA (OpenRouter API)** analyse les aliments qui vont bientôt périmer dans votre frigo et vous invente une **recette sur-mesure** en quelques secondes !

### Planning de la Semaine
* Organisez vos repas du **Lundi au Dimanche (Midi & Soir)**.
* L'application calcule tout ce qu'il vous faut pour la semaine et l'ajoute à votre panier en un clic.

### Panier de Courses Intelligent
* Regroupe tous les achats à faire.
* **Valider mes achats** : Dès que vous rentrez du supermarché, cliquez sur "Valider" et vos achats sont automatiquement ajoutés dans votre frigo !

### Rappels & Notifications
* L'application vous envoie des petites notifications sur votre téléphone pour vous prévenir avant qu'un aliment ne périme (grâce à **Android WorkManager**).

---

## 3. Architecture MVC + DAO + API

Le projet est structuré selon l'architecture **Modèle-Vue-Contrôleur (MVC)** couplée au **Pattern DAO** et à des **Services API REST** :

```
                        ┌──────────────────────────────┐
                        │         VIEW (UI)            │
                        │ Layouts XML & 5 Adapters     │
                        └──────────────┬───────────────┘
                                       │
                                       ▼
                        ┌──────────────────────────────┐
                        │      CONTROLLER (Logic)      │
                        │ Activities, Fragments &      │
                        │ Business Controllers         │
                        └──────┬────────────────┬──────┘
                               │                │
            ┌──────────────────┘                └──────────────────┐
            ▼                                                      ▼
┌──────────────────────────────┐                        ┌──────────────────────────────┐
│          API REST            │                        │        MODEL & DAO           │
│  Open Food Facts API         │                        │  Entities & DAO Repositories │
│  OpenRouter IA API           │                        │  SQLite Native Database      │
└──────────────────────────────┘                        └──────────────────────────────┘
```


---

## 4. La Base de Données (SQLite)

Toutes vos données restent sauvegardées dans votre téléphone dans **5 tables** :

| Table SQL | À quoi elle sert ? |
| :--- | :--- |
| **`produits`** | Stocke vos aliments (nom, date de péremption, emplacement, quantité, emoji). |
| **`recettes`** | Stocke le catalogue de recettes (titre, calories, temps de cuisson, étapes). |
| **`ingredients_recette`** | Relie chaque recette à ses ingrédients nécessaires. |
| **`panier`** | Garde votre liste de courses à faire. |
| **`repas_planifies`** | Garde votre calendrier de repas de la semaine. |

---

## 5. Les Technologies Utilisées

* **Langage** : Java (Android SDK)
* **Design** : Material Design 3 (Thème mignon & épuré avec couleurs pastel)
* **Base de données** : SQLite Natif (`SQLiteOpenHelper`)
* **Caméra & Scan** : CameraX & Google ML Kit Barcode Scanning
* **APIs Web** : Open Food Facts API (Infos produits) & OpenRouter IA API (Générateur de recettes)
* **Tâches de fond** : Android WorkManager (Notifications)

---

## 6. Perspectives d'Avenir

* Scan des dates de péremption directement depuis l'emballage (OCR).
* Scan des tickets de caisse.
* Partage du frigo en famille sur plusieurs téléphones (Firebase).

---


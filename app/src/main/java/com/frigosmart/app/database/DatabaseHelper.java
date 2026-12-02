package com.frigosmart.app.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.frigosmart.app.model.CategorieRecette;
import com.frigosmart.app.model.Emplacement;
import com.frigosmart.app.model.IngredientRecette;
import com.frigosmart.app.model.Produit;
import com.frigosmart.app.model.Recette;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Gestionnaire SQLiteOpenHelper dédié uniquement à la création, mise à jour
 * et pré-remplissage de la base de données frigosmart.db.
 * Les requêtes CRUD sont déléguées aux DAO (ProduitDao, RecetteDao, PanierDao).
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "frigosmart.db";
    private static final int DATABASE_VERSION = 2;

    public static final String TABLE_PRODUITS = "produits";
    public static final String TABLE_RECETTES = "recettes";
    public static final String TABLE_INGREDIENTS = "ingredients_recette";
    public static final String TABLE_PANIER = "panier";
    public static final String TABLE_PLANNING = "repas_planifies";

    private static volatile DatabaseHelper INSTANCE;
    public static final ExecutorService dbExecutor = Executors.newFixedThreadPool(4);

    public static DatabaseHelper getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (DatabaseHelper.class) {
                if (INSTANCE == null) {
                    INSTANCE = new DatabaseHelper(context.getApplicationContext());
                }
            }
        }
        return INSTANCE;
    }

    private DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_PRODUITS + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "nom TEXT NOT NULL,"
                + "categorie TEXT,"
                + "emplacement TEXT NOT NULL,"
                + "quantite REAL NOT NULL,"
                + "unite TEXT,"
                + "dateExpirationMillis INTEGER NOT NULL,"
                + "codeBarres TEXT,"
                + "photoUri TEXT,"
                + "emoji TEXT"
                + ")");

        db.execSQL("CREATE TABLE " + TABLE_RECETTES + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "titre TEXT NOT NULL,"
                + "categorie TEXT NOT NULL,"
                + "tagRegime TEXT,"
                + "tempsPreparationMin INTEGER,"
                + "calories INTEGER,"
                + "portionsBase INTEGER DEFAULT 2,"
                + "etapes TEXT,"
                + "emoji TEXT"
                + ")");

        db.execSQL("CREATE TABLE " + TABLE_INGREDIENTS + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "recetteId INTEGER NOT NULL,"
                + "nomIngredient TEXT NOT NULL,"
                + "quantiteRequise REAL NOT NULL,"
                + "unite TEXT,"
                + "FOREIGN KEY(recetteId) REFERENCES " + TABLE_RECETTES + "(id) ON DELETE CASCADE"
                + ")");

        db.execSQL("CREATE TABLE " + TABLE_PANIER + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "nomProduit TEXT NOT NULL,"
                + "quantite REAL NOT NULL,"
                + "unite TEXT,"
                + "recetteOrigine TEXT,"
                + "achete INTEGER DEFAULT 0"
                + ")");

        creerTablePlanning(db);
        seedDatabase(db);
    }

    private void creerTablePlanning(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_PLANNING + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "jourSemaine TEXT NOT NULL,"
                + "moment TEXT NOT NULL,"
                + "recetteId INTEGER NOT NULL,"
                + "recetteTitre TEXT NOT NULL,"
                + "recetteEmoji TEXT,"
                + "nbPersonnes INTEGER DEFAULT 2"
                + ")");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            creerTablePlanning(db);
        }
    }

    private void seedDatabase(SQLiteDatabase db) {
        long now = System.currentTimeMillis();
        long day = 24L * 60L * 60L * 1000L;

        insertProduitSeed(db, new Produit("Lait demi-écrémé", "Produits laitiers", Emplacement.REFRIGERATEUR.name(), 1, "L", now + 2 * day, "3017620422003", "", "🥛"));
        insertProduitSeed(db, new Produit("Œufs frais", "Œufs & Viandes", Emplacement.REFRIGERATEUR.name(), 6, "pièces", now + 4 * day, "", "", "🥚"));
        insertProduitSeed(db, new Produit("Yaourt nature", "Produits laitiers", Emplacement.REFRIGERATEUR.name(), 4, "pots", now + 1 * day, "", "", "🍦"));
        insertProduitSeed(db, new Produit("Tomates cerises", "Légumes", Emplacement.REFRIGERATEUR.name(), 250, "g", now + 2 * day, "", "", "🍅"));
        insertProduitSeed(db, new Produit("Filet de poulet", "Viandes", Emplacement.CONGELATEUR.name(), 400, "g", now + 25 * day, "", "", "🍗"));
        insertProduitSeed(db, new Produit("Petits pois surgelés", "Légumes", Emplacement.CONGELATEUR.name(), 500, "g", now + 45 * day, "", "", "🫛"));
        insertProduitSeed(db, new Produit("Pâtes Penne", "Épicerie", Emplacement.PLACARD.name(), 500, "g", now + 180 * day, "", "", "🍝"));
        insertProduitSeed(db, new Produit("Farine de blé", "Épicerie", Emplacement.PLACARD.name(), 1000, "g", now + 120 * day, "", "", "🌾"));
        insertProduitSeed(db, new Produit("Bananes", "Fruits", Emplacement.AUTRE.name(), 3, "pièces", now + 2 * day, "", "", "🍌"));

        long r1 = insertRecetteSeed(db, new Recette(
                "Pâtes crémeuses aux tomates", CategorieRecette.SALE.name(), "", 20, 480, 2,
                "1. Faire cuire les pâtes dans l'eau bouillante.\n2. Faire revenir les tomates cerises avec de l'ail.\n3. Ajouter du parmesan et mélanger.", "🍝"));
        insertIngredientSeed(db, new IngredientRecette((int) r1, "Pâtes Penne", 200, "g"));
        insertIngredientSeed(db, new IngredientRecette((int) r1, "Tomates cerises", 150, "g"));
        insertIngredientSeed(db, new IngredientRecette((int) r1, "Parmesan", 40, "g"));
        insertIngredientSeed(db, new IngredientRecette((int) r1, "Ail", 2, "gousses"));

        long r2 = insertRecetteSeed(db, new Recette(
                "Omelette gourmande du frigo", CategorieRecette.SALE.name(), "", 12, 340, 2,
                "1. Battre les œufs avec sel et poivre.\n2. Couper les tomates cerises et le fromage râpé.\n3. Cuire 5 minutes à feu doux.", "🍳"));
        insertIngredientSeed(db, new IngredientRecette((int) r2, "Œufs frais", 4, "pièces"));
        insertIngredientSeed(db, new IngredientRecette((int) r2, "Tomates cerises", 100, "g"));
        insertIngredientSeed(db, new IngredientRecette((int) r2, "Fromage râpé", 50, "g"));

        long r3 = insertRecetteSeed(db, new Recette(
                "Crêpes moelleuses vanille", CategorieRecette.SUCRE.name(), "", 25, 390, 2,
                "1. Mélanger la farine, les œufs et le sucre vanillé.\n2. Incorporer le lait petit à petit.\n3. Cuire chaque crêpe 1 min par face.", "🥞"));
        insertIngredientSeed(db, new IngredientRecette((int) r3, "Farine de blé", 150, "g"));
        insertIngredientSeed(db, new IngredientRecette((int) r3, "Œufs frais", 2, "pièces"));
        insertIngredientSeed(db, new IngredientRecette((int) r3, "Lait demi-écrémé", 0.3, "L"));
        insertIngredientSeed(db, new IngredientRecette((int) r3, "Sucre vanillé", 1, "sachet"));

        long r4 = insertRecetteSeed(db, new Recette(
                "Pancakes banane express", CategorieRecette.SUCRE.name(), "", 15, 310, 2,
                "1. Écraser les bananes mûres.\n2. Ajouter les œufs, la farine et les pépites.\n3. Cuire en petits cercles dorés.", "🍌"));
        insertIngredientSeed(db, new IngredientRecette((int) r4, "Bananes", 2, "pièces"));
        insertIngredientSeed(db, new IngredientRecette((int) r4, "Œufs frais", 2, "pièces"));
        insertIngredientSeed(db, new IngredientRecette((int) r4, "Farine de blé", 100, "g"));
        insertIngredientSeed(db, new IngredientRecette((int) r4, "Pépites de chocolat", 40, "g"));

        long r5 = insertRecetteSeed(db, new Recette(
                "Bowl poulet & petits pois léger", CategorieRecette.REGIME.name(), "Riche en protéines • 320 kcal", 20, 320, 2,
                "1. Griller le filet de poulet avec des herbes.\n2. Cuire les petits pois à la vapeur.\n3. Servir avec des tomates cerises et du citron.", "🥗"));
        insertIngredientSeed(db, new IngredientRecette((int) r5, "Filet de poulet", 250, "g"));
        insertIngredientSeed(db, new IngredientRecette((int) r5, "Petits pois surgelés", 150, "g"));
        insertIngredientSeed(db, new IngredientRecette((int) r5, "Tomates cerises", 100, "g"));
        insertIngredientSeed(db, new IngredientRecette((int) r5, "Citron", 1, "pièce"));

        long r6 = insertRecetteSeed(db, new Recette(
                "Smoothie bowl yaourt & banane", CategorieRecette.REGIME.name(), "Sans sucre ajouté • 210 kcal", 8, 210, 2,
                "1. Mixer les yaourts nature avec les bananes.\n2. Ajouter les flocons d'avoine et les graines de chia.", "🥣"));
        insertIngredientSeed(db, new IngredientRecette((int) r6, "Yaourt nature", 2, "pots"));
        insertIngredientSeed(db, new IngredientRecette((int) r6, "Bananes", 2, "pièces"));
        insertIngredientSeed(db, new IngredientRecette((int) r6, "Flocons d'avoine", 50, "g"));
        insertIngredientSeed(db, new IngredientRecette((int) r6, "Graines de chia", 15, "g"));
    }

    private void insertProduitSeed(SQLiteDatabase db, Produit p) {
        ContentValues cv = new ContentValues();
        cv.put("nom", p.getNom());
        cv.put("categorie", p.getCategorie());
        cv.put("emplacement", p.getEmplacement());
        cv.put("quantite", p.getQuantite());
        cv.put("unite", p.getUnite());
        cv.put("dateExpirationMillis", p.getDateExpirationMillis());
        cv.put("codeBarres", p.getCodeBarres());
        cv.put("photoUri", p.getPhotoUri());
        cv.put("emoji", p.getEmoji());
        db.insert(TABLE_PRODUITS, null, cv);
    }

    private long insertRecetteSeed(SQLiteDatabase db, Recette r) {
        ContentValues cv = new ContentValues();
        cv.put("titre", r.getTitre());
        cv.put("categorie", r.getCategorie());
        cv.put("tagRegime", r.getTagRegime());
        cv.put("tempsPreparationMin", r.getTempsPreparationMin());
        cv.put("calories", r.getCalories());
        cv.put("portionsBase", r.getPortionsBase());
        cv.put("etapes", r.getEtapes());
        cv.put("emoji", r.getEmoji());
        return db.insert(TABLE_RECETTES, null, cv);
    }

    private void insertIngredientSeed(SQLiteDatabase db, IngredientRecette ing) {
        ContentValues cv = new ContentValues();
        cv.put("recetteId", ing.getRecetteId());
        cv.put("nomIngredient", ing.getNomIngredient());
        cv.put("quantiteRequise", ing.getQuantiteRequise());
        cv.put("unite", ing.getUnite());
        db.insert(TABLE_INGREDIENTS, null, cv);
    }
}

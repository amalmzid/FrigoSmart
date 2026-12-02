package com.frigosmart.app.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.frigosmart.app.model.IngredientRecette;
import com.frigosmart.app.model.Recette;

import java.util.ArrayList;
import java.util.List;

/**
 * DAO (Data Access Object) pour les tables SQLite "recettes" et "ingredients_recette".
 */
public class RecetteDao {

    private final DatabaseHelper dbHelper;

    public RecetteDao(Context context) {
        this.dbHelper = DatabaseHelper.getInstance(context);
    }

    public List<Recette> getAllRecettes() {
        return queryRecettes("SELECT * FROM " + DatabaseHelper.TABLE_RECETTES + " ORDER BY id ASC", null);
    }

    public List<Recette> getRecettesParCategorie(String categorie) {
        return queryRecettes(
                "SELECT * FROM " + DatabaseHelper.TABLE_RECETTES + " WHERE categorie = ? ORDER BY id ASC",
                new String[]{categorie}
        );
    }

    public Recette getRecetteById(int id) {
        List<Recette> list = queryRecettes(
                "SELECT * FROM " + DatabaseHelper.TABLE_RECETTES + " WHERE id = ? LIMIT 1",
                new String[]{String.valueOf(id)}
        );
        return list.isEmpty() ? null : list.get(0);
    }

    public List<IngredientRecette> getIngredientsForRecette(int recetteId) {
        List<IngredientRecette> list = new ArrayList<>();
        Cursor c = dbHelper.getReadableDatabase().rawQuery(
                "SELECT * FROM " + DatabaseHelper.TABLE_INGREDIENTS + " WHERE recetteId = ?",
                new String[]{String.valueOf(recetteId)}
        );
        if (c.moveToFirst()) {
            do {
                IngredientRecette ing = new IngredientRecette(
                        c.getInt(c.getColumnIndexOrThrow("recetteId")),
                        c.getString(c.getColumnIndexOrThrow("nomIngredient")),
                        c.getDouble(c.getColumnIndexOrThrow("quantiteRequise")),
                        c.getString(c.getColumnIndexOrThrow("unite"))
                );
                ing.setId(c.getInt(c.getColumnIndexOrThrow("id")));
                list.add(ing);
            } while (c.moveToNext());
        }
        c.close();
        return list;
    }

    private List<Recette> queryRecettes(String sql, String[] args) {
        List<Recette> list = new ArrayList<>();
        Cursor c = dbHelper.getReadableDatabase().rawQuery(sql, args);
        if (c.moveToFirst()) {
            do {
                Recette r = new Recette(
                        c.getString(c.getColumnIndexOrThrow("titre")),
                        c.getString(c.getColumnIndexOrThrow("categorie")),
                        c.getString(c.getColumnIndexOrThrow("tagRegime")),
                        c.getInt(c.getColumnIndexOrThrow("tempsPreparationMin")),
                        c.getInt(c.getColumnIndexOrThrow("calories")),
                        c.getInt(c.getColumnIndexOrThrow("portionsBase")),
                        c.getString(c.getColumnIndexOrThrow("etapes")),
                        c.getString(c.getColumnIndexOrThrow("emoji"))
                );
                r.setId(c.getInt(c.getColumnIndexOrThrow("id")));
                list.add(r);
            } while (c.moveToNext());
        }
        c.close();
        return list;
    }

    public int insertRecetteAvecIngredients(Recette r, List<IngredientRecette> ingredients) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("titre", r.getTitre());
        cv.put("categorie", r.getCategorie());
        cv.put("tagRegime", r.getTagRegime());
        cv.put("tempsPreparationMin", r.getTempsPreparationMin());
        cv.put("calories", r.getCalories());
        cv.put("portionsBase", r.getPortionsBase());
        cv.put("etapes", r.getEtapes());
        cv.put("emoji", r.getEmoji());
        long recetteId = db.insert(DatabaseHelper.TABLE_RECETTES, null, cv);

        if (recetteId > 0 && ingredients != null) {
            for (IngredientRecette ing : ingredients) {
                ContentValues cvIng = new ContentValues();
                cvIng.put("recetteId", (int) recetteId);
                cvIng.put("nomIngredient", ing.getNomIngredient());
                cvIng.put("quantiteRequise", ing.getQuantiteRequise());
                cvIng.put("unite", ing.getUnite());
                db.insert(DatabaseHelper.TABLE_INGREDIENTS, null, cvIng);
            }
        }
        return (int) recetteId;
    }
}

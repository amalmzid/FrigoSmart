package com.frigosmart.app.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.frigosmart.app.model.ArticlePanier;

import java.util.ArrayList;
import java.util.List;

/**
 * DAO (Data Access Object) pour la table SQLite "panier".
 */
public class PanierDao {

    private final DatabaseHelper dbHelper;

    public PanierDao(Context context) {
        this.dbHelper = DatabaseHelper.getInstance(context);
    }

    public long insertOrUpdate(ArticlePanier article) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ArticlePanier existant = findNonAcheteByName(article.getNomProduit());
        if (existant != null) {
            ContentValues cv = new ContentValues();
            cv.put("quantite", Math.max(existant.getQuantite(), article.getQuantite()));
            cv.put("recetteOrigine", article.getRecetteOrigine());
            return db.update(DatabaseHelper.TABLE_PANIER, cv, "id = ?", new String[]{String.valueOf(existant.getId())});
        }
        ContentValues cv = new ContentValues();
        cv.put("nomProduit", article.getNomProduit());
        cv.put("quantite", article.getQuantite());
        cv.put("unite", article.getUnite());
        cv.put("recetteOrigine", article.getRecetteOrigine());
        cv.put("achete", article.isAchete() ? 1 : 0);
        return db.insert(DatabaseHelper.TABLE_PANIER, null, cv);
    }

    public ArticlePanier findNonAcheteByName(String nomProduit) {
        Cursor c = dbHelper.getReadableDatabase().rawQuery(
                "SELECT * FROM " + DatabaseHelper.TABLE_PANIER + " WHERE LOWER(nomProduit) = LOWER(?) AND achete = 0 LIMIT 1",
                new String[]{nomProduit}
        );
        ArticlePanier a = null;
        if (c.moveToFirst()) {
            a = cursorToPanier(c);
        }
        c.close();
        return a;
    }

    public List<ArticlePanier> getAll() {
        List<ArticlePanier> list = new ArrayList<>();
        Cursor c = dbHelper.getReadableDatabase().rawQuery(
                "SELECT * FROM " + DatabaseHelper.TABLE_PANIER + " ORDER BY achete ASC, id DESC", null
        );
        if (c.moveToFirst()) {
            do {
                list.add(cursorToPanier(c));
            } while (c.moveToNext());
        }
        c.close();
        return list;
    }

    public void updateAchete(int id, boolean achete) {
        ContentValues cv = new ContentValues();
        cv.put("achete", achete ? 1 : 0);
        dbHelper.getWritableDatabase().update(DatabaseHelper.TABLE_PANIER, cv, "id = ?", new String[]{String.valueOf(id)});
    }

    public void delete(int id) {
        dbHelper.getWritableDatabase().delete(DatabaseHelper.TABLE_PANIER, "id = ?", new String[]{String.valueOf(id)});
    }

    public void deleteAchetes() {
        dbHelper.getWritableDatabase().delete(DatabaseHelper.TABLE_PANIER, "achete = 1", null);
    }

    private ArticlePanier cursorToPanier(Cursor c) {
        ArticlePanier a = new ArticlePanier(
                c.getString(c.getColumnIndexOrThrow("nomProduit")),
                c.getDouble(c.getColumnIndexOrThrow("quantite")),
                c.getString(c.getColumnIndexOrThrow("unite")),
                c.getString(c.getColumnIndexOrThrow("recetteOrigine")),
                c.getInt(c.getColumnIndexOrThrow("achete")) == 1
        );
        a.setId(c.getInt(c.getColumnIndexOrThrow("id")));
        return a;
    }
}

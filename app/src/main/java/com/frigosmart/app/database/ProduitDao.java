package com.frigosmart.app.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;

import com.frigosmart.app.model.Produit;

import java.util.ArrayList;
import java.util.List;

/**
 * DAO (Data Access Object) pour la table SQLite "produits".
 */
public class ProduitDao {

    private final DatabaseHelper dbHelper;

    public ProduitDao(Context context) {
        this.dbHelper = DatabaseHelper.getInstance(context);
    }

    public long insert(Produit p) {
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
        return dbHelper.getWritableDatabase().insert(DatabaseHelper.TABLE_PRODUITS, null, cv);
    }

    public void delete(int id) {
        dbHelper.getWritableDatabase().delete(
                DatabaseHelper.TABLE_PRODUITS,
                "id = ?",
                new String[]{String.valueOf(id)}
        );
    }

    public int update(Produit p) {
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
        return dbHelper.getWritableDatabase().update(
                DatabaseHelper.TABLE_PRODUITS,
                cv,
                "id = ?",
                new String[]{String.valueOf(p.getId())}
        );
    }

    public Produit getById(int id) {
        List<Produit> list = queryProduits(
                "SELECT * FROM " + DatabaseHelper.TABLE_PRODUITS + " WHERE id = ? LIMIT 1",
                new String[]{String.valueOf(id)}
        );
        return list.isEmpty() ? null : list.get(0);
    }

    public boolean deduireQuantite(int id, double quantiteUtilisee) {
        Produit p = getById(id);
        if (p == null) return false;
        double restante = Math.round((p.getQuantite() - quantiteUtilisee) * 10.0) / 10.0;
        if (restante <= 0) {
            delete(id);
        } else {
            p.setQuantite(restante);
            update(p);
        }
        return true;
    }

    public List<Produit> getAllProduitsTries() {
        return queryProduits("SELECT * FROM " + DatabaseHelper.TABLE_PRODUITS + " ORDER BY dateExpirationMillis ASC", null);
    }

    public List<Produit> getProduitsParEmplacement(String emplacement) {
        return queryProduits(
                "SELECT * FROM " + DatabaseHelper.TABLE_PRODUITS + " WHERE emplacement = ? ORDER BY dateExpirationMillis ASC",
                new String[]{emplacement}
        );
    }

    public List<Produit> getProduitsProchesExpiration(long limiteMillis) {
        return queryProduits(
                "SELECT * FROM " + DatabaseHelper.TABLE_PRODUITS + " WHERE dateExpirationMillis <= ? ORDER BY dateExpirationMillis ASC",
                new String[]{String.valueOf(limiteMillis)}
        );
    }

    private List<Produit> queryProduits(String sql, String[] args) {
        List<Produit> list = new ArrayList<>();
        Cursor c = dbHelper.getReadableDatabase().rawQuery(sql, args);
        if (c.moveToFirst()) {
            do {
                Produit p = new Produit(
                        c.getString(c.getColumnIndexOrThrow("nom")),
                        c.getString(c.getColumnIndexOrThrow("categorie")),
                        c.getString(c.getColumnIndexOrThrow("emplacement")),
                        c.getDouble(c.getColumnIndexOrThrow("quantite")),
                        c.getString(c.getColumnIndexOrThrow("unite")),
                        c.getLong(c.getColumnIndexOrThrow("dateExpirationMillis")),
                        c.getString(c.getColumnIndexOrThrow("codeBarres")),
                        c.getString(c.getColumnIndexOrThrow("photoUri")),
                        c.getString(c.getColumnIndexOrThrow("emoji"))
                );
                p.setId(c.getInt(c.getColumnIndexOrThrow("id")));
                list.add(p);
            } while (c.moveToNext());
        }
        c.close();
        return list;
    }
}

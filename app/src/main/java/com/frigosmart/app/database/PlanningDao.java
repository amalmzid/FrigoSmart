package com.frigosmart.app.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;

import com.frigosmart.app.model.RepasPlanifie;

import java.util.ArrayList;
import java.util.List;

/**
 * DAO (Data Access Object) pour la table SQLite "repas_planifies" (Planificateur de la semaine).
 */
public class PlanningDao {

    private final DatabaseHelper dbHelper;

    public PlanningDao(Context context) {
        this.dbHelper = DatabaseHelper.getInstance(context);
    }

    public long insert(RepasPlanifie repas) {
        ContentValues cv = new ContentValues();
        cv.put("jourSemaine", repas.getJourSemaine());
        cv.put("moment", repas.getMoment());
        cv.put("recetteId", repas.getRecetteId());
        cv.put("recetteTitre", repas.getRecetteTitre());
        cv.put("recetteEmoji", repas.getRecetteEmoji());
        cv.put("nbPersonnes", repas.getNbPersonnes());
        return dbHelper.getWritableDatabase().insert(DatabaseHelper.TABLE_PLANNING, null, cv);
    }

    public List<RepasPlanifie> getAll() {
        List<RepasPlanifie> list = new ArrayList<>();
        Cursor c = dbHelper.getReadableDatabase().rawQuery(
                "SELECT * FROM " + DatabaseHelper.TABLE_PLANNING + " ORDER BY id ASC", null
        );
        if (c.moveToFirst()) {
            do {
                RepasPlanifie r = new RepasPlanifie(
                        c.getString(c.getColumnIndexOrThrow("jourSemaine")),
                        c.getString(c.getColumnIndexOrThrow("moment")),
                        c.getInt(c.getColumnIndexOrThrow("recetteId")),
                        c.getString(c.getColumnIndexOrThrow("recetteTitre")),
                        c.getString(c.getColumnIndexOrThrow("recetteEmoji")),
                        c.getInt(c.getColumnIndexOrThrow("nbPersonnes"))
                );
                r.setId(c.getInt(c.getColumnIndexOrThrow("id")));
                list.add(r);
            } while (c.moveToNext());
        }
        c.close();
        return list;
    }

    public void delete(int id) {
        dbHelper.getWritableDatabase().delete(
                DatabaseHelper.TABLE_PLANNING,
                "id = ?",
                new String[]{String.valueOf(id)}
        );
    }

    public void clearAll() {
        dbHelper.getWritableDatabase().delete(DatabaseHelper.TABLE_PLANNING, null, null);
    }
}

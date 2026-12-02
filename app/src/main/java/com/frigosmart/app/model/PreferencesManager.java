package com.frigosmart.app.model;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Gestionnaire des préférences utilisateur (prénom, délai d'alerte avant expiration).
 */
public class PreferencesManager {

    private static final String PREF_NAME = "frigosmart_prefs";
    private static final String KEY_PRENOM = "prenom";
    private static final String KEY_DELAI_ALERTE = "delai_alerte_jours";

    private final SharedPreferences prefs;

    public PreferencesManager(Context context) {
        this.prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public String getPrenom() {
        return prefs.getString(KEY_PRENOM, "");
    }

    public void setPrenom(String prenom) {
        prefs.edit().putString(KEY_PRENOM, prenom != null ? prenom.trim() : "").apply();
    }

    public int getDelaiAlerteJours() {
        return prefs.getInt(KEY_DELAI_ALERTE, 3);
    }

    public void setDelaiAlerteJours(int jours) {
        prefs.edit().putInt(KEY_DELAI_ALERTE, Math.max(1, jours)).apply();
    }
}

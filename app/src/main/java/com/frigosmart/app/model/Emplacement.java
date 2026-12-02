package com.frigosmart.app.model;

/**
 * Emplacements de stockage possibles pour les aliments (pas uniquement le frigo).
 */
public enum Emplacement {
    REFRIGERATEUR("Réfrigérateur", "🧊"),
    CONGELATEUR("Congélateur", "❄️"),
    PLACARD("Placard", "🧺"),
    AUTRE("Autre", "🏡");

    private final String libelle;
    private final String emoji;

    Emplacement(String libelle, String emoji) {
        this.libelle = libelle;
        this.emoji = emoji;
    }

    public String getLibelle() {
        return libelle;
    }

    public String getEmoji() {
        return emoji;
    }

    public String getLibelleComplet() {
        return emoji + " " + libelle;
    }
}

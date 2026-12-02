package com.frigosmart.app.model;

/**
 * Catégories de recettes disponibles dans FrigoSmart.
 */
public enum CategorieRecette {
    SALE("Salé", "🍲"),
    SUCRE("Sucré", "🍓"),
    REGIME("Régime", "🥗");

    private final String libelle;
    private final String emoji;

    CategorieRecette(String libelle, String emoji) {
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

package com.frigosmart.app.model;

/**
 * Statut d'expiration d'un aliment pour l'alerte visuelle et la priorité de consommation.
 */
public enum StatutExpiration {
    FRAIS("Frais", "🌿"),
    PRIORITAIRE("À consommer vite", "⏰"),
    EXPIRE("Expiré", "⚠️");

    private final String libelle;
    private final String emoji;

    StatutExpiration(String libelle, String emoji) {
        this.libelle = libelle;
        this.emoji = emoji;
    }

    public String getLibelle() {
        return libelle;
    }

    public String getEmoji() {
        return emoji;
    }
}

package com.frigosmart.app.model;

/**
 * Modèle représentant un aliment stocké (Réfrigérateur, Congélateur, Placard ou Autre).
 */
public class Produit {

    private int id;
    private String nom;
    private String categorie;
    private String emplacement;
    private double quantite;
    private String unite;
    private long dateExpirationMillis;
    private String codeBarres;
    private String photoUri;
    private String emoji;

    public Produit(String nom, String categorie, String emplacement, double quantite,
                   String unite, long dateExpirationMillis, String codeBarres,
                   String photoUri, String emoji) {
        this.nom = nom;
        this.categorie = categorie;
        this.emplacement = emplacement;
        this.quantite = quantite;
        this.unite = unite;
        this.dateExpirationMillis = dateExpirationMillis;
        this.codeBarres = codeBarres;
        this.photoUri = photoUri;
        this.emoji = emoji;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getCategorie() { return categorie; }
    public void setCategorie(String categorie) { this.categorie = categorie; }

    public String getEmplacement() { return emplacement; }
    public void setEmplacement(String emplacement) { this.emplacement = emplacement; }

    public double getQuantite() { return quantite; }
    public void setQuantite(double quantite) { this.quantite = quantite; }

    public String getUnite() { return unite; }
    public void setUnite(String unite) { this.unite = unite; }

    public long getDateExpirationMillis() { return dateExpirationMillis; }
    public void setDateExpirationMillis(long dateExpirationMillis) { this.dateExpirationMillis = dateExpirationMillis; }

    public String getCodeBarres() { return codeBarres; }
    public void setCodeBarres(String codeBarres) { this.codeBarres = codeBarres; }

    public String getPhotoUri() { return photoUri; }
    public void setPhotoUri(String photoUri) { this.photoUri = photoUri; }

    public String getEmoji() { return emoji != null && !emoji.isEmpty() ? emoji : "🍽️"; }
    public void setEmoji(String emoji) { this.emoji = emoji; }

    public Emplacement getEmplacementEnum() {
        try {
            return Emplacement.valueOf(emplacement);
        } catch (Exception e) {
            return Emplacement.AUTRE;
        }
    }
}

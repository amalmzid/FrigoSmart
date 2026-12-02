package com.frigosmart.app.model;

/**
 * Modèle représentant un article dans le panier de courses.
 */
public class ArticlePanier {

    private int id;
    private String nomProduit;
    private double quantite;
    private String unite;
    private String recetteOrigine;
    private boolean achete;

    public ArticlePanier(String nomProduit, double quantite, String unite, String recetteOrigine, boolean achete) {
        this.nomProduit = nomProduit;
        this.quantite = quantite;
        this.unite = unite;
        this.recetteOrigine = recetteOrigine;
        this.achete = achete;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNomProduit() { return nomProduit; }
    public void setNomProduit(String nomProduit) { this.nomProduit = nomProduit; }

    public double getQuantite() { return quantite; }
    public void setQuantite(double quantite) { this.quantite = quantite; }

    public String getUnite() { return unite; }
    public void setUnite(String unite) { this.unite = unite; }

    public String getRecetteOrigine() { return recetteOrigine; }
    public void setRecetteOrigine(String recetteOrigine) { this.recetteOrigine = recetteOrigine; }

    public boolean isAchete() { return achete; }
    public void setAchete(boolean achete) { this.achete = achete; }
}

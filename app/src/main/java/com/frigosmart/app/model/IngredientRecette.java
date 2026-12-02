package com.frigosmart.app.model;

/**
 * Modèle représentant un ingrédient requis pour une recette (quantité pour portionsBase personnes).
 */
public class IngredientRecette {

    private int id;
    private int recetteId;
    private String nomIngredient;
    private double quantiteRequise;
    private String unite;

    public IngredientRecette(int recetteId, String nomIngredient, double quantiteRequise, String unite) {
        this.recetteId = recetteId;
        this.nomIngredient = nomIngredient;
        this.quantiteRequise = quantiteRequise;
        this.unite = unite;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getRecetteId() { return recetteId; }
    public void setRecetteId(int recetteId) { this.recetteId = recetteId; }

    public String getNomIngredient() { return nomIngredient; }
    public void setNomIngredient(String nomIngredient) { this.nomIngredient = nomIngredient; }

    public double getQuantiteRequise() { return quantiteRequise; }
    public void setQuantiteRequise(double quantiteRequise) { this.quantiteRequise = quantiteRequise; }

    public String getUnite() { return unite; }
    public void setUnite(String unite) { this.unite = unite; }
}

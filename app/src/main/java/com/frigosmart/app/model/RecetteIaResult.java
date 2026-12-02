package com.frigosmart.app.model;

import java.util.List;

/**
 * Modèle regroupant une recette générée par l'IA (OpenRouter) et sa liste d'ingrédients.
 */
public class RecetteIaResult {

    private final Recette recette;
    private final List<IngredientRecette> ingredients;
    private final boolean modeDemo;

    public RecetteIaResult(Recette recette, List<IngredientRecette> ingredients, boolean modeDemo) {
        this.recette = recette;
        this.ingredients = ingredients;
        this.modeDemo = modeDemo;
    }

    public Recette getRecette() { return recette; }
    public List<IngredientRecette> getIngredients() { return ingredients; }
    public boolean isModeDemo() { return modeDemo; }
}

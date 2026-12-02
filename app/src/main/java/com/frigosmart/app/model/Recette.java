package com.frigosmart.app.model;

/**
 * Modèle représentant une recette catégorisée en Salé, Sucré ou Régime,
 * avec un nombre de personnes de base (portionsBase) pour adapter les quantités.
 */
public class Recette {

    private int id;
    private String titre;
    private String categorie; // SALE, SUCRE, REGIME
    private String tagRegime;
    private int tempsPreparationMin;
    private int calories;
    private int portionsBase; // Ex: recette définie pour 2 personnes par défaut
    private String etapes;
    private String emoji;

    public Recette(String titre, String categorie, String tagRegime,
                   int tempsPreparationMin, int calories, int portionsBase,
                   String etapes, String emoji) {
        this.titre = titre;
        this.categorie = categorie;
        this.tagRegime = tagRegime;
        this.tempsPreparationMin = tempsPreparationMin;
        this.calories = calories;
        this.portionsBase = portionsBase > 0 ? portionsBase : 1;
        this.etapes = etapes;
        this.emoji = emoji;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }

    public String getCategorie() { return categorie; }
    public void setCategorie(String categorie) { this.categorie = categorie; }

    public String getTagRegime() { return tagRegime; }
    public void setTagRegime(String tagRegime) { this.tagRegime = tagRegime; }

    public int getTempsPreparationMin() { return tempsPreparationMin; }
    public void setTempsPreparationMin(int tempsPreparationMin) { this.tempsPreparationMin = tempsPreparationMin; }

    public int getCalories() { return calories; }
    public void setCalories(int calories) { this.calories = calories; }

    public int getPortionsBase() { return portionsBase; }
    public void setPortionsBase(int portionsBase) { this.portionsBase = portionsBase > 0 ? portionsBase : 1; }

    public String getEtapes() { return etapes; }
    public void setEtapes(String etapes) { this.etapes = etapes; }

    public String getEmoji() { return emoji != null && !emoji.isEmpty() ? emoji : "👩‍🍳"; }
    public void setEmoji(String emoji) { this.emoji = emoji; }

    public CategorieRecette getCategorieEnum() {
        try {
            return CategorieRecette.valueOf(categorie);
        } catch (Exception e) {
            return CategorieRecette.SALE;
        }
    }
}

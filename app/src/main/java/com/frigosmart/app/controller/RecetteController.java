package com.frigosmart.app.controller;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import com.frigosmart.app.database.DatabaseHelper;
import com.frigosmart.app.database.PanierDao;
import com.frigosmart.app.database.ProduitDao;
import com.frigosmart.app.database.RecetteDao;
import com.frigosmart.app.model.ArticlePanier;
import com.frigosmart.app.model.IngredientRecette;
import com.frigosmart.app.model.Produit;
import com.frigosmart.app.model.Recette;

import java.util.ArrayList;
import java.util.List;

/**
 * Controller métier pour les recettes (Salé, Sucré, Régime) adaptées au nombre de personnes,
 * utilisant RecetteDao, ProduitDao et PanierDao.
 */
public class RecetteController {

    public static class RecetteResume {
        public final Recette recette;
        public final int nbDisponibles;
        public final int nbTotal;

        public RecetteResume(Recette recette, int nbDisponibles, int nbTotal) {
            this.recette = recette;
            this.nbDisponibles = nbDisponibles;
            this.nbTotal = nbTotal;
        }
    }

    public static class IngredientStatut {
        public final IngredientRecette ingredient;
        public final double quantiteRequiseAdaptee;
        public final double quantiteEnStock;
        public final double quantiteManquante;
        public final boolean disponibleComplet;
        public final String emplacementStock;

        public IngredientStatut(IngredientRecette ingredient, double quantiteRequiseAdaptee,
                                double quantiteEnStock, double quantiteManquante,
                                boolean disponibleComplet, String emplacementStock) {
            this.ingredient = ingredient;
            this.quantiteRequiseAdaptee = quantiteRequiseAdaptee;
            this.quantiteEnStock = quantiteEnStock;
            this.quantiteManquante = quantiteManquante;
            this.disponibleComplet = disponibleComplet;
            this.emplacementStock = emplacementStock;
        }
    }

    public interface RecettesCallback {
        void onResult(List<RecetteResume> resumes);
    }

    public interface DetailRecetteCallback {
        void onResult(Recette recette, List<IngredientStatut> statuts);
    }

    public interface PanierAjoutCallback {
        void onAdded(int nbAjoutes);
    }

    private final RecetteDao recetteDao;
    private final ProduitDao produitDao;
    private final PanierDao panierDao;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public RecetteController(Context context) {
        this.recetteDao = new RecetteDao(context);
        this.produitDao = new ProduitDao(context);
        this.panierDao = new PanierDao(context);
    }

    public void chargerRecettesParCategorie(String categorie, int nbPersonnes, RecettesCallback callback) {
        DatabaseHelper.dbExecutor.execute(() -> {
            List<Recette> recettes = recetteDao.getRecettesParCategorie(categorie);
            List<Produit> stock = produitDao.getAllProduitsTries();
            List<RecetteResume> resumes = new ArrayList<>();

            for (Recette r : recettes) {
                List<IngredientRecette> ings = recetteDao.getIngredientsForRecette(r.getId());
                double facteur = (double) nbPersonnes / r.getPortionsBase();
                int dispo = 0;
                for (IngredientRecette ing : ings) {
                    double qteRequise = arrondir(ing.getQuantiteRequise() * facteur);
                    Produit trouve = trouverDansStock(ing.getNomIngredient(), stock);
                    if (trouve != null && trouve.getQuantite() >= qteRequise) {
                        dispo++;
                    }
                }
                resumes.add(new RecetteResume(r, dispo, ings.size()));
            }
            mainHandler.post(() -> callback.onResult(resumes));
        });
    }

    public void chargerDetailRecette(int recetteId, int nbPersonnes, DetailRecetteCallback callback) {
        DatabaseHelper.dbExecutor.execute(() -> {
            Recette recette = recetteDao.getRecetteById(recetteId);
            if (recette == null) {
                mainHandler.post(() -> callback.onResult(null, new ArrayList<>()));
                return;
            }
            List<IngredientRecette> ings = recetteDao.getIngredientsForRecette(recetteId);
            List<Produit> stock = produitDao.getAllProduitsTries();
            List<IngredientStatut> statuts = new ArrayList<>();
            double facteur = (double) nbPersonnes / recette.getPortionsBase();

            for (IngredientRecette ing : ings) {
                double req = arrondir(ing.getQuantiteRequise() * facteur);
                Produit trouve = trouverDansStock(ing.getNomIngredient(), stock);
                if (trouve != null) {
                    double enStock = trouve.getQuantite();
                    double manque = arrondir(Math.max(0, req - enStock));
                    boolean ok = manque <= 0;
                    statuts.add(new IngredientStatut(
                            ing, req, enStock, manque, ok,
                            trouve.getEmplacementEnum().getLibelleComplet()
                    ));
                } else {
                    statuts.add(new IngredientStatut(ing, req, 0, req, false, ""));
                }
            }
            mainHandler.post(() -> callback.onResult(recette, statuts));
        });
    }

    public void ajouterIngredientAuPanier(IngredientStatut statut, String titreRecette, Runnable onDone) {
        DatabaseHelper.dbExecutor.execute(() -> {
            double qte = statut.quantiteManquante > 0 ? statut.quantiteManquante : statut.quantiteRequiseAdaptee;
            panierDao.insertOrUpdate(new ArticlePanier(
                    statut.ingredient.getNomIngredient(),
                    qte,
                    statut.ingredient.getUnite(),
                    titreRecette,
                    false
            ));
            if (onDone != null) mainHandler.post(onDone);
        });
    }

    public void ajouterManquantsAuPanier(List<IngredientStatut> statuts, String titreRecette, PanierAjoutCallback callback) {
        DatabaseHelper.dbExecutor.execute(() -> {
            int ajoutes = 0;
            for (IngredientStatut s : statuts) {
                if (!s.disponibleComplet && s.quantiteManquante > 0) {
                    panierDao.insertOrUpdate(new ArticlePanier(
                            s.ingredient.getNomIngredient(),
                            s.quantiteManquante,
                            s.ingredient.getUnite(),
                            titreRecette,
                            false
                    ));
                    ajoutes++;
                }
            }
            int finalAjoutes = ajoutes;
            mainHandler.post(() -> callback.onAdded(finalAjoutes));
        });
    }

    /**
     * Déduit automatiquement du stock SQLite les quantités utilisées lors de la préparation.
     */
    public void cuisinerRecette(List<IngredientStatut> statuts, PanierAjoutCallback callback) {
        DatabaseHelper.dbExecutor.execute(() -> {
            List<Produit> stock = produitDao.getAllProduitsTries();
            int deduits = 0;
            for (IngredientStatut s : statuts) {
                Produit trouve = trouverDansStock(s.ingredient.getNomIngredient(), stock);
                if (trouve != null) {
                    if (produitDao.deduireQuantite(trouve.getId(), s.quantiteRequiseAdaptee)) {
                        deduits++;
                    }
                }
            }
            int finalDeduits = deduits;
            mainHandler.post(() -> callback.onAdded(finalDeduits));
        });
    }

    private Produit trouverDansStock(String nomIngredient, List<Produit> stock) {
        if (nomIngredient == null) return null;
        String cible = nomIngredient.toLowerCase().trim();
        for (Produit p : stock) {
            if (p.getQuantite() <= 0) continue;
            String nomStock = p.getNom().toLowerCase().trim();
            if (nomStock.contains(cible) || cible.contains(nomStock)) {
                return p;
            }
        }
        return null;
    }

    private double arrondir(double val) {
        return Math.round(val * 10.0) / 10.0;
    }
}

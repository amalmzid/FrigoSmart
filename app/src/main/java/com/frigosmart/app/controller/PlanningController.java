package com.frigosmart.app.controller;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import com.frigosmart.app.database.DatabaseHelper;
import com.frigosmart.app.database.PanierDao;
import com.frigosmart.app.database.PlanningDao;
import com.frigosmart.app.database.ProduitDao;
import com.frigosmart.app.database.RecetteDao;
import com.frigosmart.app.model.ArticlePanier;
import com.frigosmart.app.model.IngredientRecette;
import com.frigosmart.app.model.Produit;
import com.frigosmart.app.model.Recette;
import com.frigosmart.app.model.RepasPlanifie;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Controller métier pour le Planificateur de repas de la semaine (Lundi -> Dimanche, Midi / Soir)
 * et la génération automatique de la liste de courses globale.
 */
public class PlanningController {

    public interface PlanningCallback {
        void onResult(List<RepasPlanifie> repas);
    }

    public interface RecettesListeCallback {
        void onResult(List<Recette> recettes);
    }

    public interface PanierGenereCallback {
        void onGenerated(int nbArticlesAjoutes);
    }

    private final PlanningDao planningDao;
    private final RecetteDao recetteDao;
    private final ProduitDao produitDao;
    private final PanierDao panierDao;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public PlanningController(Context context) {
        this.planningDao = new PlanningDao(context);
        this.recetteDao = new RecetteDao(context);
        this.produitDao = new ProduitDao(context);
        this.panierDao = new PanierDao(context);
    }

    public void chargerPlanning(PlanningCallback callback) {
        DatabaseHelper.dbExecutor.execute(() -> {
            List<RepasPlanifie> list = planningDao.getAll();
            mainHandler.post(() -> callback.onResult(list));
        });
    }

    public void chargerToutesRecettes(RecettesListeCallback callback) {
        DatabaseHelper.dbExecutor.execute(() -> {
            List<Recette> list = recetteDao.getAllRecettes();
            mainHandler.post(() -> callback.onResult(list));
        });
    }

    public void ajouterRepas(RepasPlanifie repas, Runnable onDone) {
        DatabaseHelper.dbExecutor.execute(() -> {
            planningDao.insert(repas);
            if (onDone != null) mainHandler.post(onDone);
        });
    }

    public void supprimerRepas(int id, Runnable onDone) {
        DatabaseHelper.dbExecutor.execute(() -> {
            planningDao.delete(id);
            if (onDone != null) mainHandler.post(onDone);
        });
    }

    /**
     * Calcule tous les ingrédients nécessaires pour les repas de la semaine,
     * soustrait ce qui existe déjà en stock, et ajoute les manquants au panier.
     */
    public void genererListeCoursesSemaine(PanierGenereCallback callback) {
        DatabaseHelper.dbExecutor.execute(() -> {
            List<RepasPlanifie> repasList = planningDao.getAll();
            List<Produit> stock = produitDao.getAllProduitsTries();

            // Cumul des besoins par ingrédient (clé = nom en minuscules)
            Map<String, Double> besoinsQte = new HashMap<>();
            Map<String, String> besoinsNom = new HashMap<>();
            Map<String, String> besoinsUnite = new HashMap<>();

            for (RepasPlanifie repas : repasList) {
                Recette r = recetteDao.getRecetteById(repas.getRecetteId());
                if (r == null) continue;
                double facteur = (double) repas.getNbPersonnes() / r.getPortionsBase();
                List<IngredientRecette> ings = recetteDao.getIngredientsForRecette(r.getId());
                for (IngredientRecette ing : ings) {
                    String cle = ing.getNomIngredient().toLowerCase().trim();
                    double qte = ing.getQuantiteRequise() * facteur;
                    besoinsQte.put(cle, (besoinsQte.containsKey(cle) ? besoinsQte.get(cle) : 0.0) + qte);
                    besoinsNom.put(cle, ing.getNomIngredient());
                    besoinsUnite.put(cle, ing.getUnite());
                }
            }

            int ajoutes = 0;
            for (String cle : besoinsQte.keySet()) {
                double totalRequis = Math.round(besoinsQte.get(cle) * 10.0) / 10.0;
                double enStock = trouverQuantiteStock(cle, stock);
                double manque = Math.round(Math.max(0, totalRequis - enStock) * 10.0) / 10.0;
                if (manque > 0) {
                    panierDao.insertOrUpdate(new ArticlePanier(
                            besoinsNom.get(cle),
                            manque,
                            besoinsUnite.get(cle),
                            "Planning de la semaine",
                            false
                    ));
                    ajoutes++;
                }
            }

            int finalAjoutes = ajoutes;
            mainHandler.post(() -> callback.onGenerated(finalAjoutes));
        });
    }

    private double trouverQuantiteStock(String cleIngredient, List<Produit> stock) {
        double total = 0;
        for (Produit p : stock) {
            if (p.getQuantite() <= 0) continue;
            String nomStock = p.getNom().toLowerCase().trim();
            if (nomStock.contains(cleIngredient) || cleIngredient.contains(nomStock)) {
                total += p.getQuantite();
            }
        }
        return total;
    }
}

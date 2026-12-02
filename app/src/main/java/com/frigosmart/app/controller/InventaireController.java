package com.frigosmart.app.controller;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import com.frigosmart.app.database.DatabaseHelper;
import com.frigosmart.app.database.ProduitDao;
import com.frigosmart.app.model.Emplacement;
import com.frigosmart.app.model.Produit;
import com.frigosmart.app.model.StatutExpiration;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Controller métier pour la gestion de l'inventaire via ProduitDao.
 */
public class InventaireController {

    public interface ProduitsCallback {
        void onResult(List<Produit> produits);
    }

    public interface ProduitUniqueCallback {
        void onResult(Produit produit);
    }

    private final ProduitDao produitDao;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public InventaireController(Context context) {
        this.produitDao = new ProduitDao(context);
    }

    public void chargerProduits(String filtreEmplacement, boolean uniquementPrioritaires, ProduitsCallback callback) {
        DatabaseHelper.dbExecutor.execute(() -> {
            List<Produit> result;
            if (uniquementPrioritaires) {
                long limite = System.currentTimeMillis() + TimeUnit.DAYS.toMillis(3);
                result = produitDao.getProduitsProchesExpiration(limite);
            } else if (filtreEmplacement != null && !filtreEmplacement.isEmpty()) {
                result = produitDao.getProduitsParEmplacement(filtreEmplacement);
            } else {
                result = produitDao.getAllProduitsTries();
            }
            mainHandler.post(() -> callback.onResult(result));
        });
    }

    public void ajouterProduit(Produit produit, Runnable onSuccess) {
        DatabaseHelper.dbExecutor.execute(() -> {
            produitDao.insert(produit);
            if (onSuccess != null) mainHandler.post(onSuccess);
        });
    }

    public void supprimerProduit(Produit produit, Runnable onSuccess) {
        DatabaseHelper.dbExecutor.execute(() -> {
            produitDao.delete(produit.getId());
            if (onSuccess != null) mainHandler.post(onSuccess);
        });
    }

    public void modifierProduit(Produit produit, Runnable onSuccess) {
        DatabaseHelper.dbExecutor.execute(() -> {
            produitDao.update(produit);
            if (onSuccess != null) mainHandler.post(onSuccess);
        });
    }

    public void chargerProduitParId(int id, ProduitUniqueCallback callback) {
        DatabaseHelper.dbExecutor.execute(() -> {
            Produit p = produitDao.getById(id);
            mainHandler.post(() -> callback.onResult(p));
        });
    }

    public static StatutExpiration calculerStatut(long dateExpirationMillis) {
        long jours = joursRestants(dateExpirationMillis);
        if (jours < 0) return StatutExpiration.EXPIRE;
        if (jours <= 3) return StatutExpiration.PRIORITAIRE;
        return StatutExpiration.FRAIS;
    }

    public static long joursRestants(long dateExpirationMillis) {
        long diff = dateExpirationMillis - System.currentTimeMillis();
        return TimeUnit.MILLISECONDS.toDays(diff);
    }

    public static String devinerEmoji(String nomProduit) {
        if (nomProduit == null) return "🍽️";
        String n = nomProduit.toLowerCase();
        if (n.contains("lait")) return "🥛";
        if (n.contains("œuf") || n.contains("oeuf")) return "🥚";
        if (n.contains("yaourt")) return "🍦";
        if (n.contains("tomate")) return "🍅";
        if (n.contains("poulet") || n.contains("viande")) return "🍗";
        if (n.contains("banane")) return "🍌";
        if (n.contains("pâte") || n.contains("pate")) return "🍝";
        if (n.contains("farine")) return "🌾";
        if (n.contains("fromage")) return "🧀";
        if (n.contains("pomme")) return "🍎";
        return "🥗";
    }

    public static Emplacement emplacementParDefaut(String nomProduit) {
        if (nomProduit == null) return Emplacement.REFRIGERATEUR;
        String n = nomProduit.toLowerCase();
        if (n.contains("pâte") || n.contains("farine") || n.contains("sucre") || n.contains("flocon")) {
            return Emplacement.PLACARD;
        }
        if (n.contains("surgel") || n.contains("glace")) {
            return Emplacement.CONGELATEUR;
        }
        return Emplacement.REFRIGERATEUR;
    }
}

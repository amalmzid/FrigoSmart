package com.frigosmart.app.controller;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import com.frigosmart.app.database.DatabaseHelper;
import com.frigosmart.app.database.PanierDao;
import com.frigosmart.app.database.ProduitDao;
import com.frigosmart.app.model.ArticlePanier;
import com.frigosmart.app.model.Produit;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Controller métier pour le panier de courses via PanierDao et ProduitDao.
 */
public class PanierController {

    public interface PanierCallback {
        void onResult(List<ArticlePanier> articles);
    }

    public interface TransfertCallback {
        void onTransferred(int count);
    }

    private final PanierDao panierDao;
    private final ProduitDao produitDao;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public PanierController(Context context) {
        this.panierDao = new PanierDao(context);
        this.produitDao = new ProduitDao(context);
    }

    public void chargerPanier(PanierCallback callback) {
        DatabaseHelper.dbExecutor.execute(() -> {
            List<ArticlePanier> list = panierDao.getAll();
            mainHandler.post(() -> callback.onResult(list));
        });
    }

    public void setAchete(ArticlePanier article, boolean achete, Runnable onDone) {
        DatabaseHelper.dbExecutor.execute(() -> {
            article.setAchete(achete);
            panierDao.updateAchete(article.getId(), achete);
            if (onDone != null) mainHandler.post(onDone);
        });
    }

    public void supprimerArticle(ArticlePanier article, Runnable onDone) {
        DatabaseHelper.dbExecutor.execute(() -> {
            panierDao.delete(article.getId());
            if (onDone != null) mainHandler.post(onDone);
        });
    }

    public void transfererAchetesVersStock(TransfertCallback callback) {
        DatabaseHelper.dbExecutor.execute(() -> {
            List<ArticlePanier> list = panierDao.getAll();
            int count = 0;
            long defaultExp = System.currentTimeMillis() + TimeUnit.DAYS.toMillis(7);

            for (ArticlePanier a : list) {
                if (a.isAchete()) {
                    Produit p = new Produit(
                            a.getNomProduit(),
                            "Courses",
                            InventaireController.emplacementParDefaut(a.getNomProduit()).name(),
                            a.getQuantite(),
                            a.getUnite(),
                            defaultExp,
                            "",
                            "",
                            InventaireController.devinerEmoji(a.getNomProduit())
                    );
                    produitDao.insert(p);
                    count++;
                }
            }
            panierDao.deleteAchetes();
            int finalCount = count;
            mainHandler.post(() -> callback.onTransferred(finalCount));
        });
    }
}

package com.frigosmart.app.controller;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.frigosmart.app.database.ProduitDao;
import com.frigosmart.app.model.PreferencesManager;
import com.frigosmart.app.model.Produit;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Worker WorkManager vérifiant périodiquement les aliments proches de l'expiration via ProduitDao.
 */
public class ExpirationWorker extends Worker {

    public ExpirationWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        ProduitDao produitDao = new ProduitDao(getApplicationContext());
        int delai = new PreferencesManager(getApplicationContext()).getDelaiAlerteJours();
        long limite = System.currentTimeMillis() + TimeUnit.DAYS.toMillis(delai);
        List<Produit> prioritaires = produitDao.getProduitsProchesExpiration(limite);

        if (prioritaires != null && !prioritaires.isEmpty()) {
            StringBuilder sb = new StringBuilder();
            int max = Math.min(3, prioritaires.size());
            for (int i = 0; i < max; i++) {
                if (i > 0) sb.append(", ");
                sb.append(prioritaires.get(i).getNom());
            }
            if (prioritaires.size() > 3) sb.append("...");
            NotificationHelper.envoyerNotification(
                    getApplicationContext(),
                    "⏰ FrigoSmart : aliments à consommer vite !",
                    prioritaires.size() + " produit(s) expirent bientôt : " + sb
            );
        }
        return Result.success();
    }
}

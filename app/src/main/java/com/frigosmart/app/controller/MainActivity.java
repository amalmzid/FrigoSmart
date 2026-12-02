package com.frigosmart.app.controller;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import com.frigosmart.app.R;
import com.frigosmart.app.database.DatabaseHelper;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.concurrent.TimeUnit;

/**
 * Contrôleur principal gérant la navigation (Accueil, Stock, Recettes, Panier) et la base SQLite.
 */
public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        DatabaseHelper.getInstance(this);
        NotificationHelper.creerCanal(this);
        demanderPermissionNotification();
        planifierVerificationExpiration();

        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);
        bottomNav.setOnItemSelectedListener(item -> {
            Fragment selected = null;
            int id = item.getItemId();
            if (id == R.id.nav_accueil) {
                selected = new AccueilFragment();
            } else if (id == R.id.nav_inventaire) {
                selected = new InventaireFragment();
            } else if (id == R.id.nav_recettes) {
                selected = new RecettesFragment();
            } else if (id == R.id.nav_panier) {
                selected = new PanierFragment();
            } else if (id == R.id.nav_profil) {
                selected = new ProfilFragment();
            }
            if (selected != null) {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragmentContainer, selected)
                        .commit();
            }
            return true;
        });

        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragmentContainer, new AccueilFragment())
                    .commit();
        }
    }

    private void demanderPermissionNotification() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS}, 101);
            }
        }
    }

    private void planifierVerificationExpiration() {
        PeriodicWorkRequest request = new PeriodicWorkRequest.Builder(
                ExpirationWorker.class, 12, TimeUnit.HOURS)
                .build();

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
                "frigosmart_expiration_work",
                ExistingPeriodicWorkPolicy.KEEP,
                request
        );
    }
}

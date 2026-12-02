package com.frigosmart.app.controller;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.frigosmart.app.R;
import com.frigosmart.app.database.DatabaseHelper;
import com.frigosmart.app.database.ProduitDao;
import com.frigosmart.app.database.RecetteDao;
import com.frigosmart.app.model.IngredientRecette;
import com.frigosmart.app.model.PreferencesManager;
import com.frigosmart.app.model.Produit;
import com.frigosmart.app.model.Recette;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Fragment Dashboard (Accueil) inspiré du style nudge. :
 * Recette du jour, aliments à consommer vite (BIENTÔT), et statistiques du stock.
 */
public class AccueilFragment extends Fragment {

    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private int featuredRecetteId = -1;

    private TextView tvBonjour, tvRecetteTitre, tvRecetteIngredients, tvRecetteEmoji;
    private TextView tvUrgentsListe, tvTotalProduits, tvNbZones;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_accueil, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tvBonjour = view.findViewById(R.id.tvAccueilBonjour);
        tvRecetteTitre = view.findViewById(R.id.tvAccueilRecetteTitre);
        tvRecetteIngredients = view.findViewById(R.id.tvAccueilRecetteIngredients);
        tvRecetteEmoji = view.findViewById(R.id.tvAccueilRecetteEmoji);
        tvUrgentsListe = view.findViewById(R.id.tvAccueilUrgentsListe);
        tvTotalProduits = view.findViewById(R.id.tvAccueilTotalProduits);
        tvNbZones = view.findViewById(R.id.tvAccueilNbUrgents);

        LinearLayout cardRecette = view.findViewById(R.id.cardRecetteDuJour);
        LinearLayout cardUrgents = view.findViewById(R.id.cardUrgents);
        LinearLayout btnRoutines = view.findViewById(R.id.btnRoutineRecettes);
        LinearLayout btnPlanning = view.findViewById(R.id.btnOuvrirPlanning);

        cardRecette.setOnClickListener(v -> {
            if (featuredRecetteId != -1) {
                Intent intent = new Intent(requireContext(), DetailRecetteActivity.class);
                intent.putExtra(DetailRecetteActivity.EXTRA_RECETTE_ID, featuredRecetteId);
                startActivity(intent);
            }
        });

        cardUrgents.setOnClickListener(v -> navTo(R.id.nav_inventaire));
        btnRoutines.setOnClickListener(v -> navTo(R.id.nav_recettes));
        btnPlanning.setOnClickListener(v -> startActivity(new Intent(requireContext(), PlanningSemaineActivity.class)));
    }

    @Override
    public void onResume() {
        super.onResume();
        String prenom = new PreferencesManager(requireContext()).getPrenom();
        tvBonjour.setText(prenom.isEmpty() ? "Bonjour 👋" : "Bonjour, " + prenom + " 👋");
        chargerDashboard();
    }

    private void navTo(int menuItemId) {
        if (getActivity() != null) {
            BottomNavigationView nav = getActivity().findViewById(R.id.bottomNavigation);
            if (nav != null) nav.setSelectedItemId(menuItemId);
        }
    }

    private void chargerDashboard() {
        ProduitDao produitDao = new ProduitDao(requireContext());
        RecetteDao recetteDao = new RecetteDao(requireContext());
        DatabaseHelper.dbExecutor.execute(() -> {
            List<Produit> tous = produitDao.getAllProduitsTries();
            long limite = System.currentTimeMillis() + TimeUnit.DAYS.toMillis(3);
            List<Produit> urgents = produitDao.getProduitsProchesExpiration(limite);
            List<Recette> recettes = recetteDao.getAllRecettes();

            Recette miseEnAvant = recettes.isEmpty() ? null : recettes.get(0);
            List<IngredientRecette> ings = miseEnAvant != null
                    ? recetteDao.getIngredientsForRecette(miseEnAvant.getId())
                    : null;

            mainHandler.post(() -> {
                tvTotalProduits.setText(tous.size() + " 🧊");
                tvNbZones.setText("4 🧺");

                if (urgents.isEmpty()) {
                    tvUrgentsListe.setText("Tout est frais ! Aucun produit urgent 🌿");
                } else {
                    StringBuilder sb = new StringBuilder();
                    int max = Math.min(3, urgents.size());
                    for (int i = 0; i < max; i++) {
                        Produit p = urgents.get(i);
                        if (i > 0) sb.append("\n");
                        sb.append(p.getEmoji()).append(" ").append(p.getNom());
                    }
                    tvUrgentsListe.setText(sb.toString());
                }

                if (miseEnAvant != null) {
                    featuredRecetteId = miseEnAvant.getId();
                    tvRecetteTitre.setText(miseEnAvant.getTitre());
                    tvRecetteEmoji.setText(miseEnAvant.getEmoji());
                    if (ings != null && !ings.isEmpty()) {
                        StringBuilder sbIng = new StringBuilder();
                        int max = Math.min(4, ings.size());
                        for (int i = 0; i < max; i++) {
                            if (i > 0) sbIng.append("\n");
                            sbIng.append(ings.get(i).getNomIngredient());
                        }
                        tvRecetteIngredients.setText(sbIng.toString());
                    }
                }
            });
        });
    }
}

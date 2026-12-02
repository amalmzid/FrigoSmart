package com.frigosmart.app.controller;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.frigosmart.app.BuildConfig;
import com.frigosmart.app.R;
import com.frigosmart.app.api.OpenRouterRecipeService;
import com.frigosmart.app.database.DatabaseHelper;
import com.frigosmart.app.database.ProduitDao;
import com.frigosmart.app.database.RecetteDao;
import com.frigosmart.app.model.CategorieRecette;
import com.frigosmart.app.model.IngredientRecette;
import com.frigosmart.app.model.Produit;
import com.frigosmart.app.model.RecetteIaResult;
import com.google.android.material.button.MaterialButton;

import java.util.List;

/**
 * Activity Controller permettant de générer une recette sur-mesure via OpenRouter IA
 * à partir des aliments du stock, du nombre de personnes, de la catégorie et des allergies.
 */
public class AiRecetteActivity extends AppCompatActivity {

    private int nbPersonnes = 2;
    private RecetteIaResult dernierResultat;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ai_recette);

        ImageButton btnRetour = findViewById(R.id.btnRetourAi);
        Spinner spCategorie = findViewById(R.id.spinnerAiCategorie);
        TextView btnMoins = findViewById(R.id.btnAiMoins);
        TextView btnPlus = findViewById(R.id.btnAiPlus);
        TextView tvPersonnes = findViewById(R.id.tvAiPersonnes);
        EditText etAllergies = findViewById(R.id.etAiAllergies);
        MaterialButton btnGenerer = findViewById(R.id.btnLancerGenerationAi);
        ProgressBar progress = findViewById(R.id.progressAi);

        LinearLayout cardResultat = findViewById(R.id.cardResultatAi);
        TextView tvBadge = findViewById(R.id.tvAiBadgeMode);
        TextView tvTitre = findViewById(R.id.tvAiTitre);
        TextView tvMeta = findViewById(R.id.tvAiMeta);
        TextView tvIngredients = findViewById(R.id.tvAiIngredients);
        TextView tvEtapes = findViewById(R.id.tvAiEtapes);
        MaterialButton btnSauvegarder = findViewById(R.id.btnSauvegarderAi);

        btnRetour.setOnClickListener(v -> finish());

        CategorieRecette[] cats = CategorieRecette.values();
        String[] labels = new String[cats.length];
        for (int i = 0; i < cats.length; i++) {
            labels[i] = cats[i].getLibelleComplet();
        }
        spCategorie.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, labels));

        btnMoins.setOnClickListener(v -> {
            if (nbPersonnes > 1) {
                nbPersonnes--;
                tvPersonnes.setText(nbPersonnes + " pers.");
            }
        });

        btnPlus.setOnClickListener(v -> {
            if (nbPersonnes < 12) {
                nbPersonnes++;
                tvPersonnes.setText(nbPersonnes + " pers.");
            }
        });

        btnGenerer.setOnClickListener(v -> {
            progress.setVisibility(View.VISIBLE);
            cardResultat.setVisibility(View.GONE);
            btnGenerer.setEnabled(false);

            CategorieRecette catChoisie = cats[spCategorie.getSelectedItemPosition()];
            String allergies = etAllergies.getText().toString().trim();
            String apiKey = BuildConfig.OPENROUTER_API_KEY;

            DatabaseHelper.dbExecutor.execute(() -> {
                List<Produit> stock = new ProduitDao(this).getAllProduitsTries();
                OpenRouterRecipeService.genererRecette(apiKey, stock, catChoisie, nbPersonnes, allergies,
                        new OpenRouterRecipeService.RecipeAiCallback() {
                            @Override
                            public void onSuccess(RecetteIaResult result) {
                                progress.setVisibility(View.GONE);
                                btnGenerer.setEnabled(true);
                                dernierResultat = result;

                                tvBadge.setText(result.isModeDemo()
                                        ? "✨ Mode Démo (ajoute OPENROUTER_API_KEY dans local.properties)"
                                        : "✨ Générée par OpenRouter IA");
                                tvTitre.setText(result.getRecette().getEmoji() + " " + result.getRecette().getTitre());
                                tvMeta.setText("⏱️ " + result.getRecette().getTempsPreparationMin()
                                        + " min • 🔥 " + result.getRecette().getCalories()
                                        + " kcal • 👥 " + nbPersonnes + " pers.");

                                StringBuilder sbIng = new StringBuilder("🧺 Ingrédients :\n");
                                for (IngredientRecette ing : result.getIngredients()) {
                                    sbIng.append("• ").append(ing.getNomIngredient())
                                            .append(" (").append(ing.getQuantiteRequise())
                                            .append(" ").append(ing.getUnite()).append(")\n");
                                }
                                tvIngredients.setText(sbIng.toString());
                                tvEtapes.setText("👩‍🍳 Préparation :\n" + result.getRecette().getEtapes());
                                cardResultat.setVisibility(View.VISIBLE);
                            }

                            @Override
                            public void onError(String message) {
                                progress.setVisibility(View.GONE);
                                btnGenerer.setEnabled(true);
                                Toast.makeText(AiRecetteActivity.this, message, Toast.LENGTH_LONG).show();
                            }
                        });
            });
        });

        btnSauvegarder.setOnClickListener(v -> {
            if (dernierResultat == null) return;
            DatabaseHelper.dbExecutor.execute(() -> {
                int newId = new RecetteDao(this).insertRecetteAvecIngredients(
                        dernierResultat.getRecette(),
                        dernierResultat.getIngredients()
                );
                mainHandler.post(() -> {
                    Toast.makeText(this, "Recette enregistrée ! ✨", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(this, DetailRecetteActivity.class);
                    intent.putExtra(DetailRecetteActivity.EXTRA_RECETTE_ID, newId);
                    intent.putExtra(DetailRecetteActivity.EXTRA_NB_PERSONNES, nbPersonnes);
                    startActivity(intent);
                    finish();
                });
            });
        });
    }
}

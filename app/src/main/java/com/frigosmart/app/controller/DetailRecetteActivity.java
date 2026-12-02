package com.frigosmart.app.controller;

import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.frigosmart.app.R;
import com.frigosmart.app.controller.RecetteController.IngredientStatut;
import com.frigosmart.app.model.Recette;
import com.frigosmart.app.view.IngredientStatutAdapter;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

/**
 * Activity Controller affichant le détail d'une recette selon le nombre de personnes :
 * - calcule automatiquement les quantités requises,
 * - compare avec le stock disponible,
 * - ajoute les quantités manquantes exactes au panier.
 */
public class DetailRecetteActivity extends AppCompatActivity {

    public static final String EXTRA_RECETTE_ID = "extra_recette_id";
    public static final String EXTRA_NB_PERSONNES = "extra_nb_personnes";

    private RecetteController controller;
    private IngredientStatutAdapter adapter;
    private Recette recetteActuelle;
    private List<IngredientStatut> statutsActuels = new ArrayList<>();
    private int recetteId;
    private int nbPersonnes = 2;

    private TextView tvTitre, tvInfos, tvEtapes, tvNbPersonnes;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail_recette);

        controller = new RecetteController(this);
        recetteId = getIntent().getIntExtra(EXTRA_RECETTE_ID, -1);
        nbPersonnes = getIntent().getIntExtra(EXTRA_NB_PERSONNES, 2);

        ImageButton btnRetour = findViewById(R.id.btnRetourDetail);
        tvTitre = findViewById(R.id.tvDetailTitre);
        tvInfos = findViewById(R.id.tvDetailInfos);
        tvEtapes = findViewById(R.id.tvDetailEtapes);
        tvNbPersonnes = findViewById(R.id.tvDetailNbPersonnes);
        TextView btnMoins = findViewById(R.id.btnDetailMoins);
        TextView btnPlus = findViewById(R.id.btnDetailPlus);
        RecyclerView rv = findViewById(R.id.rvIngredientsStatut);
        MaterialButton btnAjouterManquants = findViewById(R.id.btnAjouterManquantsPanier);
        MaterialButton btnCuisiner = findViewById(R.id.btnCuisinerRecette);

        btnRetour.setOnClickListener(v -> finish());

        adapter = new IngredientStatutAdapter(ingredientStatut -> {
            String titre = recetteActuelle != null ? recetteActuelle.getTitre() : "Recette";
            controller.ajouterIngredientAuPanier(ingredientStatut, titre, () ->
                    Toast.makeText(this, ingredientStatut.ingredient.getNomIngredient() + " ajouté au panier 🛒", Toast.LENGTH_SHORT).show()
            );
        });

        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        btnMoins.setOnClickListener(v -> {
            if (nbPersonnes > 1) {
                nbPersonnes--;
                chargerDetail();
            }
        });

        btnPlus.setOnClickListener(v -> {
            if (nbPersonnes < 12) {
                nbPersonnes++;
                chargerDetail();
            }
        });

        btnAjouterManquants.setOnClickListener(v -> {
            if (recetteActuelle == null) return;
            controller.ajouterManquantsAuPanier(statutsActuels, recetteActuelle.getTitre(), nbAjoutes -> {
                if (nbAjoutes == 0) {
                    Toast.makeText(this, "Tu as déjà tous les ingrédients en stock ✨", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, nbAjoutes + " ingrédient(s) ajouté(s) au panier 🛒", Toast.LENGTH_SHORT).show();
                }
            });
        });

        btnCuisiner.setOnClickListener(v -> {
            if (recetteActuelle == null) return;
            controller.cuisinerRecette(statutsActuels, nbDeduits -> {
                if (nbDeduits == 0) {
                    Toast.makeText(this, "Aucun ingrédient en stock à déduire.", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Miam ! " + nbDeduits + " ingrédient(s) déduit(s) de ton stock ✨", Toast.LENGTH_LONG).show();
                    chargerDetail();
                }
            });
        });

        chargerDetail();
    }

    private void chargerDetail() {
        tvNbPersonnes.setText(nbPersonnes + " pers.");
        controller.chargerDetailRecette(recetteId, nbPersonnes, (recette, statuts) -> {
            if (recette == null) {
                finish();
                return;
            }
            recetteActuelle = recette;
            statutsActuels = statuts;

            tvTitre.setText(recette.getEmoji() + " " + recette.getTitre());
            String info = recette.getCategorieEnum().getLibelleComplet()
                    + " • ⏱️ " + recette.getTempsPreparationMin() + " min"
                    + " • 🔥 " + recette.getCalories() + " kcal";
            if (recette.getTagRegime() != null && !recette.getTagRegime().isEmpty()) {
                info += " • " + recette.getTagRegime();
            }
            tvInfos.setText(info);
            tvEtapes.setText(recette.getEtapes());
            adapter.setItems(statuts);
        });
    }
}

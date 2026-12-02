package com.frigosmart.app.controller;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.frigosmart.app.R;
import com.frigosmart.app.model.Recette;
import com.frigosmart.app.model.RepasPlanifie;
import com.frigosmart.app.view.PlanningAdapter;
import com.google.android.material.button.MaterialButton;

import java.util.List;

/**
 * Activity Controller pour le Planificateur de repas de la semaine (Lundi -> Dimanche, Midi / Soir).
 */
public class PlanningSemaineActivity extends AppCompatActivity {

    private PlanningController controller;
    private PlanningAdapter adapter;
    private TextView tvEmpty;

    private final String[] jours = {"Lundi", "Mardi", "Mercredi", "Jeudi", "Vendredi", "Samedi", "Dimanche"};
    private final String[] moments = {"Midi", "Soir"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_planning_semaine);

        controller = new PlanningController(this);

        ImageButton btnRetour = findViewById(R.id.btnRetourPlanning);
        TextView btnAjouter = findViewById(R.id.btnAjouterRepas);
        RecyclerView rv = findViewById(R.id.rvPlanning);
        tvEmpty = findViewById(R.id.tvEmptyPlanning);
        MaterialButton btnGenerer = findViewById(R.id.btnGenererPanierSemaine);

        btnRetour.setOnClickListener(v -> finish());

        adapter = new PlanningAdapter(new PlanningAdapter.OnPlanningListener() {
            @Override
            public void onSupprimer(RepasPlanifie repas) {
                controller.supprimerRepas(repas.getId(), () -> chargerListe());
            }

            @Override
            public void onOuvrirRecette(RepasPlanifie repas) {
                Intent intent = new Intent(PlanningSemaineActivity.this, DetailRecetteActivity.class);
                intent.putExtra(DetailRecetteActivity.EXTRA_RECETTE_ID, repas.getRecetteId());
                intent.putExtra(DetailRecetteActivity.EXTRA_NB_PERSONNES, repas.getNbPersonnes());
                startActivity(intent);
            }
        });

        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        btnAjouter.setOnClickListener(v -> ouvrirDialoguePlanifier());

        btnGenerer.setOnClickListener(v -> controller.genererListeCoursesSemaine(nb -> {
            if (nb == 0) {
                Toast.makeText(this, "Tu as déjà tous les ingrédients de la semaine en stock ✨", Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(this, nb + " ingrédient(s) manquant(s) ajouté(s) au panier 🛒", Toast.LENGTH_LONG).show();
            }
        }));

        chargerListe();
    }

    private void chargerListe() {
        controller.chargerPlanning(repas -> {
            adapter.setItems(repas);
            tvEmpty.setVisibility(repas == null || repas.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }

    private void ouvrirDialoguePlanifier() {
        controller.chargerToutesRecettes(recettes -> {
            if (recettes == null || recettes.isEmpty()) return;

            View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_planifier_repas, null);
            Spinner spJour = dialogView.findViewById(R.id.spinnerJour);
            Spinner spMoment = dialogView.findViewById(R.id.spinnerMoment);
            Spinner spRecette = dialogView.findViewById(R.id.spinnerRecettePlanning);
            EditText etPers = dialogView.findViewById(R.id.etNbPersonnesPlanning);

            spJour.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, jours));
            spMoment.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, moments));

            String[] titres = new String[recettes.size()];
            for (int i = 0; i < recettes.size(); i++) {
                titres[i] = recettes.get(i).getEmoji() + " " + recettes.get(i).getTitre();
            }
            spRecette.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, titres));

            new AlertDialog.Builder(this)
                    .setTitle("📅 Planifier un repas")
                    .setView(dialogView)
                    .setPositiveButton("Ajouter", (dialog, which) -> {
                        Recette choisie = recettes.get(spRecette.getSelectedItemPosition());
                        int nbPers = 2;
                        try {
                            nbPers = Integer.parseInt(etPers.getText().toString().trim());
                            if (nbPers < 1) nbPers = 1;
                        } catch (Exception ignored) {
                        }
                        RepasPlanifie repas = new RepasPlanifie(
                                jours[spJour.getSelectedItemPosition()],
                                moments[spMoment.getSelectedItemPosition()],
                                choisie.getId(),
                                choisie.getTitre(),
                                choisie.getEmoji(),
                                nbPers
                        );
                        controller.ajouterRepas(repas, this::chargerListe);
                    })
                    .setNegativeButton("Annuler", null)
                    .show();
        });
    }
}

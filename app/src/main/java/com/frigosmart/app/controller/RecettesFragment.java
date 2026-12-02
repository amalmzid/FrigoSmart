package com.frigosmart.app.controller;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.frigosmart.app.R;
import com.frigosmart.app.model.CategorieRecette;
import com.frigosmart.app.view.RecetteAdapter;
import com.google.android.material.tabs.TabLayout;

/**
 * Fragment Controller affichant les recettes (Salé, Sucré, Régime) adaptées au nombre de personnes.
 */
public class RecettesFragment extends Fragment {

    private RecetteController controller;
    private RecetteAdapter adapter;
    private CategorieRecette categorieActuelle = CategorieRecette.SALE;
    private int nbPersonnes = 2;
    private TextView tvNbPersonnes;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_recettes, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        controller = new RecetteController(requireContext());

        TabLayout tabLayout = view.findViewById(R.id.tabLayoutRecettes);
        RecyclerView rv = view.findViewById(R.id.rvRecettes);
        tvNbPersonnes = view.findViewById(R.id.tvNbPersonnes);
        TextView btnMoins = view.findViewById(R.id.btnMoinsPersonnes);
        TextView btnPlus = view.findViewById(R.id.btnPlusPersonnes);
        TextView btnAi = view.findViewById(R.id.btnOuvrirAiRecette);

        btnAi.setOnClickListener(v -> startActivity(new Intent(requireContext(), AiRecetteActivity.class)));

        adapter = new RecetteAdapter(resume -> {
            Intent intent = new Intent(requireContext(), DetailRecetteActivity.class);
            intent.putExtra(DetailRecetteActivity.EXTRA_RECETTE_ID, resume.recette.getId());
            intent.putExtra(DetailRecetteActivity.EXTRA_NB_PERSONNES, nbPersonnes);
            startActivity(intent);
        });

        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        rv.setAdapter(adapter);

        btnMoins.setOnClickListener(v -> {
            if (nbPersonnes > 1) {
                nbPersonnes--;
                mettreAJourPersonnes();
            }
        });

        btnPlus.setOnClickListener(v -> {
            if (nbPersonnes < 12) {
                nbPersonnes++;
                mettreAJourPersonnes();
            }
        });

        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                int pos = tab.getPosition();
                if (pos == 0) categorieActuelle = CategorieRecette.SALE;
                else if (pos == 1) categorieActuelle = CategorieRecette.SUCRE;
                else categorieActuelle = CategorieRecette.REGIME;
                chargerRecettes();
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        mettreAJourPersonnes();
    }

    private void mettreAJourPersonnes() {
        tvNbPersonnes.setText(nbPersonnes + (nbPersonnes > 1 ? " pers." : " pers."));
        chargerRecettes();
    }

    private void chargerRecettes() {
        controller.chargerRecettesParCategorie(categorieActuelle.name(), nbPersonnes,
                resumes -> adapter.setRecettes(resumes));
    }
}

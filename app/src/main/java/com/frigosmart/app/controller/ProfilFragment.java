package com.frigosmart.app.controller;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.frigosmart.app.R;
import com.frigosmart.app.database.DatabaseHelper;
import com.frigosmart.app.database.PanierDao;
import com.frigosmart.app.database.ProduitDao;
import com.frigosmart.app.model.PreferencesManager;
import com.google.android.material.button.MaterialButton;

/**
 * Fragment Controller pour le profil utilisateur, ses préférences d'alerte et ses statistiques.
 */
public class ProfilFragment extends Fragment {

    private final int[] delais = {1, 2, 3, 5};
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profil, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        PreferencesManager prefs = new PreferencesManager(requireContext());
        TextView tvNbProduits = view.findViewById(R.id.tvProfilNbProduits);
        TextView tvNbPanier = view.findViewById(R.id.tvProfilNbPanier);
        EditText etPrenom = view.findViewById(R.id.etProfilPrenom);
        Spinner spinner = view.findViewById(R.id.spinnerDelaiAlerte);
        MaterialButton btnSave = view.findViewById(R.id.btnEnregistrerProfil);

        etPrenom.setText(prefs.getPrenom());

        String[] options = {"1 jour avant", "2 jours avant", "3 jours avant", "5 jours avant"};
        spinner.setAdapter(new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_dropdown_item, options));

        int actuel = prefs.getDelaiAlerteJours();
        for (int i = 0; i < delais.length; i++) {
            if (delais[i] == actuel) {
                spinner.setSelection(i);
                break;
            }
        }

        btnSave.setOnClickListener(v -> {
            prefs.setPrenom(etPrenom.getText().toString());
            prefs.setDelaiAlerteJours(delais[spinner.getSelectedItemPosition()]);
            Toast.makeText(requireContext(), "Préférences enregistrées ✨", Toast.LENGTH_SHORT).show();
        });

        DatabaseHelper.dbExecutor.execute(() -> {
            int nbP = new ProduitDao(requireContext()).getAllProduitsTries().size();
            int nbC = new PanierDao(requireContext()).getAll().size();
            mainHandler.post(() -> {
                tvNbProduits.setText(String.valueOf(nbP));
                tvNbPanier.setText(String.valueOf(nbC));
            });
        });
    }
}

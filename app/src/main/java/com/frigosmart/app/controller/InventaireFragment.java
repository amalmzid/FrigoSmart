package com.frigosmart.app.controller;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.frigosmart.app.R;
import com.frigosmart.app.model.Emplacement;
import com.frigosmart.app.model.Produit;
import com.frigosmart.app.view.ProduitAdapter;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.List;

/**
 * Fragment Controller affichant les aliments classés par date d'expiration,
 * filtrables par emplacement, urgence et recherche par nom.
 */
public class InventaireFragment extends Fragment {

    private InventaireController controller;
    private ProduitAdapter adapter;
    private TextView tvEmpty;
    private String filtreEmplacement = null;
    private boolean uniquementPrioritaires = false;
    private String requeteRecherche = "";
    private List<Produit> derniereListe = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_inventaire, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        controller = new InventaireController(requireContext());

        RecyclerView rv = view.findViewById(R.id.rvProduits);
        tvEmpty = view.findViewById(R.id.tvEmptyStock);
        ChipGroup chipGroup = view.findViewById(R.id.chipGroupEmplacements);
        View fab = view.findViewById(R.id.fabAjouterProduit);
        EditText etRecherche = view.findViewById(R.id.etRechercheStock);

        adapter = new ProduitAdapter(new ProduitAdapter.OnProduitListener() {
            @Override
            public void onSupprimer(Produit produit) {
                controller.supprimerProduit(produit, () -> {
                    Toast.makeText(requireContext(), produit.getNom() + " retiré du stock", Toast.LENGTH_SHORT).show();
                    chargerListe();
                });
            }

            @Override
            public void onCliquer(Produit produit) {
                Intent intent = new Intent(requireContext(), AjoutProduitActivity.class);
                intent.putExtra(AjoutProduitActivity.EXTRA_PRODUIT_ID, produit.getId());
                startActivity(intent);
            }
        });

        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        rv.setAdapter(adapter);

        etRecherche.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void afterTextChanged(Editable s) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                requeteRecherche = s != null ? s.toString().trim().toLowerCase() : "";
                appliquerFiltreRecherche();
            }
        });

        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int id = checkedIds.get(0);
            filtreEmplacement = null;
            uniquementPrioritaires = false;

            if (id == R.id.chipFrigo) {
                filtreEmplacement = Emplacement.REFRIGERATEUR.name();
            } else if (id == R.id.chipCongelateur) {
                filtreEmplacement = Emplacement.CONGELATEUR.name();
            } else if (id == R.id.chipPlacard) {
                filtreEmplacement = Emplacement.PLACARD.name();
            } else if (id == R.id.chipAutre) {
                filtreEmplacement = Emplacement.AUTRE.name();
            } else if (id == R.id.chipPrioritaires) {
                uniquementPrioritaires = true;
            }
            chargerListe();
        });

        fab.setOnClickListener(v -> startActivity(new Intent(requireContext(), AjoutProduitActivity.class)));
    }

    @Override
    public void onResume() {
        super.onResume();
        chargerListe();
    }

    private void chargerListe() {
        controller.chargerProduits(filtreEmplacement, uniquementPrioritaires, produits -> {
            derniereListe = produits != null ? produits : new ArrayList<>();
            appliquerFiltreRecherche();
        });
    }

    private void appliquerFiltreRecherche() {
        List<Produit> filtres = new ArrayList<>();
        for (Produit p : derniereListe) {
            if (requeteRecherche.isEmpty() || p.getNom().toLowerCase().contains(requeteRecherche)) {
                filtres.add(p);
            }
        }
        adapter.setProduits(filtres);
        tvEmpty.setVisibility(filtres.isEmpty() ? View.VISIBLE : View.GONE);
    }
}

package com.frigosmart.app.controller;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.frigosmart.app.R;
import com.frigosmart.app.model.ArticlePanier;
import com.frigosmart.app.view.PanierAdapter;
import com.google.android.material.button.MaterialButton;

/**
 * Fragment Controller gérant le panier de courses et le transfert des achats vers le stock.
 */
public class PanierFragment extends Fragment {

    private PanierController controller;
    private PanierAdapter adapter;
    private TextView tvEmpty;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_panier, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        controller = new PanierController(requireContext());

        RecyclerView rv = view.findViewById(R.id.rvPanier);
        tvEmpty = view.findViewById(R.id.tvEmptyPanier);
        MaterialButton btnTransferer = view.findViewById(R.id.btnTransfererStock);

        adapter = new PanierAdapter(new PanierAdapter.OnPanierListener() {
            @Override
            public void onToggleAchete(ArticlePanier article, boolean achete) {
                controller.setAchete(article, achete, () -> chargerPanier());
            }

            @Override
            public void onSupprimer(ArticlePanier article) {
                controller.supprimerArticle(article, () -> chargerPanier());
            }
        });

        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        rv.setAdapter(adapter);

        btnTransferer.setOnClickListener(v -> controller.transfererAchetesVersStock(count -> {
            if (count == 0) {
                Toast.makeText(requireContext(), "Coche d'abord les produits achetés !", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(requireContext(), count + " produit(s) ajouté(s) à ton stock ✨", Toast.LENGTH_SHORT).show();
                chargerPanier();
            }
        }));
    }

    @Override
    public void onResume() {
        super.onResume();
        chargerPanier();
    }

    private void chargerPanier() {
        controller.chargerPanier(articles -> {
            adapter.setArticles(articles);
            tvEmpty.setVisibility(articles == null || articles.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }
}

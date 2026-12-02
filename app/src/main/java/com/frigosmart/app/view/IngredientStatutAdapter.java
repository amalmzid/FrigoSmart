package com.frigosmart.app.view;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.frigosmart.app.R;
import com.frigosmart.app.controller.RecetteController.IngredientStatut;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter View affichant pour chaque ingrédient la quantité adaptée au nombre de personnes,
 * la quantité en stock et ce qu'il faut acheter.
 */
public class IngredientStatutAdapter extends RecyclerView.Adapter<IngredientStatutAdapter.ViewHolder> {

    public interface OnAjoutPanierUnitaireListener {
        void onAjouterUnitaire(IngredientStatut ingredientStatut);
    }

    private List<IngredientStatut> items = new ArrayList<>();
    private final OnAjoutPanierUnitaireListener listener;

    public IngredientStatutAdapter(OnAjoutPanierUnitaireListener listener) {
        this.listener = listener;
    }

    public void setItems(List<IngredientStatut> items) {
        this.items = items != null ? items : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_ingredient_statut, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        IngredientStatut item = items.get(position);
        String unite = item.ingredient.getUnite();
        holder.tvNom.setText(item.ingredient.getNomIngredient() + " (" + formatQte(item.quantiteRequiseAdaptee) + " " + unite + ")");

        if (item.disponibleComplet) {
            holder.tvStatut.setText("✅ En stock (" + formatQte(item.quantiteEnStock) + " " + unite + " • " + item.emplacementStock + ")");
            holder.tvStatut.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.mint_dark));
            holder.btnAjout.setVisibility(View.GONE);
        } else if (item.quantiteEnStock > 0) {
            holder.tvStatut.setText("⚠️ Partiel (" + formatQte(item.quantiteEnStock) + " en stock, manque " + formatQte(item.quantiteManquante) + " " + unite + ")");
            holder.tvStatut.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.pink_text));
            holder.btnAjout.setVisibility(View.VISIBLE);
            holder.btnAjout.setOnClickListener(v -> {
                if (listener != null) listener.onAjouterUnitaire(item);
            });
        } else {
            holder.tvStatut.setText("❌ Manquant — il faut " + formatQte(item.quantiteManquante) + " " + unite);
            holder.tvStatut.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.pink_text));
            holder.btnAjout.setVisibility(View.VISIBLE);
            holder.btnAjout.setOnClickListener(v -> {
                if (listener != null) listener.onAjouterUnitaire(item);
            });
        }
    }

    private String formatQte(double val) {
        return (val == (long) val) ? String.valueOf((long) val) : String.valueOf(val);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNom, tvStatut, btnAjout;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNom = itemView.findViewById(R.id.tvIngredientNom);
            tvStatut = itemView.findViewById(R.id.tvIngredientStatut);
            btnAjout = itemView.findViewById(R.id.btnAjoutUnitairePanier);
        }
    }
}

package com.frigosmart.app.view;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.frigosmart.app.R;
import com.frigosmart.app.controller.RecetteController.RecetteResume;
import com.frigosmart.app.model.CategorieRecette;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter View pour afficher les recettes (Salé, Sucré, Régime) avec le nombre d'ingrédients disponibles.
 */
public class RecetteAdapter extends RecyclerView.Adapter<RecetteAdapter.RecetteViewHolder> {

    public interface OnRecetteClickListener {
        void onRecetteClick(RecetteResume resume);
    }

    private List<RecetteResume> recettes = new ArrayList<>();
    private final OnRecetteClickListener listener;

    public RecetteAdapter(OnRecetteClickListener listener) {
        this.listener = listener;
    }

    public void setRecettes(List<RecetteResume> recettes) {
        this.recettes = recettes != null ? recettes : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RecetteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_recette, parent, false);
        return new RecetteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RecetteViewHolder holder, int position) {
        RecetteResume item = recettes.get(position);
        holder.tvEmoji.setText(item.recette.getEmoji());
        holder.tvTitre.setText(item.recette.getTitre());

        String meta = "⏱️ " + item.recette.getTempsPreparationMin() + " min • 🔥 " + item.recette.getCalories() + " kcal";
        if (item.recette.getCategorieEnum() == CategorieRecette.REGIME
                && item.recette.getTagRegime() != null
                && !item.recette.getTagRegime().isEmpty()) {
            meta = item.recette.getTagRegime();
            holder.tvEmoji.setBackgroundResource(R.drawable.bg_pill_lavender);
        } else if (item.recette.getCategorieEnum() == CategorieRecette.SUCRE) {
            holder.tvEmoji.setBackgroundResource(R.drawable.bg_pill_peach);
        } else {
            holder.tvEmoji.setBackgroundResource(R.drawable.bg_pill_mint);
        }
        holder.tvMeta.setText(meta);

        if (item.nbDisponibles == item.nbTotal && item.nbTotal > 0) {
            holder.tvDispo.setBackgroundResource(R.drawable.bg_pill_mint);
            holder.tvDispo.setText("✨ Tous les ingrédients en stock (" + item.nbDisponibles + "/" + item.nbTotal + ")");
        } else {
            holder.tvDispo.setBackgroundResource(R.drawable.bg_pill_peach);
            holder.tvDispo.setText("🧺 " + item.nbDisponibles + "/" + item.nbTotal + " ingrédients en stock");
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onRecetteClick(item);
        });
    }

    @Override
    public int getItemCount() {
        return recettes.size();
    }

    static class RecetteViewHolder extends RecyclerView.ViewHolder {
        TextView tvEmoji, tvTitre, tvMeta, tvDispo;

        RecetteViewHolder(@NonNull View itemView) {
            super(itemView);
            tvEmoji = itemView.findViewById(R.id.tvRecetteEmoji);
            tvTitre = itemView.findViewById(R.id.tvRecetteTitre);
            tvMeta = itemView.findViewById(R.id.tvRecetteMeta);
            tvDispo = itemView.findViewById(R.id.tvRecetteDispo);
        }
    }
}

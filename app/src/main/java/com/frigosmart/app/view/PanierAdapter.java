package com.frigosmart.app.view;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.frigosmart.app.R;
import com.frigosmart.app.model.ArticlePanier;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter View pour les articles du panier de courses.
 */
public class PanierAdapter extends RecyclerView.Adapter<PanierAdapter.PanierViewHolder> {

    public interface OnPanierListener {
        void onToggleAchete(ArticlePanier article, boolean achete);
        void onSupprimer(ArticlePanier article);
    }

    private List<ArticlePanier> articles = new ArrayList<>();
    private final OnPanierListener listener;

    public PanierAdapter(OnPanierListener listener) {
        this.listener = listener;
    }

    public void setArticles(List<ArticlePanier> articles) {
        this.articles = articles != null ? articles : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public PanierViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_panier, parent, false);
        return new PanierViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PanierViewHolder holder, int position) {
        ArticlePanier a = articles.get(position);
        String qte = (a.getQuantite() == (long) a.getQuantite())
                ? String.valueOf((long) a.getQuantite())
                : String.valueOf(a.getQuantite());

        holder.tvNom.setText(a.getNomProduit() + " (" + qte + " " + a.getUnite() + ")");
        holder.tvOrigine.setText("Pour : " + a.getRecetteOrigine());

        holder.cbAchete.setOnCheckedChangeListener(null);
        holder.cbAchete.setChecked(a.isAchete());

        if (a.isAchete()) {
            holder.tvNom.setPaintFlags(holder.tvNom.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        } else {
            holder.tvNom.setPaintFlags(holder.tvNom.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
        }

        holder.cbAchete.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (listener != null) listener.onToggleAchete(a, isChecked);
        });

        holder.btnSupprimer.setOnClickListener(v -> {
            if (listener != null) listener.onSupprimer(a);
        });
    }

    @Override
    public int getItemCount() {
        return articles.size();
    }

    static class PanierViewHolder extends RecyclerView.ViewHolder {
        CheckBox cbAchete;
        TextView tvNom, tvOrigine;
        ImageButton btnSupprimer;

        PanierViewHolder(@NonNull View itemView) {
            super(itemView);
            cbAchete = itemView.findViewById(R.id.cbPanierAchete);
            tvNom = itemView.findViewById(R.id.tvPanierNom);
            tvOrigine = itemView.findViewById(R.id.tvPanierOrigine);
            btnSupprimer = itemView.findViewById(R.id.btnSupprimerPanier);
        }
    }
}

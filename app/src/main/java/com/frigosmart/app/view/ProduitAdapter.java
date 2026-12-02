package com.frigosmart.app.view;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.frigosmart.app.R;
import com.frigosmart.app.controller.InventaireController;
import com.frigosmart.app.model.Produit;
import com.frigosmart.app.model.StatutExpiration;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter View pour afficher la liste des produits du stock avec badge d'expiration cute.
 */
public class ProduitAdapter extends RecyclerView.Adapter<ProduitAdapter.ProduitViewHolder> {

    public interface OnProduitListener {
        void onSupprimer(Produit produit);
        void onCliquer(Produit produit);
    }

    private List<Produit> produits = new ArrayList<>();
    private final OnProduitListener listener;

    public ProduitAdapter(OnProduitListener listener) {
        this.listener = listener;
    }

    public void setProduits(List<Produit> produits) {
        this.produits = produits != null ? produits : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ProduitViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_produit, parent, false);
        return new ProduitViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProduitViewHolder holder, int position) {
        Produit p = produits.get(position);
        holder.tvEmoji.setText(p.getEmoji());
        holder.tvNom.setText(p.getNom());

        String qteTexte = (p.getQuantite() == (long) p.getQuantite())
                ? String.valueOf((long) p.getQuantite())
                : String.valueOf(p.getQuantite());
        holder.tvDetails.setText(qteTexte + " " + p.getUnite() + " • " + p.getEmplacementEnum().getLibelleComplet());

        StatutExpiration statut = InventaireController.calculerStatut(p.getDateExpirationMillis());
        long joursRestants = InventaireController.joursRestants(p.getDateExpirationMillis());

        if (statut == StatutExpiration.EXPIRE) {
            holder.tvBadge.setBackgroundResource(R.drawable.bg_pill_rose);
            holder.tvBadge.setText("Expiré");
        } else if (statut == StatutExpiration.PRIORITAIRE) {
            holder.tvBadge.setBackgroundResource(R.drawable.bg_pill_rose);
            String txt = joursRestants == 0 ? "Aujourd'hui" : "~" + joursRestants + " j restants";
            holder.tvBadge.setText(txt);
        } else {
            holder.tvBadge.setBackgroundResource(0);
            holder.tvBadge.setText("~" + joursRestants + " j restants");
        }

        holder.btnSupprimer.setOnClickListener(v -> {
            if (listener != null) listener.onSupprimer(p);
        });

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onCliquer(p);
        });
    }

    @Override
    public int getItemCount() {
        return produits.size();
    }

    static class ProduitViewHolder extends RecyclerView.ViewHolder {
        TextView tvEmoji, tvNom, tvDetails, tvBadge;
        ImageButton btnSupprimer;

        ProduitViewHolder(@NonNull View itemView) {
            super(itemView);
            tvEmoji = itemView.findViewById(R.id.tvProduitEmoji);
            tvNom = itemView.findViewById(R.id.tvProduitNom);
            tvDetails = itemView.findViewById(R.id.tvProduitDetails);
            tvBadge = itemView.findViewById(R.id.tvProduitBadgeExpiration);
            btnSupprimer = itemView.findViewById(R.id.btnSupprimerProduit);
        }
    }
}

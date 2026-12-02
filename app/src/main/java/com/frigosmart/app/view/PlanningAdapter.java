package com.frigosmart.app.view;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.frigosmart.app.R;
import com.frigosmart.app.model.RepasPlanifie;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter View pour afficher les repas planifiés de la semaine.
 */
public class PlanningAdapter extends RecyclerView.Adapter<PlanningAdapter.ViewHolder> {

    public interface OnPlanningListener {
        void onSupprimer(RepasPlanifie repas);
        void onOuvrirRecette(RepasPlanifie repas);
    }

    private List<RepasPlanifie> items = new ArrayList<>();
    private final OnPlanningListener listener;

    public PlanningAdapter(OnPlanningListener listener) {
        this.listener = listener;
    }

    public void setItems(List<RepasPlanifie> items) {
        this.items = items != null ? items : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_planning, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        RepasPlanifie r = items.get(position);
        holder.tvEmoji.setText(r.getRecetteEmoji());
        holder.tvJourMoment.setText(r.getJourSemaine() + " • " + r.getMoment());
        holder.tvRecette.setText(r.getRecetteTitre());
        holder.tvPersonnes.setText("👥 " + r.getNbPersonnes() + " pers.");

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onOuvrirRecette(r);
        });
        holder.btnSupprimer.setOnClickListener(v -> {
            if (listener != null) listener.onSupprimer(r);
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvEmoji, tvJourMoment, tvRecette, tvPersonnes;
        ImageButton btnSupprimer;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvEmoji = itemView.findViewById(R.id.tvPlanningEmoji);
            tvJourMoment = itemView.findViewById(R.id.tvPlanningJourMoment);
            tvRecette = itemView.findViewById(R.id.tvPlanningRecette);
            tvPersonnes = itemView.findViewById(R.id.tvPlanningPersonnes);
            btnSupprimer = itemView.findViewById(R.id.btnSupprimerPlanning);
        }
    }
}

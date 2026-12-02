package com.frigosmart.app.model;

/**
 * Modèle représentant un repas planifié dans le calendrier de la semaine (Lundi -> Dimanche, Midi / Soir).
 */
public class RepasPlanifie {

    private int id;
    private String jourSemaine; // Lundi, Mardi, Mercredi, Jeudi, Vendredi, Samedi, Dimanche
    private String moment;      // Midi, Soir
    private int recetteId;
    private String recetteTitre;
    private String recetteEmoji;
    private int nbPersonnes;

    public RepasPlanifie(String jourSemaine, String moment, int recetteId,
                         String recetteTitre, String recetteEmoji, int nbPersonnes) {
        this.jourSemaine = jourSemaine;
        this.moment = moment;
        this.recetteId = recetteId;
        this.recetteTitre = recetteTitre;
        this.recetteEmoji = recetteEmoji;
        this.nbPersonnes = nbPersonnes > 0 ? nbPersonnes : 2;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getJourSemaine() { return jourSemaine; }
    public void setJourSemaine(String jourSemaine) { this.jourSemaine = jourSemaine; }

    public String getMoment() { return moment; }
    public void setMoment(String moment) { this.moment = moment; }

    public int getRecetteId() { return recetteId; }
    public void setRecetteId(int recetteId) { this.recetteId = recetteId; }

    public String getRecetteTitre() { return recetteTitre; }
    public void setRecetteTitre(String recetteTitre) { this.recetteTitre = recetteTitre; }

    public String getRecetteEmoji() { return recetteEmoji != null && !recetteEmoji.isEmpty() ? recetteEmoji : "🍽️"; }
    public void setRecetteEmoji(String recetteEmoji) { this.recetteEmoji = recetteEmoji; }

    public int getNbPersonnes() { return nbPersonnes; }
    public void setNbPersonnes(int nbPersonnes) { this.nbPersonnes = nbPersonnes; }
}

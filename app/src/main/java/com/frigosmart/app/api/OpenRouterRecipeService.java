package com.frigosmart.app.api;

import android.os.Handler;
import android.os.Looper;

import com.frigosmart.app.controller.InventaireController;
import com.frigosmart.app.database.DatabaseHelper;
import com.frigosmart.app.model.CategorieRecette;
import com.frigosmart.app.model.IngredientRecette;
import com.frigosmart.app.model.Produit;
import com.frigosmart.app.model.Recette;
import com.frigosmart.app.model.RecetteIaResult;
import com.frigosmart.app.model.StatutExpiration;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Service REST appelant l'API OpenRouter pour générer une recette sur-mesure
 * selon les aliments du frigo, le nombre de personnes, la catégorie et les allergies.
 */
public class OpenRouterRecipeService {

    public interface RecipeAiCallback {
        void onSuccess(RecetteIaResult result);
        void onError(String message);
    }

    private static final String OPENROUTER_URL = "https://openrouter.ai/api/v1/chat/completions";
    private static final String DEFAULT_MODEL = "google/gemini-2.0-flash-001";
    private static final Handler mainHandler = new Handler(Looper.getMainLooper());

    public static void genererRecette(
            String apiKey,
            List<Produit> stock,
            CategorieRecette categorie,
            int nbPersonnes,
            String allergies,
            RecipeAiCallback callback
    ) {
        DatabaseHelper.dbExecutor.execute(() -> {
            // Si aucune clé OpenRouter n'est renseignée, on utilise le mode démo local
            if (apiKey == null || apiKey.trim().isEmpty()) {
                RecetteIaResult demo = genererRecetteDemo(stock, categorie, nbPersonnes, allergies);
                mainHandler.post(() -> callback.onSuccess(demo));
                return;
            }

            HttpURLConnection conn = null;
            try {
                String prompt = construirePrompt(stock, categorie, nbPersonnes, allergies);

                JSONObject userMsg = new JSONObject();
                userMsg.put("role", "user");
                userMsg.put("content", prompt);

                JSONArray messages = new JSONArray();
                messages.put(userMsg);

                JSONObject body = new JSONObject();
                body.put("model", DEFAULT_MODEL);
                body.put("messages", messages);

                URL url = new URL(OPENROUTER_URL);
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);
                conn.setConnectTimeout(15000);
                conn.setReadTimeout(20000);
                conn.setRequestProperty("Authorization", "Bearer " + apiKey.trim());
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setRequestProperty("HTTP-Referer", "https://frigosmart.app");
                conn.setRequestProperty("X-Title", "FrigoSmart");

                try (OutputStream os = conn.getOutputStream()) {
                    os.write(body.toString().getBytes(StandardCharsets.UTF_8));
                }

                int status = conn.getResponseCode();
                BufferedReader reader = new BufferedReader(new InputStreamReader(
                        status >= 200 && status < 300 ? conn.getInputStream() : conn.getErrorStream(),
                        StandardCharsets.UTF_8
                ));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
                reader.close();

                if (status >= 200 && status < 300) {
                    JSONObject root = new JSONObject(sb.toString());
                    String content = root.getJSONArray("choices")
                            .getJSONObject(0)
                            .getJSONObject("message")
                            .getString("content");

                    RecetteIaResult parsed = parserReponseJson(content, categorie, nbPersonnes);
                    mainHandler.post(() -> callback.onSuccess(parsed));
                } else {
                    mainHandler.post(() -> callback.onError("Erreur OpenRouter (" + status + ")"));
                }
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Connexion impossible : " + e.getMessage()));
            } finally {
                if (conn != null) conn.disconnect();
            }
        });
    }

    private static String construirePrompt(List<Produit> stock, CategorieRecette categorie, int nbPersonnes, String allergies) {
        StringBuilder stockTxt = new StringBuilder();
        for (Produit p : stock) {
            StatutExpiration st = InventaireController.calculerStatut(p.getDateExpirationMillis());
            String priorite = (st == StatutExpiration.PRIORITAIRE) ? " [EXPIRE BIENTÔT - PRIORITAIRE]" : "";
            stockTxt.append("- ").append(p.getNom())
                    .append(" (").append(p.getQuantite()).append(" ").append(p.getUnite()).append(")")
                    .append(priorite).append("\n");
        }

        return "Tu es un chef cuisinier anti-gaspillage. Génère UNE recette en français au format JSON strict (sans texte avant ni après).\n"
                + "Contraintes :\n"
                + "- Catégorie : " + categorie.getLibelle() + "\n"
                + "- Nombre de personnes : " + nbPersonnes + "\n"
                + "- Allergies / exclusions : " + (allergies == null || allergies.trim().isEmpty() ? "Aucune" : allergies) + "\n"
                + "- Aliments disponibles (utilise en priorité ceux qui expirent bientôt) :\n" + stockTxt + "\n"
                + "Format JSON attendu :\n"
                + "{\n"
                + "  \"titre\": \"...\",\n"
                + "  \"emoji\": \"🍲\",\n"
                + "  \"tempsMin\": 20,\n"
                + "  \"calories\": 380,\n"
                + "  \"tagRegime\": \"...\",\n"
                + "  \"etapes\": \"1. ...\\n2. ...\\n3. ...\",\n"
                + "  \"ingredients\": [\n"
                + "    {\"nom\": \"...\", \"quantite\": 200, \"unite\": \"g\"}\n"
                + "  ]\n"
                + "}";
    }

    private static RecetteIaResult parserReponseJson(String rawContent, CategorieRecette categorie, int nbPersonnes) throws Exception {
        String clean = rawContent.trim();
        if (clean.startsWith("```")) {
            clean = clean.replaceAll("^```json\\s*", "").replaceAll("^```\\s*", "").replaceAll("\\s*```$", "");
        }
        int start = clean.indexOf('{');
        int end = clean.lastIndexOf('}');
        if (start >= 0 && end > start) {
            clean = clean.substring(start, end + 1);
        }

        JSONObject obj = new JSONObject(clean);
        String titre = obj.optString("titre", "Recette IA sur-mesure");
        String emoji = obj.optString("emoji", categorie.getEmoji());
        int temps = obj.optInt("tempsMin", 20);
        int calories = obj.optInt("calories", 350);
        String tag = obj.optString("tagRegime", categorie == CategorieRecette.REGIME ? "Équilibré IA" : "");
        String etapes = obj.optString("etapes", "1. Préparer les ingrédients.\n2. Cuisiner et servir.");

        Recette recette = new Recette(titre, categorie.name(), tag, temps, calories, nbPersonnes, etapes, emoji);

        List<IngredientRecette> ingredients = new ArrayList<>();
        JSONArray arr = obj.optJSONArray("ingredients");
        if (arr != null) {
            for (int i = 0; i < arr.length(); i++) {
                JSONObject ing = arr.getJSONObject(i);
                ingredients.add(new IngredientRecette(
                        0,
                        ing.optString("nom", "Ingrédient"),
                        ing.optDouble("quantite", 1),
                        ing.optString("unite", "pièces")
                ));
            }
        }
        return new RecetteIaResult(recette, ingredients, false);
    }

    private static RecetteIaResult genererRecetteDemo(List<Produit> stock, CategorieRecette cat, int nbPersonnes, String allergies) {
        String premierUrgent = (stock != null && !stock.isEmpty()) ? stock.get(0).getNom() : "Tomates cerises";
        String titre;
        String emoji;
        String tag = "";
        if (cat == CategorieRecette.SUCRE) {
            titre = "Délice sucré anti-gaspi (" + nbPersonnes + " pers.)";
            emoji = "🍓";
        } else if (cat == CategorieRecette.REGIME) {
            titre = "Assiette légère & protéinée (" + nbPersonnes + " pers.)";
            emoji = "🥗";
            tag = "Healthy • Sans excès";
        } else {
            titre = "Poêlée du chef avec " + premierUrgent;
            emoji = "🍲";
        }

        String noteAllergie = (allergies != null && !allergies.trim().isEmpty())
                ? " (adaptée sans : " + allergies.trim() + ")" : "";
        String etapes = "1. Préparer en priorité : " + premierUrgent + noteAllergie + ".\n"
                + "2. Faire revenir doucement à la poêle avec vos épices favorites.\n"
                + "3. Servir chaud pour " + nbPersonnes + " personne(s) !";

        Recette r = new Recette(titre, cat.name(), tag, 18, 340, nbPersonnes, etapes, emoji);
        List<IngredientRecette> ings = new ArrayList<>();
        int count = Math.min(3, stock != null ? stock.size() : 0);
        for (int i = 0; i < count; i++) {
            Produit p = stock.get(i);
            ings.add(new IngredientRecette(0, p.getNom(), Math.max(1, nbPersonnes), p.getUnite()));
        }
        if (ings.isEmpty()) {
            ings.add(new IngredientRecette(0, "Tomates cerises", 150, "g"));
        }
        return new RecetteIaResult(r, ings, true);
    }
}

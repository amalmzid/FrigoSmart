package com.frigosmart.app.api;

import android.os.Handler;
import android.os.Looper;

import com.frigosmart.app.database.DatabaseHelper;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * Service REST léger interrogeant l'API Open Food Facts par code-barres.
 */
public class OpenFoodFactsService {

    public interface ProductLookupCallback {
        void onFound(String productName);
        void onNotFound();
    }

    private static final Handler mainHandler = new Handler(Looper.getMainLooper());

    public static void rechercherParCodeBarres(String barcode, ProductLookupCallback callback) {
        if (barcode == null || barcode.trim().isEmpty()) {
            mainHandler.post(callback::onNotFound);
            return;
        }
        DatabaseHelper.dbExecutor.execute(() -> {
            HttpURLConnection conn = null;
            try {
                URL url = new URL("https://world.openfoodfacts.org/api/v2/product/" + barcode.trim() + ".json");
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(5000);
                conn.setReadTimeout(5000);
                conn.setRequestProperty("User-Agent", "FrigoSmart-Android/1.0");

                if (conn.getResponseCode() == HttpURLConnection.HTTP_OK) {
                    BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        sb.append(line);
                    }
                    reader.close();

                    JSONObject json = new JSONObject(sb.toString());
                    if (json.optInt("status", 0) == 1) {
                        JSONObject product = json.optJSONObject("product");
                        if (product != null) {
                            String name = product.optString("product_name_fr", "");
                            if (name.isEmpty()) name = product.optString("product_name", "");
                            if (!name.isEmpty()) {
                                String finalName = name;
                                mainHandler.post(() -> callback.onFound(finalName));
                                return;
                            }
                        }
                    }
                }
            } catch (Exception ignored) {
            } finally {
                if (conn != null) conn.disconnect();
            }
            mainHandler.post(callback::onNotFound);
        });
    }
}

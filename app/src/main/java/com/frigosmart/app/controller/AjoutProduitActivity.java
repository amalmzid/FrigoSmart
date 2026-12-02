package com.frigosmart.app.controller;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.frigosmart.app.R;
import com.frigosmart.app.api.OpenFoodFactsService;
import com.frigosmart.app.model.Emplacement;
import com.frigosmart.app.model.Produit;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

/**
 * Activity Controller permettant d'ajouter ou de modifier un aliment,
 * avec scan code-barres + recherche Open Food Facts et prise de photo.
 */
public class AjoutProduitActivity extends AppCompatActivity {

    public static final String EXTRA_PRODUIT_ID = "extra_produit_id";

    private InventaireController controller;
    private TextInputEditText etNom, etQuantite, etUnite, etCodeBarres;
    private Spinner spinnerEmplacement;
    private TextView tvDateSelectionnee;
    private ImageView ivApercuPhoto;

    private int produitEditId = -1;
    private final Calendar dateExpiration = Calendar.getInstance();
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE);

    private final ActivityResultLauncher<Intent> scannerLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    String code = result.getData().getStringExtra(BarcodeScannerActivity.EXTRA_BARCODE);
                    String nomSuggere = result.getData().getStringExtra(BarcodeScannerActivity.EXTRA_SUGGESTED_NAME);
                    if (code != null) etCodeBarres.setText(code);
                    if (nomSuggere != null && !nomSuggere.isEmpty()) {
                        etNom.setText(nomSuggere);
                    } else if (code != null && !code.isEmpty()) {
                        Toast.makeText(this, "Recherche sur Open Food Facts...", Toast.LENGTH_SHORT).show();
                        OpenFoodFactsService.rechercherParCodeBarres(code, new OpenFoodFactsService.ProductLookupCallback() {
                            @Override
                            public void onFound(String productName) {
                                etNom.setText(productName);
                                Toast.makeText(AjoutProduitActivity.this, "Produit trouvé : " + productName, Toast.LENGTH_SHORT).show();
                            }

                            @Override
                            public void onNotFound() {
                                Toast.makeText(AjoutProduitActivity.this, "Produit non trouvé en ligne, saisis le nom.", Toast.LENGTH_SHORT).show();
                            }
                        });
                    }
                }
            });

    private final ActivityResultLauncher<Intent> cameraPhotoLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null && result.getData().getExtras() != null) {
                    Bitmap photo = (Bitmap) result.getData().getExtras().get("data");
                    if (photo != null) {
                        ivApercuPhoto.setImageBitmap(photo);
                        ivApercuPhoto.setVisibility(View.VISIBLE);
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ajout_produit);

        controller = new InventaireController(this);
        produitEditId = getIntent().getIntExtra(EXTRA_PRODUIT_ID, -1);

        ImageButton btnRetour = findViewById(R.id.btnRetourAjout);
        etNom = findViewById(R.id.etNomProduit);
        etQuantite = findViewById(R.id.etQuantite);
        etUnite = findViewById(R.id.etUnite);
        etCodeBarres = findViewById(R.id.etCodeBarres);
        spinnerEmplacement = findViewById(R.id.spinnerEmplacement);
        tvDateSelectionnee = findViewById(R.id.tvDateSelectionnee);
        ivApercuPhoto = findViewById(R.id.ivApercuPhoto);

        MaterialButton btnScanner = findViewById(R.id.btnScannerCodeBarres);
        MaterialButton btnPhoto = findViewById(R.id.btnPrendrePhoto);
        MaterialButton btnDate = findViewById(R.id.btnChoisirDate);
        MaterialButton btnEnregistrer = findViewById(R.id.btnEnregistrerProduit);

        btnRetour.setOnClickListener(v -> finish());

        Emplacement[] emplacements = Emplacement.values();
        String[] labels = new String[emplacements.length];
        for (int i = 0; i < emplacements.length; i++) {
            labels[i] = emplacements[i].getLibelleComplet();
        }
        ArrayAdapter<String> spAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, labels);
        spinnerEmplacement.setAdapter(spAdapter);

        if (produitEditId != -1) {
            btnEnregistrer.setText("✨ Mettre à jour l'aliment");
            controller.chargerProduitParId(produitEditId, p -> {
                if (p == null) return;
                etNom.setText(p.getNom());
                etQuantite.setText(String.valueOf(p.getQuantite()));
                etUnite.setText(p.getUnite());
                etCodeBarres.setText(p.getCodeBarres());
                dateExpiration.setTimeInMillis(p.getDateExpirationMillis());
                mettreAJourTexteDate();
                Emplacement[] vals = Emplacement.values();
                for (int i = 0; i < vals.length; i++) {
                    if (vals[i].name().equals(p.getEmplacement())) {
                        spinnerEmplacement.setSelection(i);
                        break;
                    }
                }
            });
        } else {
            dateExpiration.add(Calendar.DAY_OF_MONTH, 5);
            mettreAJourTexteDate();
        }

        btnDate.setOnClickListener(v -> {
            DatePickerDialog dialog = new DatePickerDialog(
                    this,
                    (view, year, month, dayOfMonth) -> {
                        dateExpiration.set(year, month, dayOfMonth);
                        mettreAJourTexteDate();
                    },
                    dateExpiration.get(Calendar.YEAR),
                    dateExpiration.get(Calendar.MONTH),
                    dateExpiration.get(Calendar.DAY_OF_MONTH)
            );
            dialog.show();
        });

        btnScanner.setOnClickListener(v -> scannerLauncher.launch(new Intent(this, BarcodeScannerActivity.class)));

        btnPhoto.setOnClickListener(v -> {
            Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            if (takePictureIntent.resolveActivity(getPackageManager()) != null) {
                cameraPhotoLauncher.launch(takePictureIntent);
            } else {
                Toast.makeText(this, "Caméra indisponible sur cet appareil", Toast.LENGTH_SHORT).show();
            }
        });

        btnEnregistrer.setOnClickListener(v -> enregistrerProduit());
    }

    private void mettreAJourTexteDate() {
        tvDateSelectionnee.setText("Date d'expiration : " + dateFormat.format(dateExpiration.getTime()));
    }

    private void enregistrerProduit() {
        String nom = etNom.getText() != null ? etNom.getText().toString().trim() : "";
        if (nom.isEmpty()) {
            etNom.setError("Indique le nom du produit");
            return;
        }

        double qte = 1;
        try {
            String qteStr = etQuantite.getText() != null ? etQuantite.getText().toString().trim() : "1";
            if (!qteStr.isEmpty()) qte = Double.parseDouble(qteStr);
        } catch (NumberFormatException ignored) {
        }

        String unite = etUnite.getText() != null ? etUnite.getText().toString().trim() : "pièces";
        if (unite.isEmpty()) unite = "pièces";

        String code = etCodeBarres.getText() != null ? etCodeBarres.getText().toString().trim() : "";
        Emplacement emp = Emplacement.values()[spinnerEmplacement.getSelectedItemPosition()];

        Produit produit = new Produit(
                nom,
                "Aliment",
                emp.name(),
                qte,
                unite,
                dateExpiration.getTimeInMillis(),
                code,
                "",
                InventaireController.devinerEmoji(nom)
        );

        if (produitEditId != -1) {
            produit.setId(produitEditId);
            controller.modifierProduit(produit, () -> {
                Toast.makeText(this, nom + " mis à jour ✨", Toast.LENGTH_SHORT).show();
                finish();
            });
        } else {
            controller.ajouterProduit(produit, () -> {
                Toast.makeText(this, nom + " ajouté dans " + emp.getLibelle() + " ✨", Toast.LENGTH_SHORT).show();
                finish();
            });
        }
    }
}

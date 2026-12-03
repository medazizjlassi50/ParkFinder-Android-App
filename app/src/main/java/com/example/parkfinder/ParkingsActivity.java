package com.example.parkfinder;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.util.List;

// FONCTIONNALITÉ 2 : Parkings (Read) — la liste avec recherche
public class ParkingsActivity extends AppCompatActivity {

    private long userId;
    private LinearLayout listeParkings;
    private TextView texteVideParkings;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Ecran.ouvrir(this, R.layout.activity_parkings);

        userId = getIntent().getLongExtra("userId", -1);
        listeParkings = findViewById(R.id.listeParkings);
        texteVideParkings = findViewById(R.id.texteVideParkings);
        EditText champRecherche = findViewById(R.id.champRecherche);

        // À chaque lettre tapée, on réaffiche la liste filtrée
        champRecherche.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                afficherParkings(s.toString().trim());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        afficherParkings("");
    }

    // READ : lire les parkings dans la base et ajouter une carte par parking
    private void afficherParkings(String recherche) {
        ParkingDB parkingDB = new ParkingDB(this);
        parkingDB.open();
        List<Parking> parkings = parkingDB.listerParkings(recherche);
        parkingDB.close();

        listeParkings.removeAllViews();
        texteVideParkings.setVisibility(parkings.isEmpty() ? View.VISIBLE : View.GONE);

        LayoutInflater inflater = LayoutInflater.from(this);
        for (Parking p : parkings) {
            View carte = inflater.inflate(R.layout.item_parking, listeParkings, false);
            ((TextView) carte.findViewById(R.id.itemNom)).setText(p.getName());
            ((TextView) carte.findViewById(R.id.itemAdresse)).setText(p.getAddress());
            ((TextView) carte.findViewById(R.id.itemPrix))
                    .setText(getString(R.string.prix_heure, Ecran.formaterPrix(p.getPricePerHour())));
            ((TextView) carte.findViewById(R.id.itemNote))
                    .setText(getString(R.string.note_avis, String.valueOf(p.getRating()), p.getReviewsCount()));

            // Pastille des places : bleue s'il en reste, rouge si le parking est complet
            TextView places = carte.findViewById(R.id.itemPlaces);
            if (p.getAvailablePlaces() > 0) {
                places.setText(getString(R.string.places_dispo, p.getAvailablePlaces()));
                places.setBackgroundResource(R.drawable.bg_badge_bleu);
                places.setTextColor(ContextCompat.getColor(this, R.color.blue_primary));
            } else {
                places.setText(R.string.complet);
                places.setBackgroundResource(R.drawable.bg_badge_rouge);
                places.setTextColor(ContextCompat.getColor(this, R.color.status_red));
            }

            // Clic sur la carte : ouvrir les détails du parking
            final long parkingId = p.getId();
            carte.setOnClickListener(v -> {
                Intent intent = new Intent(this, ParkingDetailsActivity.class);
                intent.putExtra("userId", userId);
                intent.putExtra("parkingId", parkingId);
                startActivity(intent);
            });
            listeParkings.addView(carte);
        }
    }

    // Au retour d'une autre page, le nombre de places a peut-être changé
    @Override
    protected void onResume() {
        super.onResume();
        EditText champRecherche = findViewById(R.id.champRecherche);
        afficherParkings(champRecherche.getText().toString().trim());
    }
}

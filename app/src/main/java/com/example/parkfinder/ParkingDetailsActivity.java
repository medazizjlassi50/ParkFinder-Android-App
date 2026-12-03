package com.example.parkfinder;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

// FONCTIONNALITÉ 2 : Détails d'un parking (Read)
public class ParkingDetailsActivity extends AppCompatActivity {

    private long userId;
    private long parkingId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Ecran.ouvrir(this, R.layout.activity_parking_details);

        userId = getIntent().getLongExtra("userId", -1);
        parkingId = getIntent().getLongExtra("parkingId", -1);

        findViewById(R.id.boutonReserver).setOnClickListener(v -> {
            Intent intent = new Intent(this, ReservationActivity.class);
            intent.putExtra("userId", userId);
            intent.putExtra("parkingId", parkingId);
            startActivity(intent);
        });
    }

    // On relit le parking à chaque retour sur la page : le nombre de places peut avoir changé
    @Override
    protected void onResume() {
        super.onResume();

        ParkingDB parkingDB = new ParkingDB(this);
        parkingDB.open();
        Parking p = parkingDB.chercherParking(parkingId);
        parkingDB.close();

        if (p == null) {
            finish();
            return;
        }

        ((TextView) findViewById(R.id.texteNom)).setText(p.getName());
        ((TextView) findViewById(R.id.texteAdresse)).setText(p.getAddress());
        ((TextView) findViewById(R.id.texteNote))
                .setText(getString(R.string.note_avis, String.valueOf(p.getRating()), p.getReviewsCount()));
        ((TextView) findViewById(R.id.texteDescription)).setText(p.getDescription());
        ((TextView) findViewById(R.id.texteHoraires)).setText(getString(R.string.horaires, p.getOpenHours()));
        ((TextView) findViewById(R.id.textePrix))
                .setText(getString(R.string.prix_heure, Ecran.formaterPrix(p.getPricePerHour())));

        // Places disponibles ; si le parking est complet, on bloque le bouton Réserver
        TextView textePlaces = findViewById(R.id.textePlaces);
        Button boutonReserver = findViewById(R.id.boutonReserver);
        if (p.getAvailablePlaces() > 0) {
            textePlaces.setText(getString(R.string.places_dispo, p.getAvailablePlaces()));
            boutonReserver.setEnabled(true);
        } else {
            textePlaces.setText(R.string.complet);
            boutonReserver.setEnabled(false);
        }
    }
}

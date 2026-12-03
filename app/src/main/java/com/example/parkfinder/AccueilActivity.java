package com.example.parkfinder;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

// L'accueil : le menu qui mène aux autres fonctionnalités
public class AccueilActivity extends AppCompatActivity {

    private long userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Ecran.ouvrir(this, R.layout.activity_accueil);

        // L'id envoyé par la page de connexion (putExtra)
        userId = getIntent().getLongExtra("userId", -1);

        // Chercher l'utilisateur dans la base de données
        UserDB userDB = new UserDB(this);
        userDB.open();
        User user = userDB.chercherParId(userId);
        userDB.close();

        if (user != null) {
            TextView texteBonjour = findViewById(R.id.texteBonjour);
            texteBonjour.setText(getString(R.string.bonjour, user.getName()));
        }

        findViewById(R.id.carteParkings).setOnClickListener(v -> ouvrir(ParkingsActivity.class));
        findViewById(R.id.carteVehicules).setOnClickListener(v -> ouvrir(VehiculesActivity.class));
        findViewById(R.id.carteReservations).setOnClickListener(v -> ouvrir(MesReservationsActivity.class));
        findViewById(R.id.carteHistorique).setOnClickListener(v -> ouvrir(HistoriqueActivity.class));

        // Se déconnecter : retour à la page de connexion
        findViewById(R.id.lienDeconnexion).setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }

    // Ouvre une page en lui envoyant l'id de l'utilisateur
    private void ouvrir(Class<?> page) {
        Intent intent = new Intent(this, page);
        intent.putExtra("userId", userId);
        startActivity(intent);
    }
}

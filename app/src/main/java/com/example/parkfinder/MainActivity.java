package com.example.parkfinder;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

// FONCTIONNALITÉ 1 : Connexion (Read) — la page de départ de l'application
public class MainActivity extends AppCompatActivity {

    private EditText champEmail, champMotDePasse;
    private TextView erreurChampEmail, erreurChampMotDePasse;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Ecran.ouvrir(this, R.layout.activity_main);

        champEmail = findViewById(R.id.champEmail);
        champMotDePasse = findViewById(R.id.champMotDePasse);
        erreurChampEmail = findViewById(R.id.erreurChampEmail);
        erreurChampMotDePasse = findViewById(R.id.erreurChampMotDePasse);

        findViewById(R.id.boutonConnexion).setOnClickListener(v -> seConnecter());
        findViewById(R.id.lienInscription).setOnClickListener(v ->
                startActivity(new Intent(this, InscriptionActivity.class)));
    }

    // Contrôle de saisie, puis recherche de l'utilisateur dans la base
    private void seConnecter() {
        String email = champEmail.getText().toString().trim().toLowerCase(Locale.ROOT);
        String motDePasse = champMotDePasse.getText().toString();

        boolean valide = true;

        if (email.isEmpty()) {
            Ecran.afficherErreur(champEmail, erreurChampEmail, R.string.err_requis);
            valide = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Ecran.afficherErreur(champEmail, erreurChampEmail, R.string.err_email);
            valide = false;
        } else {
            Ecran.enleverErreur(champEmail, erreurChampEmail);
        }

        if (motDePasse.isEmpty()) {
            Ecran.afficherErreur(champMotDePasse, erreurChampMotDePasse, R.string.err_requis);
            valide = false;
        } else {
            Ecran.enleverErreur(champMotDePasse, erreurChampMotDePasse);
        }

        if (valide) {
            UserDB userDB = new UserDB(this);
            userDB.open();
            User user = userDB.connecter(email, motDePasse);
            userDB.close();

            if (user == null) {
                Ecran.afficherErreur(champMotDePasse, erreurChampMotDePasse, R.string.err_identifiants);
            } else {
                // Ouvrir l'accueil : on envoie seulement l'id de l'utilisateur
                Intent intent = new Intent(this, AccueilActivity.class);
                intent.putExtra("userId", user.getId());
                // Le bouton Retour ne revient plus à la connexion
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
            }
        }
    }
}

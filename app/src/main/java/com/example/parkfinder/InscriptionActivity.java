package com.example.parkfinder;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

// FONCTIONNALITÉ 1 : Inscription (Create)
public class InscriptionActivity extends AppCompatActivity {

    private EditText champNom, champEmail, champMotDePasse, champConfirmation;
    private TextView erreurChampNom, erreurChampEmail, erreurChampMotDePasse, erreurChampConfirmation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Ecran.ouvrir(this, R.layout.activity_inscription);

        champNom = findViewById(R.id.champNom);
        champEmail = findViewById(R.id.champEmail);
        champMotDePasse = findViewById(R.id.champMotDePasse);
        champConfirmation = findViewById(R.id.champConfirmation);
        erreurChampNom = findViewById(R.id.erreurChampNom);
        erreurChampEmail = findViewById(R.id.erreurChampEmail);
        erreurChampMotDePasse = findViewById(R.id.erreurChampMotDePasse);
        erreurChampConfirmation = findViewById(R.id.erreurChampConfirmation);

        findViewById(R.id.boutonInscrire).setOnClickListener(v -> sInscrire());
        findViewById(R.id.lienConnexion).setOnClickListener(v -> finish());
    }

    // Contrôle de saisie de tous les champs, puis CREATE
    private void sInscrire() {
        String nom = champNom.getText().toString().trim();
        String email = champEmail.getText().toString().trim().toLowerCase(Locale.ROOT);
        String motDePasse = champMotDePasse.getText().toString();
        String confirmation = champConfirmation.getText().toString();

        boolean valide = true;

        if (nom.isEmpty()) {
            Ecran.afficherErreur(champNom, erreurChampNom, R.string.err_requis);
            valide = false;
        } else {
            Ecran.enleverErreur(champNom, erreurChampNom);
        }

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
        } else if (motDePasse.length() < 6) {
            Ecran.afficherErreur(champMotDePasse, erreurChampMotDePasse, R.string.err_mdp_court);
            valide = false;
        } else {
            Ecran.enleverErreur(champMotDePasse, erreurChampMotDePasse);
        }

        if (!confirmation.equals(motDePasse)) {
            Ecran.afficherErreur(champConfirmation, erreurChampConfirmation, R.string.err_mdp_diff);
            valide = false;
        } else {
            Ecran.enleverErreur(champConfirmation, erreurChampConfirmation);
        }

        if (valide) {
            // Constructeur vide + setters : l'utilisateur vient du formulaire
            User user = new User();
            user.setName(nom);
            user.setEmail(email);
            user.setPassword(motDePasse);

            UserDB userDB = new UserDB(this);
            userDB.open();
            if (userDB.chercherParEmail(email) != null) {
                // Cet email est déjà dans la base
                Ecran.afficherErreur(champEmail, erreurChampEmail, R.string.err_email_existe);
                userDB.close();
            } else {
                long id = userDB.ajouterUser(user);
                userDB.close();
                Toast.makeText(this, R.string.inscription_ok, Toast.LENGTH_SHORT).show();

                // Ouvrir l'accueil : on envoie seulement l'id de l'utilisateur
                Intent intent = new Intent(this, AccueilActivity.class);
                intent.putExtra("userId", id);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
            }
        }
    }
}

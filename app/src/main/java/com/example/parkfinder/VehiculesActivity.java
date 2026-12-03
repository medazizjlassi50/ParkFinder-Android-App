package com.example.parkfinder;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.List;
import java.util.Locale;

// FONCTIONNALITÉ 3 : Mes véhicules — CRUD complet
// (Create = ajouter, Read = la liste, Update = modifier, Delete = supprimer)
public class VehiculesActivity extends AppCompatActivity {

    private long userId;
    private EditText champMarque, champPlaque, champCouleur;
    private TextView erreurChampMarque, erreurChampPlaque, erreurChampCouleur, texteVideVehicules;
    private Button boutonEnregistrer, boutonAnnulerEdition;
    private LinearLayout listeVehicules;

    // Le véhicule qu'on est en train de modifier (null = on ajoute un nouveau véhicule)
    private Vehicule vehiculeEnEdition = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Ecran.ouvrir(this, R.layout.activity_vehicules);

        userId = getIntent().getLongExtra("userId", -1);

        champMarque = findViewById(R.id.champMarque);
        champPlaque = findViewById(R.id.champPlaque);
        champCouleur = findViewById(R.id.champCouleur);
        erreurChampMarque = findViewById(R.id.erreurChampMarque);
        erreurChampPlaque = findViewById(R.id.erreurChampPlaque);
        erreurChampCouleur = findViewById(R.id.erreurChampCouleur);
        texteVideVehicules = findViewById(R.id.texteVideVehicules);
        boutonEnregistrer = findViewById(R.id.boutonEnregistrer);
        boutonAnnulerEdition = findViewById(R.id.boutonAnnulerEdition);
        listeVehicules = findViewById(R.id.listeVehicules);

        boutonEnregistrer.setOnClickListener(v -> enregistrer());
        boutonAnnulerEdition.setOnClickListener(v -> terminerEdition());

        afficherVehicules();
    }

    // Contrôle de saisie, puis CREATE (nouveau véhicule) ou UPDATE (véhicule en modification)
    private void enregistrer() {
        String marque = champMarque.getText().toString().trim();
        String plaque = champPlaque.getText().toString().trim().toUpperCase(Locale.ROOT);
        String couleur = champCouleur.getText().toString().trim();

        boolean valide = true;

        if (marque.isEmpty()) {
            Ecran.afficherErreur(champMarque, erreurChampMarque, R.string.err_requis);
            valide = false;
        } else {
            Ecran.enleverErreur(champMarque, erreurChampMarque);
        }

        if (plaque.isEmpty()) {
            Ecran.afficherErreur(champPlaque, erreurChampPlaque, R.string.err_requis);
            valide = false;
        } else {
            Ecran.enleverErreur(champPlaque, erreurChampPlaque);
        }

        if (couleur.isEmpty()) {
            Ecran.afficherErreur(champCouleur, erreurChampCouleur, R.string.err_requis);
            valide = false;
        } else {
            Ecran.enleverErreur(champCouleur, erreurChampCouleur);
        }

        if (valide) {
            VehiculeDB vehiculeDB = new VehiculeDB(this);
            vehiculeDB.open();
            if (vehiculeEnEdition == null) {
                // CREATE : constructeur vide + setters
                Vehicule v = new Vehicule();
                v.setUserId(userId);
                v.setMarque(marque);
                v.setPlaque(plaque);
                v.setCouleur(couleur);
                vehiculeDB.ajouterVehicule(v);
                Toast.makeText(this, R.string.vehicule_ajoute, Toast.LENGTH_SHORT).show();
            } else {
                // UPDATE : on change les valeurs du véhicule existant
                vehiculeEnEdition.setMarque(marque);
                vehiculeEnEdition.setPlaque(plaque);
                vehiculeEnEdition.setCouleur(couleur);
                vehiculeDB.modifierVehicule(vehiculeEnEdition);
                Toast.makeText(this, R.string.vehicule_modifie, Toast.LENGTH_SHORT).show();
            }
            vehiculeDB.close();

            terminerEdition();
        }
    }

    // Vider le formulaire et revenir au mode « ajouter », puis rafraîchir la liste
    private void terminerEdition() {
        vehiculeEnEdition = null;
        champMarque.setText("");
        champPlaque.setText("");
        champCouleur.setText("");
        Ecran.enleverErreur(champMarque, erreurChampMarque);
        Ecran.enleverErreur(champPlaque, erreurChampPlaque);
        Ecran.enleverErreur(champCouleur, erreurChampCouleur);
        boutonEnregistrer.setText(R.string.ajouter);
        boutonAnnulerEdition.setVisibility(View.GONE);
        afficherVehicules();
    }

    // READ : lire les véhicules dans la base et ajouter une carte par véhicule
    private void afficherVehicules() {
        VehiculeDB vehiculeDB = new VehiculeDB(this);
        vehiculeDB.open();
        List<Vehicule> vehicules = vehiculeDB.listerVehicules(userId);
        vehiculeDB.close();

        listeVehicules.removeAllViews();
        texteVideVehicules.setVisibility(vehicules.isEmpty() ? View.VISIBLE : View.GONE);

        LayoutInflater inflater = LayoutInflater.from(this);
        for (Vehicule v : vehicules) {
            View carte = inflater.inflate(R.layout.item_vehicule, listeVehicules, false);
            ((TextView) carte.findViewById(R.id.itemMarque)).setText(v.getMarque());
            ((TextView) carte.findViewById(R.id.itemPlaqueCouleur))
                    .setText(getString(R.string.vehicule_ligne, v.getPlaque(), v.getCouleur()));

            // Bouton Modifier : remplir le formulaire avec ce véhicule
            carte.findViewById(R.id.boutonModifier).setOnClickListener(view -> commencerEdition(v));
            // Bouton Supprimer : demander confirmation
            carte.findViewById(R.id.boutonSupprimer).setOnClickListener(view -> confirmerSuppression(v));

            listeVehicules.addView(carte);
        }
    }

    private void commencerEdition(Vehicule v) {
        vehiculeEnEdition = v;
        champMarque.setText(v.getMarque());
        champPlaque.setText(v.getPlaque());
        champCouleur.setText(v.getCouleur());
        boutonEnregistrer.setText(R.string.enregistrer_modifs);
        boutonAnnulerEdition.setVisibility(View.VISIBLE);
        champMarque.requestFocus();
    }

    // DELETE : après confirmation
    private void confirmerSuppression(Vehicule v) {
        new AlertDialog.Builder(this)
                .setMessage(R.string.confirm_supprimer_vehicule)
                .setPositiveButton(R.string.oui, (dialog, which) -> {
                    VehiculeDB vehiculeDB = new VehiculeDB(this);
                    vehiculeDB.open();
                    vehiculeDB.supprimerVehicule(v.getId());
                    vehiculeDB.close();
                    Toast.makeText(this, R.string.vehicule_supprime, Toast.LENGTH_SHORT).show();
                    // Si on modifiait justement ce véhicule, on quitte le mode modification
                    if (vehiculeEnEdition != null && vehiculeEnEdition.getId() == v.getId()) {
                        terminerEdition();
                    } else {
                        afficherVehicules();
                    }
                })
                .setNegativeButton(R.string.non, null)
                .show();
    }
}

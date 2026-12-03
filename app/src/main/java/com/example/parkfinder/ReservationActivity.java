package com.example.parkfinder;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

// FONCTIONNALITÉ 4 : Réserver une place (Create)
public class ReservationActivity extends AppCompatActivity {

    private long userId;
    private long parkingId;
    private Parking parking;
    private List<Vehicule> vehicules = new ArrayList<>();

    private EditText champDate, champHeure, champDuree;
    private TextView erreurChampDate, erreurChampHeure, erreurChampDuree, texteTotal, texteAucunVehicule;
    private View lienAjouterVehicule;
    private Spinner spinnerVehicule;
    private Button boutonConfirmer;

    // La date et l'heure choisies (null = pas encore choisies)
    private Calendar quand = null;
    private boolean dateChoisie = false;
    private boolean heureChoisie = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Ecran.ouvrir(this, R.layout.activity_reservation);

        userId = getIntent().getLongExtra("userId", -1);
        parkingId = getIntent().getLongExtra("parkingId", -1);

        champDate = findViewById(R.id.champDate);
        champHeure = findViewById(R.id.champHeure);
        champDuree = findViewById(R.id.champDuree);
        erreurChampDate = findViewById(R.id.erreurChampDate);
        erreurChampHeure = findViewById(R.id.erreurChampHeure);
        erreurChampDuree = findViewById(R.id.erreurChampDuree);
        texteTotal = findViewById(R.id.texteTotal);
        texteAucunVehicule = findViewById(R.id.texteAucunVehicule);
        lienAjouterVehicule = findViewById(R.id.lienAjouterVehicule);
        spinnerVehicule = findViewById(R.id.spinnerVehicule);
        boutonConfirmer = findViewById(R.id.boutonConfirmer);

        quand = Calendar.getInstance();

        // Lire le parking dans la base
        ParkingDB parkingDB = new ParkingDB(this);
        parkingDB.open();
        parking = parkingDB.chercherParking(parkingId);
        parkingDB.close();
        if (parking == null) {
            finish();
            return;
        }
        ((TextView) findViewById(R.id.texteParking)).setText(parking.getName());
        ((TextView) findViewById(R.id.textePrixHeure))
                .setText(getString(R.string.prix_heure, Ecran.formaterPrix(parking.getPricePerHour())));

        // Un clic sur la date ou l'heure ouvre un sélecteur
        champDate.setOnClickListener(v -> choisirDate());
        champHeure.setOnClickListener(v -> choisirHeure());

        // À chaque chiffre tapé dans la durée, on recalcule le total
        champDuree.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                mettreAJourTotal();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        lienAjouterVehicule.setOnClickListener(v -> {
            Intent intent = new Intent(this, VehiculesActivity.class);
            intent.putExtra("userId", userId);
            startActivity(intent);
        });
        boutonConfirmer.setOnClickListener(v -> confirmer());

        mettreAJourTotal();
    }

    // On relit les véhicules à chaque retour sur la page (l'utilisateur vient peut-être d'en ajouter un)
    @Override
    protected void onResume() {
        super.onResume();
        chargerVehicules();
    }

    private void chargerVehicules() {
        VehiculeDB vehiculeDB = new VehiculeDB(this);
        vehiculeDB.open();
        vehicules = vehiculeDB.listerVehicules(userId);
        vehiculeDB.close();

        List<String> textes = new ArrayList<>();
        for (Vehicule v : vehicules) {
            textes.add(getString(R.string.vehicule_ligne, v.getMarque(), v.getPlaque()));
        }
        ArrayAdapter<String> adaptateur = new ArrayAdapter<>(this, R.layout.item_spinner, textes);
        adaptateur.setDropDownViewResource(R.layout.item_spinner);
        spinnerVehicule.setAdapter(adaptateur);

        // Aucun véhicule : on le dit et on propose d'en ajouter un
        boolean aucun = vehicules.isEmpty();
        texteAucunVehicule.setVisibility(aucun ? View.VISIBLE : View.GONE);
        lienAjouterVehicule.setVisibility(aucun ? View.VISIBLE : View.GONE);
        spinnerVehicule.setVisibility(aucun ? View.GONE : View.VISIBLE);
    }

    private void choisirDate() {
        Calendar maintenant = Calendar.getInstance();
        DatePickerDialog dialogue = new DatePickerDialog(this, (vue, annee, mois, jour) -> {
            quand.set(Calendar.YEAR, annee);
            quand.set(Calendar.MONTH, mois);
            quand.set(Calendar.DAY_OF_MONTH, jour);
            dateChoisie = true;
            champDate.setText(String.format(Locale.FRANCE, "%02d/%02d/%04d", jour, mois + 1, annee));
            Ecran.enleverErreur(champDate, erreurChampDate);
        }, maintenant.get(Calendar.YEAR), maintenant.get(Calendar.MONTH), maintenant.get(Calendar.DAY_OF_MONTH));
        // On ne peut pas réserver dans le passé
        dialogue.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        dialogue.show();
    }

    private void choisirHeure() {
        Calendar maintenant = Calendar.getInstance();
        new TimePickerDialog(this, (vue, heure, minute) -> {
            quand.set(Calendar.HOUR_OF_DAY, heure);
            quand.set(Calendar.MINUTE, minute);
            quand.set(Calendar.SECOND, 0);
            heureChoisie = true;
            champHeure.setText(String.format(Locale.FRANCE, "%02d:%02d", heure, minute));
            Ecran.enleverErreur(champHeure, erreurChampHeure);
        }, maintenant.get(Calendar.HOUR_OF_DAY), maintenant.get(Calendar.MINUTE), true).show();
    }

    // La durée tapée (0 si vide ou fausse)
    private int lireDuree() {
        try {
            return Integer.parseInt(champDuree.getText().toString().trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    // Total = prix par heure x nombre d'heures
    private void mettreAJourTotal() {
        double total = parking.getPricePerHour() * lireDuree();
        texteTotal.setText(getString(R.string.total_a_payer, Ecran.formaterPrix(total)));
    }

    // Contrôle de saisie, puis CREATE
    private void confirmer() {
        boolean valide = true;
        int duree = lireDuree();

        if (!dateChoisie) {
            Ecran.afficherErreur(champDate, erreurChampDate, R.string.err_requis);
            valide = false;
        } else {
            Ecran.enleverErreur(champDate, erreurChampDate);
        }

        if (!heureChoisie) {
            Ecran.afficherErreur(champHeure, erreurChampHeure, R.string.err_requis);
            valide = false;
        } else if (dateChoisie && quand.getTimeInMillis() < System.currentTimeMillis()) {
            // La date et l'heure choisies sont déjà passées
            Ecran.afficherErreur(champHeure, erreurChampHeure, R.string.err_passe);
            valide = false;
        } else {
            Ecran.enleverErreur(champHeure, erreurChampHeure);
        }

        if (champDuree.getText().toString().trim().isEmpty()) {
            Ecran.afficherErreur(champDuree, erreurChampDuree, R.string.err_requis);
            valide = false;
        } else if (duree < 1 || duree > 24) {
            Ecran.afficherErreur(champDuree, erreurChampDuree, R.string.err_duree);
            valide = false;
        } else {
            Ecran.enleverErreur(champDuree, erreurChampDuree);
        }

        if (vehicules.isEmpty()) {
            Toast.makeText(this, R.string.err_vehicule, Toast.LENGTH_SHORT).show();
            valide = false;
        }

        if (valide) {
            // On relit le parking : quelqu'un a peut-être pris la dernière place
            ParkingDB parkingDB = new ParkingDB(this);
            parkingDB.open();
            Parking actuel = parkingDB.chercherParking(parkingId);
            if (actuel == null || actuel.getAvailablePlaces() <= 0) {
                parkingDB.close();
                Toast.makeText(this, R.string.err_complet, Toast.LENGTH_SHORT).show();
                return;
            }

            // Constructeur vide + setters : la réservation vient du formulaire
            Reservation r = new Reservation();
            r.setUserId(userId);
            r.setParkingId(parkingId);
            r.setDate(champDate.getText().toString());
            r.setHeure(champHeure.getText().toString());
            r.setDureeHeures(duree);
            r.setPrixTotal(parking.getPricePerHour() * duree);
            r.setStatut(Reservation.ATTENTE);
            r.setVehiculeId(vehicules.get(spinnerVehicule.getSelectedItemPosition()).getId());

            ReservationDB reservationDB = new ReservationDB(this);
            reservationDB.open();
            reservationDB.ajouterReservation(r);
            reservationDB.close();

            // Une place de moins dans le parking
            parkingDB.changerPlaces(parkingId, -1);
            parkingDB.close();

            Toast.makeText(this, R.string.reservation_ok, Toast.LENGTH_SHORT).show();

            // Ouvrir « Mes réservations »
            Intent intent = new Intent(this, MesReservationsActivity.class);
            intent.putExtra("userId", userId);
            startActivity(intent);
            finish();
        }
    }
}

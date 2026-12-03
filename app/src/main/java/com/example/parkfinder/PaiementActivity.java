package com.example.parkfinder;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

// FONCTIONNALITÉ 5 : Paiement d'une réservation (Create)
public class PaiementActivity extends AppCompatActivity {

    // Les moyens de paiement, dans l'ordre du menu déroulant
    private static final String[] METHODES = {Paiement.CARTE, Paiement.D17, Paiement.ESPECES};

    private long userId;
    private Reservation reservation;
    private Spinner spinnerMethode;
    private View blocCarte;
    private EditText champCarte;
    private TextView erreurChampCarte;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Ecran.ouvrir(this, R.layout.activity_paiement);

        userId = getIntent().getLongExtra("userId", -1);
        long reservationId = getIntent().getLongExtra("reservationId", -1);

        // Lire la réservation dans la base
        ReservationDB reservationDB = new ReservationDB(this);
        reservationDB.open();
        reservation = reservationDB.chercherReservation(reservationId);
        reservationDB.close();

        // On ne peut payer qu'une réservation « en attente »
        if (reservation == null || !Reservation.ATTENTE.equals(reservation.getStatut())) {
            finish();
            return;
        }

        spinnerMethode = findViewById(R.id.spinnerMethode);
        blocCarte = findViewById(R.id.blocCarte);
        champCarte = findViewById(R.id.champCarte);
        erreurChampCarte = findViewById(R.id.erreurChampCarte);
        Button boutonPayer = findViewById(R.id.boutonPayer);

        // Résumé de la réservation
        ((TextView) findViewById(R.id.texteParking)).setText(reservation.getNomParking());
        ((TextView) findViewById(R.id.texteQuand)).setText(getString(R.string.res_quand,
                reservation.getDate(), reservation.getHeure(), reservation.getDureeHeures()));
        ((TextView) findViewById(R.id.texteMontant)).setText(
                getString(R.string.montant_total, Ecran.formaterPrix(reservation.getPrixTotal())));
        boutonPayer.setText(getString(R.string.payer_montant, Ecran.formaterPrix(reservation.getPrixTotal())));

        // Le menu déroulant des moyens de paiement
        String[] textes = new String[METHODES.length];
        for (int i = 0; i < METHODES.length; i++) {
            textes[i] = Ecran.libelleMethode(this, METHODES[i]);
        }
        ArrayAdapter<String> adaptateur = new ArrayAdapter<>(this, R.layout.item_spinner, textes);
        adaptateur.setDropDownViewResource(R.layout.item_spinner);
        spinnerMethode.setAdapter(adaptateur);

        // Le champ « numéro de carte » n'apparaît que pour la carte bancaire
        spinnerMethode.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                blocCarte.setVisibility(Paiement.CARTE.equals(METHODES[position]) ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        boutonPayer.setOnClickListener(v -> payer());
    }

    // Contrôle de saisie, puis CREATE du paiement
    private void payer() {
        String methode = METHODES[spinnerMethode.getSelectedItemPosition()];

        // Carte bancaire : 16 chiffres (le numéro n'est pas enregistré)
        if (Paiement.CARTE.equals(methode)) {
            String numero = champCarte.getText().toString().trim();
            if (numero.length() != 16) {
                Ecran.afficherErreur(champCarte, erreurChampCarte, R.string.err_carte);
                return;
            }
            Ecran.enleverErreur(champCarte, erreurChampCarte);
        }

        // Constructeur vide + setters : le paiement vient du formulaire
        Paiement p = new Paiement();
        p.setReservationId(reservation.getId());
        p.setUserId(userId);
        p.setMethode(methode);
        p.setMontant(reservation.getPrixTotal());
        p.setDate(new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRANCE).format(new Date()));

        PaiementDB paiementDB = new PaiementDB(this);
        paiementDB.open();
        paiementDB.ajouterPaiement(p);
        paiementDB.close();

        // La réservation devient « payée »
        ReservationDB reservationDB = new ReservationDB(this);
        reservationDB.open();
        reservationDB.changerStatut(reservation.getId(), Reservation.PAYEE);
        reservationDB.close();

        Toast.makeText(this, R.string.paiement_ok, Toast.LENGTH_SHORT).show();
        finish(); // retour à « Mes réservations », qui se rafraîchit toute seule
    }
}

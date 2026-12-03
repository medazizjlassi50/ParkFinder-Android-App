package com.example.parkfinder;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

// FONCTIONNALITÉ 4 : Mes réservations — CRUD
// (Create = page « Réserver », Read = la liste, Update = annuler / payer, Delete = supprimer)
public class MesReservationsActivity extends AppCompatActivity {

    private long userId;
    private LinearLayout listeReservations;
    private TextView texteVideReservations;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Ecran.ouvrir(this, R.layout.activity_mes_reservations);

        userId = getIntent().getLongExtra("userId", -1);
        listeReservations = findViewById(R.id.listeReservations);
        texteVideReservations = findViewById(R.id.texteVideReservations);
    }

    // On relit la liste à chaque retour sur la page (par exemple après un paiement)
    @Override
    protected void onResume() {
        super.onResume();
        afficherReservations();
    }

    // READ : lire les réservations dans la base et ajouter une carte par réservation
    private void afficherReservations() {
        ReservationDB reservationDB = new ReservationDB(this);
        reservationDB.open();
        List<Reservation> reservations = reservationDB.listerReservations(userId);
        reservationDB.close();

        listeReservations.removeAllViews();
        texteVideReservations.setVisibility(reservations.isEmpty() ? View.VISIBLE : View.GONE);

        LayoutInflater inflater = LayoutInflater.from(this);
        for (Reservation r : reservations) {
            View carte = inflater.inflate(R.layout.item_reservation, listeReservations, false);

            ((TextView) carte.findViewById(R.id.itemNomParking)).setText(r.getNomParking());
            Ecran.styleStatut((TextView) carte.findViewById(R.id.itemStatut), r.getStatut());
            ((TextView) carte.findViewById(R.id.itemQuand))
                    .setText(getString(R.string.res_quand, r.getDate(), r.getHeure(), r.getDureeHeures()));
            String plaque = r.getPlaque() != null ? r.getPlaque() : getString(R.string.tiret);
            ((TextView) carte.findViewById(R.id.itemVehicule))
                    .setText(getString(R.string.res_vehicule, plaque));
            ((TextView) carte.findViewById(R.id.itemTotal))
                    .setText(getString(R.string.montant_total, Ecran.formaterPrix(r.getPrixTotal())));

            // Les boutons dépendent du statut :
            // en attente -> Payer + Annuler ; annulée -> Supprimer ; payée -> aucun bouton
            View boutonPayer = carte.findViewById(R.id.boutonPayer);
            View boutonAnnuler = carte.findViewById(R.id.boutonAnnuler);
            View boutonSupprimer = carte.findViewById(R.id.boutonSupprimer);

            if (Reservation.ATTENTE.equals(r.getStatut())) {
                boutonPayer.setVisibility(View.VISIBLE);
                boutonAnnuler.setVisibility(View.VISIBLE);
                boutonPayer.setOnClickListener(v -> {
                    Intent intent = new Intent(this, PaiementActivity.class);
                    intent.putExtra("userId", userId);
                    intent.putExtra("reservationId", r.getId());
                    startActivity(intent);
                });
                boutonAnnuler.setOnClickListener(v -> confirmerAnnulation(r));
            } else if (Reservation.ANNULEE.equals(r.getStatut())) {
                boutonSupprimer.setVisibility(View.VISIBLE);
                boutonSupprimer.setOnClickListener(v -> confirmerSuppression(r));
            }

            listeReservations.addView(carte);
        }
    }

    // UPDATE : passer la réservation à « annulée » et rendre la place au parking
    private void confirmerAnnulation(Reservation r) {
        new AlertDialog.Builder(this)
                .setMessage(R.string.confirm_annuler)
                .setPositiveButton(R.string.oui, (dialog, which) -> {
                    ReservationDB reservationDB = new ReservationDB(this);
                    reservationDB.open();
                    reservationDB.changerStatut(r.getId(), Reservation.ANNULEE);
                    reservationDB.close();

                    ParkingDB parkingDB = new ParkingDB(this);
                    parkingDB.open();
                    parkingDB.changerPlaces(r.getParkingId(), 1);
                    parkingDB.close();

                    Toast.makeText(this, R.string.reservation_annulee, Toast.LENGTH_SHORT).show();
                    afficherReservations();
                })
                .setNegativeButton(R.string.non, null)
                .show();
    }

    // DELETE : supprimer une réservation annulée
    private void confirmerSuppression(Reservation r) {
        new AlertDialog.Builder(this)
                .setMessage(R.string.confirm_supprimer)
                .setPositiveButton(R.string.oui, (dialog, which) -> {
                    ReservationDB reservationDB = new ReservationDB(this);
                    reservationDB.open();
                    reservationDB.supprimerReservation(r.getId());
                    reservationDB.close();

                    Toast.makeText(this, R.string.reservation_supprimee, Toast.LENGTH_SHORT).show();
                    afficherReservations();
                })
                .setNegativeButton(R.string.non, null)
                .show();
    }
}

package com.example.parkfinder;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.List;
import java.util.Locale;

// FONCTIONNALITÉ 6 : Historique des paiements et tickets (Read)
public class HistoriqueActivity extends AppCompatActivity {

    private long userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Ecran.ouvrir(this, R.layout.activity_historique);

        userId = getIntent().getLongExtra("userId", -1);

        // READ : les paiements et le total dépensé
        PaiementDB paiementDB = new PaiementDB(this);
        paiementDB.open();
        List<Paiement> paiements = paiementDB.listerPaiements(userId);
        double total = paiementDB.totalDepense(userId);
        paiementDB.close();

        ((TextView) findViewById(R.id.texteTotal))
                .setText(getString(R.string.montant_total, Ecran.formaterPrix(total)));
        findViewById(R.id.texteVideHistorique).setVisibility(paiements.isEmpty() ? View.VISIBLE : View.GONE);

        LinearLayout listeHistorique = findViewById(R.id.listeHistorique);
        LayoutInflater inflater = LayoutInflater.from(this);
        for (Paiement p : paiements) {
            View carte = inflater.inflate(R.layout.item_historique, listeHistorique, false);
            ((TextView) carte.findViewById(R.id.itemNomParking)).setText(p.getNomParking());
            ((TextView) carte.findViewById(R.id.itemMontant))
                    .setText(getString(R.string.montant_total, Ecran.formaterPrix(p.getMontant())));
            ((TextView) carte.findViewById(R.id.itemDatePaiement)).setText(p.getDate());
            ((TextView) carte.findViewById(R.id.itemMethode))
                    .setText(Ecran.libelleMethode(this, p.getMethode()));
            carte.findViewById(R.id.boutonTicket).setOnClickListener(v -> afficherTicket(p));
            listeHistorique.addView(carte);
        }
    }

    // Le ticket de stationnement, dans une fenêtre
    private void afficherTicket(Paiement p) {
        ReservationDB reservationDB = new ReservationDB(this);
        reservationDB.open();
        Reservation r = reservationDB.chercherReservation(p.getReservationId());
        reservationDB.close();

        String texte;
        if (r == null) {
            // La réservation a été supprimée : on montre seulement le paiement
            texte = getString(R.string.montant_total, Ecran.formaterPrix(p.getMontant()));
        } else {
            String plaque = r.getPlaque() != null ? r.getPlaque() : getString(R.string.tiret);
            // Un numéro de ticket comme PF-00012
            String code = String.format(Locale.US, "PF-%05d", r.getId());
            texte = getString(R.string.ticket_texte, code, r.getNomParking(), r.getDate(),
                    r.getHeure(), r.getDureeHeures(), plaque, Ecran.formaterPrix(r.getPrixTotal()));
        }

        new AlertDialog.Builder(this)
                .setTitle(R.string.ticket_titre)
                .setMessage(texte)
                .setPositiveButton(R.string.fermer, null)
                .show();
    }
}

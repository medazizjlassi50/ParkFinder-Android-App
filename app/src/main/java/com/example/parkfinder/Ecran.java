package com.example.parkfinder;

import android.content.Context;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

// Les petites fonctions utilisées par toutes les pages (pour ne pas répéter le même code)
public class Ecran {

    // Affiche la page : l'en-tête monte jusqu'en haut, heure et batterie en blanc,
    // et on laisse la place du clavier en bas.
    // (le layout doit avoir un élément principal avec l'id « main »)
    public static void ouvrir(AppCompatActivity activite, int layout) {
        EdgeToEdge.enable(activite);
        activite.setContentView(layout);
        ViewCompat.setOnApplyWindowInsetsListener(activite.findViewById(R.id.main), (v, insets) -> {
            Insets barres = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(barres.left, 0, barres.right, barres.bottom);
            return insets;
        });
        WindowCompat.getInsetsController(activite.getWindow(), activite.getWindow().getDecorView())
                .setAppearanceLightStatusBars(false);
    }

    // Champ faux : bordure rouge + message rouge
    public static void afficherErreur(View champ, TextView erreur, int message) {
        champ.setBackgroundResource(R.drawable.bg_champ_erreur);
        erreur.setText(message);
    }

    // Champ correct : bordure normale + pas de message
    public static void enleverErreur(View champ, TextView erreur) {
        champ.setBackgroundResource(R.drawable.bg_champ);
        erreur.setText("");
    }

    // Un prix avec 3 chiffres après la virgule : 2,000
    public static String formaterPrix(double prix) {
        return String.format(Locale.FRANCE, "%.3f", prix);
    }

    // Le texte d'un statut de réservation (selon la langue du téléphone)
    public static String libelleStatut(Context context, String statut) {
        if (Reservation.PAYEE.equals(statut)) {
            return context.getString(R.string.statut_payee);
        } else if (Reservation.ANNULEE.equals(statut)) {
            return context.getString(R.string.statut_annulee);
        }
        return context.getString(R.string.statut_attente);
    }

    // Colorie une pastille de statut : orange = en attente, vert = payée, rouge = annulée
    public static void styleStatut(TextView pastille, String statut) {
        Context context = pastille.getContext();
        pastille.setText(libelleStatut(context, statut));
        if (Reservation.PAYEE.equals(statut)) {
            pastille.setBackgroundResource(R.drawable.bg_badge_vert);
            pastille.setTextColor(ContextCompat.getColor(context, R.color.status_green));
        } else if (Reservation.ANNULEE.equals(statut)) {
            pastille.setBackgroundResource(R.drawable.bg_badge_rouge);
            pastille.setTextColor(ContextCompat.getColor(context, R.color.status_red));
        } else {
            pastille.setBackgroundResource(R.drawable.bg_badge_orange);
            pastille.setTextColor(ContextCompat.getColor(context, R.color.status_orange));
        }
    }

    // Le texte d'un moyen de paiement
    public static String libelleMethode(Context context, String methode) {
        if (Paiement.D17.equals(methode)) {
            return context.getString(R.string.methode_d17);
        } else if (Paiement.ESPECES.equals(methode)) {
            return context.getString(R.string.methode_especes);
        }
        return context.getString(R.string.methode_carte);
    }
}
